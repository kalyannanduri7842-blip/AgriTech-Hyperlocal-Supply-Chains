package com.agriconnect.supplychain.agritelemetry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LorawanPacketGuardChainEngine {

    public record LorawanPacketGuardControlSpec(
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

    public record LorawanPacketGuardComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<LorawanPacketGuardControlSpec> exceptionsFound
    ) {}

    private final Map<String, LorawanPacketGuardControlSpec> specLedger = new LinkedHashMap<>();

    public LorawanPacketGuardChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<LorawanPacketGuardControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public LorawanPacketGuardComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<LorawanPacketGuardControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new LorawanPacketGuardComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<LorawanPacketGuardControlSpec> loadHarvestStageSpecs() {
        List<LorawanPacketGuardControlSpec> rows = new ArrayList<>(22);
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_001",
            "snr_rssi_floor_fpoaggregation",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            48,
            2,
            1.15,
            96.4,
            "LorawanPacketGuard_FpoAggregation_snr_rssi_floor_Lot001"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_002",
            "battery_3_1v_warn_packhouseline",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            76,
            3,
            1.3,
            93.0,
            "LorawanPacketGuard_PackhouseLine_battery_3_1v_warn_Lot002"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_003",
            "duplicate_fCnt_reefertrunkline",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            119,
            4,
            1.45,
            89.2,
            "LorawanPacketGuard_ReeferTrunkLine_duplicate_fCnt_Lot003"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_004",
            "kalman_outlier_cut_hyperlocaldarkstore",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            172,
            5,
            1.6,
            84.7,
            "LorawanPacketGuard_HyperlocalDarkStore_kalman_outlier_cut_Lot004"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_005",
            "offline_gap_alm_horecakitchensupply",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            235,
            1,
            1.75,
            80.2,
            "LorawanPacketGuard_HorecaKitchenSupply_offline_gap_alm_Lot005"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_006",
            "snr_rssi_floor_mandispotauction",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            48,
            2,
            1.9,
            97.0,
            "LorawanPacketGuard_MandiSpotAuction_snr_rssi_floor_Lot006"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_007",
            "battery_3_1v_warn_pulpprocessingdiv",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            66,
            3,
            2.05,
            96.4,
            "LorawanPacketGuard_PulpProcessingDiv_battery_3_1v_warn_Lot007"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_008",
            "duplicate_fCnt_villagecollection",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            94,
            4,
            1.0,
            93.0,
            "LorawanPacketGuard_VillageCollection_duplicate_fCnt_Lot008"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_009",
            "kalman_outlier_cut_hydrocoolingbay",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            137,
            5,
            1.15,
            89.2,
            "LorawanPacketGuard_HydroCoolingBay_kalman_outlier_cut_Lot009"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_010",
            "offline_gap_alm_controlledatmos",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            190,
            1,
            1.3,
            84.7,
            "LorawanPacketGuard_ControlledAtmos_offline_gap_alm_Lot010"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_011",
            "snr_rssi_floor_citycrossdock",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            253,
            2,
            1.45,
            80.2,
            "LorawanPacketGuard_CityCrossDock_snr_rssi_floor_Lot011"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_012",
            "battery_3_1v_warn_kiranamorningdrop",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            66,
            3,
            1.6,
            97.0,
            "LorawanPacketGuard_KiranaMorningDrop_battery_3_1v_warn_Lot012"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_013",
            "duplicate_fCnt_directharvestbox",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            84,
            4,
            1.75,
            96.4,
            "LorawanPacketGuard_DirectHarvestBox_duplicate_fCnt_Lot013"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_014",
            "kalman_outlier_cut_exportphytolane",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            112,
            5,
            1.9,
            93.0,
            "LorawanPacketGuard_ExportPhytoLane_kalman_outlier_cut_Lot014"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_015",
            "offline_gap_alm_foodbankrecovery",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            155,
            1,
            2.05,
            89.2,
            "LorawanPacketGuard_FoodBankRecovery_offline_gap_alm_Lot015"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_016",
            "snr_rssi_floor_fpoaggregation",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            208,
            2,
            1.0,
            84.7,
            "LorawanPacketGuard_FpoAggregation_snr_rssi_floor_Lot016"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_017",
            "battery_3_1v_warn_packhouseline",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            271,
            3,
            1.15,
            80.2,
            "LorawanPacketGuard_PackhouseLine_battery_3_1v_warn_Lot017"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_018",
            "duplicate_fCnt_reefertrunkline",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            84,
            4,
            1.3,
            97.0,
            "LorawanPacketGuard_ReeferTrunkLine_duplicate_fCnt_Lot018"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_019",
            "kalman_outlier_cut_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            45,
            5,
            1.45,
            96.4,
            "LorawanPacketGuard_HyperlocalDarkStore_kalman_outlier_cut_Lot019"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_020",
            "offline_gap_alm_horecakitchensupply",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            73,
            1,
            1.6,
            93.0,
            "LorawanPacketGuard_HorecaKitchenSupply_offline_gap_alm_Lot020"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_021",
            "snr_rssi_floor_mandispotauction",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            116,
            2,
            1.75,
            89.2,
            "LorawanPacketGuard_MandiSpotAuction_snr_rssi_floor_Lot021"
        ));
        return rows;
    }

    private static List<LorawanPacketGuardControlSpec> loadSortingStageSpecs() {
        List<LorawanPacketGuardControlSpec> rows = new ArrayList<>(22);
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_022",
            "battery_3_1v_warn_hyperlocaldarkstore",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "TableGrapes_LorawanPacketGuard",
            229,
            3,
            1.9,
            81.4,
            "LorawanPacketGuard_HyperlocalDarkStore_battery_3_1v_warn_Lot022"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_023",
            "duplicate_fCnt_horecakitchensupply",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "HighOilGroundnut_LorawanPacketGuard",
            42,
            4,
            2.05,
            93.2,
            "LorawanPacketGuard_HorecaKitchenSupply_duplicate_fCnt_Lot023"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_024",
            "kalman_outlier_cut_mandispotauction",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "LeafyGreens_LorawanPacketGuard",
            60,
            5,
            1.0,
            97.0,
            "LorawanPacketGuard_MandiSpotAuction_kalman_outlier_cut_Lot024"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_025",
            "offline_gap_alm_pulpprocessingdiv",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "BasmatiPaddy_LorawanPacketGuard",
            88,
            1,
            1.15,
            94.2,
            "LorawanPacketGuard_PulpProcessingDiv_offline_gap_alm_Lot025"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_026",
            "snr_rssi_floor_villagecollection",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "ExoticBerries_LorawanPacketGuard",
            131,
            2,
            1.3,
            90.4,
            "LorawanPacketGuard_VillageCollection_snr_rssi_floor_Lot026"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_027",
            "battery_3_1v_warn_hydrocoolingbay",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "TableGrapes_LorawanPacketGuard",
            184,
            3,
            1.45,
            85.9,
            "LorawanPacketGuard_HydroCoolingBay_battery_3_1v_warn_Lot027"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_028",
            "duplicate_fCnt_controlledatmos",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "HighOilGroundnut_LorawanPacketGuard",
            247,
            4,
            1.6,
            81.4,
            "LorawanPacketGuard_ControlledAtmos_duplicate_fCnt_Lot028"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_029",
            "kalman_outlier_cut_citycrossdock",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "LeafyGreens_LorawanPacketGuard",
            60,
            5,
            1.75,
            93.2,
            "LorawanPacketGuard_CityCrossDock_kalman_outlier_cut_Lot029"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_030",
            "offline_gap_alm_kiranamorningdrop",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "BasmatiPaddy_LorawanPacketGuard",
            78,
            1,
            1.9,
            97.0,
            "LorawanPacketGuard_KiranaMorningDrop_offline_gap_alm_Lot030"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_031",
            "snr_rssi_floor_directharvestbox",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "ExoticBerries_LorawanPacketGuard",
            106,
            2,
            2.05,
            94.2,
            "LorawanPacketGuard_DirectHarvestBox_snr_rssi_floor_Lot031"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_032",
            "battery_3_1v_warn_exportphytolane",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "TableGrapes_LorawanPacketGuard",
            149,
            3,
            1.0,
            90.4,
            "LorawanPacketGuard_ExportPhytoLane_battery_3_1v_warn_Lot032"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_033",
            "duplicate_fCnt_foodbankrecovery",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "HighOilGroundnut_LorawanPacketGuard",
            202,
            4,
            1.15,
            85.9,
            "LorawanPacketGuard_FoodBankRecovery_duplicate_fCnt_Lot033"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_034",
            "kalman_outlier_cut_fpoaggregation",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "LeafyGreens_LorawanPacketGuard",
            265,
            5,
            1.3,
            81.4,
            "LorawanPacketGuard_FpoAggregation_kalman_outlier_cut_Lot034"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_035",
            "offline_gap_alm_packhouseline",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "BasmatiPaddy_LorawanPacketGuard",
            78,
            1,
            1.45,
            93.2,
            "LorawanPacketGuard_PackhouseLine_offline_gap_alm_Lot035"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_036",
            "snr_rssi_floor_reefertrunkline",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "ExoticBerries_LorawanPacketGuard",
            96,
            2,
            1.6,
            97.0,
            "LorawanPacketGuard_ReeferTrunkLine_snr_rssi_floor_Lot036"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_037",
            "battery_3_1v_warn_hyperlocaldarkstore",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "TableGrapes_LorawanPacketGuard",
            124,
            3,
            1.75,
            94.2,
            "LorawanPacketGuard_HyperlocalDarkStore_battery_3_1v_warn_Lot037"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_038",
            "duplicate_fCnt_horecakitchensupply",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "HighOilGroundnut_LorawanPacketGuard",
            110,
            4,
            1.9,
            90.4,
            "LorawanPacketGuard_HorecaKitchenSupply_duplicate_fCnt_Lot038"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_039",
            "kalman_outlier_cut_mandispotauction",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "LeafyGreens_LorawanPacketGuard",
            163,
            5,
            2.05,
            85.9,
            "LorawanPacketGuard_MandiSpotAuction_kalman_outlier_cut_Lot039"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_040",
            "offline_gap_alm_pulpprocessingdiv",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "BasmatiPaddy_LorawanPacketGuard",
            226,
            1,
            1.0,
            81.4,
            "LorawanPacketGuard_PulpProcessingDiv_offline_gap_alm_Lot040"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_041",
            "snr_rssi_floor_villagecollection",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "ExoticBerries_LorawanPacketGuard",
            39,
            2,
            1.15,
            93.2,
            "LorawanPacketGuard_VillageCollection_snr_rssi_floor_Lot041"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_042",
            "battery_3_1v_warn_hydrocoolingbay",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "TableGrapes_LorawanPacketGuard",
            57,
            3,
            1.3,
            97.0,
            "LorawanPacketGuard_HydroCoolingBay_battery_3_1v_warn_Lot042"
        ));
        return rows;
    }

    private static List<LorawanPacketGuardControlSpec> loadColdTransitStageSpecs() {
        List<LorawanPacketGuardControlSpec> rows = new ArrayList<>(22);
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_043",
            "duplicate_fCnt_pulpprocessingdiv",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            125,
            4,
            1.45,
            91.6,
            "LorawanPacketGuard_PulpProcessingDiv_duplicate_fCnt_Lot043"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_044",
            "kalman_outlier_cut_villagecollection",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            178,
            5,
            1.6,
            87.1,
            "LorawanPacketGuard_VillageCollection_kalman_outlier_cut_Lot044"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_045",
            "offline_gap_alm_hydrocoolingbay",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            241,
            1,
            1.75,
            82.6,
            "LorawanPacketGuard_HydroCoolingBay_offline_gap_alm_Lot045"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_046",
            "snr_rssi_floor_controlledatmos",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            54,
            2,
            1.9,
            94.4,
            "LorawanPacketGuard_ControlledAtmos_snr_rssi_floor_Lot046"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_047",
            "battery_3_1v_warn_citycrossdock",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            72,
            3,
            2.05,
            91.6,
            "LorawanPacketGuard_CityCrossDock_battery_3_1v_warn_Lot047"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_048",
            "duplicate_fCnt_kiranamorningdrop",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            100,
            4,
            1.0,
            95.4,
            "LorawanPacketGuard_KiranaMorningDrop_duplicate_fCnt_Lot048"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_049",
            "kalman_outlier_cut_directharvestbox",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            143,
            5,
            1.15,
            91.6,
            "LorawanPacketGuard_DirectHarvestBox_kalman_outlier_cut_Lot049"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_050",
            "offline_gap_alm_exportphytolane",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            196,
            1,
            1.3,
            87.1,
            "LorawanPacketGuard_ExportPhytoLane_offline_gap_alm_Lot050"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_051",
            "snr_rssi_floor_foodbankrecovery",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            259,
            2,
            1.45,
            82.6,
            "LorawanPacketGuard_FoodBankRecovery_snr_rssi_floor_Lot051"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_052",
            "battery_3_1v_warn_fpoaggregation",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            72,
            3,
            1.6,
            94.4,
            "LorawanPacketGuard_FpoAggregation_battery_3_1v_warn_Lot052"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_053",
            "duplicate_fCnt_packhouseline",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            90,
            4,
            1.75,
            91.6,
            "LorawanPacketGuard_PackhouseLine_duplicate_fCnt_Lot053"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_054",
            "kalman_outlier_cut_reefertrunkline",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            118,
            5,
            1.9,
            95.4,
            "LorawanPacketGuard_ReeferTrunkLine_kalman_outlier_cut_Lot054"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_055",
            "offline_gap_alm_hyperlocaldarkstore",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            161,
            1,
            2.05,
            91.6,
            "LorawanPacketGuard_HyperlocalDarkStore_offline_gap_alm_Lot055"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_056",
            "snr_rssi_floor_horecakitchensupply",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            214,
            2,
            1.0,
            87.1,
            "LorawanPacketGuard_HorecaKitchenSupply_snr_rssi_floor_Lot056"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_057",
            "battery_3_1v_warn_mandispotauction",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            220,
            3,
            1.15,
            82.6,
            "LorawanPacketGuard_MandiSpotAuction_battery_3_1v_warn_Lot057"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_058",
            "duplicate_fCnt_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            33,
            4,
            1.3,
            94.4,
            "LorawanPacketGuard_PulpProcessingDiv_duplicate_fCnt_Lot058"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_059",
            "kalman_outlier_cut_villagecollection",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            51,
            5,
            1.45,
            91.6,
            "LorawanPacketGuard_VillageCollection_kalman_outlier_cut_Lot059"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_060",
            "offline_gap_alm_hydrocoolingbay",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            79,
            1,
            1.6,
            95.4,
            "LorawanPacketGuard_HydroCoolingBay_offline_gap_alm_Lot060"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_061",
            "snr_rssi_floor_controlledatmos",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            122,
            2,
            1.75,
            91.6,
            "LorawanPacketGuard_ControlledAtmos_snr_rssi_floor_Lot061"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_062",
            "battery_3_1v_warn_citycrossdock",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            175,
            3,
            1.9,
            87.1,
            "LorawanPacketGuard_CityCrossDock_battery_3_1v_warn_Lot062"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_063",
            "duplicate_fCnt_kiranamorningdrop",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            238,
            4,
            2.05,
            82.6,
            "LorawanPacketGuard_KiranaMorningDrop_duplicate_fCnt_Lot063"
        ));
        return rows;
    }

    private static List<LorawanPacketGuardControlSpec> loadDarkStoreStageSpecs() {
        List<LorawanPacketGuardControlSpec> rows = new ArrayList<>(22);
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_064",
            "kalman_outlier_cut_controlledatmos",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "BasmatiPaddy_LorawanPacketGuard",
            66,
            5,
            1.0,
            92.8,
            "LorawanPacketGuard_ControlledAtmos_kalman_outlier_cut_Lot064"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_065",
            "offline_gap_alm_citycrossdock",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "ExoticBerries_LorawanPacketGuard",
            94,
            1,
            1.15,
            89.4,
            "LorawanPacketGuard_CityCrossDock_offline_gap_alm_Lot065"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_066",
            "snr_rssi_floor_kiranamorningdrop",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "TableGrapes_LorawanPacketGuard",
            137,
            2,
            1.3,
            92.8,
            "LorawanPacketGuard_KiranaMorningDrop_snr_rssi_floor_Lot066"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_067",
            "battery_3_1v_warn_directharvestbox",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "HighOilGroundnut_LorawanPacketGuard",
            190,
            3,
            1.45,
            88.3,
            "LorawanPacketGuard_DirectHarvestBox_battery_3_1v_warn_Lot067"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_068",
            "duplicate_fCnt_exportphytolane",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "LeafyGreens_LorawanPacketGuard",
            253,
            4,
            1.6,
            83.8,
            "LorawanPacketGuard_ExportPhytoLane_duplicate_fCnt_Lot068"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_069",
            "kalman_outlier_cut_foodbankrecovery",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "BasmatiPaddy_LorawanPacketGuard",
            66,
            5,
            1.75,
            95.6,
            "LorawanPacketGuard_FoodBankRecovery_kalman_outlier_cut_Lot069"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_070",
            "offline_gap_alm_fpoaggregation",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "ExoticBerries_LorawanPacketGuard",
            84,
            1,
            1.9,
            92.8,
            "LorawanPacketGuard_FpoAggregation_offline_gap_alm_Lot070"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_071",
            "snr_rssi_floor_packhouseline",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "TableGrapes_LorawanPacketGuard",
            112,
            2,
            2.05,
            89.4,
            "LorawanPacketGuard_PackhouseLine_snr_rssi_floor_Lot071"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_072",
            "battery_3_1v_warn_reefertrunkline",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "HighOilGroundnut_LorawanPacketGuard",
            155,
            3,
            1.0,
            92.8,
            "LorawanPacketGuard_ReeferTrunkLine_battery_3_1v_warn_Lot072"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_073",
            "duplicate_fCnt_hyperlocaldarkstore",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "LeafyGreens_LorawanPacketGuard",
            208,
            4,
            1.15,
            88.3,
            "LorawanPacketGuard_HyperlocalDarkStore_duplicate_fCnt_Lot073"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_074",
            "kalman_outlier_cut_horecakitchensupply",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "BasmatiPaddy_LorawanPacketGuard",
            271,
            5,
            1.3,
            83.8,
            "LorawanPacketGuard_HorecaKitchenSupply_kalman_outlier_cut_Lot074"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_075",
            "offline_gap_alm_mandispotauction",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "ExoticBerries_LorawanPacketGuard",
            84,
            1,
            1.45,
            95.6,
            "LorawanPacketGuard_MandiSpotAuction_offline_gap_alm_Lot075"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_076",
            "snr_rssi_floor_pulpprocessingdiv",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "TableGrapes_LorawanPacketGuard",
            45,
            2,
            1.6,
            92.8,
            "LorawanPacketGuard_PulpProcessingDiv_snr_rssi_floor_Lot076"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_077",
            "battery_3_1v_warn_villagecollection",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "HighOilGroundnut_LorawanPacketGuard",
            73,
            3,
            1.75,
            89.4,
            "LorawanPacketGuard_VillageCollection_battery_3_1v_warn_Lot077"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_078",
            "duplicate_fCnt_hydrocoolingbay",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "LeafyGreens_LorawanPacketGuard",
            116,
            4,
            1.9,
            92.8,
            "LorawanPacketGuard_HydroCoolingBay_duplicate_fCnt_Lot078"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_079",
            "kalman_outlier_cut_controlledatmos",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "BasmatiPaddy_LorawanPacketGuard",
            169,
            5,
            2.05,
            88.3,
            "LorawanPacketGuard_ControlledAtmos_kalman_outlier_cut_Lot079"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_080",
            "offline_gap_alm_citycrossdock",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "ExoticBerries_LorawanPacketGuard",
            232,
            1,
            1.0,
            83.8,
            "LorawanPacketGuard_CityCrossDock_offline_gap_alm_Lot080"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_081",
            "snr_rssi_floor_kiranamorningdrop",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "TableGrapes_LorawanPacketGuard",
            45,
            2,
            1.15,
            95.6,
            "LorawanPacketGuard_KiranaMorningDrop_snr_rssi_floor_Lot081"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_082",
            "battery_3_1v_warn_directharvestbox",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "HighOilGroundnut_LorawanPacketGuard",
            63,
            3,
            1.3,
            92.8,
            "LorawanPacketGuard_DirectHarvestBox_battery_3_1v_warn_Lot082"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_083",
            "duplicate_fCnt_exportphytolane",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "LeafyGreens_LorawanPacketGuard",
            91,
            4,
            1.45,
            89.4,
            "LorawanPacketGuard_ExportPhytoLane_duplicate_fCnt_Lot083"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_084",
            "kalman_outlier_cut_foodbankrecovery",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "BasmatiPaddy_LorawanPacketGuard",
            134,
            5,
            1.6,
            92.8,
            "LorawanPacketGuard_FoodBankRecovery_kalman_outlier_cut_Lot084"
        ));
        return rows;
    }

    private static List<LorawanPacketGuardControlSpec> loadSettlementStageSpecs() {
        List<LorawanPacketGuardControlSpec> rows = new ArrayList<>(22);
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_085",
            "offline_gap_alm_directharvestbox",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            247,
            1,
            1.75,
            85.0,
            "LorawanPacketGuard_DirectHarvestBox_offline_gap_alm_Lot085"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_086",
            "snr_rssi_floor_exportphytolane",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            60,
            2,
            1.9,
            96.8,
            "LorawanPacketGuard_ExportPhytoLane_snr_rssi_floor_Lot086"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_087",
            "battery_3_1v_warn_foodbankrecovery",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            78,
            3,
            2.05,
            94.0,
            "LorawanPacketGuard_FoodBankRecovery_battery_3_1v_warn_Lot087"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_088",
            "duplicate_fCnt_fpoaggregation",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            106,
            4,
            1.0,
            90.6,
            "LorawanPacketGuard_FpoAggregation_duplicate_fCnt_Lot088"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_089",
            "kalman_outlier_cut_packhouseline",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            149,
            5,
            1.15,
            86.8,
            "LorawanPacketGuard_PackhouseLine_kalman_outlier_cut_Lot089"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_090",
            "offline_gap_alm_reefertrunkline",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            202,
            1,
            1.3,
            89.5,
            "LorawanPacketGuard_ReeferTrunkLine_offline_gap_alm_Lot090"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_091",
            "snr_rssi_floor_hyperlocaldarkstore",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            265,
            2,
            1.45,
            85.0,
            "LorawanPacketGuard_HyperlocalDarkStore_snr_rssi_floor_Lot091"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_092",
            "battery_3_1v_warn_horecakitchensupply",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            78,
            3,
            1.6,
            96.8,
            "LorawanPacketGuard_HorecaKitchenSupply_battery_3_1v_warn_Lot092"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_093",
            "duplicate_fCnt_mandispotauction",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            96,
            4,
            1.75,
            94.0,
            "LorawanPacketGuard_MandiSpotAuction_duplicate_fCnt_Lot093"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_094",
            "kalman_outlier_cut_pulpprocessingdiv",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            124,
            5,
            1.9,
            90.6,
            "LorawanPacketGuard_PulpProcessingDiv_kalman_outlier_cut_Lot094"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_095",
            "offline_gap_alm_villagecollection",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            110,
            1,
            2.05,
            86.8,
            "LorawanPacketGuard_VillageCollection_offline_gap_alm_Lot095"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_096",
            "snr_rssi_floor_hydrocoolingbay",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            163,
            2,
            1.0,
            89.5,
            "LorawanPacketGuard_HydroCoolingBay_snr_rssi_floor_Lot096"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_097",
            "battery_3_1v_warn_controlledatmos",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            226,
            3,
            1.15,
            85.0,
            "LorawanPacketGuard_ControlledAtmos_battery_3_1v_warn_Lot097"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_098",
            "duplicate_fCnt_citycrossdock",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            39,
            4,
            1.3,
            96.8,
            "LorawanPacketGuard_CityCrossDock_duplicate_fCnt_Lot098"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_099",
            "kalman_outlier_cut_kiranamorningdrop",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            57,
            5,
            1.45,
            94.0,
            "LorawanPacketGuard_KiranaMorningDrop_kalman_outlier_cut_Lot099"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_100",
            "offline_gap_alm_directharvestbox",
            "UPI_T1_SETTLE_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            85,
            1,
            1.6,
            90.6,
            "LorawanPacketGuard_DirectHarvestBox_offline_gap_alm_Lot100"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_snr_rssi_floor_101",
            "snr_rssi_floor_exportphytolane",
            "IOT_LORA_POLL_LORAWANPACKETGUARD",
            "SpiceCardamom_LorawanPacketGuard",
            128,
            2,
            1.75,
            86.8,
            "LorawanPacketGuard_ExportPhytoLane_snr_rssi_floor_Lot101"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_battery_3_1v_warn_102",
            "battery_3_1v_warn_foodbankrecovery",
            "VRP_MILK_RUN_LORAWANPACKETGUARD",
            "CitrusOrchards_LorawanPacketGuard",
            181,
            3,
            1.9,
            89.5,
            "LorawanPacketGuard_FoodBankRecovery_battery_3_1v_warn_Lot102"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_duplicate_fCnt_103",
            "duplicate_fCnt_fpoaggregation",
            "COA_MRL_ASSAY_LORAWANPACKETGUARD",
            "A2DairyColdChain_LorawanPacketGuard",
            244,
            4,
            2.05,
            85.0,
            "LorawanPacketGuard_FpoAggregation_duplicate_fCnt_Lot103"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_kalman_outlier_cut_104",
            "kalman_outlier_cut_packhouseline",
            "COLD_CHAIN_2_4C_LORAWANPACKETGUARD",
            "SolanaceousVeg_LorawanPacketGuard",
            57,
            5,
            1.0,
            96.8,
            "LorawanPacketGuard_PackhouseLine_kalman_outlier_cut_Lot104"
        ));
        rows.add(new LorawanPacketGuardControlSpec(
            "ac_lorawan_packet_guard_offline_gap_alm_105",
            "offline_gap_alm_reefertrunkline",
            "FEFO_LOT_LOCK_LORAWANPACKETGUARD",
            "DurumWheat_LorawanPacketGuard",
            75,
            1,
            1.15,
            94.0,
            "LorawanPacketGuard_ReeferTrunkLine_offline_gap_alm_Lot105"
        ));
        return rows;
    }

    public double computeLorawanPacketGuardSnrRssiFloorYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LorawanPacketGuard.snr_rssi_floor");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLorawanPacketGuardBattery31vWarnYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LorawanPacketGuard.battery_3_1v_warn");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLorawanPacketGuardDuplicateFcntYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LorawanPacketGuard.duplicate_fCnt");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLorawanPacketGuardKalmanOutlierCutYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LorawanPacketGuard.kalman_outlier_cut");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLorawanPacketGuardOfflineGapAlmYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LorawanPacketGuard.offline_gap_alm");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
