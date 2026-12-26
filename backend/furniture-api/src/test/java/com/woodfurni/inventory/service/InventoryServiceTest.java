package com.woodfurni.inventory.service;

import com.woodfurni.catalog.product.repository.ProductRepository;
import com.woodfurni.inventory.exception.InsufficientStockException;
import com.woodfurni.inventory.model.Inventory;
import com.woodfurni.inventory.repository.InventoryRepository;
import com.woodfurni.notification.client.NotificationClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for InventoryService — stock lifecycle operations.
 *
 * Verifies atomic compare-and-swap semantics (no TOCTOU read-then-write):
 *   - TC-INV-01: reserve succeeds only when the atomic query guards availability
 *   - TC-INV-02: reserve rejects insufficient / missing stock without modifying
 *   - TC-INV-03: release uses atomic quantityReserved >= qty guard
 *   - TC-INV-04: commit atomically deducts both onHand and reserved
 *   - TC-INV-07: getLowStock compares against each product's lowStockThreshold
 */
@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock private InventoryRepository inventoryRepository;
    @Mock private ProductRepository productRepository;
    @Mock private MongoTemplate mongoTemplate;
    @Mock private NotificationClient notificationClient;

    @InjectMocks private InventoryService inventoryService;

    private static final String PRODUCT_ID = "prod-1";

    private Inventory inv(int onHand, int reserved) {
        return Inventory.builder()
                .id("inv-1")
                .productId(PRODUCT_ID)
                .quantityOnHand(onHand)
                .quantityReserved(reserved)
                .lowStockThreshold(5)
                .build();
    }

    // ============================================================
    // TC-INV-01 — reserve thành công (atomic guard)
    // ============================================================
    @Test
    @DisplayName("reserve(available=10, qty=2) - atomic findAndModify với điều kiện tồn khả dụng")
    void reserve_AvailableStock_Succeeds() {
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eq(Inventory.class)))
                .thenReturn(inv(10, 2));

        assertDoesNotThrow(() -> inventoryService.reserve(PRODUCT_ID, 2));

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);
        ArgumentCaptor<Update> updateCaptor = ArgumentCaptor.forClass(Update.class);
        verify(mongoTemplate).findAndModify(queryCaptor.capture(), updateCaptor.capture(), eq(Inventory.class));
        String queryJson = queryCaptor.getValue().getQueryObject().toJson();
        assertTrue(queryJson.contains("productId"), "query must filter by productId");
        assertTrue(queryJson.contains("$expr") && queryJson.contains("quantityOnHand")
                && queryJson.contains("quantityReserved"),
                "availability guard must be inside the atomic query: " + queryJson);
        assertTrue(updateCaptor.getValue().getUpdateObject().toJson().contains("quantityReserved"));
        // No pre-read: TOCTOU eliminated.
        verify(mongoTemplate, never()).findOne(any(Query.class), eq(Inventory.class));
        verify(notificationClient, never()).notifyLowStock(any(), any(), anyInt(), anyInt());
    }

    // ============================================================
    // TC-INV-02 — reserve vượt tồn kho (atomic query không match)
    // ============================================================
    @Test
    @DisplayName("reserve(available=1, qty=3) - atomic query không match, throw InsufficientStockException")
    void reserve_ExceedsAvailable_ThrowsAndNoModification() {
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eq(Inventory.class)))
                .thenReturn(null);
        // Only read AFTER failed atomic update, to report accurate remaining stock.
        when(mongoTemplate.findOne(any(Query.class), eq(Inventory.class)))
                .thenReturn(inv(1, 0));

        InsufficientStockException ex = assertThrows(
                InsufficientStockException.class,
                () -> inventoryService.reserve(PRODUCT_ID, 3)
        );
        assertNotNull(ex.getMessage());

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).findAndModify(queryCaptor.capture(), any(Update.class), eq(Inventory.class));
        assertTrue(queryCaptor.getValue().getQueryObject().toJson().contains("$expr"));
    }

    // ============================================================
    // TC-INV-02b — inventory record không tồn tại
    // ============================================================
    @Test
    @DisplayName("reserve khi inventory record chưa có - throw InsufficientStockException")
    void reserve_InventoryRecordMissing_ThrowsEntityNotFound() {
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eq(Inventory.class)))
                .thenReturn(null);
        when(mongoTemplate.findOne(any(Query.class), eq(Inventory.class)))
                .thenReturn(null);

        assertThrows(InsufficientStockException.class,
                () -> inventoryService.reserve(PRODUCT_ID, 1));
    }

    // ============================================================
    // TC-INV-03 — release đúng số lượng
    // ============================================================
    @Test
    @DisplayName("release(reserved=5, qty=2) - atomic query có quantityReserved >= 2")
    void release_ValidAmount_Succeeds() {
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eq(Inventory.class)))
                .thenReturn(inv(10, 3));

        assertDoesNotThrow(() -> inventoryService.release(PRODUCT_ID, 2));

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);
        ArgumentCaptor<Update> captor = ArgumentCaptor.forClass(Update.class);
        verify(mongoTemplate).findAndModify(queryCaptor.capture(), captor.capture(), eq(Inventory.class));
        assertTrue(queryCaptor.getValue().getQueryObject().toJson().contains("quantityReserved"));
        assertTrue(captor.getValue().getUpdateObject().toJson().contains("quantityReserved"));
        verify(mongoTemplate, never()).findOne(any(Query.class), eq(Inventory.class));
    }

    // ============================================================
    // TC-INV-03b — release khi không đủ reserved
    // ============================================================
    @Test
    @DisplayName("release(reserved=2, qty=5) - findAndModify trả null, throw InsufficientStockException")
    void release_ExceedsReserved_Throws() {
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eq(Inventory.class)))
                .thenReturn(null);

        InsufficientStockException ex = assertThrows(
                InsufficientStockException.class,
                () -> inventoryService.release(PRODUCT_ID, 5)
        );
        assertNotNull(ex.getMessage());
    }

    // ============================================================
    // TC-INV-04 — commit giảm cả onHand + reserved
    // ============================================================
    @Test
    @DisplayName("commit(qty=2) - Update chứa cả quantityOnHand và quantityReserved decrement")
    void commit_DeductsBothOnHandAndReserved() {
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eq(Inventory.class)))
                .thenReturn(inv(8, 0));

        assertDoesNotThrow(() -> inventoryService.commit(PRODUCT_ID, 2));

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);
        ArgumentCaptor<Update> captor = ArgumentCaptor.forClass(Update.class);
        verify(mongoTemplate).findAndModify(queryCaptor.capture(), captor.capture(), eq(Inventory.class));
        assertTrue(queryCaptor.getValue().getQueryObject().toJson().contains("quantityReserved"));
        String updateJson = captor.getValue().getUpdateObject().toJson();
        assertTrue(updateJson.contains("quantityOnHand"));
        assertTrue(updateJson.contains("quantityReserved"));
        verify(mongoTemplate, never()).findOne(any(Query.class), eq(Inventory.class));
    }

    @Test
    void commit_DoesNotRepublishDraftOrDiscontinuedProducts() {
        for (var status : List.of(
                com.woodfurni.catalog.product.enums.ProductStatus.DRAFT,
                com.woodfurni.catalog.product.enums.ProductStatus.DISCONTINUED)) {
            var product = com.woodfurni.catalog.product.model.Product.builder()
                    .id(PRODUCT_ID).status(status).build();
            when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
            when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eq(Inventory.class)))
                    .thenReturn(inv(8, 0), inv(0, 0));

            inventoryService.commit(PRODUCT_ID, 1);
            assertEquals(status, product.getStatus());
            inventoryService.commit(PRODUCT_ID, 1);
            assertEquals(status, product.getStatus());
        }
        verify(productRepository, never()).save(any());
    }

    // ============================================================
    // TC-INV-04b — commit khi không đủ reserved
    // ============================================================
    @Test
    @DisplayName("commit khi reserved < qty - findAndModify trả null, throw InsufficientStockException")
    void commit_InsufficientReserved_Throws() {
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eq(Inventory.class)))
                .thenReturn(null);

        InsufficientStockException ex = assertThrows(
                InsufficientStockException.class,
                () -> inventoryService.commit(PRODUCT_ID, 10)
        );
        assertNotNull(ex.getMessage());
    }

    // ============================================================
    // TC-INV-05 — input validation
    // ============================================================
    @Test
    @DisplayName("reserve/release/commit với qty <= 0 - throw IllegalArgumentException")
    void operations_NonPositiveQty_Rejected() {
        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.reserve(PRODUCT_ID, 0));
        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.reserve(PRODUCT_ID, -1));
        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.release(PRODUCT_ID, 0));
        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.release(PRODUCT_ID, -1));
        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.commit(PRODUCT_ID, 0));
        assertThrows(IllegalArgumentException.class,
                () -> inventoryService.commit(PRODUCT_ID, -1));
    }

    // ============================================================
    // TC-INV-06 — getAvailable
    // ============================================================
    @Test
    @DisplayName("getAvailable(onHand=10, reserved=3) = 7")
    void getAvailable_ComputesDifference() {
        when(inventoryRepository.findByProductId(PRODUCT_ID))
                .thenReturn(Optional.of(inv(10, 3)));

        int available = inventoryService.getAvailable(PRODUCT_ID);
        assertEquals(7, available);
    }

    // ============================================================
    // TC-INV-07 — getLowStock dùng ngưỡng của từng sản phẩm
    // ============================================================
    @Test
    @DisplayName("getLowStock so sánh quantityOnHand với lowStockThreshold riêng, không hardcode 5")
    void getLowStock_UsesPerProductThreshold() {
        when(mongoTemplate.find(any(Query.class), eq(Inventory.class)))
                .thenReturn(List.of());
        when(mongoTemplate.count(any(Query.class), eq(Inventory.class)))
                .thenReturn(0L);

        assertDoesNotThrow(() -> inventoryService.getLowStock(0, 20));

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).find(queryCaptor.capture(), eq(Inventory.class));
        String queryJson = queryCaptor.getValue().getQueryObject().toJson();
        assertTrue(queryJson.contains("$expr"), "must use $expr for per-doc threshold: " + queryJson);
        assertTrue(queryJson.contains("lowStockThreshold"), "must reference lowStockThreshold: " + queryJson);
        assertFalse(queryJson.contains("\"quantityOnHand\" : 5"),
                "must not hardcode threshold 5: " + queryJson);
    }
}
