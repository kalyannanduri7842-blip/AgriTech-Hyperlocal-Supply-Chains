package com.agriconnect.supplychain.parametricrisk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CropLoanSubventionChainEngine {

    public record CropLoanSubventionControlSpec(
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

    public record CropLoanSubventionComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<CropLoanSubventionControlSpec> exceptionsFound
    ) {}

    private final Map<String, CropLoanSubventionControlSpec> specLedger = new LinkedHashMap<>();

    public CropLoanSubventionChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<CropLoanSubventionControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public CropLoanSubventionComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<CropLoanSubventionControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new CropLoanSubventionComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<CropLoanSubventionControlSpec> loadHarvestStageSpecs() {
        List<CropLoanSubventionControlSpec> rows = new ArrayList<>(22);
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_001",
            "kcc_3l_interest_4_fpoaggregation",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            48,
            2,
            1.15,
            96.4,
            "CropLoanSubvention_FpoAggregation_kcc_3l_interest_4_Lot001"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_002",
            "timely_repay_3pct_packhouseline",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            76,
            3,
            1.3,
            93.0,
            "CropLoanSubvention_PackhouseLine_timely_repay_3pct_Lot002"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_003",
            "day_count_365_reefertrunkline",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            119,
            4,
            1.45,
            89.2,
            "CropLoanSubvention_ReeferTrunkLine_day_count_365_Lot003"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_004",
            "npa_grace_reset_hyperlocaldarkstore",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            172,
            5,
            1.6,
            84.7,
            "CropLoanSubvention_HyperlocalDarkStore_npa_grace_reset_Lot004"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_005",
            "bank_claim_batch_horecakitchensupply",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            235,
            1,
            1.75,
            80.2,
            "CropLoanSubvention_HorecaKitchenSupply_bank_claim_batch_Lot005"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_006",
            "kcc_3l_interest_4_mandispotauction",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            48,
            2,
            1.9,
            97.0,
            "CropLoanSubvention_MandiSpotAuction_kcc_3l_interest_4_Lot006"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_007",
            "timely_repay_3pct_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            66,
            3,
            2.05,
            96.4,
            "CropLoanSubvention_PulpProcessingDiv_timely_repay_3pct_Lot007"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_008",
            "day_count_365_villagecollection",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            94,
            4,
            1.0,
            93.0,
            "CropLoanSubvention_VillageCollection_day_count_365_Lot008"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_009",
            "npa_grace_reset_hydrocoolingbay",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            137,
            5,
            1.15,
            89.2,
            "CropLoanSubvention_HydroCoolingBay_npa_grace_reset_Lot009"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_010",
            "bank_claim_batch_controlledatmos",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            190,
            1,
            1.3,
            84.7,
            "CropLoanSubvention_ControlledAtmos_bank_claim_batch_Lot010"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_011",
            "kcc_3l_interest_4_citycrossdock",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            253,
            2,
            1.45,
            80.2,
            "CropLoanSubvention_CityCrossDock_kcc_3l_interest_4_Lot011"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_012",
            "timely_repay_3pct_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            66,
            3,
            1.6,
            97.0,
            "CropLoanSubvention_KiranaMorningDrop_timely_repay_3pct_Lot012"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_013",
            "day_count_365_directharvestbox",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            84,
            4,
            1.75,
            96.4,
            "CropLoanSubvention_DirectHarvestBox_day_count_365_Lot013"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_014",
            "npa_grace_reset_exportphytolane",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            112,
            5,
            1.9,
            93.0,
            "CropLoanSubvention_ExportPhytoLane_npa_grace_reset_Lot014"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_015",
            "bank_claim_batch_foodbankrecovery",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            155,
            1,
            2.05,
            89.2,
            "CropLoanSubvention_FoodBankRecovery_bank_claim_batch_Lot015"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_016",
            "kcc_3l_interest_4_fpoaggregation",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            208,
            2,
            1.0,
            84.7,
            "CropLoanSubvention_FpoAggregation_kcc_3l_interest_4_Lot016"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_017",
            "timely_repay_3pct_packhouseline",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            271,
            3,
            1.15,
            80.2,
            "CropLoanSubvention_PackhouseLine_timely_repay_3pct_Lot017"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_018",
            "day_count_365_reefertrunkline",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            84,
            4,
            1.3,
            97.0,
            "CropLoanSubvention_ReeferTrunkLine_day_count_365_Lot018"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_019",
            "npa_grace_reset_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            45,
            5,
            1.45,
            96.4,
            "CropLoanSubvention_HyperlocalDarkStore_npa_grace_reset_Lot019"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_020",
            "bank_claim_batch_horecakitchensupply",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            73,
            1,
            1.6,
            93.0,
            "CropLoanSubvention_HorecaKitchenSupply_bank_claim_batch_Lot020"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_021",
            "kcc_3l_interest_4_mandispotauction",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            116,
            2,
            1.75,
            89.2,
            "CropLoanSubvention_MandiSpotAuction_kcc_3l_interest_4_Lot021"
        ));
        return rows;
    }

    private static List<CropLoanSubventionControlSpec> loadSortingStageSpecs() {
        List<CropLoanSubventionControlSpec> rows = new ArrayList<>(22);
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_022",
            "timely_repay_3pct_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "TableGrapes_CropLoanSubvention",
            229,
            3,
            1.9,
            81.4,
            "CropLoanSubvention_HyperlocalDarkStore_timely_repay_3pct_Lot022"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_023",
            "day_count_365_horecakitchensupply",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "HighOilGroundnut_CropLoanSubvention",
            42,
            4,
            2.05,
            93.2,
            "CropLoanSubvention_HorecaKitchenSupply_day_count_365_Lot023"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_024",
            "npa_grace_reset_mandispotauction",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "LeafyGreens_CropLoanSubvention",
            60,
            5,
            1.0,
            97.0,
            "CropLoanSubvention_MandiSpotAuction_npa_grace_reset_Lot024"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_025",
            "bank_claim_batch_pulpprocessingdiv",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "BasmatiPaddy_CropLoanSubvention",
            88,
            1,
            1.15,
            94.2,
            "CropLoanSubvention_PulpProcessingDiv_bank_claim_batch_Lot025"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_026",
            "kcc_3l_interest_4_villagecollection",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "ExoticBerries_CropLoanSubvention",
            131,
            2,
            1.3,
            90.4,
            "CropLoanSubvention_VillageCollection_kcc_3l_interest_4_Lot026"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_027",
            "timely_repay_3pct_hydrocoolingbay",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "TableGrapes_CropLoanSubvention",
            184,
            3,
            1.45,
            85.9,
            "CropLoanSubvention_HydroCoolingBay_timely_repay_3pct_Lot027"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_028",
            "day_count_365_controlledatmos",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "HighOilGroundnut_CropLoanSubvention",
            247,
            4,
            1.6,
            81.4,
            "CropLoanSubvention_ControlledAtmos_day_count_365_Lot028"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_029",
            "npa_grace_reset_citycrossdock",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "LeafyGreens_CropLoanSubvention",
            60,
            5,
            1.75,
            93.2,
            "CropLoanSubvention_CityCrossDock_npa_grace_reset_Lot029"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_030",
            "bank_claim_batch_kiranamorningdrop",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "BasmatiPaddy_CropLoanSubvention",
            78,
            1,
            1.9,
            97.0,
            "CropLoanSubvention_KiranaMorningDrop_bank_claim_batch_Lot030"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_031",
            "kcc_3l_interest_4_directharvestbox",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "ExoticBerries_CropLoanSubvention",
            106,
            2,
            2.05,
            94.2,
            "CropLoanSubvention_DirectHarvestBox_kcc_3l_interest_4_Lot031"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_032",
            "timely_repay_3pct_exportphytolane",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "TableGrapes_CropLoanSubvention",
            149,
            3,
            1.0,
            90.4,
            "CropLoanSubvention_ExportPhytoLane_timely_repay_3pct_Lot032"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_033",
            "day_count_365_foodbankrecovery",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "HighOilGroundnut_CropLoanSubvention",
            202,
            4,
            1.15,
            85.9,
            "CropLoanSubvention_FoodBankRecovery_day_count_365_Lot033"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_034",
            "npa_grace_reset_fpoaggregation",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "LeafyGreens_CropLoanSubvention",
            265,
            5,
            1.3,
            81.4,
            "CropLoanSubvention_FpoAggregation_npa_grace_reset_Lot034"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_035",
            "bank_claim_batch_packhouseline",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "BasmatiPaddy_CropLoanSubvention",
            78,
            1,
            1.45,
            93.2,
            "CropLoanSubvention_PackhouseLine_bank_claim_batch_Lot035"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_036",
            "kcc_3l_interest_4_reefertrunkline",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "ExoticBerries_CropLoanSubvention",
            96,
            2,
            1.6,
            97.0,
            "CropLoanSubvention_ReeferTrunkLine_kcc_3l_interest_4_Lot036"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_037",
            "timely_repay_3pct_hyperlocaldarkstore",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "TableGrapes_CropLoanSubvention",
            124,
            3,
            1.75,
            94.2,
            "CropLoanSubvention_HyperlocalDarkStore_timely_repay_3pct_Lot037"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_038",
            "day_count_365_horecakitchensupply",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "HighOilGroundnut_CropLoanSubvention",
            110,
            4,
            1.9,
            90.4,
            "CropLoanSubvention_HorecaKitchenSupply_day_count_365_Lot038"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_039",
            "npa_grace_reset_mandispotauction",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "LeafyGreens_CropLoanSubvention",
            163,
            5,
            2.05,
            85.9,
            "CropLoanSubvention_MandiSpotAuction_npa_grace_reset_Lot039"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_040",
            "bank_claim_batch_pulpprocessingdiv",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "BasmatiPaddy_CropLoanSubvention",
            226,
            1,
            1.0,
            81.4,
            "CropLoanSubvention_PulpProcessingDiv_bank_claim_batch_Lot040"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_041",
            "kcc_3l_interest_4_villagecollection",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "ExoticBerries_CropLoanSubvention",
            39,
            2,
            1.15,
            93.2,
            "CropLoanSubvention_VillageCollection_kcc_3l_interest_4_Lot041"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_042",
            "timely_repay_3pct_hydrocoolingbay",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "TableGrapes_CropLoanSubvention",
            57,
            3,
            1.3,
            97.0,
            "CropLoanSubvention_HydroCoolingBay_timely_repay_3pct_Lot042"
        ));
        return rows;
    }

    private static List<CropLoanSubventionControlSpec> loadColdTransitStageSpecs() {
        List<CropLoanSubventionControlSpec> rows = new ArrayList<>(22);
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_043",
            "day_count_365_pulpprocessingdiv",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            125,
            4,
            1.45,
            91.6,
            "CropLoanSubvention_PulpProcessingDiv_day_count_365_Lot043"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_044",
            "npa_grace_reset_villagecollection",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            178,
            5,
            1.6,
            87.1,
            "CropLoanSubvention_VillageCollection_npa_grace_reset_Lot044"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_045",
            "bank_claim_batch_hydrocoolingbay",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            241,
            1,
            1.75,
            82.6,
            "CropLoanSubvention_HydroCoolingBay_bank_claim_batch_Lot045"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_046",
            "kcc_3l_interest_4_controlledatmos",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            54,
            2,
            1.9,
            94.4,
            "CropLoanSubvention_ControlledAtmos_kcc_3l_interest_4_Lot046"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_047",
            "timely_repay_3pct_citycrossdock",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            72,
            3,
            2.05,
            91.6,
            "CropLoanSubvention_CityCrossDock_timely_repay_3pct_Lot047"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_048",
            "day_count_365_kiranamorningdrop",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            100,
            4,
            1.0,
            95.4,
            "CropLoanSubvention_KiranaMorningDrop_day_count_365_Lot048"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_049",
            "npa_grace_reset_directharvestbox",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            143,
            5,
            1.15,
            91.6,
            "CropLoanSubvention_DirectHarvestBox_npa_grace_reset_Lot049"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_050",
            "bank_claim_batch_exportphytolane",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            196,
            1,
            1.3,
            87.1,
            "CropLoanSubvention_ExportPhytoLane_bank_claim_batch_Lot050"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_051",
            "kcc_3l_interest_4_foodbankrecovery",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            259,
            2,
            1.45,
            82.6,
            "CropLoanSubvention_FoodBankRecovery_kcc_3l_interest_4_Lot051"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_052",
            "timely_repay_3pct_fpoaggregation",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            72,
            3,
            1.6,
            94.4,
            "CropLoanSubvention_FpoAggregation_timely_repay_3pct_Lot052"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_053",
            "day_count_365_packhouseline",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            90,
            4,
            1.75,
            91.6,
            "CropLoanSubvention_PackhouseLine_day_count_365_Lot053"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_054",
            "npa_grace_reset_reefertrunkline",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            118,
            5,
            1.9,
            95.4,
            "CropLoanSubvention_ReeferTrunkLine_npa_grace_reset_Lot054"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_055",
            "bank_claim_batch_hyperlocaldarkstore",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            161,
            1,
            2.05,
            91.6,
            "CropLoanSubvention_HyperlocalDarkStore_bank_claim_batch_Lot055"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_056",
            "kcc_3l_interest_4_horecakitchensupply",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            214,
            2,
            1.0,
            87.1,
            "CropLoanSubvention_HorecaKitchenSupply_kcc_3l_interest_4_Lot056"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_057",
            "timely_repay_3pct_mandispotauction",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            220,
            3,
            1.15,
            82.6,
            "CropLoanSubvention_MandiSpotAuction_timely_repay_3pct_Lot057"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_058",
            "day_count_365_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            33,
            4,
            1.3,
            94.4,
            "CropLoanSubvention_PulpProcessingDiv_day_count_365_Lot058"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_059",
            "npa_grace_reset_villagecollection",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            51,
            5,
            1.45,
            91.6,
            "CropLoanSubvention_VillageCollection_npa_grace_reset_Lot059"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_060",
            "bank_claim_batch_hydrocoolingbay",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            79,
            1,
            1.6,
            95.4,
            "CropLoanSubvention_HydroCoolingBay_bank_claim_batch_Lot060"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_061",
            "kcc_3l_interest_4_controlledatmos",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            122,
            2,
            1.75,
            91.6,
            "CropLoanSubvention_ControlledAtmos_kcc_3l_interest_4_Lot061"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_062",
            "timely_repay_3pct_citycrossdock",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            175,
            3,
            1.9,
            87.1,
            "CropLoanSubvention_CityCrossDock_timely_repay_3pct_Lot062"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_063",
            "day_count_365_kiranamorningdrop",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            238,
            4,
            2.05,
            82.6,
            "CropLoanSubvention_KiranaMorningDrop_day_count_365_Lot063"
        ));
        return rows;
    }

    private static List<CropLoanSubventionControlSpec> loadDarkStoreStageSpecs() {
        List<CropLoanSubventionControlSpec> rows = new ArrayList<>(22);
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_064",
            "npa_grace_reset_controlledatmos",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "BasmatiPaddy_CropLoanSubvention",
            66,
            5,
            1.0,
            92.8,
            "CropLoanSubvention_ControlledAtmos_npa_grace_reset_Lot064"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_065",
            "bank_claim_batch_citycrossdock",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "ExoticBerries_CropLoanSubvention",
            94,
            1,
            1.15,
            89.4,
            "CropLoanSubvention_CityCrossDock_bank_claim_batch_Lot065"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_066",
            "kcc_3l_interest_4_kiranamorningdrop",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "TableGrapes_CropLoanSubvention",
            137,
            2,
            1.3,
            92.8,
            "CropLoanSubvention_KiranaMorningDrop_kcc_3l_interest_4_Lot066"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_067",
            "timely_repay_3pct_directharvestbox",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "HighOilGroundnut_CropLoanSubvention",
            190,
            3,
            1.45,
            88.3,
            "CropLoanSubvention_DirectHarvestBox_timely_repay_3pct_Lot067"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_068",
            "day_count_365_exportphytolane",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "LeafyGreens_CropLoanSubvention",
            253,
            4,
            1.6,
            83.8,
            "CropLoanSubvention_ExportPhytoLane_day_count_365_Lot068"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_069",
            "npa_grace_reset_foodbankrecovery",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "BasmatiPaddy_CropLoanSubvention",
            66,
            5,
            1.75,
            95.6,
            "CropLoanSubvention_FoodBankRecovery_npa_grace_reset_Lot069"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_070",
            "bank_claim_batch_fpoaggregation",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "ExoticBerries_CropLoanSubvention",
            84,
            1,
            1.9,
            92.8,
            "CropLoanSubvention_FpoAggregation_bank_claim_batch_Lot070"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_071",
            "kcc_3l_interest_4_packhouseline",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "TableGrapes_CropLoanSubvention",
            112,
            2,
            2.05,
            89.4,
            "CropLoanSubvention_PackhouseLine_kcc_3l_interest_4_Lot071"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_072",
            "timely_repay_3pct_reefertrunkline",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "HighOilGroundnut_CropLoanSubvention",
            155,
            3,
            1.0,
            92.8,
            "CropLoanSubvention_ReeferTrunkLine_timely_repay_3pct_Lot072"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_073",
            "day_count_365_hyperlocaldarkstore",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "LeafyGreens_CropLoanSubvention",
            208,
            4,
            1.15,
            88.3,
            "CropLoanSubvention_HyperlocalDarkStore_day_count_365_Lot073"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_074",
            "npa_grace_reset_horecakitchensupply",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "BasmatiPaddy_CropLoanSubvention",
            271,
            5,
            1.3,
            83.8,
            "CropLoanSubvention_HorecaKitchenSupply_npa_grace_reset_Lot074"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_075",
            "bank_claim_batch_mandispotauction",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "ExoticBerries_CropLoanSubvention",
            84,
            1,
            1.45,
            95.6,
            "CropLoanSubvention_MandiSpotAuction_bank_claim_batch_Lot075"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_076",
            "kcc_3l_interest_4_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "TableGrapes_CropLoanSubvention",
            45,
            2,
            1.6,
            92.8,
            "CropLoanSubvention_PulpProcessingDiv_kcc_3l_interest_4_Lot076"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_077",
            "timely_repay_3pct_villagecollection",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "HighOilGroundnut_CropLoanSubvention",
            73,
            3,
            1.75,
            89.4,
            "CropLoanSubvention_VillageCollection_timely_repay_3pct_Lot077"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_078",
            "day_count_365_hydrocoolingbay",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "LeafyGreens_CropLoanSubvention",
            116,
            4,
            1.9,
            92.8,
            "CropLoanSubvention_HydroCoolingBay_day_count_365_Lot078"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_079",
            "npa_grace_reset_controlledatmos",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "BasmatiPaddy_CropLoanSubvention",
            169,
            5,
            2.05,
            88.3,
            "CropLoanSubvention_ControlledAtmos_npa_grace_reset_Lot079"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_080",
            "bank_claim_batch_citycrossdock",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "ExoticBerries_CropLoanSubvention",
            232,
            1,
            1.0,
            83.8,
            "CropLoanSubvention_CityCrossDock_bank_claim_batch_Lot080"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_081",
            "kcc_3l_interest_4_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "TableGrapes_CropLoanSubvention",
            45,
            2,
            1.15,
            95.6,
            "CropLoanSubvention_KiranaMorningDrop_kcc_3l_interest_4_Lot081"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_082",
            "timely_repay_3pct_directharvestbox",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "HighOilGroundnut_CropLoanSubvention",
            63,
            3,
            1.3,
            92.8,
            "CropLoanSubvention_DirectHarvestBox_timely_repay_3pct_Lot082"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_083",
            "day_count_365_exportphytolane",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "LeafyGreens_CropLoanSubvention",
            91,
            4,
            1.45,
            89.4,
            "CropLoanSubvention_ExportPhytoLane_day_count_365_Lot083"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_084",
            "npa_grace_reset_foodbankrecovery",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "BasmatiPaddy_CropLoanSubvention",
            134,
            5,
            1.6,
            92.8,
            "CropLoanSubvention_FoodBankRecovery_npa_grace_reset_Lot084"
        ));
        return rows;
    }

    private static List<CropLoanSubventionControlSpec> loadSettlementStageSpecs() {
        List<CropLoanSubventionControlSpec> rows = new ArrayList<>(22);
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_085",
            "bank_claim_batch_directharvestbox",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            247,
            1,
            1.75,
            85.0,
            "CropLoanSubvention_DirectHarvestBox_bank_claim_batch_Lot085"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_086",
            "kcc_3l_interest_4_exportphytolane",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            60,
            2,
            1.9,
            96.8,
            "CropLoanSubvention_ExportPhytoLane_kcc_3l_interest_4_Lot086"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_087",
            "timely_repay_3pct_foodbankrecovery",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            78,
            3,
            2.05,
            94.0,
            "CropLoanSubvention_FoodBankRecovery_timely_repay_3pct_Lot087"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_088",
            "day_count_365_fpoaggregation",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            106,
            4,
            1.0,
            90.6,
            "CropLoanSubvention_FpoAggregation_day_count_365_Lot088"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_089",
            "npa_grace_reset_packhouseline",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            149,
            5,
            1.15,
            86.8,
            "CropLoanSubvention_PackhouseLine_npa_grace_reset_Lot089"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_090",
            "bank_claim_batch_reefertrunkline",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            202,
            1,
            1.3,
            89.5,
            "CropLoanSubvention_ReeferTrunkLine_bank_claim_batch_Lot090"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_091",
            "kcc_3l_interest_4_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            265,
            2,
            1.45,
            85.0,
            "CropLoanSubvention_HyperlocalDarkStore_kcc_3l_interest_4_Lot091"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_092",
            "timely_repay_3pct_horecakitchensupply",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            78,
            3,
            1.6,
            96.8,
            "CropLoanSubvention_HorecaKitchenSupply_timely_repay_3pct_Lot092"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_093",
            "day_count_365_mandispotauction",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            96,
            4,
            1.75,
            94.0,
            "CropLoanSubvention_MandiSpotAuction_day_count_365_Lot093"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_094",
            "npa_grace_reset_pulpprocessingdiv",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            124,
            5,
            1.9,
            90.6,
            "CropLoanSubvention_PulpProcessingDiv_npa_grace_reset_Lot094"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_095",
            "bank_claim_batch_villagecollection",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            110,
            1,
            2.05,
            86.8,
            "CropLoanSubvention_VillageCollection_bank_claim_batch_Lot095"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_096",
            "kcc_3l_interest_4_hydrocoolingbay",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            163,
            2,
            1.0,
            89.5,
            "CropLoanSubvention_HydroCoolingBay_kcc_3l_interest_4_Lot096"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_097",
            "timely_repay_3pct_controlledatmos",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            226,
            3,
            1.15,
            85.0,
            "CropLoanSubvention_ControlledAtmos_timely_repay_3pct_Lot097"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_098",
            "day_count_365_citycrossdock",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            39,
            4,
            1.3,
            96.8,
            "CropLoanSubvention_CityCrossDock_day_count_365_Lot098"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_099",
            "npa_grace_reset_kiranamorningdrop",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            57,
            5,
            1.45,
            94.0,
            "CropLoanSubvention_KiranaMorningDrop_npa_grace_reset_Lot099"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_100",
            "bank_claim_batch_directharvestbox",
            "UPI_T1_SETTLE_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            85,
            1,
            1.6,
            90.6,
            "CropLoanSubvention_DirectHarvestBox_bank_claim_batch_Lot100"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_kcc_3l_interest_4_101",
            "kcc_3l_interest_4_exportphytolane",
            "IOT_LORA_POLL_CROPLOANSUBVENTION",
            "SpiceCardamom_CropLoanSubvention",
            128,
            2,
            1.75,
            86.8,
            "CropLoanSubvention_ExportPhytoLane_kcc_3l_interest_4_Lot101"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_timely_repay_3pct_102",
            "timely_repay_3pct_foodbankrecovery",
            "VRP_MILK_RUN_CROPLOANSUBVENTION",
            "CitrusOrchards_CropLoanSubvention",
            181,
            3,
            1.9,
            89.5,
            "CropLoanSubvention_FoodBankRecovery_timely_repay_3pct_Lot102"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_day_count_365_103",
            "day_count_365_fpoaggregation",
            "COA_MRL_ASSAY_CROPLOANSUBVENTION",
            "A2DairyColdChain_CropLoanSubvention",
            244,
            4,
            2.05,
            85.0,
            "CropLoanSubvention_FpoAggregation_day_count_365_Lot103"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_npa_grace_reset_104",
            "npa_grace_reset_packhouseline",
            "COLD_CHAIN_2_4C_CROPLOANSUBVENTION",
            "SolanaceousVeg_CropLoanSubvention",
            57,
            5,
            1.0,
            96.8,
            "CropLoanSubvention_PackhouseLine_npa_grace_reset_Lot104"
        ));
        rows.add(new CropLoanSubventionControlSpec(
            "ac_crop_loan_subvention_bank_claim_batch_105",
            "bank_claim_batch_reefertrunkline",
            "FEFO_LOT_LOCK_CROPLOANSUBVENTION",
            "DurumWheat_CropLoanSubvention",
            75,
            1,
            1.15,
            94.0,
            "CropLoanSubvention_ReeferTrunkLine_bank_claim_batch_Lot105"
        ));
        return rows;
    }

    public double computeCropLoanSubventionKcc3lInterest4YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CropLoanSubvention.kcc_3l_interest_4");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCropLoanSubventionTimelyRepay3pctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CropLoanSubvention.timely_repay_3pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCropLoanSubventionDayCount365YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CropLoanSubvention.day_count_365");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCropLoanSubventionNpaGraceResetYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CropLoanSubvention.npa_grace_reset");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCropLoanSubventionBankClaimBatchYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CropLoanSubvention.bank_claim_batch");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
