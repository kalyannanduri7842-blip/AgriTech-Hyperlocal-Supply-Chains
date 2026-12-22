package com.agriconnect.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

public final class CatalogOrderEntities {
    private CatalogOrderEntities() {}

    @Entity @Table(name = "product_categories")
    public static class ProductCategoryEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(nullable = false, unique = true, length = 80) private String name;
        @Column(nullable = false, length = 255) private String description;
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    @Entity @Table(name = "products")
    public static class ProductEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "farmer_user_id", nullable = false) private Long farmerUserId;
        @Column(name = "farm_id", nullable = false) private Long farmId;
        @Column(name = "category_id", nullable = false) private Long categoryId;
        @Column(nullable = false, length = 160) private String name;
        @Column(length = 512) private String description;
        @Column(name = "unit_name", nullable = false, length = 30) private String unitName = "kg";
        @Column(name = "retail_price", nullable = false, precision = 10, scale = 2) private BigDecimal retailPrice;
        @Column(name = "wholesale_price", nullable = false, precision = 10, scale = 2) private BigDecimal wholesalePrice;
        @Column(name = "min_order_qty", nullable = false) private Integer minOrderQty = 1;
        @Column(name = "min_wholesale_qty", nullable = false) private Integer minWholesaleQty = 20;
        @Column(name = "quality_grade", nullable = false, length = 30) private String qualityGrade = "GRADE_A";
        @Column(name = "organic_flag", nullable = false) private Boolean organicFlag = false;
        @Column(name = "harvest_date", nullable = false, length = 20) private String harvestDate;
        @Column(nullable = false) private Boolean approved = true;
        @Column(nullable = false) private Boolean available = true;
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getFarmerUserId() { return farmerUserId; }
        public void setFarmerUserId(Long farmerUserId) { this.farmerUserId = farmerUserId; }
        public Long getFarmId() { return farmId; }
        public void setFarmId(Long farmId) { this.farmId = farmId; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getUnitName() { return unitName; }
        public void setUnitName(String unitName) { this.unitName = unitName; }
        public BigDecimal getRetailPrice() { return retailPrice; }
        public void setRetailPrice(BigDecimal retailPrice) { this.retailPrice = retailPrice; }
        public BigDecimal getWholesalePrice() { return wholesalePrice; }
        public void setWholesalePrice(BigDecimal wholesalePrice) { this.wholesalePrice = wholesalePrice; }
        public Integer getMinOrderQty() { return minOrderQty; }
        public void setMinOrderQty(Integer minOrderQty) { this.minOrderQty = minOrderQty; }
        public Integer getMinWholesaleQty() { return minWholesaleQty; }
        public void setMinWholesaleQty(Integer minWholesaleQty) { this.minWholesaleQty = minWholesaleQty; }
        public String getQualityGrade() { return qualityGrade; }
        public void setQualityGrade(String qualityGrade) { this.qualityGrade = qualityGrade; }
        public Boolean getOrganicFlag() { return organicFlag; }
        public void setOrganicFlag(Boolean organicFlag) { this.organicFlag = organicFlag; }
        public String getHarvestDate() { return harvestDate; }
        public void setHarvestDate(String harvestDate) { this.harvestDate = harvestDate; }
        public Boolean getApproved() { return approved; }
        public void setApproved(Boolean approved) { this.approved = approved; }
        public Boolean getAvailable() { return available; }
        public void setAvailable(Boolean available) { this.available = available; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }

    @Entity @Table(name = "warehouses")
    public static class WarehouseEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(nullable = false, length = 140) private String name;
        @Column(nullable = false, unique = true, length = 40) private String code;
        @Column(nullable = false, length = 80) private String city;
        @Column(nullable = false) private Double latitude;
        @Column(nullable = false) private Double longitude;
        @Column(name = "capacity_kg", nullable = false) private Integer capacityKg = 50000;
        @Column(name = "manager_user_id") private Long managerUserId;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public Double getLatitude() { return latitude; }
        public void setLatitude(Double latitude) { this.latitude = latitude; }
        public Double getLongitude() { return longitude; }
        public void setLongitude(Double longitude) { this.longitude = longitude; }
        public Integer getCapacityKg() { return capacityKg; }
        public void setCapacityKg(Integer capacityKg) { this.capacityKg = capacityKg; }
        public Long getManagerUserId() { return managerUserId; }
        public void setManagerUserId(Long managerUserId) { this.managerUserId = managerUserId; }
    }

    @Entity @Table(name = "product_batches")
    public static class ProductBatchEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "batch_code", nullable = false, unique = true, length = 60) private String batchCode;
        @Column(name = "product_id", nullable = false) private Long productId;
        @Column(name = "warehouse_id", nullable = false) private Long warehouseId;
        @Column(name = "harvest_date", nullable = false, length = 20) private String harvestDate;
        @Column(name = "packaged_date", nullable = false, length = 20) private String packagedDate;
        @Column(name = "quantity_kg", nullable = false) private Double quantityKg;
        @Column(name = "qr_token", nullable = false, unique = true, length = 128) private String qrToken;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getBatchCode() { return batchCode; }
        public void setBatchCode(String batchCode) { this.batchCode = batchCode; }
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Long getWarehouseId() { return warehouseId; }
        public void setWarehouseId(Long warehouseId) { this.warehouseId = warehouseId; }
        public String getHarvestDate() { return harvestDate; }
        public void setHarvestDate(String harvestDate) { this.harvestDate = harvestDate; }
        public String getPackagedDate() { return packagedDate; }
        public void setPackagedDate(String packagedDate) { this.packagedDate = packagedDate; }
        public Double getQuantityKg() { return quantityKg; }
        public void setQuantityKg(Double quantityKg) { this.quantityKg = quantityKg; }
        public String getQrToken() { return qrToken; }
        public void setQrToken(String qrToken) { this.qrToken = qrToken; }
    }

    @Entity @Table(name = "product_quality_records")
    public static class ProductQualityRecordEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "batch_id", nullable = false) private Long batchId;
        @Column(nullable = false, length = 30) private String grade;
        @Column(name = "inspection_status", nullable = false, length = 40) private String inspectionStatus = "SELF_DECLARED";
        @Column(name = "inspector_notes", nullable = false, length = 255) private String inspectorNotes;
        @Column(name = "recorded_at", nullable = false) private Instant recordedAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getBatchId() { return batchId; }
        public void setBatchId(Long batchId) { this.batchId = batchId; }
        public String getGrade() { return grade; }
        public void setGrade(String grade) { this.grade = grade; }
        public String getInspectionStatus() { return inspectionStatus; }
        public void setInspectionStatus(String inspectionStatus) { this.inspectionStatus = inspectionStatus; }
        public String getInspectorNotes() { return inspectorNotes; }
        public void setInspectorNotes(String inspectorNotes) { this.inspectorNotes = inspectorNotes; }
        public Instant getRecordedAt() { return recordedAt; }
        public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
    }

    @Entity @Table(name = "inventory")
    public static class InventoryEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "product_id", nullable = false, unique = true) private Long productId;
        @Column(name = "available_qty", nullable = false) private Integer availableQty;
        @Column(name = "reserved_qty", nullable = false) private Integer reservedQty = 0;
        @Column(name = "low_stock_threshold", nullable = false) private Integer lowStockThreshold = 25;
        @Version @Column(nullable = false) private Long version = 0L;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getAvailableQty() { return availableQty; }
        public void setAvailableQty(Integer availableQty) { this.availableQty = availableQty; }
        public Integer getReservedQty() { return reservedQty; }
        public void setReservedQty(Integer reservedQty) { this.reservedQty = reservedQty; }
        public Integer getLowStockThreshold() { return lowStockThreshold; }
        public void setLowStockThreshold(Integer lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
        public Long getVersion() { return version; }
        public void setVersion(Long version) { this.version = version; }
    }

    @Entity @Table(name = "inventory_movements")
    public static class InventoryMovementEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "warehouse_id", nullable = false) private Long warehouseId;
        @Column(name = "product_id", nullable = false) private Long productId;
        @Column(name = "movement_type", nullable = false, length = 30) private String movementType;
        @Column(name = "quantity_delta", nullable = false) private Double quantityDelta;
        @Column(name = "reference_note", nullable = false, length = 255) private String referenceNote;
        @Column(name = "moved_at", nullable = false) private Instant movedAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getWarehouseId() { return warehouseId; }
        public void setWarehouseId(Long warehouseId) { this.warehouseId = warehouseId; }
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public String getMovementType() { return movementType; }
        public void setMovementType(String movementType) { this.movementType = movementType; }
        public Double getQuantityDelta() { return quantityDelta; }
        public void setQuantityDelta(Double quantityDelta) { this.quantityDelta = quantityDelta; }
        public String getReferenceNote() { return referenceNote; }
        public void setReferenceNote(String referenceNote) { this.referenceNote = referenceNote; }
        public Instant getMovedAt() { return movedAt; }
        public void setMovedAt(Instant movedAt) { this.movedAt = movedAt; }
    }

    @Entity @Table(name = "orders")
    public static class OrderEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "order_number", nullable = false, unique = true, length = 40) private String orderNumber;
        @Column(name = "buyer_user_id", nullable = false) private Long buyerUserId;
        @Column(name = "order_type", nullable = false, length = 30) private String orderType = "RETAIL";
        @Column(nullable = false, length = 40) private String status = "PENDING";
        @Column(name = "subtotal_amount", nullable = false, precision = 12, scale = 2) private BigDecimal subtotalAmount;
        @Column(name = "commission_amount", nullable = false, precision = 12, scale = 2) private BigDecimal commissionAmount;
        @Column(name = "total_amount", nullable = false, precision = 12, scale = 2) private BigDecimal totalAmount;
        @Column(name = "delivery_city", nullable = false, length = 120) private String deliveryCity;
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
        public Long getBuyerUserId() { return buyerUserId; }
        public void setBuyerUserId(Long buyerUserId) { this.buyerUserId = buyerUserId; }
        public String getOrderType() { return orderType; }
        public void setOrderType(String orderType) { this.orderType = orderType; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public BigDecimal getSubtotalAmount() { return subtotalAmount; }
        public void setSubtotalAmount(BigDecimal subtotalAmount) { this.subtotalAmount = subtotalAmount; }
        public BigDecimal getCommissionAmount() { return commissionAmount; }
        public void setCommissionAmount(BigDecimal commissionAmount) { this.commissionAmount = commissionAmount; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        public String getDeliveryCity() { return deliveryCity; }
        public void setDeliveryCity(String deliveryCity) { this.deliveryCity = deliveryCity; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }

    @Entity @Table(name = "order_items")
    public static class OrderItemEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "order_id", nullable = false) private Long orderId;
        @Column(name = "product_id", nullable = false) private Long productId;
        @Column(name = "farmer_user_id", nullable = false) private Long farmerUserId;
        @Column(nullable = false) private Integer quantity;
        @Column(name = "unit_price", nullable = false, precision = 10, scale = 2) private BigDecimal unitPrice;
        @Column(name = "line_total", nullable = false, precision = 12, scale = 2) private BigDecimal lineTotal;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Long getFarmerUserId() { return farmerUserId; }
        public void setFarmerUserId(Long farmerUserId) { this.farmerUserId = farmerUserId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public BigDecimal getLineTotal() { return lineTotal; }
        public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
    }

    @Entity @Table(name = "order_allocations")
    public static class OrderAllocationEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "order_id", nullable = false) private Long orderId;
        @Column(name = "farmer_user_id", nullable = false) private Long farmerUserId;
        @Column(name = "warehouse_id") private Long warehouseId;
        @Column(name = "allocated_amount", nullable = false, precision = 12, scale = 2) private BigDecimal allocatedAmount;
        @Column(name = "settlement_status", nullable = false, length = 30) private String settlementStatus = "PENDING";

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        public Long getFarmerUserId() { return farmerUserId; }
        public void setFarmerUserId(Long farmerUserId) { this.farmerUserId = farmerUserId; }
        public Long getWarehouseId() { return warehouseId; }
        public void setWarehouseId(Long warehouseId) { this.warehouseId = warehouseId; }
        public BigDecimal getAllocatedAmount() { return allocatedAmount; }
        public void setAllocatedAmount(BigDecimal allocatedAmount) { this.allocatedAmount = allocatedAmount; }
        public String getSettlementStatus() { return settlementStatus; }
        public void setSettlementStatus(String settlementStatus) { this.settlementStatus = settlementStatus; }
    }

    @Entity @Table(name = "payments")
    public static class PaymentEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "order_id", nullable = false) private Long orderId;
        @Column(name = "idempotency_key", nullable = false, unique = true, length = 128) private String idempotencyKey;
        @Column(name = "transaction_ref", nullable = false, unique = true, length = 80) private String transactionRef;
        @Column(name = "payment_method", nullable = false, length = 40) private String paymentMethod;
        @Column(nullable = false, precision = 12, scale = 2) private BigDecimal amount;
        @Column(nullable = false, length = 30) private String status;
        @Column(name = "paid_at", nullable = false) private Instant paidAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        public String getIdempotencyKey() { return idempotencyKey; }
        public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
        public String getTransactionRef() { return transactionRef; }
        public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Instant getPaidAt() { return paidAt; }
        public void setPaidAt(Instant paidAt) { this.paidAt = paidAt; }
    }

    @Entity @Table(name = "invoices")
    public static class InvoiceEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "order_id", nullable = false, unique = true) private Long orderId;
        @Column(name = "invoice_number", nullable = false, unique = true, length = 50) private String invoiceNumber;
        @Column(name = "total_amount", nullable = false, precision = 12, scale = 2) private BigDecimal totalAmount;
        @Column(name = "issued_at", nullable = false) private Instant issuedAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        public String getInvoiceNumber() { return invoiceNumber; }
        public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        public Instant getIssuedAt() { return issuedAt; }
        public void setIssuedAt(Instant issuedAt) { this.issuedAt = issuedAt; }
    }
}
