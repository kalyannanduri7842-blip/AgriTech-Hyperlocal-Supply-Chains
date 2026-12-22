package com.agriconnect.supplychain.supplysecurity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class QrTamperHmacLockChainEngine {

    public record QrTamperHmacLockControlSpec(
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

    public record QrTamperHmacLockComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<QrTamperHmacLockControlSpec> exceptionsFound
    ) {}

    private final Map<String, QrTamperHmacLockControlSpec> specLedger = new LinkedHashMap<>();

    public QrTamperHmacLockChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<QrTamperHmacLockControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public QrTamperHmacLockComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<QrTamperHmacLockControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new QrTamperHmacLockComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<QrTamperHmacLockControlSpec> loadHarvestStageSpecs() {
        List<QrTamperHmacLockControlSpec> rows = new ArrayList<>(22);
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_001",
            "epoch_hmac_tag_fpoaggregation",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            48,
            2,
            1.15,
            96.4,
            "QrTamperHmacLock_FpoAggregation_epoch_hmac_tag_Lot001"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_002",
            "clone_scan_geo_packhouseline",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            76,
            3,
            1.3,
            93.0,
            "QrTamperHmacLock_PackhouseLine_clone_scan_geo_Lot002"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_003",
            "revoked_lot_check_reefertrunkline",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            119,
            4,
            1.45,
            89.2,
            "QrTamperHmacLock_ReeferTrunkLine_revoked_lot_check_Lot003"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_004",
            "constant_cmp_eq_hyperlocaldarkstore",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            172,
            5,
            1.6,
            84.7,
            "QrTamperHmacLock_HyperlocalDarkStore_constant_cmp_eq_Lot004"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_005",
            "replay_alarm_horecakitchensupply",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            235,
            1,
            1.75,
            80.2,
            "QrTamperHmacLock_HorecaKitchenSupply_replay_alarm_Lot005"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_006",
            "epoch_hmac_tag_mandispotauction",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            48,
            2,
            1.9,
            97.0,
            "QrTamperHmacLock_MandiSpotAuction_epoch_hmac_tag_Lot006"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_007",
            "clone_scan_geo_pulpprocessingdiv",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            66,
            3,
            2.05,
            96.4,
            "QrTamperHmacLock_PulpProcessingDiv_clone_scan_geo_Lot007"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_008",
            "revoked_lot_check_villagecollection",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            94,
            4,
            1.0,
            93.0,
            "QrTamperHmacLock_VillageCollection_revoked_lot_check_Lot008"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_009",
            "constant_cmp_eq_hydrocoolingbay",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            137,
            5,
            1.15,
            89.2,
            "QrTamperHmacLock_HydroCoolingBay_constant_cmp_eq_Lot009"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_010",
            "replay_alarm_controlledatmos",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            190,
            1,
            1.3,
            84.7,
            "QrTamperHmacLock_ControlledAtmos_replay_alarm_Lot010"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_011",
            "epoch_hmac_tag_citycrossdock",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            253,
            2,
            1.45,
            80.2,
            "QrTamperHmacLock_CityCrossDock_epoch_hmac_tag_Lot011"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_012",
            "clone_scan_geo_kiranamorningdrop",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            66,
            3,
            1.6,
            97.0,
            "QrTamperHmacLock_KiranaMorningDrop_clone_scan_geo_Lot012"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_013",
            "revoked_lot_check_directharvestbox",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            84,
            4,
            1.75,
            96.4,
            "QrTamperHmacLock_DirectHarvestBox_revoked_lot_check_Lot013"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_014",
            "constant_cmp_eq_exportphytolane",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            112,
            5,
            1.9,
            93.0,
            "QrTamperHmacLock_ExportPhytoLane_constant_cmp_eq_Lot014"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_015",
            "replay_alarm_foodbankrecovery",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            155,
            1,
            2.05,
            89.2,
            "QrTamperHmacLock_FoodBankRecovery_replay_alarm_Lot015"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_016",
            "epoch_hmac_tag_fpoaggregation",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            208,
            2,
            1.0,
            84.7,
            "QrTamperHmacLock_FpoAggregation_epoch_hmac_tag_Lot016"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_017",
            "clone_scan_geo_packhouseline",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            271,
            3,
            1.15,
            80.2,
            "QrTamperHmacLock_PackhouseLine_clone_scan_geo_Lot017"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_018",
            "revoked_lot_check_reefertrunkline",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            84,
            4,
            1.3,
            97.0,
            "QrTamperHmacLock_ReeferTrunkLine_revoked_lot_check_Lot018"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_019",
            "constant_cmp_eq_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            45,
            5,
            1.45,
            96.4,
            "QrTamperHmacLock_HyperlocalDarkStore_constant_cmp_eq_Lot019"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_020",
            "replay_alarm_horecakitchensupply",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            73,
            1,
            1.6,
            93.0,
            "QrTamperHmacLock_HorecaKitchenSupply_replay_alarm_Lot020"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_021",
            "epoch_hmac_tag_mandispotauction",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            116,
            2,
            1.75,
            89.2,
            "QrTamperHmacLock_MandiSpotAuction_epoch_hmac_tag_Lot021"
        ));
        return rows;
    }

    private static List<QrTamperHmacLockControlSpec> loadSortingStageSpecs() {
        List<QrTamperHmacLockControlSpec> rows = new ArrayList<>(22);
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_022",
            "clone_scan_geo_hyperlocaldarkstore",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "TableGrapes_QrTamperHmacLock",
            229,
            3,
            1.9,
            81.4,
            "QrTamperHmacLock_HyperlocalDarkStore_clone_scan_geo_Lot022"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_023",
            "revoked_lot_check_horecakitchensupply",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "HighOilGroundnut_QrTamperHmacLock",
            42,
            4,
            2.05,
            93.2,
            "QrTamperHmacLock_HorecaKitchenSupply_revoked_lot_check_Lot023"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_024",
            "constant_cmp_eq_mandispotauction",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "LeafyGreens_QrTamperHmacLock",
            60,
            5,
            1.0,
            97.0,
            "QrTamperHmacLock_MandiSpotAuction_constant_cmp_eq_Lot024"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_025",
            "replay_alarm_pulpprocessingdiv",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "BasmatiPaddy_QrTamperHmacLock",
            88,
            1,
            1.15,
            94.2,
            "QrTamperHmacLock_PulpProcessingDiv_replay_alarm_Lot025"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_026",
            "epoch_hmac_tag_villagecollection",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "ExoticBerries_QrTamperHmacLock",
            131,
            2,
            1.3,
            90.4,
            "QrTamperHmacLock_VillageCollection_epoch_hmac_tag_Lot026"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_027",
            "clone_scan_geo_hydrocoolingbay",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "TableGrapes_QrTamperHmacLock",
            184,
            3,
            1.45,
            85.9,
            "QrTamperHmacLock_HydroCoolingBay_clone_scan_geo_Lot027"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_028",
            "revoked_lot_check_controlledatmos",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "HighOilGroundnut_QrTamperHmacLock",
            247,
            4,
            1.6,
            81.4,
            "QrTamperHmacLock_ControlledAtmos_revoked_lot_check_Lot028"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_029",
            "constant_cmp_eq_citycrossdock",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "LeafyGreens_QrTamperHmacLock",
            60,
            5,
            1.75,
            93.2,
            "QrTamperHmacLock_CityCrossDock_constant_cmp_eq_Lot029"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_030",
            "replay_alarm_kiranamorningdrop",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "BasmatiPaddy_QrTamperHmacLock",
            78,
            1,
            1.9,
            97.0,
            "QrTamperHmacLock_KiranaMorningDrop_replay_alarm_Lot030"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_031",
            "epoch_hmac_tag_directharvestbox",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "ExoticBerries_QrTamperHmacLock",
            106,
            2,
            2.05,
            94.2,
            "QrTamperHmacLock_DirectHarvestBox_epoch_hmac_tag_Lot031"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_032",
            "clone_scan_geo_exportphytolane",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "TableGrapes_QrTamperHmacLock",
            149,
            3,
            1.0,
            90.4,
            "QrTamperHmacLock_ExportPhytoLane_clone_scan_geo_Lot032"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_033",
            "revoked_lot_check_foodbankrecovery",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "HighOilGroundnut_QrTamperHmacLock",
            202,
            4,
            1.15,
            85.9,
            "QrTamperHmacLock_FoodBankRecovery_revoked_lot_check_Lot033"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_034",
            "constant_cmp_eq_fpoaggregation",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "LeafyGreens_QrTamperHmacLock",
            265,
            5,
            1.3,
            81.4,
            "QrTamperHmacLock_FpoAggregation_constant_cmp_eq_Lot034"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_035",
            "replay_alarm_packhouseline",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "BasmatiPaddy_QrTamperHmacLock",
            78,
            1,
            1.45,
            93.2,
            "QrTamperHmacLock_PackhouseLine_replay_alarm_Lot035"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_036",
            "epoch_hmac_tag_reefertrunkline",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "ExoticBerries_QrTamperHmacLock",
            96,
            2,
            1.6,
            97.0,
            "QrTamperHmacLock_ReeferTrunkLine_epoch_hmac_tag_Lot036"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_037",
            "clone_scan_geo_hyperlocaldarkstore",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "TableGrapes_QrTamperHmacLock",
            124,
            3,
            1.75,
            94.2,
            "QrTamperHmacLock_HyperlocalDarkStore_clone_scan_geo_Lot037"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_038",
            "revoked_lot_check_horecakitchensupply",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "HighOilGroundnut_QrTamperHmacLock",
            110,
            4,
            1.9,
            90.4,
            "QrTamperHmacLock_HorecaKitchenSupply_revoked_lot_check_Lot038"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_039",
            "constant_cmp_eq_mandispotauction",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "LeafyGreens_QrTamperHmacLock",
            163,
            5,
            2.05,
            85.9,
            "QrTamperHmacLock_MandiSpotAuction_constant_cmp_eq_Lot039"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_040",
            "replay_alarm_pulpprocessingdiv",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "BasmatiPaddy_QrTamperHmacLock",
            226,
            1,
            1.0,
            81.4,
            "QrTamperHmacLock_PulpProcessingDiv_replay_alarm_Lot040"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_041",
            "epoch_hmac_tag_villagecollection",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "ExoticBerries_QrTamperHmacLock",
            39,
            2,
            1.15,
            93.2,
            "QrTamperHmacLock_VillageCollection_epoch_hmac_tag_Lot041"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_042",
            "clone_scan_geo_hydrocoolingbay",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "TableGrapes_QrTamperHmacLock",
            57,
            3,
            1.3,
            97.0,
            "QrTamperHmacLock_HydroCoolingBay_clone_scan_geo_Lot042"
        ));
        return rows;
    }

    private static List<QrTamperHmacLockControlSpec> loadColdTransitStageSpecs() {
        List<QrTamperHmacLockControlSpec> rows = new ArrayList<>(22);
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_043",
            "revoked_lot_check_pulpprocessingdiv",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            125,
            4,
            1.45,
            91.6,
            "QrTamperHmacLock_PulpProcessingDiv_revoked_lot_check_Lot043"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_044",
            "constant_cmp_eq_villagecollection",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            178,
            5,
            1.6,
            87.1,
            "QrTamperHmacLock_VillageCollection_constant_cmp_eq_Lot044"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_045",
            "replay_alarm_hydrocoolingbay",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            241,
            1,
            1.75,
            82.6,
            "QrTamperHmacLock_HydroCoolingBay_replay_alarm_Lot045"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_046",
            "epoch_hmac_tag_controlledatmos",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            54,
            2,
            1.9,
            94.4,
            "QrTamperHmacLock_ControlledAtmos_epoch_hmac_tag_Lot046"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_047",
            "clone_scan_geo_citycrossdock",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            72,
            3,
            2.05,
            91.6,
            "QrTamperHmacLock_CityCrossDock_clone_scan_geo_Lot047"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_048",
            "revoked_lot_check_kiranamorningdrop",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            100,
            4,
            1.0,
            95.4,
            "QrTamperHmacLock_KiranaMorningDrop_revoked_lot_check_Lot048"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_049",
            "constant_cmp_eq_directharvestbox",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            143,
            5,
            1.15,
            91.6,
            "QrTamperHmacLock_DirectHarvestBox_constant_cmp_eq_Lot049"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_050",
            "replay_alarm_exportphytolane",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            196,
            1,
            1.3,
            87.1,
            "QrTamperHmacLock_ExportPhytoLane_replay_alarm_Lot050"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_051",
            "epoch_hmac_tag_foodbankrecovery",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            259,
            2,
            1.45,
            82.6,
            "QrTamperHmacLock_FoodBankRecovery_epoch_hmac_tag_Lot051"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_052",
            "clone_scan_geo_fpoaggregation",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            72,
            3,
            1.6,
            94.4,
            "QrTamperHmacLock_FpoAggregation_clone_scan_geo_Lot052"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_053",
            "revoked_lot_check_packhouseline",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            90,
            4,
            1.75,
            91.6,
            "QrTamperHmacLock_PackhouseLine_revoked_lot_check_Lot053"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_054",
            "constant_cmp_eq_reefertrunkline",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            118,
            5,
            1.9,
            95.4,
            "QrTamperHmacLock_ReeferTrunkLine_constant_cmp_eq_Lot054"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_055",
            "replay_alarm_hyperlocaldarkstore",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            161,
            1,
            2.05,
            91.6,
            "QrTamperHmacLock_HyperlocalDarkStore_replay_alarm_Lot055"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_056",
            "epoch_hmac_tag_horecakitchensupply",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            214,
            2,
            1.0,
            87.1,
            "QrTamperHmacLock_HorecaKitchenSupply_epoch_hmac_tag_Lot056"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_057",
            "clone_scan_geo_mandispotauction",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            220,
            3,
            1.15,
            82.6,
            "QrTamperHmacLock_MandiSpotAuction_clone_scan_geo_Lot057"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_058",
            "revoked_lot_check_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            33,
            4,
            1.3,
            94.4,
            "QrTamperHmacLock_PulpProcessingDiv_revoked_lot_check_Lot058"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_059",
            "constant_cmp_eq_villagecollection",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            51,
            5,
            1.45,
            91.6,
            "QrTamperHmacLock_VillageCollection_constant_cmp_eq_Lot059"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_060",
            "replay_alarm_hydrocoolingbay",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            79,
            1,
            1.6,
            95.4,
            "QrTamperHmacLock_HydroCoolingBay_replay_alarm_Lot060"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_061",
            "epoch_hmac_tag_controlledatmos",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            122,
            2,
            1.75,
            91.6,
            "QrTamperHmacLock_ControlledAtmos_epoch_hmac_tag_Lot061"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_062",
            "clone_scan_geo_citycrossdock",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            175,
            3,
            1.9,
            87.1,
            "QrTamperHmacLock_CityCrossDock_clone_scan_geo_Lot062"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_063",
            "revoked_lot_check_kiranamorningdrop",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            238,
            4,
            2.05,
            82.6,
            "QrTamperHmacLock_KiranaMorningDrop_revoked_lot_check_Lot063"
        ));
        return rows;
    }

    private static List<QrTamperHmacLockControlSpec> loadDarkStoreStageSpecs() {
        List<QrTamperHmacLockControlSpec> rows = new ArrayList<>(22);
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_064",
            "constant_cmp_eq_controlledatmos",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "BasmatiPaddy_QrTamperHmacLock",
            66,
            5,
            1.0,
            92.8,
            "QrTamperHmacLock_ControlledAtmos_constant_cmp_eq_Lot064"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_065",
            "replay_alarm_citycrossdock",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "ExoticBerries_QrTamperHmacLock",
            94,
            1,
            1.15,
            89.4,
            "QrTamperHmacLock_CityCrossDock_replay_alarm_Lot065"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_066",
            "epoch_hmac_tag_kiranamorningdrop",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "TableGrapes_QrTamperHmacLock",
            137,
            2,
            1.3,
            92.8,
            "QrTamperHmacLock_KiranaMorningDrop_epoch_hmac_tag_Lot066"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_067",
            "clone_scan_geo_directharvestbox",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "HighOilGroundnut_QrTamperHmacLock",
            190,
            3,
            1.45,
            88.3,
            "QrTamperHmacLock_DirectHarvestBox_clone_scan_geo_Lot067"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_068",
            "revoked_lot_check_exportphytolane",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "LeafyGreens_QrTamperHmacLock",
            253,
            4,
            1.6,
            83.8,
            "QrTamperHmacLock_ExportPhytoLane_revoked_lot_check_Lot068"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_069",
            "constant_cmp_eq_foodbankrecovery",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "BasmatiPaddy_QrTamperHmacLock",
            66,
            5,
            1.75,
            95.6,
            "QrTamperHmacLock_FoodBankRecovery_constant_cmp_eq_Lot069"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_070",
            "replay_alarm_fpoaggregation",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "ExoticBerries_QrTamperHmacLock",
            84,
            1,
            1.9,
            92.8,
            "QrTamperHmacLock_FpoAggregation_replay_alarm_Lot070"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_071",
            "epoch_hmac_tag_packhouseline",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "TableGrapes_QrTamperHmacLock",
            112,
            2,
            2.05,
            89.4,
            "QrTamperHmacLock_PackhouseLine_epoch_hmac_tag_Lot071"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_072",
            "clone_scan_geo_reefertrunkline",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "HighOilGroundnut_QrTamperHmacLock",
            155,
            3,
            1.0,
            92.8,
            "QrTamperHmacLock_ReeferTrunkLine_clone_scan_geo_Lot072"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_073",
            "revoked_lot_check_hyperlocaldarkstore",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "LeafyGreens_QrTamperHmacLock",
            208,
            4,
            1.15,
            88.3,
            "QrTamperHmacLock_HyperlocalDarkStore_revoked_lot_check_Lot073"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_074",
            "constant_cmp_eq_horecakitchensupply",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "BasmatiPaddy_QrTamperHmacLock",
            271,
            5,
            1.3,
            83.8,
            "QrTamperHmacLock_HorecaKitchenSupply_constant_cmp_eq_Lot074"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_075",
            "replay_alarm_mandispotauction",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "ExoticBerries_QrTamperHmacLock",
            84,
            1,
            1.45,
            95.6,
            "QrTamperHmacLock_MandiSpotAuction_replay_alarm_Lot075"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_076",
            "epoch_hmac_tag_pulpprocessingdiv",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "TableGrapes_QrTamperHmacLock",
            45,
            2,
            1.6,
            92.8,
            "QrTamperHmacLock_PulpProcessingDiv_epoch_hmac_tag_Lot076"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_077",
            "clone_scan_geo_villagecollection",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "HighOilGroundnut_QrTamperHmacLock",
            73,
            3,
            1.75,
            89.4,
            "QrTamperHmacLock_VillageCollection_clone_scan_geo_Lot077"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_078",
            "revoked_lot_check_hydrocoolingbay",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "LeafyGreens_QrTamperHmacLock",
            116,
            4,
            1.9,
            92.8,
            "QrTamperHmacLock_HydroCoolingBay_revoked_lot_check_Lot078"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_079",
            "constant_cmp_eq_controlledatmos",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "BasmatiPaddy_QrTamperHmacLock",
            169,
            5,
            2.05,
            88.3,
            "QrTamperHmacLock_ControlledAtmos_constant_cmp_eq_Lot079"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_080",
            "replay_alarm_citycrossdock",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "ExoticBerries_QrTamperHmacLock",
            232,
            1,
            1.0,
            83.8,
            "QrTamperHmacLock_CityCrossDock_replay_alarm_Lot080"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_081",
            "epoch_hmac_tag_kiranamorningdrop",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "TableGrapes_QrTamperHmacLock",
            45,
            2,
            1.15,
            95.6,
            "QrTamperHmacLock_KiranaMorningDrop_epoch_hmac_tag_Lot081"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_082",
            "clone_scan_geo_directharvestbox",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "HighOilGroundnut_QrTamperHmacLock",
            63,
            3,
            1.3,
            92.8,
            "QrTamperHmacLock_DirectHarvestBox_clone_scan_geo_Lot082"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_083",
            "revoked_lot_check_exportphytolane",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "LeafyGreens_QrTamperHmacLock",
            91,
            4,
            1.45,
            89.4,
            "QrTamperHmacLock_ExportPhytoLane_revoked_lot_check_Lot083"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_084",
            "constant_cmp_eq_foodbankrecovery",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "BasmatiPaddy_QrTamperHmacLock",
            134,
            5,
            1.6,
            92.8,
            "QrTamperHmacLock_FoodBankRecovery_constant_cmp_eq_Lot084"
        ));
        return rows;
    }

    private static List<QrTamperHmacLockControlSpec> loadSettlementStageSpecs() {
        List<QrTamperHmacLockControlSpec> rows = new ArrayList<>(22);
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_085",
            "replay_alarm_directharvestbox",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            247,
            1,
            1.75,
            85.0,
            "QrTamperHmacLock_DirectHarvestBox_replay_alarm_Lot085"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_086",
            "epoch_hmac_tag_exportphytolane",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            60,
            2,
            1.9,
            96.8,
            "QrTamperHmacLock_ExportPhytoLane_epoch_hmac_tag_Lot086"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_087",
            "clone_scan_geo_foodbankrecovery",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            78,
            3,
            2.05,
            94.0,
            "QrTamperHmacLock_FoodBankRecovery_clone_scan_geo_Lot087"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_088",
            "revoked_lot_check_fpoaggregation",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            106,
            4,
            1.0,
            90.6,
            "QrTamperHmacLock_FpoAggregation_revoked_lot_check_Lot088"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_089",
            "constant_cmp_eq_packhouseline",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            149,
            5,
            1.15,
            86.8,
            "QrTamperHmacLock_PackhouseLine_constant_cmp_eq_Lot089"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_090",
            "replay_alarm_reefertrunkline",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            202,
            1,
            1.3,
            89.5,
            "QrTamperHmacLock_ReeferTrunkLine_replay_alarm_Lot090"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_091",
            "epoch_hmac_tag_hyperlocaldarkstore",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            265,
            2,
            1.45,
            85.0,
            "QrTamperHmacLock_HyperlocalDarkStore_epoch_hmac_tag_Lot091"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_092",
            "clone_scan_geo_horecakitchensupply",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            78,
            3,
            1.6,
            96.8,
            "QrTamperHmacLock_HorecaKitchenSupply_clone_scan_geo_Lot092"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_093",
            "revoked_lot_check_mandispotauction",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            96,
            4,
            1.75,
            94.0,
            "QrTamperHmacLock_MandiSpotAuction_revoked_lot_check_Lot093"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_094",
            "constant_cmp_eq_pulpprocessingdiv",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            124,
            5,
            1.9,
            90.6,
            "QrTamperHmacLock_PulpProcessingDiv_constant_cmp_eq_Lot094"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_095",
            "replay_alarm_villagecollection",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            110,
            1,
            2.05,
            86.8,
            "QrTamperHmacLock_VillageCollection_replay_alarm_Lot095"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_096",
            "epoch_hmac_tag_hydrocoolingbay",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            163,
            2,
            1.0,
            89.5,
            "QrTamperHmacLock_HydroCoolingBay_epoch_hmac_tag_Lot096"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_097",
            "clone_scan_geo_controlledatmos",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            226,
            3,
            1.15,
            85.0,
            "QrTamperHmacLock_ControlledAtmos_clone_scan_geo_Lot097"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_098",
            "revoked_lot_check_citycrossdock",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            39,
            4,
            1.3,
            96.8,
            "QrTamperHmacLock_CityCrossDock_revoked_lot_check_Lot098"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_099",
            "constant_cmp_eq_kiranamorningdrop",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            57,
            5,
            1.45,
            94.0,
            "QrTamperHmacLock_KiranaMorningDrop_constant_cmp_eq_Lot099"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_100",
            "replay_alarm_directharvestbox",
            "UPI_T1_SETTLE_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            85,
            1,
            1.6,
            90.6,
            "QrTamperHmacLock_DirectHarvestBox_replay_alarm_Lot100"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_epoch_hmac_tag_101",
            "epoch_hmac_tag_exportphytolane",
            "IOT_LORA_POLL_QRTAMPERHMACLOCK",
            "SpiceCardamom_QrTamperHmacLock",
            128,
            2,
            1.75,
            86.8,
            "QrTamperHmacLock_ExportPhytoLane_epoch_hmac_tag_Lot101"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_clone_scan_geo_102",
            "clone_scan_geo_foodbankrecovery",
            "VRP_MILK_RUN_QRTAMPERHMACLOCK",
            "CitrusOrchards_QrTamperHmacLock",
            181,
            3,
            1.9,
            89.5,
            "QrTamperHmacLock_FoodBankRecovery_clone_scan_geo_Lot102"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_revoked_lot_check_103",
            "revoked_lot_check_fpoaggregation",
            "COA_MRL_ASSAY_QRTAMPERHMACLOCK",
            "A2DairyColdChain_QrTamperHmacLock",
            244,
            4,
            2.05,
            85.0,
            "QrTamperHmacLock_FpoAggregation_revoked_lot_check_Lot103"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_constant_cmp_eq_104",
            "constant_cmp_eq_packhouseline",
            "COLD_CHAIN_2_4C_QRTAMPERHMACLOCK",
            "SolanaceousVeg_QrTamperHmacLock",
            57,
            5,
            1.0,
            96.8,
            "QrTamperHmacLock_PackhouseLine_constant_cmp_eq_Lot104"
        ));
        rows.add(new QrTamperHmacLockControlSpec(
            "ac_qr_tamper_hmac_lock_replay_alarm_105",
            "replay_alarm_reefertrunkline",
            "FEFO_LOT_LOCK_QRTAMPERHMACLOCK",
            "DurumWheat_QrTamperHmacLock",
            75,
            1,
            1.15,
            94.0,
            "QrTamperHmacLock_ReeferTrunkLine_replay_alarm_Lot105"
        ));
        return rows;
    }

    public double computeQrTamperHmacLockEpochHmacTagYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for QrTamperHmacLock.epoch_hmac_tag");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeQrTamperHmacLockCloneScanGeoYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for QrTamperHmacLock.clone_scan_geo");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeQrTamperHmacLockRevokedLotCheckYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for QrTamperHmacLock.revoked_lot_check");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeQrTamperHmacLockConstantCmpEqYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for QrTamperHmacLock.constant_cmp_eq");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeQrTamperHmacLockReplayAlarmYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for QrTamperHmacLock.replay_alarm");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
