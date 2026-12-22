package com.agriconnect.supplychain.agritelemetry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SolarInverterHealthChainEngine {

    public record SolarInverterHealthControlSpec(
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

    public record SolarInverterHealthComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<SolarInverterHealthControlSpec> exceptionsFound
    ) {}

    private final Map<String, SolarInverterHealthControlSpec> specLedger = new LinkedHashMap<>();

    public SolarInverterHealthChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<SolarInverterHealthControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public SolarInverterHealthComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<SolarInverterHealthControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new SolarInverterHealthComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<SolarInverterHealthControlSpec> loadHarvestStageSpecs() {
        List<SolarInverterHealthControlSpec> rows = new ArrayList<>(22);
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_001",
            "mppt_efficiency_fpoaggregation",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            48,
            2,
            1.15,
            96.4,
            "SolarInverterHealth_FpoAggregation_mppt_efficiency_Lot001"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_002",
            "irradiance_kw_ratio_packhouseline",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            76,
            3,
            1.3,
            93.0,
            "SolarInverterHealth_PackhouseLine_irradiance_kw_ratio_Lot002"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_003",
            "pump_vfd_fault_reefertrunkline",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            119,
            4,
            1.45,
            89.2,
            "SolarInverterHealth_ReeferTrunkLine_pump_vfd_fault_Lot003"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_004",
            "grid_export_kwh_hyperlocaldarkstore",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            172,
            5,
            1.6,
            84.7,
            "SolarInverterHealth_HyperlocalDarkStore_grid_export_kwh_Lot004"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_005",
            "panel_dust_loss_horecakitchensupply",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            235,
            1,
            1.75,
            80.2,
            "SolarInverterHealth_HorecaKitchenSupply_panel_dust_loss_Lot005"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_006",
            "mppt_efficiency_mandispotauction",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            48,
            2,
            1.9,
            97.0,
            "SolarInverterHealth_MandiSpotAuction_mppt_efficiency_Lot006"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_007",
            "irradiance_kw_ratio_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            66,
            3,
            2.05,
            96.4,
            "SolarInverterHealth_PulpProcessingDiv_irradiance_kw_ratio_Lot007"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_008",
            "pump_vfd_fault_villagecollection",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            94,
            4,
            1.0,
            93.0,
            "SolarInverterHealth_VillageCollection_pump_vfd_fault_Lot008"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_009",
            "grid_export_kwh_hydrocoolingbay",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            137,
            5,
            1.15,
            89.2,
            "SolarInverterHealth_HydroCoolingBay_grid_export_kwh_Lot009"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_010",
            "panel_dust_loss_controlledatmos",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            190,
            1,
            1.3,
            84.7,
            "SolarInverterHealth_ControlledAtmos_panel_dust_loss_Lot010"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_011",
            "mppt_efficiency_citycrossdock",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            253,
            2,
            1.45,
            80.2,
            "SolarInverterHealth_CityCrossDock_mppt_efficiency_Lot011"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_012",
            "irradiance_kw_ratio_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            66,
            3,
            1.6,
            97.0,
            "SolarInverterHealth_KiranaMorningDrop_irradiance_kw_ratio_Lot012"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_013",
            "pump_vfd_fault_directharvestbox",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            84,
            4,
            1.75,
            96.4,
            "SolarInverterHealth_DirectHarvestBox_pump_vfd_fault_Lot013"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_014",
            "grid_export_kwh_exportphytolane",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            112,
            5,
            1.9,
            93.0,
            "SolarInverterHealth_ExportPhytoLane_grid_export_kwh_Lot014"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_015",
            "panel_dust_loss_foodbankrecovery",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            155,
            1,
            2.05,
            89.2,
            "SolarInverterHealth_FoodBankRecovery_panel_dust_loss_Lot015"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_016",
            "mppt_efficiency_fpoaggregation",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            208,
            2,
            1.0,
            84.7,
            "SolarInverterHealth_FpoAggregation_mppt_efficiency_Lot016"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_017",
            "irradiance_kw_ratio_packhouseline",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            271,
            3,
            1.15,
            80.2,
            "SolarInverterHealth_PackhouseLine_irradiance_kw_ratio_Lot017"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_018",
            "pump_vfd_fault_reefertrunkline",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            84,
            4,
            1.3,
            97.0,
            "SolarInverterHealth_ReeferTrunkLine_pump_vfd_fault_Lot018"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_019",
            "grid_export_kwh_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            45,
            5,
            1.45,
            96.4,
            "SolarInverterHealth_HyperlocalDarkStore_grid_export_kwh_Lot019"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_020",
            "panel_dust_loss_horecakitchensupply",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            73,
            1,
            1.6,
            93.0,
            "SolarInverterHealth_HorecaKitchenSupply_panel_dust_loss_Lot020"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_021",
            "mppt_efficiency_mandispotauction",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            116,
            2,
            1.75,
            89.2,
            "SolarInverterHealth_MandiSpotAuction_mppt_efficiency_Lot021"
        ));
        return rows;
    }

    private static List<SolarInverterHealthControlSpec> loadSortingStageSpecs() {
        List<SolarInverterHealthControlSpec> rows = new ArrayList<>(22);
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_022",
            "irradiance_kw_ratio_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "TableGrapes_SolarInverterHealth",
            229,
            3,
            1.9,
            81.4,
            "SolarInverterHealth_HyperlocalDarkStore_irradiance_kw_ratio_Lot022"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_023",
            "pump_vfd_fault_horecakitchensupply",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "HighOilGroundnut_SolarInverterHealth",
            42,
            4,
            2.05,
            93.2,
            "SolarInverterHealth_HorecaKitchenSupply_pump_vfd_fault_Lot023"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_024",
            "grid_export_kwh_mandispotauction",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "LeafyGreens_SolarInverterHealth",
            60,
            5,
            1.0,
            97.0,
            "SolarInverterHealth_MandiSpotAuction_grid_export_kwh_Lot024"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_025",
            "panel_dust_loss_pulpprocessingdiv",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "BasmatiPaddy_SolarInverterHealth",
            88,
            1,
            1.15,
            94.2,
            "SolarInverterHealth_PulpProcessingDiv_panel_dust_loss_Lot025"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_026",
            "mppt_efficiency_villagecollection",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "ExoticBerries_SolarInverterHealth",
            131,
            2,
            1.3,
            90.4,
            "SolarInverterHealth_VillageCollection_mppt_efficiency_Lot026"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_027",
            "irradiance_kw_ratio_hydrocoolingbay",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "TableGrapes_SolarInverterHealth",
            184,
            3,
            1.45,
            85.9,
            "SolarInverterHealth_HydroCoolingBay_irradiance_kw_ratio_Lot027"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_028",
            "pump_vfd_fault_controlledatmos",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "HighOilGroundnut_SolarInverterHealth",
            247,
            4,
            1.6,
            81.4,
            "SolarInverterHealth_ControlledAtmos_pump_vfd_fault_Lot028"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_029",
            "grid_export_kwh_citycrossdock",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "LeafyGreens_SolarInverterHealth",
            60,
            5,
            1.75,
            93.2,
            "SolarInverterHealth_CityCrossDock_grid_export_kwh_Lot029"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_030",
            "panel_dust_loss_kiranamorningdrop",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "BasmatiPaddy_SolarInverterHealth",
            78,
            1,
            1.9,
            97.0,
            "SolarInverterHealth_KiranaMorningDrop_panel_dust_loss_Lot030"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_031",
            "mppt_efficiency_directharvestbox",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "ExoticBerries_SolarInverterHealth",
            106,
            2,
            2.05,
            94.2,
            "SolarInverterHealth_DirectHarvestBox_mppt_efficiency_Lot031"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_032",
            "irradiance_kw_ratio_exportphytolane",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "TableGrapes_SolarInverterHealth",
            149,
            3,
            1.0,
            90.4,
            "SolarInverterHealth_ExportPhytoLane_irradiance_kw_ratio_Lot032"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_033",
            "pump_vfd_fault_foodbankrecovery",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "HighOilGroundnut_SolarInverterHealth",
            202,
            4,
            1.15,
            85.9,
            "SolarInverterHealth_FoodBankRecovery_pump_vfd_fault_Lot033"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_034",
            "grid_export_kwh_fpoaggregation",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "LeafyGreens_SolarInverterHealth",
            265,
            5,
            1.3,
            81.4,
            "SolarInverterHealth_FpoAggregation_grid_export_kwh_Lot034"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_035",
            "panel_dust_loss_packhouseline",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "BasmatiPaddy_SolarInverterHealth",
            78,
            1,
            1.45,
            93.2,
            "SolarInverterHealth_PackhouseLine_panel_dust_loss_Lot035"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_036",
            "mppt_efficiency_reefertrunkline",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "ExoticBerries_SolarInverterHealth",
            96,
            2,
            1.6,
            97.0,
            "SolarInverterHealth_ReeferTrunkLine_mppt_efficiency_Lot036"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_037",
            "irradiance_kw_ratio_hyperlocaldarkstore",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "TableGrapes_SolarInverterHealth",
            124,
            3,
            1.75,
            94.2,
            "SolarInverterHealth_HyperlocalDarkStore_irradiance_kw_ratio_Lot037"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_038",
            "pump_vfd_fault_horecakitchensupply",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "HighOilGroundnut_SolarInverterHealth",
            110,
            4,
            1.9,
            90.4,
            "SolarInverterHealth_HorecaKitchenSupply_pump_vfd_fault_Lot038"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_039",
            "grid_export_kwh_mandispotauction",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "LeafyGreens_SolarInverterHealth",
            163,
            5,
            2.05,
            85.9,
            "SolarInverterHealth_MandiSpotAuction_grid_export_kwh_Lot039"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_040",
            "panel_dust_loss_pulpprocessingdiv",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "BasmatiPaddy_SolarInverterHealth",
            226,
            1,
            1.0,
            81.4,
            "SolarInverterHealth_PulpProcessingDiv_panel_dust_loss_Lot040"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_041",
            "mppt_efficiency_villagecollection",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "ExoticBerries_SolarInverterHealth",
            39,
            2,
            1.15,
            93.2,
            "SolarInverterHealth_VillageCollection_mppt_efficiency_Lot041"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_042",
            "irradiance_kw_ratio_hydrocoolingbay",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "TableGrapes_SolarInverterHealth",
            57,
            3,
            1.3,
            97.0,
            "SolarInverterHealth_HydroCoolingBay_irradiance_kw_ratio_Lot042"
        ));
        return rows;
    }

    private static List<SolarInverterHealthControlSpec> loadColdTransitStageSpecs() {
        List<SolarInverterHealthControlSpec> rows = new ArrayList<>(22);
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_043",
            "pump_vfd_fault_pulpprocessingdiv",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            125,
            4,
            1.45,
            91.6,
            "SolarInverterHealth_PulpProcessingDiv_pump_vfd_fault_Lot043"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_044",
            "grid_export_kwh_villagecollection",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            178,
            5,
            1.6,
            87.1,
            "SolarInverterHealth_VillageCollection_grid_export_kwh_Lot044"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_045",
            "panel_dust_loss_hydrocoolingbay",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            241,
            1,
            1.75,
            82.6,
            "SolarInverterHealth_HydroCoolingBay_panel_dust_loss_Lot045"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_046",
            "mppt_efficiency_controlledatmos",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            54,
            2,
            1.9,
            94.4,
            "SolarInverterHealth_ControlledAtmos_mppt_efficiency_Lot046"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_047",
            "irradiance_kw_ratio_citycrossdock",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            72,
            3,
            2.05,
            91.6,
            "SolarInverterHealth_CityCrossDock_irradiance_kw_ratio_Lot047"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_048",
            "pump_vfd_fault_kiranamorningdrop",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            100,
            4,
            1.0,
            95.4,
            "SolarInverterHealth_KiranaMorningDrop_pump_vfd_fault_Lot048"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_049",
            "grid_export_kwh_directharvestbox",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            143,
            5,
            1.15,
            91.6,
            "SolarInverterHealth_DirectHarvestBox_grid_export_kwh_Lot049"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_050",
            "panel_dust_loss_exportphytolane",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            196,
            1,
            1.3,
            87.1,
            "SolarInverterHealth_ExportPhytoLane_panel_dust_loss_Lot050"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_051",
            "mppt_efficiency_foodbankrecovery",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            259,
            2,
            1.45,
            82.6,
            "SolarInverterHealth_FoodBankRecovery_mppt_efficiency_Lot051"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_052",
            "irradiance_kw_ratio_fpoaggregation",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            72,
            3,
            1.6,
            94.4,
            "SolarInverterHealth_FpoAggregation_irradiance_kw_ratio_Lot052"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_053",
            "pump_vfd_fault_packhouseline",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            90,
            4,
            1.75,
            91.6,
            "SolarInverterHealth_PackhouseLine_pump_vfd_fault_Lot053"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_054",
            "grid_export_kwh_reefertrunkline",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            118,
            5,
            1.9,
            95.4,
            "SolarInverterHealth_ReeferTrunkLine_grid_export_kwh_Lot054"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_055",
            "panel_dust_loss_hyperlocaldarkstore",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            161,
            1,
            2.05,
            91.6,
            "SolarInverterHealth_HyperlocalDarkStore_panel_dust_loss_Lot055"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_056",
            "mppt_efficiency_horecakitchensupply",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            214,
            2,
            1.0,
            87.1,
            "SolarInverterHealth_HorecaKitchenSupply_mppt_efficiency_Lot056"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_057",
            "irradiance_kw_ratio_mandispotauction",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            220,
            3,
            1.15,
            82.6,
            "SolarInverterHealth_MandiSpotAuction_irradiance_kw_ratio_Lot057"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_058",
            "pump_vfd_fault_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            33,
            4,
            1.3,
            94.4,
            "SolarInverterHealth_PulpProcessingDiv_pump_vfd_fault_Lot058"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_059",
            "grid_export_kwh_villagecollection",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            51,
            5,
            1.45,
            91.6,
            "SolarInverterHealth_VillageCollection_grid_export_kwh_Lot059"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_060",
            "panel_dust_loss_hydrocoolingbay",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            79,
            1,
            1.6,
            95.4,
            "SolarInverterHealth_HydroCoolingBay_panel_dust_loss_Lot060"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_061",
            "mppt_efficiency_controlledatmos",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            122,
            2,
            1.75,
            91.6,
            "SolarInverterHealth_ControlledAtmos_mppt_efficiency_Lot061"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_062",
            "irradiance_kw_ratio_citycrossdock",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            175,
            3,
            1.9,
            87.1,
            "SolarInverterHealth_CityCrossDock_irradiance_kw_ratio_Lot062"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_063",
            "pump_vfd_fault_kiranamorningdrop",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            238,
            4,
            2.05,
            82.6,
            "SolarInverterHealth_KiranaMorningDrop_pump_vfd_fault_Lot063"
        ));
        return rows;
    }

    private static List<SolarInverterHealthControlSpec> loadDarkStoreStageSpecs() {
        List<SolarInverterHealthControlSpec> rows = new ArrayList<>(22);
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_064",
            "grid_export_kwh_controlledatmos",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "BasmatiPaddy_SolarInverterHealth",
            66,
            5,
            1.0,
            92.8,
            "SolarInverterHealth_ControlledAtmos_grid_export_kwh_Lot064"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_065",
            "panel_dust_loss_citycrossdock",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "ExoticBerries_SolarInverterHealth",
            94,
            1,
            1.15,
            89.4,
            "SolarInverterHealth_CityCrossDock_panel_dust_loss_Lot065"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_066",
            "mppt_efficiency_kiranamorningdrop",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "TableGrapes_SolarInverterHealth",
            137,
            2,
            1.3,
            92.8,
            "SolarInverterHealth_KiranaMorningDrop_mppt_efficiency_Lot066"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_067",
            "irradiance_kw_ratio_directharvestbox",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "HighOilGroundnut_SolarInverterHealth",
            190,
            3,
            1.45,
            88.3,
            "SolarInverterHealth_DirectHarvestBox_irradiance_kw_ratio_Lot067"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_068",
            "pump_vfd_fault_exportphytolane",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "LeafyGreens_SolarInverterHealth",
            253,
            4,
            1.6,
            83.8,
            "SolarInverterHealth_ExportPhytoLane_pump_vfd_fault_Lot068"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_069",
            "grid_export_kwh_foodbankrecovery",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "BasmatiPaddy_SolarInverterHealth",
            66,
            5,
            1.75,
            95.6,
            "SolarInverterHealth_FoodBankRecovery_grid_export_kwh_Lot069"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_070",
            "panel_dust_loss_fpoaggregation",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "ExoticBerries_SolarInverterHealth",
            84,
            1,
            1.9,
            92.8,
            "SolarInverterHealth_FpoAggregation_panel_dust_loss_Lot070"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_071",
            "mppt_efficiency_packhouseline",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "TableGrapes_SolarInverterHealth",
            112,
            2,
            2.05,
            89.4,
            "SolarInverterHealth_PackhouseLine_mppt_efficiency_Lot071"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_072",
            "irradiance_kw_ratio_reefertrunkline",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "HighOilGroundnut_SolarInverterHealth",
            155,
            3,
            1.0,
            92.8,
            "SolarInverterHealth_ReeferTrunkLine_irradiance_kw_ratio_Lot072"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_073",
            "pump_vfd_fault_hyperlocaldarkstore",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "LeafyGreens_SolarInverterHealth",
            208,
            4,
            1.15,
            88.3,
            "SolarInverterHealth_HyperlocalDarkStore_pump_vfd_fault_Lot073"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_074",
            "grid_export_kwh_horecakitchensupply",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "BasmatiPaddy_SolarInverterHealth",
            271,
            5,
            1.3,
            83.8,
            "SolarInverterHealth_HorecaKitchenSupply_grid_export_kwh_Lot074"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_075",
            "panel_dust_loss_mandispotauction",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "ExoticBerries_SolarInverterHealth",
            84,
            1,
            1.45,
            95.6,
            "SolarInverterHealth_MandiSpotAuction_panel_dust_loss_Lot075"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_076",
            "mppt_efficiency_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "TableGrapes_SolarInverterHealth",
            45,
            2,
            1.6,
            92.8,
            "SolarInverterHealth_PulpProcessingDiv_mppt_efficiency_Lot076"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_077",
            "irradiance_kw_ratio_villagecollection",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "HighOilGroundnut_SolarInverterHealth",
            73,
            3,
            1.75,
            89.4,
            "SolarInverterHealth_VillageCollection_irradiance_kw_ratio_Lot077"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_078",
            "pump_vfd_fault_hydrocoolingbay",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "LeafyGreens_SolarInverterHealth",
            116,
            4,
            1.9,
            92.8,
            "SolarInverterHealth_HydroCoolingBay_pump_vfd_fault_Lot078"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_079",
            "grid_export_kwh_controlledatmos",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "BasmatiPaddy_SolarInverterHealth",
            169,
            5,
            2.05,
            88.3,
            "SolarInverterHealth_ControlledAtmos_grid_export_kwh_Lot079"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_080",
            "panel_dust_loss_citycrossdock",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "ExoticBerries_SolarInverterHealth",
            232,
            1,
            1.0,
            83.8,
            "SolarInverterHealth_CityCrossDock_panel_dust_loss_Lot080"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_081",
            "mppt_efficiency_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "TableGrapes_SolarInverterHealth",
            45,
            2,
            1.15,
            95.6,
            "SolarInverterHealth_KiranaMorningDrop_mppt_efficiency_Lot081"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_082",
            "irradiance_kw_ratio_directharvestbox",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "HighOilGroundnut_SolarInverterHealth",
            63,
            3,
            1.3,
            92.8,
            "SolarInverterHealth_DirectHarvestBox_irradiance_kw_ratio_Lot082"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_083",
            "pump_vfd_fault_exportphytolane",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "LeafyGreens_SolarInverterHealth",
            91,
            4,
            1.45,
            89.4,
            "SolarInverterHealth_ExportPhytoLane_pump_vfd_fault_Lot083"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_084",
            "grid_export_kwh_foodbankrecovery",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "BasmatiPaddy_SolarInverterHealth",
            134,
            5,
            1.6,
            92.8,
            "SolarInverterHealth_FoodBankRecovery_grid_export_kwh_Lot084"
        ));
        return rows;
    }

    private static List<SolarInverterHealthControlSpec> loadSettlementStageSpecs() {
        List<SolarInverterHealthControlSpec> rows = new ArrayList<>(22);
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_085",
            "panel_dust_loss_directharvestbox",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            247,
            1,
            1.75,
            85.0,
            "SolarInverterHealth_DirectHarvestBox_panel_dust_loss_Lot085"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_086",
            "mppt_efficiency_exportphytolane",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            60,
            2,
            1.9,
            96.8,
            "SolarInverterHealth_ExportPhytoLane_mppt_efficiency_Lot086"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_087",
            "irradiance_kw_ratio_foodbankrecovery",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            78,
            3,
            2.05,
            94.0,
            "SolarInverterHealth_FoodBankRecovery_irradiance_kw_ratio_Lot087"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_088",
            "pump_vfd_fault_fpoaggregation",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            106,
            4,
            1.0,
            90.6,
            "SolarInverterHealth_FpoAggregation_pump_vfd_fault_Lot088"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_089",
            "grid_export_kwh_packhouseline",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            149,
            5,
            1.15,
            86.8,
            "SolarInverterHealth_PackhouseLine_grid_export_kwh_Lot089"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_090",
            "panel_dust_loss_reefertrunkline",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            202,
            1,
            1.3,
            89.5,
            "SolarInverterHealth_ReeferTrunkLine_panel_dust_loss_Lot090"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_091",
            "mppt_efficiency_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            265,
            2,
            1.45,
            85.0,
            "SolarInverterHealth_HyperlocalDarkStore_mppt_efficiency_Lot091"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_092",
            "irradiance_kw_ratio_horecakitchensupply",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            78,
            3,
            1.6,
            96.8,
            "SolarInverterHealth_HorecaKitchenSupply_irradiance_kw_ratio_Lot092"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_093",
            "pump_vfd_fault_mandispotauction",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            96,
            4,
            1.75,
            94.0,
            "SolarInverterHealth_MandiSpotAuction_pump_vfd_fault_Lot093"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_094",
            "grid_export_kwh_pulpprocessingdiv",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            124,
            5,
            1.9,
            90.6,
            "SolarInverterHealth_PulpProcessingDiv_grid_export_kwh_Lot094"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_095",
            "panel_dust_loss_villagecollection",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            110,
            1,
            2.05,
            86.8,
            "SolarInverterHealth_VillageCollection_panel_dust_loss_Lot095"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_096",
            "mppt_efficiency_hydrocoolingbay",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            163,
            2,
            1.0,
            89.5,
            "SolarInverterHealth_HydroCoolingBay_mppt_efficiency_Lot096"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_097",
            "irradiance_kw_ratio_controlledatmos",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            226,
            3,
            1.15,
            85.0,
            "SolarInverterHealth_ControlledAtmos_irradiance_kw_ratio_Lot097"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_098",
            "pump_vfd_fault_citycrossdock",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            39,
            4,
            1.3,
            96.8,
            "SolarInverterHealth_CityCrossDock_pump_vfd_fault_Lot098"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_099",
            "grid_export_kwh_kiranamorningdrop",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            57,
            5,
            1.45,
            94.0,
            "SolarInverterHealth_KiranaMorningDrop_grid_export_kwh_Lot099"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_100",
            "panel_dust_loss_directharvestbox",
            "UPI_T1_SETTLE_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            85,
            1,
            1.6,
            90.6,
            "SolarInverterHealth_DirectHarvestBox_panel_dust_loss_Lot100"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_mppt_efficiency_101",
            "mppt_efficiency_exportphytolane",
            "IOT_LORA_POLL_SOLARINVERTERHEALTH",
            "SpiceCardamom_SolarInverterHealth",
            128,
            2,
            1.75,
            86.8,
            "SolarInverterHealth_ExportPhytoLane_mppt_efficiency_Lot101"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_irradiance_kw_ratio_102",
            "irradiance_kw_ratio_foodbankrecovery",
            "VRP_MILK_RUN_SOLARINVERTERHEALTH",
            "CitrusOrchards_SolarInverterHealth",
            181,
            3,
            1.9,
            89.5,
            "SolarInverterHealth_FoodBankRecovery_irradiance_kw_ratio_Lot102"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_pump_vfd_fault_103",
            "pump_vfd_fault_fpoaggregation",
            "COA_MRL_ASSAY_SOLARINVERTERHEALTH",
            "A2DairyColdChain_SolarInverterHealth",
            244,
            4,
            2.05,
            85.0,
            "SolarInverterHealth_FpoAggregation_pump_vfd_fault_Lot103"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_grid_export_kwh_104",
            "grid_export_kwh_packhouseline",
            "COLD_CHAIN_2_4C_SOLARINVERTERHEALTH",
            "SolanaceousVeg_SolarInverterHealth",
            57,
            5,
            1.0,
            96.8,
            "SolarInverterHealth_PackhouseLine_grid_export_kwh_Lot104"
        ));
        rows.add(new SolarInverterHealthControlSpec(
            "ac_solar_inverter_health_panel_dust_loss_105",
            "panel_dust_loss_reefertrunkline",
            "FEFO_LOT_LOCK_SOLARINVERTERHEALTH",
            "DurumWheat_SolarInverterHealth",
            75,
            1,
            1.15,
            94.0,
            "SolarInverterHealth_ReeferTrunkLine_panel_dust_loss_Lot105"
        ));
        return rows;
    }

    public double computeSolarInverterHealthMpptEfficiencyYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SolarInverterHealth.mppt_efficiency");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSolarInverterHealthIrradianceKwRatioYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SolarInverterHealth.irradiance_kw_ratio");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSolarInverterHealthPumpVfdFaultYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SolarInverterHealth.pump_vfd_fault");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSolarInverterHealthGridExportKwhYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SolarInverterHealth.grid_export_kwh");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSolarInverterHealthPanelDustLossYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SolarInverterHealth.panel_dust_loss");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
