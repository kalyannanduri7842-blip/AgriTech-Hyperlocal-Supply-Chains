package com.agriconnect.supplychain.mandipriceengine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MspParityBenchChainEngine {

    public record MspParityBenchControlSpec(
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

    public record MspParityBenchComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<MspParityBenchControlSpec> exceptionsFound
    ) {}

    private final Map<String, MspParityBenchControlSpec> specLedger = new LinkedHashMap<>();

    public MspParityBenchChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<MspParityBenchControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public MspParityBenchComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<MspParityBenchControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new MspParityBenchComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<MspParityBenchControlSpec> loadHarvestStageSpecs() {
        List<MspParityBenchControlSpec> rows = new ArrayList<>(22);
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_001",
            "fair_avg_msp_floor_fpoaggregation",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            48,
            2,
            1.15,
            96.4,
            "MspParityBench_FpoAggregation_fair_avg_msp_floor_Lot001"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_002",
            "net_after_arhatiya_packhouseline",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            76,
            3,
            1.3,
            93.0,
            "MspParityBench_PackhouseLine_net_after_arhatiya_Lot002"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_003",
            "hamali_unloading_reefertrunkline",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            119,
            4,
            1.45,
            89.2,
            "MspParityBench_ReeferTrunkLine_hamali_unloading_Lot003"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_004",
            "freight_km_offset_hyperlocaldarkstore",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            172,
            5,
            1.6,
            84.7,
            "MspParityBench_HyperlocalDarkStore_freight_km_offset_Lot004"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_005",
            "grower_uplift_pct_horecakitchensupply",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            235,
            1,
            1.75,
            80.2,
            "MspParityBench_HorecaKitchenSupply_grower_uplift_pct_Lot005"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_006",
            "fair_avg_msp_floor_mandispotauction",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            48,
            2,
            1.9,
            97.0,
            "MspParityBench_MandiSpotAuction_fair_avg_msp_floor_Lot006"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_007",
            "net_after_arhatiya_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            66,
            3,
            2.05,
            96.4,
            "MspParityBench_PulpProcessingDiv_net_after_arhatiya_Lot007"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_008",
            "hamali_unloading_villagecollection",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            94,
            4,
            1.0,
            93.0,
            "MspParityBench_VillageCollection_hamali_unloading_Lot008"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_009",
            "freight_km_offset_hydrocoolingbay",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            137,
            5,
            1.15,
            89.2,
            "MspParityBench_HydroCoolingBay_freight_km_offset_Lot009"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_010",
            "grower_uplift_pct_controlledatmos",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            190,
            1,
            1.3,
            84.7,
            "MspParityBench_ControlledAtmos_grower_uplift_pct_Lot010"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_011",
            "fair_avg_msp_floor_citycrossdock",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            253,
            2,
            1.45,
            80.2,
            "MspParityBench_CityCrossDock_fair_avg_msp_floor_Lot011"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_012",
            "net_after_arhatiya_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            66,
            3,
            1.6,
            97.0,
            "MspParityBench_KiranaMorningDrop_net_after_arhatiya_Lot012"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_013",
            "hamali_unloading_directharvestbox",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            84,
            4,
            1.75,
            96.4,
            "MspParityBench_DirectHarvestBox_hamali_unloading_Lot013"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_014",
            "freight_km_offset_exportphytolane",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            112,
            5,
            1.9,
            93.0,
            "MspParityBench_ExportPhytoLane_freight_km_offset_Lot014"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_015",
            "grower_uplift_pct_foodbankrecovery",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            155,
            1,
            2.05,
            89.2,
            "MspParityBench_FoodBankRecovery_grower_uplift_pct_Lot015"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_016",
            "fair_avg_msp_floor_fpoaggregation",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            208,
            2,
            1.0,
            84.7,
            "MspParityBench_FpoAggregation_fair_avg_msp_floor_Lot016"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_017",
            "net_after_arhatiya_packhouseline",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            271,
            3,
            1.15,
            80.2,
            "MspParityBench_PackhouseLine_net_after_arhatiya_Lot017"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_018",
            "hamali_unloading_reefertrunkline",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            84,
            4,
            1.3,
            97.0,
            "MspParityBench_ReeferTrunkLine_hamali_unloading_Lot018"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_019",
            "freight_km_offset_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            45,
            5,
            1.45,
            96.4,
            "MspParityBench_HyperlocalDarkStore_freight_km_offset_Lot019"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_020",
            "grower_uplift_pct_horecakitchensupply",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            73,
            1,
            1.6,
            93.0,
            "MspParityBench_HorecaKitchenSupply_grower_uplift_pct_Lot020"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_021",
            "fair_avg_msp_floor_mandispotauction",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            116,
            2,
            1.75,
            89.2,
            "MspParityBench_MandiSpotAuction_fair_avg_msp_floor_Lot021"
        ));
        return rows;
    }

    private static List<MspParityBenchControlSpec> loadSortingStageSpecs() {
        List<MspParityBenchControlSpec> rows = new ArrayList<>(22);
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_022",
            "net_after_arhatiya_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "TableGrapes_MspParityBench",
            229,
            3,
            1.9,
            81.4,
            "MspParityBench_HyperlocalDarkStore_net_after_arhatiya_Lot022"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_023",
            "hamali_unloading_horecakitchensupply",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "HighOilGroundnut_MspParityBench",
            42,
            4,
            2.05,
            93.2,
            "MspParityBench_HorecaKitchenSupply_hamali_unloading_Lot023"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_024",
            "freight_km_offset_mandispotauction",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "LeafyGreens_MspParityBench",
            60,
            5,
            1.0,
            97.0,
            "MspParityBench_MandiSpotAuction_freight_km_offset_Lot024"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_025",
            "grower_uplift_pct_pulpprocessingdiv",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "BasmatiPaddy_MspParityBench",
            88,
            1,
            1.15,
            94.2,
            "MspParityBench_PulpProcessingDiv_grower_uplift_pct_Lot025"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_026",
            "fair_avg_msp_floor_villagecollection",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "ExoticBerries_MspParityBench",
            131,
            2,
            1.3,
            90.4,
            "MspParityBench_VillageCollection_fair_avg_msp_floor_Lot026"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_027",
            "net_after_arhatiya_hydrocoolingbay",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "TableGrapes_MspParityBench",
            184,
            3,
            1.45,
            85.9,
            "MspParityBench_HydroCoolingBay_net_after_arhatiya_Lot027"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_028",
            "hamali_unloading_controlledatmos",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "HighOilGroundnut_MspParityBench",
            247,
            4,
            1.6,
            81.4,
            "MspParityBench_ControlledAtmos_hamali_unloading_Lot028"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_029",
            "freight_km_offset_citycrossdock",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "LeafyGreens_MspParityBench",
            60,
            5,
            1.75,
            93.2,
            "MspParityBench_CityCrossDock_freight_km_offset_Lot029"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_030",
            "grower_uplift_pct_kiranamorningdrop",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "BasmatiPaddy_MspParityBench",
            78,
            1,
            1.9,
            97.0,
            "MspParityBench_KiranaMorningDrop_grower_uplift_pct_Lot030"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_031",
            "fair_avg_msp_floor_directharvestbox",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "ExoticBerries_MspParityBench",
            106,
            2,
            2.05,
            94.2,
            "MspParityBench_DirectHarvestBox_fair_avg_msp_floor_Lot031"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_032",
            "net_after_arhatiya_exportphytolane",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "TableGrapes_MspParityBench",
            149,
            3,
            1.0,
            90.4,
            "MspParityBench_ExportPhytoLane_net_after_arhatiya_Lot032"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_033",
            "hamali_unloading_foodbankrecovery",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "HighOilGroundnut_MspParityBench",
            202,
            4,
            1.15,
            85.9,
            "MspParityBench_FoodBankRecovery_hamali_unloading_Lot033"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_034",
            "freight_km_offset_fpoaggregation",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "LeafyGreens_MspParityBench",
            265,
            5,
            1.3,
            81.4,
            "MspParityBench_FpoAggregation_freight_km_offset_Lot034"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_035",
            "grower_uplift_pct_packhouseline",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "BasmatiPaddy_MspParityBench",
            78,
            1,
            1.45,
            93.2,
            "MspParityBench_PackhouseLine_grower_uplift_pct_Lot035"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_036",
            "fair_avg_msp_floor_reefertrunkline",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "ExoticBerries_MspParityBench",
            96,
            2,
            1.6,
            97.0,
            "MspParityBench_ReeferTrunkLine_fair_avg_msp_floor_Lot036"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_037",
            "net_after_arhatiya_hyperlocaldarkstore",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "TableGrapes_MspParityBench",
            124,
            3,
            1.75,
            94.2,
            "MspParityBench_HyperlocalDarkStore_net_after_arhatiya_Lot037"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_038",
            "hamali_unloading_horecakitchensupply",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "HighOilGroundnut_MspParityBench",
            110,
            4,
            1.9,
            90.4,
            "MspParityBench_HorecaKitchenSupply_hamali_unloading_Lot038"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_039",
            "freight_km_offset_mandispotauction",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "LeafyGreens_MspParityBench",
            163,
            5,
            2.05,
            85.9,
            "MspParityBench_MandiSpotAuction_freight_km_offset_Lot039"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_040",
            "grower_uplift_pct_pulpprocessingdiv",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "BasmatiPaddy_MspParityBench",
            226,
            1,
            1.0,
            81.4,
            "MspParityBench_PulpProcessingDiv_grower_uplift_pct_Lot040"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_041",
            "fair_avg_msp_floor_villagecollection",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "ExoticBerries_MspParityBench",
            39,
            2,
            1.15,
            93.2,
            "MspParityBench_VillageCollection_fair_avg_msp_floor_Lot041"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_042",
            "net_after_arhatiya_hydrocoolingbay",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "TableGrapes_MspParityBench",
            57,
            3,
            1.3,
            97.0,
            "MspParityBench_HydroCoolingBay_net_after_arhatiya_Lot042"
        ));
        return rows;
    }

    private static List<MspParityBenchControlSpec> loadColdTransitStageSpecs() {
        List<MspParityBenchControlSpec> rows = new ArrayList<>(22);
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_043",
            "hamali_unloading_pulpprocessingdiv",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            125,
            4,
            1.45,
            91.6,
            "MspParityBench_PulpProcessingDiv_hamali_unloading_Lot043"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_044",
            "freight_km_offset_villagecollection",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            178,
            5,
            1.6,
            87.1,
            "MspParityBench_VillageCollection_freight_km_offset_Lot044"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_045",
            "grower_uplift_pct_hydrocoolingbay",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            241,
            1,
            1.75,
            82.6,
            "MspParityBench_HydroCoolingBay_grower_uplift_pct_Lot045"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_046",
            "fair_avg_msp_floor_controlledatmos",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            54,
            2,
            1.9,
            94.4,
            "MspParityBench_ControlledAtmos_fair_avg_msp_floor_Lot046"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_047",
            "net_after_arhatiya_citycrossdock",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            72,
            3,
            2.05,
            91.6,
            "MspParityBench_CityCrossDock_net_after_arhatiya_Lot047"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_048",
            "hamali_unloading_kiranamorningdrop",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            100,
            4,
            1.0,
            95.4,
            "MspParityBench_KiranaMorningDrop_hamali_unloading_Lot048"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_049",
            "freight_km_offset_directharvestbox",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            143,
            5,
            1.15,
            91.6,
            "MspParityBench_DirectHarvestBox_freight_km_offset_Lot049"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_050",
            "grower_uplift_pct_exportphytolane",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            196,
            1,
            1.3,
            87.1,
            "MspParityBench_ExportPhytoLane_grower_uplift_pct_Lot050"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_051",
            "fair_avg_msp_floor_foodbankrecovery",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            259,
            2,
            1.45,
            82.6,
            "MspParityBench_FoodBankRecovery_fair_avg_msp_floor_Lot051"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_052",
            "net_after_arhatiya_fpoaggregation",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            72,
            3,
            1.6,
            94.4,
            "MspParityBench_FpoAggregation_net_after_arhatiya_Lot052"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_053",
            "hamali_unloading_packhouseline",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            90,
            4,
            1.75,
            91.6,
            "MspParityBench_PackhouseLine_hamali_unloading_Lot053"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_054",
            "freight_km_offset_reefertrunkline",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            118,
            5,
            1.9,
            95.4,
            "MspParityBench_ReeferTrunkLine_freight_km_offset_Lot054"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_055",
            "grower_uplift_pct_hyperlocaldarkstore",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            161,
            1,
            2.05,
            91.6,
            "MspParityBench_HyperlocalDarkStore_grower_uplift_pct_Lot055"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_056",
            "fair_avg_msp_floor_horecakitchensupply",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            214,
            2,
            1.0,
            87.1,
            "MspParityBench_HorecaKitchenSupply_fair_avg_msp_floor_Lot056"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_057",
            "net_after_arhatiya_mandispotauction",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            220,
            3,
            1.15,
            82.6,
            "MspParityBench_MandiSpotAuction_net_after_arhatiya_Lot057"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_058",
            "hamali_unloading_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            33,
            4,
            1.3,
            94.4,
            "MspParityBench_PulpProcessingDiv_hamali_unloading_Lot058"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_059",
            "freight_km_offset_villagecollection",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            51,
            5,
            1.45,
            91.6,
            "MspParityBench_VillageCollection_freight_km_offset_Lot059"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_060",
            "grower_uplift_pct_hydrocoolingbay",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            79,
            1,
            1.6,
            95.4,
            "MspParityBench_HydroCoolingBay_grower_uplift_pct_Lot060"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_061",
            "fair_avg_msp_floor_controlledatmos",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            122,
            2,
            1.75,
            91.6,
            "MspParityBench_ControlledAtmos_fair_avg_msp_floor_Lot061"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_062",
            "net_after_arhatiya_citycrossdock",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            175,
            3,
            1.9,
            87.1,
            "MspParityBench_CityCrossDock_net_after_arhatiya_Lot062"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_063",
            "hamali_unloading_kiranamorningdrop",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            238,
            4,
            2.05,
            82.6,
            "MspParityBench_KiranaMorningDrop_hamali_unloading_Lot063"
        ));
        return rows;
    }

    private static List<MspParityBenchControlSpec> loadDarkStoreStageSpecs() {
        List<MspParityBenchControlSpec> rows = new ArrayList<>(22);
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_064",
            "freight_km_offset_controlledatmos",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "BasmatiPaddy_MspParityBench",
            66,
            5,
            1.0,
            92.8,
            "MspParityBench_ControlledAtmos_freight_km_offset_Lot064"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_065",
            "grower_uplift_pct_citycrossdock",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "ExoticBerries_MspParityBench",
            94,
            1,
            1.15,
            89.4,
            "MspParityBench_CityCrossDock_grower_uplift_pct_Lot065"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_066",
            "fair_avg_msp_floor_kiranamorningdrop",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "TableGrapes_MspParityBench",
            137,
            2,
            1.3,
            92.8,
            "MspParityBench_KiranaMorningDrop_fair_avg_msp_floor_Lot066"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_067",
            "net_after_arhatiya_directharvestbox",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "HighOilGroundnut_MspParityBench",
            190,
            3,
            1.45,
            88.3,
            "MspParityBench_DirectHarvestBox_net_after_arhatiya_Lot067"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_068",
            "hamali_unloading_exportphytolane",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "LeafyGreens_MspParityBench",
            253,
            4,
            1.6,
            83.8,
            "MspParityBench_ExportPhytoLane_hamali_unloading_Lot068"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_069",
            "freight_km_offset_foodbankrecovery",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "BasmatiPaddy_MspParityBench",
            66,
            5,
            1.75,
            95.6,
            "MspParityBench_FoodBankRecovery_freight_km_offset_Lot069"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_070",
            "grower_uplift_pct_fpoaggregation",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "ExoticBerries_MspParityBench",
            84,
            1,
            1.9,
            92.8,
            "MspParityBench_FpoAggregation_grower_uplift_pct_Lot070"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_071",
            "fair_avg_msp_floor_packhouseline",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "TableGrapes_MspParityBench",
            112,
            2,
            2.05,
            89.4,
            "MspParityBench_PackhouseLine_fair_avg_msp_floor_Lot071"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_072",
            "net_after_arhatiya_reefertrunkline",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "HighOilGroundnut_MspParityBench",
            155,
            3,
            1.0,
            92.8,
            "MspParityBench_ReeferTrunkLine_net_after_arhatiya_Lot072"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_073",
            "hamali_unloading_hyperlocaldarkstore",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "LeafyGreens_MspParityBench",
            208,
            4,
            1.15,
            88.3,
            "MspParityBench_HyperlocalDarkStore_hamali_unloading_Lot073"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_074",
            "freight_km_offset_horecakitchensupply",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "BasmatiPaddy_MspParityBench",
            271,
            5,
            1.3,
            83.8,
            "MspParityBench_HorecaKitchenSupply_freight_km_offset_Lot074"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_075",
            "grower_uplift_pct_mandispotauction",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "ExoticBerries_MspParityBench",
            84,
            1,
            1.45,
            95.6,
            "MspParityBench_MandiSpotAuction_grower_uplift_pct_Lot075"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_076",
            "fair_avg_msp_floor_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "TableGrapes_MspParityBench",
            45,
            2,
            1.6,
            92.8,
            "MspParityBench_PulpProcessingDiv_fair_avg_msp_floor_Lot076"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_077",
            "net_after_arhatiya_villagecollection",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "HighOilGroundnut_MspParityBench",
            73,
            3,
            1.75,
            89.4,
            "MspParityBench_VillageCollection_net_after_arhatiya_Lot077"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_078",
            "hamali_unloading_hydrocoolingbay",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "LeafyGreens_MspParityBench",
            116,
            4,
            1.9,
            92.8,
            "MspParityBench_HydroCoolingBay_hamali_unloading_Lot078"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_079",
            "freight_km_offset_controlledatmos",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "BasmatiPaddy_MspParityBench",
            169,
            5,
            2.05,
            88.3,
            "MspParityBench_ControlledAtmos_freight_km_offset_Lot079"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_080",
            "grower_uplift_pct_citycrossdock",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "ExoticBerries_MspParityBench",
            232,
            1,
            1.0,
            83.8,
            "MspParityBench_CityCrossDock_grower_uplift_pct_Lot080"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_081",
            "fair_avg_msp_floor_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "TableGrapes_MspParityBench",
            45,
            2,
            1.15,
            95.6,
            "MspParityBench_KiranaMorningDrop_fair_avg_msp_floor_Lot081"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_082",
            "net_after_arhatiya_directharvestbox",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "HighOilGroundnut_MspParityBench",
            63,
            3,
            1.3,
            92.8,
            "MspParityBench_DirectHarvestBox_net_after_arhatiya_Lot082"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_083",
            "hamali_unloading_exportphytolane",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "LeafyGreens_MspParityBench",
            91,
            4,
            1.45,
            89.4,
            "MspParityBench_ExportPhytoLane_hamali_unloading_Lot083"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_084",
            "freight_km_offset_foodbankrecovery",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "BasmatiPaddy_MspParityBench",
            134,
            5,
            1.6,
            92.8,
            "MspParityBench_FoodBankRecovery_freight_km_offset_Lot084"
        ));
        return rows;
    }

    private static List<MspParityBenchControlSpec> loadSettlementStageSpecs() {
        List<MspParityBenchControlSpec> rows = new ArrayList<>(22);
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_085",
            "grower_uplift_pct_directharvestbox",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            247,
            1,
            1.75,
            85.0,
            "MspParityBench_DirectHarvestBox_grower_uplift_pct_Lot085"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_086",
            "fair_avg_msp_floor_exportphytolane",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            60,
            2,
            1.9,
            96.8,
            "MspParityBench_ExportPhytoLane_fair_avg_msp_floor_Lot086"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_087",
            "net_after_arhatiya_foodbankrecovery",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            78,
            3,
            2.05,
            94.0,
            "MspParityBench_FoodBankRecovery_net_after_arhatiya_Lot087"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_088",
            "hamali_unloading_fpoaggregation",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            106,
            4,
            1.0,
            90.6,
            "MspParityBench_FpoAggregation_hamali_unloading_Lot088"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_089",
            "freight_km_offset_packhouseline",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            149,
            5,
            1.15,
            86.8,
            "MspParityBench_PackhouseLine_freight_km_offset_Lot089"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_090",
            "grower_uplift_pct_reefertrunkline",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            202,
            1,
            1.3,
            89.5,
            "MspParityBench_ReeferTrunkLine_grower_uplift_pct_Lot090"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_091",
            "fair_avg_msp_floor_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            265,
            2,
            1.45,
            85.0,
            "MspParityBench_HyperlocalDarkStore_fair_avg_msp_floor_Lot091"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_092",
            "net_after_arhatiya_horecakitchensupply",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            78,
            3,
            1.6,
            96.8,
            "MspParityBench_HorecaKitchenSupply_net_after_arhatiya_Lot092"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_093",
            "hamali_unloading_mandispotauction",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            96,
            4,
            1.75,
            94.0,
            "MspParityBench_MandiSpotAuction_hamali_unloading_Lot093"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_094",
            "freight_km_offset_pulpprocessingdiv",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            124,
            5,
            1.9,
            90.6,
            "MspParityBench_PulpProcessingDiv_freight_km_offset_Lot094"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_095",
            "grower_uplift_pct_villagecollection",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            110,
            1,
            2.05,
            86.8,
            "MspParityBench_VillageCollection_grower_uplift_pct_Lot095"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_096",
            "fair_avg_msp_floor_hydrocoolingbay",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            163,
            2,
            1.0,
            89.5,
            "MspParityBench_HydroCoolingBay_fair_avg_msp_floor_Lot096"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_097",
            "net_after_arhatiya_controlledatmos",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            226,
            3,
            1.15,
            85.0,
            "MspParityBench_ControlledAtmos_net_after_arhatiya_Lot097"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_098",
            "hamali_unloading_citycrossdock",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            39,
            4,
            1.3,
            96.8,
            "MspParityBench_CityCrossDock_hamali_unloading_Lot098"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_099",
            "freight_km_offset_kiranamorningdrop",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            57,
            5,
            1.45,
            94.0,
            "MspParityBench_KiranaMorningDrop_freight_km_offset_Lot099"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_100",
            "grower_uplift_pct_directharvestbox",
            "UPI_T1_SETTLE_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            85,
            1,
            1.6,
            90.6,
            "MspParityBench_DirectHarvestBox_grower_uplift_pct_Lot100"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_fair_avg_msp_floor_101",
            "fair_avg_msp_floor_exportphytolane",
            "IOT_LORA_POLL_MSPPARITYBENCH",
            "SpiceCardamom_MspParityBench",
            128,
            2,
            1.75,
            86.8,
            "MspParityBench_ExportPhytoLane_fair_avg_msp_floor_Lot101"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_net_after_arhatiya_102",
            "net_after_arhatiya_foodbankrecovery",
            "VRP_MILK_RUN_MSPPARITYBENCH",
            "CitrusOrchards_MspParityBench",
            181,
            3,
            1.9,
            89.5,
            "MspParityBench_FoodBankRecovery_net_after_arhatiya_Lot102"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_hamali_unloading_103",
            "hamali_unloading_fpoaggregation",
            "COA_MRL_ASSAY_MSPPARITYBENCH",
            "A2DairyColdChain_MspParityBench",
            244,
            4,
            2.05,
            85.0,
            "MspParityBench_FpoAggregation_hamali_unloading_Lot103"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_freight_km_offset_104",
            "freight_km_offset_packhouseline",
            "COLD_CHAIN_2_4C_MSPPARITYBENCH",
            "SolanaceousVeg_MspParityBench",
            57,
            5,
            1.0,
            96.8,
            "MspParityBench_PackhouseLine_freight_km_offset_Lot104"
        ));
        rows.add(new MspParityBenchControlSpec(
            "ac_msp_parity_bench_grower_uplift_pct_105",
            "grower_uplift_pct_reefertrunkline",
            "FEFO_LOT_LOCK_MSPPARITYBENCH",
            "DurumWheat_MspParityBench",
            75,
            1,
            1.15,
            94.0,
            "MspParityBench_ReeferTrunkLine_grower_uplift_pct_Lot105"
        ));
        return rows;
    }

    public double computeMspParityBenchFairAvgMspFloorYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MspParityBench.fair_avg_msp_floor");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMspParityBenchNetAfterArhatiyaYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MspParityBench.net_after_arhatiya");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMspParityBenchHamaliUnloadingYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MspParityBench.hamali_unloading");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMspParityBenchFreightKmOffsetYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MspParityBench.freight_km_offset");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMspParityBenchGrowerUpliftPctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MspParityBench.grower_uplift_pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
