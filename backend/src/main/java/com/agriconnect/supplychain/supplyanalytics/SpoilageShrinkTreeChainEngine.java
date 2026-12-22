package com.agriconnect.supplychain.supplyanalytics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SpoilageShrinkTreeChainEngine {

    public record SpoilageShrinkTreeControlSpec(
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

    public record SpoilageShrinkTreeComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<SpoilageShrinkTreeControlSpec> exceptionsFound
    ) {}

    private final Map<String, SpoilageShrinkTreeControlSpec> specLedger = new LinkedHashMap<>();

    public SpoilageShrinkTreeChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<SpoilageShrinkTreeControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public SpoilageShrinkTreeComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<SpoilageShrinkTreeControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new SpoilageShrinkTreeComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<SpoilageShrinkTreeControlSpec> loadHarvestStageSpecs() {
        List<SpoilageShrinkTreeControlSpec> rows = new ArrayList<>(22);
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_001",
            "farm_cull_pct_fpoaggregation",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            48,
            2,
            1.15,
            96.4,
            "SpoilageShrinkTree_FpoAggregation_farm_cull_pct_Lot001"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_002",
            "transit_heat_loss_packhouseline",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            76,
            3,
            1.3,
            93.0,
            "SpoilageShrinkTree_PackhouseLine_transit_heat_loss_Lot002"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_003",
            "darkstore_exp_dump_reefertrunkline",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            119,
            4,
            1.45,
            89.2,
            "SpoilageShrinkTree_ReeferTrunkLine_darkstore_exp_dump_Lot003"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_004",
            "root_cause_pareto_hyperlocaldarkstore",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            172,
            5,
            1.6,
            84.7,
            "SpoilageShrinkTree_HyperlocalDarkStore_root_cause_pareto_Lot004"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_005",
            "recovery_target_horecakitchensupply",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            235,
            1,
            1.75,
            80.2,
            "SpoilageShrinkTree_HorecaKitchenSupply_recovery_target_Lot005"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_006",
            "farm_cull_pct_mandispotauction",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            48,
            2,
            1.9,
            97.0,
            "SpoilageShrinkTree_MandiSpotAuction_farm_cull_pct_Lot006"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_007",
            "transit_heat_loss_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            66,
            3,
            2.05,
            96.4,
            "SpoilageShrinkTree_PulpProcessingDiv_transit_heat_loss_Lot007"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_008",
            "darkstore_exp_dump_villagecollection",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            94,
            4,
            1.0,
            93.0,
            "SpoilageShrinkTree_VillageCollection_darkstore_exp_dump_Lot008"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_009",
            "root_cause_pareto_hydrocoolingbay",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            137,
            5,
            1.15,
            89.2,
            "SpoilageShrinkTree_HydroCoolingBay_root_cause_pareto_Lot009"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_010",
            "recovery_target_controlledatmos",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            190,
            1,
            1.3,
            84.7,
            "SpoilageShrinkTree_ControlledAtmos_recovery_target_Lot010"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_011",
            "farm_cull_pct_citycrossdock",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            253,
            2,
            1.45,
            80.2,
            "SpoilageShrinkTree_CityCrossDock_farm_cull_pct_Lot011"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_012",
            "transit_heat_loss_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            66,
            3,
            1.6,
            97.0,
            "SpoilageShrinkTree_KiranaMorningDrop_transit_heat_loss_Lot012"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_013",
            "darkstore_exp_dump_directharvestbox",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            84,
            4,
            1.75,
            96.4,
            "SpoilageShrinkTree_DirectHarvestBox_darkstore_exp_dump_Lot013"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_014",
            "root_cause_pareto_exportphytolane",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            112,
            5,
            1.9,
            93.0,
            "SpoilageShrinkTree_ExportPhytoLane_root_cause_pareto_Lot014"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_015",
            "recovery_target_foodbankrecovery",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            155,
            1,
            2.05,
            89.2,
            "SpoilageShrinkTree_FoodBankRecovery_recovery_target_Lot015"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_016",
            "farm_cull_pct_fpoaggregation",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            208,
            2,
            1.0,
            84.7,
            "SpoilageShrinkTree_FpoAggregation_farm_cull_pct_Lot016"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_017",
            "transit_heat_loss_packhouseline",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            271,
            3,
            1.15,
            80.2,
            "SpoilageShrinkTree_PackhouseLine_transit_heat_loss_Lot017"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_018",
            "darkstore_exp_dump_reefertrunkline",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            84,
            4,
            1.3,
            97.0,
            "SpoilageShrinkTree_ReeferTrunkLine_darkstore_exp_dump_Lot018"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_019",
            "root_cause_pareto_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            45,
            5,
            1.45,
            96.4,
            "SpoilageShrinkTree_HyperlocalDarkStore_root_cause_pareto_Lot019"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_020",
            "recovery_target_horecakitchensupply",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            73,
            1,
            1.6,
            93.0,
            "SpoilageShrinkTree_HorecaKitchenSupply_recovery_target_Lot020"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_021",
            "farm_cull_pct_mandispotauction",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            116,
            2,
            1.75,
            89.2,
            "SpoilageShrinkTree_MandiSpotAuction_farm_cull_pct_Lot021"
        ));
        return rows;
    }

    private static List<SpoilageShrinkTreeControlSpec> loadSortingStageSpecs() {
        List<SpoilageShrinkTreeControlSpec> rows = new ArrayList<>(22);
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_022",
            "transit_heat_loss_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "TableGrapes_SpoilageShrinkTree",
            229,
            3,
            1.9,
            81.4,
            "SpoilageShrinkTree_HyperlocalDarkStore_transit_heat_loss_Lot022"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_023",
            "darkstore_exp_dump_horecakitchensupply",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "HighOilGroundnut_SpoilageShrinkTree",
            42,
            4,
            2.05,
            93.2,
            "SpoilageShrinkTree_HorecaKitchenSupply_darkstore_exp_dump_Lot023"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_024",
            "root_cause_pareto_mandispotauction",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "LeafyGreens_SpoilageShrinkTree",
            60,
            5,
            1.0,
            97.0,
            "SpoilageShrinkTree_MandiSpotAuction_root_cause_pareto_Lot024"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_025",
            "recovery_target_pulpprocessingdiv",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "BasmatiPaddy_SpoilageShrinkTree",
            88,
            1,
            1.15,
            94.2,
            "SpoilageShrinkTree_PulpProcessingDiv_recovery_target_Lot025"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_026",
            "farm_cull_pct_villagecollection",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "ExoticBerries_SpoilageShrinkTree",
            131,
            2,
            1.3,
            90.4,
            "SpoilageShrinkTree_VillageCollection_farm_cull_pct_Lot026"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_027",
            "transit_heat_loss_hydrocoolingbay",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "TableGrapes_SpoilageShrinkTree",
            184,
            3,
            1.45,
            85.9,
            "SpoilageShrinkTree_HydroCoolingBay_transit_heat_loss_Lot027"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_028",
            "darkstore_exp_dump_controlledatmos",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "HighOilGroundnut_SpoilageShrinkTree",
            247,
            4,
            1.6,
            81.4,
            "SpoilageShrinkTree_ControlledAtmos_darkstore_exp_dump_Lot028"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_029",
            "root_cause_pareto_citycrossdock",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "LeafyGreens_SpoilageShrinkTree",
            60,
            5,
            1.75,
            93.2,
            "SpoilageShrinkTree_CityCrossDock_root_cause_pareto_Lot029"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_030",
            "recovery_target_kiranamorningdrop",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "BasmatiPaddy_SpoilageShrinkTree",
            78,
            1,
            1.9,
            97.0,
            "SpoilageShrinkTree_KiranaMorningDrop_recovery_target_Lot030"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_031",
            "farm_cull_pct_directharvestbox",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "ExoticBerries_SpoilageShrinkTree",
            106,
            2,
            2.05,
            94.2,
            "SpoilageShrinkTree_DirectHarvestBox_farm_cull_pct_Lot031"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_032",
            "transit_heat_loss_exportphytolane",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "TableGrapes_SpoilageShrinkTree",
            149,
            3,
            1.0,
            90.4,
            "SpoilageShrinkTree_ExportPhytoLane_transit_heat_loss_Lot032"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_033",
            "darkstore_exp_dump_foodbankrecovery",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "HighOilGroundnut_SpoilageShrinkTree",
            202,
            4,
            1.15,
            85.9,
            "SpoilageShrinkTree_FoodBankRecovery_darkstore_exp_dump_Lot033"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_034",
            "root_cause_pareto_fpoaggregation",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "LeafyGreens_SpoilageShrinkTree",
            265,
            5,
            1.3,
            81.4,
            "SpoilageShrinkTree_FpoAggregation_root_cause_pareto_Lot034"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_035",
            "recovery_target_packhouseline",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "BasmatiPaddy_SpoilageShrinkTree",
            78,
            1,
            1.45,
            93.2,
            "SpoilageShrinkTree_PackhouseLine_recovery_target_Lot035"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_036",
            "farm_cull_pct_reefertrunkline",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "ExoticBerries_SpoilageShrinkTree",
            96,
            2,
            1.6,
            97.0,
            "SpoilageShrinkTree_ReeferTrunkLine_farm_cull_pct_Lot036"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_037",
            "transit_heat_loss_hyperlocaldarkstore",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "TableGrapes_SpoilageShrinkTree",
            124,
            3,
            1.75,
            94.2,
            "SpoilageShrinkTree_HyperlocalDarkStore_transit_heat_loss_Lot037"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_038",
            "darkstore_exp_dump_horecakitchensupply",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "HighOilGroundnut_SpoilageShrinkTree",
            110,
            4,
            1.9,
            90.4,
            "SpoilageShrinkTree_HorecaKitchenSupply_darkstore_exp_dump_Lot038"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_039",
            "root_cause_pareto_mandispotauction",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "LeafyGreens_SpoilageShrinkTree",
            163,
            5,
            2.05,
            85.9,
            "SpoilageShrinkTree_MandiSpotAuction_root_cause_pareto_Lot039"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_040",
            "recovery_target_pulpprocessingdiv",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "BasmatiPaddy_SpoilageShrinkTree",
            226,
            1,
            1.0,
            81.4,
            "SpoilageShrinkTree_PulpProcessingDiv_recovery_target_Lot040"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_041",
            "farm_cull_pct_villagecollection",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "ExoticBerries_SpoilageShrinkTree",
            39,
            2,
            1.15,
            93.2,
            "SpoilageShrinkTree_VillageCollection_farm_cull_pct_Lot041"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_042",
            "transit_heat_loss_hydrocoolingbay",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "TableGrapes_SpoilageShrinkTree",
            57,
            3,
            1.3,
            97.0,
            "SpoilageShrinkTree_HydroCoolingBay_transit_heat_loss_Lot042"
        ));
        return rows;
    }

    private static List<SpoilageShrinkTreeControlSpec> loadColdTransitStageSpecs() {
        List<SpoilageShrinkTreeControlSpec> rows = new ArrayList<>(22);
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_043",
            "darkstore_exp_dump_pulpprocessingdiv",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            125,
            4,
            1.45,
            91.6,
            "SpoilageShrinkTree_PulpProcessingDiv_darkstore_exp_dump_Lot043"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_044",
            "root_cause_pareto_villagecollection",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            178,
            5,
            1.6,
            87.1,
            "SpoilageShrinkTree_VillageCollection_root_cause_pareto_Lot044"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_045",
            "recovery_target_hydrocoolingbay",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            241,
            1,
            1.75,
            82.6,
            "SpoilageShrinkTree_HydroCoolingBay_recovery_target_Lot045"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_046",
            "farm_cull_pct_controlledatmos",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            54,
            2,
            1.9,
            94.4,
            "SpoilageShrinkTree_ControlledAtmos_farm_cull_pct_Lot046"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_047",
            "transit_heat_loss_citycrossdock",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            72,
            3,
            2.05,
            91.6,
            "SpoilageShrinkTree_CityCrossDock_transit_heat_loss_Lot047"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_048",
            "darkstore_exp_dump_kiranamorningdrop",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            100,
            4,
            1.0,
            95.4,
            "SpoilageShrinkTree_KiranaMorningDrop_darkstore_exp_dump_Lot048"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_049",
            "root_cause_pareto_directharvestbox",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            143,
            5,
            1.15,
            91.6,
            "SpoilageShrinkTree_DirectHarvestBox_root_cause_pareto_Lot049"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_050",
            "recovery_target_exportphytolane",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            196,
            1,
            1.3,
            87.1,
            "SpoilageShrinkTree_ExportPhytoLane_recovery_target_Lot050"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_051",
            "farm_cull_pct_foodbankrecovery",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            259,
            2,
            1.45,
            82.6,
            "SpoilageShrinkTree_FoodBankRecovery_farm_cull_pct_Lot051"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_052",
            "transit_heat_loss_fpoaggregation",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            72,
            3,
            1.6,
            94.4,
            "SpoilageShrinkTree_FpoAggregation_transit_heat_loss_Lot052"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_053",
            "darkstore_exp_dump_packhouseline",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            90,
            4,
            1.75,
            91.6,
            "SpoilageShrinkTree_PackhouseLine_darkstore_exp_dump_Lot053"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_054",
            "root_cause_pareto_reefertrunkline",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            118,
            5,
            1.9,
            95.4,
            "SpoilageShrinkTree_ReeferTrunkLine_root_cause_pareto_Lot054"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_055",
            "recovery_target_hyperlocaldarkstore",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            161,
            1,
            2.05,
            91.6,
            "SpoilageShrinkTree_HyperlocalDarkStore_recovery_target_Lot055"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_056",
            "farm_cull_pct_horecakitchensupply",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            214,
            2,
            1.0,
            87.1,
            "SpoilageShrinkTree_HorecaKitchenSupply_farm_cull_pct_Lot056"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_057",
            "transit_heat_loss_mandispotauction",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            220,
            3,
            1.15,
            82.6,
            "SpoilageShrinkTree_MandiSpotAuction_transit_heat_loss_Lot057"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_058",
            "darkstore_exp_dump_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            33,
            4,
            1.3,
            94.4,
            "SpoilageShrinkTree_PulpProcessingDiv_darkstore_exp_dump_Lot058"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_059",
            "root_cause_pareto_villagecollection",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            51,
            5,
            1.45,
            91.6,
            "SpoilageShrinkTree_VillageCollection_root_cause_pareto_Lot059"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_060",
            "recovery_target_hydrocoolingbay",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            79,
            1,
            1.6,
            95.4,
            "SpoilageShrinkTree_HydroCoolingBay_recovery_target_Lot060"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_061",
            "farm_cull_pct_controlledatmos",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            122,
            2,
            1.75,
            91.6,
            "SpoilageShrinkTree_ControlledAtmos_farm_cull_pct_Lot061"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_062",
            "transit_heat_loss_citycrossdock",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            175,
            3,
            1.9,
            87.1,
            "SpoilageShrinkTree_CityCrossDock_transit_heat_loss_Lot062"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_063",
            "darkstore_exp_dump_kiranamorningdrop",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            238,
            4,
            2.05,
            82.6,
            "SpoilageShrinkTree_KiranaMorningDrop_darkstore_exp_dump_Lot063"
        ));
        return rows;
    }

    private static List<SpoilageShrinkTreeControlSpec> loadDarkStoreStageSpecs() {
        List<SpoilageShrinkTreeControlSpec> rows = new ArrayList<>(22);
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_064",
            "root_cause_pareto_controlledatmos",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "BasmatiPaddy_SpoilageShrinkTree",
            66,
            5,
            1.0,
            92.8,
            "SpoilageShrinkTree_ControlledAtmos_root_cause_pareto_Lot064"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_065",
            "recovery_target_citycrossdock",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "ExoticBerries_SpoilageShrinkTree",
            94,
            1,
            1.15,
            89.4,
            "SpoilageShrinkTree_CityCrossDock_recovery_target_Lot065"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_066",
            "farm_cull_pct_kiranamorningdrop",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "TableGrapes_SpoilageShrinkTree",
            137,
            2,
            1.3,
            92.8,
            "SpoilageShrinkTree_KiranaMorningDrop_farm_cull_pct_Lot066"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_067",
            "transit_heat_loss_directharvestbox",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "HighOilGroundnut_SpoilageShrinkTree",
            190,
            3,
            1.45,
            88.3,
            "SpoilageShrinkTree_DirectHarvestBox_transit_heat_loss_Lot067"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_068",
            "darkstore_exp_dump_exportphytolane",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "LeafyGreens_SpoilageShrinkTree",
            253,
            4,
            1.6,
            83.8,
            "SpoilageShrinkTree_ExportPhytoLane_darkstore_exp_dump_Lot068"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_069",
            "root_cause_pareto_foodbankrecovery",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "BasmatiPaddy_SpoilageShrinkTree",
            66,
            5,
            1.75,
            95.6,
            "SpoilageShrinkTree_FoodBankRecovery_root_cause_pareto_Lot069"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_070",
            "recovery_target_fpoaggregation",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "ExoticBerries_SpoilageShrinkTree",
            84,
            1,
            1.9,
            92.8,
            "SpoilageShrinkTree_FpoAggregation_recovery_target_Lot070"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_071",
            "farm_cull_pct_packhouseline",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "TableGrapes_SpoilageShrinkTree",
            112,
            2,
            2.05,
            89.4,
            "SpoilageShrinkTree_PackhouseLine_farm_cull_pct_Lot071"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_072",
            "transit_heat_loss_reefertrunkline",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "HighOilGroundnut_SpoilageShrinkTree",
            155,
            3,
            1.0,
            92.8,
            "SpoilageShrinkTree_ReeferTrunkLine_transit_heat_loss_Lot072"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_073",
            "darkstore_exp_dump_hyperlocaldarkstore",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "LeafyGreens_SpoilageShrinkTree",
            208,
            4,
            1.15,
            88.3,
            "SpoilageShrinkTree_HyperlocalDarkStore_darkstore_exp_dump_Lot073"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_074",
            "root_cause_pareto_horecakitchensupply",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "BasmatiPaddy_SpoilageShrinkTree",
            271,
            5,
            1.3,
            83.8,
            "SpoilageShrinkTree_HorecaKitchenSupply_root_cause_pareto_Lot074"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_075",
            "recovery_target_mandispotauction",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "ExoticBerries_SpoilageShrinkTree",
            84,
            1,
            1.45,
            95.6,
            "SpoilageShrinkTree_MandiSpotAuction_recovery_target_Lot075"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_076",
            "farm_cull_pct_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "TableGrapes_SpoilageShrinkTree",
            45,
            2,
            1.6,
            92.8,
            "SpoilageShrinkTree_PulpProcessingDiv_farm_cull_pct_Lot076"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_077",
            "transit_heat_loss_villagecollection",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "HighOilGroundnut_SpoilageShrinkTree",
            73,
            3,
            1.75,
            89.4,
            "SpoilageShrinkTree_VillageCollection_transit_heat_loss_Lot077"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_078",
            "darkstore_exp_dump_hydrocoolingbay",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "LeafyGreens_SpoilageShrinkTree",
            116,
            4,
            1.9,
            92.8,
            "SpoilageShrinkTree_HydroCoolingBay_darkstore_exp_dump_Lot078"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_079",
            "root_cause_pareto_controlledatmos",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "BasmatiPaddy_SpoilageShrinkTree",
            169,
            5,
            2.05,
            88.3,
            "SpoilageShrinkTree_ControlledAtmos_root_cause_pareto_Lot079"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_080",
            "recovery_target_citycrossdock",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "ExoticBerries_SpoilageShrinkTree",
            232,
            1,
            1.0,
            83.8,
            "SpoilageShrinkTree_CityCrossDock_recovery_target_Lot080"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_081",
            "farm_cull_pct_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "TableGrapes_SpoilageShrinkTree",
            45,
            2,
            1.15,
            95.6,
            "SpoilageShrinkTree_KiranaMorningDrop_farm_cull_pct_Lot081"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_082",
            "transit_heat_loss_directharvestbox",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "HighOilGroundnut_SpoilageShrinkTree",
            63,
            3,
            1.3,
            92.8,
            "SpoilageShrinkTree_DirectHarvestBox_transit_heat_loss_Lot082"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_083",
            "darkstore_exp_dump_exportphytolane",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "LeafyGreens_SpoilageShrinkTree",
            91,
            4,
            1.45,
            89.4,
            "SpoilageShrinkTree_ExportPhytoLane_darkstore_exp_dump_Lot083"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_084",
            "root_cause_pareto_foodbankrecovery",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "BasmatiPaddy_SpoilageShrinkTree",
            134,
            5,
            1.6,
            92.8,
            "SpoilageShrinkTree_FoodBankRecovery_root_cause_pareto_Lot084"
        ));
        return rows;
    }

    private static List<SpoilageShrinkTreeControlSpec> loadSettlementStageSpecs() {
        List<SpoilageShrinkTreeControlSpec> rows = new ArrayList<>(22);
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_085",
            "recovery_target_directharvestbox",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            247,
            1,
            1.75,
            85.0,
            "SpoilageShrinkTree_DirectHarvestBox_recovery_target_Lot085"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_086",
            "farm_cull_pct_exportphytolane",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            60,
            2,
            1.9,
            96.8,
            "SpoilageShrinkTree_ExportPhytoLane_farm_cull_pct_Lot086"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_087",
            "transit_heat_loss_foodbankrecovery",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            78,
            3,
            2.05,
            94.0,
            "SpoilageShrinkTree_FoodBankRecovery_transit_heat_loss_Lot087"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_088",
            "darkstore_exp_dump_fpoaggregation",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            106,
            4,
            1.0,
            90.6,
            "SpoilageShrinkTree_FpoAggregation_darkstore_exp_dump_Lot088"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_089",
            "root_cause_pareto_packhouseline",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            149,
            5,
            1.15,
            86.8,
            "SpoilageShrinkTree_PackhouseLine_root_cause_pareto_Lot089"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_090",
            "recovery_target_reefertrunkline",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            202,
            1,
            1.3,
            89.5,
            "SpoilageShrinkTree_ReeferTrunkLine_recovery_target_Lot090"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_091",
            "farm_cull_pct_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            265,
            2,
            1.45,
            85.0,
            "SpoilageShrinkTree_HyperlocalDarkStore_farm_cull_pct_Lot091"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_092",
            "transit_heat_loss_horecakitchensupply",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            78,
            3,
            1.6,
            96.8,
            "SpoilageShrinkTree_HorecaKitchenSupply_transit_heat_loss_Lot092"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_093",
            "darkstore_exp_dump_mandispotauction",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            96,
            4,
            1.75,
            94.0,
            "SpoilageShrinkTree_MandiSpotAuction_darkstore_exp_dump_Lot093"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_094",
            "root_cause_pareto_pulpprocessingdiv",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            124,
            5,
            1.9,
            90.6,
            "SpoilageShrinkTree_PulpProcessingDiv_root_cause_pareto_Lot094"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_095",
            "recovery_target_villagecollection",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            110,
            1,
            2.05,
            86.8,
            "SpoilageShrinkTree_VillageCollection_recovery_target_Lot095"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_096",
            "farm_cull_pct_hydrocoolingbay",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            163,
            2,
            1.0,
            89.5,
            "SpoilageShrinkTree_HydroCoolingBay_farm_cull_pct_Lot096"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_097",
            "transit_heat_loss_controlledatmos",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            226,
            3,
            1.15,
            85.0,
            "SpoilageShrinkTree_ControlledAtmos_transit_heat_loss_Lot097"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_098",
            "darkstore_exp_dump_citycrossdock",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            39,
            4,
            1.3,
            96.8,
            "SpoilageShrinkTree_CityCrossDock_darkstore_exp_dump_Lot098"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_099",
            "root_cause_pareto_kiranamorningdrop",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            57,
            5,
            1.45,
            94.0,
            "SpoilageShrinkTree_KiranaMorningDrop_root_cause_pareto_Lot099"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_100",
            "recovery_target_directharvestbox",
            "UPI_T1_SETTLE_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            85,
            1,
            1.6,
            90.6,
            "SpoilageShrinkTree_DirectHarvestBox_recovery_target_Lot100"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_farm_cull_pct_101",
            "farm_cull_pct_exportphytolane",
            "IOT_LORA_POLL_SPOILAGESHRINKTREE",
            "SpiceCardamom_SpoilageShrinkTree",
            128,
            2,
            1.75,
            86.8,
            "SpoilageShrinkTree_ExportPhytoLane_farm_cull_pct_Lot101"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_transit_heat_loss_102",
            "transit_heat_loss_foodbankrecovery",
            "VRP_MILK_RUN_SPOILAGESHRINKTREE",
            "CitrusOrchards_SpoilageShrinkTree",
            181,
            3,
            1.9,
            89.5,
            "SpoilageShrinkTree_FoodBankRecovery_transit_heat_loss_Lot102"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_darkstore_exp_dump_103",
            "darkstore_exp_dump_fpoaggregation",
            "COA_MRL_ASSAY_SPOILAGESHRINKTREE",
            "A2DairyColdChain_SpoilageShrinkTree",
            244,
            4,
            2.05,
            85.0,
            "SpoilageShrinkTree_FpoAggregation_darkstore_exp_dump_Lot103"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_root_cause_pareto_104",
            "root_cause_pareto_packhouseline",
            "COLD_CHAIN_2_4C_SPOILAGESHRINKTREE",
            "SolanaceousVeg_SpoilageShrinkTree",
            57,
            5,
            1.0,
            96.8,
            "SpoilageShrinkTree_PackhouseLine_root_cause_pareto_Lot104"
        ));
        rows.add(new SpoilageShrinkTreeControlSpec(
            "ac_spoilage_shrink_tree_recovery_target_105",
            "recovery_target_reefertrunkline",
            "FEFO_LOT_LOCK_SPOILAGESHRINKTREE",
            "DurumWheat_SpoilageShrinkTree",
            75,
            1,
            1.15,
            94.0,
            "SpoilageShrinkTree_ReeferTrunkLine_recovery_target_Lot105"
        ));
        return rows;
    }

    public double computeSpoilageShrinkTreeFarmCullPctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SpoilageShrinkTree.farm_cull_pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSpoilageShrinkTreeTransitHeatLossYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SpoilageShrinkTree.transit_heat_loss");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSpoilageShrinkTreeDarkstoreExpDumpYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SpoilageShrinkTree.darkstore_exp_dump");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSpoilageShrinkTreeRootCauseParetoYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SpoilageShrinkTree.root_cause_pareto");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSpoilageShrinkTreeRecoveryTargetYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SpoilageShrinkTree.recovery_target");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
