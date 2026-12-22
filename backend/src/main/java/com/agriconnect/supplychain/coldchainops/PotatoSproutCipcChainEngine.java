package com.agriconnect.supplychain.coldchainops;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PotatoSproutCipcChainEngine {

    public record PotatoSproutCipcControlSpec(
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

    public record PotatoSproutCipcComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<PotatoSproutCipcControlSpec> exceptionsFound
    ) {}

    private final Map<String, PotatoSproutCipcControlSpec> specLedger = new LinkedHashMap<>();

    public PotatoSproutCipcChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<PotatoSproutCipcControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public PotatoSproutCipcComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<PotatoSproutCipcControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new PotatoSproutCipcComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<PotatoSproutCipcControlSpec> loadHarvestStageSpecs() {
        List<PotatoSproutCipcControlSpec> rows = new ArrayList<>(22);
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_001",
            "curing_15c_10d_fpoaggregation",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            48,
            2,
            1.15,
            96.4,
            "PotatoSproutCipc_FpoAggregation_curing_15c_10d_Lot001"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_002",
            "thermal_fog_seal_packhouseline",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            76,
            3,
            1.3,
            93.0,
            "PotatoSproutCipc_PackhouseLine_thermal_fog_seal_Lot002"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_003",
            "reducing_sugar_pct_reefertrunkline",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            119,
            4,
            1.45,
            89.2,
            "PotatoSproutCipc_ReeferTrunkLine_reducing_sugar_pct_Lot003"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_004",
            "co2_flush_vent_hyperlocaldarkstore",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            172,
            5,
            1.6,
            84.7,
            "PotatoSproutCipc_HyperlocalDarkStore_co2_flush_vent_Lot004"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_005",
            "chip_fry_color_horecakitchensupply",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            235,
            1,
            1.75,
            80.2,
            "PotatoSproutCipc_HorecaKitchenSupply_chip_fry_color_Lot005"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_006",
            "curing_15c_10d_mandispotauction",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            48,
            2,
            1.9,
            97.0,
            "PotatoSproutCipc_MandiSpotAuction_curing_15c_10d_Lot006"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_007",
            "thermal_fog_seal_pulpprocessingdiv",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            66,
            3,
            2.05,
            96.4,
            "PotatoSproutCipc_PulpProcessingDiv_thermal_fog_seal_Lot007"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_008",
            "reducing_sugar_pct_villagecollection",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            94,
            4,
            1.0,
            93.0,
            "PotatoSproutCipc_VillageCollection_reducing_sugar_pct_Lot008"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_009",
            "co2_flush_vent_hydrocoolingbay",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            137,
            5,
            1.15,
            89.2,
            "PotatoSproutCipc_HydroCoolingBay_co2_flush_vent_Lot009"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_010",
            "chip_fry_color_controlledatmos",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            190,
            1,
            1.3,
            84.7,
            "PotatoSproutCipc_ControlledAtmos_chip_fry_color_Lot010"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_011",
            "curing_15c_10d_citycrossdock",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            253,
            2,
            1.45,
            80.2,
            "PotatoSproutCipc_CityCrossDock_curing_15c_10d_Lot011"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_012",
            "thermal_fog_seal_kiranamorningdrop",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            66,
            3,
            1.6,
            97.0,
            "PotatoSproutCipc_KiranaMorningDrop_thermal_fog_seal_Lot012"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_013",
            "reducing_sugar_pct_directharvestbox",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            84,
            4,
            1.75,
            96.4,
            "PotatoSproutCipc_DirectHarvestBox_reducing_sugar_pct_Lot013"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_014",
            "co2_flush_vent_exportphytolane",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            112,
            5,
            1.9,
            93.0,
            "PotatoSproutCipc_ExportPhytoLane_co2_flush_vent_Lot014"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_015",
            "chip_fry_color_foodbankrecovery",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            155,
            1,
            2.05,
            89.2,
            "PotatoSproutCipc_FoodBankRecovery_chip_fry_color_Lot015"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_016",
            "curing_15c_10d_fpoaggregation",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            208,
            2,
            1.0,
            84.7,
            "PotatoSproutCipc_FpoAggregation_curing_15c_10d_Lot016"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_017",
            "thermal_fog_seal_packhouseline",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            271,
            3,
            1.15,
            80.2,
            "PotatoSproutCipc_PackhouseLine_thermal_fog_seal_Lot017"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_018",
            "reducing_sugar_pct_reefertrunkline",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            84,
            4,
            1.3,
            97.0,
            "PotatoSproutCipc_ReeferTrunkLine_reducing_sugar_pct_Lot018"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_019",
            "co2_flush_vent_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            45,
            5,
            1.45,
            96.4,
            "PotatoSproutCipc_HyperlocalDarkStore_co2_flush_vent_Lot019"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_020",
            "chip_fry_color_horecakitchensupply",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            73,
            1,
            1.6,
            93.0,
            "PotatoSproutCipc_HorecaKitchenSupply_chip_fry_color_Lot020"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_021",
            "curing_15c_10d_mandispotauction",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            116,
            2,
            1.75,
            89.2,
            "PotatoSproutCipc_MandiSpotAuction_curing_15c_10d_Lot021"
        ));
        return rows;
    }

    private static List<PotatoSproutCipcControlSpec> loadSortingStageSpecs() {
        List<PotatoSproutCipcControlSpec> rows = new ArrayList<>(22);
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_022",
            "thermal_fog_seal_hyperlocaldarkstore",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "TableGrapes_PotatoSproutCipc",
            229,
            3,
            1.9,
            81.4,
            "PotatoSproutCipc_HyperlocalDarkStore_thermal_fog_seal_Lot022"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_023",
            "reducing_sugar_pct_horecakitchensupply",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "HighOilGroundnut_PotatoSproutCipc",
            42,
            4,
            2.05,
            93.2,
            "PotatoSproutCipc_HorecaKitchenSupply_reducing_sugar_pct_Lot023"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_024",
            "co2_flush_vent_mandispotauction",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "LeafyGreens_PotatoSproutCipc",
            60,
            5,
            1.0,
            97.0,
            "PotatoSproutCipc_MandiSpotAuction_co2_flush_vent_Lot024"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_025",
            "chip_fry_color_pulpprocessingdiv",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "BasmatiPaddy_PotatoSproutCipc",
            88,
            1,
            1.15,
            94.2,
            "PotatoSproutCipc_PulpProcessingDiv_chip_fry_color_Lot025"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_026",
            "curing_15c_10d_villagecollection",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "ExoticBerries_PotatoSproutCipc",
            131,
            2,
            1.3,
            90.4,
            "PotatoSproutCipc_VillageCollection_curing_15c_10d_Lot026"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_027",
            "thermal_fog_seal_hydrocoolingbay",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "TableGrapes_PotatoSproutCipc",
            184,
            3,
            1.45,
            85.9,
            "PotatoSproutCipc_HydroCoolingBay_thermal_fog_seal_Lot027"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_028",
            "reducing_sugar_pct_controlledatmos",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "HighOilGroundnut_PotatoSproutCipc",
            247,
            4,
            1.6,
            81.4,
            "PotatoSproutCipc_ControlledAtmos_reducing_sugar_pct_Lot028"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_029",
            "co2_flush_vent_citycrossdock",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "LeafyGreens_PotatoSproutCipc",
            60,
            5,
            1.75,
            93.2,
            "PotatoSproutCipc_CityCrossDock_co2_flush_vent_Lot029"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_030",
            "chip_fry_color_kiranamorningdrop",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "BasmatiPaddy_PotatoSproutCipc",
            78,
            1,
            1.9,
            97.0,
            "PotatoSproutCipc_KiranaMorningDrop_chip_fry_color_Lot030"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_031",
            "curing_15c_10d_directharvestbox",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "ExoticBerries_PotatoSproutCipc",
            106,
            2,
            2.05,
            94.2,
            "PotatoSproutCipc_DirectHarvestBox_curing_15c_10d_Lot031"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_032",
            "thermal_fog_seal_exportphytolane",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "TableGrapes_PotatoSproutCipc",
            149,
            3,
            1.0,
            90.4,
            "PotatoSproutCipc_ExportPhytoLane_thermal_fog_seal_Lot032"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_033",
            "reducing_sugar_pct_foodbankrecovery",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "HighOilGroundnut_PotatoSproutCipc",
            202,
            4,
            1.15,
            85.9,
            "PotatoSproutCipc_FoodBankRecovery_reducing_sugar_pct_Lot033"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_034",
            "co2_flush_vent_fpoaggregation",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "LeafyGreens_PotatoSproutCipc",
            265,
            5,
            1.3,
            81.4,
            "PotatoSproutCipc_FpoAggregation_co2_flush_vent_Lot034"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_035",
            "chip_fry_color_packhouseline",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "BasmatiPaddy_PotatoSproutCipc",
            78,
            1,
            1.45,
            93.2,
            "PotatoSproutCipc_PackhouseLine_chip_fry_color_Lot035"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_036",
            "curing_15c_10d_reefertrunkline",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "ExoticBerries_PotatoSproutCipc",
            96,
            2,
            1.6,
            97.0,
            "PotatoSproutCipc_ReeferTrunkLine_curing_15c_10d_Lot036"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_037",
            "thermal_fog_seal_hyperlocaldarkstore",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "TableGrapes_PotatoSproutCipc",
            124,
            3,
            1.75,
            94.2,
            "PotatoSproutCipc_HyperlocalDarkStore_thermal_fog_seal_Lot037"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_038",
            "reducing_sugar_pct_horecakitchensupply",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "HighOilGroundnut_PotatoSproutCipc",
            110,
            4,
            1.9,
            90.4,
            "PotatoSproutCipc_HorecaKitchenSupply_reducing_sugar_pct_Lot038"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_039",
            "co2_flush_vent_mandispotauction",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "LeafyGreens_PotatoSproutCipc",
            163,
            5,
            2.05,
            85.9,
            "PotatoSproutCipc_MandiSpotAuction_co2_flush_vent_Lot039"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_040",
            "chip_fry_color_pulpprocessingdiv",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "BasmatiPaddy_PotatoSproutCipc",
            226,
            1,
            1.0,
            81.4,
            "PotatoSproutCipc_PulpProcessingDiv_chip_fry_color_Lot040"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_041",
            "curing_15c_10d_villagecollection",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "ExoticBerries_PotatoSproutCipc",
            39,
            2,
            1.15,
            93.2,
            "PotatoSproutCipc_VillageCollection_curing_15c_10d_Lot041"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_042",
            "thermal_fog_seal_hydrocoolingbay",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "TableGrapes_PotatoSproutCipc",
            57,
            3,
            1.3,
            97.0,
            "PotatoSproutCipc_HydroCoolingBay_thermal_fog_seal_Lot042"
        ));
        return rows;
    }

    private static List<PotatoSproutCipcControlSpec> loadColdTransitStageSpecs() {
        List<PotatoSproutCipcControlSpec> rows = new ArrayList<>(22);
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_043",
            "reducing_sugar_pct_pulpprocessingdiv",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            125,
            4,
            1.45,
            91.6,
            "PotatoSproutCipc_PulpProcessingDiv_reducing_sugar_pct_Lot043"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_044",
            "co2_flush_vent_villagecollection",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            178,
            5,
            1.6,
            87.1,
            "PotatoSproutCipc_VillageCollection_co2_flush_vent_Lot044"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_045",
            "chip_fry_color_hydrocoolingbay",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            241,
            1,
            1.75,
            82.6,
            "PotatoSproutCipc_HydroCoolingBay_chip_fry_color_Lot045"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_046",
            "curing_15c_10d_controlledatmos",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            54,
            2,
            1.9,
            94.4,
            "PotatoSproutCipc_ControlledAtmos_curing_15c_10d_Lot046"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_047",
            "thermal_fog_seal_citycrossdock",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            72,
            3,
            2.05,
            91.6,
            "PotatoSproutCipc_CityCrossDock_thermal_fog_seal_Lot047"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_048",
            "reducing_sugar_pct_kiranamorningdrop",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            100,
            4,
            1.0,
            95.4,
            "PotatoSproutCipc_KiranaMorningDrop_reducing_sugar_pct_Lot048"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_049",
            "co2_flush_vent_directharvestbox",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            143,
            5,
            1.15,
            91.6,
            "PotatoSproutCipc_DirectHarvestBox_co2_flush_vent_Lot049"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_050",
            "chip_fry_color_exportphytolane",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            196,
            1,
            1.3,
            87.1,
            "PotatoSproutCipc_ExportPhytoLane_chip_fry_color_Lot050"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_051",
            "curing_15c_10d_foodbankrecovery",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            259,
            2,
            1.45,
            82.6,
            "PotatoSproutCipc_FoodBankRecovery_curing_15c_10d_Lot051"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_052",
            "thermal_fog_seal_fpoaggregation",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            72,
            3,
            1.6,
            94.4,
            "PotatoSproutCipc_FpoAggregation_thermal_fog_seal_Lot052"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_053",
            "reducing_sugar_pct_packhouseline",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            90,
            4,
            1.75,
            91.6,
            "PotatoSproutCipc_PackhouseLine_reducing_sugar_pct_Lot053"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_054",
            "co2_flush_vent_reefertrunkline",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            118,
            5,
            1.9,
            95.4,
            "PotatoSproutCipc_ReeferTrunkLine_co2_flush_vent_Lot054"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_055",
            "chip_fry_color_hyperlocaldarkstore",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            161,
            1,
            2.05,
            91.6,
            "PotatoSproutCipc_HyperlocalDarkStore_chip_fry_color_Lot055"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_056",
            "curing_15c_10d_horecakitchensupply",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            214,
            2,
            1.0,
            87.1,
            "PotatoSproutCipc_HorecaKitchenSupply_curing_15c_10d_Lot056"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_057",
            "thermal_fog_seal_mandispotauction",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            220,
            3,
            1.15,
            82.6,
            "PotatoSproutCipc_MandiSpotAuction_thermal_fog_seal_Lot057"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_058",
            "reducing_sugar_pct_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            33,
            4,
            1.3,
            94.4,
            "PotatoSproutCipc_PulpProcessingDiv_reducing_sugar_pct_Lot058"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_059",
            "co2_flush_vent_villagecollection",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            51,
            5,
            1.45,
            91.6,
            "PotatoSproutCipc_VillageCollection_co2_flush_vent_Lot059"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_060",
            "chip_fry_color_hydrocoolingbay",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            79,
            1,
            1.6,
            95.4,
            "PotatoSproutCipc_HydroCoolingBay_chip_fry_color_Lot060"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_061",
            "curing_15c_10d_controlledatmos",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            122,
            2,
            1.75,
            91.6,
            "PotatoSproutCipc_ControlledAtmos_curing_15c_10d_Lot061"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_062",
            "thermal_fog_seal_citycrossdock",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            175,
            3,
            1.9,
            87.1,
            "PotatoSproutCipc_CityCrossDock_thermal_fog_seal_Lot062"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_063",
            "reducing_sugar_pct_kiranamorningdrop",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            238,
            4,
            2.05,
            82.6,
            "PotatoSproutCipc_KiranaMorningDrop_reducing_sugar_pct_Lot063"
        ));
        return rows;
    }

    private static List<PotatoSproutCipcControlSpec> loadDarkStoreStageSpecs() {
        List<PotatoSproutCipcControlSpec> rows = new ArrayList<>(22);
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_064",
            "co2_flush_vent_controlledatmos",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "BasmatiPaddy_PotatoSproutCipc",
            66,
            5,
            1.0,
            92.8,
            "PotatoSproutCipc_ControlledAtmos_co2_flush_vent_Lot064"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_065",
            "chip_fry_color_citycrossdock",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "ExoticBerries_PotatoSproutCipc",
            94,
            1,
            1.15,
            89.4,
            "PotatoSproutCipc_CityCrossDock_chip_fry_color_Lot065"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_066",
            "curing_15c_10d_kiranamorningdrop",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "TableGrapes_PotatoSproutCipc",
            137,
            2,
            1.3,
            92.8,
            "PotatoSproutCipc_KiranaMorningDrop_curing_15c_10d_Lot066"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_067",
            "thermal_fog_seal_directharvestbox",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "HighOilGroundnut_PotatoSproutCipc",
            190,
            3,
            1.45,
            88.3,
            "PotatoSproutCipc_DirectHarvestBox_thermal_fog_seal_Lot067"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_068",
            "reducing_sugar_pct_exportphytolane",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "LeafyGreens_PotatoSproutCipc",
            253,
            4,
            1.6,
            83.8,
            "PotatoSproutCipc_ExportPhytoLane_reducing_sugar_pct_Lot068"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_069",
            "co2_flush_vent_foodbankrecovery",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "BasmatiPaddy_PotatoSproutCipc",
            66,
            5,
            1.75,
            95.6,
            "PotatoSproutCipc_FoodBankRecovery_co2_flush_vent_Lot069"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_070",
            "chip_fry_color_fpoaggregation",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "ExoticBerries_PotatoSproutCipc",
            84,
            1,
            1.9,
            92.8,
            "PotatoSproutCipc_FpoAggregation_chip_fry_color_Lot070"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_071",
            "curing_15c_10d_packhouseline",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "TableGrapes_PotatoSproutCipc",
            112,
            2,
            2.05,
            89.4,
            "PotatoSproutCipc_PackhouseLine_curing_15c_10d_Lot071"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_072",
            "thermal_fog_seal_reefertrunkline",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "HighOilGroundnut_PotatoSproutCipc",
            155,
            3,
            1.0,
            92.8,
            "PotatoSproutCipc_ReeferTrunkLine_thermal_fog_seal_Lot072"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_073",
            "reducing_sugar_pct_hyperlocaldarkstore",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "LeafyGreens_PotatoSproutCipc",
            208,
            4,
            1.15,
            88.3,
            "PotatoSproutCipc_HyperlocalDarkStore_reducing_sugar_pct_Lot073"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_074",
            "co2_flush_vent_horecakitchensupply",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "BasmatiPaddy_PotatoSproutCipc",
            271,
            5,
            1.3,
            83.8,
            "PotatoSproutCipc_HorecaKitchenSupply_co2_flush_vent_Lot074"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_075",
            "chip_fry_color_mandispotauction",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "ExoticBerries_PotatoSproutCipc",
            84,
            1,
            1.45,
            95.6,
            "PotatoSproutCipc_MandiSpotAuction_chip_fry_color_Lot075"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_076",
            "curing_15c_10d_pulpprocessingdiv",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "TableGrapes_PotatoSproutCipc",
            45,
            2,
            1.6,
            92.8,
            "PotatoSproutCipc_PulpProcessingDiv_curing_15c_10d_Lot076"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_077",
            "thermal_fog_seal_villagecollection",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "HighOilGroundnut_PotatoSproutCipc",
            73,
            3,
            1.75,
            89.4,
            "PotatoSproutCipc_VillageCollection_thermal_fog_seal_Lot077"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_078",
            "reducing_sugar_pct_hydrocoolingbay",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "LeafyGreens_PotatoSproutCipc",
            116,
            4,
            1.9,
            92.8,
            "PotatoSproutCipc_HydroCoolingBay_reducing_sugar_pct_Lot078"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_079",
            "co2_flush_vent_controlledatmos",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "BasmatiPaddy_PotatoSproutCipc",
            169,
            5,
            2.05,
            88.3,
            "PotatoSproutCipc_ControlledAtmos_co2_flush_vent_Lot079"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_080",
            "chip_fry_color_citycrossdock",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "ExoticBerries_PotatoSproutCipc",
            232,
            1,
            1.0,
            83.8,
            "PotatoSproutCipc_CityCrossDock_chip_fry_color_Lot080"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_081",
            "curing_15c_10d_kiranamorningdrop",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "TableGrapes_PotatoSproutCipc",
            45,
            2,
            1.15,
            95.6,
            "PotatoSproutCipc_KiranaMorningDrop_curing_15c_10d_Lot081"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_082",
            "thermal_fog_seal_directharvestbox",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "HighOilGroundnut_PotatoSproutCipc",
            63,
            3,
            1.3,
            92.8,
            "PotatoSproutCipc_DirectHarvestBox_thermal_fog_seal_Lot082"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_083",
            "reducing_sugar_pct_exportphytolane",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "LeafyGreens_PotatoSproutCipc",
            91,
            4,
            1.45,
            89.4,
            "PotatoSproutCipc_ExportPhytoLane_reducing_sugar_pct_Lot083"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_084",
            "co2_flush_vent_foodbankrecovery",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "BasmatiPaddy_PotatoSproutCipc",
            134,
            5,
            1.6,
            92.8,
            "PotatoSproutCipc_FoodBankRecovery_co2_flush_vent_Lot084"
        ));
        return rows;
    }

    private static List<PotatoSproutCipcControlSpec> loadSettlementStageSpecs() {
        List<PotatoSproutCipcControlSpec> rows = new ArrayList<>(22);
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_085",
            "chip_fry_color_directharvestbox",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            247,
            1,
            1.75,
            85.0,
            "PotatoSproutCipc_DirectHarvestBox_chip_fry_color_Lot085"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_086",
            "curing_15c_10d_exportphytolane",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            60,
            2,
            1.9,
            96.8,
            "PotatoSproutCipc_ExportPhytoLane_curing_15c_10d_Lot086"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_087",
            "thermal_fog_seal_foodbankrecovery",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            78,
            3,
            2.05,
            94.0,
            "PotatoSproutCipc_FoodBankRecovery_thermal_fog_seal_Lot087"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_088",
            "reducing_sugar_pct_fpoaggregation",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            106,
            4,
            1.0,
            90.6,
            "PotatoSproutCipc_FpoAggregation_reducing_sugar_pct_Lot088"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_089",
            "co2_flush_vent_packhouseline",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            149,
            5,
            1.15,
            86.8,
            "PotatoSproutCipc_PackhouseLine_co2_flush_vent_Lot089"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_090",
            "chip_fry_color_reefertrunkline",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            202,
            1,
            1.3,
            89.5,
            "PotatoSproutCipc_ReeferTrunkLine_chip_fry_color_Lot090"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_091",
            "curing_15c_10d_hyperlocaldarkstore",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            265,
            2,
            1.45,
            85.0,
            "PotatoSproutCipc_HyperlocalDarkStore_curing_15c_10d_Lot091"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_092",
            "thermal_fog_seal_horecakitchensupply",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            78,
            3,
            1.6,
            96.8,
            "PotatoSproutCipc_HorecaKitchenSupply_thermal_fog_seal_Lot092"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_093",
            "reducing_sugar_pct_mandispotauction",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            96,
            4,
            1.75,
            94.0,
            "PotatoSproutCipc_MandiSpotAuction_reducing_sugar_pct_Lot093"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_094",
            "co2_flush_vent_pulpprocessingdiv",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            124,
            5,
            1.9,
            90.6,
            "PotatoSproutCipc_PulpProcessingDiv_co2_flush_vent_Lot094"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_095",
            "chip_fry_color_villagecollection",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            110,
            1,
            2.05,
            86.8,
            "PotatoSproutCipc_VillageCollection_chip_fry_color_Lot095"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_096",
            "curing_15c_10d_hydrocoolingbay",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            163,
            2,
            1.0,
            89.5,
            "PotatoSproutCipc_HydroCoolingBay_curing_15c_10d_Lot096"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_097",
            "thermal_fog_seal_controlledatmos",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            226,
            3,
            1.15,
            85.0,
            "PotatoSproutCipc_ControlledAtmos_thermal_fog_seal_Lot097"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_098",
            "reducing_sugar_pct_citycrossdock",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            39,
            4,
            1.3,
            96.8,
            "PotatoSproutCipc_CityCrossDock_reducing_sugar_pct_Lot098"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_099",
            "co2_flush_vent_kiranamorningdrop",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            57,
            5,
            1.45,
            94.0,
            "PotatoSproutCipc_KiranaMorningDrop_co2_flush_vent_Lot099"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_100",
            "chip_fry_color_directharvestbox",
            "UPI_T1_SETTLE_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            85,
            1,
            1.6,
            90.6,
            "PotatoSproutCipc_DirectHarvestBox_chip_fry_color_Lot100"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_curing_15c_10d_101",
            "curing_15c_10d_exportphytolane",
            "IOT_LORA_POLL_POTATOSPROUTCIPC",
            "SpiceCardamom_PotatoSproutCipc",
            128,
            2,
            1.75,
            86.8,
            "PotatoSproutCipc_ExportPhytoLane_curing_15c_10d_Lot101"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_thermal_fog_seal_102",
            "thermal_fog_seal_foodbankrecovery",
            "VRP_MILK_RUN_POTATOSPROUTCIPC",
            "CitrusOrchards_PotatoSproutCipc",
            181,
            3,
            1.9,
            89.5,
            "PotatoSproutCipc_FoodBankRecovery_thermal_fog_seal_Lot102"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_reducing_sugar_pct_103",
            "reducing_sugar_pct_fpoaggregation",
            "COA_MRL_ASSAY_POTATOSPROUTCIPC",
            "A2DairyColdChain_PotatoSproutCipc",
            244,
            4,
            2.05,
            85.0,
            "PotatoSproutCipc_FpoAggregation_reducing_sugar_pct_Lot103"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_co2_flush_vent_104",
            "co2_flush_vent_packhouseline",
            "COLD_CHAIN_2_4C_POTATOSPROUTCIPC",
            "SolanaceousVeg_PotatoSproutCipc",
            57,
            5,
            1.0,
            96.8,
            "PotatoSproutCipc_PackhouseLine_co2_flush_vent_Lot104"
        ));
        rows.add(new PotatoSproutCipcControlSpec(
            "ac_potato_sprout_cipc_chip_fry_color_105",
            "chip_fry_color_reefertrunkline",
            "FEFO_LOT_LOCK_POTATOSPROUTCIPC",
            "DurumWheat_PotatoSproutCipc",
            75,
            1,
            1.15,
            94.0,
            "PotatoSproutCipc_ReeferTrunkLine_chip_fry_color_Lot105"
        ));
        return rows;
    }

    public double computePotatoSproutCipcCuring15c10dYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PotatoSproutCipc.curing_15c_10d");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePotatoSproutCipcThermalFogSealYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PotatoSproutCipc.thermal_fog_seal");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePotatoSproutCipcReducingSugarPctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PotatoSproutCipc.reducing_sugar_pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePotatoSproutCipcCo2FlushVentYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PotatoSproutCipc.co2_flush_vent");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePotatoSproutCipcChipFryColorYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PotatoSproutCipc.chip_fry_color");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
