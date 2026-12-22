package com.agriconnect.supplychain.agritelemetry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ColdroomEdgeBufferChainEngine {

    public record ColdroomEdgeBufferControlSpec(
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

    public record ColdroomEdgeBufferComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ColdroomEdgeBufferControlSpec> exceptionsFound
    ) {}

    private final Map<String, ColdroomEdgeBufferControlSpec> specLedger = new LinkedHashMap<>();

    public ColdroomEdgeBufferChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ColdroomEdgeBufferControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ColdroomEdgeBufferComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ColdroomEdgeBufferControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ColdroomEdgeBufferComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ColdroomEdgeBufferControlSpec> loadHarvestStageSpecs() {
        List<ColdroomEdgeBufferControlSpec> rows = new ArrayList<>(22);
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_001",
            "mqtt_qos1_spool_fpoaggregation",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            48,
            2,
            1.15,
            96.4,
            "ColdroomEdgeBuffer_FpoAggregation_mqtt_qos1_spool_Lot001"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_002",
            "sqlite_wal_sync_packhouseline",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            76,
            3,
            1.3,
            93.0,
            "ColdroomEdgeBuffer_PackhouseLine_sqlite_wal_sync_Lot002"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_003",
            "ntp_drift_max_5s_reefertrunkline",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            119,
            4,
            1.45,
            89.2,
            "ColdroomEdgeBuffer_ReeferTrunkLine_ntp_drift_max_5s_Lot003"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_004",
            "sensor_cal_offset_hyperlocaldarkstore",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            172,
            5,
            1.6,
            84.7,
            "ColdroomEdgeBuffer_HyperlocalDarkStore_sensor_cal_offset_Lot004"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_005",
            "deadband_compress_horecakitchensupply",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            235,
            1,
            1.75,
            80.2,
            "ColdroomEdgeBuffer_HorecaKitchenSupply_deadband_compress_Lot005"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_006",
            "mqtt_qos1_spool_mandispotauction",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            48,
            2,
            1.9,
            97.0,
            "ColdroomEdgeBuffer_MandiSpotAuction_mqtt_qos1_spool_Lot006"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_007",
            "sqlite_wal_sync_pulpprocessingdiv",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            66,
            3,
            2.05,
            96.4,
            "ColdroomEdgeBuffer_PulpProcessingDiv_sqlite_wal_sync_Lot007"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_008",
            "ntp_drift_max_5s_villagecollection",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            94,
            4,
            1.0,
            93.0,
            "ColdroomEdgeBuffer_VillageCollection_ntp_drift_max_5s_Lot008"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_009",
            "sensor_cal_offset_hydrocoolingbay",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            137,
            5,
            1.15,
            89.2,
            "ColdroomEdgeBuffer_HydroCoolingBay_sensor_cal_offset_Lot009"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_010",
            "deadband_compress_controlledatmos",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            190,
            1,
            1.3,
            84.7,
            "ColdroomEdgeBuffer_ControlledAtmos_deadband_compress_Lot010"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_011",
            "mqtt_qos1_spool_citycrossdock",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            253,
            2,
            1.45,
            80.2,
            "ColdroomEdgeBuffer_CityCrossDock_mqtt_qos1_spool_Lot011"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_012",
            "sqlite_wal_sync_kiranamorningdrop",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            66,
            3,
            1.6,
            97.0,
            "ColdroomEdgeBuffer_KiranaMorningDrop_sqlite_wal_sync_Lot012"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_013",
            "ntp_drift_max_5s_directharvestbox",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            84,
            4,
            1.75,
            96.4,
            "ColdroomEdgeBuffer_DirectHarvestBox_ntp_drift_max_5s_Lot013"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_014",
            "sensor_cal_offset_exportphytolane",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            112,
            5,
            1.9,
            93.0,
            "ColdroomEdgeBuffer_ExportPhytoLane_sensor_cal_offset_Lot014"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_015",
            "deadband_compress_foodbankrecovery",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            155,
            1,
            2.05,
            89.2,
            "ColdroomEdgeBuffer_FoodBankRecovery_deadband_compress_Lot015"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_016",
            "mqtt_qos1_spool_fpoaggregation",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            208,
            2,
            1.0,
            84.7,
            "ColdroomEdgeBuffer_FpoAggregation_mqtt_qos1_spool_Lot016"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_017",
            "sqlite_wal_sync_packhouseline",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            271,
            3,
            1.15,
            80.2,
            "ColdroomEdgeBuffer_PackhouseLine_sqlite_wal_sync_Lot017"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_018",
            "ntp_drift_max_5s_reefertrunkline",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            84,
            4,
            1.3,
            97.0,
            "ColdroomEdgeBuffer_ReeferTrunkLine_ntp_drift_max_5s_Lot018"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_019",
            "sensor_cal_offset_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            45,
            5,
            1.45,
            96.4,
            "ColdroomEdgeBuffer_HyperlocalDarkStore_sensor_cal_offset_Lot019"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_020",
            "deadband_compress_horecakitchensupply",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            73,
            1,
            1.6,
            93.0,
            "ColdroomEdgeBuffer_HorecaKitchenSupply_deadband_compress_Lot020"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_021",
            "mqtt_qos1_spool_mandispotauction",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            116,
            2,
            1.75,
            89.2,
            "ColdroomEdgeBuffer_MandiSpotAuction_mqtt_qos1_spool_Lot021"
        ));
        return rows;
    }

    private static List<ColdroomEdgeBufferControlSpec> loadSortingStageSpecs() {
        List<ColdroomEdgeBufferControlSpec> rows = new ArrayList<>(22);
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_022",
            "sqlite_wal_sync_hyperlocaldarkstore",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "TableGrapes_ColdroomEdgeBuffer",
            229,
            3,
            1.9,
            81.4,
            "ColdroomEdgeBuffer_HyperlocalDarkStore_sqlite_wal_sync_Lot022"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_023",
            "ntp_drift_max_5s_horecakitchensupply",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "HighOilGroundnut_ColdroomEdgeBuffer",
            42,
            4,
            2.05,
            93.2,
            "ColdroomEdgeBuffer_HorecaKitchenSupply_ntp_drift_max_5s_Lot023"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_024",
            "sensor_cal_offset_mandispotauction",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "LeafyGreens_ColdroomEdgeBuffer",
            60,
            5,
            1.0,
            97.0,
            "ColdroomEdgeBuffer_MandiSpotAuction_sensor_cal_offset_Lot024"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_025",
            "deadband_compress_pulpprocessingdiv",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "BasmatiPaddy_ColdroomEdgeBuffer",
            88,
            1,
            1.15,
            94.2,
            "ColdroomEdgeBuffer_PulpProcessingDiv_deadband_compress_Lot025"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_026",
            "mqtt_qos1_spool_villagecollection",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "ExoticBerries_ColdroomEdgeBuffer",
            131,
            2,
            1.3,
            90.4,
            "ColdroomEdgeBuffer_VillageCollection_mqtt_qos1_spool_Lot026"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_027",
            "sqlite_wal_sync_hydrocoolingbay",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "TableGrapes_ColdroomEdgeBuffer",
            184,
            3,
            1.45,
            85.9,
            "ColdroomEdgeBuffer_HydroCoolingBay_sqlite_wal_sync_Lot027"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_028",
            "ntp_drift_max_5s_controlledatmos",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "HighOilGroundnut_ColdroomEdgeBuffer",
            247,
            4,
            1.6,
            81.4,
            "ColdroomEdgeBuffer_ControlledAtmos_ntp_drift_max_5s_Lot028"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_029",
            "sensor_cal_offset_citycrossdock",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "LeafyGreens_ColdroomEdgeBuffer",
            60,
            5,
            1.75,
            93.2,
            "ColdroomEdgeBuffer_CityCrossDock_sensor_cal_offset_Lot029"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_030",
            "deadband_compress_kiranamorningdrop",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "BasmatiPaddy_ColdroomEdgeBuffer",
            78,
            1,
            1.9,
            97.0,
            "ColdroomEdgeBuffer_KiranaMorningDrop_deadband_compress_Lot030"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_031",
            "mqtt_qos1_spool_directharvestbox",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "ExoticBerries_ColdroomEdgeBuffer",
            106,
            2,
            2.05,
            94.2,
            "ColdroomEdgeBuffer_DirectHarvestBox_mqtt_qos1_spool_Lot031"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_032",
            "sqlite_wal_sync_exportphytolane",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "TableGrapes_ColdroomEdgeBuffer",
            149,
            3,
            1.0,
            90.4,
            "ColdroomEdgeBuffer_ExportPhytoLane_sqlite_wal_sync_Lot032"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_033",
            "ntp_drift_max_5s_foodbankrecovery",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "HighOilGroundnut_ColdroomEdgeBuffer",
            202,
            4,
            1.15,
            85.9,
            "ColdroomEdgeBuffer_FoodBankRecovery_ntp_drift_max_5s_Lot033"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_034",
            "sensor_cal_offset_fpoaggregation",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "LeafyGreens_ColdroomEdgeBuffer",
            265,
            5,
            1.3,
            81.4,
            "ColdroomEdgeBuffer_FpoAggregation_sensor_cal_offset_Lot034"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_035",
            "deadband_compress_packhouseline",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "BasmatiPaddy_ColdroomEdgeBuffer",
            78,
            1,
            1.45,
            93.2,
            "ColdroomEdgeBuffer_PackhouseLine_deadband_compress_Lot035"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_036",
            "mqtt_qos1_spool_reefertrunkline",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "ExoticBerries_ColdroomEdgeBuffer",
            96,
            2,
            1.6,
            97.0,
            "ColdroomEdgeBuffer_ReeferTrunkLine_mqtt_qos1_spool_Lot036"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_037",
            "sqlite_wal_sync_hyperlocaldarkstore",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "TableGrapes_ColdroomEdgeBuffer",
            124,
            3,
            1.75,
            94.2,
            "ColdroomEdgeBuffer_HyperlocalDarkStore_sqlite_wal_sync_Lot037"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_038",
            "ntp_drift_max_5s_horecakitchensupply",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "HighOilGroundnut_ColdroomEdgeBuffer",
            110,
            4,
            1.9,
            90.4,
            "ColdroomEdgeBuffer_HorecaKitchenSupply_ntp_drift_max_5s_Lot038"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_039",
            "sensor_cal_offset_mandispotauction",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "LeafyGreens_ColdroomEdgeBuffer",
            163,
            5,
            2.05,
            85.9,
            "ColdroomEdgeBuffer_MandiSpotAuction_sensor_cal_offset_Lot039"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_040",
            "deadband_compress_pulpprocessingdiv",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "BasmatiPaddy_ColdroomEdgeBuffer",
            226,
            1,
            1.0,
            81.4,
            "ColdroomEdgeBuffer_PulpProcessingDiv_deadband_compress_Lot040"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_041",
            "mqtt_qos1_spool_villagecollection",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "ExoticBerries_ColdroomEdgeBuffer",
            39,
            2,
            1.15,
            93.2,
            "ColdroomEdgeBuffer_VillageCollection_mqtt_qos1_spool_Lot041"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_042",
            "sqlite_wal_sync_hydrocoolingbay",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "TableGrapes_ColdroomEdgeBuffer",
            57,
            3,
            1.3,
            97.0,
            "ColdroomEdgeBuffer_HydroCoolingBay_sqlite_wal_sync_Lot042"
        ));
        return rows;
    }

    private static List<ColdroomEdgeBufferControlSpec> loadColdTransitStageSpecs() {
        List<ColdroomEdgeBufferControlSpec> rows = new ArrayList<>(22);
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_043",
            "ntp_drift_max_5s_pulpprocessingdiv",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            125,
            4,
            1.45,
            91.6,
            "ColdroomEdgeBuffer_PulpProcessingDiv_ntp_drift_max_5s_Lot043"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_044",
            "sensor_cal_offset_villagecollection",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            178,
            5,
            1.6,
            87.1,
            "ColdroomEdgeBuffer_VillageCollection_sensor_cal_offset_Lot044"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_045",
            "deadband_compress_hydrocoolingbay",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            241,
            1,
            1.75,
            82.6,
            "ColdroomEdgeBuffer_HydroCoolingBay_deadband_compress_Lot045"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_046",
            "mqtt_qos1_spool_controlledatmos",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            54,
            2,
            1.9,
            94.4,
            "ColdroomEdgeBuffer_ControlledAtmos_mqtt_qos1_spool_Lot046"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_047",
            "sqlite_wal_sync_citycrossdock",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            72,
            3,
            2.05,
            91.6,
            "ColdroomEdgeBuffer_CityCrossDock_sqlite_wal_sync_Lot047"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_048",
            "ntp_drift_max_5s_kiranamorningdrop",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            100,
            4,
            1.0,
            95.4,
            "ColdroomEdgeBuffer_KiranaMorningDrop_ntp_drift_max_5s_Lot048"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_049",
            "sensor_cal_offset_directharvestbox",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            143,
            5,
            1.15,
            91.6,
            "ColdroomEdgeBuffer_DirectHarvestBox_sensor_cal_offset_Lot049"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_050",
            "deadband_compress_exportphytolane",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            196,
            1,
            1.3,
            87.1,
            "ColdroomEdgeBuffer_ExportPhytoLane_deadband_compress_Lot050"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_051",
            "mqtt_qos1_spool_foodbankrecovery",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            259,
            2,
            1.45,
            82.6,
            "ColdroomEdgeBuffer_FoodBankRecovery_mqtt_qos1_spool_Lot051"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_052",
            "sqlite_wal_sync_fpoaggregation",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            72,
            3,
            1.6,
            94.4,
            "ColdroomEdgeBuffer_FpoAggregation_sqlite_wal_sync_Lot052"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_053",
            "ntp_drift_max_5s_packhouseline",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            90,
            4,
            1.75,
            91.6,
            "ColdroomEdgeBuffer_PackhouseLine_ntp_drift_max_5s_Lot053"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_054",
            "sensor_cal_offset_reefertrunkline",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            118,
            5,
            1.9,
            95.4,
            "ColdroomEdgeBuffer_ReeferTrunkLine_sensor_cal_offset_Lot054"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_055",
            "deadband_compress_hyperlocaldarkstore",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            161,
            1,
            2.05,
            91.6,
            "ColdroomEdgeBuffer_HyperlocalDarkStore_deadband_compress_Lot055"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_056",
            "mqtt_qos1_spool_horecakitchensupply",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            214,
            2,
            1.0,
            87.1,
            "ColdroomEdgeBuffer_HorecaKitchenSupply_mqtt_qos1_spool_Lot056"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_057",
            "sqlite_wal_sync_mandispotauction",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            220,
            3,
            1.15,
            82.6,
            "ColdroomEdgeBuffer_MandiSpotAuction_sqlite_wal_sync_Lot057"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_058",
            "ntp_drift_max_5s_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            33,
            4,
            1.3,
            94.4,
            "ColdroomEdgeBuffer_PulpProcessingDiv_ntp_drift_max_5s_Lot058"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_059",
            "sensor_cal_offset_villagecollection",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            51,
            5,
            1.45,
            91.6,
            "ColdroomEdgeBuffer_VillageCollection_sensor_cal_offset_Lot059"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_060",
            "deadband_compress_hydrocoolingbay",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            79,
            1,
            1.6,
            95.4,
            "ColdroomEdgeBuffer_HydroCoolingBay_deadband_compress_Lot060"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_061",
            "mqtt_qos1_spool_controlledatmos",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            122,
            2,
            1.75,
            91.6,
            "ColdroomEdgeBuffer_ControlledAtmos_mqtt_qos1_spool_Lot061"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_062",
            "sqlite_wal_sync_citycrossdock",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            175,
            3,
            1.9,
            87.1,
            "ColdroomEdgeBuffer_CityCrossDock_sqlite_wal_sync_Lot062"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_063",
            "ntp_drift_max_5s_kiranamorningdrop",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            238,
            4,
            2.05,
            82.6,
            "ColdroomEdgeBuffer_KiranaMorningDrop_ntp_drift_max_5s_Lot063"
        ));
        return rows;
    }

    private static List<ColdroomEdgeBufferControlSpec> loadDarkStoreStageSpecs() {
        List<ColdroomEdgeBufferControlSpec> rows = new ArrayList<>(22);
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_064",
            "sensor_cal_offset_controlledatmos",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "BasmatiPaddy_ColdroomEdgeBuffer",
            66,
            5,
            1.0,
            92.8,
            "ColdroomEdgeBuffer_ControlledAtmos_sensor_cal_offset_Lot064"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_065",
            "deadband_compress_citycrossdock",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "ExoticBerries_ColdroomEdgeBuffer",
            94,
            1,
            1.15,
            89.4,
            "ColdroomEdgeBuffer_CityCrossDock_deadband_compress_Lot065"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_066",
            "mqtt_qos1_spool_kiranamorningdrop",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "TableGrapes_ColdroomEdgeBuffer",
            137,
            2,
            1.3,
            92.8,
            "ColdroomEdgeBuffer_KiranaMorningDrop_mqtt_qos1_spool_Lot066"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_067",
            "sqlite_wal_sync_directharvestbox",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "HighOilGroundnut_ColdroomEdgeBuffer",
            190,
            3,
            1.45,
            88.3,
            "ColdroomEdgeBuffer_DirectHarvestBox_sqlite_wal_sync_Lot067"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_068",
            "ntp_drift_max_5s_exportphytolane",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "LeafyGreens_ColdroomEdgeBuffer",
            253,
            4,
            1.6,
            83.8,
            "ColdroomEdgeBuffer_ExportPhytoLane_ntp_drift_max_5s_Lot068"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_069",
            "sensor_cal_offset_foodbankrecovery",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "BasmatiPaddy_ColdroomEdgeBuffer",
            66,
            5,
            1.75,
            95.6,
            "ColdroomEdgeBuffer_FoodBankRecovery_sensor_cal_offset_Lot069"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_070",
            "deadband_compress_fpoaggregation",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "ExoticBerries_ColdroomEdgeBuffer",
            84,
            1,
            1.9,
            92.8,
            "ColdroomEdgeBuffer_FpoAggregation_deadband_compress_Lot070"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_071",
            "mqtt_qos1_spool_packhouseline",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "TableGrapes_ColdroomEdgeBuffer",
            112,
            2,
            2.05,
            89.4,
            "ColdroomEdgeBuffer_PackhouseLine_mqtt_qos1_spool_Lot071"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_072",
            "sqlite_wal_sync_reefertrunkline",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "HighOilGroundnut_ColdroomEdgeBuffer",
            155,
            3,
            1.0,
            92.8,
            "ColdroomEdgeBuffer_ReeferTrunkLine_sqlite_wal_sync_Lot072"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_073",
            "ntp_drift_max_5s_hyperlocaldarkstore",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "LeafyGreens_ColdroomEdgeBuffer",
            208,
            4,
            1.15,
            88.3,
            "ColdroomEdgeBuffer_HyperlocalDarkStore_ntp_drift_max_5s_Lot073"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_074",
            "sensor_cal_offset_horecakitchensupply",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "BasmatiPaddy_ColdroomEdgeBuffer",
            271,
            5,
            1.3,
            83.8,
            "ColdroomEdgeBuffer_HorecaKitchenSupply_sensor_cal_offset_Lot074"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_075",
            "deadband_compress_mandispotauction",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "ExoticBerries_ColdroomEdgeBuffer",
            84,
            1,
            1.45,
            95.6,
            "ColdroomEdgeBuffer_MandiSpotAuction_deadband_compress_Lot075"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_076",
            "mqtt_qos1_spool_pulpprocessingdiv",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "TableGrapes_ColdroomEdgeBuffer",
            45,
            2,
            1.6,
            92.8,
            "ColdroomEdgeBuffer_PulpProcessingDiv_mqtt_qos1_spool_Lot076"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_077",
            "sqlite_wal_sync_villagecollection",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "HighOilGroundnut_ColdroomEdgeBuffer",
            73,
            3,
            1.75,
            89.4,
            "ColdroomEdgeBuffer_VillageCollection_sqlite_wal_sync_Lot077"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_078",
            "ntp_drift_max_5s_hydrocoolingbay",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "LeafyGreens_ColdroomEdgeBuffer",
            116,
            4,
            1.9,
            92.8,
            "ColdroomEdgeBuffer_HydroCoolingBay_ntp_drift_max_5s_Lot078"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_079",
            "sensor_cal_offset_controlledatmos",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "BasmatiPaddy_ColdroomEdgeBuffer",
            169,
            5,
            2.05,
            88.3,
            "ColdroomEdgeBuffer_ControlledAtmos_sensor_cal_offset_Lot079"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_080",
            "deadband_compress_citycrossdock",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "ExoticBerries_ColdroomEdgeBuffer",
            232,
            1,
            1.0,
            83.8,
            "ColdroomEdgeBuffer_CityCrossDock_deadband_compress_Lot080"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_081",
            "mqtt_qos1_spool_kiranamorningdrop",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "TableGrapes_ColdroomEdgeBuffer",
            45,
            2,
            1.15,
            95.6,
            "ColdroomEdgeBuffer_KiranaMorningDrop_mqtt_qos1_spool_Lot081"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_082",
            "sqlite_wal_sync_directharvestbox",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "HighOilGroundnut_ColdroomEdgeBuffer",
            63,
            3,
            1.3,
            92.8,
            "ColdroomEdgeBuffer_DirectHarvestBox_sqlite_wal_sync_Lot082"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_083",
            "ntp_drift_max_5s_exportphytolane",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "LeafyGreens_ColdroomEdgeBuffer",
            91,
            4,
            1.45,
            89.4,
            "ColdroomEdgeBuffer_ExportPhytoLane_ntp_drift_max_5s_Lot083"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_084",
            "sensor_cal_offset_foodbankrecovery",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "BasmatiPaddy_ColdroomEdgeBuffer",
            134,
            5,
            1.6,
            92.8,
            "ColdroomEdgeBuffer_FoodBankRecovery_sensor_cal_offset_Lot084"
        ));
        return rows;
    }

    private static List<ColdroomEdgeBufferControlSpec> loadSettlementStageSpecs() {
        List<ColdroomEdgeBufferControlSpec> rows = new ArrayList<>(22);
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_085",
            "deadband_compress_directharvestbox",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            247,
            1,
            1.75,
            85.0,
            "ColdroomEdgeBuffer_DirectHarvestBox_deadband_compress_Lot085"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_086",
            "mqtt_qos1_spool_exportphytolane",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            60,
            2,
            1.9,
            96.8,
            "ColdroomEdgeBuffer_ExportPhytoLane_mqtt_qos1_spool_Lot086"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_087",
            "sqlite_wal_sync_foodbankrecovery",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            78,
            3,
            2.05,
            94.0,
            "ColdroomEdgeBuffer_FoodBankRecovery_sqlite_wal_sync_Lot087"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_088",
            "ntp_drift_max_5s_fpoaggregation",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            106,
            4,
            1.0,
            90.6,
            "ColdroomEdgeBuffer_FpoAggregation_ntp_drift_max_5s_Lot088"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_089",
            "sensor_cal_offset_packhouseline",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            149,
            5,
            1.15,
            86.8,
            "ColdroomEdgeBuffer_PackhouseLine_sensor_cal_offset_Lot089"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_090",
            "deadband_compress_reefertrunkline",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            202,
            1,
            1.3,
            89.5,
            "ColdroomEdgeBuffer_ReeferTrunkLine_deadband_compress_Lot090"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_091",
            "mqtt_qos1_spool_hyperlocaldarkstore",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            265,
            2,
            1.45,
            85.0,
            "ColdroomEdgeBuffer_HyperlocalDarkStore_mqtt_qos1_spool_Lot091"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_092",
            "sqlite_wal_sync_horecakitchensupply",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            78,
            3,
            1.6,
            96.8,
            "ColdroomEdgeBuffer_HorecaKitchenSupply_sqlite_wal_sync_Lot092"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_093",
            "ntp_drift_max_5s_mandispotauction",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            96,
            4,
            1.75,
            94.0,
            "ColdroomEdgeBuffer_MandiSpotAuction_ntp_drift_max_5s_Lot093"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_094",
            "sensor_cal_offset_pulpprocessingdiv",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            124,
            5,
            1.9,
            90.6,
            "ColdroomEdgeBuffer_PulpProcessingDiv_sensor_cal_offset_Lot094"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_095",
            "deadband_compress_villagecollection",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            110,
            1,
            2.05,
            86.8,
            "ColdroomEdgeBuffer_VillageCollection_deadband_compress_Lot095"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_096",
            "mqtt_qos1_spool_hydrocoolingbay",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            163,
            2,
            1.0,
            89.5,
            "ColdroomEdgeBuffer_HydroCoolingBay_mqtt_qos1_spool_Lot096"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_097",
            "sqlite_wal_sync_controlledatmos",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            226,
            3,
            1.15,
            85.0,
            "ColdroomEdgeBuffer_ControlledAtmos_sqlite_wal_sync_Lot097"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_098",
            "ntp_drift_max_5s_citycrossdock",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            39,
            4,
            1.3,
            96.8,
            "ColdroomEdgeBuffer_CityCrossDock_ntp_drift_max_5s_Lot098"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_099",
            "sensor_cal_offset_kiranamorningdrop",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            57,
            5,
            1.45,
            94.0,
            "ColdroomEdgeBuffer_KiranaMorningDrop_sensor_cal_offset_Lot099"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_100",
            "deadband_compress_directharvestbox",
            "UPI_T1_SETTLE_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            85,
            1,
            1.6,
            90.6,
            "ColdroomEdgeBuffer_DirectHarvestBox_deadband_compress_Lot100"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_mqtt_qos1_spool_101",
            "mqtt_qos1_spool_exportphytolane",
            "IOT_LORA_POLL_COLDROOMEDGEBUFFER",
            "SpiceCardamom_ColdroomEdgeBuffer",
            128,
            2,
            1.75,
            86.8,
            "ColdroomEdgeBuffer_ExportPhytoLane_mqtt_qos1_spool_Lot101"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sqlite_wal_sync_102",
            "sqlite_wal_sync_foodbankrecovery",
            "VRP_MILK_RUN_COLDROOMEDGEBUFFER",
            "CitrusOrchards_ColdroomEdgeBuffer",
            181,
            3,
            1.9,
            89.5,
            "ColdroomEdgeBuffer_FoodBankRecovery_sqlite_wal_sync_Lot102"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_ntp_drift_max_5s_103",
            "ntp_drift_max_5s_fpoaggregation",
            "COA_MRL_ASSAY_COLDROOMEDGEBUFFER",
            "A2DairyColdChain_ColdroomEdgeBuffer",
            244,
            4,
            2.05,
            85.0,
            "ColdroomEdgeBuffer_FpoAggregation_ntp_drift_max_5s_Lot103"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_sensor_cal_offset_104",
            "sensor_cal_offset_packhouseline",
            "COLD_CHAIN_2_4C_COLDROOMEDGEBUFFER",
            "SolanaceousVeg_ColdroomEdgeBuffer",
            57,
            5,
            1.0,
            96.8,
            "ColdroomEdgeBuffer_PackhouseLine_sensor_cal_offset_Lot104"
        ));
        rows.add(new ColdroomEdgeBufferControlSpec(
            "ac_coldroom_edge_buffer_deadband_compress_105",
            "deadband_compress_reefertrunkline",
            "FEFO_LOT_LOCK_COLDROOMEDGEBUFFER",
            "DurumWheat_ColdroomEdgeBuffer",
            75,
            1,
            1.15,
            94.0,
            "ColdroomEdgeBuffer_ReeferTrunkLine_deadband_compress_Lot105"
        ));
        return rows;
    }

    public double computeColdroomEdgeBufferMqttQos1SpoolYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ColdroomEdgeBuffer.mqtt_qos1_spool");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeColdroomEdgeBufferSqliteWalSyncYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ColdroomEdgeBuffer.sqlite_wal_sync");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeColdroomEdgeBufferNtpDriftMax5sYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ColdroomEdgeBuffer.ntp_drift_max_5s");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeColdroomEdgeBufferSensorCalOffsetYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ColdroomEdgeBuffer.sensor_cal_offset");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeColdroomEdgeBufferDeadbandCompressYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ColdroomEdgeBuffer.deadband_compress");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
