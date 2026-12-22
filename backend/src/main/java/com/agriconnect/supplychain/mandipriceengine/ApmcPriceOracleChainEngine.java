package com.agriconnect.supplychain.mandipriceengine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ApmcPriceOracleChainEngine {

    public record ApmcPriceOracleControlSpec(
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

    public record ApmcPriceOracleComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ApmcPriceOracleControlSpec> exceptionsFound
    ) {}

    private final Map<String, ApmcPriceOracleControlSpec> specLedger = new LinkedHashMap<>();

    public ApmcPriceOracleChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ApmcPriceOracleControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ApmcPriceOracleComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ApmcPriceOracleControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ApmcPriceOracleComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ApmcPriceOracleControlSpec> loadHarvestStageSpecs() {
        List<ApmcPriceOracleControlSpec> rows = new ArrayList<>(22);
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_001",
            "modal_price_median_fpoaggregation",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            48,
            2,
            1.15,
            96.4,
            "ApmcPriceOracle_FpoAggregation_modal_price_median_Lot001"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_002",
            "arrival_tonnage_wt_packhouseline",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            76,
            3,
            1.3,
            93.0,
            "ApmcPriceOracle_PackhouseLine_arrival_tonnage_wt_Lot002"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_003",
            "outlier_winsorize_reefertrunkline",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            119,
            4,
            1.45,
            89.2,
            "ApmcPriceOracle_ReeferTrunkLine_outlier_winsorize_Lot003"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_004",
            "stale_mandi_ttl_hyperlocaldarkstore",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            172,
            5,
            1.6,
            84.7,
            "ApmcPriceOracle_HyperlocalDarkStore_stale_mandi_ttl_Lot004"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_005",
            "inter_state_spread_horecakitchensupply",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            235,
            1,
            1.75,
            80.2,
            "ApmcPriceOracle_HorecaKitchenSupply_inter_state_spread_Lot005"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_006",
            "modal_price_median_mandispotauction",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            48,
            2,
            1.9,
            97.0,
            "ApmcPriceOracle_MandiSpotAuction_modal_price_median_Lot006"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_007",
            "arrival_tonnage_wt_pulpprocessingdiv",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            66,
            3,
            2.05,
            96.4,
            "ApmcPriceOracle_PulpProcessingDiv_arrival_tonnage_wt_Lot007"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_008",
            "outlier_winsorize_villagecollection",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            94,
            4,
            1.0,
            93.0,
            "ApmcPriceOracle_VillageCollection_outlier_winsorize_Lot008"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_009",
            "stale_mandi_ttl_hydrocoolingbay",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            137,
            5,
            1.15,
            89.2,
            "ApmcPriceOracle_HydroCoolingBay_stale_mandi_ttl_Lot009"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_010",
            "inter_state_spread_controlledatmos",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            190,
            1,
            1.3,
            84.7,
            "ApmcPriceOracle_ControlledAtmos_inter_state_spread_Lot010"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_011",
            "modal_price_median_citycrossdock",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            253,
            2,
            1.45,
            80.2,
            "ApmcPriceOracle_CityCrossDock_modal_price_median_Lot011"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_012",
            "arrival_tonnage_wt_kiranamorningdrop",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            66,
            3,
            1.6,
            97.0,
            "ApmcPriceOracle_KiranaMorningDrop_arrival_tonnage_wt_Lot012"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_013",
            "outlier_winsorize_directharvestbox",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            84,
            4,
            1.75,
            96.4,
            "ApmcPriceOracle_DirectHarvestBox_outlier_winsorize_Lot013"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_014",
            "stale_mandi_ttl_exportphytolane",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            112,
            5,
            1.9,
            93.0,
            "ApmcPriceOracle_ExportPhytoLane_stale_mandi_ttl_Lot014"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_015",
            "inter_state_spread_foodbankrecovery",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            155,
            1,
            2.05,
            89.2,
            "ApmcPriceOracle_FoodBankRecovery_inter_state_spread_Lot015"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_016",
            "modal_price_median_fpoaggregation",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            208,
            2,
            1.0,
            84.7,
            "ApmcPriceOracle_FpoAggregation_modal_price_median_Lot016"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_017",
            "arrival_tonnage_wt_packhouseline",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            271,
            3,
            1.15,
            80.2,
            "ApmcPriceOracle_PackhouseLine_arrival_tonnage_wt_Lot017"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_018",
            "outlier_winsorize_reefertrunkline",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            84,
            4,
            1.3,
            97.0,
            "ApmcPriceOracle_ReeferTrunkLine_outlier_winsorize_Lot018"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_019",
            "stale_mandi_ttl_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            45,
            5,
            1.45,
            96.4,
            "ApmcPriceOracle_HyperlocalDarkStore_stale_mandi_ttl_Lot019"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_020",
            "inter_state_spread_horecakitchensupply",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            73,
            1,
            1.6,
            93.0,
            "ApmcPriceOracle_HorecaKitchenSupply_inter_state_spread_Lot020"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_021",
            "modal_price_median_mandispotauction",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            116,
            2,
            1.75,
            89.2,
            "ApmcPriceOracle_MandiSpotAuction_modal_price_median_Lot021"
        ));
        return rows;
    }

    private static List<ApmcPriceOracleControlSpec> loadSortingStageSpecs() {
        List<ApmcPriceOracleControlSpec> rows = new ArrayList<>(22);
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_022",
            "arrival_tonnage_wt_hyperlocaldarkstore",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "TableGrapes_ApmcPriceOracle",
            229,
            3,
            1.9,
            81.4,
            "ApmcPriceOracle_HyperlocalDarkStore_arrival_tonnage_wt_Lot022"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_023",
            "outlier_winsorize_horecakitchensupply",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "HighOilGroundnut_ApmcPriceOracle",
            42,
            4,
            2.05,
            93.2,
            "ApmcPriceOracle_HorecaKitchenSupply_outlier_winsorize_Lot023"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_024",
            "stale_mandi_ttl_mandispotauction",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "LeafyGreens_ApmcPriceOracle",
            60,
            5,
            1.0,
            97.0,
            "ApmcPriceOracle_MandiSpotAuction_stale_mandi_ttl_Lot024"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_025",
            "inter_state_spread_pulpprocessingdiv",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "BasmatiPaddy_ApmcPriceOracle",
            88,
            1,
            1.15,
            94.2,
            "ApmcPriceOracle_PulpProcessingDiv_inter_state_spread_Lot025"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_026",
            "modal_price_median_villagecollection",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "ExoticBerries_ApmcPriceOracle",
            131,
            2,
            1.3,
            90.4,
            "ApmcPriceOracle_VillageCollection_modal_price_median_Lot026"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_027",
            "arrival_tonnage_wt_hydrocoolingbay",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "TableGrapes_ApmcPriceOracle",
            184,
            3,
            1.45,
            85.9,
            "ApmcPriceOracle_HydroCoolingBay_arrival_tonnage_wt_Lot027"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_028",
            "outlier_winsorize_controlledatmos",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "HighOilGroundnut_ApmcPriceOracle",
            247,
            4,
            1.6,
            81.4,
            "ApmcPriceOracle_ControlledAtmos_outlier_winsorize_Lot028"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_029",
            "stale_mandi_ttl_citycrossdock",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "LeafyGreens_ApmcPriceOracle",
            60,
            5,
            1.75,
            93.2,
            "ApmcPriceOracle_CityCrossDock_stale_mandi_ttl_Lot029"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_030",
            "inter_state_spread_kiranamorningdrop",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "BasmatiPaddy_ApmcPriceOracle",
            78,
            1,
            1.9,
            97.0,
            "ApmcPriceOracle_KiranaMorningDrop_inter_state_spread_Lot030"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_031",
            "modal_price_median_directharvestbox",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "ExoticBerries_ApmcPriceOracle",
            106,
            2,
            2.05,
            94.2,
            "ApmcPriceOracle_DirectHarvestBox_modal_price_median_Lot031"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_032",
            "arrival_tonnage_wt_exportphytolane",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "TableGrapes_ApmcPriceOracle",
            149,
            3,
            1.0,
            90.4,
            "ApmcPriceOracle_ExportPhytoLane_arrival_tonnage_wt_Lot032"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_033",
            "outlier_winsorize_foodbankrecovery",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "HighOilGroundnut_ApmcPriceOracle",
            202,
            4,
            1.15,
            85.9,
            "ApmcPriceOracle_FoodBankRecovery_outlier_winsorize_Lot033"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_034",
            "stale_mandi_ttl_fpoaggregation",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "LeafyGreens_ApmcPriceOracle",
            265,
            5,
            1.3,
            81.4,
            "ApmcPriceOracle_FpoAggregation_stale_mandi_ttl_Lot034"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_035",
            "inter_state_spread_packhouseline",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "BasmatiPaddy_ApmcPriceOracle",
            78,
            1,
            1.45,
            93.2,
            "ApmcPriceOracle_PackhouseLine_inter_state_spread_Lot035"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_036",
            "modal_price_median_reefertrunkline",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "ExoticBerries_ApmcPriceOracle",
            96,
            2,
            1.6,
            97.0,
            "ApmcPriceOracle_ReeferTrunkLine_modal_price_median_Lot036"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_037",
            "arrival_tonnage_wt_hyperlocaldarkstore",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "TableGrapes_ApmcPriceOracle",
            124,
            3,
            1.75,
            94.2,
            "ApmcPriceOracle_HyperlocalDarkStore_arrival_tonnage_wt_Lot037"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_038",
            "outlier_winsorize_horecakitchensupply",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "HighOilGroundnut_ApmcPriceOracle",
            110,
            4,
            1.9,
            90.4,
            "ApmcPriceOracle_HorecaKitchenSupply_outlier_winsorize_Lot038"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_039",
            "stale_mandi_ttl_mandispotauction",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "LeafyGreens_ApmcPriceOracle",
            163,
            5,
            2.05,
            85.9,
            "ApmcPriceOracle_MandiSpotAuction_stale_mandi_ttl_Lot039"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_040",
            "inter_state_spread_pulpprocessingdiv",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "BasmatiPaddy_ApmcPriceOracle",
            226,
            1,
            1.0,
            81.4,
            "ApmcPriceOracle_PulpProcessingDiv_inter_state_spread_Lot040"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_041",
            "modal_price_median_villagecollection",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "ExoticBerries_ApmcPriceOracle",
            39,
            2,
            1.15,
            93.2,
            "ApmcPriceOracle_VillageCollection_modal_price_median_Lot041"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_042",
            "arrival_tonnage_wt_hydrocoolingbay",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "TableGrapes_ApmcPriceOracle",
            57,
            3,
            1.3,
            97.0,
            "ApmcPriceOracle_HydroCoolingBay_arrival_tonnage_wt_Lot042"
        ));
        return rows;
    }

    private static List<ApmcPriceOracleControlSpec> loadColdTransitStageSpecs() {
        List<ApmcPriceOracleControlSpec> rows = new ArrayList<>(22);
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_043",
            "outlier_winsorize_pulpprocessingdiv",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            125,
            4,
            1.45,
            91.6,
            "ApmcPriceOracle_PulpProcessingDiv_outlier_winsorize_Lot043"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_044",
            "stale_mandi_ttl_villagecollection",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            178,
            5,
            1.6,
            87.1,
            "ApmcPriceOracle_VillageCollection_stale_mandi_ttl_Lot044"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_045",
            "inter_state_spread_hydrocoolingbay",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            241,
            1,
            1.75,
            82.6,
            "ApmcPriceOracle_HydroCoolingBay_inter_state_spread_Lot045"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_046",
            "modal_price_median_controlledatmos",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            54,
            2,
            1.9,
            94.4,
            "ApmcPriceOracle_ControlledAtmos_modal_price_median_Lot046"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_047",
            "arrival_tonnage_wt_citycrossdock",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            72,
            3,
            2.05,
            91.6,
            "ApmcPriceOracle_CityCrossDock_arrival_tonnage_wt_Lot047"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_048",
            "outlier_winsorize_kiranamorningdrop",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            100,
            4,
            1.0,
            95.4,
            "ApmcPriceOracle_KiranaMorningDrop_outlier_winsorize_Lot048"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_049",
            "stale_mandi_ttl_directharvestbox",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            143,
            5,
            1.15,
            91.6,
            "ApmcPriceOracle_DirectHarvestBox_stale_mandi_ttl_Lot049"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_050",
            "inter_state_spread_exportphytolane",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            196,
            1,
            1.3,
            87.1,
            "ApmcPriceOracle_ExportPhytoLane_inter_state_spread_Lot050"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_051",
            "modal_price_median_foodbankrecovery",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            259,
            2,
            1.45,
            82.6,
            "ApmcPriceOracle_FoodBankRecovery_modal_price_median_Lot051"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_052",
            "arrival_tonnage_wt_fpoaggregation",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            72,
            3,
            1.6,
            94.4,
            "ApmcPriceOracle_FpoAggregation_arrival_tonnage_wt_Lot052"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_053",
            "outlier_winsorize_packhouseline",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            90,
            4,
            1.75,
            91.6,
            "ApmcPriceOracle_PackhouseLine_outlier_winsorize_Lot053"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_054",
            "stale_mandi_ttl_reefertrunkline",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            118,
            5,
            1.9,
            95.4,
            "ApmcPriceOracle_ReeferTrunkLine_stale_mandi_ttl_Lot054"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_055",
            "inter_state_spread_hyperlocaldarkstore",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            161,
            1,
            2.05,
            91.6,
            "ApmcPriceOracle_HyperlocalDarkStore_inter_state_spread_Lot055"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_056",
            "modal_price_median_horecakitchensupply",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            214,
            2,
            1.0,
            87.1,
            "ApmcPriceOracle_HorecaKitchenSupply_modal_price_median_Lot056"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_057",
            "arrival_tonnage_wt_mandispotauction",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            220,
            3,
            1.15,
            82.6,
            "ApmcPriceOracle_MandiSpotAuction_arrival_tonnage_wt_Lot057"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_058",
            "outlier_winsorize_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            33,
            4,
            1.3,
            94.4,
            "ApmcPriceOracle_PulpProcessingDiv_outlier_winsorize_Lot058"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_059",
            "stale_mandi_ttl_villagecollection",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            51,
            5,
            1.45,
            91.6,
            "ApmcPriceOracle_VillageCollection_stale_mandi_ttl_Lot059"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_060",
            "inter_state_spread_hydrocoolingbay",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            79,
            1,
            1.6,
            95.4,
            "ApmcPriceOracle_HydroCoolingBay_inter_state_spread_Lot060"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_061",
            "modal_price_median_controlledatmos",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            122,
            2,
            1.75,
            91.6,
            "ApmcPriceOracle_ControlledAtmos_modal_price_median_Lot061"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_062",
            "arrival_tonnage_wt_citycrossdock",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            175,
            3,
            1.9,
            87.1,
            "ApmcPriceOracle_CityCrossDock_arrival_tonnage_wt_Lot062"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_063",
            "outlier_winsorize_kiranamorningdrop",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            238,
            4,
            2.05,
            82.6,
            "ApmcPriceOracle_KiranaMorningDrop_outlier_winsorize_Lot063"
        ));
        return rows;
    }

    private static List<ApmcPriceOracleControlSpec> loadDarkStoreStageSpecs() {
        List<ApmcPriceOracleControlSpec> rows = new ArrayList<>(22);
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_064",
            "stale_mandi_ttl_controlledatmos",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "BasmatiPaddy_ApmcPriceOracle",
            66,
            5,
            1.0,
            92.8,
            "ApmcPriceOracle_ControlledAtmos_stale_mandi_ttl_Lot064"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_065",
            "inter_state_spread_citycrossdock",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "ExoticBerries_ApmcPriceOracle",
            94,
            1,
            1.15,
            89.4,
            "ApmcPriceOracle_CityCrossDock_inter_state_spread_Lot065"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_066",
            "modal_price_median_kiranamorningdrop",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "TableGrapes_ApmcPriceOracle",
            137,
            2,
            1.3,
            92.8,
            "ApmcPriceOracle_KiranaMorningDrop_modal_price_median_Lot066"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_067",
            "arrival_tonnage_wt_directharvestbox",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "HighOilGroundnut_ApmcPriceOracle",
            190,
            3,
            1.45,
            88.3,
            "ApmcPriceOracle_DirectHarvestBox_arrival_tonnage_wt_Lot067"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_068",
            "outlier_winsorize_exportphytolane",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "LeafyGreens_ApmcPriceOracle",
            253,
            4,
            1.6,
            83.8,
            "ApmcPriceOracle_ExportPhytoLane_outlier_winsorize_Lot068"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_069",
            "stale_mandi_ttl_foodbankrecovery",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "BasmatiPaddy_ApmcPriceOracle",
            66,
            5,
            1.75,
            95.6,
            "ApmcPriceOracle_FoodBankRecovery_stale_mandi_ttl_Lot069"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_070",
            "inter_state_spread_fpoaggregation",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "ExoticBerries_ApmcPriceOracle",
            84,
            1,
            1.9,
            92.8,
            "ApmcPriceOracle_FpoAggregation_inter_state_spread_Lot070"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_071",
            "modal_price_median_packhouseline",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "TableGrapes_ApmcPriceOracle",
            112,
            2,
            2.05,
            89.4,
            "ApmcPriceOracle_PackhouseLine_modal_price_median_Lot071"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_072",
            "arrival_tonnage_wt_reefertrunkline",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "HighOilGroundnut_ApmcPriceOracle",
            155,
            3,
            1.0,
            92.8,
            "ApmcPriceOracle_ReeferTrunkLine_arrival_tonnage_wt_Lot072"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_073",
            "outlier_winsorize_hyperlocaldarkstore",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "LeafyGreens_ApmcPriceOracle",
            208,
            4,
            1.15,
            88.3,
            "ApmcPriceOracle_HyperlocalDarkStore_outlier_winsorize_Lot073"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_074",
            "stale_mandi_ttl_horecakitchensupply",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "BasmatiPaddy_ApmcPriceOracle",
            271,
            5,
            1.3,
            83.8,
            "ApmcPriceOracle_HorecaKitchenSupply_stale_mandi_ttl_Lot074"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_075",
            "inter_state_spread_mandispotauction",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "ExoticBerries_ApmcPriceOracle",
            84,
            1,
            1.45,
            95.6,
            "ApmcPriceOracle_MandiSpotAuction_inter_state_spread_Lot075"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_076",
            "modal_price_median_pulpprocessingdiv",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "TableGrapes_ApmcPriceOracle",
            45,
            2,
            1.6,
            92.8,
            "ApmcPriceOracle_PulpProcessingDiv_modal_price_median_Lot076"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_077",
            "arrival_tonnage_wt_villagecollection",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "HighOilGroundnut_ApmcPriceOracle",
            73,
            3,
            1.75,
            89.4,
            "ApmcPriceOracle_VillageCollection_arrival_tonnage_wt_Lot077"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_078",
            "outlier_winsorize_hydrocoolingbay",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "LeafyGreens_ApmcPriceOracle",
            116,
            4,
            1.9,
            92.8,
            "ApmcPriceOracle_HydroCoolingBay_outlier_winsorize_Lot078"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_079",
            "stale_mandi_ttl_controlledatmos",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "BasmatiPaddy_ApmcPriceOracle",
            169,
            5,
            2.05,
            88.3,
            "ApmcPriceOracle_ControlledAtmos_stale_mandi_ttl_Lot079"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_080",
            "inter_state_spread_citycrossdock",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "ExoticBerries_ApmcPriceOracle",
            232,
            1,
            1.0,
            83.8,
            "ApmcPriceOracle_CityCrossDock_inter_state_spread_Lot080"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_081",
            "modal_price_median_kiranamorningdrop",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "TableGrapes_ApmcPriceOracle",
            45,
            2,
            1.15,
            95.6,
            "ApmcPriceOracle_KiranaMorningDrop_modal_price_median_Lot081"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_082",
            "arrival_tonnage_wt_directharvestbox",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "HighOilGroundnut_ApmcPriceOracle",
            63,
            3,
            1.3,
            92.8,
            "ApmcPriceOracle_DirectHarvestBox_arrival_tonnage_wt_Lot082"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_083",
            "outlier_winsorize_exportphytolane",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "LeafyGreens_ApmcPriceOracle",
            91,
            4,
            1.45,
            89.4,
            "ApmcPriceOracle_ExportPhytoLane_outlier_winsorize_Lot083"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_084",
            "stale_mandi_ttl_foodbankrecovery",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "BasmatiPaddy_ApmcPriceOracle",
            134,
            5,
            1.6,
            92.8,
            "ApmcPriceOracle_FoodBankRecovery_stale_mandi_ttl_Lot084"
        ));
        return rows;
    }

    private static List<ApmcPriceOracleControlSpec> loadSettlementStageSpecs() {
        List<ApmcPriceOracleControlSpec> rows = new ArrayList<>(22);
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_085",
            "inter_state_spread_directharvestbox",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            247,
            1,
            1.75,
            85.0,
            "ApmcPriceOracle_DirectHarvestBox_inter_state_spread_Lot085"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_086",
            "modal_price_median_exportphytolane",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            60,
            2,
            1.9,
            96.8,
            "ApmcPriceOracle_ExportPhytoLane_modal_price_median_Lot086"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_087",
            "arrival_tonnage_wt_foodbankrecovery",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            78,
            3,
            2.05,
            94.0,
            "ApmcPriceOracle_FoodBankRecovery_arrival_tonnage_wt_Lot087"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_088",
            "outlier_winsorize_fpoaggregation",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            106,
            4,
            1.0,
            90.6,
            "ApmcPriceOracle_FpoAggregation_outlier_winsorize_Lot088"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_089",
            "stale_mandi_ttl_packhouseline",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            149,
            5,
            1.15,
            86.8,
            "ApmcPriceOracle_PackhouseLine_stale_mandi_ttl_Lot089"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_090",
            "inter_state_spread_reefertrunkline",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            202,
            1,
            1.3,
            89.5,
            "ApmcPriceOracle_ReeferTrunkLine_inter_state_spread_Lot090"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_091",
            "modal_price_median_hyperlocaldarkstore",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            265,
            2,
            1.45,
            85.0,
            "ApmcPriceOracle_HyperlocalDarkStore_modal_price_median_Lot091"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_092",
            "arrival_tonnage_wt_horecakitchensupply",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            78,
            3,
            1.6,
            96.8,
            "ApmcPriceOracle_HorecaKitchenSupply_arrival_tonnage_wt_Lot092"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_093",
            "outlier_winsorize_mandispotauction",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            96,
            4,
            1.75,
            94.0,
            "ApmcPriceOracle_MandiSpotAuction_outlier_winsorize_Lot093"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_094",
            "stale_mandi_ttl_pulpprocessingdiv",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            124,
            5,
            1.9,
            90.6,
            "ApmcPriceOracle_PulpProcessingDiv_stale_mandi_ttl_Lot094"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_095",
            "inter_state_spread_villagecollection",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            110,
            1,
            2.05,
            86.8,
            "ApmcPriceOracle_VillageCollection_inter_state_spread_Lot095"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_096",
            "modal_price_median_hydrocoolingbay",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            163,
            2,
            1.0,
            89.5,
            "ApmcPriceOracle_HydroCoolingBay_modal_price_median_Lot096"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_097",
            "arrival_tonnage_wt_controlledatmos",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            226,
            3,
            1.15,
            85.0,
            "ApmcPriceOracle_ControlledAtmos_arrival_tonnage_wt_Lot097"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_098",
            "outlier_winsorize_citycrossdock",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            39,
            4,
            1.3,
            96.8,
            "ApmcPriceOracle_CityCrossDock_outlier_winsorize_Lot098"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_099",
            "stale_mandi_ttl_kiranamorningdrop",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            57,
            5,
            1.45,
            94.0,
            "ApmcPriceOracle_KiranaMorningDrop_stale_mandi_ttl_Lot099"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_100",
            "inter_state_spread_directharvestbox",
            "UPI_T1_SETTLE_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            85,
            1,
            1.6,
            90.6,
            "ApmcPriceOracle_DirectHarvestBox_inter_state_spread_Lot100"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_modal_price_median_101",
            "modal_price_median_exportphytolane",
            "IOT_LORA_POLL_APMCPRICEORACLE",
            "SpiceCardamom_ApmcPriceOracle",
            128,
            2,
            1.75,
            86.8,
            "ApmcPriceOracle_ExportPhytoLane_modal_price_median_Lot101"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_arrival_tonnage_wt_102",
            "arrival_tonnage_wt_foodbankrecovery",
            "VRP_MILK_RUN_APMCPRICEORACLE",
            "CitrusOrchards_ApmcPriceOracle",
            181,
            3,
            1.9,
            89.5,
            "ApmcPriceOracle_FoodBankRecovery_arrival_tonnage_wt_Lot102"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_outlier_winsorize_103",
            "outlier_winsorize_fpoaggregation",
            "COA_MRL_ASSAY_APMCPRICEORACLE",
            "A2DairyColdChain_ApmcPriceOracle",
            244,
            4,
            2.05,
            85.0,
            "ApmcPriceOracle_FpoAggregation_outlier_winsorize_Lot103"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_stale_mandi_ttl_104",
            "stale_mandi_ttl_packhouseline",
            "COLD_CHAIN_2_4C_APMCPRICEORACLE",
            "SolanaceousVeg_ApmcPriceOracle",
            57,
            5,
            1.0,
            96.8,
            "ApmcPriceOracle_PackhouseLine_stale_mandi_ttl_Lot104"
        ));
        rows.add(new ApmcPriceOracleControlSpec(
            "ac_apmc_price_oracle_inter_state_spread_105",
            "inter_state_spread_reefertrunkline",
            "FEFO_LOT_LOCK_APMCPRICEORACLE",
            "DurumWheat_ApmcPriceOracle",
            75,
            1,
            1.15,
            94.0,
            "ApmcPriceOracle_ReeferTrunkLine_inter_state_spread_Lot105"
        ));
        return rows;
    }

    public double computeApmcPriceOracleModalPriceMedianYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ApmcPriceOracle.modal_price_median");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeApmcPriceOracleArrivalTonnageWtYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ApmcPriceOracle.arrival_tonnage_wt");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeApmcPriceOracleOutlierWinsorizeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ApmcPriceOracle.outlier_winsorize");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeApmcPriceOracleStaleMandiTtlYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ApmcPriceOracle.stale_mandi_ttl");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeApmcPriceOracleInterStateSpreadYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ApmcPriceOracle.inter_state_spread");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
