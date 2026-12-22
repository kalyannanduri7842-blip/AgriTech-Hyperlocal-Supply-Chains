package com.agriconnect.supplychain.harvestsupply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SurplusGlutRouterChainEngine {

    public record SurplusGlutRouterControlSpec(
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

    public record SurplusGlutRouterComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<SurplusGlutRouterControlSpec> exceptionsFound
    ) {}

    private final Map<String, SurplusGlutRouterControlSpec> specLedger = new LinkedHashMap<>();

    public SurplusGlutRouterChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<SurplusGlutRouterControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public SurplusGlutRouterComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<SurplusGlutRouterControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new SurplusGlutRouterComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<SurplusGlutRouterControlSpec> loadHarvestStageSpecs() {
        List<SurplusGlutRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_001",
            "processing_pulp_div_fpoaggregation",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            48,
            2,
            1.15,
            96.4,
            "SurplusGlutRouter_FpoAggregation_processing_pulp_div_Lot001"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_002",
            "cold_storage_lock_packhouseline",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            76,
            3,
            1.3,
            93.0,
            "SurplusGlutRouter_PackhouseLine_cold_storage_lock_Lot002"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_003",
            "ngo_foodbank_match_reefertrunkline",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            119,
            4,
            1.45,
            89.2,
            "SurplusGlutRouter_ReeferTrunkLine_ngo_foodbank_match_Lot003"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_004",
            "intercity_backhaul_hyperlocaldarkstore",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            172,
            5,
            1.6,
            84.7,
            "SurplusGlutRouter_HyperlocalDarkStore_intercity_backhaul_Lot004"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_005",
            "price_support_trig_horecakitchensupply",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            235,
            1,
            1.75,
            80.2,
            "SurplusGlutRouter_HorecaKitchenSupply_price_support_trig_Lot005"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_006",
            "processing_pulp_div_mandispotauction",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            48,
            2,
            1.9,
            97.0,
            "SurplusGlutRouter_MandiSpotAuction_processing_pulp_div_Lot006"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_007",
            "cold_storage_lock_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            66,
            3,
            2.05,
            96.4,
            "SurplusGlutRouter_PulpProcessingDiv_cold_storage_lock_Lot007"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_008",
            "ngo_foodbank_match_villagecollection",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            94,
            4,
            1.0,
            93.0,
            "SurplusGlutRouter_VillageCollection_ngo_foodbank_match_Lot008"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_009",
            "intercity_backhaul_hydrocoolingbay",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            137,
            5,
            1.15,
            89.2,
            "SurplusGlutRouter_HydroCoolingBay_intercity_backhaul_Lot009"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_010",
            "price_support_trig_controlledatmos",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            190,
            1,
            1.3,
            84.7,
            "SurplusGlutRouter_ControlledAtmos_price_support_trig_Lot010"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_011",
            "processing_pulp_div_citycrossdock",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            253,
            2,
            1.45,
            80.2,
            "SurplusGlutRouter_CityCrossDock_processing_pulp_div_Lot011"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_012",
            "cold_storage_lock_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            66,
            3,
            1.6,
            97.0,
            "SurplusGlutRouter_KiranaMorningDrop_cold_storage_lock_Lot012"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_013",
            "ngo_foodbank_match_directharvestbox",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            84,
            4,
            1.75,
            96.4,
            "SurplusGlutRouter_DirectHarvestBox_ngo_foodbank_match_Lot013"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_014",
            "intercity_backhaul_exportphytolane",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            112,
            5,
            1.9,
            93.0,
            "SurplusGlutRouter_ExportPhytoLane_intercity_backhaul_Lot014"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_015",
            "price_support_trig_foodbankrecovery",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            155,
            1,
            2.05,
            89.2,
            "SurplusGlutRouter_FoodBankRecovery_price_support_trig_Lot015"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_016",
            "processing_pulp_div_fpoaggregation",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            208,
            2,
            1.0,
            84.7,
            "SurplusGlutRouter_FpoAggregation_processing_pulp_div_Lot016"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_017",
            "cold_storage_lock_packhouseline",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            271,
            3,
            1.15,
            80.2,
            "SurplusGlutRouter_PackhouseLine_cold_storage_lock_Lot017"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_018",
            "ngo_foodbank_match_reefertrunkline",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            84,
            4,
            1.3,
            97.0,
            "SurplusGlutRouter_ReeferTrunkLine_ngo_foodbank_match_Lot018"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_019",
            "intercity_backhaul_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            45,
            5,
            1.45,
            96.4,
            "SurplusGlutRouter_HyperlocalDarkStore_intercity_backhaul_Lot019"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_020",
            "price_support_trig_horecakitchensupply",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            73,
            1,
            1.6,
            93.0,
            "SurplusGlutRouter_HorecaKitchenSupply_price_support_trig_Lot020"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_021",
            "processing_pulp_div_mandispotauction",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            116,
            2,
            1.75,
            89.2,
            "SurplusGlutRouter_MandiSpotAuction_processing_pulp_div_Lot021"
        ));
        return rows;
    }

    private static List<SurplusGlutRouterControlSpec> loadSortingStageSpecs() {
        List<SurplusGlutRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_022",
            "cold_storage_lock_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "TableGrapes_SurplusGlutRouter",
            229,
            3,
            1.9,
            81.4,
            "SurplusGlutRouter_HyperlocalDarkStore_cold_storage_lock_Lot022"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_023",
            "ngo_foodbank_match_horecakitchensupply",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "HighOilGroundnut_SurplusGlutRouter",
            42,
            4,
            2.05,
            93.2,
            "SurplusGlutRouter_HorecaKitchenSupply_ngo_foodbank_match_Lot023"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_024",
            "intercity_backhaul_mandispotauction",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "LeafyGreens_SurplusGlutRouter",
            60,
            5,
            1.0,
            97.0,
            "SurplusGlutRouter_MandiSpotAuction_intercity_backhaul_Lot024"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_025",
            "price_support_trig_pulpprocessingdiv",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "BasmatiPaddy_SurplusGlutRouter",
            88,
            1,
            1.15,
            94.2,
            "SurplusGlutRouter_PulpProcessingDiv_price_support_trig_Lot025"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_026",
            "processing_pulp_div_villagecollection",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "ExoticBerries_SurplusGlutRouter",
            131,
            2,
            1.3,
            90.4,
            "SurplusGlutRouter_VillageCollection_processing_pulp_div_Lot026"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_027",
            "cold_storage_lock_hydrocoolingbay",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "TableGrapes_SurplusGlutRouter",
            184,
            3,
            1.45,
            85.9,
            "SurplusGlutRouter_HydroCoolingBay_cold_storage_lock_Lot027"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_028",
            "ngo_foodbank_match_controlledatmos",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "HighOilGroundnut_SurplusGlutRouter",
            247,
            4,
            1.6,
            81.4,
            "SurplusGlutRouter_ControlledAtmos_ngo_foodbank_match_Lot028"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_029",
            "intercity_backhaul_citycrossdock",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "LeafyGreens_SurplusGlutRouter",
            60,
            5,
            1.75,
            93.2,
            "SurplusGlutRouter_CityCrossDock_intercity_backhaul_Lot029"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_030",
            "price_support_trig_kiranamorningdrop",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "BasmatiPaddy_SurplusGlutRouter",
            78,
            1,
            1.9,
            97.0,
            "SurplusGlutRouter_KiranaMorningDrop_price_support_trig_Lot030"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_031",
            "processing_pulp_div_directharvestbox",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "ExoticBerries_SurplusGlutRouter",
            106,
            2,
            2.05,
            94.2,
            "SurplusGlutRouter_DirectHarvestBox_processing_pulp_div_Lot031"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_032",
            "cold_storage_lock_exportphytolane",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "TableGrapes_SurplusGlutRouter",
            149,
            3,
            1.0,
            90.4,
            "SurplusGlutRouter_ExportPhytoLane_cold_storage_lock_Lot032"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_033",
            "ngo_foodbank_match_foodbankrecovery",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "HighOilGroundnut_SurplusGlutRouter",
            202,
            4,
            1.15,
            85.9,
            "SurplusGlutRouter_FoodBankRecovery_ngo_foodbank_match_Lot033"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_034",
            "intercity_backhaul_fpoaggregation",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "LeafyGreens_SurplusGlutRouter",
            265,
            5,
            1.3,
            81.4,
            "SurplusGlutRouter_FpoAggregation_intercity_backhaul_Lot034"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_035",
            "price_support_trig_packhouseline",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "BasmatiPaddy_SurplusGlutRouter",
            78,
            1,
            1.45,
            93.2,
            "SurplusGlutRouter_PackhouseLine_price_support_trig_Lot035"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_036",
            "processing_pulp_div_reefertrunkline",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "ExoticBerries_SurplusGlutRouter",
            96,
            2,
            1.6,
            97.0,
            "SurplusGlutRouter_ReeferTrunkLine_processing_pulp_div_Lot036"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_037",
            "cold_storage_lock_hyperlocaldarkstore",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "TableGrapes_SurplusGlutRouter",
            124,
            3,
            1.75,
            94.2,
            "SurplusGlutRouter_HyperlocalDarkStore_cold_storage_lock_Lot037"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_038",
            "ngo_foodbank_match_horecakitchensupply",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "HighOilGroundnut_SurplusGlutRouter",
            110,
            4,
            1.9,
            90.4,
            "SurplusGlutRouter_HorecaKitchenSupply_ngo_foodbank_match_Lot038"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_039",
            "intercity_backhaul_mandispotauction",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "LeafyGreens_SurplusGlutRouter",
            163,
            5,
            2.05,
            85.9,
            "SurplusGlutRouter_MandiSpotAuction_intercity_backhaul_Lot039"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_040",
            "price_support_trig_pulpprocessingdiv",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "BasmatiPaddy_SurplusGlutRouter",
            226,
            1,
            1.0,
            81.4,
            "SurplusGlutRouter_PulpProcessingDiv_price_support_trig_Lot040"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_041",
            "processing_pulp_div_villagecollection",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "ExoticBerries_SurplusGlutRouter",
            39,
            2,
            1.15,
            93.2,
            "SurplusGlutRouter_VillageCollection_processing_pulp_div_Lot041"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_042",
            "cold_storage_lock_hydrocoolingbay",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "TableGrapes_SurplusGlutRouter",
            57,
            3,
            1.3,
            97.0,
            "SurplusGlutRouter_HydroCoolingBay_cold_storage_lock_Lot042"
        ));
        return rows;
    }

    private static List<SurplusGlutRouterControlSpec> loadColdTransitStageSpecs() {
        List<SurplusGlutRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_043",
            "ngo_foodbank_match_pulpprocessingdiv",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            125,
            4,
            1.45,
            91.6,
            "SurplusGlutRouter_PulpProcessingDiv_ngo_foodbank_match_Lot043"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_044",
            "intercity_backhaul_villagecollection",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            178,
            5,
            1.6,
            87.1,
            "SurplusGlutRouter_VillageCollection_intercity_backhaul_Lot044"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_045",
            "price_support_trig_hydrocoolingbay",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            241,
            1,
            1.75,
            82.6,
            "SurplusGlutRouter_HydroCoolingBay_price_support_trig_Lot045"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_046",
            "processing_pulp_div_controlledatmos",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            54,
            2,
            1.9,
            94.4,
            "SurplusGlutRouter_ControlledAtmos_processing_pulp_div_Lot046"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_047",
            "cold_storage_lock_citycrossdock",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            72,
            3,
            2.05,
            91.6,
            "SurplusGlutRouter_CityCrossDock_cold_storage_lock_Lot047"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_048",
            "ngo_foodbank_match_kiranamorningdrop",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            100,
            4,
            1.0,
            95.4,
            "SurplusGlutRouter_KiranaMorningDrop_ngo_foodbank_match_Lot048"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_049",
            "intercity_backhaul_directharvestbox",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            143,
            5,
            1.15,
            91.6,
            "SurplusGlutRouter_DirectHarvestBox_intercity_backhaul_Lot049"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_050",
            "price_support_trig_exportphytolane",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            196,
            1,
            1.3,
            87.1,
            "SurplusGlutRouter_ExportPhytoLane_price_support_trig_Lot050"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_051",
            "processing_pulp_div_foodbankrecovery",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            259,
            2,
            1.45,
            82.6,
            "SurplusGlutRouter_FoodBankRecovery_processing_pulp_div_Lot051"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_052",
            "cold_storage_lock_fpoaggregation",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            72,
            3,
            1.6,
            94.4,
            "SurplusGlutRouter_FpoAggregation_cold_storage_lock_Lot052"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_053",
            "ngo_foodbank_match_packhouseline",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            90,
            4,
            1.75,
            91.6,
            "SurplusGlutRouter_PackhouseLine_ngo_foodbank_match_Lot053"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_054",
            "intercity_backhaul_reefertrunkline",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            118,
            5,
            1.9,
            95.4,
            "SurplusGlutRouter_ReeferTrunkLine_intercity_backhaul_Lot054"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_055",
            "price_support_trig_hyperlocaldarkstore",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            161,
            1,
            2.05,
            91.6,
            "SurplusGlutRouter_HyperlocalDarkStore_price_support_trig_Lot055"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_056",
            "processing_pulp_div_horecakitchensupply",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            214,
            2,
            1.0,
            87.1,
            "SurplusGlutRouter_HorecaKitchenSupply_processing_pulp_div_Lot056"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_057",
            "cold_storage_lock_mandispotauction",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            220,
            3,
            1.15,
            82.6,
            "SurplusGlutRouter_MandiSpotAuction_cold_storage_lock_Lot057"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_058",
            "ngo_foodbank_match_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            33,
            4,
            1.3,
            94.4,
            "SurplusGlutRouter_PulpProcessingDiv_ngo_foodbank_match_Lot058"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_059",
            "intercity_backhaul_villagecollection",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            51,
            5,
            1.45,
            91.6,
            "SurplusGlutRouter_VillageCollection_intercity_backhaul_Lot059"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_060",
            "price_support_trig_hydrocoolingbay",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            79,
            1,
            1.6,
            95.4,
            "SurplusGlutRouter_HydroCoolingBay_price_support_trig_Lot060"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_061",
            "processing_pulp_div_controlledatmos",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            122,
            2,
            1.75,
            91.6,
            "SurplusGlutRouter_ControlledAtmos_processing_pulp_div_Lot061"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_062",
            "cold_storage_lock_citycrossdock",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            175,
            3,
            1.9,
            87.1,
            "SurplusGlutRouter_CityCrossDock_cold_storage_lock_Lot062"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_063",
            "ngo_foodbank_match_kiranamorningdrop",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            238,
            4,
            2.05,
            82.6,
            "SurplusGlutRouter_KiranaMorningDrop_ngo_foodbank_match_Lot063"
        ));
        return rows;
    }

    private static List<SurplusGlutRouterControlSpec> loadDarkStoreStageSpecs() {
        List<SurplusGlutRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_064",
            "intercity_backhaul_controlledatmos",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "BasmatiPaddy_SurplusGlutRouter",
            66,
            5,
            1.0,
            92.8,
            "SurplusGlutRouter_ControlledAtmos_intercity_backhaul_Lot064"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_065",
            "price_support_trig_citycrossdock",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "ExoticBerries_SurplusGlutRouter",
            94,
            1,
            1.15,
            89.4,
            "SurplusGlutRouter_CityCrossDock_price_support_trig_Lot065"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_066",
            "processing_pulp_div_kiranamorningdrop",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "TableGrapes_SurplusGlutRouter",
            137,
            2,
            1.3,
            92.8,
            "SurplusGlutRouter_KiranaMorningDrop_processing_pulp_div_Lot066"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_067",
            "cold_storage_lock_directharvestbox",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "HighOilGroundnut_SurplusGlutRouter",
            190,
            3,
            1.45,
            88.3,
            "SurplusGlutRouter_DirectHarvestBox_cold_storage_lock_Lot067"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_068",
            "ngo_foodbank_match_exportphytolane",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "LeafyGreens_SurplusGlutRouter",
            253,
            4,
            1.6,
            83.8,
            "SurplusGlutRouter_ExportPhytoLane_ngo_foodbank_match_Lot068"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_069",
            "intercity_backhaul_foodbankrecovery",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "BasmatiPaddy_SurplusGlutRouter",
            66,
            5,
            1.75,
            95.6,
            "SurplusGlutRouter_FoodBankRecovery_intercity_backhaul_Lot069"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_070",
            "price_support_trig_fpoaggregation",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "ExoticBerries_SurplusGlutRouter",
            84,
            1,
            1.9,
            92.8,
            "SurplusGlutRouter_FpoAggregation_price_support_trig_Lot070"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_071",
            "processing_pulp_div_packhouseline",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "TableGrapes_SurplusGlutRouter",
            112,
            2,
            2.05,
            89.4,
            "SurplusGlutRouter_PackhouseLine_processing_pulp_div_Lot071"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_072",
            "cold_storage_lock_reefertrunkline",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "HighOilGroundnut_SurplusGlutRouter",
            155,
            3,
            1.0,
            92.8,
            "SurplusGlutRouter_ReeferTrunkLine_cold_storage_lock_Lot072"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_073",
            "ngo_foodbank_match_hyperlocaldarkstore",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "LeafyGreens_SurplusGlutRouter",
            208,
            4,
            1.15,
            88.3,
            "SurplusGlutRouter_HyperlocalDarkStore_ngo_foodbank_match_Lot073"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_074",
            "intercity_backhaul_horecakitchensupply",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "BasmatiPaddy_SurplusGlutRouter",
            271,
            5,
            1.3,
            83.8,
            "SurplusGlutRouter_HorecaKitchenSupply_intercity_backhaul_Lot074"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_075",
            "price_support_trig_mandispotauction",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "ExoticBerries_SurplusGlutRouter",
            84,
            1,
            1.45,
            95.6,
            "SurplusGlutRouter_MandiSpotAuction_price_support_trig_Lot075"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_076",
            "processing_pulp_div_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "TableGrapes_SurplusGlutRouter",
            45,
            2,
            1.6,
            92.8,
            "SurplusGlutRouter_PulpProcessingDiv_processing_pulp_div_Lot076"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_077",
            "cold_storage_lock_villagecollection",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "HighOilGroundnut_SurplusGlutRouter",
            73,
            3,
            1.75,
            89.4,
            "SurplusGlutRouter_VillageCollection_cold_storage_lock_Lot077"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_078",
            "ngo_foodbank_match_hydrocoolingbay",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "LeafyGreens_SurplusGlutRouter",
            116,
            4,
            1.9,
            92.8,
            "SurplusGlutRouter_HydroCoolingBay_ngo_foodbank_match_Lot078"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_079",
            "intercity_backhaul_controlledatmos",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "BasmatiPaddy_SurplusGlutRouter",
            169,
            5,
            2.05,
            88.3,
            "SurplusGlutRouter_ControlledAtmos_intercity_backhaul_Lot079"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_080",
            "price_support_trig_citycrossdock",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "ExoticBerries_SurplusGlutRouter",
            232,
            1,
            1.0,
            83.8,
            "SurplusGlutRouter_CityCrossDock_price_support_trig_Lot080"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_081",
            "processing_pulp_div_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "TableGrapes_SurplusGlutRouter",
            45,
            2,
            1.15,
            95.6,
            "SurplusGlutRouter_KiranaMorningDrop_processing_pulp_div_Lot081"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_082",
            "cold_storage_lock_directharvestbox",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "HighOilGroundnut_SurplusGlutRouter",
            63,
            3,
            1.3,
            92.8,
            "SurplusGlutRouter_DirectHarvestBox_cold_storage_lock_Lot082"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_083",
            "ngo_foodbank_match_exportphytolane",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "LeafyGreens_SurplusGlutRouter",
            91,
            4,
            1.45,
            89.4,
            "SurplusGlutRouter_ExportPhytoLane_ngo_foodbank_match_Lot083"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_084",
            "intercity_backhaul_foodbankrecovery",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "BasmatiPaddy_SurplusGlutRouter",
            134,
            5,
            1.6,
            92.8,
            "SurplusGlutRouter_FoodBankRecovery_intercity_backhaul_Lot084"
        ));
        return rows;
    }

    private static List<SurplusGlutRouterControlSpec> loadSettlementStageSpecs() {
        List<SurplusGlutRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_085",
            "price_support_trig_directharvestbox",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            247,
            1,
            1.75,
            85.0,
            "SurplusGlutRouter_DirectHarvestBox_price_support_trig_Lot085"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_086",
            "processing_pulp_div_exportphytolane",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            60,
            2,
            1.9,
            96.8,
            "SurplusGlutRouter_ExportPhytoLane_processing_pulp_div_Lot086"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_087",
            "cold_storage_lock_foodbankrecovery",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            78,
            3,
            2.05,
            94.0,
            "SurplusGlutRouter_FoodBankRecovery_cold_storage_lock_Lot087"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_088",
            "ngo_foodbank_match_fpoaggregation",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            106,
            4,
            1.0,
            90.6,
            "SurplusGlutRouter_FpoAggregation_ngo_foodbank_match_Lot088"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_089",
            "intercity_backhaul_packhouseline",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            149,
            5,
            1.15,
            86.8,
            "SurplusGlutRouter_PackhouseLine_intercity_backhaul_Lot089"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_090",
            "price_support_trig_reefertrunkline",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            202,
            1,
            1.3,
            89.5,
            "SurplusGlutRouter_ReeferTrunkLine_price_support_trig_Lot090"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_091",
            "processing_pulp_div_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            265,
            2,
            1.45,
            85.0,
            "SurplusGlutRouter_HyperlocalDarkStore_processing_pulp_div_Lot091"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_092",
            "cold_storage_lock_horecakitchensupply",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            78,
            3,
            1.6,
            96.8,
            "SurplusGlutRouter_HorecaKitchenSupply_cold_storage_lock_Lot092"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_093",
            "ngo_foodbank_match_mandispotauction",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            96,
            4,
            1.75,
            94.0,
            "SurplusGlutRouter_MandiSpotAuction_ngo_foodbank_match_Lot093"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_094",
            "intercity_backhaul_pulpprocessingdiv",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            124,
            5,
            1.9,
            90.6,
            "SurplusGlutRouter_PulpProcessingDiv_intercity_backhaul_Lot094"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_095",
            "price_support_trig_villagecollection",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            110,
            1,
            2.05,
            86.8,
            "SurplusGlutRouter_VillageCollection_price_support_trig_Lot095"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_096",
            "processing_pulp_div_hydrocoolingbay",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            163,
            2,
            1.0,
            89.5,
            "SurplusGlutRouter_HydroCoolingBay_processing_pulp_div_Lot096"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_097",
            "cold_storage_lock_controlledatmos",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            226,
            3,
            1.15,
            85.0,
            "SurplusGlutRouter_ControlledAtmos_cold_storage_lock_Lot097"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_098",
            "ngo_foodbank_match_citycrossdock",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            39,
            4,
            1.3,
            96.8,
            "SurplusGlutRouter_CityCrossDock_ngo_foodbank_match_Lot098"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_099",
            "intercity_backhaul_kiranamorningdrop",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            57,
            5,
            1.45,
            94.0,
            "SurplusGlutRouter_KiranaMorningDrop_intercity_backhaul_Lot099"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_100",
            "price_support_trig_directharvestbox",
            "UPI_T1_SETTLE_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            85,
            1,
            1.6,
            90.6,
            "SurplusGlutRouter_DirectHarvestBox_price_support_trig_Lot100"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_processing_pulp_div_101",
            "processing_pulp_div_exportphytolane",
            "IOT_LORA_POLL_SURPLUSGLUTROUTER",
            "SpiceCardamom_SurplusGlutRouter",
            128,
            2,
            1.75,
            86.8,
            "SurplusGlutRouter_ExportPhytoLane_processing_pulp_div_Lot101"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_cold_storage_lock_102",
            "cold_storage_lock_foodbankrecovery",
            "VRP_MILK_RUN_SURPLUSGLUTROUTER",
            "CitrusOrchards_SurplusGlutRouter",
            181,
            3,
            1.9,
            89.5,
            "SurplusGlutRouter_FoodBankRecovery_cold_storage_lock_Lot102"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_ngo_foodbank_match_103",
            "ngo_foodbank_match_fpoaggregation",
            "COA_MRL_ASSAY_SURPLUSGLUTROUTER",
            "A2DairyColdChain_SurplusGlutRouter",
            244,
            4,
            2.05,
            85.0,
            "SurplusGlutRouter_FpoAggregation_ngo_foodbank_match_Lot103"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_intercity_backhaul_104",
            "intercity_backhaul_packhouseline",
            "COLD_CHAIN_2_4C_SURPLUSGLUTROUTER",
            "SolanaceousVeg_SurplusGlutRouter",
            57,
            5,
            1.0,
            96.8,
            "SurplusGlutRouter_PackhouseLine_intercity_backhaul_Lot104"
        ));
        rows.add(new SurplusGlutRouterControlSpec(
            "ac_surplus_glut_router_price_support_trig_105",
            "price_support_trig_reefertrunkline",
            "FEFO_LOT_LOCK_SURPLUSGLUTROUTER",
            "DurumWheat_SurplusGlutRouter",
            75,
            1,
            1.15,
            94.0,
            "SurplusGlutRouter_ReeferTrunkLine_price_support_trig_Lot105"
        ));
        return rows;
    }

    public double computeSurplusGlutRouterProcessingPulpDivYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SurplusGlutRouter.processing_pulp_div");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSurplusGlutRouterColdStorageLockYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SurplusGlutRouter.cold_storage_lock");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSurplusGlutRouterNgoFoodbankMatchYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SurplusGlutRouter.ngo_foodbank_match");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSurplusGlutRouterIntercityBackhaulYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SurplusGlutRouter.intercity_backhaul");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSurplusGlutRouterPriceSupportTrigYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SurplusGlutRouter.price_support_trig");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
