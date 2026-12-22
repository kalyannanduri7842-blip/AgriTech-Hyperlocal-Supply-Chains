package com.agriconnect.supplychain.consoleworkflows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TraceQrTimelineChainEngine {

    public record TraceQrTimelineControlSpec(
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

    public record TraceQrTimelineComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<TraceQrTimelineControlSpec> exceptionsFound
    ) {}

    private final Map<String, TraceQrTimelineControlSpec> specLedger = new LinkedHashMap<>();

    public TraceQrTimelineChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<TraceQrTimelineControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public TraceQrTimelineComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<TraceQrTimelineControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new TraceQrTimelineComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<TraceQrTimelineControlSpec> loadHarvestStageSpecs() {
        List<TraceQrTimelineControlSpec> rows = new ArrayList<>(22);
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_001",
            "step_farm_to_bin_fpoaggregation",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            48,
            2,
            1.15,
            96.4,
            "TraceQrTimeline_FpoAggregation_step_farm_to_bin_Lot001"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_002",
            "cold_temp_spark_packhouseline",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            76,
            3,
            1.3,
            93.0,
            "TraceQrTimeline_PackhouseLine_cold_temp_spark_Lot002"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_003",
            "lab_mrl_shield_reefertrunkline",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            119,
            4,
            1.45,
            89.2,
            "TraceQrTimeline_ReeferTrunkLine_lab_mrl_shield_Lot003"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_004",
            "farmer_profile_bio_hyperlocaldarkstore",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            172,
            5,
            1.6,
            84.7,
            "TraceQrTimeline_HyperlocalDarkStore_farmer_profile_bio_Lot004"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_005",
            "batch_lot_badge_horecakitchensupply",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            235,
            1,
            1.75,
            80.2,
            "TraceQrTimeline_HorecaKitchenSupply_batch_lot_badge_Lot005"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_006",
            "step_farm_to_bin_mandispotauction",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            48,
            2,
            1.9,
            97.0,
            "TraceQrTimeline_MandiSpotAuction_step_farm_to_bin_Lot006"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_007",
            "cold_temp_spark_pulpprocessingdiv",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            66,
            3,
            2.05,
            96.4,
            "TraceQrTimeline_PulpProcessingDiv_cold_temp_spark_Lot007"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_008",
            "lab_mrl_shield_villagecollection",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            94,
            4,
            1.0,
            93.0,
            "TraceQrTimeline_VillageCollection_lab_mrl_shield_Lot008"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_009",
            "farmer_profile_bio_hydrocoolingbay",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            137,
            5,
            1.15,
            89.2,
            "TraceQrTimeline_HydroCoolingBay_farmer_profile_bio_Lot009"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_010",
            "batch_lot_badge_controlledatmos",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            190,
            1,
            1.3,
            84.7,
            "TraceQrTimeline_ControlledAtmos_batch_lot_badge_Lot010"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_011",
            "step_farm_to_bin_citycrossdock",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            253,
            2,
            1.45,
            80.2,
            "TraceQrTimeline_CityCrossDock_step_farm_to_bin_Lot011"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_012",
            "cold_temp_spark_kiranamorningdrop",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            66,
            3,
            1.6,
            97.0,
            "TraceQrTimeline_KiranaMorningDrop_cold_temp_spark_Lot012"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_013",
            "lab_mrl_shield_directharvestbox",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            84,
            4,
            1.75,
            96.4,
            "TraceQrTimeline_DirectHarvestBox_lab_mrl_shield_Lot013"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_014",
            "farmer_profile_bio_exportphytolane",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            112,
            5,
            1.9,
            93.0,
            "TraceQrTimeline_ExportPhytoLane_farmer_profile_bio_Lot014"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_015",
            "batch_lot_badge_foodbankrecovery",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            155,
            1,
            2.05,
            89.2,
            "TraceQrTimeline_FoodBankRecovery_batch_lot_badge_Lot015"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_016",
            "step_farm_to_bin_fpoaggregation",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            208,
            2,
            1.0,
            84.7,
            "TraceQrTimeline_FpoAggregation_step_farm_to_bin_Lot016"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_017",
            "cold_temp_spark_packhouseline",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            271,
            3,
            1.15,
            80.2,
            "TraceQrTimeline_PackhouseLine_cold_temp_spark_Lot017"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_018",
            "lab_mrl_shield_reefertrunkline",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            84,
            4,
            1.3,
            97.0,
            "TraceQrTimeline_ReeferTrunkLine_lab_mrl_shield_Lot018"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_019",
            "farmer_profile_bio_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            45,
            5,
            1.45,
            96.4,
            "TraceQrTimeline_HyperlocalDarkStore_farmer_profile_bio_Lot019"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_020",
            "batch_lot_badge_horecakitchensupply",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            73,
            1,
            1.6,
            93.0,
            "TraceQrTimeline_HorecaKitchenSupply_batch_lot_badge_Lot020"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_021",
            "step_farm_to_bin_mandispotauction",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            116,
            2,
            1.75,
            89.2,
            "TraceQrTimeline_MandiSpotAuction_step_farm_to_bin_Lot021"
        ));
        return rows;
    }

    private static List<TraceQrTimelineControlSpec> loadSortingStageSpecs() {
        List<TraceQrTimelineControlSpec> rows = new ArrayList<>(22);
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_022",
            "cold_temp_spark_hyperlocaldarkstore",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "TableGrapes_TraceQrTimeline",
            229,
            3,
            1.9,
            81.4,
            "TraceQrTimeline_HyperlocalDarkStore_cold_temp_spark_Lot022"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_023",
            "lab_mrl_shield_horecakitchensupply",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "HighOilGroundnut_TraceQrTimeline",
            42,
            4,
            2.05,
            93.2,
            "TraceQrTimeline_HorecaKitchenSupply_lab_mrl_shield_Lot023"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_024",
            "farmer_profile_bio_mandispotauction",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "LeafyGreens_TraceQrTimeline",
            60,
            5,
            1.0,
            97.0,
            "TraceQrTimeline_MandiSpotAuction_farmer_profile_bio_Lot024"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_025",
            "batch_lot_badge_pulpprocessingdiv",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "BasmatiPaddy_TraceQrTimeline",
            88,
            1,
            1.15,
            94.2,
            "TraceQrTimeline_PulpProcessingDiv_batch_lot_badge_Lot025"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_026",
            "step_farm_to_bin_villagecollection",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "ExoticBerries_TraceQrTimeline",
            131,
            2,
            1.3,
            90.4,
            "TraceQrTimeline_VillageCollection_step_farm_to_bin_Lot026"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_027",
            "cold_temp_spark_hydrocoolingbay",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "TableGrapes_TraceQrTimeline",
            184,
            3,
            1.45,
            85.9,
            "TraceQrTimeline_HydroCoolingBay_cold_temp_spark_Lot027"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_028",
            "lab_mrl_shield_controlledatmos",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "HighOilGroundnut_TraceQrTimeline",
            247,
            4,
            1.6,
            81.4,
            "TraceQrTimeline_ControlledAtmos_lab_mrl_shield_Lot028"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_029",
            "farmer_profile_bio_citycrossdock",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "LeafyGreens_TraceQrTimeline",
            60,
            5,
            1.75,
            93.2,
            "TraceQrTimeline_CityCrossDock_farmer_profile_bio_Lot029"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_030",
            "batch_lot_badge_kiranamorningdrop",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "BasmatiPaddy_TraceQrTimeline",
            78,
            1,
            1.9,
            97.0,
            "TraceQrTimeline_KiranaMorningDrop_batch_lot_badge_Lot030"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_031",
            "step_farm_to_bin_directharvestbox",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "ExoticBerries_TraceQrTimeline",
            106,
            2,
            2.05,
            94.2,
            "TraceQrTimeline_DirectHarvestBox_step_farm_to_bin_Lot031"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_032",
            "cold_temp_spark_exportphytolane",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "TableGrapes_TraceQrTimeline",
            149,
            3,
            1.0,
            90.4,
            "TraceQrTimeline_ExportPhytoLane_cold_temp_spark_Lot032"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_033",
            "lab_mrl_shield_foodbankrecovery",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "HighOilGroundnut_TraceQrTimeline",
            202,
            4,
            1.15,
            85.9,
            "TraceQrTimeline_FoodBankRecovery_lab_mrl_shield_Lot033"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_034",
            "farmer_profile_bio_fpoaggregation",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "LeafyGreens_TraceQrTimeline",
            265,
            5,
            1.3,
            81.4,
            "TraceQrTimeline_FpoAggregation_farmer_profile_bio_Lot034"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_035",
            "batch_lot_badge_packhouseline",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "BasmatiPaddy_TraceQrTimeline",
            78,
            1,
            1.45,
            93.2,
            "TraceQrTimeline_PackhouseLine_batch_lot_badge_Lot035"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_036",
            "step_farm_to_bin_reefertrunkline",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "ExoticBerries_TraceQrTimeline",
            96,
            2,
            1.6,
            97.0,
            "TraceQrTimeline_ReeferTrunkLine_step_farm_to_bin_Lot036"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_037",
            "cold_temp_spark_hyperlocaldarkstore",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "TableGrapes_TraceQrTimeline",
            124,
            3,
            1.75,
            94.2,
            "TraceQrTimeline_HyperlocalDarkStore_cold_temp_spark_Lot037"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_038",
            "lab_mrl_shield_horecakitchensupply",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "HighOilGroundnut_TraceQrTimeline",
            110,
            4,
            1.9,
            90.4,
            "TraceQrTimeline_HorecaKitchenSupply_lab_mrl_shield_Lot038"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_039",
            "farmer_profile_bio_mandispotauction",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "LeafyGreens_TraceQrTimeline",
            163,
            5,
            2.05,
            85.9,
            "TraceQrTimeline_MandiSpotAuction_farmer_profile_bio_Lot039"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_040",
            "batch_lot_badge_pulpprocessingdiv",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "BasmatiPaddy_TraceQrTimeline",
            226,
            1,
            1.0,
            81.4,
            "TraceQrTimeline_PulpProcessingDiv_batch_lot_badge_Lot040"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_041",
            "step_farm_to_bin_villagecollection",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "ExoticBerries_TraceQrTimeline",
            39,
            2,
            1.15,
            93.2,
            "TraceQrTimeline_VillageCollection_step_farm_to_bin_Lot041"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_042",
            "cold_temp_spark_hydrocoolingbay",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "TableGrapes_TraceQrTimeline",
            57,
            3,
            1.3,
            97.0,
            "TraceQrTimeline_HydroCoolingBay_cold_temp_spark_Lot042"
        ));
        return rows;
    }

    private static List<TraceQrTimelineControlSpec> loadColdTransitStageSpecs() {
        List<TraceQrTimelineControlSpec> rows = new ArrayList<>(22);
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_043",
            "lab_mrl_shield_pulpprocessingdiv",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            125,
            4,
            1.45,
            91.6,
            "TraceQrTimeline_PulpProcessingDiv_lab_mrl_shield_Lot043"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_044",
            "farmer_profile_bio_villagecollection",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            178,
            5,
            1.6,
            87.1,
            "TraceQrTimeline_VillageCollection_farmer_profile_bio_Lot044"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_045",
            "batch_lot_badge_hydrocoolingbay",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            241,
            1,
            1.75,
            82.6,
            "TraceQrTimeline_HydroCoolingBay_batch_lot_badge_Lot045"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_046",
            "step_farm_to_bin_controlledatmos",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            54,
            2,
            1.9,
            94.4,
            "TraceQrTimeline_ControlledAtmos_step_farm_to_bin_Lot046"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_047",
            "cold_temp_spark_citycrossdock",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            72,
            3,
            2.05,
            91.6,
            "TraceQrTimeline_CityCrossDock_cold_temp_spark_Lot047"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_048",
            "lab_mrl_shield_kiranamorningdrop",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            100,
            4,
            1.0,
            95.4,
            "TraceQrTimeline_KiranaMorningDrop_lab_mrl_shield_Lot048"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_049",
            "farmer_profile_bio_directharvestbox",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            143,
            5,
            1.15,
            91.6,
            "TraceQrTimeline_DirectHarvestBox_farmer_profile_bio_Lot049"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_050",
            "batch_lot_badge_exportphytolane",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            196,
            1,
            1.3,
            87.1,
            "TraceQrTimeline_ExportPhytoLane_batch_lot_badge_Lot050"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_051",
            "step_farm_to_bin_foodbankrecovery",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            259,
            2,
            1.45,
            82.6,
            "TraceQrTimeline_FoodBankRecovery_step_farm_to_bin_Lot051"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_052",
            "cold_temp_spark_fpoaggregation",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            72,
            3,
            1.6,
            94.4,
            "TraceQrTimeline_FpoAggregation_cold_temp_spark_Lot052"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_053",
            "lab_mrl_shield_packhouseline",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            90,
            4,
            1.75,
            91.6,
            "TraceQrTimeline_PackhouseLine_lab_mrl_shield_Lot053"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_054",
            "farmer_profile_bio_reefertrunkline",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            118,
            5,
            1.9,
            95.4,
            "TraceQrTimeline_ReeferTrunkLine_farmer_profile_bio_Lot054"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_055",
            "batch_lot_badge_hyperlocaldarkstore",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            161,
            1,
            2.05,
            91.6,
            "TraceQrTimeline_HyperlocalDarkStore_batch_lot_badge_Lot055"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_056",
            "step_farm_to_bin_horecakitchensupply",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            214,
            2,
            1.0,
            87.1,
            "TraceQrTimeline_HorecaKitchenSupply_step_farm_to_bin_Lot056"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_057",
            "cold_temp_spark_mandispotauction",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            220,
            3,
            1.15,
            82.6,
            "TraceQrTimeline_MandiSpotAuction_cold_temp_spark_Lot057"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_058",
            "lab_mrl_shield_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            33,
            4,
            1.3,
            94.4,
            "TraceQrTimeline_PulpProcessingDiv_lab_mrl_shield_Lot058"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_059",
            "farmer_profile_bio_villagecollection",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            51,
            5,
            1.45,
            91.6,
            "TraceQrTimeline_VillageCollection_farmer_profile_bio_Lot059"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_060",
            "batch_lot_badge_hydrocoolingbay",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            79,
            1,
            1.6,
            95.4,
            "TraceQrTimeline_HydroCoolingBay_batch_lot_badge_Lot060"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_061",
            "step_farm_to_bin_controlledatmos",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            122,
            2,
            1.75,
            91.6,
            "TraceQrTimeline_ControlledAtmos_step_farm_to_bin_Lot061"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_062",
            "cold_temp_spark_citycrossdock",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            175,
            3,
            1.9,
            87.1,
            "TraceQrTimeline_CityCrossDock_cold_temp_spark_Lot062"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_063",
            "lab_mrl_shield_kiranamorningdrop",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            238,
            4,
            2.05,
            82.6,
            "TraceQrTimeline_KiranaMorningDrop_lab_mrl_shield_Lot063"
        ));
        return rows;
    }

    private static List<TraceQrTimelineControlSpec> loadDarkStoreStageSpecs() {
        List<TraceQrTimelineControlSpec> rows = new ArrayList<>(22);
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_064",
            "farmer_profile_bio_controlledatmos",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "BasmatiPaddy_TraceQrTimeline",
            66,
            5,
            1.0,
            92.8,
            "TraceQrTimeline_ControlledAtmos_farmer_profile_bio_Lot064"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_065",
            "batch_lot_badge_citycrossdock",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "ExoticBerries_TraceQrTimeline",
            94,
            1,
            1.15,
            89.4,
            "TraceQrTimeline_CityCrossDock_batch_lot_badge_Lot065"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_066",
            "step_farm_to_bin_kiranamorningdrop",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "TableGrapes_TraceQrTimeline",
            137,
            2,
            1.3,
            92.8,
            "TraceQrTimeline_KiranaMorningDrop_step_farm_to_bin_Lot066"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_067",
            "cold_temp_spark_directharvestbox",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "HighOilGroundnut_TraceQrTimeline",
            190,
            3,
            1.45,
            88.3,
            "TraceQrTimeline_DirectHarvestBox_cold_temp_spark_Lot067"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_068",
            "lab_mrl_shield_exportphytolane",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "LeafyGreens_TraceQrTimeline",
            253,
            4,
            1.6,
            83.8,
            "TraceQrTimeline_ExportPhytoLane_lab_mrl_shield_Lot068"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_069",
            "farmer_profile_bio_foodbankrecovery",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "BasmatiPaddy_TraceQrTimeline",
            66,
            5,
            1.75,
            95.6,
            "TraceQrTimeline_FoodBankRecovery_farmer_profile_bio_Lot069"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_070",
            "batch_lot_badge_fpoaggregation",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "ExoticBerries_TraceQrTimeline",
            84,
            1,
            1.9,
            92.8,
            "TraceQrTimeline_FpoAggregation_batch_lot_badge_Lot070"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_071",
            "step_farm_to_bin_packhouseline",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "TableGrapes_TraceQrTimeline",
            112,
            2,
            2.05,
            89.4,
            "TraceQrTimeline_PackhouseLine_step_farm_to_bin_Lot071"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_072",
            "cold_temp_spark_reefertrunkline",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "HighOilGroundnut_TraceQrTimeline",
            155,
            3,
            1.0,
            92.8,
            "TraceQrTimeline_ReeferTrunkLine_cold_temp_spark_Lot072"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_073",
            "lab_mrl_shield_hyperlocaldarkstore",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "LeafyGreens_TraceQrTimeline",
            208,
            4,
            1.15,
            88.3,
            "TraceQrTimeline_HyperlocalDarkStore_lab_mrl_shield_Lot073"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_074",
            "farmer_profile_bio_horecakitchensupply",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "BasmatiPaddy_TraceQrTimeline",
            271,
            5,
            1.3,
            83.8,
            "TraceQrTimeline_HorecaKitchenSupply_farmer_profile_bio_Lot074"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_075",
            "batch_lot_badge_mandispotauction",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "ExoticBerries_TraceQrTimeline",
            84,
            1,
            1.45,
            95.6,
            "TraceQrTimeline_MandiSpotAuction_batch_lot_badge_Lot075"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_076",
            "step_farm_to_bin_pulpprocessingdiv",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "TableGrapes_TraceQrTimeline",
            45,
            2,
            1.6,
            92.8,
            "TraceQrTimeline_PulpProcessingDiv_step_farm_to_bin_Lot076"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_077",
            "cold_temp_spark_villagecollection",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "HighOilGroundnut_TraceQrTimeline",
            73,
            3,
            1.75,
            89.4,
            "TraceQrTimeline_VillageCollection_cold_temp_spark_Lot077"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_078",
            "lab_mrl_shield_hydrocoolingbay",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "LeafyGreens_TraceQrTimeline",
            116,
            4,
            1.9,
            92.8,
            "TraceQrTimeline_HydroCoolingBay_lab_mrl_shield_Lot078"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_079",
            "farmer_profile_bio_controlledatmos",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "BasmatiPaddy_TraceQrTimeline",
            169,
            5,
            2.05,
            88.3,
            "TraceQrTimeline_ControlledAtmos_farmer_profile_bio_Lot079"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_080",
            "batch_lot_badge_citycrossdock",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "ExoticBerries_TraceQrTimeline",
            232,
            1,
            1.0,
            83.8,
            "TraceQrTimeline_CityCrossDock_batch_lot_badge_Lot080"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_081",
            "step_farm_to_bin_kiranamorningdrop",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "TableGrapes_TraceQrTimeline",
            45,
            2,
            1.15,
            95.6,
            "TraceQrTimeline_KiranaMorningDrop_step_farm_to_bin_Lot081"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_082",
            "cold_temp_spark_directharvestbox",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "HighOilGroundnut_TraceQrTimeline",
            63,
            3,
            1.3,
            92.8,
            "TraceQrTimeline_DirectHarvestBox_cold_temp_spark_Lot082"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_083",
            "lab_mrl_shield_exportphytolane",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "LeafyGreens_TraceQrTimeline",
            91,
            4,
            1.45,
            89.4,
            "TraceQrTimeline_ExportPhytoLane_lab_mrl_shield_Lot083"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_084",
            "farmer_profile_bio_foodbankrecovery",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "BasmatiPaddy_TraceQrTimeline",
            134,
            5,
            1.6,
            92.8,
            "TraceQrTimeline_FoodBankRecovery_farmer_profile_bio_Lot084"
        ));
        return rows;
    }

    private static List<TraceQrTimelineControlSpec> loadSettlementStageSpecs() {
        List<TraceQrTimelineControlSpec> rows = new ArrayList<>(22);
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_085",
            "batch_lot_badge_directharvestbox",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            247,
            1,
            1.75,
            85.0,
            "TraceQrTimeline_DirectHarvestBox_batch_lot_badge_Lot085"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_086",
            "step_farm_to_bin_exportphytolane",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            60,
            2,
            1.9,
            96.8,
            "TraceQrTimeline_ExportPhytoLane_step_farm_to_bin_Lot086"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_087",
            "cold_temp_spark_foodbankrecovery",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            78,
            3,
            2.05,
            94.0,
            "TraceQrTimeline_FoodBankRecovery_cold_temp_spark_Lot087"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_088",
            "lab_mrl_shield_fpoaggregation",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            106,
            4,
            1.0,
            90.6,
            "TraceQrTimeline_FpoAggregation_lab_mrl_shield_Lot088"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_089",
            "farmer_profile_bio_packhouseline",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            149,
            5,
            1.15,
            86.8,
            "TraceQrTimeline_PackhouseLine_farmer_profile_bio_Lot089"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_090",
            "batch_lot_badge_reefertrunkline",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            202,
            1,
            1.3,
            89.5,
            "TraceQrTimeline_ReeferTrunkLine_batch_lot_badge_Lot090"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_091",
            "step_farm_to_bin_hyperlocaldarkstore",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            265,
            2,
            1.45,
            85.0,
            "TraceQrTimeline_HyperlocalDarkStore_step_farm_to_bin_Lot091"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_092",
            "cold_temp_spark_horecakitchensupply",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            78,
            3,
            1.6,
            96.8,
            "TraceQrTimeline_HorecaKitchenSupply_cold_temp_spark_Lot092"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_093",
            "lab_mrl_shield_mandispotauction",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            96,
            4,
            1.75,
            94.0,
            "TraceQrTimeline_MandiSpotAuction_lab_mrl_shield_Lot093"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_094",
            "farmer_profile_bio_pulpprocessingdiv",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            124,
            5,
            1.9,
            90.6,
            "TraceQrTimeline_PulpProcessingDiv_farmer_profile_bio_Lot094"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_095",
            "batch_lot_badge_villagecollection",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            110,
            1,
            2.05,
            86.8,
            "TraceQrTimeline_VillageCollection_batch_lot_badge_Lot095"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_096",
            "step_farm_to_bin_hydrocoolingbay",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            163,
            2,
            1.0,
            89.5,
            "TraceQrTimeline_HydroCoolingBay_step_farm_to_bin_Lot096"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_097",
            "cold_temp_spark_controlledatmos",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            226,
            3,
            1.15,
            85.0,
            "TraceQrTimeline_ControlledAtmos_cold_temp_spark_Lot097"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_098",
            "lab_mrl_shield_citycrossdock",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            39,
            4,
            1.3,
            96.8,
            "TraceQrTimeline_CityCrossDock_lab_mrl_shield_Lot098"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_099",
            "farmer_profile_bio_kiranamorningdrop",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            57,
            5,
            1.45,
            94.0,
            "TraceQrTimeline_KiranaMorningDrop_farmer_profile_bio_Lot099"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_100",
            "batch_lot_badge_directharvestbox",
            "UPI_T1_SETTLE_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            85,
            1,
            1.6,
            90.6,
            "TraceQrTimeline_DirectHarvestBox_batch_lot_badge_Lot100"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_step_farm_to_bin_101",
            "step_farm_to_bin_exportphytolane",
            "IOT_LORA_POLL_TRACEQRTIMELINE",
            "SpiceCardamom_TraceQrTimeline",
            128,
            2,
            1.75,
            86.8,
            "TraceQrTimeline_ExportPhytoLane_step_farm_to_bin_Lot101"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_cold_temp_spark_102",
            "cold_temp_spark_foodbankrecovery",
            "VRP_MILK_RUN_TRACEQRTIMELINE",
            "CitrusOrchards_TraceQrTimeline",
            181,
            3,
            1.9,
            89.5,
            "TraceQrTimeline_FoodBankRecovery_cold_temp_spark_Lot102"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_lab_mrl_shield_103",
            "lab_mrl_shield_fpoaggregation",
            "COA_MRL_ASSAY_TRACEQRTIMELINE",
            "A2DairyColdChain_TraceQrTimeline",
            244,
            4,
            2.05,
            85.0,
            "TraceQrTimeline_FpoAggregation_lab_mrl_shield_Lot103"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_farmer_profile_bio_104",
            "farmer_profile_bio_packhouseline",
            "COLD_CHAIN_2_4C_TRACEQRTIMELINE",
            "SolanaceousVeg_TraceQrTimeline",
            57,
            5,
            1.0,
            96.8,
            "TraceQrTimeline_PackhouseLine_farmer_profile_bio_Lot104"
        ));
        rows.add(new TraceQrTimelineControlSpec(
            "ac_trace_qr_timeline_batch_lot_badge_105",
            "batch_lot_badge_reefertrunkline",
            "FEFO_LOT_LOCK_TRACEQRTIMELINE",
            "DurumWheat_TraceQrTimeline",
            75,
            1,
            1.15,
            94.0,
            "TraceQrTimeline_ReeferTrunkLine_batch_lot_badge_Lot105"
        ));
        return rows;
    }

    public double computeTraceQrTimelineStepFarmToBinYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TraceQrTimeline.step_farm_to_bin");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTraceQrTimelineColdTempSparkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TraceQrTimeline.cold_temp_spark");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTraceQrTimelineLabMrlShieldYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TraceQrTimeline.lab_mrl_shield");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTraceQrTimelineFarmerProfileBioYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TraceQrTimeline.farmer_profile_bio");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTraceQrTimelineBatchLotBadgeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TraceQrTimeline.batch_lot_badge");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
