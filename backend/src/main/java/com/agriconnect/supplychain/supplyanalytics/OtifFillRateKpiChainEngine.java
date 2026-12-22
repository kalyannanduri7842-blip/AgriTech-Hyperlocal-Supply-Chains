package com.agriconnect.supplychain.supplyanalytics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class OtifFillRateKpiChainEngine {

    public record OtifFillRateKpiControlSpec(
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

    public record OtifFillRateKpiComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<OtifFillRateKpiControlSpec> exceptionsFound
    ) {}

    private final Map<String, OtifFillRateKpiControlSpec> specLedger = new LinkedHashMap<>();

    public OtifFillRateKpiChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<OtifFillRateKpiControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public OtifFillRateKpiComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<OtifFillRateKpiControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new OtifFillRateKpiComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<OtifFillRateKpiControlSpec> loadHarvestStageSpecs() {
        List<OtifFillRateKpiControlSpec> rows = new ArrayList<>(22);
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_001",
            "on_time_in_full_94_fpoaggregation",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            48,
            2,
            1.15,
            96.4,
            "OtifFillRateKpi_FpoAggregation_on_time_in_full_94_Lot001"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_002",
            "short_pick_reason_packhouseline",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            76,
            3,
            1.3,
            93.0,
            "OtifFillRateKpi_PackhouseLine_short_pick_reason_Lot002"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_003",
            "route_delay_root_reefertrunkline",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            119,
            4,
            1.45,
            89.2,
            "OtifFillRateKpi_ReeferTrunkLine_route_delay_root_Lot003"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_004",
            "store_tier_slice_hyperlocaldarkstore",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            172,
            5,
            1.6,
            84.7,
            "OtifFillRateKpi_HyperlocalDarkStore_store_tier_slice_Lot004"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_005",
            "weekly_trend_slope_horecakitchensupply",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            235,
            1,
            1.75,
            80.2,
            "OtifFillRateKpi_HorecaKitchenSupply_weekly_trend_slope_Lot005"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_006",
            "on_time_in_full_94_mandispotauction",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            48,
            2,
            1.9,
            97.0,
            "OtifFillRateKpi_MandiSpotAuction_on_time_in_full_94_Lot006"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_007",
            "short_pick_reason_pulpprocessingdiv",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            66,
            3,
            2.05,
            96.4,
            "OtifFillRateKpi_PulpProcessingDiv_short_pick_reason_Lot007"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_008",
            "route_delay_root_villagecollection",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            94,
            4,
            1.0,
            93.0,
            "OtifFillRateKpi_VillageCollection_route_delay_root_Lot008"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_009",
            "store_tier_slice_hydrocoolingbay",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            137,
            5,
            1.15,
            89.2,
            "OtifFillRateKpi_HydroCoolingBay_store_tier_slice_Lot009"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_010",
            "weekly_trend_slope_controlledatmos",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            190,
            1,
            1.3,
            84.7,
            "OtifFillRateKpi_ControlledAtmos_weekly_trend_slope_Lot010"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_011",
            "on_time_in_full_94_citycrossdock",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            253,
            2,
            1.45,
            80.2,
            "OtifFillRateKpi_CityCrossDock_on_time_in_full_94_Lot011"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_012",
            "short_pick_reason_kiranamorningdrop",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            66,
            3,
            1.6,
            97.0,
            "OtifFillRateKpi_KiranaMorningDrop_short_pick_reason_Lot012"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_013",
            "route_delay_root_directharvestbox",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            84,
            4,
            1.75,
            96.4,
            "OtifFillRateKpi_DirectHarvestBox_route_delay_root_Lot013"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_014",
            "store_tier_slice_exportphytolane",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            112,
            5,
            1.9,
            93.0,
            "OtifFillRateKpi_ExportPhytoLane_store_tier_slice_Lot014"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_015",
            "weekly_trend_slope_foodbankrecovery",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            155,
            1,
            2.05,
            89.2,
            "OtifFillRateKpi_FoodBankRecovery_weekly_trend_slope_Lot015"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_016",
            "on_time_in_full_94_fpoaggregation",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            208,
            2,
            1.0,
            84.7,
            "OtifFillRateKpi_FpoAggregation_on_time_in_full_94_Lot016"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_017",
            "short_pick_reason_packhouseline",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            271,
            3,
            1.15,
            80.2,
            "OtifFillRateKpi_PackhouseLine_short_pick_reason_Lot017"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_018",
            "route_delay_root_reefertrunkline",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            84,
            4,
            1.3,
            97.0,
            "OtifFillRateKpi_ReeferTrunkLine_route_delay_root_Lot018"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_019",
            "store_tier_slice_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            45,
            5,
            1.45,
            96.4,
            "OtifFillRateKpi_HyperlocalDarkStore_store_tier_slice_Lot019"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_020",
            "weekly_trend_slope_horecakitchensupply",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            73,
            1,
            1.6,
            93.0,
            "OtifFillRateKpi_HorecaKitchenSupply_weekly_trend_slope_Lot020"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_021",
            "on_time_in_full_94_mandispotauction",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            116,
            2,
            1.75,
            89.2,
            "OtifFillRateKpi_MandiSpotAuction_on_time_in_full_94_Lot021"
        ));
        return rows;
    }

    private static List<OtifFillRateKpiControlSpec> loadSortingStageSpecs() {
        List<OtifFillRateKpiControlSpec> rows = new ArrayList<>(22);
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_022",
            "short_pick_reason_hyperlocaldarkstore",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "TableGrapes_OtifFillRateKpi",
            229,
            3,
            1.9,
            81.4,
            "OtifFillRateKpi_HyperlocalDarkStore_short_pick_reason_Lot022"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_023",
            "route_delay_root_horecakitchensupply",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "HighOilGroundnut_OtifFillRateKpi",
            42,
            4,
            2.05,
            93.2,
            "OtifFillRateKpi_HorecaKitchenSupply_route_delay_root_Lot023"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_024",
            "store_tier_slice_mandispotauction",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "LeafyGreens_OtifFillRateKpi",
            60,
            5,
            1.0,
            97.0,
            "OtifFillRateKpi_MandiSpotAuction_store_tier_slice_Lot024"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_025",
            "weekly_trend_slope_pulpprocessingdiv",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "BasmatiPaddy_OtifFillRateKpi",
            88,
            1,
            1.15,
            94.2,
            "OtifFillRateKpi_PulpProcessingDiv_weekly_trend_slope_Lot025"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_026",
            "on_time_in_full_94_villagecollection",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "ExoticBerries_OtifFillRateKpi",
            131,
            2,
            1.3,
            90.4,
            "OtifFillRateKpi_VillageCollection_on_time_in_full_94_Lot026"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_027",
            "short_pick_reason_hydrocoolingbay",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "TableGrapes_OtifFillRateKpi",
            184,
            3,
            1.45,
            85.9,
            "OtifFillRateKpi_HydroCoolingBay_short_pick_reason_Lot027"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_028",
            "route_delay_root_controlledatmos",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "HighOilGroundnut_OtifFillRateKpi",
            247,
            4,
            1.6,
            81.4,
            "OtifFillRateKpi_ControlledAtmos_route_delay_root_Lot028"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_029",
            "store_tier_slice_citycrossdock",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "LeafyGreens_OtifFillRateKpi",
            60,
            5,
            1.75,
            93.2,
            "OtifFillRateKpi_CityCrossDock_store_tier_slice_Lot029"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_030",
            "weekly_trend_slope_kiranamorningdrop",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "BasmatiPaddy_OtifFillRateKpi",
            78,
            1,
            1.9,
            97.0,
            "OtifFillRateKpi_KiranaMorningDrop_weekly_trend_slope_Lot030"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_031",
            "on_time_in_full_94_directharvestbox",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "ExoticBerries_OtifFillRateKpi",
            106,
            2,
            2.05,
            94.2,
            "OtifFillRateKpi_DirectHarvestBox_on_time_in_full_94_Lot031"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_032",
            "short_pick_reason_exportphytolane",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "TableGrapes_OtifFillRateKpi",
            149,
            3,
            1.0,
            90.4,
            "OtifFillRateKpi_ExportPhytoLane_short_pick_reason_Lot032"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_033",
            "route_delay_root_foodbankrecovery",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "HighOilGroundnut_OtifFillRateKpi",
            202,
            4,
            1.15,
            85.9,
            "OtifFillRateKpi_FoodBankRecovery_route_delay_root_Lot033"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_034",
            "store_tier_slice_fpoaggregation",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "LeafyGreens_OtifFillRateKpi",
            265,
            5,
            1.3,
            81.4,
            "OtifFillRateKpi_FpoAggregation_store_tier_slice_Lot034"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_035",
            "weekly_trend_slope_packhouseline",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "BasmatiPaddy_OtifFillRateKpi",
            78,
            1,
            1.45,
            93.2,
            "OtifFillRateKpi_PackhouseLine_weekly_trend_slope_Lot035"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_036",
            "on_time_in_full_94_reefertrunkline",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "ExoticBerries_OtifFillRateKpi",
            96,
            2,
            1.6,
            97.0,
            "OtifFillRateKpi_ReeferTrunkLine_on_time_in_full_94_Lot036"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_037",
            "short_pick_reason_hyperlocaldarkstore",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "TableGrapes_OtifFillRateKpi",
            124,
            3,
            1.75,
            94.2,
            "OtifFillRateKpi_HyperlocalDarkStore_short_pick_reason_Lot037"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_038",
            "route_delay_root_horecakitchensupply",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "HighOilGroundnut_OtifFillRateKpi",
            110,
            4,
            1.9,
            90.4,
            "OtifFillRateKpi_HorecaKitchenSupply_route_delay_root_Lot038"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_039",
            "store_tier_slice_mandispotauction",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "LeafyGreens_OtifFillRateKpi",
            163,
            5,
            2.05,
            85.9,
            "OtifFillRateKpi_MandiSpotAuction_store_tier_slice_Lot039"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_040",
            "weekly_trend_slope_pulpprocessingdiv",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "BasmatiPaddy_OtifFillRateKpi",
            226,
            1,
            1.0,
            81.4,
            "OtifFillRateKpi_PulpProcessingDiv_weekly_trend_slope_Lot040"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_041",
            "on_time_in_full_94_villagecollection",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "ExoticBerries_OtifFillRateKpi",
            39,
            2,
            1.15,
            93.2,
            "OtifFillRateKpi_VillageCollection_on_time_in_full_94_Lot041"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_042",
            "short_pick_reason_hydrocoolingbay",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "TableGrapes_OtifFillRateKpi",
            57,
            3,
            1.3,
            97.0,
            "OtifFillRateKpi_HydroCoolingBay_short_pick_reason_Lot042"
        ));
        return rows;
    }

    private static List<OtifFillRateKpiControlSpec> loadColdTransitStageSpecs() {
        List<OtifFillRateKpiControlSpec> rows = new ArrayList<>(22);
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_043",
            "route_delay_root_pulpprocessingdiv",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            125,
            4,
            1.45,
            91.6,
            "OtifFillRateKpi_PulpProcessingDiv_route_delay_root_Lot043"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_044",
            "store_tier_slice_villagecollection",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            178,
            5,
            1.6,
            87.1,
            "OtifFillRateKpi_VillageCollection_store_tier_slice_Lot044"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_045",
            "weekly_trend_slope_hydrocoolingbay",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            241,
            1,
            1.75,
            82.6,
            "OtifFillRateKpi_HydroCoolingBay_weekly_trend_slope_Lot045"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_046",
            "on_time_in_full_94_controlledatmos",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            54,
            2,
            1.9,
            94.4,
            "OtifFillRateKpi_ControlledAtmos_on_time_in_full_94_Lot046"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_047",
            "short_pick_reason_citycrossdock",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            72,
            3,
            2.05,
            91.6,
            "OtifFillRateKpi_CityCrossDock_short_pick_reason_Lot047"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_048",
            "route_delay_root_kiranamorningdrop",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            100,
            4,
            1.0,
            95.4,
            "OtifFillRateKpi_KiranaMorningDrop_route_delay_root_Lot048"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_049",
            "store_tier_slice_directharvestbox",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            143,
            5,
            1.15,
            91.6,
            "OtifFillRateKpi_DirectHarvestBox_store_tier_slice_Lot049"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_050",
            "weekly_trend_slope_exportphytolane",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            196,
            1,
            1.3,
            87.1,
            "OtifFillRateKpi_ExportPhytoLane_weekly_trend_slope_Lot050"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_051",
            "on_time_in_full_94_foodbankrecovery",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            259,
            2,
            1.45,
            82.6,
            "OtifFillRateKpi_FoodBankRecovery_on_time_in_full_94_Lot051"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_052",
            "short_pick_reason_fpoaggregation",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            72,
            3,
            1.6,
            94.4,
            "OtifFillRateKpi_FpoAggregation_short_pick_reason_Lot052"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_053",
            "route_delay_root_packhouseline",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            90,
            4,
            1.75,
            91.6,
            "OtifFillRateKpi_PackhouseLine_route_delay_root_Lot053"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_054",
            "store_tier_slice_reefertrunkline",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            118,
            5,
            1.9,
            95.4,
            "OtifFillRateKpi_ReeferTrunkLine_store_tier_slice_Lot054"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_055",
            "weekly_trend_slope_hyperlocaldarkstore",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            161,
            1,
            2.05,
            91.6,
            "OtifFillRateKpi_HyperlocalDarkStore_weekly_trend_slope_Lot055"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_056",
            "on_time_in_full_94_horecakitchensupply",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            214,
            2,
            1.0,
            87.1,
            "OtifFillRateKpi_HorecaKitchenSupply_on_time_in_full_94_Lot056"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_057",
            "short_pick_reason_mandispotauction",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            220,
            3,
            1.15,
            82.6,
            "OtifFillRateKpi_MandiSpotAuction_short_pick_reason_Lot057"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_058",
            "route_delay_root_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            33,
            4,
            1.3,
            94.4,
            "OtifFillRateKpi_PulpProcessingDiv_route_delay_root_Lot058"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_059",
            "store_tier_slice_villagecollection",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            51,
            5,
            1.45,
            91.6,
            "OtifFillRateKpi_VillageCollection_store_tier_slice_Lot059"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_060",
            "weekly_trend_slope_hydrocoolingbay",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            79,
            1,
            1.6,
            95.4,
            "OtifFillRateKpi_HydroCoolingBay_weekly_trend_slope_Lot060"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_061",
            "on_time_in_full_94_controlledatmos",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            122,
            2,
            1.75,
            91.6,
            "OtifFillRateKpi_ControlledAtmos_on_time_in_full_94_Lot061"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_062",
            "short_pick_reason_citycrossdock",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            175,
            3,
            1.9,
            87.1,
            "OtifFillRateKpi_CityCrossDock_short_pick_reason_Lot062"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_063",
            "route_delay_root_kiranamorningdrop",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            238,
            4,
            2.05,
            82.6,
            "OtifFillRateKpi_KiranaMorningDrop_route_delay_root_Lot063"
        ));
        return rows;
    }

    private static List<OtifFillRateKpiControlSpec> loadDarkStoreStageSpecs() {
        List<OtifFillRateKpiControlSpec> rows = new ArrayList<>(22);
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_064",
            "store_tier_slice_controlledatmos",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "BasmatiPaddy_OtifFillRateKpi",
            66,
            5,
            1.0,
            92.8,
            "OtifFillRateKpi_ControlledAtmos_store_tier_slice_Lot064"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_065",
            "weekly_trend_slope_citycrossdock",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "ExoticBerries_OtifFillRateKpi",
            94,
            1,
            1.15,
            89.4,
            "OtifFillRateKpi_CityCrossDock_weekly_trend_slope_Lot065"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_066",
            "on_time_in_full_94_kiranamorningdrop",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "TableGrapes_OtifFillRateKpi",
            137,
            2,
            1.3,
            92.8,
            "OtifFillRateKpi_KiranaMorningDrop_on_time_in_full_94_Lot066"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_067",
            "short_pick_reason_directharvestbox",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "HighOilGroundnut_OtifFillRateKpi",
            190,
            3,
            1.45,
            88.3,
            "OtifFillRateKpi_DirectHarvestBox_short_pick_reason_Lot067"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_068",
            "route_delay_root_exportphytolane",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "LeafyGreens_OtifFillRateKpi",
            253,
            4,
            1.6,
            83.8,
            "OtifFillRateKpi_ExportPhytoLane_route_delay_root_Lot068"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_069",
            "store_tier_slice_foodbankrecovery",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "BasmatiPaddy_OtifFillRateKpi",
            66,
            5,
            1.75,
            95.6,
            "OtifFillRateKpi_FoodBankRecovery_store_tier_slice_Lot069"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_070",
            "weekly_trend_slope_fpoaggregation",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "ExoticBerries_OtifFillRateKpi",
            84,
            1,
            1.9,
            92.8,
            "OtifFillRateKpi_FpoAggregation_weekly_trend_slope_Lot070"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_071",
            "on_time_in_full_94_packhouseline",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "TableGrapes_OtifFillRateKpi",
            112,
            2,
            2.05,
            89.4,
            "OtifFillRateKpi_PackhouseLine_on_time_in_full_94_Lot071"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_072",
            "short_pick_reason_reefertrunkline",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "HighOilGroundnut_OtifFillRateKpi",
            155,
            3,
            1.0,
            92.8,
            "OtifFillRateKpi_ReeferTrunkLine_short_pick_reason_Lot072"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_073",
            "route_delay_root_hyperlocaldarkstore",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "LeafyGreens_OtifFillRateKpi",
            208,
            4,
            1.15,
            88.3,
            "OtifFillRateKpi_HyperlocalDarkStore_route_delay_root_Lot073"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_074",
            "store_tier_slice_horecakitchensupply",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "BasmatiPaddy_OtifFillRateKpi",
            271,
            5,
            1.3,
            83.8,
            "OtifFillRateKpi_HorecaKitchenSupply_store_tier_slice_Lot074"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_075",
            "weekly_trend_slope_mandispotauction",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "ExoticBerries_OtifFillRateKpi",
            84,
            1,
            1.45,
            95.6,
            "OtifFillRateKpi_MandiSpotAuction_weekly_trend_slope_Lot075"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_076",
            "on_time_in_full_94_pulpprocessingdiv",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "TableGrapes_OtifFillRateKpi",
            45,
            2,
            1.6,
            92.8,
            "OtifFillRateKpi_PulpProcessingDiv_on_time_in_full_94_Lot076"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_077",
            "short_pick_reason_villagecollection",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "HighOilGroundnut_OtifFillRateKpi",
            73,
            3,
            1.75,
            89.4,
            "OtifFillRateKpi_VillageCollection_short_pick_reason_Lot077"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_078",
            "route_delay_root_hydrocoolingbay",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "LeafyGreens_OtifFillRateKpi",
            116,
            4,
            1.9,
            92.8,
            "OtifFillRateKpi_HydroCoolingBay_route_delay_root_Lot078"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_079",
            "store_tier_slice_controlledatmos",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "BasmatiPaddy_OtifFillRateKpi",
            169,
            5,
            2.05,
            88.3,
            "OtifFillRateKpi_ControlledAtmos_store_tier_slice_Lot079"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_080",
            "weekly_trend_slope_citycrossdock",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "ExoticBerries_OtifFillRateKpi",
            232,
            1,
            1.0,
            83.8,
            "OtifFillRateKpi_CityCrossDock_weekly_trend_slope_Lot080"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_081",
            "on_time_in_full_94_kiranamorningdrop",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "TableGrapes_OtifFillRateKpi",
            45,
            2,
            1.15,
            95.6,
            "OtifFillRateKpi_KiranaMorningDrop_on_time_in_full_94_Lot081"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_082",
            "short_pick_reason_directharvestbox",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "HighOilGroundnut_OtifFillRateKpi",
            63,
            3,
            1.3,
            92.8,
            "OtifFillRateKpi_DirectHarvestBox_short_pick_reason_Lot082"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_083",
            "route_delay_root_exportphytolane",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "LeafyGreens_OtifFillRateKpi",
            91,
            4,
            1.45,
            89.4,
            "OtifFillRateKpi_ExportPhytoLane_route_delay_root_Lot083"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_084",
            "store_tier_slice_foodbankrecovery",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "BasmatiPaddy_OtifFillRateKpi",
            134,
            5,
            1.6,
            92.8,
            "OtifFillRateKpi_FoodBankRecovery_store_tier_slice_Lot084"
        ));
        return rows;
    }

    private static List<OtifFillRateKpiControlSpec> loadSettlementStageSpecs() {
        List<OtifFillRateKpiControlSpec> rows = new ArrayList<>(22);
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_085",
            "weekly_trend_slope_directharvestbox",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            247,
            1,
            1.75,
            85.0,
            "OtifFillRateKpi_DirectHarvestBox_weekly_trend_slope_Lot085"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_086",
            "on_time_in_full_94_exportphytolane",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            60,
            2,
            1.9,
            96.8,
            "OtifFillRateKpi_ExportPhytoLane_on_time_in_full_94_Lot086"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_087",
            "short_pick_reason_foodbankrecovery",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            78,
            3,
            2.05,
            94.0,
            "OtifFillRateKpi_FoodBankRecovery_short_pick_reason_Lot087"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_088",
            "route_delay_root_fpoaggregation",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            106,
            4,
            1.0,
            90.6,
            "OtifFillRateKpi_FpoAggregation_route_delay_root_Lot088"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_089",
            "store_tier_slice_packhouseline",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            149,
            5,
            1.15,
            86.8,
            "OtifFillRateKpi_PackhouseLine_store_tier_slice_Lot089"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_090",
            "weekly_trend_slope_reefertrunkline",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            202,
            1,
            1.3,
            89.5,
            "OtifFillRateKpi_ReeferTrunkLine_weekly_trend_slope_Lot090"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_091",
            "on_time_in_full_94_hyperlocaldarkstore",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            265,
            2,
            1.45,
            85.0,
            "OtifFillRateKpi_HyperlocalDarkStore_on_time_in_full_94_Lot091"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_092",
            "short_pick_reason_horecakitchensupply",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            78,
            3,
            1.6,
            96.8,
            "OtifFillRateKpi_HorecaKitchenSupply_short_pick_reason_Lot092"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_093",
            "route_delay_root_mandispotauction",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            96,
            4,
            1.75,
            94.0,
            "OtifFillRateKpi_MandiSpotAuction_route_delay_root_Lot093"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_094",
            "store_tier_slice_pulpprocessingdiv",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            124,
            5,
            1.9,
            90.6,
            "OtifFillRateKpi_PulpProcessingDiv_store_tier_slice_Lot094"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_095",
            "weekly_trend_slope_villagecollection",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            110,
            1,
            2.05,
            86.8,
            "OtifFillRateKpi_VillageCollection_weekly_trend_slope_Lot095"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_096",
            "on_time_in_full_94_hydrocoolingbay",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            163,
            2,
            1.0,
            89.5,
            "OtifFillRateKpi_HydroCoolingBay_on_time_in_full_94_Lot096"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_097",
            "short_pick_reason_controlledatmos",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            226,
            3,
            1.15,
            85.0,
            "OtifFillRateKpi_ControlledAtmos_short_pick_reason_Lot097"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_098",
            "route_delay_root_citycrossdock",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            39,
            4,
            1.3,
            96.8,
            "OtifFillRateKpi_CityCrossDock_route_delay_root_Lot098"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_099",
            "store_tier_slice_kiranamorningdrop",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            57,
            5,
            1.45,
            94.0,
            "OtifFillRateKpi_KiranaMorningDrop_store_tier_slice_Lot099"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_100",
            "weekly_trend_slope_directharvestbox",
            "UPI_T1_SETTLE_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            85,
            1,
            1.6,
            90.6,
            "OtifFillRateKpi_DirectHarvestBox_weekly_trend_slope_Lot100"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_on_time_in_full_94_101",
            "on_time_in_full_94_exportphytolane",
            "IOT_LORA_POLL_OTIFFILLRATEKPI",
            "SpiceCardamom_OtifFillRateKpi",
            128,
            2,
            1.75,
            86.8,
            "OtifFillRateKpi_ExportPhytoLane_on_time_in_full_94_Lot101"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_short_pick_reason_102",
            "short_pick_reason_foodbankrecovery",
            "VRP_MILK_RUN_OTIFFILLRATEKPI",
            "CitrusOrchards_OtifFillRateKpi",
            181,
            3,
            1.9,
            89.5,
            "OtifFillRateKpi_FoodBankRecovery_short_pick_reason_Lot102"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_route_delay_root_103",
            "route_delay_root_fpoaggregation",
            "COA_MRL_ASSAY_OTIFFILLRATEKPI",
            "A2DairyColdChain_OtifFillRateKpi",
            244,
            4,
            2.05,
            85.0,
            "OtifFillRateKpi_FpoAggregation_route_delay_root_Lot103"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_store_tier_slice_104",
            "store_tier_slice_packhouseline",
            "COLD_CHAIN_2_4C_OTIFFILLRATEKPI",
            "SolanaceousVeg_OtifFillRateKpi",
            57,
            5,
            1.0,
            96.8,
            "OtifFillRateKpi_PackhouseLine_store_tier_slice_Lot104"
        ));
        rows.add(new OtifFillRateKpiControlSpec(
            "ac_otif_fill_rate_kpi_weekly_trend_slope_105",
            "weekly_trend_slope_reefertrunkline",
            "FEFO_LOT_LOCK_OTIFFILLRATEKPI",
            "DurumWheat_OtifFillRateKpi",
            75,
            1,
            1.15,
            94.0,
            "OtifFillRateKpi_ReeferTrunkLine_weekly_trend_slope_Lot105"
        ));
        return rows;
    }

    public double computeOtifFillRateKpiOnTimeInFull94YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for OtifFillRateKpi.on_time_in_full_94");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeOtifFillRateKpiShortPickReasonYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for OtifFillRateKpi.short_pick_reason");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeOtifFillRateKpiRouteDelayRootYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for OtifFillRateKpi.route_delay_root");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeOtifFillRateKpiStoreTierSliceYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for OtifFillRateKpi.store_tier_slice");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeOtifFillRateKpiWeeklyTrendSlopeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for OtifFillRateKpi.weekly_trend_slope");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
