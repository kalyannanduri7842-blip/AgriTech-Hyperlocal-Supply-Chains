package com.agriconnect.supplychain.hyperlocalrouting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DetentionSlaWatchChainEngine {

    public record DetentionSlaWatchControlSpec(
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

    public record DetentionSlaWatchComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<DetentionSlaWatchControlSpec> exceptionsFound
    ) {}

    private final Map<String, DetentionSlaWatchControlSpec> specLedger = new LinkedHashMap<>();

    public DetentionSlaWatchChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<DetentionSlaWatchControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public DetentionSlaWatchComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<DetentionSlaWatchControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new DetentionSlaWatchComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<DetentionSlaWatchControlSpec> loadHarvestStageSpecs() {
        List<DetentionSlaWatchControlSpec> rows = new ArrayList<>(22);
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_001",
            "mandi_gate_wait_fpoaggregation",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            48,
            2,
            1.15,
            96.4,
            "DetentionSlaWatch_FpoAggregation_mandi_gate_wait_Lot001"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_002",
            "store_unload_delay_packhouseline",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            76,
            3,
            1.3,
            93.0,
            "DetentionSlaWatch_PackhouseLine_store_unload_delay_Lot002"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_003",
            "carrier_detent_fee_reefertrunkline",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            119,
            4,
            1.45,
            89.2,
            "DetentionSlaWatch_ReeferTrunkLine_carrier_detent_fee_Lot003"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_004",
            "dwell_heat_risk_hyperlocaldarkstore",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            172,
            5,
            1.6,
            84.7,
            "DetentionSlaWatch_HyperlocalDarkStore_dwell_heat_risk_Lot004"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_005",
            "turnaround_kpi_horecakitchensupply",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            235,
            1,
            1.75,
            80.2,
            "DetentionSlaWatch_HorecaKitchenSupply_turnaround_kpi_Lot005"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_006",
            "mandi_gate_wait_mandispotauction",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            48,
            2,
            1.9,
            97.0,
            "DetentionSlaWatch_MandiSpotAuction_mandi_gate_wait_Lot006"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_007",
            "store_unload_delay_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            66,
            3,
            2.05,
            96.4,
            "DetentionSlaWatch_PulpProcessingDiv_store_unload_delay_Lot007"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_008",
            "carrier_detent_fee_villagecollection",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            94,
            4,
            1.0,
            93.0,
            "DetentionSlaWatch_VillageCollection_carrier_detent_fee_Lot008"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_009",
            "dwell_heat_risk_hydrocoolingbay",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            137,
            5,
            1.15,
            89.2,
            "DetentionSlaWatch_HydroCoolingBay_dwell_heat_risk_Lot009"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_010",
            "turnaround_kpi_controlledatmos",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            190,
            1,
            1.3,
            84.7,
            "DetentionSlaWatch_ControlledAtmos_turnaround_kpi_Lot010"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_011",
            "mandi_gate_wait_citycrossdock",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            253,
            2,
            1.45,
            80.2,
            "DetentionSlaWatch_CityCrossDock_mandi_gate_wait_Lot011"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_012",
            "store_unload_delay_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            66,
            3,
            1.6,
            97.0,
            "DetentionSlaWatch_KiranaMorningDrop_store_unload_delay_Lot012"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_013",
            "carrier_detent_fee_directharvestbox",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            84,
            4,
            1.75,
            96.4,
            "DetentionSlaWatch_DirectHarvestBox_carrier_detent_fee_Lot013"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_014",
            "dwell_heat_risk_exportphytolane",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            112,
            5,
            1.9,
            93.0,
            "DetentionSlaWatch_ExportPhytoLane_dwell_heat_risk_Lot014"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_015",
            "turnaround_kpi_foodbankrecovery",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            155,
            1,
            2.05,
            89.2,
            "DetentionSlaWatch_FoodBankRecovery_turnaround_kpi_Lot015"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_016",
            "mandi_gate_wait_fpoaggregation",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            208,
            2,
            1.0,
            84.7,
            "DetentionSlaWatch_FpoAggregation_mandi_gate_wait_Lot016"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_017",
            "store_unload_delay_packhouseline",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            271,
            3,
            1.15,
            80.2,
            "DetentionSlaWatch_PackhouseLine_store_unload_delay_Lot017"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_018",
            "carrier_detent_fee_reefertrunkline",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            84,
            4,
            1.3,
            97.0,
            "DetentionSlaWatch_ReeferTrunkLine_carrier_detent_fee_Lot018"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_019",
            "dwell_heat_risk_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            45,
            5,
            1.45,
            96.4,
            "DetentionSlaWatch_HyperlocalDarkStore_dwell_heat_risk_Lot019"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_020",
            "turnaround_kpi_horecakitchensupply",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            73,
            1,
            1.6,
            93.0,
            "DetentionSlaWatch_HorecaKitchenSupply_turnaround_kpi_Lot020"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_021",
            "mandi_gate_wait_mandispotauction",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            116,
            2,
            1.75,
            89.2,
            "DetentionSlaWatch_MandiSpotAuction_mandi_gate_wait_Lot021"
        ));
        return rows;
    }

    private static List<DetentionSlaWatchControlSpec> loadSortingStageSpecs() {
        List<DetentionSlaWatchControlSpec> rows = new ArrayList<>(22);
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_022",
            "store_unload_delay_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "TableGrapes_DetentionSlaWatch",
            229,
            3,
            1.9,
            81.4,
            "DetentionSlaWatch_HyperlocalDarkStore_store_unload_delay_Lot022"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_023",
            "carrier_detent_fee_horecakitchensupply",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "HighOilGroundnut_DetentionSlaWatch",
            42,
            4,
            2.05,
            93.2,
            "DetentionSlaWatch_HorecaKitchenSupply_carrier_detent_fee_Lot023"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_024",
            "dwell_heat_risk_mandispotauction",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "LeafyGreens_DetentionSlaWatch",
            60,
            5,
            1.0,
            97.0,
            "DetentionSlaWatch_MandiSpotAuction_dwell_heat_risk_Lot024"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_025",
            "turnaround_kpi_pulpprocessingdiv",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "BasmatiPaddy_DetentionSlaWatch",
            88,
            1,
            1.15,
            94.2,
            "DetentionSlaWatch_PulpProcessingDiv_turnaround_kpi_Lot025"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_026",
            "mandi_gate_wait_villagecollection",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "ExoticBerries_DetentionSlaWatch",
            131,
            2,
            1.3,
            90.4,
            "DetentionSlaWatch_VillageCollection_mandi_gate_wait_Lot026"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_027",
            "store_unload_delay_hydrocoolingbay",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "TableGrapes_DetentionSlaWatch",
            184,
            3,
            1.45,
            85.9,
            "DetentionSlaWatch_HydroCoolingBay_store_unload_delay_Lot027"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_028",
            "carrier_detent_fee_controlledatmos",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "HighOilGroundnut_DetentionSlaWatch",
            247,
            4,
            1.6,
            81.4,
            "DetentionSlaWatch_ControlledAtmos_carrier_detent_fee_Lot028"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_029",
            "dwell_heat_risk_citycrossdock",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "LeafyGreens_DetentionSlaWatch",
            60,
            5,
            1.75,
            93.2,
            "DetentionSlaWatch_CityCrossDock_dwell_heat_risk_Lot029"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_030",
            "turnaround_kpi_kiranamorningdrop",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "BasmatiPaddy_DetentionSlaWatch",
            78,
            1,
            1.9,
            97.0,
            "DetentionSlaWatch_KiranaMorningDrop_turnaround_kpi_Lot030"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_031",
            "mandi_gate_wait_directharvestbox",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "ExoticBerries_DetentionSlaWatch",
            106,
            2,
            2.05,
            94.2,
            "DetentionSlaWatch_DirectHarvestBox_mandi_gate_wait_Lot031"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_032",
            "store_unload_delay_exportphytolane",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "TableGrapes_DetentionSlaWatch",
            149,
            3,
            1.0,
            90.4,
            "DetentionSlaWatch_ExportPhytoLane_store_unload_delay_Lot032"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_033",
            "carrier_detent_fee_foodbankrecovery",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "HighOilGroundnut_DetentionSlaWatch",
            202,
            4,
            1.15,
            85.9,
            "DetentionSlaWatch_FoodBankRecovery_carrier_detent_fee_Lot033"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_034",
            "dwell_heat_risk_fpoaggregation",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "LeafyGreens_DetentionSlaWatch",
            265,
            5,
            1.3,
            81.4,
            "DetentionSlaWatch_FpoAggregation_dwell_heat_risk_Lot034"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_035",
            "turnaround_kpi_packhouseline",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "BasmatiPaddy_DetentionSlaWatch",
            78,
            1,
            1.45,
            93.2,
            "DetentionSlaWatch_PackhouseLine_turnaround_kpi_Lot035"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_036",
            "mandi_gate_wait_reefertrunkline",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "ExoticBerries_DetentionSlaWatch",
            96,
            2,
            1.6,
            97.0,
            "DetentionSlaWatch_ReeferTrunkLine_mandi_gate_wait_Lot036"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_037",
            "store_unload_delay_hyperlocaldarkstore",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "TableGrapes_DetentionSlaWatch",
            124,
            3,
            1.75,
            94.2,
            "DetentionSlaWatch_HyperlocalDarkStore_store_unload_delay_Lot037"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_038",
            "carrier_detent_fee_horecakitchensupply",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "HighOilGroundnut_DetentionSlaWatch",
            110,
            4,
            1.9,
            90.4,
            "DetentionSlaWatch_HorecaKitchenSupply_carrier_detent_fee_Lot038"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_039",
            "dwell_heat_risk_mandispotauction",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "LeafyGreens_DetentionSlaWatch",
            163,
            5,
            2.05,
            85.9,
            "DetentionSlaWatch_MandiSpotAuction_dwell_heat_risk_Lot039"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_040",
            "turnaround_kpi_pulpprocessingdiv",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "BasmatiPaddy_DetentionSlaWatch",
            226,
            1,
            1.0,
            81.4,
            "DetentionSlaWatch_PulpProcessingDiv_turnaround_kpi_Lot040"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_041",
            "mandi_gate_wait_villagecollection",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "ExoticBerries_DetentionSlaWatch",
            39,
            2,
            1.15,
            93.2,
            "DetentionSlaWatch_VillageCollection_mandi_gate_wait_Lot041"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_042",
            "store_unload_delay_hydrocoolingbay",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "TableGrapes_DetentionSlaWatch",
            57,
            3,
            1.3,
            97.0,
            "DetentionSlaWatch_HydroCoolingBay_store_unload_delay_Lot042"
        ));
        return rows;
    }

    private static List<DetentionSlaWatchControlSpec> loadColdTransitStageSpecs() {
        List<DetentionSlaWatchControlSpec> rows = new ArrayList<>(22);
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_043",
            "carrier_detent_fee_pulpprocessingdiv",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            125,
            4,
            1.45,
            91.6,
            "DetentionSlaWatch_PulpProcessingDiv_carrier_detent_fee_Lot043"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_044",
            "dwell_heat_risk_villagecollection",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            178,
            5,
            1.6,
            87.1,
            "DetentionSlaWatch_VillageCollection_dwell_heat_risk_Lot044"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_045",
            "turnaround_kpi_hydrocoolingbay",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            241,
            1,
            1.75,
            82.6,
            "DetentionSlaWatch_HydroCoolingBay_turnaround_kpi_Lot045"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_046",
            "mandi_gate_wait_controlledatmos",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            54,
            2,
            1.9,
            94.4,
            "DetentionSlaWatch_ControlledAtmos_mandi_gate_wait_Lot046"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_047",
            "store_unload_delay_citycrossdock",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            72,
            3,
            2.05,
            91.6,
            "DetentionSlaWatch_CityCrossDock_store_unload_delay_Lot047"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_048",
            "carrier_detent_fee_kiranamorningdrop",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            100,
            4,
            1.0,
            95.4,
            "DetentionSlaWatch_KiranaMorningDrop_carrier_detent_fee_Lot048"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_049",
            "dwell_heat_risk_directharvestbox",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            143,
            5,
            1.15,
            91.6,
            "DetentionSlaWatch_DirectHarvestBox_dwell_heat_risk_Lot049"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_050",
            "turnaround_kpi_exportphytolane",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            196,
            1,
            1.3,
            87.1,
            "DetentionSlaWatch_ExportPhytoLane_turnaround_kpi_Lot050"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_051",
            "mandi_gate_wait_foodbankrecovery",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            259,
            2,
            1.45,
            82.6,
            "DetentionSlaWatch_FoodBankRecovery_mandi_gate_wait_Lot051"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_052",
            "store_unload_delay_fpoaggregation",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            72,
            3,
            1.6,
            94.4,
            "DetentionSlaWatch_FpoAggregation_store_unload_delay_Lot052"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_053",
            "carrier_detent_fee_packhouseline",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            90,
            4,
            1.75,
            91.6,
            "DetentionSlaWatch_PackhouseLine_carrier_detent_fee_Lot053"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_054",
            "dwell_heat_risk_reefertrunkline",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            118,
            5,
            1.9,
            95.4,
            "DetentionSlaWatch_ReeferTrunkLine_dwell_heat_risk_Lot054"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_055",
            "turnaround_kpi_hyperlocaldarkstore",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            161,
            1,
            2.05,
            91.6,
            "DetentionSlaWatch_HyperlocalDarkStore_turnaround_kpi_Lot055"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_056",
            "mandi_gate_wait_horecakitchensupply",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            214,
            2,
            1.0,
            87.1,
            "DetentionSlaWatch_HorecaKitchenSupply_mandi_gate_wait_Lot056"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_057",
            "store_unload_delay_mandispotauction",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            220,
            3,
            1.15,
            82.6,
            "DetentionSlaWatch_MandiSpotAuction_store_unload_delay_Lot057"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_058",
            "carrier_detent_fee_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            33,
            4,
            1.3,
            94.4,
            "DetentionSlaWatch_PulpProcessingDiv_carrier_detent_fee_Lot058"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_059",
            "dwell_heat_risk_villagecollection",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            51,
            5,
            1.45,
            91.6,
            "DetentionSlaWatch_VillageCollection_dwell_heat_risk_Lot059"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_060",
            "turnaround_kpi_hydrocoolingbay",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            79,
            1,
            1.6,
            95.4,
            "DetentionSlaWatch_HydroCoolingBay_turnaround_kpi_Lot060"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_061",
            "mandi_gate_wait_controlledatmos",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            122,
            2,
            1.75,
            91.6,
            "DetentionSlaWatch_ControlledAtmos_mandi_gate_wait_Lot061"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_062",
            "store_unload_delay_citycrossdock",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            175,
            3,
            1.9,
            87.1,
            "DetentionSlaWatch_CityCrossDock_store_unload_delay_Lot062"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_063",
            "carrier_detent_fee_kiranamorningdrop",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            238,
            4,
            2.05,
            82.6,
            "DetentionSlaWatch_KiranaMorningDrop_carrier_detent_fee_Lot063"
        ));
        return rows;
    }

    private static List<DetentionSlaWatchControlSpec> loadDarkStoreStageSpecs() {
        List<DetentionSlaWatchControlSpec> rows = new ArrayList<>(22);
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_064",
            "dwell_heat_risk_controlledatmos",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "BasmatiPaddy_DetentionSlaWatch",
            66,
            5,
            1.0,
            92.8,
            "DetentionSlaWatch_ControlledAtmos_dwell_heat_risk_Lot064"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_065",
            "turnaround_kpi_citycrossdock",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "ExoticBerries_DetentionSlaWatch",
            94,
            1,
            1.15,
            89.4,
            "DetentionSlaWatch_CityCrossDock_turnaround_kpi_Lot065"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_066",
            "mandi_gate_wait_kiranamorningdrop",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "TableGrapes_DetentionSlaWatch",
            137,
            2,
            1.3,
            92.8,
            "DetentionSlaWatch_KiranaMorningDrop_mandi_gate_wait_Lot066"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_067",
            "store_unload_delay_directharvestbox",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "HighOilGroundnut_DetentionSlaWatch",
            190,
            3,
            1.45,
            88.3,
            "DetentionSlaWatch_DirectHarvestBox_store_unload_delay_Lot067"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_068",
            "carrier_detent_fee_exportphytolane",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "LeafyGreens_DetentionSlaWatch",
            253,
            4,
            1.6,
            83.8,
            "DetentionSlaWatch_ExportPhytoLane_carrier_detent_fee_Lot068"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_069",
            "dwell_heat_risk_foodbankrecovery",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "BasmatiPaddy_DetentionSlaWatch",
            66,
            5,
            1.75,
            95.6,
            "DetentionSlaWatch_FoodBankRecovery_dwell_heat_risk_Lot069"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_070",
            "turnaround_kpi_fpoaggregation",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "ExoticBerries_DetentionSlaWatch",
            84,
            1,
            1.9,
            92.8,
            "DetentionSlaWatch_FpoAggregation_turnaround_kpi_Lot070"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_071",
            "mandi_gate_wait_packhouseline",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "TableGrapes_DetentionSlaWatch",
            112,
            2,
            2.05,
            89.4,
            "DetentionSlaWatch_PackhouseLine_mandi_gate_wait_Lot071"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_072",
            "store_unload_delay_reefertrunkline",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "HighOilGroundnut_DetentionSlaWatch",
            155,
            3,
            1.0,
            92.8,
            "DetentionSlaWatch_ReeferTrunkLine_store_unload_delay_Lot072"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_073",
            "carrier_detent_fee_hyperlocaldarkstore",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "LeafyGreens_DetentionSlaWatch",
            208,
            4,
            1.15,
            88.3,
            "DetentionSlaWatch_HyperlocalDarkStore_carrier_detent_fee_Lot073"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_074",
            "dwell_heat_risk_horecakitchensupply",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "BasmatiPaddy_DetentionSlaWatch",
            271,
            5,
            1.3,
            83.8,
            "DetentionSlaWatch_HorecaKitchenSupply_dwell_heat_risk_Lot074"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_075",
            "turnaround_kpi_mandispotauction",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "ExoticBerries_DetentionSlaWatch",
            84,
            1,
            1.45,
            95.6,
            "DetentionSlaWatch_MandiSpotAuction_turnaround_kpi_Lot075"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_076",
            "mandi_gate_wait_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "TableGrapes_DetentionSlaWatch",
            45,
            2,
            1.6,
            92.8,
            "DetentionSlaWatch_PulpProcessingDiv_mandi_gate_wait_Lot076"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_077",
            "store_unload_delay_villagecollection",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "HighOilGroundnut_DetentionSlaWatch",
            73,
            3,
            1.75,
            89.4,
            "DetentionSlaWatch_VillageCollection_store_unload_delay_Lot077"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_078",
            "carrier_detent_fee_hydrocoolingbay",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "LeafyGreens_DetentionSlaWatch",
            116,
            4,
            1.9,
            92.8,
            "DetentionSlaWatch_HydroCoolingBay_carrier_detent_fee_Lot078"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_079",
            "dwell_heat_risk_controlledatmos",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "BasmatiPaddy_DetentionSlaWatch",
            169,
            5,
            2.05,
            88.3,
            "DetentionSlaWatch_ControlledAtmos_dwell_heat_risk_Lot079"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_080",
            "turnaround_kpi_citycrossdock",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "ExoticBerries_DetentionSlaWatch",
            232,
            1,
            1.0,
            83.8,
            "DetentionSlaWatch_CityCrossDock_turnaround_kpi_Lot080"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_081",
            "mandi_gate_wait_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "TableGrapes_DetentionSlaWatch",
            45,
            2,
            1.15,
            95.6,
            "DetentionSlaWatch_KiranaMorningDrop_mandi_gate_wait_Lot081"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_082",
            "store_unload_delay_directharvestbox",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "HighOilGroundnut_DetentionSlaWatch",
            63,
            3,
            1.3,
            92.8,
            "DetentionSlaWatch_DirectHarvestBox_store_unload_delay_Lot082"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_083",
            "carrier_detent_fee_exportphytolane",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "LeafyGreens_DetentionSlaWatch",
            91,
            4,
            1.45,
            89.4,
            "DetentionSlaWatch_ExportPhytoLane_carrier_detent_fee_Lot083"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_084",
            "dwell_heat_risk_foodbankrecovery",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "BasmatiPaddy_DetentionSlaWatch",
            134,
            5,
            1.6,
            92.8,
            "DetentionSlaWatch_FoodBankRecovery_dwell_heat_risk_Lot084"
        ));
        return rows;
    }

    private static List<DetentionSlaWatchControlSpec> loadSettlementStageSpecs() {
        List<DetentionSlaWatchControlSpec> rows = new ArrayList<>(22);
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_085",
            "turnaround_kpi_directharvestbox",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            247,
            1,
            1.75,
            85.0,
            "DetentionSlaWatch_DirectHarvestBox_turnaround_kpi_Lot085"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_086",
            "mandi_gate_wait_exportphytolane",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            60,
            2,
            1.9,
            96.8,
            "DetentionSlaWatch_ExportPhytoLane_mandi_gate_wait_Lot086"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_087",
            "store_unload_delay_foodbankrecovery",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            78,
            3,
            2.05,
            94.0,
            "DetentionSlaWatch_FoodBankRecovery_store_unload_delay_Lot087"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_088",
            "carrier_detent_fee_fpoaggregation",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            106,
            4,
            1.0,
            90.6,
            "DetentionSlaWatch_FpoAggregation_carrier_detent_fee_Lot088"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_089",
            "dwell_heat_risk_packhouseline",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            149,
            5,
            1.15,
            86.8,
            "DetentionSlaWatch_PackhouseLine_dwell_heat_risk_Lot089"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_090",
            "turnaround_kpi_reefertrunkline",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            202,
            1,
            1.3,
            89.5,
            "DetentionSlaWatch_ReeferTrunkLine_turnaround_kpi_Lot090"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_091",
            "mandi_gate_wait_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            265,
            2,
            1.45,
            85.0,
            "DetentionSlaWatch_HyperlocalDarkStore_mandi_gate_wait_Lot091"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_092",
            "store_unload_delay_horecakitchensupply",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            78,
            3,
            1.6,
            96.8,
            "DetentionSlaWatch_HorecaKitchenSupply_store_unload_delay_Lot092"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_093",
            "carrier_detent_fee_mandispotauction",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            96,
            4,
            1.75,
            94.0,
            "DetentionSlaWatch_MandiSpotAuction_carrier_detent_fee_Lot093"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_094",
            "dwell_heat_risk_pulpprocessingdiv",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            124,
            5,
            1.9,
            90.6,
            "DetentionSlaWatch_PulpProcessingDiv_dwell_heat_risk_Lot094"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_095",
            "turnaround_kpi_villagecollection",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            110,
            1,
            2.05,
            86.8,
            "DetentionSlaWatch_VillageCollection_turnaround_kpi_Lot095"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_096",
            "mandi_gate_wait_hydrocoolingbay",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            163,
            2,
            1.0,
            89.5,
            "DetentionSlaWatch_HydroCoolingBay_mandi_gate_wait_Lot096"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_097",
            "store_unload_delay_controlledatmos",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            226,
            3,
            1.15,
            85.0,
            "DetentionSlaWatch_ControlledAtmos_store_unload_delay_Lot097"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_098",
            "carrier_detent_fee_citycrossdock",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            39,
            4,
            1.3,
            96.8,
            "DetentionSlaWatch_CityCrossDock_carrier_detent_fee_Lot098"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_099",
            "dwell_heat_risk_kiranamorningdrop",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            57,
            5,
            1.45,
            94.0,
            "DetentionSlaWatch_KiranaMorningDrop_dwell_heat_risk_Lot099"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_100",
            "turnaround_kpi_directharvestbox",
            "UPI_T1_SETTLE_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            85,
            1,
            1.6,
            90.6,
            "DetentionSlaWatch_DirectHarvestBox_turnaround_kpi_Lot100"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_mandi_gate_wait_101",
            "mandi_gate_wait_exportphytolane",
            "IOT_LORA_POLL_DETENTIONSLAWATCH",
            "SpiceCardamom_DetentionSlaWatch",
            128,
            2,
            1.75,
            86.8,
            "DetentionSlaWatch_ExportPhytoLane_mandi_gate_wait_Lot101"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_store_unload_delay_102",
            "store_unload_delay_foodbankrecovery",
            "VRP_MILK_RUN_DETENTIONSLAWATCH",
            "CitrusOrchards_DetentionSlaWatch",
            181,
            3,
            1.9,
            89.5,
            "DetentionSlaWatch_FoodBankRecovery_store_unload_delay_Lot102"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_carrier_detent_fee_103",
            "carrier_detent_fee_fpoaggregation",
            "COA_MRL_ASSAY_DETENTIONSLAWATCH",
            "A2DairyColdChain_DetentionSlaWatch",
            244,
            4,
            2.05,
            85.0,
            "DetentionSlaWatch_FpoAggregation_carrier_detent_fee_Lot103"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_dwell_heat_risk_104",
            "dwell_heat_risk_packhouseline",
            "COLD_CHAIN_2_4C_DETENTIONSLAWATCH",
            "SolanaceousVeg_DetentionSlaWatch",
            57,
            5,
            1.0,
            96.8,
            "DetentionSlaWatch_PackhouseLine_dwell_heat_risk_Lot104"
        ));
        rows.add(new DetentionSlaWatchControlSpec(
            "ac_detention_sla_watch_turnaround_kpi_105",
            "turnaround_kpi_reefertrunkline",
            "FEFO_LOT_LOCK_DETENTIONSLAWATCH",
            "DurumWheat_DetentionSlaWatch",
            75,
            1,
            1.15,
            94.0,
            "DetentionSlaWatch_ReeferTrunkLine_turnaround_kpi_Lot105"
        ));
        return rows;
    }

    public double computeDetentionSlaWatchMandiGateWaitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DetentionSlaWatch.mandi_gate_wait");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDetentionSlaWatchStoreUnloadDelayYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DetentionSlaWatch.store_unload_delay");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDetentionSlaWatchCarrierDetentFeeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DetentionSlaWatch.carrier_detent_fee");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDetentionSlaWatchDwellHeatRiskYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DetentionSlaWatch.dwell_heat_risk");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDetentionSlaWatchTurnaroundKpiYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DetentionSlaWatch.turnaround_kpi");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
