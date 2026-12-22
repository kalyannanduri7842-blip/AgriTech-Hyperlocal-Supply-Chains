package com.agriconnect.supplychain.esgcarbon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FoodMileCo2CalcChainEngine {

    public record FoodMileCo2CalcControlSpec(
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

    public record FoodMileCo2CalcComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<FoodMileCo2CalcControlSpec> exceptionsFound
    ) {}

    private final Map<String, FoodMileCo2CalcControlSpec> specLedger = new LinkedHashMap<>();

    public FoodMileCo2CalcChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<FoodMileCo2CalcControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public FoodMileCo2CalcComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<FoodMileCo2CalcControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new FoodMileCo2CalcComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<FoodMileCo2CalcControlSpec> loadHarvestStageSpecs() {
        List<FoodMileCo2CalcControlSpec> rows = new ArrayList<>(22);
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_001",
            "km_ton_diesel_ef_fpoaggregation",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            48,
            2,
            1.15,
            96.4,
            "FoodMileCo2Calc_FpoAggregation_km_ton_diesel_ef_Lot001"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_002",
            "ev_trike_zero_tail_packhouseline",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            76,
            3,
            1.3,
            93.0,
            "FoodMileCo2Calc_PackhouseLine_ev_trike_zero_tail_Lot002"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_003",
            "rail_vs_road_shift_reefertrunkline",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            119,
            4,
            1.45,
            89.2,
            "FoodMileCo2Calc_ReeferTrunkLine_rail_vs_road_shift_Lot003"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_004",
            "hyperlocal_under50_hyperlocaldarkstore",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            172,
            5,
            1.6,
            84.7,
            "FoodMileCo2Calc_HyperlocalDarkStore_hyperlocal_under50_Lot004"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_005",
            "scope3_audit_kg_horecakitchensupply",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            235,
            1,
            1.75,
            80.2,
            "FoodMileCo2Calc_HorecaKitchenSupply_scope3_audit_kg_Lot005"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_006",
            "km_ton_diesel_ef_mandispotauction",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            48,
            2,
            1.9,
            97.0,
            "FoodMileCo2Calc_MandiSpotAuction_km_ton_diesel_ef_Lot006"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_007",
            "ev_trike_zero_tail_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            66,
            3,
            2.05,
            96.4,
            "FoodMileCo2Calc_PulpProcessingDiv_ev_trike_zero_tail_Lot007"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_008",
            "rail_vs_road_shift_villagecollection",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            94,
            4,
            1.0,
            93.0,
            "FoodMileCo2Calc_VillageCollection_rail_vs_road_shift_Lot008"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_009",
            "hyperlocal_under50_hydrocoolingbay",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            137,
            5,
            1.15,
            89.2,
            "FoodMileCo2Calc_HydroCoolingBay_hyperlocal_under50_Lot009"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_010",
            "scope3_audit_kg_controlledatmos",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            190,
            1,
            1.3,
            84.7,
            "FoodMileCo2Calc_ControlledAtmos_scope3_audit_kg_Lot010"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_011",
            "km_ton_diesel_ef_citycrossdock",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            253,
            2,
            1.45,
            80.2,
            "FoodMileCo2Calc_CityCrossDock_km_ton_diesel_ef_Lot011"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_012",
            "ev_trike_zero_tail_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            66,
            3,
            1.6,
            97.0,
            "FoodMileCo2Calc_KiranaMorningDrop_ev_trike_zero_tail_Lot012"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_013",
            "rail_vs_road_shift_directharvestbox",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            84,
            4,
            1.75,
            96.4,
            "FoodMileCo2Calc_DirectHarvestBox_rail_vs_road_shift_Lot013"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_014",
            "hyperlocal_under50_exportphytolane",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            112,
            5,
            1.9,
            93.0,
            "FoodMileCo2Calc_ExportPhytoLane_hyperlocal_under50_Lot014"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_015",
            "scope3_audit_kg_foodbankrecovery",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            155,
            1,
            2.05,
            89.2,
            "FoodMileCo2Calc_FoodBankRecovery_scope3_audit_kg_Lot015"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_016",
            "km_ton_diesel_ef_fpoaggregation",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            208,
            2,
            1.0,
            84.7,
            "FoodMileCo2Calc_FpoAggregation_km_ton_diesel_ef_Lot016"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_017",
            "ev_trike_zero_tail_packhouseline",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            271,
            3,
            1.15,
            80.2,
            "FoodMileCo2Calc_PackhouseLine_ev_trike_zero_tail_Lot017"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_018",
            "rail_vs_road_shift_reefertrunkline",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            84,
            4,
            1.3,
            97.0,
            "FoodMileCo2Calc_ReeferTrunkLine_rail_vs_road_shift_Lot018"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_019",
            "hyperlocal_under50_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            45,
            5,
            1.45,
            96.4,
            "FoodMileCo2Calc_HyperlocalDarkStore_hyperlocal_under50_Lot019"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_020",
            "scope3_audit_kg_horecakitchensupply",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            73,
            1,
            1.6,
            93.0,
            "FoodMileCo2Calc_HorecaKitchenSupply_scope3_audit_kg_Lot020"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_021",
            "km_ton_diesel_ef_mandispotauction",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            116,
            2,
            1.75,
            89.2,
            "FoodMileCo2Calc_MandiSpotAuction_km_ton_diesel_ef_Lot021"
        ));
        return rows;
    }

    private static List<FoodMileCo2CalcControlSpec> loadSortingStageSpecs() {
        List<FoodMileCo2CalcControlSpec> rows = new ArrayList<>(22);
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_022",
            "ev_trike_zero_tail_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "TableGrapes_FoodMileCo2Calc",
            229,
            3,
            1.9,
            81.4,
            "FoodMileCo2Calc_HyperlocalDarkStore_ev_trike_zero_tail_Lot022"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_023",
            "rail_vs_road_shift_horecakitchensupply",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "HighOilGroundnut_FoodMileCo2Calc",
            42,
            4,
            2.05,
            93.2,
            "FoodMileCo2Calc_HorecaKitchenSupply_rail_vs_road_shift_Lot023"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_024",
            "hyperlocal_under50_mandispotauction",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "LeafyGreens_FoodMileCo2Calc",
            60,
            5,
            1.0,
            97.0,
            "FoodMileCo2Calc_MandiSpotAuction_hyperlocal_under50_Lot024"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_025",
            "scope3_audit_kg_pulpprocessingdiv",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "BasmatiPaddy_FoodMileCo2Calc",
            88,
            1,
            1.15,
            94.2,
            "FoodMileCo2Calc_PulpProcessingDiv_scope3_audit_kg_Lot025"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_026",
            "km_ton_diesel_ef_villagecollection",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "ExoticBerries_FoodMileCo2Calc",
            131,
            2,
            1.3,
            90.4,
            "FoodMileCo2Calc_VillageCollection_km_ton_diesel_ef_Lot026"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_027",
            "ev_trike_zero_tail_hydrocoolingbay",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "TableGrapes_FoodMileCo2Calc",
            184,
            3,
            1.45,
            85.9,
            "FoodMileCo2Calc_HydroCoolingBay_ev_trike_zero_tail_Lot027"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_028",
            "rail_vs_road_shift_controlledatmos",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "HighOilGroundnut_FoodMileCo2Calc",
            247,
            4,
            1.6,
            81.4,
            "FoodMileCo2Calc_ControlledAtmos_rail_vs_road_shift_Lot028"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_029",
            "hyperlocal_under50_citycrossdock",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "LeafyGreens_FoodMileCo2Calc",
            60,
            5,
            1.75,
            93.2,
            "FoodMileCo2Calc_CityCrossDock_hyperlocal_under50_Lot029"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_030",
            "scope3_audit_kg_kiranamorningdrop",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "BasmatiPaddy_FoodMileCo2Calc",
            78,
            1,
            1.9,
            97.0,
            "FoodMileCo2Calc_KiranaMorningDrop_scope3_audit_kg_Lot030"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_031",
            "km_ton_diesel_ef_directharvestbox",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "ExoticBerries_FoodMileCo2Calc",
            106,
            2,
            2.05,
            94.2,
            "FoodMileCo2Calc_DirectHarvestBox_km_ton_diesel_ef_Lot031"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_032",
            "ev_trike_zero_tail_exportphytolane",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "TableGrapes_FoodMileCo2Calc",
            149,
            3,
            1.0,
            90.4,
            "FoodMileCo2Calc_ExportPhytoLane_ev_trike_zero_tail_Lot032"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_033",
            "rail_vs_road_shift_foodbankrecovery",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "HighOilGroundnut_FoodMileCo2Calc",
            202,
            4,
            1.15,
            85.9,
            "FoodMileCo2Calc_FoodBankRecovery_rail_vs_road_shift_Lot033"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_034",
            "hyperlocal_under50_fpoaggregation",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "LeafyGreens_FoodMileCo2Calc",
            265,
            5,
            1.3,
            81.4,
            "FoodMileCo2Calc_FpoAggregation_hyperlocal_under50_Lot034"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_035",
            "scope3_audit_kg_packhouseline",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "BasmatiPaddy_FoodMileCo2Calc",
            78,
            1,
            1.45,
            93.2,
            "FoodMileCo2Calc_PackhouseLine_scope3_audit_kg_Lot035"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_036",
            "km_ton_diesel_ef_reefertrunkline",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "ExoticBerries_FoodMileCo2Calc",
            96,
            2,
            1.6,
            97.0,
            "FoodMileCo2Calc_ReeferTrunkLine_km_ton_diesel_ef_Lot036"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_037",
            "ev_trike_zero_tail_hyperlocaldarkstore",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "TableGrapes_FoodMileCo2Calc",
            124,
            3,
            1.75,
            94.2,
            "FoodMileCo2Calc_HyperlocalDarkStore_ev_trike_zero_tail_Lot037"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_038",
            "rail_vs_road_shift_horecakitchensupply",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "HighOilGroundnut_FoodMileCo2Calc",
            110,
            4,
            1.9,
            90.4,
            "FoodMileCo2Calc_HorecaKitchenSupply_rail_vs_road_shift_Lot038"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_039",
            "hyperlocal_under50_mandispotauction",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "LeafyGreens_FoodMileCo2Calc",
            163,
            5,
            2.05,
            85.9,
            "FoodMileCo2Calc_MandiSpotAuction_hyperlocal_under50_Lot039"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_040",
            "scope3_audit_kg_pulpprocessingdiv",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "BasmatiPaddy_FoodMileCo2Calc",
            226,
            1,
            1.0,
            81.4,
            "FoodMileCo2Calc_PulpProcessingDiv_scope3_audit_kg_Lot040"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_041",
            "km_ton_diesel_ef_villagecollection",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "ExoticBerries_FoodMileCo2Calc",
            39,
            2,
            1.15,
            93.2,
            "FoodMileCo2Calc_VillageCollection_km_ton_diesel_ef_Lot041"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_042",
            "ev_trike_zero_tail_hydrocoolingbay",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "TableGrapes_FoodMileCo2Calc",
            57,
            3,
            1.3,
            97.0,
            "FoodMileCo2Calc_HydroCoolingBay_ev_trike_zero_tail_Lot042"
        ));
        return rows;
    }

    private static List<FoodMileCo2CalcControlSpec> loadColdTransitStageSpecs() {
        List<FoodMileCo2CalcControlSpec> rows = new ArrayList<>(22);
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_043",
            "rail_vs_road_shift_pulpprocessingdiv",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            125,
            4,
            1.45,
            91.6,
            "FoodMileCo2Calc_PulpProcessingDiv_rail_vs_road_shift_Lot043"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_044",
            "hyperlocal_under50_villagecollection",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            178,
            5,
            1.6,
            87.1,
            "FoodMileCo2Calc_VillageCollection_hyperlocal_under50_Lot044"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_045",
            "scope3_audit_kg_hydrocoolingbay",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            241,
            1,
            1.75,
            82.6,
            "FoodMileCo2Calc_HydroCoolingBay_scope3_audit_kg_Lot045"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_046",
            "km_ton_diesel_ef_controlledatmos",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            54,
            2,
            1.9,
            94.4,
            "FoodMileCo2Calc_ControlledAtmos_km_ton_diesel_ef_Lot046"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_047",
            "ev_trike_zero_tail_citycrossdock",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            72,
            3,
            2.05,
            91.6,
            "FoodMileCo2Calc_CityCrossDock_ev_trike_zero_tail_Lot047"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_048",
            "rail_vs_road_shift_kiranamorningdrop",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            100,
            4,
            1.0,
            95.4,
            "FoodMileCo2Calc_KiranaMorningDrop_rail_vs_road_shift_Lot048"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_049",
            "hyperlocal_under50_directharvestbox",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            143,
            5,
            1.15,
            91.6,
            "FoodMileCo2Calc_DirectHarvestBox_hyperlocal_under50_Lot049"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_050",
            "scope3_audit_kg_exportphytolane",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            196,
            1,
            1.3,
            87.1,
            "FoodMileCo2Calc_ExportPhytoLane_scope3_audit_kg_Lot050"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_051",
            "km_ton_diesel_ef_foodbankrecovery",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            259,
            2,
            1.45,
            82.6,
            "FoodMileCo2Calc_FoodBankRecovery_km_ton_diesel_ef_Lot051"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_052",
            "ev_trike_zero_tail_fpoaggregation",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            72,
            3,
            1.6,
            94.4,
            "FoodMileCo2Calc_FpoAggregation_ev_trike_zero_tail_Lot052"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_053",
            "rail_vs_road_shift_packhouseline",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            90,
            4,
            1.75,
            91.6,
            "FoodMileCo2Calc_PackhouseLine_rail_vs_road_shift_Lot053"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_054",
            "hyperlocal_under50_reefertrunkline",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            118,
            5,
            1.9,
            95.4,
            "FoodMileCo2Calc_ReeferTrunkLine_hyperlocal_under50_Lot054"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_055",
            "scope3_audit_kg_hyperlocaldarkstore",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            161,
            1,
            2.05,
            91.6,
            "FoodMileCo2Calc_HyperlocalDarkStore_scope3_audit_kg_Lot055"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_056",
            "km_ton_diesel_ef_horecakitchensupply",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            214,
            2,
            1.0,
            87.1,
            "FoodMileCo2Calc_HorecaKitchenSupply_km_ton_diesel_ef_Lot056"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_057",
            "ev_trike_zero_tail_mandispotauction",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            220,
            3,
            1.15,
            82.6,
            "FoodMileCo2Calc_MandiSpotAuction_ev_trike_zero_tail_Lot057"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_058",
            "rail_vs_road_shift_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            33,
            4,
            1.3,
            94.4,
            "FoodMileCo2Calc_PulpProcessingDiv_rail_vs_road_shift_Lot058"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_059",
            "hyperlocal_under50_villagecollection",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            51,
            5,
            1.45,
            91.6,
            "FoodMileCo2Calc_VillageCollection_hyperlocal_under50_Lot059"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_060",
            "scope3_audit_kg_hydrocoolingbay",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            79,
            1,
            1.6,
            95.4,
            "FoodMileCo2Calc_HydroCoolingBay_scope3_audit_kg_Lot060"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_061",
            "km_ton_diesel_ef_controlledatmos",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            122,
            2,
            1.75,
            91.6,
            "FoodMileCo2Calc_ControlledAtmos_km_ton_diesel_ef_Lot061"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_062",
            "ev_trike_zero_tail_citycrossdock",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            175,
            3,
            1.9,
            87.1,
            "FoodMileCo2Calc_CityCrossDock_ev_trike_zero_tail_Lot062"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_063",
            "rail_vs_road_shift_kiranamorningdrop",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            238,
            4,
            2.05,
            82.6,
            "FoodMileCo2Calc_KiranaMorningDrop_rail_vs_road_shift_Lot063"
        ));
        return rows;
    }

    private static List<FoodMileCo2CalcControlSpec> loadDarkStoreStageSpecs() {
        List<FoodMileCo2CalcControlSpec> rows = new ArrayList<>(22);
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_064",
            "hyperlocal_under50_controlledatmos",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "BasmatiPaddy_FoodMileCo2Calc",
            66,
            5,
            1.0,
            92.8,
            "FoodMileCo2Calc_ControlledAtmos_hyperlocal_under50_Lot064"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_065",
            "scope3_audit_kg_citycrossdock",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "ExoticBerries_FoodMileCo2Calc",
            94,
            1,
            1.15,
            89.4,
            "FoodMileCo2Calc_CityCrossDock_scope3_audit_kg_Lot065"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_066",
            "km_ton_diesel_ef_kiranamorningdrop",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "TableGrapes_FoodMileCo2Calc",
            137,
            2,
            1.3,
            92.8,
            "FoodMileCo2Calc_KiranaMorningDrop_km_ton_diesel_ef_Lot066"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_067",
            "ev_trike_zero_tail_directharvestbox",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "HighOilGroundnut_FoodMileCo2Calc",
            190,
            3,
            1.45,
            88.3,
            "FoodMileCo2Calc_DirectHarvestBox_ev_trike_zero_tail_Lot067"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_068",
            "rail_vs_road_shift_exportphytolane",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "LeafyGreens_FoodMileCo2Calc",
            253,
            4,
            1.6,
            83.8,
            "FoodMileCo2Calc_ExportPhytoLane_rail_vs_road_shift_Lot068"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_069",
            "hyperlocal_under50_foodbankrecovery",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "BasmatiPaddy_FoodMileCo2Calc",
            66,
            5,
            1.75,
            95.6,
            "FoodMileCo2Calc_FoodBankRecovery_hyperlocal_under50_Lot069"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_070",
            "scope3_audit_kg_fpoaggregation",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "ExoticBerries_FoodMileCo2Calc",
            84,
            1,
            1.9,
            92.8,
            "FoodMileCo2Calc_FpoAggregation_scope3_audit_kg_Lot070"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_071",
            "km_ton_diesel_ef_packhouseline",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "TableGrapes_FoodMileCo2Calc",
            112,
            2,
            2.05,
            89.4,
            "FoodMileCo2Calc_PackhouseLine_km_ton_diesel_ef_Lot071"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_072",
            "ev_trike_zero_tail_reefertrunkline",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "HighOilGroundnut_FoodMileCo2Calc",
            155,
            3,
            1.0,
            92.8,
            "FoodMileCo2Calc_ReeferTrunkLine_ev_trike_zero_tail_Lot072"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_073",
            "rail_vs_road_shift_hyperlocaldarkstore",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "LeafyGreens_FoodMileCo2Calc",
            208,
            4,
            1.15,
            88.3,
            "FoodMileCo2Calc_HyperlocalDarkStore_rail_vs_road_shift_Lot073"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_074",
            "hyperlocal_under50_horecakitchensupply",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "BasmatiPaddy_FoodMileCo2Calc",
            271,
            5,
            1.3,
            83.8,
            "FoodMileCo2Calc_HorecaKitchenSupply_hyperlocal_under50_Lot074"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_075",
            "scope3_audit_kg_mandispotauction",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "ExoticBerries_FoodMileCo2Calc",
            84,
            1,
            1.45,
            95.6,
            "FoodMileCo2Calc_MandiSpotAuction_scope3_audit_kg_Lot075"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_076",
            "km_ton_diesel_ef_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "TableGrapes_FoodMileCo2Calc",
            45,
            2,
            1.6,
            92.8,
            "FoodMileCo2Calc_PulpProcessingDiv_km_ton_diesel_ef_Lot076"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_077",
            "ev_trike_zero_tail_villagecollection",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "HighOilGroundnut_FoodMileCo2Calc",
            73,
            3,
            1.75,
            89.4,
            "FoodMileCo2Calc_VillageCollection_ev_trike_zero_tail_Lot077"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_078",
            "rail_vs_road_shift_hydrocoolingbay",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "LeafyGreens_FoodMileCo2Calc",
            116,
            4,
            1.9,
            92.8,
            "FoodMileCo2Calc_HydroCoolingBay_rail_vs_road_shift_Lot078"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_079",
            "hyperlocal_under50_controlledatmos",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "BasmatiPaddy_FoodMileCo2Calc",
            169,
            5,
            2.05,
            88.3,
            "FoodMileCo2Calc_ControlledAtmos_hyperlocal_under50_Lot079"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_080",
            "scope3_audit_kg_citycrossdock",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "ExoticBerries_FoodMileCo2Calc",
            232,
            1,
            1.0,
            83.8,
            "FoodMileCo2Calc_CityCrossDock_scope3_audit_kg_Lot080"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_081",
            "km_ton_diesel_ef_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "TableGrapes_FoodMileCo2Calc",
            45,
            2,
            1.15,
            95.6,
            "FoodMileCo2Calc_KiranaMorningDrop_km_ton_diesel_ef_Lot081"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_082",
            "ev_trike_zero_tail_directharvestbox",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "HighOilGroundnut_FoodMileCo2Calc",
            63,
            3,
            1.3,
            92.8,
            "FoodMileCo2Calc_DirectHarvestBox_ev_trike_zero_tail_Lot082"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_083",
            "rail_vs_road_shift_exportphytolane",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "LeafyGreens_FoodMileCo2Calc",
            91,
            4,
            1.45,
            89.4,
            "FoodMileCo2Calc_ExportPhytoLane_rail_vs_road_shift_Lot083"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_084",
            "hyperlocal_under50_foodbankrecovery",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "BasmatiPaddy_FoodMileCo2Calc",
            134,
            5,
            1.6,
            92.8,
            "FoodMileCo2Calc_FoodBankRecovery_hyperlocal_under50_Lot084"
        ));
        return rows;
    }

    private static List<FoodMileCo2CalcControlSpec> loadSettlementStageSpecs() {
        List<FoodMileCo2CalcControlSpec> rows = new ArrayList<>(22);
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_085",
            "scope3_audit_kg_directharvestbox",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            247,
            1,
            1.75,
            85.0,
            "FoodMileCo2Calc_DirectHarvestBox_scope3_audit_kg_Lot085"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_086",
            "km_ton_diesel_ef_exportphytolane",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            60,
            2,
            1.9,
            96.8,
            "FoodMileCo2Calc_ExportPhytoLane_km_ton_diesel_ef_Lot086"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_087",
            "ev_trike_zero_tail_foodbankrecovery",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            78,
            3,
            2.05,
            94.0,
            "FoodMileCo2Calc_FoodBankRecovery_ev_trike_zero_tail_Lot087"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_088",
            "rail_vs_road_shift_fpoaggregation",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            106,
            4,
            1.0,
            90.6,
            "FoodMileCo2Calc_FpoAggregation_rail_vs_road_shift_Lot088"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_089",
            "hyperlocal_under50_packhouseline",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            149,
            5,
            1.15,
            86.8,
            "FoodMileCo2Calc_PackhouseLine_hyperlocal_under50_Lot089"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_090",
            "scope3_audit_kg_reefertrunkline",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            202,
            1,
            1.3,
            89.5,
            "FoodMileCo2Calc_ReeferTrunkLine_scope3_audit_kg_Lot090"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_091",
            "km_ton_diesel_ef_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            265,
            2,
            1.45,
            85.0,
            "FoodMileCo2Calc_HyperlocalDarkStore_km_ton_diesel_ef_Lot091"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_092",
            "ev_trike_zero_tail_horecakitchensupply",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            78,
            3,
            1.6,
            96.8,
            "FoodMileCo2Calc_HorecaKitchenSupply_ev_trike_zero_tail_Lot092"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_093",
            "rail_vs_road_shift_mandispotauction",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            96,
            4,
            1.75,
            94.0,
            "FoodMileCo2Calc_MandiSpotAuction_rail_vs_road_shift_Lot093"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_094",
            "hyperlocal_under50_pulpprocessingdiv",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            124,
            5,
            1.9,
            90.6,
            "FoodMileCo2Calc_PulpProcessingDiv_hyperlocal_under50_Lot094"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_095",
            "scope3_audit_kg_villagecollection",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            110,
            1,
            2.05,
            86.8,
            "FoodMileCo2Calc_VillageCollection_scope3_audit_kg_Lot095"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_096",
            "km_ton_diesel_ef_hydrocoolingbay",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            163,
            2,
            1.0,
            89.5,
            "FoodMileCo2Calc_HydroCoolingBay_km_ton_diesel_ef_Lot096"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_097",
            "ev_trike_zero_tail_controlledatmos",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            226,
            3,
            1.15,
            85.0,
            "FoodMileCo2Calc_ControlledAtmos_ev_trike_zero_tail_Lot097"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_098",
            "rail_vs_road_shift_citycrossdock",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            39,
            4,
            1.3,
            96.8,
            "FoodMileCo2Calc_CityCrossDock_rail_vs_road_shift_Lot098"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_099",
            "hyperlocal_under50_kiranamorningdrop",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            57,
            5,
            1.45,
            94.0,
            "FoodMileCo2Calc_KiranaMorningDrop_hyperlocal_under50_Lot099"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_100",
            "scope3_audit_kg_directharvestbox",
            "UPI_T1_SETTLE_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            85,
            1,
            1.6,
            90.6,
            "FoodMileCo2Calc_DirectHarvestBox_scope3_audit_kg_Lot100"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_km_ton_diesel_ef_101",
            "km_ton_diesel_ef_exportphytolane",
            "IOT_LORA_POLL_FOODMILECO2CALC",
            "SpiceCardamom_FoodMileCo2Calc",
            128,
            2,
            1.75,
            86.8,
            "FoodMileCo2Calc_ExportPhytoLane_km_ton_diesel_ef_Lot101"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_ev_trike_zero_tail_102",
            "ev_trike_zero_tail_foodbankrecovery",
            "VRP_MILK_RUN_FOODMILECO2CALC",
            "CitrusOrchards_FoodMileCo2Calc",
            181,
            3,
            1.9,
            89.5,
            "FoodMileCo2Calc_FoodBankRecovery_ev_trike_zero_tail_Lot102"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_rail_vs_road_shift_103",
            "rail_vs_road_shift_fpoaggregation",
            "COA_MRL_ASSAY_FOODMILECO2CALC",
            "A2DairyColdChain_FoodMileCo2Calc",
            244,
            4,
            2.05,
            85.0,
            "FoodMileCo2Calc_FpoAggregation_rail_vs_road_shift_Lot103"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_hyperlocal_under50_104",
            "hyperlocal_under50_packhouseline",
            "COLD_CHAIN_2_4C_FOODMILECO2CALC",
            "SolanaceousVeg_FoodMileCo2Calc",
            57,
            5,
            1.0,
            96.8,
            "FoodMileCo2Calc_PackhouseLine_hyperlocal_under50_Lot104"
        ));
        rows.add(new FoodMileCo2CalcControlSpec(
            "ac_food_mile_co2_calc_scope3_audit_kg_105",
            "scope3_audit_kg_reefertrunkline",
            "FEFO_LOT_LOCK_FOODMILECO2CALC",
            "DurumWheat_FoodMileCo2Calc",
            75,
            1,
            1.15,
            94.0,
            "FoodMileCo2Calc_ReeferTrunkLine_scope3_audit_kg_Lot105"
        ));
        return rows;
    }

    public double computeFoodMileCo2CalcKmTonDieselEfYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FoodMileCo2Calc.km_ton_diesel_ef");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFoodMileCo2CalcEvTrikeZeroTailYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FoodMileCo2Calc.ev_trike_zero_tail");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFoodMileCo2CalcRailVsRoadShiftYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FoodMileCo2Calc.rail_vs_road_shift");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFoodMileCo2CalcHyperlocalUnder50YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FoodMileCo2Calc.hyperlocal_under50");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFoodMileCo2CalcScope3AuditKgYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FoodMileCo2Calc.scope3_audit_kg");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
