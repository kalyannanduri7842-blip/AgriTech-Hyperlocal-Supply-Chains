package com.agriconnect.supplychain.growersettlement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FpoDividendPoolChainEngine {

    public record FpoDividendPoolControlSpec(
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

    public record FpoDividendPoolComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<FpoDividendPoolControlSpec> exceptionsFound
    ) {}

    private final Map<String, FpoDividendPoolControlSpec> specLedger = new LinkedHashMap<>();

    public FpoDividendPoolChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<FpoDividendPoolControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public FpoDividendPoolComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<FpoDividendPoolControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new FpoDividendPoolComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<FpoDividendPoolControlSpec> loadHarvestStageSpecs() {
        List<FpoDividendPoolControlSpec> rows = new ArrayList<>(22);
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_001",
            "patronage_tonnage_fpoaggregation",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            48,
            2,
            1.15,
            96.4,
            "FpoDividendPool_FpoAggregation_patronage_tonnage_Lot001"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_002",
            "grade_a_bonus_share_packhouseline",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            76,
            3,
            1.3,
            93.0,
            "FpoDividendPool_PackhouseLine_grade_a_bonus_share_Lot002"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_003",
            "mandi_fee_rebate_reefertrunkline",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            119,
            4,
            1.45,
            89.2,
            "FpoDividendPool_ReeferTrunkLine_mandi_fee_rebate_Lot003"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_004",
            "reserve_fund_10pct_hyperlocaldarkstore",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            172,
            5,
            1.6,
            84.7,
            "FpoDividendPool_HyperlocalDarkStore_reserve_fund_10pct_Lot004"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_005",
            "member_statement_horecakitchensupply",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            235,
            1,
            1.75,
            80.2,
            "FpoDividendPool_HorecaKitchenSupply_member_statement_Lot005"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_006",
            "patronage_tonnage_mandispotauction",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            48,
            2,
            1.9,
            97.0,
            "FpoDividendPool_MandiSpotAuction_patronage_tonnage_Lot006"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_007",
            "grade_a_bonus_share_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            66,
            3,
            2.05,
            96.4,
            "FpoDividendPool_PulpProcessingDiv_grade_a_bonus_share_Lot007"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_008",
            "mandi_fee_rebate_villagecollection",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            94,
            4,
            1.0,
            93.0,
            "FpoDividendPool_VillageCollection_mandi_fee_rebate_Lot008"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_009",
            "reserve_fund_10pct_hydrocoolingbay",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            137,
            5,
            1.15,
            89.2,
            "FpoDividendPool_HydroCoolingBay_reserve_fund_10pct_Lot009"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_010",
            "member_statement_controlledatmos",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            190,
            1,
            1.3,
            84.7,
            "FpoDividendPool_ControlledAtmos_member_statement_Lot010"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_011",
            "patronage_tonnage_citycrossdock",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            253,
            2,
            1.45,
            80.2,
            "FpoDividendPool_CityCrossDock_patronage_tonnage_Lot011"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_012",
            "grade_a_bonus_share_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            66,
            3,
            1.6,
            97.0,
            "FpoDividendPool_KiranaMorningDrop_grade_a_bonus_share_Lot012"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_013",
            "mandi_fee_rebate_directharvestbox",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            84,
            4,
            1.75,
            96.4,
            "FpoDividendPool_DirectHarvestBox_mandi_fee_rebate_Lot013"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_014",
            "reserve_fund_10pct_exportphytolane",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            112,
            5,
            1.9,
            93.0,
            "FpoDividendPool_ExportPhytoLane_reserve_fund_10pct_Lot014"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_015",
            "member_statement_foodbankrecovery",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            155,
            1,
            2.05,
            89.2,
            "FpoDividendPool_FoodBankRecovery_member_statement_Lot015"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_016",
            "patronage_tonnage_fpoaggregation",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            208,
            2,
            1.0,
            84.7,
            "FpoDividendPool_FpoAggregation_patronage_tonnage_Lot016"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_017",
            "grade_a_bonus_share_packhouseline",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            271,
            3,
            1.15,
            80.2,
            "FpoDividendPool_PackhouseLine_grade_a_bonus_share_Lot017"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_018",
            "mandi_fee_rebate_reefertrunkline",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            84,
            4,
            1.3,
            97.0,
            "FpoDividendPool_ReeferTrunkLine_mandi_fee_rebate_Lot018"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_019",
            "reserve_fund_10pct_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            45,
            5,
            1.45,
            96.4,
            "FpoDividendPool_HyperlocalDarkStore_reserve_fund_10pct_Lot019"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_020",
            "member_statement_horecakitchensupply",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            73,
            1,
            1.6,
            93.0,
            "FpoDividendPool_HorecaKitchenSupply_member_statement_Lot020"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_021",
            "patronage_tonnage_mandispotauction",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            116,
            2,
            1.75,
            89.2,
            "FpoDividendPool_MandiSpotAuction_patronage_tonnage_Lot021"
        ));
        return rows;
    }

    private static List<FpoDividendPoolControlSpec> loadSortingStageSpecs() {
        List<FpoDividendPoolControlSpec> rows = new ArrayList<>(22);
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_022",
            "grade_a_bonus_share_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "TableGrapes_FpoDividendPool",
            229,
            3,
            1.9,
            81.4,
            "FpoDividendPool_HyperlocalDarkStore_grade_a_bonus_share_Lot022"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_023",
            "mandi_fee_rebate_horecakitchensupply",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "HighOilGroundnut_FpoDividendPool",
            42,
            4,
            2.05,
            93.2,
            "FpoDividendPool_HorecaKitchenSupply_mandi_fee_rebate_Lot023"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_024",
            "reserve_fund_10pct_mandispotauction",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "LeafyGreens_FpoDividendPool",
            60,
            5,
            1.0,
            97.0,
            "FpoDividendPool_MandiSpotAuction_reserve_fund_10pct_Lot024"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_025",
            "member_statement_pulpprocessingdiv",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "BasmatiPaddy_FpoDividendPool",
            88,
            1,
            1.15,
            94.2,
            "FpoDividendPool_PulpProcessingDiv_member_statement_Lot025"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_026",
            "patronage_tonnage_villagecollection",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "ExoticBerries_FpoDividendPool",
            131,
            2,
            1.3,
            90.4,
            "FpoDividendPool_VillageCollection_patronage_tonnage_Lot026"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_027",
            "grade_a_bonus_share_hydrocoolingbay",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "TableGrapes_FpoDividendPool",
            184,
            3,
            1.45,
            85.9,
            "FpoDividendPool_HydroCoolingBay_grade_a_bonus_share_Lot027"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_028",
            "mandi_fee_rebate_controlledatmos",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "HighOilGroundnut_FpoDividendPool",
            247,
            4,
            1.6,
            81.4,
            "FpoDividendPool_ControlledAtmos_mandi_fee_rebate_Lot028"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_029",
            "reserve_fund_10pct_citycrossdock",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "LeafyGreens_FpoDividendPool",
            60,
            5,
            1.75,
            93.2,
            "FpoDividendPool_CityCrossDock_reserve_fund_10pct_Lot029"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_030",
            "member_statement_kiranamorningdrop",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "BasmatiPaddy_FpoDividendPool",
            78,
            1,
            1.9,
            97.0,
            "FpoDividendPool_KiranaMorningDrop_member_statement_Lot030"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_031",
            "patronage_tonnage_directharvestbox",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "ExoticBerries_FpoDividendPool",
            106,
            2,
            2.05,
            94.2,
            "FpoDividendPool_DirectHarvestBox_patronage_tonnage_Lot031"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_032",
            "grade_a_bonus_share_exportphytolane",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "TableGrapes_FpoDividendPool",
            149,
            3,
            1.0,
            90.4,
            "FpoDividendPool_ExportPhytoLane_grade_a_bonus_share_Lot032"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_033",
            "mandi_fee_rebate_foodbankrecovery",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "HighOilGroundnut_FpoDividendPool",
            202,
            4,
            1.15,
            85.9,
            "FpoDividendPool_FoodBankRecovery_mandi_fee_rebate_Lot033"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_034",
            "reserve_fund_10pct_fpoaggregation",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "LeafyGreens_FpoDividendPool",
            265,
            5,
            1.3,
            81.4,
            "FpoDividendPool_FpoAggregation_reserve_fund_10pct_Lot034"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_035",
            "member_statement_packhouseline",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "BasmatiPaddy_FpoDividendPool",
            78,
            1,
            1.45,
            93.2,
            "FpoDividendPool_PackhouseLine_member_statement_Lot035"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_036",
            "patronage_tonnage_reefertrunkline",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "ExoticBerries_FpoDividendPool",
            96,
            2,
            1.6,
            97.0,
            "FpoDividendPool_ReeferTrunkLine_patronage_tonnage_Lot036"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_037",
            "grade_a_bonus_share_hyperlocaldarkstore",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "TableGrapes_FpoDividendPool",
            124,
            3,
            1.75,
            94.2,
            "FpoDividendPool_HyperlocalDarkStore_grade_a_bonus_share_Lot037"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_038",
            "mandi_fee_rebate_horecakitchensupply",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "HighOilGroundnut_FpoDividendPool",
            110,
            4,
            1.9,
            90.4,
            "FpoDividendPool_HorecaKitchenSupply_mandi_fee_rebate_Lot038"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_039",
            "reserve_fund_10pct_mandispotauction",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "LeafyGreens_FpoDividendPool",
            163,
            5,
            2.05,
            85.9,
            "FpoDividendPool_MandiSpotAuction_reserve_fund_10pct_Lot039"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_040",
            "member_statement_pulpprocessingdiv",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "BasmatiPaddy_FpoDividendPool",
            226,
            1,
            1.0,
            81.4,
            "FpoDividendPool_PulpProcessingDiv_member_statement_Lot040"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_041",
            "patronage_tonnage_villagecollection",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "ExoticBerries_FpoDividendPool",
            39,
            2,
            1.15,
            93.2,
            "FpoDividendPool_VillageCollection_patronage_tonnage_Lot041"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_042",
            "grade_a_bonus_share_hydrocoolingbay",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "TableGrapes_FpoDividendPool",
            57,
            3,
            1.3,
            97.0,
            "FpoDividendPool_HydroCoolingBay_grade_a_bonus_share_Lot042"
        ));
        return rows;
    }

    private static List<FpoDividendPoolControlSpec> loadColdTransitStageSpecs() {
        List<FpoDividendPoolControlSpec> rows = new ArrayList<>(22);
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_043",
            "mandi_fee_rebate_pulpprocessingdiv",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            125,
            4,
            1.45,
            91.6,
            "FpoDividendPool_PulpProcessingDiv_mandi_fee_rebate_Lot043"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_044",
            "reserve_fund_10pct_villagecollection",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            178,
            5,
            1.6,
            87.1,
            "FpoDividendPool_VillageCollection_reserve_fund_10pct_Lot044"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_045",
            "member_statement_hydrocoolingbay",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            241,
            1,
            1.75,
            82.6,
            "FpoDividendPool_HydroCoolingBay_member_statement_Lot045"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_046",
            "patronage_tonnage_controlledatmos",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            54,
            2,
            1.9,
            94.4,
            "FpoDividendPool_ControlledAtmos_patronage_tonnage_Lot046"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_047",
            "grade_a_bonus_share_citycrossdock",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            72,
            3,
            2.05,
            91.6,
            "FpoDividendPool_CityCrossDock_grade_a_bonus_share_Lot047"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_048",
            "mandi_fee_rebate_kiranamorningdrop",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            100,
            4,
            1.0,
            95.4,
            "FpoDividendPool_KiranaMorningDrop_mandi_fee_rebate_Lot048"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_049",
            "reserve_fund_10pct_directharvestbox",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            143,
            5,
            1.15,
            91.6,
            "FpoDividendPool_DirectHarvestBox_reserve_fund_10pct_Lot049"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_050",
            "member_statement_exportphytolane",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            196,
            1,
            1.3,
            87.1,
            "FpoDividendPool_ExportPhytoLane_member_statement_Lot050"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_051",
            "patronage_tonnage_foodbankrecovery",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            259,
            2,
            1.45,
            82.6,
            "FpoDividendPool_FoodBankRecovery_patronage_tonnage_Lot051"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_052",
            "grade_a_bonus_share_fpoaggregation",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            72,
            3,
            1.6,
            94.4,
            "FpoDividendPool_FpoAggregation_grade_a_bonus_share_Lot052"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_053",
            "mandi_fee_rebate_packhouseline",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            90,
            4,
            1.75,
            91.6,
            "FpoDividendPool_PackhouseLine_mandi_fee_rebate_Lot053"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_054",
            "reserve_fund_10pct_reefertrunkline",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            118,
            5,
            1.9,
            95.4,
            "FpoDividendPool_ReeferTrunkLine_reserve_fund_10pct_Lot054"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_055",
            "member_statement_hyperlocaldarkstore",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            161,
            1,
            2.05,
            91.6,
            "FpoDividendPool_HyperlocalDarkStore_member_statement_Lot055"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_056",
            "patronage_tonnage_horecakitchensupply",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            214,
            2,
            1.0,
            87.1,
            "FpoDividendPool_HorecaKitchenSupply_patronage_tonnage_Lot056"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_057",
            "grade_a_bonus_share_mandispotauction",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            220,
            3,
            1.15,
            82.6,
            "FpoDividendPool_MandiSpotAuction_grade_a_bonus_share_Lot057"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_058",
            "mandi_fee_rebate_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            33,
            4,
            1.3,
            94.4,
            "FpoDividendPool_PulpProcessingDiv_mandi_fee_rebate_Lot058"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_059",
            "reserve_fund_10pct_villagecollection",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            51,
            5,
            1.45,
            91.6,
            "FpoDividendPool_VillageCollection_reserve_fund_10pct_Lot059"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_060",
            "member_statement_hydrocoolingbay",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            79,
            1,
            1.6,
            95.4,
            "FpoDividendPool_HydroCoolingBay_member_statement_Lot060"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_061",
            "patronage_tonnage_controlledatmos",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            122,
            2,
            1.75,
            91.6,
            "FpoDividendPool_ControlledAtmos_patronage_tonnage_Lot061"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_062",
            "grade_a_bonus_share_citycrossdock",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            175,
            3,
            1.9,
            87.1,
            "FpoDividendPool_CityCrossDock_grade_a_bonus_share_Lot062"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_063",
            "mandi_fee_rebate_kiranamorningdrop",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            238,
            4,
            2.05,
            82.6,
            "FpoDividendPool_KiranaMorningDrop_mandi_fee_rebate_Lot063"
        ));
        return rows;
    }

    private static List<FpoDividendPoolControlSpec> loadDarkStoreStageSpecs() {
        List<FpoDividendPoolControlSpec> rows = new ArrayList<>(22);
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_064",
            "reserve_fund_10pct_controlledatmos",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "BasmatiPaddy_FpoDividendPool",
            66,
            5,
            1.0,
            92.8,
            "FpoDividendPool_ControlledAtmos_reserve_fund_10pct_Lot064"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_065",
            "member_statement_citycrossdock",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "ExoticBerries_FpoDividendPool",
            94,
            1,
            1.15,
            89.4,
            "FpoDividendPool_CityCrossDock_member_statement_Lot065"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_066",
            "patronage_tonnage_kiranamorningdrop",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "TableGrapes_FpoDividendPool",
            137,
            2,
            1.3,
            92.8,
            "FpoDividendPool_KiranaMorningDrop_patronage_tonnage_Lot066"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_067",
            "grade_a_bonus_share_directharvestbox",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "HighOilGroundnut_FpoDividendPool",
            190,
            3,
            1.45,
            88.3,
            "FpoDividendPool_DirectHarvestBox_grade_a_bonus_share_Lot067"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_068",
            "mandi_fee_rebate_exportphytolane",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "LeafyGreens_FpoDividendPool",
            253,
            4,
            1.6,
            83.8,
            "FpoDividendPool_ExportPhytoLane_mandi_fee_rebate_Lot068"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_069",
            "reserve_fund_10pct_foodbankrecovery",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "BasmatiPaddy_FpoDividendPool",
            66,
            5,
            1.75,
            95.6,
            "FpoDividendPool_FoodBankRecovery_reserve_fund_10pct_Lot069"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_070",
            "member_statement_fpoaggregation",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "ExoticBerries_FpoDividendPool",
            84,
            1,
            1.9,
            92.8,
            "FpoDividendPool_FpoAggregation_member_statement_Lot070"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_071",
            "patronage_tonnage_packhouseline",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "TableGrapes_FpoDividendPool",
            112,
            2,
            2.05,
            89.4,
            "FpoDividendPool_PackhouseLine_patronage_tonnage_Lot071"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_072",
            "grade_a_bonus_share_reefertrunkline",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "HighOilGroundnut_FpoDividendPool",
            155,
            3,
            1.0,
            92.8,
            "FpoDividendPool_ReeferTrunkLine_grade_a_bonus_share_Lot072"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_073",
            "mandi_fee_rebate_hyperlocaldarkstore",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "LeafyGreens_FpoDividendPool",
            208,
            4,
            1.15,
            88.3,
            "FpoDividendPool_HyperlocalDarkStore_mandi_fee_rebate_Lot073"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_074",
            "reserve_fund_10pct_horecakitchensupply",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "BasmatiPaddy_FpoDividendPool",
            271,
            5,
            1.3,
            83.8,
            "FpoDividendPool_HorecaKitchenSupply_reserve_fund_10pct_Lot074"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_075",
            "member_statement_mandispotauction",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "ExoticBerries_FpoDividendPool",
            84,
            1,
            1.45,
            95.6,
            "FpoDividendPool_MandiSpotAuction_member_statement_Lot075"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_076",
            "patronage_tonnage_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "TableGrapes_FpoDividendPool",
            45,
            2,
            1.6,
            92.8,
            "FpoDividendPool_PulpProcessingDiv_patronage_tonnage_Lot076"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_077",
            "grade_a_bonus_share_villagecollection",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "HighOilGroundnut_FpoDividendPool",
            73,
            3,
            1.75,
            89.4,
            "FpoDividendPool_VillageCollection_grade_a_bonus_share_Lot077"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_078",
            "mandi_fee_rebate_hydrocoolingbay",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "LeafyGreens_FpoDividendPool",
            116,
            4,
            1.9,
            92.8,
            "FpoDividendPool_HydroCoolingBay_mandi_fee_rebate_Lot078"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_079",
            "reserve_fund_10pct_controlledatmos",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "BasmatiPaddy_FpoDividendPool",
            169,
            5,
            2.05,
            88.3,
            "FpoDividendPool_ControlledAtmos_reserve_fund_10pct_Lot079"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_080",
            "member_statement_citycrossdock",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "ExoticBerries_FpoDividendPool",
            232,
            1,
            1.0,
            83.8,
            "FpoDividendPool_CityCrossDock_member_statement_Lot080"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_081",
            "patronage_tonnage_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "TableGrapes_FpoDividendPool",
            45,
            2,
            1.15,
            95.6,
            "FpoDividendPool_KiranaMorningDrop_patronage_tonnage_Lot081"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_082",
            "grade_a_bonus_share_directharvestbox",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "HighOilGroundnut_FpoDividendPool",
            63,
            3,
            1.3,
            92.8,
            "FpoDividendPool_DirectHarvestBox_grade_a_bonus_share_Lot082"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_083",
            "mandi_fee_rebate_exportphytolane",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "LeafyGreens_FpoDividendPool",
            91,
            4,
            1.45,
            89.4,
            "FpoDividendPool_ExportPhytoLane_mandi_fee_rebate_Lot083"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_084",
            "reserve_fund_10pct_foodbankrecovery",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "BasmatiPaddy_FpoDividendPool",
            134,
            5,
            1.6,
            92.8,
            "FpoDividendPool_FoodBankRecovery_reserve_fund_10pct_Lot084"
        ));
        return rows;
    }

    private static List<FpoDividendPoolControlSpec> loadSettlementStageSpecs() {
        List<FpoDividendPoolControlSpec> rows = new ArrayList<>(22);
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_085",
            "member_statement_directharvestbox",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            247,
            1,
            1.75,
            85.0,
            "FpoDividendPool_DirectHarvestBox_member_statement_Lot085"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_086",
            "patronage_tonnage_exportphytolane",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            60,
            2,
            1.9,
            96.8,
            "FpoDividendPool_ExportPhytoLane_patronage_tonnage_Lot086"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_087",
            "grade_a_bonus_share_foodbankrecovery",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            78,
            3,
            2.05,
            94.0,
            "FpoDividendPool_FoodBankRecovery_grade_a_bonus_share_Lot087"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_088",
            "mandi_fee_rebate_fpoaggregation",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            106,
            4,
            1.0,
            90.6,
            "FpoDividendPool_FpoAggregation_mandi_fee_rebate_Lot088"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_089",
            "reserve_fund_10pct_packhouseline",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            149,
            5,
            1.15,
            86.8,
            "FpoDividendPool_PackhouseLine_reserve_fund_10pct_Lot089"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_090",
            "member_statement_reefertrunkline",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            202,
            1,
            1.3,
            89.5,
            "FpoDividendPool_ReeferTrunkLine_member_statement_Lot090"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_091",
            "patronage_tonnage_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            265,
            2,
            1.45,
            85.0,
            "FpoDividendPool_HyperlocalDarkStore_patronage_tonnage_Lot091"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_092",
            "grade_a_bonus_share_horecakitchensupply",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            78,
            3,
            1.6,
            96.8,
            "FpoDividendPool_HorecaKitchenSupply_grade_a_bonus_share_Lot092"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_093",
            "mandi_fee_rebate_mandispotauction",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            96,
            4,
            1.75,
            94.0,
            "FpoDividendPool_MandiSpotAuction_mandi_fee_rebate_Lot093"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_094",
            "reserve_fund_10pct_pulpprocessingdiv",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            124,
            5,
            1.9,
            90.6,
            "FpoDividendPool_PulpProcessingDiv_reserve_fund_10pct_Lot094"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_095",
            "member_statement_villagecollection",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            110,
            1,
            2.05,
            86.8,
            "FpoDividendPool_VillageCollection_member_statement_Lot095"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_096",
            "patronage_tonnage_hydrocoolingbay",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            163,
            2,
            1.0,
            89.5,
            "FpoDividendPool_HydroCoolingBay_patronage_tonnage_Lot096"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_097",
            "grade_a_bonus_share_controlledatmos",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            226,
            3,
            1.15,
            85.0,
            "FpoDividendPool_ControlledAtmos_grade_a_bonus_share_Lot097"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_098",
            "mandi_fee_rebate_citycrossdock",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            39,
            4,
            1.3,
            96.8,
            "FpoDividendPool_CityCrossDock_mandi_fee_rebate_Lot098"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_099",
            "reserve_fund_10pct_kiranamorningdrop",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            57,
            5,
            1.45,
            94.0,
            "FpoDividendPool_KiranaMorningDrop_reserve_fund_10pct_Lot099"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_100",
            "member_statement_directharvestbox",
            "UPI_T1_SETTLE_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            85,
            1,
            1.6,
            90.6,
            "FpoDividendPool_DirectHarvestBox_member_statement_Lot100"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_patronage_tonnage_101",
            "patronage_tonnage_exportphytolane",
            "IOT_LORA_POLL_FPODIVIDENDPOOL",
            "SpiceCardamom_FpoDividendPool",
            128,
            2,
            1.75,
            86.8,
            "FpoDividendPool_ExportPhytoLane_patronage_tonnage_Lot101"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_grade_a_bonus_share_102",
            "grade_a_bonus_share_foodbankrecovery",
            "VRP_MILK_RUN_FPODIVIDENDPOOL",
            "CitrusOrchards_FpoDividendPool",
            181,
            3,
            1.9,
            89.5,
            "FpoDividendPool_FoodBankRecovery_grade_a_bonus_share_Lot102"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_mandi_fee_rebate_103",
            "mandi_fee_rebate_fpoaggregation",
            "COA_MRL_ASSAY_FPODIVIDENDPOOL",
            "A2DairyColdChain_FpoDividendPool",
            244,
            4,
            2.05,
            85.0,
            "FpoDividendPool_FpoAggregation_mandi_fee_rebate_Lot103"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_reserve_fund_10pct_104",
            "reserve_fund_10pct_packhouseline",
            "COLD_CHAIN_2_4C_FPODIVIDENDPOOL",
            "SolanaceousVeg_FpoDividendPool",
            57,
            5,
            1.0,
            96.8,
            "FpoDividendPool_PackhouseLine_reserve_fund_10pct_Lot104"
        ));
        rows.add(new FpoDividendPoolControlSpec(
            "ac_fpo_dividend_pool_member_statement_105",
            "member_statement_reefertrunkline",
            "FEFO_LOT_LOCK_FPODIVIDENDPOOL",
            "DurumWheat_FpoDividendPool",
            75,
            1,
            1.15,
            94.0,
            "FpoDividendPool_ReeferTrunkLine_member_statement_Lot105"
        ));
        return rows;
    }

    public double computeFpoDividendPoolPatronageTonnageYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FpoDividendPool.patronage_tonnage");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFpoDividendPoolGradeABonusShareYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FpoDividendPool.grade_a_bonus_share");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFpoDividendPoolMandiFeeRebateYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FpoDividendPool.mandi_fee_rebate");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFpoDividendPoolReserveFund10pctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FpoDividendPool.reserve_fund_10pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFpoDividendPoolMemberStatementYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FpoDividendPool.member_statement");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
