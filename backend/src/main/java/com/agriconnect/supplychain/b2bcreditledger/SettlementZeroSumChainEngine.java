package com.agriconnect.supplychain.b2bcreditledger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SettlementZeroSumChainEngine {

    public record SettlementZeroSumControlSpec(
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

    public record SettlementZeroSumComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<SettlementZeroSumControlSpec> exceptionsFound
    ) {}

    private final Map<String, SettlementZeroSumControlSpec> specLedger = new LinkedHashMap<>();

    public SettlementZeroSumChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<SettlementZeroSumControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public SettlementZeroSumComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<SettlementZeroSumControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new SettlementZeroSumComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<SettlementZeroSumControlSpec> loadHarvestStageSpecs() {
        List<SettlementZeroSumControlSpec> rows = new ArrayList<>(22);
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_001",
            "escrow_in_vs_out_fpoaggregation",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            48,
            2,
            1.15,
            96.4,
            "SettlementZeroSum_FpoAggregation_escrow_in_vs_out_Lot001"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_002",
            "orphan_utr_match_packhouseline",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            76,
            3,
            1.3,
            93.0,
            "SettlementZeroSum_PackhouseLine_orphan_utr_match_Lot002"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_003",
            "gateway_fee_audit_reefertrunkline",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            119,
            4,
            1.45,
            89.2,
            "SettlementZeroSum_ReeferTrunkLine_gateway_fee_audit_Lot003"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_004",
            "daily_close_lock_hyperlocaldarkstore",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            172,
            5,
            1.6,
            84.7,
            "SettlementZeroSum_HyperlocalDarkStore_daily_close_lock_Lot004"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_005",
            "gl_export_tally_horecakitchensupply",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            235,
            1,
            1.75,
            80.2,
            "SettlementZeroSum_HorecaKitchenSupply_gl_export_tally_Lot005"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_006",
            "escrow_in_vs_out_mandispotauction",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            48,
            2,
            1.9,
            97.0,
            "SettlementZeroSum_MandiSpotAuction_escrow_in_vs_out_Lot006"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_007",
            "orphan_utr_match_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            66,
            3,
            2.05,
            96.4,
            "SettlementZeroSum_PulpProcessingDiv_orphan_utr_match_Lot007"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_008",
            "gateway_fee_audit_villagecollection",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            94,
            4,
            1.0,
            93.0,
            "SettlementZeroSum_VillageCollection_gateway_fee_audit_Lot008"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_009",
            "daily_close_lock_hydrocoolingbay",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            137,
            5,
            1.15,
            89.2,
            "SettlementZeroSum_HydroCoolingBay_daily_close_lock_Lot009"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_010",
            "gl_export_tally_controlledatmos",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            190,
            1,
            1.3,
            84.7,
            "SettlementZeroSum_ControlledAtmos_gl_export_tally_Lot010"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_011",
            "escrow_in_vs_out_citycrossdock",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            253,
            2,
            1.45,
            80.2,
            "SettlementZeroSum_CityCrossDock_escrow_in_vs_out_Lot011"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_012",
            "orphan_utr_match_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            66,
            3,
            1.6,
            97.0,
            "SettlementZeroSum_KiranaMorningDrop_orphan_utr_match_Lot012"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_013",
            "gateway_fee_audit_directharvestbox",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            84,
            4,
            1.75,
            96.4,
            "SettlementZeroSum_DirectHarvestBox_gateway_fee_audit_Lot013"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_014",
            "daily_close_lock_exportphytolane",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            112,
            5,
            1.9,
            93.0,
            "SettlementZeroSum_ExportPhytoLane_daily_close_lock_Lot014"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_015",
            "gl_export_tally_foodbankrecovery",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            155,
            1,
            2.05,
            89.2,
            "SettlementZeroSum_FoodBankRecovery_gl_export_tally_Lot015"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_016",
            "escrow_in_vs_out_fpoaggregation",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            208,
            2,
            1.0,
            84.7,
            "SettlementZeroSum_FpoAggregation_escrow_in_vs_out_Lot016"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_017",
            "orphan_utr_match_packhouseline",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            271,
            3,
            1.15,
            80.2,
            "SettlementZeroSum_PackhouseLine_orphan_utr_match_Lot017"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_018",
            "gateway_fee_audit_reefertrunkline",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            84,
            4,
            1.3,
            97.0,
            "SettlementZeroSum_ReeferTrunkLine_gateway_fee_audit_Lot018"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_019",
            "daily_close_lock_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            45,
            5,
            1.45,
            96.4,
            "SettlementZeroSum_HyperlocalDarkStore_daily_close_lock_Lot019"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_020",
            "gl_export_tally_horecakitchensupply",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            73,
            1,
            1.6,
            93.0,
            "SettlementZeroSum_HorecaKitchenSupply_gl_export_tally_Lot020"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_021",
            "escrow_in_vs_out_mandispotauction",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            116,
            2,
            1.75,
            89.2,
            "SettlementZeroSum_MandiSpotAuction_escrow_in_vs_out_Lot021"
        ));
        return rows;
    }

    private static List<SettlementZeroSumControlSpec> loadSortingStageSpecs() {
        List<SettlementZeroSumControlSpec> rows = new ArrayList<>(22);
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_022",
            "orphan_utr_match_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "TableGrapes_SettlementZeroSum",
            229,
            3,
            1.9,
            81.4,
            "SettlementZeroSum_HyperlocalDarkStore_orphan_utr_match_Lot022"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_023",
            "gateway_fee_audit_horecakitchensupply",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "HighOilGroundnut_SettlementZeroSum",
            42,
            4,
            2.05,
            93.2,
            "SettlementZeroSum_HorecaKitchenSupply_gateway_fee_audit_Lot023"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_024",
            "daily_close_lock_mandispotauction",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "LeafyGreens_SettlementZeroSum",
            60,
            5,
            1.0,
            97.0,
            "SettlementZeroSum_MandiSpotAuction_daily_close_lock_Lot024"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_025",
            "gl_export_tally_pulpprocessingdiv",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "BasmatiPaddy_SettlementZeroSum",
            88,
            1,
            1.15,
            94.2,
            "SettlementZeroSum_PulpProcessingDiv_gl_export_tally_Lot025"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_026",
            "escrow_in_vs_out_villagecollection",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "ExoticBerries_SettlementZeroSum",
            131,
            2,
            1.3,
            90.4,
            "SettlementZeroSum_VillageCollection_escrow_in_vs_out_Lot026"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_027",
            "orphan_utr_match_hydrocoolingbay",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "TableGrapes_SettlementZeroSum",
            184,
            3,
            1.45,
            85.9,
            "SettlementZeroSum_HydroCoolingBay_orphan_utr_match_Lot027"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_028",
            "gateway_fee_audit_controlledatmos",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "HighOilGroundnut_SettlementZeroSum",
            247,
            4,
            1.6,
            81.4,
            "SettlementZeroSum_ControlledAtmos_gateway_fee_audit_Lot028"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_029",
            "daily_close_lock_citycrossdock",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "LeafyGreens_SettlementZeroSum",
            60,
            5,
            1.75,
            93.2,
            "SettlementZeroSum_CityCrossDock_daily_close_lock_Lot029"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_030",
            "gl_export_tally_kiranamorningdrop",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "BasmatiPaddy_SettlementZeroSum",
            78,
            1,
            1.9,
            97.0,
            "SettlementZeroSum_KiranaMorningDrop_gl_export_tally_Lot030"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_031",
            "escrow_in_vs_out_directharvestbox",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "ExoticBerries_SettlementZeroSum",
            106,
            2,
            2.05,
            94.2,
            "SettlementZeroSum_DirectHarvestBox_escrow_in_vs_out_Lot031"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_032",
            "orphan_utr_match_exportphytolane",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "TableGrapes_SettlementZeroSum",
            149,
            3,
            1.0,
            90.4,
            "SettlementZeroSum_ExportPhytoLane_orphan_utr_match_Lot032"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_033",
            "gateway_fee_audit_foodbankrecovery",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "HighOilGroundnut_SettlementZeroSum",
            202,
            4,
            1.15,
            85.9,
            "SettlementZeroSum_FoodBankRecovery_gateway_fee_audit_Lot033"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_034",
            "daily_close_lock_fpoaggregation",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "LeafyGreens_SettlementZeroSum",
            265,
            5,
            1.3,
            81.4,
            "SettlementZeroSum_FpoAggregation_daily_close_lock_Lot034"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_035",
            "gl_export_tally_packhouseline",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "BasmatiPaddy_SettlementZeroSum",
            78,
            1,
            1.45,
            93.2,
            "SettlementZeroSum_PackhouseLine_gl_export_tally_Lot035"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_036",
            "escrow_in_vs_out_reefertrunkline",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "ExoticBerries_SettlementZeroSum",
            96,
            2,
            1.6,
            97.0,
            "SettlementZeroSum_ReeferTrunkLine_escrow_in_vs_out_Lot036"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_037",
            "orphan_utr_match_hyperlocaldarkstore",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "TableGrapes_SettlementZeroSum",
            124,
            3,
            1.75,
            94.2,
            "SettlementZeroSum_HyperlocalDarkStore_orphan_utr_match_Lot037"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_038",
            "gateway_fee_audit_horecakitchensupply",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "HighOilGroundnut_SettlementZeroSum",
            110,
            4,
            1.9,
            90.4,
            "SettlementZeroSum_HorecaKitchenSupply_gateway_fee_audit_Lot038"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_039",
            "daily_close_lock_mandispotauction",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "LeafyGreens_SettlementZeroSum",
            163,
            5,
            2.05,
            85.9,
            "SettlementZeroSum_MandiSpotAuction_daily_close_lock_Lot039"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_040",
            "gl_export_tally_pulpprocessingdiv",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "BasmatiPaddy_SettlementZeroSum",
            226,
            1,
            1.0,
            81.4,
            "SettlementZeroSum_PulpProcessingDiv_gl_export_tally_Lot040"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_041",
            "escrow_in_vs_out_villagecollection",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "ExoticBerries_SettlementZeroSum",
            39,
            2,
            1.15,
            93.2,
            "SettlementZeroSum_VillageCollection_escrow_in_vs_out_Lot041"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_042",
            "orphan_utr_match_hydrocoolingbay",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "TableGrapes_SettlementZeroSum",
            57,
            3,
            1.3,
            97.0,
            "SettlementZeroSum_HydroCoolingBay_orphan_utr_match_Lot042"
        ));
        return rows;
    }

    private static List<SettlementZeroSumControlSpec> loadColdTransitStageSpecs() {
        List<SettlementZeroSumControlSpec> rows = new ArrayList<>(22);
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_043",
            "gateway_fee_audit_pulpprocessingdiv",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            125,
            4,
            1.45,
            91.6,
            "SettlementZeroSum_PulpProcessingDiv_gateway_fee_audit_Lot043"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_044",
            "daily_close_lock_villagecollection",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            178,
            5,
            1.6,
            87.1,
            "SettlementZeroSum_VillageCollection_daily_close_lock_Lot044"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_045",
            "gl_export_tally_hydrocoolingbay",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            241,
            1,
            1.75,
            82.6,
            "SettlementZeroSum_HydroCoolingBay_gl_export_tally_Lot045"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_046",
            "escrow_in_vs_out_controlledatmos",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            54,
            2,
            1.9,
            94.4,
            "SettlementZeroSum_ControlledAtmos_escrow_in_vs_out_Lot046"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_047",
            "orphan_utr_match_citycrossdock",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            72,
            3,
            2.05,
            91.6,
            "SettlementZeroSum_CityCrossDock_orphan_utr_match_Lot047"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_048",
            "gateway_fee_audit_kiranamorningdrop",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            100,
            4,
            1.0,
            95.4,
            "SettlementZeroSum_KiranaMorningDrop_gateway_fee_audit_Lot048"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_049",
            "daily_close_lock_directharvestbox",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            143,
            5,
            1.15,
            91.6,
            "SettlementZeroSum_DirectHarvestBox_daily_close_lock_Lot049"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_050",
            "gl_export_tally_exportphytolane",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            196,
            1,
            1.3,
            87.1,
            "SettlementZeroSum_ExportPhytoLane_gl_export_tally_Lot050"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_051",
            "escrow_in_vs_out_foodbankrecovery",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            259,
            2,
            1.45,
            82.6,
            "SettlementZeroSum_FoodBankRecovery_escrow_in_vs_out_Lot051"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_052",
            "orphan_utr_match_fpoaggregation",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            72,
            3,
            1.6,
            94.4,
            "SettlementZeroSum_FpoAggregation_orphan_utr_match_Lot052"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_053",
            "gateway_fee_audit_packhouseline",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            90,
            4,
            1.75,
            91.6,
            "SettlementZeroSum_PackhouseLine_gateway_fee_audit_Lot053"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_054",
            "daily_close_lock_reefertrunkline",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            118,
            5,
            1.9,
            95.4,
            "SettlementZeroSum_ReeferTrunkLine_daily_close_lock_Lot054"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_055",
            "gl_export_tally_hyperlocaldarkstore",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            161,
            1,
            2.05,
            91.6,
            "SettlementZeroSum_HyperlocalDarkStore_gl_export_tally_Lot055"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_056",
            "escrow_in_vs_out_horecakitchensupply",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            214,
            2,
            1.0,
            87.1,
            "SettlementZeroSum_HorecaKitchenSupply_escrow_in_vs_out_Lot056"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_057",
            "orphan_utr_match_mandispotauction",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            220,
            3,
            1.15,
            82.6,
            "SettlementZeroSum_MandiSpotAuction_orphan_utr_match_Lot057"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_058",
            "gateway_fee_audit_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            33,
            4,
            1.3,
            94.4,
            "SettlementZeroSum_PulpProcessingDiv_gateway_fee_audit_Lot058"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_059",
            "daily_close_lock_villagecollection",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            51,
            5,
            1.45,
            91.6,
            "SettlementZeroSum_VillageCollection_daily_close_lock_Lot059"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_060",
            "gl_export_tally_hydrocoolingbay",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            79,
            1,
            1.6,
            95.4,
            "SettlementZeroSum_HydroCoolingBay_gl_export_tally_Lot060"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_061",
            "escrow_in_vs_out_controlledatmos",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            122,
            2,
            1.75,
            91.6,
            "SettlementZeroSum_ControlledAtmos_escrow_in_vs_out_Lot061"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_062",
            "orphan_utr_match_citycrossdock",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            175,
            3,
            1.9,
            87.1,
            "SettlementZeroSum_CityCrossDock_orphan_utr_match_Lot062"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_063",
            "gateway_fee_audit_kiranamorningdrop",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            238,
            4,
            2.05,
            82.6,
            "SettlementZeroSum_KiranaMorningDrop_gateway_fee_audit_Lot063"
        ));
        return rows;
    }

    private static List<SettlementZeroSumControlSpec> loadDarkStoreStageSpecs() {
        List<SettlementZeroSumControlSpec> rows = new ArrayList<>(22);
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_064",
            "daily_close_lock_controlledatmos",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "BasmatiPaddy_SettlementZeroSum",
            66,
            5,
            1.0,
            92.8,
            "SettlementZeroSum_ControlledAtmos_daily_close_lock_Lot064"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_065",
            "gl_export_tally_citycrossdock",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "ExoticBerries_SettlementZeroSum",
            94,
            1,
            1.15,
            89.4,
            "SettlementZeroSum_CityCrossDock_gl_export_tally_Lot065"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_066",
            "escrow_in_vs_out_kiranamorningdrop",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "TableGrapes_SettlementZeroSum",
            137,
            2,
            1.3,
            92.8,
            "SettlementZeroSum_KiranaMorningDrop_escrow_in_vs_out_Lot066"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_067",
            "orphan_utr_match_directharvestbox",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "HighOilGroundnut_SettlementZeroSum",
            190,
            3,
            1.45,
            88.3,
            "SettlementZeroSum_DirectHarvestBox_orphan_utr_match_Lot067"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_068",
            "gateway_fee_audit_exportphytolane",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "LeafyGreens_SettlementZeroSum",
            253,
            4,
            1.6,
            83.8,
            "SettlementZeroSum_ExportPhytoLane_gateway_fee_audit_Lot068"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_069",
            "daily_close_lock_foodbankrecovery",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "BasmatiPaddy_SettlementZeroSum",
            66,
            5,
            1.75,
            95.6,
            "SettlementZeroSum_FoodBankRecovery_daily_close_lock_Lot069"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_070",
            "gl_export_tally_fpoaggregation",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "ExoticBerries_SettlementZeroSum",
            84,
            1,
            1.9,
            92.8,
            "SettlementZeroSum_FpoAggregation_gl_export_tally_Lot070"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_071",
            "escrow_in_vs_out_packhouseline",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "TableGrapes_SettlementZeroSum",
            112,
            2,
            2.05,
            89.4,
            "SettlementZeroSum_PackhouseLine_escrow_in_vs_out_Lot071"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_072",
            "orphan_utr_match_reefertrunkline",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "HighOilGroundnut_SettlementZeroSum",
            155,
            3,
            1.0,
            92.8,
            "SettlementZeroSum_ReeferTrunkLine_orphan_utr_match_Lot072"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_073",
            "gateway_fee_audit_hyperlocaldarkstore",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "LeafyGreens_SettlementZeroSum",
            208,
            4,
            1.15,
            88.3,
            "SettlementZeroSum_HyperlocalDarkStore_gateway_fee_audit_Lot073"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_074",
            "daily_close_lock_horecakitchensupply",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "BasmatiPaddy_SettlementZeroSum",
            271,
            5,
            1.3,
            83.8,
            "SettlementZeroSum_HorecaKitchenSupply_daily_close_lock_Lot074"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_075",
            "gl_export_tally_mandispotauction",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "ExoticBerries_SettlementZeroSum",
            84,
            1,
            1.45,
            95.6,
            "SettlementZeroSum_MandiSpotAuction_gl_export_tally_Lot075"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_076",
            "escrow_in_vs_out_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "TableGrapes_SettlementZeroSum",
            45,
            2,
            1.6,
            92.8,
            "SettlementZeroSum_PulpProcessingDiv_escrow_in_vs_out_Lot076"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_077",
            "orphan_utr_match_villagecollection",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "HighOilGroundnut_SettlementZeroSum",
            73,
            3,
            1.75,
            89.4,
            "SettlementZeroSum_VillageCollection_orphan_utr_match_Lot077"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_078",
            "gateway_fee_audit_hydrocoolingbay",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "LeafyGreens_SettlementZeroSum",
            116,
            4,
            1.9,
            92.8,
            "SettlementZeroSum_HydroCoolingBay_gateway_fee_audit_Lot078"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_079",
            "daily_close_lock_controlledatmos",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "BasmatiPaddy_SettlementZeroSum",
            169,
            5,
            2.05,
            88.3,
            "SettlementZeroSum_ControlledAtmos_daily_close_lock_Lot079"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_080",
            "gl_export_tally_citycrossdock",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "ExoticBerries_SettlementZeroSum",
            232,
            1,
            1.0,
            83.8,
            "SettlementZeroSum_CityCrossDock_gl_export_tally_Lot080"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_081",
            "escrow_in_vs_out_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "TableGrapes_SettlementZeroSum",
            45,
            2,
            1.15,
            95.6,
            "SettlementZeroSum_KiranaMorningDrop_escrow_in_vs_out_Lot081"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_082",
            "orphan_utr_match_directharvestbox",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "HighOilGroundnut_SettlementZeroSum",
            63,
            3,
            1.3,
            92.8,
            "SettlementZeroSum_DirectHarvestBox_orphan_utr_match_Lot082"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_083",
            "gateway_fee_audit_exportphytolane",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "LeafyGreens_SettlementZeroSum",
            91,
            4,
            1.45,
            89.4,
            "SettlementZeroSum_ExportPhytoLane_gateway_fee_audit_Lot083"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_084",
            "daily_close_lock_foodbankrecovery",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "BasmatiPaddy_SettlementZeroSum",
            134,
            5,
            1.6,
            92.8,
            "SettlementZeroSum_FoodBankRecovery_daily_close_lock_Lot084"
        ));
        return rows;
    }

    private static List<SettlementZeroSumControlSpec> loadSettlementStageSpecs() {
        List<SettlementZeroSumControlSpec> rows = new ArrayList<>(22);
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_085",
            "gl_export_tally_directharvestbox",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            247,
            1,
            1.75,
            85.0,
            "SettlementZeroSum_DirectHarvestBox_gl_export_tally_Lot085"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_086",
            "escrow_in_vs_out_exportphytolane",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            60,
            2,
            1.9,
            96.8,
            "SettlementZeroSum_ExportPhytoLane_escrow_in_vs_out_Lot086"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_087",
            "orphan_utr_match_foodbankrecovery",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            78,
            3,
            2.05,
            94.0,
            "SettlementZeroSum_FoodBankRecovery_orphan_utr_match_Lot087"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_088",
            "gateway_fee_audit_fpoaggregation",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            106,
            4,
            1.0,
            90.6,
            "SettlementZeroSum_FpoAggregation_gateway_fee_audit_Lot088"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_089",
            "daily_close_lock_packhouseline",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            149,
            5,
            1.15,
            86.8,
            "SettlementZeroSum_PackhouseLine_daily_close_lock_Lot089"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_090",
            "gl_export_tally_reefertrunkline",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            202,
            1,
            1.3,
            89.5,
            "SettlementZeroSum_ReeferTrunkLine_gl_export_tally_Lot090"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_091",
            "escrow_in_vs_out_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            265,
            2,
            1.45,
            85.0,
            "SettlementZeroSum_HyperlocalDarkStore_escrow_in_vs_out_Lot091"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_092",
            "orphan_utr_match_horecakitchensupply",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            78,
            3,
            1.6,
            96.8,
            "SettlementZeroSum_HorecaKitchenSupply_orphan_utr_match_Lot092"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_093",
            "gateway_fee_audit_mandispotauction",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            96,
            4,
            1.75,
            94.0,
            "SettlementZeroSum_MandiSpotAuction_gateway_fee_audit_Lot093"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_094",
            "daily_close_lock_pulpprocessingdiv",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            124,
            5,
            1.9,
            90.6,
            "SettlementZeroSum_PulpProcessingDiv_daily_close_lock_Lot094"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_095",
            "gl_export_tally_villagecollection",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            110,
            1,
            2.05,
            86.8,
            "SettlementZeroSum_VillageCollection_gl_export_tally_Lot095"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_096",
            "escrow_in_vs_out_hydrocoolingbay",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            163,
            2,
            1.0,
            89.5,
            "SettlementZeroSum_HydroCoolingBay_escrow_in_vs_out_Lot096"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_097",
            "orphan_utr_match_controlledatmos",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            226,
            3,
            1.15,
            85.0,
            "SettlementZeroSum_ControlledAtmos_orphan_utr_match_Lot097"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_098",
            "gateway_fee_audit_citycrossdock",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            39,
            4,
            1.3,
            96.8,
            "SettlementZeroSum_CityCrossDock_gateway_fee_audit_Lot098"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_099",
            "daily_close_lock_kiranamorningdrop",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            57,
            5,
            1.45,
            94.0,
            "SettlementZeroSum_KiranaMorningDrop_daily_close_lock_Lot099"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_100",
            "gl_export_tally_directharvestbox",
            "UPI_T1_SETTLE_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            85,
            1,
            1.6,
            90.6,
            "SettlementZeroSum_DirectHarvestBox_gl_export_tally_Lot100"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_escrow_in_vs_out_101",
            "escrow_in_vs_out_exportphytolane",
            "IOT_LORA_POLL_SETTLEMENTZEROSUM",
            "SpiceCardamom_SettlementZeroSum",
            128,
            2,
            1.75,
            86.8,
            "SettlementZeroSum_ExportPhytoLane_escrow_in_vs_out_Lot101"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_orphan_utr_match_102",
            "orphan_utr_match_foodbankrecovery",
            "VRP_MILK_RUN_SETTLEMENTZEROSUM",
            "CitrusOrchards_SettlementZeroSum",
            181,
            3,
            1.9,
            89.5,
            "SettlementZeroSum_FoodBankRecovery_orphan_utr_match_Lot102"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gateway_fee_audit_103",
            "gateway_fee_audit_fpoaggregation",
            "COA_MRL_ASSAY_SETTLEMENTZEROSUM",
            "A2DairyColdChain_SettlementZeroSum",
            244,
            4,
            2.05,
            85.0,
            "SettlementZeroSum_FpoAggregation_gateway_fee_audit_Lot103"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_daily_close_lock_104",
            "daily_close_lock_packhouseline",
            "COLD_CHAIN_2_4C_SETTLEMENTZEROSUM",
            "SolanaceousVeg_SettlementZeroSum",
            57,
            5,
            1.0,
            96.8,
            "SettlementZeroSum_PackhouseLine_daily_close_lock_Lot104"
        ));
        rows.add(new SettlementZeroSumControlSpec(
            "ac_settlement_zero_sum_gl_export_tally_105",
            "gl_export_tally_reefertrunkline",
            "FEFO_LOT_LOCK_SETTLEMENTZEROSUM",
            "DurumWheat_SettlementZeroSum",
            75,
            1,
            1.15,
            94.0,
            "SettlementZeroSum_ReeferTrunkLine_gl_export_tally_Lot105"
        ));
        return rows;
    }

    public double computeSettlementZeroSumEscrowInVsOutYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SettlementZeroSum.escrow_in_vs_out");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSettlementZeroSumOrphanUtrMatchYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SettlementZeroSum.orphan_utr_match");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSettlementZeroSumGatewayFeeAuditYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SettlementZeroSum.gateway_fee_audit");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSettlementZeroSumDailyCloseLockYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SettlementZeroSum.daily_close_lock");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSettlementZeroSumGlExportTallyYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SettlementZeroSum.gl_export_tally");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
