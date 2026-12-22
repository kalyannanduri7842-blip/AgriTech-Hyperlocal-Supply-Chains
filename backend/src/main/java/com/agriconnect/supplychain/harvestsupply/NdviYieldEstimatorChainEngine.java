package com.agriconnect.supplychain.harvestsupply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NdviYieldEstimatorChainEngine {

    public record NdviYieldEstimatorControlSpec(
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

    public record NdviYieldEstimatorComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<NdviYieldEstimatorControlSpec> exceptionsFound
    ) {}

    private final Map<String, NdviYieldEstimatorControlSpec> specLedger = new LinkedHashMap<>();

    public NdviYieldEstimatorChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<NdviYieldEstimatorControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public NdviYieldEstimatorComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<NdviYieldEstimatorControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new NdviYieldEstimatorComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<NdviYieldEstimatorControlSpec> loadHarvestStageSpecs() {
        List<NdviYieldEstimatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_001",
            "satellite_ndvi_auc_fpoaggregation",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            48,
            2,
            1.15,
            96.4,
            "NdviYieldEstimator_FpoAggregation_satellite_ndvi_auc_Lot001"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_002",
            "gdd_heat_accum_packhouseline",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            76,
            3,
            1.3,
            93.0,
            "NdviYieldEstimator_PackhouseLine_gdd_heat_accum_Lot002"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_003",
            "rainfall_anomaly_reefertrunkline",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            119,
            4,
            1.45,
            89.2,
            "NdviYieldEstimator_ReeferTrunkLine_rainfall_anomaly_Lot003"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_004",
            "tonnage_conf_band_hyperlocaldarkstore",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            172,
            5,
            1.6,
            84.7,
            "NdviYieldEstimator_HyperlocalDarkStore_tonnage_conf_band_Lot004"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_005",
            "shortfall_hedge_horecakitchensupply",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            235,
            1,
            1.75,
            80.2,
            "NdviYieldEstimator_HorecaKitchenSupply_shortfall_hedge_Lot005"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_006",
            "satellite_ndvi_auc_mandispotauction",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            48,
            2,
            1.9,
            97.0,
            "NdviYieldEstimator_MandiSpotAuction_satellite_ndvi_auc_Lot006"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_007",
            "gdd_heat_accum_pulpprocessingdiv",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            66,
            3,
            2.05,
            96.4,
            "NdviYieldEstimator_PulpProcessingDiv_gdd_heat_accum_Lot007"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_008",
            "rainfall_anomaly_villagecollection",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            94,
            4,
            1.0,
            93.0,
            "NdviYieldEstimator_VillageCollection_rainfall_anomaly_Lot008"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_009",
            "tonnage_conf_band_hydrocoolingbay",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            137,
            5,
            1.15,
            89.2,
            "NdviYieldEstimator_HydroCoolingBay_tonnage_conf_band_Lot009"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_010",
            "shortfall_hedge_controlledatmos",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            190,
            1,
            1.3,
            84.7,
            "NdviYieldEstimator_ControlledAtmos_shortfall_hedge_Lot010"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_011",
            "satellite_ndvi_auc_citycrossdock",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            253,
            2,
            1.45,
            80.2,
            "NdviYieldEstimator_CityCrossDock_satellite_ndvi_auc_Lot011"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_012",
            "gdd_heat_accum_kiranamorningdrop",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            66,
            3,
            1.6,
            97.0,
            "NdviYieldEstimator_KiranaMorningDrop_gdd_heat_accum_Lot012"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_013",
            "rainfall_anomaly_directharvestbox",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            84,
            4,
            1.75,
            96.4,
            "NdviYieldEstimator_DirectHarvestBox_rainfall_anomaly_Lot013"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_014",
            "tonnage_conf_band_exportphytolane",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            112,
            5,
            1.9,
            93.0,
            "NdviYieldEstimator_ExportPhytoLane_tonnage_conf_band_Lot014"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_015",
            "shortfall_hedge_foodbankrecovery",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            155,
            1,
            2.05,
            89.2,
            "NdviYieldEstimator_FoodBankRecovery_shortfall_hedge_Lot015"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_016",
            "satellite_ndvi_auc_fpoaggregation",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            208,
            2,
            1.0,
            84.7,
            "NdviYieldEstimator_FpoAggregation_satellite_ndvi_auc_Lot016"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_017",
            "gdd_heat_accum_packhouseline",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            271,
            3,
            1.15,
            80.2,
            "NdviYieldEstimator_PackhouseLine_gdd_heat_accum_Lot017"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_018",
            "rainfall_anomaly_reefertrunkline",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            84,
            4,
            1.3,
            97.0,
            "NdviYieldEstimator_ReeferTrunkLine_rainfall_anomaly_Lot018"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_019",
            "tonnage_conf_band_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            45,
            5,
            1.45,
            96.4,
            "NdviYieldEstimator_HyperlocalDarkStore_tonnage_conf_band_Lot019"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_020",
            "shortfall_hedge_horecakitchensupply",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            73,
            1,
            1.6,
            93.0,
            "NdviYieldEstimator_HorecaKitchenSupply_shortfall_hedge_Lot020"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_021",
            "satellite_ndvi_auc_mandispotauction",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            116,
            2,
            1.75,
            89.2,
            "NdviYieldEstimator_MandiSpotAuction_satellite_ndvi_auc_Lot021"
        ));
        return rows;
    }

    private static List<NdviYieldEstimatorControlSpec> loadSortingStageSpecs() {
        List<NdviYieldEstimatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_022",
            "gdd_heat_accum_hyperlocaldarkstore",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "TableGrapes_NdviYieldEstimator",
            229,
            3,
            1.9,
            81.4,
            "NdviYieldEstimator_HyperlocalDarkStore_gdd_heat_accum_Lot022"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_023",
            "rainfall_anomaly_horecakitchensupply",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "HighOilGroundnut_NdviYieldEstimator",
            42,
            4,
            2.05,
            93.2,
            "NdviYieldEstimator_HorecaKitchenSupply_rainfall_anomaly_Lot023"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_024",
            "tonnage_conf_band_mandispotauction",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "LeafyGreens_NdviYieldEstimator",
            60,
            5,
            1.0,
            97.0,
            "NdviYieldEstimator_MandiSpotAuction_tonnage_conf_band_Lot024"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_025",
            "shortfall_hedge_pulpprocessingdiv",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "BasmatiPaddy_NdviYieldEstimator",
            88,
            1,
            1.15,
            94.2,
            "NdviYieldEstimator_PulpProcessingDiv_shortfall_hedge_Lot025"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_026",
            "satellite_ndvi_auc_villagecollection",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "ExoticBerries_NdviYieldEstimator",
            131,
            2,
            1.3,
            90.4,
            "NdviYieldEstimator_VillageCollection_satellite_ndvi_auc_Lot026"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_027",
            "gdd_heat_accum_hydrocoolingbay",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "TableGrapes_NdviYieldEstimator",
            184,
            3,
            1.45,
            85.9,
            "NdviYieldEstimator_HydroCoolingBay_gdd_heat_accum_Lot027"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_028",
            "rainfall_anomaly_controlledatmos",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "HighOilGroundnut_NdviYieldEstimator",
            247,
            4,
            1.6,
            81.4,
            "NdviYieldEstimator_ControlledAtmos_rainfall_anomaly_Lot028"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_029",
            "tonnage_conf_band_citycrossdock",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "LeafyGreens_NdviYieldEstimator",
            60,
            5,
            1.75,
            93.2,
            "NdviYieldEstimator_CityCrossDock_tonnage_conf_band_Lot029"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_030",
            "shortfall_hedge_kiranamorningdrop",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "BasmatiPaddy_NdviYieldEstimator",
            78,
            1,
            1.9,
            97.0,
            "NdviYieldEstimator_KiranaMorningDrop_shortfall_hedge_Lot030"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_031",
            "satellite_ndvi_auc_directharvestbox",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "ExoticBerries_NdviYieldEstimator",
            106,
            2,
            2.05,
            94.2,
            "NdviYieldEstimator_DirectHarvestBox_satellite_ndvi_auc_Lot031"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_032",
            "gdd_heat_accum_exportphytolane",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "TableGrapes_NdviYieldEstimator",
            149,
            3,
            1.0,
            90.4,
            "NdviYieldEstimator_ExportPhytoLane_gdd_heat_accum_Lot032"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_033",
            "rainfall_anomaly_foodbankrecovery",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "HighOilGroundnut_NdviYieldEstimator",
            202,
            4,
            1.15,
            85.9,
            "NdviYieldEstimator_FoodBankRecovery_rainfall_anomaly_Lot033"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_034",
            "tonnage_conf_band_fpoaggregation",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "LeafyGreens_NdviYieldEstimator",
            265,
            5,
            1.3,
            81.4,
            "NdviYieldEstimator_FpoAggregation_tonnage_conf_band_Lot034"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_035",
            "shortfall_hedge_packhouseline",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "BasmatiPaddy_NdviYieldEstimator",
            78,
            1,
            1.45,
            93.2,
            "NdviYieldEstimator_PackhouseLine_shortfall_hedge_Lot035"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_036",
            "satellite_ndvi_auc_reefertrunkline",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "ExoticBerries_NdviYieldEstimator",
            96,
            2,
            1.6,
            97.0,
            "NdviYieldEstimator_ReeferTrunkLine_satellite_ndvi_auc_Lot036"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_037",
            "gdd_heat_accum_hyperlocaldarkstore",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "TableGrapes_NdviYieldEstimator",
            124,
            3,
            1.75,
            94.2,
            "NdviYieldEstimator_HyperlocalDarkStore_gdd_heat_accum_Lot037"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_038",
            "rainfall_anomaly_horecakitchensupply",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "HighOilGroundnut_NdviYieldEstimator",
            110,
            4,
            1.9,
            90.4,
            "NdviYieldEstimator_HorecaKitchenSupply_rainfall_anomaly_Lot038"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_039",
            "tonnage_conf_band_mandispotauction",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "LeafyGreens_NdviYieldEstimator",
            163,
            5,
            2.05,
            85.9,
            "NdviYieldEstimator_MandiSpotAuction_tonnage_conf_band_Lot039"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_040",
            "shortfall_hedge_pulpprocessingdiv",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "BasmatiPaddy_NdviYieldEstimator",
            226,
            1,
            1.0,
            81.4,
            "NdviYieldEstimator_PulpProcessingDiv_shortfall_hedge_Lot040"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_041",
            "satellite_ndvi_auc_villagecollection",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "ExoticBerries_NdviYieldEstimator",
            39,
            2,
            1.15,
            93.2,
            "NdviYieldEstimator_VillageCollection_satellite_ndvi_auc_Lot041"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_042",
            "gdd_heat_accum_hydrocoolingbay",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "TableGrapes_NdviYieldEstimator",
            57,
            3,
            1.3,
            97.0,
            "NdviYieldEstimator_HydroCoolingBay_gdd_heat_accum_Lot042"
        ));
        return rows;
    }

    private static List<NdviYieldEstimatorControlSpec> loadColdTransitStageSpecs() {
        List<NdviYieldEstimatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_043",
            "rainfall_anomaly_pulpprocessingdiv",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            125,
            4,
            1.45,
            91.6,
            "NdviYieldEstimator_PulpProcessingDiv_rainfall_anomaly_Lot043"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_044",
            "tonnage_conf_band_villagecollection",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            178,
            5,
            1.6,
            87.1,
            "NdviYieldEstimator_VillageCollection_tonnage_conf_band_Lot044"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_045",
            "shortfall_hedge_hydrocoolingbay",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            241,
            1,
            1.75,
            82.6,
            "NdviYieldEstimator_HydroCoolingBay_shortfall_hedge_Lot045"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_046",
            "satellite_ndvi_auc_controlledatmos",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            54,
            2,
            1.9,
            94.4,
            "NdviYieldEstimator_ControlledAtmos_satellite_ndvi_auc_Lot046"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_047",
            "gdd_heat_accum_citycrossdock",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            72,
            3,
            2.05,
            91.6,
            "NdviYieldEstimator_CityCrossDock_gdd_heat_accum_Lot047"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_048",
            "rainfall_anomaly_kiranamorningdrop",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            100,
            4,
            1.0,
            95.4,
            "NdviYieldEstimator_KiranaMorningDrop_rainfall_anomaly_Lot048"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_049",
            "tonnage_conf_band_directharvestbox",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            143,
            5,
            1.15,
            91.6,
            "NdviYieldEstimator_DirectHarvestBox_tonnage_conf_band_Lot049"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_050",
            "shortfall_hedge_exportphytolane",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            196,
            1,
            1.3,
            87.1,
            "NdviYieldEstimator_ExportPhytoLane_shortfall_hedge_Lot050"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_051",
            "satellite_ndvi_auc_foodbankrecovery",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            259,
            2,
            1.45,
            82.6,
            "NdviYieldEstimator_FoodBankRecovery_satellite_ndvi_auc_Lot051"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_052",
            "gdd_heat_accum_fpoaggregation",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            72,
            3,
            1.6,
            94.4,
            "NdviYieldEstimator_FpoAggregation_gdd_heat_accum_Lot052"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_053",
            "rainfall_anomaly_packhouseline",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            90,
            4,
            1.75,
            91.6,
            "NdviYieldEstimator_PackhouseLine_rainfall_anomaly_Lot053"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_054",
            "tonnage_conf_band_reefertrunkline",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            118,
            5,
            1.9,
            95.4,
            "NdviYieldEstimator_ReeferTrunkLine_tonnage_conf_band_Lot054"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_055",
            "shortfall_hedge_hyperlocaldarkstore",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            161,
            1,
            2.05,
            91.6,
            "NdviYieldEstimator_HyperlocalDarkStore_shortfall_hedge_Lot055"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_056",
            "satellite_ndvi_auc_horecakitchensupply",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            214,
            2,
            1.0,
            87.1,
            "NdviYieldEstimator_HorecaKitchenSupply_satellite_ndvi_auc_Lot056"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_057",
            "gdd_heat_accum_mandispotauction",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            220,
            3,
            1.15,
            82.6,
            "NdviYieldEstimator_MandiSpotAuction_gdd_heat_accum_Lot057"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_058",
            "rainfall_anomaly_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            33,
            4,
            1.3,
            94.4,
            "NdviYieldEstimator_PulpProcessingDiv_rainfall_anomaly_Lot058"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_059",
            "tonnage_conf_band_villagecollection",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            51,
            5,
            1.45,
            91.6,
            "NdviYieldEstimator_VillageCollection_tonnage_conf_band_Lot059"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_060",
            "shortfall_hedge_hydrocoolingbay",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            79,
            1,
            1.6,
            95.4,
            "NdviYieldEstimator_HydroCoolingBay_shortfall_hedge_Lot060"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_061",
            "satellite_ndvi_auc_controlledatmos",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            122,
            2,
            1.75,
            91.6,
            "NdviYieldEstimator_ControlledAtmos_satellite_ndvi_auc_Lot061"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_062",
            "gdd_heat_accum_citycrossdock",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            175,
            3,
            1.9,
            87.1,
            "NdviYieldEstimator_CityCrossDock_gdd_heat_accum_Lot062"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_063",
            "rainfall_anomaly_kiranamorningdrop",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            238,
            4,
            2.05,
            82.6,
            "NdviYieldEstimator_KiranaMorningDrop_rainfall_anomaly_Lot063"
        ));
        return rows;
    }

    private static List<NdviYieldEstimatorControlSpec> loadDarkStoreStageSpecs() {
        List<NdviYieldEstimatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_064",
            "tonnage_conf_band_controlledatmos",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "BasmatiPaddy_NdviYieldEstimator",
            66,
            5,
            1.0,
            92.8,
            "NdviYieldEstimator_ControlledAtmos_tonnage_conf_band_Lot064"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_065",
            "shortfall_hedge_citycrossdock",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "ExoticBerries_NdviYieldEstimator",
            94,
            1,
            1.15,
            89.4,
            "NdviYieldEstimator_CityCrossDock_shortfall_hedge_Lot065"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_066",
            "satellite_ndvi_auc_kiranamorningdrop",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "TableGrapes_NdviYieldEstimator",
            137,
            2,
            1.3,
            92.8,
            "NdviYieldEstimator_KiranaMorningDrop_satellite_ndvi_auc_Lot066"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_067",
            "gdd_heat_accum_directharvestbox",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "HighOilGroundnut_NdviYieldEstimator",
            190,
            3,
            1.45,
            88.3,
            "NdviYieldEstimator_DirectHarvestBox_gdd_heat_accum_Lot067"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_068",
            "rainfall_anomaly_exportphytolane",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "LeafyGreens_NdviYieldEstimator",
            253,
            4,
            1.6,
            83.8,
            "NdviYieldEstimator_ExportPhytoLane_rainfall_anomaly_Lot068"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_069",
            "tonnage_conf_band_foodbankrecovery",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "BasmatiPaddy_NdviYieldEstimator",
            66,
            5,
            1.75,
            95.6,
            "NdviYieldEstimator_FoodBankRecovery_tonnage_conf_band_Lot069"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_070",
            "shortfall_hedge_fpoaggregation",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "ExoticBerries_NdviYieldEstimator",
            84,
            1,
            1.9,
            92.8,
            "NdviYieldEstimator_FpoAggregation_shortfall_hedge_Lot070"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_071",
            "satellite_ndvi_auc_packhouseline",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "TableGrapes_NdviYieldEstimator",
            112,
            2,
            2.05,
            89.4,
            "NdviYieldEstimator_PackhouseLine_satellite_ndvi_auc_Lot071"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_072",
            "gdd_heat_accum_reefertrunkline",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "HighOilGroundnut_NdviYieldEstimator",
            155,
            3,
            1.0,
            92.8,
            "NdviYieldEstimator_ReeferTrunkLine_gdd_heat_accum_Lot072"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_073",
            "rainfall_anomaly_hyperlocaldarkstore",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "LeafyGreens_NdviYieldEstimator",
            208,
            4,
            1.15,
            88.3,
            "NdviYieldEstimator_HyperlocalDarkStore_rainfall_anomaly_Lot073"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_074",
            "tonnage_conf_band_horecakitchensupply",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "BasmatiPaddy_NdviYieldEstimator",
            271,
            5,
            1.3,
            83.8,
            "NdviYieldEstimator_HorecaKitchenSupply_tonnage_conf_band_Lot074"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_075",
            "shortfall_hedge_mandispotauction",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "ExoticBerries_NdviYieldEstimator",
            84,
            1,
            1.45,
            95.6,
            "NdviYieldEstimator_MandiSpotAuction_shortfall_hedge_Lot075"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_076",
            "satellite_ndvi_auc_pulpprocessingdiv",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "TableGrapes_NdviYieldEstimator",
            45,
            2,
            1.6,
            92.8,
            "NdviYieldEstimator_PulpProcessingDiv_satellite_ndvi_auc_Lot076"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_077",
            "gdd_heat_accum_villagecollection",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "HighOilGroundnut_NdviYieldEstimator",
            73,
            3,
            1.75,
            89.4,
            "NdviYieldEstimator_VillageCollection_gdd_heat_accum_Lot077"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_078",
            "rainfall_anomaly_hydrocoolingbay",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "LeafyGreens_NdviYieldEstimator",
            116,
            4,
            1.9,
            92.8,
            "NdviYieldEstimator_HydroCoolingBay_rainfall_anomaly_Lot078"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_079",
            "tonnage_conf_band_controlledatmos",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "BasmatiPaddy_NdviYieldEstimator",
            169,
            5,
            2.05,
            88.3,
            "NdviYieldEstimator_ControlledAtmos_tonnage_conf_band_Lot079"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_080",
            "shortfall_hedge_citycrossdock",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "ExoticBerries_NdviYieldEstimator",
            232,
            1,
            1.0,
            83.8,
            "NdviYieldEstimator_CityCrossDock_shortfall_hedge_Lot080"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_081",
            "satellite_ndvi_auc_kiranamorningdrop",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "TableGrapes_NdviYieldEstimator",
            45,
            2,
            1.15,
            95.6,
            "NdviYieldEstimator_KiranaMorningDrop_satellite_ndvi_auc_Lot081"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_082",
            "gdd_heat_accum_directharvestbox",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "HighOilGroundnut_NdviYieldEstimator",
            63,
            3,
            1.3,
            92.8,
            "NdviYieldEstimator_DirectHarvestBox_gdd_heat_accum_Lot082"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_083",
            "rainfall_anomaly_exportphytolane",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "LeafyGreens_NdviYieldEstimator",
            91,
            4,
            1.45,
            89.4,
            "NdviYieldEstimator_ExportPhytoLane_rainfall_anomaly_Lot083"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_084",
            "tonnage_conf_band_foodbankrecovery",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "BasmatiPaddy_NdviYieldEstimator",
            134,
            5,
            1.6,
            92.8,
            "NdviYieldEstimator_FoodBankRecovery_tonnage_conf_band_Lot084"
        ));
        return rows;
    }

    private static List<NdviYieldEstimatorControlSpec> loadSettlementStageSpecs() {
        List<NdviYieldEstimatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_085",
            "shortfall_hedge_directharvestbox",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            247,
            1,
            1.75,
            85.0,
            "NdviYieldEstimator_DirectHarvestBox_shortfall_hedge_Lot085"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_086",
            "satellite_ndvi_auc_exportphytolane",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            60,
            2,
            1.9,
            96.8,
            "NdviYieldEstimator_ExportPhytoLane_satellite_ndvi_auc_Lot086"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_087",
            "gdd_heat_accum_foodbankrecovery",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            78,
            3,
            2.05,
            94.0,
            "NdviYieldEstimator_FoodBankRecovery_gdd_heat_accum_Lot087"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_088",
            "rainfall_anomaly_fpoaggregation",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            106,
            4,
            1.0,
            90.6,
            "NdviYieldEstimator_FpoAggregation_rainfall_anomaly_Lot088"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_089",
            "tonnage_conf_band_packhouseline",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            149,
            5,
            1.15,
            86.8,
            "NdviYieldEstimator_PackhouseLine_tonnage_conf_band_Lot089"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_090",
            "shortfall_hedge_reefertrunkline",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            202,
            1,
            1.3,
            89.5,
            "NdviYieldEstimator_ReeferTrunkLine_shortfall_hedge_Lot090"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_091",
            "satellite_ndvi_auc_hyperlocaldarkstore",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            265,
            2,
            1.45,
            85.0,
            "NdviYieldEstimator_HyperlocalDarkStore_satellite_ndvi_auc_Lot091"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_092",
            "gdd_heat_accum_horecakitchensupply",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            78,
            3,
            1.6,
            96.8,
            "NdviYieldEstimator_HorecaKitchenSupply_gdd_heat_accum_Lot092"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_093",
            "rainfall_anomaly_mandispotauction",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            96,
            4,
            1.75,
            94.0,
            "NdviYieldEstimator_MandiSpotAuction_rainfall_anomaly_Lot093"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_094",
            "tonnage_conf_band_pulpprocessingdiv",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            124,
            5,
            1.9,
            90.6,
            "NdviYieldEstimator_PulpProcessingDiv_tonnage_conf_band_Lot094"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_095",
            "shortfall_hedge_villagecollection",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            110,
            1,
            2.05,
            86.8,
            "NdviYieldEstimator_VillageCollection_shortfall_hedge_Lot095"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_096",
            "satellite_ndvi_auc_hydrocoolingbay",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            163,
            2,
            1.0,
            89.5,
            "NdviYieldEstimator_HydroCoolingBay_satellite_ndvi_auc_Lot096"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_097",
            "gdd_heat_accum_controlledatmos",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            226,
            3,
            1.15,
            85.0,
            "NdviYieldEstimator_ControlledAtmos_gdd_heat_accum_Lot097"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_098",
            "rainfall_anomaly_citycrossdock",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            39,
            4,
            1.3,
            96.8,
            "NdviYieldEstimator_CityCrossDock_rainfall_anomaly_Lot098"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_099",
            "tonnage_conf_band_kiranamorningdrop",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            57,
            5,
            1.45,
            94.0,
            "NdviYieldEstimator_KiranaMorningDrop_tonnage_conf_band_Lot099"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_100",
            "shortfall_hedge_directharvestbox",
            "UPI_T1_SETTLE_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            85,
            1,
            1.6,
            90.6,
            "NdviYieldEstimator_DirectHarvestBox_shortfall_hedge_Lot100"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_satellite_ndvi_auc_101",
            "satellite_ndvi_auc_exportphytolane",
            "IOT_LORA_POLL_NDVIYIELDESTIMATOR",
            "SpiceCardamom_NdviYieldEstimator",
            128,
            2,
            1.75,
            86.8,
            "NdviYieldEstimator_ExportPhytoLane_satellite_ndvi_auc_Lot101"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_gdd_heat_accum_102",
            "gdd_heat_accum_foodbankrecovery",
            "VRP_MILK_RUN_NDVIYIELDESTIMATOR",
            "CitrusOrchards_NdviYieldEstimator",
            181,
            3,
            1.9,
            89.5,
            "NdviYieldEstimator_FoodBankRecovery_gdd_heat_accum_Lot102"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_rainfall_anomaly_103",
            "rainfall_anomaly_fpoaggregation",
            "COA_MRL_ASSAY_NDVIYIELDESTIMATOR",
            "A2DairyColdChain_NdviYieldEstimator",
            244,
            4,
            2.05,
            85.0,
            "NdviYieldEstimator_FpoAggregation_rainfall_anomaly_Lot103"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_tonnage_conf_band_104",
            "tonnage_conf_band_packhouseline",
            "COLD_CHAIN_2_4C_NDVIYIELDESTIMATOR",
            "SolanaceousVeg_NdviYieldEstimator",
            57,
            5,
            1.0,
            96.8,
            "NdviYieldEstimator_PackhouseLine_tonnage_conf_band_Lot104"
        ));
        rows.add(new NdviYieldEstimatorControlSpec(
            "ac_ndvi_yield_estimator_shortfall_hedge_105",
            "shortfall_hedge_reefertrunkline",
            "FEFO_LOT_LOCK_NDVIYIELDESTIMATOR",
            "DurumWheat_NdviYieldEstimator",
            75,
            1,
            1.15,
            94.0,
            "NdviYieldEstimator_ReeferTrunkLine_shortfall_hedge_Lot105"
        ));
        return rows;
    }

    public double computeNdviYieldEstimatorSatelliteNdviAucYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for NdviYieldEstimator.satellite_ndvi_auc");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeNdviYieldEstimatorGddHeatAccumYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for NdviYieldEstimator.gdd_heat_accum");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeNdviYieldEstimatorRainfallAnomalyYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for NdviYieldEstimator.rainfall_anomaly");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeNdviYieldEstimatorTonnageConfBandYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for NdviYieldEstimator.tonnage_conf_band");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeNdviYieldEstimatorShortfallHedgeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for NdviYieldEstimator.shortfall_hedge");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
