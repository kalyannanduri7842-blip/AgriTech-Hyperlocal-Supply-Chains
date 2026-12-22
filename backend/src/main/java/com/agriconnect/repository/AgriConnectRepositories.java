package com.agriconnect.repository;

import com.agriconnect.entity.CatalogOrderEntities.*;
import com.agriconnect.entity.CoreActorEntities.*;
import com.agriconnect.entity.LogisticsMarketEntities.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public final class AgriConnectRepositories {
    private AgriConnectRepositories() {}

    public interface RoleRepository extends JpaRepository<RoleEntity, Long> {
        Optional<RoleEntity> findByName(String name);
    }
    public interface UserRepository extends JpaRepository<UserEntity, Long> {
        Optional<UserEntity> findByEmailIgnoreCase(String email);
        boolean existsByEmailIgnoreCase(String email);
    }
    public interface FarmerProfileRepository extends JpaRepository<FarmerProfileEntity, Long> {
        Optional<FarmerProfileEntity> findByUserId(Long userId);
    }
    public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartnerEntity, Long> {
        Optional<DeliveryPartnerEntity> findByUserId(Long userId);
    }
    public interface FarmRepository extends JpaRepository<FarmEntity, Long> {
        List<FarmEntity> findByFarmerUserId(Long farmerUserId);
    }
    public interface FarmLocationRepository extends JpaRepository<FarmLocationEntity, Long> {
        Optional<FarmLocationEntity> findByFarmId(Long farmId);
    }
    public interface ServiceAreaRepository extends JpaRepository<ServiceAreaEntity, Long> {}
    public interface ProductCategoryRepository extends JpaRepository<ProductCategoryEntity, Long> {}
    public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
        List<ProductEntity> findByAvailableTrueAndApprovedTrueOrderByCreatedAtDesc();
        List<ProductEntity> findByFarmerUserIdOrderByCreatedAtDesc(Long farmerUserId);
    }
    public interface WarehouseRepository extends JpaRepository<WarehouseEntity, Long> {}
    public interface ProductBatchRepository extends JpaRepository<ProductBatchEntity, Long> {
        Optional<ProductBatchEntity> findByQrToken(String qrToken);
        List<ProductBatchEntity> findAllByOrderByIdDesc();
    }
    public interface ProductQualityRecordRepository extends JpaRepository<ProductQualityRecordEntity, Long> {
        List<ProductQualityRecordEntity> findByBatchId(Long batchId);
    }
    public interface InventoryRepository extends JpaRepository<InventoryEntity, Long> {
        Optional<InventoryEntity> findByProductId(Long productId);
    }
    public interface InventoryMovementRepository extends JpaRepository<InventoryMovementEntity, Long> {
        List<InventoryMovementEntity> findTop100ByOrderByMovedAtDesc();
    }
    public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
        List<OrderEntity> findByBuyerUserIdOrderByCreatedAtDesc(Long buyerUserId);
        List<OrderEntity> findAllByOrderByCreatedAtDesc();
    }
    public interface OrderItemRepository extends JpaRepository<OrderItemEntity, Long> {
        List<OrderItemEntity> findByOrderId(Long orderId);
    }
    public interface OrderAllocationRepository extends JpaRepository<OrderAllocationEntity, Long> {
        List<OrderAllocationEntity> findByFarmerUserId(Long farmerUserId);
        List<OrderAllocationEntity> findByOrderId(Long orderId);
    }
    public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
        Optional<PaymentEntity> findByIdempotencyKey(String idempotencyKey);
        List<PaymentEntity> findByOrderId(Long orderId);
    }
    public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Long> {
        Optional<InvoiceEntity> findByOrderId(Long orderId);
    }
    public interface DeliveryAssignmentRepository extends JpaRepository<DeliveryAssignmentEntity, Long> {
        Optional<DeliveryAssignmentEntity> findByOrderId(Long orderId);
        List<DeliveryAssignmentEntity> findAllByOrderByAssignedAtDesc();
    }
    public interface DeliveryTrackingRepository extends JpaRepository<DeliveryTrackingEntity, Long> {
        List<DeliveryTrackingEntity> findByAssignmentIdOrderByRecordedAtAsc(Long assignmentId);
    }
    public interface DeliveryProofRepository extends JpaRepository<DeliveryProofEntity, Long> {
        Optional<DeliveryProofEntity> findByAssignmentId(Long assignmentId);
    }
    public interface TraceabilityRecordRepository extends JpaRepository<TraceabilityRecordEntity, Long> {
        Optional<TraceabilityRecordEntity> findByQrToken(String qrToken);
    }
    public interface MarketDataSourceRepository extends JpaRepository<MarketDataSourceEntity, Long> {}
    public interface MarketPriceRepository extends JpaRepository<MarketPriceEntity, Long> {}
    public interface MessageRepository extends JpaRepository<MessageEntity, Long> {
        List<MessageEntity> findTop100ByOrderBySentAtDesc();
    }
    public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {
        List<NotificationEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
    }
    public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {
        List<AuditLogEntity> findTop100ByOrderByCreatedAtDesc();
    }
}
