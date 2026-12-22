package com.agriconnect.supplychain.growersettlement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MandiFeeCessCalcChainEngine {

    public record MandiFeeCessCalcControlSpec(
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

    public record MandiFeeCessCalcComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<MandiFeeCessCalcControlSpec> exceptionsFound
    ) {}

    private final Map<String, MandiFeeCessCalcControlSpec> specLedger = new LinkedHashMap<>();

    public MandiFeeCessCalcChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<MandiFeeCessCalcControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public MandiFeeCessCalcComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<MandiFeeCessCalcControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new MandiFeeCessCalcComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<MandiFeeCessCalcControlSpec> loadHarvestStageSpecs() {
        List<MandiFeeCessCalcControlSpec> rows = new ArrayList<>(22);
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_001",
            "apmc_market_1pct_fpoaggregation",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            48,
            2,
            1.15,
            96.4,
            "MandiFeeCessCalc_FpoAggregation_apmc_market_1pct_Lot001"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_002",
            "apf_rural_cess_packhouseline",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            76,
            3,
            1.3,
            93.0,
            "MandiFeeCessCalc_PackhouseLine_apf_rural_cess_Lot002"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_003",
            "arhatiya_cap_rule_reefertrunkline",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            119,
            4,
            1.45,
            89.2,
            "MandiFeeCessCalc_ReeferTrunkLine_arhatiya_cap_rule_Lot003"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_004",
            "exempt_direct_d2c_hyperlocaldarkstore",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            172,
            5,
            1.6,
            84.7,
            "MandiFeeCessCalc_HyperlocalDarkStore_exempt_direct_d2c_Lot004"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_005",
            "state_tax_matrix_horecakitchensupply",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            235,
            1,
            1.75,
            80.2,
            "MandiFeeCessCalc_HorecaKitchenSupply_state_tax_matrix_Lot005"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_006",
            "apmc_market_1pct_mandispotauction",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            48,
            2,
            1.9,
            97.0,
            "MandiFeeCessCalc_MandiSpotAuction_apmc_market_1pct_Lot006"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_007",
            "apf_rural_cess_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            66,
            3,
            2.05,
            96.4,
            "MandiFeeCessCalc_PulpProcessingDiv_apf_rural_cess_Lot007"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_008",
            "arhatiya_cap_rule_villagecollection",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            94,
            4,
            1.0,
            93.0,
            "MandiFeeCessCalc_VillageCollection_arhatiya_cap_rule_Lot008"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_009",
            "exempt_direct_d2c_hydrocoolingbay",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            137,
            5,
            1.15,
            89.2,
            "MandiFeeCessCalc_HydroCoolingBay_exempt_direct_d2c_Lot009"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_010",
            "state_tax_matrix_controlledatmos",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            190,
            1,
            1.3,
            84.7,
            "MandiFeeCessCalc_ControlledAtmos_state_tax_matrix_Lot010"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_011",
            "apmc_market_1pct_citycrossdock",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            253,
            2,
            1.45,
            80.2,
            "MandiFeeCessCalc_CityCrossDock_apmc_market_1pct_Lot011"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_012",
            "apf_rural_cess_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            66,
            3,
            1.6,
            97.0,
            "MandiFeeCessCalc_KiranaMorningDrop_apf_rural_cess_Lot012"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_013",
            "arhatiya_cap_rule_directharvestbox",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            84,
            4,
            1.75,
            96.4,
            "MandiFeeCessCalc_DirectHarvestBox_arhatiya_cap_rule_Lot013"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_014",
            "exempt_direct_d2c_exportphytolane",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            112,
            5,
            1.9,
            93.0,
            "MandiFeeCessCalc_ExportPhytoLane_exempt_direct_d2c_Lot014"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_015",
            "state_tax_matrix_foodbankrecovery",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            155,
            1,
            2.05,
            89.2,
            "MandiFeeCessCalc_FoodBankRecovery_state_tax_matrix_Lot015"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_016",
            "apmc_market_1pct_fpoaggregation",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            208,
            2,
            1.0,
            84.7,
            "MandiFeeCessCalc_FpoAggregation_apmc_market_1pct_Lot016"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_017",
            "apf_rural_cess_packhouseline",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            271,
            3,
            1.15,
            80.2,
            "MandiFeeCessCalc_PackhouseLine_apf_rural_cess_Lot017"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_018",
            "arhatiya_cap_rule_reefertrunkline",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            84,
            4,
            1.3,
            97.0,
            "MandiFeeCessCalc_ReeferTrunkLine_arhatiya_cap_rule_Lot018"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_019",
            "exempt_direct_d2c_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            45,
            5,
            1.45,
            96.4,
            "MandiFeeCessCalc_HyperlocalDarkStore_exempt_direct_d2c_Lot019"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_020",
            "state_tax_matrix_horecakitchensupply",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            73,
            1,
            1.6,
            93.0,
            "MandiFeeCessCalc_HorecaKitchenSupply_state_tax_matrix_Lot020"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_021",
            "apmc_market_1pct_mandispotauction",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            116,
            2,
            1.75,
            89.2,
            "MandiFeeCessCalc_MandiSpotAuction_apmc_market_1pct_Lot021"
        ));
        return rows;
    }

    private static List<MandiFeeCessCalcControlSpec> loadSortingStageSpecs() {
        List<MandiFeeCessCalcControlSpec> rows = new ArrayList<>(22);
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_022",
            "apf_rural_cess_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "TableGrapes_MandiFeeCessCalc",
            229,
            3,
            1.9,
            81.4,
            "MandiFeeCessCalc_HyperlocalDarkStore_apf_rural_cess_Lot022"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_023",
            "arhatiya_cap_rule_horecakitchensupply",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "HighOilGroundnut_MandiFeeCessCalc",
            42,
            4,
            2.05,
            93.2,
            "MandiFeeCessCalc_HorecaKitchenSupply_arhatiya_cap_rule_Lot023"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_024",
            "exempt_direct_d2c_mandispotauction",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "LeafyGreens_MandiFeeCessCalc",
            60,
            5,
            1.0,
            97.0,
            "MandiFeeCessCalc_MandiSpotAuction_exempt_direct_d2c_Lot024"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_025",
            "state_tax_matrix_pulpprocessingdiv",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "BasmatiPaddy_MandiFeeCessCalc",
            88,
            1,
            1.15,
            94.2,
            "MandiFeeCessCalc_PulpProcessingDiv_state_tax_matrix_Lot025"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_026",
            "apmc_market_1pct_villagecollection",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "ExoticBerries_MandiFeeCessCalc",
            131,
            2,
            1.3,
            90.4,
            "MandiFeeCessCalc_VillageCollection_apmc_market_1pct_Lot026"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_027",
            "apf_rural_cess_hydrocoolingbay",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "TableGrapes_MandiFeeCessCalc",
            184,
            3,
            1.45,
            85.9,
            "MandiFeeCessCalc_HydroCoolingBay_apf_rural_cess_Lot027"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_028",
            "arhatiya_cap_rule_controlledatmos",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "HighOilGroundnut_MandiFeeCessCalc",
            247,
            4,
            1.6,
            81.4,
            "MandiFeeCessCalc_ControlledAtmos_arhatiya_cap_rule_Lot028"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_029",
            "exempt_direct_d2c_citycrossdock",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "LeafyGreens_MandiFeeCessCalc",
            60,
            5,
            1.75,
            93.2,
            "MandiFeeCessCalc_CityCrossDock_exempt_direct_d2c_Lot029"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_030",
            "state_tax_matrix_kiranamorningdrop",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "BasmatiPaddy_MandiFeeCessCalc",
            78,
            1,
            1.9,
            97.0,
            "MandiFeeCessCalc_KiranaMorningDrop_state_tax_matrix_Lot030"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_031",
            "apmc_market_1pct_directharvestbox",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "ExoticBerries_MandiFeeCessCalc",
            106,
            2,
            2.05,
            94.2,
            "MandiFeeCessCalc_DirectHarvestBox_apmc_market_1pct_Lot031"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_032",
            "apf_rural_cess_exportphytolane",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "TableGrapes_MandiFeeCessCalc",
            149,
            3,
            1.0,
            90.4,
            "MandiFeeCessCalc_ExportPhytoLane_apf_rural_cess_Lot032"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_033",
            "arhatiya_cap_rule_foodbankrecovery",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "HighOilGroundnut_MandiFeeCessCalc",
            202,
            4,
            1.15,
            85.9,
            "MandiFeeCessCalc_FoodBankRecovery_arhatiya_cap_rule_Lot033"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_034",
            "exempt_direct_d2c_fpoaggregation",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "LeafyGreens_MandiFeeCessCalc",
            265,
            5,
            1.3,
            81.4,
            "MandiFeeCessCalc_FpoAggregation_exempt_direct_d2c_Lot034"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_035",
            "state_tax_matrix_packhouseline",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "BasmatiPaddy_MandiFeeCessCalc",
            78,
            1,
            1.45,
            93.2,
            "MandiFeeCessCalc_PackhouseLine_state_tax_matrix_Lot035"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_036",
            "apmc_market_1pct_reefertrunkline",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "ExoticBerries_MandiFeeCessCalc",
            96,
            2,
            1.6,
            97.0,
            "MandiFeeCessCalc_ReeferTrunkLine_apmc_market_1pct_Lot036"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_037",
            "apf_rural_cess_hyperlocaldarkstore",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "TableGrapes_MandiFeeCessCalc",
            124,
            3,
            1.75,
            94.2,
            "MandiFeeCessCalc_HyperlocalDarkStore_apf_rural_cess_Lot037"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_038",
            "arhatiya_cap_rule_horecakitchensupply",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "HighOilGroundnut_MandiFeeCessCalc",
            110,
            4,
            1.9,
            90.4,
            "MandiFeeCessCalc_HorecaKitchenSupply_arhatiya_cap_rule_Lot038"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_039",
            "exempt_direct_d2c_mandispotauction",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "LeafyGreens_MandiFeeCessCalc",
            163,
            5,
            2.05,
            85.9,
            "MandiFeeCessCalc_MandiSpotAuction_exempt_direct_d2c_Lot039"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_040",
            "state_tax_matrix_pulpprocessingdiv",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "BasmatiPaddy_MandiFeeCessCalc",
            226,
            1,
            1.0,
            81.4,
            "MandiFeeCessCalc_PulpProcessingDiv_state_tax_matrix_Lot040"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_041",
            "apmc_market_1pct_villagecollection",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "ExoticBerries_MandiFeeCessCalc",
            39,
            2,
            1.15,
            93.2,
            "MandiFeeCessCalc_VillageCollection_apmc_market_1pct_Lot041"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_042",
            "apf_rural_cess_hydrocoolingbay",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "TableGrapes_MandiFeeCessCalc",
            57,
            3,
            1.3,
            97.0,
            "MandiFeeCessCalc_HydroCoolingBay_apf_rural_cess_Lot042"
        ));
        return rows;
    }

    private static List<MandiFeeCessCalcControlSpec> loadColdTransitStageSpecs() {
        List<MandiFeeCessCalcControlSpec> rows = new ArrayList<>(22);
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_043",
            "arhatiya_cap_rule_pulpprocessingdiv",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            125,
            4,
            1.45,
            91.6,
            "MandiFeeCessCalc_PulpProcessingDiv_arhatiya_cap_rule_Lot043"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_044",
            "exempt_direct_d2c_villagecollection",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            178,
            5,
            1.6,
            87.1,
            "MandiFeeCessCalc_VillageCollection_exempt_direct_d2c_Lot044"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_045",
            "state_tax_matrix_hydrocoolingbay",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            241,
            1,
            1.75,
            82.6,
            "MandiFeeCessCalc_HydroCoolingBay_state_tax_matrix_Lot045"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_046",
            "apmc_market_1pct_controlledatmos",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            54,
            2,
            1.9,
            94.4,
            "MandiFeeCessCalc_ControlledAtmos_apmc_market_1pct_Lot046"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_047",
            "apf_rural_cess_citycrossdock",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            72,
            3,
            2.05,
            91.6,
            "MandiFeeCessCalc_CityCrossDock_apf_rural_cess_Lot047"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_048",
            "arhatiya_cap_rule_kiranamorningdrop",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            100,
            4,
            1.0,
            95.4,
            "MandiFeeCessCalc_KiranaMorningDrop_arhatiya_cap_rule_Lot048"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_049",
            "exempt_direct_d2c_directharvestbox",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            143,
            5,
            1.15,
            91.6,
            "MandiFeeCessCalc_DirectHarvestBox_exempt_direct_d2c_Lot049"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_050",
            "state_tax_matrix_exportphytolane",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            196,
            1,
            1.3,
            87.1,
            "MandiFeeCessCalc_ExportPhytoLane_state_tax_matrix_Lot050"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_051",
            "apmc_market_1pct_foodbankrecovery",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            259,
            2,
            1.45,
            82.6,
            "MandiFeeCessCalc_FoodBankRecovery_apmc_market_1pct_Lot051"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_052",
            "apf_rural_cess_fpoaggregation",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            72,
            3,
            1.6,
            94.4,
            "MandiFeeCessCalc_FpoAggregation_apf_rural_cess_Lot052"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_053",
            "arhatiya_cap_rule_packhouseline",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            90,
            4,
            1.75,
            91.6,
            "MandiFeeCessCalc_PackhouseLine_arhatiya_cap_rule_Lot053"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_054",
            "exempt_direct_d2c_reefertrunkline",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            118,
            5,
            1.9,
            95.4,
            "MandiFeeCessCalc_ReeferTrunkLine_exempt_direct_d2c_Lot054"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_055",
            "state_tax_matrix_hyperlocaldarkstore",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            161,
            1,
            2.05,
            91.6,
            "MandiFeeCessCalc_HyperlocalDarkStore_state_tax_matrix_Lot055"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_056",
            "apmc_market_1pct_horecakitchensupply",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            214,
            2,
            1.0,
            87.1,
            "MandiFeeCessCalc_HorecaKitchenSupply_apmc_market_1pct_Lot056"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_057",
            "apf_rural_cess_mandispotauction",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            220,
            3,
            1.15,
            82.6,
            "MandiFeeCessCalc_MandiSpotAuction_apf_rural_cess_Lot057"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_058",
            "arhatiya_cap_rule_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            33,
            4,
            1.3,
            94.4,
            "MandiFeeCessCalc_PulpProcessingDiv_arhatiya_cap_rule_Lot058"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_059",
            "exempt_direct_d2c_villagecollection",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            51,
            5,
            1.45,
            91.6,
            "MandiFeeCessCalc_VillageCollection_exempt_direct_d2c_Lot059"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_060",
            "state_tax_matrix_hydrocoolingbay",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            79,
            1,
            1.6,
            95.4,
            "MandiFeeCessCalc_HydroCoolingBay_state_tax_matrix_Lot060"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_061",
            "apmc_market_1pct_controlledatmos",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            122,
            2,
            1.75,
            91.6,
            "MandiFeeCessCalc_ControlledAtmos_apmc_market_1pct_Lot061"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_062",
            "apf_rural_cess_citycrossdock",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            175,
            3,
            1.9,
            87.1,
            "MandiFeeCessCalc_CityCrossDock_apf_rural_cess_Lot062"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_063",
            "arhatiya_cap_rule_kiranamorningdrop",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            238,
            4,
            2.05,
            82.6,
            "MandiFeeCessCalc_KiranaMorningDrop_arhatiya_cap_rule_Lot063"
        ));
        return rows;
    }

    private static List<MandiFeeCessCalcControlSpec> loadDarkStoreStageSpecs() {
        List<MandiFeeCessCalcControlSpec> rows = new ArrayList<>(22);
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_064",
            "exempt_direct_d2c_controlledatmos",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "BasmatiPaddy_MandiFeeCessCalc",
            66,
            5,
            1.0,
            92.8,
            "MandiFeeCessCalc_ControlledAtmos_exempt_direct_d2c_Lot064"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_065",
            "state_tax_matrix_citycrossdock",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "ExoticBerries_MandiFeeCessCalc",
            94,
            1,
            1.15,
            89.4,
            "MandiFeeCessCalc_CityCrossDock_state_tax_matrix_Lot065"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_066",
            "apmc_market_1pct_kiranamorningdrop",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "TableGrapes_MandiFeeCessCalc",
            137,
            2,
            1.3,
            92.8,
            "MandiFeeCessCalc_KiranaMorningDrop_apmc_market_1pct_Lot066"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_067",
            "apf_rural_cess_directharvestbox",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "HighOilGroundnut_MandiFeeCessCalc",
            190,
            3,
            1.45,
            88.3,
            "MandiFeeCessCalc_DirectHarvestBox_apf_rural_cess_Lot067"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_068",
            "arhatiya_cap_rule_exportphytolane",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "LeafyGreens_MandiFeeCessCalc",
            253,
            4,
            1.6,
            83.8,
            "MandiFeeCessCalc_ExportPhytoLane_arhatiya_cap_rule_Lot068"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_069",
            "exempt_direct_d2c_foodbankrecovery",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "BasmatiPaddy_MandiFeeCessCalc",
            66,
            5,
            1.75,
            95.6,
            "MandiFeeCessCalc_FoodBankRecovery_exempt_direct_d2c_Lot069"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_070",
            "state_tax_matrix_fpoaggregation",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "ExoticBerries_MandiFeeCessCalc",
            84,
            1,
            1.9,
            92.8,
            "MandiFeeCessCalc_FpoAggregation_state_tax_matrix_Lot070"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_071",
            "apmc_market_1pct_packhouseline",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "TableGrapes_MandiFeeCessCalc",
            112,
            2,
            2.05,
            89.4,
            "MandiFeeCessCalc_PackhouseLine_apmc_market_1pct_Lot071"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_072",
            "apf_rural_cess_reefertrunkline",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "HighOilGroundnut_MandiFeeCessCalc",
            155,
            3,
            1.0,
            92.8,
            "MandiFeeCessCalc_ReeferTrunkLine_apf_rural_cess_Lot072"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_073",
            "arhatiya_cap_rule_hyperlocaldarkstore",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "LeafyGreens_MandiFeeCessCalc",
            208,
            4,
            1.15,
            88.3,
            "MandiFeeCessCalc_HyperlocalDarkStore_arhatiya_cap_rule_Lot073"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_074",
            "exempt_direct_d2c_horecakitchensupply",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "BasmatiPaddy_MandiFeeCessCalc",
            271,
            5,
            1.3,
            83.8,
            "MandiFeeCessCalc_HorecaKitchenSupply_exempt_direct_d2c_Lot074"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_075",
            "state_tax_matrix_mandispotauction",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "ExoticBerries_MandiFeeCessCalc",
            84,
            1,
            1.45,
            95.6,
            "MandiFeeCessCalc_MandiSpotAuction_state_tax_matrix_Lot075"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_076",
            "apmc_market_1pct_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "TableGrapes_MandiFeeCessCalc",
            45,
            2,
            1.6,
            92.8,
            "MandiFeeCessCalc_PulpProcessingDiv_apmc_market_1pct_Lot076"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_077",
            "apf_rural_cess_villagecollection",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "HighOilGroundnut_MandiFeeCessCalc",
            73,
            3,
            1.75,
            89.4,
            "MandiFeeCessCalc_VillageCollection_apf_rural_cess_Lot077"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_078",
            "arhatiya_cap_rule_hydrocoolingbay",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "LeafyGreens_MandiFeeCessCalc",
            116,
            4,
            1.9,
            92.8,
            "MandiFeeCessCalc_HydroCoolingBay_arhatiya_cap_rule_Lot078"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_079",
            "exempt_direct_d2c_controlledatmos",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "BasmatiPaddy_MandiFeeCessCalc",
            169,
            5,
            2.05,
            88.3,
            "MandiFeeCessCalc_ControlledAtmos_exempt_direct_d2c_Lot079"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_080",
            "state_tax_matrix_citycrossdock",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "ExoticBerries_MandiFeeCessCalc",
            232,
            1,
            1.0,
            83.8,
            "MandiFeeCessCalc_CityCrossDock_state_tax_matrix_Lot080"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_081",
            "apmc_market_1pct_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "TableGrapes_MandiFeeCessCalc",
            45,
            2,
            1.15,
            95.6,
            "MandiFeeCessCalc_KiranaMorningDrop_apmc_market_1pct_Lot081"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_082",
            "apf_rural_cess_directharvestbox",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "HighOilGroundnut_MandiFeeCessCalc",
            63,
            3,
            1.3,
            92.8,
            "MandiFeeCessCalc_DirectHarvestBox_apf_rural_cess_Lot082"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_083",
            "arhatiya_cap_rule_exportphytolane",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "LeafyGreens_MandiFeeCessCalc",
            91,
            4,
            1.45,
            89.4,
            "MandiFeeCessCalc_ExportPhytoLane_arhatiya_cap_rule_Lot083"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_084",
            "exempt_direct_d2c_foodbankrecovery",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "BasmatiPaddy_MandiFeeCessCalc",
            134,
            5,
            1.6,
            92.8,
            "MandiFeeCessCalc_FoodBankRecovery_exempt_direct_d2c_Lot084"
        ));
        return rows;
    }

    private static List<MandiFeeCessCalcControlSpec> loadSettlementStageSpecs() {
        List<MandiFeeCessCalcControlSpec> rows = new ArrayList<>(22);
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_085",
            "state_tax_matrix_directharvestbox",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            247,
            1,
            1.75,
            85.0,
            "MandiFeeCessCalc_DirectHarvestBox_state_tax_matrix_Lot085"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_086",
            "apmc_market_1pct_exportphytolane",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            60,
            2,
            1.9,
            96.8,
            "MandiFeeCessCalc_ExportPhytoLane_apmc_market_1pct_Lot086"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_087",
            "apf_rural_cess_foodbankrecovery",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            78,
            3,
            2.05,
            94.0,
            "MandiFeeCessCalc_FoodBankRecovery_apf_rural_cess_Lot087"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_088",
            "arhatiya_cap_rule_fpoaggregation",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            106,
            4,
            1.0,
            90.6,
            "MandiFeeCessCalc_FpoAggregation_arhatiya_cap_rule_Lot088"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_089",
            "exempt_direct_d2c_packhouseline",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            149,
            5,
            1.15,
            86.8,
            "MandiFeeCessCalc_PackhouseLine_exempt_direct_d2c_Lot089"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_090",
            "state_tax_matrix_reefertrunkline",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            202,
            1,
            1.3,
            89.5,
            "MandiFeeCessCalc_ReeferTrunkLine_state_tax_matrix_Lot090"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_091",
            "apmc_market_1pct_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            265,
            2,
            1.45,
            85.0,
            "MandiFeeCessCalc_HyperlocalDarkStore_apmc_market_1pct_Lot091"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_092",
            "apf_rural_cess_horecakitchensupply",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            78,
            3,
            1.6,
            96.8,
            "MandiFeeCessCalc_HorecaKitchenSupply_apf_rural_cess_Lot092"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_093",
            "arhatiya_cap_rule_mandispotauction",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            96,
            4,
            1.75,
            94.0,
            "MandiFeeCessCalc_MandiSpotAuction_arhatiya_cap_rule_Lot093"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_094",
            "exempt_direct_d2c_pulpprocessingdiv",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            124,
            5,
            1.9,
            90.6,
            "MandiFeeCessCalc_PulpProcessingDiv_exempt_direct_d2c_Lot094"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_095",
            "state_tax_matrix_villagecollection",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            110,
            1,
            2.05,
            86.8,
            "MandiFeeCessCalc_VillageCollection_state_tax_matrix_Lot095"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_096",
            "apmc_market_1pct_hydrocoolingbay",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            163,
            2,
            1.0,
            89.5,
            "MandiFeeCessCalc_HydroCoolingBay_apmc_market_1pct_Lot096"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_097",
            "apf_rural_cess_controlledatmos",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            226,
            3,
            1.15,
            85.0,
            "MandiFeeCessCalc_ControlledAtmos_apf_rural_cess_Lot097"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_098",
            "arhatiya_cap_rule_citycrossdock",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            39,
            4,
            1.3,
            96.8,
            "MandiFeeCessCalc_CityCrossDock_arhatiya_cap_rule_Lot098"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_099",
            "exempt_direct_d2c_kiranamorningdrop",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            57,
            5,
            1.45,
            94.0,
            "MandiFeeCessCalc_KiranaMorningDrop_exempt_direct_d2c_Lot099"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_100",
            "state_tax_matrix_directharvestbox",
            "UPI_T1_SETTLE_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            85,
            1,
            1.6,
            90.6,
            "MandiFeeCessCalc_DirectHarvestBox_state_tax_matrix_Lot100"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apmc_market_1pct_101",
            "apmc_market_1pct_exportphytolane",
            "IOT_LORA_POLL_MANDIFEECESSCALC",
            "SpiceCardamom_MandiFeeCessCalc",
            128,
            2,
            1.75,
            86.8,
            "MandiFeeCessCalc_ExportPhytoLane_apmc_market_1pct_Lot101"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_apf_rural_cess_102",
            "apf_rural_cess_foodbankrecovery",
            "VRP_MILK_RUN_MANDIFEECESSCALC",
            "CitrusOrchards_MandiFeeCessCalc",
            181,
            3,
            1.9,
            89.5,
            "MandiFeeCessCalc_FoodBankRecovery_apf_rural_cess_Lot102"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_arhatiya_cap_rule_103",
            "arhatiya_cap_rule_fpoaggregation",
            "COA_MRL_ASSAY_MANDIFEECESSCALC",
            "A2DairyColdChain_MandiFeeCessCalc",
            244,
            4,
            2.05,
            85.0,
            "MandiFeeCessCalc_FpoAggregation_arhatiya_cap_rule_Lot103"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_exempt_direct_d2c_104",
            "exempt_direct_d2c_packhouseline",
            "COLD_CHAIN_2_4C_MANDIFEECESSCALC",
            "SolanaceousVeg_MandiFeeCessCalc",
            57,
            5,
            1.0,
            96.8,
            "MandiFeeCessCalc_PackhouseLine_exempt_direct_d2c_Lot104"
        ));
        rows.add(new MandiFeeCessCalcControlSpec(
            "ac_mandi_fee_cess_calc_state_tax_matrix_105",
            "state_tax_matrix_reefertrunkline",
            "FEFO_LOT_LOCK_MANDIFEECESSCALC",
            "DurumWheat_MandiFeeCessCalc",
            75,
            1,
            1.15,
            94.0,
            "MandiFeeCessCalc_ReeferTrunkLine_state_tax_matrix_Lot105"
        ));
        return rows;
    }

    public double computeMandiFeeCessCalcApmcMarket1pctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MandiFeeCessCalc.apmc_market_1pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMandiFeeCessCalcApfRuralCessYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MandiFeeCessCalc.apf_rural_cess");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMandiFeeCessCalcArhatiyaCapRuleYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MandiFeeCessCalc.arhatiya_cap_rule");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMandiFeeCessCalcExemptDirectD2cYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MandiFeeCessCalc.exempt_direct_d2c");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMandiFeeCessCalcStateTaxMatrixYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MandiFeeCessCalc.state_tax_matrix");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
