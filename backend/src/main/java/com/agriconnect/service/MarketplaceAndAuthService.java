package com.agriconnect.service;

import com.agriconnect.dto.AgriConnectDtos.*;
import com.agriconnect.entity.CatalogOrderEntities.*;
import com.agriconnect.entity.CoreActorEntities.*;
import com.agriconnect.entity.LogisticsMarketEntities.*;
import com.agriconnect.exception.AgriConnectExceptions.*;
import com.agriconnect.repository.AgriConnectRepositories.*;
import com.agriconnect.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.*;

@Service
public class MarketplaceAndAuthService {
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final FarmerProfileRepository farmerProfileRepo;
    private final DeliveryPartnerRepository deliveryRepo;
    private final FarmRepository farmRepo;
    private final FarmLocationRepository farmLocationRepo;
    private final ProductCategoryRepository catRepo;
    private final ProductRepository prodRepo;
    private final InventoryRepository invRepo;
    private final WarehouseRepository whRepo;
    private final ProductBatchRepository batchRepo;
    private final ProductQualityRecordRepository qualityRepo;
    private final TraceabilityRecordRepository traceRepo;
    private final AuditLogRepository auditRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public MarketplaceAndAuthService(UserRepository userRepo, RoleRepository roleRepo,
                                     FarmerProfileRepository farmerProfileRepo, DeliveryPartnerRepository deliveryRepo,
                                     FarmRepository farmRepo, FarmLocationRepository farmLocationRepo,
                                     ProductCategoryRepository catRepo, ProductRepository prodRepo,
                                     InventoryRepository invRepo, WarehouseRepository whRepo,
                                     ProductBatchRepository batchRepo, ProductQualityRecordRepository qualityRepo,
                                     TraceabilityRecordRepository traceRepo, AuditLogRepository auditRepo,
                                     PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.farmerProfileRepo = farmerProfileRepo;
        this.deliveryRepo = deliveryRepo;
        this.farmRepo = farmRepo;
        this.farmLocationRepo = farmLocationRepo;
        this.catRepo = catRepo;
        this.prodRepo = prodRepo;
        this.invRepo = invRepo;
        this.whRepo = whRepo;
        this.batchRepo = batchRepo;
        this.qualityRepo = qualityRepo;
        this.traceRepo = traceRepo;
        this.auditRepo = auditRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepo.existsByEmailIgnoreCase(req.email())) {
            throw new ConflictException("Account with this email already exists.");
        }
        String rName = req.roleName().trim().toUpperCase();
        if ("SUPER_ADMIN".equals(rName)) {
            throw new ForbiddenException("Cannot self-register as SUPER_ADMIN.");
        }
        RoleEntity role = roleRepo.findByName(rName).orElseThrow(() -> new BadRequestException("Unsupported role: " + rName));

        UserEntity u = new UserEntity();
        u.setFullName(req.fullName().trim());
        u.setEmail(req.email().trim().toLowerCase());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setRoles(Set.of(role));
        u = userRepo.save(u);

        if ("FARMER".equals(rName)) {
            FarmerProfileEntity fp = new FarmerProfileEntity();
            fp.setUserId(u.getId());
            fp.setFarmBusinessName(req.farmOrBusinessName() != null ? req.farmOrBusinessName() : u.getFullName() + " Farms");
            fp.setVerifiedStatus("PENDING");
            farmerProfileRepo.save(fp);

            FarmEntity f = new FarmEntity();
            f.setFarmerUserId(u.getId());
            f.setFarmName(fp.getFarmBusinessName());
            f.setDistrict("Pune Rural");
            f.setStateName("Maharashtra");
            f = farmRepo.save(f);

            FarmLocationEntity fl = new FarmLocationEntity();
            fl.setFarmId(f.getId());
            fl.setApproxZone("Pune Agricultural Belt (District Zone)");
            fl.setLatitude(18.5204);
            fl.setLongitude(73.8567);
            farmLocationRepo.save(fl);
        } else if ("DELIVERY_PARTNER".equals(rName)) {
            DeliveryPartnerEntity dp = new DeliveryPartnerEntity();
            dp.setUserId(u.getId());
            dp.setVehicleType("Refrigerated Van");
            dp.setVehicleNumber("MH-12-AG-4021");
            deliveryRepo.save(dp);
        }

