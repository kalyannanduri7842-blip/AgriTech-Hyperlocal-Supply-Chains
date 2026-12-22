package com.agriconnect.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class AgriConnectDtos {
    private AgriConnectDtos() {}

    public record ApiResponse<T>(boolean success, String message, T data) {
        public static <T> ApiResponse<T> ok(String msg, T data) { return new ApiResponse<>(true, msg, data); }
        public static <T> ApiResponse<T> ok(T data) { return new ApiResponse<>(true, "OK", data); }
    }

    public record RegisterRequest(@NotBlank String fullName, @NotBlank @Email String email, @NotBlank @Size(min = 8) String password, @NotBlank String roleName, String farmOrBusinessName) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record UserDto(Long id, String fullName, String email, boolean active, List<String> roles) {}
    public record AuthResponse(String accessToken, UserDto user) {}

    public record ProductCreateRequest(@NotNull Long categoryId, @NotBlank String name, String description, @NotBlank String unitName,
                                       @NotNull @DecimalMin("1.0") BigDecimal retailPrice, @NotNull @DecimalMin("1.0") BigDecimal wholesalePrice,
                                       Integer availableQty, Boolean organicFlag, String harvestDate) {}

    public record OrderItemInput(@NotNull Long productId, @NotNull @Min(1) Integer quantity) {}
    public record CheckoutRequest(@NotEmpty List<OrderItemInput> items, @NotBlank String deliveryCity, String orderType) {}
    public record PaymentRequest(@NotNull Long orderId, @NotBlank String idempotencyKey, @NotBlank String paymentMethod) {}

    public record DeliveryStatusUpdateRequest(@NotBlank String status, String checkpointNote, String recipientName) {}
    public record StockMovementRequest(@NotNull Long warehouseId, @NotNull Long productId, @NotBlank String movementType, @NotNull Double quantityDelta, @NotBlank String referenceNote) {}

    public record AnalyticsDashboardDto(Map<String, Object> kpis, List<Map<String, Object>> categoryStats, List<Map<String, Object>> regionalDemand) {}
}
