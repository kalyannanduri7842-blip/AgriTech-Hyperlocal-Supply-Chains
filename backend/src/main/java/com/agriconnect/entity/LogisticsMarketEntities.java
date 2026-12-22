package com.agriconnect.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

public final class LogisticsMarketEntities {
    private LogisticsMarketEntities() {}

    @Entity @Table(name = "delivery_assignments")
    public static class DeliveryAssignmentEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "order_id", nullable = false, unique = true) private Long orderId;
        @Column(name = "delivery_partner_id") private Long deliveryPartnerId;
        @Column(name = "pickup_warehouse_id") private Long pickupWarehouseId;
        @Column(name = "route_summary", nullable = false, length = 255) private String routeSummary;
        @Column(name = "transport_cost", nullable = false, precision = 10, scale = 2) private BigDecimal transportCost = new BigDecimal("60.00");
        @Column(nullable = false, length = 40) private String status = "ASSIGNED";
        @Column(name = "assigned_at", nullable = false) private Instant assignedAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        public Long getDeliveryPartnerId() { return deliveryPartnerId; }
        public void setDeliveryPartnerId(Long deliveryPartnerId) { this.deliveryPartnerId = deliveryPartnerId; }
        public Long getPickupWarehouseId() { return pickupWarehouseId; }
        public void setPickupWarehouseId(Long pickupWarehouseId) { this.pickupWarehouseId = pickupWarehouseId; }
        public String getRouteSummary() { return routeSummary; }
        public void setRouteSummary(String routeSummary) { this.routeSummary = routeSummary; }
        public BigDecimal getTransportCost() { return transportCost; }
        public void setTransportCost(BigDecimal transportCost) { this.transportCost = transportCost; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Instant getAssignedAt() { return assignedAt; }
        public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }
    }

    @Entity @Table(name = "delivery_tracking")
    public static class DeliveryTrackingEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "assignment_id", nullable = false) private Long assignmentId;
        @Column(nullable = false, length = 40) private String status;
        @Column(name = "checkpoint_note", nullable = false, length = 255) private String checkpointNote;
        @Column(name = "recorded_at", nullable = false) private Instant recordedAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getAssignmentId() { return assignmentId; }
        public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getCheckpointNote() { return checkpointNote; }
        public void setCheckpointNote(String checkpointNote) { this.checkpointNote = checkpointNote; }
        public Instant getRecordedAt() { return recordedAt; }
        public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
    }

    @Entity @Table(name = "delivery_proofs")
    public static class DeliveryProofEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "assignment_id", nullable = false, unique = true) private Long assignmentId;
        @Column(name = "recipient_name", nullable = false, length = 120) private String recipientName;
        @Column(name = "proof_note", nullable = false, length = 255) private String proofNote;
        @Column(name = "confirmed_at", nullable = false) private Instant confirmedAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getAssignmentId() { return assignmentId; }
        public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }
        public String getRecipientName() { return recipientName; }
        public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
        public String getProofNote() { return proofNote; }
        public void setProofNote(String proofNote) { this.proofNote = proofNote; }
        public Instant getConfirmedAt() { return confirmedAt; }
        public void setConfirmedAt(Instant confirmedAt) { this.confirmedAt = confirmedAt; }
    }

    @Entity @Table(name = "traceability_records")
    public static class TraceabilityRecordEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "qr_token", nullable = false, unique = true, length = 128) private String qrToken;
        @Column(name = "batch_id", nullable = false) private Long batchId;
        @Column(name = "order_id") private Long orderId;
        @Column(name = "journey_summary", nullable = false, length = 512) private String journeySummary;
        @Column(name = "verification_disclaimer", nullable = false, length = 255) private String verificationDisclaimer;
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getQrToken() { return qrToken; }
        public void setQrToken(String qrToken) { this.qrToken = qrToken; }
        public Long getBatchId() { return batchId; }
        public void setBatchId(Long batchId) { this.batchId = batchId; }
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        public String getJourneySummary() { return journeySummary; }
        public void setJourneySummary(String journeySummary) { this.journeySummary = journeySummary; }
        public String getVerificationDisclaimer() { return verificationDisclaimer; }
        public void setVerificationDisclaimer(String verificationDisclaimer) { this.verificationDisclaimer = verificationDisclaimer; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }

    @Entity @Table(name = "market_data_sources")
    public static class MarketDataSourceEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "source_name", nullable = false, unique = true, length = 100) private String sourceName;
        @Column(name = "is_live_api", nullable = false) private Boolean isLiveApi = false;
        @Column(nullable = false, length = 255) private String disclaimer;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getSourceName() { return sourceName; }
        public void setSourceName(String sourceName) { this.sourceName = sourceName; }
        public Boolean getIsLiveApi() { return isLiveApi; }
        public void setIsLiveApi(Boolean isLiveApi) { this.isLiveApi = isLiveApi; }
        public String getDisclaimer() { return disclaimer; }
        public void setDisclaimer(String disclaimer) { this.disclaimer = disclaimer; }
    }

    @Entity @Table(name = "market_prices")
    public static class MarketPriceEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "source_id", nullable = false) private Long sourceId;
        @Column(name = "crop_name", nullable = false, length = 100) private String cropName;
        @Column(name = "mandi_region", nullable = false, length = 100) private String mandiRegion;
        @Column(name = "min_price", nullable = false, precision = 10, scale = 2) private BigDecimal minPrice;
        @Column(name = "modal_price", nullable = false, precision = 10, scale = 2) private BigDecimal modalPrice;
        @Column(name = "max_price", nullable = false, precision = 10, scale = 2) private BigDecimal maxPrice;
        @Column(name = "unit_label", nullable = false, length = 40) private String unitLabel = "INR / Quintal";
        @Column(name = "demand_trend", nullable = false, length = 30) private String demandTrend = "STABLE";
        @Column(name = "updated_at", nullable = false) private Instant updatedAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getSourceId() { return sourceId; }
        public void setSourceId(Long sourceId) { this.sourceId = sourceId; }
        public String getCropName() { return cropName; }
        public void setCropName(String cropName) { this.cropName = cropName; }
        public String getMandiRegion() { return mandiRegion; }
        public void setMandiRegion(String mandiRegion) { this.mandiRegion = mandiRegion; }
        public BigDecimal getMinPrice() { return minPrice; }
        public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
        public BigDecimal getModalPrice() { return modalPrice; }
        public void setModalPrice(BigDecimal modalPrice) { this.modalPrice = modalPrice; }
        public BigDecimal getMaxPrice() { return maxPrice; }
        public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }
        public String getUnitLabel() { return unitLabel; }
        public void setUnitLabel(String unitLabel) { this.unitLabel = unitLabel; }
        public String getDemandTrend() { return demandTrend; }
        public void setDemandTrend(String demandTrend) { this.demandTrend = demandTrend; }
        public Instant getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    }

    @Entity @Table(name = "messages")
    public static class MessageEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "order_id") private Long orderId;
        @Column(name = "sender_user_id", nullable = false) private Long senderUserId;
        @Column(name = "recipient_user_id", nullable = false) private Long recipientUserId;
        @Column(nullable = false, length = 1024) private String body;
        @Column(name = "sent_at", nullable = false) private Instant sentAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        public Long getSenderUserId() { return senderUserId; }
        public void setSenderUserId(Long senderUserId) { this.senderUserId = senderUserId; }
        public Long getRecipientUserId() { return recipientUserId; }
        public void setRecipientUserId(Long recipientUserId) { this.recipientUserId = recipientUserId; }
        public String getBody() { return body; }
        public void setBody(String body) { this.body = body; }
        public Instant getSentAt() { return sentAt; }
        public void setSentAt(Instant sentAt) { this.sentAt = sentAt; }
    }

    @Entity @Table(name = "notifications")
    public static class NotificationEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "user_id", nullable = false) private Long userId;
        @Column(nullable = false, length = 50) private String type;
        @Column(nullable = false, length = 160) private String title;
        @Column(nullable = false, length = 512) private String message;
        @Column(name = "read_flag", nullable = false) private Boolean readFlag = false;
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Boolean getReadFlag() { return readFlag; }
        public void setReadFlag(Boolean readFlag) { this.readFlag = readFlag; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }

    @Entity @Table(name = "audit_logs")
    public static class AuditLogEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
        @Column(name = "actor_email", nullable = false, length = 160) private String actorEmail;
        @Column(name = "action_type", nullable = false, length = 80) private String actionType;
        @Column(nullable = false, length = 512) private String details;
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getActorEmail() { return actorEmail; }
        public void setActorEmail(String actorEmail) { this.actorEmail = actorEmail; }
        public String getActionType() { return actionType; }
        public void setActionType(String actionType) { this.actionType = actionType; }
        public String getDetails() { return details; }
        public void setDetails(String details) { this.details = details; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }
}
