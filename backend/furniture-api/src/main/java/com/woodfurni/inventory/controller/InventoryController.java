package com.woodfurni.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.woodfurni.auth.model.User;
import com.woodfurni.auth.repository.UserRepository;
import com.woodfurni.common.ApiResponse;
import com.woodfurni.common.PageResponse;
import com.woodfurni.inventory.dto.InventoryAdjustRequest;
import com.woodfurni.inventory.dto.InventoryHistoryResponse;
import com.woodfurni.inventory.dto.InventoryResponse;
import com.woodfurni.inventory.enums.AdjustmentReason;
import com.woodfurni.inventory.enums.PrintSlipType;
import com.woodfurni.inventory.service.EvidenceStorageService;
import com.woodfurni.inventory.service.InventoryService;
import com.woodfurni.inventory.service.PrintSlipTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Inventory", description = "Stock and inventory management")
@SecurityRequirement(name = "bearerAuth")
public class InventoryController {

    private final InventoryService inventoryService;
    private final UserRepository userRepository;
    private final EvidenceStorageService evidenceStorageService;
    private final PrintSlipTemplateService printSlipTemplateService;
    private final ObjectMapper objectMapper;

    @GetMapping
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Operation(summary = "List all inventory records",
               description = "Returns paginated inventory with product name and SKU. WAREHOUSE and ADMIN only.")
    public ResponseEntity<ApiResponse<PageResponse<InventoryResponse>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<InventoryResponse> result = inventoryService.getAll(page, size);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Operation(summary = "List low-stock items",
               description = "Returns products where quantityOnHand <= lowStockThreshold (default 5).")
    public ResponseEntity<ApiResponse<PageResponse<InventoryResponse>>> getLowStock(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<InventoryResponse> result = inventoryService.getLowStock(page, size);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{productId}")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Operation(summary = "Get inventory for a specific product")
    public ResponseEntity<ApiResponse<InventoryResponse>> getByProductId(
            @PathVariable String productId) {
        InventoryResponse result = inventoryService.getByProductId(productId);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PatchMapping("/{productId}/adjust")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Operation(summary = "Manual stock adjustment",
               description = "Adjust stock quantity (positive delta = restock, negative = deduction/damage). " +
                       "Prevents quantityOnHand from going negative. Writes an audit entry with reason code and Excel evidence. " +
                       "Requires multipart/form-data with: reasonCode, delta, note (optional), evidence (REQUIRED .xlsx/.xls ≤10MB).")
    public ResponseEntity<ApiResponse<InventoryResponse>> adjust(
            @PathVariable String productId,
            @RequestParam("reasonCode") String reasonCode,
            @RequestParam("delta") Integer delta,
            @RequestParam(value = "note", required = false) String note,
            @RequestParam("evidence") MultipartFile evidence,
            @RequestParam(value = "keepReason", required = false) String keepReason,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (reasonCode == null || reasonCode.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("reasonCode là bắt buộc. Các giá trị hợp lệ: " +
                            java.util.Arrays.toString(AdjustmentReason.values())));
        }
        AdjustmentReason reason = AdjustmentReason.fromCode(reasonCode);
        if (reason == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Giá trị reasonCode không hợp lệ. Các giá trị hợp lệ: " +
                            java.util.Arrays.toString(AdjustmentReason.values())));
        }

        InventoryAdjustRequest request = InventoryAdjustRequest.builder()
                .reasonCode(reason)
                .delta(delta)
                .note(note)
                .build();

