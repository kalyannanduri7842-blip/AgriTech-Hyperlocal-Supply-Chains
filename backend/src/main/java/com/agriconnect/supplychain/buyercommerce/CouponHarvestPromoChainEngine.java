package com.agriconnect.supplychain.buyercommerce;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CouponHarvestPromoChainEngine {

    public record CouponHarvestPromoControlSpec(
        String controlCode,
        String operationTag,
        String slaProfile,
        String cropVertical,
        int targetWindowMins,
        int tierPriority,
        double weightFactor,
        double complianceMinPct,
        String traceabilityPin
    ) {}

    public record CouponHarvestPromoComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<CouponHarvestPromoControlSpec> exceptionsFound
    ) {}

    private final Map<String, CouponHarvestPromoControlSpec> specLedger = new LinkedHashMap<>();

    public CouponHarvestPromoChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<CouponHarvestPromoControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public CouponHarvestPromoComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<CouponHarvestPromoControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new CouponHarvestPromoComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<CouponHarvestPromoControlSpec> loadHarvestStageSpecs() {
        List<CouponHarvestPromoControlSpec> rows = new ArrayList<>(22);
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_001",
            "first_b2b_order_fpoaggregation",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            48,
            2,
            1.15,
            96.4,
            "CouponHarvestPromo_FpoAggregation_first_b2b_order_Lot001"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_002",
            "bumper_crop_disc_packhouseline",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            76,
            3,
            1.3,
            93.0,
            "CouponHarvestPromo_PackhouseLine_bumper_crop_disc_Lot002"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_003",
            "min_weight_25kg_reefertrunkline",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            119,
            4,
            1.45,
            89.2,
            "CouponHarvestPromo_ReeferTrunkLine_min_weight_25kg_Lot003"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_004",
            "city_geo_fence_hyperlocaldarkstore",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            172,
            5,
            1.6,
            84.7,
            "CouponHarvestPromo_HyperlocalDarkStore_city_geo_fence_Lot004"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_005",
            "abuse_device_cap_horecakitchensupply",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            235,
            1,
            1.75,
            80.2,
            "CouponHarvestPromo_HorecaKitchenSupply_abuse_device_cap_Lot005"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_006",
            "first_b2b_order_mandispotauction",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            48,
            2,
            1.9,
            97.0,
            "CouponHarvestPromo_MandiSpotAuction_first_b2b_order_Lot006"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_007",
            "bumper_crop_disc_pulpprocessingdiv",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            66,
            3,
            2.05,
            96.4,
            "CouponHarvestPromo_PulpProcessingDiv_bumper_crop_disc_Lot007"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_008",
            "min_weight_25kg_villagecollection",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            94,
            4,
            1.0,
            93.0,
            "CouponHarvestPromo_VillageCollection_min_weight_25kg_Lot008"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_009",
            "city_geo_fence_hydrocoolingbay",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            137,
            5,
            1.15,
            89.2,
            "CouponHarvestPromo_HydroCoolingBay_city_geo_fence_Lot009"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_010",
            "abuse_device_cap_controlledatmos",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            190,
            1,
            1.3,
            84.7,
            "CouponHarvestPromo_ControlledAtmos_abuse_device_cap_Lot010"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_011",
            "first_b2b_order_citycrossdock",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            253,
            2,
            1.45,
            80.2,
            "CouponHarvestPromo_CityCrossDock_first_b2b_order_Lot011"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_012",
            "bumper_crop_disc_kiranamorningdrop",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            66,
            3,
            1.6,
            97.0,
            "CouponHarvestPromo_KiranaMorningDrop_bumper_crop_disc_Lot012"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_013",
            "min_weight_25kg_directharvestbox",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            84,
            4,
            1.75,
            96.4,
            "CouponHarvestPromo_DirectHarvestBox_min_weight_25kg_Lot013"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_014",
            "city_geo_fence_exportphytolane",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            112,
            5,
            1.9,
            93.0,
            "CouponHarvestPromo_ExportPhytoLane_city_geo_fence_Lot014"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_015",
            "abuse_device_cap_foodbankrecovery",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            155,
            1,
            2.05,
            89.2,
            "CouponHarvestPromo_FoodBankRecovery_abuse_device_cap_Lot015"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_016",
            "first_b2b_order_fpoaggregation",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            208,
            2,
            1.0,
            84.7,
            "CouponHarvestPromo_FpoAggregation_first_b2b_order_Lot016"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_017",
            "bumper_crop_disc_packhouseline",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            271,
            3,
            1.15,
            80.2,
            "CouponHarvestPromo_PackhouseLine_bumper_crop_disc_Lot017"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_018",
            "min_weight_25kg_reefertrunkline",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            84,
            4,
            1.3,
            97.0,
            "CouponHarvestPromo_ReeferTrunkLine_min_weight_25kg_Lot018"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_019",
            "city_geo_fence_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            45,
            5,
            1.45,
            96.4,
            "CouponHarvestPromo_HyperlocalDarkStore_city_geo_fence_Lot019"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_020",
            "abuse_device_cap_horecakitchensupply",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            73,
            1,
            1.6,
            93.0,
            "CouponHarvestPromo_HorecaKitchenSupply_abuse_device_cap_Lot020"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_021",
            "first_b2b_order_mandispotauction",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            116,
            2,
            1.75,
            89.2,
            "CouponHarvestPromo_MandiSpotAuction_first_b2b_order_Lot021"
        ));
        return rows;
    }

    private static List<CouponHarvestPromoControlSpec> loadSortingStageSpecs() {
        List<CouponHarvestPromoControlSpec> rows = new ArrayList<>(22);
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_022",
            "bumper_crop_disc_hyperlocaldarkstore",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "TableGrapes_CouponHarvestPromo",
            229,
            3,
            1.9,
            81.4,
            "CouponHarvestPromo_HyperlocalDarkStore_bumper_crop_disc_Lot022"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_023",
            "min_weight_25kg_horecakitchensupply",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "HighOilGroundnut_CouponHarvestPromo",
            42,
            4,
            2.05,
            93.2,
            "CouponHarvestPromo_HorecaKitchenSupply_min_weight_25kg_Lot023"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_024",
            "city_geo_fence_mandispotauction",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "LeafyGreens_CouponHarvestPromo",
            60,
            5,
            1.0,
            97.0,
            "CouponHarvestPromo_MandiSpotAuction_city_geo_fence_Lot024"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_025",
            "abuse_device_cap_pulpprocessingdiv",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "BasmatiPaddy_CouponHarvestPromo",
            88,
            1,
            1.15,
            94.2,
            "CouponHarvestPromo_PulpProcessingDiv_abuse_device_cap_Lot025"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_026",
            "first_b2b_order_villagecollection",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "ExoticBerries_CouponHarvestPromo",
            131,
            2,
            1.3,
            90.4,
            "CouponHarvestPromo_VillageCollection_first_b2b_order_Lot026"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_027",
            "bumper_crop_disc_hydrocoolingbay",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "TableGrapes_CouponHarvestPromo",
            184,
            3,
            1.45,
            85.9,
            "CouponHarvestPromo_HydroCoolingBay_bumper_crop_disc_Lot027"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_028",
            "min_weight_25kg_controlledatmos",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "HighOilGroundnut_CouponHarvestPromo",
            247,
            4,
            1.6,
            81.4,
            "CouponHarvestPromo_ControlledAtmos_min_weight_25kg_Lot028"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_029",
            "city_geo_fence_citycrossdock",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "LeafyGreens_CouponHarvestPromo",
            60,
            5,
            1.75,
            93.2,
            "CouponHarvestPromo_CityCrossDock_city_geo_fence_Lot029"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_030",
            "abuse_device_cap_kiranamorningdrop",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "BasmatiPaddy_CouponHarvestPromo",
            78,
            1,
            1.9,
            97.0,
            "CouponHarvestPromo_KiranaMorningDrop_abuse_device_cap_Lot030"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_031",
            "first_b2b_order_directharvestbox",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "ExoticBerries_CouponHarvestPromo",
            106,
            2,
            2.05,
            94.2,
            "CouponHarvestPromo_DirectHarvestBox_first_b2b_order_Lot031"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_032",
            "bumper_crop_disc_exportphytolane",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "TableGrapes_CouponHarvestPromo",
            149,
            3,
            1.0,
            90.4,
            "CouponHarvestPromo_ExportPhytoLane_bumper_crop_disc_Lot032"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_033",
            "min_weight_25kg_foodbankrecovery",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "HighOilGroundnut_CouponHarvestPromo",
            202,
            4,
            1.15,
            85.9,
            "CouponHarvestPromo_FoodBankRecovery_min_weight_25kg_Lot033"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_034",
            "city_geo_fence_fpoaggregation",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "LeafyGreens_CouponHarvestPromo",
            265,
            5,
            1.3,
            81.4,
            "CouponHarvestPromo_FpoAggregation_city_geo_fence_Lot034"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_035",
            "abuse_device_cap_packhouseline",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "BasmatiPaddy_CouponHarvestPromo",
            78,
            1,
            1.45,
            93.2,
            "CouponHarvestPromo_PackhouseLine_abuse_device_cap_Lot035"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_036",
            "first_b2b_order_reefertrunkline",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "ExoticBerries_CouponHarvestPromo",
            96,
            2,
            1.6,
            97.0,
            "CouponHarvestPromo_ReeferTrunkLine_first_b2b_order_Lot036"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_037",
            "bumper_crop_disc_hyperlocaldarkstore",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "TableGrapes_CouponHarvestPromo",
            124,
            3,
            1.75,
            94.2,
            "CouponHarvestPromo_HyperlocalDarkStore_bumper_crop_disc_Lot037"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_038",
            "min_weight_25kg_horecakitchensupply",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "HighOilGroundnut_CouponHarvestPromo",
            110,
            4,
            1.9,
            90.4,
            "CouponHarvestPromo_HorecaKitchenSupply_min_weight_25kg_Lot038"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_039",
            "city_geo_fence_mandispotauction",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "LeafyGreens_CouponHarvestPromo",
            163,
            5,
            2.05,
            85.9,
            "CouponHarvestPromo_MandiSpotAuction_city_geo_fence_Lot039"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_040",
            "abuse_device_cap_pulpprocessingdiv",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "BasmatiPaddy_CouponHarvestPromo",
            226,
            1,
            1.0,
            81.4,
            "CouponHarvestPromo_PulpProcessingDiv_abuse_device_cap_Lot040"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_041",
            "first_b2b_order_villagecollection",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "ExoticBerries_CouponHarvestPromo",
            39,
            2,
            1.15,
            93.2,
            "CouponHarvestPromo_VillageCollection_first_b2b_order_Lot041"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_042",
            "bumper_crop_disc_hydrocoolingbay",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "TableGrapes_CouponHarvestPromo",
            57,
            3,
            1.3,
            97.0,
            "CouponHarvestPromo_HydroCoolingBay_bumper_crop_disc_Lot042"
        ));
        return rows;
    }

    private static List<CouponHarvestPromoControlSpec> loadColdTransitStageSpecs() {
        List<CouponHarvestPromoControlSpec> rows = new ArrayList<>(22);
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_043",
            "min_weight_25kg_pulpprocessingdiv",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            125,
            4,
            1.45,
            91.6,
            "CouponHarvestPromo_PulpProcessingDiv_min_weight_25kg_Lot043"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_044",
            "city_geo_fence_villagecollection",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            178,
            5,
            1.6,
            87.1,
            "CouponHarvestPromo_VillageCollection_city_geo_fence_Lot044"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_045",
            "abuse_device_cap_hydrocoolingbay",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            241,
            1,
            1.75,
            82.6,
            "CouponHarvestPromo_HydroCoolingBay_abuse_device_cap_Lot045"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_046",
            "first_b2b_order_controlledatmos",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            54,
            2,
            1.9,
            94.4,
            "CouponHarvestPromo_ControlledAtmos_first_b2b_order_Lot046"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_047",
            "bumper_crop_disc_citycrossdock",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            72,
            3,
            2.05,
            91.6,
            "CouponHarvestPromo_CityCrossDock_bumper_crop_disc_Lot047"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_048",
            "min_weight_25kg_kiranamorningdrop",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            100,
            4,
            1.0,
            95.4,
            "CouponHarvestPromo_KiranaMorningDrop_min_weight_25kg_Lot048"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_049",
            "city_geo_fence_directharvestbox",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            143,
            5,
            1.15,
            91.6,
            "CouponHarvestPromo_DirectHarvestBox_city_geo_fence_Lot049"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_050",
            "abuse_device_cap_exportphytolane",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            196,
            1,
            1.3,
            87.1,
            "CouponHarvestPromo_ExportPhytoLane_abuse_device_cap_Lot050"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_051",
            "first_b2b_order_foodbankrecovery",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            259,
            2,
            1.45,
            82.6,
            "CouponHarvestPromo_FoodBankRecovery_first_b2b_order_Lot051"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_052",
            "bumper_crop_disc_fpoaggregation",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            72,
            3,
            1.6,
            94.4,
            "CouponHarvestPromo_FpoAggregation_bumper_crop_disc_Lot052"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_053",
            "min_weight_25kg_packhouseline",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            90,
            4,
            1.75,
            91.6,
            "CouponHarvestPromo_PackhouseLine_min_weight_25kg_Lot053"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_054",
            "city_geo_fence_reefertrunkline",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            118,
            5,
            1.9,
            95.4,
            "CouponHarvestPromo_ReeferTrunkLine_city_geo_fence_Lot054"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_055",
            "abuse_device_cap_hyperlocaldarkstore",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            161,
            1,
            2.05,
            91.6,
            "CouponHarvestPromo_HyperlocalDarkStore_abuse_device_cap_Lot055"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_056",
            "first_b2b_order_horecakitchensupply",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            214,
            2,
            1.0,
            87.1,
            "CouponHarvestPromo_HorecaKitchenSupply_first_b2b_order_Lot056"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_057",
            "bumper_crop_disc_mandispotauction",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            220,
            3,
            1.15,
            82.6,
            "CouponHarvestPromo_MandiSpotAuction_bumper_crop_disc_Lot057"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_058",
            "min_weight_25kg_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            33,
            4,
            1.3,
            94.4,
            "CouponHarvestPromo_PulpProcessingDiv_min_weight_25kg_Lot058"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_059",
            "city_geo_fence_villagecollection",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            51,
            5,
            1.45,
            91.6,
            "CouponHarvestPromo_VillageCollection_city_geo_fence_Lot059"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_060",
            "abuse_device_cap_hydrocoolingbay",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            79,
            1,
            1.6,
            95.4,
            "CouponHarvestPromo_HydroCoolingBay_abuse_device_cap_Lot060"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_061",
            "first_b2b_order_controlledatmos",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            122,
            2,
            1.75,
            91.6,
            "CouponHarvestPromo_ControlledAtmos_first_b2b_order_Lot061"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_062",
            "bumper_crop_disc_citycrossdock",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            175,
            3,
            1.9,
            87.1,
            "CouponHarvestPromo_CityCrossDock_bumper_crop_disc_Lot062"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_063",
            "min_weight_25kg_kiranamorningdrop",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            238,
            4,
            2.05,
            82.6,
            "CouponHarvestPromo_KiranaMorningDrop_min_weight_25kg_Lot063"
        ));
        return rows;
    }

    private static List<CouponHarvestPromoControlSpec> loadDarkStoreStageSpecs() {
        List<CouponHarvestPromoControlSpec> rows = new ArrayList<>(22);
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_064",
            "city_geo_fence_controlledatmos",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "BasmatiPaddy_CouponHarvestPromo",
            66,
            5,
            1.0,
            92.8,
            "CouponHarvestPromo_ControlledAtmos_city_geo_fence_Lot064"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_065",
            "abuse_device_cap_citycrossdock",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "ExoticBerries_CouponHarvestPromo",
            94,
            1,
            1.15,
            89.4,
            "CouponHarvestPromo_CityCrossDock_abuse_device_cap_Lot065"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_066",
            "first_b2b_order_kiranamorningdrop",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "TableGrapes_CouponHarvestPromo",
            137,
            2,
            1.3,
            92.8,
            "CouponHarvestPromo_KiranaMorningDrop_first_b2b_order_Lot066"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_067",
            "bumper_crop_disc_directharvestbox",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "HighOilGroundnut_CouponHarvestPromo",
            190,
            3,
            1.45,
            88.3,
            "CouponHarvestPromo_DirectHarvestBox_bumper_crop_disc_Lot067"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_068",
            "min_weight_25kg_exportphytolane",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "LeafyGreens_CouponHarvestPromo",
            253,
            4,
            1.6,
            83.8,
            "CouponHarvestPromo_ExportPhytoLane_min_weight_25kg_Lot068"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_069",
            "city_geo_fence_foodbankrecovery",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "BasmatiPaddy_CouponHarvestPromo",
            66,
            5,
            1.75,
            95.6,
            "CouponHarvestPromo_FoodBankRecovery_city_geo_fence_Lot069"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_070",
            "abuse_device_cap_fpoaggregation",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "ExoticBerries_CouponHarvestPromo",
            84,
            1,
            1.9,
            92.8,
            "CouponHarvestPromo_FpoAggregation_abuse_device_cap_Lot070"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_071",
            "first_b2b_order_packhouseline",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "TableGrapes_CouponHarvestPromo",
            112,
            2,
            2.05,
            89.4,
            "CouponHarvestPromo_PackhouseLine_first_b2b_order_Lot071"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_072",
            "bumper_crop_disc_reefertrunkline",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "HighOilGroundnut_CouponHarvestPromo",
            155,
            3,
            1.0,
            92.8,
            "CouponHarvestPromo_ReeferTrunkLine_bumper_crop_disc_Lot072"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_073",
            "min_weight_25kg_hyperlocaldarkstore",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "LeafyGreens_CouponHarvestPromo",
            208,
            4,
            1.15,
            88.3,
            "CouponHarvestPromo_HyperlocalDarkStore_min_weight_25kg_Lot073"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_074",
            "city_geo_fence_horecakitchensupply",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "BasmatiPaddy_CouponHarvestPromo",
            271,
            5,
            1.3,
            83.8,
            "CouponHarvestPromo_HorecaKitchenSupply_city_geo_fence_Lot074"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_075",
            "abuse_device_cap_mandispotauction",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "ExoticBerries_CouponHarvestPromo",
            84,
            1,
            1.45,
            95.6,
            "CouponHarvestPromo_MandiSpotAuction_abuse_device_cap_Lot075"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_076",
            "first_b2b_order_pulpprocessingdiv",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "TableGrapes_CouponHarvestPromo",
            45,
            2,
            1.6,
            92.8,
            "CouponHarvestPromo_PulpProcessingDiv_first_b2b_order_Lot076"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_077",
            "bumper_crop_disc_villagecollection",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "HighOilGroundnut_CouponHarvestPromo",
            73,
            3,
            1.75,
            89.4,
            "CouponHarvestPromo_VillageCollection_bumper_crop_disc_Lot077"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_078",
            "min_weight_25kg_hydrocoolingbay",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "LeafyGreens_CouponHarvestPromo",
            116,
            4,
            1.9,
            92.8,
            "CouponHarvestPromo_HydroCoolingBay_min_weight_25kg_Lot078"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_079",
            "city_geo_fence_controlledatmos",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "BasmatiPaddy_CouponHarvestPromo",
            169,
            5,
            2.05,
            88.3,
            "CouponHarvestPromo_ControlledAtmos_city_geo_fence_Lot079"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_080",
            "abuse_device_cap_citycrossdock",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "ExoticBerries_CouponHarvestPromo",
            232,
            1,
            1.0,
            83.8,
            "CouponHarvestPromo_CityCrossDock_abuse_device_cap_Lot080"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_081",
            "first_b2b_order_kiranamorningdrop",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "TableGrapes_CouponHarvestPromo",
            45,
            2,
            1.15,
            95.6,
            "CouponHarvestPromo_KiranaMorningDrop_first_b2b_order_Lot081"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_082",
            "bumper_crop_disc_directharvestbox",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "HighOilGroundnut_CouponHarvestPromo",
            63,
            3,
            1.3,
            92.8,
            "CouponHarvestPromo_DirectHarvestBox_bumper_crop_disc_Lot082"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_083",
            "min_weight_25kg_exportphytolane",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "LeafyGreens_CouponHarvestPromo",
            91,
            4,
            1.45,
            89.4,
            "CouponHarvestPromo_ExportPhytoLane_min_weight_25kg_Lot083"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_084",
            "city_geo_fence_foodbankrecovery",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "BasmatiPaddy_CouponHarvestPromo",
            134,
            5,
            1.6,
            92.8,
            "CouponHarvestPromo_FoodBankRecovery_city_geo_fence_Lot084"
        ));
        return rows;
    }

    private static List<CouponHarvestPromoControlSpec> loadSettlementStageSpecs() {
        List<CouponHarvestPromoControlSpec> rows = new ArrayList<>(22);
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_085",
            "abuse_device_cap_directharvestbox",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            247,
            1,
            1.75,
            85.0,
            "CouponHarvestPromo_DirectHarvestBox_abuse_device_cap_Lot085"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_086",
            "first_b2b_order_exportphytolane",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            60,
            2,
            1.9,
            96.8,
            "CouponHarvestPromo_ExportPhytoLane_first_b2b_order_Lot086"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_087",
            "bumper_crop_disc_foodbankrecovery",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            78,
            3,
            2.05,
            94.0,
            "CouponHarvestPromo_FoodBankRecovery_bumper_crop_disc_Lot087"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_088",
            "min_weight_25kg_fpoaggregation",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            106,
            4,
            1.0,
            90.6,
            "CouponHarvestPromo_FpoAggregation_min_weight_25kg_Lot088"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_089",
            "city_geo_fence_packhouseline",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            149,
            5,
            1.15,
            86.8,
            "CouponHarvestPromo_PackhouseLine_city_geo_fence_Lot089"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_090",
            "abuse_device_cap_reefertrunkline",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            202,
            1,
            1.3,
            89.5,
            "CouponHarvestPromo_ReeferTrunkLine_abuse_device_cap_Lot090"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_091",
            "first_b2b_order_hyperlocaldarkstore",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            265,
            2,
            1.45,
            85.0,
            "CouponHarvestPromo_HyperlocalDarkStore_first_b2b_order_Lot091"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_092",
            "bumper_crop_disc_horecakitchensupply",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            78,
            3,
            1.6,
            96.8,
            "CouponHarvestPromo_HorecaKitchenSupply_bumper_crop_disc_Lot092"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_093",
            "min_weight_25kg_mandispotauction",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            96,
            4,
            1.75,
            94.0,
            "CouponHarvestPromo_MandiSpotAuction_min_weight_25kg_Lot093"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_094",
            "city_geo_fence_pulpprocessingdiv",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            124,
            5,
            1.9,
            90.6,
            "CouponHarvestPromo_PulpProcessingDiv_city_geo_fence_Lot094"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_095",
            "abuse_device_cap_villagecollection",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            110,
            1,
            2.05,
            86.8,
            "CouponHarvestPromo_VillageCollection_abuse_device_cap_Lot095"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_096",
            "first_b2b_order_hydrocoolingbay",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            163,
            2,
            1.0,
            89.5,
            "CouponHarvestPromo_HydroCoolingBay_first_b2b_order_Lot096"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_097",
            "bumper_crop_disc_controlledatmos",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            226,
            3,
            1.15,
            85.0,
            "CouponHarvestPromo_ControlledAtmos_bumper_crop_disc_Lot097"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_098",
            "min_weight_25kg_citycrossdock",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            39,
            4,
            1.3,
            96.8,
            "CouponHarvestPromo_CityCrossDock_min_weight_25kg_Lot098"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_099",
            "city_geo_fence_kiranamorningdrop",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            57,
            5,
            1.45,
            94.0,
            "CouponHarvestPromo_KiranaMorningDrop_city_geo_fence_Lot099"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_100",
            "abuse_device_cap_directharvestbox",
            "UPI_T1_SETTLE_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            85,
            1,
            1.6,
            90.6,
            "CouponHarvestPromo_DirectHarvestBox_abuse_device_cap_Lot100"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_first_b2b_order_101",
            "first_b2b_order_exportphytolane",
            "IOT_LORA_POLL_COUPONHARVESTPROMO",
            "SpiceCardamom_CouponHarvestPromo",
            128,
            2,
            1.75,
            86.8,
            "CouponHarvestPromo_ExportPhytoLane_first_b2b_order_Lot101"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_bumper_crop_disc_102",
            "bumper_crop_disc_foodbankrecovery",
            "VRP_MILK_RUN_COUPONHARVESTPROMO",
            "CitrusOrchards_CouponHarvestPromo",
            181,
            3,
            1.9,
            89.5,
            "CouponHarvestPromo_FoodBankRecovery_bumper_crop_disc_Lot102"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_min_weight_25kg_103",
            "min_weight_25kg_fpoaggregation",
            "COA_MRL_ASSAY_COUPONHARVESTPROMO",
            "A2DairyColdChain_CouponHarvestPromo",
            244,
            4,
            2.05,
            85.0,
            "CouponHarvestPromo_FpoAggregation_min_weight_25kg_Lot103"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_city_geo_fence_104",
            "city_geo_fence_packhouseline",
            "COLD_CHAIN_2_4C_COUPONHARVESTPROMO",
            "SolanaceousVeg_CouponHarvestPromo",
            57,
            5,
            1.0,
            96.8,
            "CouponHarvestPromo_PackhouseLine_city_geo_fence_Lot104"
        ));
        rows.add(new CouponHarvestPromoControlSpec(
            "ac_coupon_harvest_promo_abuse_device_cap_105",
            "abuse_device_cap_reefertrunkline",
            "FEFO_LOT_LOCK_COUPONHARVESTPROMO",
            "DurumWheat_CouponHarvestPromo",
            75,
            1,
            1.15,
            94.0,
            "CouponHarvestPromo_ReeferTrunkLine_abuse_device_cap_Lot105"
        ));
        return rows;
    }

    public double computeCouponHarvestPromoFirstB2bOrderYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CouponHarvestPromo.first_b2b_order");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCouponHarvestPromoBumperCropDiscYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CouponHarvestPromo.bumper_crop_disc");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCouponHarvestPromoMinWeight25kgYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CouponHarvestPromo.min_weight_25kg");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCouponHarvestPromoCityGeoFenceYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CouponHarvestPromo.city_geo_fence");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCouponHarvestPromoAbuseDeviceCapYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CouponHarvestPromo.abuse_device_cap");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
