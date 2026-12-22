package com.agriconnect.supplychain.producegrading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FaqMoistureDockageChainEngine {

    public record FaqMoistureDockageControlSpec(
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

    public record FaqMoistureDockageComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<FaqMoistureDockageControlSpec> exceptionsFound
    ) {}

    private final Map<String, FaqMoistureDockageControlSpec> specLedger = new LinkedHashMap<>();

    public FaqMoistureDockageChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<FaqMoistureDockageControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public FaqMoistureDockageComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<FaqMoistureDockageControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new FaqMoistureDockageComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<FaqMoistureDockageControlSpec> loadHarvestStageSpecs() {
        List<FaqMoistureDockageControlSpec> rows = new ArrayList<>(22);
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_001",
            "grain_dicky_probe_fpoaggregation",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            48,
            2,
            1.15,
            96.4,
            "FaqMoistureDockage_FpoAggregation_grain_dicky_probe_Lot001"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_002",
            "excess_wt_deduct_packhouseline",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            76,
            3,
            1.3,
            93.0,
            "FaqMoistureDockage_PackhouseLine_excess_wt_deduct_Lot002"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_003",
            "foreign_matter_sieve_reefertrunkline",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            119,
            4,
            1.45,
            89.2,
            "FaqMoistureDockage_ReeferTrunkLine_foreign_matter_sieve_Lot003"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_004",
            "weevil_damage_cap_hyperlocaldarkstore",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            172,
            5,
            1.6,
            84.7,
            "FaqMoistureDockage_HyperlocalDarkStore_weevil_damage_cap_Lot004"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_005",
            "weighbridge_sync_horecakitchensupply",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            235,
            1,
            1.75,
            80.2,
            "FaqMoistureDockage_HorecaKitchenSupply_weighbridge_sync_Lot005"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_006",
            "grain_dicky_probe_mandispotauction",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            48,
            2,
            1.9,
            97.0,
            "FaqMoistureDockage_MandiSpotAuction_grain_dicky_probe_Lot006"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_007",
            "excess_wt_deduct_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            66,
            3,
            2.05,
            96.4,
            "FaqMoistureDockage_PulpProcessingDiv_excess_wt_deduct_Lot007"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_008",
            "foreign_matter_sieve_villagecollection",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            94,
            4,
            1.0,
            93.0,
            "FaqMoistureDockage_VillageCollection_foreign_matter_sieve_Lot008"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_009",
            "weevil_damage_cap_hydrocoolingbay",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            137,
            5,
            1.15,
            89.2,
            "FaqMoistureDockage_HydroCoolingBay_weevil_damage_cap_Lot009"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_010",
            "weighbridge_sync_controlledatmos",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            190,
            1,
            1.3,
            84.7,
            "FaqMoistureDockage_ControlledAtmos_weighbridge_sync_Lot010"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_011",
            "grain_dicky_probe_citycrossdock",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            253,
            2,
            1.45,
            80.2,
            "FaqMoistureDockage_CityCrossDock_grain_dicky_probe_Lot011"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_012",
            "excess_wt_deduct_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            66,
            3,
            1.6,
            97.0,
            "FaqMoistureDockage_KiranaMorningDrop_excess_wt_deduct_Lot012"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_013",
            "foreign_matter_sieve_directharvestbox",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            84,
            4,
            1.75,
            96.4,
            "FaqMoistureDockage_DirectHarvestBox_foreign_matter_sieve_Lot013"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_014",
            "weevil_damage_cap_exportphytolane",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            112,
            5,
            1.9,
            93.0,
            "FaqMoistureDockage_ExportPhytoLane_weevil_damage_cap_Lot014"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_015",
            "weighbridge_sync_foodbankrecovery",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            155,
            1,
            2.05,
            89.2,
            "FaqMoistureDockage_FoodBankRecovery_weighbridge_sync_Lot015"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_016",
            "grain_dicky_probe_fpoaggregation",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            208,
            2,
            1.0,
            84.7,
            "FaqMoistureDockage_FpoAggregation_grain_dicky_probe_Lot016"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_017",
            "excess_wt_deduct_packhouseline",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            271,
            3,
            1.15,
            80.2,
            "FaqMoistureDockage_PackhouseLine_excess_wt_deduct_Lot017"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_018",
            "foreign_matter_sieve_reefertrunkline",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            84,
            4,
            1.3,
            97.0,
            "FaqMoistureDockage_ReeferTrunkLine_foreign_matter_sieve_Lot018"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_019",
            "weevil_damage_cap_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            45,
            5,
            1.45,
            96.4,
            "FaqMoistureDockage_HyperlocalDarkStore_weevil_damage_cap_Lot019"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_020",
            "weighbridge_sync_horecakitchensupply",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            73,
            1,
            1.6,
            93.0,
            "FaqMoistureDockage_HorecaKitchenSupply_weighbridge_sync_Lot020"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_021",
            "grain_dicky_probe_mandispotauction",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            116,
            2,
            1.75,
            89.2,
            "FaqMoistureDockage_MandiSpotAuction_grain_dicky_probe_Lot021"
        ));
        return rows;
    }

    private static List<FaqMoistureDockageControlSpec> loadSortingStageSpecs() {
        List<FaqMoistureDockageControlSpec> rows = new ArrayList<>(22);
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_022",
            "excess_wt_deduct_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "TableGrapes_FaqMoistureDockage",
            229,
            3,
            1.9,
            81.4,
            "FaqMoistureDockage_HyperlocalDarkStore_excess_wt_deduct_Lot022"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_023",
            "foreign_matter_sieve_horecakitchensupply",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "HighOilGroundnut_FaqMoistureDockage",
            42,
            4,
            2.05,
            93.2,
            "FaqMoistureDockage_HorecaKitchenSupply_foreign_matter_sieve_Lot023"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_024",
            "weevil_damage_cap_mandispotauction",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "LeafyGreens_FaqMoistureDockage",
            60,
            5,
            1.0,
            97.0,
            "FaqMoistureDockage_MandiSpotAuction_weevil_damage_cap_Lot024"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_025",
            "weighbridge_sync_pulpprocessingdiv",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "BasmatiPaddy_FaqMoistureDockage",
            88,
            1,
            1.15,
            94.2,
            "FaqMoistureDockage_PulpProcessingDiv_weighbridge_sync_Lot025"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_026",
            "grain_dicky_probe_villagecollection",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "ExoticBerries_FaqMoistureDockage",
            131,
            2,
            1.3,
            90.4,
            "FaqMoistureDockage_VillageCollection_grain_dicky_probe_Lot026"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_027",
            "excess_wt_deduct_hydrocoolingbay",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "TableGrapes_FaqMoistureDockage",
            184,
            3,
            1.45,
            85.9,
            "FaqMoistureDockage_HydroCoolingBay_excess_wt_deduct_Lot027"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_028",
            "foreign_matter_sieve_controlledatmos",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "HighOilGroundnut_FaqMoistureDockage",
            247,
            4,
            1.6,
            81.4,
            "FaqMoistureDockage_ControlledAtmos_foreign_matter_sieve_Lot028"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_029",
            "weevil_damage_cap_citycrossdock",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "LeafyGreens_FaqMoistureDockage",
            60,
            5,
            1.75,
            93.2,
            "FaqMoistureDockage_CityCrossDock_weevil_damage_cap_Lot029"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_030",
            "weighbridge_sync_kiranamorningdrop",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "BasmatiPaddy_FaqMoistureDockage",
            78,
            1,
            1.9,
            97.0,
            "FaqMoistureDockage_KiranaMorningDrop_weighbridge_sync_Lot030"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_031",
            "grain_dicky_probe_directharvestbox",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "ExoticBerries_FaqMoistureDockage",
            106,
            2,
            2.05,
            94.2,
            "FaqMoistureDockage_DirectHarvestBox_grain_dicky_probe_Lot031"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_032",
            "excess_wt_deduct_exportphytolane",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "TableGrapes_FaqMoistureDockage",
            149,
            3,
            1.0,
            90.4,
            "FaqMoistureDockage_ExportPhytoLane_excess_wt_deduct_Lot032"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_033",
            "foreign_matter_sieve_foodbankrecovery",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "HighOilGroundnut_FaqMoistureDockage",
            202,
            4,
            1.15,
            85.9,
            "FaqMoistureDockage_FoodBankRecovery_foreign_matter_sieve_Lot033"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_034",
            "weevil_damage_cap_fpoaggregation",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "LeafyGreens_FaqMoistureDockage",
            265,
            5,
            1.3,
            81.4,
            "FaqMoistureDockage_FpoAggregation_weevil_damage_cap_Lot034"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_035",
            "weighbridge_sync_packhouseline",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "BasmatiPaddy_FaqMoistureDockage",
            78,
            1,
            1.45,
            93.2,
            "FaqMoistureDockage_PackhouseLine_weighbridge_sync_Lot035"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_036",
            "grain_dicky_probe_reefertrunkline",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "ExoticBerries_FaqMoistureDockage",
            96,
            2,
            1.6,
            97.0,
            "FaqMoistureDockage_ReeferTrunkLine_grain_dicky_probe_Lot036"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_037",
            "excess_wt_deduct_hyperlocaldarkstore",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "TableGrapes_FaqMoistureDockage",
            124,
            3,
            1.75,
            94.2,
            "FaqMoistureDockage_HyperlocalDarkStore_excess_wt_deduct_Lot037"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_038",
            "foreign_matter_sieve_horecakitchensupply",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "HighOilGroundnut_FaqMoistureDockage",
            110,
            4,
            1.9,
            90.4,
            "FaqMoistureDockage_HorecaKitchenSupply_foreign_matter_sieve_Lot038"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_039",
            "weevil_damage_cap_mandispotauction",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "LeafyGreens_FaqMoistureDockage",
            163,
            5,
            2.05,
            85.9,
            "FaqMoistureDockage_MandiSpotAuction_weevil_damage_cap_Lot039"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_040",
            "weighbridge_sync_pulpprocessingdiv",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "BasmatiPaddy_FaqMoistureDockage",
            226,
            1,
            1.0,
            81.4,
            "FaqMoistureDockage_PulpProcessingDiv_weighbridge_sync_Lot040"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_041",
            "grain_dicky_probe_villagecollection",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "ExoticBerries_FaqMoistureDockage",
            39,
            2,
            1.15,
            93.2,
            "FaqMoistureDockage_VillageCollection_grain_dicky_probe_Lot041"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_042",
            "excess_wt_deduct_hydrocoolingbay",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "TableGrapes_FaqMoistureDockage",
            57,
            3,
            1.3,
            97.0,
            "FaqMoistureDockage_HydroCoolingBay_excess_wt_deduct_Lot042"
        ));
        return rows;
    }

    private static List<FaqMoistureDockageControlSpec> loadColdTransitStageSpecs() {
        List<FaqMoistureDockageControlSpec> rows = new ArrayList<>(22);
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_043",
            "foreign_matter_sieve_pulpprocessingdiv",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            125,
            4,
            1.45,
            91.6,
            "FaqMoistureDockage_PulpProcessingDiv_foreign_matter_sieve_Lot043"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_044",
            "weevil_damage_cap_villagecollection",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            178,
            5,
            1.6,
            87.1,
            "FaqMoistureDockage_VillageCollection_weevil_damage_cap_Lot044"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_045",
            "weighbridge_sync_hydrocoolingbay",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            241,
            1,
            1.75,
            82.6,
            "FaqMoistureDockage_HydroCoolingBay_weighbridge_sync_Lot045"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_046",
            "grain_dicky_probe_controlledatmos",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            54,
            2,
            1.9,
            94.4,
            "FaqMoistureDockage_ControlledAtmos_grain_dicky_probe_Lot046"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_047",
            "excess_wt_deduct_citycrossdock",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            72,
            3,
            2.05,
            91.6,
            "FaqMoistureDockage_CityCrossDock_excess_wt_deduct_Lot047"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_048",
            "foreign_matter_sieve_kiranamorningdrop",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            100,
            4,
            1.0,
            95.4,
            "FaqMoistureDockage_KiranaMorningDrop_foreign_matter_sieve_Lot048"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_049",
            "weevil_damage_cap_directharvestbox",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            143,
            5,
            1.15,
            91.6,
            "FaqMoistureDockage_DirectHarvestBox_weevil_damage_cap_Lot049"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_050",
            "weighbridge_sync_exportphytolane",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            196,
            1,
            1.3,
            87.1,
            "FaqMoistureDockage_ExportPhytoLane_weighbridge_sync_Lot050"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_051",
            "grain_dicky_probe_foodbankrecovery",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            259,
            2,
            1.45,
            82.6,
            "FaqMoistureDockage_FoodBankRecovery_grain_dicky_probe_Lot051"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_052",
            "excess_wt_deduct_fpoaggregation",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            72,
            3,
            1.6,
            94.4,
            "FaqMoistureDockage_FpoAggregation_excess_wt_deduct_Lot052"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_053",
            "foreign_matter_sieve_packhouseline",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            90,
            4,
            1.75,
            91.6,
            "FaqMoistureDockage_PackhouseLine_foreign_matter_sieve_Lot053"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_054",
            "weevil_damage_cap_reefertrunkline",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            118,
            5,
            1.9,
            95.4,
            "FaqMoistureDockage_ReeferTrunkLine_weevil_damage_cap_Lot054"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_055",
            "weighbridge_sync_hyperlocaldarkstore",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            161,
            1,
            2.05,
            91.6,
            "FaqMoistureDockage_HyperlocalDarkStore_weighbridge_sync_Lot055"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_056",
            "grain_dicky_probe_horecakitchensupply",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            214,
            2,
            1.0,
            87.1,
            "FaqMoistureDockage_HorecaKitchenSupply_grain_dicky_probe_Lot056"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_057",
            "excess_wt_deduct_mandispotauction",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            220,
            3,
            1.15,
            82.6,
            "FaqMoistureDockage_MandiSpotAuction_excess_wt_deduct_Lot057"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_058",
            "foreign_matter_sieve_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            33,
            4,
            1.3,
            94.4,
            "FaqMoistureDockage_PulpProcessingDiv_foreign_matter_sieve_Lot058"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_059",
            "weevil_damage_cap_villagecollection",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            51,
            5,
            1.45,
            91.6,
            "FaqMoistureDockage_VillageCollection_weevil_damage_cap_Lot059"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_060",
            "weighbridge_sync_hydrocoolingbay",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            79,
            1,
            1.6,
            95.4,
            "FaqMoistureDockage_HydroCoolingBay_weighbridge_sync_Lot060"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_061",
            "grain_dicky_probe_controlledatmos",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            122,
            2,
            1.75,
            91.6,
            "FaqMoistureDockage_ControlledAtmos_grain_dicky_probe_Lot061"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_062",
            "excess_wt_deduct_citycrossdock",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            175,
            3,
            1.9,
            87.1,
            "FaqMoistureDockage_CityCrossDock_excess_wt_deduct_Lot062"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_063",
            "foreign_matter_sieve_kiranamorningdrop",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            238,
            4,
            2.05,
            82.6,
            "FaqMoistureDockage_KiranaMorningDrop_foreign_matter_sieve_Lot063"
        ));
        return rows;
    }

    private static List<FaqMoistureDockageControlSpec> loadDarkStoreStageSpecs() {
        List<FaqMoistureDockageControlSpec> rows = new ArrayList<>(22);
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_064",
            "weevil_damage_cap_controlledatmos",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "BasmatiPaddy_FaqMoistureDockage",
            66,
            5,
            1.0,
            92.8,
            "FaqMoistureDockage_ControlledAtmos_weevil_damage_cap_Lot064"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_065",
            "weighbridge_sync_citycrossdock",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "ExoticBerries_FaqMoistureDockage",
            94,
            1,
            1.15,
            89.4,
            "FaqMoistureDockage_CityCrossDock_weighbridge_sync_Lot065"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_066",
            "grain_dicky_probe_kiranamorningdrop",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "TableGrapes_FaqMoistureDockage",
            137,
            2,
            1.3,
            92.8,
            "FaqMoistureDockage_KiranaMorningDrop_grain_dicky_probe_Lot066"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_067",
            "excess_wt_deduct_directharvestbox",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "HighOilGroundnut_FaqMoistureDockage",
            190,
            3,
            1.45,
            88.3,
            "FaqMoistureDockage_DirectHarvestBox_excess_wt_deduct_Lot067"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_068",
            "foreign_matter_sieve_exportphytolane",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "LeafyGreens_FaqMoistureDockage",
            253,
            4,
            1.6,
            83.8,
            "FaqMoistureDockage_ExportPhytoLane_foreign_matter_sieve_Lot068"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_069",
            "weevil_damage_cap_foodbankrecovery",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "BasmatiPaddy_FaqMoistureDockage",
            66,
            5,
            1.75,
            95.6,
            "FaqMoistureDockage_FoodBankRecovery_weevil_damage_cap_Lot069"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_070",
            "weighbridge_sync_fpoaggregation",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "ExoticBerries_FaqMoistureDockage",
            84,
            1,
            1.9,
            92.8,
            "FaqMoistureDockage_FpoAggregation_weighbridge_sync_Lot070"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_071",
            "grain_dicky_probe_packhouseline",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "TableGrapes_FaqMoistureDockage",
            112,
            2,
            2.05,
            89.4,
            "FaqMoistureDockage_PackhouseLine_grain_dicky_probe_Lot071"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_072",
            "excess_wt_deduct_reefertrunkline",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "HighOilGroundnut_FaqMoistureDockage",
            155,
            3,
            1.0,
            92.8,
            "FaqMoistureDockage_ReeferTrunkLine_excess_wt_deduct_Lot072"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_073",
            "foreign_matter_sieve_hyperlocaldarkstore",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "LeafyGreens_FaqMoistureDockage",
            208,
            4,
            1.15,
            88.3,
            "FaqMoistureDockage_HyperlocalDarkStore_foreign_matter_sieve_Lot073"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_074",
            "weevil_damage_cap_horecakitchensupply",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "BasmatiPaddy_FaqMoistureDockage",
            271,
            5,
            1.3,
            83.8,
            "FaqMoistureDockage_HorecaKitchenSupply_weevil_damage_cap_Lot074"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_075",
            "weighbridge_sync_mandispotauction",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "ExoticBerries_FaqMoistureDockage",
            84,
            1,
            1.45,
            95.6,
            "FaqMoistureDockage_MandiSpotAuction_weighbridge_sync_Lot075"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_076",
            "grain_dicky_probe_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "TableGrapes_FaqMoistureDockage",
            45,
            2,
            1.6,
            92.8,
            "FaqMoistureDockage_PulpProcessingDiv_grain_dicky_probe_Lot076"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_077",
            "excess_wt_deduct_villagecollection",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "HighOilGroundnut_FaqMoistureDockage",
            73,
            3,
            1.75,
            89.4,
            "FaqMoistureDockage_VillageCollection_excess_wt_deduct_Lot077"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_078",
            "foreign_matter_sieve_hydrocoolingbay",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "LeafyGreens_FaqMoistureDockage",
            116,
            4,
            1.9,
            92.8,
            "FaqMoistureDockage_HydroCoolingBay_foreign_matter_sieve_Lot078"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_079",
            "weevil_damage_cap_controlledatmos",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "BasmatiPaddy_FaqMoistureDockage",
            169,
            5,
            2.05,
            88.3,
            "FaqMoistureDockage_ControlledAtmos_weevil_damage_cap_Lot079"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_080",
            "weighbridge_sync_citycrossdock",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "ExoticBerries_FaqMoistureDockage",
            232,
            1,
            1.0,
            83.8,
            "FaqMoistureDockage_CityCrossDock_weighbridge_sync_Lot080"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_081",
            "grain_dicky_probe_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "TableGrapes_FaqMoistureDockage",
            45,
            2,
            1.15,
            95.6,
            "FaqMoistureDockage_KiranaMorningDrop_grain_dicky_probe_Lot081"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_082",
            "excess_wt_deduct_directharvestbox",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "HighOilGroundnut_FaqMoistureDockage",
            63,
            3,
            1.3,
            92.8,
            "FaqMoistureDockage_DirectHarvestBox_excess_wt_deduct_Lot082"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_083",
            "foreign_matter_sieve_exportphytolane",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "LeafyGreens_FaqMoistureDockage",
            91,
            4,
            1.45,
            89.4,
            "FaqMoistureDockage_ExportPhytoLane_foreign_matter_sieve_Lot083"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_084",
            "weevil_damage_cap_foodbankrecovery",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "BasmatiPaddy_FaqMoistureDockage",
            134,
            5,
            1.6,
            92.8,
            "FaqMoistureDockage_FoodBankRecovery_weevil_damage_cap_Lot084"
        ));
        return rows;
    }

    private static List<FaqMoistureDockageControlSpec> loadSettlementStageSpecs() {
        List<FaqMoistureDockageControlSpec> rows = new ArrayList<>(22);
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_085",
            "weighbridge_sync_directharvestbox",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            247,
            1,
            1.75,
            85.0,
            "FaqMoistureDockage_DirectHarvestBox_weighbridge_sync_Lot085"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_086",
            "grain_dicky_probe_exportphytolane",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            60,
            2,
            1.9,
            96.8,
            "FaqMoistureDockage_ExportPhytoLane_grain_dicky_probe_Lot086"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_087",
            "excess_wt_deduct_foodbankrecovery",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            78,
            3,
            2.05,
            94.0,
            "FaqMoistureDockage_FoodBankRecovery_excess_wt_deduct_Lot087"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_088",
            "foreign_matter_sieve_fpoaggregation",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            106,
            4,
            1.0,
            90.6,
            "FaqMoistureDockage_FpoAggregation_foreign_matter_sieve_Lot088"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_089",
            "weevil_damage_cap_packhouseline",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            149,
            5,
            1.15,
            86.8,
            "FaqMoistureDockage_PackhouseLine_weevil_damage_cap_Lot089"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_090",
            "weighbridge_sync_reefertrunkline",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            202,
            1,
            1.3,
            89.5,
            "FaqMoistureDockage_ReeferTrunkLine_weighbridge_sync_Lot090"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_091",
            "grain_dicky_probe_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            265,
            2,
            1.45,
            85.0,
            "FaqMoistureDockage_HyperlocalDarkStore_grain_dicky_probe_Lot091"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_092",
            "excess_wt_deduct_horecakitchensupply",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            78,
            3,
            1.6,
            96.8,
            "FaqMoistureDockage_HorecaKitchenSupply_excess_wt_deduct_Lot092"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_093",
            "foreign_matter_sieve_mandispotauction",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            96,
            4,
            1.75,
            94.0,
            "FaqMoistureDockage_MandiSpotAuction_foreign_matter_sieve_Lot093"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_094",
            "weevil_damage_cap_pulpprocessingdiv",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            124,
            5,
            1.9,
            90.6,
            "FaqMoistureDockage_PulpProcessingDiv_weevil_damage_cap_Lot094"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_095",
            "weighbridge_sync_villagecollection",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            110,
            1,
            2.05,
            86.8,
            "FaqMoistureDockage_VillageCollection_weighbridge_sync_Lot095"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_096",
            "grain_dicky_probe_hydrocoolingbay",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            163,
            2,
            1.0,
            89.5,
            "FaqMoistureDockage_HydroCoolingBay_grain_dicky_probe_Lot096"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_097",
            "excess_wt_deduct_controlledatmos",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            226,
            3,
            1.15,
            85.0,
            "FaqMoistureDockage_ControlledAtmos_excess_wt_deduct_Lot097"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_098",
            "foreign_matter_sieve_citycrossdock",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            39,
            4,
            1.3,
            96.8,
            "FaqMoistureDockage_CityCrossDock_foreign_matter_sieve_Lot098"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_099",
            "weevil_damage_cap_kiranamorningdrop",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            57,
            5,
            1.45,
            94.0,
            "FaqMoistureDockage_KiranaMorningDrop_weevil_damage_cap_Lot099"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_100",
            "weighbridge_sync_directharvestbox",
            "UPI_T1_SETTLE_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            85,
            1,
            1.6,
            90.6,
            "FaqMoistureDockage_DirectHarvestBox_weighbridge_sync_Lot100"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_grain_dicky_probe_101",
            "grain_dicky_probe_exportphytolane",
            "IOT_LORA_POLL_FAQMOISTUREDOCKAGE",
            "SpiceCardamom_FaqMoistureDockage",
            128,
            2,
            1.75,
            86.8,
            "FaqMoistureDockage_ExportPhytoLane_grain_dicky_probe_Lot101"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_excess_wt_deduct_102",
            "excess_wt_deduct_foodbankrecovery",
            "VRP_MILK_RUN_FAQMOISTUREDOCKAGE",
            "CitrusOrchards_FaqMoistureDockage",
            181,
            3,
            1.9,
            89.5,
            "FaqMoistureDockage_FoodBankRecovery_excess_wt_deduct_Lot102"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_foreign_matter_sieve_103",
            "foreign_matter_sieve_fpoaggregation",
            "COA_MRL_ASSAY_FAQMOISTUREDOCKAGE",
            "A2DairyColdChain_FaqMoistureDockage",
            244,
            4,
            2.05,
            85.0,
            "FaqMoistureDockage_FpoAggregation_foreign_matter_sieve_Lot103"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weevil_damage_cap_104",
            "weevil_damage_cap_packhouseline",
            "COLD_CHAIN_2_4C_FAQMOISTUREDOCKAGE",
            "SolanaceousVeg_FaqMoistureDockage",
            57,
            5,
            1.0,
            96.8,
            "FaqMoistureDockage_PackhouseLine_weevil_damage_cap_Lot104"
        ));
        rows.add(new FaqMoistureDockageControlSpec(
            "ac_faq_moisture_dockage_weighbridge_sync_105",
            "weighbridge_sync_reefertrunkline",
            "FEFO_LOT_LOCK_FAQMOISTUREDOCKAGE",
            "DurumWheat_FaqMoistureDockage",
            75,
            1,
            1.15,
            94.0,
            "FaqMoistureDockage_ReeferTrunkLine_weighbridge_sync_Lot105"
        ));
        return rows;
    }

    public double computeFaqMoistureDockageGrainDickyProbeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FaqMoistureDockage.grain_dicky_probe");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFaqMoistureDockageExcessWtDeductYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FaqMoistureDockage.excess_wt_deduct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFaqMoistureDockageForeignMatterSieveYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FaqMoistureDockage.foreign_matter_sieve");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFaqMoistureDockageWeevilDamageCapYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FaqMoistureDockage.weevil_damage_cap");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFaqMoistureDockageWeighbridgeSyncYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FaqMoistureDockage.weighbridge_sync");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
