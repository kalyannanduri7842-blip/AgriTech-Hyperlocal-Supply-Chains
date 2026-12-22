package com.agriconnect.supplychain.producegrading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HortiBrixSortingChainEngine {

    public record HortiBrixSortingControlSpec(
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

    public record HortiBrixSortingComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<HortiBrixSortingControlSpec> exceptionsFound
    ) {}

    private final Map<String, HortiBrixSortingControlSpec> specLedger = new LinkedHashMap<>();

    public HortiBrixSortingChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<HortiBrixSortingControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public HortiBrixSortingComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<HortiBrixSortingControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new HortiBrixSortingComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<HortiBrixSortingControlSpec> loadHarvestStageSpecs() {
        List<HortiBrixSortingControlSpec> rows = new ArrayList<>(22);
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_001",
            "optical_brix_grade_fpoaggregation",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            48,
            2,
            1.15,
            96.4,
            "HortiBrixSorting_FpoAggregation_optical_brix_grade_Lot001"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_002",
            "color_ripeness_rgb_packhouseline",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            76,
            3,
            1.3,
            93.0,
            "HortiBrixSorting_PackhouseLine_color_ripeness_rgb_Lot002"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_003",
            "caliber_size_ring_reefertrunkline",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            119,
            4,
            1.45,
            89.2,
            "HortiBrixSorting_ReeferTrunkLine_caliber_size_ring_Lot003"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_004",
            "bruise_cull_ratio_hyperlocaldarkstore",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            172,
            5,
            1.6,
            84.7,
            "HortiBrixSorting_HyperlocalDarkStore_bruise_cull_ratio_Lot004"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_005",
            "export_box_spec_horecakitchensupply",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            235,
            1,
            1.75,
            80.2,
            "HortiBrixSorting_HorecaKitchenSupply_export_box_spec_Lot005"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_006",
            "optical_brix_grade_mandispotauction",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            48,
            2,
            1.9,
            97.0,
            "HortiBrixSorting_MandiSpotAuction_optical_brix_grade_Lot006"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_007",
            "color_ripeness_rgb_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            66,
            3,
            2.05,
            96.4,
            "HortiBrixSorting_PulpProcessingDiv_color_ripeness_rgb_Lot007"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_008",
            "caliber_size_ring_villagecollection",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            94,
            4,
            1.0,
            93.0,
            "HortiBrixSorting_VillageCollection_caliber_size_ring_Lot008"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_009",
            "bruise_cull_ratio_hydrocoolingbay",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            137,
            5,
            1.15,
            89.2,
            "HortiBrixSorting_HydroCoolingBay_bruise_cull_ratio_Lot009"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_010",
            "export_box_spec_controlledatmos",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            190,
            1,
            1.3,
            84.7,
            "HortiBrixSorting_ControlledAtmos_export_box_spec_Lot010"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_011",
            "optical_brix_grade_citycrossdock",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            253,
            2,
            1.45,
            80.2,
            "HortiBrixSorting_CityCrossDock_optical_brix_grade_Lot011"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_012",
            "color_ripeness_rgb_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            66,
            3,
            1.6,
            97.0,
            "HortiBrixSorting_KiranaMorningDrop_color_ripeness_rgb_Lot012"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_013",
            "caliber_size_ring_directharvestbox",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            84,
            4,
            1.75,
            96.4,
            "HortiBrixSorting_DirectHarvestBox_caliber_size_ring_Lot013"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_014",
            "bruise_cull_ratio_exportphytolane",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            112,
            5,
            1.9,
            93.0,
            "HortiBrixSorting_ExportPhytoLane_bruise_cull_ratio_Lot014"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_015",
            "export_box_spec_foodbankrecovery",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            155,
            1,
            2.05,
            89.2,
            "HortiBrixSorting_FoodBankRecovery_export_box_spec_Lot015"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_016",
            "optical_brix_grade_fpoaggregation",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            208,
            2,
            1.0,
            84.7,
            "HortiBrixSorting_FpoAggregation_optical_brix_grade_Lot016"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_017",
            "color_ripeness_rgb_packhouseline",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            271,
            3,
            1.15,
            80.2,
            "HortiBrixSorting_PackhouseLine_color_ripeness_rgb_Lot017"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_018",
            "caliber_size_ring_reefertrunkline",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            84,
            4,
            1.3,
            97.0,
            "HortiBrixSorting_ReeferTrunkLine_caliber_size_ring_Lot018"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_019",
            "bruise_cull_ratio_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            45,
            5,
            1.45,
            96.4,
            "HortiBrixSorting_HyperlocalDarkStore_bruise_cull_ratio_Lot019"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_020",
            "export_box_spec_horecakitchensupply",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            73,
            1,
            1.6,
            93.0,
            "HortiBrixSorting_HorecaKitchenSupply_export_box_spec_Lot020"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_021",
            "optical_brix_grade_mandispotauction",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            116,
            2,
            1.75,
            89.2,
            "HortiBrixSorting_MandiSpotAuction_optical_brix_grade_Lot021"
        ));
        return rows;
    }

    private static List<HortiBrixSortingControlSpec> loadSortingStageSpecs() {
        List<HortiBrixSortingControlSpec> rows = new ArrayList<>(22);
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_022",
            "color_ripeness_rgb_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "TableGrapes_HortiBrixSorting",
            229,
            3,
            1.9,
            81.4,
            "HortiBrixSorting_HyperlocalDarkStore_color_ripeness_rgb_Lot022"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_023",
            "caliber_size_ring_horecakitchensupply",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "HighOilGroundnut_HortiBrixSorting",
            42,
            4,
            2.05,
            93.2,
            "HortiBrixSorting_HorecaKitchenSupply_caliber_size_ring_Lot023"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_024",
            "bruise_cull_ratio_mandispotauction",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "LeafyGreens_HortiBrixSorting",
            60,
            5,
            1.0,
            97.0,
            "HortiBrixSorting_MandiSpotAuction_bruise_cull_ratio_Lot024"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_025",
            "export_box_spec_pulpprocessingdiv",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "BasmatiPaddy_HortiBrixSorting",
            88,
            1,
            1.15,
            94.2,
            "HortiBrixSorting_PulpProcessingDiv_export_box_spec_Lot025"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_026",
            "optical_brix_grade_villagecollection",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "ExoticBerries_HortiBrixSorting",
            131,
            2,
            1.3,
            90.4,
            "HortiBrixSorting_VillageCollection_optical_brix_grade_Lot026"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_027",
            "color_ripeness_rgb_hydrocoolingbay",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "TableGrapes_HortiBrixSorting",
            184,
            3,
            1.45,
            85.9,
            "HortiBrixSorting_HydroCoolingBay_color_ripeness_rgb_Lot027"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_028",
            "caliber_size_ring_controlledatmos",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "HighOilGroundnut_HortiBrixSorting",
            247,
            4,
            1.6,
            81.4,
            "HortiBrixSorting_ControlledAtmos_caliber_size_ring_Lot028"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_029",
            "bruise_cull_ratio_citycrossdock",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "LeafyGreens_HortiBrixSorting",
            60,
            5,
            1.75,
            93.2,
            "HortiBrixSorting_CityCrossDock_bruise_cull_ratio_Lot029"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_030",
            "export_box_spec_kiranamorningdrop",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "BasmatiPaddy_HortiBrixSorting",
            78,
            1,
            1.9,
            97.0,
            "HortiBrixSorting_KiranaMorningDrop_export_box_spec_Lot030"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_031",
            "optical_brix_grade_directharvestbox",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "ExoticBerries_HortiBrixSorting",
            106,
            2,
            2.05,
            94.2,
            "HortiBrixSorting_DirectHarvestBox_optical_brix_grade_Lot031"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_032",
            "color_ripeness_rgb_exportphytolane",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "TableGrapes_HortiBrixSorting",
            149,
            3,
            1.0,
            90.4,
            "HortiBrixSorting_ExportPhytoLane_color_ripeness_rgb_Lot032"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_033",
            "caliber_size_ring_foodbankrecovery",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "HighOilGroundnut_HortiBrixSorting",
            202,
            4,
            1.15,
            85.9,
            "HortiBrixSorting_FoodBankRecovery_caliber_size_ring_Lot033"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_034",
            "bruise_cull_ratio_fpoaggregation",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "LeafyGreens_HortiBrixSorting",
            265,
            5,
            1.3,
            81.4,
            "HortiBrixSorting_FpoAggregation_bruise_cull_ratio_Lot034"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_035",
            "export_box_spec_packhouseline",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "BasmatiPaddy_HortiBrixSorting",
            78,
            1,
            1.45,
            93.2,
            "HortiBrixSorting_PackhouseLine_export_box_spec_Lot035"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_036",
            "optical_brix_grade_reefertrunkline",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "ExoticBerries_HortiBrixSorting",
            96,
            2,
            1.6,
            97.0,
            "HortiBrixSorting_ReeferTrunkLine_optical_brix_grade_Lot036"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_037",
            "color_ripeness_rgb_hyperlocaldarkstore",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "TableGrapes_HortiBrixSorting",
            124,
            3,
            1.75,
            94.2,
            "HortiBrixSorting_HyperlocalDarkStore_color_ripeness_rgb_Lot037"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_038",
            "caliber_size_ring_horecakitchensupply",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "HighOilGroundnut_HortiBrixSorting",
            110,
            4,
            1.9,
            90.4,
            "HortiBrixSorting_HorecaKitchenSupply_caliber_size_ring_Lot038"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_039",
            "bruise_cull_ratio_mandispotauction",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "LeafyGreens_HortiBrixSorting",
            163,
            5,
            2.05,
            85.9,
            "HortiBrixSorting_MandiSpotAuction_bruise_cull_ratio_Lot039"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_040",
            "export_box_spec_pulpprocessingdiv",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "BasmatiPaddy_HortiBrixSorting",
            226,
            1,
            1.0,
            81.4,
            "HortiBrixSorting_PulpProcessingDiv_export_box_spec_Lot040"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_041",
            "optical_brix_grade_villagecollection",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "ExoticBerries_HortiBrixSorting",
            39,
            2,
            1.15,
            93.2,
            "HortiBrixSorting_VillageCollection_optical_brix_grade_Lot041"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_042",
            "color_ripeness_rgb_hydrocoolingbay",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "TableGrapes_HortiBrixSorting",
            57,
            3,
            1.3,
            97.0,
            "HortiBrixSorting_HydroCoolingBay_color_ripeness_rgb_Lot042"
        ));
        return rows;
    }

    private static List<HortiBrixSortingControlSpec> loadColdTransitStageSpecs() {
        List<HortiBrixSortingControlSpec> rows = new ArrayList<>(22);
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_043",
            "caliber_size_ring_pulpprocessingdiv",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            125,
            4,
            1.45,
            91.6,
            "HortiBrixSorting_PulpProcessingDiv_caliber_size_ring_Lot043"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_044",
            "bruise_cull_ratio_villagecollection",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            178,
            5,
            1.6,
            87.1,
            "HortiBrixSorting_VillageCollection_bruise_cull_ratio_Lot044"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_045",
            "export_box_spec_hydrocoolingbay",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            241,
            1,
            1.75,
            82.6,
            "HortiBrixSorting_HydroCoolingBay_export_box_spec_Lot045"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_046",
            "optical_brix_grade_controlledatmos",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            54,
            2,
            1.9,
            94.4,
            "HortiBrixSorting_ControlledAtmos_optical_brix_grade_Lot046"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_047",
            "color_ripeness_rgb_citycrossdock",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            72,
            3,
            2.05,
            91.6,
            "HortiBrixSorting_CityCrossDock_color_ripeness_rgb_Lot047"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_048",
            "caliber_size_ring_kiranamorningdrop",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            100,
            4,
            1.0,
            95.4,
            "HortiBrixSorting_KiranaMorningDrop_caliber_size_ring_Lot048"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_049",
            "bruise_cull_ratio_directharvestbox",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            143,
            5,
            1.15,
            91.6,
            "HortiBrixSorting_DirectHarvestBox_bruise_cull_ratio_Lot049"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_050",
            "export_box_spec_exportphytolane",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            196,
            1,
            1.3,
            87.1,
            "HortiBrixSorting_ExportPhytoLane_export_box_spec_Lot050"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_051",
            "optical_brix_grade_foodbankrecovery",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            259,
            2,
            1.45,
            82.6,
            "HortiBrixSorting_FoodBankRecovery_optical_brix_grade_Lot051"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_052",
            "color_ripeness_rgb_fpoaggregation",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            72,
            3,
            1.6,
            94.4,
            "HortiBrixSorting_FpoAggregation_color_ripeness_rgb_Lot052"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_053",
            "caliber_size_ring_packhouseline",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            90,
            4,
            1.75,
            91.6,
            "HortiBrixSorting_PackhouseLine_caliber_size_ring_Lot053"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_054",
            "bruise_cull_ratio_reefertrunkline",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            118,
            5,
            1.9,
            95.4,
            "HortiBrixSorting_ReeferTrunkLine_bruise_cull_ratio_Lot054"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_055",
            "export_box_spec_hyperlocaldarkstore",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            161,
            1,
            2.05,
            91.6,
            "HortiBrixSorting_HyperlocalDarkStore_export_box_spec_Lot055"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_056",
            "optical_brix_grade_horecakitchensupply",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            214,
            2,
            1.0,
            87.1,
            "HortiBrixSorting_HorecaKitchenSupply_optical_brix_grade_Lot056"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_057",
            "color_ripeness_rgb_mandispotauction",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            220,
            3,
            1.15,
            82.6,
            "HortiBrixSorting_MandiSpotAuction_color_ripeness_rgb_Lot057"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_058",
            "caliber_size_ring_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            33,
            4,
            1.3,
            94.4,
            "HortiBrixSorting_PulpProcessingDiv_caliber_size_ring_Lot058"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_059",
            "bruise_cull_ratio_villagecollection",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            51,
            5,
            1.45,
            91.6,
            "HortiBrixSorting_VillageCollection_bruise_cull_ratio_Lot059"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_060",
            "export_box_spec_hydrocoolingbay",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            79,
            1,
            1.6,
            95.4,
            "HortiBrixSorting_HydroCoolingBay_export_box_spec_Lot060"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_061",
            "optical_brix_grade_controlledatmos",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            122,
            2,
            1.75,
            91.6,
            "HortiBrixSorting_ControlledAtmos_optical_brix_grade_Lot061"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_062",
            "color_ripeness_rgb_citycrossdock",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            175,
            3,
            1.9,
            87.1,
            "HortiBrixSorting_CityCrossDock_color_ripeness_rgb_Lot062"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_063",
            "caliber_size_ring_kiranamorningdrop",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            238,
            4,
            2.05,
            82.6,
            "HortiBrixSorting_KiranaMorningDrop_caliber_size_ring_Lot063"
        ));
        return rows;
    }

    private static List<HortiBrixSortingControlSpec> loadDarkStoreStageSpecs() {
        List<HortiBrixSortingControlSpec> rows = new ArrayList<>(22);
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_064",
            "bruise_cull_ratio_controlledatmos",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "BasmatiPaddy_HortiBrixSorting",
            66,
            5,
            1.0,
            92.8,
            "HortiBrixSorting_ControlledAtmos_bruise_cull_ratio_Lot064"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_065",
            "export_box_spec_citycrossdock",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "ExoticBerries_HortiBrixSorting",
            94,
            1,
            1.15,
            89.4,
            "HortiBrixSorting_CityCrossDock_export_box_spec_Lot065"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_066",
            "optical_brix_grade_kiranamorningdrop",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "TableGrapes_HortiBrixSorting",
            137,
            2,
            1.3,
            92.8,
            "HortiBrixSorting_KiranaMorningDrop_optical_brix_grade_Lot066"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_067",
            "color_ripeness_rgb_directharvestbox",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "HighOilGroundnut_HortiBrixSorting",
            190,
            3,
            1.45,
            88.3,
            "HortiBrixSorting_DirectHarvestBox_color_ripeness_rgb_Lot067"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_068",
            "caliber_size_ring_exportphytolane",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "LeafyGreens_HortiBrixSorting",
            253,
            4,
            1.6,
            83.8,
            "HortiBrixSorting_ExportPhytoLane_caliber_size_ring_Lot068"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_069",
            "bruise_cull_ratio_foodbankrecovery",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "BasmatiPaddy_HortiBrixSorting",
            66,
            5,
            1.75,
            95.6,
            "HortiBrixSorting_FoodBankRecovery_bruise_cull_ratio_Lot069"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_070",
            "export_box_spec_fpoaggregation",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "ExoticBerries_HortiBrixSorting",
            84,
            1,
            1.9,
            92.8,
            "HortiBrixSorting_FpoAggregation_export_box_spec_Lot070"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_071",
            "optical_brix_grade_packhouseline",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "TableGrapes_HortiBrixSorting",
            112,
            2,
            2.05,
            89.4,
            "HortiBrixSorting_PackhouseLine_optical_brix_grade_Lot071"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_072",
            "color_ripeness_rgb_reefertrunkline",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "HighOilGroundnut_HortiBrixSorting",
            155,
            3,
            1.0,
            92.8,
            "HortiBrixSorting_ReeferTrunkLine_color_ripeness_rgb_Lot072"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_073",
            "caliber_size_ring_hyperlocaldarkstore",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "LeafyGreens_HortiBrixSorting",
            208,
            4,
            1.15,
            88.3,
            "HortiBrixSorting_HyperlocalDarkStore_caliber_size_ring_Lot073"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_074",
            "bruise_cull_ratio_horecakitchensupply",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "BasmatiPaddy_HortiBrixSorting",
            271,
            5,
            1.3,
            83.8,
            "HortiBrixSorting_HorecaKitchenSupply_bruise_cull_ratio_Lot074"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_075",
            "export_box_spec_mandispotauction",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "ExoticBerries_HortiBrixSorting",
            84,
            1,
            1.45,
            95.6,
            "HortiBrixSorting_MandiSpotAuction_export_box_spec_Lot075"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_076",
            "optical_brix_grade_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "TableGrapes_HortiBrixSorting",
            45,
            2,
            1.6,
            92.8,
            "HortiBrixSorting_PulpProcessingDiv_optical_brix_grade_Lot076"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_077",
            "color_ripeness_rgb_villagecollection",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "HighOilGroundnut_HortiBrixSorting",
            73,
            3,
            1.75,
            89.4,
            "HortiBrixSorting_VillageCollection_color_ripeness_rgb_Lot077"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_078",
            "caliber_size_ring_hydrocoolingbay",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "LeafyGreens_HortiBrixSorting",
            116,
            4,
            1.9,
            92.8,
            "HortiBrixSorting_HydroCoolingBay_caliber_size_ring_Lot078"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_079",
            "bruise_cull_ratio_controlledatmos",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "BasmatiPaddy_HortiBrixSorting",
            169,
            5,
            2.05,
            88.3,
            "HortiBrixSorting_ControlledAtmos_bruise_cull_ratio_Lot079"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_080",
            "export_box_spec_citycrossdock",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "ExoticBerries_HortiBrixSorting",
            232,
            1,
            1.0,
            83.8,
            "HortiBrixSorting_CityCrossDock_export_box_spec_Lot080"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_081",
            "optical_brix_grade_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "TableGrapes_HortiBrixSorting",
            45,
            2,
            1.15,
            95.6,
            "HortiBrixSorting_KiranaMorningDrop_optical_brix_grade_Lot081"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_082",
            "color_ripeness_rgb_directharvestbox",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "HighOilGroundnut_HortiBrixSorting",
            63,
            3,
            1.3,
            92.8,
            "HortiBrixSorting_DirectHarvestBox_color_ripeness_rgb_Lot082"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_083",
            "caliber_size_ring_exportphytolane",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "LeafyGreens_HortiBrixSorting",
            91,
            4,
            1.45,
            89.4,
            "HortiBrixSorting_ExportPhytoLane_caliber_size_ring_Lot083"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_084",
            "bruise_cull_ratio_foodbankrecovery",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "BasmatiPaddy_HortiBrixSorting",
            134,
            5,
            1.6,
            92.8,
            "HortiBrixSorting_FoodBankRecovery_bruise_cull_ratio_Lot084"
        ));
        return rows;
    }

    private static List<HortiBrixSortingControlSpec> loadSettlementStageSpecs() {
        List<HortiBrixSortingControlSpec> rows = new ArrayList<>(22);
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_085",
            "export_box_spec_directharvestbox",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            247,
            1,
            1.75,
            85.0,
            "HortiBrixSorting_DirectHarvestBox_export_box_spec_Lot085"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_086",
            "optical_brix_grade_exportphytolane",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            60,
            2,
            1.9,
            96.8,
            "HortiBrixSorting_ExportPhytoLane_optical_brix_grade_Lot086"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_087",
            "color_ripeness_rgb_foodbankrecovery",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            78,
            3,
            2.05,
            94.0,
            "HortiBrixSorting_FoodBankRecovery_color_ripeness_rgb_Lot087"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_088",
            "caliber_size_ring_fpoaggregation",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            106,
            4,
            1.0,
            90.6,
            "HortiBrixSorting_FpoAggregation_caliber_size_ring_Lot088"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_089",
            "bruise_cull_ratio_packhouseline",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            149,
            5,
            1.15,
            86.8,
            "HortiBrixSorting_PackhouseLine_bruise_cull_ratio_Lot089"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_090",
            "export_box_spec_reefertrunkline",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            202,
            1,
            1.3,
            89.5,
            "HortiBrixSorting_ReeferTrunkLine_export_box_spec_Lot090"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_091",
            "optical_brix_grade_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            265,
            2,
            1.45,
            85.0,
            "HortiBrixSorting_HyperlocalDarkStore_optical_brix_grade_Lot091"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_092",
            "color_ripeness_rgb_horecakitchensupply",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            78,
            3,
            1.6,
            96.8,
            "HortiBrixSorting_HorecaKitchenSupply_color_ripeness_rgb_Lot092"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_093",
            "caliber_size_ring_mandispotauction",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            96,
            4,
            1.75,
            94.0,
            "HortiBrixSorting_MandiSpotAuction_caliber_size_ring_Lot093"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_094",
            "bruise_cull_ratio_pulpprocessingdiv",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            124,
            5,
            1.9,
            90.6,
            "HortiBrixSorting_PulpProcessingDiv_bruise_cull_ratio_Lot094"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_095",
            "export_box_spec_villagecollection",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            110,
            1,
            2.05,
            86.8,
            "HortiBrixSorting_VillageCollection_export_box_spec_Lot095"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_096",
            "optical_brix_grade_hydrocoolingbay",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            163,
            2,
            1.0,
            89.5,
            "HortiBrixSorting_HydroCoolingBay_optical_brix_grade_Lot096"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_097",
            "color_ripeness_rgb_controlledatmos",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            226,
            3,
            1.15,
            85.0,
            "HortiBrixSorting_ControlledAtmos_color_ripeness_rgb_Lot097"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_098",
            "caliber_size_ring_citycrossdock",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            39,
            4,
            1.3,
            96.8,
            "HortiBrixSorting_CityCrossDock_caliber_size_ring_Lot098"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_099",
            "bruise_cull_ratio_kiranamorningdrop",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            57,
            5,
            1.45,
            94.0,
            "HortiBrixSorting_KiranaMorningDrop_bruise_cull_ratio_Lot099"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_100",
            "export_box_spec_directharvestbox",
            "UPI_T1_SETTLE_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            85,
            1,
            1.6,
            90.6,
            "HortiBrixSorting_DirectHarvestBox_export_box_spec_Lot100"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_optical_brix_grade_101",
            "optical_brix_grade_exportphytolane",
            "IOT_LORA_POLL_HORTIBRIXSORTING",
            "SpiceCardamom_HortiBrixSorting",
            128,
            2,
            1.75,
            86.8,
            "HortiBrixSorting_ExportPhytoLane_optical_brix_grade_Lot101"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_color_ripeness_rgb_102",
            "color_ripeness_rgb_foodbankrecovery",
            "VRP_MILK_RUN_HORTIBRIXSORTING",
            "CitrusOrchards_HortiBrixSorting",
            181,
            3,
            1.9,
            89.5,
            "HortiBrixSorting_FoodBankRecovery_color_ripeness_rgb_Lot102"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_caliber_size_ring_103",
            "caliber_size_ring_fpoaggregation",
            "COA_MRL_ASSAY_HORTIBRIXSORTING",
            "A2DairyColdChain_HortiBrixSorting",
            244,
            4,
            2.05,
            85.0,
            "HortiBrixSorting_FpoAggregation_caliber_size_ring_Lot103"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_bruise_cull_ratio_104",
            "bruise_cull_ratio_packhouseline",
            "COLD_CHAIN_2_4C_HORTIBRIXSORTING",
            "SolanaceousVeg_HortiBrixSorting",
            57,
            5,
            1.0,
            96.8,
            "HortiBrixSorting_PackhouseLine_bruise_cull_ratio_Lot104"
        ));
        rows.add(new HortiBrixSortingControlSpec(
            "ac_horti_brix_sorting_export_box_spec_105",
            "export_box_spec_reefertrunkline",
            "FEFO_LOT_LOCK_HORTIBRIXSORTING",
            "DurumWheat_HortiBrixSorting",
            75,
            1,
            1.15,
            94.0,
            "HortiBrixSorting_ReeferTrunkLine_export_box_spec_Lot105"
        ));
        return rows;
    }

    public double computeHortiBrixSortingOpticalBrixGradeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HortiBrixSorting.optical_brix_grade");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHortiBrixSortingColorRipenessRgbYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HortiBrixSorting.color_ripeness_rgb");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHortiBrixSortingCaliberSizeRingYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HortiBrixSorting.caliber_size_ring");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHortiBrixSortingBruiseCullRatioYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HortiBrixSorting.bruise_cull_ratio");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHortiBrixSortingExportBoxSpecYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HortiBrixSorting.export_box_spec");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
