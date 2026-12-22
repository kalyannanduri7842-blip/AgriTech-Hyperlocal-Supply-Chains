package com.agriconnect.supplychain.agritelemetry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class WeighbridgeBtSyncChainEngine {

    public record WeighbridgeBtSyncControlSpec(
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

    public record WeighbridgeBtSyncComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<WeighbridgeBtSyncControlSpec> exceptionsFound
    ) {}

    private final Map<String, WeighbridgeBtSyncControlSpec> specLedger = new LinkedHashMap<>();

    public WeighbridgeBtSyncChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<WeighbridgeBtSyncControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public WeighbridgeBtSyncComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<WeighbridgeBtSyncControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new WeighbridgeBtSyncComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<WeighbridgeBtSyncControlSpec> loadHarvestStageSpecs() {
        List<WeighbridgeBtSyncControlSpec> rows = new ArrayList<>(22);
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_001",
            "rs232_checksum_fpoaggregation",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            48,
            2,
            1.15,
            96.4,
            "WeighbridgeBtSync_FpoAggregation_rs232_checksum_Lot001"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_002",
            "tare_gross_zero_packhouseline",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            76,
            3,
            1.3,
            93.0,
            "WeighbridgeBtSync_PackhouseLine_tare_gross_zero_Lot002"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_003",
            "tamper_seal_hash_reefertrunkline",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            119,
            4,
            1.45,
            89.2,
            "WeighbridgeBtSync_ReeferTrunkLine_tamper_seal_hash_Lot003"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_004",
            "photo_cam_capture_hyperlocaldarkstore",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            172,
            5,
            1.6,
            84.7,
            "WeighbridgeBtSync_HyperlocalDarkStore_photo_cam_capture_Lot004"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_005",
            "manual_edit_lock_horecakitchensupply",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            235,
            1,
            1.75,
            80.2,
            "WeighbridgeBtSync_HorecaKitchenSupply_manual_edit_lock_Lot005"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_006",
            "rs232_checksum_mandispotauction",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            48,
            2,
            1.9,
            97.0,
            "WeighbridgeBtSync_MandiSpotAuction_rs232_checksum_Lot006"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_007",
            "tare_gross_zero_pulpprocessingdiv",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            66,
            3,
            2.05,
            96.4,
            "WeighbridgeBtSync_PulpProcessingDiv_tare_gross_zero_Lot007"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_008",
            "tamper_seal_hash_villagecollection",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            94,
            4,
            1.0,
            93.0,
            "WeighbridgeBtSync_VillageCollection_tamper_seal_hash_Lot008"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_009",
            "photo_cam_capture_hydrocoolingbay",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            137,
            5,
            1.15,
            89.2,
            "WeighbridgeBtSync_HydroCoolingBay_photo_cam_capture_Lot009"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_010",
            "manual_edit_lock_controlledatmos",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            190,
            1,
            1.3,
            84.7,
            "WeighbridgeBtSync_ControlledAtmos_manual_edit_lock_Lot010"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_011",
            "rs232_checksum_citycrossdock",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            253,
            2,
            1.45,
            80.2,
            "WeighbridgeBtSync_CityCrossDock_rs232_checksum_Lot011"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_012",
            "tare_gross_zero_kiranamorningdrop",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            66,
            3,
            1.6,
            97.0,
            "WeighbridgeBtSync_KiranaMorningDrop_tare_gross_zero_Lot012"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_013",
            "tamper_seal_hash_directharvestbox",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            84,
            4,
            1.75,
            96.4,
            "WeighbridgeBtSync_DirectHarvestBox_tamper_seal_hash_Lot013"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_014",
            "photo_cam_capture_exportphytolane",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            112,
            5,
            1.9,
            93.0,
            "WeighbridgeBtSync_ExportPhytoLane_photo_cam_capture_Lot014"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_015",
            "manual_edit_lock_foodbankrecovery",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            155,
            1,
            2.05,
            89.2,
            "WeighbridgeBtSync_FoodBankRecovery_manual_edit_lock_Lot015"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_016",
            "rs232_checksum_fpoaggregation",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            208,
            2,
            1.0,
            84.7,
            "WeighbridgeBtSync_FpoAggregation_rs232_checksum_Lot016"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_017",
            "tare_gross_zero_packhouseline",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            271,
            3,
            1.15,
            80.2,
            "WeighbridgeBtSync_PackhouseLine_tare_gross_zero_Lot017"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_018",
            "tamper_seal_hash_reefertrunkline",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            84,
            4,
            1.3,
            97.0,
            "WeighbridgeBtSync_ReeferTrunkLine_tamper_seal_hash_Lot018"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_019",
            "photo_cam_capture_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            45,
            5,
            1.45,
            96.4,
            "WeighbridgeBtSync_HyperlocalDarkStore_photo_cam_capture_Lot019"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_020",
            "manual_edit_lock_horecakitchensupply",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            73,
            1,
            1.6,
            93.0,
            "WeighbridgeBtSync_HorecaKitchenSupply_manual_edit_lock_Lot020"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_021",
            "rs232_checksum_mandispotauction",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            116,
            2,
            1.75,
            89.2,
            "WeighbridgeBtSync_MandiSpotAuction_rs232_checksum_Lot021"
        ));
        return rows;
    }

    private static List<WeighbridgeBtSyncControlSpec> loadSortingStageSpecs() {
        List<WeighbridgeBtSyncControlSpec> rows = new ArrayList<>(22);
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_022",
            "tare_gross_zero_hyperlocaldarkstore",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "TableGrapes_WeighbridgeBtSync",
            229,
            3,
            1.9,
            81.4,
            "WeighbridgeBtSync_HyperlocalDarkStore_tare_gross_zero_Lot022"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_023",
            "tamper_seal_hash_horecakitchensupply",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "HighOilGroundnut_WeighbridgeBtSync",
            42,
            4,
            2.05,
            93.2,
            "WeighbridgeBtSync_HorecaKitchenSupply_tamper_seal_hash_Lot023"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_024",
            "photo_cam_capture_mandispotauction",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "LeafyGreens_WeighbridgeBtSync",
            60,
            5,
            1.0,
            97.0,
            "WeighbridgeBtSync_MandiSpotAuction_photo_cam_capture_Lot024"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_025",
            "manual_edit_lock_pulpprocessingdiv",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "BasmatiPaddy_WeighbridgeBtSync",
            88,
            1,
            1.15,
            94.2,
            "WeighbridgeBtSync_PulpProcessingDiv_manual_edit_lock_Lot025"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_026",
            "rs232_checksum_villagecollection",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "ExoticBerries_WeighbridgeBtSync",
            131,
            2,
            1.3,
            90.4,
            "WeighbridgeBtSync_VillageCollection_rs232_checksum_Lot026"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_027",
            "tare_gross_zero_hydrocoolingbay",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "TableGrapes_WeighbridgeBtSync",
            184,
            3,
            1.45,
            85.9,
            "WeighbridgeBtSync_HydroCoolingBay_tare_gross_zero_Lot027"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_028",
            "tamper_seal_hash_controlledatmos",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "HighOilGroundnut_WeighbridgeBtSync",
            247,
            4,
            1.6,
            81.4,
            "WeighbridgeBtSync_ControlledAtmos_tamper_seal_hash_Lot028"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_029",
            "photo_cam_capture_citycrossdock",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "LeafyGreens_WeighbridgeBtSync",
            60,
            5,
            1.75,
            93.2,
            "WeighbridgeBtSync_CityCrossDock_photo_cam_capture_Lot029"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_030",
            "manual_edit_lock_kiranamorningdrop",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "BasmatiPaddy_WeighbridgeBtSync",
            78,
            1,
            1.9,
            97.0,
            "WeighbridgeBtSync_KiranaMorningDrop_manual_edit_lock_Lot030"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_031",
            "rs232_checksum_directharvestbox",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "ExoticBerries_WeighbridgeBtSync",
            106,
            2,
            2.05,
            94.2,
            "WeighbridgeBtSync_DirectHarvestBox_rs232_checksum_Lot031"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_032",
            "tare_gross_zero_exportphytolane",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "TableGrapes_WeighbridgeBtSync",
            149,
            3,
            1.0,
            90.4,
            "WeighbridgeBtSync_ExportPhytoLane_tare_gross_zero_Lot032"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_033",
            "tamper_seal_hash_foodbankrecovery",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "HighOilGroundnut_WeighbridgeBtSync",
            202,
            4,
            1.15,
            85.9,
            "WeighbridgeBtSync_FoodBankRecovery_tamper_seal_hash_Lot033"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_034",
            "photo_cam_capture_fpoaggregation",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "LeafyGreens_WeighbridgeBtSync",
            265,
            5,
            1.3,
            81.4,
            "WeighbridgeBtSync_FpoAggregation_photo_cam_capture_Lot034"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_035",
            "manual_edit_lock_packhouseline",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "BasmatiPaddy_WeighbridgeBtSync",
            78,
            1,
            1.45,
            93.2,
            "WeighbridgeBtSync_PackhouseLine_manual_edit_lock_Lot035"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_036",
            "rs232_checksum_reefertrunkline",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "ExoticBerries_WeighbridgeBtSync",
            96,
            2,
            1.6,
            97.0,
            "WeighbridgeBtSync_ReeferTrunkLine_rs232_checksum_Lot036"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_037",
            "tare_gross_zero_hyperlocaldarkstore",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "TableGrapes_WeighbridgeBtSync",
            124,
            3,
            1.75,
            94.2,
            "WeighbridgeBtSync_HyperlocalDarkStore_tare_gross_zero_Lot037"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_038",
            "tamper_seal_hash_horecakitchensupply",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "HighOilGroundnut_WeighbridgeBtSync",
            110,
            4,
            1.9,
            90.4,
            "WeighbridgeBtSync_HorecaKitchenSupply_tamper_seal_hash_Lot038"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_039",
            "photo_cam_capture_mandispotauction",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "LeafyGreens_WeighbridgeBtSync",
            163,
            5,
            2.05,
            85.9,
            "WeighbridgeBtSync_MandiSpotAuction_photo_cam_capture_Lot039"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_040",
            "manual_edit_lock_pulpprocessingdiv",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "BasmatiPaddy_WeighbridgeBtSync",
            226,
            1,
            1.0,
            81.4,
            "WeighbridgeBtSync_PulpProcessingDiv_manual_edit_lock_Lot040"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_041",
            "rs232_checksum_villagecollection",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "ExoticBerries_WeighbridgeBtSync",
            39,
            2,
            1.15,
            93.2,
            "WeighbridgeBtSync_VillageCollection_rs232_checksum_Lot041"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_042",
            "tare_gross_zero_hydrocoolingbay",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "TableGrapes_WeighbridgeBtSync",
            57,
            3,
            1.3,
            97.0,
            "WeighbridgeBtSync_HydroCoolingBay_tare_gross_zero_Lot042"
        ));
        return rows;
    }

    private static List<WeighbridgeBtSyncControlSpec> loadColdTransitStageSpecs() {
        List<WeighbridgeBtSyncControlSpec> rows = new ArrayList<>(22);
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_043",
            "tamper_seal_hash_pulpprocessingdiv",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            125,
            4,
            1.45,
            91.6,
            "WeighbridgeBtSync_PulpProcessingDiv_tamper_seal_hash_Lot043"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_044",
            "photo_cam_capture_villagecollection",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            178,
            5,
            1.6,
            87.1,
            "WeighbridgeBtSync_VillageCollection_photo_cam_capture_Lot044"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_045",
            "manual_edit_lock_hydrocoolingbay",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            241,
            1,
            1.75,
            82.6,
            "WeighbridgeBtSync_HydroCoolingBay_manual_edit_lock_Lot045"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_046",
            "rs232_checksum_controlledatmos",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            54,
            2,
            1.9,
            94.4,
            "WeighbridgeBtSync_ControlledAtmos_rs232_checksum_Lot046"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_047",
            "tare_gross_zero_citycrossdock",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            72,
            3,
            2.05,
            91.6,
            "WeighbridgeBtSync_CityCrossDock_tare_gross_zero_Lot047"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_048",
            "tamper_seal_hash_kiranamorningdrop",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            100,
            4,
            1.0,
            95.4,
            "WeighbridgeBtSync_KiranaMorningDrop_tamper_seal_hash_Lot048"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_049",
            "photo_cam_capture_directharvestbox",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            143,
            5,
            1.15,
            91.6,
            "WeighbridgeBtSync_DirectHarvestBox_photo_cam_capture_Lot049"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_050",
            "manual_edit_lock_exportphytolane",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            196,
            1,
            1.3,
            87.1,
            "WeighbridgeBtSync_ExportPhytoLane_manual_edit_lock_Lot050"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_051",
            "rs232_checksum_foodbankrecovery",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            259,
            2,
            1.45,
            82.6,
            "WeighbridgeBtSync_FoodBankRecovery_rs232_checksum_Lot051"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_052",
            "tare_gross_zero_fpoaggregation",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            72,
            3,
            1.6,
            94.4,
            "WeighbridgeBtSync_FpoAggregation_tare_gross_zero_Lot052"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_053",
            "tamper_seal_hash_packhouseline",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            90,
            4,
            1.75,
            91.6,
            "WeighbridgeBtSync_PackhouseLine_tamper_seal_hash_Lot053"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_054",
            "photo_cam_capture_reefertrunkline",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            118,
            5,
            1.9,
            95.4,
            "WeighbridgeBtSync_ReeferTrunkLine_photo_cam_capture_Lot054"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_055",
            "manual_edit_lock_hyperlocaldarkstore",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            161,
            1,
            2.05,
            91.6,
            "WeighbridgeBtSync_HyperlocalDarkStore_manual_edit_lock_Lot055"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_056",
            "rs232_checksum_horecakitchensupply",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            214,
            2,
            1.0,
            87.1,
            "WeighbridgeBtSync_HorecaKitchenSupply_rs232_checksum_Lot056"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_057",
            "tare_gross_zero_mandispotauction",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            220,
            3,
            1.15,
            82.6,
            "WeighbridgeBtSync_MandiSpotAuction_tare_gross_zero_Lot057"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_058",
            "tamper_seal_hash_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            33,
            4,
            1.3,
            94.4,
            "WeighbridgeBtSync_PulpProcessingDiv_tamper_seal_hash_Lot058"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_059",
            "photo_cam_capture_villagecollection",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            51,
            5,
            1.45,
            91.6,
            "WeighbridgeBtSync_VillageCollection_photo_cam_capture_Lot059"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_060",
            "manual_edit_lock_hydrocoolingbay",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            79,
            1,
            1.6,
            95.4,
            "WeighbridgeBtSync_HydroCoolingBay_manual_edit_lock_Lot060"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_061",
            "rs232_checksum_controlledatmos",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            122,
            2,
            1.75,
            91.6,
            "WeighbridgeBtSync_ControlledAtmos_rs232_checksum_Lot061"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_062",
            "tare_gross_zero_citycrossdock",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            175,
            3,
            1.9,
            87.1,
            "WeighbridgeBtSync_CityCrossDock_tare_gross_zero_Lot062"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_063",
            "tamper_seal_hash_kiranamorningdrop",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            238,
            4,
            2.05,
            82.6,
            "WeighbridgeBtSync_KiranaMorningDrop_tamper_seal_hash_Lot063"
        ));
        return rows;
    }

    private static List<WeighbridgeBtSyncControlSpec> loadDarkStoreStageSpecs() {
        List<WeighbridgeBtSyncControlSpec> rows = new ArrayList<>(22);
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_064",
            "photo_cam_capture_controlledatmos",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "BasmatiPaddy_WeighbridgeBtSync",
            66,
            5,
            1.0,
            92.8,
            "WeighbridgeBtSync_ControlledAtmos_photo_cam_capture_Lot064"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_065",
            "manual_edit_lock_citycrossdock",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "ExoticBerries_WeighbridgeBtSync",
            94,
            1,
            1.15,
            89.4,
            "WeighbridgeBtSync_CityCrossDock_manual_edit_lock_Lot065"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_066",
            "rs232_checksum_kiranamorningdrop",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "TableGrapes_WeighbridgeBtSync",
            137,
            2,
            1.3,
            92.8,
            "WeighbridgeBtSync_KiranaMorningDrop_rs232_checksum_Lot066"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_067",
            "tare_gross_zero_directharvestbox",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "HighOilGroundnut_WeighbridgeBtSync",
            190,
            3,
            1.45,
            88.3,
            "WeighbridgeBtSync_DirectHarvestBox_tare_gross_zero_Lot067"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_068",
            "tamper_seal_hash_exportphytolane",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "LeafyGreens_WeighbridgeBtSync",
            253,
            4,
            1.6,
            83.8,
            "WeighbridgeBtSync_ExportPhytoLane_tamper_seal_hash_Lot068"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_069",
            "photo_cam_capture_foodbankrecovery",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "BasmatiPaddy_WeighbridgeBtSync",
            66,
            5,
            1.75,
            95.6,
            "WeighbridgeBtSync_FoodBankRecovery_photo_cam_capture_Lot069"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_070",
            "manual_edit_lock_fpoaggregation",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "ExoticBerries_WeighbridgeBtSync",
            84,
            1,
            1.9,
            92.8,
            "WeighbridgeBtSync_FpoAggregation_manual_edit_lock_Lot070"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_071",
            "rs232_checksum_packhouseline",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "TableGrapes_WeighbridgeBtSync",
            112,
            2,
            2.05,
            89.4,
            "WeighbridgeBtSync_PackhouseLine_rs232_checksum_Lot071"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_072",
            "tare_gross_zero_reefertrunkline",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "HighOilGroundnut_WeighbridgeBtSync",
            155,
            3,
            1.0,
            92.8,
            "WeighbridgeBtSync_ReeferTrunkLine_tare_gross_zero_Lot072"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_073",
            "tamper_seal_hash_hyperlocaldarkstore",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "LeafyGreens_WeighbridgeBtSync",
            208,
            4,
            1.15,
            88.3,
            "WeighbridgeBtSync_HyperlocalDarkStore_tamper_seal_hash_Lot073"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_074",
            "photo_cam_capture_horecakitchensupply",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "BasmatiPaddy_WeighbridgeBtSync",
            271,
            5,
            1.3,
            83.8,
            "WeighbridgeBtSync_HorecaKitchenSupply_photo_cam_capture_Lot074"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_075",
            "manual_edit_lock_mandispotauction",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "ExoticBerries_WeighbridgeBtSync",
            84,
            1,
            1.45,
            95.6,
            "WeighbridgeBtSync_MandiSpotAuction_manual_edit_lock_Lot075"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_076",
            "rs232_checksum_pulpprocessingdiv",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "TableGrapes_WeighbridgeBtSync",
            45,
            2,
            1.6,
            92.8,
            "WeighbridgeBtSync_PulpProcessingDiv_rs232_checksum_Lot076"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_077",
            "tare_gross_zero_villagecollection",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "HighOilGroundnut_WeighbridgeBtSync",
            73,
            3,
            1.75,
            89.4,
            "WeighbridgeBtSync_VillageCollection_tare_gross_zero_Lot077"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_078",
            "tamper_seal_hash_hydrocoolingbay",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "LeafyGreens_WeighbridgeBtSync",
            116,
            4,
            1.9,
            92.8,
            "WeighbridgeBtSync_HydroCoolingBay_tamper_seal_hash_Lot078"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_079",
            "photo_cam_capture_controlledatmos",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "BasmatiPaddy_WeighbridgeBtSync",
            169,
            5,
            2.05,
            88.3,
            "WeighbridgeBtSync_ControlledAtmos_photo_cam_capture_Lot079"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_080",
            "manual_edit_lock_citycrossdock",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "ExoticBerries_WeighbridgeBtSync",
            232,
            1,
            1.0,
            83.8,
            "WeighbridgeBtSync_CityCrossDock_manual_edit_lock_Lot080"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_081",
            "rs232_checksum_kiranamorningdrop",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "TableGrapes_WeighbridgeBtSync",
            45,
            2,
            1.15,
            95.6,
            "WeighbridgeBtSync_KiranaMorningDrop_rs232_checksum_Lot081"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_082",
            "tare_gross_zero_directharvestbox",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "HighOilGroundnut_WeighbridgeBtSync",
            63,
            3,
            1.3,
            92.8,
            "WeighbridgeBtSync_DirectHarvestBox_tare_gross_zero_Lot082"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_083",
            "tamper_seal_hash_exportphytolane",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "LeafyGreens_WeighbridgeBtSync",
            91,
            4,
            1.45,
            89.4,
            "WeighbridgeBtSync_ExportPhytoLane_tamper_seal_hash_Lot083"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_084",
            "photo_cam_capture_foodbankrecovery",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "BasmatiPaddy_WeighbridgeBtSync",
            134,
            5,
            1.6,
            92.8,
            "WeighbridgeBtSync_FoodBankRecovery_photo_cam_capture_Lot084"
        ));
        return rows;
    }

    private static List<WeighbridgeBtSyncControlSpec> loadSettlementStageSpecs() {
        List<WeighbridgeBtSyncControlSpec> rows = new ArrayList<>(22);
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_085",
            "manual_edit_lock_directharvestbox",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            247,
            1,
            1.75,
            85.0,
            "WeighbridgeBtSync_DirectHarvestBox_manual_edit_lock_Lot085"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_086",
            "rs232_checksum_exportphytolane",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            60,
            2,
            1.9,
            96.8,
            "WeighbridgeBtSync_ExportPhytoLane_rs232_checksum_Lot086"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_087",
            "tare_gross_zero_foodbankrecovery",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            78,
            3,
            2.05,
            94.0,
            "WeighbridgeBtSync_FoodBankRecovery_tare_gross_zero_Lot087"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_088",
            "tamper_seal_hash_fpoaggregation",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            106,
            4,
            1.0,
            90.6,
            "WeighbridgeBtSync_FpoAggregation_tamper_seal_hash_Lot088"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_089",
            "photo_cam_capture_packhouseline",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            149,
            5,
            1.15,
            86.8,
            "WeighbridgeBtSync_PackhouseLine_photo_cam_capture_Lot089"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_090",
            "manual_edit_lock_reefertrunkline",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            202,
            1,
            1.3,
            89.5,
            "WeighbridgeBtSync_ReeferTrunkLine_manual_edit_lock_Lot090"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_091",
            "rs232_checksum_hyperlocaldarkstore",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            265,
            2,
            1.45,
            85.0,
            "WeighbridgeBtSync_HyperlocalDarkStore_rs232_checksum_Lot091"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_092",
            "tare_gross_zero_horecakitchensupply",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            78,
            3,
            1.6,
            96.8,
            "WeighbridgeBtSync_HorecaKitchenSupply_tare_gross_zero_Lot092"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_093",
            "tamper_seal_hash_mandispotauction",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            96,
            4,
            1.75,
            94.0,
            "WeighbridgeBtSync_MandiSpotAuction_tamper_seal_hash_Lot093"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_094",
            "photo_cam_capture_pulpprocessingdiv",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            124,
            5,
            1.9,
            90.6,
            "WeighbridgeBtSync_PulpProcessingDiv_photo_cam_capture_Lot094"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_095",
            "manual_edit_lock_villagecollection",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            110,
            1,
            2.05,
            86.8,
            "WeighbridgeBtSync_VillageCollection_manual_edit_lock_Lot095"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_096",
            "rs232_checksum_hydrocoolingbay",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            163,
            2,
            1.0,
            89.5,
            "WeighbridgeBtSync_HydroCoolingBay_rs232_checksum_Lot096"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_097",
            "tare_gross_zero_controlledatmos",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            226,
            3,
            1.15,
            85.0,
            "WeighbridgeBtSync_ControlledAtmos_tare_gross_zero_Lot097"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_098",
            "tamper_seal_hash_citycrossdock",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            39,
            4,
            1.3,
            96.8,
            "WeighbridgeBtSync_CityCrossDock_tamper_seal_hash_Lot098"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_099",
            "photo_cam_capture_kiranamorningdrop",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            57,
            5,
            1.45,
            94.0,
            "WeighbridgeBtSync_KiranaMorningDrop_photo_cam_capture_Lot099"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_100",
            "manual_edit_lock_directharvestbox",
            "UPI_T1_SETTLE_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            85,
            1,
            1.6,
            90.6,
            "WeighbridgeBtSync_DirectHarvestBox_manual_edit_lock_Lot100"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_rs232_checksum_101",
            "rs232_checksum_exportphytolane",
            "IOT_LORA_POLL_WEIGHBRIDGEBTSYNC",
            "SpiceCardamom_WeighbridgeBtSync",
            128,
            2,
            1.75,
            86.8,
            "WeighbridgeBtSync_ExportPhytoLane_rs232_checksum_Lot101"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tare_gross_zero_102",
            "tare_gross_zero_foodbankrecovery",
            "VRP_MILK_RUN_WEIGHBRIDGEBTSYNC",
            "CitrusOrchards_WeighbridgeBtSync",
            181,
            3,
            1.9,
            89.5,
            "WeighbridgeBtSync_FoodBankRecovery_tare_gross_zero_Lot102"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_tamper_seal_hash_103",
            "tamper_seal_hash_fpoaggregation",
            "COA_MRL_ASSAY_WEIGHBRIDGEBTSYNC",
            "A2DairyColdChain_WeighbridgeBtSync",
            244,
            4,
            2.05,
            85.0,
            "WeighbridgeBtSync_FpoAggregation_tamper_seal_hash_Lot103"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_photo_cam_capture_104",
            "photo_cam_capture_packhouseline",
            "COLD_CHAIN_2_4C_WEIGHBRIDGEBTSYNC",
            "SolanaceousVeg_WeighbridgeBtSync",
            57,
            5,
            1.0,
            96.8,
            "WeighbridgeBtSync_PackhouseLine_photo_cam_capture_Lot104"
        ));
        rows.add(new WeighbridgeBtSyncControlSpec(
            "ac_weighbridge_bt_sync_manual_edit_lock_105",
            "manual_edit_lock_reefertrunkline",
            "FEFO_LOT_LOCK_WEIGHBRIDGEBTSYNC",
            "DurumWheat_WeighbridgeBtSync",
            75,
            1,
            1.15,
            94.0,
            "WeighbridgeBtSync_ReeferTrunkLine_manual_edit_lock_Lot105"
        ));
        return rows;
    }

    public double computeWeighbridgeBtSyncRs232ChecksumYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WeighbridgeBtSync.rs232_checksum");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWeighbridgeBtSyncTareGrossZeroYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WeighbridgeBtSync.tare_gross_zero");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWeighbridgeBtSyncTamperSealHashYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WeighbridgeBtSync.tamper_seal_hash");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWeighbridgeBtSyncPhotoCamCaptureYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WeighbridgeBtSync.photo_cam_capture");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWeighbridgeBtSyncManualEditLockYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WeighbridgeBtSync.manual_edit_lock");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
