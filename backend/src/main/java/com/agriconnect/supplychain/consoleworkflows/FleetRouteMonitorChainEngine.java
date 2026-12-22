package com.agriconnect.supplychain.consoleworkflows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FleetRouteMonitorChainEngine {

    public record FleetRouteMonitorControlSpec(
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

    public record FleetRouteMonitorComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<FleetRouteMonitorControlSpec> exceptionsFound
    ) {}

    private final Map<String, FleetRouteMonitorControlSpec> specLedger = new LinkedHashMap<>();

    public FleetRouteMonitorChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<FleetRouteMonitorControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public FleetRouteMonitorComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<FleetRouteMonitorControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new FleetRouteMonitorComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<FleetRouteMonitorControlSpec> loadHarvestStageSpecs() {
        List<FleetRouteMonitorControlSpec> rows = new ArrayList<>(22);
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_001",
            "reefer_gauge_live_fpoaggregation",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            48,
            2,
            1.15,
            96.4,
            "FleetRouteMonitor_FpoAggregation_reefer_gauge_live_Lot001"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_002",
            "detention_red_tag_packhouseline",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            76,
            3,
            1.3,
            93.0,
            "FleetRouteMonitor_PackhouseLine_detention_red_tag_Lot002"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_003",
            "route_eta_delta_reefertrunkline",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            119,
            4,
            1.45,
            89.2,
            "FleetRouteMonitor_ReeferTrunkLine_route_eta_delta_Lot003"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_004",
            "hub_heat_cluster_hyperlocaldarkstore",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            172,
            5,
            1.6,
            84.7,
            "FleetRouteMonitor_HyperlocalDarkStore_hub_heat_cluster_Lot004"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_005",
            "pod_cam_preview_horecakitchensupply",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            235,
            1,
            1.75,
            80.2,
            "FleetRouteMonitor_HorecaKitchenSupply_pod_cam_preview_Lot005"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_006",
            "reefer_gauge_live_mandispotauction",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            48,
            2,
            1.9,
            97.0,
            "FleetRouteMonitor_MandiSpotAuction_reefer_gauge_live_Lot006"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_007",
            "detention_red_tag_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            66,
            3,
            2.05,
            96.4,
            "FleetRouteMonitor_PulpProcessingDiv_detention_red_tag_Lot007"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_008",
            "route_eta_delta_villagecollection",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            94,
            4,
            1.0,
            93.0,
            "FleetRouteMonitor_VillageCollection_route_eta_delta_Lot008"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_009",
            "hub_heat_cluster_hydrocoolingbay",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            137,
            5,
            1.15,
            89.2,
            "FleetRouteMonitor_HydroCoolingBay_hub_heat_cluster_Lot009"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_010",
            "pod_cam_preview_controlledatmos",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            190,
            1,
            1.3,
            84.7,
            "FleetRouteMonitor_ControlledAtmos_pod_cam_preview_Lot010"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_011",
            "reefer_gauge_live_citycrossdock",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            253,
            2,
            1.45,
            80.2,
            "FleetRouteMonitor_CityCrossDock_reefer_gauge_live_Lot011"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_012",
            "detention_red_tag_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            66,
            3,
            1.6,
            97.0,
            "FleetRouteMonitor_KiranaMorningDrop_detention_red_tag_Lot012"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_013",
            "route_eta_delta_directharvestbox",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            84,
            4,
            1.75,
            96.4,
            "FleetRouteMonitor_DirectHarvestBox_route_eta_delta_Lot013"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_014",
            "hub_heat_cluster_exportphytolane",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            112,
            5,
            1.9,
            93.0,
            "FleetRouteMonitor_ExportPhytoLane_hub_heat_cluster_Lot014"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_015",
            "pod_cam_preview_foodbankrecovery",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            155,
            1,
            2.05,
            89.2,
            "FleetRouteMonitor_FoodBankRecovery_pod_cam_preview_Lot015"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_016",
            "reefer_gauge_live_fpoaggregation",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            208,
            2,
            1.0,
            84.7,
            "FleetRouteMonitor_FpoAggregation_reefer_gauge_live_Lot016"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_017",
            "detention_red_tag_packhouseline",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            271,
            3,
            1.15,
            80.2,
            "FleetRouteMonitor_PackhouseLine_detention_red_tag_Lot017"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_018",
            "route_eta_delta_reefertrunkline",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            84,
            4,
            1.3,
            97.0,
            "FleetRouteMonitor_ReeferTrunkLine_route_eta_delta_Lot018"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_019",
            "hub_heat_cluster_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            45,
            5,
            1.45,
            96.4,
            "FleetRouteMonitor_HyperlocalDarkStore_hub_heat_cluster_Lot019"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_020",
            "pod_cam_preview_horecakitchensupply",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            73,
            1,
            1.6,
            93.0,
            "FleetRouteMonitor_HorecaKitchenSupply_pod_cam_preview_Lot020"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_021",
            "reefer_gauge_live_mandispotauction",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            116,
            2,
            1.75,
            89.2,
            "FleetRouteMonitor_MandiSpotAuction_reefer_gauge_live_Lot021"
        ));
        return rows;
    }

    private static List<FleetRouteMonitorControlSpec> loadSortingStageSpecs() {
        List<FleetRouteMonitorControlSpec> rows = new ArrayList<>(22);
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_022",
            "detention_red_tag_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "TableGrapes_FleetRouteMonitor",
            229,
            3,
            1.9,
            81.4,
            "FleetRouteMonitor_HyperlocalDarkStore_detention_red_tag_Lot022"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_023",
            "route_eta_delta_horecakitchensupply",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "HighOilGroundnut_FleetRouteMonitor",
            42,
            4,
            2.05,
            93.2,
            "FleetRouteMonitor_HorecaKitchenSupply_route_eta_delta_Lot023"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_024",
            "hub_heat_cluster_mandispotauction",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "LeafyGreens_FleetRouteMonitor",
            60,
            5,
            1.0,
            97.0,
            "FleetRouteMonitor_MandiSpotAuction_hub_heat_cluster_Lot024"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_025",
            "pod_cam_preview_pulpprocessingdiv",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "BasmatiPaddy_FleetRouteMonitor",
            88,
            1,
            1.15,
            94.2,
            "FleetRouteMonitor_PulpProcessingDiv_pod_cam_preview_Lot025"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_026",
            "reefer_gauge_live_villagecollection",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "ExoticBerries_FleetRouteMonitor",
            131,
            2,
            1.3,
            90.4,
            "FleetRouteMonitor_VillageCollection_reefer_gauge_live_Lot026"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_027",
            "detention_red_tag_hydrocoolingbay",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "TableGrapes_FleetRouteMonitor",
            184,
            3,
            1.45,
            85.9,
            "FleetRouteMonitor_HydroCoolingBay_detention_red_tag_Lot027"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_028",
            "route_eta_delta_controlledatmos",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "HighOilGroundnut_FleetRouteMonitor",
            247,
            4,
            1.6,
            81.4,
            "FleetRouteMonitor_ControlledAtmos_route_eta_delta_Lot028"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_029",
            "hub_heat_cluster_citycrossdock",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "LeafyGreens_FleetRouteMonitor",
            60,
            5,
            1.75,
            93.2,
            "FleetRouteMonitor_CityCrossDock_hub_heat_cluster_Lot029"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_030",
            "pod_cam_preview_kiranamorningdrop",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "BasmatiPaddy_FleetRouteMonitor",
            78,
            1,
            1.9,
            97.0,
            "FleetRouteMonitor_KiranaMorningDrop_pod_cam_preview_Lot030"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_031",
            "reefer_gauge_live_directharvestbox",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "ExoticBerries_FleetRouteMonitor",
            106,
            2,
            2.05,
            94.2,
            "FleetRouteMonitor_DirectHarvestBox_reefer_gauge_live_Lot031"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_032",
            "detention_red_tag_exportphytolane",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "TableGrapes_FleetRouteMonitor",
            149,
            3,
            1.0,
            90.4,
            "FleetRouteMonitor_ExportPhytoLane_detention_red_tag_Lot032"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_033",
            "route_eta_delta_foodbankrecovery",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "HighOilGroundnut_FleetRouteMonitor",
            202,
            4,
            1.15,
            85.9,
            "FleetRouteMonitor_FoodBankRecovery_route_eta_delta_Lot033"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_034",
            "hub_heat_cluster_fpoaggregation",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "LeafyGreens_FleetRouteMonitor",
            265,
            5,
            1.3,
            81.4,
            "FleetRouteMonitor_FpoAggregation_hub_heat_cluster_Lot034"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_035",
            "pod_cam_preview_packhouseline",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "BasmatiPaddy_FleetRouteMonitor",
            78,
            1,
            1.45,
            93.2,
            "FleetRouteMonitor_PackhouseLine_pod_cam_preview_Lot035"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_036",
            "reefer_gauge_live_reefertrunkline",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "ExoticBerries_FleetRouteMonitor",
            96,
            2,
            1.6,
            97.0,
            "FleetRouteMonitor_ReeferTrunkLine_reefer_gauge_live_Lot036"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_037",
            "detention_red_tag_hyperlocaldarkstore",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "TableGrapes_FleetRouteMonitor",
            124,
            3,
            1.75,
            94.2,
            "FleetRouteMonitor_HyperlocalDarkStore_detention_red_tag_Lot037"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_038",
            "route_eta_delta_horecakitchensupply",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "HighOilGroundnut_FleetRouteMonitor",
            110,
            4,
            1.9,
            90.4,
            "FleetRouteMonitor_HorecaKitchenSupply_route_eta_delta_Lot038"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_039",
            "hub_heat_cluster_mandispotauction",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "LeafyGreens_FleetRouteMonitor",
            163,
            5,
            2.05,
            85.9,
            "FleetRouteMonitor_MandiSpotAuction_hub_heat_cluster_Lot039"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_040",
            "pod_cam_preview_pulpprocessingdiv",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "BasmatiPaddy_FleetRouteMonitor",
            226,
            1,
            1.0,
            81.4,
            "FleetRouteMonitor_PulpProcessingDiv_pod_cam_preview_Lot040"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_041",
            "reefer_gauge_live_villagecollection",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "ExoticBerries_FleetRouteMonitor",
            39,
            2,
            1.15,
            93.2,
            "FleetRouteMonitor_VillageCollection_reefer_gauge_live_Lot041"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_042",
            "detention_red_tag_hydrocoolingbay",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "TableGrapes_FleetRouteMonitor",
            57,
            3,
            1.3,
            97.0,
            "FleetRouteMonitor_HydroCoolingBay_detention_red_tag_Lot042"
        ));
        return rows;
    }

    private static List<FleetRouteMonitorControlSpec> loadColdTransitStageSpecs() {
        List<FleetRouteMonitorControlSpec> rows = new ArrayList<>(22);
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_043",
            "route_eta_delta_pulpprocessingdiv",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            125,
            4,
            1.45,
            91.6,
            "FleetRouteMonitor_PulpProcessingDiv_route_eta_delta_Lot043"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_044",
            "hub_heat_cluster_villagecollection",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            178,
            5,
            1.6,
            87.1,
            "FleetRouteMonitor_VillageCollection_hub_heat_cluster_Lot044"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_045",
            "pod_cam_preview_hydrocoolingbay",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            241,
            1,
            1.75,
            82.6,
            "FleetRouteMonitor_HydroCoolingBay_pod_cam_preview_Lot045"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_046",
            "reefer_gauge_live_controlledatmos",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            54,
            2,
            1.9,
            94.4,
            "FleetRouteMonitor_ControlledAtmos_reefer_gauge_live_Lot046"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_047",
            "detention_red_tag_citycrossdock",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            72,
            3,
            2.05,
            91.6,
            "FleetRouteMonitor_CityCrossDock_detention_red_tag_Lot047"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_048",
            "route_eta_delta_kiranamorningdrop",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            100,
            4,
            1.0,
            95.4,
            "FleetRouteMonitor_KiranaMorningDrop_route_eta_delta_Lot048"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_049",
            "hub_heat_cluster_directharvestbox",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            143,
            5,
            1.15,
            91.6,
            "FleetRouteMonitor_DirectHarvestBox_hub_heat_cluster_Lot049"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_050",
            "pod_cam_preview_exportphytolane",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            196,
            1,
            1.3,
            87.1,
            "FleetRouteMonitor_ExportPhytoLane_pod_cam_preview_Lot050"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_051",
            "reefer_gauge_live_foodbankrecovery",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            259,
            2,
            1.45,
            82.6,
            "FleetRouteMonitor_FoodBankRecovery_reefer_gauge_live_Lot051"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_052",
            "detention_red_tag_fpoaggregation",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            72,
            3,
            1.6,
            94.4,
            "FleetRouteMonitor_FpoAggregation_detention_red_tag_Lot052"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_053",
            "route_eta_delta_packhouseline",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            90,
            4,
            1.75,
            91.6,
            "FleetRouteMonitor_PackhouseLine_route_eta_delta_Lot053"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_054",
            "hub_heat_cluster_reefertrunkline",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            118,
            5,
            1.9,
            95.4,
            "FleetRouteMonitor_ReeferTrunkLine_hub_heat_cluster_Lot054"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_055",
            "pod_cam_preview_hyperlocaldarkstore",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            161,
            1,
            2.05,
            91.6,
            "FleetRouteMonitor_HyperlocalDarkStore_pod_cam_preview_Lot055"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_056",
            "reefer_gauge_live_horecakitchensupply",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            214,
            2,
            1.0,
            87.1,
            "FleetRouteMonitor_HorecaKitchenSupply_reefer_gauge_live_Lot056"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_057",
            "detention_red_tag_mandispotauction",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            220,
            3,
            1.15,
            82.6,
            "FleetRouteMonitor_MandiSpotAuction_detention_red_tag_Lot057"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_058",
            "route_eta_delta_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            33,
            4,
            1.3,
            94.4,
            "FleetRouteMonitor_PulpProcessingDiv_route_eta_delta_Lot058"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_059",
            "hub_heat_cluster_villagecollection",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            51,
            5,
            1.45,
            91.6,
            "FleetRouteMonitor_VillageCollection_hub_heat_cluster_Lot059"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_060",
            "pod_cam_preview_hydrocoolingbay",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            79,
            1,
            1.6,
            95.4,
            "FleetRouteMonitor_HydroCoolingBay_pod_cam_preview_Lot060"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_061",
            "reefer_gauge_live_controlledatmos",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            122,
            2,
            1.75,
            91.6,
            "FleetRouteMonitor_ControlledAtmos_reefer_gauge_live_Lot061"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_062",
            "detention_red_tag_citycrossdock",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            175,
            3,
            1.9,
            87.1,
            "FleetRouteMonitor_CityCrossDock_detention_red_tag_Lot062"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_063",
            "route_eta_delta_kiranamorningdrop",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            238,
            4,
            2.05,
            82.6,
            "FleetRouteMonitor_KiranaMorningDrop_route_eta_delta_Lot063"
        ));
        return rows;
    }

    private static List<FleetRouteMonitorControlSpec> loadDarkStoreStageSpecs() {
        List<FleetRouteMonitorControlSpec> rows = new ArrayList<>(22);
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_064",
            "hub_heat_cluster_controlledatmos",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "BasmatiPaddy_FleetRouteMonitor",
            66,
            5,
            1.0,
            92.8,
            "FleetRouteMonitor_ControlledAtmos_hub_heat_cluster_Lot064"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_065",
            "pod_cam_preview_citycrossdock",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "ExoticBerries_FleetRouteMonitor",
            94,
            1,
            1.15,
            89.4,
            "FleetRouteMonitor_CityCrossDock_pod_cam_preview_Lot065"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_066",
            "reefer_gauge_live_kiranamorningdrop",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "TableGrapes_FleetRouteMonitor",
            137,
            2,
            1.3,
            92.8,
            "FleetRouteMonitor_KiranaMorningDrop_reefer_gauge_live_Lot066"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_067",
            "detention_red_tag_directharvestbox",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "HighOilGroundnut_FleetRouteMonitor",
            190,
            3,
            1.45,
            88.3,
            "FleetRouteMonitor_DirectHarvestBox_detention_red_tag_Lot067"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_068",
            "route_eta_delta_exportphytolane",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "LeafyGreens_FleetRouteMonitor",
            253,
            4,
            1.6,
            83.8,
            "FleetRouteMonitor_ExportPhytoLane_route_eta_delta_Lot068"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_069",
            "hub_heat_cluster_foodbankrecovery",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "BasmatiPaddy_FleetRouteMonitor",
            66,
            5,
            1.75,
            95.6,
            "FleetRouteMonitor_FoodBankRecovery_hub_heat_cluster_Lot069"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_070",
            "pod_cam_preview_fpoaggregation",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "ExoticBerries_FleetRouteMonitor",
            84,
            1,
            1.9,
            92.8,
            "FleetRouteMonitor_FpoAggregation_pod_cam_preview_Lot070"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_071",
            "reefer_gauge_live_packhouseline",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "TableGrapes_FleetRouteMonitor",
            112,
            2,
            2.05,
            89.4,
            "FleetRouteMonitor_PackhouseLine_reefer_gauge_live_Lot071"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_072",
            "detention_red_tag_reefertrunkline",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "HighOilGroundnut_FleetRouteMonitor",
            155,
            3,
            1.0,
            92.8,
            "FleetRouteMonitor_ReeferTrunkLine_detention_red_tag_Lot072"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_073",
            "route_eta_delta_hyperlocaldarkstore",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "LeafyGreens_FleetRouteMonitor",
            208,
            4,
            1.15,
            88.3,
            "FleetRouteMonitor_HyperlocalDarkStore_route_eta_delta_Lot073"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_074",
            "hub_heat_cluster_horecakitchensupply",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "BasmatiPaddy_FleetRouteMonitor",
            271,
            5,
            1.3,
            83.8,
            "FleetRouteMonitor_HorecaKitchenSupply_hub_heat_cluster_Lot074"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_075",
            "pod_cam_preview_mandispotauction",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "ExoticBerries_FleetRouteMonitor",
            84,
            1,
            1.45,
            95.6,
            "FleetRouteMonitor_MandiSpotAuction_pod_cam_preview_Lot075"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_076",
            "reefer_gauge_live_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "TableGrapes_FleetRouteMonitor",
            45,
            2,
            1.6,
            92.8,
            "FleetRouteMonitor_PulpProcessingDiv_reefer_gauge_live_Lot076"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_077",
            "detention_red_tag_villagecollection",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "HighOilGroundnut_FleetRouteMonitor",
            73,
            3,
            1.75,
            89.4,
            "FleetRouteMonitor_VillageCollection_detention_red_tag_Lot077"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_078",
            "route_eta_delta_hydrocoolingbay",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "LeafyGreens_FleetRouteMonitor",
            116,
            4,
            1.9,
            92.8,
            "FleetRouteMonitor_HydroCoolingBay_route_eta_delta_Lot078"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_079",
            "hub_heat_cluster_controlledatmos",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "BasmatiPaddy_FleetRouteMonitor",
            169,
            5,
            2.05,
            88.3,
            "FleetRouteMonitor_ControlledAtmos_hub_heat_cluster_Lot079"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_080",
            "pod_cam_preview_citycrossdock",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "ExoticBerries_FleetRouteMonitor",
            232,
            1,
            1.0,
            83.8,
            "FleetRouteMonitor_CityCrossDock_pod_cam_preview_Lot080"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_081",
            "reefer_gauge_live_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "TableGrapes_FleetRouteMonitor",
            45,
            2,
            1.15,
            95.6,
            "FleetRouteMonitor_KiranaMorningDrop_reefer_gauge_live_Lot081"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_082",
            "detention_red_tag_directharvestbox",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "HighOilGroundnut_FleetRouteMonitor",
            63,
            3,
            1.3,
            92.8,
            "FleetRouteMonitor_DirectHarvestBox_detention_red_tag_Lot082"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_083",
            "route_eta_delta_exportphytolane",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "LeafyGreens_FleetRouteMonitor",
            91,
            4,
            1.45,
            89.4,
            "FleetRouteMonitor_ExportPhytoLane_route_eta_delta_Lot083"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_084",
            "hub_heat_cluster_foodbankrecovery",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "BasmatiPaddy_FleetRouteMonitor",
            134,
            5,
            1.6,
            92.8,
            "FleetRouteMonitor_FoodBankRecovery_hub_heat_cluster_Lot084"
        ));
        return rows;
    }

    private static List<FleetRouteMonitorControlSpec> loadSettlementStageSpecs() {
        List<FleetRouteMonitorControlSpec> rows = new ArrayList<>(22);
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_085",
            "pod_cam_preview_directharvestbox",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            247,
            1,
            1.75,
            85.0,
            "FleetRouteMonitor_DirectHarvestBox_pod_cam_preview_Lot085"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_086",
            "reefer_gauge_live_exportphytolane",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            60,
            2,
            1.9,
            96.8,
            "FleetRouteMonitor_ExportPhytoLane_reefer_gauge_live_Lot086"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_087",
            "detention_red_tag_foodbankrecovery",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            78,
            3,
            2.05,
            94.0,
            "FleetRouteMonitor_FoodBankRecovery_detention_red_tag_Lot087"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_088",
            "route_eta_delta_fpoaggregation",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            106,
            4,
            1.0,
            90.6,
            "FleetRouteMonitor_FpoAggregation_route_eta_delta_Lot088"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_089",
            "hub_heat_cluster_packhouseline",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            149,
            5,
            1.15,
            86.8,
            "FleetRouteMonitor_PackhouseLine_hub_heat_cluster_Lot089"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_090",
            "pod_cam_preview_reefertrunkline",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            202,
            1,
            1.3,
            89.5,
            "FleetRouteMonitor_ReeferTrunkLine_pod_cam_preview_Lot090"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_091",
            "reefer_gauge_live_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            265,
            2,
            1.45,
            85.0,
            "FleetRouteMonitor_HyperlocalDarkStore_reefer_gauge_live_Lot091"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_092",
            "detention_red_tag_horecakitchensupply",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            78,
            3,
            1.6,
            96.8,
            "FleetRouteMonitor_HorecaKitchenSupply_detention_red_tag_Lot092"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_093",
            "route_eta_delta_mandispotauction",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            96,
            4,
            1.75,
            94.0,
            "FleetRouteMonitor_MandiSpotAuction_route_eta_delta_Lot093"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_094",
            "hub_heat_cluster_pulpprocessingdiv",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            124,
            5,
            1.9,
            90.6,
            "FleetRouteMonitor_PulpProcessingDiv_hub_heat_cluster_Lot094"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_095",
            "pod_cam_preview_villagecollection",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            110,
            1,
            2.05,
            86.8,
            "FleetRouteMonitor_VillageCollection_pod_cam_preview_Lot095"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_096",
            "reefer_gauge_live_hydrocoolingbay",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            163,
            2,
            1.0,
            89.5,
            "FleetRouteMonitor_HydroCoolingBay_reefer_gauge_live_Lot096"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_097",
            "detention_red_tag_controlledatmos",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            226,
            3,
            1.15,
            85.0,
            "FleetRouteMonitor_ControlledAtmos_detention_red_tag_Lot097"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_098",
            "route_eta_delta_citycrossdock",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            39,
            4,
            1.3,
            96.8,
            "FleetRouteMonitor_CityCrossDock_route_eta_delta_Lot098"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_099",
            "hub_heat_cluster_kiranamorningdrop",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            57,
            5,
            1.45,
            94.0,
            "FleetRouteMonitor_KiranaMorningDrop_hub_heat_cluster_Lot099"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_100",
            "pod_cam_preview_directharvestbox",
            "UPI_T1_SETTLE_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            85,
            1,
            1.6,
            90.6,
            "FleetRouteMonitor_DirectHarvestBox_pod_cam_preview_Lot100"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_reefer_gauge_live_101",
            "reefer_gauge_live_exportphytolane",
            "IOT_LORA_POLL_FLEETROUTEMONITOR",
            "SpiceCardamom_FleetRouteMonitor",
            128,
            2,
            1.75,
            86.8,
            "FleetRouteMonitor_ExportPhytoLane_reefer_gauge_live_Lot101"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_detention_red_tag_102",
            "detention_red_tag_foodbankrecovery",
            "VRP_MILK_RUN_FLEETROUTEMONITOR",
            "CitrusOrchards_FleetRouteMonitor",
            181,
            3,
            1.9,
            89.5,
            "FleetRouteMonitor_FoodBankRecovery_detention_red_tag_Lot102"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_route_eta_delta_103",
            "route_eta_delta_fpoaggregation",
            "COA_MRL_ASSAY_FLEETROUTEMONITOR",
            "A2DairyColdChain_FleetRouteMonitor",
            244,
            4,
            2.05,
            85.0,
            "FleetRouteMonitor_FpoAggregation_route_eta_delta_Lot103"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_hub_heat_cluster_104",
            "hub_heat_cluster_packhouseline",
            "COLD_CHAIN_2_4C_FLEETROUTEMONITOR",
            "SolanaceousVeg_FleetRouteMonitor",
            57,
            5,
            1.0,
            96.8,
            "FleetRouteMonitor_PackhouseLine_hub_heat_cluster_Lot104"
        ));
        rows.add(new FleetRouteMonitorControlSpec(
            "ac_fleet_route_monitor_pod_cam_preview_105",
            "pod_cam_preview_reefertrunkline",
            "FEFO_LOT_LOCK_FLEETROUTEMONITOR",
            "DurumWheat_FleetRouteMonitor",
            75,
            1,
            1.15,
            94.0,
            "FleetRouteMonitor_ReeferTrunkLine_pod_cam_preview_Lot105"
        ));
        return rows;
    }

    public double computeFleetRouteMonitorReeferGaugeLiveYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FleetRouteMonitor.reefer_gauge_live");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFleetRouteMonitorDetentionRedTagYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FleetRouteMonitor.detention_red_tag");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFleetRouteMonitorRouteEtaDeltaYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FleetRouteMonitor.route_eta_delta");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFleetRouteMonitorHubHeatClusterYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FleetRouteMonitor.hub_heat_cluster");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFleetRouteMonitorPodCamPreviewYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FleetRouteMonitor.pod_cam_preview");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
