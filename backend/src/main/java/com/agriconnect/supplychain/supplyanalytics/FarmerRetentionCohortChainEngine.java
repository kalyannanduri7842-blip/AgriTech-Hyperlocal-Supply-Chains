package com.agriconnect.supplychain.supplyanalytics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FarmerRetentionCohortChainEngine {

    public record FarmerRetentionCohortControlSpec(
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

    public record FarmerRetentionCohortComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<FarmerRetentionCohortControlSpec> exceptionsFound
    ) {}

    private final Map<String, FarmerRetentionCohortControlSpec> specLedger = new LinkedHashMap<>();

    public FarmerRetentionCohortChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<FarmerRetentionCohortControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public FarmerRetentionCohortComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<FarmerRetentionCohortControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new FarmerRetentionCohortComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<FarmerRetentionCohortControlSpec> loadHarvestStageSpecs() {
        List<FarmerRetentionCohortControlSpec> rows = new ArrayList<>(22);
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_001",
            "season_kharif_rabi_fpoaggregation",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            48,
            2,
            1.15,
            96.4,
            "FarmerRetentionCohort_FpoAggregation_season_kharif_rabi_Lot001"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_002",
            "nps_payout_speed_packhouseline",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            76,
            3,
            1.3,
            93.0,
            "FarmerRetentionCohort_PackhouseLine_nps_payout_speed_Lot002"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_003",
            "churn_early_signal_reefertrunkline",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            119,
            4,
            1.45,
            89.2,
            "FarmerRetentionCohort_ReeferTrunkLine_churn_early_signal_Lot003"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_004",
            "price_loyalty_idx_hyperlocaldarkstore",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            172,
            5,
            1.6,
            84.7,
            "FarmerRetentionCohort_HyperlocalDarkStore_price_loyalty_idx_Lot004"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_005",
            "fpo_expansion_horecakitchensupply",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            235,
            1,
            1.75,
            80.2,
            "FarmerRetentionCohort_HorecaKitchenSupply_fpo_expansion_Lot005"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_006",
            "season_kharif_rabi_mandispotauction",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            48,
            2,
            1.9,
            97.0,
            "FarmerRetentionCohort_MandiSpotAuction_season_kharif_rabi_Lot006"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_007",
            "nps_payout_speed_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            66,
            3,
            2.05,
            96.4,
            "FarmerRetentionCohort_PulpProcessingDiv_nps_payout_speed_Lot007"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_008",
            "churn_early_signal_villagecollection",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            94,
            4,
            1.0,
            93.0,
            "FarmerRetentionCohort_VillageCollection_churn_early_signal_Lot008"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_009",
            "price_loyalty_idx_hydrocoolingbay",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            137,
            5,
            1.15,
            89.2,
            "FarmerRetentionCohort_HydroCoolingBay_price_loyalty_idx_Lot009"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_010",
            "fpo_expansion_controlledatmos",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            190,
            1,
            1.3,
            84.7,
            "FarmerRetentionCohort_ControlledAtmos_fpo_expansion_Lot010"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_011",
            "season_kharif_rabi_citycrossdock",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            253,
            2,
            1.45,
            80.2,
            "FarmerRetentionCohort_CityCrossDock_season_kharif_rabi_Lot011"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_012",
            "nps_payout_speed_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            66,
            3,
            1.6,
            97.0,
            "FarmerRetentionCohort_KiranaMorningDrop_nps_payout_speed_Lot012"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_013",
            "churn_early_signal_directharvestbox",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            84,
            4,
            1.75,
            96.4,
            "FarmerRetentionCohort_DirectHarvestBox_churn_early_signal_Lot013"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_014",
            "price_loyalty_idx_exportphytolane",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            112,
            5,
            1.9,
            93.0,
            "FarmerRetentionCohort_ExportPhytoLane_price_loyalty_idx_Lot014"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_015",
            "fpo_expansion_foodbankrecovery",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            155,
            1,
            2.05,
            89.2,
            "FarmerRetentionCohort_FoodBankRecovery_fpo_expansion_Lot015"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_016",
            "season_kharif_rabi_fpoaggregation",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            208,
            2,
            1.0,
            84.7,
            "FarmerRetentionCohort_FpoAggregation_season_kharif_rabi_Lot016"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_017",
            "nps_payout_speed_packhouseline",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            271,
            3,
            1.15,
            80.2,
            "FarmerRetentionCohort_PackhouseLine_nps_payout_speed_Lot017"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_018",
            "churn_early_signal_reefertrunkline",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            84,
            4,
            1.3,
            97.0,
            "FarmerRetentionCohort_ReeferTrunkLine_churn_early_signal_Lot018"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_019",
            "price_loyalty_idx_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            45,
            5,
            1.45,
            96.4,
            "FarmerRetentionCohort_HyperlocalDarkStore_price_loyalty_idx_Lot019"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_020",
            "fpo_expansion_horecakitchensupply",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            73,
            1,
            1.6,
            93.0,
            "FarmerRetentionCohort_HorecaKitchenSupply_fpo_expansion_Lot020"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_021",
            "season_kharif_rabi_mandispotauction",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            116,
            2,
            1.75,
            89.2,
            "FarmerRetentionCohort_MandiSpotAuction_season_kharif_rabi_Lot021"
        ));
        return rows;
    }

    private static List<FarmerRetentionCohortControlSpec> loadSortingStageSpecs() {
        List<FarmerRetentionCohortControlSpec> rows = new ArrayList<>(22);
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_022",
            "nps_payout_speed_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "TableGrapes_FarmerRetentionCohort",
            229,
            3,
            1.9,
            81.4,
            "FarmerRetentionCohort_HyperlocalDarkStore_nps_payout_speed_Lot022"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_023",
            "churn_early_signal_horecakitchensupply",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "HighOilGroundnut_FarmerRetentionCohort",
            42,
            4,
            2.05,
            93.2,
            "FarmerRetentionCohort_HorecaKitchenSupply_churn_early_signal_Lot023"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_024",
            "price_loyalty_idx_mandispotauction",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "LeafyGreens_FarmerRetentionCohort",
            60,
            5,
            1.0,
            97.0,
            "FarmerRetentionCohort_MandiSpotAuction_price_loyalty_idx_Lot024"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_025",
            "fpo_expansion_pulpprocessingdiv",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "BasmatiPaddy_FarmerRetentionCohort",
            88,
            1,
            1.15,
            94.2,
            "FarmerRetentionCohort_PulpProcessingDiv_fpo_expansion_Lot025"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_026",
            "season_kharif_rabi_villagecollection",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "ExoticBerries_FarmerRetentionCohort",
            131,
            2,
            1.3,
            90.4,
            "FarmerRetentionCohort_VillageCollection_season_kharif_rabi_Lot026"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_027",
            "nps_payout_speed_hydrocoolingbay",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "TableGrapes_FarmerRetentionCohort",
            184,
            3,
            1.45,
            85.9,
            "FarmerRetentionCohort_HydroCoolingBay_nps_payout_speed_Lot027"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_028",
            "churn_early_signal_controlledatmos",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "HighOilGroundnut_FarmerRetentionCohort",
            247,
            4,
            1.6,
            81.4,
            "FarmerRetentionCohort_ControlledAtmos_churn_early_signal_Lot028"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_029",
            "price_loyalty_idx_citycrossdock",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "LeafyGreens_FarmerRetentionCohort",
            60,
            5,
            1.75,
            93.2,
            "FarmerRetentionCohort_CityCrossDock_price_loyalty_idx_Lot029"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_030",
            "fpo_expansion_kiranamorningdrop",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "BasmatiPaddy_FarmerRetentionCohort",
            78,
            1,
            1.9,
            97.0,
            "FarmerRetentionCohort_KiranaMorningDrop_fpo_expansion_Lot030"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_031",
            "season_kharif_rabi_directharvestbox",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "ExoticBerries_FarmerRetentionCohort",
            106,
            2,
            2.05,
            94.2,
            "FarmerRetentionCohort_DirectHarvestBox_season_kharif_rabi_Lot031"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_032",
            "nps_payout_speed_exportphytolane",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "TableGrapes_FarmerRetentionCohort",
            149,
            3,
            1.0,
            90.4,
            "FarmerRetentionCohort_ExportPhytoLane_nps_payout_speed_Lot032"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_033",
            "churn_early_signal_foodbankrecovery",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "HighOilGroundnut_FarmerRetentionCohort",
            202,
            4,
            1.15,
            85.9,
            "FarmerRetentionCohort_FoodBankRecovery_churn_early_signal_Lot033"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_034",
            "price_loyalty_idx_fpoaggregation",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "LeafyGreens_FarmerRetentionCohort",
            265,
            5,
            1.3,
            81.4,
            "FarmerRetentionCohort_FpoAggregation_price_loyalty_idx_Lot034"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_035",
            "fpo_expansion_packhouseline",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "BasmatiPaddy_FarmerRetentionCohort",
            78,
            1,
            1.45,
            93.2,
            "FarmerRetentionCohort_PackhouseLine_fpo_expansion_Lot035"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_036",
            "season_kharif_rabi_reefertrunkline",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "ExoticBerries_FarmerRetentionCohort",
            96,
            2,
            1.6,
            97.0,
            "FarmerRetentionCohort_ReeferTrunkLine_season_kharif_rabi_Lot036"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_037",
            "nps_payout_speed_hyperlocaldarkstore",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "TableGrapes_FarmerRetentionCohort",
            124,
            3,
            1.75,
            94.2,
            "FarmerRetentionCohort_HyperlocalDarkStore_nps_payout_speed_Lot037"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_038",
            "churn_early_signal_horecakitchensupply",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "HighOilGroundnut_FarmerRetentionCohort",
            110,
            4,
            1.9,
            90.4,
            "FarmerRetentionCohort_HorecaKitchenSupply_churn_early_signal_Lot038"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_039",
            "price_loyalty_idx_mandispotauction",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "LeafyGreens_FarmerRetentionCohort",
            163,
            5,
            2.05,
            85.9,
            "FarmerRetentionCohort_MandiSpotAuction_price_loyalty_idx_Lot039"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_040",
            "fpo_expansion_pulpprocessingdiv",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "BasmatiPaddy_FarmerRetentionCohort",
            226,
            1,
            1.0,
            81.4,
            "FarmerRetentionCohort_PulpProcessingDiv_fpo_expansion_Lot040"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_041",
            "season_kharif_rabi_villagecollection",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "ExoticBerries_FarmerRetentionCohort",
            39,
            2,
            1.15,
            93.2,
            "FarmerRetentionCohort_VillageCollection_season_kharif_rabi_Lot041"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_042",
            "nps_payout_speed_hydrocoolingbay",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "TableGrapes_FarmerRetentionCohort",
            57,
            3,
            1.3,
            97.0,
            "FarmerRetentionCohort_HydroCoolingBay_nps_payout_speed_Lot042"
        ));
        return rows;
    }

    private static List<FarmerRetentionCohortControlSpec> loadColdTransitStageSpecs() {
        List<FarmerRetentionCohortControlSpec> rows = new ArrayList<>(22);
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_043",
            "churn_early_signal_pulpprocessingdiv",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            125,
            4,
            1.45,
            91.6,
            "FarmerRetentionCohort_PulpProcessingDiv_churn_early_signal_Lot043"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_044",
            "price_loyalty_idx_villagecollection",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            178,
            5,
            1.6,
            87.1,
            "FarmerRetentionCohort_VillageCollection_price_loyalty_idx_Lot044"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_045",
            "fpo_expansion_hydrocoolingbay",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            241,
            1,
            1.75,
            82.6,
            "FarmerRetentionCohort_HydroCoolingBay_fpo_expansion_Lot045"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_046",
            "season_kharif_rabi_controlledatmos",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            54,
            2,
            1.9,
            94.4,
            "FarmerRetentionCohort_ControlledAtmos_season_kharif_rabi_Lot046"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_047",
            "nps_payout_speed_citycrossdock",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            72,
            3,
            2.05,
            91.6,
            "FarmerRetentionCohort_CityCrossDock_nps_payout_speed_Lot047"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_048",
            "churn_early_signal_kiranamorningdrop",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            100,
            4,
            1.0,
            95.4,
            "FarmerRetentionCohort_KiranaMorningDrop_churn_early_signal_Lot048"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_049",
            "price_loyalty_idx_directharvestbox",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            143,
            5,
            1.15,
            91.6,
            "FarmerRetentionCohort_DirectHarvestBox_price_loyalty_idx_Lot049"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_050",
            "fpo_expansion_exportphytolane",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            196,
            1,
            1.3,
            87.1,
            "FarmerRetentionCohort_ExportPhytoLane_fpo_expansion_Lot050"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_051",
            "season_kharif_rabi_foodbankrecovery",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            259,
            2,
            1.45,
            82.6,
            "FarmerRetentionCohort_FoodBankRecovery_season_kharif_rabi_Lot051"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_052",
            "nps_payout_speed_fpoaggregation",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            72,
            3,
            1.6,
            94.4,
            "FarmerRetentionCohort_FpoAggregation_nps_payout_speed_Lot052"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_053",
            "churn_early_signal_packhouseline",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            90,
            4,
            1.75,
            91.6,
            "FarmerRetentionCohort_PackhouseLine_churn_early_signal_Lot053"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_054",
            "price_loyalty_idx_reefertrunkline",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            118,
            5,
            1.9,
            95.4,
            "FarmerRetentionCohort_ReeferTrunkLine_price_loyalty_idx_Lot054"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_055",
            "fpo_expansion_hyperlocaldarkstore",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            161,
            1,
            2.05,
            91.6,
            "FarmerRetentionCohort_HyperlocalDarkStore_fpo_expansion_Lot055"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_056",
            "season_kharif_rabi_horecakitchensupply",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            214,
            2,
            1.0,
            87.1,
            "FarmerRetentionCohort_HorecaKitchenSupply_season_kharif_rabi_Lot056"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_057",
            "nps_payout_speed_mandispotauction",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            220,
            3,
            1.15,
            82.6,
            "FarmerRetentionCohort_MandiSpotAuction_nps_payout_speed_Lot057"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_058",
            "churn_early_signal_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            33,
            4,
            1.3,
            94.4,
            "FarmerRetentionCohort_PulpProcessingDiv_churn_early_signal_Lot058"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_059",
            "price_loyalty_idx_villagecollection",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            51,
            5,
            1.45,
            91.6,
            "FarmerRetentionCohort_VillageCollection_price_loyalty_idx_Lot059"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_060",
            "fpo_expansion_hydrocoolingbay",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            79,
            1,
            1.6,
            95.4,
            "FarmerRetentionCohort_HydroCoolingBay_fpo_expansion_Lot060"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_061",
            "season_kharif_rabi_controlledatmos",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            122,
            2,
            1.75,
            91.6,
            "FarmerRetentionCohort_ControlledAtmos_season_kharif_rabi_Lot061"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_062",
            "nps_payout_speed_citycrossdock",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            175,
            3,
            1.9,
            87.1,
            "FarmerRetentionCohort_CityCrossDock_nps_payout_speed_Lot062"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_063",
            "churn_early_signal_kiranamorningdrop",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            238,
            4,
            2.05,
            82.6,
            "FarmerRetentionCohort_KiranaMorningDrop_churn_early_signal_Lot063"
        ));
        return rows;
    }

    private static List<FarmerRetentionCohortControlSpec> loadDarkStoreStageSpecs() {
        List<FarmerRetentionCohortControlSpec> rows = new ArrayList<>(22);
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_064",
            "price_loyalty_idx_controlledatmos",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "BasmatiPaddy_FarmerRetentionCohort",
            66,
            5,
            1.0,
            92.8,
            "FarmerRetentionCohort_ControlledAtmos_price_loyalty_idx_Lot064"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_065",
            "fpo_expansion_citycrossdock",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "ExoticBerries_FarmerRetentionCohort",
            94,
            1,
            1.15,
            89.4,
            "FarmerRetentionCohort_CityCrossDock_fpo_expansion_Lot065"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_066",
            "season_kharif_rabi_kiranamorningdrop",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "TableGrapes_FarmerRetentionCohort",
            137,
            2,
            1.3,
            92.8,
            "FarmerRetentionCohort_KiranaMorningDrop_season_kharif_rabi_Lot066"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_067",
            "nps_payout_speed_directharvestbox",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "HighOilGroundnut_FarmerRetentionCohort",
            190,
            3,
            1.45,
            88.3,
            "FarmerRetentionCohort_DirectHarvestBox_nps_payout_speed_Lot067"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_068",
            "churn_early_signal_exportphytolane",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "LeafyGreens_FarmerRetentionCohort",
            253,
            4,
            1.6,
            83.8,
            "FarmerRetentionCohort_ExportPhytoLane_churn_early_signal_Lot068"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_069",
            "price_loyalty_idx_foodbankrecovery",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "BasmatiPaddy_FarmerRetentionCohort",
            66,
            5,
            1.75,
            95.6,
            "FarmerRetentionCohort_FoodBankRecovery_price_loyalty_idx_Lot069"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_070",
            "fpo_expansion_fpoaggregation",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "ExoticBerries_FarmerRetentionCohort",
            84,
            1,
            1.9,
            92.8,
            "FarmerRetentionCohort_FpoAggregation_fpo_expansion_Lot070"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_071",
            "season_kharif_rabi_packhouseline",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "TableGrapes_FarmerRetentionCohort",
            112,
            2,
            2.05,
            89.4,
            "FarmerRetentionCohort_PackhouseLine_season_kharif_rabi_Lot071"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_072",
            "nps_payout_speed_reefertrunkline",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "HighOilGroundnut_FarmerRetentionCohort",
            155,
            3,
            1.0,
            92.8,
            "FarmerRetentionCohort_ReeferTrunkLine_nps_payout_speed_Lot072"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_073",
            "churn_early_signal_hyperlocaldarkstore",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "LeafyGreens_FarmerRetentionCohort",
            208,
            4,
            1.15,
            88.3,
            "FarmerRetentionCohort_HyperlocalDarkStore_churn_early_signal_Lot073"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_074",
            "price_loyalty_idx_horecakitchensupply",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "BasmatiPaddy_FarmerRetentionCohort",
            271,
            5,
            1.3,
            83.8,
            "FarmerRetentionCohort_HorecaKitchenSupply_price_loyalty_idx_Lot074"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_075",
            "fpo_expansion_mandispotauction",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "ExoticBerries_FarmerRetentionCohort",
            84,
            1,
            1.45,
            95.6,
            "FarmerRetentionCohort_MandiSpotAuction_fpo_expansion_Lot075"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_076",
            "season_kharif_rabi_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "TableGrapes_FarmerRetentionCohort",
            45,
            2,
            1.6,
            92.8,
            "FarmerRetentionCohort_PulpProcessingDiv_season_kharif_rabi_Lot076"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_077",
            "nps_payout_speed_villagecollection",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "HighOilGroundnut_FarmerRetentionCohort",
            73,
            3,
            1.75,
            89.4,
            "FarmerRetentionCohort_VillageCollection_nps_payout_speed_Lot077"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_078",
            "churn_early_signal_hydrocoolingbay",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "LeafyGreens_FarmerRetentionCohort",
            116,
            4,
            1.9,
            92.8,
            "FarmerRetentionCohort_HydroCoolingBay_churn_early_signal_Lot078"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_079",
            "price_loyalty_idx_controlledatmos",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "BasmatiPaddy_FarmerRetentionCohort",
            169,
            5,
            2.05,
            88.3,
            "FarmerRetentionCohort_ControlledAtmos_price_loyalty_idx_Lot079"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_080",
            "fpo_expansion_citycrossdock",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "ExoticBerries_FarmerRetentionCohort",
            232,
            1,
            1.0,
            83.8,
            "FarmerRetentionCohort_CityCrossDock_fpo_expansion_Lot080"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_081",
            "season_kharif_rabi_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "TableGrapes_FarmerRetentionCohort",
            45,
            2,
            1.15,
            95.6,
            "FarmerRetentionCohort_KiranaMorningDrop_season_kharif_rabi_Lot081"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_082",
            "nps_payout_speed_directharvestbox",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "HighOilGroundnut_FarmerRetentionCohort",
            63,
            3,
            1.3,
            92.8,
            "FarmerRetentionCohort_DirectHarvestBox_nps_payout_speed_Lot082"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_083",
            "churn_early_signal_exportphytolane",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "LeafyGreens_FarmerRetentionCohort",
            91,
            4,
            1.45,
            89.4,
            "FarmerRetentionCohort_ExportPhytoLane_churn_early_signal_Lot083"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_084",
            "price_loyalty_idx_foodbankrecovery",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "BasmatiPaddy_FarmerRetentionCohort",
            134,
            5,
            1.6,
            92.8,
            "FarmerRetentionCohort_FoodBankRecovery_price_loyalty_idx_Lot084"
        ));
        return rows;
    }

    private static List<FarmerRetentionCohortControlSpec> loadSettlementStageSpecs() {
        List<FarmerRetentionCohortControlSpec> rows = new ArrayList<>(22);
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_085",
            "fpo_expansion_directharvestbox",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            247,
            1,
            1.75,
            85.0,
            "FarmerRetentionCohort_DirectHarvestBox_fpo_expansion_Lot085"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_086",
            "season_kharif_rabi_exportphytolane",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            60,
            2,
            1.9,
            96.8,
            "FarmerRetentionCohort_ExportPhytoLane_season_kharif_rabi_Lot086"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_087",
            "nps_payout_speed_foodbankrecovery",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            78,
            3,
            2.05,
            94.0,
            "FarmerRetentionCohort_FoodBankRecovery_nps_payout_speed_Lot087"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_088",
            "churn_early_signal_fpoaggregation",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            106,
            4,
            1.0,
            90.6,
            "FarmerRetentionCohort_FpoAggregation_churn_early_signal_Lot088"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_089",
            "price_loyalty_idx_packhouseline",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            149,
            5,
            1.15,
            86.8,
            "FarmerRetentionCohort_PackhouseLine_price_loyalty_idx_Lot089"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_090",
            "fpo_expansion_reefertrunkline",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            202,
            1,
            1.3,
            89.5,
            "FarmerRetentionCohort_ReeferTrunkLine_fpo_expansion_Lot090"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_091",
            "season_kharif_rabi_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            265,
            2,
            1.45,
            85.0,
            "FarmerRetentionCohort_HyperlocalDarkStore_season_kharif_rabi_Lot091"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_092",
            "nps_payout_speed_horecakitchensupply",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            78,
            3,
            1.6,
            96.8,
            "FarmerRetentionCohort_HorecaKitchenSupply_nps_payout_speed_Lot092"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_093",
            "churn_early_signal_mandispotauction",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            96,
            4,
            1.75,
            94.0,
            "FarmerRetentionCohort_MandiSpotAuction_churn_early_signal_Lot093"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_094",
            "price_loyalty_idx_pulpprocessingdiv",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            124,
            5,
            1.9,
            90.6,
            "FarmerRetentionCohort_PulpProcessingDiv_price_loyalty_idx_Lot094"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_095",
            "fpo_expansion_villagecollection",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            110,
            1,
            2.05,
            86.8,
            "FarmerRetentionCohort_VillageCollection_fpo_expansion_Lot095"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_096",
            "season_kharif_rabi_hydrocoolingbay",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            163,
            2,
            1.0,
            89.5,
            "FarmerRetentionCohort_HydroCoolingBay_season_kharif_rabi_Lot096"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_097",
            "nps_payout_speed_controlledatmos",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            226,
            3,
            1.15,
            85.0,
            "FarmerRetentionCohort_ControlledAtmos_nps_payout_speed_Lot097"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_098",
            "churn_early_signal_citycrossdock",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            39,
            4,
            1.3,
            96.8,
            "FarmerRetentionCohort_CityCrossDock_churn_early_signal_Lot098"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_099",
            "price_loyalty_idx_kiranamorningdrop",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            57,
            5,
            1.45,
            94.0,
            "FarmerRetentionCohort_KiranaMorningDrop_price_loyalty_idx_Lot099"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_100",
            "fpo_expansion_directharvestbox",
            "UPI_T1_SETTLE_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            85,
            1,
            1.6,
            90.6,
            "FarmerRetentionCohort_DirectHarvestBox_fpo_expansion_Lot100"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_season_kharif_rabi_101",
            "season_kharif_rabi_exportphytolane",
            "IOT_LORA_POLL_FARMERRETENTIONCOHORT",
            "SpiceCardamom_FarmerRetentionCohort",
            128,
            2,
            1.75,
            86.8,
            "FarmerRetentionCohort_ExportPhytoLane_season_kharif_rabi_Lot101"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_nps_payout_speed_102",
            "nps_payout_speed_foodbankrecovery",
            "VRP_MILK_RUN_FARMERRETENTIONCOHORT",
            "CitrusOrchards_FarmerRetentionCohort",
            181,
            3,
            1.9,
            89.5,
            "FarmerRetentionCohort_FoodBankRecovery_nps_payout_speed_Lot102"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_churn_early_signal_103",
            "churn_early_signal_fpoaggregation",
            "COA_MRL_ASSAY_FARMERRETENTIONCOHORT",
            "A2DairyColdChain_FarmerRetentionCohort",
            244,
            4,
            2.05,
            85.0,
            "FarmerRetentionCohort_FpoAggregation_churn_early_signal_Lot103"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_price_loyalty_idx_104",
            "price_loyalty_idx_packhouseline",
            "COLD_CHAIN_2_4C_FARMERRETENTIONCOHORT",
            "SolanaceousVeg_FarmerRetentionCohort",
            57,
            5,
            1.0,
            96.8,
            "FarmerRetentionCohort_PackhouseLine_price_loyalty_idx_Lot104"
        ));
        rows.add(new FarmerRetentionCohortControlSpec(
            "ac_farmer_retention_cohort_fpo_expansion_105",
            "fpo_expansion_reefertrunkline",
            "FEFO_LOT_LOCK_FARMERRETENTIONCOHORT",
            "DurumWheat_FarmerRetentionCohort",
            75,
            1,
            1.15,
            94.0,
            "FarmerRetentionCohort_ReeferTrunkLine_fpo_expansion_Lot105"
        ));
        return rows;
    }

    public double computeFarmerRetentionCohortSeasonKharifRabiYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FarmerRetentionCohort.season_kharif_rabi");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFarmerRetentionCohortNpsPayoutSpeedYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FarmerRetentionCohort.nps_payout_speed");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFarmerRetentionCohortChurnEarlySignalYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FarmerRetentionCohort.churn_early_signal");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFarmerRetentionCohortPriceLoyaltyIdxYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FarmerRetentionCohort.price_loyalty_idx");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFarmerRetentionCohortFpoExpansionYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FarmerRetentionCohort.fpo_expansion");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
