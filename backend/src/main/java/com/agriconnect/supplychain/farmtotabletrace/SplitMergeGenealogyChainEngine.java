package com.agriconnect.supplychain.farmtotabletrace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SplitMergeGenealogyChainEngine {

    public record SplitMergeGenealogyControlSpec(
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

    public record SplitMergeGenealogyComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<SplitMergeGenealogyControlSpec> exceptionsFound
    ) {}

    private final Map<String, SplitMergeGenealogyControlSpec> specLedger = new LinkedHashMap<>();

    public SplitMergeGenealogyChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<SplitMergeGenealogyControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public SplitMergeGenealogyComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<SplitMergeGenealogyControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new SplitMergeGenealogyComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<SplitMergeGenealogyControlSpec> loadHarvestStageSpecs() {
        List<SplitMergeGenealogyControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_001",
            "parent_crate_blend_fpoaggregation",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            48,
            2,
            1.15,
            96.4,
            "SplitMergeGenealogy_FpoAggregation_parent_crate_blend_Lot001"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_002",
            "proportion_wt_pct_packhouseline",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            76,
            3,
            1.3,
            93.0,
            "SplitMergeGenealogy_PackhouseLine_proportion_wt_pct_Lot002"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_003",
            "cross_contamin_tag_reefertrunkline",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            119,
            4,
            1.45,
            89.2,
            "SplitMergeGenealogy_ReeferTrunkLine_cross_contamin_tag_Lot003"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_004",
            "organic_segregate_hyperlocaldarkstore",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            172,
            5,
            1.6,
            84.7,
            "SplitMergeGenealogy_HyperlocalDarkStore_organic_segregate_Lot004"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_005",
            "audit_graph_walk_horecakitchensupply",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            235,
            1,
            1.75,
            80.2,
            "SplitMergeGenealogy_HorecaKitchenSupply_audit_graph_walk_Lot005"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_006",
            "parent_crate_blend_mandispotauction",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            48,
            2,
            1.9,
            97.0,
            "SplitMergeGenealogy_MandiSpotAuction_parent_crate_blend_Lot006"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_007",
            "proportion_wt_pct_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            66,
            3,
            2.05,
            96.4,
            "SplitMergeGenealogy_PulpProcessingDiv_proportion_wt_pct_Lot007"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_008",
            "cross_contamin_tag_villagecollection",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            94,
            4,
            1.0,
            93.0,
            "SplitMergeGenealogy_VillageCollection_cross_contamin_tag_Lot008"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_009",
            "organic_segregate_hydrocoolingbay",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            137,
            5,
            1.15,
            89.2,
            "SplitMergeGenealogy_HydroCoolingBay_organic_segregate_Lot009"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_010",
            "audit_graph_walk_controlledatmos",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            190,
            1,
            1.3,
            84.7,
            "SplitMergeGenealogy_ControlledAtmos_audit_graph_walk_Lot010"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_011",
            "parent_crate_blend_citycrossdock",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            253,
            2,
            1.45,
            80.2,
            "SplitMergeGenealogy_CityCrossDock_parent_crate_blend_Lot011"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_012",
            "proportion_wt_pct_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            66,
            3,
            1.6,
            97.0,
            "SplitMergeGenealogy_KiranaMorningDrop_proportion_wt_pct_Lot012"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_013",
            "cross_contamin_tag_directharvestbox",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            84,
            4,
            1.75,
            96.4,
            "SplitMergeGenealogy_DirectHarvestBox_cross_contamin_tag_Lot013"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_014",
            "organic_segregate_exportphytolane",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            112,
            5,
            1.9,
            93.0,
            "SplitMergeGenealogy_ExportPhytoLane_organic_segregate_Lot014"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_015",
            "audit_graph_walk_foodbankrecovery",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            155,
            1,
            2.05,
            89.2,
            "SplitMergeGenealogy_FoodBankRecovery_audit_graph_walk_Lot015"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_016",
            "parent_crate_blend_fpoaggregation",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            208,
            2,
            1.0,
            84.7,
            "SplitMergeGenealogy_FpoAggregation_parent_crate_blend_Lot016"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_017",
            "proportion_wt_pct_packhouseline",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            271,
            3,
            1.15,
            80.2,
            "SplitMergeGenealogy_PackhouseLine_proportion_wt_pct_Lot017"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_018",
            "cross_contamin_tag_reefertrunkline",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            84,
            4,
            1.3,
            97.0,
            "SplitMergeGenealogy_ReeferTrunkLine_cross_contamin_tag_Lot018"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_019",
            "organic_segregate_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            45,
            5,
            1.45,
            96.4,
            "SplitMergeGenealogy_HyperlocalDarkStore_organic_segregate_Lot019"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_020",
            "audit_graph_walk_horecakitchensupply",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            73,
            1,
            1.6,
            93.0,
            "SplitMergeGenealogy_HorecaKitchenSupply_audit_graph_walk_Lot020"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_021",
            "parent_crate_blend_mandispotauction",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            116,
            2,
            1.75,
            89.2,
            "SplitMergeGenealogy_MandiSpotAuction_parent_crate_blend_Lot021"
        ));
        return rows;
    }

    private static List<SplitMergeGenealogyControlSpec> loadSortingStageSpecs() {
        List<SplitMergeGenealogyControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_022",
            "proportion_wt_pct_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "TableGrapes_SplitMergeGenealogy",
            229,
            3,
            1.9,
            81.4,
            "SplitMergeGenealogy_HyperlocalDarkStore_proportion_wt_pct_Lot022"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_023",
            "cross_contamin_tag_horecakitchensupply",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "HighOilGroundnut_SplitMergeGenealogy",
            42,
            4,
            2.05,
            93.2,
            "SplitMergeGenealogy_HorecaKitchenSupply_cross_contamin_tag_Lot023"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_024",
            "organic_segregate_mandispotauction",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "LeafyGreens_SplitMergeGenealogy",
            60,
            5,
            1.0,
            97.0,
            "SplitMergeGenealogy_MandiSpotAuction_organic_segregate_Lot024"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_025",
            "audit_graph_walk_pulpprocessingdiv",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "BasmatiPaddy_SplitMergeGenealogy",
            88,
            1,
            1.15,
            94.2,
            "SplitMergeGenealogy_PulpProcessingDiv_audit_graph_walk_Lot025"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_026",
            "parent_crate_blend_villagecollection",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "ExoticBerries_SplitMergeGenealogy",
            131,
            2,
            1.3,
            90.4,
            "SplitMergeGenealogy_VillageCollection_parent_crate_blend_Lot026"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_027",
            "proportion_wt_pct_hydrocoolingbay",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "TableGrapes_SplitMergeGenealogy",
            184,
            3,
            1.45,
            85.9,
            "SplitMergeGenealogy_HydroCoolingBay_proportion_wt_pct_Lot027"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_028",
            "cross_contamin_tag_controlledatmos",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "HighOilGroundnut_SplitMergeGenealogy",
            247,
            4,
            1.6,
            81.4,
            "SplitMergeGenealogy_ControlledAtmos_cross_contamin_tag_Lot028"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_029",
            "organic_segregate_citycrossdock",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "LeafyGreens_SplitMergeGenealogy",
            60,
            5,
            1.75,
            93.2,
            "SplitMergeGenealogy_CityCrossDock_organic_segregate_Lot029"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_030",
            "audit_graph_walk_kiranamorningdrop",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "BasmatiPaddy_SplitMergeGenealogy",
            78,
            1,
            1.9,
            97.0,
            "SplitMergeGenealogy_KiranaMorningDrop_audit_graph_walk_Lot030"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_031",
            "parent_crate_blend_directharvestbox",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "ExoticBerries_SplitMergeGenealogy",
            106,
            2,
            2.05,
            94.2,
            "SplitMergeGenealogy_DirectHarvestBox_parent_crate_blend_Lot031"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_032",
            "proportion_wt_pct_exportphytolane",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "TableGrapes_SplitMergeGenealogy",
            149,
            3,
            1.0,
            90.4,
            "SplitMergeGenealogy_ExportPhytoLane_proportion_wt_pct_Lot032"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_033",
            "cross_contamin_tag_foodbankrecovery",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "HighOilGroundnut_SplitMergeGenealogy",
            202,
            4,
            1.15,
            85.9,
            "SplitMergeGenealogy_FoodBankRecovery_cross_contamin_tag_Lot033"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_034",
            "organic_segregate_fpoaggregation",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "LeafyGreens_SplitMergeGenealogy",
            265,
            5,
            1.3,
            81.4,
            "SplitMergeGenealogy_FpoAggregation_organic_segregate_Lot034"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_035",
            "audit_graph_walk_packhouseline",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "BasmatiPaddy_SplitMergeGenealogy",
            78,
            1,
            1.45,
            93.2,
            "SplitMergeGenealogy_PackhouseLine_audit_graph_walk_Lot035"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_036",
            "parent_crate_blend_reefertrunkline",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "ExoticBerries_SplitMergeGenealogy",
            96,
            2,
            1.6,
            97.0,
            "SplitMergeGenealogy_ReeferTrunkLine_parent_crate_blend_Lot036"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_037",
            "proportion_wt_pct_hyperlocaldarkstore",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "TableGrapes_SplitMergeGenealogy",
            124,
            3,
            1.75,
            94.2,
            "SplitMergeGenealogy_HyperlocalDarkStore_proportion_wt_pct_Lot037"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_038",
            "cross_contamin_tag_horecakitchensupply",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "HighOilGroundnut_SplitMergeGenealogy",
            110,
            4,
            1.9,
            90.4,
            "SplitMergeGenealogy_HorecaKitchenSupply_cross_contamin_tag_Lot038"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_039",
            "organic_segregate_mandispotauction",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "LeafyGreens_SplitMergeGenealogy",
            163,
            5,
            2.05,
            85.9,
            "SplitMergeGenealogy_MandiSpotAuction_organic_segregate_Lot039"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_040",
            "audit_graph_walk_pulpprocessingdiv",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "BasmatiPaddy_SplitMergeGenealogy",
            226,
            1,
            1.0,
            81.4,
            "SplitMergeGenealogy_PulpProcessingDiv_audit_graph_walk_Lot040"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_041",
            "parent_crate_blend_villagecollection",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "ExoticBerries_SplitMergeGenealogy",
            39,
            2,
            1.15,
            93.2,
            "SplitMergeGenealogy_VillageCollection_parent_crate_blend_Lot041"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_042",
            "proportion_wt_pct_hydrocoolingbay",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "TableGrapes_SplitMergeGenealogy",
            57,
            3,
            1.3,
            97.0,
            "SplitMergeGenealogy_HydroCoolingBay_proportion_wt_pct_Lot042"
        ));
        return rows;
    }

    private static List<SplitMergeGenealogyControlSpec> loadColdTransitStageSpecs() {
        List<SplitMergeGenealogyControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_043",
            "cross_contamin_tag_pulpprocessingdiv",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            125,
            4,
            1.45,
            91.6,
            "SplitMergeGenealogy_PulpProcessingDiv_cross_contamin_tag_Lot043"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_044",
            "organic_segregate_villagecollection",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            178,
            5,
            1.6,
            87.1,
            "SplitMergeGenealogy_VillageCollection_organic_segregate_Lot044"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_045",
            "audit_graph_walk_hydrocoolingbay",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            241,
            1,
            1.75,
            82.6,
            "SplitMergeGenealogy_HydroCoolingBay_audit_graph_walk_Lot045"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_046",
            "parent_crate_blend_controlledatmos",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            54,
            2,
            1.9,
            94.4,
            "SplitMergeGenealogy_ControlledAtmos_parent_crate_blend_Lot046"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_047",
            "proportion_wt_pct_citycrossdock",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            72,
            3,
            2.05,
            91.6,
            "SplitMergeGenealogy_CityCrossDock_proportion_wt_pct_Lot047"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_048",
            "cross_contamin_tag_kiranamorningdrop",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            100,
            4,
            1.0,
            95.4,
            "SplitMergeGenealogy_KiranaMorningDrop_cross_contamin_tag_Lot048"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_049",
            "organic_segregate_directharvestbox",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            143,
            5,
            1.15,
            91.6,
            "SplitMergeGenealogy_DirectHarvestBox_organic_segregate_Lot049"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_050",
            "audit_graph_walk_exportphytolane",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            196,
            1,
            1.3,
            87.1,
            "SplitMergeGenealogy_ExportPhytoLane_audit_graph_walk_Lot050"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_051",
            "parent_crate_blend_foodbankrecovery",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            259,
            2,
            1.45,
            82.6,
            "SplitMergeGenealogy_FoodBankRecovery_parent_crate_blend_Lot051"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_052",
            "proportion_wt_pct_fpoaggregation",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            72,
            3,
            1.6,
            94.4,
            "SplitMergeGenealogy_FpoAggregation_proportion_wt_pct_Lot052"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_053",
            "cross_contamin_tag_packhouseline",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            90,
            4,
            1.75,
            91.6,
            "SplitMergeGenealogy_PackhouseLine_cross_contamin_tag_Lot053"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_054",
            "organic_segregate_reefertrunkline",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            118,
            5,
            1.9,
            95.4,
            "SplitMergeGenealogy_ReeferTrunkLine_organic_segregate_Lot054"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_055",
            "audit_graph_walk_hyperlocaldarkstore",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            161,
            1,
            2.05,
            91.6,
            "SplitMergeGenealogy_HyperlocalDarkStore_audit_graph_walk_Lot055"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_056",
            "parent_crate_blend_horecakitchensupply",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            214,
            2,
            1.0,
            87.1,
            "SplitMergeGenealogy_HorecaKitchenSupply_parent_crate_blend_Lot056"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_057",
            "proportion_wt_pct_mandispotauction",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            220,
            3,
            1.15,
            82.6,
            "SplitMergeGenealogy_MandiSpotAuction_proportion_wt_pct_Lot057"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_058",
            "cross_contamin_tag_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            33,
            4,
            1.3,
            94.4,
            "SplitMergeGenealogy_PulpProcessingDiv_cross_contamin_tag_Lot058"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_059",
            "organic_segregate_villagecollection",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            51,
            5,
            1.45,
            91.6,
            "SplitMergeGenealogy_VillageCollection_organic_segregate_Lot059"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_060",
            "audit_graph_walk_hydrocoolingbay",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            79,
            1,
            1.6,
            95.4,
            "SplitMergeGenealogy_HydroCoolingBay_audit_graph_walk_Lot060"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_061",
            "parent_crate_blend_controlledatmos",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            122,
            2,
            1.75,
            91.6,
            "SplitMergeGenealogy_ControlledAtmos_parent_crate_blend_Lot061"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_062",
            "proportion_wt_pct_citycrossdock",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            175,
            3,
            1.9,
            87.1,
            "SplitMergeGenealogy_CityCrossDock_proportion_wt_pct_Lot062"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_063",
            "cross_contamin_tag_kiranamorningdrop",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            238,
            4,
            2.05,
            82.6,
            "SplitMergeGenealogy_KiranaMorningDrop_cross_contamin_tag_Lot063"
        ));
        return rows;
    }

    private static List<SplitMergeGenealogyControlSpec> loadDarkStoreStageSpecs() {
        List<SplitMergeGenealogyControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_064",
            "organic_segregate_controlledatmos",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "BasmatiPaddy_SplitMergeGenealogy",
            66,
            5,
            1.0,
            92.8,
            "SplitMergeGenealogy_ControlledAtmos_organic_segregate_Lot064"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_065",
            "audit_graph_walk_citycrossdock",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "ExoticBerries_SplitMergeGenealogy",
            94,
            1,
            1.15,
            89.4,
            "SplitMergeGenealogy_CityCrossDock_audit_graph_walk_Lot065"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_066",
            "parent_crate_blend_kiranamorningdrop",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "TableGrapes_SplitMergeGenealogy",
            137,
            2,
            1.3,
            92.8,
            "SplitMergeGenealogy_KiranaMorningDrop_parent_crate_blend_Lot066"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_067",
            "proportion_wt_pct_directharvestbox",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "HighOilGroundnut_SplitMergeGenealogy",
            190,
            3,
            1.45,
            88.3,
            "SplitMergeGenealogy_DirectHarvestBox_proportion_wt_pct_Lot067"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_068",
            "cross_contamin_tag_exportphytolane",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "LeafyGreens_SplitMergeGenealogy",
            253,
            4,
            1.6,
            83.8,
            "SplitMergeGenealogy_ExportPhytoLane_cross_contamin_tag_Lot068"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_069",
            "organic_segregate_foodbankrecovery",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "BasmatiPaddy_SplitMergeGenealogy",
            66,
            5,
            1.75,
            95.6,
            "SplitMergeGenealogy_FoodBankRecovery_organic_segregate_Lot069"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_070",
            "audit_graph_walk_fpoaggregation",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "ExoticBerries_SplitMergeGenealogy",
            84,
            1,
            1.9,
            92.8,
            "SplitMergeGenealogy_FpoAggregation_audit_graph_walk_Lot070"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_071",
            "parent_crate_blend_packhouseline",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "TableGrapes_SplitMergeGenealogy",
            112,
            2,
            2.05,
            89.4,
            "SplitMergeGenealogy_PackhouseLine_parent_crate_blend_Lot071"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_072",
            "proportion_wt_pct_reefertrunkline",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "HighOilGroundnut_SplitMergeGenealogy",
            155,
            3,
            1.0,
            92.8,
            "SplitMergeGenealogy_ReeferTrunkLine_proportion_wt_pct_Lot072"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_073",
            "cross_contamin_tag_hyperlocaldarkstore",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "LeafyGreens_SplitMergeGenealogy",
            208,
            4,
            1.15,
            88.3,
            "SplitMergeGenealogy_HyperlocalDarkStore_cross_contamin_tag_Lot073"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_074",
            "organic_segregate_horecakitchensupply",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "BasmatiPaddy_SplitMergeGenealogy",
            271,
            5,
            1.3,
            83.8,
            "SplitMergeGenealogy_HorecaKitchenSupply_organic_segregate_Lot074"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_075",
            "audit_graph_walk_mandispotauction",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "ExoticBerries_SplitMergeGenealogy",
            84,
            1,
            1.45,
            95.6,
            "SplitMergeGenealogy_MandiSpotAuction_audit_graph_walk_Lot075"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_076",
            "parent_crate_blend_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "TableGrapes_SplitMergeGenealogy",
            45,
            2,
            1.6,
            92.8,
            "SplitMergeGenealogy_PulpProcessingDiv_parent_crate_blend_Lot076"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_077",
            "proportion_wt_pct_villagecollection",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "HighOilGroundnut_SplitMergeGenealogy",
            73,
            3,
            1.75,
            89.4,
            "SplitMergeGenealogy_VillageCollection_proportion_wt_pct_Lot077"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_078",
            "cross_contamin_tag_hydrocoolingbay",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "LeafyGreens_SplitMergeGenealogy",
            116,
            4,
            1.9,
            92.8,
            "SplitMergeGenealogy_HydroCoolingBay_cross_contamin_tag_Lot078"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_079",
            "organic_segregate_controlledatmos",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "BasmatiPaddy_SplitMergeGenealogy",
            169,
            5,
            2.05,
            88.3,
            "SplitMergeGenealogy_ControlledAtmos_organic_segregate_Lot079"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_080",
            "audit_graph_walk_citycrossdock",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "ExoticBerries_SplitMergeGenealogy",
            232,
            1,
            1.0,
            83.8,
            "SplitMergeGenealogy_CityCrossDock_audit_graph_walk_Lot080"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_081",
            "parent_crate_blend_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "TableGrapes_SplitMergeGenealogy",
            45,
            2,
            1.15,
            95.6,
            "SplitMergeGenealogy_KiranaMorningDrop_parent_crate_blend_Lot081"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_082",
            "proportion_wt_pct_directharvestbox",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "HighOilGroundnut_SplitMergeGenealogy",
            63,
            3,
            1.3,
            92.8,
            "SplitMergeGenealogy_DirectHarvestBox_proportion_wt_pct_Lot082"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_083",
            "cross_contamin_tag_exportphytolane",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "LeafyGreens_SplitMergeGenealogy",
            91,
            4,
            1.45,
            89.4,
            "SplitMergeGenealogy_ExportPhytoLane_cross_contamin_tag_Lot083"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_084",
            "organic_segregate_foodbankrecovery",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "BasmatiPaddy_SplitMergeGenealogy",
            134,
            5,
            1.6,
            92.8,
            "SplitMergeGenealogy_FoodBankRecovery_organic_segregate_Lot084"
        ));
        return rows;
    }

    private static List<SplitMergeGenealogyControlSpec> loadSettlementStageSpecs() {
        List<SplitMergeGenealogyControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_085",
            "audit_graph_walk_directharvestbox",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            247,
            1,
            1.75,
            85.0,
            "SplitMergeGenealogy_DirectHarvestBox_audit_graph_walk_Lot085"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_086",
            "parent_crate_blend_exportphytolane",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            60,
            2,
            1.9,
            96.8,
            "SplitMergeGenealogy_ExportPhytoLane_parent_crate_blend_Lot086"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_087",
            "proportion_wt_pct_foodbankrecovery",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            78,
            3,
            2.05,
            94.0,
            "SplitMergeGenealogy_FoodBankRecovery_proportion_wt_pct_Lot087"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_088",
            "cross_contamin_tag_fpoaggregation",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            106,
            4,
            1.0,
            90.6,
            "SplitMergeGenealogy_FpoAggregation_cross_contamin_tag_Lot088"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_089",
            "organic_segregate_packhouseline",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            149,
            5,
            1.15,
            86.8,
            "SplitMergeGenealogy_PackhouseLine_organic_segregate_Lot089"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_090",
            "audit_graph_walk_reefertrunkline",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            202,
            1,
            1.3,
            89.5,
            "SplitMergeGenealogy_ReeferTrunkLine_audit_graph_walk_Lot090"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_091",
            "parent_crate_blend_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            265,
            2,
            1.45,
            85.0,
            "SplitMergeGenealogy_HyperlocalDarkStore_parent_crate_blend_Lot091"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_092",
            "proportion_wt_pct_horecakitchensupply",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            78,
            3,
            1.6,
            96.8,
            "SplitMergeGenealogy_HorecaKitchenSupply_proportion_wt_pct_Lot092"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_093",
            "cross_contamin_tag_mandispotauction",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            96,
            4,
            1.75,
            94.0,
            "SplitMergeGenealogy_MandiSpotAuction_cross_contamin_tag_Lot093"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_094",
            "organic_segregate_pulpprocessingdiv",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            124,
            5,
            1.9,
            90.6,
            "SplitMergeGenealogy_PulpProcessingDiv_organic_segregate_Lot094"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_095",
            "audit_graph_walk_villagecollection",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            110,
            1,
            2.05,
            86.8,
            "SplitMergeGenealogy_VillageCollection_audit_graph_walk_Lot095"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_096",
            "parent_crate_blend_hydrocoolingbay",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            163,
            2,
            1.0,
            89.5,
            "SplitMergeGenealogy_HydroCoolingBay_parent_crate_blend_Lot096"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_097",
            "proportion_wt_pct_controlledatmos",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            226,
            3,
            1.15,
            85.0,
            "SplitMergeGenealogy_ControlledAtmos_proportion_wt_pct_Lot097"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_098",
            "cross_contamin_tag_citycrossdock",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            39,
            4,
            1.3,
            96.8,
            "SplitMergeGenealogy_CityCrossDock_cross_contamin_tag_Lot098"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_099",
            "organic_segregate_kiranamorningdrop",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            57,
            5,
            1.45,
            94.0,
            "SplitMergeGenealogy_KiranaMorningDrop_organic_segregate_Lot099"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_100",
            "audit_graph_walk_directharvestbox",
            "UPI_T1_SETTLE_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            85,
            1,
            1.6,
            90.6,
            "SplitMergeGenealogy_DirectHarvestBox_audit_graph_walk_Lot100"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_parent_crate_blend_101",
            "parent_crate_blend_exportphytolane",
            "IOT_LORA_POLL_SPLITMERGEGENEALOGY",
            "SpiceCardamom_SplitMergeGenealogy",
            128,
            2,
            1.75,
            86.8,
            "SplitMergeGenealogy_ExportPhytoLane_parent_crate_blend_Lot101"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_proportion_wt_pct_102",
            "proportion_wt_pct_foodbankrecovery",
            "VRP_MILK_RUN_SPLITMERGEGENEALOGY",
            "CitrusOrchards_SplitMergeGenealogy",
            181,
            3,
            1.9,
            89.5,
            "SplitMergeGenealogy_FoodBankRecovery_proportion_wt_pct_Lot102"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_cross_contamin_tag_103",
            "cross_contamin_tag_fpoaggregation",
            "COA_MRL_ASSAY_SPLITMERGEGENEALOGY",
            "A2DairyColdChain_SplitMergeGenealogy",
            244,
            4,
            2.05,
            85.0,
            "SplitMergeGenealogy_FpoAggregation_cross_contamin_tag_Lot103"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_organic_segregate_104",
            "organic_segregate_packhouseline",
            "COLD_CHAIN_2_4C_SPLITMERGEGENEALOGY",
            "SolanaceousVeg_SplitMergeGenealogy",
            57,
            5,
            1.0,
            96.8,
            "SplitMergeGenealogy_PackhouseLine_organic_segregate_Lot104"
        ));
        rows.add(new SplitMergeGenealogyControlSpec(
            "ac_split_merge_genealogy_audit_graph_walk_105",
            "audit_graph_walk_reefertrunkline",
            "FEFO_LOT_LOCK_SPLITMERGEGENEALOGY",
            "DurumWheat_SplitMergeGenealogy",
            75,
            1,
            1.15,
            94.0,
            "SplitMergeGenealogy_ReeferTrunkLine_audit_graph_walk_Lot105"
        ));
        return rows;
    }

    public double computeSplitMergeGenealogyParentCrateBlendYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitMergeGenealogy.parent_crate_blend");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitMergeGenealogyProportionWtPctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitMergeGenealogy.proportion_wt_pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitMergeGenealogyCrossContaminTagYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitMergeGenealogy.cross_contamin_tag");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitMergeGenealogyOrganicSegregateYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitMergeGenealogy.organic_segregate");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitMergeGenealogyAuditGraphWalkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitMergeGenealogy.audit_graph_walk");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
