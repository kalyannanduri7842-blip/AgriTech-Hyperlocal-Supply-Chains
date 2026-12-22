package com.agriconnect.supplychain.producerregistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FpoGovernanceScoreChainEngine {

    public record FpoGovernanceScoreControlSpec(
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

    public record FpoGovernanceScoreComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<FpoGovernanceScoreControlSpec> exceptionsFound
    ) {}

    private final Map<String, FpoGovernanceScoreControlSpec> specLedger = new LinkedHashMap<>();

    public FpoGovernanceScoreChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<FpoGovernanceScoreControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public FpoGovernanceScoreComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<FpoGovernanceScoreControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new FpoGovernanceScoreComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<FpoGovernanceScoreControlSpec> loadHarvestStageSpecs() {
        List<FpoGovernanceScoreControlSpec> rows = new ArrayList<>(22);
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_001",
            "active_member_ratio_fpoaggregation",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            48,
            2,
            1.15,
            96.4,
            "FpoGovernanceScore_FpoAggregation_active_member_ratio_Lot001"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_002",
            "director_rotation_packhouseline",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            76,
            3,
            1.3,
            93.0,
            "FpoGovernanceScore_PackhouseLine_director_rotation_Lot002"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_003",
            "audit_balance_sheet_reefertrunkline",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            119,
            4,
            1.45,
            89.2,
            "FpoGovernanceScore_ReeferTrunkLine_audit_balance_sheet_Lot003"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_004",
            "working_capital_hyperlocaldarkstore",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            172,
            5,
            1.6,
            84.7,
            "FpoGovernanceScore_HyperlocalDarkStore_working_capital_Lot004"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_005",
            "credit_tier_horecakitchensupply",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            235,
            1,
            1.75,
            80.2,
            "FpoGovernanceScore_HorecaKitchenSupply_credit_tier_Lot005"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_006",
            "active_member_ratio_mandispotauction",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            48,
            2,
            1.9,
            97.0,
            "FpoGovernanceScore_MandiSpotAuction_active_member_ratio_Lot006"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_007",
            "director_rotation_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            66,
            3,
            2.05,
            96.4,
            "FpoGovernanceScore_PulpProcessingDiv_director_rotation_Lot007"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_008",
            "audit_balance_sheet_villagecollection",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            94,
            4,
            1.0,
            93.0,
            "FpoGovernanceScore_VillageCollection_audit_balance_sheet_Lot008"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_009",
            "working_capital_hydrocoolingbay",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            137,
            5,
            1.15,
            89.2,
            "FpoGovernanceScore_HydroCoolingBay_working_capital_Lot009"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_010",
            "credit_tier_controlledatmos",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            190,
            1,
            1.3,
            84.7,
            "FpoGovernanceScore_ControlledAtmos_credit_tier_Lot010"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_011",
            "active_member_ratio_citycrossdock",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            253,
            2,
            1.45,
            80.2,
            "FpoGovernanceScore_CityCrossDock_active_member_ratio_Lot011"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_012",
            "director_rotation_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            66,
            3,
            1.6,
            97.0,
            "FpoGovernanceScore_KiranaMorningDrop_director_rotation_Lot012"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_013",
            "audit_balance_sheet_directharvestbox",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            84,
            4,
            1.75,
            96.4,
            "FpoGovernanceScore_DirectHarvestBox_audit_balance_sheet_Lot013"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_014",
            "working_capital_exportphytolane",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            112,
            5,
            1.9,
            93.0,
            "FpoGovernanceScore_ExportPhytoLane_working_capital_Lot014"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_015",
            "credit_tier_foodbankrecovery",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            155,
            1,
            2.05,
            89.2,
            "FpoGovernanceScore_FoodBankRecovery_credit_tier_Lot015"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_016",
            "active_member_ratio_fpoaggregation",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            208,
            2,
            1.0,
            84.7,
            "FpoGovernanceScore_FpoAggregation_active_member_ratio_Lot016"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_017",
            "director_rotation_packhouseline",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            271,
            3,
            1.15,
            80.2,
            "FpoGovernanceScore_PackhouseLine_director_rotation_Lot017"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_018",
            "audit_balance_sheet_reefertrunkline",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            84,
            4,
            1.3,
            97.0,
            "FpoGovernanceScore_ReeferTrunkLine_audit_balance_sheet_Lot018"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_019",
            "working_capital_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            45,
            5,
            1.45,
            96.4,
            "FpoGovernanceScore_HyperlocalDarkStore_working_capital_Lot019"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_020",
            "credit_tier_horecakitchensupply",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            73,
            1,
            1.6,
            93.0,
            "FpoGovernanceScore_HorecaKitchenSupply_credit_tier_Lot020"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_021",
            "active_member_ratio_mandispotauction",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            116,
            2,
            1.75,
            89.2,
            "FpoGovernanceScore_MandiSpotAuction_active_member_ratio_Lot021"
        ));
        return rows;
    }

    private static List<FpoGovernanceScoreControlSpec> loadSortingStageSpecs() {
        List<FpoGovernanceScoreControlSpec> rows = new ArrayList<>(22);
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_022",
            "director_rotation_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "TableGrapes_FpoGovernanceScore",
            229,
            3,
            1.9,
            81.4,
            "FpoGovernanceScore_HyperlocalDarkStore_director_rotation_Lot022"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_023",
            "audit_balance_sheet_horecakitchensupply",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "HighOilGroundnut_FpoGovernanceScore",
            42,
            4,
            2.05,
            93.2,
            "FpoGovernanceScore_HorecaKitchenSupply_audit_balance_sheet_Lot023"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_024",
            "working_capital_mandispotauction",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "LeafyGreens_FpoGovernanceScore",
            60,
            5,
            1.0,
            97.0,
            "FpoGovernanceScore_MandiSpotAuction_working_capital_Lot024"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_025",
            "credit_tier_pulpprocessingdiv",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "BasmatiPaddy_FpoGovernanceScore",
            88,
            1,
            1.15,
            94.2,
            "FpoGovernanceScore_PulpProcessingDiv_credit_tier_Lot025"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_026",
            "active_member_ratio_villagecollection",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "ExoticBerries_FpoGovernanceScore",
            131,
            2,
            1.3,
            90.4,
            "FpoGovernanceScore_VillageCollection_active_member_ratio_Lot026"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_027",
            "director_rotation_hydrocoolingbay",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "TableGrapes_FpoGovernanceScore",
            184,
            3,
            1.45,
            85.9,
            "FpoGovernanceScore_HydroCoolingBay_director_rotation_Lot027"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_028",
            "audit_balance_sheet_controlledatmos",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "HighOilGroundnut_FpoGovernanceScore",
            247,
            4,
            1.6,
            81.4,
            "FpoGovernanceScore_ControlledAtmos_audit_balance_sheet_Lot028"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_029",
            "working_capital_citycrossdock",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "LeafyGreens_FpoGovernanceScore",
            60,
            5,
            1.75,
            93.2,
            "FpoGovernanceScore_CityCrossDock_working_capital_Lot029"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_030",
            "credit_tier_kiranamorningdrop",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "BasmatiPaddy_FpoGovernanceScore",
            78,
            1,
            1.9,
            97.0,
            "FpoGovernanceScore_KiranaMorningDrop_credit_tier_Lot030"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_031",
            "active_member_ratio_directharvestbox",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "ExoticBerries_FpoGovernanceScore",
            106,
            2,
            2.05,
            94.2,
            "FpoGovernanceScore_DirectHarvestBox_active_member_ratio_Lot031"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_032",
            "director_rotation_exportphytolane",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "TableGrapes_FpoGovernanceScore",
            149,
            3,
            1.0,
            90.4,
            "FpoGovernanceScore_ExportPhytoLane_director_rotation_Lot032"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_033",
            "audit_balance_sheet_foodbankrecovery",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "HighOilGroundnut_FpoGovernanceScore",
            202,
            4,
            1.15,
            85.9,
            "FpoGovernanceScore_FoodBankRecovery_audit_balance_sheet_Lot033"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_034",
            "working_capital_fpoaggregation",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "LeafyGreens_FpoGovernanceScore",
            265,
            5,
            1.3,
            81.4,
            "FpoGovernanceScore_FpoAggregation_working_capital_Lot034"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_035",
            "credit_tier_packhouseline",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "BasmatiPaddy_FpoGovernanceScore",
            78,
            1,
            1.45,
            93.2,
            "FpoGovernanceScore_PackhouseLine_credit_tier_Lot035"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_036",
            "active_member_ratio_reefertrunkline",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "ExoticBerries_FpoGovernanceScore",
            96,
            2,
            1.6,
            97.0,
            "FpoGovernanceScore_ReeferTrunkLine_active_member_ratio_Lot036"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_037",
            "director_rotation_hyperlocaldarkstore",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "TableGrapes_FpoGovernanceScore",
            124,
            3,
            1.75,
            94.2,
            "FpoGovernanceScore_HyperlocalDarkStore_director_rotation_Lot037"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_038",
            "audit_balance_sheet_horecakitchensupply",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "HighOilGroundnut_FpoGovernanceScore",
            110,
            4,
            1.9,
            90.4,
            "FpoGovernanceScore_HorecaKitchenSupply_audit_balance_sheet_Lot038"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_039",
            "working_capital_mandispotauction",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "LeafyGreens_FpoGovernanceScore",
            163,
            5,
            2.05,
            85.9,
            "FpoGovernanceScore_MandiSpotAuction_working_capital_Lot039"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_040",
            "credit_tier_pulpprocessingdiv",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "BasmatiPaddy_FpoGovernanceScore",
            226,
            1,
            1.0,
            81.4,
            "FpoGovernanceScore_PulpProcessingDiv_credit_tier_Lot040"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_041",
            "active_member_ratio_villagecollection",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "ExoticBerries_FpoGovernanceScore",
            39,
            2,
            1.15,
            93.2,
            "FpoGovernanceScore_VillageCollection_active_member_ratio_Lot041"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_042",
            "director_rotation_hydrocoolingbay",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "TableGrapes_FpoGovernanceScore",
            57,
            3,
            1.3,
            97.0,
            "FpoGovernanceScore_HydroCoolingBay_director_rotation_Lot042"
        ));
        return rows;
    }

    private static List<FpoGovernanceScoreControlSpec> loadColdTransitStageSpecs() {
        List<FpoGovernanceScoreControlSpec> rows = new ArrayList<>(22);
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_043",
            "audit_balance_sheet_pulpprocessingdiv",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            125,
            4,
            1.45,
            91.6,
            "FpoGovernanceScore_PulpProcessingDiv_audit_balance_sheet_Lot043"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_044",
            "working_capital_villagecollection",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            178,
            5,
            1.6,
            87.1,
            "FpoGovernanceScore_VillageCollection_working_capital_Lot044"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_045",
            "credit_tier_hydrocoolingbay",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            241,
            1,
            1.75,
            82.6,
            "FpoGovernanceScore_HydroCoolingBay_credit_tier_Lot045"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_046",
            "active_member_ratio_controlledatmos",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            54,
            2,
            1.9,
            94.4,
            "FpoGovernanceScore_ControlledAtmos_active_member_ratio_Lot046"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_047",
            "director_rotation_citycrossdock",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            72,
            3,
            2.05,
            91.6,
            "FpoGovernanceScore_CityCrossDock_director_rotation_Lot047"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_048",
            "audit_balance_sheet_kiranamorningdrop",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            100,
            4,
            1.0,
            95.4,
            "FpoGovernanceScore_KiranaMorningDrop_audit_balance_sheet_Lot048"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_049",
            "working_capital_directharvestbox",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            143,
            5,
            1.15,
            91.6,
            "FpoGovernanceScore_DirectHarvestBox_working_capital_Lot049"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_050",
            "credit_tier_exportphytolane",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            196,
            1,
            1.3,
            87.1,
            "FpoGovernanceScore_ExportPhytoLane_credit_tier_Lot050"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_051",
            "active_member_ratio_foodbankrecovery",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            259,
            2,
            1.45,
            82.6,
            "FpoGovernanceScore_FoodBankRecovery_active_member_ratio_Lot051"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_052",
            "director_rotation_fpoaggregation",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            72,
            3,
            1.6,
            94.4,
            "FpoGovernanceScore_FpoAggregation_director_rotation_Lot052"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_053",
            "audit_balance_sheet_packhouseline",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            90,
            4,
            1.75,
            91.6,
            "FpoGovernanceScore_PackhouseLine_audit_balance_sheet_Lot053"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_054",
            "working_capital_reefertrunkline",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            118,
            5,
            1.9,
            95.4,
            "FpoGovernanceScore_ReeferTrunkLine_working_capital_Lot054"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_055",
            "credit_tier_hyperlocaldarkstore",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            161,
            1,
            2.05,
            91.6,
            "FpoGovernanceScore_HyperlocalDarkStore_credit_tier_Lot055"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_056",
            "active_member_ratio_horecakitchensupply",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            214,
            2,
            1.0,
            87.1,
            "FpoGovernanceScore_HorecaKitchenSupply_active_member_ratio_Lot056"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_057",
            "director_rotation_mandispotauction",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            220,
            3,
            1.15,
            82.6,
            "FpoGovernanceScore_MandiSpotAuction_director_rotation_Lot057"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_058",
            "audit_balance_sheet_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            33,
            4,
            1.3,
            94.4,
            "FpoGovernanceScore_PulpProcessingDiv_audit_balance_sheet_Lot058"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_059",
            "working_capital_villagecollection",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            51,
            5,
            1.45,
            91.6,
            "FpoGovernanceScore_VillageCollection_working_capital_Lot059"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_060",
            "credit_tier_hydrocoolingbay",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            79,
            1,
            1.6,
            95.4,
            "FpoGovernanceScore_HydroCoolingBay_credit_tier_Lot060"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_061",
            "active_member_ratio_controlledatmos",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            122,
            2,
            1.75,
            91.6,
            "FpoGovernanceScore_ControlledAtmos_active_member_ratio_Lot061"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_062",
            "director_rotation_citycrossdock",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            175,
            3,
            1.9,
            87.1,
            "FpoGovernanceScore_CityCrossDock_director_rotation_Lot062"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_063",
            "audit_balance_sheet_kiranamorningdrop",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            238,
            4,
            2.05,
            82.6,
            "FpoGovernanceScore_KiranaMorningDrop_audit_balance_sheet_Lot063"
        ));
        return rows;
    }

    private static List<FpoGovernanceScoreControlSpec> loadDarkStoreStageSpecs() {
        List<FpoGovernanceScoreControlSpec> rows = new ArrayList<>(22);
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_064",
            "working_capital_controlledatmos",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "BasmatiPaddy_FpoGovernanceScore",
            66,
            5,
            1.0,
            92.8,
            "FpoGovernanceScore_ControlledAtmos_working_capital_Lot064"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_065",
            "credit_tier_citycrossdock",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "ExoticBerries_FpoGovernanceScore",
            94,
            1,
            1.15,
            89.4,
            "FpoGovernanceScore_CityCrossDock_credit_tier_Lot065"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_066",
            "active_member_ratio_kiranamorningdrop",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "TableGrapes_FpoGovernanceScore",
            137,
            2,
            1.3,
            92.8,
            "FpoGovernanceScore_KiranaMorningDrop_active_member_ratio_Lot066"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_067",
            "director_rotation_directharvestbox",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "HighOilGroundnut_FpoGovernanceScore",
            190,
            3,
            1.45,
            88.3,
            "FpoGovernanceScore_DirectHarvestBox_director_rotation_Lot067"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_068",
            "audit_balance_sheet_exportphytolane",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "LeafyGreens_FpoGovernanceScore",
            253,
            4,
            1.6,
            83.8,
            "FpoGovernanceScore_ExportPhytoLane_audit_balance_sheet_Lot068"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_069",
            "working_capital_foodbankrecovery",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "BasmatiPaddy_FpoGovernanceScore",
            66,
            5,
            1.75,
            95.6,
            "FpoGovernanceScore_FoodBankRecovery_working_capital_Lot069"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_070",
            "credit_tier_fpoaggregation",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "ExoticBerries_FpoGovernanceScore",
            84,
            1,
            1.9,
            92.8,
            "FpoGovernanceScore_FpoAggregation_credit_tier_Lot070"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_071",
            "active_member_ratio_packhouseline",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "TableGrapes_FpoGovernanceScore",
            112,
            2,
            2.05,
            89.4,
            "FpoGovernanceScore_PackhouseLine_active_member_ratio_Lot071"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_072",
            "director_rotation_reefertrunkline",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "HighOilGroundnut_FpoGovernanceScore",
            155,
            3,
            1.0,
            92.8,
            "FpoGovernanceScore_ReeferTrunkLine_director_rotation_Lot072"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_073",
            "audit_balance_sheet_hyperlocaldarkstore",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "LeafyGreens_FpoGovernanceScore",
            208,
            4,
            1.15,
            88.3,
            "FpoGovernanceScore_HyperlocalDarkStore_audit_balance_sheet_Lot073"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_074",
            "working_capital_horecakitchensupply",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "BasmatiPaddy_FpoGovernanceScore",
            271,
            5,
            1.3,
            83.8,
            "FpoGovernanceScore_HorecaKitchenSupply_working_capital_Lot074"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_075",
            "credit_tier_mandispotauction",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "ExoticBerries_FpoGovernanceScore",
            84,
            1,
            1.45,
            95.6,
            "FpoGovernanceScore_MandiSpotAuction_credit_tier_Lot075"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_076",
            "active_member_ratio_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "TableGrapes_FpoGovernanceScore",
            45,
            2,
            1.6,
            92.8,
            "FpoGovernanceScore_PulpProcessingDiv_active_member_ratio_Lot076"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_077",
            "director_rotation_villagecollection",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "HighOilGroundnut_FpoGovernanceScore",
            73,
            3,
            1.75,
            89.4,
            "FpoGovernanceScore_VillageCollection_director_rotation_Lot077"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_078",
            "audit_balance_sheet_hydrocoolingbay",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "LeafyGreens_FpoGovernanceScore",
            116,
            4,
            1.9,
            92.8,
            "FpoGovernanceScore_HydroCoolingBay_audit_balance_sheet_Lot078"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_079",
            "working_capital_controlledatmos",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "BasmatiPaddy_FpoGovernanceScore",
            169,
            5,
            2.05,
            88.3,
            "FpoGovernanceScore_ControlledAtmos_working_capital_Lot079"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_080",
            "credit_tier_citycrossdock",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "ExoticBerries_FpoGovernanceScore",
            232,
            1,
            1.0,
            83.8,
            "FpoGovernanceScore_CityCrossDock_credit_tier_Lot080"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_081",
            "active_member_ratio_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "TableGrapes_FpoGovernanceScore",
            45,
            2,
            1.15,
            95.6,
            "FpoGovernanceScore_KiranaMorningDrop_active_member_ratio_Lot081"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_082",
            "director_rotation_directharvestbox",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "HighOilGroundnut_FpoGovernanceScore",
            63,
            3,
            1.3,
            92.8,
            "FpoGovernanceScore_DirectHarvestBox_director_rotation_Lot082"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_083",
            "audit_balance_sheet_exportphytolane",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "LeafyGreens_FpoGovernanceScore",
            91,
            4,
            1.45,
            89.4,
            "FpoGovernanceScore_ExportPhytoLane_audit_balance_sheet_Lot083"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_084",
            "working_capital_foodbankrecovery",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "BasmatiPaddy_FpoGovernanceScore",
            134,
            5,
            1.6,
            92.8,
            "FpoGovernanceScore_FoodBankRecovery_working_capital_Lot084"
        ));
        return rows;
    }

    private static List<FpoGovernanceScoreControlSpec> loadSettlementStageSpecs() {
        List<FpoGovernanceScoreControlSpec> rows = new ArrayList<>(22);
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_085",
            "credit_tier_directharvestbox",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            247,
            1,
            1.75,
            85.0,
            "FpoGovernanceScore_DirectHarvestBox_credit_tier_Lot085"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_086",
            "active_member_ratio_exportphytolane",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            60,
            2,
            1.9,
            96.8,
            "FpoGovernanceScore_ExportPhytoLane_active_member_ratio_Lot086"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_087",
            "director_rotation_foodbankrecovery",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            78,
            3,
            2.05,
            94.0,
            "FpoGovernanceScore_FoodBankRecovery_director_rotation_Lot087"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_088",
            "audit_balance_sheet_fpoaggregation",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            106,
            4,
            1.0,
            90.6,
            "FpoGovernanceScore_FpoAggregation_audit_balance_sheet_Lot088"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_089",
            "working_capital_packhouseline",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            149,
            5,
            1.15,
            86.8,
            "FpoGovernanceScore_PackhouseLine_working_capital_Lot089"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_090",
            "credit_tier_reefertrunkline",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            202,
            1,
            1.3,
            89.5,
            "FpoGovernanceScore_ReeferTrunkLine_credit_tier_Lot090"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_091",
            "active_member_ratio_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            265,
            2,
            1.45,
            85.0,
            "FpoGovernanceScore_HyperlocalDarkStore_active_member_ratio_Lot091"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_092",
            "director_rotation_horecakitchensupply",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            78,
            3,
            1.6,
            96.8,
            "FpoGovernanceScore_HorecaKitchenSupply_director_rotation_Lot092"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_093",
            "audit_balance_sheet_mandispotauction",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            96,
            4,
            1.75,
            94.0,
            "FpoGovernanceScore_MandiSpotAuction_audit_balance_sheet_Lot093"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_094",
            "working_capital_pulpprocessingdiv",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            124,
            5,
            1.9,
            90.6,
            "FpoGovernanceScore_PulpProcessingDiv_working_capital_Lot094"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_095",
            "credit_tier_villagecollection",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            110,
            1,
            2.05,
            86.8,
            "FpoGovernanceScore_VillageCollection_credit_tier_Lot095"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_096",
            "active_member_ratio_hydrocoolingbay",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            163,
            2,
            1.0,
            89.5,
            "FpoGovernanceScore_HydroCoolingBay_active_member_ratio_Lot096"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_097",
            "director_rotation_controlledatmos",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            226,
            3,
            1.15,
            85.0,
            "FpoGovernanceScore_ControlledAtmos_director_rotation_Lot097"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_098",
            "audit_balance_sheet_citycrossdock",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            39,
            4,
            1.3,
            96.8,
            "FpoGovernanceScore_CityCrossDock_audit_balance_sheet_Lot098"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_099",
            "working_capital_kiranamorningdrop",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            57,
            5,
            1.45,
            94.0,
            "FpoGovernanceScore_KiranaMorningDrop_working_capital_Lot099"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_100",
            "credit_tier_directharvestbox",
            "UPI_T1_SETTLE_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            85,
            1,
            1.6,
            90.6,
            "FpoGovernanceScore_DirectHarvestBox_credit_tier_Lot100"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_active_member_ratio_101",
            "active_member_ratio_exportphytolane",
            "IOT_LORA_POLL_FPOGOVERNANCESCORE",
            "SpiceCardamom_FpoGovernanceScore",
            128,
            2,
            1.75,
            86.8,
            "FpoGovernanceScore_ExportPhytoLane_active_member_ratio_Lot101"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_director_rotation_102",
            "director_rotation_foodbankrecovery",
            "VRP_MILK_RUN_FPOGOVERNANCESCORE",
            "CitrusOrchards_FpoGovernanceScore",
            181,
            3,
            1.9,
            89.5,
            "FpoGovernanceScore_FoodBankRecovery_director_rotation_Lot102"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_audit_balance_sheet_103",
            "audit_balance_sheet_fpoaggregation",
            "COA_MRL_ASSAY_FPOGOVERNANCESCORE",
            "A2DairyColdChain_FpoGovernanceScore",
            244,
            4,
            2.05,
            85.0,
            "FpoGovernanceScore_FpoAggregation_audit_balance_sheet_Lot103"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_working_capital_104",
            "working_capital_packhouseline",
            "COLD_CHAIN_2_4C_FPOGOVERNANCESCORE",
            "SolanaceousVeg_FpoGovernanceScore",
            57,
            5,
            1.0,
            96.8,
            "FpoGovernanceScore_PackhouseLine_working_capital_Lot104"
        ));
        rows.add(new FpoGovernanceScoreControlSpec(
            "ac_fpo_governance_score_credit_tier_105",
            "credit_tier_reefertrunkline",
            "FEFO_LOT_LOCK_FPOGOVERNANCESCORE",
            "DurumWheat_FpoGovernanceScore",
            75,
            1,
            1.15,
            94.0,
            "FpoGovernanceScore_ReeferTrunkLine_credit_tier_Lot105"
        ));
        return rows;
    }

    public double computeFpoGovernanceScoreActiveMemberRatioYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FpoGovernanceScore.active_member_ratio");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFpoGovernanceScoreDirectorRotationYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FpoGovernanceScore.director_rotation");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFpoGovernanceScoreAuditBalanceSheetYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FpoGovernanceScore.audit_balance_sheet");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFpoGovernanceScoreWorkingCapitalYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FpoGovernanceScore.working_capital");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFpoGovernanceScoreCreditTierYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FpoGovernanceScore.credit_tier");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
