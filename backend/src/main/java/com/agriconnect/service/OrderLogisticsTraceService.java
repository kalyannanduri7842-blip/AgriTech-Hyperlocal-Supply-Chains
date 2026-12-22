package com.agriconnect.service;

import com.agriconnect.dto.AgriConnectDtos.*;
import com.agriconnect.entity.CatalogOrderEntities.*;
import com.agriconnect.entity.CoreActorEntities.*;
import com.agriconnect.entity.LogisticsMarketEntities.*;
import com.agriconnect.exception.AgriConnectExceptions.*;
import com.agriconnect.repository.AgriConnectRepositories.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class OrderLogisticsTraceService {
    private final UserRepository userRepo;
    private final ProductRepository prodRepo;
    private final InventoryRepository invRepo;
    private final InventoryMovementRepository invMovRepo;
    private final OrderRepository orderRepo;
    private final OrderItemRepository orderItemRepo;
    private final OrderAllocationRepository allocRepo;
    private final PaymentRepository payRepo;
    private final InvoiceRepository invoiceRepo;
    private final DeliveryAssignmentRepository deliveryRepo;
    private final DeliveryTrackingRepository trackingRepo;
    private final DeliveryProofRepository proofRepo;
    private final DeliveryPartnerRepository dpRepo;
    private final WarehouseRepository whRepo;
    private final ProductBatchRepository batchRepo;
    private final ProductQualityRecordRepository qualityRepo;
    private final TraceabilityRecordRepository traceRepo;
    private final FarmRepository farmRepo;
    private final MarketDataSourceRepository srcRepo;
    private final MarketPriceRepository priceRepo;
    private final NotificationRepository notifRepo;
    private final AuditLogRepository auditRepo;
    private final MarketplaceAndAuthService baseService;
    private final SimpMessagingTemplate messagingTemplate;
    private final double commissionRate;

    public OrderLogisticsTraceService(UserRepository userRepo, ProductRepository prodRepo, InventoryRepository invRepo,
                                      InventoryMovementRepository invMovRepo, OrderRepository orderRepo, OrderItemRepository orderItemRepo,
                                      OrderAllocationRepository allocRepo, PaymentRepository payRepo, InvoiceRepository invoiceRepo,
                                      DeliveryAssignmentRepository deliveryRepo, DeliveryTrackingRepository trackingRepo,
                                      DeliveryProofRepository proofRepo, DeliveryPartnerRepository dpRepo, WarehouseRepository whRepo,
                                      ProductBatchRepository batchRepo, ProductQualityRecordRepository qualityRepo,
                                      TraceabilityRecordRepository traceRepo, FarmRepository farmRepo,
                                      MarketDataSourceRepository srcRepo, MarketPriceRepository priceRepo,
                                      NotificationRepository notifRepo, AuditLogRepository auditRepo,
                                      MarketplaceAndAuthService baseService, SimpMessagingTemplate messagingTemplate,
                                      @Value("${agriconnect.platform-commission-rate:0.05}") double commissionRate) {
        this.userRepo = userRepo;
        this.prodRepo = prodRepo;
        this.invRepo = invRepo;
        this.invMovRepo = invMovRepo;
        this.orderRepo = orderRepo;
        this.orderItemRepo = orderItemRepo;
        this.allocRepo = allocRepo;
        this.payRepo = payRepo;
        this.invoiceRepo = invoiceRepo;
        this.deliveryRepo = deliveryRepo;
        this.trackingRepo = trackingRepo;
        this.proofRepo = proofRepo;
        this.dpRepo = dpRepo;
        this.whRepo = whRepo;
        this.batchRepo = batchRepo;
        this.qualityRepo = qualityRepo;
        this.traceRepo = traceRepo;
        this.farmRepo = farmRepo;
        this.srcRepo = srcRepo;
        this.priceRepo = priceRepo;
        this.notifRepo = notifRepo;
        this.auditRepo = auditRepo;
        this.baseService = baseService;
        this.messagingTemplate = messagingTemplate;
        this.commissionRate = commissionRate;
    }

    @Transactional
    public Map<String, Object> checkout(String buyerEmail, CheckoutRequest req) {
        UserEntity buyer = baseService.requireUser(buyerEmail);
        boolean isWholesaleBuyer = buyer.getRoles().stream().anyMatch(r -> "RETAILER_WHOLESALER".equals(r.getName()))
            || "WHOLESALE".equalsIgnoreCase(req.orderType());

        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItemEntity> stagedItems = new ArrayList<>();
        Map<Long, BigDecimal> farmerAlloc = new HashMap<>();

        for (OrderItemInput item : req.items()) {
            ProductEntity prod = prodRepo.findById(item.productId())
                .orElseThrow(() -> new NotFoundException("Product not found #" + item.productId()));
            InventoryEntity inv = invRepo.findByProductId(prod.getId())
                .orElseThrow(() -> new NotFoundException("Inventory record missing for " + prod.getName()));

            if (inv.getAvailableQty() < item.quantity()) {
                throw new ConflictException("Insufficient stock for '" + prod.getName() + "': requested "
                    + item.quantity() + ", available " + inv.getAvailableQty());
            }

            inv.setAvailableQty(inv.getAvailableQty() - item.quantity());
            inv.setReservedQty(inv.getReservedQty() + item.quantity());
            invRepo.saveAndFlush(inv); // @Version checked here on commit

            boolean useWholesalePrice = isWholesaleBuyer || item.quantity() >= prod.getMinWholesaleQty();
            BigDecimal unitPrice = useWholesalePrice ? prod.getWholesalePrice() : prod.getRetailPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity()));
            subtotal = subtotal.add(lineTotal);

            OrderItemEntity oi = new OrderItemEntity();
            oi.setProductId(prod.getId());
            oi.setFarmerUserId(prod.getFarmerUserId());
            oi.setQuantity(item.quantity());
            oi.setUnitPrice(unitPrice);
            oi.setLineTotal(lineTotal);
            stagedItems.add(oi);

            farmerAlloc.merge(prod.getFarmerUserId(), lineTotal, BigDecimal::add);
        }

        BigDecimal commission = subtotal.multiply(BigDecimal.valueOf(commissionRate)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(commission);

        OrderEntity order = new OrderEntity();
        order.setOrderNumber("ORD-AGRI-" + (1000 + Math.abs(UUID.randomUUID().hashCode() % 9000)));
        order.setBuyerUserId(buyer.getId());
        order.setOrderType(isWholesaleBuyer ? "WHOLESALE" : "RETAIL");
        order.setStatus("PENDING");
        order.setSubtotalAmount(subtotal);
        order.setCommissionAmount(commission);
        order.setTotalAmount(total);
        order.setDeliveryCity(req.deliveryCity().trim());
        order = orderRepo.save(order);

        for (OrderItemEntity oi : stagedItems) {
            oi.setOrderId(order.getId());
            orderItemRepo.save(oi);
        }

        WarehouseEntity wh = whRepo.findAll().stream().findFirst().orElse(null);
        for (var entry : farmerAlloc.entrySet()) {
            OrderAllocationEntity oa = new OrderAllocationEntity();
            oa.setOrderId(order.getId());
            oa.setFarmerUserId(entry.getKey());
            oa.setWarehouseId(wh != null ? wh.getId() : null);
            oa.setAllocatedAmount(entry.getValue());
            oa.setSettlementStatus("AWAITING_PAYMENT");
            allocRepo.save(oa);
        }

        DeliveryAssignmentEntity da = new DeliveryAssignmentEntity();
        da.setOrderId(order.getId());
        da.setDeliveryPartnerId(dpRepo.findAll().stream().findFirst().map(DeliveryPartnerEntity::getUserId).orElse(null));
        da.setPickupWarehouseId(wh != null ? wh.getId() : null);
        da.setRouteSummary((wh != null ? wh.getCity() : "Farm Hub") + " -> " + order.getDeliveryCity());
        da.setStatus("ASSIGNED");
        da = deliveryRepo.save(da);

        DeliveryTrackingEntity dt = new DeliveryTrackingEntity();
        dt.setAssignmentId(da.getId());
        dt.setStatus("ASSIGNED");
        dt.setCheckpointNote("Order reserved at hyperlocal hub; awaiting payment confirmation.");
        trackingRepo.save(dt);

        baseService.recordAudit(buyerEmail, "ORDER_CREATED", "Created " + order.getOrderType() + " order " + order.getOrderNumber() + " total " + total);
        return Map.of("order", order, "items", stagedItems, "assignment", da);
    }

    @Transactional
    public Map<String, Object> processSandboxPayment(String buyerEmail, PaymentRequest req) {
        UserEntity buyer = baseService.requireUser(buyerEmail);
        var existingOpt = payRepo.findByIdempotencyKey(req.idempotencyKey());
        if (existingOpt.isPresent()) {
            PaymentEntity existing = existingOpt.get();
            InvoiceEntity inv = invoiceRepo.findByOrderId(existing.getOrderId()).orElse(null);
            return Map.of("idempotentReplay", true, "payment", existing, "invoice", inv);
        }

        OrderEntity order = orderRepo.findById(req.orderId())
            .orElseThrow(() -> new NotFoundException("Order not found."));
        if (!order.getBuyerUserId().equals(buyer.getId())) {
            throw new ForbiddenException("Cannot pay for another buyer's order.");
        }

        PaymentEntity pay = new PaymentEntity();
        pay.setOrderId(order.getId());
        pay.setIdempotencyKey(req.idempotencyKey());
        pay.setTransactionRef("TXN-AGRI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        pay.setPaymentMethod(req.paymentMethod().trim().toUpperCase());
        pay.setAmount(order.getTotalAmount());
        pay.setStatus("CAPTURED");
        pay = payRepo.save(pay);

        order.setStatus("CONFIRMED");
        orderRepo.save(order);

        allocRepo.findByOrderId(order.getId()).forEach(oa -> {
            oa.setSettlementStatus("READY_FOR_SETTLEMENT");
            allocRepo.save(oa);
        });

        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setOrderId(order.getId());
        invoice.setInvoiceNumber("INV-" + order.getOrderNumber());
        invoice.setTotalAmount(order.getTotalAmount());
        invoice = invoiceRepo.save(invoice);

        baseService.recordAudit(buyerEmail, "PAYMENT_CAPTURED", "Captured sandbox payment " + pay.getTransactionRef() + " for " + order.getOrderNumber());
        return Map.of("idempotentReplay", false, "payment", pay, "invoice", invoice);
    }

    public List<Map<String, Object>> listOrders(String email) {
        UserEntity u = baseService.requireUser(email);
        boolean isAdminOrOps = u.getRoles().stream().anyMatch(r -> Set.of("SUPER_ADMIN", "DELIVERY_PARTNER", "WAREHOUSE_MANAGER", "FARMER").contains(r.getName()));
        List<OrderEntity> orders = isAdminOrOps ? orderRepo.findAllByOrderByCreatedAtDesc() : orderRepo.findByBuyerUserIdOrderByCreatedAtDesc(u.getId());
        return orders.stream().map(o -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("order", o);
            m.put("items", orderItemRepo.findByOrderId(o.getId()));
            m.put("invoice", invoiceRepo.findByOrderId(o.getId()).orElse(null));
            DeliveryAssignmentEntity da = deliveryRepo.findByOrderId(o.getId()).orElse(null);
            m.put("assignment", da);
            m.put("tracking", da != null ? trackingRepo.findByAssignmentIdOrderByRecordedAtAsc(da.getId()) : List.of());
            return m;
        }).toList();
    }

    @Transactional
    public DeliveryAssignmentEntity updateDeliveryStatus(String actorEmail, Long assignmentId, DeliveryStatusUpdateRequest req) {
        DeliveryAssignmentEntity da = deliveryRepo.findById(assignmentId)
            .orElseThrow(() -> new NotFoundException("Delivery assignment not found."));
        String nextStatus = req.status().trim().toUpperCase();
        da.setStatus(nextStatus);
        da = deliveryRepo.save(da);

        OrderEntity order = orderRepo.findById(da.getOrderId()).orElseThrow();
        order.setStatus(nextStatus);
        orderRepo.save(order);

        DeliveryTrackingEntity dt = new DeliveryTrackingEntity();
        dt.setAssignmentId(da.getId());
        dt.setStatus(nextStatus);
        dt.setCheckpointNote(req.checkpointNote() != null ? req.checkpointNote() : "Status updated to " + nextStatus);
        trackingRepo.save(dt);

        if ("DELIVERED".equals(nextStatus)) {
            DeliveryProofEntity proof = new DeliveryProofEntity();
            proof.setAssignmentId(da.getId());
            proof.setRecipientName(req.recipientName() != null ? req.recipientName() : "Verified Recipient");
            proof.setProofNote("Signed on delivery at " + order.getDeliveryCity());
            proofRepo.save(proof);

            if (da.getDeliveryPartnerId() != null) {
                final BigDecimal earn = da.getTransportCost();
                dpRepo.findByUserId(da.getDeliveryPartnerId()).ifPresent(dp -> {
                    dp.setTotalEarnings(dp.getTotalEarnings().add(earn));
                    dpRepo.save(dp);
                });
            }
        }

        try {
            messagingTemplate.convertAndSend("/topic/deliveries", Map.of("orderNumber", order.getOrderNumber(), "status", nextStatus));
        } catch (Exception ignored) {}
        return da;
    }

    @Transactional
    public InventoryMovementEntity recordStockMovement(String actorEmail, StockMovementRequest req) {
        InventoryEntity inv = invRepo.findByProductId(req.productId())
            .orElseThrow(() -> new NotFoundException("Product inventory not found."));
        int delta = req.quantityDelta().intValue();
        int nextQty = inv.getAvailableQty() + ("STOCK_IN".equalsIgnoreCase(req.movementType()) ? Math.abs(delta) : -Math.abs(delta));
        if (nextQty < 0) throw new ConflictException("Stock-out exceeds available quantity.");
        inv.setAvailableQty(nextQty);
        invRepo.save(inv);

        InventoryMovementEntity mov = new InventoryMovementEntity();
        mov.setWarehouseId(req.warehouseId());
        mov.setProductId(req.productId());
        mov.setMovementType(req.movementType().trim().toUpperCase());
        mov.setQuantityDelta(req.quantityDelta());
        mov.setReferenceNote(req.referenceNote());
        baseService.recordAudit(actorEmail, "WAREHOUSE_STOCK_MOVEMENT", mov.getMovementType() + " delta=" + delta);
        return invMovRepo.save(mov);
    }

    public List<ProductBatchEntity> listBatches() {
        return batchRepo.findAllByOrderByIdDesc();
    }

    public List<InventoryMovementEntity> listMovements() {
        return invMovRepo.findTop100ByOrderByMovedAtDesc();
    }

    public Map<String, Object> scanQrTraceability(String qrToken) {
        ProductBatchEntity batch = batchRepo.findByQrToken(qrToken)
            .orElseThrow(() -> new NotFoundException("QR traceability batch not found."));
        ProductEntity prod = prodRepo.findById(batch.getProductId()).orElseThrow();
        FarmEntity farm = farmRepo.findById(prod.getFarmId()).orElse(null);
        WarehouseEntity wh = whRepo.findById(batch.getWarehouseId()).orElse(null);
        List<ProductQualityRecordEntity> quality = qualityRepo.findByBatchId(batch.getId());
        TraceabilityRecordEntity rec = traceRepo.findByQrToken(qrToken).orElse(null);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("qrToken", qrToken);
        out.put("batchCode", batch.getBatchCode());
        out.put("productName", prod.getName());
        out.put("harvestDate", batch.getHarvestDate());
        out.put("packagedDate", batch.getPackagedDate());
        out.put("farmName", farm != null ? farm.getFarmName() : "Farm");
        out.put("farmDistrict", farm != null ? farm.getDistrict() + ", " + farm.getStateName() : "Region");
        out.put("warehouse", wh != null ? wh.getName() + " (" + wh.getCity() + ")" : "Regional Hub");
        out.put("qualityRecords", quality);
        out.put("journeySummary", rec != null ? rec.getJourneySummary() : "Farm -> Cold Storage -> Dispatch");
        out.put("verificationDisclaimer", rec != null ? rec.getVerificationDisclaimer() : "Self-declared attributes are distinct from independent inspection.");
        return out;
    }

    public Map<String, Object> getMarketPrices() {
        List<MarketDataSourceEntity> sources = srcRepo.findAll();
        List<MarketPriceEntity> prices = priceRepo.findAll();
        return Map.of("sources", sources, "prices", prices);
    }

    public AnalyticsDashboardDto getAnalytics() {
        long farmers = userRepo.findAll().stream().filter(u -> u.getRoles().stream().anyMatch(r -> "FARMER".equals(r.getName()))).count();
        long orders = orderRepo.count();
        BigDecimal revenue = orderRepo.findAll().stream().map(OrderEntity::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        long lowStock = invRepo.findAll().stream().filter(i -> i.getAvailableQty() <= i.getLowStockThreshold()).count();

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("totalFarmers", farmers);
        kpis.put("totalProducts", prodRepo.count());
        kpis.put("totalOrders", orders);
        kpis.put("totalRevenue", revenue);
        kpis.put("warehousesCount", whRepo.count());
        kpis.put("lowStockAlerts", lowStock);

        List<Map<String, Object>> catStats = List.of(
            Map.of("category", "Vegetables", "supplyKg", 850),
            Map.of("category", "Fruits", "supplyKg", 620),
            Map.of("category", "Grains & Rice", "supplyKg", 1450),
            Map.of("category", "Spices & Organic", "supplyKg", 340)
        );
        List<Map<String, Object>> demand = List.of(
            Map.of("region", "Pune Corridor", "orders", Math.max(2, orders)),
            Map.of("region", "Nashik Belt", "orders", 5),
            Map.of("region", "Hyderabad Hub", "orders", 4)
        );
        return new AnalyticsDashboardDto(kpis, catStats, demand);
    }

    public List<AuditLogEntity> listAudits() { return auditRepo.findTop100ByOrderByCreatedAtDesc(); }
    public List<NotificationEntity> listNotifications(String email) {
        return notifRepo.findByUserIdOrderByCreatedAtDesc(baseService.requireUser(email).getId());
    }
}
