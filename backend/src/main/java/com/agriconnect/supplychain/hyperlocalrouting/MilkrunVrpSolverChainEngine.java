package com.agriconnect.supplychain.hyperlocalrouting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MilkrunVrpSolverChainEngine {

    public record MilkrunVrpSolverControlSpec(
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

    public record MilkrunVrpSolverComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<MilkrunVrpSolverControlSpec> exceptionsFound
    ) {}

    private final Map<String, MilkrunVrpSolverControlSpec> specLedger = new LinkedHashMap<>();

    public MilkrunVrpSolverChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<MilkrunVrpSolverControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public MilkrunVrpSolverComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<MilkrunVrpSolverControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new MilkrunVrpSolverComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<MilkrunVrpSolverControlSpec> loadHarvestStageSpecs() {
        List<MilkrunVrpSolverControlSpec> rows = new ArrayList<>(22);
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_001",
            "time_window_pickup_fpoaggregation",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            48,
            2,
            1.15,
            96.4,
            "MilkrunVrpSolver_FpoAggregation_time_window_pickup_Lot001"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_002",
            "axle_payload_cap_packhouseline",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            76,
            3,
            1.3,
            93.0,
            "MilkrunVrpSolver_PackhouseLine_axle_payload_cap_Lot002"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_003",
            "temp_compat_mix_reefertrunkline",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            119,
            4,
            1.45,
            89.2,
            "MilkrunVrpSolver_ReeferTrunkLine_temp_compat_mix_Lot003"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_004",
            "village_road_grade_hyperlocaldarkstore",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            172,
            5,
            1.6,
            84.7,
            "MilkrunVrpSolver_HyperlocalDarkStore_village_road_grade_Lot004"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_005",
            "empty_leg_backhaul_horecakitchensupply",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            235,
            1,
            1.75,
            80.2,
            "MilkrunVrpSolver_HorecaKitchenSupply_empty_leg_backhaul_Lot005"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_006",
            "time_window_pickup_mandispotauction",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            48,
            2,
            1.9,
            97.0,
            "MilkrunVrpSolver_MandiSpotAuction_time_window_pickup_Lot006"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_007",
            "axle_payload_cap_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            66,
            3,
            2.05,
            96.4,
            "MilkrunVrpSolver_PulpProcessingDiv_axle_payload_cap_Lot007"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_008",
            "temp_compat_mix_villagecollection",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            94,
            4,
            1.0,
            93.0,
            "MilkrunVrpSolver_VillageCollection_temp_compat_mix_Lot008"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_009",
            "village_road_grade_hydrocoolingbay",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            137,
            5,
            1.15,
            89.2,
            "MilkrunVrpSolver_HydroCoolingBay_village_road_grade_Lot009"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_010",
            "empty_leg_backhaul_controlledatmos",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            190,
            1,
            1.3,
            84.7,
            "MilkrunVrpSolver_ControlledAtmos_empty_leg_backhaul_Lot010"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_011",
            "time_window_pickup_citycrossdock",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            253,
            2,
            1.45,
            80.2,
            "MilkrunVrpSolver_CityCrossDock_time_window_pickup_Lot011"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_012",
            "axle_payload_cap_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            66,
            3,
            1.6,
            97.0,
            "MilkrunVrpSolver_KiranaMorningDrop_axle_payload_cap_Lot012"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_013",
            "temp_compat_mix_directharvestbox",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            84,
            4,
            1.75,
            96.4,
            "MilkrunVrpSolver_DirectHarvestBox_temp_compat_mix_Lot013"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_014",
            "village_road_grade_exportphytolane",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            112,
            5,
            1.9,
            93.0,
            "MilkrunVrpSolver_ExportPhytoLane_village_road_grade_Lot014"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_015",
            "empty_leg_backhaul_foodbankrecovery",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            155,
            1,
            2.05,
            89.2,
            "MilkrunVrpSolver_FoodBankRecovery_empty_leg_backhaul_Lot015"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_016",
            "time_window_pickup_fpoaggregation",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            208,
            2,
            1.0,
            84.7,
            "MilkrunVrpSolver_FpoAggregation_time_window_pickup_Lot016"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_017",
            "axle_payload_cap_packhouseline",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            271,
            3,
            1.15,
            80.2,
            "MilkrunVrpSolver_PackhouseLine_axle_payload_cap_Lot017"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_018",
            "temp_compat_mix_reefertrunkline",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            84,
            4,
            1.3,
            97.0,
            "MilkrunVrpSolver_ReeferTrunkLine_temp_compat_mix_Lot018"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_019",
            "village_road_grade_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            45,
            5,
            1.45,
            96.4,
            "MilkrunVrpSolver_HyperlocalDarkStore_village_road_grade_Lot019"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_020",
            "empty_leg_backhaul_horecakitchensupply",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            73,
            1,
            1.6,
            93.0,
            "MilkrunVrpSolver_HorecaKitchenSupply_empty_leg_backhaul_Lot020"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_021",
            "time_window_pickup_mandispotauction",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            116,
            2,
            1.75,
            89.2,
            "MilkrunVrpSolver_MandiSpotAuction_time_window_pickup_Lot021"
        ));
        return rows;
    }

    private static List<MilkrunVrpSolverControlSpec> loadSortingStageSpecs() {
        List<MilkrunVrpSolverControlSpec> rows = new ArrayList<>(22);
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_022",
            "axle_payload_cap_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "TableGrapes_MilkrunVrpSolver",
            229,
            3,
            1.9,
            81.4,
            "MilkrunVrpSolver_HyperlocalDarkStore_axle_payload_cap_Lot022"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_023",
            "temp_compat_mix_horecakitchensupply",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "HighOilGroundnut_MilkrunVrpSolver",
            42,
            4,
            2.05,
            93.2,
            "MilkrunVrpSolver_HorecaKitchenSupply_temp_compat_mix_Lot023"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_024",
            "village_road_grade_mandispotauction",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "LeafyGreens_MilkrunVrpSolver",
            60,
            5,
            1.0,
            97.0,
            "MilkrunVrpSolver_MandiSpotAuction_village_road_grade_Lot024"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_025",
            "empty_leg_backhaul_pulpprocessingdiv",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "BasmatiPaddy_MilkrunVrpSolver",
            88,
            1,
            1.15,
            94.2,
            "MilkrunVrpSolver_PulpProcessingDiv_empty_leg_backhaul_Lot025"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_026",
            "time_window_pickup_villagecollection",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "ExoticBerries_MilkrunVrpSolver",
            131,
            2,
            1.3,
            90.4,
            "MilkrunVrpSolver_VillageCollection_time_window_pickup_Lot026"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_027",
            "axle_payload_cap_hydrocoolingbay",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "TableGrapes_MilkrunVrpSolver",
            184,
            3,
            1.45,
            85.9,
            "MilkrunVrpSolver_HydroCoolingBay_axle_payload_cap_Lot027"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_028",
            "temp_compat_mix_controlledatmos",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "HighOilGroundnut_MilkrunVrpSolver",
            247,
            4,
            1.6,
            81.4,
            "MilkrunVrpSolver_ControlledAtmos_temp_compat_mix_Lot028"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_029",
            "village_road_grade_citycrossdock",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "LeafyGreens_MilkrunVrpSolver",
            60,
            5,
            1.75,
            93.2,
            "MilkrunVrpSolver_CityCrossDock_village_road_grade_Lot029"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_030",
            "empty_leg_backhaul_kiranamorningdrop",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "BasmatiPaddy_MilkrunVrpSolver",
            78,
            1,
            1.9,
            97.0,
            "MilkrunVrpSolver_KiranaMorningDrop_empty_leg_backhaul_Lot030"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_031",
            "time_window_pickup_directharvestbox",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "ExoticBerries_MilkrunVrpSolver",
            106,
            2,
            2.05,
            94.2,
            "MilkrunVrpSolver_DirectHarvestBox_time_window_pickup_Lot031"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_032",
            "axle_payload_cap_exportphytolane",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "TableGrapes_MilkrunVrpSolver",
            149,
            3,
            1.0,
            90.4,
            "MilkrunVrpSolver_ExportPhytoLane_axle_payload_cap_Lot032"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_033",
            "temp_compat_mix_foodbankrecovery",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "HighOilGroundnut_MilkrunVrpSolver",
            202,
            4,
            1.15,
            85.9,
            "MilkrunVrpSolver_FoodBankRecovery_temp_compat_mix_Lot033"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_034",
            "village_road_grade_fpoaggregation",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "LeafyGreens_MilkrunVrpSolver",
            265,
            5,
            1.3,
            81.4,
            "MilkrunVrpSolver_FpoAggregation_village_road_grade_Lot034"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_035",
            "empty_leg_backhaul_packhouseline",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "BasmatiPaddy_MilkrunVrpSolver",
            78,
            1,
            1.45,
            93.2,
            "MilkrunVrpSolver_PackhouseLine_empty_leg_backhaul_Lot035"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_036",
            "time_window_pickup_reefertrunkline",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "ExoticBerries_MilkrunVrpSolver",
            96,
            2,
            1.6,
            97.0,
            "MilkrunVrpSolver_ReeferTrunkLine_time_window_pickup_Lot036"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_037",
            "axle_payload_cap_hyperlocaldarkstore",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "TableGrapes_MilkrunVrpSolver",
            124,
            3,
            1.75,
            94.2,
            "MilkrunVrpSolver_HyperlocalDarkStore_axle_payload_cap_Lot037"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_038",
            "temp_compat_mix_horecakitchensupply",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "HighOilGroundnut_MilkrunVrpSolver",
            110,
            4,
            1.9,
            90.4,
            "MilkrunVrpSolver_HorecaKitchenSupply_temp_compat_mix_Lot038"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_039",
            "village_road_grade_mandispotauction",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "LeafyGreens_MilkrunVrpSolver",
            163,
            5,
            2.05,
            85.9,
            "MilkrunVrpSolver_MandiSpotAuction_village_road_grade_Lot039"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_040",
            "empty_leg_backhaul_pulpprocessingdiv",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "BasmatiPaddy_MilkrunVrpSolver",
            226,
            1,
            1.0,
            81.4,
            "MilkrunVrpSolver_PulpProcessingDiv_empty_leg_backhaul_Lot040"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_041",
            "time_window_pickup_villagecollection",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "ExoticBerries_MilkrunVrpSolver",
            39,
            2,
            1.15,
            93.2,
            "MilkrunVrpSolver_VillageCollection_time_window_pickup_Lot041"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_042",
            "axle_payload_cap_hydrocoolingbay",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "TableGrapes_MilkrunVrpSolver",
            57,
            3,
            1.3,
            97.0,
            "MilkrunVrpSolver_HydroCoolingBay_axle_payload_cap_Lot042"
        ));
        return rows;
    }

    private static List<MilkrunVrpSolverControlSpec> loadColdTransitStageSpecs() {
        List<MilkrunVrpSolverControlSpec> rows = new ArrayList<>(22);
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_043",
            "temp_compat_mix_pulpprocessingdiv",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            125,
            4,
            1.45,
            91.6,
            "MilkrunVrpSolver_PulpProcessingDiv_temp_compat_mix_Lot043"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_044",
            "village_road_grade_villagecollection",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            178,
            5,
            1.6,
            87.1,
            "MilkrunVrpSolver_VillageCollection_village_road_grade_Lot044"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_045",
            "empty_leg_backhaul_hydrocoolingbay",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            241,
            1,
            1.75,
            82.6,
            "MilkrunVrpSolver_HydroCoolingBay_empty_leg_backhaul_Lot045"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_046",
            "time_window_pickup_controlledatmos",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            54,
            2,
            1.9,
            94.4,
            "MilkrunVrpSolver_ControlledAtmos_time_window_pickup_Lot046"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_047",
            "axle_payload_cap_citycrossdock",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            72,
            3,
            2.05,
            91.6,
            "MilkrunVrpSolver_CityCrossDock_axle_payload_cap_Lot047"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_048",
            "temp_compat_mix_kiranamorningdrop",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            100,
            4,
            1.0,
            95.4,
            "MilkrunVrpSolver_KiranaMorningDrop_temp_compat_mix_Lot048"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_049",
            "village_road_grade_directharvestbox",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            143,
            5,
            1.15,
            91.6,
            "MilkrunVrpSolver_DirectHarvestBox_village_road_grade_Lot049"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_050",
            "empty_leg_backhaul_exportphytolane",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            196,
            1,
            1.3,
            87.1,
            "MilkrunVrpSolver_ExportPhytoLane_empty_leg_backhaul_Lot050"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_051",
            "time_window_pickup_foodbankrecovery",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            259,
            2,
            1.45,
            82.6,
            "MilkrunVrpSolver_FoodBankRecovery_time_window_pickup_Lot051"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_052",
            "axle_payload_cap_fpoaggregation",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            72,
            3,
            1.6,
            94.4,
            "MilkrunVrpSolver_FpoAggregation_axle_payload_cap_Lot052"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_053",
            "temp_compat_mix_packhouseline",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            90,
            4,
            1.75,
            91.6,
            "MilkrunVrpSolver_PackhouseLine_temp_compat_mix_Lot053"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_054",
            "village_road_grade_reefertrunkline",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            118,
            5,
            1.9,
            95.4,
            "MilkrunVrpSolver_ReeferTrunkLine_village_road_grade_Lot054"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_055",
            "empty_leg_backhaul_hyperlocaldarkstore",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            161,
            1,
            2.05,
            91.6,
            "MilkrunVrpSolver_HyperlocalDarkStore_empty_leg_backhaul_Lot055"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_056",
            "time_window_pickup_horecakitchensupply",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            214,
            2,
            1.0,
            87.1,
            "MilkrunVrpSolver_HorecaKitchenSupply_time_window_pickup_Lot056"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_057",
            "axle_payload_cap_mandispotauction",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            220,
            3,
            1.15,
            82.6,
            "MilkrunVrpSolver_MandiSpotAuction_axle_payload_cap_Lot057"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_058",
            "temp_compat_mix_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            33,
            4,
            1.3,
            94.4,
            "MilkrunVrpSolver_PulpProcessingDiv_temp_compat_mix_Lot058"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_059",
            "village_road_grade_villagecollection",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            51,
            5,
            1.45,
            91.6,
            "MilkrunVrpSolver_VillageCollection_village_road_grade_Lot059"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_060",
            "empty_leg_backhaul_hydrocoolingbay",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            79,
            1,
            1.6,
            95.4,
            "MilkrunVrpSolver_HydroCoolingBay_empty_leg_backhaul_Lot060"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_061",
            "time_window_pickup_controlledatmos",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            122,
            2,
            1.75,
            91.6,
            "MilkrunVrpSolver_ControlledAtmos_time_window_pickup_Lot061"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_062",
            "axle_payload_cap_citycrossdock",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            175,
            3,
            1.9,
            87.1,
            "MilkrunVrpSolver_CityCrossDock_axle_payload_cap_Lot062"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_063",
            "temp_compat_mix_kiranamorningdrop",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            238,
            4,
            2.05,
            82.6,
            "MilkrunVrpSolver_KiranaMorningDrop_temp_compat_mix_Lot063"
        ));
        return rows;
    }

    private static List<MilkrunVrpSolverControlSpec> loadDarkStoreStageSpecs() {
        List<MilkrunVrpSolverControlSpec> rows = new ArrayList<>(22);
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_064",
            "village_road_grade_controlledatmos",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "BasmatiPaddy_MilkrunVrpSolver",
            66,
            5,
            1.0,
            92.8,
            "MilkrunVrpSolver_ControlledAtmos_village_road_grade_Lot064"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_065",
            "empty_leg_backhaul_citycrossdock",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "ExoticBerries_MilkrunVrpSolver",
            94,
            1,
            1.15,
            89.4,
            "MilkrunVrpSolver_CityCrossDock_empty_leg_backhaul_Lot065"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_066",
            "time_window_pickup_kiranamorningdrop",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "TableGrapes_MilkrunVrpSolver",
            137,
            2,
            1.3,
            92.8,
            "MilkrunVrpSolver_KiranaMorningDrop_time_window_pickup_Lot066"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_067",
            "axle_payload_cap_directharvestbox",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "HighOilGroundnut_MilkrunVrpSolver",
            190,
            3,
            1.45,
            88.3,
            "MilkrunVrpSolver_DirectHarvestBox_axle_payload_cap_Lot067"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_068",
            "temp_compat_mix_exportphytolane",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "LeafyGreens_MilkrunVrpSolver",
            253,
            4,
            1.6,
            83.8,
            "MilkrunVrpSolver_ExportPhytoLane_temp_compat_mix_Lot068"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_069",
            "village_road_grade_foodbankrecovery",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "BasmatiPaddy_MilkrunVrpSolver",
            66,
            5,
            1.75,
            95.6,
            "MilkrunVrpSolver_FoodBankRecovery_village_road_grade_Lot069"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_070",
            "empty_leg_backhaul_fpoaggregation",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "ExoticBerries_MilkrunVrpSolver",
            84,
            1,
            1.9,
            92.8,
            "MilkrunVrpSolver_FpoAggregation_empty_leg_backhaul_Lot070"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_071",
            "time_window_pickup_packhouseline",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "TableGrapes_MilkrunVrpSolver",
            112,
            2,
            2.05,
            89.4,
            "MilkrunVrpSolver_PackhouseLine_time_window_pickup_Lot071"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_072",
            "axle_payload_cap_reefertrunkline",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "HighOilGroundnut_MilkrunVrpSolver",
            155,
            3,
            1.0,
            92.8,
            "MilkrunVrpSolver_ReeferTrunkLine_axle_payload_cap_Lot072"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_073",
            "temp_compat_mix_hyperlocaldarkstore",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "LeafyGreens_MilkrunVrpSolver",
            208,
            4,
            1.15,
            88.3,
            "MilkrunVrpSolver_HyperlocalDarkStore_temp_compat_mix_Lot073"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_074",
            "village_road_grade_horecakitchensupply",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "BasmatiPaddy_MilkrunVrpSolver",
            271,
            5,
            1.3,
            83.8,
            "MilkrunVrpSolver_HorecaKitchenSupply_village_road_grade_Lot074"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_075",
            "empty_leg_backhaul_mandispotauction",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "ExoticBerries_MilkrunVrpSolver",
            84,
            1,
            1.45,
            95.6,
            "MilkrunVrpSolver_MandiSpotAuction_empty_leg_backhaul_Lot075"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_076",
            "time_window_pickup_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "TableGrapes_MilkrunVrpSolver",
            45,
            2,
            1.6,
            92.8,
            "MilkrunVrpSolver_PulpProcessingDiv_time_window_pickup_Lot076"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_077",
            "axle_payload_cap_villagecollection",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "HighOilGroundnut_MilkrunVrpSolver",
            73,
            3,
            1.75,
            89.4,
            "MilkrunVrpSolver_VillageCollection_axle_payload_cap_Lot077"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_078",
            "temp_compat_mix_hydrocoolingbay",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "LeafyGreens_MilkrunVrpSolver",
            116,
            4,
            1.9,
            92.8,
            "MilkrunVrpSolver_HydroCoolingBay_temp_compat_mix_Lot078"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_079",
            "village_road_grade_controlledatmos",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "BasmatiPaddy_MilkrunVrpSolver",
            169,
            5,
            2.05,
            88.3,
            "MilkrunVrpSolver_ControlledAtmos_village_road_grade_Lot079"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_080",
            "empty_leg_backhaul_citycrossdock",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "ExoticBerries_MilkrunVrpSolver",
            232,
            1,
            1.0,
            83.8,
            "MilkrunVrpSolver_CityCrossDock_empty_leg_backhaul_Lot080"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_081",
            "time_window_pickup_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "TableGrapes_MilkrunVrpSolver",
            45,
            2,
            1.15,
            95.6,
            "MilkrunVrpSolver_KiranaMorningDrop_time_window_pickup_Lot081"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_082",
            "axle_payload_cap_directharvestbox",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "HighOilGroundnut_MilkrunVrpSolver",
            63,
            3,
            1.3,
            92.8,
            "MilkrunVrpSolver_DirectHarvestBox_axle_payload_cap_Lot082"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_083",
            "temp_compat_mix_exportphytolane",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "LeafyGreens_MilkrunVrpSolver",
            91,
            4,
            1.45,
            89.4,
            "MilkrunVrpSolver_ExportPhytoLane_temp_compat_mix_Lot083"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_084",
            "village_road_grade_foodbankrecovery",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "BasmatiPaddy_MilkrunVrpSolver",
            134,
            5,
            1.6,
            92.8,
            "MilkrunVrpSolver_FoodBankRecovery_village_road_grade_Lot084"
        ));
        return rows;
    }

    private static List<MilkrunVrpSolverControlSpec> loadSettlementStageSpecs() {
        List<MilkrunVrpSolverControlSpec> rows = new ArrayList<>(22);
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_085",
            "empty_leg_backhaul_directharvestbox",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            247,
            1,
            1.75,
            85.0,
            "MilkrunVrpSolver_DirectHarvestBox_empty_leg_backhaul_Lot085"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_086",
            "time_window_pickup_exportphytolane",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            60,
            2,
            1.9,
            96.8,
            "MilkrunVrpSolver_ExportPhytoLane_time_window_pickup_Lot086"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_087",
            "axle_payload_cap_foodbankrecovery",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            78,
            3,
            2.05,
            94.0,
            "MilkrunVrpSolver_FoodBankRecovery_axle_payload_cap_Lot087"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_088",
            "temp_compat_mix_fpoaggregation",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            106,
            4,
            1.0,
            90.6,
            "MilkrunVrpSolver_FpoAggregation_temp_compat_mix_Lot088"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_089",
            "village_road_grade_packhouseline",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            149,
            5,
            1.15,
            86.8,
            "MilkrunVrpSolver_PackhouseLine_village_road_grade_Lot089"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_090",
            "empty_leg_backhaul_reefertrunkline",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            202,
            1,
            1.3,
            89.5,
            "MilkrunVrpSolver_ReeferTrunkLine_empty_leg_backhaul_Lot090"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_091",
            "time_window_pickup_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            265,
            2,
            1.45,
            85.0,
            "MilkrunVrpSolver_HyperlocalDarkStore_time_window_pickup_Lot091"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_092",
            "axle_payload_cap_horecakitchensupply",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            78,
            3,
            1.6,
            96.8,
            "MilkrunVrpSolver_HorecaKitchenSupply_axle_payload_cap_Lot092"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_093",
            "temp_compat_mix_mandispotauction",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            96,
            4,
            1.75,
            94.0,
            "MilkrunVrpSolver_MandiSpotAuction_temp_compat_mix_Lot093"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_094",
            "village_road_grade_pulpprocessingdiv",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            124,
            5,
            1.9,
            90.6,
            "MilkrunVrpSolver_PulpProcessingDiv_village_road_grade_Lot094"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_095",
            "empty_leg_backhaul_villagecollection",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            110,
            1,
            2.05,
            86.8,
            "MilkrunVrpSolver_VillageCollection_empty_leg_backhaul_Lot095"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_096",
            "time_window_pickup_hydrocoolingbay",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            163,
            2,
            1.0,
            89.5,
            "MilkrunVrpSolver_HydroCoolingBay_time_window_pickup_Lot096"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_097",
            "axle_payload_cap_controlledatmos",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            226,
            3,
            1.15,
            85.0,
            "MilkrunVrpSolver_ControlledAtmos_axle_payload_cap_Lot097"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_098",
            "temp_compat_mix_citycrossdock",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            39,
            4,
            1.3,
            96.8,
            "MilkrunVrpSolver_CityCrossDock_temp_compat_mix_Lot098"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_099",
            "village_road_grade_kiranamorningdrop",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            57,
            5,
            1.45,
            94.0,
            "MilkrunVrpSolver_KiranaMorningDrop_village_road_grade_Lot099"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_100",
            "empty_leg_backhaul_directharvestbox",
            "UPI_T1_SETTLE_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            85,
            1,
            1.6,
            90.6,
            "MilkrunVrpSolver_DirectHarvestBox_empty_leg_backhaul_Lot100"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_time_window_pickup_101",
            "time_window_pickup_exportphytolane",
            "IOT_LORA_POLL_MILKRUNVRPSOLVER",
            "SpiceCardamom_MilkrunVrpSolver",
            128,
            2,
            1.75,
            86.8,
            "MilkrunVrpSolver_ExportPhytoLane_time_window_pickup_Lot101"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_axle_payload_cap_102",
            "axle_payload_cap_foodbankrecovery",
            "VRP_MILK_RUN_MILKRUNVRPSOLVER",
            "CitrusOrchards_MilkrunVrpSolver",
            181,
            3,
            1.9,
            89.5,
            "MilkrunVrpSolver_FoodBankRecovery_axle_payload_cap_Lot102"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_temp_compat_mix_103",
            "temp_compat_mix_fpoaggregation",
            "COA_MRL_ASSAY_MILKRUNVRPSOLVER",
            "A2DairyColdChain_MilkrunVrpSolver",
            244,
            4,
            2.05,
            85.0,
            "MilkrunVrpSolver_FpoAggregation_temp_compat_mix_Lot103"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_village_road_grade_104",
            "village_road_grade_packhouseline",
            "COLD_CHAIN_2_4C_MILKRUNVRPSOLVER",
            "SolanaceousVeg_MilkrunVrpSolver",
            57,
            5,
            1.0,
            96.8,
            "MilkrunVrpSolver_PackhouseLine_village_road_grade_Lot104"
        ));
        rows.add(new MilkrunVrpSolverControlSpec(
            "ac_milkrun_vrp_solver_empty_leg_backhaul_105",
            "empty_leg_backhaul_reefertrunkline",
            "FEFO_LOT_LOCK_MILKRUNVRPSOLVER",
            "DurumWheat_MilkrunVrpSolver",
            75,
            1,
            1.15,
            94.0,
            "MilkrunVrpSolver_ReeferTrunkLine_empty_leg_backhaul_Lot105"
        ));
        return rows;
    }

    public double computeMilkrunVrpSolverTimeWindowPickupYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MilkrunVrpSolver.time_window_pickup");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMilkrunVrpSolverAxlePayloadCapYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MilkrunVrpSolver.axle_payload_cap");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMilkrunVrpSolverTempCompatMixYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MilkrunVrpSolver.temp_compat_mix");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMilkrunVrpSolverVillageRoadGradeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MilkrunVrpSolver.village_road_grade");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMilkrunVrpSolverEmptyLegBackhaulYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MilkrunVrpSolver.empty_leg_backhaul");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
