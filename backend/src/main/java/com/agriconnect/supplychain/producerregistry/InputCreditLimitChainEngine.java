package com.agriconnect.supplychain.producerregistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InputCreditLimitChainEngine {

    public record InputCreditLimitControlSpec(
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

    public record InputCreditLimitComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<InputCreditLimitControlSpec> exceptionsFound
    ) {}

    private final Map<String, InputCreditLimitControlSpec> specLedger = new LinkedHashMap<>();

    public InputCreditLimitChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<InputCreditLimitControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public InputCreditLimitComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<InputCreditLimitControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new InputCreditLimitComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<InputCreditLimitControlSpec> loadHarvestStageSpecs() {
        List<InputCreditLimitControlSpec> rows = new ArrayList<>(22);
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_001",
            "crop_cycle_limit_fpoaggregation",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            48,
            2,
            1.15,
            96.4,
            "InputCreditLimit_FpoAggregation_crop_cycle_limit_Lot001"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_002",
            "repayment_history_packhouseline",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            76,
            3,
            1.3,
            93.0,
            "InputCreditLimit_PackhouseLine_repayment_history_Lot002"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_003",
            "input_subsidy_cap_reefertrunkline",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            119,
            4,
            1.45,
            89.2,
            "InputCreditLimit_ReeferTrunkLine_input_subsidy_cap_Lot003"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_004",
            "urea_quota_link_hyperlocaldarkstore",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            172,
            5,
            1.6,
            84.7,
            "InputCreditLimit_HyperlocalDarkStore_urea_quota_link_Lot004"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_005",
            "default_lockout_horecakitchensupply",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            235,
            1,
            1.75,
            80.2,
            "InputCreditLimit_HorecaKitchenSupply_default_lockout_Lot005"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_006",
            "crop_cycle_limit_mandispotauction",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            48,
            2,
            1.9,
            97.0,
            "InputCreditLimit_MandiSpotAuction_crop_cycle_limit_Lot006"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_007",
            "repayment_history_pulpprocessingdiv",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            66,
            3,
            2.05,
            96.4,
            "InputCreditLimit_PulpProcessingDiv_repayment_history_Lot007"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_008",
            "input_subsidy_cap_villagecollection",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            94,
            4,
            1.0,
            93.0,
            "InputCreditLimit_VillageCollection_input_subsidy_cap_Lot008"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_009",
            "urea_quota_link_hydrocoolingbay",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            137,
            5,
            1.15,
            89.2,
            "InputCreditLimit_HydroCoolingBay_urea_quota_link_Lot009"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_010",
            "default_lockout_controlledatmos",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            190,
            1,
            1.3,
            84.7,
            "InputCreditLimit_ControlledAtmos_default_lockout_Lot010"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_011",
            "crop_cycle_limit_citycrossdock",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            253,
            2,
            1.45,
            80.2,
            "InputCreditLimit_CityCrossDock_crop_cycle_limit_Lot011"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_012",
            "repayment_history_kiranamorningdrop",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            66,
            3,
            1.6,
            97.0,
            "InputCreditLimit_KiranaMorningDrop_repayment_history_Lot012"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_013",
            "input_subsidy_cap_directharvestbox",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            84,
            4,
            1.75,
            96.4,
            "InputCreditLimit_DirectHarvestBox_input_subsidy_cap_Lot013"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_014",
            "urea_quota_link_exportphytolane",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            112,
            5,
            1.9,
            93.0,
            "InputCreditLimit_ExportPhytoLane_urea_quota_link_Lot014"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_015",
            "default_lockout_foodbankrecovery",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            155,
            1,
            2.05,
            89.2,
            "InputCreditLimit_FoodBankRecovery_default_lockout_Lot015"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_016",
            "crop_cycle_limit_fpoaggregation",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            208,
            2,
            1.0,
            84.7,
            "InputCreditLimit_FpoAggregation_crop_cycle_limit_Lot016"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_017",
            "repayment_history_packhouseline",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            271,
            3,
            1.15,
            80.2,
            "InputCreditLimit_PackhouseLine_repayment_history_Lot017"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_018",
            "input_subsidy_cap_reefertrunkline",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            84,
            4,
            1.3,
            97.0,
            "InputCreditLimit_ReeferTrunkLine_input_subsidy_cap_Lot018"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_019",
            "urea_quota_link_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            45,
            5,
            1.45,
            96.4,
            "InputCreditLimit_HyperlocalDarkStore_urea_quota_link_Lot019"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_020",
            "default_lockout_horecakitchensupply",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            73,
            1,
            1.6,
            93.0,
            "InputCreditLimit_HorecaKitchenSupply_default_lockout_Lot020"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_021",
            "crop_cycle_limit_mandispotauction",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            116,
            2,
            1.75,
            89.2,
            "InputCreditLimit_MandiSpotAuction_crop_cycle_limit_Lot021"
        ));
        return rows;
    }

    private static List<InputCreditLimitControlSpec> loadSortingStageSpecs() {
        List<InputCreditLimitControlSpec> rows = new ArrayList<>(22);
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_022",
            "repayment_history_hyperlocaldarkstore",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "TableGrapes_InputCreditLimit",
            229,
            3,
            1.9,
            81.4,
            "InputCreditLimit_HyperlocalDarkStore_repayment_history_Lot022"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_023",
            "input_subsidy_cap_horecakitchensupply",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "HighOilGroundnut_InputCreditLimit",
            42,
            4,
            2.05,
            93.2,
            "InputCreditLimit_HorecaKitchenSupply_input_subsidy_cap_Lot023"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_024",
            "urea_quota_link_mandispotauction",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "LeafyGreens_InputCreditLimit",
            60,
            5,
            1.0,
            97.0,
            "InputCreditLimit_MandiSpotAuction_urea_quota_link_Lot024"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_025",
            "default_lockout_pulpprocessingdiv",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "BasmatiPaddy_InputCreditLimit",
            88,
            1,
            1.15,
            94.2,
            "InputCreditLimit_PulpProcessingDiv_default_lockout_Lot025"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_026",
            "crop_cycle_limit_villagecollection",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "ExoticBerries_InputCreditLimit",
            131,
            2,
            1.3,
            90.4,
            "InputCreditLimit_VillageCollection_crop_cycle_limit_Lot026"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_027",
            "repayment_history_hydrocoolingbay",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "TableGrapes_InputCreditLimit",
            184,
            3,
            1.45,
            85.9,
            "InputCreditLimit_HydroCoolingBay_repayment_history_Lot027"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_028",
            "input_subsidy_cap_controlledatmos",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "HighOilGroundnut_InputCreditLimit",
            247,
            4,
            1.6,
            81.4,
            "InputCreditLimit_ControlledAtmos_input_subsidy_cap_Lot028"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_029",
            "urea_quota_link_citycrossdock",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "LeafyGreens_InputCreditLimit",
            60,
            5,
            1.75,
            93.2,
            "InputCreditLimit_CityCrossDock_urea_quota_link_Lot029"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_030",
            "default_lockout_kiranamorningdrop",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "BasmatiPaddy_InputCreditLimit",
            78,
            1,
            1.9,
            97.0,
            "InputCreditLimit_KiranaMorningDrop_default_lockout_Lot030"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_031",
            "crop_cycle_limit_directharvestbox",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "ExoticBerries_InputCreditLimit",
            106,
            2,
            2.05,
            94.2,
            "InputCreditLimit_DirectHarvestBox_crop_cycle_limit_Lot031"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_032",
            "repayment_history_exportphytolane",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "TableGrapes_InputCreditLimit",
            149,
            3,
            1.0,
            90.4,
            "InputCreditLimit_ExportPhytoLane_repayment_history_Lot032"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_033",
            "input_subsidy_cap_foodbankrecovery",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "HighOilGroundnut_InputCreditLimit",
            202,
            4,
            1.15,
            85.9,
            "InputCreditLimit_FoodBankRecovery_input_subsidy_cap_Lot033"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_034",
            "urea_quota_link_fpoaggregation",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "LeafyGreens_InputCreditLimit",
            265,
            5,
            1.3,
            81.4,
            "InputCreditLimit_FpoAggregation_urea_quota_link_Lot034"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_035",
            "default_lockout_packhouseline",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "BasmatiPaddy_InputCreditLimit",
            78,
            1,
            1.45,
            93.2,
            "InputCreditLimit_PackhouseLine_default_lockout_Lot035"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_036",
            "crop_cycle_limit_reefertrunkline",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "ExoticBerries_InputCreditLimit",
            96,
            2,
            1.6,
            97.0,
            "InputCreditLimit_ReeferTrunkLine_crop_cycle_limit_Lot036"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_037",
            "repayment_history_hyperlocaldarkstore",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "TableGrapes_InputCreditLimit",
            124,
            3,
            1.75,
            94.2,
            "InputCreditLimit_HyperlocalDarkStore_repayment_history_Lot037"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_038",
            "input_subsidy_cap_horecakitchensupply",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "HighOilGroundnut_InputCreditLimit",
            110,
            4,
            1.9,
            90.4,
            "InputCreditLimit_HorecaKitchenSupply_input_subsidy_cap_Lot038"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_039",
            "urea_quota_link_mandispotauction",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "LeafyGreens_InputCreditLimit",
            163,
            5,
            2.05,
            85.9,
            "InputCreditLimit_MandiSpotAuction_urea_quota_link_Lot039"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_040",
            "default_lockout_pulpprocessingdiv",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "BasmatiPaddy_InputCreditLimit",
            226,
            1,
            1.0,
            81.4,
            "InputCreditLimit_PulpProcessingDiv_default_lockout_Lot040"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_041",
            "crop_cycle_limit_villagecollection",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "ExoticBerries_InputCreditLimit",
            39,
            2,
            1.15,
            93.2,
            "InputCreditLimit_VillageCollection_crop_cycle_limit_Lot041"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_042",
            "repayment_history_hydrocoolingbay",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "TableGrapes_InputCreditLimit",
            57,
            3,
            1.3,
            97.0,
            "InputCreditLimit_HydroCoolingBay_repayment_history_Lot042"
        ));
        return rows;
    }

    private static List<InputCreditLimitControlSpec> loadColdTransitStageSpecs() {
        List<InputCreditLimitControlSpec> rows = new ArrayList<>(22);
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_043",
            "input_subsidy_cap_pulpprocessingdiv",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            125,
            4,
            1.45,
            91.6,
            "InputCreditLimit_PulpProcessingDiv_input_subsidy_cap_Lot043"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_044",
            "urea_quota_link_villagecollection",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            178,
            5,
            1.6,
            87.1,
            "InputCreditLimit_VillageCollection_urea_quota_link_Lot044"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_045",
            "default_lockout_hydrocoolingbay",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            241,
            1,
            1.75,
            82.6,
            "InputCreditLimit_HydroCoolingBay_default_lockout_Lot045"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_046",
            "crop_cycle_limit_controlledatmos",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            54,
            2,
            1.9,
            94.4,
            "InputCreditLimit_ControlledAtmos_crop_cycle_limit_Lot046"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_047",
            "repayment_history_citycrossdock",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            72,
            3,
            2.05,
            91.6,
            "InputCreditLimit_CityCrossDock_repayment_history_Lot047"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_048",
            "input_subsidy_cap_kiranamorningdrop",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            100,
            4,
            1.0,
            95.4,
            "InputCreditLimit_KiranaMorningDrop_input_subsidy_cap_Lot048"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_049",
            "urea_quota_link_directharvestbox",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            143,
            5,
            1.15,
            91.6,
            "InputCreditLimit_DirectHarvestBox_urea_quota_link_Lot049"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_050",
            "default_lockout_exportphytolane",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            196,
            1,
            1.3,
            87.1,
            "InputCreditLimit_ExportPhytoLane_default_lockout_Lot050"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_051",
            "crop_cycle_limit_foodbankrecovery",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            259,
            2,
            1.45,
            82.6,
            "InputCreditLimit_FoodBankRecovery_crop_cycle_limit_Lot051"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_052",
            "repayment_history_fpoaggregation",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            72,
            3,
            1.6,
            94.4,
            "InputCreditLimit_FpoAggregation_repayment_history_Lot052"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_053",
            "input_subsidy_cap_packhouseline",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            90,
            4,
            1.75,
            91.6,
            "InputCreditLimit_PackhouseLine_input_subsidy_cap_Lot053"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_054",
            "urea_quota_link_reefertrunkline",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            118,
            5,
            1.9,
            95.4,
            "InputCreditLimit_ReeferTrunkLine_urea_quota_link_Lot054"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_055",
            "default_lockout_hyperlocaldarkstore",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            161,
            1,
            2.05,
            91.6,
            "InputCreditLimit_HyperlocalDarkStore_default_lockout_Lot055"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_056",
            "crop_cycle_limit_horecakitchensupply",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            214,
            2,
            1.0,
            87.1,
            "InputCreditLimit_HorecaKitchenSupply_crop_cycle_limit_Lot056"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_057",
            "repayment_history_mandispotauction",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            220,
            3,
            1.15,
            82.6,
            "InputCreditLimit_MandiSpotAuction_repayment_history_Lot057"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_058",
            "input_subsidy_cap_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            33,
            4,
            1.3,
            94.4,
            "InputCreditLimit_PulpProcessingDiv_input_subsidy_cap_Lot058"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_059",
            "urea_quota_link_villagecollection",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            51,
            5,
            1.45,
            91.6,
            "InputCreditLimit_VillageCollection_urea_quota_link_Lot059"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_060",
            "default_lockout_hydrocoolingbay",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            79,
            1,
            1.6,
            95.4,
            "InputCreditLimit_HydroCoolingBay_default_lockout_Lot060"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_061",
            "crop_cycle_limit_controlledatmos",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            122,
            2,
            1.75,
            91.6,
            "InputCreditLimit_ControlledAtmos_crop_cycle_limit_Lot061"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_062",
            "repayment_history_citycrossdock",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            175,
            3,
            1.9,
            87.1,
            "InputCreditLimit_CityCrossDock_repayment_history_Lot062"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_063",
            "input_subsidy_cap_kiranamorningdrop",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            238,
            4,
            2.05,
            82.6,
            "InputCreditLimit_KiranaMorningDrop_input_subsidy_cap_Lot063"
        ));
        return rows;
    }

    private static List<InputCreditLimitControlSpec> loadDarkStoreStageSpecs() {
        List<InputCreditLimitControlSpec> rows = new ArrayList<>(22);
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_064",
            "urea_quota_link_controlledatmos",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "BasmatiPaddy_InputCreditLimit",
            66,
            5,
            1.0,
            92.8,
            "InputCreditLimit_ControlledAtmos_urea_quota_link_Lot064"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_065",
            "default_lockout_citycrossdock",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "ExoticBerries_InputCreditLimit",
            94,
            1,
            1.15,
            89.4,
            "InputCreditLimit_CityCrossDock_default_lockout_Lot065"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_066",
            "crop_cycle_limit_kiranamorningdrop",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "TableGrapes_InputCreditLimit",
            137,
            2,
            1.3,
            92.8,
            "InputCreditLimit_KiranaMorningDrop_crop_cycle_limit_Lot066"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_067",
            "repayment_history_directharvestbox",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "HighOilGroundnut_InputCreditLimit",
            190,
            3,
            1.45,
            88.3,
            "InputCreditLimit_DirectHarvestBox_repayment_history_Lot067"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_068",
            "input_subsidy_cap_exportphytolane",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "LeafyGreens_InputCreditLimit",
            253,
            4,
            1.6,
            83.8,
            "InputCreditLimit_ExportPhytoLane_input_subsidy_cap_Lot068"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_069",
            "urea_quota_link_foodbankrecovery",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "BasmatiPaddy_InputCreditLimit",
            66,
            5,
            1.75,
            95.6,
            "InputCreditLimit_FoodBankRecovery_urea_quota_link_Lot069"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_070",
            "default_lockout_fpoaggregation",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "ExoticBerries_InputCreditLimit",
            84,
            1,
            1.9,
            92.8,
            "InputCreditLimit_FpoAggregation_default_lockout_Lot070"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_071",
            "crop_cycle_limit_packhouseline",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "TableGrapes_InputCreditLimit",
            112,
            2,
            2.05,
            89.4,
            "InputCreditLimit_PackhouseLine_crop_cycle_limit_Lot071"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_072",
            "repayment_history_reefertrunkline",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "HighOilGroundnut_InputCreditLimit",
            155,
            3,
            1.0,
            92.8,
            "InputCreditLimit_ReeferTrunkLine_repayment_history_Lot072"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_073",
            "input_subsidy_cap_hyperlocaldarkstore",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "LeafyGreens_InputCreditLimit",
            208,
            4,
            1.15,
            88.3,
            "InputCreditLimit_HyperlocalDarkStore_input_subsidy_cap_Lot073"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_074",
            "urea_quota_link_horecakitchensupply",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "BasmatiPaddy_InputCreditLimit",
            271,
            5,
            1.3,
            83.8,
            "InputCreditLimit_HorecaKitchenSupply_urea_quota_link_Lot074"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_075",
            "default_lockout_mandispotauction",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "ExoticBerries_InputCreditLimit",
            84,
            1,
            1.45,
            95.6,
            "InputCreditLimit_MandiSpotAuction_default_lockout_Lot075"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_076",
            "crop_cycle_limit_pulpprocessingdiv",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "TableGrapes_InputCreditLimit",
            45,
            2,
            1.6,
            92.8,
            "InputCreditLimit_PulpProcessingDiv_crop_cycle_limit_Lot076"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_077",
            "repayment_history_villagecollection",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "HighOilGroundnut_InputCreditLimit",
            73,
            3,
            1.75,
            89.4,
            "InputCreditLimit_VillageCollection_repayment_history_Lot077"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_078",
            "input_subsidy_cap_hydrocoolingbay",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "LeafyGreens_InputCreditLimit",
            116,
            4,
            1.9,
            92.8,
            "InputCreditLimit_HydroCoolingBay_input_subsidy_cap_Lot078"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_079",
            "urea_quota_link_controlledatmos",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "BasmatiPaddy_InputCreditLimit",
            169,
            5,
            2.05,
            88.3,
            "InputCreditLimit_ControlledAtmos_urea_quota_link_Lot079"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_080",
            "default_lockout_citycrossdock",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "ExoticBerries_InputCreditLimit",
            232,
            1,
            1.0,
            83.8,
            "InputCreditLimit_CityCrossDock_default_lockout_Lot080"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_081",
            "crop_cycle_limit_kiranamorningdrop",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "TableGrapes_InputCreditLimit",
            45,
            2,
            1.15,
            95.6,
            "InputCreditLimit_KiranaMorningDrop_crop_cycle_limit_Lot081"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_082",
            "repayment_history_directharvestbox",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "HighOilGroundnut_InputCreditLimit",
            63,
            3,
            1.3,
            92.8,
            "InputCreditLimit_DirectHarvestBox_repayment_history_Lot082"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_083",
            "input_subsidy_cap_exportphytolane",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "LeafyGreens_InputCreditLimit",
            91,
            4,
            1.45,
            89.4,
            "InputCreditLimit_ExportPhytoLane_input_subsidy_cap_Lot083"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_084",
            "urea_quota_link_foodbankrecovery",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "BasmatiPaddy_InputCreditLimit",
            134,
            5,
            1.6,
            92.8,
            "InputCreditLimit_FoodBankRecovery_urea_quota_link_Lot084"
        ));
        return rows;
    }

    private static List<InputCreditLimitControlSpec> loadSettlementStageSpecs() {
        List<InputCreditLimitControlSpec> rows = new ArrayList<>(22);
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_085",
            "default_lockout_directharvestbox",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            247,
            1,
            1.75,
            85.0,
            "InputCreditLimit_DirectHarvestBox_default_lockout_Lot085"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_086",
            "crop_cycle_limit_exportphytolane",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            60,
            2,
            1.9,
            96.8,
            "InputCreditLimit_ExportPhytoLane_crop_cycle_limit_Lot086"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_087",
            "repayment_history_foodbankrecovery",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            78,
            3,
            2.05,
            94.0,
            "InputCreditLimit_FoodBankRecovery_repayment_history_Lot087"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_088",
            "input_subsidy_cap_fpoaggregation",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            106,
            4,
            1.0,
            90.6,
            "InputCreditLimit_FpoAggregation_input_subsidy_cap_Lot088"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_089",
            "urea_quota_link_packhouseline",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            149,
            5,
            1.15,
            86.8,
            "InputCreditLimit_PackhouseLine_urea_quota_link_Lot089"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_090",
            "default_lockout_reefertrunkline",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            202,
            1,
            1.3,
            89.5,
            "InputCreditLimit_ReeferTrunkLine_default_lockout_Lot090"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_091",
            "crop_cycle_limit_hyperlocaldarkstore",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            265,
            2,
            1.45,
            85.0,
            "InputCreditLimit_HyperlocalDarkStore_crop_cycle_limit_Lot091"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_092",
            "repayment_history_horecakitchensupply",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            78,
            3,
            1.6,
            96.8,
            "InputCreditLimit_HorecaKitchenSupply_repayment_history_Lot092"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_093",
            "input_subsidy_cap_mandispotauction",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            96,
            4,
            1.75,
            94.0,
            "InputCreditLimit_MandiSpotAuction_input_subsidy_cap_Lot093"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_094",
            "urea_quota_link_pulpprocessingdiv",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            124,
            5,
            1.9,
            90.6,
            "InputCreditLimit_PulpProcessingDiv_urea_quota_link_Lot094"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_095",
            "default_lockout_villagecollection",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            110,
            1,
            2.05,
            86.8,
            "InputCreditLimit_VillageCollection_default_lockout_Lot095"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_096",
            "crop_cycle_limit_hydrocoolingbay",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            163,
            2,
            1.0,
            89.5,
            "InputCreditLimit_HydroCoolingBay_crop_cycle_limit_Lot096"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_097",
            "repayment_history_controlledatmos",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            226,
            3,
            1.15,
            85.0,
            "InputCreditLimit_ControlledAtmos_repayment_history_Lot097"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_098",
            "input_subsidy_cap_citycrossdock",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            39,
            4,
            1.3,
            96.8,
            "InputCreditLimit_CityCrossDock_input_subsidy_cap_Lot098"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_099",
            "urea_quota_link_kiranamorningdrop",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            57,
            5,
            1.45,
            94.0,
            "InputCreditLimit_KiranaMorningDrop_urea_quota_link_Lot099"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_100",
            "default_lockout_directharvestbox",
            "UPI_T1_SETTLE_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            85,
            1,
            1.6,
            90.6,
            "InputCreditLimit_DirectHarvestBox_default_lockout_Lot100"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_crop_cycle_limit_101",
            "crop_cycle_limit_exportphytolane",
            "IOT_LORA_POLL_INPUTCREDITLIMIT",
            "SpiceCardamom_InputCreditLimit",
            128,
            2,
            1.75,
            86.8,
            "InputCreditLimit_ExportPhytoLane_crop_cycle_limit_Lot101"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_repayment_history_102",
            "repayment_history_foodbankrecovery",
            "VRP_MILK_RUN_INPUTCREDITLIMIT",
            "CitrusOrchards_InputCreditLimit",
            181,
            3,
            1.9,
            89.5,
            "InputCreditLimit_FoodBankRecovery_repayment_history_Lot102"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_input_subsidy_cap_103",
            "input_subsidy_cap_fpoaggregation",
            "COA_MRL_ASSAY_INPUTCREDITLIMIT",
            "A2DairyColdChain_InputCreditLimit",
            244,
            4,
            2.05,
            85.0,
            "InputCreditLimit_FpoAggregation_input_subsidy_cap_Lot103"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_urea_quota_link_104",
            "urea_quota_link_packhouseline",
            "COLD_CHAIN_2_4C_INPUTCREDITLIMIT",
            "SolanaceousVeg_InputCreditLimit",
            57,
            5,
            1.0,
            96.8,
            "InputCreditLimit_PackhouseLine_urea_quota_link_Lot104"
        ));
        rows.add(new InputCreditLimitControlSpec(
            "ac_input_credit_limit_default_lockout_105",
            "default_lockout_reefertrunkline",
            "FEFO_LOT_LOCK_INPUTCREDITLIMIT",
            "DurumWheat_InputCreditLimit",
            75,
            1,
            1.15,
            94.0,
            "InputCreditLimit_ReeferTrunkLine_default_lockout_Lot105"
        ));
        return rows;
    }

    public double computeInputCreditLimitCropCycleLimitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InputCreditLimit.crop_cycle_limit");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInputCreditLimitRepaymentHistoryYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InputCreditLimit.repayment_history");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInputCreditLimitInputSubsidyCapYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InputCreditLimit.input_subsidy_cap");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInputCreditLimitUreaQuotaLinkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InputCreditLimit.urea_quota_link");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInputCreditLimitDefaultLockoutYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InputCreditLimit.default_lockout");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
