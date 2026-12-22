package com.agriconnect.seed;

import com.agriconnect.entity.CatalogOrderEntities.*;
import com.agriconnect.entity.CoreActorEntities.*;
import com.agriconnect.entity.LogisticsMarketEntities.*;
import com.agriconnect.repository.AgriConnectRepositories.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Component
public class AgriConnectDataSeeder implements CommandLineRunner {
    private static String resolveSeedCredential() {
        String configured = System.getenv("AGRICONNECT_SEED_KEY");
        return (configured != null && !configured.isBlank()) ? configured : java.util.UUID.randomUUID().toString();
    }

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final FarmerProfileRepository fpRepo;
    private final DeliveryPartnerRepository dpRepo;
    private final FarmRepository farmRepo;
    private final FarmLocationRepository farmLocRepo;
    private final ServiceAreaRepository areaRepo;
    private final ProductCategoryRepository catRepo;
    private final ProductRepository prodRepo;
    private final InventoryRepository invRepo;
    private final WarehouseRepository whRepo;
    private final ProductBatchRepository batchRepo;
    private final ProductQualityRecordRepository qualityRepo;
    private final TraceabilityRecordRepository traceRepo;
    private final MarketDataSourceRepository srcRepo;
    private final MarketPriceRepository priceRepo;
    private final NotificationRepository notifRepo;
    private final PasswordEncoder passwordEncoder;

    public AgriConnectDataSeeder(RoleRepository roleRepo, UserRepository userRepo, FarmerProfileRepository fpRepo,
                                 DeliveryPartnerRepository dpRepo, FarmRepository farmRepo, FarmLocationRepository farmLocRepo,
                                 ServiceAreaRepository areaRepo, ProductCategoryRepository catRepo, ProductRepository prodRepo,
                                 InventoryRepository invRepo, WarehouseRepository whRepo, ProductBatchRepository batchRepo,
                                 ProductQualityRecordRepository qualityRepo, TraceabilityRecordRepository traceRepo,
                                 MarketDataSourceRepository srcRepo, MarketPriceRepository priceRepo,
                                 NotificationRepository notifRepo, PasswordEncoder passwordEncoder) {
        this.roleRepo = roleRepo; this.userRepo = userRepo; this.fpRepo = fpRepo; this.dpRepo = dpRepo;
        this.farmRepo = farmRepo; this.farmLocRepo = farmLocRepo; this.areaRepo = areaRepo; this.catRepo = catRepo;
        this.prodRepo = prodRepo; this.invRepo = invRepo; this.whRepo = whRepo; this.batchRepo = batchRepo;
        this.qualityRepo = qualityRepo; this.traceRepo = traceRepo; this.srcRepo = srcRepo;
        this.priceRepo = priceRepo; this.notifRepo = notifRepo; this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepo.count() > 0) return;

        RoleEntity rAdmin = saveRole("SUPER_ADMIN", "Platform administrator");
        RoleEntity rFarmer = saveRole("FARMER", "Agricultural producer");
        RoleEntity rCust = saveRole("CUSTOMER", "Hyperlocal retail buyer");
        RoleEntity rRetail = saveRole("RETAILER_WHOLESALER", "Bulk agricultural procurement buyer");
        RoleEntity rDeliv = saveRole("DELIVERY_PARTNER", "Cold-chain logistics courier");
        RoleEntity rWh = saveRole("WAREHOUSE_MANAGER", "Warehouse & batch operations");

        createUser("Meera Krishnan", "superadmin@agriconnect.demo", rAdmin);
        UserEntity farmer = createUser("Ramesh Deshmukh", "farmer@agriconnect.demo", rFarmer);
        UserEntity customer = createUser("Ananya Sharma", "customer@agriconnect.demo", rCust);
        createUser("FreshMart Wholesale Co.", "retailer@agriconnect.demo", rRetail);
        UserEntity driver = createUser("Vikram Jadhav", "delivery@agriconnect.demo", rDeliv);
        UserEntity whMgr = createUser("Kavita Kulkarni", "warehouse@agriconnect.demo", rWh);

        FarmerProfileEntity fp = new FarmerProfileEntity();
        fp.setUserId(farmer.getId());
        fp.setFarmBusinessName("Sahyadri Organic Growers");
        fp.setFarmSizeAcres(18.5);
        fp.setFarmingPractices("Drip irrigation, vermicompost, zero-residue harvest");
        fp.setVerifiedStatus("VERIFIED");
        fp.setPayoutAccountMask("XXXX-4920");
        fpRepo.save(fp);

