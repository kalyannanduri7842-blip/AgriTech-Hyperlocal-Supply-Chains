package com.agriconnect.supplychain.platformreliability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SloBurnBudgetChainEngine {

    public record SloBurnBudgetControlSpec(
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

    public record SloBurnBudgetComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<SloBurnBudgetControlSpec> exceptionsFound
    ) {}

    private final Map<String, SloBurnBudgetControlSpec> specLedger = new LinkedHashMap<>();

    public SloBurnBudgetChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<SloBurnBudgetControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public SloBurnBudgetComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<SloBurnBudgetControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new SloBurnBudgetComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<SloBurnBudgetControlSpec> loadHarvestStageSpecs() {
        List<SloBurnBudgetControlSpec> rows = new ArrayList<>(22);
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_001",
            "target_99_9_api_fpoaggregation",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            48,
            2,
            1.15,
            96.4,
            "SloBurnBudget_FpoAggregation_target_99_9_api_Lot001"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_002",
            "iot_ingest_99_95_packhouseline",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            76,
            3,
            1.3,
            93.0,
            "SloBurnBudget_PackhouseLine_iot_ingest_99_95_Lot002"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_003",
            "payout_sla_t1_reefertrunkline",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            119,
            4,
            1.45,
            89.2,
            "SloBurnBudget_ReeferTrunkLine_payout_sla_t1_Lot003"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_004",
            "alert_burn_2x_hyperlocaldarkstore",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            172,
            5,
            1.6,
            84.7,
            "SloBurnBudget_HyperlocalDarkStore_alert_burn_2x_Lot004"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_005",
            "dr_backup_rpo_horecakitchensupply",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            235,
            1,
            1.75,
            80.2,
            "SloBurnBudget_HorecaKitchenSupply_dr_backup_rpo_Lot005"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_006",
            "target_99_9_api_mandispotauction",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            48,
            2,
            1.9,
            97.0,
            "SloBurnBudget_MandiSpotAuction_target_99_9_api_Lot006"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_007",
            "iot_ingest_99_95_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            66,
            3,
            2.05,
            96.4,
            "SloBurnBudget_PulpProcessingDiv_iot_ingest_99_95_Lot007"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_008",
            "payout_sla_t1_villagecollection",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            94,
            4,
            1.0,
            93.0,
            "SloBurnBudget_VillageCollection_payout_sla_t1_Lot008"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_009",
            "alert_burn_2x_hydrocoolingbay",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            137,
            5,
            1.15,
            89.2,
            "SloBurnBudget_HydroCoolingBay_alert_burn_2x_Lot009"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_010",
            "dr_backup_rpo_controlledatmos",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            190,
            1,
            1.3,
            84.7,
            "SloBurnBudget_ControlledAtmos_dr_backup_rpo_Lot010"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_011",
            "target_99_9_api_citycrossdock",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            253,
            2,
            1.45,
            80.2,
            "SloBurnBudget_CityCrossDock_target_99_9_api_Lot011"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_012",
            "iot_ingest_99_95_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            66,
            3,
            1.6,
            97.0,
            "SloBurnBudget_KiranaMorningDrop_iot_ingest_99_95_Lot012"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_013",
            "payout_sla_t1_directharvestbox",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            84,
            4,
            1.75,
            96.4,
            "SloBurnBudget_DirectHarvestBox_payout_sla_t1_Lot013"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_014",
            "alert_burn_2x_exportphytolane",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            112,
            5,
            1.9,
            93.0,
            "SloBurnBudget_ExportPhytoLane_alert_burn_2x_Lot014"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_015",
            "dr_backup_rpo_foodbankrecovery",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            155,
            1,
            2.05,
            89.2,
            "SloBurnBudget_FoodBankRecovery_dr_backup_rpo_Lot015"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_016",
            "target_99_9_api_fpoaggregation",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            208,
            2,
            1.0,
            84.7,
            "SloBurnBudget_FpoAggregation_target_99_9_api_Lot016"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_017",
            "iot_ingest_99_95_packhouseline",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            271,
            3,
            1.15,
            80.2,
            "SloBurnBudget_PackhouseLine_iot_ingest_99_95_Lot017"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_018",
            "payout_sla_t1_reefertrunkline",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            84,
            4,
            1.3,
            97.0,
            "SloBurnBudget_ReeferTrunkLine_payout_sla_t1_Lot018"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_019",
            "alert_burn_2x_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            45,
            5,
            1.45,
            96.4,
            "SloBurnBudget_HyperlocalDarkStore_alert_burn_2x_Lot019"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_020",
            "dr_backup_rpo_horecakitchensupply",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            73,
            1,
            1.6,
            93.0,
            "SloBurnBudget_HorecaKitchenSupply_dr_backup_rpo_Lot020"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_021",
            "target_99_9_api_mandispotauction",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            116,
            2,
            1.75,
            89.2,
            "SloBurnBudget_MandiSpotAuction_target_99_9_api_Lot021"
        ));
        return rows;
    }

    private static List<SloBurnBudgetControlSpec> loadSortingStageSpecs() {
        List<SloBurnBudgetControlSpec> rows = new ArrayList<>(22);
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_022",
            "iot_ingest_99_95_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "TableGrapes_SloBurnBudget",
            229,
            3,
            1.9,
            81.4,
            "SloBurnBudget_HyperlocalDarkStore_iot_ingest_99_95_Lot022"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_023",
            "payout_sla_t1_horecakitchensupply",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "HighOilGroundnut_SloBurnBudget",
            42,
            4,
            2.05,
            93.2,
            "SloBurnBudget_HorecaKitchenSupply_payout_sla_t1_Lot023"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_024",
            "alert_burn_2x_mandispotauction",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "LeafyGreens_SloBurnBudget",
            60,
            5,
            1.0,
            97.0,
            "SloBurnBudget_MandiSpotAuction_alert_burn_2x_Lot024"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_025",
            "dr_backup_rpo_pulpprocessingdiv",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "BasmatiPaddy_SloBurnBudget",
            88,
            1,
            1.15,
            94.2,
            "SloBurnBudget_PulpProcessingDiv_dr_backup_rpo_Lot025"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_026",
            "target_99_9_api_villagecollection",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "ExoticBerries_SloBurnBudget",
            131,
            2,
            1.3,
            90.4,
            "SloBurnBudget_VillageCollection_target_99_9_api_Lot026"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_027",
            "iot_ingest_99_95_hydrocoolingbay",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "TableGrapes_SloBurnBudget",
            184,
            3,
            1.45,
            85.9,
            "SloBurnBudget_HydroCoolingBay_iot_ingest_99_95_Lot027"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_028",
            "payout_sla_t1_controlledatmos",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "HighOilGroundnut_SloBurnBudget",
            247,
            4,
            1.6,
            81.4,
            "SloBurnBudget_ControlledAtmos_payout_sla_t1_Lot028"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_029",
            "alert_burn_2x_citycrossdock",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "LeafyGreens_SloBurnBudget",
            60,
            5,
            1.75,
            93.2,
            "SloBurnBudget_CityCrossDock_alert_burn_2x_Lot029"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_030",
            "dr_backup_rpo_kiranamorningdrop",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "BasmatiPaddy_SloBurnBudget",
            78,
            1,
            1.9,
            97.0,
            "SloBurnBudget_KiranaMorningDrop_dr_backup_rpo_Lot030"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_031",
            "target_99_9_api_directharvestbox",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "ExoticBerries_SloBurnBudget",
            106,
            2,
            2.05,
            94.2,
            "SloBurnBudget_DirectHarvestBox_target_99_9_api_Lot031"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_032",
            "iot_ingest_99_95_exportphytolane",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "TableGrapes_SloBurnBudget",
            149,
            3,
            1.0,
            90.4,
            "SloBurnBudget_ExportPhytoLane_iot_ingest_99_95_Lot032"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_033",
            "payout_sla_t1_foodbankrecovery",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "HighOilGroundnut_SloBurnBudget",
            202,
            4,
            1.15,
            85.9,
            "SloBurnBudget_FoodBankRecovery_payout_sla_t1_Lot033"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_034",
            "alert_burn_2x_fpoaggregation",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "LeafyGreens_SloBurnBudget",
            265,
            5,
            1.3,
            81.4,
            "SloBurnBudget_FpoAggregation_alert_burn_2x_Lot034"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_035",
            "dr_backup_rpo_packhouseline",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "BasmatiPaddy_SloBurnBudget",
            78,
            1,
            1.45,
            93.2,
            "SloBurnBudget_PackhouseLine_dr_backup_rpo_Lot035"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_036",
            "target_99_9_api_reefertrunkline",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "ExoticBerries_SloBurnBudget",
            96,
            2,
            1.6,
            97.0,
            "SloBurnBudget_ReeferTrunkLine_target_99_9_api_Lot036"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_037",
            "iot_ingest_99_95_hyperlocaldarkstore",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "TableGrapes_SloBurnBudget",
            124,
            3,
            1.75,
            94.2,
            "SloBurnBudget_HyperlocalDarkStore_iot_ingest_99_95_Lot037"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_038",
            "payout_sla_t1_horecakitchensupply",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "HighOilGroundnut_SloBurnBudget",
            110,
            4,
            1.9,
            90.4,
            "SloBurnBudget_HorecaKitchenSupply_payout_sla_t1_Lot038"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_039",
            "alert_burn_2x_mandispotauction",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "LeafyGreens_SloBurnBudget",
            163,
            5,
            2.05,
            85.9,
            "SloBurnBudget_MandiSpotAuction_alert_burn_2x_Lot039"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_040",
            "dr_backup_rpo_pulpprocessingdiv",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "BasmatiPaddy_SloBurnBudget",
            226,
            1,
            1.0,
            81.4,
            "SloBurnBudget_PulpProcessingDiv_dr_backup_rpo_Lot040"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_041",
            "target_99_9_api_villagecollection",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "ExoticBerries_SloBurnBudget",
            39,
            2,
            1.15,
            93.2,
            "SloBurnBudget_VillageCollection_target_99_9_api_Lot041"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_042",
            "iot_ingest_99_95_hydrocoolingbay",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "TableGrapes_SloBurnBudget",
            57,
            3,
            1.3,
            97.0,
            "SloBurnBudget_HydroCoolingBay_iot_ingest_99_95_Lot042"
        ));
        return rows;
    }

    private static List<SloBurnBudgetControlSpec> loadColdTransitStageSpecs() {
        List<SloBurnBudgetControlSpec> rows = new ArrayList<>(22);
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_043",
            "payout_sla_t1_pulpprocessingdiv",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            125,
            4,
            1.45,
            91.6,
            "SloBurnBudget_PulpProcessingDiv_payout_sla_t1_Lot043"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_044",
            "alert_burn_2x_villagecollection",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            178,
            5,
            1.6,
            87.1,
            "SloBurnBudget_VillageCollection_alert_burn_2x_Lot044"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_045",
            "dr_backup_rpo_hydrocoolingbay",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            241,
            1,
            1.75,
            82.6,
            "SloBurnBudget_HydroCoolingBay_dr_backup_rpo_Lot045"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_046",
            "target_99_9_api_controlledatmos",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            54,
            2,
            1.9,
            94.4,
            "SloBurnBudget_ControlledAtmos_target_99_9_api_Lot046"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_047",
            "iot_ingest_99_95_citycrossdock",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            72,
            3,
            2.05,
            91.6,
            "SloBurnBudget_CityCrossDock_iot_ingest_99_95_Lot047"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_048",
            "payout_sla_t1_kiranamorningdrop",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            100,
            4,
            1.0,
            95.4,
            "SloBurnBudget_KiranaMorningDrop_payout_sla_t1_Lot048"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_049",
            "alert_burn_2x_directharvestbox",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            143,
            5,
            1.15,
            91.6,
            "SloBurnBudget_DirectHarvestBox_alert_burn_2x_Lot049"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_050",
            "dr_backup_rpo_exportphytolane",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            196,
            1,
            1.3,
            87.1,
            "SloBurnBudget_ExportPhytoLane_dr_backup_rpo_Lot050"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_051",
            "target_99_9_api_foodbankrecovery",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            259,
            2,
            1.45,
            82.6,
            "SloBurnBudget_FoodBankRecovery_target_99_9_api_Lot051"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_052",
            "iot_ingest_99_95_fpoaggregation",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            72,
            3,
            1.6,
            94.4,
            "SloBurnBudget_FpoAggregation_iot_ingest_99_95_Lot052"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_053",
            "payout_sla_t1_packhouseline",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            90,
            4,
            1.75,
            91.6,
            "SloBurnBudget_PackhouseLine_payout_sla_t1_Lot053"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_054",
            "alert_burn_2x_reefertrunkline",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            118,
            5,
            1.9,
            95.4,
            "SloBurnBudget_ReeferTrunkLine_alert_burn_2x_Lot054"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_055",
            "dr_backup_rpo_hyperlocaldarkstore",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            161,
            1,
            2.05,
            91.6,
            "SloBurnBudget_HyperlocalDarkStore_dr_backup_rpo_Lot055"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_056",
            "target_99_9_api_horecakitchensupply",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            214,
            2,
            1.0,
            87.1,
            "SloBurnBudget_HorecaKitchenSupply_target_99_9_api_Lot056"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_057",
            "iot_ingest_99_95_mandispotauction",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            220,
            3,
            1.15,
            82.6,
            "SloBurnBudget_MandiSpotAuction_iot_ingest_99_95_Lot057"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_058",
            "payout_sla_t1_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            33,
            4,
            1.3,
            94.4,
            "SloBurnBudget_PulpProcessingDiv_payout_sla_t1_Lot058"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_059",
            "alert_burn_2x_villagecollection",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            51,
            5,
            1.45,
            91.6,
            "SloBurnBudget_VillageCollection_alert_burn_2x_Lot059"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_060",
            "dr_backup_rpo_hydrocoolingbay",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            79,
            1,
            1.6,
            95.4,
            "SloBurnBudget_HydroCoolingBay_dr_backup_rpo_Lot060"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_061",
            "target_99_9_api_controlledatmos",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            122,
            2,
            1.75,
            91.6,
            "SloBurnBudget_ControlledAtmos_target_99_9_api_Lot061"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_062",
            "iot_ingest_99_95_citycrossdock",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            175,
            3,
            1.9,
            87.1,
            "SloBurnBudget_CityCrossDock_iot_ingest_99_95_Lot062"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_063",
            "payout_sla_t1_kiranamorningdrop",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            238,
            4,
            2.05,
            82.6,
            "SloBurnBudget_KiranaMorningDrop_payout_sla_t1_Lot063"
        ));
        return rows;
    }

    private static List<SloBurnBudgetControlSpec> loadDarkStoreStageSpecs() {
        List<SloBurnBudgetControlSpec> rows = new ArrayList<>(22);
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_064",
            "alert_burn_2x_controlledatmos",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "BasmatiPaddy_SloBurnBudget",
            66,
            5,
            1.0,
            92.8,
            "SloBurnBudget_ControlledAtmos_alert_burn_2x_Lot064"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_065",
            "dr_backup_rpo_citycrossdock",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "ExoticBerries_SloBurnBudget",
            94,
            1,
            1.15,
            89.4,
            "SloBurnBudget_CityCrossDock_dr_backup_rpo_Lot065"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_066",
            "target_99_9_api_kiranamorningdrop",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "TableGrapes_SloBurnBudget",
            137,
            2,
            1.3,
            92.8,
            "SloBurnBudget_KiranaMorningDrop_target_99_9_api_Lot066"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_067",
            "iot_ingest_99_95_directharvestbox",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "HighOilGroundnut_SloBurnBudget",
            190,
            3,
            1.45,
            88.3,
            "SloBurnBudget_DirectHarvestBox_iot_ingest_99_95_Lot067"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_068",
            "payout_sla_t1_exportphytolane",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "LeafyGreens_SloBurnBudget",
            253,
            4,
            1.6,
            83.8,
            "SloBurnBudget_ExportPhytoLane_payout_sla_t1_Lot068"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_069",
            "alert_burn_2x_foodbankrecovery",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "BasmatiPaddy_SloBurnBudget",
            66,
            5,
            1.75,
            95.6,
            "SloBurnBudget_FoodBankRecovery_alert_burn_2x_Lot069"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_070",
            "dr_backup_rpo_fpoaggregation",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "ExoticBerries_SloBurnBudget",
            84,
            1,
            1.9,
            92.8,
            "SloBurnBudget_FpoAggregation_dr_backup_rpo_Lot070"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_071",
            "target_99_9_api_packhouseline",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "TableGrapes_SloBurnBudget",
            112,
            2,
            2.05,
            89.4,
            "SloBurnBudget_PackhouseLine_target_99_9_api_Lot071"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_072",
            "iot_ingest_99_95_reefertrunkline",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "HighOilGroundnut_SloBurnBudget",
            155,
            3,
            1.0,
            92.8,
            "SloBurnBudget_ReeferTrunkLine_iot_ingest_99_95_Lot072"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_073",
            "payout_sla_t1_hyperlocaldarkstore",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "LeafyGreens_SloBurnBudget",
            208,
            4,
            1.15,
            88.3,
            "SloBurnBudget_HyperlocalDarkStore_payout_sla_t1_Lot073"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_074",
            "alert_burn_2x_horecakitchensupply",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "BasmatiPaddy_SloBurnBudget",
            271,
            5,
            1.3,
            83.8,
            "SloBurnBudget_HorecaKitchenSupply_alert_burn_2x_Lot074"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_075",
            "dr_backup_rpo_mandispotauction",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "ExoticBerries_SloBurnBudget",
            84,
            1,
            1.45,
            95.6,
            "SloBurnBudget_MandiSpotAuction_dr_backup_rpo_Lot075"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_076",
            "target_99_9_api_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "TableGrapes_SloBurnBudget",
            45,
            2,
            1.6,
            92.8,
            "SloBurnBudget_PulpProcessingDiv_target_99_9_api_Lot076"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_077",
            "iot_ingest_99_95_villagecollection",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "HighOilGroundnut_SloBurnBudget",
            73,
            3,
            1.75,
            89.4,
            "SloBurnBudget_VillageCollection_iot_ingest_99_95_Lot077"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_078",
            "payout_sla_t1_hydrocoolingbay",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "LeafyGreens_SloBurnBudget",
            116,
            4,
            1.9,
            92.8,
            "SloBurnBudget_HydroCoolingBay_payout_sla_t1_Lot078"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_079",
            "alert_burn_2x_controlledatmos",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "BasmatiPaddy_SloBurnBudget",
            169,
            5,
            2.05,
            88.3,
            "SloBurnBudget_ControlledAtmos_alert_burn_2x_Lot079"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_080",
            "dr_backup_rpo_citycrossdock",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "ExoticBerries_SloBurnBudget",
            232,
            1,
            1.0,
            83.8,
            "SloBurnBudget_CityCrossDock_dr_backup_rpo_Lot080"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_081",
            "target_99_9_api_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "TableGrapes_SloBurnBudget",
            45,
            2,
            1.15,
            95.6,
            "SloBurnBudget_KiranaMorningDrop_target_99_9_api_Lot081"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_082",
            "iot_ingest_99_95_directharvestbox",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "HighOilGroundnut_SloBurnBudget",
            63,
            3,
            1.3,
            92.8,
            "SloBurnBudget_DirectHarvestBox_iot_ingest_99_95_Lot082"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_083",
            "payout_sla_t1_exportphytolane",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "LeafyGreens_SloBurnBudget",
            91,
            4,
            1.45,
            89.4,
            "SloBurnBudget_ExportPhytoLane_payout_sla_t1_Lot083"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_084",
            "alert_burn_2x_foodbankrecovery",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "BasmatiPaddy_SloBurnBudget",
            134,
            5,
            1.6,
            92.8,
            "SloBurnBudget_FoodBankRecovery_alert_burn_2x_Lot084"
        ));
        return rows;
    }

    private static List<SloBurnBudgetControlSpec> loadSettlementStageSpecs() {
        List<SloBurnBudgetControlSpec> rows = new ArrayList<>(22);
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_085",
            "dr_backup_rpo_directharvestbox",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            247,
            1,
            1.75,
            85.0,
            "SloBurnBudget_DirectHarvestBox_dr_backup_rpo_Lot085"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_086",
            "target_99_9_api_exportphytolane",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            60,
            2,
            1.9,
            96.8,
            "SloBurnBudget_ExportPhytoLane_target_99_9_api_Lot086"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_087",
            "iot_ingest_99_95_foodbankrecovery",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            78,
            3,
            2.05,
            94.0,
            "SloBurnBudget_FoodBankRecovery_iot_ingest_99_95_Lot087"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_088",
            "payout_sla_t1_fpoaggregation",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            106,
            4,
            1.0,
            90.6,
            "SloBurnBudget_FpoAggregation_payout_sla_t1_Lot088"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_089",
            "alert_burn_2x_packhouseline",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            149,
            5,
            1.15,
            86.8,
            "SloBurnBudget_PackhouseLine_alert_burn_2x_Lot089"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_090",
            "dr_backup_rpo_reefertrunkline",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            202,
            1,
            1.3,
            89.5,
            "SloBurnBudget_ReeferTrunkLine_dr_backup_rpo_Lot090"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_091",
            "target_99_9_api_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            265,
            2,
            1.45,
            85.0,
            "SloBurnBudget_HyperlocalDarkStore_target_99_9_api_Lot091"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_092",
            "iot_ingest_99_95_horecakitchensupply",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            78,
            3,
            1.6,
            96.8,
            "SloBurnBudget_HorecaKitchenSupply_iot_ingest_99_95_Lot092"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_093",
            "payout_sla_t1_mandispotauction",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            96,
            4,
            1.75,
            94.0,
            "SloBurnBudget_MandiSpotAuction_payout_sla_t1_Lot093"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_094",
            "alert_burn_2x_pulpprocessingdiv",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            124,
            5,
            1.9,
            90.6,
            "SloBurnBudget_PulpProcessingDiv_alert_burn_2x_Lot094"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_095",
            "dr_backup_rpo_villagecollection",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            110,
            1,
            2.05,
            86.8,
            "SloBurnBudget_VillageCollection_dr_backup_rpo_Lot095"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_096",
            "target_99_9_api_hydrocoolingbay",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            163,
            2,
            1.0,
            89.5,
            "SloBurnBudget_HydroCoolingBay_target_99_9_api_Lot096"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_097",
            "iot_ingest_99_95_controlledatmos",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            226,
            3,
            1.15,
            85.0,
            "SloBurnBudget_ControlledAtmos_iot_ingest_99_95_Lot097"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_098",
            "payout_sla_t1_citycrossdock",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            39,
            4,
            1.3,
            96.8,
            "SloBurnBudget_CityCrossDock_payout_sla_t1_Lot098"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_099",
            "alert_burn_2x_kiranamorningdrop",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            57,
            5,
            1.45,
            94.0,
            "SloBurnBudget_KiranaMorningDrop_alert_burn_2x_Lot099"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_100",
            "dr_backup_rpo_directharvestbox",
            "UPI_T1_SETTLE_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            85,
            1,
            1.6,
            90.6,
            "SloBurnBudget_DirectHarvestBox_dr_backup_rpo_Lot100"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_target_99_9_api_101",
            "target_99_9_api_exportphytolane",
            "IOT_LORA_POLL_SLOBURNBUDGET",
            "SpiceCardamom_SloBurnBudget",
            128,
            2,
            1.75,
            86.8,
            "SloBurnBudget_ExportPhytoLane_target_99_9_api_Lot101"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_iot_ingest_99_95_102",
            "iot_ingest_99_95_foodbankrecovery",
            "VRP_MILK_RUN_SLOBURNBUDGET",
            "CitrusOrchards_SloBurnBudget",
            181,
            3,
            1.9,
            89.5,
            "SloBurnBudget_FoodBankRecovery_iot_ingest_99_95_Lot102"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_payout_sla_t1_103",
            "payout_sla_t1_fpoaggregation",
            "COA_MRL_ASSAY_SLOBURNBUDGET",
            "A2DairyColdChain_SloBurnBudget",
            244,
            4,
            2.05,
            85.0,
            "SloBurnBudget_FpoAggregation_payout_sla_t1_Lot103"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_alert_burn_2x_104",
            "alert_burn_2x_packhouseline",
            "COLD_CHAIN_2_4C_SLOBURNBUDGET",
            "SolanaceousVeg_SloBurnBudget",
            57,
            5,
            1.0,
            96.8,
            "SloBurnBudget_PackhouseLine_alert_burn_2x_Lot104"
        ));
        rows.add(new SloBurnBudgetControlSpec(
            "ac_slo_burn_budget_dr_backup_rpo_105",
            "dr_backup_rpo_reefertrunkline",
            "FEFO_LOT_LOCK_SLOBURNBUDGET",
            "DurumWheat_SloBurnBudget",
            75,
            1,
            1.15,
            94.0,
            "SloBurnBudget_ReeferTrunkLine_dr_backup_rpo_Lot105"
        ));
        return rows;
    }

    public double computeSloBurnBudgetTarget999ApiYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SloBurnBudget.target_99_9_api");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSloBurnBudgetIotIngest9995YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SloBurnBudget.iot_ingest_99_95");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSloBurnBudgetPayoutSlaT1YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SloBurnBudget.payout_sla_t1");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSloBurnBudgetAlertBurn2xYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SloBurnBudget.alert_burn_2x");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSloBurnBudgetDrBackupRpoYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SloBurnBudget.dr_backup_rpo");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
