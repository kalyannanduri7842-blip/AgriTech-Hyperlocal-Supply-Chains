package com.agriconnect.supplychain.esgcarbon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ZeroBurnStubbleChainEngine {

    public record ZeroBurnStubbleControlSpec(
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

    public record ZeroBurnStubbleComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ZeroBurnStubbleControlSpec> exceptionsFound
    ) {}

    private final Map<String, ZeroBurnStubbleControlSpec> specLedger = new LinkedHashMap<>();

    public ZeroBurnStubbleChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ZeroBurnStubbleControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ZeroBurnStubbleComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ZeroBurnStubbleControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ZeroBurnStubbleComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ZeroBurnStubbleControlSpec> loadHarvestStageSpecs() {
        List<ZeroBurnStubbleControlSpec> rows = new ArrayList<>(22);
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_001",
            "happy_seeder_acre_fpoaggregation",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            48,
            2,
            1.15,
            96.4,
            "ZeroBurnStubble_FpoAggregation_happy_seeder_acre_Lot001"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_002",
            "baler_biomass_ton_packhouseline",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            76,
            3,
            1.3,
            93.0,
            "ZeroBurnStubble_PackhouseLine_baler_biomass_ton_Lot002"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_003",
            "satellite_fire_neg_reefertrunkline",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            119,
            4,
            1.45,
            89.2,
            "ZeroBurnStubble_ReeferTrunkLine_satellite_fire_neg_Lot003"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_004",
            "green_bonus_inr_hyperlocaldarkstore",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            172,
            5,
            1.6,
            84.7,
            "ZeroBurnStubble_HyperlocalDarkStore_green_bonus_inr_Lot004"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_005",
            "state_compliance_horecakitchensupply",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            235,
            1,
            1.75,
            80.2,
            "ZeroBurnStubble_HorecaKitchenSupply_state_compliance_Lot005"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_006",
            "happy_seeder_acre_mandispotauction",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            48,
            2,
            1.9,
            97.0,
            "ZeroBurnStubble_MandiSpotAuction_happy_seeder_acre_Lot006"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_007",
            "baler_biomass_ton_pulpprocessingdiv",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            66,
            3,
            2.05,
            96.4,
            "ZeroBurnStubble_PulpProcessingDiv_baler_biomass_ton_Lot007"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_008",
            "satellite_fire_neg_villagecollection",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            94,
            4,
            1.0,
            93.0,
            "ZeroBurnStubble_VillageCollection_satellite_fire_neg_Lot008"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_009",
            "green_bonus_inr_hydrocoolingbay",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            137,
            5,
            1.15,
            89.2,
            "ZeroBurnStubble_HydroCoolingBay_green_bonus_inr_Lot009"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_010",
            "state_compliance_controlledatmos",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            190,
            1,
            1.3,
            84.7,
            "ZeroBurnStubble_ControlledAtmos_state_compliance_Lot010"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_011",
            "happy_seeder_acre_citycrossdock",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            253,
            2,
            1.45,
            80.2,
            "ZeroBurnStubble_CityCrossDock_happy_seeder_acre_Lot011"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_012",
            "baler_biomass_ton_kiranamorningdrop",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            66,
            3,
            1.6,
            97.0,
            "ZeroBurnStubble_KiranaMorningDrop_baler_biomass_ton_Lot012"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_013",
            "satellite_fire_neg_directharvestbox",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            84,
            4,
            1.75,
            96.4,
            "ZeroBurnStubble_DirectHarvestBox_satellite_fire_neg_Lot013"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_014",
            "green_bonus_inr_exportphytolane",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            112,
            5,
            1.9,
            93.0,
            "ZeroBurnStubble_ExportPhytoLane_green_bonus_inr_Lot014"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_015",
            "state_compliance_foodbankrecovery",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            155,
            1,
            2.05,
            89.2,
            "ZeroBurnStubble_FoodBankRecovery_state_compliance_Lot015"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_016",
            "happy_seeder_acre_fpoaggregation",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            208,
            2,
            1.0,
            84.7,
            "ZeroBurnStubble_FpoAggregation_happy_seeder_acre_Lot016"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_017",
            "baler_biomass_ton_packhouseline",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            271,
            3,
            1.15,
            80.2,
            "ZeroBurnStubble_PackhouseLine_baler_biomass_ton_Lot017"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_018",
            "satellite_fire_neg_reefertrunkline",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            84,
            4,
            1.3,
            97.0,
            "ZeroBurnStubble_ReeferTrunkLine_satellite_fire_neg_Lot018"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_019",
            "green_bonus_inr_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            45,
            5,
            1.45,
            96.4,
            "ZeroBurnStubble_HyperlocalDarkStore_green_bonus_inr_Lot019"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_020",
            "state_compliance_horecakitchensupply",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            73,
            1,
            1.6,
            93.0,
            "ZeroBurnStubble_HorecaKitchenSupply_state_compliance_Lot020"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_021",
            "happy_seeder_acre_mandispotauction",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            116,
            2,
            1.75,
            89.2,
            "ZeroBurnStubble_MandiSpotAuction_happy_seeder_acre_Lot021"
        ));
        return rows;
    }

    private static List<ZeroBurnStubbleControlSpec> loadSortingStageSpecs() {
        List<ZeroBurnStubbleControlSpec> rows = new ArrayList<>(22);
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_022",
            "baler_biomass_ton_hyperlocaldarkstore",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "TableGrapes_ZeroBurnStubble",
            229,
            3,
            1.9,
            81.4,
            "ZeroBurnStubble_HyperlocalDarkStore_baler_biomass_ton_Lot022"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_023",
            "satellite_fire_neg_horecakitchensupply",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "HighOilGroundnut_ZeroBurnStubble",
            42,
            4,
            2.05,
            93.2,
            "ZeroBurnStubble_HorecaKitchenSupply_satellite_fire_neg_Lot023"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_024",
            "green_bonus_inr_mandispotauction",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "LeafyGreens_ZeroBurnStubble",
            60,
            5,
            1.0,
            97.0,
            "ZeroBurnStubble_MandiSpotAuction_green_bonus_inr_Lot024"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_025",
            "state_compliance_pulpprocessingdiv",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "BasmatiPaddy_ZeroBurnStubble",
            88,
            1,
            1.15,
            94.2,
            "ZeroBurnStubble_PulpProcessingDiv_state_compliance_Lot025"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_026",
            "happy_seeder_acre_villagecollection",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "ExoticBerries_ZeroBurnStubble",
            131,
            2,
            1.3,
            90.4,
            "ZeroBurnStubble_VillageCollection_happy_seeder_acre_Lot026"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_027",
            "baler_biomass_ton_hydrocoolingbay",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "TableGrapes_ZeroBurnStubble",
            184,
            3,
            1.45,
            85.9,
            "ZeroBurnStubble_HydroCoolingBay_baler_biomass_ton_Lot027"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_028",
            "satellite_fire_neg_controlledatmos",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "HighOilGroundnut_ZeroBurnStubble",
            247,
            4,
            1.6,
            81.4,
            "ZeroBurnStubble_ControlledAtmos_satellite_fire_neg_Lot028"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_029",
            "green_bonus_inr_citycrossdock",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "LeafyGreens_ZeroBurnStubble",
            60,
            5,
            1.75,
            93.2,
            "ZeroBurnStubble_CityCrossDock_green_bonus_inr_Lot029"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_030",
            "state_compliance_kiranamorningdrop",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "BasmatiPaddy_ZeroBurnStubble",
            78,
            1,
            1.9,
            97.0,
            "ZeroBurnStubble_KiranaMorningDrop_state_compliance_Lot030"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_031",
            "happy_seeder_acre_directharvestbox",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "ExoticBerries_ZeroBurnStubble",
            106,
            2,
            2.05,
            94.2,
            "ZeroBurnStubble_DirectHarvestBox_happy_seeder_acre_Lot031"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_032",
            "baler_biomass_ton_exportphytolane",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "TableGrapes_ZeroBurnStubble",
            149,
            3,
            1.0,
            90.4,
            "ZeroBurnStubble_ExportPhytoLane_baler_biomass_ton_Lot032"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_033",
            "satellite_fire_neg_foodbankrecovery",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "HighOilGroundnut_ZeroBurnStubble",
            202,
            4,
            1.15,
            85.9,
            "ZeroBurnStubble_FoodBankRecovery_satellite_fire_neg_Lot033"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_034",
            "green_bonus_inr_fpoaggregation",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "LeafyGreens_ZeroBurnStubble",
            265,
            5,
            1.3,
            81.4,
            "ZeroBurnStubble_FpoAggregation_green_bonus_inr_Lot034"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_035",
            "state_compliance_packhouseline",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "BasmatiPaddy_ZeroBurnStubble",
            78,
            1,
            1.45,
            93.2,
            "ZeroBurnStubble_PackhouseLine_state_compliance_Lot035"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_036",
            "happy_seeder_acre_reefertrunkline",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "ExoticBerries_ZeroBurnStubble",
            96,
            2,
            1.6,
            97.0,
            "ZeroBurnStubble_ReeferTrunkLine_happy_seeder_acre_Lot036"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_037",
            "baler_biomass_ton_hyperlocaldarkstore",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "TableGrapes_ZeroBurnStubble",
            124,
            3,
            1.75,
            94.2,
            "ZeroBurnStubble_HyperlocalDarkStore_baler_biomass_ton_Lot037"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_038",
            "satellite_fire_neg_horecakitchensupply",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "HighOilGroundnut_ZeroBurnStubble",
            110,
            4,
            1.9,
            90.4,
            "ZeroBurnStubble_HorecaKitchenSupply_satellite_fire_neg_Lot038"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_039",
            "green_bonus_inr_mandispotauction",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "LeafyGreens_ZeroBurnStubble",
            163,
            5,
            2.05,
            85.9,
            "ZeroBurnStubble_MandiSpotAuction_green_bonus_inr_Lot039"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_040",
            "state_compliance_pulpprocessingdiv",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "BasmatiPaddy_ZeroBurnStubble",
            226,
            1,
            1.0,
            81.4,
            "ZeroBurnStubble_PulpProcessingDiv_state_compliance_Lot040"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_041",
            "happy_seeder_acre_villagecollection",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "ExoticBerries_ZeroBurnStubble",
            39,
            2,
            1.15,
            93.2,
            "ZeroBurnStubble_VillageCollection_happy_seeder_acre_Lot041"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_042",
            "baler_biomass_ton_hydrocoolingbay",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "TableGrapes_ZeroBurnStubble",
            57,
            3,
            1.3,
            97.0,
            "ZeroBurnStubble_HydroCoolingBay_baler_biomass_ton_Lot042"
        ));
        return rows;
    }

    private static List<ZeroBurnStubbleControlSpec> loadColdTransitStageSpecs() {
        List<ZeroBurnStubbleControlSpec> rows = new ArrayList<>(22);
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_043",
            "satellite_fire_neg_pulpprocessingdiv",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            125,
            4,
            1.45,
            91.6,
            "ZeroBurnStubble_PulpProcessingDiv_satellite_fire_neg_Lot043"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_044",
            "green_bonus_inr_villagecollection",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            178,
            5,
            1.6,
            87.1,
            "ZeroBurnStubble_VillageCollection_green_bonus_inr_Lot044"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_045",
            "state_compliance_hydrocoolingbay",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            241,
            1,
            1.75,
            82.6,
            "ZeroBurnStubble_HydroCoolingBay_state_compliance_Lot045"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_046",
            "happy_seeder_acre_controlledatmos",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            54,
            2,
            1.9,
            94.4,
            "ZeroBurnStubble_ControlledAtmos_happy_seeder_acre_Lot046"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_047",
            "baler_biomass_ton_citycrossdock",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            72,
            3,
            2.05,
            91.6,
            "ZeroBurnStubble_CityCrossDock_baler_biomass_ton_Lot047"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_048",
            "satellite_fire_neg_kiranamorningdrop",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            100,
            4,
            1.0,
            95.4,
            "ZeroBurnStubble_KiranaMorningDrop_satellite_fire_neg_Lot048"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_049",
            "green_bonus_inr_directharvestbox",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            143,
            5,
            1.15,
            91.6,
            "ZeroBurnStubble_DirectHarvestBox_green_bonus_inr_Lot049"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_050",
            "state_compliance_exportphytolane",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            196,
            1,
            1.3,
            87.1,
            "ZeroBurnStubble_ExportPhytoLane_state_compliance_Lot050"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_051",
            "happy_seeder_acre_foodbankrecovery",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            259,
            2,
            1.45,
            82.6,
            "ZeroBurnStubble_FoodBankRecovery_happy_seeder_acre_Lot051"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_052",
            "baler_biomass_ton_fpoaggregation",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            72,
            3,
            1.6,
            94.4,
            "ZeroBurnStubble_FpoAggregation_baler_biomass_ton_Lot052"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_053",
            "satellite_fire_neg_packhouseline",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            90,
            4,
            1.75,
            91.6,
            "ZeroBurnStubble_PackhouseLine_satellite_fire_neg_Lot053"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_054",
            "green_bonus_inr_reefertrunkline",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            118,
            5,
            1.9,
            95.4,
            "ZeroBurnStubble_ReeferTrunkLine_green_bonus_inr_Lot054"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_055",
            "state_compliance_hyperlocaldarkstore",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            161,
            1,
            2.05,
            91.6,
            "ZeroBurnStubble_HyperlocalDarkStore_state_compliance_Lot055"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_056",
            "happy_seeder_acre_horecakitchensupply",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            214,
            2,
            1.0,
            87.1,
            "ZeroBurnStubble_HorecaKitchenSupply_happy_seeder_acre_Lot056"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_057",
            "baler_biomass_ton_mandispotauction",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            220,
            3,
            1.15,
            82.6,
            "ZeroBurnStubble_MandiSpotAuction_baler_biomass_ton_Lot057"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_058",
            "satellite_fire_neg_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            33,
            4,
            1.3,
            94.4,
            "ZeroBurnStubble_PulpProcessingDiv_satellite_fire_neg_Lot058"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_059",
            "green_bonus_inr_villagecollection",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            51,
            5,
            1.45,
            91.6,
            "ZeroBurnStubble_VillageCollection_green_bonus_inr_Lot059"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_060",
            "state_compliance_hydrocoolingbay",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            79,
            1,
            1.6,
            95.4,
            "ZeroBurnStubble_HydroCoolingBay_state_compliance_Lot060"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_061",
            "happy_seeder_acre_controlledatmos",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            122,
            2,
            1.75,
            91.6,
            "ZeroBurnStubble_ControlledAtmos_happy_seeder_acre_Lot061"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_062",
            "baler_biomass_ton_citycrossdock",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            175,
            3,
            1.9,
            87.1,
            "ZeroBurnStubble_CityCrossDock_baler_biomass_ton_Lot062"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_063",
            "satellite_fire_neg_kiranamorningdrop",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            238,
            4,
            2.05,
            82.6,
            "ZeroBurnStubble_KiranaMorningDrop_satellite_fire_neg_Lot063"
        ));
        return rows;
    }

    private static List<ZeroBurnStubbleControlSpec> loadDarkStoreStageSpecs() {
        List<ZeroBurnStubbleControlSpec> rows = new ArrayList<>(22);
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_064",
            "green_bonus_inr_controlledatmos",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "BasmatiPaddy_ZeroBurnStubble",
            66,
            5,
            1.0,
            92.8,
            "ZeroBurnStubble_ControlledAtmos_green_bonus_inr_Lot064"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_065",
            "state_compliance_citycrossdock",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "ExoticBerries_ZeroBurnStubble",
            94,
            1,
            1.15,
            89.4,
            "ZeroBurnStubble_CityCrossDock_state_compliance_Lot065"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_066",
            "happy_seeder_acre_kiranamorningdrop",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "TableGrapes_ZeroBurnStubble",
            137,
            2,
            1.3,
            92.8,
            "ZeroBurnStubble_KiranaMorningDrop_happy_seeder_acre_Lot066"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_067",
            "baler_biomass_ton_directharvestbox",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "HighOilGroundnut_ZeroBurnStubble",
            190,
            3,
            1.45,
            88.3,
            "ZeroBurnStubble_DirectHarvestBox_baler_biomass_ton_Lot067"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_068",
            "satellite_fire_neg_exportphytolane",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "LeafyGreens_ZeroBurnStubble",
            253,
            4,
            1.6,
            83.8,
            "ZeroBurnStubble_ExportPhytoLane_satellite_fire_neg_Lot068"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_069",
            "green_bonus_inr_foodbankrecovery",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "BasmatiPaddy_ZeroBurnStubble",
            66,
            5,
            1.75,
            95.6,
            "ZeroBurnStubble_FoodBankRecovery_green_bonus_inr_Lot069"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_070",
            "state_compliance_fpoaggregation",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "ExoticBerries_ZeroBurnStubble",
            84,
            1,
            1.9,
            92.8,
            "ZeroBurnStubble_FpoAggregation_state_compliance_Lot070"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_071",
            "happy_seeder_acre_packhouseline",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "TableGrapes_ZeroBurnStubble",
            112,
            2,
            2.05,
            89.4,
            "ZeroBurnStubble_PackhouseLine_happy_seeder_acre_Lot071"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_072",
            "baler_biomass_ton_reefertrunkline",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "HighOilGroundnut_ZeroBurnStubble",
            155,
            3,
            1.0,
            92.8,
            "ZeroBurnStubble_ReeferTrunkLine_baler_biomass_ton_Lot072"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_073",
            "satellite_fire_neg_hyperlocaldarkstore",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "LeafyGreens_ZeroBurnStubble",
            208,
            4,
            1.15,
            88.3,
            "ZeroBurnStubble_HyperlocalDarkStore_satellite_fire_neg_Lot073"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_074",
            "green_bonus_inr_horecakitchensupply",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "BasmatiPaddy_ZeroBurnStubble",
            271,
            5,
            1.3,
            83.8,
            "ZeroBurnStubble_HorecaKitchenSupply_green_bonus_inr_Lot074"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_075",
            "state_compliance_mandispotauction",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "ExoticBerries_ZeroBurnStubble",
            84,
            1,
            1.45,
            95.6,
            "ZeroBurnStubble_MandiSpotAuction_state_compliance_Lot075"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_076",
            "happy_seeder_acre_pulpprocessingdiv",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "TableGrapes_ZeroBurnStubble",
            45,
            2,
            1.6,
            92.8,
            "ZeroBurnStubble_PulpProcessingDiv_happy_seeder_acre_Lot076"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_077",
            "baler_biomass_ton_villagecollection",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "HighOilGroundnut_ZeroBurnStubble",
            73,
            3,
            1.75,
            89.4,
            "ZeroBurnStubble_VillageCollection_baler_biomass_ton_Lot077"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_078",
            "satellite_fire_neg_hydrocoolingbay",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "LeafyGreens_ZeroBurnStubble",
            116,
            4,
            1.9,
            92.8,
            "ZeroBurnStubble_HydroCoolingBay_satellite_fire_neg_Lot078"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_079",
            "green_bonus_inr_controlledatmos",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "BasmatiPaddy_ZeroBurnStubble",
            169,
            5,
            2.05,
            88.3,
            "ZeroBurnStubble_ControlledAtmos_green_bonus_inr_Lot079"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_080",
            "state_compliance_citycrossdock",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "ExoticBerries_ZeroBurnStubble",
            232,
            1,
            1.0,
            83.8,
            "ZeroBurnStubble_CityCrossDock_state_compliance_Lot080"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_081",
            "happy_seeder_acre_kiranamorningdrop",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "TableGrapes_ZeroBurnStubble",
            45,
            2,
            1.15,
            95.6,
            "ZeroBurnStubble_KiranaMorningDrop_happy_seeder_acre_Lot081"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_082",
            "baler_biomass_ton_directharvestbox",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "HighOilGroundnut_ZeroBurnStubble",
            63,
            3,
            1.3,
            92.8,
            "ZeroBurnStubble_DirectHarvestBox_baler_biomass_ton_Lot082"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_083",
            "satellite_fire_neg_exportphytolane",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "LeafyGreens_ZeroBurnStubble",
            91,
            4,
            1.45,
            89.4,
            "ZeroBurnStubble_ExportPhytoLane_satellite_fire_neg_Lot083"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_084",
            "green_bonus_inr_foodbankrecovery",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "BasmatiPaddy_ZeroBurnStubble",
            134,
            5,
            1.6,
            92.8,
            "ZeroBurnStubble_FoodBankRecovery_green_bonus_inr_Lot084"
        ));
        return rows;
    }

    private static List<ZeroBurnStubbleControlSpec> loadSettlementStageSpecs() {
        List<ZeroBurnStubbleControlSpec> rows = new ArrayList<>(22);
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_085",
            "state_compliance_directharvestbox",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            247,
            1,
            1.75,
            85.0,
            "ZeroBurnStubble_DirectHarvestBox_state_compliance_Lot085"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_086",
            "happy_seeder_acre_exportphytolane",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            60,
            2,
            1.9,
            96.8,
            "ZeroBurnStubble_ExportPhytoLane_happy_seeder_acre_Lot086"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_087",
            "baler_biomass_ton_foodbankrecovery",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            78,
            3,
            2.05,
            94.0,
            "ZeroBurnStubble_FoodBankRecovery_baler_biomass_ton_Lot087"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_088",
            "satellite_fire_neg_fpoaggregation",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            106,
            4,
            1.0,
            90.6,
            "ZeroBurnStubble_FpoAggregation_satellite_fire_neg_Lot088"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_089",
            "green_bonus_inr_packhouseline",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            149,
            5,
            1.15,
            86.8,
            "ZeroBurnStubble_PackhouseLine_green_bonus_inr_Lot089"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_090",
            "state_compliance_reefertrunkline",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            202,
            1,
            1.3,
            89.5,
            "ZeroBurnStubble_ReeferTrunkLine_state_compliance_Lot090"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_091",
            "happy_seeder_acre_hyperlocaldarkstore",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            265,
            2,
            1.45,
            85.0,
            "ZeroBurnStubble_HyperlocalDarkStore_happy_seeder_acre_Lot091"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_092",
            "baler_biomass_ton_horecakitchensupply",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            78,
            3,
            1.6,
            96.8,
            "ZeroBurnStubble_HorecaKitchenSupply_baler_biomass_ton_Lot092"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_093",
            "satellite_fire_neg_mandispotauction",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            96,
            4,
            1.75,
            94.0,
            "ZeroBurnStubble_MandiSpotAuction_satellite_fire_neg_Lot093"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_094",
            "green_bonus_inr_pulpprocessingdiv",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            124,
            5,
            1.9,
            90.6,
            "ZeroBurnStubble_PulpProcessingDiv_green_bonus_inr_Lot094"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_095",
            "state_compliance_villagecollection",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            110,
            1,
            2.05,
            86.8,
            "ZeroBurnStubble_VillageCollection_state_compliance_Lot095"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_096",
            "happy_seeder_acre_hydrocoolingbay",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            163,
            2,
            1.0,
            89.5,
            "ZeroBurnStubble_HydroCoolingBay_happy_seeder_acre_Lot096"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_097",
            "baler_biomass_ton_controlledatmos",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            226,
            3,
            1.15,
            85.0,
            "ZeroBurnStubble_ControlledAtmos_baler_biomass_ton_Lot097"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_098",
            "satellite_fire_neg_citycrossdock",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            39,
            4,
            1.3,
            96.8,
            "ZeroBurnStubble_CityCrossDock_satellite_fire_neg_Lot098"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_099",
            "green_bonus_inr_kiranamorningdrop",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            57,
            5,
            1.45,
            94.0,
            "ZeroBurnStubble_KiranaMorningDrop_green_bonus_inr_Lot099"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_100",
            "state_compliance_directharvestbox",
            "UPI_T1_SETTLE_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            85,
            1,
            1.6,
            90.6,
            "ZeroBurnStubble_DirectHarvestBox_state_compliance_Lot100"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_happy_seeder_acre_101",
            "happy_seeder_acre_exportphytolane",
            "IOT_LORA_POLL_ZEROBURNSTUBBLE",
            "SpiceCardamom_ZeroBurnStubble",
            128,
            2,
            1.75,
            86.8,
            "ZeroBurnStubble_ExportPhytoLane_happy_seeder_acre_Lot101"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_baler_biomass_ton_102",
            "baler_biomass_ton_foodbankrecovery",
            "VRP_MILK_RUN_ZEROBURNSTUBBLE",
            "CitrusOrchards_ZeroBurnStubble",
            181,
            3,
            1.9,
            89.5,
            "ZeroBurnStubble_FoodBankRecovery_baler_biomass_ton_Lot102"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_satellite_fire_neg_103",
            "satellite_fire_neg_fpoaggregation",
            "COA_MRL_ASSAY_ZEROBURNSTUBBLE",
            "A2DairyColdChain_ZeroBurnStubble",
            244,
            4,
            2.05,
            85.0,
            "ZeroBurnStubble_FpoAggregation_satellite_fire_neg_Lot103"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_green_bonus_inr_104",
            "green_bonus_inr_packhouseline",
            "COLD_CHAIN_2_4C_ZEROBURNSTUBBLE",
            "SolanaceousVeg_ZeroBurnStubble",
            57,
            5,
            1.0,
            96.8,
            "ZeroBurnStubble_PackhouseLine_green_bonus_inr_Lot104"
        ));
        rows.add(new ZeroBurnStubbleControlSpec(
            "ac_zero_burn_stubble_state_compliance_105",
            "state_compliance_reefertrunkline",
            "FEFO_LOT_LOCK_ZEROBURNSTUBBLE",
            "DurumWheat_ZeroBurnStubble",
            75,
            1,
            1.15,
            94.0,
            "ZeroBurnStubble_ReeferTrunkLine_state_compliance_Lot105"
        ));
        return rows;
    }

    public double computeZeroBurnStubbleHappySeederAcreYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ZeroBurnStubble.happy_seeder_acre");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeZeroBurnStubbleBalerBiomassTonYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ZeroBurnStubble.baler_biomass_ton");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeZeroBurnStubbleSatelliteFireNegYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ZeroBurnStubble.satellite_fire_neg");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeZeroBurnStubbleGreenBonusInrYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ZeroBurnStubble.green_bonus_inr");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeZeroBurnStubbleStateComplianceYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ZeroBurnStubble.state_compliance");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
