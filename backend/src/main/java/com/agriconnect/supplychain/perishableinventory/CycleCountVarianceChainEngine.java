package com.agriconnect.supplychain.perishableinventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CycleCountVarianceChainEngine {

    public record CycleCountVarianceControlSpec(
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

    public record CycleCountVarianceComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<CycleCountVarianceControlSpec> exceptionsFound
    ) {}

    private final Map<String, CycleCountVarianceControlSpec> specLedger = new LinkedHashMap<>();

    public CycleCountVarianceChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<CycleCountVarianceControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public CycleCountVarianceComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<CycleCountVarianceControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new CycleCountVarianceComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<CycleCountVarianceControlSpec> loadHarvestStageSpecs() {
        List<CycleCountVarianceControlSpec> rows = new ArrayList<>(22);
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_001",
            "blind_bin_recount_fpoaggregation",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            48,
            2,
            1.15,
            96.4,
            "CycleCountVariance_FpoAggregation_blind_bin_recount_Lot001"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_002",
            "crate_weight_drift_packhouseline",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            76,
            3,
            1.3,
            93.0,
            "CycleCountVariance_PackhouseLine_crate_weight_drift_Lot002"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_003",
            "theft_spoil_split_reefertrunkline",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            119,
            4,
            1.45,
            89.2,
            "CycleCountVariance_ReeferTrunkLine_theft_spoil_split_Lot003"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_004",
            "tolerance_1_5pct_hyperlocaldarkstore",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            172,
            5,
            1.6,
            84.7,
            "CycleCountVariance_HyperlocalDarkStore_tolerance_1_5pct_Lot004"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_005",
            "erp_adjust_audit_horecakitchensupply",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            235,
            1,
            1.75,
            80.2,
            "CycleCountVariance_HorecaKitchenSupply_erp_adjust_audit_Lot005"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_006",
            "blind_bin_recount_mandispotauction",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            48,
            2,
            1.9,
            97.0,
            "CycleCountVariance_MandiSpotAuction_blind_bin_recount_Lot006"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_007",
            "crate_weight_drift_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            66,
            3,
            2.05,
            96.4,
            "CycleCountVariance_PulpProcessingDiv_crate_weight_drift_Lot007"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_008",
            "theft_spoil_split_villagecollection",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            94,
            4,
            1.0,
            93.0,
            "CycleCountVariance_VillageCollection_theft_spoil_split_Lot008"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_009",
            "tolerance_1_5pct_hydrocoolingbay",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            137,
            5,
            1.15,
            89.2,
            "CycleCountVariance_HydroCoolingBay_tolerance_1_5pct_Lot009"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_010",
            "erp_adjust_audit_controlledatmos",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            190,
            1,
            1.3,
            84.7,
            "CycleCountVariance_ControlledAtmos_erp_adjust_audit_Lot010"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_011",
            "blind_bin_recount_citycrossdock",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            253,
            2,
            1.45,
            80.2,
            "CycleCountVariance_CityCrossDock_blind_bin_recount_Lot011"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_012",
            "crate_weight_drift_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            66,
            3,
            1.6,
            97.0,
            "CycleCountVariance_KiranaMorningDrop_crate_weight_drift_Lot012"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_013",
            "theft_spoil_split_directharvestbox",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            84,
            4,
            1.75,
            96.4,
            "CycleCountVariance_DirectHarvestBox_theft_spoil_split_Lot013"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_014",
            "tolerance_1_5pct_exportphytolane",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            112,
            5,
            1.9,
            93.0,
            "CycleCountVariance_ExportPhytoLane_tolerance_1_5pct_Lot014"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_015",
            "erp_adjust_audit_foodbankrecovery",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            155,
            1,
            2.05,
            89.2,
            "CycleCountVariance_FoodBankRecovery_erp_adjust_audit_Lot015"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_016",
            "blind_bin_recount_fpoaggregation",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            208,
            2,
            1.0,
            84.7,
            "CycleCountVariance_FpoAggregation_blind_bin_recount_Lot016"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_017",
            "crate_weight_drift_packhouseline",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            271,
            3,
            1.15,
            80.2,
            "CycleCountVariance_PackhouseLine_crate_weight_drift_Lot017"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_018",
            "theft_spoil_split_reefertrunkline",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            84,
            4,
            1.3,
            97.0,
            "CycleCountVariance_ReeferTrunkLine_theft_spoil_split_Lot018"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_019",
            "tolerance_1_5pct_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            45,
            5,
            1.45,
            96.4,
            "CycleCountVariance_HyperlocalDarkStore_tolerance_1_5pct_Lot019"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_020",
            "erp_adjust_audit_horecakitchensupply",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            73,
            1,
            1.6,
            93.0,
            "CycleCountVariance_HorecaKitchenSupply_erp_adjust_audit_Lot020"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_021",
            "blind_bin_recount_mandispotauction",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            116,
            2,
            1.75,
            89.2,
            "CycleCountVariance_MandiSpotAuction_blind_bin_recount_Lot021"
        ));
        return rows;
    }

    private static List<CycleCountVarianceControlSpec> loadSortingStageSpecs() {
        List<CycleCountVarianceControlSpec> rows = new ArrayList<>(22);
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_022",
            "crate_weight_drift_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "TableGrapes_CycleCountVariance",
            229,
            3,
            1.9,
            81.4,
            "CycleCountVariance_HyperlocalDarkStore_crate_weight_drift_Lot022"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_023",
            "theft_spoil_split_horecakitchensupply",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "HighOilGroundnut_CycleCountVariance",
            42,
            4,
            2.05,
            93.2,
            "CycleCountVariance_HorecaKitchenSupply_theft_spoil_split_Lot023"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_024",
            "tolerance_1_5pct_mandispotauction",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "LeafyGreens_CycleCountVariance",
            60,
            5,
            1.0,
            97.0,
            "CycleCountVariance_MandiSpotAuction_tolerance_1_5pct_Lot024"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_025",
            "erp_adjust_audit_pulpprocessingdiv",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "BasmatiPaddy_CycleCountVariance",
            88,
            1,
            1.15,
            94.2,
            "CycleCountVariance_PulpProcessingDiv_erp_adjust_audit_Lot025"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_026",
            "blind_bin_recount_villagecollection",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "ExoticBerries_CycleCountVariance",
            131,
            2,
            1.3,
            90.4,
            "CycleCountVariance_VillageCollection_blind_bin_recount_Lot026"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_027",
            "crate_weight_drift_hydrocoolingbay",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "TableGrapes_CycleCountVariance",
            184,
            3,
            1.45,
            85.9,
            "CycleCountVariance_HydroCoolingBay_crate_weight_drift_Lot027"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_028",
            "theft_spoil_split_controlledatmos",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "HighOilGroundnut_CycleCountVariance",
            247,
            4,
            1.6,
            81.4,
            "CycleCountVariance_ControlledAtmos_theft_spoil_split_Lot028"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_029",
            "tolerance_1_5pct_citycrossdock",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "LeafyGreens_CycleCountVariance",
            60,
            5,
            1.75,
            93.2,
            "CycleCountVariance_CityCrossDock_tolerance_1_5pct_Lot029"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_030",
            "erp_adjust_audit_kiranamorningdrop",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "BasmatiPaddy_CycleCountVariance",
            78,
            1,
            1.9,
            97.0,
            "CycleCountVariance_KiranaMorningDrop_erp_adjust_audit_Lot030"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_031",
            "blind_bin_recount_directharvestbox",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "ExoticBerries_CycleCountVariance",
            106,
            2,
            2.05,
            94.2,
            "CycleCountVariance_DirectHarvestBox_blind_bin_recount_Lot031"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_032",
            "crate_weight_drift_exportphytolane",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "TableGrapes_CycleCountVariance",
            149,
            3,
            1.0,
            90.4,
            "CycleCountVariance_ExportPhytoLane_crate_weight_drift_Lot032"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_033",
            "theft_spoil_split_foodbankrecovery",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "HighOilGroundnut_CycleCountVariance",
            202,
            4,
            1.15,
            85.9,
            "CycleCountVariance_FoodBankRecovery_theft_spoil_split_Lot033"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_034",
            "tolerance_1_5pct_fpoaggregation",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "LeafyGreens_CycleCountVariance",
            265,
            5,
            1.3,
            81.4,
            "CycleCountVariance_FpoAggregation_tolerance_1_5pct_Lot034"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_035",
            "erp_adjust_audit_packhouseline",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "BasmatiPaddy_CycleCountVariance",
            78,
            1,
            1.45,
            93.2,
            "CycleCountVariance_PackhouseLine_erp_adjust_audit_Lot035"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_036",
            "blind_bin_recount_reefertrunkline",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "ExoticBerries_CycleCountVariance",
            96,
            2,
            1.6,
            97.0,
            "CycleCountVariance_ReeferTrunkLine_blind_bin_recount_Lot036"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_037",
            "crate_weight_drift_hyperlocaldarkstore",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "TableGrapes_CycleCountVariance",
            124,
            3,
            1.75,
            94.2,
            "CycleCountVariance_HyperlocalDarkStore_crate_weight_drift_Lot037"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_038",
            "theft_spoil_split_horecakitchensupply",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "HighOilGroundnut_CycleCountVariance",
            110,
            4,
            1.9,
            90.4,
            "CycleCountVariance_HorecaKitchenSupply_theft_spoil_split_Lot038"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_039",
            "tolerance_1_5pct_mandispotauction",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "LeafyGreens_CycleCountVariance",
            163,
            5,
            2.05,
            85.9,
            "CycleCountVariance_MandiSpotAuction_tolerance_1_5pct_Lot039"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_040",
            "erp_adjust_audit_pulpprocessingdiv",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "BasmatiPaddy_CycleCountVariance",
            226,
            1,
            1.0,
            81.4,
            "CycleCountVariance_PulpProcessingDiv_erp_adjust_audit_Lot040"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_041",
            "blind_bin_recount_villagecollection",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "ExoticBerries_CycleCountVariance",
            39,
            2,
            1.15,
            93.2,
            "CycleCountVariance_VillageCollection_blind_bin_recount_Lot041"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_042",
            "crate_weight_drift_hydrocoolingbay",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "TableGrapes_CycleCountVariance",
            57,
            3,
            1.3,
            97.0,
            "CycleCountVariance_HydroCoolingBay_crate_weight_drift_Lot042"
        ));
        return rows;
    }

    private static List<CycleCountVarianceControlSpec> loadColdTransitStageSpecs() {
        List<CycleCountVarianceControlSpec> rows = new ArrayList<>(22);
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_043",
            "theft_spoil_split_pulpprocessingdiv",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            125,
            4,
            1.45,
            91.6,
            "CycleCountVariance_PulpProcessingDiv_theft_spoil_split_Lot043"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_044",
            "tolerance_1_5pct_villagecollection",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            178,
            5,
            1.6,
            87.1,
            "CycleCountVariance_VillageCollection_tolerance_1_5pct_Lot044"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_045",
            "erp_adjust_audit_hydrocoolingbay",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            241,
            1,
            1.75,
            82.6,
            "CycleCountVariance_HydroCoolingBay_erp_adjust_audit_Lot045"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_046",
            "blind_bin_recount_controlledatmos",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            54,
            2,
            1.9,
            94.4,
            "CycleCountVariance_ControlledAtmos_blind_bin_recount_Lot046"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_047",
            "crate_weight_drift_citycrossdock",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            72,
            3,
            2.05,
            91.6,
            "CycleCountVariance_CityCrossDock_crate_weight_drift_Lot047"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_048",
            "theft_spoil_split_kiranamorningdrop",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            100,
            4,
            1.0,
            95.4,
            "CycleCountVariance_KiranaMorningDrop_theft_spoil_split_Lot048"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_049",
            "tolerance_1_5pct_directharvestbox",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            143,
            5,
            1.15,
            91.6,
            "CycleCountVariance_DirectHarvestBox_tolerance_1_5pct_Lot049"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_050",
            "erp_adjust_audit_exportphytolane",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            196,
            1,
            1.3,
            87.1,
            "CycleCountVariance_ExportPhytoLane_erp_adjust_audit_Lot050"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_051",
            "blind_bin_recount_foodbankrecovery",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            259,
            2,
            1.45,
            82.6,
            "CycleCountVariance_FoodBankRecovery_blind_bin_recount_Lot051"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_052",
            "crate_weight_drift_fpoaggregation",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            72,
            3,
            1.6,
            94.4,
            "CycleCountVariance_FpoAggregation_crate_weight_drift_Lot052"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_053",
            "theft_spoil_split_packhouseline",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            90,
            4,
            1.75,
            91.6,
            "CycleCountVariance_PackhouseLine_theft_spoil_split_Lot053"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_054",
            "tolerance_1_5pct_reefertrunkline",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            118,
            5,
            1.9,
            95.4,
            "CycleCountVariance_ReeferTrunkLine_tolerance_1_5pct_Lot054"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_055",
            "erp_adjust_audit_hyperlocaldarkstore",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            161,
            1,
            2.05,
            91.6,
            "CycleCountVariance_HyperlocalDarkStore_erp_adjust_audit_Lot055"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_056",
            "blind_bin_recount_horecakitchensupply",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            214,
            2,
            1.0,
            87.1,
            "CycleCountVariance_HorecaKitchenSupply_blind_bin_recount_Lot056"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_057",
            "crate_weight_drift_mandispotauction",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            220,
            3,
            1.15,
            82.6,
            "CycleCountVariance_MandiSpotAuction_crate_weight_drift_Lot057"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_058",
            "theft_spoil_split_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            33,
            4,
            1.3,
            94.4,
            "CycleCountVariance_PulpProcessingDiv_theft_spoil_split_Lot058"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_059",
            "tolerance_1_5pct_villagecollection",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            51,
            5,
            1.45,
            91.6,
            "CycleCountVariance_VillageCollection_tolerance_1_5pct_Lot059"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_060",
            "erp_adjust_audit_hydrocoolingbay",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            79,
            1,
            1.6,
            95.4,
            "CycleCountVariance_HydroCoolingBay_erp_adjust_audit_Lot060"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_061",
            "blind_bin_recount_controlledatmos",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            122,
            2,
            1.75,
            91.6,
            "CycleCountVariance_ControlledAtmos_blind_bin_recount_Lot061"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_062",
            "crate_weight_drift_citycrossdock",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            175,
            3,
            1.9,
            87.1,
            "CycleCountVariance_CityCrossDock_crate_weight_drift_Lot062"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_063",
            "theft_spoil_split_kiranamorningdrop",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            238,
            4,
            2.05,
            82.6,
            "CycleCountVariance_KiranaMorningDrop_theft_spoil_split_Lot063"
        ));
        return rows;
    }

    private static List<CycleCountVarianceControlSpec> loadDarkStoreStageSpecs() {
        List<CycleCountVarianceControlSpec> rows = new ArrayList<>(22);
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_064",
            "tolerance_1_5pct_controlledatmos",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "BasmatiPaddy_CycleCountVariance",
            66,
            5,
            1.0,
            92.8,
            "CycleCountVariance_ControlledAtmos_tolerance_1_5pct_Lot064"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_065",
            "erp_adjust_audit_citycrossdock",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "ExoticBerries_CycleCountVariance",
            94,
            1,
            1.15,
            89.4,
            "CycleCountVariance_CityCrossDock_erp_adjust_audit_Lot065"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_066",
            "blind_bin_recount_kiranamorningdrop",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "TableGrapes_CycleCountVariance",
            137,
            2,
            1.3,
            92.8,
            "CycleCountVariance_KiranaMorningDrop_blind_bin_recount_Lot066"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_067",
            "crate_weight_drift_directharvestbox",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "HighOilGroundnut_CycleCountVariance",
            190,
            3,
            1.45,
            88.3,
            "CycleCountVariance_DirectHarvestBox_crate_weight_drift_Lot067"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_068",
            "theft_spoil_split_exportphytolane",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "LeafyGreens_CycleCountVariance",
            253,
            4,
            1.6,
            83.8,
            "CycleCountVariance_ExportPhytoLane_theft_spoil_split_Lot068"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_069",
            "tolerance_1_5pct_foodbankrecovery",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "BasmatiPaddy_CycleCountVariance",
            66,
            5,
            1.75,
            95.6,
            "CycleCountVariance_FoodBankRecovery_tolerance_1_5pct_Lot069"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_070",
            "erp_adjust_audit_fpoaggregation",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "ExoticBerries_CycleCountVariance",
            84,
            1,
            1.9,
            92.8,
            "CycleCountVariance_FpoAggregation_erp_adjust_audit_Lot070"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_071",
            "blind_bin_recount_packhouseline",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "TableGrapes_CycleCountVariance",
            112,
            2,
            2.05,
            89.4,
            "CycleCountVariance_PackhouseLine_blind_bin_recount_Lot071"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_072",
            "crate_weight_drift_reefertrunkline",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "HighOilGroundnut_CycleCountVariance",
            155,
            3,
            1.0,
            92.8,
            "CycleCountVariance_ReeferTrunkLine_crate_weight_drift_Lot072"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_073",
            "theft_spoil_split_hyperlocaldarkstore",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "LeafyGreens_CycleCountVariance",
            208,
            4,
            1.15,
            88.3,
            "CycleCountVariance_HyperlocalDarkStore_theft_spoil_split_Lot073"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_074",
            "tolerance_1_5pct_horecakitchensupply",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "BasmatiPaddy_CycleCountVariance",
            271,
            5,
            1.3,
            83.8,
            "CycleCountVariance_HorecaKitchenSupply_tolerance_1_5pct_Lot074"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_075",
            "erp_adjust_audit_mandispotauction",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "ExoticBerries_CycleCountVariance",
            84,
            1,
            1.45,
            95.6,
            "CycleCountVariance_MandiSpotAuction_erp_adjust_audit_Lot075"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_076",
            "blind_bin_recount_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "TableGrapes_CycleCountVariance",
            45,
            2,
            1.6,
            92.8,
            "CycleCountVariance_PulpProcessingDiv_blind_bin_recount_Lot076"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_077",
            "crate_weight_drift_villagecollection",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "HighOilGroundnut_CycleCountVariance",
            73,
            3,
            1.75,
            89.4,
            "CycleCountVariance_VillageCollection_crate_weight_drift_Lot077"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_078",
            "theft_spoil_split_hydrocoolingbay",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "LeafyGreens_CycleCountVariance",
            116,
            4,
            1.9,
            92.8,
            "CycleCountVariance_HydroCoolingBay_theft_spoil_split_Lot078"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_079",
            "tolerance_1_5pct_controlledatmos",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "BasmatiPaddy_CycleCountVariance",
            169,
            5,
            2.05,
            88.3,
            "CycleCountVariance_ControlledAtmos_tolerance_1_5pct_Lot079"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_080",
            "erp_adjust_audit_citycrossdock",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "ExoticBerries_CycleCountVariance",
            232,
            1,
            1.0,
            83.8,
            "CycleCountVariance_CityCrossDock_erp_adjust_audit_Lot080"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_081",
            "blind_bin_recount_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "TableGrapes_CycleCountVariance",
            45,
            2,
            1.15,
            95.6,
            "CycleCountVariance_KiranaMorningDrop_blind_bin_recount_Lot081"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_082",
            "crate_weight_drift_directharvestbox",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "HighOilGroundnut_CycleCountVariance",
            63,
            3,
            1.3,
            92.8,
            "CycleCountVariance_DirectHarvestBox_crate_weight_drift_Lot082"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_083",
            "theft_spoil_split_exportphytolane",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "LeafyGreens_CycleCountVariance",
            91,
            4,
            1.45,
            89.4,
            "CycleCountVariance_ExportPhytoLane_theft_spoil_split_Lot083"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_084",
            "tolerance_1_5pct_foodbankrecovery",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "BasmatiPaddy_CycleCountVariance",
            134,
            5,
            1.6,
            92.8,
            "CycleCountVariance_FoodBankRecovery_tolerance_1_5pct_Lot084"
        ));
        return rows;
    }

    private static List<CycleCountVarianceControlSpec> loadSettlementStageSpecs() {
        List<CycleCountVarianceControlSpec> rows = new ArrayList<>(22);
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_085",
            "erp_adjust_audit_directharvestbox",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            247,
            1,
            1.75,
            85.0,
            "CycleCountVariance_DirectHarvestBox_erp_adjust_audit_Lot085"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_086",
            "blind_bin_recount_exportphytolane",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            60,
            2,
            1.9,
            96.8,
            "CycleCountVariance_ExportPhytoLane_blind_bin_recount_Lot086"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_087",
            "crate_weight_drift_foodbankrecovery",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            78,
            3,
            2.05,
            94.0,
            "CycleCountVariance_FoodBankRecovery_crate_weight_drift_Lot087"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_088",
            "theft_spoil_split_fpoaggregation",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            106,
            4,
            1.0,
            90.6,
            "CycleCountVariance_FpoAggregation_theft_spoil_split_Lot088"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_089",
            "tolerance_1_5pct_packhouseline",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            149,
            5,
            1.15,
            86.8,
            "CycleCountVariance_PackhouseLine_tolerance_1_5pct_Lot089"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_090",
            "erp_adjust_audit_reefertrunkline",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            202,
            1,
            1.3,
            89.5,
            "CycleCountVariance_ReeferTrunkLine_erp_adjust_audit_Lot090"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_091",
            "blind_bin_recount_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            265,
            2,
            1.45,
            85.0,
            "CycleCountVariance_HyperlocalDarkStore_blind_bin_recount_Lot091"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_092",
            "crate_weight_drift_horecakitchensupply",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            78,
            3,
            1.6,
            96.8,
            "CycleCountVariance_HorecaKitchenSupply_crate_weight_drift_Lot092"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_093",
            "theft_spoil_split_mandispotauction",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            96,
            4,
            1.75,
            94.0,
            "CycleCountVariance_MandiSpotAuction_theft_spoil_split_Lot093"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_094",
            "tolerance_1_5pct_pulpprocessingdiv",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            124,
            5,
            1.9,
            90.6,
            "CycleCountVariance_PulpProcessingDiv_tolerance_1_5pct_Lot094"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_095",
            "erp_adjust_audit_villagecollection",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            110,
            1,
            2.05,
            86.8,
            "CycleCountVariance_VillageCollection_erp_adjust_audit_Lot095"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_096",
            "blind_bin_recount_hydrocoolingbay",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            163,
            2,
            1.0,
            89.5,
            "CycleCountVariance_HydroCoolingBay_blind_bin_recount_Lot096"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_097",
            "crate_weight_drift_controlledatmos",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            226,
            3,
            1.15,
            85.0,
            "CycleCountVariance_ControlledAtmos_crate_weight_drift_Lot097"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_098",
            "theft_spoil_split_citycrossdock",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            39,
            4,
            1.3,
            96.8,
            "CycleCountVariance_CityCrossDock_theft_spoil_split_Lot098"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_099",
            "tolerance_1_5pct_kiranamorningdrop",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            57,
            5,
            1.45,
            94.0,
            "CycleCountVariance_KiranaMorningDrop_tolerance_1_5pct_Lot099"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_100",
            "erp_adjust_audit_directharvestbox",
            "UPI_T1_SETTLE_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            85,
            1,
            1.6,
            90.6,
            "CycleCountVariance_DirectHarvestBox_erp_adjust_audit_Lot100"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_blind_bin_recount_101",
            "blind_bin_recount_exportphytolane",
            "IOT_LORA_POLL_CYCLECOUNTVARIANCE",
            "SpiceCardamom_CycleCountVariance",
            128,
            2,
            1.75,
            86.8,
            "CycleCountVariance_ExportPhytoLane_blind_bin_recount_Lot101"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_crate_weight_drift_102",
            "crate_weight_drift_foodbankrecovery",
            "VRP_MILK_RUN_CYCLECOUNTVARIANCE",
            "CitrusOrchards_CycleCountVariance",
            181,
            3,
            1.9,
            89.5,
            "CycleCountVariance_FoodBankRecovery_crate_weight_drift_Lot102"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_theft_spoil_split_103",
            "theft_spoil_split_fpoaggregation",
            "COA_MRL_ASSAY_CYCLECOUNTVARIANCE",
            "A2DairyColdChain_CycleCountVariance",
            244,
            4,
            2.05,
            85.0,
            "CycleCountVariance_FpoAggregation_theft_spoil_split_Lot103"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_tolerance_1_5pct_104",
            "tolerance_1_5pct_packhouseline",
            "COLD_CHAIN_2_4C_CYCLECOUNTVARIANCE",
            "SolanaceousVeg_CycleCountVariance",
            57,
            5,
            1.0,
            96.8,
            "CycleCountVariance_PackhouseLine_tolerance_1_5pct_Lot104"
        ));
        rows.add(new CycleCountVarianceControlSpec(
            "ac_cycle_count_variance_erp_adjust_audit_105",
            "erp_adjust_audit_reefertrunkline",
            "FEFO_LOT_LOCK_CYCLECOUNTVARIANCE",
            "DurumWheat_CycleCountVariance",
            75,
            1,
            1.15,
            94.0,
            "CycleCountVariance_ReeferTrunkLine_erp_adjust_audit_Lot105"
        ));
        return rows;
    }

    public double computeCycleCountVarianceBlindBinRecountYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CycleCountVariance.blind_bin_recount");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCycleCountVarianceCrateWeightDriftYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CycleCountVariance.crate_weight_drift");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCycleCountVarianceTheftSpoilSplitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CycleCountVariance.theft_spoil_split");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCycleCountVarianceTolerance15pctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CycleCountVariance.tolerance_1_5pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCycleCountVarianceErpAdjustAuditYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CycleCountVariance.erp_adjust_audit");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
