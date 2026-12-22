package com.agriconnect.supplychain.coldchainops;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BackupDgAutostartChainEngine {

    public record BackupDgAutostartControlSpec(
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

    public record BackupDgAutostartComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<BackupDgAutostartControlSpec> exceptionsFound
    ) {}

    private final Map<String, BackupDgAutostartControlSpec> specLedger = new LinkedHashMap<>();

    public BackupDgAutostartChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<BackupDgAutostartControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public BackupDgAutostartComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<BackupDgAutostartControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new BackupDgAutostartComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<BackupDgAutostartControlSpec> loadHarvestStageSpecs() {
        List<BackupDgAutostartControlSpec> rows = new ArrayList<>(22);
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_001",
            "ats_12s_transfer_fpoaggregation",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            48,
            2,
            1.15,
            96.4,
            "BackupDgAutostart_FpoAggregation_ats_12s_transfer_Lot001"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_002",
            "diesel_72h_reserve_packhouseline",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            76,
            3,
            1.3,
            93.0,
            "BackupDgAutostart_PackhouseLine_diesel_72h_reserve_Lot002"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_003",
            "ammonia_leak_ppm_reefertrunkline",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            119,
            4,
            1.45,
            89.2,
            "BackupDgAutostart_ReeferTrunkLine_ammonia_leak_ppm_Lot003"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_004",
            "compressor_head_psi_hyperlocaldarkstore",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            172,
            5,
            1.6,
            84.7,
            "BackupDgAutostart_HyperlocalDarkStore_compressor_head_psi_Lot004"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_005",
            "pm_service_timer_horecakitchensupply",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            235,
            1,
            1.75,
            80.2,
            "BackupDgAutostart_HorecaKitchenSupply_pm_service_timer_Lot005"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_006",
            "ats_12s_transfer_mandispotauction",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            48,
            2,
            1.9,
            97.0,
            "BackupDgAutostart_MandiSpotAuction_ats_12s_transfer_Lot006"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_007",
            "diesel_72h_reserve_pulpprocessingdiv",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            66,
            3,
            2.05,
            96.4,
            "BackupDgAutostart_PulpProcessingDiv_diesel_72h_reserve_Lot007"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_008",
            "ammonia_leak_ppm_villagecollection",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            94,
            4,
            1.0,
            93.0,
            "BackupDgAutostart_VillageCollection_ammonia_leak_ppm_Lot008"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_009",
            "compressor_head_psi_hydrocoolingbay",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            137,
            5,
            1.15,
            89.2,
            "BackupDgAutostart_HydroCoolingBay_compressor_head_psi_Lot009"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_010",
            "pm_service_timer_controlledatmos",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            190,
            1,
            1.3,
            84.7,
            "BackupDgAutostart_ControlledAtmos_pm_service_timer_Lot010"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_011",
            "ats_12s_transfer_citycrossdock",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            253,
            2,
            1.45,
            80.2,
            "BackupDgAutostart_CityCrossDock_ats_12s_transfer_Lot011"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_012",
            "diesel_72h_reserve_kiranamorningdrop",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            66,
            3,
            1.6,
            97.0,
            "BackupDgAutostart_KiranaMorningDrop_diesel_72h_reserve_Lot012"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_013",
            "ammonia_leak_ppm_directharvestbox",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            84,
            4,
            1.75,
            96.4,
            "BackupDgAutostart_DirectHarvestBox_ammonia_leak_ppm_Lot013"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_014",
            "compressor_head_psi_exportphytolane",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            112,
            5,
            1.9,
            93.0,
            "BackupDgAutostart_ExportPhytoLane_compressor_head_psi_Lot014"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_015",
            "pm_service_timer_foodbankrecovery",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            155,
            1,
            2.05,
            89.2,
            "BackupDgAutostart_FoodBankRecovery_pm_service_timer_Lot015"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_016",
            "ats_12s_transfer_fpoaggregation",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            208,
            2,
            1.0,
            84.7,
            "BackupDgAutostart_FpoAggregation_ats_12s_transfer_Lot016"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_017",
            "diesel_72h_reserve_packhouseline",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            271,
            3,
            1.15,
            80.2,
            "BackupDgAutostart_PackhouseLine_diesel_72h_reserve_Lot017"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_018",
            "ammonia_leak_ppm_reefertrunkline",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            84,
            4,
            1.3,
            97.0,
            "BackupDgAutostart_ReeferTrunkLine_ammonia_leak_ppm_Lot018"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_019",
            "compressor_head_psi_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            45,
            5,
            1.45,
            96.4,
            "BackupDgAutostart_HyperlocalDarkStore_compressor_head_psi_Lot019"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_020",
            "pm_service_timer_horecakitchensupply",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            73,
            1,
            1.6,
            93.0,
            "BackupDgAutostart_HorecaKitchenSupply_pm_service_timer_Lot020"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_021",
            "ats_12s_transfer_mandispotauction",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            116,
            2,
            1.75,
            89.2,
            "BackupDgAutostart_MandiSpotAuction_ats_12s_transfer_Lot021"
        ));
        return rows;
    }

    private static List<BackupDgAutostartControlSpec> loadSortingStageSpecs() {
        List<BackupDgAutostartControlSpec> rows = new ArrayList<>(22);
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_022",
            "diesel_72h_reserve_hyperlocaldarkstore",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "TableGrapes_BackupDgAutostart",
            229,
            3,
            1.9,
            81.4,
            "BackupDgAutostart_HyperlocalDarkStore_diesel_72h_reserve_Lot022"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_023",
            "ammonia_leak_ppm_horecakitchensupply",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "HighOilGroundnut_BackupDgAutostart",
            42,
            4,
            2.05,
            93.2,
            "BackupDgAutostart_HorecaKitchenSupply_ammonia_leak_ppm_Lot023"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_024",
            "compressor_head_psi_mandispotauction",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "LeafyGreens_BackupDgAutostart",
            60,
            5,
            1.0,
            97.0,
            "BackupDgAutostart_MandiSpotAuction_compressor_head_psi_Lot024"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_025",
            "pm_service_timer_pulpprocessingdiv",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "BasmatiPaddy_BackupDgAutostart",
            88,
            1,
            1.15,
            94.2,
            "BackupDgAutostart_PulpProcessingDiv_pm_service_timer_Lot025"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_026",
            "ats_12s_transfer_villagecollection",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "ExoticBerries_BackupDgAutostart",
            131,
            2,
            1.3,
            90.4,
            "BackupDgAutostart_VillageCollection_ats_12s_transfer_Lot026"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_027",
            "diesel_72h_reserve_hydrocoolingbay",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "TableGrapes_BackupDgAutostart",
            184,
            3,
            1.45,
            85.9,
            "BackupDgAutostart_HydroCoolingBay_diesel_72h_reserve_Lot027"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_028",
            "ammonia_leak_ppm_controlledatmos",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "HighOilGroundnut_BackupDgAutostart",
            247,
            4,
            1.6,
            81.4,
            "BackupDgAutostart_ControlledAtmos_ammonia_leak_ppm_Lot028"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_029",
            "compressor_head_psi_citycrossdock",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "LeafyGreens_BackupDgAutostart",
            60,
            5,
            1.75,
            93.2,
            "BackupDgAutostart_CityCrossDock_compressor_head_psi_Lot029"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_030",
            "pm_service_timer_kiranamorningdrop",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "BasmatiPaddy_BackupDgAutostart",
            78,
            1,
            1.9,
            97.0,
            "BackupDgAutostart_KiranaMorningDrop_pm_service_timer_Lot030"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_031",
            "ats_12s_transfer_directharvestbox",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "ExoticBerries_BackupDgAutostart",
            106,
            2,
            2.05,
            94.2,
            "BackupDgAutostart_DirectHarvestBox_ats_12s_transfer_Lot031"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_032",
            "diesel_72h_reserve_exportphytolane",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "TableGrapes_BackupDgAutostart",
            149,
            3,
            1.0,
            90.4,
            "BackupDgAutostart_ExportPhytoLane_diesel_72h_reserve_Lot032"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_033",
            "ammonia_leak_ppm_foodbankrecovery",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "HighOilGroundnut_BackupDgAutostart",
            202,
            4,
            1.15,
            85.9,
            "BackupDgAutostart_FoodBankRecovery_ammonia_leak_ppm_Lot033"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_034",
            "compressor_head_psi_fpoaggregation",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "LeafyGreens_BackupDgAutostart",
            265,
            5,
            1.3,
            81.4,
            "BackupDgAutostart_FpoAggregation_compressor_head_psi_Lot034"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_035",
            "pm_service_timer_packhouseline",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "BasmatiPaddy_BackupDgAutostart",
            78,
            1,
            1.45,
            93.2,
            "BackupDgAutostart_PackhouseLine_pm_service_timer_Lot035"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_036",
            "ats_12s_transfer_reefertrunkline",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "ExoticBerries_BackupDgAutostart",
            96,
            2,
            1.6,
            97.0,
            "BackupDgAutostart_ReeferTrunkLine_ats_12s_transfer_Lot036"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_037",
            "diesel_72h_reserve_hyperlocaldarkstore",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "TableGrapes_BackupDgAutostart",
            124,
            3,
            1.75,
            94.2,
            "BackupDgAutostart_HyperlocalDarkStore_diesel_72h_reserve_Lot037"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_038",
            "ammonia_leak_ppm_horecakitchensupply",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "HighOilGroundnut_BackupDgAutostart",
            110,
            4,
            1.9,
            90.4,
            "BackupDgAutostart_HorecaKitchenSupply_ammonia_leak_ppm_Lot038"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_039",
            "compressor_head_psi_mandispotauction",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "LeafyGreens_BackupDgAutostart",
            163,
            5,
            2.05,
            85.9,
            "BackupDgAutostart_MandiSpotAuction_compressor_head_psi_Lot039"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_040",
            "pm_service_timer_pulpprocessingdiv",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "BasmatiPaddy_BackupDgAutostart",
            226,
            1,
            1.0,
            81.4,
            "BackupDgAutostart_PulpProcessingDiv_pm_service_timer_Lot040"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_041",
            "ats_12s_transfer_villagecollection",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "ExoticBerries_BackupDgAutostart",
            39,
            2,
            1.15,
            93.2,
            "BackupDgAutostart_VillageCollection_ats_12s_transfer_Lot041"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_042",
            "diesel_72h_reserve_hydrocoolingbay",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "TableGrapes_BackupDgAutostart",
            57,
            3,
            1.3,
            97.0,
            "BackupDgAutostart_HydroCoolingBay_diesel_72h_reserve_Lot042"
        ));
        return rows;
    }

    private static List<BackupDgAutostartControlSpec> loadColdTransitStageSpecs() {
        List<BackupDgAutostartControlSpec> rows = new ArrayList<>(22);
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_043",
            "ammonia_leak_ppm_pulpprocessingdiv",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            125,
            4,
            1.45,
            91.6,
            "BackupDgAutostart_PulpProcessingDiv_ammonia_leak_ppm_Lot043"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_044",
            "compressor_head_psi_villagecollection",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            178,
            5,
            1.6,
            87.1,
            "BackupDgAutostart_VillageCollection_compressor_head_psi_Lot044"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_045",
            "pm_service_timer_hydrocoolingbay",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            241,
            1,
            1.75,
            82.6,
            "BackupDgAutostart_HydroCoolingBay_pm_service_timer_Lot045"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_046",
            "ats_12s_transfer_controlledatmos",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            54,
            2,
            1.9,
            94.4,
            "BackupDgAutostart_ControlledAtmos_ats_12s_transfer_Lot046"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_047",
            "diesel_72h_reserve_citycrossdock",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            72,
            3,
            2.05,
            91.6,
            "BackupDgAutostart_CityCrossDock_diesel_72h_reserve_Lot047"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_048",
            "ammonia_leak_ppm_kiranamorningdrop",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            100,
            4,
            1.0,
            95.4,
            "BackupDgAutostart_KiranaMorningDrop_ammonia_leak_ppm_Lot048"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_049",
            "compressor_head_psi_directharvestbox",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            143,
            5,
            1.15,
            91.6,
            "BackupDgAutostart_DirectHarvestBox_compressor_head_psi_Lot049"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_050",
            "pm_service_timer_exportphytolane",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            196,
            1,
            1.3,
            87.1,
            "BackupDgAutostart_ExportPhytoLane_pm_service_timer_Lot050"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_051",
            "ats_12s_transfer_foodbankrecovery",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            259,
            2,
            1.45,
            82.6,
            "BackupDgAutostart_FoodBankRecovery_ats_12s_transfer_Lot051"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_052",
            "diesel_72h_reserve_fpoaggregation",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            72,
            3,
            1.6,
            94.4,
            "BackupDgAutostart_FpoAggregation_diesel_72h_reserve_Lot052"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_053",
            "ammonia_leak_ppm_packhouseline",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            90,
            4,
            1.75,
            91.6,
            "BackupDgAutostart_PackhouseLine_ammonia_leak_ppm_Lot053"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_054",
            "compressor_head_psi_reefertrunkline",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            118,
            5,
            1.9,
            95.4,
            "BackupDgAutostart_ReeferTrunkLine_compressor_head_psi_Lot054"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_055",
            "pm_service_timer_hyperlocaldarkstore",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            161,
            1,
            2.05,
            91.6,
            "BackupDgAutostart_HyperlocalDarkStore_pm_service_timer_Lot055"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_056",
            "ats_12s_transfer_horecakitchensupply",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            214,
            2,
            1.0,
            87.1,
            "BackupDgAutostart_HorecaKitchenSupply_ats_12s_transfer_Lot056"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_057",
            "diesel_72h_reserve_mandispotauction",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            220,
            3,
            1.15,
            82.6,
            "BackupDgAutostart_MandiSpotAuction_diesel_72h_reserve_Lot057"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_058",
            "ammonia_leak_ppm_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            33,
            4,
            1.3,
            94.4,
            "BackupDgAutostart_PulpProcessingDiv_ammonia_leak_ppm_Lot058"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_059",
            "compressor_head_psi_villagecollection",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            51,
            5,
            1.45,
            91.6,
            "BackupDgAutostart_VillageCollection_compressor_head_psi_Lot059"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_060",
            "pm_service_timer_hydrocoolingbay",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            79,
            1,
            1.6,
            95.4,
            "BackupDgAutostart_HydroCoolingBay_pm_service_timer_Lot060"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_061",
            "ats_12s_transfer_controlledatmos",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            122,
            2,
            1.75,
            91.6,
            "BackupDgAutostart_ControlledAtmos_ats_12s_transfer_Lot061"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_062",
            "diesel_72h_reserve_citycrossdock",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            175,
            3,
            1.9,
            87.1,
            "BackupDgAutostart_CityCrossDock_diesel_72h_reserve_Lot062"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_063",
            "ammonia_leak_ppm_kiranamorningdrop",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            238,
            4,
            2.05,
            82.6,
            "BackupDgAutostart_KiranaMorningDrop_ammonia_leak_ppm_Lot063"
        ));
        return rows;
    }

    private static List<BackupDgAutostartControlSpec> loadDarkStoreStageSpecs() {
        List<BackupDgAutostartControlSpec> rows = new ArrayList<>(22);
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_064",
            "compressor_head_psi_controlledatmos",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "BasmatiPaddy_BackupDgAutostart",
            66,
            5,
            1.0,
            92.8,
            "BackupDgAutostart_ControlledAtmos_compressor_head_psi_Lot064"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_065",
            "pm_service_timer_citycrossdock",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "ExoticBerries_BackupDgAutostart",
            94,
            1,
            1.15,
            89.4,
            "BackupDgAutostart_CityCrossDock_pm_service_timer_Lot065"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_066",
            "ats_12s_transfer_kiranamorningdrop",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "TableGrapes_BackupDgAutostart",
            137,
            2,
            1.3,
            92.8,
            "BackupDgAutostart_KiranaMorningDrop_ats_12s_transfer_Lot066"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_067",
            "diesel_72h_reserve_directharvestbox",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "HighOilGroundnut_BackupDgAutostart",
            190,
            3,
            1.45,
            88.3,
            "BackupDgAutostart_DirectHarvestBox_diesel_72h_reserve_Lot067"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_068",
            "ammonia_leak_ppm_exportphytolane",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "LeafyGreens_BackupDgAutostart",
            253,
            4,
            1.6,
            83.8,
            "BackupDgAutostart_ExportPhytoLane_ammonia_leak_ppm_Lot068"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_069",
            "compressor_head_psi_foodbankrecovery",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "BasmatiPaddy_BackupDgAutostart",
            66,
            5,
            1.75,
            95.6,
            "BackupDgAutostart_FoodBankRecovery_compressor_head_psi_Lot069"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_070",
            "pm_service_timer_fpoaggregation",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "ExoticBerries_BackupDgAutostart",
            84,
            1,
            1.9,
            92.8,
            "BackupDgAutostart_FpoAggregation_pm_service_timer_Lot070"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_071",
            "ats_12s_transfer_packhouseline",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "TableGrapes_BackupDgAutostart",
            112,
            2,
            2.05,
            89.4,
            "BackupDgAutostart_PackhouseLine_ats_12s_transfer_Lot071"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_072",
            "diesel_72h_reserve_reefertrunkline",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "HighOilGroundnut_BackupDgAutostart",
            155,
            3,
            1.0,
            92.8,
            "BackupDgAutostart_ReeferTrunkLine_diesel_72h_reserve_Lot072"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_073",
            "ammonia_leak_ppm_hyperlocaldarkstore",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "LeafyGreens_BackupDgAutostart",
            208,
            4,
            1.15,
            88.3,
            "BackupDgAutostart_HyperlocalDarkStore_ammonia_leak_ppm_Lot073"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_074",
            "compressor_head_psi_horecakitchensupply",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "BasmatiPaddy_BackupDgAutostart",
            271,
            5,
            1.3,
            83.8,
            "BackupDgAutostart_HorecaKitchenSupply_compressor_head_psi_Lot074"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_075",
            "pm_service_timer_mandispotauction",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "ExoticBerries_BackupDgAutostart",
            84,
            1,
            1.45,
            95.6,
            "BackupDgAutostart_MandiSpotAuction_pm_service_timer_Lot075"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_076",
            "ats_12s_transfer_pulpprocessingdiv",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "TableGrapes_BackupDgAutostart",
            45,
            2,
            1.6,
            92.8,
            "BackupDgAutostart_PulpProcessingDiv_ats_12s_transfer_Lot076"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_077",
            "diesel_72h_reserve_villagecollection",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "HighOilGroundnut_BackupDgAutostart",
            73,
            3,
            1.75,
            89.4,
            "BackupDgAutostart_VillageCollection_diesel_72h_reserve_Lot077"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_078",
            "ammonia_leak_ppm_hydrocoolingbay",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "LeafyGreens_BackupDgAutostart",
            116,
            4,
            1.9,
            92.8,
            "BackupDgAutostart_HydroCoolingBay_ammonia_leak_ppm_Lot078"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_079",
            "compressor_head_psi_controlledatmos",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "BasmatiPaddy_BackupDgAutostart",
            169,
            5,
            2.05,
            88.3,
            "BackupDgAutostart_ControlledAtmos_compressor_head_psi_Lot079"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_080",
            "pm_service_timer_citycrossdock",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "ExoticBerries_BackupDgAutostart",
            232,
            1,
            1.0,
            83.8,
            "BackupDgAutostart_CityCrossDock_pm_service_timer_Lot080"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_081",
            "ats_12s_transfer_kiranamorningdrop",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "TableGrapes_BackupDgAutostart",
            45,
            2,
            1.15,
            95.6,
            "BackupDgAutostart_KiranaMorningDrop_ats_12s_transfer_Lot081"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_082",
            "diesel_72h_reserve_directharvestbox",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "HighOilGroundnut_BackupDgAutostart",
            63,
            3,
            1.3,
            92.8,
            "BackupDgAutostart_DirectHarvestBox_diesel_72h_reserve_Lot082"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_083",
            "ammonia_leak_ppm_exportphytolane",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "LeafyGreens_BackupDgAutostart",
            91,
            4,
            1.45,
            89.4,
            "BackupDgAutostart_ExportPhytoLane_ammonia_leak_ppm_Lot083"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_084",
            "compressor_head_psi_foodbankrecovery",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "BasmatiPaddy_BackupDgAutostart",
            134,
            5,
            1.6,
            92.8,
            "BackupDgAutostart_FoodBankRecovery_compressor_head_psi_Lot084"
        ));
        return rows;
    }

    private static List<BackupDgAutostartControlSpec> loadSettlementStageSpecs() {
        List<BackupDgAutostartControlSpec> rows = new ArrayList<>(22);
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_085",
            "pm_service_timer_directharvestbox",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            247,
            1,
            1.75,
            85.0,
            "BackupDgAutostart_DirectHarvestBox_pm_service_timer_Lot085"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_086",
            "ats_12s_transfer_exportphytolane",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            60,
            2,
            1.9,
            96.8,
            "BackupDgAutostart_ExportPhytoLane_ats_12s_transfer_Lot086"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_087",
            "diesel_72h_reserve_foodbankrecovery",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            78,
            3,
            2.05,
            94.0,
            "BackupDgAutostart_FoodBankRecovery_diesel_72h_reserve_Lot087"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_088",
            "ammonia_leak_ppm_fpoaggregation",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            106,
            4,
            1.0,
            90.6,
            "BackupDgAutostart_FpoAggregation_ammonia_leak_ppm_Lot088"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_089",
            "compressor_head_psi_packhouseline",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            149,
            5,
            1.15,
            86.8,
            "BackupDgAutostart_PackhouseLine_compressor_head_psi_Lot089"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_090",
            "pm_service_timer_reefertrunkline",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            202,
            1,
            1.3,
            89.5,
            "BackupDgAutostart_ReeferTrunkLine_pm_service_timer_Lot090"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_091",
            "ats_12s_transfer_hyperlocaldarkstore",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            265,
            2,
            1.45,
            85.0,
            "BackupDgAutostart_HyperlocalDarkStore_ats_12s_transfer_Lot091"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_092",
            "diesel_72h_reserve_horecakitchensupply",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            78,
            3,
            1.6,
            96.8,
            "BackupDgAutostart_HorecaKitchenSupply_diesel_72h_reserve_Lot092"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_093",
            "ammonia_leak_ppm_mandispotauction",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            96,
            4,
            1.75,
            94.0,
            "BackupDgAutostart_MandiSpotAuction_ammonia_leak_ppm_Lot093"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_094",
            "compressor_head_psi_pulpprocessingdiv",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            124,
            5,
            1.9,
            90.6,
            "BackupDgAutostart_PulpProcessingDiv_compressor_head_psi_Lot094"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_095",
            "pm_service_timer_villagecollection",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            110,
            1,
            2.05,
            86.8,
            "BackupDgAutostart_VillageCollection_pm_service_timer_Lot095"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_096",
            "ats_12s_transfer_hydrocoolingbay",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            163,
            2,
            1.0,
            89.5,
            "BackupDgAutostart_HydroCoolingBay_ats_12s_transfer_Lot096"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_097",
            "diesel_72h_reserve_controlledatmos",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            226,
            3,
            1.15,
            85.0,
            "BackupDgAutostart_ControlledAtmos_diesel_72h_reserve_Lot097"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_098",
            "ammonia_leak_ppm_citycrossdock",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            39,
            4,
            1.3,
            96.8,
            "BackupDgAutostart_CityCrossDock_ammonia_leak_ppm_Lot098"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_099",
            "compressor_head_psi_kiranamorningdrop",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            57,
            5,
            1.45,
            94.0,
            "BackupDgAutostart_KiranaMorningDrop_compressor_head_psi_Lot099"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_100",
            "pm_service_timer_directharvestbox",
            "UPI_T1_SETTLE_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            85,
            1,
            1.6,
            90.6,
            "BackupDgAutostart_DirectHarvestBox_pm_service_timer_Lot100"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ats_12s_transfer_101",
            "ats_12s_transfer_exportphytolane",
            "IOT_LORA_POLL_BACKUPDGAUTOSTART",
            "SpiceCardamom_BackupDgAutostart",
            128,
            2,
            1.75,
            86.8,
            "BackupDgAutostart_ExportPhytoLane_ats_12s_transfer_Lot101"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_diesel_72h_reserve_102",
            "diesel_72h_reserve_foodbankrecovery",
            "VRP_MILK_RUN_BACKUPDGAUTOSTART",
            "CitrusOrchards_BackupDgAutostart",
            181,
            3,
            1.9,
            89.5,
            "BackupDgAutostart_FoodBankRecovery_diesel_72h_reserve_Lot102"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_ammonia_leak_ppm_103",
            "ammonia_leak_ppm_fpoaggregation",
            "COA_MRL_ASSAY_BACKUPDGAUTOSTART",
            "A2DairyColdChain_BackupDgAutostart",
            244,
            4,
            2.05,
            85.0,
            "BackupDgAutostart_FpoAggregation_ammonia_leak_ppm_Lot103"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_compressor_head_psi_104",
            "compressor_head_psi_packhouseline",
            "COLD_CHAIN_2_4C_BACKUPDGAUTOSTART",
            "SolanaceousVeg_BackupDgAutostart",
            57,
            5,
            1.0,
            96.8,
            "BackupDgAutostart_PackhouseLine_compressor_head_psi_Lot104"
        ));
        rows.add(new BackupDgAutostartControlSpec(
            "ac_backup_dg_autostart_pm_service_timer_105",
            "pm_service_timer_reefertrunkline",
            "FEFO_LOT_LOCK_BACKUPDGAUTOSTART",
            "DurumWheat_BackupDgAutostart",
            75,
            1,
            1.15,
            94.0,
            "BackupDgAutostart_ReeferTrunkLine_pm_service_timer_Lot105"
        ));
        return rows;
    }

    public double computeBackupDgAutostartAts12sTransferYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for BackupDgAutostart.ats_12s_transfer");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeBackupDgAutostartDiesel72hReserveYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for BackupDgAutostart.diesel_72h_reserve");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeBackupDgAutostartAmmoniaLeakPpmYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for BackupDgAutostart.ammonia_leak_ppm");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeBackupDgAutostartCompressorHeadPsiYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for BackupDgAutostart.compressor_head_psi");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeBackupDgAutostartPmServiceTimerYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for BackupDgAutostart.pm_service_timer");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
