package com.agriconnect.supplychain.platformreliability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class K8sReadinessProbeChainEngine {

    public record K8sReadinessProbeControlSpec(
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

    public record K8sReadinessProbeComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<K8sReadinessProbeControlSpec> exceptionsFound
    ) {}

    private final Map<String, K8sReadinessProbeControlSpec> specLedger = new LinkedHashMap<>();

    public K8sReadinessProbeChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<K8sReadinessProbeControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public K8sReadinessProbeComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<K8sReadinessProbeControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new K8sReadinessProbeComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<K8sReadinessProbeControlSpec> loadHarvestStageSpecs() {
        List<K8sReadinessProbeControlSpec> rows = new ArrayList<>(22);
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_001",
            "db_select1_ok_fpoaggregation",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            48,
            2,
            1.15,
            96.4,
            "K8sReadinessProbe_FpoAggregation_db_select1_ok_Lot001"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_002",
            "mqtt_broker_up_packhouseline",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            76,
            3,
            1.3,
            93.0,
            "K8sReadinessProbe_PackhouseLine_mqtt_broker_up_Lot002"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_003",
            "graceful_drain_30_reefertrunkline",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            119,
            4,
            1.45,
            89.2,
            "K8sReadinessProbe_ReeferTrunkLine_graceful_drain_30_Lot003"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_004",
            "oom_heap_guard_hyperlocaldarkstore",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            172,
            5,
            1.6,
            84.7,
            "K8sReadinessProbe_HyperlocalDarkStore_oom_heap_guard_Lot004"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_005",
            "zero_502_deploy_horecakitchensupply",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            235,
            1,
            1.75,
            80.2,
            "K8sReadinessProbe_HorecaKitchenSupply_zero_502_deploy_Lot005"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_006",
            "db_select1_ok_mandispotauction",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            48,
            2,
            1.9,
            97.0,
            "K8sReadinessProbe_MandiSpotAuction_db_select1_ok_Lot006"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_007",
            "mqtt_broker_up_pulpprocessingdiv",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            66,
            3,
            2.05,
            96.4,
            "K8sReadinessProbe_PulpProcessingDiv_mqtt_broker_up_Lot007"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_008",
            "graceful_drain_30_villagecollection",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            94,
            4,
            1.0,
            93.0,
            "K8sReadinessProbe_VillageCollection_graceful_drain_30_Lot008"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_009",
            "oom_heap_guard_hydrocoolingbay",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            137,
            5,
            1.15,
            89.2,
            "K8sReadinessProbe_HydroCoolingBay_oom_heap_guard_Lot009"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_010",
            "zero_502_deploy_controlledatmos",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            190,
            1,
            1.3,
            84.7,
            "K8sReadinessProbe_ControlledAtmos_zero_502_deploy_Lot010"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_011",
            "db_select1_ok_citycrossdock",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            253,
            2,
            1.45,
            80.2,
            "K8sReadinessProbe_CityCrossDock_db_select1_ok_Lot011"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_012",
            "mqtt_broker_up_kiranamorningdrop",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            66,
            3,
            1.6,
            97.0,
            "K8sReadinessProbe_KiranaMorningDrop_mqtt_broker_up_Lot012"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_013",
            "graceful_drain_30_directharvestbox",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            84,
            4,
            1.75,
            96.4,
            "K8sReadinessProbe_DirectHarvestBox_graceful_drain_30_Lot013"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_014",
            "oom_heap_guard_exportphytolane",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            112,
            5,
            1.9,
            93.0,
            "K8sReadinessProbe_ExportPhytoLane_oom_heap_guard_Lot014"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_015",
            "zero_502_deploy_foodbankrecovery",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            155,
            1,
            2.05,
            89.2,
            "K8sReadinessProbe_FoodBankRecovery_zero_502_deploy_Lot015"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_016",
            "db_select1_ok_fpoaggregation",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            208,
            2,
            1.0,
            84.7,
            "K8sReadinessProbe_FpoAggregation_db_select1_ok_Lot016"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_017",
            "mqtt_broker_up_packhouseline",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            271,
            3,
            1.15,
            80.2,
            "K8sReadinessProbe_PackhouseLine_mqtt_broker_up_Lot017"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_018",
            "graceful_drain_30_reefertrunkline",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            84,
            4,
            1.3,
            97.0,
            "K8sReadinessProbe_ReeferTrunkLine_graceful_drain_30_Lot018"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_019",
            "oom_heap_guard_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            45,
            5,
            1.45,
            96.4,
            "K8sReadinessProbe_HyperlocalDarkStore_oom_heap_guard_Lot019"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_020",
            "zero_502_deploy_horecakitchensupply",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            73,
            1,
            1.6,
            93.0,
            "K8sReadinessProbe_HorecaKitchenSupply_zero_502_deploy_Lot020"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_021",
            "db_select1_ok_mandispotauction",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            116,
            2,
            1.75,
            89.2,
            "K8sReadinessProbe_MandiSpotAuction_db_select1_ok_Lot021"
        ));
        return rows;
    }

    private static List<K8sReadinessProbeControlSpec> loadSortingStageSpecs() {
        List<K8sReadinessProbeControlSpec> rows = new ArrayList<>(22);
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_022",
            "mqtt_broker_up_hyperlocaldarkstore",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "TableGrapes_K8sReadinessProbe",
            229,
            3,
            1.9,
            81.4,
            "K8sReadinessProbe_HyperlocalDarkStore_mqtt_broker_up_Lot022"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_023",
            "graceful_drain_30_horecakitchensupply",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "HighOilGroundnut_K8sReadinessProbe",
            42,
            4,
            2.05,
            93.2,
            "K8sReadinessProbe_HorecaKitchenSupply_graceful_drain_30_Lot023"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_024",
            "oom_heap_guard_mandispotauction",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "LeafyGreens_K8sReadinessProbe",
            60,
            5,
            1.0,
            97.0,
            "K8sReadinessProbe_MandiSpotAuction_oom_heap_guard_Lot024"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_025",
            "zero_502_deploy_pulpprocessingdiv",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "BasmatiPaddy_K8sReadinessProbe",
            88,
            1,
            1.15,
            94.2,
            "K8sReadinessProbe_PulpProcessingDiv_zero_502_deploy_Lot025"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_026",
            "db_select1_ok_villagecollection",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "ExoticBerries_K8sReadinessProbe",
            131,
            2,
            1.3,
            90.4,
            "K8sReadinessProbe_VillageCollection_db_select1_ok_Lot026"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_027",
            "mqtt_broker_up_hydrocoolingbay",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "TableGrapes_K8sReadinessProbe",
            184,
            3,
            1.45,
            85.9,
            "K8sReadinessProbe_HydroCoolingBay_mqtt_broker_up_Lot027"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_028",
            "graceful_drain_30_controlledatmos",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "HighOilGroundnut_K8sReadinessProbe",
            247,
            4,
            1.6,
            81.4,
            "K8sReadinessProbe_ControlledAtmos_graceful_drain_30_Lot028"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_029",
            "oom_heap_guard_citycrossdock",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "LeafyGreens_K8sReadinessProbe",
            60,
            5,
            1.75,
            93.2,
            "K8sReadinessProbe_CityCrossDock_oom_heap_guard_Lot029"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_030",
            "zero_502_deploy_kiranamorningdrop",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "BasmatiPaddy_K8sReadinessProbe",
            78,
            1,
            1.9,
            97.0,
            "K8sReadinessProbe_KiranaMorningDrop_zero_502_deploy_Lot030"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_031",
            "db_select1_ok_directharvestbox",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "ExoticBerries_K8sReadinessProbe",
            106,
            2,
            2.05,
            94.2,
            "K8sReadinessProbe_DirectHarvestBox_db_select1_ok_Lot031"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_032",
            "mqtt_broker_up_exportphytolane",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "TableGrapes_K8sReadinessProbe",
            149,
            3,
            1.0,
            90.4,
            "K8sReadinessProbe_ExportPhytoLane_mqtt_broker_up_Lot032"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_033",
            "graceful_drain_30_foodbankrecovery",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "HighOilGroundnut_K8sReadinessProbe",
            202,
            4,
            1.15,
            85.9,
            "K8sReadinessProbe_FoodBankRecovery_graceful_drain_30_Lot033"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_034",
            "oom_heap_guard_fpoaggregation",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "LeafyGreens_K8sReadinessProbe",
            265,
            5,
            1.3,
            81.4,
            "K8sReadinessProbe_FpoAggregation_oom_heap_guard_Lot034"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_035",
            "zero_502_deploy_packhouseline",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "BasmatiPaddy_K8sReadinessProbe",
            78,
            1,
            1.45,
            93.2,
            "K8sReadinessProbe_PackhouseLine_zero_502_deploy_Lot035"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_036",
            "db_select1_ok_reefertrunkline",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "ExoticBerries_K8sReadinessProbe",
            96,
            2,
            1.6,
            97.0,
            "K8sReadinessProbe_ReeferTrunkLine_db_select1_ok_Lot036"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_037",
            "mqtt_broker_up_hyperlocaldarkstore",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "TableGrapes_K8sReadinessProbe",
            124,
            3,
            1.75,
            94.2,
            "K8sReadinessProbe_HyperlocalDarkStore_mqtt_broker_up_Lot037"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_038",
            "graceful_drain_30_horecakitchensupply",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "HighOilGroundnut_K8sReadinessProbe",
            110,
            4,
            1.9,
            90.4,
            "K8sReadinessProbe_HorecaKitchenSupply_graceful_drain_30_Lot038"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_039",
            "oom_heap_guard_mandispotauction",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "LeafyGreens_K8sReadinessProbe",
            163,
            5,
            2.05,
            85.9,
            "K8sReadinessProbe_MandiSpotAuction_oom_heap_guard_Lot039"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_040",
            "zero_502_deploy_pulpprocessingdiv",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "BasmatiPaddy_K8sReadinessProbe",
            226,
            1,
            1.0,
            81.4,
            "K8sReadinessProbe_PulpProcessingDiv_zero_502_deploy_Lot040"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_041",
            "db_select1_ok_villagecollection",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "ExoticBerries_K8sReadinessProbe",
            39,
            2,
            1.15,
            93.2,
            "K8sReadinessProbe_VillageCollection_db_select1_ok_Lot041"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_042",
            "mqtt_broker_up_hydrocoolingbay",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "TableGrapes_K8sReadinessProbe",
            57,
            3,
            1.3,
            97.0,
            "K8sReadinessProbe_HydroCoolingBay_mqtt_broker_up_Lot042"
        ));
        return rows;
    }

    private static List<K8sReadinessProbeControlSpec> loadColdTransitStageSpecs() {
        List<K8sReadinessProbeControlSpec> rows = new ArrayList<>(22);
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_043",
            "graceful_drain_30_pulpprocessingdiv",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            125,
            4,
            1.45,
            91.6,
            "K8sReadinessProbe_PulpProcessingDiv_graceful_drain_30_Lot043"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_044",
            "oom_heap_guard_villagecollection",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            178,
            5,
            1.6,
            87.1,
            "K8sReadinessProbe_VillageCollection_oom_heap_guard_Lot044"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_045",
            "zero_502_deploy_hydrocoolingbay",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            241,
            1,
            1.75,
            82.6,
            "K8sReadinessProbe_HydroCoolingBay_zero_502_deploy_Lot045"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_046",
            "db_select1_ok_controlledatmos",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            54,
            2,
            1.9,
            94.4,
            "K8sReadinessProbe_ControlledAtmos_db_select1_ok_Lot046"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_047",
            "mqtt_broker_up_citycrossdock",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            72,
            3,
            2.05,
            91.6,
            "K8sReadinessProbe_CityCrossDock_mqtt_broker_up_Lot047"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_048",
            "graceful_drain_30_kiranamorningdrop",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            100,
            4,
            1.0,
            95.4,
            "K8sReadinessProbe_KiranaMorningDrop_graceful_drain_30_Lot048"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_049",
            "oom_heap_guard_directharvestbox",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            143,
            5,
            1.15,
            91.6,
            "K8sReadinessProbe_DirectHarvestBox_oom_heap_guard_Lot049"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_050",
            "zero_502_deploy_exportphytolane",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            196,
            1,
            1.3,
            87.1,
            "K8sReadinessProbe_ExportPhytoLane_zero_502_deploy_Lot050"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_051",
            "db_select1_ok_foodbankrecovery",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            259,
            2,
            1.45,
            82.6,
            "K8sReadinessProbe_FoodBankRecovery_db_select1_ok_Lot051"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_052",
            "mqtt_broker_up_fpoaggregation",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            72,
            3,
            1.6,
            94.4,
            "K8sReadinessProbe_FpoAggregation_mqtt_broker_up_Lot052"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_053",
            "graceful_drain_30_packhouseline",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            90,
            4,
            1.75,
            91.6,
            "K8sReadinessProbe_PackhouseLine_graceful_drain_30_Lot053"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_054",
            "oom_heap_guard_reefertrunkline",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            118,
            5,
            1.9,
            95.4,
            "K8sReadinessProbe_ReeferTrunkLine_oom_heap_guard_Lot054"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_055",
            "zero_502_deploy_hyperlocaldarkstore",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            161,
            1,
            2.05,
            91.6,
            "K8sReadinessProbe_HyperlocalDarkStore_zero_502_deploy_Lot055"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_056",
            "db_select1_ok_horecakitchensupply",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            214,
            2,
            1.0,
            87.1,
            "K8sReadinessProbe_HorecaKitchenSupply_db_select1_ok_Lot056"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_057",
            "mqtt_broker_up_mandispotauction",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            220,
            3,
            1.15,
            82.6,
            "K8sReadinessProbe_MandiSpotAuction_mqtt_broker_up_Lot057"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_058",
            "graceful_drain_30_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            33,
            4,
            1.3,
            94.4,
            "K8sReadinessProbe_PulpProcessingDiv_graceful_drain_30_Lot058"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_059",
            "oom_heap_guard_villagecollection",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            51,
            5,
            1.45,
            91.6,
            "K8sReadinessProbe_VillageCollection_oom_heap_guard_Lot059"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_060",
            "zero_502_deploy_hydrocoolingbay",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            79,
            1,
            1.6,
            95.4,
            "K8sReadinessProbe_HydroCoolingBay_zero_502_deploy_Lot060"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_061",
            "db_select1_ok_controlledatmos",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            122,
            2,
            1.75,
            91.6,
            "K8sReadinessProbe_ControlledAtmos_db_select1_ok_Lot061"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_062",
            "mqtt_broker_up_citycrossdock",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            175,
            3,
            1.9,
            87.1,
            "K8sReadinessProbe_CityCrossDock_mqtt_broker_up_Lot062"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_063",
            "graceful_drain_30_kiranamorningdrop",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            238,
            4,
            2.05,
            82.6,
            "K8sReadinessProbe_KiranaMorningDrop_graceful_drain_30_Lot063"
        ));
        return rows;
    }

    private static List<K8sReadinessProbeControlSpec> loadDarkStoreStageSpecs() {
        List<K8sReadinessProbeControlSpec> rows = new ArrayList<>(22);
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_064",
            "oom_heap_guard_controlledatmos",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "BasmatiPaddy_K8sReadinessProbe",
            66,
            5,
            1.0,
            92.8,
            "K8sReadinessProbe_ControlledAtmos_oom_heap_guard_Lot064"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_065",
            "zero_502_deploy_citycrossdock",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "ExoticBerries_K8sReadinessProbe",
            94,
            1,
            1.15,
            89.4,
            "K8sReadinessProbe_CityCrossDock_zero_502_deploy_Lot065"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_066",
            "db_select1_ok_kiranamorningdrop",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "TableGrapes_K8sReadinessProbe",
            137,
            2,
            1.3,
            92.8,
            "K8sReadinessProbe_KiranaMorningDrop_db_select1_ok_Lot066"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_067",
            "mqtt_broker_up_directharvestbox",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "HighOilGroundnut_K8sReadinessProbe",
            190,
            3,
            1.45,
            88.3,
            "K8sReadinessProbe_DirectHarvestBox_mqtt_broker_up_Lot067"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_068",
            "graceful_drain_30_exportphytolane",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "LeafyGreens_K8sReadinessProbe",
            253,
            4,
            1.6,
            83.8,
            "K8sReadinessProbe_ExportPhytoLane_graceful_drain_30_Lot068"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_069",
            "oom_heap_guard_foodbankrecovery",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "BasmatiPaddy_K8sReadinessProbe",
            66,
            5,
            1.75,
            95.6,
            "K8sReadinessProbe_FoodBankRecovery_oom_heap_guard_Lot069"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_070",
            "zero_502_deploy_fpoaggregation",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "ExoticBerries_K8sReadinessProbe",
            84,
            1,
            1.9,
            92.8,
            "K8sReadinessProbe_FpoAggregation_zero_502_deploy_Lot070"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_071",
            "db_select1_ok_packhouseline",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "TableGrapes_K8sReadinessProbe",
            112,
            2,
            2.05,
            89.4,
            "K8sReadinessProbe_PackhouseLine_db_select1_ok_Lot071"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_072",
            "mqtt_broker_up_reefertrunkline",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "HighOilGroundnut_K8sReadinessProbe",
            155,
            3,
            1.0,
            92.8,
            "K8sReadinessProbe_ReeferTrunkLine_mqtt_broker_up_Lot072"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_073",
            "graceful_drain_30_hyperlocaldarkstore",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "LeafyGreens_K8sReadinessProbe",
            208,
            4,
            1.15,
            88.3,
            "K8sReadinessProbe_HyperlocalDarkStore_graceful_drain_30_Lot073"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_074",
            "oom_heap_guard_horecakitchensupply",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "BasmatiPaddy_K8sReadinessProbe",
            271,
            5,
            1.3,
            83.8,
            "K8sReadinessProbe_HorecaKitchenSupply_oom_heap_guard_Lot074"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_075",
            "zero_502_deploy_mandispotauction",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "ExoticBerries_K8sReadinessProbe",
            84,
            1,
            1.45,
            95.6,
            "K8sReadinessProbe_MandiSpotAuction_zero_502_deploy_Lot075"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_076",
            "db_select1_ok_pulpprocessingdiv",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "TableGrapes_K8sReadinessProbe",
            45,
            2,
            1.6,
            92.8,
            "K8sReadinessProbe_PulpProcessingDiv_db_select1_ok_Lot076"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_077",
            "mqtt_broker_up_villagecollection",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "HighOilGroundnut_K8sReadinessProbe",
            73,
            3,
            1.75,
            89.4,
            "K8sReadinessProbe_VillageCollection_mqtt_broker_up_Lot077"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_078",
            "graceful_drain_30_hydrocoolingbay",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "LeafyGreens_K8sReadinessProbe",
            116,
            4,
            1.9,
            92.8,
            "K8sReadinessProbe_HydroCoolingBay_graceful_drain_30_Lot078"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_079",
            "oom_heap_guard_controlledatmos",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "BasmatiPaddy_K8sReadinessProbe",
            169,
            5,
            2.05,
            88.3,
            "K8sReadinessProbe_ControlledAtmos_oom_heap_guard_Lot079"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_080",
            "zero_502_deploy_citycrossdock",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "ExoticBerries_K8sReadinessProbe",
            232,
            1,
            1.0,
            83.8,
            "K8sReadinessProbe_CityCrossDock_zero_502_deploy_Lot080"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_081",
            "db_select1_ok_kiranamorningdrop",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "TableGrapes_K8sReadinessProbe",
            45,
            2,
            1.15,
            95.6,
            "K8sReadinessProbe_KiranaMorningDrop_db_select1_ok_Lot081"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_082",
            "mqtt_broker_up_directharvestbox",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "HighOilGroundnut_K8sReadinessProbe",
            63,
            3,
            1.3,
            92.8,
            "K8sReadinessProbe_DirectHarvestBox_mqtt_broker_up_Lot082"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_083",
            "graceful_drain_30_exportphytolane",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "LeafyGreens_K8sReadinessProbe",
            91,
            4,
            1.45,
            89.4,
            "K8sReadinessProbe_ExportPhytoLane_graceful_drain_30_Lot083"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_084",
            "oom_heap_guard_foodbankrecovery",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "BasmatiPaddy_K8sReadinessProbe",
            134,
            5,
            1.6,
            92.8,
            "K8sReadinessProbe_FoodBankRecovery_oom_heap_guard_Lot084"
        ));
        return rows;
    }

    private static List<K8sReadinessProbeControlSpec> loadSettlementStageSpecs() {
        List<K8sReadinessProbeControlSpec> rows = new ArrayList<>(22);
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_085",
            "zero_502_deploy_directharvestbox",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            247,
            1,
            1.75,
            85.0,
            "K8sReadinessProbe_DirectHarvestBox_zero_502_deploy_Lot085"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_086",
            "db_select1_ok_exportphytolane",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            60,
            2,
            1.9,
            96.8,
            "K8sReadinessProbe_ExportPhytoLane_db_select1_ok_Lot086"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_087",
            "mqtt_broker_up_foodbankrecovery",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            78,
            3,
            2.05,
            94.0,
            "K8sReadinessProbe_FoodBankRecovery_mqtt_broker_up_Lot087"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_088",
            "graceful_drain_30_fpoaggregation",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            106,
            4,
            1.0,
            90.6,
            "K8sReadinessProbe_FpoAggregation_graceful_drain_30_Lot088"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_089",
            "oom_heap_guard_packhouseline",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            149,
            5,
            1.15,
            86.8,
            "K8sReadinessProbe_PackhouseLine_oom_heap_guard_Lot089"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_090",
            "zero_502_deploy_reefertrunkline",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            202,
            1,
            1.3,
            89.5,
            "K8sReadinessProbe_ReeferTrunkLine_zero_502_deploy_Lot090"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_091",
            "db_select1_ok_hyperlocaldarkstore",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            265,
            2,
            1.45,
            85.0,
            "K8sReadinessProbe_HyperlocalDarkStore_db_select1_ok_Lot091"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_092",
            "mqtt_broker_up_horecakitchensupply",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            78,
            3,
            1.6,
            96.8,
            "K8sReadinessProbe_HorecaKitchenSupply_mqtt_broker_up_Lot092"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_093",
            "graceful_drain_30_mandispotauction",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            96,
            4,
            1.75,
            94.0,
            "K8sReadinessProbe_MandiSpotAuction_graceful_drain_30_Lot093"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_094",
            "oom_heap_guard_pulpprocessingdiv",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            124,
            5,
            1.9,
            90.6,
            "K8sReadinessProbe_PulpProcessingDiv_oom_heap_guard_Lot094"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_095",
            "zero_502_deploy_villagecollection",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            110,
            1,
            2.05,
            86.8,
            "K8sReadinessProbe_VillageCollection_zero_502_deploy_Lot095"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_096",
            "db_select1_ok_hydrocoolingbay",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            163,
            2,
            1.0,
            89.5,
            "K8sReadinessProbe_HydroCoolingBay_db_select1_ok_Lot096"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_097",
            "mqtt_broker_up_controlledatmos",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            226,
            3,
            1.15,
            85.0,
            "K8sReadinessProbe_ControlledAtmos_mqtt_broker_up_Lot097"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_098",
            "graceful_drain_30_citycrossdock",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            39,
            4,
            1.3,
            96.8,
            "K8sReadinessProbe_CityCrossDock_graceful_drain_30_Lot098"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_099",
            "oom_heap_guard_kiranamorningdrop",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            57,
            5,
            1.45,
            94.0,
            "K8sReadinessProbe_KiranaMorningDrop_oom_heap_guard_Lot099"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_100",
            "zero_502_deploy_directharvestbox",
            "UPI_T1_SETTLE_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            85,
            1,
            1.6,
            90.6,
            "K8sReadinessProbe_DirectHarvestBox_zero_502_deploy_Lot100"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_db_select1_ok_101",
            "db_select1_ok_exportphytolane",
            "IOT_LORA_POLL_K8SREADINESSPROBE",
            "SpiceCardamom_K8sReadinessProbe",
            128,
            2,
            1.75,
            86.8,
            "K8sReadinessProbe_ExportPhytoLane_db_select1_ok_Lot101"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_mqtt_broker_up_102",
            "mqtt_broker_up_foodbankrecovery",
            "VRP_MILK_RUN_K8SREADINESSPROBE",
            "CitrusOrchards_K8sReadinessProbe",
            181,
            3,
            1.9,
            89.5,
            "K8sReadinessProbe_FoodBankRecovery_mqtt_broker_up_Lot102"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_graceful_drain_30_103",
            "graceful_drain_30_fpoaggregation",
            "COA_MRL_ASSAY_K8SREADINESSPROBE",
            "A2DairyColdChain_K8sReadinessProbe",
            244,
            4,
            2.05,
            85.0,
            "K8sReadinessProbe_FpoAggregation_graceful_drain_30_Lot103"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_oom_heap_guard_104",
            "oom_heap_guard_packhouseline",
            "COLD_CHAIN_2_4C_K8SREADINESSPROBE",
            "SolanaceousVeg_K8sReadinessProbe",
            57,
            5,
            1.0,
            96.8,
            "K8sReadinessProbe_PackhouseLine_oom_heap_guard_Lot104"
        ));
        rows.add(new K8sReadinessProbeControlSpec(
            "ac_k8s_readiness_probe_zero_502_deploy_105",
            "zero_502_deploy_reefertrunkline",
            "FEFO_LOT_LOCK_K8SREADINESSPROBE",
            "DurumWheat_K8sReadinessProbe",
            75,
            1,
            1.15,
            94.0,
            "K8sReadinessProbe_ReeferTrunkLine_zero_502_deploy_Lot105"
        ));
        return rows;
    }

    public double computeK8sReadinessProbeDbSelect1OkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for K8sReadinessProbe.db_select1_ok");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeK8sReadinessProbeMqttBrokerUpYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for K8sReadinessProbe.mqtt_broker_up");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeK8sReadinessProbeGracefulDrain30YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for K8sReadinessProbe.graceful_drain_30");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeK8sReadinessProbeOomHeapGuardYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for K8sReadinessProbe.oom_heap_guard");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeK8sReadinessProbeZero502DeployYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for K8sReadinessProbe.zero_502_deploy");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
