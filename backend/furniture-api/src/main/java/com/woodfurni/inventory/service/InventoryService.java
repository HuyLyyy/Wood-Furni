package com.woodfurni.inventory.service;

import com.woodfurni.catalog.product.enums.ProductStatus;
import com.woodfurni.catalog.product.model.Product;
import com.woodfurni.catalog.product.repository.ProductRepository;
import com.woodfurni.common.EntityNotFoundException;
import com.woodfurni.inventory.dto.InventoryAdjustRequest;
import com.woodfurni.inventory.dto.InventoryHistoryResponse;
import com.woodfurni.inventory.dto.InventoryResponse;
import com.woodfurni.inventory.enums.AdjustmentReason;
import com.woodfurni.inventory.exception.InsufficientStockException;
import com.woodfurni.inventory.model.Inventory;
import com.woodfurni.inventory.model.InventoryHistory;
import com.woodfurni.inventory.repository.InventoryHistoryRepository;
import com.woodfurni.inventory.repository.InventoryRepository;
import com.woodfurni.common.PageResponse;
import com.woodfurni.notification.client.NotificationClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Inventory management service.
 *
 * Provides atomic stock operations for order processing:
 * - reserve(): hold stock during checkout (prevents overselling)
 * - release(): undo reservation on cart abandon/cancel
 * - commit(): finalize deduction after successful delivery
 * - adjust(): manual stock corrections (restock, damage, count)
 *
 * All mutations use findAndModify for atomicity.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private static final int DEFAULT_LOW_STOCK_THRESHOLD = 5;

    private final InventoryRepository inventoryRepository;
    private final InventoryHistoryRepository historyRepository;
    private final ProductRepository productRepository;
    private final MongoTemplate mongoTemplate;
    private final NotificationClient notificationClient;
    private final EvidenceStorageService evidenceStorageService;

    /**
     * Resolve a product's display name. Best effort — returns null on miss so
     * the notification can still fire (we never want a missing product name
     * to silently swallow the low-stock alert).
     */
    private String resolveProductName(String productId) {
        if (productId == null) return null;
        return productRepository.findById(productId).map(Product::getName).orElse(null);
    }

    /**
     * Fire a low-stock notification if quantityOnHand is at or below threshold.
     * Only emits when the crossing is meaningful (i.e. now below threshold).
     */
    private void maybeNotifyLowStock(Inventory inventory, int previousOnHand) {
        if (inventory == null) return;
        int currentOnHand = inventory.getQuantityOnHand();
        int threshold = inventory.getLowStockThreshold() == null ? 5 : inventory.getLowStockThreshold();

        // Only alert when crossing downward (or already below). Don't spam on every adjust.
        boolean belowNow = currentOnHand <= threshold;
        if (!belowNow) return;

        notificationClient.notifyLowStock(
                inventory.getProductId(),
                resolveProductName(inventory.getProductId()),
                currentOnHand,
                threshold);
    }

    /**
     * Sync stock-driven availability without overriding the admin's publish intent.
     * <ul>
     *   <li>ACTIVE + no stock → OUT_OF_STOCK</li>
     *   <li>OUT_OF_STOCK + stock → ACTIVE</li>
     *   <li>DRAFT / DISCONTINUED → unchanged</li>
     * </ul>
     * Drafts must remain unpublished when inventory changes.
     */
    private void syncProductStatus(String productId, int quantityOnHand) {
        if (productId == null) return;
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return;

        ProductStatus currentStatus = product.getStatus();
        // Inventory only controls availability for products in the published
        // lifecycle. Never let a stock adjustment republish a DRAFT product or
        // reactivate a DISCONTINUED one.
        if (currentStatus != ProductStatus.ACTIVE && currentStatus != ProductStatus.OUT_OF_STOCK) {
            return;
        }

        ProductStatus targetStatus = quantityOnHand <= 0
                ? ProductStatus.OUT_OF_STOCK
                : ProductStatus.ACTIVE;

        if (currentStatus == targetStatus) return; // nothing to change

        product.setStatus(targetStatus);
        productRepository.save(product);
        log.info("[InventoryService] Synced product {} status → {} (quantityOnHand={})",
                productId, targetStatus, quantityOnHand);
    }

    /**
     * Initialize inventory record for a newly created product.
     * Called from ProductService.create() to ensure every product has stock tracking.
     *
     * Race-safe: uses MongoDB atomic upsert with $setOnInsert so two concurrent
     * calls cannot create duplicate documents. Combined with the unique index
     * on {@code productId} declared on {@link Inventory}, this guarantees one
     * inventory record per product at the database level.
     */
    public Inventory initForProduct(String productId) {
        Query q = new Query(Criteria.where("productId").is(productId));
        Update u = new Update()
                .setOnInsert("productId", productId)
                .setOnInsert("quantityOnHand", 0)
                .setOnInsert("quantityReserved", 0)
                .setOnInsert("lowStockThreshold", 5);
        mongoTemplate.upsert(q, u, Inventory.class);
        return inventoryRepository.findByProductId(productId).orElse(null);
    }

    /**
     * Get quantity available (quantityOnHand - quantityReserved).
     * Returns 0 if no inventory record exists yet (untracked product).
     */
    public int getAvailable(String productId) {
        Inventory inv = inventoryRepository.findByProductId(productId).orElse(null);
        if (inv == null) {
            return 0;
        }
        return inv.getQuantityOnHand() - inv.getQuantityReserved();
    }

    /**
     * Get raw quantityOnHand for a product (regardless of reservations).
     * Returns 0 when the product has no inventory record yet — this is the
     * value that drives the customer-app "Còn hàng / Hết hàng" badge, so
     * callers must treat 0 as "out of stock".
     */
    public int getQuantityOnHand(String productId) {
        return inventoryRepository.findByProductId(productId)
                .map(Inventory::getQuantityOnHand)
                .orElse(0);
    }

    /**
     * Get full inventory record by product ID.
     */
    public InventoryResponse getByProductId(String productId) {
        Inventory inv = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy tồn kho của sản phẩm: " + productId));
        return toResponse(inv, null, null);
    }

    /**
     * List all inventory records with pagination.
     * Includes product name and SKU from join.
     *
     * Self-heals duplicates on every call so admin pages always see a clean
     * list even if the app has not been restarted recently.
     */
    public PageResponse<InventoryResponse> getAll(int page, int size) {
        healDuplicates();
        Pageable pageable = PageRequest.of(page, size);
        Page<Inventory> inventoryPage = inventoryRepository.findAll(pageable);
        return buildPageResponse(inventoryPage, pageable);
    }

    /**
     * Remove duplicate inventory documents for the same productId.
     * Keeps the doc with the latest {@code updatedAt} timestamp and deletes the rest.
     *
     * Safe to call on every list — no-op when the collection is already clean.
     */
    private void healDuplicates() {
        Map<String, List<Inventory>> grouped = inventoryRepository.findAll().stream()
                .collect(Collectors.groupingBy(Inventory::getProductId));
        int removed = 0;
        for (Map.Entry<String, List<Inventory>> entry : grouped.entrySet()) {
            List<Inventory> copies = entry.getValue();
            if (copies.size() <= 1) continue;

            copies.sort((a, b) -> {
                Instant ta = a.getUpdatedAt() != null ? a.getUpdatedAt() : Instant.MIN;
                Instant tb = b.getUpdatedAt() != null ? b.getUpdatedAt() : Instant.MIN;
                return tb.compareTo(ta); // newest first
            });
            Inventory keeper = copies.get(0);
            for (int i = 1; i < copies.size(); i++) {
                inventoryRepository.deleteById(copies.get(i).getId());
                removed++;
                log.warn("[InventoryService] Removed duplicate inventory doc id={} for productId={} (keeper id={})",
                        copies.get(i).getId(), entry.getKey(), keeper.getId());
            }
        }
        if (removed > 0) {
            log.info("[InventoryService] healDuplicates removed {} duplicate inventory document(s)", removed);
        }
    }

    /**
     * List low-stock items (quantityOnHand <= the product's own lowStockThreshold).
     * Uses $expr so each document is compared against its own threshold,
     * falling back to DEFAULT_LOW_STOCK_THRESHOLD when the field is absent.
     */
    public PageResponse<InventoryResponse> getLowStock(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Document lowStockExpr = new Document("$lte", List.of(
                "$quantityOnHand",
                new Document("$ifNull", List.of("$lowStockThreshold", DEFAULT_LOW_STOCK_THRESHOLD))));
        Query query = Query.query(Criteria.where("$expr").is(lowStockExpr)).with(pageable);
        List<Inventory> content = mongoTemplate.find(query, Inventory.class);
        long total = mongoTemplate.count(Query.query(Criteria.where("$expr").is(lowStockExpr)), Inventory.class);
        Page<Inventory> inventoryPage = new PageImpl<>(content, pageable, total);
        return buildPageResponse(inventoryPage, pageable);
    }

    /**
     * Reserve stock for an order with a SINGLE atomic compare-and-swap.
     * The availability check (quantityOnHand - quantityReserved >= qty) is part
     * of the MongoDB query, so two concurrent checkouts for the last item can
     * never both succeed (no TOCTOU race). Auto-initializes inventory record if
     * missing (treats as 0 on-hand → insufficient stock).
     *
     * @throws InsufficientStockException if available < qty
     */
    public void reserve(String productId, int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Số lượng giữ chỗ phải lớn hơn 0");
        }

        // Atomic guard: only match when onHand - reserved >= qty.
        // Using $expr avoids relying on a separate read-then-write (TOCTOU).
        Query reserveQuery = new Query(Criteria.where("productId").is(productId)
                .and("$expr").is(new Document("$gte", List.of(
                        new Document("$subtract", List.of("$quantityOnHand", "$quantityReserved")),
                        qty))));
        Update update = new Update().inc("quantityReserved", qty);

        Inventory result = mongoTemplate.findAndModify(reserveQuery, update, Inventory.class);
        if (result != null) {
            return;
        }

        // No atomic match: either the record is missing or available < qty.
        // Read once purely to build an accurate exception message.
        Inventory current = mongoTemplate.findOne(
                new Query(Criteria.where("productId").is(productId)), Inventory.class);
        if (current == null) {
            throw new InsufficientStockException(productId, qty, 0);
        }
        throw new InsufficientStockException(
                productId, qty,
                Math.max(0, current.getQuantityOnHand() - current.getQuantityReserved()));
    }

    /**
     * Initialize an inventory record for a product if one does not already exist.
     * Safe to call multiple times — only inserts if absent.
     *
     * @param productId the product ID
     */
    public void initStockIfAbsent(String productId) {
        log.info("[InventoryService] initStockIfAbsent called for productId={}", productId);
        // Race-safe: atomic upsert. Two concurrent calls cannot create duplicates.
        Query query = new Query(Criteria.where("productId").is(productId));
        Update update = new Update()
                .setOnInsert("productId", productId)
                .setOnInsert("quantityOnHand", 0)
                .setOnInsert("quantityReserved", 0)
                .setOnInsert("lowStockThreshold", DEFAULT_LOW_STOCK_THRESHOLD);
        mongoTemplate.upsert(query, update, Inventory.class);
        log.info("[InventoryService] initStockIfAbsent upserted (or kept) inventory for productId={}", productId);
    }

    /**
     * Release previously reserved stock.
     * Called when order is cancelled or cart item is removed.
     * Silently succeeds if no inventory record exists (nothing to release).
     */
    public void release(String productId, int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Số lượng giải phóng phải lớn hơn 0");
        }

        // Single atomic compare-and-swap: no pre-read, so concurrent releases
        // cannot race between checking and decrementing.
        Query query = new Query(Criteria.where("productId").is(productId)
                .and("quantityReserved").gte(qty));

        Update update = new Update().inc("quantityReserved", -qty);
        Inventory result = mongoTemplate.findAndModify(query, update, Inventory.class);

        if (result == null) {
            throw new InsufficientStockException(
                    "Không thể giải phóng " + qty + " đơn vị cho sản phẩm " + productId +
                    ": số lượng đã giữ chỗ không đủ");
        }
    }

    /**
     * Commit reserved stock — finalize deduction after successful delivery.
     * Reduces both quantityOnHand and quantityReserved atomically.
     */
    public void commit(String productId, int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Số lượng xác nhận xuất kho phải lớn hơn 0");
        }

        // Single atomic compare-and-swap on quantityReserved (and implicitly
        // quantityOnHand >= 0 because reserved <= onHand is maintained by reserve()).
        Query query = new Query(Criteria.where("productId").is(productId)
                .and("quantityReserved").gte(qty));

        Update update = new Update()
                .inc("quantityOnHand", -qty)
                .inc("quantityReserved", -qty);

        Inventory result = mongoTemplate.findAndModify(query, update, Inventory.class);

        if (result == null) {
            throw new InsufficientStockException(
                    "Không thể xuất " + qty + " đơn vị cho sản phẩm " + productId +
                    ": số lượng đã giữ chỗ không đủ");
        }

        // After delivery, quantityOnHand may have crossed the low-stock threshold.
        maybeNotifyLowStock(result, /*previousOnHand=*/ -1);
        syncProductStatus(productId, result.getQuantityOnHand());
    }

    /**
     * Manually adjust stock for a product (restock or damage deduction).
     * Supports both additions (delta > 0, e.g., restock) and deductions (delta < 0, e.g., damage).
     * Prevents quantityOnHand from going negative.
     *
     * Writes an audit entry to the inventory history.
     *
     * @param productId target product
     * @param reason documentation of why adjustment was made
     * @param actorName human-readable label for the actor (e.g. "Lê Văn Kho - WAREHOUSE")
     * @param actorUserId ID of the user performing the action
     */
    public InventoryResponse adjust(String productId, int delta, String reason,
                                  String actorName, String actorUserId) {
        InventoryAdjustRequest req = InventoryAdjustRequest.builder()
                .delta(delta)
                .reasonCode(AdjustmentReason.STOCKTAKE_VARIANCE) // legacy path — treat as chênh lệch
                .note(reason)
                .build();
        return adjust(productId, req, null, actorName, actorUserId);
    }

    /**
     * Adjust stock with full audit fields + Excel evidence.
     *
     * The reasonCode MUST be a valid {@link AdjustmentReason} enum constant
     * (validated below). The {@code evidence} file is REQUIRED — callers
     * (controller) must enforce null-check before invoking.
     */
    public InventoryResponse adjust(String productId,
                                  InventoryAdjustRequest request,
                                  MultipartFile evidence,
                                  String actorName,
                                  String actorUserId) {
        if (request == null) {
            throw new IllegalArgumentException("Yêu cầu không có nội dung");
        }
        if (request.getDelta() == null || request.getDelta() == 0) {
            throw new IllegalArgumentException("Giá trị thay đổi không được bằng 0");
        }
        if (request.getReasonCode() == null) {
            throw new IllegalArgumentException("Mã lý do là bắt buộc");
        }
        if (evidence == null || evidence.isEmpty()) {
            throw new IllegalArgumentException("File minh chứng (.xlsx/.xls) là bắt buộc cho mọi điều chỉnh tồn kho");
        }
        if (productId == null || productId.isBlank()) {
            throw new EntityNotFoundException("Mã sản phẩm không hợp lệ: " + productId);
        }
        // MUA_HANG_TAI_CUA_HANG là đơn bán lẻ tại quầy → chỉ được trừ tồn kho (delta < 0).
        if (request.getReasonCode() == AdjustmentReason.MUA_HANG_TAI_CUA_HANG && request.getDelta() > 0) {
            throw new IllegalArgumentException(
                    "Lý do 'Mua hàng tại cửa hàng' chỉ ghi nhận đơn bán lẻ → delta phải là số ÂM (trừ tồn kho).");
        }
        // NHAP_KHO_HANG_BAN chỉ tăng tồn kho (delta > 0).
        if (request.getReasonCode() == AdjustmentReason.NHAP_KHO_HANG_BAN && request.getDelta() < 0) {
            throw new IllegalArgumentException(
                    "Lý do 'Nhập kho hàng bán' chỉ ghi nhận đơn nhập mới → delta phải là số DƯƠNG (tăng tồn kho).");
        }

        int delta = request.getDelta();
        EvidenceStorageService.StoredFileWithId stored = evidenceStorageService.save(evidence);

        Query query;
        Update update;

        if (delta > 0) {
            query = new Query(Criteria.where("productId").is(productId));
            update = new Update()
                    .inc("quantityOnHand", delta);
        } else {
            query = new Query(Criteria.where("productId").is(productId)
                    .and("quantityOnHand").gte(-delta));
            update = new Update()
                    .inc("quantityOnHand", delta);
        }

        Inventory result = mongoTemplate.findAndModify(query, update, Inventory.class);

        if (result == null) {
            if (delta < 0) {
                Inventory current = inventoryRepository.findByProductId(productId).orElse(null);
                if (current == null) {
                    throw new EntityNotFoundException("Không tìm thấy tồn kho của sản phẩm: " + productId);
                }
                throw new InsufficientStockException(
                        "Không thể trừ " + (-delta) + " đơn vị: chỉ còn " + current.getQuantityOnHand() + " trong kho");
            }
            throw new EntityNotFoundException("Không tìm thấy tồn kho của sản phẩm: " + productId);
        }

        int previousOnHand = result.getQuantityOnHand();
        int newOnHand = previousOnHand + delta;

        // findAndModify returns the PRE-modification document. Update in-memory.
        result.setQuantityOnHand(newOnHand);

        // Write audit history — new schema with reasonCode + evidence.
        String reasonText = request.getNote() != null && !request.getNote().isBlank()
                ? request.getNote()
                : describeReason(request.getReasonCode());
        writeHistoryWithEvidence(result.getId(), productId, delta, previousOnHand, newOnHand,
                actorName, actorUserId, reasonText,
                request.getReasonCode().name(), "MANUAL_ADJUST", stored.storedFile());

        maybeNotifyLowStock(result, previousOnHand);
        syncProductStatus(productId, newOnHand);

        return toResponse(result, null, null);
    }

    /**
     * Re-attach a (re-)uploaded Excel evidence file to an EXISTING history
     * record whose original file was lost (it lived on Render's ephemeral
     * /tmp disk and disappeared during a redeploy).
     *
     * <p>This does NOT change the stock quantity — it only repairs the audit
     * trail so the evidence file can be downloaded again.
     *
     * @param historyId  id of the InventoryHistory row
     * @param evidence   the re-uploaded .xlsx / .xls file
     * @return the updated history response
     */
    public InventoryHistoryResponse reuploadEvidence(String historyId,
                                                     org.springframework.web.multipart.MultipartFile evidence) {
        InventoryHistory history = historyRepository.findById(historyId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Không tìm thấy lịch sử điều chỉnh: " + historyId));

        EvidenceStorageService.StoredFileWithId stored = evidenceStorageService.save(evidence);

        history.setEvidenceOriginalName(stored.storedFile().originalName());
        history.setEvidenceFileName(stored.storedFile().storedFileName());
        history.setEvidenceUrl(stored.storedFile().publicUrl());
        history.setEvidenceSize(stored.storedFile().size());
        historyRepository.save(history);

        log.info("[InventoryService] Re-uploaded evidence for history {} → GridFS id={}",
                historyId, stored.gridFsId());

        return toHistoryResponse(history);
    }

    /**
     * Human-readable label for a reason code (VN).
     * Falls back to the raw enum name.
     */
    private static String describeReason(AdjustmentReason code) {
        if (code == null) return null;
        return switch (code) {
            case MUA_HANG_TAI_CUA_HANG -> "Bán hàng tại cửa hàng";
            case NHAP_KHO_HANG_BAN -> "Nhập kho hàng bán";
            case DAMAGE_STOCK -> "Hàng hư hỏng tồn kho";
            case LOSS_THEFT -> "Hàng mất mát";
            case CUSTOMER_RETURN -> "Hàng trả lại từ khách";
            case STOCKTAKE_VARIANCE -> "Kiểm kê phát hiện chênh lệch";
            case LIQUIDATION -> "Thanh lý hàng tồn kho";
        };
    }

    private PageResponse<InventoryResponse> buildPageResponse(Page<Inventory> inventoryPage, Pageable pageable) {
        List<Inventory> inventories = inventoryPage.getContent();

        List<String> productIds = inventories.stream()
                .map(Inventory::getProductId)
                .collect(Collectors.toList());

        Map<String, Product> productMap = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<InventoryResponse> responses = inventories.stream()
                .map(inv -> {
                    Product product = productMap.get(inv.getProductId());
                    return toResponse(inv, product, null);
                })
                .collect(Collectors.toList());

        return PageResponse.<InventoryResponse>builder()
                .items(responses)
                .page(pageable.getPageNumber())
                .size(pageable.getPageSize())
                .totalElements(inventoryPage.getTotalElements())
                .totalPages(inventoryPage.getTotalPages())
                .build();
    }

    private InventoryResponse toResponse(Inventory inv, Product product, Object placeholder) {
        String productName = null;
        String productSku = null;
        if (product != null) {
            productName = product.getName();
            productSku = product.getSku();
        } else if (inv.getProductId() != null) {
            Product p = productRepository.findById(inv.getProductId()).orElse(null);
            if (p != null) {
                productName = p.getName();
                productSku = p.getSku();
            }
        }

        int available = inv.getQuantityOnHand() - inv.getQuantityReserved();
        boolean isLowStock = inv.getQuantityOnHand() <= inv.getLowStockThreshold();

        return InventoryResponse.builder()
                .id(inv.getId())
                .productId(inv.getProductId())
                .productName(productName)
                .productSku(productSku)
                .quantityOnHand(inv.getQuantityOnHand())
                .quantityReserved(inv.getQuantityReserved())
                .quantityAvailable(available)
                .lowStockThreshold(inv.getLowStockThreshold())
                .isLowStock(isLowStock)
                .updatedAt(inv.getUpdatedAt())
                .build();
    }

    // ─── Inventory History ───────────────────────────────────────────────────────

    /**
     * Get paginated history for an inventory document (newest first).
     */
    public PageResponse<InventoryHistoryResponse> getHistoryByInventoryId(String inventoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<InventoryHistory> historyPage = historyRepository
                .findByInventoryIdOrderByCreatedAtDesc(inventoryId, pageable);
        return buildHistoryPageResponse(historyPage, pageable);
    }

    /**
     * Get paginated history for a product (newest first).
     */
    public PageResponse<InventoryHistoryResponse> getHistoryByProductId(String productId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<InventoryHistory> historyPage = historyRepository
                .findByProductIdOrderByCreatedAtDesc(productId, pageable);
        return buildHistoryPageResponse(historyPage, pageable);
    }

    /**
     * Look up the original (user-friendly) filename of a stored evidence file
     * by its on-disk stored filename (the UUID). Used by the download endpoint
     * to set Content-Disposition correctly.
     *
     * Returns empty when not found (file is on disk but no history row —
     * can happen if Mongo was reset or record was deleted). Caller falls
     * back to the stored filename.
     */
    public java.util.Optional<String> findOriginalNameByStoredFile(String storedFileName) {
        if (storedFileName == null || storedFileName.isBlank()) {
            return java.util.Optional.empty();
        }
        return historyRepository
                .findFirstByEvidenceFileNameOrderByCreatedAtDesc(storedFileName)
                .map(InventoryHistory::getEvidenceOriginalName)
                .filter(s -> s != null && !s.isBlank());
    }

    /**
     * Write one history entry.
     * Called internally by adjust(), reserve(), release(), commit().
     */
    public void writeHistory(String inventoryId, String productId, int delta,
                            int previousQty, int newQty,
                            String actorName, String actorUserId,
                            String reason, String operationType) {
        InventoryHistory entry = InventoryHistory.builder()
                .inventoryId(inventoryId)
                .productId(productId)
                .delta(delta)
                .previousQuantity(previousQty)
                .newQuantity(newQty)
                .actorName(actorName)
                .actorUserId(actorUserId)
                .reason(reason)
                .operationType(operationType)
                .createdAt(Instant.now())
                .build();
        historyRepository.save(entry);
        log.info("[InventoryHistory] {} | productId={} | delta={} | {}→{} | actor={}",
                operationType, productId, delta, previousQty, newQty, actorName);
    }

    /**
     * Write a history entry that also captures the controlled-vocabulary
     * reason code AND a piece of evidence (Excel file).
     */
    public void writeHistoryWithEvidence(String inventoryId, String productId, int delta,
                                         int previousQty, int newQty,
                                         String actorName, String actorUserId,
                                         String reason, String reasonCode, String operationType,
                                         EvidenceStorageService.StoredFile evidence) {
        InventoryHistory entry = InventoryHistory.builder()
                .inventoryId(inventoryId)
                .productId(productId)
                .delta(delta)
                .previousQuantity(previousQty)
                .newQuantity(newQty)
                .actorName(actorName)
                .actorUserId(actorUserId)
                .reason(reason)
                .reasonCode(reasonCode)
                .evidenceOriginalName(evidence != null ? evidence.originalName() : null)
                .evidenceFileName(evidence != null ? evidence.storedFileName() : null)
                .evidenceUrl(evidence != null ? evidence.publicUrl() : null)
                .evidenceSize(evidence != null ? evidence.size() : null)
                .operationType(operationType)
                .createdAt(Instant.now())
                .build();
        historyRepository.save(entry);
        log.info("[InventoryHistory] {} | productId={} | delta={} | {}→{} | reasonCode={} | file={} | actor={}",
                operationType, productId, delta, previousQty, newQty, reasonCode,
                evidence != null ? evidence.originalName() : null, actorName);
    }

    private PageResponse<InventoryHistoryResponse> buildHistoryPageResponse(
            Page<InventoryHistory> historyPage, Pageable pageable) {
        List<InventoryHistoryResponse> items = historyPage.getContent().stream()
                .map(this::toHistoryResponse)
                .collect(Collectors.toList());
        return PageResponse.<InventoryHistoryResponse>builder()
                .items(items)
                .page(pageable.getPageNumber())
                .size(pageable.getPageSize())
                .totalElements(historyPage.getTotalElements())
                .totalPages(historyPage.getTotalPages())
                .build();
    }

    private InventoryHistoryResponse toHistoryResponse(InventoryHistory h) {
        return InventoryHistoryResponse.builder()
                .id(h.getId())
                .inventoryId(h.getInventoryId())
                .productId(h.getProductId())
                .delta(h.getDelta())
                .previousQuantity(h.getPreviousQuantity())
                .newQuantity(h.getNewQuantity())
                .actorName(h.getActorName())
                .actorUserId(h.getActorUserId())
                .reason(h.getReason())
                .reasonCode(h.getReasonCode())
                .evidenceOriginalName(h.getEvidenceOriginalName())
                .evidenceFileName(h.getEvidenceFileName())
                .evidenceUrl(h.getEvidenceUrl())
                .evidenceSize(h.getEvidenceSize())
                .operationType(h.getOperationType())
                .createdAt(h.getCreatedAt())
                .build();
    }
}
