package com.agriconnect.supplychain.coldchainops;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CaGasAtmosphereChainEngine {

    public record CaGasAtmosphereControlSpec(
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

    public record CaGasAtmosphereComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<CaGasAtmosphereControlSpec> exceptionsFound
    ) {}

    private final Map<String, CaGasAtmosphereControlSpec> specLedger = new LinkedHashMap<>();

    public CaGasAtmosphereChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<CaGasAtmosphereControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public CaGasAtmosphereComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<CaGasAtmosphereControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new CaGasAtmosphereComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<CaGasAtmosphereControlSpec> loadHarvestStageSpecs() {
        List<CaGasAtmosphereControlSpec> rows = new ArrayList<>(22);
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_001",
            "oxygen_2pct_setpoint_fpoaggregation",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            48,
            2,
            1.15,
            96.4,
            "CaGasAtmosphere_FpoAggregation_oxygen_2pct_setpoint_Lot001"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_002",
            "co2_scrubber_valve_packhouseline",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            76,
            3,
            1.3,
            93.0,
            "CaGasAtmosphere_PackhouseLine_co2_scrubber_valve_Lot002"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_003",
            "ethylene_absorber_reefertrunkline",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            119,
            4,
            1.45,
            89.2,
            "CaGasAtmosphere_ReeferTrunkLine_ethylene_absorber_Lot003"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_004",
            "apple_scald_guard_hyperlocaldarkstore",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            172,
            5,
            1.6,
            84.7,
            "CaGasAtmosphere_HyperlocalDarkStore_apple_scald_guard_Lot004"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_005",
            "chamber_seal_test_horecakitchensupply",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            235,
            1,
            1.75,
            80.2,
            "CaGasAtmosphere_HorecaKitchenSupply_chamber_seal_test_Lot005"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_006",
            "oxygen_2pct_setpoint_mandispotauction",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            48,
            2,
            1.9,
            97.0,
            "CaGasAtmosphere_MandiSpotAuction_oxygen_2pct_setpoint_Lot006"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_007",
            "co2_scrubber_valve_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            66,
            3,
            2.05,
            96.4,
            "CaGasAtmosphere_PulpProcessingDiv_co2_scrubber_valve_Lot007"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_008",
            "ethylene_absorber_villagecollection",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            94,
            4,
            1.0,
            93.0,
            "CaGasAtmosphere_VillageCollection_ethylene_absorber_Lot008"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_009",
            "apple_scald_guard_hydrocoolingbay",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            137,
            5,
            1.15,
            89.2,
            "CaGasAtmosphere_HydroCoolingBay_apple_scald_guard_Lot009"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_010",
            "chamber_seal_test_controlledatmos",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            190,
            1,
            1.3,
            84.7,
            "CaGasAtmosphere_ControlledAtmos_chamber_seal_test_Lot010"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_011",
            "oxygen_2pct_setpoint_citycrossdock",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            253,
            2,
            1.45,
            80.2,
            "CaGasAtmosphere_CityCrossDock_oxygen_2pct_setpoint_Lot011"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_012",
            "co2_scrubber_valve_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            66,
            3,
            1.6,
            97.0,
            "CaGasAtmosphere_KiranaMorningDrop_co2_scrubber_valve_Lot012"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_013",
            "ethylene_absorber_directharvestbox",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            84,
            4,
            1.75,
            96.4,
            "CaGasAtmosphere_DirectHarvestBox_ethylene_absorber_Lot013"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_014",
            "apple_scald_guard_exportphytolane",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            112,
            5,
            1.9,
            93.0,
            "CaGasAtmosphere_ExportPhytoLane_apple_scald_guard_Lot014"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_015",
            "chamber_seal_test_foodbankrecovery",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            155,
            1,
            2.05,
            89.2,
            "CaGasAtmosphere_FoodBankRecovery_chamber_seal_test_Lot015"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_016",
            "oxygen_2pct_setpoint_fpoaggregation",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            208,
            2,
            1.0,
            84.7,
            "CaGasAtmosphere_FpoAggregation_oxygen_2pct_setpoint_Lot016"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_017",
            "co2_scrubber_valve_packhouseline",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            271,
            3,
            1.15,
            80.2,
            "CaGasAtmosphere_PackhouseLine_co2_scrubber_valve_Lot017"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_018",
            "ethylene_absorber_reefertrunkline",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            84,
            4,
            1.3,
            97.0,
            "CaGasAtmosphere_ReeferTrunkLine_ethylene_absorber_Lot018"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_019",
            "apple_scald_guard_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            45,
            5,
            1.45,
            96.4,
            "CaGasAtmosphere_HyperlocalDarkStore_apple_scald_guard_Lot019"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_020",
            "chamber_seal_test_horecakitchensupply",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            73,
            1,
            1.6,
            93.0,
            "CaGasAtmosphere_HorecaKitchenSupply_chamber_seal_test_Lot020"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_021",
            "oxygen_2pct_setpoint_mandispotauction",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            116,
            2,
            1.75,
            89.2,
            "CaGasAtmosphere_MandiSpotAuction_oxygen_2pct_setpoint_Lot021"
        ));
        return rows;
    }

    private static List<CaGasAtmosphereControlSpec> loadSortingStageSpecs() {
        List<CaGasAtmosphereControlSpec> rows = new ArrayList<>(22);
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_022",
            "co2_scrubber_valve_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "TableGrapes_CaGasAtmosphere",
            229,
            3,
            1.9,
            81.4,
            "CaGasAtmosphere_HyperlocalDarkStore_co2_scrubber_valve_Lot022"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_023",
            "ethylene_absorber_horecakitchensupply",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "HighOilGroundnut_CaGasAtmosphere",
            42,
            4,
            2.05,
            93.2,
            "CaGasAtmosphere_HorecaKitchenSupply_ethylene_absorber_Lot023"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_024",
            "apple_scald_guard_mandispotauction",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "LeafyGreens_CaGasAtmosphere",
            60,
            5,
            1.0,
            97.0,
            "CaGasAtmosphere_MandiSpotAuction_apple_scald_guard_Lot024"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_025",
            "chamber_seal_test_pulpprocessingdiv",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "BasmatiPaddy_CaGasAtmosphere",
            88,
            1,
            1.15,
            94.2,
            "CaGasAtmosphere_PulpProcessingDiv_chamber_seal_test_Lot025"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_026",
            "oxygen_2pct_setpoint_villagecollection",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "ExoticBerries_CaGasAtmosphere",
            131,
            2,
            1.3,
            90.4,
            "CaGasAtmosphere_VillageCollection_oxygen_2pct_setpoint_Lot026"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_027",
            "co2_scrubber_valve_hydrocoolingbay",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "TableGrapes_CaGasAtmosphere",
            184,
            3,
            1.45,
            85.9,
            "CaGasAtmosphere_HydroCoolingBay_co2_scrubber_valve_Lot027"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_028",
            "ethylene_absorber_controlledatmos",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "HighOilGroundnut_CaGasAtmosphere",
            247,
            4,
            1.6,
            81.4,
            "CaGasAtmosphere_ControlledAtmos_ethylene_absorber_Lot028"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_029",
            "apple_scald_guard_citycrossdock",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "LeafyGreens_CaGasAtmosphere",
            60,
            5,
            1.75,
            93.2,
            "CaGasAtmosphere_CityCrossDock_apple_scald_guard_Lot029"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_030",
            "chamber_seal_test_kiranamorningdrop",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "BasmatiPaddy_CaGasAtmosphere",
            78,
            1,
            1.9,
            97.0,
            "CaGasAtmosphere_KiranaMorningDrop_chamber_seal_test_Lot030"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_031",
            "oxygen_2pct_setpoint_directharvestbox",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "ExoticBerries_CaGasAtmosphere",
            106,
            2,
            2.05,
            94.2,
            "CaGasAtmosphere_DirectHarvestBox_oxygen_2pct_setpoint_Lot031"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_032",
            "co2_scrubber_valve_exportphytolane",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "TableGrapes_CaGasAtmosphere",
            149,
            3,
            1.0,
            90.4,
            "CaGasAtmosphere_ExportPhytoLane_co2_scrubber_valve_Lot032"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_033",
            "ethylene_absorber_foodbankrecovery",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "HighOilGroundnut_CaGasAtmosphere",
            202,
            4,
            1.15,
            85.9,
            "CaGasAtmosphere_FoodBankRecovery_ethylene_absorber_Lot033"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_034",
            "apple_scald_guard_fpoaggregation",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "LeafyGreens_CaGasAtmosphere",
            265,
            5,
            1.3,
            81.4,
            "CaGasAtmosphere_FpoAggregation_apple_scald_guard_Lot034"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_035",
            "chamber_seal_test_packhouseline",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "BasmatiPaddy_CaGasAtmosphere",
            78,
            1,
            1.45,
            93.2,
            "CaGasAtmosphere_PackhouseLine_chamber_seal_test_Lot035"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_036",
            "oxygen_2pct_setpoint_reefertrunkline",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "ExoticBerries_CaGasAtmosphere",
            96,
            2,
            1.6,
            97.0,
            "CaGasAtmosphere_ReeferTrunkLine_oxygen_2pct_setpoint_Lot036"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_037",
            "co2_scrubber_valve_hyperlocaldarkstore",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "TableGrapes_CaGasAtmosphere",
            124,
            3,
            1.75,
            94.2,
            "CaGasAtmosphere_HyperlocalDarkStore_co2_scrubber_valve_Lot037"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_038",
            "ethylene_absorber_horecakitchensupply",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "HighOilGroundnut_CaGasAtmosphere",
            110,
            4,
            1.9,
            90.4,
            "CaGasAtmosphere_HorecaKitchenSupply_ethylene_absorber_Lot038"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_039",
            "apple_scald_guard_mandispotauction",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "LeafyGreens_CaGasAtmosphere",
            163,
            5,
            2.05,
            85.9,
            "CaGasAtmosphere_MandiSpotAuction_apple_scald_guard_Lot039"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_040",
            "chamber_seal_test_pulpprocessingdiv",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "BasmatiPaddy_CaGasAtmosphere",
            226,
            1,
            1.0,
            81.4,
            "CaGasAtmosphere_PulpProcessingDiv_chamber_seal_test_Lot040"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_041",
            "oxygen_2pct_setpoint_villagecollection",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "ExoticBerries_CaGasAtmosphere",
            39,
            2,
            1.15,
            93.2,
            "CaGasAtmosphere_VillageCollection_oxygen_2pct_setpoint_Lot041"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_042",
            "co2_scrubber_valve_hydrocoolingbay",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "TableGrapes_CaGasAtmosphere",
            57,
            3,
            1.3,
            97.0,
            "CaGasAtmosphere_HydroCoolingBay_co2_scrubber_valve_Lot042"
        ));
        return rows;
    }

    private static List<CaGasAtmosphereControlSpec> loadColdTransitStageSpecs() {
        List<CaGasAtmosphereControlSpec> rows = new ArrayList<>(22);
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_043",
            "ethylene_absorber_pulpprocessingdiv",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            125,
            4,
            1.45,
            91.6,
            "CaGasAtmosphere_PulpProcessingDiv_ethylene_absorber_Lot043"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_044",
            "apple_scald_guard_villagecollection",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            178,
            5,
            1.6,
            87.1,
            "CaGasAtmosphere_VillageCollection_apple_scald_guard_Lot044"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_045",
            "chamber_seal_test_hydrocoolingbay",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            241,
            1,
            1.75,
            82.6,
            "CaGasAtmosphere_HydroCoolingBay_chamber_seal_test_Lot045"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_046",
            "oxygen_2pct_setpoint_controlledatmos",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            54,
            2,
            1.9,
            94.4,
            "CaGasAtmosphere_ControlledAtmos_oxygen_2pct_setpoint_Lot046"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_047",
            "co2_scrubber_valve_citycrossdock",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            72,
            3,
            2.05,
            91.6,
            "CaGasAtmosphere_CityCrossDock_co2_scrubber_valve_Lot047"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_048",
            "ethylene_absorber_kiranamorningdrop",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            100,
            4,
            1.0,
            95.4,
            "CaGasAtmosphere_KiranaMorningDrop_ethylene_absorber_Lot048"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_049",
            "apple_scald_guard_directharvestbox",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            143,
            5,
            1.15,
            91.6,
            "CaGasAtmosphere_DirectHarvestBox_apple_scald_guard_Lot049"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_050",
            "chamber_seal_test_exportphytolane",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            196,
            1,
            1.3,
            87.1,
            "CaGasAtmosphere_ExportPhytoLane_chamber_seal_test_Lot050"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_051",
            "oxygen_2pct_setpoint_foodbankrecovery",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            259,
            2,
            1.45,
            82.6,
            "CaGasAtmosphere_FoodBankRecovery_oxygen_2pct_setpoint_Lot051"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_052",
            "co2_scrubber_valve_fpoaggregation",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            72,
            3,
            1.6,
            94.4,
            "CaGasAtmosphere_FpoAggregation_co2_scrubber_valve_Lot052"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_053",
            "ethylene_absorber_packhouseline",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            90,
            4,
            1.75,
            91.6,
            "CaGasAtmosphere_PackhouseLine_ethylene_absorber_Lot053"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_054",
            "apple_scald_guard_reefertrunkline",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            118,
            5,
            1.9,
            95.4,
            "CaGasAtmosphere_ReeferTrunkLine_apple_scald_guard_Lot054"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_055",
            "chamber_seal_test_hyperlocaldarkstore",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            161,
            1,
            2.05,
            91.6,
            "CaGasAtmosphere_HyperlocalDarkStore_chamber_seal_test_Lot055"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_056",
            "oxygen_2pct_setpoint_horecakitchensupply",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            214,
            2,
            1.0,
            87.1,
            "CaGasAtmosphere_HorecaKitchenSupply_oxygen_2pct_setpoint_Lot056"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_057",
            "co2_scrubber_valve_mandispotauction",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            220,
            3,
            1.15,
            82.6,
            "CaGasAtmosphere_MandiSpotAuction_co2_scrubber_valve_Lot057"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_058",
            "ethylene_absorber_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            33,
            4,
            1.3,
            94.4,
            "CaGasAtmosphere_PulpProcessingDiv_ethylene_absorber_Lot058"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_059",
            "apple_scald_guard_villagecollection",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            51,
            5,
            1.45,
            91.6,
            "CaGasAtmosphere_VillageCollection_apple_scald_guard_Lot059"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_060",
            "chamber_seal_test_hydrocoolingbay",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            79,
            1,
            1.6,
            95.4,
            "CaGasAtmosphere_HydroCoolingBay_chamber_seal_test_Lot060"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_061",
            "oxygen_2pct_setpoint_controlledatmos",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            122,
            2,
            1.75,
            91.6,
            "CaGasAtmosphere_ControlledAtmos_oxygen_2pct_setpoint_Lot061"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_062",
            "co2_scrubber_valve_citycrossdock",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            175,
            3,
            1.9,
            87.1,
            "CaGasAtmosphere_CityCrossDock_co2_scrubber_valve_Lot062"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_063",
            "ethylene_absorber_kiranamorningdrop",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            238,
            4,
            2.05,
            82.6,
            "CaGasAtmosphere_KiranaMorningDrop_ethylene_absorber_Lot063"
        ));
        return rows;
    }

    private static List<CaGasAtmosphereControlSpec> loadDarkStoreStageSpecs() {
        List<CaGasAtmosphereControlSpec> rows = new ArrayList<>(22);
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_064",
            "apple_scald_guard_controlledatmos",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "BasmatiPaddy_CaGasAtmosphere",
            66,
            5,
            1.0,
            92.8,
            "CaGasAtmosphere_ControlledAtmos_apple_scald_guard_Lot064"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_065",
            "chamber_seal_test_citycrossdock",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "ExoticBerries_CaGasAtmosphere",
            94,
            1,
            1.15,
            89.4,
            "CaGasAtmosphere_CityCrossDock_chamber_seal_test_Lot065"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_066",
            "oxygen_2pct_setpoint_kiranamorningdrop",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "TableGrapes_CaGasAtmosphere",
            137,
            2,
            1.3,
            92.8,
            "CaGasAtmosphere_KiranaMorningDrop_oxygen_2pct_setpoint_Lot066"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_067",
            "co2_scrubber_valve_directharvestbox",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "HighOilGroundnut_CaGasAtmosphere",
            190,
            3,
            1.45,
            88.3,
            "CaGasAtmosphere_DirectHarvestBox_co2_scrubber_valve_Lot067"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_068",
            "ethylene_absorber_exportphytolane",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "LeafyGreens_CaGasAtmosphere",
            253,
            4,
            1.6,
            83.8,
            "CaGasAtmosphere_ExportPhytoLane_ethylene_absorber_Lot068"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_069",
            "apple_scald_guard_foodbankrecovery",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "BasmatiPaddy_CaGasAtmosphere",
            66,
            5,
            1.75,
            95.6,
            "CaGasAtmosphere_FoodBankRecovery_apple_scald_guard_Lot069"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_070",
            "chamber_seal_test_fpoaggregation",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "ExoticBerries_CaGasAtmosphere",
            84,
            1,
            1.9,
            92.8,
            "CaGasAtmosphere_FpoAggregation_chamber_seal_test_Lot070"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_071",
            "oxygen_2pct_setpoint_packhouseline",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "TableGrapes_CaGasAtmosphere",
            112,
            2,
            2.05,
            89.4,
            "CaGasAtmosphere_PackhouseLine_oxygen_2pct_setpoint_Lot071"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_072",
            "co2_scrubber_valve_reefertrunkline",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "HighOilGroundnut_CaGasAtmosphere",
            155,
            3,
            1.0,
            92.8,
            "CaGasAtmosphere_ReeferTrunkLine_co2_scrubber_valve_Lot072"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_073",
            "ethylene_absorber_hyperlocaldarkstore",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "LeafyGreens_CaGasAtmosphere",
            208,
            4,
            1.15,
            88.3,
            "CaGasAtmosphere_HyperlocalDarkStore_ethylene_absorber_Lot073"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_074",
            "apple_scald_guard_horecakitchensupply",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "BasmatiPaddy_CaGasAtmosphere",
            271,
            5,
            1.3,
            83.8,
            "CaGasAtmosphere_HorecaKitchenSupply_apple_scald_guard_Lot074"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_075",
            "chamber_seal_test_mandispotauction",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "ExoticBerries_CaGasAtmosphere",
            84,
            1,
            1.45,
            95.6,
            "CaGasAtmosphere_MandiSpotAuction_chamber_seal_test_Lot075"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_076",
            "oxygen_2pct_setpoint_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "TableGrapes_CaGasAtmosphere",
            45,
            2,
            1.6,
            92.8,
            "CaGasAtmosphere_PulpProcessingDiv_oxygen_2pct_setpoint_Lot076"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_077",
            "co2_scrubber_valve_villagecollection",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "HighOilGroundnut_CaGasAtmosphere",
            73,
            3,
            1.75,
            89.4,
            "CaGasAtmosphere_VillageCollection_co2_scrubber_valve_Lot077"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_078",
            "ethylene_absorber_hydrocoolingbay",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "LeafyGreens_CaGasAtmosphere",
            116,
            4,
            1.9,
            92.8,
            "CaGasAtmosphere_HydroCoolingBay_ethylene_absorber_Lot078"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_079",
            "apple_scald_guard_controlledatmos",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "BasmatiPaddy_CaGasAtmosphere",
            169,
            5,
            2.05,
            88.3,
            "CaGasAtmosphere_ControlledAtmos_apple_scald_guard_Lot079"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_080",
            "chamber_seal_test_citycrossdock",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "ExoticBerries_CaGasAtmosphere",
            232,
            1,
            1.0,
            83.8,
            "CaGasAtmosphere_CityCrossDock_chamber_seal_test_Lot080"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_081",
            "oxygen_2pct_setpoint_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "TableGrapes_CaGasAtmosphere",
            45,
            2,
            1.15,
            95.6,
            "CaGasAtmosphere_KiranaMorningDrop_oxygen_2pct_setpoint_Lot081"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_082",
            "co2_scrubber_valve_directharvestbox",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "HighOilGroundnut_CaGasAtmosphere",
            63,
            3,
            1.3,
            92.8,
            "CaGasAtmosphere_DirectHarvestBox_co2_scrubber_valve_Lot082"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_083",
            "ethylene_absorber_exportphytolane",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "LeafyGreens_CaGasAtmosphere",
            91,
            4,
            1.45,
            89.4,
            "CaGasAtmosphere_ExportPhytoLane_ethylene_absorber_Lot083"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_084",
            "apple_scald_guard_foodbankrecovery",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "BasmatiPaddy_CaGasAtmosphere",
            134,
            5,
            1.6,
            92.8,
            "CaGasAtmosphere_FoodBankRecovery_apple_scald_guard_Lot084"
        ));
        return rows;
    }

    private static List<CaGasAtmosphereControlSpec> loadSettlementStageSpecs() {
        List<CaGasAtmosphereControlSpec> rows = new ArrayList<>(22);
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_085",
            "chamber_seal_test_directharvestbox",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            247,
            1,
            1.75,
            85.0,
            "CaGasAtmosphere_DirectHarvestBox_chamber_seal_test_Lot085"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_086",
            "oxygen_2pct_setpoint_exportphytolane",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            60,
            2,
            1.9,
            96.8,
            "CaGasAtmosphere_ExportPhytoLane_oxygen_2pct_setpoint_Lot086"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_087",
            "co2_scrubber_valve_foodbankrecovery",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            78,
            3,
            2.05,
            94.0,
            "CaGasAtmosphere_FoodBankRecovery_co2_scrubber_valve_Lot087"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_088",
            "ethylene_absorber_fpoaggregation",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            106,
            4,
            1.0,
            90.6,
            "CaGasAtmosphere_FpoAggregation_ethylene_absorber_Lot088"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_089",
            "apple_scald_guard_packhouseline",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            149,
            5,
            1.15,
            86.8,
            "CaGasAtmosphere_PackhouseLine_apple_scald_guard_Lot089"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_090",
            "chamber_seal_test_reefertrunkline",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            202,
            1,
            1.3,
            89.5,
            "CaGasAtmosphere_ReeferTrunkLine_chamber_seal_test_Lot090"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_091",
            "oxygen_2pct_setpoint_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            265,
            2,
            1.45,
            85.0,
            "CaGasAtmosphere_HyperlocalDarkStore_oxygen_2pct_setpoint_Lot091"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_092",
            "co2_scrubber_valve_horecakitchensupply",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            78,
            3,
            1.6,
            96.8,
            "CaGasAtmosphere_HorecaKitchenSupply_co2_scrubber_valve_Lot092"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_093",
            "ethylene_absorber_mandispotauction",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            96,
            4,
            1.75,
            94.0,
            "CaGasAtmosphere_MandiSpotAuction_ethylene_absorber_Lot093"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_094",
            "apple_scald_guard_pulpprocessingdiv",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            124,
            5,
            1.9,
            90.6,
            "CaGasAtmosphere_PulpProcessingDiv_apple_scald_guard_Lot094"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_095",
            "chamber_seal_test_villagecollection",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            110,
            1,
            2.05,
            86.8,
            "CaGasAtmosphere_VillageCollection_chamber_seal_test_Lot095"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_096",
            "oxygen_2pct_setpoint_hydrocoolingbay",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            163,
            2,
            1.0,
            89.5,
            "CaGasAtmosphere_HydroCoolingBay_oxygen_2pct_setpoint_Lot096"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_097",
            "co2_scrubber_valve_controlledatmos",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            226,
            3,
            1.15,
            85.0,
            "CaGasAtmosphere_ControlledAtmos_co2_scrubber_valve_Lot097"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_098",
            "ethylene_absorber_citycrossdock",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            39,
            4,
            1.3,
            96.8,
            "CaGasAtmosphere_CityCrossDock_ethylene_absorber_Lot098"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_099",
            "apple_scald_guard_kiranamorningdrop",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            57,
            5,
            1.45,
            94.0,
            "CaGasAtmosphere_KiranaMorningDrop_apple_scald_guard_Lot099"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_100",
            "chamber_seal_test_directharvestbox",
            "UPI_T1_SETTLE_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            85,
            1,
            1.6,
            90.6,
            "CaGasAtmosphere_DirectHarvestBox_chamber_seal_test_Lot100"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_oxygen_2pct_setpoint_101",
            "oxygen_2pct_setpoint_exportphytolane",
            "IOT_LORA_POLL_CAGASATMOSPHERE",
            "SpiceCardamom_CaGasAtmosphere",
            128,
            2,
            1.75,
            86.8,
            "CaGasAtmosphere_ExportPhytoLane_oxygen_2pct_setpoint_Lot101"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_co2_scrubber_valve_102",
            "co2_scrubber_valve_foodbankrecovery",
            "VRP_MILK_RUN_CAGASATMOSPHERE",
            "CitrusOrchards_CaGasAtmosphere",
            181,
            3,
            1.9,
            89.5,
            "CaGasAtmosphere_FoodBankRecovery_co2_scrubber_valve_Lot102"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_ethylene_absorber_103",
            "ethylene_absorber_fpoaggregation",
            "COA_MRL_ASSAY_CAGASATMOSPHERE",
            "A2DairyColdChain_CaGasAtmosphere",
            244,
            4,
            2.05,
            85.0,
            "CaGasAtmosphere_FpoAggregation_ethylene_absorber_Lot103"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_apple_scald_guard_104",
            "apple_scald_guard_packhouseline",
            "COLD_CHAIN_2_4C_CAGASATMOSPHERE",
            "SolanaceousVeg_CaGasAtmosphere",
            57,
            5,
            1.0,
            96.8,
            "CaGasAtmosphere_PackhouseLine_apple_scald_guard_Lot104"
        ));
        rows.add(new CaGasAtmosphereControlSpec(
            "ac_ca_gas_atmosphere_chamber_seal_test_105",
            "chamber_seal_test_reefertrunkline",
            "FEFO_LOT_LOCK_CAGASATMOSPHERE",
            "DurumWheat_CaGasAtmosphere",
            75,
            1,
            1.15,
            94.0,
            "CaGasAtmosphere_ReeferTrunkLine_chamber_seal_test_Lot105"
        ));
        return rows;
    }

    public double computeCaGasAtmosphereOxygen2pctSetpointYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CaGasAtmosphere.oxygen_2pct_setpoint");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCaGasAtmosphereCo2ScrubberValveYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CaGasAtmosphere.co2_scrubber_valve");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCaGasAtmosphereEthyleneAbsorberYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CaGasAtmosphere.ethylene_absorber");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCaGasAtmosphereAppleScaldGuardYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CaGasAtmosphere.apple_scald_guard");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCaGasAtmosphereChamberSealTestYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CaGasAtmosphere.chamber_seal_test");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
