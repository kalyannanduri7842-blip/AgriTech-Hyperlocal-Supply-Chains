package com.agriconnect.supplychain.hyperlocalrouting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LastmileEvTrikeChainEngine {

    public record LastmileEvTrikeControlSpec(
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

    public record LastmileEvTrikeComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<LastmileEvTrikeControlSpec> exceptionsFound
    ) {}

    private final Map<String, LastmileEvTrikeControlSpec> specLedger = new LinkedHashMap<>();

    public LastmileEvTrikeChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<LastmileEvTrikeControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public LastmileEvTrikeComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<LastmileEvTrikeControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new LastmileEvTrikeComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<LastmileEvTrikeControlSpec> loadHarvestStageSpecs() {
        List<LastmileEvTrikeControlSpec> rows = new ArrayList<>(22);
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_001",
            "battery_range_45km_fpoaggregation",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            48,
            2,
            1.15,
            96.4,
            "LastmileEvTrike_FpoAggregation_battery_range_45km_Lot001"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_002",
            "insulated_cargo_12_packhouseline",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            76,
            3,
            1.3,
            93.0,
            "LastmileEvTrike_PackhouseLine_insulated_cargo_12_Lot002"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_003",
            "rain_surge_eta_reefertrunkline",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            119,
            4,
            1.45,
            89.2,
            "LastmileEvTrike_ReeferTrunkLine_rain_surge_eta_Lot003"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_004",
            "doorstep_otp_pin_hyperlocaldarkstore",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            172,
            5,
            1.6,
            84.7,
            "LastmileEvTrike_HyperlocalDarkStore_doorstep_otp_pin_Lot004"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_005",
            "crate_swap_return_horecakitchensupply",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            235,
            1,
            1.75,
            80.2,
            "LastmileEvTrike_HorecaKitchenSupply_crate_swap_return_Lot005"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_006",
            "battery_range_45km_mandispotauction",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            48,
            2,
            1.9,
            97.0,
            "LastmileEvTrike_MandiSpotAuction_battery_range_45km_Lot006"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_007",
            "insulated_cargo_12_pulpprocessingdiv",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            66,
            3,
            2.05,
            96.4,
            "LastmileEvTrike_PulpProcessingDiv_insulated_cargo_12_Lot007"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_008",
            "rain_surge_eta_villagecollection",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            94,
            4,
            1.0,
            93.0,
            "LastmileEvTrike_VillageCollection_rain_surge_eta_Lot008"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_009",
            "doorstep_otp_pin_hydrocoolingbay",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            137,
            5,
            1.15,
            89.2,
            "LastmileEvTrike_HydroCoolingBay_doorstep_otp_pin_Lot009"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_010",
            "crate_swap_return_controlledatmos",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            190,
            1,
            1.3,
            84.7,
            "LastmileEvTrike_ControlledAtmos_crate_swap_return_Lot010"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_011",
            "battery_range_45km_citycrossdock",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            253,
            2,
            1.45,
            80.2,
            "LastmileEvTrike_CityCrossDock_battery_range_45km_Lot011"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_012",
            "insulated_cargo_12_kiranamorningdrop",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            66,
            3,
            1.6,
            97.0,
            "LastmileEvTrike_KiranaMorningDrop_insulated_cargo_12_Lot012"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_013",
            "rain_surge_eta_directharvestbox",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            84,
            4,
            1.75,
            96.4,
            "LastmileEvTrike_DirectHarvestBox_rain_surge_eta_Lot013"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_014",
            "doorstep_otp_pin_exportphytolane",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            112,
            5,
            1.9,
            93.0,
            "LastmileEvTrike_ExportPhytoLane_doorstep_otp_pin_Lot014"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_015",
            "crate_swap_return_foodbankrecovery",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            155,
            1,
            2.05,
            89.2,
            "LastmileEvTrike_FoodBankRecovery_crate_swap_return_Lot015"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_016",
            "battery_range_45km_fpoaggregation",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            208,
            2,
            1.0,
            84.7,
            "LastmileEvTrike_FpoAggregation_battery_range_45km_Lot016"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_017",
            "insulated_cargo_12_packhouseline",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            271,
            3,
            1.15,
            80.2,
            "LastmileEvTrike_PackhouseLine_insulated_cargo_12_Lot017"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_018",
            "rain_surge_eta_reefertrunkline",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            84,
            4,
            1.3,
            97.0,
            "LastmileEvTrike_ReeferTrunkLine_rain_surge_eta_Lot018"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_019",
            "doorstep_otp_pin_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            45,
            5,
            1.45,
            96.4,
            "LastmileEvTrike_HyperlocalDarkStore_doorstep_otp_pin_Lot019"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_020",
            "crate_swap_return_horecakitchensupply",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            73,
            1,
            1.6,
            93.0,
            "LastmileEvTrike_HorecaKitchenSupply_crate_swap_return_Lot020"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_021",
            "battery_range_45km_mandispotauction",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            116,
            2,
            1.75,
            89.2,
            "LastmileEvTrike_MandiSpotAuction_battery_range_45km_Lot021"
        ));
        return rows;
    }

    private static List<LastmileEvTrikeControlSpec> loadSortingStageSpecs() {
        List<LastmileEvTrikeControlSpec> rows = new ArrayList<>(22);
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_022",
            "insulated_cargo_12_hyperlocaldarkstore",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "TableGrapes_LastmileEvTrike",
            229,
            3,
            1.9,
            81.4,
            "LastmileEvTrike_HyperlocalDarkStore_insulated_cargo_12_Lot022"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_023",
            "rain_surge_eta_horecakitchensupply",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "HighOilGroundnut_LastmileEvTrike",
            42,
            4,
            2.05,
            93.2,
            "LastmileEvTrike_HorecaKitchenSupply_rain_surge_eta_Lot023"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_024",
            "doorstep_otp_pin_mandispotauction",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "LeafyGreens_LastmileEvTrike",
            60,
            5,
            1.0,
            97.0,
            "LastmileEvTrike_MandiSpotAuction_doorstep_otp_pin_Lot024"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_025",
            "crate_swap_return_pulpprocessingdiv",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "BasmatiPaddy_LastmileEvTrike",
            88,
            1,
            1.15,
            94.2,
            "LastmileEvTrike_PulpProcessingDiv_crate_swap_return_Lot025"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_026",
            "battery_range_45km_villagecollection",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "ExoticBerries_LastmileEvTrike",
            131,
            2,
            1.3,
            90.4,
            "LastmileEvTrike_VillageCollection_battery_range_45km_Lot026"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_027",
            "insulated_cargo_12_hydrocoolingbay",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "TableGrapes_LastmileEvTrike",
            184,
            3,
            1.45,
            85.9,
            "LastmileEvTrike_HydroCoolingBay_insulated_cargo_12_Lot027"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_028",
            "rain_surge_eta_controlledatmos",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "HighOilGroundnut_LastmileEvTrike",
            247,
            4,
            1.6,
            81.4,
            "LastmileEvTrike_ControlledAtmos_rain_surge_eta_Lot028"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_029",
            "doorstep_otp_pin_citycrossdock",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "LeafyGreens_LastmileEvTrike",
            60,
            5,
            1.75,
            93.2,
            "LastmileEvTrike_CityCrossDock_doorstep_otp_pin_Lot029"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_030",
            "crate_swap_return_kiranamorningdrop",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "BasmatiPaddy_LastmileEvTrike",
            78,
            1,
            1.9,
            97.0,
            "LastmileEvTrike_KiranaMorningDrop_crate_swap_return_Lot030"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_031",
            "battery_range_45km_directharvestbox",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "ExoticBerries_LastmileEvTrike",
            106,
            2,
            2.05,
            94.2,
            "LastmileEvTrike_DirectHarvestBox_battery_range_45km_Lot031"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_032",
            "insulated_cargo_12_exportphytolane",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "TableGrapes_LastmileEvTrike",
            149,
            3,
            1.0,
            90.4,
            "LastmileEvTrike_ExportPhytoLane_insulated_cargo_12_Lot032"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_033",
            "rain_surge_eta_foodbankrecovery",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "HighOilGroundnut_LastmileEvTrike",
            202,
            4,
            1.15,
            85.9,
            "LastmileEvTrike_FoodBankRecovery_rain_surge_eta_Lot033"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_034",
            "doorstep_otp_pin_fpoaggregation",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "LeafyGreens_LastmileEvTrike",
            265,
            5,
            1.3,
            81.4,
            "LastmileEvTrike_FpoAggregation_doorstep_otp_pin_Lot034"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_035",
            "crate_swap_return_packhouseline",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "BasmatiPaddy_LastmileEvTrike",
            78,
            1,
            1.45,
            93.2,
            "LastmileEvTrike_PackhouseLine_crate_swap_return_Lot035"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_036",
            "battery_range_45km_reefertrunkline",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "ExoticBerries_LastmileEvTrike",
            96,
            2,
            1.6,
            97.0,
            "LastmileEvTrike_ReeferTrunkLine_battery_range_45km_Lot036"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_037",
            "insulated_cargo_12_hyperlocaldarkstore",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "TableGrapes_LastmileEvTrike",
            124,
            3,
            1.75,
            94.2,
            "LastmileEvTrike_HyperlocalDarkStore_insulated_cargo_12_Lot037"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_038",
            "rain_surge_eta_horecakitchensupply",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "HighOilGroundnut_LastmileEvTrike",
            110,
            4,
            1.9,
            90.4,
            "LastmileEvTrike_HorecaKitchenSupply_rain_surge_eta_Lot038"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_039",
            "doorstep_otp_pin_mandispotauction",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "LeafyGreens_LastmileEvTrike",
            163,
            5,
            2.05,
            85.9,
            "LastmileEvTrike_MandiSpotAuction_doorstep_otp_pin_Lot039"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_040",
            "crate_swap_return_pulpprocessingdiv",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "BasmatiPaddy_LastmileEvTrike",
            226,
            1,
            1.0,
            81.4,
            "LastmileEvTrike_PulpProcessingDiv_crate_swap_return_Lot040"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_041",
            "battery_range_45km_villagecollection",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "ExoticBerries_LastmileEvTrike",
            39,
            2,
            1.15,
            93.2,
            "LastmileEvTrike_VillageCollection_battery_range_45km_Lot041"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_042",
            "insulated_cargo_12_hydrocoolingbay",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "TableGrapes_LastmileEvTrike",
            57,
            3,
            1.3,
            97.0,
            "LastmileEvTrike_HydroCoolingBay_insulated_cargo_12_Lot042"
        ));
        return rows;
    }

    private static List<LastmileEvTrikeControlSpec> loadColdTransitStageSpecs() {
        List<LastmileEvTrikeControlSpec> rows = new ArrayList<>(22);
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_043",
            "rain_surge_eta_pulpprocessingdiv",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            125,
            4,
            1.45,
            91.6,
            "LastmileEvTrike_PulpProcessingDiv_rain_surge_eta_Lot043"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_044",
            "doorstep_otp_pin_villagecollection",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            178,
            5,
            1.6,
            87.1,
            "LastmileEvTrike_VillageCollection_doorstep_otp_pin_Lot044"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_045",
            "crate_swap_return_hydrocoolingbay",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            241,
            1,
            1.75,
            82.6,
            "LastmileEvTrike_HydroCoolingBay_crate_swap_return_Lot045"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_046",
            "battery_range_45km_controlledatmos",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            54,
            2,
            1.9,
            94.4,
            "LastmileEvTrike_ControlledAtmos_battery_range_45km_Lot046"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_047",
            "insulated_cargo_12_citycrossdock",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            72,
            3,
            2.05,
            91.6,
            "LastmileEvTrike_CityCrossDock_insulated_cargo_12_Lot047"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_048",
            "rain_surge_eta_kiranamorningdrop",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            100,
            4,
            1.0,
            95.4,
            "LastmileEvTrike_KiranaMorningDrop_rain_surge_eta_Lot048"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_049",
            "doorstep_otp_pin_directharvestbox",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            143,
            5,
            1.15,
            91.6,
            "LastmileEvTrike_DirectHarvestBox_doorstep_otp_pin_Lot049"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_050",
            "crate_swap_return_exportphytolane",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            196,
            1,
            1.3,
            87.1,
            "LastmileEvTrike_ExportPhytoLane_crate_swap_return_Lot050"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_051",
            "battery_range_45km_foodbankrecovery",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            259,
            2,
            1.45,
            82.6,
            "LastmileEvTrike_FoodBankRecovery_battery_range_45km_Lot051"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_052",
            "insulated_cargo_12_fpoaggregation",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            72,
            3,
            1.6,
            94.4,
            "LastmileEvTrike_FpoAggregation_insulated_cargo_12_Lot052"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_053",
            "rain_surge_eta_packhouseline",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            90,
            4,
            1.75,
            91.6,
            "LastmileEvTrike_PackhouseLine_rain_surge_eta_Lot053"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_054",
            "doorstep_otp_pin_reefertrunkline",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            118,
            5,
            1.9,
            95.4,
            "LastmileEvTrike_ReeferTrunkLine_doorstep_otp_pin_Lot054"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_055",
            "crate_swap_return_hyperlocaldarkstore",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            161,
            1,
            2.05,
            91.6,
            "LastmileEvTrike_HyperlocalDarkStore_crate_swap_return_Lot055"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_056",
            "battery_range_45km_horecakitchensupply",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            214,
            2,
            1.0,
            87.1,
            "LastmileEvTrike_HorecaKitchenSupply_battery_range_45km_Lot056"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_057",
            "insulated_cargo_12_mandispotauction",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            220,
            3,
            1.15,
            82.6,
            "LastmileEvTrike_MandiSpotAuction_insulated_cargo_12_Lot057"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_058",
            "rain_surge_eta_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            33,
            4,
            1.3,
            94.4,
            "LastmileEvTrike_PulpProcessingDiv_rain_surge_eta_Lot058"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_059",
            "doorstep_otp_pin_villagecollection",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            51,
            5,
            1.45,
            91.6,
            "LastmileEvTrike_VillageCollection_doorstep_otp_pin_Lot059"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_060",
            "crate_swap_return_hydrocoolingbay",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            79,
            1,
            1.6,
            95.4,
            "LastmileEvTrike_HydroCoolingBay_crate_swap_return_Lot060"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_061",
            "battery_range_45km_controlledatmos",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            122,
            2,
            1.75,
            91.6,
            "LastmileEvTrike_ControlledAtmos_battery_range_45km_Lot061"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_062",
            "insulated_cargo_12_citycrossdock",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            175,
            3,
            1.9,
            87.1,
            "LastmileEvTrike_CityCrossDock_insulated_cargo_12_Lot062"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_063",
            "rain_surge_eta_kiranamorningdrop",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            238,
            4,
            2.05,
            82.6,
            "LastmileEvTrike_KiranaMorningDrop_rain_surge_eta_Lot063"
        ));
        return rows;
    }

    private static List<LastmileEvTrikeControlSpec> loadDarkStoreStageSpecs() {
        List<LastmileEvTrikeControlSpec> rows = new ArrayList<>(22);
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_064",
            "doorstep_otp_pin_controlledatmos",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "BasmatiPaddy_LastmileEvTrike",
            66,
            5,
            1.0,
            92.8,
            "LastmileEvTrike_ControlledAtmos_doorstep_otp_pin_Lot064"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_065",
            "crate_swap_return_citycrossdock",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "ExoticBerries_LastmileEvTrike",
            94,
            1,
            1.15,
            89.4,
            "LastmileEvTrike_CityCrossDock_crate_swap_return_Lot065"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_066",
            "battery_range_45km_kiranamorningdrop",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "TableGrapes_LastmileEvTrike",
            137,
            2,
            1.3,
            92.8,
            "LastmileEvTrike_KiranaMorningDrop_battery_range_45km_Lot066"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_067",
            "insulated_cargo_12_directharvestbox",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "HighOilGroundnut_LastmileEvTrike",
            190,
            3,
            1.45,
            88.3,
            "LastmileEvTrike_DirectHarvestBox_insulated_cargo_12_Lot067"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_068",
            "rain_surge_eta_exportphytolane",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "LeafyGreens_LastmileEvTrike",
            253,
            4,
            1.6,
            83.8,
            "LastmileEvTrike_ExportPhytoLane_rain_surge_eta_Lot068"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_069",
            "doorstep_otp_pin_foodbankrecovery",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "BasmatiPaddy_LastmileEvTrike",
            66,
            5,
            1.75,
            95.6,
            "LastmileEvTrike_FoodBankRecovery_doorstep_otp_pin_Lot069"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_070",
            "crate_swap_return_fpoaggregation",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "ExoticBerries_LastmileEvTrike",
            84,
            1,
            1.9,
            92.8,
            "LastmileEvTrike_FpoAggregation_crate_swap_return_Lot070"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_071",
            "battery_range_45km_packhouseline",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "TableGrapes_LastmileEvTrike",
            112,
            2,
            2.05,
            89.4,
            "LastmileEvTrike_PackhouseLine_battery_range_45km_Lot071"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_072",
            "insulated_cargo_12_reefertrunkline",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "HighOilGroundnut_LastmileEvTrike",
            155,
            3,
            1.0,
            92.8,
            "LastmileEvTrike_ReeferTrunkLine_insulated_cargo_12_Lot072"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_073",
            "rain_surge_eta_hyperlocaldarkstore",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "LeafyGreens_LastmileEvTrike",
            208,
            4,
            1.15,
            88.3,
            "LastmileEvTrike_HyperlocalDarkStore_rain_surge_eta_Lot073"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_074",
            "doorstep_otp_pin_horecakitchensupply",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "BasmatiPaddy_LastmileEvTrike",
            271,
            5,
            1.3,
            83.8,
            "LastmileEvTrike_HorecaKitchenSupply_doorstep_otp_pin_Lot074"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_075",
            "crate_swap_return_mandispotauction",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "ExoticBerries_LastmileEvTrike",
            84,
            1,
            1.45,
            95.6,
            "LastmileEvTrike_MandiSpotAuction_crate_swap_return_Lot075"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_076",
            "battery_range_45km_pulpprocessingdiv",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "TableGrapes_LastmileEvTrike",
            45,
            2,
            1.6,
            92.8,
            "LastmileEvTrike_PulpProcessingDiv_battery_range_45km_Lot076"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_077",
            "insulated_cargo_12_villagecollection",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "HighOilGroundnut_LastmileEvTrike",
            73,
            3,
            1.75,
            89.4,
            "LastmileEvTrike_VillageCollection_insulated_cargo_12_Lot077"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_078",
            "rain_surge_eta_hydrocoolingbay",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "LeafyGreens_LastmileEvTrike",
            116,
            4,
            1.9,
            92.8,
            "LastmileEvTrike_HydroCoolingBay_rain_surge_eta_Lot078"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_079",
            "doorstep_otp_pin_controlledatmos",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "BasmatiPaddy_LastmileEvTrike",
            169,
            5,
            2.05,
            88.3,
            "LastmileEvTrike_ControlledAtmos_doorstep_otp_pin_Lot079"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_080",
            "crate_swap_return_citycrossdock",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "ExoticBerries_LastmileEvTrike",
            232,
            1,
            1.0,
            83.8,
            "LastmileEvTrike_CityCrossDock_crate_swap_return_Lot080"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_081",
            "battery_range_45km_kiranamorningdrop",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "TableGrapes_LastmileEvTrike",
            45,
            2,
            1.15,
            95.6,
            "LastmileEvTrike_KiranaMorningDrop_battery_range_45km_Lot081"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_082",
            "insulated_cargo_12_directharvestbox",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "HighOilGroundnut_LastmileEvTrike",
            63,
            3,
            1.3,
            92.8,
            "LastmileEvTrike_DirectHarvestBox_insulated_cargo_12_Lot082"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_083",
            "rain_surge_eta_exportphytolane",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "LeafyGreens_LastmileEvTrike",
            91,
            4,
            1.45,
            89.4,
            "LastmileEvTrike_ExportPhytoLane_rain_surge_eta_Lot083"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_084",
            "doorstep_otp_pin_foodbankrecovery",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "BasmatiPaddy_LastmileEvTrike",
            134,
            5,
            1.6,
            92.8,
            "LastmileEvTrike_FoodBankRecovery_doorstep_otp_pin_Lot084"
        ));
        return rows;
    }

    private static List<LastmileEvTrikeControlSpec> loadSettlementStageSpecs() {
        List<LastmileEvTrikeControlSpec> rows = new ArrayList<>(22);
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_085",
            "crate_swap_return_directharvestbox",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            247,
            1,
            1.75,
            85.0,
            "LastmileEvTrike_DirectHarvestBox_crate_swap_return_Lot085"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_086",
            "battery_range_45km_exportphytolane",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            60,
            2,
            1.9,
            96.8,
            "LastmileEvTrike_ExportPhytoLane_battery_range_45km_Lot086"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_087",
            "insulated_cargo_12_foodbankrecovery",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            78,
            3,
            2.05,
            94.0,
            "LastmileEvTrike_FoodBankRecovery_insulated_cargo_12_Lot087"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_088",
            "rain_surge_eta_fpoaggregation",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            106,
            4,
            1.0,
            90.6,
            "LastmileEvTrike_FpoAggregation_rain_surge_eta_Lot088"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_089",
            "doorstep_otp_pin_packhouseline",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            149,
            5,
            1.15,
            86.8,
            "LastmileEvTrike_PackhouseLine_doorstep_otp_pin_Lot089"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_090",
            "crate_swap_return_reefertrunkline",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            202,
            1,
            1.3,
            89.5,
            "LastmileEvTrike_ReeferTrunkLine_crate_swap_return_Lot090"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_091",
            "battery_range_45km_hyperlocaldarkstore",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            265,
            2,
            1.45,
            85.0,
            "LastmileEvTrike_HyperlocalDarkStore_battery_range_45km_Lot091"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_092",
            "insulated_cargo_12_horecakitchensupply",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            78,
            3,
            1.6,
            96.8,
            "LastmileEvTrike_HorecaKitchenSupply_insulated_cargo_12_Lot092"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_093",
            "rain_surge_eta_mandispotauction",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            96,
            4,
            1.75,
            94.0,
            "LastmileEvTrike_MandiSpotAuction_rain_surge_eta_Lot093"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_094",
            "doorstep_otp_pin_pulpprocessingdiv",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            124,
            5,
            1.9,
            90.6,
            "LastmileEvTrike_PulpProcessingDiv_doorstep_otp_pin_Lot094"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_095",
            "crate_swap_return_villagecollection",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            110,
            1,
            2.05,
            86.8,
            "LastmileEvTrike_VillageCollection_crate_swap_return_Lot095"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_096",
            "battery_range_45km_hydrocoolingbay",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            163,
            2,
            1.0,
            89.5,
            "LastmileEvTrike_HydroCoolingBay_battery_range_45km_Lot096"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_097",
            "insulated_cargo_12_controlledatmos",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            226,
            3,
            1.15,
            85.0,
            "LastmileEvTrike_ControlledAtmos_insulated_cargo_12_Lot097"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_098",
            "rain_surge_eta_citycrossdock",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            39,
            4,
            1.3,
            96.8,
            "LastmileEvTrike_CityCrossDock_rain_surge_eta_Lot098"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_099",
            "doorstep_otp_pin_kiranamorningdrop",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            57,
            5,
            1.45,
            94.0,
            "LastmileEvTrike_KiranaMorningDrop_doorstep_otp_pin_Lot099"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_100",
            "crate_swap_return_directharvestbox",
            "UPI_T1_SETTLE_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            85,
            1,
            1.6,
            90.6,
            "LastmileEvTrike_DirectHarvestBox_crate_swap_return_Lot100"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_battery_range_45km_101",
            "battery_range_45km_exportphytolane",
            "IOT_LORA_POLL_LASTMILEEVTRIKE",
            "SpiceCardamom_LastmileEvTrike",
            128,
            2,
            1.75,
            86.8,
            "LastmileEvTrike_ExportPhytoLane_battery_range_45km_Lot101"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_insulated_cargo_12_102",
            "insulated_cargo_12_foodbankrecovery",
            "VRP_MILK_RUN_LASTMILEEVTRIKE",
            "CitrusOrchards_LastmileEvTrike",
            181,
            3,
            1.9,
            89.5,
            "LastmileEvTrike_FoodBankRecovery_insulated_cargo_12_Lot102"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_rain_surge_eta_103",
            "rain_surge_eta_fpoaggregation",
            "COA_MRL_ASSAY_LASTMILEEVTRIKE",
            "A2DairyColdChain_LastmileEvTrike",
            244,
            4,
            2.05,
            85.0,
            "LastmileEvTrike_FpoAggregation_rain_surge_eta_Lot103"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_doorstep_otp_pin_104",
            "doorstep_otp_pin_packhouseline",
            "COLD_CHAIN_2_4C_LASTMILEEVTRIKE",
            "SolanaceousVeg_LastmileEvTrike",
            57,
            5,
            1.0,
            96.8,
            "LastmileEvTrike_PackhouseLine_doorstep_otp_pin_Lot104"
        ));
        rows.add(new LastmileEvTrikeControlSpec(
            "ac_lastmile_ev_trike_crate_swap_return_105",
            "crate_swap_return_reefertrunkline",
            "FEFO_LOT_LOCK_LASTMILEEVTRIKE",
            "DurumWheat_LastmileEvTrike",
            75,
            1,
            1.15,
            94.0,
            "LastmileEvTrike_ReeferTrunkLine_crate_swap_return_Lot105"
        ));
        return rows;
    }

    public double computeLastmileEvTrikeBatteryRange45kmYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LastmileEvTrike.battery_range_45km");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLastmileEvTrikeInsulatedCargo12YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LastmileEvTrike.insulated_cargo_12");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLastmileEvTrikeRainSurgeEtaYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LastmileEvTrike.rain_surge_eta");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLastmileEvTrikeDoorstepOtpPinYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LastmileEvTrike.doorstep_otp_pin");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLastmileEvTrikeCrateSwapReturnYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LastmileEvTrike.crate_swap_return");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
