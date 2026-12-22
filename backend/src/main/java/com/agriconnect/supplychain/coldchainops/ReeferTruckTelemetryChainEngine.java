package com.agriconnect.supplychain.coldchainops;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ReeferTruckTelemetryChainEngine {

    public record ReeferTruckTelemetryControlSpec(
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

    public record ReeferTruckTelemetryComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ReeferTruckTelemetryControlSpec> exceptionsFound
    ) {}

    private final Map<String, ReeferTruckTelemetryControlSpec> specLedger = new LinkedHashMap<>();

    public ReeferTruckTelemetryChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ReeferTruckTelemetryControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ReeferTruckTelemetryComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ReeferTruckTelemetryControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ReeferTruckTelemetryComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ReeferTruckTelemetryControlSpec> loadHarvestStageSpecs() {
        List<ReeferTruckTelemetryControlSpec> rows = new ArrayList<>(22);
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_001",
            "setpoint_drift_2c_fpoaggregation",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            48,
            2,
            1.15,
            96.4,
            "ReeferTruckTelemetry_FpoAggregation_setpoint_drift_2c_Lot001"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_002",
            "fuel_reefer_hours_packhouseline",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            76,
            3,
            1.3,
            93.0,
            "ReeferTruckTelemetry_PackhouseLine_fuel_reefer_hours_Lot002"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_003",
            "gps_geofence_dock_reefertrunkline",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            119,
            4,
            1.45,
            89.2,
            "ReeferTruckTelemetry_ReeferTrunkLine_gps_geofence_dock_Lot003"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_004",
            "temp_probe_dual_hyperlocaldarkstore",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            172,
            5,
            1.6,
            84.7,
            "ReeferTruckTelemetry_HyperlocalDarkStore_temp_probe_dual_Lot004"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_005",
            "signoff_arrival_c_horecakitchensupply",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            235,
            1,
            1.75,
            80.2,
            "ReeferTruckTelemetry_HorecaKitchenSupply_signoff_arrival_c_Lot005"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_006",
            "setpoint_drift_2c_mandispotauction",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            48,
            2,
            1.9,
            97.0,
            "ReeferTruckTelemetry_MandiSpotAuction_setpoint_drift_2c_Lot006"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_007",
            "fuel_reefer_hours_pulpprocessingdiv",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            66,
            3,
            2.05,
            96.4,
            "ReeferTruckTelemetry_PulpProcessingDiv_fuel_reefer_hours_Lot007"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_008",
            "gps_geofence_dock_villagecollection",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            94,
            4,
            1.0,
            93.0,
            "ReeferTruckTelemetry_VillageCollection_gps_geofence_dock_Lot008"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_009",
            "temp_probe_dual_hydrocoolingbay",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            137,
            5,
            1.15,
            89.2,
            "ReeferTruckTelemetry_HydroCoolingBay_temp_probe_dual_Lot009"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_010",
            "signoff_arrival_c_controlledatmos",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            190,
            1,
            1.3,
            84.7,
            "ReeferTruckTelemetry_ControlledAtmos_signoff_arrival_c_Lot010"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_011",
            "setpoint_drift_2c_citycrossdock",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            253,
            2,
            1.45,
            80.2,
            "ReeferTruckTelemetry_CityCrossDock_setpoint_drift_2c_Lot011"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_012",
            "fuel_reefer_hours_kiranamorningdrop",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            66,
            3,
            1.6,
            97.0,
            "ReeferTruckTelemetry_KiranaMorningDrop_fuel_reefer_hours_Lot012"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_013",
            "gps_geofence_dock_directharvestbox",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            84,
            4,
            1.75,
            96.4,
            "ReeferTruckTelemetry_DirectHarvestBox_gps_geofence_dock_Lot013"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_014",
            "temp_probe_dual_exportphytolane",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            112,
            5,
            1.9,
            93.0,
            "ReeferTruckTelemetry_ExportPhytoLane_temp_probe_dual_Lot014"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_015",
            "signoff_arrival_c_foodbankrecovery",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            155,
            1,
            2.05,
            89.2,
            "ReeferTruckTelemetry_FoodBankRecovery_signoff_arrival_c_Lot015"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_016",
            "setpoint_drift_2c_fpoaggregation",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            208,
            2,
            1.0,
            84.7,
            "ReeferTruckTelemetry_FpoAggregation_setpoint_drift_2c_Lot016"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_017",
            "fuel_reefer_hours_packhouseline",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            271,
            3,
            1.15,
            80.2,
            "ReeferTruckTelemetry_PackhouseLine_fuel_reefer_hours_Lot017"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_018",
            "gps_geofence_dock_reefertrunkline",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            84,
            4,
            1.3,
            97.0,
            "ReeferTruckTelemetry_ReeferTrunkLine_gps_geofence_dock_Lot018"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_019",
            "temp_probe_dual_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            45,
            5,
            1.45,
            96.4,
            "ReeferTruckTelemetry_HyperlocalDarkStore_temp_probe_dual_Lot019"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_020",
            "signoff_arrival_c_horecakitchensupply",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            73,
            1,
            1.6,
            93.0,
            "ReeferTruckTelemetry_HorecaKitchenSupply_signoff_arrival_c_Lot020"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_021",
            "setpoint_drift_2c_mandispotauction",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            116,
            2,
            1.75,
            89.2,
            "ReeferTruckTelemetry_MandiSpotAuction_setpoint_drift_2c_Lot021"
        ));
        return rows;
    }

    private static List<ReeferTruckTelemetryControlSpec> loadSortingStageSpecs() {
        List<ReeferTruckTelemetryControlSpec> rows = new ArrayList<>(22);
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_022",
            "fuel_reefer_hours_hyperlocaldarkstore",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "TableGrapes_ReeferTruckTelemetry",
            229,
            3,
            1.9,
            81.4,
            "ReeferTruckTelemetry_HyperlocalDarkStore_fuel_reefer_hours_Lot022"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_023",
            "gps_geofence_dock_horecakitchensupply",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "HighOilGroundnut_ReeferTruckTelemetry",
            42,
            4,
            2.05,
            93.2,
            "ReeferTruckTelemetry_HorecaKitchenSupply_gps_geofence_dock_Lot023"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_024",
            "temp_probe_dual_mandispotauction",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "LeafyGreens_ReeferTruckTelemetry",
            60,
            5,
            1.0,
            97.0,
            "ReeferTruckTelemetry_MandiSpotAuction_temp_probe_dual_Lot024"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_025",
            "signoff_arrival_c_pulpprocessingdiv",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "BasmatiPaddy_ReeferTruckTelemetry",
            88,
            1,
            1.15,
            94.2,
            "ReeferTruckTelemetry_PulpProcessingDiv_signoff_arrival_c_Lot025"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_026",
            "setpoint_drift_2c_villagecollection",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "ExoticBerries_ReeferTruckTelemetry",
            131,
            2,
            1.3,
            90.4,
            "ReeferTruckTelemetry_VillageCollection_setpoint_drift_2c_Lot026"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_027",
            "fuel_reefer_hours_hydrocoolingbay",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "TableGrapes_ReeferTruckTelemetry",
            184,
            3,
            1.45,
            85.9,
            "ReeferTruckTelemetry_HydroCoolingBay_fuel_reefer_hours_Lot027"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_028",
            "gps_geofence_dock_controlledatmos",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "HighOilGroundnut_ReeferTruckTelemetry",
            247,
            4,
            1.6,
            81.4,
            "ReeferTruckTelemetry_ControlledAtmos_gps_geofence_dock_Lot028"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_029",
            "temp_probe_dual_citycrossdock",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "LeafyGreens_ReeferTruckTelemetry",
            60,
            5,
            1.75,
            93.2,
            "ReeferTruckTelemetry_CityCrossDock_temp_probe_dual_Lot029"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_030",
            "signoff_arrival_c_kiranamorningdrop",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "BasmatiPaddy_ReeferTruckTelemetry",
            78,
            1,
            1.9,
            97.0,
            "ReeferTruckTelemetry_KiranaMorningDrop_signoff_arrival_c_Lot030"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_031",
            "setpoint_drift_2c_directharvestbox",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "ExoticBerries_ReeferTruckTelemetry",
            106,
            2,
            2.05,
            94.2,
            "ReeferTruckTelemetry_DirectHarvestBox_setpoint_drift_2c_Lot031"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_032",
            "fuel_reefer_hours_exportphytolane",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "TableGrapes_ReeferTruckTelemetry",
            149,
            3,
            1.0,
            90.4,
            "ReeferTruckTelemetry_ExportPhytoLane_fuel_reefer_hours_Lot032"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_033",
            "gps_geofence_dock_foodbankrecovery",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "HighOilGroundnut_ReeferTruckTelemetry",
            202,
            4,
            1.15,
            85.9,
            "ReeferTruckTelemetry_FoodBankRecovery_gps_geofence_dock_Lot033"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_034",
            "temp_probe_dual_fpoaggregation",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "LeafyGreens_ReeferTruckTelemetry",
            265,
            5,
            1.3,
            81.4,
            "ReeferTruckTelemetry_FpoAggregation_temp_probe_dual_Lot034"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_035",
            "signoff_arrival_c_packhouseline",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "BasmatiPaddy_ReeferTruckTelemetry",
            78,
            1,
            1.45,
            93.2,
            "ReeferTruckTelemetry_PackhouseLine_signoff_arrival_c_Lot035"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_036",
            "setpoint_drift_2c_reefertrunkline",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "ExoticBerries_ReeferTruckTelemetry",
            96,
            2,
            1.6,
            97.0,
            "ReeferTruckTelemetry_ReeferTrunkLine_setpoint_drift_2c_Lot036"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_037",
            "fuel_reefer_hours_hyperlocaldarkstore",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "TableGrapes_ReeferTruckTelemetry",
            124,
            3,
            1.75,
            94.2,
            "ReeferTruckTelemetry_HyperlocalDarkStore_fuel_reefer_hours_Lot037"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_038",
            "gps_geofence_dock_horecakitchensupply",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "HighOilGroundnut_ReeferTruckTelemetry",
            110,
            4,
            1.9,
            90.4,
            "ReeferTruckTelemetry_HorecaKitchenSupply_gps_geofence_dock_Lot038"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_039",
            "temp_probe_dual_mandispotauction",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "LeafyGreens_ReeferTruckTelemetry",
            163,
            5,
            2.05,
            85.9,
            "ReeferTruckTelemetry_MandiSpotAuction_temp_probe_dual_Lot039"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_040",
            "signoff_arrival_c_pulpprocessingdiv",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "BasmatiPaddy_ReeferTruckTelemetry",
            226,
            1,
            1.0,
            81.4,
            "ReeferTruckTelemetry_PulpProcessingDiv_signoff_arrival_c_Lot040"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_041",
            "setpoint_drift_2c_villagecollection",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "ExoticBerries_ReeferTruckTelemetry",
            39,
            2,
            1.15,
            93.2,
            "ReeferTruckTelemetry_VillageCollection_setpoint_drift_2c_Lot041"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_042",
            "fuel_reefer_hours_hydrocoolingbay",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "TableGrapes_ReeferTruckTelemetry",
            57,
            3,
            1.3,
            97.0,
            "ReeferTruckTelemetry_HydroCoolingBay_fuel_reefer_hours_Lot042"
        ));
        return rows;
    }

    private static List<ReeferTruckTelemetryControlSpec> loadColdTransitStageSpecs() {
        List<ReeferTruckTelemetryControlSpec> rows = new ArrayList<>(22);
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_043",
            "gps_geofence_dock_pulpprocessingdiv",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            125,
            4,
            1.45,
            91.6,
            "ReeferTruckTelemetry_PulpProcessingDiv_gps_geofence_dock_Lot043"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_044",
            "temp_probe_dual_villagecollection",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            178,
            5,
            1.6,
            87.1,
            "ReeferTruckTelemetry_VillageCollection_temp_probe_dual_Lot044"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_045",
            "signoff_arrival_c_hydrocoolingbay",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            241,
            1,
            1.75,
            82.6,
            "ReeferTruckTelemetry_HydroCoolingBay_signoff_arrival_c_Lot045"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_046",
            "setpoint_drift_2c_controlledatmos",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            54,
            2,
            1.9,
            94.4,
            "ReeferTruckTelemetry_ControlledAtmos_setpoint_drift_2c_Lot046"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_047",
            "fuel_reefer_hours_citycrossdock",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            72,
            3,
            2.05,
            91.6,
            "ReeferTruckTelemetry_CityCrossDock_fuel_reefer_hours_Lot047"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_048",
            "gps_geofence_dock_kiranamorningdrop",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            100,
            4,
            1.0,
            95.4,
            "ReeferTruckTelemetry_KiranaMorningDrop_gps_geofence_dock_Lot048"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_049",
            "temp_probe_dual_directharvestbox",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            143,
            5,
            1.15,
            91.6,
            "ReeferTruckTelemetry_DirectHarvestBox_temp_probe_dual_Lot049"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_050",
            "signoff_arrival_c_exportphytolane",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            196,
            1,
            1.3,
            87.1,
            "ReeferTruckTelemetry_ExportPhytoLane_signoff_arrival_c_Lot050"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_051",
            "setpoint_drift_2c_foodbankrecovery",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            259,
            2,
            1.45,
            82.6,
            "ReeferTruckTelemetry_FoodBankRecovery_setpoint_drift_2c_Lot051"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_052",
            "fuel_reefer_hours_fpoaggregation",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            72,
            3,
            1.6,
            94.4,
            "ReeferTruckTelemetry_FpoAggregation_fuel_reefer_hours_Lot052"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_053",
            "gps_geofence_dock_packhouseline",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            90,
            4,
            1.75,
            91.6,
            "ReeferTruckTelemetry_PackhouseLine_gps_geofence_dock_Lot053"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_054",
            "temp_probe_dual_reefertrunkline",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            118,
            5,
            1.9,
            95.4,
            "ReeferTruckTelemetry_ReeferTrunkLine_temp_probe_dual_Lot054"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_055",
            "signoff_arrival_c_hyperlocaldarkstore",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            161,
            1,
            2.05,
            91.6,
            "ReeferTruckTelemetry_HyperlocalDarkStore_signoff_arrival_c_Lot055"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_056",
            "setpoint_drift_2c_horecakitchensupply",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            214,
            2,
            1.0,
            87.1,
            "ReeferTruckTelemetry_HorecaKitchenSupply_setpoint_drift_2c_Lot056"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_057",
            "fuel_reefer_hours_mandispotauction",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            220,
            3,
            1.15,
            82.6,
            "ReeferTruckTelemetry_MandiSpotAuction_fuel_reefer_hours_Lot057"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_058",
            "gps_geofence_dock_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            33,
            4,
            1.3,
            94.4,
            "ReeferTruckTelemetry_PulpProcessingDiv_gps_geofence_dock_Lot058"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_059",
            "temp_probe_dual_villagecollection",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            51,
            5,
            1.45,
            91.6,
            "ReeferTruckTelemetry_VillageCollection_temp_probe_dual_Lot059"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_060",
            "signoff_arrival_c_hydrocoolingbay",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            79,
            1,
            1.6,
            95.4,
            "ReeferTruckTelemetry_HydroCoolingBay_signoff_arrival_c_Lot060"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_061",
            "setpoint_drift_2c_controlledatmos",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            122,
            2,
            1.75,
            91.6,
            "ReeferTruckTelemetry_ControlledAtmos_setpoint_drift_2c_Lot061"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_062",
            "fuel_reefer_hours_citycrossdock",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            175,
            3,
            1.9,
            87.1,
            "ReeferTruckTelemetry_CityCrossDock_fuel_reefer_hours_Lot062"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_063",
            "gps_geofence_dock_kiranamorningdrop",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            238,
            4,
            2.05,
            82.6,
            "ReeferTruckTelemetry_KiranaMorningDrop_gps_geofence_dock_Lot063"
        ));
        return rows;
    }

    private static List<ReeferTruckTelemetryControlSpec> loadDarkStoreStageSpecs() {
        List<ReeferTruckTelemetryControlSpec> rows = new ArrayList<>(22);
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_064",
            "temp_probe_dual_controlledatmos",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "BasmatiPaddy_ReeferTruckTelemetry",
            66,
            5,
            1.0,
            92.8,
            "ReeferTruckTelemetry_ControlledAtmos_temp_probe_dual_Lot064"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_065",
            "signoff_arrival_c_citycrossdock",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "ExoticBerries_ReeferTruckTelemetry",
            94,
            1,
            1.15,
            89.4,
            "ReeferTruckTelemetry_CityCrossDock_signoff_arrival_c_Lot065"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_066",
            "setpoint_drift_2c_kiranamorningdrop",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "TableGrapes_ReeferTruckTelemetry",
            137,
            2,
            1.3,
            92.8,
            "ReeferTruckTelemetry_KiranaMorningDrop_setpoint_drift_2c_Lot066"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_067",
            "fuel_reefer_hours_directharvestbox",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "HighOilGroundnut_ReeferTruckTelemetry",
            190,
            3,
            1.45,
            88.3,
            "ReeferTruckTelemetry_DirectHarvestBox_fuel_reefer_hours_Lot067"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_068",
            "gps_geofence_dock_exportphytolane",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "LeafyGreens_ReeferTruckTelemetry",
            253,
            4,
            1.6,
            83.8,
            "ReeferTruckTelemetry_ExportPhytoLane_gps_geofence_dock_Lot068"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_069",
            "temp_probe_dual_foodbankrecovery",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "BasmatiPaddy_ReeferTruckTelemetry",
            66,
            5,
            1.75,
            95.6,
            "ReeferTruckTelemetry_FoodBankRecovery_temp_probe_dual_Lot069"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_070",
            "signoff_arrival_c_fpoaggregation",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "ExoticBerries_ReeferTruckTelemetry",
            84,
            1,
            1.9,
            92.8,
            "ReeferTruckTelemetry_FpoAggregation_signoff_arrival_c_Lot070"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_071",
            "setpoint_drift_2c_packhouseline",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "TableGrapes_ReeferTruckTelemetry",
            112,
            2,
            2.05,
            89.4,
            "ReeferTruckTelemetry_PackhouseLine_setpoint_drift_2c_Lot071"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_072",
            "fuel_reefer_hours_reefertrunkline",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "HighOilGroundnut_ReeferTruckTelemetry",
            155,
            3,
            1.0,
            92.8,
            "ReeferTruckTelemetry_ReeferTrunkLine_fuel_reefer_hours_Lot072"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_073",
            "gps_geofence_dock_hyperlocaldarkstore",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "LeafyGreens_ReeferTruckTelemetry",
            208,
            4,
            1.15,
            88.3,
            "ReeferTruckTelemetry_HyperlocalDarkStore_gps_geofence_dock_Lot073"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_074",
            "temp_probe_dual_horecakitchensupply",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "BasmatiPaddy_ReeferTruckTelemetry",
            271,
            5,
            1.3,
            83.8,
            "ReeferTruckTelemetry_HorecaKitchenSupply_temp_probe_dual_Lot074"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_075",
            "signoff_arrival_c_mandispotauction",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "ExoticBerries_ReeferTruckTelemetry",
            84,
            1,
            1.45,
            95.6,
            "ReeferTruckTelemetry_MandiSpotAuction_signoff_arrival_c_Lot075"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_076",
            "setpoint_drift_2c_pulpprocessingdiv",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "TableGrapes_ReeferTruckTelemetry",
            45,
            2,
            1.6,
            92.8,
            "ReeferTruckTelemetry_PulpProcessingDiv_setpoint_drift_2c_Lot076"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_077",
            "fuel_reefer_hours_villagecollection",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "HighOilGroundnut_ReeferTruckTelemetry",
            73,
            3,
            1.75,
            89.4,
            "ReeferTruckTelemetry_VillageCollection_fuel_reefer_hours_Lot077"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_078",
            "gps_geofence_dock_hydrocoolingbay",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "LeafyGreens_ReeferTruckTelemetry",
            116,
            4,
            1.9,
            92.8,
            "ReeferTruckTelemetry_HydroCoolingBay_gps_geofence_dock_Lot078"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_079",
            "temp_probe_dual_controlledatmos",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "BasmatiPaddy_ReeferTruckTelemetry",
            169,
            5,
            2.05,
            88.3,
            "ReeferTruckTelemetry_ControlledAtmos_temp_probe_dual_Lot079"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_080",
            "signoff_arrival_c_citycrossdock",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "ExoticBerries_ReeferTruckTelemetry",
            232,
            1,
            1.0,
            83.8,
            "ReeferTruckTelemetry_CityCrossDock_signoff_arrival_c_Lot080"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_081",
            "setpoint_drift_2c_kiranamorningdrop",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "TableGrapes_ReeferTruckTelemetry",
            45,
            2,
            1.15,
            95.6,
            "ReeferTruckTelemetry_KiranaMorningDrop_setpoint_drift_2c_Lot081"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_082",
            "fuel_reefer_hours_directharvestbox",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "HighOilGroundnut_ReeferTruckTelemetry",
            63,
            3,
            1.3,
            92.8,
            "ReeferTruckTelemetry_DirectHarvestBox_fuel_reefer_hours_Lot082"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_083",
            "gps_geofence_dock_exportphytolane",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "LeafyGreens_ReeferTruckTelemetry",
            91,
            4,
            1.45,
            89.4,
            "ReeferTruckTelemetry_ExportPhytoLane_gps_geofence_dock_Lot083"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_084",
            "temp_probe_dual_foodbankrecovery",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "BasmatiPaddy_ReeferTruckTelemetry",
            134,
            5,
            1.6,
            92.8,
            "ReeferTruckTelemetry_FoodBankRecovery_temp_probe_dual_Lot084"
        ));
        return rows;
    }

    private static List<ReeferTruckTelemetryControlSpec> loadSettlementStageSpecs() {
        List<ReeferTruckTelemetryControlSpec> rows = new ArrayList<>(22);
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_085",
            "signoff_arrival_c_directharvestbox",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            247,
            1,
            1.75,
            85.0,
            "ReeferTruckTelemetry_DirectHarvestBox_signoff_arrival_c_Lot085"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_086",
            "setpoint_drift_2c_exportphytolane",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            60,
            2,
            1.9,
            96.8,
            "ReeferTruckTelemetry_ExportPhytoLane_setpoint_drift_2c_Lot086"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_087",
            "fuel_reefer_hours_foodbankrecovery",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            78,
            3,
            2.05,
            94.0,
            "ReeferTruckTelemetry_FoodBankRecovery_fuel_reefer_hours_Lot087"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_088",
            "gps_geofence_dock_fpoaggregation",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            106,
            4,
            1.0,
            90.6,
            "ReeferTruckTelemetry_FpoAggregation_gps_geofence_dock_Lot088"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_089",
            "temp_probe_dual_packhouseline",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            149,
            5,
            1.15,
            86.8,
            "ReeferTruckTelemetry_PackhouseLine_temp_probe_dual_Lot089"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_090",
            "signoff_arrival_c_reefertrunkline",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            202,
            1,
            1.3,
            89.5,
            "ReeferTruckTelemetry_ReeferTrunkLine_signoff_arrival_c_Lot090"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_091",
            "setpoint_drift_2c_hyperlocaldarkstore",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            265,
            2,
            1.45,
            85.0,
            "ReeferTruckTelemetry_HyperlocalDarkStore_setpoint_drift_2c_Lot091"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_092",
            "fuel_reefer_hours_horecakitchensupply",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            78,
            3,
            1.6,
            96.8,
            "ReeferTruckTelemetry_HorecaKitchenSupply_fuel_reefer_hours_Lot092"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_093",
            "gps_geofence_dock_mandispotauction",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            96,
            4,
            1.75,
            94.0,
            "ReeferTruckTelemetry_MandiSpotAuction_gps_geofence_dock_Lot093"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_094",
            "temp_probe_dual_pulpprocessingdiv",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            124,
            5,
            1.9,
            90.6,
            "ReeferTruckTelemetry_PulpProcessingDiv_temp_probe_dual_Lot094"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_095",
            "signoff_arrival_c_villagecollection",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            110,
            1,
            2.05,
            86.8,
            "ReeferTruckTelemetry_VillageCollection_signoff_arrival_c_Lot095"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_096",
            "setpoint_drift_2c_hydrocoolingbay",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            163,
            2,
            1.0,
            89.5,
            "ReeferTruckTelemetry_HydroCoolingBay_setpoint_drift_2c_Lot096"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_097",
            "fuel_reefer_hours_controlledatmos",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            226,
            3,
            1.15,
            85.0,
            "ReeferTruckTelemetry_ControlledAtmos_fuel_reefer_hours_Lot097"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_098",
            "gps_geofence_dock_citycrossdock",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            39,
            4,
            1.3,
            96.8,
            "ReeferTruckTelemetry_CityCrossDock_gps_geofence_dock_Lot098"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_099",
            "temp_probe_dual_kiranamorningdrop",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            57,
            5,
            1.45,
            94.0,
            "ReeferTruckTelemetry_KiranaMorningDrop_temp_probe_dual_Lot099"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_100",
            "signoff_arrival_c_directharvestbox",
            "UPI_T1_SETTLE_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            85,
            1,
            1.6,
            90.6,
            "ReeferTruckTelemetry_DirectHarvestBox_signoff_arrival_c_Lot100"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_setpoint_drift_2c_101",
            "setpoint_drift_2c_exportphytolane",
            "IOT_LORA_POLL_REEFERTRUCKTELEMETRY",
            "SpiceCardamom_ReeferTruckTelemetry",
            128,
            2,
            1.75,
            86.8,
            "ReeferTruckTelemetry_ExportPhytoLane_setpoint_drift_2c_Lot101"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_fuel_reefer_hours_102",
            "fuel_reefer_hours_foodbankrecovery",
            "VRP_MILK_RUN_REEFERTRUCKTELEMETRY",
            "CitrusOrchards_ReeferTruckTelemetry",
            181,
            3,
            1.9,
            89.5,
            "ReeferTruckTelemetry_FoodBankRecovery_fuel_reefer_hours_Lot102"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_gps_geofence_dock_103",
            "gps_geofence_dock_fpoaggregation",
            "COA_MRL_ASSAY_REEFERTRUCKTELEMETRY",
            "A2DairyColdChain_ReeferTruckTelemetry",
            244,
            4,
            2.05,
            85.0,
            "ReeferTruckTelemetry_FpoAggregation_gps_geofence_dock_Lot103"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_temp_probe_dual_104",
            "temp_probe_dual_packhouseline",
            "COLD_CHAIN_2_4C_REEFERTRUCKTELEMETRY",
            "SolanaceousVeg_ReeferTruckTelemetry",
            57,
            5,
            1.0,
            96.8,
            "ReeferTruckTelemetry_PackhouseLine_temp_probe_dual_Lot104"
        ));
        rows.add(new ReeferTruckTelemetryControlSpec(
            "ac_reefer_truck_telemetry_signoff_arrival_c_105",
            "signoff_arrival_c_reefertrunkline",
            "FEFO_LOT_LOCK_REEFERTRUCKTELEMETRY",
            "DurumWheat_ReeferTruckTelemetry",
            75,
            1,
            1.15,
            94.0,
            "ReeferTruckTelemetry_ReeferTrunkLine_signoff_arrival_c_Lot105"
        ));
        return rows;
    }

    public double computeReeferTruckTelemetrySetpointDrift2cYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ReeferTruckTelemetry.setpoint_drift_2c");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeReeferTruckTelemetryFuelReeferHoursYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ReeferTruckTelemetry.fuel_reefer_hours");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeReeferTruckTelemetryGpsGeofenceDockYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ReeferTruckTelemetry.gps_geofence_dock");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeReeferTruckTelemetryTempProbeDualYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ReeferTruckTelemetry.temp_probe_dual");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeReeferTruckTelemetrySignoffArrivalCYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ReeferTruckTelemetry.signoff_arrival_c");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