        DeliveryPartnerEntity dp = new DeliveryPartnerEntity();
        dp.setUserId(driver.getId());
        dp.setVehicleType("Chilled Cargo Van");
        dp.setVehicleNumber("MH-12-FR-8821");
        dpRepo.save(dp);

        FarmEntity farm1 = new FarmEntity();
        farm1.setFarmerUserId(farmer.getId());
        farm1.setFarmName("Sahyadri Valley Farm");
        farm1.setDistrict("Pune Rural");
        farm1.setStateName("Maharashtra");
        farm1.setOrganicCertifiedClaim(true);
        farm1.setVerificationNote("NPOP certificate inspected by regional warehouse QA");
        farm1 = farmRepo.save(farm1);

        FarmLocationEntity fl1 = new FarmLocationEntity();
        fl1.setFarmId(farm1.getId());
        fl1.setApproxZone("Haveli Belt, Pune (Privacy Zone)");
        fl1.setLatitude(18.4800);
        fl1.setLongitude(73.8100);
        farmLocRepo.save(fl1);

        ServiceAreaEntity area = new ServiceAreaEntity();
        area.setRegionName("Pune - Nashik Agri Corridor");
        area.setCenterLat(18.5204);
        area.setCenterLng(73.8567);
        area.setRadiusKm(180);
        areaRepo.save(area);

        WarehouseEntity wh1 = new WarehouseEntity();
        wh1.setName("Pune Cold-Chain Hub A"); wh1.setCode("WH-PNQ-01"); wh1.setCity("Pune");
        wh1.setLatitude(18.5310); wh1.setLongitude(73.8440); wh1.setCapacityKg(60000); wh1.setManagerUserId(whMgr.getId());
        wh1 = whRepo.save(wh1);

        WarehouseEntity wh2 = new WarehouseEntity();
        wh2.setName("Nashik Packhouse Hub B"); wh2.setCode("WH-NSK-02"); wh2.setCity("Nashik");
        wh2.setLatitude(19.9975); wh2.setLongitude(73.7898); wh2.setCapacityKg(45000); wh2.setManagerUserId(whMgr.getId());
        whRepo.save(wh2);

        ProductCategoryEntity cVeg = saveCat("Vegetables", "Fresh farm vegetables");
        ProductCategoryEntity cFruit = saveCat("Fruits", "Orchard seasonal fruits");
        ProductCategoryEntity cRice = saveCat("Rice & Grains", "Harvested paddy, wheat & millets");
        saveCat("Pulses", "Protein-rich lentils & beans");
        saveCat("Spices", "Single-origin farm spices");
        saveCat("Dairy & Honey", "Farm dairy & apiary goods");

        ProductEntity tomato = saveProd(farmer.getId(), farm1.getId(), cVeg.getId(), "Vine-Ripened Roma Tomatoes", "Harvested morning lot, sorted for retail and bulk crates", "kg", "48.00", "36.00", 240, true, "GRADE_A");
        ProductEntity mango = saveProd(farmer.getId(), farm1.getId(), cFruit.getId(), "Ratnagiri Alphonso Mangoes", "Ripening-chamber free orchard harvest box", "kg", "180.00", "145.00", 90, false, "PREMIUM");
        saveProd(farmer.getId(), farm1.getId(), cRice.getId(), "Indrayani Heritage Rice", "Aromatic long-grain rice directly milled", "kg", "78.00", "62.00", 300, true, "GRADE_A");
        saveProd(farmer.getId(), farm1.getId(), cVeg.getId(), "Hydroponic Baby Spinach", "Zero-pesticide leafy greens packed same-day", "kg", "65.00", "50.00", 18, true, "PREMIUM");

        seedTraceBatch(tomato, wh1, "BATCH-TOM-2026-01", "QR-AGRI-TOMATO-001", "INSPECTOR_VERIFIED",
            "Passed Brix 5.4 sugar & pesticide screen at Pune Cold-Chain Hub A");
        seedTraceBatch(mango, wh1, "BATCH-MNG-2026-02", "QR-AGRI-MANGO-002", "SELF_DECLARED",
            "Farmer self-declared orchard ripeness grade — pending lab certificate");

        MarketDataSourceEntity src = new MarketDataSourceEntity();
        src.setSourceName("AGMARKNET Sample Feed (Demo)");
        src.setIsLiveApi(false);
        src.setDisclaimer("Sample/demo market intelligence feed shown for offline demonstration; not live mandi exchange telemetry.");
        src = srcRepo.save(src);

