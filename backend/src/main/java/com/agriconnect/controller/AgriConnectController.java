package com.agriconnect.controller;

import com.agriconnect.dto.AgriConnectDtos.*;
import com.agriconnect.entity.CatalogOrderEntities.*;
import com.agriconnect.entity.CoreActorEntities.FarmerProfileEntity;
import com.agriconnect.entity.LogisticsMarketEntities.*;
import com.agriconnect.service.MarketplaceAndAuthService;
import com.agriconnect.service.OrderLogisticsTraceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AgriConnectController {
    private final MarketplaceAndAuthService marketService;
    private final OrderLogisticsTraceService supplyService;

    public AgriConnectController(MarketplaceAndAuthService marketService, OrderLogisticsTraceService supplyService) {
        this.marketService = marketService;
        this.supplyService = supplyService;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("success", true, "status", "UP", "service", "AGRICONNECT Enterprise Smart Agriculture & Supply Chain API");
    }

    @PostMapping("/auth/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(201).body(ApiResponse.ok("Registered", marketService.register(req)));
    }

    @PostMapping("/auth/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok("Authenticated", marketService.login(req));
    }

    @GetMapping("/auth/me")
    public ApiResponse<UserDto> me(Authentication auth) {
        return ApiResponse.ok(marketService.me(auth.getName()));
    }

    // Marketplace & Hyperlocal Geo Discovery
    @GetMapping("/marketplace/categories")
    public ApiResponse<List<ProductCategoryEntity>> categories() {
        return ApiResponse.ok(marketService.listCategories());
    }

    @GetMapping("/marketplace/nearby")
    public ApiResponse<List<Map<String, Object>>> nearbyProducts(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) Double maxKm,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean organicOnly,
            @RequestParam(required = false) String q) {
        return ApiResponse.ok(marketService.discoverMarketplace(lat, lng, maxKm, categoryId, organicOnly, q));
    }

    @GetMapping("/marketplace/warehouses")
    public ApiResponse<List<Map<String, Object>>> nearbyWarehouses(@RequestParam(required = false) Double lat,
                                                                   @RequestParam(required = false) Double lng) {
        return ApiResponse.ok(marketService.listWarehousesNearby(lat, lng));
    }

    @PostMapping("/farmer/products")
    @PreAuthorize("hasAnyRole('FARMER','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<ProductEntity>> createProduct(Authentication auth, @Valid @RequestBody ProductCreateRequest req) {
        return ResponseEntity.status(201).body(ApiResponse.ok("Product listed", marketService.createProduct(auth.getName(), req)));
    }

    @GetMapping("/admin/farmers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','WAREHOUSE_MANAGER')")
    public ApiResponse<List<Map<String, Object>>> listFarmers() {
        return ApiResponse.ok(marketService.listFarmers());
    }

    @PatchMapping("/admin/farmers/{farmerUserId}/verify")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<FarmerProfileEntity> verifyFarmer(Authentication auth, @PathVariable Long farmerUserId,
                                                         @RequestParam String status) {
        return ApiResponse.ok("Farmer verification updated", marketService.verifyFarmer(auth.getName(), farmerUserId, status));
    }

    // Orders & Sandbox Idempotent Payments
    @PostMapping("/orders/checkout")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkout(Authentication auth, @Valid @RequestBody CheckoutRequest req) {
        return ResponseEntity.status(201).body(ApiResponse.ok("Order placed with inventory lock", supplyService.checkout(auth.getName(), req)));
    }

    @GetMapping("/orders")
    public ApiResponse<List<Map<String, Object>>> listOrders(Authentication auth) {
        return ApiResponse.ok(supplyService.listOrders(auth.getName()));
    }

    @PostMapping("/payments")
    public ApiResponse<Map<String, Object>> pay(Authentication auth, @Valid @RequestBody PaymentRequest req) {
        return ApiResponse.ok("Payment processed", supplyService.processSandboxPayment(auth.getName(), req));
    }

    // Logistics & Warehouse
    @PatchMapping("/deliveries/{assignmentId}/status")
    @PreAuthorize("hasAnyRole('DELIVERY_PARTNER','WAREHOUSE_MANAGER','SUPER_ADMIN')")
    public ApiResponse<DeliveryAssignmentEntity> updateDelivery(Authentication auth, @PathVariable Long assignmentId,
                                                                @Valid @RequestBody DeliveryStatusUpdateRequest req) {
        return ApiResponse.ok("Delivery status updated", supplyService.updateDeliveryStatus(auth.getName(), assignmentId, req));
    }

    @PostMapping("/warehouse/movements")
    @PreAuthorize("hasAnyRole('WAREHOUSE_MANAGER','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<InventoryMovementEntity>> stockMovement(Authentication auth, @Valid @RequestBody StockMovementRequest req) {
        return ResponseEntity.status(201).body(ApiResponse.ok("Stock updated", supplyService.recordStockMovement(auth.getName(), req)));
    }

    @GetMapping("/warehouse/batches")
    public ApiResponse<List<ProductBatchEntity>> batches() {
        return ApiResponse.ok(supplyService.listBatches());
    }

    @GetMapping("/warehouse/movements")
    public ApiResponse<List<InventoryMovementEntity>> movements() {
        return ApiResponse.ok(supplyService.listMovements());
    }

    // QR Traceability & Market Intelligence
    @GetMapping("/traceability/scan/{qrToken}")
    public ApiResponse<Map<String, Object>> scanQr(@PathVariable String qrToken) {
        return ApiResponse.ok(supplyService.scanQrTraceability(qrToken));
    }

    @GetMapping("/market-prices")
    public ApiResponse<Map<String, Object>> marketPrices() {
        return ApiResponse.ok(supplyService.getMarketPrices());
    }

    @GetMapping("/analytics/dashboard")
    public ApiResponse<AnalyticsDashboardDto> analytics() {
        return ApiResponse.ok(supplyService.getAnalytics());
    }

    @GetMapping("/notifications")
    public ApiResponse<List<NotificationEntity>> notifications(Authentication auth) {
        return ApiResponse.ok(supplyService.listNotifications(auth.getName()));
    }

    @GetMapping("/admin/audit-logs")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<List<AuditLogEntity>> audits() {
        return ApiResponse.ok(supplyService.listAudits());
    }
}
