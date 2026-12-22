package com.agriconnect.supplychain.b2bcreditledger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class KiranaBnplScoreChainEngine {

    public record KiranaBnplScoreControlSpec(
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

    public record KiranaBnplScoreComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<KiranaBnplScoreControlSpec> exceptionsFound
    ) {}

    private final Map<String, KiranaBnplScoreControlSpec> specLedger = new LinkedHashMap<>();

    public KiranaBnplScoreChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<KiranaBnplScoreControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public KiranaBnplScoreComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<KiranaBnplScoreControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new KiranaBnplScoreComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<KiranaBnplScoreControlSpec> loadHarvestStageSpecs() {
        List<KiranaBnplScoreControlSpec> rows = new ArrayList<>(22);
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_001",
            "gst_filing_regular_fpoaggregation",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            48,
            2,
            1.15,
            96.4,
            "KiranaBnplScore_FpoAggregation_gst_filing_regular_Lot001"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_002",
            "reorder_freq_wk_packhouseline",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            76,
            3,
            1.3,
            93.0,
            "KiranaBnplScore_PackhouseLine_reorder_freq_wk_Lot002"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_003",
            "bounce_cheque_zero_reefertrunkline",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            119,
            4,
            1.45,
            89.2,
            "KiranaBnplScore_ReeferTrunkLine_bounce_cheque_zero_Lot003"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_004",
            "credit_cap_50k_hyperlocaldarkstore",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            172,
            5,
            1.6,
            84.7,
            "KiranaBnplScore_HyperlocalDarkStore_credit_cap_50k_Lot004"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_005",
            "dunning_lock_day3_horecakitchensupply",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            235,
            1,
            1.75,
            80.2,
            "KiranaBnplScore_HorecaKitchenSupply_dunning_lock_day3_Lot005"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_006",
            "gst_filing_regular_mandispotauction",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            48,
            2,
            1.9,
            97.0,
            "KiranaBnplScore_MandiSpotAuction_gst_filing_regular_Lot006"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_007",
            "reorder_freq_wk_pulpprocessingdiv",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            66,
            3,
            2.05,
            96.4,
            "KiranaBnplScore_PulpProcessingDiv_reorder_freq_wk_Lot007"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_008",
            "bounce_cheque_zero_villagecollection",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            94,
            4,
            1.0,
            93.0,
            "KiranaBnplScore_VillageCollection_bounce_cheque_zero_Lot008"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_009",
            "credit_cap_50k_hydrocoolingbay",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            137,
            5,
            1.15,
            89.2,
            "KiranaBnplScore_HydroCoolingBay_credit_cap_50k_Lot009"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_010",
            "dunning_lock_day3_controlledatmos",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            190,
            1,
            1.3,
            84.7,
            "KiranaBnplScore_ControlledAtmos_dunning_lock_day3_Lot010"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_011",
            "gst_filing_regular_citycrossdock",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            253,
            2,
            1.45,
            80.2,
            "KiranaBnplScore_CityCrossDock_gst_filing_regular_Lot011"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_012",
            "reorder_freq_wk_kiranamorningdrop",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            66,
            3,
            1.6,
            97.0,
            "KiranaBnplScore_KiranaMorningDrop_reorder_freq_wk_Lot012"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_013",
            "bounce_cheque_zero_directharvestbox",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            84,
            4,
            1.75,
            96.4,
            "KiranaBnplScore_DirectHarvestBox_bounce_cheque_zero_Lot013"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_014",
            "credit_cap_50k_exportphytolane",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            112,
            5,
            1.9,
            93.0,
            "KiranaBnplScore_ExportPhytoLane_credit_cap_50k_Lot014"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_015",
            "dunning_lock_day3_foodbankrecovery",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            155,
            1,
            2.05,
            89.2,
            "KiranaBnplScore_FoodBankRecovery_dunning_lock_day3_Lot015"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_016",
            "gst_filing_regular_fpoaggregation",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            208,
            2,
            1.0,
            84.7,
            "KiranaBnplScore_FpoAggregation_gst_filing_regular_Lot016"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_017",
            "reorder_freq_wk_packhouseline",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            271,
            3,
            1.15,
            80.2,
            "KiranaBnplScore_PackhouseLine_reorder_freq_wk_Lot017"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_018",
            "bounce_cheque_zero_reefertrunkline",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            84,
            4,
            1.3,
            97.0,
            "KiranaBnplScore_ReeferTrunkLine_bounce_cheque_zero_Lot018"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_019",
            "credit_cap_50k_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            45,
            5,
            1.45,
            96.4,
            "KiranaBnplScore_HyperlocalDarkStore_credit_cap_50k_Lot019"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_020",
            "dunning_lock_day3_horecakitchensupply",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            73,
            1,
            1.6,
            93.0,
            "KiranaBnplScore_HorecaKitchenSupply_dunning_lock_day3_Lot020"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_021",
            "gst_filing_regular_mandispotauction",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            116,
            2,
            1.75,
            89.2,
            "KiranaBnplScore_MandiSpotAuction_gst_filing_regular_Lot021"
        ));
        return rows;
    }

    private static List<KiranaBnplScoreControlSpec> loadSortingStageSpecs() {
        List<KiranaBnplScoreControlSpec> rows = new ArrayList<>(22);
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_022",
            "reorder_freq_wk_hyperlocaldarkstore",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "TableGrapes_KiranaBnplScore",
            229,
            3,
            1.9,
            81.4,
            "KiranaBnplScore_HyperlocalDarkStore_reorder_freq_wk_Lot022"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_023",
            "bounce_cheque_zero_horecakitchensupply",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "HighOilGroundnut_KiranaBnplScore",
            42,
            4,
            2.05,
            93.2,
            "KiranaBnplScore_HorecaKitchenSupply_bounce_cheque_zero_Lot023"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_024",
            "credit_cap_50k_mandispotauction",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "LeafyGreens_KiranaBnplScore",
            60,
            5,
            1.0,
            97.0,
            "KiranaBnplScore_MandiSpotAuction_credit_cap_50k_Lot024"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_025",
            "dunning_lock_day3_pulpprocessingdiv",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "BasmatiPaddy_KiranaBnplScore",
            88,
            1,
            1.15,
            94.2,
            "KiranaBnplScore_PulpProcessingDiv_dunning_lock_day3_Lot025"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_026",
            "gst_filing_regular_villagecollection",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "ExoticBerries_KiranaBnplScore",
            131,
            2,
            1.3,
            90.4,
            "KiranaBnplScore_VillageCollection_gst_filing_regular_Lot026"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_027",
            "reorder_freq_wk_hydrocoolingbay",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "TableGrapes_KiranaBnplScore",
            184,
            3,
            1.45,
            85.9,
            "KiranaBnplScore_HydroCoolingBay_reorder_freq_wk_Lot027"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_028",
            "bounce_cheque_zero_controlledatmos",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "HighOilGroundnut_KiranaBnplScore",
            247,
            4,
            1.6,
            81.4,
            "KiranaBnplScore_ControlledAtmos_bounce_cheque_zero_Lot028"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_029",
            "credit_cap_50k_citycrossdock",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "LeafyGreens_KiranaBnplScore",
            60,
            5,
            1.75,
            93.2,
            "KiranaBnplScore_CityCrossDock_credit_cap_50k_Lot029"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_030",
            "dunning_lock_day3_kiranamorningdrop",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "BasmatiPaddy_KiranaBnplScore",
            78,
            1,
            1.9,
            97.0,
            "KiranaBnplScore_KiranaMorningDrop_dunning_lock_day3_Lot030"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_031",
            "gst_filing_regular_directharvestbox",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "ExoticBerries_KiranaBnplScore",
            106,
            2,
            2.05,
            94.2,
            "KiranaBnplScore_DirectHarvestBox_gst_filing_regular_Lot031"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_032",
            "reorder_freq_wk_exportphytolane",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "TableGrapes_KiranaBnplScore",
            149,
            3,
            1.0,
            90.4,
            "KiranaBnplScore_ExportPhytoLane_reorder_freq_wk_Lot032"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_033",
            "bounce_cheque_zero_foodbankrecovery",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "HighOilGroundnut_KiranaBnplScore",
            202,
            4,
            1.15,
            85.9,
            "KiranaBnplScore_FoodBankRecovery_bounce_cheque_zero_Lot033"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_034",
            "credit_cap_50k_fpoaggregation",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "LeafyGreens_KiranaBnplScore",
            265,
            5,
            1.3,
            81.4,
            "KiranaBnplScore_FpoAggregation_credit_cap_50k_Lot034"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_035",
            "dunning_lock_day3_packhouseline",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "BasmatiPaddy_KiranaBnplScore",
            78,
            1,
            1.45,
            93.2,
            "KiranaBnplScore_PackhouseLine_dunning_lock_day3_Lot035"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_036",
            "gst_filing_regular_reefertrunkline",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "ExoticBerries_KiranaBnplScore",
            96,
            2,
            1.6,
            97.0,
            "KiranaBnplScore_ReeferTrunkLine_gst_filing_regular_Lot036"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_037",
            "reorder_freq_wk_hyperlocaldarkstore",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "TableGrapes_KiranaBnplScore",
            124,
            3,
            1.75,
            94.2,
            "KiranaBnplScore_HyperlocalDarkStore_reorder_freq_wk_Lot037"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_038",
            "bounce_cheque_zero_horecakitchensupply",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "HighOilGroundnut_KiranaBnplScore",
            110,
            4,
            1.9,
            90.4,
            "KiranaBnplScore_HorecaKitchenSupply_bounce_cheque_zero_Lot038"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_039",
            "credit_cap_50k_mandispotauction",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "LeafyGreens_KiranaBnplScore",
            163,
            5,
            2.05,
            85.9,
            "KiranaBnplScore_MandiSpotAuction_credit_cap_50k_Lot039"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_040",
            "dunning_lock_day3_pulpprocessingdiv",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "BasmatiPaddy_KiranaBnplScore",
            226,
            1,
            1.0,
            81.4,
            "KiranaBnplScore_PulpProcessingDiv_dunning_lock_day3_Lot040"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_041",
            "gst_filing_regular_villagecollection",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "ExoticBerries_KiranaBnplScore",
            39,
            2,
            1.15,
            93.2,
            "KiranaBnplScore_VillageCollection_gst_filing_regular_Lot041"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_042",
            "reorder_freq_wk_hydrocoolingbay",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "TableGrapes_KiranaBnplScore",
            57,
            3,
            1.3,
            97.0,
            "KiranaBnplScore_HydroCoolingBay_reorder_freq_wk_Lot042"
        ));
        return rows;
    }

    private static List<KiranaBnplScoreControlSpec> loadColdTransitStageSpecs() {
        List<KiranaBnplScoreControlSpec> rows = new ArrayList<>(22);
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_043",
            "bounce_cheque_zero_pulpprocessingdiv",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            125,
            4,
            1.45,
            91.6,
            "KiranaBnplScore_PulpProcessingDiv_bounce_cheque_zero_Lot043"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_044",
            "credit_cap_50k_villagecollection",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            178,
            5,
            1.6,
            87.1,
            "KiranaBnplScore_VillageCollection_credit_cap_50k_Lot044"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_045",
            "dunning_lock_day3_hydrocoolingbay",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            241,
            1,
            1.75,
            82.6,
            "KiranaBnplScore_HydroCoolingBay_dunning_lock_day3_Lot045"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_046",
            "gst_filing_regular_controlledatmos",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            54,
            2,
            1.9,
            94.4,
            "KiranaBnplScore_ControlledAtmos_gst_filing_regular_Lot046"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_047",
            "reorder_freq_wk_citycrossdock",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            72,
            3,
            2.05,
            91.6,
            "KiranaBnplScore_CityCrossDock_reorder_freq_wk_Lot047"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_048",
            "bounce_cheque_zero_kiranamorningdrop",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            100,
            4,
            1.0,
            95.4,
            "KiranaBnplScore_KiranaMorningDrop_bounce_cheque_zero_Lot048"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_049",
            "credit_cap_50k_directharvestbox",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            143,
            5,
            1.15,
            91.6,
            "KiranaBnplScore_DirectHarvestBox_credit_cap_50k_Lot049"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_050",
            "dunning_lock_day3_exportphytolane",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            196,
            1,
            1.3,
            87.1,
            "KiranaBnplScore_ExportPhytoLane_dunning_lock_day3_Lot050"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_051",
            "gst_filing_regular_foodbankrecovery",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            259,
            2,
            1.45,
            82.6,
            "KiranaBnplScore_FoodBankRecovery_gst_filing_regular_Lot051"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_052",
            "reorder_freq_wk_fpoaggregation",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            72,
            3,
            1.6,
            94.4,
            "KiranaBnplScore_FpoAggregation_reorder_freq_wk_Lot052"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_053",
            "bounce_cheque_zero_packhouseline",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            90,
            4,
            1.75,
            91.6,
            "KiranaBnplScore_PackhouseLine_bounce_cheque_zero_Lot053"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_054",
            "credit_cap_50k_reefertrunkline",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            118,
            5,
            1.9,
            95.4,
            "KiranaBnplScore_ReeferTrunkLine_credit_cap_50k_Lot054"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_055",
            "dunning_lock_day3_hyperlocaldarkstore",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            161,
            1,
            2.05,
            91.6,
            "KiranaBnplScore_HyperlocalDarkStore_dunning_lock_day3_Lot055"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_056",
            "gst_filing_regular_horecakitchensupply",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            214,
            2,
            1.0,
            87.1,
            "KiranaBnplScore_HorecaKitchenSupply_gst_filing_regular_Lot056"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_057",
            "reorder_freq_wk_mandispotauction",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            220,
            3,
            1.15,
            82.6,
            "KiranaBnplScore_MandiSpotAuction_reorder_freq_wk_Lot057"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_058",
            "bounce_cheque_zero_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            33,
            4,
            1.3,
            94.4,
            "KiranaBnplScore_PulpProcessingDiv_bounce_cheque_zero_Lot058"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_059",
            "credit_cap_50k_villagecollection",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            51,
            5,
            1.45,
            91.6,
            "KiranaBnplScore_VillageCollection_credit_cap_50k_Lot059"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_060",
            "dunning_lock_day3_hydrocoolingbay",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            79,
            1,
            1.6,
            95.4,
            "KiranaBnplScore_HydroCoolingBay_dunning_lock_day3_Lot060"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_061",
            "gst_filing_regular_controlledatmos",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            122,
            2,
            1.75,
            91.6,
            "KiranaBnplScore_ControlledAtmos_gst_filing_regular_Lot061"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_062",
            "reorder_freq_wk_citycrossdock",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            175,
            3,
            1.9,
            87.1,
            "KiranaBnplScore_CityCrossDock_reorder_freq_wk_Lot062"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_063",
            "bounce_cheque_zero_kiranamorningdrop",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            238,
            4,
            2.05,
            82.6,
            "KiranaBnplScore_KiranaMorningDrop_bounce_cheque_zero_Lot063"
        ));
        return rows;
    }

    private static List<KiranaBnplScoreControlSpec> loadDarkStoreStageSpecs() {
        List<KiranaBnplScoreControlSpec> rows = new ArrayList<>(22);
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_064",
            "credit_cap_50k_controlledatmos",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "BasmatiPaddy_KiranaBnplScore",
            66,
            5,
            1.0,
            92.8,
            "KiranaBnplScore_ControlledAtmos_credit_cap_50k_Lot064"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_065",
            "dunning_lock_day3_citycrossdock",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "ExoticBerries_KiranaBnplScore",
            94,
            1,
            1.15,
            89.4,
            "KiranaBnplScore_CityCrossDock_dunning_lock_day3_Lot065"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_066",
            "gst_filing_regular_kiranamorningdrop",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "TableGrapes_KiranaBnplScore",
            137,
            2,
            1.3,
            92.8,
            "KiranaBnplScore_KiranaMorningDrop_gst_filing_regular_Lot066"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_067",
            "reorder_freq_wk_directharvestbox",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "HighOilGroundnut_KiranaBnplScore",
            190,
            3,
            1.45,
            88.3,
            "KiranaBnplScore_DirectHarvestBox_reorder_freq_wk_Lot067"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_068",
            "bounce_cheque_zero_exportphytolane",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "LeafyGreens_KiranaBnplScore",
            253,
            4,
            1.6,
            83.8,
            "KiranaBnplScore_ExportPhytoLane_bounce_cheque_zero_Lot068"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_069",
            "credit_cap_50k_foodbankrecovery",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "BasmatiPaddy_KiranaBnplScore",
            66,
            5,
            1.75,
            95.6,
            "KiranaBnplScore_FoodBankRecovery_credit_cap_50k_Lot069"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_070",
            "dunning_lock_day3_fpoaggregation",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "ExoticBerries_KiranaBnplScore",
            84,
            1,
            1.9,
            92.8,
            "KiranaBnplScore_FpoAggregation_dunning_lock_day3_Lot070"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_071",
            "gst_filing_regular_packhouseline",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "TableGrapes_KiranaBnplScore",
            112,
            2,
            2.05,
            89.4,
            "KiranaBnplScore_PackhouseLine_gst_filing_regular_Lot071"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_072",
            "reorder_freq_wk_reefertrunkline",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "HighOilGroundnut_KiranaBnplScore",
            155,
            3,
            1.0,
            92.8,
            "KiranaBnplScore_ReeferTrunkLine_reorder_freq_wk_Lot072"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_073",
            "bounce_cheque_zero_hyperlocaldarkstore",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "LeafyGreens_KiranaBnplScore",
            208,
            4,
            1.15,
            88.3,
            "KiranaBnplScore_HyperlocalDarkStore_bounce_cheque_zero_Lot073"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_074",
            "credit_cap_50k_horecakitchensupply",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "BasmatiPaddy_KiranaBnplScore",
            271,
            5,
            1.3,
            83.8,
            "KiranaBnplScore_HorecaKitchenSupply_credit_cap_50k_Lot074"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_075",
            "dunning_lock_day3_mandispotauction",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "ExoticBerries_KiranaBnplScore",
            84,
            1,
            1.45,
            95.6,
            "KiranaBnplScore_MandiSpotAuction_dunning_lock_day3_Lot075"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_076",
            "gst_filing_regular_pulpprocessingdiv",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "TableGrapes_KiranaBnplScore",
            45,
            2,
            1.6,
            92.8,
            "KiranaBnplScore_PulpProcessingDiv_gst_filing_regular_Lot076"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_077",
            "reorder_freq_wk_villagecollection",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "HighOilGroundnut_KiranaBnplScore",
            73,
            3,
            1.75,
            89.4,
            "KiranaBnplScore_VillageCollection_reorder_freq_wk_Lot077"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_078",
            "bounce_cheque_zero_hydrocoolingbay",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "LeafyGreens_KiranaBnplScore",
            116,
            4,
            1.9,
            92.8,
            "KiranaBnplScore_HydroCoolingBay_bounce_cheque_zero_Lot078"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_079",
            "credit_cap_50k_controlledatmos",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "BasmatiPaddy_KiranaBnplScore",
            169,
            5,
            2.05,
            88.3,
            "KiranaBnplScore_ControlledAtmos_credit_cap_50k_Lot079"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_080",
            "dunning_lock_day3_citycrossdock",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "ExoticBerries_KiranaBnplScore",
            232,
            1,
            1.0,
            83.8,
            "KiranaBnplScore_CityCrossDock_dunning_lock_day3_Lot080"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_081",
            "gst_filing_regular_kiranamorningdrop",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "TableGrapes_KiranaBnplScore",
            45,
            2,
            1.15,
            95.6,
            "KiranaBnplScore_KiranaMorningDrop_gst_filing_regular_Lot081"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_082",
            "reorder_freq_wk_directharvestbox",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "HighOilGroundnut_KiranaBnplScore",
            63,
            3,
            1.3,
            92.8,
            "KiranaBnplScore_DirectHarvestBox_reorder_freq_wk_Lot082"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_083",
            "bounce_cheque_zero_exportphytolane",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "LeafyGreens_KiranaBnplScore",
            91,
            4,
            1.45,
            89.4,
            "KiranaBnplScore_ExportPhytoLane_bounce_cheque_zero_Lot083"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_084",
            "credit_cap_50k_foodbankrecovery",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "BasmatiPaddy_KiranaBnplScore",
            134,
            5,
            1.6,
            92.8,
            "KiranaBnplScore_FoodBankRecovery_credit_cap_50k_Lot084"
        ));
        return rows;
    }

    private static List<KiranaBnplScoreControlSpec> loadSettlementStageSpecs() {
        List<KiranaBnplScoreControlSpec> rows = new ArrayList<>(22);
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_085",
            "dunning_lock_day3_directharvestbox",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            247,
            1,
            1.75,
            85.0,
            "KiranaBnplScore_DirectHarvestBox_dunning_lock_day3_Lot085"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_086",
            "gst_filing_regular_exportphytolane",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            60,
            2,
            1.9,
            96.8,
            "KiranaBnplScore_ExportPhytoLane_gst_filing_regular_Lot086"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_087",
            "reorder_freq_wk_foodbankrecovery",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            78,
            3,
            2.05,
            94.0,
            "KiranaBnplScore_FoodBankRecovery_reorder_freq_wk_Lot087"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_088",
            "bounce_cheque_zero_fpoaggregation",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            106,
            4,
            1.0,
            90.6,
            "KiranaBnplScore_FpoAggregation_bounce_cheque_zero_Lot088"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_089",
            "credit_cap_50k_packhouseline",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            149,
            5,
            1.15,
            86.8,
            "KiranaBnplScore_PackhouseLine_credit_cap_50k_Lot089"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_090",
            "dunning_lock_day3_reefertrunkline",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            202,
            1,
            1.3,
            89.5,
            "KiranaBnplScore_ReeferTrunkLine_dunning_lock_day3_Lot090"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_091",
            "gst_filing_regular_hyperlocaldarkstore",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            265,
            2,
            1.45,
            85.0,
            "KiranaBnplScore_HyperlocalDarkStore_gst_filing_regular_Lot091"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_092",
            "reorder_freq_wk_horecakitchensupply",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            78,
            3,
            1.6,
            96.8,
            "KiranaBnplScore_HorecaKitchenSupply_reorder_freq_wk_Lot092"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_093",
            "bounce_cheque_zero_mandispotauction",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            96,
            4,
            1.75,
            94.0,
            "KiranaBnplScore_MandiSpotAuction_bounce_cheque_zero_Lot093"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_094",
            "credit_cap_50k_pulpprocessingdiv",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            124,
            5,
            1.9,
            90.6,
            "KiranaBnplScore_PulpProcessingDiv_credit_cap_50k_Lot094"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_095",
            "dunning_lock_day3_villagecollection",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            110,
            1,
            2.05,
            86.8,
            "KiranaBnplScore_VillageCollection_dunning_lock_day3_Lot095"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_096",
            "gst_filing_regular_hydrocoolingbay",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            163,
            2,
            1.0,
            89.5,
            "KiranaBnplScore_HydroCoolingBay_gst_filing_regular_Lot096"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_097",
            "reorder_freq_wk_controlledatmos",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            226,
            3,
            1.15,
            85.0,
            "KiranaBnplScore_ControlledAtmos_reorder_freq_wk_Lot097"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_098",
            "bounce_cheque_zero_citycrossdock",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            39,
            4,
            1.3,
            96.8,
            "KiranaBnplScore_CityCrossDock_bounce_cheque_zero_Lot098"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_099",
            "credit_cap_50k_kiranamorningdrop",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            57,
            5,
            1.45,
            94.0,
            "KiranaBnplScore_KiranaMorningDrop_credit_cap_50k_Lot099"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_100",
            "dunning_lock_day3_directharvestbox",
            "UPI_T1_SETTLE_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            85,
            1,
            1.6,
            90.6,
            "KiranaBnplScore_DirectHarvestBox_dunning_lock_day3_Lot100"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_gst_filing_regular_101",
            "gst_filing_regular_exportphytolane",
            "IOT_LORA_POLL_KIRANABNPLSCORE",
            "SpiceCardamom_KiranaBnplScore",
            128,
            2,
            1.75,
            86.8,
            "KiranaBnplScore_ExportPhytoLane_gst_filing_regular_Lot101"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_reorder_freq_wk_102",
            "reorder_freq_wk_foodbankrecovery",
            "VRP_MILK_RUN_KIRANABNPLSCORE",
            "CitrusOrchards_KiranaBnplScore",
            181,
            3,
            1.9,
            89.5,
            "KiranaBnplScore_FoodBankRecovery_reorder_freq_wk_Lot102"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_bounce_cheque_zero_103",
            "bounce_cheque_zero_fpoaggregation",
            "COA_MRL_ASSAY_KIRANABNPLSCORE",
            "A2DairyColdChain_KiranaBnplScore",
            244,
            4,
            2.05,
            85.0,
            "KiranaBnplScore_FpoAggregation_bounce_cheque_zero_Lot103"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_credit_cap_50k_104",
            "credit_cap_50k_packhouseline",
            "COLD_CHAIN_2_4C_KIRANABNPLSCORE",
            "SolanaceousVeg_KiranaBnplScore",
            57,
            5,
            1.0,
            96.8,
            "KiranaBnplScore_PackhouseLine_credit_cap_50k_Lot104"
        ));
        rows.add(new KiranaBnplScoreControlSpec(
            "ac_kirana_bnpl_score_dunning_lock_day3_105",
            "dunning_lock_day3_reefertrunkline",
            "FEFO_LOT_LOCK_KIRANABNPLSCORE",
            "DurumWheat_KiranaBnplScore",
            75,
            1,
            1.15,
            94.0,
            "KiranaBnplScore_ReeferTrunkLine_dunning_lock_day3_Lot105"
        ));
        return rows;
    }

    public double computeKiranaBnplScoreGstFilingRegularYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KiranaBnplScore.gst_filing_regular");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKiranaBnplScoreReorderFreqWkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KiranaBnplScore.reorder_freq_wk");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKiranaBnplScoreBounceChequeZeroYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KiranaBnplScore.bounce_cheque_zero");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKiranaBnplScoreCreditCap50kYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KiranaBnplScore.credit_cap_50k");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKiranaBnplScoreDunningLockDay3YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KiranaBnplScore.dunning_lock_day3");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
