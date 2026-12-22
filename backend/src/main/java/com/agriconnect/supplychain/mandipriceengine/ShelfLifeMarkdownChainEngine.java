package com.agriconnect.supplychain.mandipriceengine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ShelfLifeMarkdownChainEngine {

    public record ShelfLifeMarkdownControlSpec(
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

    public record ShelfLifeMarkdownComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ShelfLifeMarkdownControlSpec> exceptionsFound
    ) {}

    private final Map<String, ShelfLifeMarkdownControlSpec> specLedger = new LinkedHashMap<>();

    public ShelfLifeMarkdownChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ShelfLifeMarkdownControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ShelfLifeMarkdownComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ShelfLifeMarkdownControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ShelfLifeMarkdownComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ShelfLifeMarkdownControlSpec> loadHarvestStageSpecs() {
        List<ShelfLifeMarkdownControlSpec> rows = new ArrayList<>(22);
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_001",
            "leafy_green_ttl_18h_fpoaggregation",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            48,
            2,
            1.15,
            96.4,
            "ShelfLifeMarkdown_FpoAggregation_leafy_green_ttl_18h_Lot001"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_002",
            "ripeness_curve_cut_packhouseline",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            76,
            3,
            1.3,
            93.0,
            "ShelfLifeMarkdown_PackhouseLine_ripeness_curve_cut_Lot002"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_003",
            "evening_flash_tier_reefertrunkline",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            119,
            4,
            1.45,
            89.2,
            "ShelfLifeMarkdown_ReeferTrunkLine_evening_flash_tier_Lot003"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_004",
            "zero_landfill_donate_hyperlocaldarkstore",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            172,
            5,
            1.6,
            84.7,
            "ShelfLifeMarkdown_HyperlocalDarkStore_zero_landfill_donate_Lot004"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_005",
            "margin_floor_guard_horecakitchensupply",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            235,
            1,
            1.75,
            80.2,
            "ShelfLifeMarkdown_HorecaKitchenSupply_margin_floor_guard_Lot005"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_006",
            "leafy_green_ttl_18h_mandispotauction",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            48,
            2,
            1.9,
            97.0,
            "ShelfLifeMarkdown_MandiSpotAuction_leafy_green_ttl_18h_Lot006"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_007",
            "ripeness_curve_cut_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            66,
            3,
            2.05,
            96.4,
            "ShelfLifeMarkdown_PulpProcessingDiv_ripeness_curve_cut_Lot007"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_008",
            "evening_flash_tier_villagecollection",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            94,
            4,
            1.0,
            93.0,
            "ShelfLifeMarkdown_VillageCollection_evening_flash_tier_Lot008"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_009",
            "zero_landfill_donate_hydrocoolingbay",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            137,
            5,
            1.15,
            89.2,
            "ShelfLifeMarkdown_HydroCoolingBay_zero_landfill_donate_Lot009"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_010",
            "margin_floor_guard_controlledatmos",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            190,
            1,
            1.3,
            84.7,
            "ShelfLifeMarkdown_ControlledAtmos_margin_floor_guard_Lot010"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_011",
            "leafy_green_ttl_18h_citycrossdock",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            253,
            2,
            1.45,
            80.2,
            "ShelfLifeMarkdown_CityCrossDock_leafy_green_ttl_18h_Lot011"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_012",
            "ripeness_curve_cut_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            66,
            3,
            1.6,
            97.0,
            "ShelfLifeMarkdown_KiranaMorningDrop_ripeness_curve_cut_Lot012"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_013",
            "evening_flash_tier_directharvestbox",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            84,
            4,
            1.75,
            96.4,
            "ShelfLifeMarkdown_DirectHarvestBox_evening_flash_tier_Lot013"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_014",
            "zero_landfill_donate_exportphytolane",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            112,
            5,
            1.9,
            93.0,
            "ShelfLifeMarkdown_ExportPhytoLane_zero_landfill_donate_Lot014"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_015",
            "margin_floor_guard_foodbankrecovery",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            155,
            1,
            2.05,
            89.2,
            "ShelfLifeMarkdown_FoodBankRecovery_margin_floor_guard_Lot015"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_016",
            "leafy_green_ttl_18h_fpoaggregation",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            208,
            2,
            1.0,
            84.7,
            "ShelfLifeMarkdown_FpoAggregation_leafy_green_ttl_18h_Lot016"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_017",
            "ripeness_curve_cut_packhouseline",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            271,
            3,
            1.15,
            80.2,
            "ShelfLifeMarkdown_PackhouseLine_ripeness_curve_cut_Lot017"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_018",
            "evening_flash_tier_reefertrunkline",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            84,
            4,
            1.3,
            97.0,
            "ShelfLifeMarkdown_ReeferTrunkLine_evening_flash_tier_Lot018"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_019",
            "zero_landfill_donate_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            45,
            5,
            1.45,
            96.4,
            "ShelfLifeMarkdown_HyperlocalDarkStore_zero_landfill_donate_Lot019"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_020",
            "margin_floor_guard_horecakitchensupply",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            73,
            1,
            1.6,
            93.0,
            "ShelfLifeMarkdown_HorecaKitchenSupply_margin_floor_guard_Lot020"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_021",
            "leafy_green_ttl_18h_mandispotauction",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            116,
            2,
            1.75,
            89.2,
            "ShelfLifeMarkdown_MandiSpotAuction_leafy_green_ttl_18h_Lot021"
        ));
        return rows;
    }

    private static List<ShelfLifeMarkdownControlSpec> loadSortingStageSpecs() {
        List<ShelfLifeMarkdownControlSpec> rows = new ArrayList<>(22);
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_022",
            "ripeness_curve_cut_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "TableGrapes_ShelfLifeMarkdown",
            229,
            3,
            1.9,
            81.4,
            "ShelfLifeMarkdown_HyperlocalDarkStore_ripeness_curve_cut_Lot022"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_023",
            "evening_flash_tier_horecakitchensupply",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "HighOilGroundnut_ShelfLifeMarkdown",
            42,
            4,
            2.05,
            93.2,
            "ShelfLifeMarkdown_HorecaKitchenSupply_evening_flash_tier_Lot023"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_024",
            "zero_landfill_donate_mandispotauction",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "LeafyGreens_ShelfLifeMarkdown",
            60,
            5,
            1.0,
            97.0,
            "ShelfLifeMarkdown_MandiSpotAuction_zero_landfill_donate_Lot024"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_025",
            "margin_floor_guard_pulpprocessingdiv",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "BasmatiPaddy_ShelfLifeMarkdown",
            88,
            1,
            1.15,
            94.2,
            "ShelfLifeMarkdown_PulpProcessingDiv_margin_floor_guard_Lot025"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_026",
            "leafy_green_ttl_18h_villagecollection",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "ExoticBerries_ShelfLifeMarkdown",
            131,
            2,
            1.3,
            90.4,
            "ShelfLifeMarkdown_VillageCollection_leafy_green_ttl_18h_Lot026"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_027",
            "ripeness_curve_cut_hydrocoolingbay",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "TableGrapes_ShelfLifeMarkdown",
            184,
            3,
            1.45,
            85.9,
            "ShelfLifeMarkdown_HydroCoolingBay_ripeness_curve_cut_Lot027"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_028",
            "evening_flash_tier_controlledatmos",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "HighOilGroundnut_ShelfLifeMarkdown",
            247,
            4,
            1.6,
            81.4,
            "ShelfLifeMarkdown_ControlledAtmos_evening_flash_tier_Lot028"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_029",
            "zero_landfill_donate_citycrossdock",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "LeafyGreens_ShelfLifeMarkdown",
            60,
            5,
            1.75,
            93.2,
            "ShelfLifeMarkdown_CityCrossDock_zero_landfill_donate_Lot029"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_030",
            "margin_floor_guard_kiranamorningdrop",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "BasmatiPaddy_ShelfLifeMarkdown",
            78,
            1,
            1.9,
            97.0,
            "ShelfLifeMarkdown_KiranaMorningDrop_margin_floor_guard_Lot030"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_031",
            "leafy_green_ttl_18h_directharvestbox",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "ExoticBerries_ShelfLifeMarkdown",
            106,
            2,
            2.05,
            94.2,
            "ShelfLifeMarkdown_DirectHarvestBox_leafy_green_ttl_18h_Lot031"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_032",
            "ripeness_curve_cut_exportphytolane",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "TableGrapes_ShelfLifeMarkdown",
            149,
            3,
            1.0,
            90.4,
            "ShelfLifeMarkdown_ExportPhytoLane_ripeness_curve_cut_Lot032"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_033",
            "evening_flash_tier_foodbankrecovery",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "HighOilGroundnut_ShelfLifeMarkdown",
            202,
            4,
            1.15,
            85.9,
            "ShelfLifeMarkdown_FoodBankRecovery_evening_flash_tier_Lot033"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_034",
            "zero_landfill_donate_fpoaggregation",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "LeafyGreens_ShelfLifeMarkdown",
            265,
            5,
            1.3,
            81.4,
            "ShelfLifeMarkdown_FpoAggregation_zero_landfill_donate_Lot034"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_035",
            "margin_floor_guard_packhouseline",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "BasmatiPaddy_ShelfLifeMarkdown",
            78,
            1,
            1.45,
            93.2,
            "ShelfLifeMarkdown_PackhouseLine_margin_floor_guard_Lot035"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_036",
            "leafy_green_ttl_18h_reefertrunkline",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "ExoticBerries_ShelfLifeMarkdown",
            96,
            2,
            1.6,
            97.0,
            "ShelfLifeMarkdown_ReeferTrunkLine_leafy_green_ttl_18h_Lot036"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_037",
            "ripeness_curve_cut_hyperlocaldarkstore",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "TableGrapes_ShelfLifeMarkdown",
            124,
            3,
            1.75,
            94.2,
            "ShelfLifeMarkdown_HyperlocalDarkStore_ripeness_curve_cut_Lot037"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_038",
            "evening_flash_tier_horecakitchensupply",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "HighOilGroundnut_ShelfLifeMarkdown",
            110,
            4,
            1.9,
            90.4,
            "ShelfLifeMarkdown_HorecaKitchenSupply_evening_flash_tier_Lot038"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_039",
            "zero_landfill_donate_mandispotauction",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "LeafyGreens_ShelfLifeMarkdown",
            163,
            5,
            2.05,
            85.9,
            "ShelfLifeMarkdown_MandiSpotAuction_zero_landfill_donate_Lot039"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_040",
            "margin_floor_guard_pulpprocessingdiv",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "BasmatiPaddy_ShelfLifeMarkdown",
            226,
            1,
            1.0,
            81.4,
            "ShelfLifeMarkdown_PulpProcessingDiv_margin_floor_guard_Lot040"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_041",
            "leafy_green_ttl_18h_villagecollection",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "ExoticBerries_ShelfLifeMarkdown",
            39,
            2,
            1.15,
            93.2,
            "ShelfLifeMarkdown_VillageCollection_leafy_green_ttl_18h_Lot041"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_042",
            "ripeness_curve_cut_hydrocoolingbay",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "TableGrapes_ShelfLifeMarkdown",
            57,
            3,
            1.3,
            97.0,
            "ShelfLifeMarkdown_HydroCoolingBay_ripeness_curve_cut_Lot042"
        ));
        return rows;
    }

    private static List<ShelfLifeMarkdownControlSpec> loadColdTransitStageSpecs() {
        List<ShelfLifeMarkdownControlSpec> rows = new ArrayList<>(22);
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_043",
            "evening_flash_tier_pulpprocessingdiv",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            125,
            4,
            1.45,
            91.6,
            "ShelfLifeMarkdown_PulpProcessingDiv_evening_flash_tier_Lot043"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_044",
            "zero_landfill_donate_villagecollection",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            178,
            5,
            1.6,
            87.1,
            "ShelfLifeMarkdown_VillageCollection_zero_landfill_donate_Lot044"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_045",
            "margin_floor_guard_hydrocoolingbay",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            241,
            1,
            1.75,
            82.6,
            "ShelfLifeMarkdown_HydroCoolingBay_margin_floor_guard_Lot045"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_046",
            "leafy_green_ttl_18h_controlledatmos",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            54,
            2,
            1.9,
            94.4,
            "ShelfLifeMarkdown_ControlledAtmos_leafy_green_ttl_18h_Lot046"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_047",
            "ripeness_curve_cut_citycrossdock",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            72,
            3,
            2.05,
            91.6,
            "ShelfLifeMarkdown_CityCrossDock_ripeness_curve_cut_Lot047"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_048",
            "evening_flash_tier_kiranamorningdrop",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            100,
            4,
            1.0,
            95.4,
            "ShelfLifeMarkdown_KiranaMorningDrop_evening_flash_tier_Lot048"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_049",
            "zero_landfill_donate_directharvestbox",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            143,
            5,
            1.15,
            91.6,
            "ShelfLifeMarkdown_DirectHarvestBox_zero_landfill_donate_Lot049"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_050",
            "margin_floor_guard_exportphytolane",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            196,
            1,
            1.3,
            87.1,
            "ShelfLifeMarkdown_ExportPhytoLane_margin_floor_guard_Lot050"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_051",
            "leafy_green_ttl_18h_foodbankrecovery",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            259,
            2,
            1.45,
            82.6,
            "ShelfLifeMarkdown_FoodBankRecovery_leafy_green_ttl_18h_Lot051"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_052",
            "ripeness_curve_cut_fpoaggregation",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            72,
            3,
            1.6,
            94.4,
            "ShelfLifeMarkdown_FpoAggregation_ripeness_curve_cut_Lot052"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_053",
            "evening_flash_tier_packhouseline",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            90,
            4,
            1.75,
            91.6,
            "ShelfLifeMarkdown_PackhouseLine_evening_flash_tier_Lot053"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_054",
            "zero_landfill_donate_reefertrunkline",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            118,
            5,
            1.9,
            95.4,
            "ShelfLifeMarkdown_ReeferTrunkLine_zero_landfill_donate_Lot054"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_055",
            "margin_floor_guard_hyperlocaldarkstore",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            161,
            1,
            2.05,
            91.6,
            "ShelfLifeMarkdown_HyperlocalDarkStore_margin_floor_guard_Lot055"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_056",
            "leafy_green_ttl_18h_horecakitchensupply",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            214,
            2,
            1.0,
            87.1,
            "ShelfLifeMarkdown_HorecaKitchenSupply_leafy_green_ttl_18h_Lot056"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_057",
            "ripeness_curve_cut_mandispotauction",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            220,
            3,
            1.15,
            82.6,
            "ShelfLifeMarkdown_MandiSpotAuction_ripeness_curve_cut_Lot057"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_058",
            "evening_flash_tier_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            33,
            4,
            1.3,
            94.4,
            "ShelfLifeMarkdown_PulpProcessingDiv_evening_flash_tier_Lot058"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_059",
            "zero_landfill_donate_villagecollection",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            51,
            5,
            1.45,
            91.6,
            "ShelfLifeMarkdown_VillageCollection_zero_landfill_donate_Lot059"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_060",
            "margin_floor_guard_hydrocoolingbay",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            79,
            1,
            1.6,
            95.4,
            "ShelfLifeMarkdown_HydroCoolingBay_margin_floor_guard_Lot060"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_061",
            "leafy_green_ttl_18h_controlledatmos",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            122,
            2,
            1.75,
            91.6,
            "ShelfLifeMarkdown_ControlledAtmos_leafy_green_ttl_18h_Lot061"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_062",
            "ripeness_curve_cut_citycrossdock",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            175,
            3,
            1.9,
            87.1,
            "ShelfLifeMarkdown_CityCrossDock_ripeness_curve_cut_Lot062"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_063",
            "evening_flash_tier_kiranamorningdrop",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            238,
            4,
            2.05,
            82.6,
            "ShelfLifeMarkdown_KiranaMorningDrop_evening_flash_tier_Lot063"
        ));
        return rows;
    }

    private static List<ShelfLifeMarkdownControlSpec> loadDarkStoreStageSpecs() {
        List<ShelfLifeMarkdownControlSpec> rows = new ArrayList<>(22);
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_064",
            "zero_landfill_donate_controlledatmos",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "BasmatiPaddy_ShelfLifeMarkdown",
            66,
            5,
            1.0,
            92.8,
            "ShelfLifeMarkdown_ControlledAtmos_zero_landfill_donate_Lot064"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_065",
            "margin_floor_guard_citycrossdock",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "ExoticBerries_ShelfLifeMarkdown",
            94,
            1,
            1.15,
            89.4,
            "ShelfLifeMarkdown_CityCrossDock_margin_floor_guard_Lot065"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_066",
            "leafy_green_ttl_18h_kiranamorningdrop",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "TableGrapes_ShelfLifeMarkdown",
            137,
            2,
            1.3,
            92.8,
            "ShelfLifeMarkdown_KiranaMorningDrop_leafy_green_ttl_18h_Lot066"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_067",
            "ripeness_curve_cut_directharvestbox",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "HighOilGroundnut_ShelfLifeMarkdown",
            190,
            3,
            1.45,
            88.3,
            "ShelfLifeMarkdown_DirectHarvestBox_ripeness_curve_cut_Lot067"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_068",
            "evening_flash_tier_exportphytolane",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "LeafyGreens_ShelfLifeMarkdown",
            253,
            4,
            1.6,
            83.8,
            "ShelfLifeMarkdown_ExportPhytoLane_evening_flash_tier_Lot068"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_069",
            "zero_landfill_donate_foodbankrecovery",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "BasmatiPaddy_ShelfLifeMarkdown",
            66,
            5,
            1.75,
            95.6,
            "ShelfLifeMarkdown_FoodBankRecovery_zero_landfill_donate_Lot069"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_070",
            "margin_floor_guard_fpoaggregation",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "ExoticBerries_ShelfLifeMarkdown",
            84,
            1,
            1.9,
            92.8,
            "ShelfLifeMarkdown_FpoAggregation_margin_floor_guard_Lot070"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_071",
            "leafy_green_ttl_18h_packhouseline",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "TableGrapes_ShelfLifeMarkdown",
            112,
            2,
            2.05,
            89.4,
            "ShelfLifeMarkdown_PackhouseLine_leafy_green_ttl_18h_Lot071"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_072",
            "ripeness_curve_cut_reefertrunkline",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "HighOilGroundnut_ShelfLifeMarkdown",
            155,
            3,
            1.0,
            92.8,
            "ShelfLifeMarkdown_ReeferTrunkLine_ripeness_curve_cut_Lot072"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_073",
            "evening_flash_tier_hyperlocaldarkstore",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "LeafyGreens_ShelfLifeMarkdown",
            208,
            4,
            1.15,
            88.3,
            "ShelfLifeMarkdown_HyperlocalDarkStore_evening_flash_tier_Lot073"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_074",
            "zero_landfill_donate_horecakitchensupply",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "BasmatiPaddy_ShelfLifeMarkdown",
            271,
            5,
            1.3,
            83.8,
            "ShelfLifeMarkdown_HorecaKitchenSupply_zero_landfill_donate_Lot074"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_075",
            "margin_floor_guard_mandispotauction",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "ExoticBerries_ShelfLifeMarkdown",
            84,
            1,
            1.45,
            95.6,
            "ShelfLifeMarkdown_MandiSpotAuction_margin_floor_guard_Lot075"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_076",
            "leafy_green_ttl_18h_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "TableGrapes_ShelfLifeMarkdown",
            45,
            2,
            1.6,
            92.8,
            "ShelfLifeMarkdown_PulpProcessingDiv_leafy_green_ttl_18h_Lot076"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_077",
            "ripeness_curve_cut_villagecollection",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "HighOilGroundnut_ShelfLifeMarkdown",
            73,
            3,
            1.75,
            89.4,
            "ShelfLifeMarkdown_VillageCollection_ripeness_curve_cut_Lot077"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_078",
            "evening_flash_tier_hydrocoolingbay",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "LeafyGreens_ShelfLifeMarkdown",
            116,
            4,
            1.9,
            92.8,
            "ShelfLifeMarkdown_HydroCoolingBay_evening_flash_tier_Lot078"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_079",
            "zero_landfill_donate_controlledatmos",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "BasmatiPaddy_ShelfLifeMarkdown",
            169,
            5,
            2.05,
            88.3,
            "ShelfLifeMarkdown_ControlledAtmos_zero_landfill_donate_Lot079"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_080",
            "margin_floor_guard_citycrossdock",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "ExoticBerries_ShelfLifeMarkdown",
            232,
            1,
            1.0,
            83.8,
            "ShelfLifeMarkdown_CityCrossDock_margin_floor_guard_Lot080"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_081",
            "leafy_green_ttl_18h_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "TableGrapes_ShelfLifeMarkdown",
            45,
            2,
            1.15,
            95.6,
            "ShelfLifeMarkdown_KiranaMorningDrop_leafy_green_ttl_18h_Lot081"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_082",
            "ripeness_curve_cut_directharvestbox",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "HighOilGroundnut_ShelfLifeMarkdown",
            63,
            3,
            1.3,
            92.8,
            "ShelfLifeMarkdown_DirectHarvestBox_ripeness_curve_cut_Lot082"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_083",
            "evening_flash_tier_exportphytolane",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "LeafyGreens_ShelfLifeMarkdown",
            91,
            4,
            1.45,
            89.4,
            "ShelfLifeMarkdown_ExportPhytoLane_evening_flash_tier_Lot083"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_084",
            "zero_landfill_donate_foodbankrecovery",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "BasmatiPaddy_ShelfLifeMarkdown",
            134,
            5,
            1.6,
            92.8,
            "ShelfLifeMarkdown_FoodBankRecovery_zero_landfill_donate_Lot084"
        ));
        return rows;
    }

    private static List<ShelfLifeMarkdownControlSpec> loadSettlementStageSpecs() {
        List<ShelfLifeMarkdownControlSpec> rows = new ArrayList<>(22);
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_085",
            "margin_floor_guard_directharvestbox",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            247,
            1,
            1.75,
            85.0,
            "ShelfLifeMarkdown_DirectHarvestBox_margin_floor_guard_Lot085"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_086",
            "leafy_green_ttl_18h_exportphytolane",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            60,
            2,
            1.9,
            96.8,
            "ShelfLifeMarkdown_ExportPhytoLane_leafy_green_ttl_18h_Lot086"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_087",
            "ripeness_curve_cut_foodbankrecovery",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            78,
            3,
            2.05,
            94.0,
            "ShelfLifeMarkdown_FoodBankRecovery_ripeness_curve_cut_Lot087"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_088",
            "evening_flash_tier_fpoaggregation",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            106,
            4,
            1.0,
            90.6,
            "ShelfLifeMarkdown_FpoAggregation_evening_flash_tier_Lot088"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_089",
            "zero_landfill_donate_packhouseline",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            149,
            5,
            1.15,
            86.8,
            "ShelfLifeMarkdown_PackhouseLine_zero_landfill_donate_Lot089"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_090",
            "margin_floor_guard_reefertrunkline",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            202,
            1,
            1.3,
            89.5,
            "ShelfLifeMarkdown_ReeferTrunkLine_margin_floor_guard_Lot090"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_091",
            "leafy_green_ttl_18h_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            265,
            2,
            1.45,
            85.0,
            "ShelfLifeMarkdown_HyperlocalDarkStore_leafy_green_ttl_18h_Lot091"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_092",
            "ripeness_curve_cut_horecakitchensupply",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            78,
            3,
            1.6,
            96.8,
            "ShelfLifeMarkdown_HorecaKitchenSupply_ripeness_curve_cut_Lot092"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_093",
            "evening_flash_tier_mandispotauction",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            96,
            4,
            1.75,
            94.0,
            "ShelfLifeMarkdown_MandiSpotAuction_evening_flash_tier_Lot093"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_094",
            "zero_landfill_donate_pulpprocessingdiv",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            124,
            5,
            1.9,
            90.6,
            "ShelfLifeMarkdown_PulpProcessingDiv_zero_landfill_donate_Lot094"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_095",
            "margin_floor_guard_villagecollection",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            110,
            1,
            2.05,
            86.8,
            "ShelfLifeMarkdown_VillageCollection_margin_floor_guard_Lot095"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_096",
            "leafy_green_ttl_18h_hydrocoolingbay",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            163,
            2,
            1.0,
            89.5,
            "ShelfLifeMarkdown_HydroCoolingBay_leafy_green_ttl_18h_Lot096"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_097",
            "ripeness_curve_cut_controlledatmos",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            226,
            3,
            1.15,
            85.0,
            "ShelfLifeMarkdown_ControlledAtmos_ripeness_curve_cut_Lot097"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_098",
            "evening_flash_tier_citycrossdock",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            39,
            4,
            1.3,
            96.8,
            "ShelfLifeMarkdown_CityCrossDock_evening_flash_tier_Lot098"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_099",
            "zero_landfill_donate_kiranamorningdrop",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            57,
            5,
            1.45,
            94.0,
            "ShelfLifeMarkdown_KiranaMorningDrop_zero_landfill_donate_Lot099"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_100",
            "margin_floor_guard_directharvestbox",
            "UPI_T1_SETTLE_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            85,
            1,
            1.6,
            90.6,
            "ShelfLifeMarkdown_DirectHarvestBox_margin_floor_guard_Lot100"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_leafy_green_ttl_18h_101",
            "leafy_green_ttl_18h_exportphytolane",
            "IOT_LORA_POLL_SHELFLIFEMARKDOWN",
            "SpiceCardamom_ShelfLifeMarkdown",
            128,
            2,
            1.75,
            86.8,
            "ShelfLifeMarkdown_ExportPhytoLane_leafy_green_ttl_18h_Lot101"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_ripeness_curve_cut_102",
            "ripeness_curve_cut_foodbankrecovery",
            "VRP_MILK_RUN_SHELFLIFEMARKDOWN",
            "CitrusOrchards_ShelfLifeMarkdown",
            181,
            3,
            1.9,
            89.5,
            "ShelfLifeMarkdown_FoodBankRecovery_ripeness_curve_cut_Lot102"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_evening_flash_tier_103",
            "evening_flash_tier_fpoaggregation",
            "COA_MRL_ASSAY_SHELFLIFEMARKDOWN",
            "A2DairyColdChain_ShelfLifeMarkdown",
            244,
            4,
            2.05,
            85.0,
            "ShelfLifeMarkdown_FpoAggregation_evening_flash_tier_Lot103"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_zero_landfill_donate_104",
            "zero_landfill_donate_packhouseline",
            "COLD_CHAIN_2_4C_SHELFLIFEMARKDOWN",
            "SolanaceousVeg_ShelfLifeMarkdown",
            57,
            5,
            1.0,
            96.8,
            "ShelfLifeMarkdown_PackhouseLine_zero_landfill_donate_Lot104"
        ));
        rows.add(new ShelfLifeMarkdownControlSpec(
            "ac_shelf_life_markdown_margin_floor_guard_105",
            "margin_floor_guard_reefertrunkline",
            "FEFO_LOT_LOCK_SHELFLIFEMARKDOWN",
            "DurumWheat_ShelfLifeMarkdown",
            75,
            1,
            1.15,
            94.0,
            "ShelfLifeMarkdown_ReeferTrunkLine_margin_floor_guard_Lot105"
        ));
        return rows;
    }

    public double computeShelfLifeMarkdownLeafyGreenTtl18hYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ShelfLifeMarkdown.leafy_green_ttl_18h");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeShelfLifeMarkdownRipenessCurveCutYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ShelfLifeMarkdown.ripeness_curve_cut");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeShelfLifeMarkdownEveningFlashTierYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ShelfLifeMarkdown.evening_flash_tier");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeShelfLifeMarkdownZeroLandfillDonateYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ShelfLifeMarkdown.zero_landfill_donate");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeShelfLifeMarkdownMarginFloorGuardYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ShelfLifeMarkdown.margin_floor_guard");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
