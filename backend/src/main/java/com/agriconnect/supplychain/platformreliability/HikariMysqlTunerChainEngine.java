package com.agriconnect.supplychain.platformreliability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HikariMysqlTunerChainEngine {

    public record HikariMysqlTunerControlSpec(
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

    public record HikariMysqlTunerComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<HikariMysqlTunerControlSpec> exceptionsFound
    ) {}

    private final Map<String, HikariMysqlTunerControlSpec> specLedger = new LinkedHashMap<>();

    public HikariMysqlTunerChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<HikariMysqlTunerControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public HikariMysqlTunerComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<HikariMysqlTunerControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new HikariMysqlTunerComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<HikariMysqlTunerControlSpec> loadHarvestStageSpecs() {
        List<HikariMysqlTunerControlSpec> rows = new ArrayList<>(22);
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_001",
            "max_pool_size_30_fpoaggregation",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            48,
            2,
            1.15,
            96.4,
            "HikariMysqlTuner_FpoAggregation_max_pool_size_30_Lot001"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_002",
            "leak_thresh_2000_packhouseline",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            76,
            3,
            1.3,
            93.0,
            "HikariMysqlTuner_PackhouseLine_leak_thresh_2000_Lot002"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_003",
            "rewrite_batches_reefertrunkline",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            119,
            4,
            1.45,
            89.2,
            "HikariMysqlTuner_ReeferTrunkLine_rewrite_batches_Lot003"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_004",
            "prep_stmt_cache_hyperlocaldarkstore",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            172,
            5,
            1.6,
            84.7,
            "HikariMysqlTuner_HyperlocalDarkStore_prep_stmt_cache_Lot004"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_005",
            "read_replica_pin_horecakitchensupply",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            235,
            1,
            1.75,
            80.2,
            "HikariMysqlTuner_HorecaKitchenSupply_read_replica_pin_Lot005"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_006",
            "max_pool_size_30_mandispotauction",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            48,
            2,
            1.9,
            97.0,
            "HikariMysqlTuner_MandiSpotAuction_max_pool_size_30_Lot006"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_007",
            "leak_thresh_2000_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            66,
            3,
            2.05,
            96.4,
            "HikariMysqlTuner_PulpProcessingDiv_leak_thresh_2000_Lot007"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_008",
            "rewrite_batches_villagecollection",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            94,
            4,
            1.0,
            93.0,
            "HikariMysqlTuner_VillageCollection_rewrite_batches_Lot008"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_009",
            "prep_stmt_cache_hydrocoolingbay",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            137,
            5,
            1.15,
            89.2,
            "HikariMysqlTuner_HydroCoolingBay_prep_stmt_cache_Lot009"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_010",
            "read_replica_pin_controlledatmos",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            190,
            1,
            1.3,
            84.7,
            "HikariMysqlTuner_ControlledAtmos_read_replica_pin_Lot010"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_011",
            "max_pool_size_30_citycrossdock",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            253,
            2,
            1.45,
            80.2,
            "HikariMysqlTuner_CityCrossDock_max_pool_size_30_Lot011"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_012",
            "leak_thresh_2000_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            66,
            3,
            1.6,
            97.0,
            "HikariMysqlTuner_KiranaMorningDrop_leak_thresh_2000_Lot012"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_013",
            "rewrite_batches_directharvestbox",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            84,
            4,
            1.75,
            96.4,
            "HikariMysqlTuner_DirectHarvestBox_rewrite_batches_Lot013"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_014",
            "prep_stmt_cache_exportphytolane",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            112,
            5,
            1.9,
            93.0,
            "HikariMysqlTuner_ExportPhytoLane_prep_stmt_cache_Lot014"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_015",
            "read_replica_pin_foodbankrecovery",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            155,
            1,
            2.05,
            89.2,
            "HikariMysqlTuner_FoodBankRecovery_read_replica_pin_Lot015"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_016",
            "max_pool_size_30_fpoaggregation",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            208,
            2,
            1.0,
            84.7,
            "HikariMysqlTuner_FpoAggregation_max_pool_size_30_Lot016"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_017",
            "leak_thresh_2000_packhouseline",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            271,
            3,
            1.15,
            80.2,
            "HikariMysqlTuner_PackhouseLine_leak_thresh_2000_Lot017"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_018",
            "rewrite_batches_reefertrunkline",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            84,
            4,
            1.3,
            97.0,
            "HikariMysqlTuner_ReeferTrunkLine_rewrite_batches_Lot018"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_019",
            "prep_stmt_cache_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            45,
            5,
            1.45,
            96.4,
            "HikariMysqlTuner_HyperlocalDarkStore_prep_stmt_cache_Lot019"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_020",
            "read_replica_pin_horecakitchensupply",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            73,
            1,
            1.6,
            93.0,
            "HikariMysqlTuner_HorecaKitchenSupply_read_replica_pin_Lot020"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_021",
            "max_pool_size_30_mandispotauction",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            116,
            2,
            1.75,
            89.2,
            "HikariMysqlTuner_MandiSpotAuction_max_pool_size_30_Lot021"
        ));
        return rows;
    }

    private static List<HikariMysqlTunerControlSpec> loadSortingStageSpecs() {
        List<HikariMysqlTunerControlSpec> rows = new ArrayList<>(22);
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_022",
            "leak_thresh_2000_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "TableGrapes_HikariMysqlTuner",
            229,
            3,
            1.9,
            81.4,
            "HikariMysqlTuner_HyperlocalDarkStore_leak_thresh_2000_Lot022"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_023",
            "rewrite_batches_horecakitchensupply",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "HighOilGroundnut_HikariMysqlTuner",
            42,
            4,
            2.05,
            93.2,
            "HikariMysqlTuner_HorecaKitchenSupply_rewrite_batches_Lot023"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_024",
            "prep_stmt_cache_mandispotauction",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "LeafyGreens_HikariMysqlTuner",
            60,
            5,
            1.0,
            97.0,
            "HikariMysqlTuner_MandiSpotAuction_prep_stmt_cache_Lot024"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_025",
            "read_replica_pin_pulpprocessingdiv",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "BasmatiPaddy_HikariMysqlTuner",
            88,
            1,
            1.15,
            94.2,
            "HikariMysqlTuner_PulpProcessingDiv_read_replica_pin_Lot025"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_026",
            "max_pool_size_30_villagecollection",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "ExoticBerries_HikariMysqlTuner",
            131,
            2,
            1.3,
            90.4,
            "HikariMysqlTuner_VillageCollection_max_pool_size_30_Lot026"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_027",
            "leak_thresh_2000_hydrocoolingbay",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "TableGrapes_HikariMysqlTuner",
            184,
            3,
            1.45,
            85.9,
            "HikariMysqlTuner_HydroCoolingBay_leak_thresh_2000_Lot027"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_028",
            "rewrite_batches_controlledatmos",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "HighOilGroundnut_HikariMysqlTuner",
            247,
            4,
            1.6,
            81.4,
            "HikariMysqlTuner_ControlledAtmos_rewrite_batches_Lot028"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_029",
            "prep_stmt_cache_citycrossdock",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "LeafyGreens_HikariMysqlTuner",
            60,
            5,
            1.75,
            93.2,
            "HikariMysqlTuner_CityCrossDock_prep_stmt_cache_Lot029"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_030",
            "read_replica_pin_kiranamorningdrop",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "BasmatiPaddy_HikariMysqlTuner",
            78,
            1,
            1.9,
            97.0,
            "HikariMysqlTuner_KiranaMorningDrop_read_replica_pin_Lot030"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_031",
            "max_pool_size_30_directharvestbox",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "ExoticBerries_HikariMysqlTuner",
            106,
            2,
            2.05,
            94.2,
            "HikariMysqlTuner_DirectHarvestBox_max_pool_size_30_Lot031"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_032",
            "leak_thresh_2000_exportphytolane",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "TableGrapes_HikariMysqlTuner",
            149,
            3,
            1.0,
            90.4,
            "HikariMysqlTuner_ExportPhytoLane_leak_thresh_2000_Lot032"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_033",
            "rewrite_batches_foodbankrecovery",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "HighOilGroundnut_HikariMysqlTuner",
            202,
            4,
            1.15,
            85.9,
            "HikariMysqlTuner_FoodBankRecovery_rewrite_batches_Lot033"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_034",
            "prep_stmt_cache_fpoaggregation",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "LeafyGreens_HikariMysqlTuner",
            265,
            5,
            1.3,
            81.4,
            "HikariMysqlTuner_FpoAggregation_prep_stmt_cache_Lot034"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_035",
            "read_replica_pin_packhouseline",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "BasmatiPaddy_HikariMysqlTuner",
            78,
            1,
            1.45,
            93.2,
            "HikariMysqlTuner_PackhouseLine_read_replica_pin_Lot035"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_036",
            "max_pool_size_30_reefertrunkline",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "ExoticBerries_HikariMysqlTuner",
            96,
            2,
            1.6,
            97.0,
            "HikariMysqlTuner_ReeferTrunkLine_max_pool_size_30_Lot036"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_037",
            "leak_thresh_2000_hyperlocaldarkstore",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "TableGrapes_HikariMysqlTuner",
            124,
            3,
            1.75,
            94.2,
            "HikariMysqlTuner_HyperlocalDarkStore_leak_thresh_2000_Lot037"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_038",
            "rewrite_batches_horecakitchensupply",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "HighOilGroundnut_HikariMysqlTuner",
            110,
            4,
            1.9,
            90.4,
            "HikariMysqlTuner_HorecaKitchenSupply_rewrite_batches_Lot038"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_039",
            "prep_stmt_cache_mandispotauction",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "LeafyGreens_HikariMysqlTuner",
            163,
            5,
            2.05,
            85.9,
            "HikariMysqlTuner_MandiSpotAuction_prep_stmt_cache_Lot039"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_040",
            "read_replica_pin_pulpprocessingdiv",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "BasmatiPaddy_HikariMysqlTuner",
            226,
            1,
            1.0,
            81.4,
            "HikariMysqlTuner_PulpProcessingDiv_read_replica_pin_Lot040"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_041",
            "max_pool_size_30_villagecollection",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "ExoticBerries_HikariMysqlTuner",
            39,
            2,
            1.15,
            93.2,
            "HikariMysqlTuner_VillageCollection_max_pool_size_30_Lot041"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_042",
            "leak_thresh_2000_hydrocoolingbay",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "TableGrapes_HikariMysqlTuner",
            57,
            3,
            1.3,
            97.0,
            "HikariMysqlTuner_HydroCoolingBay_leak_thresh_2000_Lot042"
        ));
        return rows;
    }

    private static List<HikariMysqlTunerControlSpec> loadColdTransitStageSpecs() {
        List<HikariMysqlTunerControlSpec> rows = new ArrayList<>(22);
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_043",
            "rewrite_batches_pulpprocessingdiv",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            125,
            4,
            1.45,
            91.6,
            "HikariMysqlTuner_PulpProcessingDiv_rewrite_batches_Lot043"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_044",
            "prep_stmt_cache_villagecollection",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            178,
            5,
            1.6,
            87.1,
            "HikariMysqlTuner_VillageCollection_prep_stmt_cache_Lot044"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_045",
            "read_replica_pin_hydrocoolingbay",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            241,
            1,
            1.75,
            82.6,
            "HikariMysqlTuner_HydroCoolingBay_read_replica_pin_Lot045"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_046",
            "max_pool_size_30_controlledatmos",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            54,
            2,
            1.9,
            94.4,
            "HikariMysqlTuner_ControlledAtmos_max_pool_size_30_Lot046"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_047",
            "leak_thresh_2000_citycrossdock",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            72,
            3,
            2.05,
            91.6,
            "HikariMysqlTuner_CityCrossDock_leak_thresh_2000_Lot047"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_048",
            "rewrite_batches_kiranamorningdrop",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            100,
            4,
            1.0,
            95.4,
            "HikariMysqlTuner_KiranaMorningDrop_rewrite_batches_Lot048"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_049",
            "prep_stmt_cache_directharvestbox",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            143,
            5,
            1.15,
            91.6,
            "HikariMysqlTuner_DirectHarvestBox_prep_stmt_cache_Lot049"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_050",
            "read_replica_pin_exportphytolane",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            196,
            1,
            1.3,
            87.1,
            "HikariMysqlTuner_ExportPhytoLane_read_replica_pin_Lot050"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_051",
            "max_pool_size_30_foodbankrecovery",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            259,
            2,
            1.45,
            82.6,
            "HikariMysqlTuner_FoodBankRecovery_max_pool_size_30_Lot051"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_052",
            "leak_thresh_2000_fpoaggregation",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            72,
            3,
            1.6,
            94.4,
            "HikariMysqlTuner_FpoAggregation_leak_thresh_2000_Lot052"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_053",
            "rewrite_batches_packhouseline",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            90,
            4,
            1.75,
            91.6,
            "HikariMysqlTuner_PackhouseLine_rewrite_batches_Lot053"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_054",
            "prep_stmt_cache_reefertrunkline",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            118,
            5,
            1.9,
            95.4,
            "HikariMysqlTuner_ReeferTrunkLine_prep_stmt_cache_Lot054"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_055",
            "read_replica_pin_hyperlocaldarkstore",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            161,
            1,
            2.05,
            91.6,
            "HikariMysqlTuner_HyperlocalDarkStore_read_replica_pin_Lot055"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_056",
            "max_pool_size_30_horecakitchensupply",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            214,
            2,
            1.0,
            87.1,
            "HikariMysqlTuner_HorecaKitchenSupply_max_pool_size_30_Lot056"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_057",
            "leak_thresh_2000_mandispotauction",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            220,
            3,
            1.15,
            82.6,
            "HikariMysqlTuner_MandiSpotAuction_leak_thresh_2000_Lot057"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_058",
            "rewrite_batches_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            33,
            4,
            1.3,
            94.4,
            "HikariMysqlTuner_PulpProcessingDiv_rewrite_batches_Lot058"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_059",
            "prep_stmt_cache_villagecollection",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            51,
            5,
            1.45,
            91.6,
            "HikariMysqlTuner_VillageCollection_prep_stmt_cache_Lot059"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_060",
            "read_replica_pin_hydrocoolingbay",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            79,
            1,
            1.6,
            95.4,
            "HikariMysqlTuner_HydroCoolingBay_read_replica_pin_Lot060"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_061",
            "max_pool_size_30_controlledatmos",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            122,
            2,
            1.75,
            91.6,
            "HikariMysqlTuner_ControlledAtmos_max_pool_size_30_Lot061"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_062",
            "leak_thresh_2000_citycrossdock",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            175,
            3,
            1.9,
            87.1,
            "HikariMysqlTuner_CityCrossDock_leak_thresh_2000_Lot062"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_063",
            "rewrite_batches_kiranamorningdrop",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            238,
            4,
            2.05,
            82.6,
            "HikariMysqlTuner_KiranaMorningDrop_rewrite_batches_Lot063"
        ));
        return rows;
    }

    private static List<HikariMysqlTunerControlSpec> loadDarkStoreStageSpecs() {
        List<HikariMysqlTunerControlSpec> rows = new ArrayList<>(22);
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_064",
            "prep_stmt_cache_controlledatmos",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "BasmatiPaddy_HikariMysqlTuner",
            66,
            5,
            1.0,
            92.8,
            "HikariMysqlTuner_ControlledAtmos_prep_stmt_cache_Lot064"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_065",
            "read_replica_pin_citycrossdock",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "ExoticBerries_HikariMysqlTuner",
            94,
            1,
            1.15,
            89.4,
            "HikariMysqlTuner_CityCrossDock_read_replica_pin_Lot065"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_066",
            "max_pool_size_30_kiranamorningdrop",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "TableGrapes_HikariMysqlTuner",
            137,
            2,
            1.3,
            92.8,
            "HikariMysqlTuner_KiranaMorningDrop_max_pool_size_30_Lot066"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_067",
            "leak_thresh_2000_directharvestbox",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "HighOilGroundnut_HikariMysqlTuner",
            190,
            3,
            1.45,
            88.3,
            "HikariMysqlTuner_DirectHarvestBox_leak_thresh_2000_Lot067"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_068",
            "rewrite_batches_exportphytolane",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "LeafyGreens_HikariMysqlTuner",
            253,
            4,
            1.6,
            83.8,
            "HikariMysqlTuner_ExportPhytoLane_rewrite_batches_Lot068"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_069",
            "prep_stmt_cache_foodbankrecovery",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "BasmatiPaddy_HikariMysqlTuner",
            66,
            5,
            1.75,
            95.6,
            "HikariMysqlTuner_FoodBankRecovery_prep_stmt_cache_Lot069"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_070",
            "read_replica_pin_fpoaggregation",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "ExoticBerries_HikariMysqlTuner",
            84,
            1,
            1.9,
            92.8,
            "HikariMysqlTuner_FpoAggregation_read_replica_pin_Lot070"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_071",
            "max_pool_size_30_packhouseline",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "TableGrapes_HikariMysqlTuner",
            112,
            2,
            2.05,
            89.4,
            "HikariMysqlTuner_PackhouseLine_max_pool_size_30_Lot071"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_072",
            "leak_thresh_2000_reefertrunkline",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "HighOilGroundnut_HikariMysqlTuner",
            155,
            3,
            1.0,
            92.8,
            "HikariMysqlTuner_ReeferTrunkLine_leak_thresh_2000_Lot072"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_073",
            "rewrite_batches_hyperlocaldarkstore",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "LeafyGreens_HikariMysqlTuner",
            208,
            4,
            1.15,
            88.3,
            "HikariMysqlTuner_HyperlocalDarkStore_rewrite_batches_Lot073"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_074",
            "prep_stmt_cache_horecakitchensupply",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "BasmatiPaddy_HikariMysqlTuner",
            271,
            5,
            1.3,
            83.8,
            "HikariMysqlTuner_HorecaKitchenSupply_prep_stmt_cache_Lot074"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_075",
            "read_replica_pin_mandispotauction",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "ExoticBerries_HikariMysqlTuner",
            84,
            1,
            1.45,
            95.6,
            "HikariMysqlTuner_MandiSpotAuction_read_replica_pin_Lot075"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_076",
            "max_pool_size_30_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "TableGrapes_HikariMysqlTuner",
            45,
            2,
            1.6,
            92.8,
            "HikariMysqlTuner_PulpProcessingDiv_max_pool_size_30_Lot076"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_077",
            "leak_thresh_2000_villagecollection",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "HighOilGroundnut_HikariMysqlTuner",
            73,
            3,
            1.75,
            89.4,
            "HikariMysqlTuner_VillageCollection_leak_thresh_2000_Lot077"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_078",
            "rewrite_batches_hydrocoolingbay",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "LeafyGreens_HikariMysqlTuner",
            116,
            4,
            1.9,
            92.8,
            "HikariMysqlTuner_HydroCoolingBay_rewrite_batches_Lot078"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_079",
            "prep_stmt_cache_controlledatmos",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "BasmatiPaddy_HikariMysqlTuner",
            169,
            5,
            2.05,
            88.3,
            "HikariMysqlTuner_ControlledAtmos_prep_stmt_cache_Lot079"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_080",
            "read_replica_pin_citycrossdock",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "ExoticBerries_HikariMysqlTuner",
            232,
            1,
            1.0,
            83.8,
            "HikariMysqlTuner_CityCrossDock_read_replica_pin_Lot080"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_081",
            "max_pool_size_30_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "TableGrapes_HikariMysqlTuner",
            45,
            2,
            1.15,
            95.6,
            "HikariMysqlTuner_KiranaMorningDrop_max_pool_size_30_Lot081"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_082",
            "leak_thresh_2000_directharvestbox",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "HighOilGroundnut_HikariMysqlTuner",
            63,
            3,
            1.3,
            92.8,
            "HikariMysqlTuner_DirectHarvestBox_leak_thresh_2000_Lot082"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_083",
            "rewrite_batches_exportphytolane",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "LeafyGreens_HikariMysqlTuner",
            91,
            4,
            1.45,
            89.4,
            "HikariMysqlTuner_ExportPhytoLane_rewrite_batches_Lot083"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_084",
            "prep_stmt_cache_foodbankrecovery",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "BasmatiPaddy_HikariMysqlTuner",
            134,
            5,
            1.6,
            92.8,
            "HikariMysqlTuner_FoodBankRecovery_prep_stmt_cache_Lot084"
        ));
        return rows;
    }

    private static List<HikariMysqlTunerControlSpec> loadSettlementStageSpecs() {
        List<HikariMysqlTunerControlSpec> rows = new ArrayList<>(22);
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_085",
            "read_replica_pin_directharvestbox",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            247,
            1,
            1.75,
            85.0,
            "HikariMysqlTuner_DirectHarvestBox_read_replica_pin_Lot085"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_086",
            "max_pool_size_30_exportphytolane",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            60,
            2,
            1.9,
            96.8,
            "HikariMysqlTuner_ExportPhytoLane_max_pool_size_30_Lot086"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_087",
            "leak_thresh_2000_foodbankrecovery",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            78,
            3,
            2.05,
            94.0,
            "HikariMysqlTuner_FoodBankRecovery_leak_thresh_2000_Lot087"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_088",
            "rewrite_batches_fpoaggregation",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            106,
            4,
            1.0,
            90.6,
            "HikariMysqlTuner_FpoAggregation_rewrite_batches_Lot088"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_089",
            "prep_stmt_cache_packhouseline",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            149,
            5,
            1.15,
            86.8,
            "HikariMysqlTuner_PackhouseLine_prep_stmt_cache_Lot089"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_090",
            "read_replica_pin_reefertrunkline",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            202,
            1,
            1.3,
            89.5,
            "HikariMysqlTuner_ReeferTrunkLine_read_replica_pin_Lot090"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_091",
            "max_pool_size_30_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            265,
            2,
            1.45,
            85.0,
            "HikariMysqlTuner_HyperlocalDarkStore_max_pool_size_30_Lot091"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_092",
            "leak_thresh_2000_horecakitchensupply",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            78,
            3,
            1.6,
            96.8,
            "HikariMysqlTuner_HorecaKitchenSupply_leak_thresh_2000_Lot092"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_093",
            "rewrite_batches_mandispotauction",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            96,
            4,
            1.75,
            94.0,
            "HikariMysqlTuner_MandiSpotAuction_rewrite_batches_Lot093"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_094",
            "prep_stmt_cache_pulpprocessingdiv",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            124,
            5,
            1.9,
            90.6,
            "HikariMysqlTuner_PulpProcessingDiv_prep_stmt_cache_Lot094"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_095",
            "read_replica_pin_villagecollection",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            110,
            1,
            2.05,
            86.8,
            "HikariMysqlTuner_VillageCollection_read_replica_pin_Lot095"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_096",
            "max_pool_size_30_hydrocoolingbay",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            163,
            2,
            1.0,
            89.5,
            "HikariMysqlTuner_HydroCoolingBay_max_pool_size_30_Lot096"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_097",
            "leak_thresh_2000_controlledatmos",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            226,
            3,
            1.15,
            85.0,
            "HikariMysqlTuner_ControlledAtmos_leak_thresh_2000_Lot097"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_098",
            "rewrite_batches_citycrossdock",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            39,
            4,
            1.3,
            96.8,
            "HikariMysqlTuner_CityCrossDock_rewrite_batches_Lot098"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_099",
            "prep_stmt_cache_kiranamorningdrop",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            57,
            5,
            1.45,
            94.0,
            "HikariMysqlTuner_KiranaMorningDrop_prep_stmt_cache_Lot099"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_100",
            "read_replica_pin_directharvestbox",
            "UPI_T1_SETTLE_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            85,
            1,
            1.6,
            90.6,
            "HikariMysqlTuner_DirectHarvestBox_read_replica_pin_Lot100"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_max_pool_size_30_101",
            "max_pool_size_30_exportphytolane",
            "IOT_LORA_POLL_HIKARIMYSQLTUNER",
            "SpiceCardamom_HikariMysqlTuner",
            128,
            2,
            1.75,
            86.8,
            "HikariMysqlTuner_ExportPhytoLane_max_pool_size_30_Lot101"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_leak_thresh_2000_102",
            "leak_thresh_2000_foodbankrecovery",
            "VRP_MILK_RUN_HIKARIMYSQLTUNER",
            "CitrusOrchards_HikariMysqlTuner",
            181,
            3,
            1.9,
            89.5,
            "HikariMysqlTuner_FoodBankRecovery_leak_thresh_2000_Lot102"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_rewrite_batches_103",
            "rewrite_batches_fpoaggregation",
            "COA_MRL_ASSAY_HIKARIMYSQLTUNER",
            "A2DairyColdChain_HikariMysqlTuner",
            244,
            4,
            2.05,
            85.0,
            "HikariMysqlTuner_FpoAggregation_rewrite_batches_Lot103"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_prep_stmt_cache_104",
            "prep_stmt_cache_packhouseline",
            "COLD_CHAIN_2_4C_HIKARIMYSQLTUNER",
            "SolanaceousVeg_HikariMysqlTuner",
            57,
            5,
            1.0,
            96.8,
            "HikariMysqlTuner_PackhouseLine_prep_stmt_cache_Lot104"
        ));
        rows.add(new HikariMysqlTunerControlSpec(
            "ac_hikari_mysql_tuner_read_replica_pin_105",
            "read_replica_pin_reefertrunkline",
            "FEFO_LOT_LOCK_HIKARIMYSQLTUNER",
            "DurumWheat_HikariMysqlTuner",
            75,
            1,
            1.15,
            94.0,
            "HikariMysqlTuner_ReeferTrunkLine_read_replica_pin_Lot105"
        ));
        return rows;
    }

    public double computeHikariMysqlTunerMaxPoolSize30YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HikariMysqlTuner.max_pool_size_30");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHikariMysqlTunerLeakThresh2000YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HikariMysqlTuner.leak_thresh_2000");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHikariMysqlTunerRewriteBatchesYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HikariMysqlTuner.rewrite_batches");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHikariMysqlTunerPrepStmtCacheYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HikariMysqlTuner.prep_stmt_cache");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHikariMysqlTunerReadReplicaPinYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HikariMysqlTuner.read_replica_pin");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
