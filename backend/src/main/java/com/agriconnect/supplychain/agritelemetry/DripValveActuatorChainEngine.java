package com.agriconnect.supplychain.agritelemetry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DripValveActuatorChainEngine {

    public record DripValveActuatorControlSpec(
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

    public record DripValveActuatorComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<DripValveActuatorControlSpec> exceptionsFound
    ) {}

    private final Map<String, DripValveActuatorControlSpec> specLedger = new LinkedHashMap<>();

    public DripValveActuatorChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<DripValveActuatorControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public DripValveActuatorComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<DripValveActuatorControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new DripValveActuatorComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<DripValveActuatorControlSpec> loadHarvestStageSpecs() {
        List<DripValveActuatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_001",
            "soil_kpa_thresh_fpoaggregation",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            48,
            2,
            1.15,
            96.4,
            "DripValveActuator_FpoAggregation_soil_kpa_thresh_Lot001"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_002",
            "rain_lockout_24h_packhouseline",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            76,
            3,
            1.3,
            93.0,
            "DripValveActuator_PackhouseLine_rain_lockout_24h_Lot002"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_003",
            "pump_dryrun_trip_reefertrunkline",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            119,
            4,
            1.45,
            89.2,
            "DripValveActuator_ReeferTrunkLine_pump_dryrun_trip_Lot003"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_004",
            "filter_dp_backwash_hyperlocaldarkstore",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            172,
            5,
            1.6,
            84.7,
            "DripValveActuator_HyperlocalDarkStore_filter_dp_backwash_Lot004"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_005",
            "ack_timeout_sec_horecakitchensupply",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            235,
            1,
            1.75,
            80.2,
            "DripValveActuator_HorecaKitchenSupply_ack_timeout_sec_Lot005"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_006",
            "soil_kpa_thresh_mandispotauction",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            48,
            2,
            1.9,
            97.0,
            "DripValveActuator_MandiSpotAuction_soil_kpa_thresh_Lot006"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_007",
            "rain_lockout_24h_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            66,
            3,
            2.05,
            96.4,
            "DripValveActuator_PulpProcessingDiv_rain_lockout_24h_Lot007"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_008",
            "pump_dryrun_trip_villagecollection",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            94,
            4,
            1.0,
            93.0,
            "DripValveActuator_VillageCollection_pump_dryrun_trip_Lot008"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_009",
            "filter_dp_backwash_hydrocoolingbay",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            137,
            5,
            1.15,
            89.2,
            "DripValveActuator_HydroCoolingBay_filter_dp_backwash_Lot009"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_010",
            "ack_timeout_sec_controlledatmos",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            190,
            1,
            1.3,
            84.7,
            "DripValveActuator_ControlledAtmos_ack_timeout_sec_Lot010"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_011",
            "soil_kpa_thresh_citycrossdock",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            253,
            2,
            1.45,
            80.2,
            "DripValveActuator_CityCrossDock_soil_kpa_thresh_Lot011"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_012",
            "rain_lockout_24h_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            66,
            3,
            1.6,
            97.0,
            "DripValveActuator_KiranaMorningDrop_rain_lockout_24h_Lot012"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_013",
            "pump_dryrun_trip_directharvestbox",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            84,
            4,
            1.75,
            96.4,
            "DripValveActuator_DirectHarvestBox_pump_dryrun_trip_Lot013"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_014",
            "filter_dp_backwash_exportphytolane",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            112,
            5,
            1.9,
            93.0,
            "DripValveActuator_ExportPhytoLane_filter_dp_backwash_Lot014"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_015",
            "ack_timeout_sec_foodbankrecovery",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            155,
            1,
            2.05,
            89.2,
            "DripValveActuator_FoodBankRecovery_ack_timeout_sec_Lot015"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_016",
            "soil_kpa_thresh_fpoaggregation",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            208,
            2,
            1.0,
            84.7,
            "DripValveActuator_FpoAggregation_soil_kpa_thresh_Lot016"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_017",
            "rain_lockout_24h_packhouseline",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            271,
            3,
            1.15,
            80.2,
            "DripValveActuator_PackhouseLine_rain_lockout_24h_Lot017"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_018",
            "pump_dryrun_trip_reefertrunkline",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            84,
            4,
            1.3,
            97.0,
            "DripValveActuator_ReeferTrunkLine_pump_dryrun_trip_Lot018"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_019",
            "filter_dp_backwash_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            45,
            5,
            1.45,
            96.4,
            "DripValveActuator_HyperlocalDarkStore_filter_dp_backwash_Lot019"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_020",
            "ack_timeout_sec_horecakitchensupply",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            73,
            1,
            1.6,
            93.0,
            "DripValveActuator_HorecaKitchenSupply_ack_timeout_sec_Lot020"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_021",
            "soil_kpa_thresh_mandispotauction",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            116,
            2,
            1.75,
            89.2,
            "DripValveActuator_MandiSpotAuction_soil_kpa_thresh_Lot021"
        ));
        return rows;
    }

    private static List<DripValveActuatorControlSpec> loadSortingStageSpecs() {
        List<DripValveActuatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_022",
            "rain_lockout_24h_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "TableGrapes_DripValveActuator",
            229,
            3,
            1.9,
            81.4,
            "DripValveActuator_HyperlocalDarkStore_rain_lockout_24h_Lot022"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_023",
            "pump_dryrun_trip_horecakitchensupply",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "HighOilGroundnut_DripValveActuator",
            42,
            4,
            2.05,
            93.2,
            "DripValveActuator_HorecaKitchenSupply_pump_dryrun_trip_Lot023"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_024",
            "filter_dp_backwash_mandispotauction",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "LeafyGreens_DripValveActuator",
            60,
            5,
            1.0,
            97.0,
            "DripValveActuator_MandiSpotAuction_filter_dp_backwash_Lot024"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_025",
            "ack_timeout_sec_pulpprocessingdiv",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "BasmatiPaddy_DripValveActuator",
            88,
            1,
            1.15,
            94.2,
            "DripValveActuator_PulpProcessingDiv_ack_timeout_sec_Lot025"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_026",
            "soil_kpa_thresh_villagecollection",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "ExoticBerries_DripValveActuator",
            131,
            2,
            1.3,
            90.4,
            "DripValveActuator_VillageCollection_soil_kpa_thresh_Lot026"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_027",
            "rain_lockout_24h_hydrocoolingbay",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "TableGrapes_DripValveActuator",
            184,
            3,
            1.45,
            85.9,
            "DripValveActuator_HydroCoolingBay_rain_lockout_24h_Lot027"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_028",
            "pump_dryrun_trip_controlledatmos",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "HighOilGroundnut_DripValveActuator",
            247,
            4,
            1.6,
            81.4,
            "DripValveActuator_ControlledAtmos_pump_dryrun_trip_Lot028"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_029",
            "filter_dp_backwash_citycrossdock",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "LeafyGreens_DripValveActuator",
            60,
            5,
            1.75,
            93.2,
            "DripValveActuator_CityCrossDock_filter_dp_backwash_Lot029"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_030",
            "ack_timeout_sec_kiranamorningdrop",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "BasmatiPaddy_DripValveActuator",
            78,
            1,
            1.9,
            97.0,
            "DripValveActuator_KiranaMorningDrop_ack_timeout_sec_Lot030"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_031",
            "soil_kpa_thresh_directharvestbox",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "ExoticBerries_DripValveActuator",
            106,
            2,
            2.05,
            94.2,
            "DripValveActuator_DirectHarvestBox_soil_kpa_thresh_Lot031"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_032",
            "rain_lockout_24h_exportphytolane",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "TableGrapes_DripValveActuator",
            149,
            3,
            1.0,
            90.4,
            "DripValveActuator_ExportPhytoLane_rain_lockout_24h_Lot032"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_033",
            "pump_dryrun_trip_foodbankrecovery",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "HighOilGroundnut_DripValveActuator",
            202,
            4,
            1.15,
            85.9,
            "DripValveActuator_FoodBankRecovery_pump_dryrun_trip_Lot033"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_034",
            "filter_dp_backwash_fpoaggregation",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "LeafyGreens_DripValveActuator",
            265,
            5,
            1.3,
            81.4,
            "DripValveActuator_FpoAggregation_filter_dp_backwash_Lot034"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_035",
            "ack_timeout_sec_packhouseline",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "BasmatiPaddy_DripValveActuator",
            78,
            1,
            1.45,
            93.2,
            "DripValveActuator_PackhouseLine_ack_timeout_sec_Lot035"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_036",
            "soil_kpa_thresh_reefertrunkline",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "ExoticBerries_DripValveActuator",
            96,
            2,
            1.6,
            97.0,
            "DripValveActuator_ReeferTrunkLine_soil_kpa_thresh_Lot036"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_037",
            "rain_lockout_24h_hyperlocaldarkstore",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "TableGrapes_DripValveActuator",
            124,
            3,
            1.75,
            94.2,
            "DripValveActuator_HyperlocalDarkStore_rain_lockout_24h_Lot037"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_038",
            "pump_dryrun_trip_horecakitchensupply",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "HighOilGroundnut_DripValveActuator",
            110,
            4,
            1.9,
            90.4,
            "DripValveActuator_HorecaKitchenSupply_pump_dryrun_trip_Lot038"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_039",
            "filter_dp_backwash_mandispotauction",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "LeafyGreens_DripValveActuator",
            163,
            5,
            2.05,
            85.9,
            "DripValveActuator_MandiSpotAuction_filter_dp_backwash_Lot039"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_040",
            "ack_timeout_sec_pulpprocessingdiv",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "BasmatiPaddy_DripValveActuator",
            226,
            1,
            1.0,
            81.4,
            "DripValveActuator_PulpProcessingDiv_ack_timeout_sec_Lot040"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_041",
            "soil_kpa_thresh_villagecollection",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "ExoticBerries_DripValveActuator",
            39,
            2,
            1.15,
            93.2,
            "DripValveActuator_VillageCollection_soil_kpa_thresh_Lot041"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_042",
            "rain_lockout_24h_hydrocoolingbay",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "TableGrapes_DripValveActuator",
            57,
            3,
            1.3,
            97.0,
            "DripValveActuator_HydroCoolingBay_rain_lockout_24h_Lot042"
        ));
        return rows;
    }

    private static List<DripValveActuatorControlSpec> loadColdTransitStageSpecs() {
        List<DripValveActuatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_043",
            "pump_dryrun_trip_pulpprocessingdiv",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            125,
            4,
            1.45,
            91.6,
            "DripValveActuator_PulpProcessingDiv_pump_dryrun_trip_Lot043"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_044",
            "filter_dp_backwash_villagecollection",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            178,
            5,
            1.6,
            87.1,
            "DripValveActuator_VillageCollection_filter_dp_backwash_Lot044"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_045",
            "ack_timeout_sec_hydrocoolingbay",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            241,
            1,
            1.75,
            82.6,
            "DripValveActuator_HydroCoolingBay_ack_timeout_sec_Lot045"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_046",
            "soil_kpa_thresh_controlledatmos",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            54,
            2,
            1.9,
            94.4,
            "DripValveActuator_ControlledAtmos_soil_kpa_thresh_Lot046"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_047",
            "rain_lockout_24h_citycrossdock",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            72,
            3,
            2.05,
            91.6,
            "DripValveActuator_CityCrossDock_rain_lockout_24h_Lot047"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_048",
            "pump_dryrun_trip_kiranamorningdrop",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            100,
            4,
            1.0,
            95.4,
            "DripValveActuator_KiranaMorningDrop_pump_dryrun_trip_Lot048"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_049",
            "filter_dp_backwash_directharvestbox",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            143,
            5,
            1.15,
            91.6,
            "DripValveActuator_DirectHarvestBox_filter_dp_backwash_Lot049"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_050",
            "ack_timeout_sec_exportphytolane",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            196,
            1,
            1.3,
            87.1,
            "DripValveActuator_ExportPhytoLane_ack_timeout_sec_Lot050"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_051",
            "soil_kpa_thresh_foodbankrecovery",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            259,
            2,
            1.45,
            82.6,
            "DripValveActuator_FoodBankRecovery_soil_kpa_thresh_Lot051"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_052",
            "rain_lockout_24h_fpoaggregation",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            72,
            3,
            1.6,
            94.4,
            "DripValveActuator_FpoAggregation_rain_lockout_24h_Lot052"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_053",
            "pump_dryrun_trip_packhouseline",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            90,
            4,
            1.75,
            91.6,
            "DripValveActuator_PackhouseLine_pump_dryrun_trip_Lot053"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_054",
            "filter_dp_backwash_reefertrunkline",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            118,
            5,
            1.9,
            95.4,
            "DripValveActuator_ReeferTrunkLine_filter_dp_backwash_Lot054"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_055",
            "ack_timeout_sec_hyperlocaldarkstore",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            161,
            1,
            2.05,
            91.6,
            "DripValveActuator_HyperlocalDarkStore_ack_timeout_sec_Lot055"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_056",
            "soil_kpa_thresh_horecakitchensupply",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            214,
            2,
            1.0,
            87.1,
            "DripValveActuator_HorecaKitchenSupply_soil_kpa_thresh_Lot056"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_057",
            "rain_lockout_24h_mandispotauction",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            220,
            3,
            1.15,
            82.6,
            "DripValveActuator_MandiSpotAuction_rain_lockout_24h_Lot057"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_058",
            "pump_dryrun_trip_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            33,
            4,
            1.3,
            94.4,
            "DripValveActuator_PulpProcessingDiv_pump_dryrun_trip_Lot058"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_059",
            "filter_dp_backwash_villagecollection",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            51,
            5,
            1.45,
            91.6,
            "DripValveActuator_VillageCollection_filter_dp_backwash_Lot059"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_060",
            "ack_timeout_sec_hydrocoolingbay",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            79,
            1,
            1.6,
            95.4,
            "DripValveActuator_HydroCoolingBay_ack_timeout_sec_Lot060"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_061",
            "soil_kpa_thresh_controlledatmos",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            122,
            2,
            1.75,
            91.6,
            "DripValveActuator_ControlledAtmos_soil_kpa_thresh_Lot061"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_062",
            "rain_lockout_24h_citycrossdock",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            175,
            3,
            1.9,
            87.1,
            "DripValveActuator_CityCrossDock_rain_lockout_24h_Lot062"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_063",
            "pump_dryrun_trip_kiranamorningdrop",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            238,
            4,
            2.05,
            82.6,
            "DripValveActuator_KiranaMorningDrop_pump_dryrun_trip_Lot063"
        ));
        return rows;
    }

    private static List<DripValveActuatorControlSpec> loadDarkStoreStageSpecs() {
        List<DripValveActuatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_064",
            "filter_dp_backwash_controlledatmos",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "BasmatiPaddy_DripValveActuator",
            66,
            5,
            1.0,
            92.8,
            "DripValveActuator_ControlledAtmos_filter_dp_backwash_Lot064"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_065",
            "ack_timeout_sec_citycrossdock",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "ExoticBerries_DripValveActuator",
            94,
            1,
            1.15,
            89.4,
            "DripValveActuator_CityCrossDock_ack_timeout_sec_Lot065"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_066",
            "soil_kpa_thresh_kiranamorningdrop",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "TableGrapes_DripValveActuator",
            137,
            2,
            1.3,
            92.8,
            "DripValveActuator_KiranaMorningDrop_soil_kpa_thresh_Lot066"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_067",
            "rain_lockout_24h_directharvestbox",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "HighOilGroundnut_DripValveActuator",
            190,
            3,
            1.45,
            88.3,
            "DripValveActuator_DirectHarvestBox_rain_lockout_24h_Lot067"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_068",
            "pump_dryrun_trip_exportphytolane",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "LeafyGreens_DripValveActuator",
            253,
            4,
            1.6,
            83.8,
            "DripValveActuator_ExportPhytoLane_pump_dryrun_trip_Lot068"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_069",
            "filter_dp_backwash_foodbankrecovery",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "BasmatiPaddy_DripValveActuator",
            66,
            5,
            1.75,
            95.6,
            "DripValveActuator_FoodBankRecovery_filter_dp_backwash_Lot069"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_070",
            "ack_timeout_sec_fpoaggregation",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "ExoticBerries_DripValveActuator",
            84,
            1,
            1.9,
            92.8,
            "DripValveActuator_FpoAggregation_ack_timeout_sec_Lot070"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_071",
            "soil_kpa_thresh_packhouseline",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "TableGrapes_DripValveActuator",
            112,
            2,
            2.05,
            89.4,
            "DripValveActuator_PackhouseLine_soil_kpa_thresh_Lot071"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_072",
            "rain_lockout_24h_reefertrunkline",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "HighOilGroundnut_DripValveActuator",
            155,
            3,
            1.0,
            92.8,
            "DripValveActuator_ReeferTrunkLine_rain_lockout_24h_Lot072"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_073",
            "pump_dryrun_trip_hyperlocaldarkstore",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "LeafyGreens_DripValveActuator",
            208,
            4,
            1.15,
            88.3,
            "DripValveActuator_HyperlocalDarkStore_pump_dryrun_trip_Lot073"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_074",
            "filter_dp_backwash_horecakitchensupply",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "BasmatiPaddy_DripValveActuator",
            271,
            5,
            1.3,
            83.8,
            "DripValveActuator_HorecaKitchenSupply_filter_dp_backwash_Lot074"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_075",
            "ack_timeout_sec_mandispotauction",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "ExoticBerries_DripValveActuator",
            84,
            1,
            1.45,
            95.6,
            "DripValveActuator_MandiSpotAuction_ack_timeout_sec_Lot075"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_076",
            "soil_kpa_thresh_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "TableGrapes_DripValveActuator",
            45,
            2,
            1.6,
            92.8,
            "DripValveActuator_PulpProcessingDiv_soil_kpa_thresh_Lot076"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_077",
            "rain_lockout_24h_villagecollection",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "HighOilGroundnut_DripValveActuator",
            73,
            3,
            1.75,
            89.4,
            "DripValveActuator_VillageCollection_rain_lockout_24h_Lot077"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_078",
            "pump_dryrun_trip_hydrocoolingbay",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "LeafyGreens_DripValveActuator",
            116,
            4,
            1.9,
            92.8,
            "DripValveActuator_HydroCoolingBay_pump_dryrun_trip_Lot078"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_079",
            "filter_dp_backwash_controlledatmos",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "BasmatiPaddy_DripValveActuator",
            169,
            5,
            2.05,
            88.3,
            "DripValveActuator_ControlledAtmos_filter_dp_backwash_Lot079"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_080",
            "ack_timeout_sec_citycrossdock",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "ExoticBerries_DripValveActuator",
            232,
            1,
            1.0,
            83.8,
            "DripValveActuator_CityCrossDock_ack_timeout_sec_Lot080"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_081",
            "soil_kpa_thresh_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "TableGrapes_DripValveActuator",
            45,
            2,
            1.15,
            95.6,
            "DripValveActuator_KiranaMorningDrop_soil_kpa_thresh_Lot081"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_082",
            "rain_lockout_24h_directharvestbox",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "HighOilGroundnut_DripValveActuator",
            63,
            3,
            1.3,
            92.8,
            "DripValveActuator_DirectHarvestBox_rain_lockout_24h_Lot082"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_083",
            "pump_dryrun_trip_exportphytolane",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "LeafyGreens_DripValveActuator",
            91,
            4,
            1.45,
            89.4,
            "DripValveActuator_ExportPhytoLane_pump_dryrun_trip_Lot083"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_084",
            "filter_dp_backwash_foodbankrecovery",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "BasmatiPaddy_DripValveActuator",
            134,
            5,
            1.6,
            92.8,
            "DripValveActuator_FoodBankRecovery_filter_dp_backwash_Lot084"
        ));
        return rows;
    }

    private static List<DripValveActuatorControlSpec> loadSettlementStageSpecs() {
        List<DripValveActuatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_085",
            "ack_timeout_sec_directharvestbox",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            247,
            1,
            1.75,
            85.0,
            "DripValveActuator_DirectHarvestBox_ack_timeout_sec_Lot085"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_086",
            "soil_kpa_thresh_exportphytolane",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            60,
            2,
            1.9,
            96.8,
            "DripValveActuator_ExportPhytoLane_soil_kpa_thresh_Lot086"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_087",
            "rain_lockout_24h_foodbankrecovery",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            78,
            3,
            2.05,
            94.0,
            "DripValveActuator_FoodBankRecovery_rain_lockout_24h_Lot087"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_088",
            "pump_dryrun_trip_fpoaggregation",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            106,
            4,
            1.0,
            90.6,
            "DripValveActuator_FpoAggregation_pump_dryrun_trip_Lot088"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_089",
            "filter_dp_backwash_packhouseline",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            149,
            5,
            1.15,
            86.8,
            "DripValveActuator_PackhouseLine_filter_dp_backwash_Lot089"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_090",
            "ack_timeout_sec_reefertrunkline",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            202,
            1,
            1.3,
            89.5,
            "DripValveActuator_ReeferTrunkLine_ack_timeout_sec_Lot090"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_091",
            "soil_kpa_thresh_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            265,
            2,
            1.45,
            85.0,
            "DripValveActuator_HyperlocalDarkStore_soil_kpa_thresh_Lot091"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_092",
            "rain_lockout_24h_horecakitchensupply",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            78,
            3,
            1.6,
            96.8,
            "DripValveActuator_HorecaKitchenSupply_rain_lockout_24h_Lot092"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_093",
            "pump_dryrun_trip_mandispotauction",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            96,
            4,
            1.75,
            94.0,
            "DripValveActuator_MandiSpotAuction_pump_dryrun_trip_Lot093"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_094",
            "filter_dp_backwash_pulpprocessingdiv",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            124,
            5,
            1.9,
            90.6,
            "DripValveActuator_PulpProcessingDiv_filter_dp_backwash_Lot094"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_095",
            "ack_timeout_sec_villagecollection",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            110,
            1,
            2.05,
            86.8,
            "DripValveActuator_VillageCollection_ack_timeout_sec_Lot095"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_096",
            "soil_kpa_thresh_hydrocoolingbay",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            163,
            2,
            1.0,
            89.5,
            "DripValveActuator_HydroCoolingBay_soil_kpa_thresh_Lot096"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_097",
            "rain_lockout_24h_controlledatmos",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            226,
            3,
            1.15,
            85.0,
            "DripValveActuator_ControlledAtmos_rain_lockout_24h_Lot097"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_098",
            "pump_dryrun_trip_citycrossdock",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            39,
            4,
            1.3,
            96.8,
            "DripValveActuator_CityCrossDock_pump_dryrun_trip_Lot098"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_099",
            "filter_dp_backwash_kiranamorningdrop",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            57,
            5,
            1.45,
            94.0,
            "DripValveActuator_KiranaMorningDrop_filter_dp_backwash_Lot099"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_100",
            "ack_timeout_sec_directharvestbox",
            "UPI_T1_SETTLE_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            85,
            1,
            1.6,
            90.6,
            "DripValveActuator_DirectHarvestBox_ack_timeout_sec_Lot100"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_soil_kpa_thresh_101",
            "soil_kpa_thresh_exportphytolane",
            "IOT_LORA_POLL_DRIPVALVEACTUATOR",
            "SpiceCardamom_DripValveActuator",
            128,
            2,
            1.75,
            86.8,
            "DripValveActuator_ExportPhytoLane_soil_kpa_thresh_Lot101"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_rain_lockout_24h_102",
            "rain_lockout_24h_foodbankrecovery",
            "VRP_MILK_RUN_DRIPVALVEACTUATOR",
            "CitrusOrchards_DripValveActuator",
            181,
            3,
            1.9,
            89.5,
            "DripValveActuator_FoodBankRecovery_rain_lockout_24h_Lot102"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_pump_dryrun_trip_103",
            "pump_dryrun_trip_fpoaggregation",
            "COA_MRL_ASSAY_DRIPVALVEACTUATOR",
            "A2DairyColdChain_DripValveActuator",
            244,
            4,
            2.05,
            85.0,
            "DripValveActuator_FpoAggregation_pump_dryrun_trip_Lot103"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_filter_dp_backwash_104",
            "filter_dp_backwash_packhouseline",
            "COLD_CHAIN_2_4C_DRIPVALVEACTUATOR",
            "SolanaceousVeg_DripValveActuator",
            57,
            5,
            1.0,
            96.8,
            "DripValveActuator_PackhouseLine_filter_dp_backwash_Lot104"
        ));
        rows.add(new DripValveActuatorControlSpec(
            "ac_drip_valve_actuator_ack_timeout_sec_105",
            "ack_timeout_sec_reefertrunkline",
            "FEFO_LOT_LOCK_DRIPVALVEACTUATOR",
            "DurumWheat_DripValveActuator",
            75,
            1,
            1.15,
            94.0,
            "DripValveActuator_ReeferTrunkLine_ack_timeout_sec_Lot105"
        ));
        return rows;
    }

    public double computeDripValveActuatorSoilKpaThreshYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DripValveActuator.soil_kpa_thresh");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDripValveActuatorRainLockout24hYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DripValveActuator.rain_lockout_24h");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDripValveActuatorPumpDryrunTripYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DripValveActuator.pump_dryrun_trip");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDripValveActuatorFilterDpBackwashYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DripValveActuator.filter_dp_backwash");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDripValveActuatorAckTimeoutSecYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DripValveActuator.ack_timeout_sec");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