        recordAudit(u.getEmail(), "USER_REGISTERED", "Registered role " + rName);
        return issueAuth(u);
    }

    public AuthResponse login(LoginRequest req) {
        UserEntity u = userRepo.findByEmailIgnoreCase(req.email().trim())
            .orElseThrow(() -> new UnauthorizedException("Invalid credentials."));
        if (!Boolean.TRUE.equals(u.getActive()) || !passwordEncoder.matches(req.password(), u.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials or deactivated account.");
        }
        recordAudit(u.getEmail(), "USER_LOGIN", "Authenticated successfully");
        return issueAuth(u);
    }

    public UserDto me(String email) {
        return toDto(requireUser(email));
    }

    public List<ProductCategoryEntity> listCategories() {
        return catRepo.findAll();
    }

    public List<Map<String, Object>> discoverMarketplace(Double lat, Double lng, Double maxKm, Long categoryId, Boolean organicOnly, String q) {
        double refLat = lat != null ? lat : 18.5204;
        double refLng = lng != null ? lng : 73.8567;
        double limitKm = maxKm != null ? maxKm : 500.0;
        String query = q == null ? "" : q.trim().toLowerCase();

        Map<Long, String> catNames = new HashMap<>();
        catRepo.findAll().forEach(c -> catNames.put(c.getId(), c.getName()));

        return prodRepo.findByAvailableTrueAndApprovedTrueOrderByCreatedAtDesc().stream()
            .filter(p -> categoryId == null || categoryId.equals(p.getCategoryId()))
            .filter(p -> !Boolean.TRUE.equals(organicOnly) || Boolean.TRUE.equals(p.getOrganicFlag()))
            .filter(p -> query.isEmpty() || p.getName().toLowerCase().contains(query))
            .map(p -> {
                FarmEntity farm = farmRepo.findById(p.getFarmId()).orElse(null);
                FarmLocationEntity loc = farm != null ? farmLocationRepo.findByFarmId(farm.getId()).orElse(null) : null;
                InventoryEntity inv = invRepo.findByProductId(p.getId()).orElse(null);
                FarmerProfileEntity fp = farmerProfileRepo.findByUserId(p.getFarmerUserId()).orElse(null);
                double distKm = loc != null ? round1(haversineKm(refLat, refLng, loc.getLatitude(), loc.getLongitude())) : 12.0;
                if (distKm > limitKm) return null;

                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", p.getId());
                m.put("name", p.getName());
                m.put("description", p.getDescription());
                m.put("categoryId", p.getCategoryId());
                m.put("categoryName", catNames.getOrDefault(p.getCategoryId(), "Produce"));
                m.put("unitName", p.getUnitName());
                m.put("retailPrice", p.getRetailPrice());
                m.put("wholesalePrice", p.getWholesalePrice());
                m.put("minWholesaleQty", p.getMinWholesaleQty());
                m.put("qualityGrade", p.getQualityGrade());
                m.put("organicFlag", p.getOrganicFlag());
                m.put("harvestDate", p.getHarvestDate());
                m.put("availableQty", inv != null ? inv.getAvailableQty() : 0);
                m.put("farmName", farm != null ? farm.getFarmName() : "Local Farm");
                m.put("approxZone", loc != null ? loc.getApproxZone() : "Regional Zone");
                m.put("farmerVerifiedStatus", fp != null ? fp.getVerifiedStatus() : "PENDING");
                m.put("distanceKm", distKm);
                return m;
            })
            .filter(Objects::nonNull)
            .sorted(Comparator.comparingDouble(m -> (Double) m.get("distanceKm")))
            .toList();
    }

    @Transactional
    public ProductEntity createProduct(String farmerEmail, ProductCreateRequest req) {
        UserEntity farmer = requireUser(farmerEmail);
        FarmEntity farm = farmRepo.findByFarmerUserId(farmer.getId()).stream().findFirst()
            .orElseThrow(() -> new NotFoundException("No farm profile registered for this farmer."));

        ProductEntity p = new ProductEntity();
        p.setFarmerUserId(farmer.getId());
        p.setFarmId(farm.getId());
        p.setCategoryId(req.categoryId());
        p.setName(req.name().trim());
        p.setDescription(req.description());
        p.setUnitName(req.unitName());
        p.setRetailPrice(req.retailPrice());
        p.setWholesalePrice(req.wholesalePrice());
        p.setOrganicFlag(Boolean.TRUE.equals(req.organicFlag()));
        p.setHarvestDate(req.harvestDate() != null ? req.harvestDate() : LocalDate.now().toString());
        p = prodRepo.save(p);

        int qty = req.availableQty() != null ? req.availableQty() : 100;
        InventoryEntity inv = new InventoryEntity();
        inv.setProductId(p.getId());
        inv.setAvailableQty(qty);
        invRepo.save(inv);

        WarehouseEntity wh = whRepo.findAll().stream().findFirst().orElse(null);
        if (wh != null) {
            ProductBatchEntity batch = new ProductBatchEntity();
            batch.setBatchCode("BATCH-" + p.getId() + "-" + System.currentTimeMillis() % 10000);
            batch.setProductId(p.getId());
            batch.setWarehouseId(wh.getId());
            batch.setHarvestDate(p.getHarvestDate());
            batch.setPackagedDate(LocalDate.now().toString());
            batch.setQuantityKg((double) qty);
            batch.setQrToken("QR-AGRI-" + sha12(batch.getBatchCode()));
            batch = batchRepo.save(batch);

            ProductQualityRecordEntity qr = new ProductQualityRecordEntity();
            qr.setBatchId(batch.getId());
            qr.setGrade(p.getQualityGrade());
            qr.setInspectionStatus("SELF_DECLARED");
            qr.setInspectorNotes("Farmer listing claim — awaiting independent cold-chain inspection");
            qualityRepo.save(qr);

            TraceabilityRecordEntity tr = new TraceabilityRecordEntity();
            tr.setQrToken(batch.getQrToken());
            tr.setBatchId(batch.getId());
            tr.setJourneySummary("Harvested in " + farm.getDistrict() + " -> Routed to " + wh.getName());
            tr.setVerificationDisclaimer("Self-declared farmer attributes shown unless status reads INSPECTOR_VERIFIED.");
            traceRepo.save(tr);
        }

        recordAudit(farmerEmail, "PRODUCT_LISTED", "Listed product '" + p.getName() + "' with " + qty + " " + p.getUnitName());
        return p;
    }

    public List<Map<String, Object>> listFarmers() {
        return farmerProfileRepo.findAll().stream().map(fp -> {
            UserEntity u = userRepo.findById(fp.getUserId()).orElse(null);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("userId", fp.getUserId());
            m.put("farmerName", u != null ? u.getFullName() : "Farmer");
            m.put("email", u != null ? u.getEmail() : "");
            m.put("farmBusinessName", fp.getFarmBusinessName());
            m.put("farmSizeAcres", fp.getFarmSizeAcres());
            m.put("verifiedStatus", fp.getVerifiedStatus());
            m.put("ratingAvg", fp.getRatingAvg());
            return m;
        }).toList();
    }

    @Transactional
    public FarmerProfileEntity verifyFarmer(String adminEmail, Long farmerUserId, String status) {
        FarmerProfileEntity fp = farmerProfileRepo.findByUserId(farmerUserId)
            .orElseThrow(() -> new NotFoundException("Farmer profile not found."));
        fp.setVerifiedStatus(status.trim().toUpperCase());
        fp = farmerProfileRepo.save(fp);
        recordAudit(adminEmail, "FARMER_VERIFICATION", "Updated farmer #" + farmerUserId + " status -> " + fp.getVerifiedStatus());
        return fp;
    }

    public List<Map<String, Object>> listWarehousesNearby(Double lat, Double lng) {
        double refLat = lat != null ? lat : 18.5204;
        double refLng = lng != null ? lng : 73.8567;
        return whRepo.findAll().stream().map(w -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", w.getId());
            m.put("name", w.getName());
            m.put("code", w.getCode());
            m.put("city", w.getCity());
            m.put("capacityKg", w.getCapacityKg());
            m.put("distanceKm", round1(haversineKm(refLat, refLng, w.getLatitude(), w.getLongitude())));
            return m;
        }).sorted(Comparator.comparingDouble(m -> (Double) m.get("distanceKm"))).toList();
    }

    public UserEntity requireUser(String email) {
        return userRepo.findByEmailIgnoreCase(email).orElseThrow(() -> new NotFoundException("User not found."));
    }

    public void recordAudit(String email, String action, String details) {
        AuditLogEntity a = new AuditLogEntity();
        a.setActorEmail(email); a.setActionType(action); a.setDetails(details);
        auditRepo.save(a);
    }

    private AuthResponse issueAuth(UserEntity u) {
        List<String> roles = u.getRoles().stream().map(RoleEntity::getName).sorted().toList();
        String token = jwtTokenProvider.createAccessToken(u.getId(), u.getEmail(), roles);
        return new AuthResponse(token, toDto(u));
    }

    private UserDto toDto(UserEntity u) {
        return new UserDto(u.getId(), u.getFullName(), u.getEmail(), Boolean.TRUE.equals(u.getActive()),
            u.getRoles().stream().map(RoleEntity::getName).sorted().toList());
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 6371.0 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private double round1(double v) { return Math.round(v * 10.0) / 10.0; }

    private String sha12(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8))).substring(0, 12).toUpperCase();
        } catch (Exception e) { return "AGRI001"; }
    }
}
