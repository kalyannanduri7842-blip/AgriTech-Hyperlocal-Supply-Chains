package com.agriconnect.supplychain.consoleworkflows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class WarehouseWaveBoardChainEngine {

    public record WarehouseWaveBoardControlSpec(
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

    public record WarehouseWaveBoardComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<WarehouseWaveBoardControlSpec> exceptionsFound
    ) {}

    private final Map<String, WarehouseWaveBoardControlSpec> specLedger = new LinkedHashMap<>();

    public WarehouseWaveBoardChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<WarehouseWaveBoardControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public WarehouseWaveBoardComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<WarehouseWaveBoardControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new WarehouseWaveBoardComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<WarehouseWaveBoardControlSpec> loadHarvestStageSpecs() {
        List<WarehouseWaveBoardControlSpec> rows = new ArrayList<>(22);
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_001",
            "fefo_pick_highlight_fpoaggregation",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            48,
            2,
            1.15,
            96.4,
            "WarehouseWaveBoard_FpoAggregation_fefo_pick_highlight_Lot001"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_002",
            "expiry_amber_warn_packhouseline",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            76,
            3,
            1.3,
            93.0,
            "WarehouseWaveBoard_PackhouseLine_expiry_amber_warn_Lot002"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_003",
            "crate_scan_beep_reefertrunkline",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            119,
            4,
            1.45,
            89.2,
            "WarehouseWaveBoard_ReeferTrunkLine_crate_scan_beep_Lot003"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_004",
            "dock_assign_drag_hyperlocaldarkstore",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            172,
            5,
            1.6,
            84.7,
            "WarehouseWaveBoard_HyperlocalDarkStore_dock_assign_drag_Lot004"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_005",
            "shortage_modal_horecakitchensupply",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            235,
            1,
            1.75,
            80.2,
            "WarehouseWaveBoard_HorecaKitchenSupply_shortage_modal_Lot005"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_006",
            "fefo_pick_highlight_mandispotauction",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            48,
            2,
            1.9,
            97.0,
            "WarehouseWaveBoard_MandiSpotAuction_fefo_pick_highlight_Lot006"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_007",
            "expiry_amber_warn_pulpprocessingdiv",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            66,
            3,
            2.05,
            96.4,
            "WarehouseWaveBoard_PulpProcessingDiv_expiry_amber_warn_Lot007"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_008",
            "crate_scan_beep_villagecollection",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            94,
            4,
            1.0,
            93.0,
            "WarehouseWaveBoard_VillageCollection_crate_scan_beep_Lot008"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_009",
            "dock_assign_drag_hydrocoolingbay",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            137,
            5,
            1.15,
            89.2,
            "WarehouseWaveBoard_HydroCoolingBay_dock_assign_drag_Lot009"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_010",
            "shortage_modal_controlledatmos",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            190,
            1,
            1.3,
            84.7,
            "WarehouseWaveBoard_ControlledAtmos_shortage_modal_Lot010"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_011",
            "fefo_pick_highlight_citycrossdock",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            253,
            2,
            1.45,
            80.2,
            "WarehouseWaveBoard_CityCrossDock_fefo_pick_highlight_Lot011"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_012",
            "expiry_amber_warn_kiranamorningdrop",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            66,
            3,
            1.6,
            97.0,
            "WarehouseWaveBoard_KiranaMorningDrop_expiry_amber_warn_Lot012"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_013",
            "crate_scan_beep_directharvestbox",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            84,
            4,
            1.75,
            96.4,
            "WarehouseWaveBoard_DirectHarvestBox_crate_scan_beep_Lot013"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_014",
            "dock_assign_drag_exportphytolane",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            112,
            5,
            1.9,
            93.0,
            "WarehouseWaveBoard_ExportPhytoLane_dock_assign_drag_Lot014"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_015",
            "shortage_modal_foodbankrecovery",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            155,
            1,
            2.05,
            89.2,
            "WarehouseWaveBoard_FoodBankRecovery_shortage_modal_Lot015"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_016",
            "fefo_pick_highlight_fpoaggregation",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            208,
            2,
            1.0,
            84.7,
            "WarehouseWaveBoard_FpoAggregation_fefo_pick_highlight_Lot016"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_017",
            "expiry_amber_warn_packhouseline",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            271,
            3,
            1.15,
            80.2,
            "WarehouseWaveBoard_PackhouseLine_expiry_amber_warn_Lot017"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_018",
            "crate_scan_beep_reefertrunkline",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            84,
            4,
            1.3,
            97.0,
            "WarehouseWaveBoard_ReeferTrunkLine_crate_scan_beep_Lot018"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_019",
            "dock_assign_drag_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            45,
            5,
            1.45,
            96.4,
            "WarehouseWaveBoard_HyperlocalDarkStore_dock_assign_drag_Lot019"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_020",
            "shortage_modal_horecakitchensupply",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            73,
            1,
            1.6,
            93.0,
            "WarehouseWaveBoard_HorecaKitchenSupply_shortage_modal_Lot020"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_021",
            "fefo_pick_highlight_mandispotauction",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            116,
            2,
            1.75,
            89.2,
            "WarehouseWaveBoard_MandiSpotAuction_fefo_pick_highlight_Lot021"
        ));
        return rows;
    }

    private static List<WarehouseWaveBoardControlSpec> loadSortingStageSpecs() {
        List<WarehouseWaveBoardControlSpec> rows = new ArrayList<>(22);
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_022",
            "expiry_amber_warn_hyperlocaldarkstore",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "TableGrapes_WarehouseWaveBoard",
            229,
            3,
            1.9,
            81.4,
            "WarehouseWaveBoard_HyperlocalDarkStore_expiry_amber_warn_Lot022"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_023",
            "crate_scan_beep_horecakitchensupply",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "HighOilGroundnut_WarehouseWaveBoard",
            42,
            4,
            2.05,
            93.2,
            "WarehouseWaveBoard_HorecaKitchenSupply_crate_scan_beep_Lot023"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_024",
            "dock_assign_drag_mandispotauction",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "LeafyGreens_WarehouseWaveBoard",
            60,
            5,
            1.0,
            97.0,
            "WarehouseWaveBoard_MandiSpotAuction_dock_assign_drag_Lot024"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_025",
            "shortage_modal_pulpprocessingdiv",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "BasmatiPaddy_WarehouseWaveBoard",
            88,
            1,
            1.15,
            94.2,
            "WarehouseWaveBoard_PulpProcessingDiv_shortage_modal_Lot025"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_026",
            "fefo_pick_highlight_villagecollection",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "ExoticBerries_WarehouseWaveBoard",
            131,
            2,
            1.3,
            90.4,
            "WarehouseWaveBoard_VillageCollection_fefo_pick_highlight_Lot026"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_027",
            "expiry_amber_warn_hydrocoolingbay",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "TableGrapes_WarehouseWaveBoard",
            184,
            3,
            1.45,
            85.9,
            "WarehouseWaveBoard_HydroCoolingBay_expiry_amber_warn_Lot027"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_028",
            "crate_scan_beep_controlledatmos",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "HighOilGroundnut_WarehouseWaveBoard",
            247,
            4,
            1.6,
            81.4,
            "WarehouseWaveBoard_ControlledAtmos_crate_scan_beep_Lot028"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_029",
            "dock_assign_drag_citycrossdock",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "LeafyGreens_WarehouseWaveBoard",
            60,
            5,
            1.75,
            93.2,
            "WarehouseWaveBoard_CityCrossDock_dock_assign_drag_Lot029"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_030",
            "shortage_modal_kiranamorningdrop",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "BasmatiPaddy_WarehouseWaveBoard",
            78,
            1,
            1.9,
            97.0,
            "WarehouseWaveBoard_KiranaMorningDrop_shortage_modal_Lot030"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_031",
            "fefo_pick_highlight_directharvestbox",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "ExoticBerries_WarehouseWaveBoard",
            106,
            2,
            2.05,
            94.2,
            "WarehouseWaveBoard_DirectHarvestBox_fefo_pick_highlight_Lot031"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_032",
            "expiry_amber_warn_exportphytolane",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "TableGrapes_WarehouseWaveBoard",
            149,
            3,
            1.0,
            90.4,
            "WarehouseWaveBoard_ExportPhytoLane_expiry_amber_warn_Lot032"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_033",
            "crate_scan_beep_foodbankrecovery",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "HighOilGroundnut_WarehouseWaveBoard",
            202,
            4,
            1.15,
            85.9,
            "WarehouseWaveBoard_FoodBankRecovery_crate_scan_beep_Lot033"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_034",
            "dock_assign_drag_fpoaggregation",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "LeafyGreens_WarehouseWaveBoard",
            265,
            5,
            1.3,
            81.4,
            "WarehouseWaveBoard_FpoAggregation_dock_assign_drag_Lot034"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_035",
            "shortage_modal_packhouseline",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "BasmatiPaddy_WarehouseWaveBoard",
            78,
            1,
            1.45,
            93.2,
            "WarehouseWaveBoard_PackhouseLine_shortage_modal_Lot035"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_036",
            "fefo_pick_highlight_reefertrunkline",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "ExoticBerries_WarehouseWaveBoard",
            96,
            2,
            1.6,
            97.0,
            "WarehouseWaveBoard_ReeferTrunkLine_fefo_pick_highlight_Lot036"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_037",
            "expiry_amber_warn_hyperlocaldarkstore",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "TableGrapes_WarehouseWaveBoard",
            124,
            3,
            1.75,
            94.2,
            "WarehouseWaveBoard_HyperlocalDarkStore_expiry_amber_warn_Lot037"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_038",
            "crate_scan_beep_horecakitchensupply",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "HighOilGroundnut_WarehouseWaveBoard",
            110,
            4,
            1.9,
            90.4,
            "WarehouseWaveBoard_HorecaKitchenSupply_crate_scan_beep_Lot038"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_039",
            "dock_assign_drag_mandispotauction",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "LeafyGreens_WarehouseWaveBoard",
            163,
            5,
            2.05,
            85.9,
            "WarehouseWaveBoard_MandiSpotAuction_dock_assign_drag_Lot039"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_040",
            "shortage_modal_pulpprocessingdiv",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "BasmatiPaddy_WarehouseWaveBoard",
            226,
            1,
            1.0,
            81.4,
            "WarehouseWaveBoard_PulpProcessingDiv_shortage_modal_Lot040"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_041",
            "fefo_pick_highlight_villagecollection",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "ExoticBerries_WarehouseWaveBoard",
            39,
            2,
            1.15,
            93.2,
            "WarehouseWaveBoard_VillageCollection_fefo_pick_highlight_Lot041"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_042",
            "expiry_amber_warn_hydrocoolingbay",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "TableGrapes_WarehouseWaveBoard",
            57,
            3,
            1.3,
            97.0,
            "WarehouseWaveBoard_HydroCoolingBay_expiry_amber_warn_Lot042"
        ));
        return rows;
    }

    private static List<WarehouseWaveBoardControlSpec> loadColdTransitStageSpecs() {
        List<WarehouseWaveBoardControlSpec> rows = new ArrayList<>(22);
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_043",
            "crate_scan_beep_pulpprocessingdiv",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            125,
            4,
            1.45,
            91.6,
            "WarehouseWaveBoard_PulpProcessingDiv_crate_scan_beep_Lot043"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_044",
            "dock_assign_drag_villagecollection",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            178,
            5,
            1.6,
            87.1,
            "WarehouseWaveBoard_VillageCollection_dock_assign_drag_Lot044"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_045",
            "shortage_modal_hydrocoolingbay",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            241,
            1,
            1.75,
            82.6,
            "WarehouseWaveBoard_HydroCoolingBay_shortage_modal_Lot045"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_046",
            "fefo_pick_highlight_controlledatmos",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            54,
            2,
            1.9,
            94.4,
            "WarehouseWaveBoard_ControlledAtmos_fefo_pick_highlight_Lot046"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_047",
            "expiry_amber_warn_citycrossdock",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            72,
            3,
            2.05,
            91.6,
            "WarehouseWaveBoard_CityCrossDock_expiry_amber_warn_Lot047"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_048",
            "crate_scan_beep_kiranamorningdrop",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            100,
            4,
            1.0,
            95.4,
            "WarehouseWaveBoard_KiranaMorningDrop_crate_scan_beep_Lot048"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_049",
            "dock_assign_drag_directharvestbox",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            143,
            5,
            1.15,
            91.6,
            "WarehouseWaveBoard_DirectHarvestBox_dock_assign_drag_Lot049"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_050",
            "shortage_modal_exportphytolane",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            196,
            1,
            1.3,
            87.1,
            "WarehouseWaveBoard_ExportPhytoLane_shortage_modal_Lot050"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_051",
            "fefo_pick_highlight_foodbankrecovery",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            259,
            2,
            1.45,
            82.6,
            "WarehouseWaveBoard_FoodBankRecovery_fefo_pick_highlight_Lot051"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_052",
            "expiry_amber_warn_fpoaggregation",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            72,
            3,
            1.6,
            94.4,
            "WarehouseWaveBoard_FpoAggregation_expiry_amber_warn_Lot052"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_053",
            "crate_scan_beep_packhouseline",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            90,
            4,
            1.75,
            91.6,
            "WarehouseWaveBoard_PackhouseLine_crate_scan_beep_Lot053"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_054",
            "dock_assign_drag_reefertrunkline",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            118,
            5,
            1.9,
            95.4,
            "WarehouseWaveBoard_ReeferTrunkLine_dock_assign_drag_Lot054"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_055",
            "shortage_modal_hyperlocaldarkstore",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            161,
            1,
            2.05,
            91.6,
            "WarehouseWaveBoard_HyperlocalDarkStore_shortage_modal_Lot055"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_056",
            "fefo_pick_highlight_horecakitchensupply",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            214,
            2,
            1.0,
            87.1,
            "WarehouseWaveBoard_HorecaKitchenSupply_fefo_pick_highlight_Lot056"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_057",
            "expiry_amber_warn_mandispotauction",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            220,
            3,
            1.15,
            82.6,
            "WarehouseWaveBoard_MandiSpotAuction_expiry_amber_warn_Lot057"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_058",
            "crate_scan_beep_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            33,
            4,
            1.3,
            94.4,
            "WarehouseWaveBoard_PulpProcessingDiv_crate_scan_beep_Lot058"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_059",
            "dock_assign_drag_villagecollection",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            51,
            5,
            1.45,
            91.6,
            "WarehouseWaveBoard_VillageCollection_dock_assign_drag_Lot059"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_060",
            "shortage_modal_hydrocoolingbay",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            79,
            1,
            1.6,
            95.4,
            "WarehouseWaveBoard_HydroCoolingBay_shortage_modal_Lot060"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_061",
            "fefo_pick_highlight_controlledatmos",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            122,
            2,
            1.75,
            91.6,
            "WarehouseWaveBoard_ControlledAtmos_fefo_pick_highlight_Lot061"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_062",
            "expiry_amber_warn_citycrossdock",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            175,
            3,
            1.9,
            87.1,
            "WarehouseWaveBoard_CityCrossDock_expiry_amber_warn_Lot062"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_063",
            "crate_scan_beep_kiranamorningdrop",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            238,
            4,
            2.05,
            82.6,
            "WarehouseWaveBoard_KiranaMorningDrop_crate_scan_beep_Lot063"
        ));
        return rows;
    }

    private static List<WarehouseWaveBoardControlSpec> loadDarkStoreStageSpecs() {
        List<WarehouseWaveBoardControlSpec> rows = new ArrayList<>(22);
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_064",
            "dock_assign_drag_controlledatmos",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "BasmatiPaddy_WarehouseWaveBoard",
            66,
            5,
            1.0,
            92.8,
            "WarehouseWaveBoard_ControlledAtmos_dock_assign_drag_Lot064"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_065",
            "shortage_modal_citycrossdock",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "ExoticBerries_WarehouseWaveBoard",
            94,
            1,
            1.15,
            89.4,
            "WarehouseWaveBoard_CityCrossDock_shortage_modal_Lot065"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_066",
            "fefo_pick_highlight_kiranamorningdrop",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "TableGrapes_WarehouseWaveBoard",
            137,
            2,
            1.3,
            92.8,
            "WarehouseWaveBoard_KiranaMorningDrop_fefo_pick_highlight_Lot066"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_067",
            "expiry_amber_warn_directharvestbox",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "HighOilGroundnut_WarehouseWaveBoard",
            190,
            3,
            1.45,
            88.3,
            "WarehouseWaveBoard_DirectHarvestBox_expiry_amber_warn_Lot067"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_068",
            "crate_scan_beep_exportphytolane",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "LeafyGreens_WarehouseWaveBoard",
            253,
            4,
            1.6,
            83.8,
            "WarehouseWaveBoard_ExportPhytoLane_crate_scan_beep_Lot068"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_069",
            "dock_assign_drag_foodbankrecovery",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "BasmatiPaddy_WarehouseWaveBoard",
            66,
            5,
            1.75,
            95.6,
            "WarehouseWaveBoard_FoodBankRecovery_dock_assign_drag_Lot069"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_070",
            "shortage_modal_fpoaggregation",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "ExoticBerries_WarehouseWaveBoard",
            84,
            1,
            1.9,
            92.8,
            "WarehouseWaveBoard_FpoAggregation_shortage_modal_Lot070"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_071",
            "fefo_pick_highlight_packhouseline",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "TableGrapes_WarehouseWaveBoard",
            112,
            2,
            2.05,
            89.4,
            "WarehouseWaveBoard_PackhouseLine_fefo_pick_highlight_Lot071"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_072",
            "expiry_amber_warn_reefertrunkline",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "HighOilGroundnut_WarehouseWaveBoard",
            155,
            3,
            1.0,
            92.8,
            "WarehouseWaveBoard_ReeferTrunkLine_expiry_amber_warn_Lot072"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_073",
            "crate_scan_beep_hyperlocaldarkstore",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "LeafyGreens_WarehouseWaveBoard",
            208,
            4,
            1.15,
            88.3,
            "WarehouseWaveBoard_HyperlocalDarkStore_crate_scan_beep_Lot073"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_074",
            "dock_assign_drag_horecakitchensupply",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "BasmatiPaddy_WarehouseWaveBoard",
            271,
            5,
            1.3,
            83.8,
            "WarehouseWaveBoard_HorecaKitchenSupply_dock_assign_drag_Lot074"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_075",
            "shortage_modal_mandispotauction",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "ExoticBerries_WarehouseWaveBoard",
            84,
            1,
            1.45,
            95.6,
            "WarehouseWaveBoard_MandiSpotAuction_shortage_modal_Lot075"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_076",
            "fefo_pick_highlight_pulpprocessingdiv",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "TableGrapes_WarehouseWaveBoard",
            45,
            2,
            1.6,
            92.8,
            "WarehouseWaveBoard_PulpProcessingDiv_fefo_pick_highlight_Lot076"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_077",
            "expiry_amber_warn_villagecollection",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "HighOilGroundnut_WarehouseWaveBoard",
            73,
            3,
            1.75,
            89.4,
            "WarehouseWaveBoard_VillageCollection_expiry_amber_warn_Lot077"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_078",
            "crate_scan_beep_hydrocoolingbay",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "LeafyGreens_WarehouseWaveBoard",
            116,
            4,
            1.9,
            92.8,
            "WarehouseWaveBoard_HydroCoolingBay_crate_scan_beep_Lot078"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_079",
            "dock_assign_drag_controlledatmos",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "BasmatiPaddy_WarehouseWaveBoard",
            169,
            5,
            2.05,
            88.3,
            "WarehouseWaveBoard_ControlledAtmos_dock_assign_drag_Lot079"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_080",
            "shortage_modal_citycrossdock",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "ExoticBerries_WarehouseWaveBoard",
            232,
            1,
            1.0,
            83.8,
            "WarehouseWaveBoard_CityCrossDock_shortage_modal_Lot080"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_081",
            "fefo_pick_highlight_kiranamorningdrop",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "TableGrapes_WarehouseWaveBoard",
            45,
            2,
            1.15,
            95.6,
            "WarehouseWaveBoard_KiranaMorningDrop_fefo_pick_highlight_Lot081"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_082",
            "expiry_amber_warn_directharvestbox",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "HighOilGroundnut_WarehouseWaveBoard",
            63,
            3,
            1.3,
            92.8,
            "WarehouseWaveBoard_DirectHarvestBox_expiry_amber_warn_Lot082"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_083",
            "crate_scan_beep_exportphytolane",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "LeafyGreens_WarehouseWaveBoard",
            91,
            4,
            1.45,
            89.4,
            "WarehouseWaveBoard_ExportPhytoLane_crate_scan_beep_Lot083"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_084",
            "dock_assign_drag_foodbankrecovery",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "BasmatiPaddy_WarehouseWaveBoard",
            134,
            5,
            1.6,
            92.8,
            "WarehouseWaveBoard_FoodBankRecovery_dock_assign_drag_Lot084"
        ));
        return rows;
    }

    private static List<WarehouseWaveBoardControlSpec> loadSettlementStageSpecs() {
        List<WarehouseWaveBoardControlSpec> rows = new ArrayList<>(22);
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_085",
            "shortage_modal_directharvestbox",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            247,
            1,
            1.75,
            85.0,
            "WarehouseWaveBoard_DirectHarvestBox_shortage_modal_Lot085"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_086",
            "fefo_pick_highlight_exportphytolane",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            60,
            2,
            1.9,
            96.8,
            "WarehouseWaveBoard_ExportPhytoLane_fefo_pick_highlight_Lot086"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_087",
            "expiry_amber_warn_foodbankrecovery",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            78,
            3,
            2.05,
            94.0,
            "WarehouseWaveBoard_FoodBankRecovery_expiry_amber_warn_Lot087"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_088",
            "crate_scan_beep_fpoaggregation",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            106,
            4,
            1.0,
            90.6,
            "WarehouseWaveBoard_FpoAggregation_crate_scan_beep_Lot088"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_089",
            "dock_assign_drag_packhouseline",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            149,
            5,
            1.15,
            86.8,
            "WarehouseWaveBoard_PackhouseLine_dock_assign_drag_Lot089"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_090",
            "shortage_modal_reefertrunkline",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            202,
            1,
            1.3,
            89.5,
            "WarehouseWaveBoard_ReeferTrunkLine_shortage_modal_Lot090"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_091",
            "fefo_pick_highlight_hyperlocaldarkstore",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            265,
            2,
            1.45,
            85.0,
            "WarehouseWaveBoard_HyperlocalDarkStore_fefo_pick_highlight_Lot091"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_092",
            "expiry_amber_warn_horecakitchensupply",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            78,
            3,
            1.6,
            96.8,
            "WarehouseWaveBoard_HorecaKitchenSupply_expiry_amber_warn_Lot092"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_093",
            "crate_scan_beep_mandispotauction",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            96,
            4,
            1.75,
            94.0,
            "WarehouseWaveBoard_MandiSpotAuction_crate_scan_beep_Lot093"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_094",
            "dock_assign_drag_pulpprocessingdiv",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            124,
            5,
            1.9,
            90.6,
            "WarehouseWaveBoard_PulpProcessingDiv_dock_assign_drag_Lot094"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_095",
            "shortage_modal_villagecollection",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            110,
            1,
            2.05,
            86.8,
            "WarehouseWaveBoard_VillageCollection_shortage_modal_Lot095"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_096",
            "fefo_pick_highlight_hydrocoolingbay",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            163,
            2,
            1.0,
            89.5,
            "WarehouseWaveBoard_HydroCoolingBay_fefo_pick_highlight_Lot096"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_097",
            "expiry_amber_warn_controlledatmos",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            226,
            3,
            1.15,
            85.0,
            "WarehouseWaveBoard_ControlledAtmos_expiry_amber_warn_Lot097"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_098",
            "crate_scan_beep_citycrossdock",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            39,
            4,
            1.3,
            96.8,
            "WarehouseWaveBoard_CityCrossDock_crate_scan_beep_Lot098"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_099",
            "dock_assign_drag_kiranamorningdrop",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            57,
            5,
            1.45,
            94.0,
            "WarehouseWaveBoard_KiranaMorningDrop_dock_assign_drag_Lot099"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_100",
            "shortage_modal_directharvestbox",
            "UPI_T1_SETTLE_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            85,
            1,
            1.6,
            90.6,
            "WarehouseWaveBoard_DirectHarvestBox_shortage_modal_Lot100"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_fefo_pick_highlight_101",
            "fefo_pick_highlight_exportphytolane",
            "IOT_LORA_POLL_WAREHOUSEWAVEBOARD",
            "SpiceCardamom_WarehouseWaveBoard",
            128,
            2,
            1.75,
            86.8,
            "WarehouseWaveBoard_ExportPhytoLane_fefo_pick_highlight_Lot101"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_expiry_amber_warn_102",
            "expiry_amber_warn_foodbankrecovery",
            "VRP_MILK_RUN_WAREHOUSEWAVEBOARD",
            "CitrusOrchards_WarehouseWaveBoard",
            181,
            3,
            1.9,
            89.5,
            "WarehouseWaveBoard_FoodBankRecovery_expiry_amber_warn_Lot102"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_crate_scan_beep_103",
            "crate_scan_beep_fpoaggregation",
            "COA_MRL_ASSAY_WAREHOUSEWAVEBOARD",
            "A2DairyColdChain_WarehouseWaveBoard",
            244,
            4,
            2.05,
            85.0,
            "WarehouseWaveBoard_FpoAggregation_crate_scan_beep_Lot103"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_dock_assign_drag_104",
            "dock_assign_drag_packhouseline",
            "COLD_CHAIN_2_4C_WAREHOUSEWAVEBOARD",
            "SolanaceousVeg_WarehouseWaveBoard",
            57,
            5,
            1.0,
            96.8,
            "WarehouseWaveBoard_PackhouseLine_dock_assign_drag_Lot104"
        ));
        rows.add(new WarehouseWaveBoardControlSpec(
            "ac_warehouse_wave_board_shortage_modal_105",
            "shortage_modal_reefertrunkline",
            "FEFO_LOT_LOCK_WAREHOUSEWAVEBOARD",
            "DurumWheat_WarehouseWaveBoard",
            75,
            1,
            1.15,
            94.0,
            "WarehouseWaveBoard_ReeferTrunkLine_shortage_modal_Lot105"
        ));
        return rows;
    }

    public double computeWarehouseWaveBoardFefoPickHighlightYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WarehouseWaveBoard.fefo_pick_highlight");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWarehouseWaveBoardExpiryAmberWarnYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WarehouseWaveBoard.expiry_amber_warn");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWarehouseWaveBoardCrateScanBeepYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WarehouseWaveBoard.crate_scan_beep");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWarehouseWaveBoardDockAssignDragYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WarehouseWaveBoard.dock_assign_drag");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWarehouseWaveBoardShortageModalYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WarehouseWaveBoard.shortage_modal");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
