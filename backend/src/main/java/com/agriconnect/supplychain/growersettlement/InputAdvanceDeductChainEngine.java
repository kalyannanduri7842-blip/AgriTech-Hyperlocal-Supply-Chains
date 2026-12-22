package com.agriconnect.supplychain.growersettlement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InputAdvanceDeductChainEngine {

    public record InputAdvanceDeductControlSpec(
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

    public record InputAdvanceDeductComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<InputAdvanceDeductControlSpec> exceptionsFound
    ) {}

    private final Map<String, InputAdvanceDeductControlSpec> specLedger = new LinkedHashMap<>();

    public InputAdvanceDeductChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<InputAdvanceDeductControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public InputAdvanceDeductComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<InputAdvanceDeductControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new InputAdvanceDeductComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<InputAdvanceDeductControlSpec> loadHarvestStageSpecs() {
        List<InputAdvanceDeductControlSpec> rows = new ArrayList<>(22);
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_001",
            "seed_fert_ledger_fpoaggregation",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            48,
            2,
            1.15,
            96.4,
            "InputAdvanceDeduct_FpoAggregation_seed_fert_ledger_Lot001"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_002",
            "max_25pct_install_packhouseline",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            76,
            3,
            1.3,
            93.0,
            "InputAdvanceDeduct_PackhouseLine_max_25pct_install_Lot002"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_003",
            "zero_interest_sub_reefertrunkline",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            119,
            4,
            1.45,
            89.2,
            "InputAdvanceDeduct_ReeferTrunkLine_zero_interest_sub_Lot003"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_004",
            "crop_fail_defer_hyperlocaldarkstore",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            172,
            5,
            1.6,
            84.7,
            "InputAdvanceDeduct_HyperlocalDarkStore_crop_fail_defer_Lot004"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_005",
            "transparent_slip_horecakitchensupply",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            235,
            1,
            1.75,
            80.2,
            "InputAdvanceDeduct_HorecaKitchenSupply_transparent_slip_Lot005"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_006",
            "seed_fert_ledger_mandispotauction",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            48,
            2,
            1.9,
            97.0,
            "InputAdvanceDeduct_MandiSpotAuction_seed_fert_ledger_Lot006"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_007",
            "max_25pct_install_pulpprocessingdiv",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            66,
            3,
            2.05,
            96.4,
            "InputAdvanceDeduct_PulpProcessingDiv_max_25pct_install_Lot007"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_008",
            "zero_interest_sub_villagecollection",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            94,
            4,
            1.0,
            93.0,
            "InputAdvanceDeduct_VillageCollection_zero_interest_sub_Lot008"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_009",
            "crop_fail_defer_hydrocoolingbay",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            137,
            5,
            1.15,
            89.2,
            "InputAdvanceDeduct_HydroCoolingBay_crop_fail_defer_Lot009"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_010",
            "transparent_slip_controlledatmos",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            190,
            1,
            1.3,
            84.7,
            "InputAdvanceDeduct_ControlledAtmos_transparent_slip_Lot010"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_011",
            "seed_fert_ledger_citycrossdock",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            253,
            2,
            1.45,
            80.2,
            "InputAdvanceDeduct_CityCrossDock_seed_fert_ledger_Lot011"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_012",
            "max_25pct_install_kiranamorningdrop",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            66,
            3,
            1.6,
            97.0,
            "InputAdvanceDeduct_KiranaMorningDrop_max_25pct_install_Lot012"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_013",
            "zero_interest_sub_directharvestbox",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            84,
            4,
            1.75,
            96.4,
            "InputAdvanceDeduct_DirectHarvestBox_zero_interest_sub_Lot013"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_014",
            "crop_fail_defer_exportphytolane",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            112,
            5,
            1.9,
            93.0,
            "InputAdvanceDeduct_ExportPhytoLane_crop_fail_defer_Lot014"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_015",
            "transparent_slip_foodbankrecovery",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            155,
            1,
            2.05,
            89.2,
            "InputAdvanceDeduct_FoodBankRecovery_transparent_slip_Lot015"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_016",
            "seed_fert_ledger_fpoaggregation",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            208,
            2,
            1.0,
            84.7,
            "InputAdvanceDeduct_FpoAggregation_seed_fert_ledger_Lot016"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_017",
            "max_25pct_install_packhouseline",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            271,
            3,
            1.15,
            80.2,
            "InputAdvanceDeduct_PackhouseLine_max_25pct_install_Lot017"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_018",
            "zero_interest_sub_reefertrunkline",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            84,
            4,
            1.3,
            97.0,
            "InputAdvanceDeduct_ReeferTrunkLine_zero_interest_sub_Lot018"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_019",
            "crop_fail_defer_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            45,
            5,
            1.45,
            96.4,
            "InputAdvanceDeduct_HyperlocalDarkStore_crop_fail_defer_Lot019"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_020",
            "transparent_slip_horecakitchensupply",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            73,
            1,
            1.6,
            93.0,
            "InputAdvanceDeduct_HorecaKitchenSupply_transparent_slip_Lot020"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_021",
            "seed_fert_ledger_mandispotauction",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            116,
            2,
            1.75,
            89.2,
            "InputAdvanceDeduct_MandiSpotAuction_seed_fert_ledger_Lot021"
        ));
        return rows;
    }

    private static List<InputAdvanceDeductControlSpec> loadSortingStageSpecs() {
        List<InputAdvanceDeductControlSpec> rows = new ArrayList<>(22);
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_022",
            "max_25pct_install_hyperlocaldarkstore",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "TableGrapes_InputAdvanceDeduct",
            229,
            3,
            1.9,
            81.4,
            "InputAdvanceDeduct_HyperlocalDarkStore_max_25pct_install_Lot022"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_023",
            "zero_interest_sub_horecakitchensupply",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "HighOilGroundnut_InputAdvanceDeduct",
            42,
            4,
            2.05,
            93.2,
            "InputAdvanceDeduct_HorecaKitchenSupply_zero_interest_sub_Lot023"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_024",
            "crop_fail_defer_mandispotauction",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "LeafyGreens_InputAdvanceDeduct",
            60,
            5,
            1.0,
            97.0,
            "InputAdvanceDeduct_MandiSpotAuction_crop_fail_defer_Lot024"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_025",
            "transparent_slip_pulpprocessingdiv",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "BasmatiPaddy_InputAdvanceDeduct",
            88,
            1,
            1.15,
            94.2,
            "InputAdvanceDeduct_PulpProcessingDiv_transparent_slip_Lot025"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_026",
            "seed_fert_ledger_villagecollection",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "ExoticBerries_InputAdvanceDeduct",
            131,
            2,
            1.3,
            90.4,
            "InputAdvanceDeduct_VillageCollection_seed_fert_ledger_Lot026"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_027",
            "max_25pct_install_hydrocoolingbay",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "TableGrapes_InputAdvanceDeduct",
            184,
            3,
            1.45,
            85.9,
            "InputAdvanceDeduct_HydroCoolingBay_max_25pct_install_Lot027"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_028",
            "zero_interest_sub_controlledatmos",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "HighOilGroundnut_InputAdvanceDeduct",
            247,
            4,
            1.6,
            81.4,
            "InputAdvanceDeduct_ControlledAtmos_zero_interest_sub_Lot028"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_029",
            "crop_fail_defer_citycrossdock",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "LeafyGreens_InputAdvanceDeduct",
            60,
            5,
            1.75,
            93.2,
            "InputAdvanceDeduct_CityCrossDock_crop_fail_defer_Lot029"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_030",
            "transparent_slip_kiranamorningdrop",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "BasmatiPaddy_InputAdvanceDeduct",
            78,
            1,
            1.9,
            97.0,
            "InputAdvanceDeduct_KiranaMorningDrop_transparent_slip_Lot030"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_031",
            "seed_fert_ledger_directharvestbox",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "ExoticBerries_InputAdvanceDeduct",
            106,
            2,
            2.05,
            94.2,
            "InputAdvanceDeduct_DirectHarvestBox_seed_fert_ledger_Lot031"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_032",
            "max_25pct_install_exportphytolane",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "TableGrapes_InputAdvanceDeduct",
            149,
            3,
            1.0,
            90.4,
            "InputAdvanceDeduct_ExportPhytoLane_max_25pct_install_Lot032"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_033",
            "zero_interest_sub_foodbankrecovery",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "HighOilGroundnut_InputAdvanceDeduct",
            202,
            4,
            1.15,
            85.9,
            "InputAdvanceDeduct_FoodBankRecovery_zero_interest_sub_Lot033"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_034",
            "crop_fail_defer_fpoaggregation",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "LeafyGreens_InputAdvanceDeduct",
            265,
            5,
            1.3,
            81.4,
            "InputAdvanceDeduct_FpoAggregation_crop_fail_defer_Lot034"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_035",
            "transparent_slip_packhouseline",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "BasmatiPaddy_InputAdvanceDeduct",
            78,
            1,
            1.45,
            93.2,
            "InputAdvanceDeduct_PackhouseLine_transparent_slip_Lot035"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_036",
            "seed_fert_ledger_reefertrunkline",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "ExoticBerries_InputAdvanceDeduct",
            96,
            2,
            1.6,
            97.0,
            "InputAdvanceDeduct_ReeferTrunkLine_seed_fert_ledger_Lot036"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_037",
            "max_25pct_install_hyperlocaldarkstore",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "TableGrapes_InputAdvanceDeduct",
            124,
            3,
            1.75,
            94.2,
            "InputAdvanceDeduct_HyperlocalDarkStore_max_25pct_install_Lot037"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_038",
            "zero_interest_sub_horecakitchensupply",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "HighOilGroundnut_InputAdvanceDeduct",
            110,
            4,
            1.9,
            90.4,
            "InputAdvanceDeduct_HorecaKitchenSupply_zero_interest_sub_Lot038"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_039",
            "crop_fail_defer_mandispotauction",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "LeafyGreens_InputAdvanceDeduct",
            163,
            5,
            2.05,
            85.9,
            "InputAdvanceDeduct_MandiSpotAuction_crop_fail_defer_Lot039"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_040",
            "transparent_slip_pulpprocessingdiv",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "BasmatiPaddy_InputAdvanceDeduct",
            226,
            1,
            1.0,
            81.4,
            "InputAdvanceDeduct_PulpProcessingDiv_transparent_slip_Lot040"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_041",
            "seed_fert_ledger_villagecollection",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "ExoticBerries_InputAdvanceDeduct",
            39,
            2,
            1.15,
            93.2,
            "InputAdvanceDeduct_VillageCollection_seed_fert_ledger_Lot041"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_042",
            "max_25pct_install_hydrocoolingbay",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "TableGrapes_InputAdvanceDeduct",
            57,
            3,
            1.3,
            97.0,
            "InputAdvanceDeduct_HydroCoolingBay_max_25pct_install_Lot042"
        ));
        return rows;
    }

    private static List<InputAdvanceDeductControlSpec> loadColdTransitStageSpecs() {
        List<InputAdvanceDeductControlSpec> rows = new ArrayList<>(22);
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_043",
            "zero_interest_sub_pulpprocessingdiv",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            125,
            4,
            1.45,
            91.6,
            "InputAdvanceDeduct_PulpProcessingDiv_zero_interest_sub_Lot043"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_044",
            "crop_fail_defer_villagecollection",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            178,
            5,
            1.6,
            87.1,
            "InputAdvanceDeduct_VillageCollection_crop_fail_defer_Lot044"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_045",
            "transparent_slip_hydrocoolingbay",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            241,
            1,
            1.75,
            82.6,
            "InputAdvanceDeduct_HydroCoolingBay_transparent_slip_Lot045"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_046",
            "seed_fert_ledger_controlledatmos",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            54,
            2,
            1.9,
            94.4,
            "InputAdvanceDeduct_ControlledAtmos_seed_fert_ledger_Lot046"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_047",
            "max_25pct_install_citycrossdock",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            72,
            3,
            2.05,
            91.6,
            "InputAdvanceDeduct_CityCrossDock_max_25pct_install_Lot047"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_048",
            "zero_interest_sub_kiranamorningdrop",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            100,
            4,
            1.0,
            95.4,
            "InputAdvanceDeduct_KiranaMorningDrop_zero_interest_sub_Lot048"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_049",
            "crop_fail_defer_directharvestbox",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            143,
            5,
            1.15,
            91.6,
            "InputAdvanceDeduct_DirectHarvestBox_crop_fail_defer_Lot049"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_050",
            "transparent_slip_exportphytolane",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            196,
            1,
            1.3,
            87.1,
            "InputAdvanceDeduct_ExportPhytoLane_transparent_slip_Lot050"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_051",
            "seed_fert_ledger_foodbankrecovery",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            259,
            2,
            1.45,
            82.6,
            "InputAdvanceDeduct_FoodBankRecovery_seed_fert_ledger_Lot051"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_052",
            "max_25pct_install_fpoaggregation",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            72,
            3,
            1.6,
            94.4,
            "InputAdvanceDeduct_FpoAggregation_max_25pct_install_Lot052"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_053",
            "zero_interest_sub_packhouseline",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            90,
            4,
            1.75,
            91.6,
            "InputAdvanceDeduct_PackhouseLine_zero_interest_sub_Lot053"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_054",
            "crop_fail_defer_reefertrunkline",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            118,
            5,
            1.9,
            95.4,
            "InputAdvanceDeduct_ReeferTrunkLine_crop_fail_defer_Lot054"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_055",
            "transparent_slip_hyperlocaldarkstore",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            161,
            1,
            2.05,
            91.6,
            "InputAdvanceDeduct_HyperlocalDarkStore_transparent_slip_Lot055"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_056",
            "seed_fert_ledger_horecakitchensupply",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            214,
            2,
            1.0,
            87.1,
            "InputAdvanceDeduct_HorecaKitchenSupply_seed_fert_ledger_Lot056"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_057",
            "max_25pct_install_mandispotauction",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            220,
            3,
            1.15,
            82.6,
            "InputAdvanceDeduct_MandiSpotAuction_max_25pct_install_Lot057"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_058",
            "zero_interest_sub_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            33,
            4,
            1.3,
            94.4,
            "InputAdvanceDeduct_PulpProcessingDiv_zero_interest_sub_Lot058"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_059",
            "crop_fail_defer_villagecollection",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            51,
            5,
            1.45,
            91.6,
            "InputAdvanceDeduct_VillageCollection_crop_fail_defer_Lot059"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_060",
            "transparent_slip_hydrocoolingbay",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            79,
            1,
            1.6,
            95.4,
            "InputAdvanceDeduct_HydroCoolingBay_transparent_slip_Lot060"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_061",
            "seed_fert_ledger_controlledatmos",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            122,
            2,
            1.75,
            91.6,
            "InputAdvanceDeduct_ControlledAtmos_seed_fert_ledger_Lot061"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_062",
            "max_25pct_install_citycrossdock",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            175,
            3,
            1.9,
            87.1,
            "InputAdvanceDeduct_CityCrossDock_max_25pct_install_Lot062"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_063",
            "zero_interest_sub_kiranamorningdrop",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            238,
            4,
            2.05,
            82.6,
            "InputAdvanceDeduct_KiranaMorningDrop_zero_interest_sub_Lot063"
        ));
        return rows;
    }

    private static List<InputAdvanceDeductControlSpec> loadDarkStoreStageSpecs() {
        List<InputAdvanceDeductControlSpec> rows = new ArrayList<>(22);
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_064",
            "crop_fail_defer_controlledatmos",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "BasmatiPaddy_InputAdvanceDeduct",
            66,
            5,
            1.0,
            92.8,
            "InputAdvanceDeduct_ControlledAtmos_crop_fail_defer_Lot064"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_065",
            "transparent_slip_citycrossdock",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "ExoticBerries_InputAdvanceDeduct",
            94,
            1,
            1.15,
            89.4,
            "InputAdvanceDeduct_CityCrossDock_transparent_slip_Lot065"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_066",
            "seed_fert_ledger_kiranamorningdrop",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "TableGrapes_InputAdvanceDeduct",
            137,
            2,
            1.3,
            92.8,
            "InputAdvanceDeduct_KiranaMorningDrop_seed_fert_ledger_Lot066"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_067",
            "max_25pct_install_directharvestbox",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "HighOilGroundnut_InputAdvanceDeduct",
            190,
            3,
            1.45,
            88.3,
            "InputAdvanceDeduct_DirectHarvestBox_max_25pct_install_Lot067"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_068",
            "zero_interest_sub_exportphytolane",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "LeafyGreens_InputAdvanceDeduct",
            253,
            4,
            1.6,
            83.8,
            "InputAdvanceDeduct_ExportPhytoLane_zero_interest_sub_Lot068"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_069",
            "crop_fail_defer_foodbankrecovery",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "BasmatiPaddy_InputAdvanceDeduct",
            66,
            5,
            1.75,
            95.6,
            "InputAdvanceDeduct_FoodBankRecovery_crop_fail_defer_Lot069"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_070",
            "transparent_slip_fpoaggregation",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "ExoticBerries_InputAdvanceDeduct",
            84,
            1,
            1.9,
            92.8,
            "InputAdvanceDeduct_FpoAggregation_transparent_slip_Lot070"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_071",
            "seed_fert_ledger_packhouseline",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "TableGrapes_InputAdvanceDeduct",
            112,
            2,
            2.05,
            89.4,
            "InputAdvanceDeduct_PackhouseLine_seed_fert_ledger_Lot071"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_072",
            "max_25pct_install_reefertrunkline",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "HighOilGroundnut_InputAdvanceDeduct",
            155,
            3,
            1.0,
            92.8,
            "InputAdvanceDeduct_ReeferTrunkLine_max_25pct_install_Lot072"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_073",
            "zero_interest_sub_hyperlocaldarkstore",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "LeafyGreens_InputAdvanceDeduct",
            208,
            4,
            1.15,
            88.3,
            "InputAdvanceDeduct_HyperlocalDarkStore_zero_interest_sub_Lot073"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_074",
            "crop_fail_defer_horecakitchensupply",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "BasmatiPaddy_InputAdvanceDeduct",
            271,
            5,
            1.3,
            83.8,
            "InputAdvanceDeduct_HorecaKitchenSupply_crop_fail_defer_Lot074"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_075",
            "transparent_slip_mandispotauction",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "ExoticBerries_InputAdvanceDeduct",
            84,
            1,
            1.45,
            95.6,
            "InputAdvanceDeduct_MandiSpotAuction_transparent_slip_Lot075"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_076",
            "seed_fert_ledger_pulpprocessingdiv",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "TableGrapes_InputAdvanceDeduct",
            45,
            2,
            1.6,
            92.8,
            "InputAdvanceDeduct_PulpProcessingDiv_seed_fert_ledger_Lot076"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_077",
            "max_25pct_install_villagecollection",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "HighOilGroundnut_InputAdvanceDeduct",
            73,
            3,
            1.75,
            89.4,
            "InputAdvanceDeduct_VillageCollection_max_25pct_install_Lot077"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_078",
            "zero_interest_sub_hydrocoolingbay",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "LeafyGreens_InputAdvanceDeduct",
            116,
            4,
            1.9,
            92.8,
            "InputAdvanceDeduct_HydroCoolingBay_zero_interest_sub_Lot078"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_079",
            "crop_fail_defer_controlledatmos",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "BasmatiPaddy_InputAdvanceDeduct",
            169,
            5,
            2.05,
            88.3,
            "InputAdvanceDeduct_ControlledAtmos_crop_fail_defer_Lot079"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_080",
            "transparent_slip_citycrossdock",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "ExoticBerries_InputAdvanceDeduct",
            232,
            1,
            1.0,
            83.8,
            "InputAdvanceDeduct_CityCrossDock_transparent_slip_Lot080"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_081",
            "seed_fert_ledger_kiranamorningdrop",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "TableGrapes_InputAdvanceDeduct",
            45,
            2,
            1.15,
            95.6,
            "InputAdvanceDeduct_KiranaMorningDrop_seed_fert_ledger_Lot081"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_082",
            "max_25pct_install_directharvestbox",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "HighOilGroundnut_InputAdvanceDeduct",
            63,
            3,
            1.3,
            92.8,
            "InputAdvanceDeduct_DirectHarvestBox_max_25pct_install_Lot082"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_083",
            "zero_interest_sub_exportphytolane",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "LeafyGreens_InputAdvanceDeduct",
            91,
            4,
            1.45,
            89.4,
            "InputAdvanceDeduct_ExportPhytoLane_zero_interest_sub_Lot083"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_084",
            "crop_fail_defer_foodbankrecovery",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "BasmatiPaddy_InputAdvanceDeduct",
            134,
            5,
            1.6,
            92.8,
            "InputAdvanceDeduct_FoodBankRecovery_crop_fail_defer_Lot084"
        ));
        return rows;
    }

    private static List<InputAdvanceDeductControlSpec> loadSettlementStageSpecs() {
        List<InputAdvanceDeductControlSpec> rows = new ArrayList<>(22);
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_085",
            "transparent_slip_directharvestbox",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            247,
            1,
            1.75,
            85.0,
            "InputAdvanceDeduct_DirectHarvestBox_transparent_slip_Lot085"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_086",
            "seed_fert_ledger_exportphytolane",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            60,
            2,
            1.9,
            96.8,
            "InputAdvanceDeduct_ExportPhytoLane_seed_fert_ledger_Lot086"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_087",
            "max_25pct_install_foodbankrecovery",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            78,
            3,
            2.05,
            94.0,
            "InputAdvanceDeduct_FoodBankRecovery_max_25pct_install_Lot087"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_088",
            "zero_interest_sub_fpoaggregation",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            106,
            4,
            1.0,
            90.6,
            "InputAdvanceDeduct_FpoAggregation_zero_interest_sub_Lot088"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_089",
            "crop_fail_defer_packhouseline",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            149,
            5,
            1.15,
            86.8,
            "InputAdvanceDeduct_PackhouseLine_crop_fail_defer_Lot089"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_090",
            "transparent_slip_reefertrunkline",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            202,
            1,
            1.3,
            89.5,
            "InputAdvanceDeduct_ReeferTrunkLine_transparent_slip_Lot090"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_091",
            "seed_fert_ledger_hyperlocaldarkstore",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            265,
            2,
            1.45,
            85.0,
            "InputAdvanceDeduct_HyperlocalDarkStore_seed_fert_ledger_Lot091"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_092",
            "max_25pct_install_horecakitchensupply",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            78,
            3,
            1.6,
            96.8,
            "InputAdvanceDeduct_HorecaKitchenSupply_max_25pct_install_Lot092"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_093",
            "zero_interest_sub_mandispotauction",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            96,
            4,
            1.75,
            94.0,
            "InputAdvanceDeduct_MandiSpotAuction_zero_interest_sub_Lot093"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_094",
            "crop_fail_defer_pulpprocessingdiv",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            124,
            5,
            1.9,
            90.6,
            "InputAdvanceDeduct_PulpProcessingDiv_crop_fail_defer_Lot094"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_095",
            "transparent_slip_villagecollection",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            110,
            1,
            2.05,
            86.8,
            "InputAdvanceDeduct_VillageCollection_transparent_slip_Lot095"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_096",
            "seed_fert_ledger_hydrocoolingbay",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            163,
            2,
            1.0,
            89.5,
            "InputAdvanceDeduct_HydroCoolingBay_seed_fert_ledger_Lot096"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_097",
            "max_25pct_install_controlledatmos",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            226,
            3,
            1.15,
            85.0,
            "InputAdvanceDeduct_ControlledAtmos_max_25pct_install_Lot097"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_098",
            "zero_interest_sub_citycrossdock",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            39,
            4,
            1.3,
            96.8,
            "InputAdvanceDeduct_CityCrossDock_zero_interest_sub_Lot098"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_099",
            "crop_fail_defer_kiranamorningdrop",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            57,
            5,
            1.45,
            94.0,
            "InputAdvanceDeduct_KiranaMorningDrop_crop_fail_defer_Lot099"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_100",
            "transparent_slip_directharvestbox",
            "UPI_T1_SETTLE_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            85,
            1,
            1.6,
            90.6,
            "InputAdvanceDeduct_DirectHarvestBox_transparent_slip_Lot100"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_seed_fert_ledger_101",
            "seed_fert_ledger_exportphytolane",
            "IOT_LORA_POLL_INPUTADVANCEDEDUCT",
            "SpiceCardamom_InputAdvanceDeduct",
            128,
            2,
            1.75,
            86.8,
            "InputAdvanceDeduct_ExportPhytoLane_seed_fert_ledger_Lot101"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_max_25pct_install_102",
            "max_25pct_install_foodbankrecovery",
            "VRP_MILK_RUN_INPUTADVANCEDEDUCT",
            "CitrusOrchards_InputAdvanceDeduct",
            181,
            3,
            1.9,
            89.5,
            "InputAdvanceDeduct_FoodBankRecovery_max_25pct_install_Lot102"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_zero_interest_sub_103",
            "zero_interest_sub_fpoaggregation",
            "COA_MRL_ASSAY_INPUTADVANCEDEDUCT",
            "A2DairyColdChain_InputAdvanceDeduct",
            244,
            4,
            2.05,
            85.0,
            "InputAdvanceDeduct_FpoAggregation_zero_interest_sub_Lot103"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_crop_fail_defer_104",
            "crop_fail_defer_packhouseline",
            "COLD_CHAIN_2_4C_INPUTADVANCEDEDUCT",
            "SolanaceousVeg_InputAdvanceDeduct",
            57,
            5,
            1.0,
            96.8,
            "InputAdvanceDeduct_PackhouseLine_crop_fail_defer_Lot104"
        ));
        rows.add(new InputAdvanceDeductControlSpec(
            "ac_input_advance_deduct_transparent_slip_105",
            "transparent_slip_reefertrunkline",
            "FEFO_LOT_LOCK_INPUTADVANCEDEDUCT",
            "DurumWheat_InputAdvanceDeduct",
            75,
            1,
            1.15,
            94.0,
            "InputAdvanceDeduct_ReeferTrunkLine_transparent_slip_Lot105"
        ));
        return rows;
    }

    public double computeInputAdvanceDeductSeedFertLedgerYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InputAdvanceDeduct.seed_fert_ledger");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInputAdvanceDeductMax25pctInstallYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InputAdvanceDeduct.max_25pct_install");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInputAdvanceDeductZeroInterestSubYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InputAdvanceDeduct.zero_interest_sub");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInputAdvanceDeductCropFailDeferYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InputAdvanceDeduct.crop_fail_defer");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInputAdvanceDeductTransparentSlipYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InputAdvanceDeduct.transparent_slip");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