        String actorName = resolveActorName(userDetails);
        String actorUserId = userDetails != null ? userDetails.getUsername() : "unknown";
        InventoryResponse result = inventoryService.adjust(
                productId, request, evidence, actorName, actorUserId);
        return ResponseEntity.ok(ApiResponse.success("Đã điều chỉnh tồn kho", result));
    }

    // ── Evidence download endpoints ────────────────────────────────────────
    // Two URL patterns are supported for backward compatibility:
    //   1. /evidence/{gridFsId}          — new format (ObjectId string)
    //   2. /evidence/{yearMonth}/{file} — legacy format (yyyy-MM/uuid.xlsx)
    //
    // New uploads use format 1. Old history records (uploaded before the
    // GridFS migration) use format 2 and may return 404 if the file was lost
    // after a Render redeploy (ephemeral disk). Users must re-upload those.

    /**
     * NEW FORMAT: Download evidence by GridFS ObjectId.
     * URL: GET /api/inventory/evidence/{gridFsId}
     */
    @GetMapping("/evidence/{id}")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Operation(summary = "Download inventory adjustment evidence file (new format)",
               description = "Serves the Excel evidence file stored in MongoDB GridFS.")
    public ResponseEntity<Resource> downloadEvidence(@PathVariable String id) {
        return serveEvidence(id, null, null);
    }

    /**
     * LEGACY FORMAT: Download evidence by yearMonth/storedFileName.
     * URL: GET /api/inventory/evidence/{yearMonth}/{filename:.+}
     *
     * Resolves the file from GridFS by its stored filename (the UUID that was
     * also used for the old local-disk layout). If the file is genuinely gone
     * (uploaded before the GridFS migration and lost with Render's ephemeral
     * /tmp disk), returns 404 with a clear, actionable message.
     */
    @GetMapping("/evidence/{yearMonth}/{filename:.+}")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Operation(summary = "Download inventory adjustment evidence file (legacy format)",
               description = "Legacy endpoint for evidence files stored before the GridFS migration.")
    public ResponseEntity<Resource> downloadEvidenceLegacy(
            @PathVariable String yearMonth,
            @PathVariable String filename) {
        return serveEvidence(null, yearMonth, filename);
    }

    private ResponseEntity<Resource> serveEvidence(String id, String yearMonth, String filename) {
        EvidenceStorageService.DownloadedFile downloaded;

        if (id != null) {
            // ── New format: /evidence/{gridFsId} ──────────────────────────
            String publicPath = "/api/v1/inventory/evidence/" + id;
            downloaded = evidenceStorageService.resolve(publicPath);
            if (downloaded == null) {
                log.warn("[downloadEvidence] File not found in GridFS for id={}", id);
                return evidenceNotFound(filename);
            }
        } else {
            // ── Legacy format: /evidence/{yearMonth}/{filename} ───────────
            // The file may still exist in GridFS under the same stored filename
            // (it was migrated), so try to resolve it before giving up.
            downloaded = evidenceStorageService.downloadByStoredName(filename);
            if (downloaded == null) {
                log.warn("[downloadEvidence] Legacy evidence '{}' is gone — it was stored on " +
                        "Render's ephemeral /tmp and was lost during a redeploy before the " +
                        "GridFS migration. The admin must re-upload the evidence file.",
                        filename);
                return evidenceNotFound(filename);
            }
            log.info("[downloadEvidence] Recovered legacy evidence '{}' from GridFS", filename);
        }

        String originalName = downloaded.originalName();
        if (originalName == null || originalName.isBlank()) {
            originalName = "minh-chung.xlsx";
        }

        // Sanitise for Content-Disposition header (ASCII fallback for non-ASCII).
        String safeAscii = originalName.replaceAll("[^\\x20-\\x7E]", "_");
        String contentDisposition =
                "attachment; filename=\"" + safeAscii + "\"; "
              + "filename*=UTF-8''" + java.net.URLEncoder.encode(originalName, java.nio.charset.StandardCharsets.UTF_8);

        // Pick content type by extension.
        String lower = originalName.toLowerCase();
        MediaType contentType = lower.endsWith(".xls")
                ? MediaType.parseMediaType("application/vnd.ms-excel")
                : MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        // Wrap the byte[] from GridFSBucket in a Spring ByteArrayResource.
        org.springframework.core.io.ByteArrayResource resource =
                new org.springframework.core.io.ByteArrayResource(downloaded.content());

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .body(resource);
    }

    /**
     * Build a 404 response that carries an actionable message instead of an
     * empty body. The frontend downloads this as a blob, so it parses the JSON
     * and surfaces {@code message} to the admin in a toast.
     */
    private ResponseEntity<Resource> evidenceNotFound(String filename) {
        String name = (filename == null || filename.isBlank()) ? "file minh chứng" : filename;
        ApiResponse<Void> body = ApiResponse.error(
                "File minh chứng '" + name + "' không còn tồn tại trên server. "
              + "File này đã bị mất khi Render redeploy (lưu trên ổ /tmp tạm). "
              + "Vui lòng upload lại file Excel khi điều chỉnh tồn kho.");
        byte[] json;
        try {
            json = objectMapper.writeValueAsBytes(body);
        } catch (Exception ex) {
            json = ("{\"success\":false,\"message\":\"File minh chứng không còn tồn tại trên server.\"}")
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }
        return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new org.springframework.core.io.ByteArrayResource(json));
    }

    /**
     * RE-UPLOAD evidence for a history record whose file was lost.
     *
     * URL: PATCH /api/v1/inventory/history/{historyId}/evidence
     * Body: multipart/form-data with field "evidence" (.xlsx / .xls, ≤10 MB).
     *
     * Some evidence files uploaded before the MongoDB GridFS migration lived on
     * Render's ephemeral /tmp disk and were wiped on the next redeploy → the
     * download endpoint returned 404. This endpoint lets the admin re-attach
     * the file to the SAME audit row (stock quantity is NOT changed).
     */
    @PatchMapping("/history/{historyId}/evidence")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Operation(summary = "Re-upload a lost inventory adjustment evidence file",
               description = "Attaches a re-uploaded Excel file to an existing inventory history record. "
                       + "Does not change stock quantity — only repairs the audit trail.")
    public ResponseEntity<ApiResponse<InventoryHistoryResponse>> reuploadEvidence(
            @PathVariable String historyId,
            @RequestParam("evidence") MultipartFile evidence) {
        if (evidence == null || evidence.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("File minh chứng là bắt buộc."));
        }
        InventoryHistoryResponse result = inventoryService.reuploadEvidence(historyId, evidence);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật file minh chứng", result));
    }

    // ── Print-slip template endpoints ──────────────────────────────────────
    //
    // "Phiếu in" là các file Excel template TRỐNG mà admin / warehouse staff
    // tải về để in ra giấy, điền thông tin bằng tay (mã SP, tên SP, số lượng,
    // giá thành, ghi chú), rồi upload lại làm file minh chứng trong luồng
    // điều chỉnh tồn kho (xem PATCH /inventory/{id}/adjust).
    //
    // Templates được sinh on-demand (không lưu GridFS) — mỗi lần gọi là 1
    // file .xlsx mới, rất nhẹ.

    /**
     * GET /api/v1/inventory/print-templates
     * Trả danh sách các loại phiếu in mà frontend có thể render.
     * Không yêu cầu auth đặc biệt — chỉ cần đăng nhập admin-app.
     */
    @GetMapping("/print-templates")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Operation(summary = "List available print-slip template types",
               description = "Returns the set of inventory adjustment slip types (nhập kho, xuất kho, hư hỏng, mất mát, trả lại, chênh lệch, thanh lý) that admin / warehouse staff can download as blank Excel templates.")
    public ResponseEntity<ApiResponse<java.util.List<PrintSlipTypeInfo>>> listPrintTemplates() {
        java.util.List<PrintSlipTypeInfo> types = new java.util.ArrayList<>();
        for (PrintSlipType type : PrintSlipType.values()) {
            types.add(new PrintSlipTypeInfo(type.name(), type.getDisplayName()));
        }
        return ResponseEntity.ok(ApiResponse.success(types));
    }

    /**
     * GET /api/v1/inventory/print-templates/{type}/download
     * Trả file Excel template trống cho loại phiếu đã chọn.
     * Tên file: {fileNamePrefix}-{yyyy-MM-dd}.xlsx
     */
    @GetMapping("/print-templates/{type}/download")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Operation(summary = "Download a blank Excel template for a given slip type",
               description = "Generates an on-demand Excel (.xlsx) template with headers (STT|Mã SP|Tên SP|Số lượng|Giá thành|Ghi chú), 20 empty data rows, and signature lines. User prints it, fills it by hand, then uploads it as the 'evidence' file in a stock adjustment.")
    public ResponseEntity<Resource> downloadPrintTemplate(@PathVariable String type) {
        PrintSlipType slipType;
        try {
            slipType = PrintSlipType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }

        byte[] bytes = printSlipTemplateService.generateTemplate(slipType);

        // Build filename: Mau-phieu-nhap-kho-2026-09-21.xlsx
        String datePart = java.time.LocalDate.now().toString(); // ISO yyyy-MM-dd
        String filename = slipType.getFileNamePrefix() + "-" + datePart + ".xlsx";

        String safeAscii = filename.replaceAll("[^\\x20-\\x7E]", "_");
        String contentDisposition =
                "attachment; filename=\"" + safeAscii + "\"; "
              + "filename*=UTF-8''" + java.net.URLEncoder.encode(filename, java.nio.charset.StandardCharsets.UTF_8);

        org.springframework.core.io.ByteArrayResource resource =
                new org.springframework.core.io.ByteArrayResource(bytes);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .body(resource);
    }

    /** DTO trả về cho frontend khi list templates. */
    public record PrintSlipTypeInfo(String code, String displayName) {}

    @GetMapping("/{productId}/history")
    @PreAuthorize("hasAnyRole('WAREHOUSE', 'ADMIN')")
    @Operation(summary = "Get inventory adjustment history for a product",
               description = "Returns paginated audit trail of all stock changes for the product, newest first.")
    public ResponseEntity<ApiResponse<PageResponse<InventoryHistoryResponse>>> getHistory(
            @PathVariable String productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<InventoryHistoryResponse> result = inventoryService.getHistoryByProductId(productId, page, size);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * Build a human-readable actor name from Spring Security UserDetails.
     * Looks up the user in DB to get their fullName + email for display.
     * Falls back to username (userId) if DB lookup fails.
     */
    private String resolveActorName(UserDetails userDetails) {
        if (userDetails == null) return "Hệ thống";

        String userId = userDetails.getUsername(); // this is the userId (ObjectId string)
        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("");

        // Try to look up the user for fullName and email
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            String displayName = user.getFullName();
            String email = user.getEmail();
            // Format: "Lê Văn Kho (warehouse@woodfurni.vn) - WAREHOUSE"
            String label = (displayName != null && !displayName.isBlank())
                    ? displayName + " (" + email + ")"
                    : email;
            return label + " - " + role;
        }

        // Fallback: just show userId and role
        return userId + " - " + role;
    }
}
