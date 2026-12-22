package com.agriconnect.supplychain.collectioncenters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HubCashReconcileChainEngine {

    public record HubCashReconcileControlSpec(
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

    public record HubCashReconcileComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<HubCashReconcileControlSpec> exceptionsFound
    ) {}

    private final Map<String, HubCashReconcileControlSpec> specLedger = new LinkedHashMap<>();

    public HubCashReconcileChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<HubCashReconcileControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public HubCashReconcileComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<HubCashReconcileControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new HubCashReconcileComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<HubCashReconcileControlSpec> loadHarvestStageSpecs() {
        List<HubCashReconcileControlSpec> rows = new ArrayList<>(22);
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_001",
            "instant_upi_payout_fpoaggregation",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            48,
            2,
            1.15,
            96.4,
            "HubCashReconcile_FpoAggregation_instant_upi_payout_Lot001"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_002",
            "mandi_cess_hold_packhouseline",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            76,
            3,
            1.3,
            93.0,
            "HubCashReconcile_PackhouseLine_mandi_cess_hold_Lot002"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_003",
            "drawer_float_limit_reefertrunkline",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            119,
            4,
            1.45,
            89.2,
            "HubCashReconcile_ReeferTrunkLine_drawer_float_limit_Lot003"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_004",
            "receipt_hash_match_hyperlocaldarkstore",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            172,
            5,
            1.6,
            84.7,
            "HubCashReconcile_HyperlocalDarkStore_receipt_hash_match_Lot004"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_005",
            "shift_audit_close_horecakitchensupply",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            235,
            1,
            1.75,
            80.2,
            "HubCashReconcile_HorecaKitchenSupply_shift_audit_close_Lot005"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_006",
            "instant_upi_payout_mandispotauction",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            48,
            2,
            1.9,
            97.0,
            "HubCashReconcile_MandiSpotAuction_instant_upi_payout_Lot006"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_007",
            "mandi_cess_hold_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            66,
            3,
            2.05,
            96.4,
            "HubCashReconcile_PulpProcessingDiv_mandi_cess_hold_Lot007"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_008",
            "drawer_float_limit_villagecollection",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            94,
            4,
            1.0,
            93.0,
            "HubCashReconcile_VillageCollection_drawer_float_limit_Lot008"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_009",
            "receipt_hash_match_hydrocoolingbay",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            137,
            5,
            1.15,
            89.2,
            "HubCashReconcile_HydroCoolingBay_receipt_hash_match_Lot009"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_010",
            "shift_audit_close_controlledatmos",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            190,
            1,
            1.3,
            84.7,
            "HubCashReconcile_ControlledAtmos_shift_audit_close_Lot010"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_011",
            "instant_upi_payout_citycrossdock",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            253,
            2,
            1.45,
            80.2,
            "HubCashReconcile_CityCrossDock_instant_upi_payout_Lot011"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_012",
            "mandi_cess_hold_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            66,
            3,
            1.6,
            97.0,
            "HubCashReconcile_KiranaMorningDrop_mandi_cess_hold_Lot012"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_013",
            "drawer_float_limit_directharvestbox",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            84,
            4,
            1.75,
            96.4,
            "HubCashReconcile_DirectHarvestBox_drawer_float_limit_Lot013"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_014",
            "receipt_hash_match_exportphytolane",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            112,
            5,
            1.9,
            93.0,
            "HubCashReconcile_ExportPhytoLane_receipt_hash_match_Lot014"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_015",
            "shift_audit_close_foodbankrecovery",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            155,
            1,
            2.05,
            89.2,
            "HubCashReconcile_FoodBankRecovery_shift_audit_close_Lot015"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_016",
            "instant_upi_payout_fpoaggregation",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            208,
            2,
            1.0,
            84.7,
            "HubCashReconcile_FpoAggregation_instant_upi_payout_Lot016"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_017",
            "mandi_cess_hold_packhouseline",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            271,
            3,
            1.15,
            80.2,
            "HubCashReconcile_PackhouseLine_mandi_cess_hold_Lot017"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_018",
            "drawer_float_limit_reefertrunkline",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            84,
            4,
            1.3,
            97.0,
            "HubCashReconcile_ReeferTrunkLine_drawer_float_limit_Lot018"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_019",
            "receipt_hash_match_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            45,
            5,
            1.45,
            96.4,
            "HubCashReconcile_HyperlocalDarkStore_receipt_hash_match_Lot019"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_020",
            "shift_audit_close_horecakitchensupply",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            73,
            1,
            1.6,
            93.0,
            "HubCashReconcile_HorecaKitchenSupply_shift_audit_close_Lot020"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_021",
            "instant_upi_payout_mandispotauction",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            116,
            2,
            1.75,
            89.2,
            "HubCashReconcile_MandiSpotAuction_instant_upi_payout_Lot021"
        ));
        return rows;
    }

    private static List<HubCashReconcileControlSpec> loadSortingStageSpecs() {
        List<HubCashReconcileControlSpec> rows = new ArrayList<>(22);
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_022",
            "mandi_cess_hold_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "TableGrapes_HubCashReconcile",
            229,
            3,
            1.9,
            81.4,
            "HubCashReconcile_HyperlocalDarkStore_mandi_cess_hold_Lot022"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_023",
            "drawer_float_limit_horecakitchensupply",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "HighOilGroundnut_HubCashReconcile",
            42,
            4,
            2.05,
            93.2,
            "HubCashReconcile_HorecaKitchenSupply_drawer_float_limit_Lot023"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_024",
            "receipt_hash_match_mandispotauction",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "LeafyGreens_HubCashReconcile",
            60,
            5,
            1.0,
            97.0,
            "HubCashReconcile_MandiSpotAuction_receipt_hash_match_Lot024"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_025",
            "shift_audit_close_pulpprocessingdiv",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "BasmatiPaddy_HubCashReconcile",
            88,
            1,
            1.15,
            94.2,
            "HubCashReconcile_PulpProcessingDiv_shift_audit_close_Lot025"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_026",
            "instant_upi_payout_villagecollection",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "ExoticBerries_HubCashReconcile",
            131,
            2,
            1.3,
            90.4,
            "HubCashReconcile_VillageCollection_instant_upi_payout_Lot026"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_027",
            "mandi_cess_hold_hydrocoolingbay",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "TableGrapes_HubCashReconcile",
            184,
            3,
            1.45,
            85.9,
            "HubCashReconcile_HydroCoolingBay_mandi_cess_hold_Lot027"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_028",
            "drawer_float_limit_controlledatmos",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "HighOilGroundnut_HubCashReconcile",
            247,
            4,
            1.6,
            81.4,
            "HubCashReconcile_ControlledAtmos_drawer_float_limit_Lot028"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_029",
            "receipt_hash_match_citycrossdock",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "LeafyGreens_HubCashReconcile",
            60,
            5,
            1.75,
            93.2,
            "HubCashReconcile_CityCrossDock_receipt_hash_match_Lot029"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_030",
            "shift_audit_close_kiranamorningdrop",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "BasmatiPaddy_HubCashReconcile",
            78,
            1,
            1.9,
            97.0,
            "HubCashReconcile_KiranaMorningDrop_shift_audit_close_Lot030"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_031",
            "instant_upi_payout_directharvestbox",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "ExoticBerries_HubCashReconcile",
            106,
            2,
            2.05,
            94.2,
            "HubCashReconcile_DirectHarvestBox_instant_upi_payout_Lot031"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_032",
            "mandi_cess_hold_exportphytolane",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "TableGrapes_HubCashReconcile",
            149,
            3,
            1.0,
            90.4,
            "HubCashReconcile_ExportPhytoLane_mandi_cess_hold_Lot032"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_033",
            "drawer_float_limit_foodbankrecovery",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "HighOilGroundnut_HubCashReconcile",
            202,
            4,
            1.15,
            85.9,
            "HubCashReconcile_FoodBankRecovery_drawer_float_limit_Lot033"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_034",
            "receipt_hash_match_fpoaggregation",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "LeafyGreens_HubCashReconcile",
            265,
            5,
            1.3,
            81.4,
            "HubCashReconcile_FpoAggregation_receipt_hash_match_Lot034"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_035",
            "shift_audit_close_packhouseline",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "BasmatiPaddy_HubCashReconcile",
            78,
            1,
            1.45,
            93.2,
            "HubCashReconcile_PackhouseLine_shift_audit_close_Lot035"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_036",
            "instant_upi_payout_reefertrunkline",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "ExoticBerries_HubCashReconcile",
            96,
            2,
            1.6,
            97.0,
            "HubCashReconcile_ReeferTrunkLine_instant_upi_payout_Lot036"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_037",
            "mandi_cess_hold_hyperlocaldarkstore",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "TableGrapes_HubCashReconcile",
            124,
            3,
            1.75,
            94.2,
            "HubCashReconcile_HyperlocalDarkStore_mandi_cess_hold_Lot037"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_038",
            "drawer_float_limit_horecakitchensupply",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "HighOilGroundnut_HubCashReconcile",
            110,
            4,
            1.9,
            90.4,
            "HubCashReconcile_HorecaKitchenSupply_drawer_float_limit_Lot038"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_039",
            "receipt_hash_match_mandispotauction",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "LeafyGreens_HubCashReconcile",
            163,
            5,
            2.05,
            85.9,
            "HubCashReconcile_MandiSpotAuction_receipt_hash_match_Lot039"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_040",
            "shift_audit_close_pulpprocessingdiv",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "BasmatiPaddy_HubCashReconcile",
            226,
            1,
            1.0,
            81.4,
            "HubCashReconcile_PulpProcessingDiv_shift_audit_close_Lot040"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_041",
            "instant_upi_payout_villagecollection",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "ExoticBerries_HubCashReconcile",
            39,
            2,
            1.15,
            93.2,
            "HubCashReconcile_VillageCollection_instant_upi_payout_Lot041"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_042",
            "mandi_cess_hold_hydrocoolingbay",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "TableGrapes_HubCashReconcile",
            57,
            3,
            1.3,
            97.0,
            "HubCashReconcile_HydroCoolingBay_mandi_cess_hold_Lot042"
        ));
        return rows;
    }

    private static List<HubCashReconcileControlSpec> loadColdTransitStageSpecs() {
        List<HubCashReconcileControlSpec> rows = new ArrayList<>(22);
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_043",
            "drawer_float_limit_pulpprocessingdiv",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            125,
            4,
            1.45,
            91.6,
            "HubCashReconcile_PulpProcessingDiv_drawer_float_limit_Lot043"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_044",
            "receipt_hash_match_villagecollection",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            178,
            5,
            1.6,
            87.1,
            "HubCashReconcile_VillageCollection_receipt_hash_match_Lot044"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_045",
            "shift_audit_close_hydrocoolingbay",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            241,
            1,
            1.75,
            82.6,
            "HubCashReconcile_HydroCoolingBay_shift_audit_close_Lot045"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_046",
            "instant_upi_payout_controlledatmos",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            54,
            2,
            1.9,
            94.4,
            "HubCashReconcile_ControlledAtmos_instant_upi_payout_Lot046"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_047",
            "mandi_cess_hold_citycrossdock",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            72,
            3,
            2.05,
            91.6,
            "HubCashReconcile_CityCrossDock_mandi_cess_hold_Lot047"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_048",
            "drawer_float_limit_kiranamorningdrop",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            100,
            4,
            1.0,
            95.4,
            "HubCashReconcile_KiranaMorningDrop_drawer_float_limit_Lot048"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_049",
            "receipt_hash_match_directharvestbox",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            143,
            5,
            1.15,
            91.6,
            "HubCashReconcile_DirectHarvestBox_receipt_hash_match_Lot049"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_050",
            "shift_audit_close_exportphytolane",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            196,
            1,
            1.3,
            87.1,
            "HubCashReconcile_ExportPhytoLane_shift_audit_close_Lot050"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_051",
            "instant_upi_payout_foodbankrecovery",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            259,
            2,
            1.45,
            82.6,
            "HubCashReconcile_FoodBankRecovery_instant_upi_payout_Lot051"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_052",
            "mandi_cess_hold_fpoaggregation",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            72,
            3,
            1.6,
            94.4,
            "HubCashReconcile_FpoAggregation_mandi_cess_hold_Lot052"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_053",
            "drawer_float_limit_packhouseline",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            90,
            4,
            1.75,
            91.6,
            "HubCashReconcile_PackhouseLine_drawer_float_limit_Lot053"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_054",
            "receipt_hash_match_reefertrunkline",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            118,
            5,
            1.9,
            95.4,
            "HubCashReconcile_ReeferTrunkLine_receipt_hash_match_Lot054"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_055",
            "shift_audit_close_hyperlocaldarkstore",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            161,
            1,
            2.05,
            91.6,
            "HubCashReconcile_HyperlocalDarkStore_shift_audit_close_Lot055"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_056",
            "instant_upi_payout_horecakitchensupply",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            214,
            2,
            1.0,
            87.1,
            "HubCashReconcile_HorecaKitchenSupply_instant_upi_payout_Lot056"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_057",
            "mandi_cess_hold_mandispotauction",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            220,
            3,
            1.15,
            82.6,
            "HubCashReconcile_MandiSpotAuction_mandi_cess_hold_Lot057"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_058",
            "drawer_float_limit_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            33,
            4,
            1.3,
            94.4,
            "HubCashReconcile_PulpProcessingDiv_drawer_float_limit_Lot058"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_059",
            "receipt_hash_match_villagecollection",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            51,
            5,
            1.45,
            91.6,
            "HubCashReconcile_VillageCollection_receipt_hash_match_Lot059"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_060",
            "shift_audit_close_hydrocoolingbay",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            79,
            1,
            1.6,
            95.4,
            "HubCashReconcile_HydroCoolingBay_shift_audit_close_Lot060"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_061",
            "instant_upi_payout_controlledatmos",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            122,
            2,
            1.75,
            91.6,
            "HubCashReconcile_ControlledAtmos_instant_upi_payout_Lot061"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_062",
            "mandi_cess_hold_citycrossdock",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            175,
            3,
            1.9,
            87.1,
            "HubCashReconcile_CityCrossDock_mandi_cess_hold_Lot062"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_063",
            "drawer_float_limit_kiranamorningdrop",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            238,
            4,
            2.05,
            82.6,
            "HubCashReconcile_KiranaMorningDrop_drawer_float_limit_Lot063"
        ));
        return rows;
    }

    private static List<HubCashReconcileControlSpec> loadDarkStoreStageSpecs() {
        List<HubCashReconcileControlSpec> rows = new ArrayList<>(22);
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_064",
            "receipt_hash_match_controlledatmos",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "BasmatiPaddy_HubCashReconcile",
            66,
            5,
            1.0,
            92.8,
            "HubCashReconcile_ControlledAtmos_receipt_hash_match_Lot064"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_065",
            "shift_audit_close_citycrossdock",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "ExoticBerries_HubCashReconcile",
            94,
            1,
            1.15,
            89.4,
            "HubCashReconcile_CityCrossDock_shift_audit_close_Lot065"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_066",
            "instant_upi_payout_kiranamorningdrop",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "TableGrapes_HubCashReconcile",
            137,
            2,
            1.3,
            92.8,
            "HubCashReconcile_KiranaMorningDrop_instant_upi_payout_Lot066"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_067",
            "mandi_cess_hold_directharvestbox",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "HighOilGroundnut_HubCashReconcile",
            190,
            3,
            1.45,
            88.3,
            "HubCashReconcile_DirectHarvestBox_mandi_cess_hold_Lot067"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_068",
            "drawer_float_limit_exportphytolane",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "LeafyGreens_HubCashReconcile",
            253,
            4,
            1.6,
            83.8,
            "HubCashReconcile_ExportPhytoLane_drawer_float_limit_Lot068"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_069",
            "receipt_hash_match_foodbankrecovery",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "BasmatiPaddy_HubCashReconcile",
            66,
            5,
            1.75,
            95.6,
            "HubCashReconcile_FoodBankRecovery_receipt_hash_match_Lot069"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_070",
            "shift_audit_close_fpoaggregation",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "ExoticBerries_HubCashReconcile",
            84,
            1,
            1.9,
            92.8,
            "HubCashReconcile_FpoAggregation_shift_audit_close_Lot070"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_071",
            "instant_upi_payout_packhouseline",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "TableGrapes_HubCashReconcile",
            112,
            2,
            2.05,
            89.4,
            "HubCashReconcile_PackhouseLine_instant_upi_payout_Lot071"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_072",
            "mandi_cess_hold_reefertrunkline",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "HighOilGroundnut_HubCashReconcile",
            155,
            3,
            1.0,
            92.8,
            "HubCashReconcile_ReeferTrunkLine_mandi_cess_hold_Lot072"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_073",
            "drawer_float_limit_hyperlocaldarkstore",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "LeafyGreens_HubCashReconcile",
            208,
            4,
            1.15,
            88.3,
            "HubCashReconcile_HyperlocalDarkStore_drawer_float_limit_Lot073"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_074",
            "receipt_hash_match_horecakitchensupply",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "BasmatiPaddy_HubCashReconcile",
            271,
            5,
            1.3,
            83.8,
            "HubCashReconcile_HorecaKitchenSupply_receipt_hash_match_Lot074"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_075",
            "shift_audit_close_mandispotauction",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "ExoticBerries_HubCashReconcile",
            84,
            1,
            1.45,
            95.6,
            "HubCashReconcile_MandiSpotAuction_shift_audit_close_Lot075"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_076",
            "instant_upi_payout_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "TableGrapes_HubCashReconcile",
            45,
            2,
            1.6,
            92.8,
            "HubCashReconcile_PulpProcessingDiv_instant_upi_payout_Lot076"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_077",
            "mandi_cess_hold_villagecollection",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "HighOilGroundnut_HubCashReconcile",
            73,
            3,
            1.75,
            89.4,
            "HubCashReconcile_VillageCollection_mandi_cess_hold_Lot077"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_078",
            "drawer_float_limit_hydrocoolingbay",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "LeafyGreens_HubCashReconcile",
            116,
            4,
            1.9,
            92.8,
            "HubCashReconcile_HydroCoolingBay_drawer_float_limit_Lot078"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_079",
            "receipt_hash_match_controlledatmos",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "BasmatiPaddy_HubCashReconcile",
            169,
            5,
            2.05,
            88.3,
            "HubCashReconcile_ControlledAtmos_receipt_hash_match_Lot079"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_080",
            "shift_audit_close_citycrossdock",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "ExoticBerries_HubCashReconcile",
            232,
            1,
            1.0,
            83.8,
            "HubCashReconcile_CityCrossDock_shift_audit_close_Lot080"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_081",
            "instant_upi_payout_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "TableGrapes_HubCashReconcile",
            45,
            2,
            1.15,
            95.6,
            "HubCashReconcile_KiranaMorningDrop_instant_upi_payout_Lot081"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_082",
            "mandi_cess_hold_directharvestbox",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "HighOilGroundnut_HubCashReconcile",
            63,
            3,
            1.3,
            92.8,
            "HubCashReconcile_DirectHarvestBox_mandi_cess_hold_Lot082"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_083",
            "drawer_float_limit_exportphytolane",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "LeafyGreens_HubCashReconcile",
            91,
            4,
            1.45,
            89.4,
            "HubCashReconcile_ExportPhytoLane_drawer_float_limit_Lot083"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_084",
            "receipt_hash_match_foodbankrecovery",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "BasmatiPaddy_HubCashReconcile",
            134,
            5,
            1.6,
            92.8,
            "HubCashReconcile_FoodBankRecovery_receipt_hash_match_Lot084"
        ));
        return rows;
    }

    private static List<HubCashReconcileControlSpec> loadSettlementStageSpecs() {
        List<HubCashReconcileControlSpec> rows = new ArrayList<>(22);
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_085",
            "shift_audit_close_directharvestbox",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            247,
            1,
            1.75,
            85.0,
            "HubCashReconcile_DirectHarvestBox_shift_audit_close_Lot085"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_086",
            "instant_upi_payout_exportphytolane",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            60,
            2,
            1.9,
            96.8,
            "HubCashReconcile_ExportPhytoLane_instant_upi_payout_Lot086"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_087",
            "mandi_cess_hold_foodbankrecovery",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            78,
            3,
            2.05,
            94.0,
            "HubCashReconcile_FoodBankRecovery_mandi_cess_hold_Lot087"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_088",
            "drawer_float_limit_fpoaggregation",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            106,
            4,
            1.0,
            90.6,
            "HubCashReconcile_FpoAggregation_drawer_float_limit_Lot088"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_089",
            "receipt_hash_match_packhouseline",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            149,
            5,
            1.15,
            86.8,
            "HubCashReconcile_PackhouseLine_receipt_hash_match_Lot089"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_090",
            "shift_audit_close_reefertrunkline",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            202,
            1,
            1.3,
            89.5,
            "HubCashReconcile_ReeferTrunkLine_shift_audit_close_Lot090"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_091",
            "instant_upi_payout_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            265,
            2,
            1.45,
            85.0,
            "HubCashReconcile_HyperlocalDarkStore_instant_upi_payout_Lot091"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_092",
            "mandi_cess_hold_horecakitchensupply",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            78,
            3,
            1.6,
            96.8,
            "HubCashReconcile_HorecaKitchenSupply_mandi_cess_hold_Lot092"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_093",
            "drawer_float_limit_mandispotauction",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            96,
            4,
            1.75,
            94.0,
            "HubCashReconcile_MandiSpotAuction_drawer_float_limit_Lot093"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_094",
            "receipt_hash_match_pulpprocessingdiv",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            124,
            5,
            1.9,
            90.6,
            "HubCashReconcile_PulpProcessingDiv_receipt_hash_match_Lot094"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_095",
            "shift_audit_close_villagecollection",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            110,
            1,
            2.05,
            86.8,
            "HubCashReconcile_VillageCollection_shift_audit_close_Lot095"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_096",
            "instant_upi_payout_hydrocoolingbay",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            163,
            2,
            1.0,
            89.5,
            "HubCashReconcile_HydroCoolingBay_instant_upi_payout_Lot096"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_097",
            "mandi_cess_hold_controlledatmos",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            226,
            3,
            1.15,
            85.0,
            "HubCashReconcile_ControlledAtmos_mandi_cess_hold_Lot097"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_098",
            "drawer_float_limit_citycrossdock",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            39,
            4,
            1.3,
            96.8,
            "HubCashReconcile_CityCrossDock_drawer_float_limit_Lot098"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_099",
            "receipt_hash_match_kiranamorningdrop",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            57,
            5,
            1.45,
            94.0,
            "HubCashReconcile_KiranaMorningDrop_receipt_hash_match_Lot099"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_100",
            "shift_audit_close_directharvestbox",
            "UPI_T1_SETTLE_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            85,
            1,
            1.6,
            90.6,
            "HubCashReconcile_DirectHarvestBox_shift_audit_close_Lot100"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_instant_upi_payout_101",
            "instant_upi_payout_exportphytolane",
            "IOT_LORA_POLL_HUBCASHRECONCILE",
            "SpiceCardamom_HubCashReconcile",
            128,
            2,
            1.75,
            86.8,
            "HubCashReconcile_ExportPhytoLane_instant_upi_payout_Lot101"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_mandi_cess_hold_102",
            "mandi_cess_hold_foodbankrecovery",
            "VRP_MILK_RUN_HUBCASHRECONCILE",
            "CitrusOrchards_HubCashReconcile",
            181,
            3,
            1.9,
            89.5,
            "HubCashReconcile_FoodBankRecovery_mandi_cess_hold_Lot102"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_drawer_float_limit_103",
            "drawer_float_limit_fpoaggregation",
            "COA_MRL_ASSAY_HUBCASHRECONCILE",
            "A2DairyColdChain_HubCashReconcile",
            244,
            4,
            2.05,
            85.0,
            "HubCashReconcile_FpoAggregation_drawer_float_limit_Lot103"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_receipt_hash_match_104",
            "receipt_hash_match_packhouseline",
            "COLD_CHAIN_2_4C_HUBCASHRECONCILE",
            "SolanaceousVeg_HubCashReconcile",
            57,
            5,
            1.0,
            96.8,
            "HubCashReconcile_PackhouseLine_receipt_hash_match_Lot104"
        ));
        rows.add(new HubCashReconcileControlSpec(
            "ac_hub_cash_reconcile_shift_audit_close_105",
            "shift_audit_close_reefertrunkline",
            "FEFO_LOT_LOCK_HUBCASHRECONCILE",
            "DurumWheat_HubCashReconcile",
            75,
            1,
            1.15,
            94.0,
            "HubCashReconcile_ReeferTrunkLine_shift_audit_close_Lot105"
        ));
        return rows;
    }

    public double computeHubCashReconcileInstantUpiPayoutYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HubCashReconcile.instant_upi_payout");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHubCashReconcileMandiCessHoldYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HubCashReconcile.mandi_cess_hold");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHubCashReconcileDrawerFloatLimitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HubCashReconcile.drawer_float_limit");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHubCashReconcileReceiptHashMatchYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HubCashReconcile.receipt_hash_match");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHubCashReconcileShiftAuditCloseYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HubCashReconcile.shift_audit_close");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
