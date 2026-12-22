package com.agriconnect.supplychain.parametricrisk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HeatwaveYieldCoverChainEngine {

    public record HeatwaveYieldCoverControlSpec(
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

    public record HeatwaveYieldCoverComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<HeatwaveYieldCoverControlSpec> exceptionsFound
    ) {}

    private final Map<String, HeatwaveYieldCoverControlSpec> specLedger = new LinkedHashMap<>();

    public HeatwaveYieldCoverChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<HeatwaveYieldCoverControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public HeatwaveYieldCoverComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<HeatwaveYieldCoverControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new HeatwaveYieldCoverComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<HeatwaveYieldCoverControlSpec> loadHarvestStageSpecs() {
        List<HeatwaveYieldCoverControlSpec> rows = new ArrayList<>(22);
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_001",
            "max_42c_3days_fpoaggregation",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            48,
            2,
            1.15,
            96.4,
            "HeatwaveYieldCover_FpoAggregation_max_42c_3days_Lot001"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_002",
            "flower_drop_phase_packhouseline",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            76,
            3,
            1.3,
            93.0,
            "HeatwaveYieldCover_PackhouseLine_flower_drop_phase_Lot002"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_003",
            "sum_insured_acre_reefertrunkline",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            119,
            4,
            1.45,
            89.2,
            "HeatwaveYieldCover_ReeferTrunkLine_sum_insured_acre_Lot003"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_004",
            "basis_risk_adjust_hyperlocaldarkstore",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            172,
            5,
            1.6,
            84.7,
            "HeatwaveYieldCover_HyperlocalDarkStore_basis_risk_adjust_Lot004"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_005",
            "direct_dbt_payout_horecakitchensupply",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            235,
            1,
            1.75,
            80.2,
            "HeatwaveYieldCover_HorecaKitchenSupply_direct_dbt_payout_Lot005"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_006",
            "max_42c_3days_mandispotauction",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            48,
            2,
            1.9,
            97.0,
            "HeatwaveYieldCover_MandiSpotAuction_max_42c_3days_Lot006"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_007",
            "flower_drop_phase_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            66,
            3,
            2.05,
            96.4,
            "HeatwaveYieldCover_PulpProcessingDiv_flower_drop_phase_Lot007"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_008",
            "sum_insured_acre_villagecollection",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            94,
            4,
            1.0,
            93.0,
            "HeatwaveYieldCover_VillageCollection_sum_insured_acre_Lot008"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_009",
            "basis_risk_adjust_hydrocoolingbay",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            137,
            5,
            1.15,
            89.2,
            "HeatwaveYieldCover_HydroCoolingBay_basis_risk_adjust_Lot009"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_010",
            "direct_dbt_payout_controlledatmos",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            190,
            1,
            1.3,
            84.7,
            "HeatwaveYieldCover_ControlledAtmos_direct_dbt_payout_Lot010"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_011",
            "max_42c_3days_citycrossdock",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            253,
            2,
            1.45,
            80.2,
            "HeatwaveYieldCover_CityCrossDock_max_42c_3days_Lot011"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_012",
            "flower_drop_phase_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            66,
            3,
            1.6,
            97.0,
            "HeatwaveYieldCover_KiranaMorningDrop_flower_drop_phase_Lot012"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_013",
            "sum_insured_acre_directharvestbox",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            84,
            4,
            1.75,
            96.4,
            "HeatwaveYieldCover_DirectHarvestBox_sum_insured_acre_Lot013"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_014",
            "basis_risk_adjust_exportphytolane",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            112,
            5,
            1.9,
            93.0,
            "HeatwaveYieldCover_ExportPhytoLane_basis_risk_adjust_Lot014"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_015",
            "direct_dbt_payout_foodbankrecovery",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            155,
            1,
            2.05,
            89.2,
            "HeatwaveYieldCover_FoodBankRecovery_direct_dbt_payout_Lot015"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_016",
            "max_42c_3days_fpoaggregation",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            208,
            2,
            1.0,
            84.7,
            "HeatwaveYieldCover_FpoAggregation_max_42c_3days_Lot016"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_017",
            "flower_drop_phase_packhouseline",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            271,
            3,
            1.15,
            80.2,
            "HeatwaveYieldCover_PackhouseLine_flower_drop_phase_Lot017"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_018",
            "sum_insured_acre_reefertrunkline",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            84,
            4,
            1.3,
            97.0,
            "HeatwaveYieldCover_ReeferTrunkLine_sum_insured_acre_Lot018"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_019",
            "basis_risk_adjust_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            45,
            5,
            1.45,
            96.4,
            "HeatwaveYieldCover_HyperlocalDarkStore_basis_risk_adjust_Lot019"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_020",
            "direct_dbt_payout_horecakitchensupply",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            73,
            1,
            1.6,
            93.0,
            "HeatwaveYieldCover_HorecaKitchenSupply_direct_dbt_payout_Lot020"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_021",
            "max_42c_3days_mandispotauction",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            116,
            2,
            1.75,
            89.2,
            "HeatwaveYieldCover_MandiSpotAuction_max_42c_3days_Lot021"
        ));
        return rows;
    }

    private static List<HeatwaveYieldCoverControlSpec> loadSortingStageSpecs() {
        List<HeatwaveYieldCoverControlSpec> rows = new ArrayList<>(22);
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_022",
            "flower_drop_phase_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "TableGrapes_HeatwaveYieldCover",
            229,
            3,
            1.9,
            81.4,
            "HeatwaveYieldCover_HyperlocalDarkStore_flower_drop_phase_Lot022"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_023",
            "sum_insured_acre_horecakitchensupply",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "HighOilGroundnut_HeatwaveYieldCover",
            42,
            4,
            2.05,
            93.2,
            "HeatwaveYieldCover_HorecaKitchenSupply_sum_insured_acre_Lot023"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_024",
            "basis_risk_adjust_mandispotauction",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "LeafyGreens_HeatwaveYieldCover",
            60,
            5,
            1.0,
            97.0,
            "HeatwaveYieldCover_MandiSpotAuction_basis_risk_adjust_Lot024"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_025",
            "direct_dbt_payout_pulpprocessingdiv",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "BasmatiPaddy_HeatwaveYieldCover",
            88,
            1,
            1.15,
            94.2,
            "HeatwaveYieldCover_PulpProcessingDiv_direct_dbt_payout_Lot025"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_026",
            "max_42c_3days_villagecollection",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "ExoticBerries_HeatwaveYieldCover",
            131,
            2,
            1.3,
            90.4,
            "HeatwaveYieldCover_VillageCollection_max_42c_3days_Lot026"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_027",
            "flower_drop_phase_hydrocoolingbay",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "TableGrapes_HeatwaveYieldCover",
            184,
            3,
            1.45,
            85.9,
            "HeatwaveYieldCover_HydroCoolingBay_flower_drop_phase_Lot027"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_028",
            "sum_insured_acre_controlledatmos",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "HighOilGroundnut_HeatwaveYieldCover",
            247,
            4,
            1.6,
            81.4,
            "HeatwaveYieldCover_ControlledAtmos_sum_insured_acre_Lot028"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_029",
            "basis_risk_adjust_citycrossdock",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "LeafyGreens_HeatwaveYieldCover",
            60,
            5,
            1.75,
            93.2,
            "HeatwaveYieldCover_CityCrossDock_basis_risk_adjust_Lot029"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_030",
            "direct_dbt_payout_kiranamorningdrop",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "BasmatiPaddy_HeatwaveYieldCover",
            78,
            1,
            1.9,
            97.0,
            "HeatwaveYieldCover_KiranaMorningDrop_direct_dbt_payout_Lot030"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_031",
            "max_42c_3days_directharvestbox",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "ExoticBerries_HeatwaveYieldCover",
            106,
            2,
            2.05,
            94.2,
            "HeatwaveYieldCover_DirectHarvestBox_max_42c_3days_Lot031"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_032",
            "flower_drop_phase_exportphytolane",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "TableGrapes_HeatwaveYieldCover",
            149,
            3,
            1.0,
            90.4,
            "HeatwaveYieldCover_ExportPhytoLane_flower_drop_phase_Lot032"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_033",
            "sum_insured_acre_foodbankrecovery",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "HighOilGroundnut_HeatwaveYieldCover",
            202,
            4,
            1.15,
            85.9,
            "HeatwaveYieldCover_FoodBankRecovery_sum_insured_acre_Lot033"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_034",
            "basis_risk_adjust_fpoaggregation",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "LeafyGreens_HeatwaveYieldCover",
            265,
            5,
            1.3,
            81.4,
            "HeatwaveYieldCover_FpoAggregation_basis_risk_adjust_Lot034"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_035",
            "direct_dbt_payout_packhouseline",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "BasmatiPaddy_HeatwaveYieldCover",
            78,
            1,
            1.45,
            93.2,
            "HeatwaveYieldCover_PackhouseLine_direct_dbt_payout_Lot035"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_036",
            "max_42c_3days_reefertrunkline",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "ExoticBerries_HeatwaveYieldCover",
            96,
            2,
            1.6,
            97.0,
            "HeatwaveYieldCover_ReeferTrunkLine_max_42c_3days_Lot036"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_037",
            "flower_drop_phase_hyperlocaldarkstore",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "TableGrapes_HeatwaveYieldCover",
            124,
            3,
            1.75,
            94.2,
            "HeatwaveYieldCover_HyperlocalDarkStore_flower_drop_phase_Lot037"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_038",
            "sum_insured_acre_horecakitchensupply",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "HighOilGroundnut_HeatwaveYieldCover",
            110,
            4,
            1.9,
            90.4,
            "HeatwaveYieldCover_HorecaKitchenSupply_sum_insured_acre_Lot038"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_039",
            "basis_risk_adjust_mandispotauction",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "LeafyGreens_HeatwaveYieldCover",
            163,
            5,
            2.05,
            85.9,
            "HeatwaveYieldCover_MandiSpotAuction_basis_risk_adjust_Lot039"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_040",
            "direct_dbt_payout_pulpprocessingdiv",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "BasmatiPaddy_HeatwaveYieldCover",
            226,
            1,
            1.0,
            81.4,
            "HeatwaveYieldCover_PulpProcessingDiv_direct_dbt_payout_Lot040"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_041",
            "max_42c_3days_villagecollection",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "ExoticBerries_HeatwaveYieldCover",
            39,
            2,
            1.15,
            93.2,
            "HeatwaveYieldCover_VillageCollection_max_42c_3days_Lot041"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_042",
            "flower_drop_phase_hydrocoolingbay",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "TableGrapes_HeatwaveYieldCover",
            57,
            3,
            1.3,
            97.0,
            "HeatwaveYieldCover_HydroCoolingBay_flower_drop_phase_Lot042"
        ));
        return rows;
    }

    private static List<HeatwaveYieldCoverControlSpec> loadColdTransitStageSpecs() {
        List<HeatwaveYieldCoverControlSpec> rows = new ArrayList<>(22);
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_043",
            "sum_insured_acre_pulpprocessingdiv",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            125,
            4,
            1.45,
            91.6,
            "HeatwaveYieldCover_PulpProcessingDiv_sum_insured_acre_Lot043"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_044",
            "basis_risk_adjust_villagecollection",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            178,
            5,
            1.6,
            87.1,
            "HeatwaveYieldCover_VillageCollection_basis_risk_adjust_Lot044"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_045",
            "direct_dbt_payout_hydrocoolingbay",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            241,
            1,
            1.75,
            82.6,
            "HeatwaveYieldCover_HydroCoolingBay_direct_dbt_payout_Lot045"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_046",
            "max_42c_3days_controlledatmos",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            54,
            2,
            1.9,
            94.4,
            "HeatwaveYieldCover_ControlledAtmos_max_42c_3days_Lot046"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_047",
            "flower_drop_phase_citycrossdock",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            72,
            3,
            2.05,
            91.6,
            "HeatwaveYieldCover_CityCrossDock_flower_drop_phase_Lot047"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_048",
            "sum_insured_acre_kiranamorningdrop",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            100,
            4,
            1.0,
            95.4,
            "HeatwaveYieldCover_KiranaMorningDrop_sum_insured_acre_Lot048"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_049",
            "basis_risk_adjust_directharvestbox",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            143,
            5,
            1.15,
            91.6,
            "HeatwaveYieldCover_DirectHarvestBox_basis_risk_adjust_Lot049"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_050",
            "direct_dbt_payout_exportphytolane",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            196,
            1,
            1.3,
            87.1,
            "HeatwaveYieldCover_ExportPhytoLane_direct_dbt_payout_Lot050"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_051",
            "max_42c_3days_foodbankrecovery",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            259,
            2,
            1.45,
            82.6,
            "HeatwaveYieldCover_FoodBankRecovery_max_42c_3days_Lot051"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_052",
            "flower_drop_phase_fpoaggregation",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            72,
            3,
            1.6,
            94.4,
            "HeatwaveYieldCover_FpoAggregation_flower_drop_phase_Lot052"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_053",
            "sum_insured_acre_packhouseline",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            90,
            4,
            1.75,
            91.6,
            "HeatwaveYieldCover_PackhouseLine_sum_insured_acre_Lot053"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_054",
            "basis_risk_adjust_reefertrunkline",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            118,
            5,
            1.9,
            95.4,
            "HeatwaveYieldCover_ReeferTrunkLine_basis_risk_adjust_Lot054"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_055",
            "direct_dbt_payout_hyperlocaldarkstore",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            161,
            1,
            2.05,
            91.6,
            "HeatwaveYieldCover_HyperlocalDarkStore_direct_dbt_payout_Lot055"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_056",
            "max_42c_3days_horecakitchensupply",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            214,
            2,
            1.0,
            87.1,
            "HeatwaveYieldCover_HorecaKitchenSupply_max_42c_3days_Lot056"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_057",
            "flower_drop_phase_mandispotauction",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            220,
            3,
            1.15,
            82.6,
            "HeatwaveYieldCover_MandiSpotAuction_flower_drop_phase_Lot057"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_058",
            "sum_insured_acre_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            33,
            4,
            1.3,
            94.4,
            "HeatwaveYieldCover_PulpProcessingDiv_sum_insured_acre_Lot058"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_059",
            "basis_risk_adjust_villagecollection",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            51,
            5,
            1.45,
            91.6,
            "HeatwaveYieldCover_VillageCollection_basis_risk_adjust_Lot059"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_060",
            "direct_dbt_payout_hydrocoolingbay",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            79,
            1,
            1.6,
            95.4,
            "HeatwaveYieldCover_HydroCoolingBay_direct_dbt_payout_Lot060"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_061",
            "max_42c_3days_controlledatmos",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            122,
            2,
            1.75,
            91.6,
            "HeatwaveYieldCover_ControlledAtmos_max_42c_3days_Lot061"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_062",
            "flower_drop_phase_citycrossdock",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            175,
            3,
            1.9,
            87.1,
            "HeatwaveYieldCover_CityCrossDock_flower_drop_phase_Lot062"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_063",
            "sum_insured_acre_kiranamorningdrop",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            238,
            4,
            2.05,
            82.6,
            "HeatwaveYieldCover_KiranaMorningDrop_sum_insured_acre_Lot063"
        ));
        return rows;
    }

    private static List<HeatwaveYieldCoverControlSpec> loadDarkStoreStageSpecs() {
        List<HeatwaveYieldCoverControlSpec> rows = new ArrayList<>(22);
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_064",
            "basis_risk_adjust_controlledatmos",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "BasmatiPaddy_HeatwaveYieldCover",
            66,
            5,
            1.0,
            92.8,
            "HeatwaveYieldCover_ControlledAtmos_basis_risk_adjust_Lot064"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_065",
            "direct_dbt_payout_citycrossdock",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "ExoticBerries_HeatwaveYieldCover",
            94,
            1,
            1.15,
            89.4,
            "HeatwaveYieldCover_CityCrossDock_direct_dbt_payout_Lot065"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_066",
            "max_42c_3days_kiranamorningdrop",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "TableGrapes_HeatwaveYieldCover",
            137,
            2,
            1.3,
            92.8,
            "HeatwaveYieldCover_KiranaMorningDrop_max_42c_3days_Lot066"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_067",
            "flower_drop_phase_directharvestbox",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "HighOilGroundnut_HeatwaveYieldCover",
            190,
            3,
            1.45,
            88.3,
            "HeatwaveYieldCover_DirectHarvestBox_flower_drop_phase_Lot067"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_068",
            "sum_insured_acre_exportphytolane",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "LeafyGreens_HeatwaveYieldCover",
            253,
            4,
            1.6,
            83.8,
            "HeatwaveYieldCover_ExportPhytoLane_sum_insured_acre_Lot068"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_069",
            "basis_risk_adjust_foodbankrecovery",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "BasmatiPaddy_HeatwaveYieldCover",
            66,
            5,
            1.75,
            95.6,
            "HeatwaveYieldCover_FoodBankRecovery_basis_risk_adjust_Lot069"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_070",
            "direct_dbt_payout_fpoaggregation",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "ExoticBerries_HeatwaveYieldCover",
            84,
            1,
            1.9,
            92.8,
            "HeatwaveYieldCover_FpoAggregation_direct_dbt_payout_Lot070"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_071",
            "max_42c_3days_packhouseline",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "TableGrapes_HeatwaveYieldCover",
            112,
            2,
            2.05,
            89.4,
            "HeatwaveYieldCover_PackhouseLine_max_42c_3days_Lot071"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_072",
            "flower_drop_phase_reefertrunkline",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "HighOilGroundnut_HeatwaveYieldCover",
            155,
            3,
            1.0,
            92.8,
            "HeatwaveYieldCover_ReeferTrunkLine_flower_drop_phase_Lot072"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_073",
            "sum_insured_acre_hyperlocaldarkstore",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "LeafyGreens_HeatwaveYieldCover",
            208,
            4,
            1.15,
            88.3,
            "HeatwaveYieldCover_HyperlocalDarkStore_sum_insured_acre_Lot073"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_074",
            "basis_risk_adjust_horecakitchensupply",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "BasmatiPaddy_HeatwaveYieldCover",
            271,
            5,
            1.3,
            83.8,
            "HeatwaveYieldCover_HorecaKitchenSupply_basis_risk_adjust_Lot074"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_075",
            "direct_dbt_payout_mandispotauction",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "ExoticBerries_HeatwaveYieldCover",
            84,
            1,
            1.45,
            95.6,
            "HeatwaveYieldCover_MandiSpotAuction_direct_dbt_payout_Lot075"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_076",
            "max_42c_3days_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "TableGrapes_HeatwaveYieldCover",
            45,
            2,
            1.6,
            92.8,
            "HeatwaveYieldCover_PulpProcessingDiv_max_42c_3days_Lot076"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_077",
            "flower_drop_phase_villagecollection",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "HighOilGroundnut_HeatwaveYieldCover",
            73,
            3,
            1.75,
            89.4,
            "HeatwaveYieldCover_VillageCollection_flower_drop_phase_Lot077"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_078",
            "sum_insured_acre_hydrocoolingbay",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "LeafyGreens_HeatwaveYieldCover",
            116,
            4,
            1.9,
            92.8,
            "HeatwaveYieldCover_HydroCoolingBay_sum_insured_acre_Lot078"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_079",
            "basis_risk_adjust_controlledatmos",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "BasmatiPaddy_HeatwaveYieldCover",
            169,
            5,
            2.05,
            88.3,
            "HeatwaveYieldCover_ControlledAtmos_basis_risk_adjust_Lot079"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_080",
            "direct_dbt_payout_citycrossdock",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "ExoticBerries_HeatwaveYieldCover",
            232,
            1,
            1.0,
            83.8,
            "HeatwaveYieldCover_CityCrossDock_direct_dbt_payout_Lot080"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_081",
            "max_42c_3days_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "TableGrapes_HeatwaveYieldCover",
            45,
            2,
            1.15,
            95.6,
            "HeatwaveYieldCover_KiranaMorningDrop_max_42c_3days_Lot081"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_082",
            "flower_drop_phase_directharvestbox",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "HighOilGroundnut_HeatwaveYieldCover",
            63,
            3,
            1.3,
            92.8,
            "HeatwaveYieldCover_DirectHarvestBox_flower_drop_phase_Lot082"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_083",
            "sum_insured_acre_exportphytolane",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "LeafyGreens_HeatwaveYieldCover",
            91,
            4,
            1.45,
            89.4,
            "HeatwaveYieldCover_ExportPhytoLane_sum_insured_acre_Lot083"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_084",
            "basis_risk_adjust_foodbankrecovery",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "BasmatiPaddy_HeatwaveYieldCover",
            134,
            5,
            1.6,
            92.8,
            "HeatwaveYieldCover_FoodBankRecovery_basis_risk_adjust_Lot084"
        ));
        return rows;
    }

    private static List<HeatwaveYieldCoverControlSpec> loadSettlementStageSpecs() {
        List<HeatwaveYieldCoverControlSpec> rows = new ArrayList<>(22);
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_085",
            "direct_dbt_payout_directharvestbox",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            247,
            1,
            1.75,
            85.0,
            "HeatwaveYieldCover_DirectHarvestBox_direct_dbt_payout_Lot085"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_086",
            "max_42c_3days_exportphytolane",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            60,
            2,
            1.9,
            96.8,
            "HeatwaveYieldCover_ExportPhytoLane_max_42c_3days_Lot086"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_087",
            "flower_drop_phase_foodbankrecovery",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            78,
            3,
            2.05,
            94.0,
            "HeatwaveYieldCover_FoodBankRecovery_flower_drop_phase_Lot087"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_088",
            "sum_insured_acre_fpoaggregation",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            106,
            4,
            1.0,
            90.6,
            "HeatwaveYieldCover_FpoAggregation_sum_insured_acre_Lot088"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_089",
            "basis_risk_adjust_packhouseline",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            149,
            5,
            1.15,
            86.8,
            "HeatwaveYieldCover_PackhouseLine_basis_risk_adjust_Lot089"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_090",
            "direct_dbt_payout_reefertrunkline",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            202,
            1,
            1.3,
            89.5,
            "HeatwaveYieldCover_ReeferTrunkLine_direct_dbt_payout_Lot090"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_091",
            "max_42c_3days_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            265,
            2,
            1.45,
            85.0,
            "HeatwaveYieldCover_HyperlocalDarkStore_max_42c_3days_Lot091"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_092",
            "flower_drop_phase_horecakitchensupply",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            78,
            3,
            1.6,
            96.8,
            "HeatwaveYieldCover_HorecaKitchenSupply_flower_drop_phase_Lot092"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_093",
            "sum_insured_acre_mandispotauction",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            96,
            4,
            1.75,
            94.0,
            "HeatwaveYieldCover_MandiSpotAuction_sum_insured_acre_Lot093"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_094",
            "basis_risk_adjust_pulpprocessingdiv",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            124,
            5,
            1.9,
            90.6,
            "HeatwaveYieldCover_PulpProcessingDiv_basis_risk_adjust_Lot094"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_095",
            "direct_dbt_payout_villagecollection",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            110,
            1,
            2.05,
            86.8,
            "HeatwaveYieldCover_VillageCollection_direct_dbt_payout_Lot095"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_096",
            "max_42c_3days_hydrocoolingbay",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            163,
            2,
            1.0,
            89.5,
            "HeatwaveYieldCover_HydroCoolingBay_max_42c_3days_Lot096"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_097",
            "flower_drop_phase_controlledatmos",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            226,
            3,
            1.15,
            85.0,
            "HeatwaveYieldCover_ControlledAtmos_flower_drop_phase_Lot097"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_098",
            "sum_insured_acre_citycrossdock",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            39,
            4,
            1.3,
            96.8,
            "HeatwaveYieldCover_CityCrossDock_sum_insured_acre_Lot098"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_099",
            "basis_risk_adjust_kiranamorningdrop",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            57,
            5,
            1.45,
            94.0,
            "HeatwaveYieldCover_KiranaMorningDrop_basis_risk_adjust_Lot099"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_100",
            "direct_dbt_payout_directharvestbox",
            "UPI_T1_SETTLE_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            85,
            1,
            1.6,
            90.6,
            "HeatwaveYieldCover_DirectHarvestBox_direct_dbt_payout_Lot100"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_max_42c_3days_101",
            "max_42c_3days_exportphytolane",
            "IOT_LORA_POLL_HEATWAVEYIELDCOVER",
            "SpiceCardamom_HeatwaveYieldCover",
            128,
            2,
            1.75,
            86.8,
            "HeatwaveYieldCover_ExportPhytoLane_max_42c_3days_Lot101"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_flower_drop_phase_102",
            "flower_drop_phase_foodbankrecovery",
            "VRP_MILK_RUN_HEATWAVEYIELDCOVER",
            "CitrusOrchards_HeatwaveYieldCover",
            181,
            3,
            1.9,
            89.5,
            "HeatwaveYieldCover_FoodBankRecovery_flower_drop_phase_Lot102"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_sum_insured_acre_103",
            "sum_insured_acre_fpoaggregation",
            "COA_MRL_ASSAY_HEATWAVEYIELDCOVER",
            "A2DairyColdChain_HeatwaveYieldCover",
            244,
            4,
            2.05,
            85.0,
            "HeatwaveYieldCover_FpoAggregation_sum_insured_acre_Lot103"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_basis_risk_adjust_104",
            "basis_risk_adjust_packhouseline",
            "COLD_CHAIN_2_4C_HEATWAVEYIELDCOVER",
            "SolanaceousVeg_HeatwaveYieldCover",
            57,
            5,
            1.0,
            96.8,
            "HeatwaveYieldCover_PackhouseLine_basis_risk_adjust_Lot104"
        ));
        rows.add(new HeatwaveYieldCoverControlSpec(
            "ac_heatwave_yield_cover_direct_dbt_payout_105",
            "direct_dbt_payout_reefertrunkline",
            "FEFO_LOT_LOCK_HEATWAVEYIELDCOVER",
            "DurumWheat_HeatwaveYieldCover",
            75,
            1,
            1.15,
            94.0,
            "HeatwaveYieldCover_ReeferTrunkLine_direct_dbt_payout_Lot105"
        ));
        return rows;
    }

    public double computeHeatwaveYieldCoverMax42c3daysYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HeatwaveYieldCover.max_42c_3days");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHeatwaveYieldCoverFlowerDropPhaseYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HeatwaveYieldCover.flower_drop_phase");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHeatwaveYieldCoverSumInsuredAcreYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HeatwaveYieldCover.sum_insured_acre");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHeatwaveYieldCoverBasisRiskAdjustYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HeatwaveYieldCover.basis_risk_adjust");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHeatwaveYieldCoverDirectDbtPayoutYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HeatwaveYieldCover.direct_dbt_payout");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
