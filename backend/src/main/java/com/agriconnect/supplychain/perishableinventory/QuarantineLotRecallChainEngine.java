package com.agriconnect.supplychain.perishableinventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class QuarantineLotRecallChainEngine {

    public record QuarantineLotRecallControlSpec(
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

    public record QuarantineLotRecallComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<QuarantineLotRecallControlSpec> exceptionsFound
    ) {}

    private final Map<String, QuarantineLotRecallControlSpec> specLedger = new LinkedHashMap<>();

    public QuarantineLotRecallChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<QuarantineLotRecallControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public QuarantineLotRecallComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<QuarantineLotRecallControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new QuarantineLotRecallComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<QuarantineLotRecallControlSpec> loadHarvestStageSpecs() {
        List<QuarantineLotRecallControlSpec> rows = new ArrayList<>(22);
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_001",
            "trace_lot_lockout_fpoaggregation",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            48,
            2,
            1.15,
            96.4,
            "QuarantineLotRecall_FpoAggregation_trace_lot_lockout_Lot001"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_002",
            "store_pull_blast_packhouseline",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            76,
            3,
            1.3,
            93.0,
            "QuarantineLotRecall_PackhouseLine_store_pull_blast_Lot002"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_003",
            "pos_scan_block_reefertrunkline",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            119,
            4,
            1.45,
            89.2,
            "QuarantineLotRecall_ReeferTrunkLine_pos_scan_block_Lot003"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_004",
            "disposal_manifest_hyperlocaldarkstore",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            172,
            5,
            1.6,
            84.7,
            "QuarantineLotRecall_HyperlocalDarkStore_disposal_manifest_Lot004"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_005",
            "supplier_debit_horecakitchensupply",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            235,
            1,
            1.75,
            80.2,
            "QuarantineLotRecall_HorecaKitchenSupply_supplier_debit_Lot005"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_006",
            "trace_lot_lockout_mandispotauction",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            48,
            2,
            1.9,
            97.0,
            "QuarantineLotRecall_MandiSpotAuction_trace_lot_lockout_Lot006"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_007",
            "store_pull_blast_pulpprocessingdiv",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            66,
            3,
            2.05,
            96.4,
            "QuarantineLotRecall_PulpProcessingDiv_store_pull_blast_Lot007"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_008",
            "pos_scan_block_villagecollection",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            94,
            4,
            1.0,
            93.0,
            "QuarantineLotRecall_VillageCollection_pos_scan_block_Lot008"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_009",
            "disposal_manifest_hydrocoolingbay",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            137,
            5,
            1.15,
            89.2,
            "QuarantineLotRecall_HydroCoolingBay_disposal_manifest_Lot009"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_010",
            "supplier_debit_controlledatmos",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            190,
            1,
            1.3,
            84.7,
            "QuarantineLotRecall_ControlledAtmos_supplier_debit_Lot010"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_011",
            "trace_lot_lockout_citycrossdock",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            253,
            2,
            1.45,
            80.2,
            "QuarantineLotRecall_CityCrossDock_trace_lot_lockout_Lot011"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_012",
            "store_pull_blast_kiranamorningdrop",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            66,
            3,
            1.6,
            97.0,
            "QuarantineLotRecall_KiranaMorningDrop_store_pull_blast_Lot012"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_013",
            "pos_scan_block_directharvestbox",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            84,
            4,
            1.75,
            96.4,
            "QuarantineLotRecall_DirectHarvestBox_pos_scan_block_Lot013"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_014",
            "disposal_manifest_exportphytolane",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            112,
            5,
            1.9,
            93.0,
            "QuarantineLotRecall_ExportPhytoLane_disposal_manifest_Lot014"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_015",
            "supplier_debit_foodbankrecovery",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            155,
            1,
            2.05,
            89.2,
            "QuarantineLotRecall_FoodBankRecovery_supplier_debit_Lot015"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_016",
            "trace_lot_lockout_fpoaggregation",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            208,
            2,
            1.0,
            84.7,
            "QuarantineLotRecall_FpoAggregation_trace_lot_lockout_Lot016"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_017",
            "store_pull_blast_packhouseline",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            271,
            3,
            1.15,
            80.2,
            "QuarantineLotRecall_PackhouseLine_store_pull_blast_Lot017"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_018",
            "pos_scan_block_reefertrunkline",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            84,
            4,
            1.3,
            97.0,
            "QuarantineLotRecall_ReeferTrunkLine_pos_scan_block_Lot018"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_019",
            "disposal_manifest_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            45,
            5,
            1.45,
            96.4,
            "QuarantineLotRecall_HyperlocalDarkStore_disposal_manifest_Lot019"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_020",
            "supplier_debit_horecakitchensupply",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            73,
            1,
            1.6,
            93.0,
            "QuarantineLotRecall_HorecaKitchenSupply_supplier_debit_Lot020"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_021",
            "trace_lot_lockout_mandispotauction",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            116,
            2,
            1.75,
            89.2,
            "QuarantineLotRecall_MandiSpotAuction_trace_lot_lockout_Lot021"
        ));
        return rows;
    }

    private static List<QuarantineLotRecallControlSpec> loadSortingStageSpecs() {
        List<QuarantineLotRecallControlSpec> rows = new ArrayList<>(22);
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_022",
            "store_pull_blast_hyperlocaldarkstore",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "TableGrapes_QuarantineLotRecall",
            229,
            3,
            1.9,
            81.4,
            "QuarantineLotRecall_HyperlocalDarkStore_store_pull_blast_Lot022"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_023",
            "pos_scan_block_horecakitchensupply",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "HighOilGroundnut_QuarantineLotRecall",
            42,
            4,
            2.05,
            93.2,
            "QuarantineLotRecall_HorecaKitchenSupply_pos_scan_block_Lot023"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_024",
            "disposal_manifest_mandispotauction",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "LeafyGreens_QuarantineLotRecall",
            60,
            5,
            1.0,
            97.0,
            "QuarantineLotRecall_MandiSpotAuction_disposal_manifest_Lot024"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_025",
            "supplier_debit_pulpprocessingdiv",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "BasmatiPaddy_QuarantineLotRecall",
            88,
            1,
            1.15,
            94.2,
            "QuarantineLotRecall_PulpProcessingDiv_supplier_debit_Lot025"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_026",
            "trace_lot_lockout_villagecollection",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "ExoticBerries_QuarantineLotRecall",
            131,
            2,
            1.3,
            90.4,
            "QuarantineLotRecall_VillageCollection_trace_lot_lockout_Lot026"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_027",
            "store_pull_blast_hydrocoolingbay",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "TableGrapes_QuarantineLotRecall",
            184,
            3,
            1.45,
            85.9,
            "QuarantineLotRecall_HydroCoolingBay_store_pull_blast_Lot027"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_028",
            "pos_scan_block_controlledatmos",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "HighOilGroundnut_QuarantineLotRecall",
            247,
            4,
            1.6,
            81.4,
            "QuarantineLotRecall_ControlledAtmos_pos_scan_block_Lot028"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_029",
            "disposal_manifest_citycrossdock",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "LeafyGreens_QuarantineLotRecall",
            60,
            5,
            1.75,
            93.2,
            "QuarantineLotRecall_CityCrossDock_disposal_manifest_Lot029"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_030",
            "supplier_debit_kiranamorningdrop",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "BasmatiPaddy_QuarantineLotRecall",
            78,
            1,
            1.9,
            97.0,
            "QuarantineLotRecall_KiranaMorningDrop_supplier_debit_Lot030"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_031",
            "trace_lot_lockout_directharvestbox",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "ExoticBerries_QuarantineLotRecall",
            106,
            2,
            2.05,
            94.2,
            "QuarantineLotRecall_DirectHarvestBox_trace_lot_lockout_Lot031"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_032",
            "store_pull_blast_exportphytolane",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "TableGrapes_QuarantineLotRecall",
            149,
            3,
            1.0,
            90.4,
            "QuarantineLotRecall_ExportPhytoLane_store_pull_blast_Lot032"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_033",
            "pos_scan_block_foodbankrecovery",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "HighOilGroundnut_QuarantineLotRecall",
            202,
            4,
            1.15,
            85.9,
            "QuarantineLotRecall_FoodBankRecovery_pos_scan_block_Lot033"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_034",
            "disposal_manifest_fpoaggregation",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "LeafyGreens_QuarantineLotRecall",
            265,
            5,
            1.3,
            81.4,
            "QuarantineLotRecall_FpoAggregation_disposal_manifest_Lot034"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_035",
            "supplier_debit_packhouseline",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "BasmatiPaddy_QuarantineLotRecall",
            78,
            1,
            1.45,
            93.2,
            "QuarantineLotRecall_PackhouseLine_supplier_debit_Lot035"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_036",
            "trace_lot_lockout_reefertrunkline",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "ExoticBerries_QuarantineLotRecall",
            96,
            2,
            1.6,
            97.0,
            "QuarantineLotRecall_ReeferTrunkLine_trace_lot_lockout_Lot036"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_037",
            "store_pull_blast_hyperlocaldarkstore",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "TableGrapes_QuarantineLotRecall",
            124,
            3,
            1.75,
            94.2,
            "QuarantineLotRecall_HyperlocalDarkStore_store_pull_blast_Lot037"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_038",
            "pos_scan_block_horecakitchensupply",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "HighOilGroundnut_QuarantineLotRecall",
            110,
            4,
            1.9,
            90.4,
            "QuarantineLotRecall_HorecaKitchenSupply_pos_scan_block_Lot038"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_039",
            "disposal_manifest_mandispotauction",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "LeafyGreens_QuarantineLotRecall",
            163,
            5,
            2.05,
            85.9,
            "QuarantineLotRecall_MandiSpotAuction_disposal_manifest_Lot039"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_040",
            "supplier_debit_pulpprocessingdiv",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "BasmatiPaddy_QuarantineLotRecall",
            226,
            1,
            1.0,
            81.4,
            "QuarantineLotRecall_PulpProcessingDiv_supplier_debit_Lot040"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_041",
            "trace_lot_lockout_villagecollection",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "ExoticBerries_QuarantineLotRecall",
            39,
            2,
            1.15,
            93.2,
            "QuarantineLotRecall_VillageCollection_trace_lot_lockout_Lot041"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_042",
            "store_pull_blast_hydrocoolingbay",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "TableGrapes_QuarantineLotRecall",
            57,
            3,
            1.3,
            97.0,
            "QuarantineLotRecall_HydroCoolingBay_store_pull_blast_Lot042"
        ));
        return rows;
    }

    private static List<QuarantineLotRecallControlSpec> loadColdTransitStageSpecs() {
        List<QuarantineLotRecallControlSpec> rows = new ArrayList<>(22);
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_043",
            "pos_scan_block_pulpprocessingdiv",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            125,
            4,
            1.45,
            91.6,
            "QuarantineLotRecall_PulpProcessingDiv_pos_scan_block_Lot043"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_044",
            "disposal_manifest_villagecollection",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            178,
            5,
            1.6,
            87.1,
            "QuarantineLotRecall_VillageCollection_disposal_manifest_Lot044"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_045",
            "supplier_debit_hydrocoolingbay",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            241,
            1,
            1.75,
            82.6,
            "QuarantineLotRecall_HydroCoolingBay_supplier_debit_Lot045"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_046",
            "trace_lot_lockout_controlledatmos",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            54,
            2,
            1.9,
            94.4,
            "QuarantineLotRecall_ControlledAtmos_trace_lot_lockout_Lot046"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_047",
            "store_pull_blast_citycrossdock",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            72,
            3,
            2.05,
            91.6,
            "QuarantineLotRecall_CityCrossDock_store_pull_blast_Lot047"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_048",
            "pos_scan_block_kiranamorningdrop",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            100,
            4,
            1.0,
            95.4,
            "QuarantineLotRecall_KiranaMorningDrop_pos_scan_block_Lot048"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_049",
            "disposal_manifest_directharvestbox",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            143,
            5,
            1.15,
            91.6,
            "QuarantineLotRecall_DirectHarvestBox_disposal_manifest_Lot049"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_050",
            "supplier_debit_exportphytolane",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            196,
            1,
            1.3,
            87.1,
            "QuarantineLotRecall_ExportPhytoLane_supplier_debit_Lot050"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_051",
            "trace_lot_lockout_foodbankrecovery",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            259,
            2,
            1.45,
            82.6,
            "QuarantineLotRecall_FoodBankRecovery_trace_lot_lockout_Lot051"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_052",
            "store_pull_blast_fpoaggregation",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            72,
            3,
            1.6,
            94.4,
            "QuarantineLotRecall_FpoAggregation_store_pull_blast_Lot052"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_053",
            "pos_scan_block_packhouseline",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            90,
            4,
            1.75,
            91.6,
            "QuarantineLotRecall_PackhouseLine_pos_scan_block_Lot053"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_054",
            "disposal_manifest_reefertrunkline",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            118,
            5,
            1.9,
            95.4,
            "QuarantineLotRecall_ReeferTrunkLine_disposal_manifest_Lot054"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_055",
            "supplier_debit_hyperlocaldarkstore",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            161,
            1,
            2.05,
            91.6,
            "QuarantineLotRecall_HyperlocalDarkStore_supplier_debit_Lot055"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_056",
            "trace_lot_lockout_horecakitchensupply",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            214,
            2,
            1.0,
            87.1,
            "QuarantineLotRecall_HorecaKitchenSupply_trace_lot_lockout_Lot056"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_057",
            "store_pull_blast_mandispotauction",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            220,
            3,
            1.15,
            82.6,
            "QuarantineLotRecall_MandiSpotAuction_store_pull_blast_Lot057"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_058",
            "pos_scan_block_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            33,
            4,
            1.3,
            94.4,
            "QuarantineLotRecall_PulpProcessingDiv_pos_scan_block_Lot058"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_059",
            "disposal_manifest_villagecollection",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            51,
            5,
            1.45,
            91.6,
            "QuarantineLotRecall_VillageCollection_disposal_manifest_Lot059"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_060",
            "supplier_debit_hydrocoolingbay",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            79,
            1,
            1.6,
            95.4,
            "QuarantineLotRecall_HydroCoolingBay_supplier_debit_Lot060"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_061",
            "trace_lot_lockout_controlledatmos",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            122,
            2,
            1.75,
            91.6,
            "QuarantineLotRecall_ControlledAtmos_trace_lot_lockout_Lot061"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_062",
            "store_pull_blast_citycrossdock",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            175,
            3,
            1.9,
            87.1,
            "QuarantineLotRecall_CityCrossDock_store_pull_blast_Lot062"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_063",
            "pos_scan_block_kiranamorningdrop",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            238,
            4,
            2.05,
            82.6,
            "QuarantineLotRecall_KiranaMorningDrop_pos_scan_block_Lot063"
        ));
        return rows;
    }

    private static List<QuarantineLotRecallControlSpec> loadDarkStoreStageSpecs() {
        List<QuarantineLotRecallControlSpec> rows = new ArrayList<>(22);
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_064",
            "disposal_manifest_controlledatmos",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "BasmatiPaddy_QuarantineLotRecall",
            66,
            5,
            1.0,
            92.8,
            "QuarantineLotRecall_ControlledAtmos_disposal_manifest_Lot064"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_065",
            "supplier_debit_citycrossdock",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "ExoticBerries_QuarantineLotRecall",
            94,
            1,
            1.15,
            89.4,
            "QuarantineLotRecall_CityCrossDock_supplier_debit_Lot065"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_066",
            "trace_lot_lockout_kiranamorningdrop",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "TableGrapes_QuarantineLotRecall",
            137,
            2,
            1.3,
            92.8,
            "QuarantineLotRecall_KiranaMorningDrop_trace_lot_lockout_Lot066"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_067",
            "store_pull_blast_directharvestbox",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "HighOilGroundnut_QuarantineLotRecall",
            190,
            3,
            1.45,
            88.3,
            "QuarantineLotRecall_DirectHarvestBox_store_pull_blast_Lot067"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_068",
            "pos_scan_block_exportphytolane",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "LeafyGreens_QuarantineLotRecall",
            253,
            4,
            1.6,
            83.8,
            "QuarantineLotRecall_ExportPhytoLane_pos_scan_block_Lot068"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_069",
            "disposal_manifest_foodbankrecovery",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "BasmatiPaddy_QuarantineLotRecall",
            66,
            5,
            1.75,
            95.6,
            "QuarantineLotRecall_FoodBankRecovery_disposal_manifest_Lot069"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_070",
            "supplier_debit_fpoaggregation",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "ExoticBerries_QuarantineLotRecall",
            84,
            1,
            1.9,
            92.8,
            "QuarantineLotRecall_FpoAggregation_supplier_debit_Lot070"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_071",
            "trace_lot_lockout_packhouseline",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "TableGrapes_QuarantineLotRecall",
            112,
            2,
            2.05,
            89.4,
            "QuarantineLotRecall_PackhouseLine_trace_lot_lockout_Lot071"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_072",
            "store_pull_blast_reefertrunkline",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "HighOilGroundnut_QuarantineLotRecall",
            155,
            3,
            1.0,
            92.8,
            "QuarantineLotRecall_ReeferTrunkLine_store_pull_blast_Lot072"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_073",
            "pos_scan_block_hyperlocaldarkstore",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "LeafyGreens_QuarantineLotRecall",
            208,
            4,
            1.15,
            88.3,
            "QuarantineLotRecall_HyperlocalDarkStore_pos_scan_block_Lot073"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_074",
            "disposal_manifest_horecakitchensupply",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "BasmatiPaddy_QuarantineLotRecall",
            271,
            5,
            1.3,
            83.8,
            "QuarantineLotRecall_HorecaKitchenSupply_disposal_manifest_Lot074"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_075",
            "supplier_debit_mandispotauction",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "ExoticBerries_QuarantineLotRecall",
            84,
            1,
            1.45,
            95.6,
            "QuarantineLotRecall_MandiSpotAuction_supplier_debit_Lot075"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_076",
            "trace_lot_lockout_pulpprocessingdiv",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "TableGrapes_QuarantineLotRecall",
            45,
            2,
            1.6,
            92.8,
            "QuarantineLotRecall_PulpProcessingDiv_trace_lot_lockout_Lot076"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_077",
            "store_pull_blast_villagecollection",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "HighOilGroundnut_QuarantineLotRecall",
            73,
            3,
            1.75,
            89.4,
            "QuarantineLotRecall_VillageCollection_store_pull_blast_Lot077"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_078",
            "pos_scan_block_hydrocoolingbay",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "LeafyGreens_QuarantineLotRecall",
            116,
            4,
            1.9,
            92.8,
            "QuarantineLotRecall_HydroCoolingBay_pos_scan_block_Lot078"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_079",
            "disposal_manifest_controlledatmos",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "BasmatiPaddy_QuarantineLotRecall",
            169,
            5,
            2.05,
            88.3,
            "QuarantineLotRecall_ControlledAtmos_disposal_manifest_Lot079"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_080",
            "supplier_debit_citycrossdock",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "ExoticBerries_QuarantineLotRecall",
            232,
            1,
            1.0,
            83.8,
            "QuarantineLotRecall_CityCrossDock_supplier_debit_Lot080"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_081",
            "trace_lot_lockout_kiranamorningdrop",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "TableGrapes_QuarantineLotRecall",
            45,
            2,
            1.15,
            95.6,
            "QuarantineLotRecall_KiranaMorningDrop_trace_lot_lockout_Lot081"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_082",
            "store_pull_blast_directharvestbox",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "HighOilGroundnut_QuarantineLotRecall",
            63,
            3,
            1.3,
            92.8,
            "QuarantineLotRecall_DirectHarvestBox_store_pull_blast_Lot082"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_083",
            "pos_scan_block_exportphytolane",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "LeafyGreens_QuarantineLotRecall",
            91,
            4,
            1.45,
            89.4,
            "QuarantineLotRecall_ExportPhytoLane_pos_scan_block_Lot083"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_084",
            "disposal_manifest_foodbankrecovery",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "BasmatiPaddy_QuarantineLotRecall",
            134,
            5,
            1.6,
            92.8,
            "QuarantineLotRecall_FoodBankRecovery_disposal_manifest_Lot084"
        ));
        return rows;
    }

    private static List<QuarantineLotRecallControlSpec> loadSettlementStageSpecs() {
        List<QuarantineLotRecallControlSpec> rows = new ArrayList<>(22);
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_085",
            "supplier_debit_directharvestbox",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            247,
            1,
            1.75,
            85.0,
            "QuarantineLotRecall_DirectHarvestBox_supplier_debit_Lot085"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_086",
            "trace_lot_lockout_exportphytolane",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            60,
            2,
            1.9,
            96.8,
            "QuarantineLotRecall_ExportPhytoLane_trace_lot_lockout_Lot086"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_087",
            "store_pull_blast_foodbankrecovery",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            78,
            3,
            2.05,
            94.0,
            "QuarantineLotRecall_FoodBankRecovery_store_pull_blast_Lot087"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_088",
            "pos_scan_block_fpoaggregation",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            106,
            4,
            1.0,
            90.6,
            "QuarantineLotRecall_FpoAggregation_pos_scan_block_Lot088"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_089",
            "disposal_manifest_packhouseline",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            149,
            5,
            1.15,
            86.8,
            "QuarantineLotRecall_PackhouseLine_disposal_manifest_Lot089"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_090",
            "supplier_debit_reefertrunkline",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            202,
            1,
            1.3,
            89.5,
            "QuarantineLotRecall_ReeferTrunkLine_supplier_debit_Lot090"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_091",
            "trace_lot_lockout_hyperlocaldarkstore",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            265,
            2,
            1.45,
            85.0,
            "QuarantineLotRecall_HyperlocalDarkStore_trace_lot_lockout_Lot091"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_092",
            "store_pull_blast_horecakitchensupply",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            78,
            3,
            1.6,
            96.8,
            "QuarantineLotRecall_HorecaKitchenSupply_store_pull_blast_Lot092"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_093",
            "pos_scan_block_mandispotauction",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            96,
            4,
            1.75,
            94.0,
            "QuarantineLotRecall_MandiSpotAuction_pos_scan_block_Lot093"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_094",
            "disposal_manifest_pulpprocessingdiv",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            124,
            5,
            1.9,
            90.6,
            "QuarantineLotRecall_PulpProcessingDiv_disposal_manifest_Lot094"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_095",
            "supplier_debit_villagecollection",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            110,
            1,
            2.05,
            86.8,
            "QuarantineLotRecall_VillageCollection_supplier_debit_Lot095"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_096",
            "trace_lot_lockout_hydrocoolingbay",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            163,
            2,
            1.0,
            89.5,
            "QuarantineLotRecall_HydroCoolingBay_trace_lot_lockout_Lot096"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_097",
            "store_pull_blast_controlledatmos",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            226,
            3,
            1.15,
            85.0,
            "QuarantineLotRecall_ControlledAtmos_store_pull_blast_Lot097"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_098",
            "pos_scan_block_citycrossdock",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            39,
            4,
            1.3,
            96.8,
            "QuarantineLotRecall_CityCrossDock_pos_scan_block_Lot098"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_099",
            "disposal_manifest_kiranamorningdrop",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            57,
            5,
            1.45,
            94.0,
            "QuarantineLotRecall_KiranaMorningDrop_disposal_manifest_Lot099"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_100",
            "supplier_debit_directharvestbox",
            "UPI_T1_SETTLE_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            85,
            1,
            1.6,
            90.6,
            "QuarantineLotRecall_DirectHarvestBox_supplier_debit_Lot100"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_trace_lot_lockout_101",
            "trace_lot_lockout_exportphytolane",
            "IOT_LORA_POLL_QUARANTINELOTRECALL",
            "SpiceCardamom_QuarantineLotRecall",
            128,
            2,
            1.75,
            86.8,
            "QuarantineLotRecall_ExportPhytoLane_trace_lot_lockout_Lot101"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_store_pull_blast_102",
            "store_pull_blast_foodbankrecovery",
            "VRP_MILK_RUN_QUARANTINELOTRECALL",
            "CitrusOrchards_QuarantineLotRecall",
            181,
            3,
            1.9,
            89.5,
            "QuarantineLotRecall_FoodBankRecovery_store_pull_blast_Lot102"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_pos_scan_block_103",
            "pos_scan_block_fpoaggregation",
            "COA_MRL_ASSAY_QUARANTINELOTRECALL",
            "A2DairyColdChain_QuarantineLotRecall",
            244,
            4,
            2.05,
            85.0,
            "QuarantineLotRecall_FpoAggregation_pos_scan_block_Lot103"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_disposal_manifest_104",
            "disposal_manifest_packhouseline",
            "COLD_CHAIN_2_4C_QUARANTINELOTRECALL",
            "SolanaceousVeg_QuarantineLotRecall",
            57,
            5,
            1.0,
            96.8,
            "QuarantineLotRecall_PackhouseLine_disposal_manifest_Lot104"
        ));
        rows.add(new QuarantineLotRecallControlSpec(
            "ac_quarantine_lot_recall_supplier_debit_105",
            "supplier_debit_reefertrunkline",
            "FEFO_LOT_LOCK_QUARANTINELOTRECALL",
            "DurumWheat_QuarantineLotRecall",
            75,
            1,
            1.15,
            94.0,
            "QuarantineLotRecall_ReeferTrunkLine_supplier_debit_Lot105"
        ));
        return rows;
    }

    public double computeQuarantineLotRecallTraceLotLockoutYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for QuarantineLotRecall.trace_lot_lockout");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeQuarantineLotRecallStorePullBlastYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for QuarantineLotRecall.store_pull_blast");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeQuarantineLotRecallPosScanBlockYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for QuarantineLotRecall.pos_scan_block");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeQuarantineLotRecallDisposalManifestYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for QuarantineLotRecall.disposal_manifest");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeQuarantineLotRecallSupplierDebitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for QuarantineLotRecall.supplier_debit");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