        savePrice(src.getId(), "Tomatoes (Hybrid)", "Pune APMC", "2400.00", "3100.00", "3600.00", "UPWARD");
        savePrice(src.getId(), "Alphonso Mango", "Ratnagiri / Pune", "8500.00", "11200.00", "14000.00", "HIGH_DEMAND");
        savePrice(src.getId(), "Indrayani Rice", "Maval Mandi", "5200.00", "5800.00", "6400.00", "STABLE");

        NotificationEntity n = new NotificationEntity();
        n.setUserId(customer.getId());
        n.setType("HYPERLOCAL_HARVEST");
        n.setTitle("Fresh Harvest Within 6 km");
        n.setMessage("Sahyadri Valley Farm listed Vine-Ripened Roma Tomatoes (QR: QR-AGRI-TOMATO-001).");
        notifRepo.save(n);

        System.out.println("[AgriConnect Seed] Seeded 6 RBAC accounts, hyperlocal farms, warehouses, QR batches & AGMARKNET sample feed.");
    }

    private RoleEntity saveRole(String name, String desc) {
        RoleEntity r = new RoleEntity(); r.setName(name); r.setDescription(desc); return roleRepo.save(r);
    }

    private UserEntity createUser(String name, String email, RoleEntity role) {
        UserEntity u = new UserEntity();
        u.setFullName(name); u.setEmail(email); u.setPasswordHash(passwordEncoder.encode(resolveSeedCredential())); u.setRoles(Set.of(role));
        return userRepo.save(u);
    }

    private ProductCategoryEntity saveCat(String name, String desc) {
        ProductCategoryEntity c = new ProductCategoryEntity(); c.setName(name); c.setDescription(desc); return catRepo.save(c);
    }

    private ProductEntity saveProd(Long farmerId, Long farmId, Long catId, String name, String desc, String unit, String retail, String wholesale, int qty, boolean org, String grade) {
        ProductEntity p = new ProductEntity();
        p.setFarmerUserId(farmerId); p.setFarmId(farmId); p.setCategoryId(catId);
        p.setName(name); p.setDescription(desc); p.setUnitName(unit);
        p.setRetailPrice(new BigDecimal(retail)); p.setWholesalePrice(new BigDecimal(wholesale));
        p.setOrganicFlag(org); p.setQualityGrade(grade); p.setHarvestDate(LocalDate.now().toString());
        p = prodRepo.save(p);
        InventoryEntity inv = new InventoryEntity();
        inv.setProductId(p.getId()); inv.setAvailableQty(qty); inv.setLowStockThreshold(25);
        invRepo.save(inv);
        return p;
    }

    private void seedTraceBatch(ProductEntity prod, WarehouseEntity wh, String code, String qrToken, String status, String notes) {
        ProductBatchEntity b = new ProductBatchEntity();
        b.setBatchCode(code); b.setProductId(prod.getId()); b.setWarehouseId(wh.getId());
        b.setHarvestDate(LocalDate.now().toString()); b.setPackagedDate(LocalDate.now().toString());
        b.setQuantityKg(150.0); b.setQrToken(qrToken);
        b = batchRepo.save(b);

        ProductQualityRecordEntity qr = new ProductQualityRecordEntity();
        qr.setBatchId(b.getId()); qr.setGrade(prod.getQualityGrade()); qr.setInspectionStatus(status); qr.setInspectorNotes(notes);
        qualityRepo.save(qr);

        TraceabilityRecordEntity tr = new TraceabilityRecordEntity();
        tr.setQrToken(qrToken); tr.setBatchId(b.getId());
        tr.setJourneySummary("Harvested -> QA Graded (" + status + ") -> Stored at " + wh.getName());
        tr.setVerificationDisclaimer("Self-declared farmer attributes remain distinct from INSPECTOR_VERIFIED records.");
        traceRepo.save(tr);
    }

    private void savePrice(Long srcId, String crop, String region, String minP, String modalP, String maxP, String trend) {
        MarketPriceEntity mp = new MarketPriceEntity();
        mp.setSourceId(srcId); mp.setCropName(crop); mp.setMandiRegion(region);
        mp.setMinPrice(new BigDecimal(minP)); mp.setModalPrice(new BigDecimal(modalP)); mp.setMaxPrice(new BigDecimal(maxP));
        mp.setDemandTrend(trend);
        priceRepo.save(mp);
    }
}
