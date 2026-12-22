package com.agriconnect.supplychain.collectioncenters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HydrocoolerPulldownChainEngine {

    public record HydrocoolerPulldownControlSpec(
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

    public record HydrocoolerPulldownComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<HydrocoolerPulldownControlSpec> exceptionsFound
    ) {}

    private final Map<String, HydrocoolerPulldownControlSpec> specLedger = new LinkedHashMap<>();

    public HydrocoolerPulldownChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<HydrocoolerPulldownControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public HydrocoolerPulldownComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<HydrocoolerPulldownControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new HydrocoolerPulldownComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<HydrocoolerPulldownControlSpec> loadHarvestStageSpecs() {
        List<HydrocoolerPulldownControlSpec> rows = new ArrayList<>(22);
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_001",
            "core_temp_5c_target_fpoaggregation",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            48,
            2,
            1.15,
            96.4,
            "HydrocoolerPulldown_FpoAggregation_core_temp_5c_target_Lot001"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_002",
            "ice_water_chlorine_packhouseline",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            76,
            3,
            1.3,
            93.0,
            "HydrocoolerPulldown_PackhouseLine_ice_water_chlorine_Lot002"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_003",
            "respiration_btu_reefertrunkline",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            119,
            4,
            1.45,
            89.2,
            "HydrocoolerPulldown_ReeferTrunkLine_respiration_btu_Lot003"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_004",
            "dwell_time_22m_hyperlocaldarkstore",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            172,
            5,
            1.6,
            84.7,
            "HydrocoolerPulldown_HyperlocalDarkStore_dwell_time_22m_Lot004"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_005",
            "compressor_kw_load_horecakitchensupply",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            235,
            1,
            1.75,
            80.2,
            "HydrocoolerPulldown_HorecaKitchenSupply_compressor_kw_load_Lot005"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_006",
            "core_temp_5c_target_mandispotauction",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            48,
            2,
            1.9,
            97.0,
            "HydrocoolerPulldown_MandiSpotAuction_core_temp_5c_target_Lot006"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_007",
            "ice_water_chlorine_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            66,
            3,
            2.05,
            96.4,
            "HydrocoolerPulldown_PulpProcessingDiv_ice_water_chlorine_Lot007"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_008",
            "respiration_btu_villagecollection",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            94,
            4,
            1.0,
            93.0,
            "HydrocoolerPulldown_VillageCollection_respiration_btu_Lot008"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_009",
            "dwell_time_22m_hydrocoolingbay",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            137,
            5,
            1.15,
            89.2,
            "HydrocoolerPulldown_HydroCoolingBay_dwell_time_22m_Lot009"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_010",
            "compressor_kw_load_controlledatmos",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            190,
            1,
            1.3,
            84.7,
            "HydrocoolerPulldown_ControlledAtmos_compressor_kw_load_Lot010"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_011",
            "core_temp_5c_target_citycrossdock",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            253,
            2,
            1.45,
            80.2,
            "HydrocoolerPulldown_CityCrossDock_core_temp_5c_target_Lot011"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_012",
            "ice_water_chlorine_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            66,
            3,
            1.6,
            97.0,
            "HydrocoolerPulldown_KiranaMorningDrop_ice_water_chlorine_Lot012"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_013",
            "respiration_btu_directharvestbox",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            84,
            4,
            1.75,
            96.4,
            "HydrocoolerPulldown_DirectHarvestBox_respiration_btu_Lot013"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_014",
            "dwell_time_22m_exportphytolane",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            112,
            5,
            1.9,
            93.0,
            "HydrocoolerPulldown_ExportPhytoLane_dwell_time_22m_Lot014"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_015",
            "compressor_kw_load_foodbankrecovery",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            155,
            1,
            2.05,
            89.2,
            "HydrocoolerPulldown_FoodBankRecovery_compressor_kw_load_Lot015"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_016",
            "core_temp_5c_target_fpoaggregation",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            208,
            2,
            1.0,
            84.7,
            "HydrocoolerPulldown_FpoAggregation_core_temp_5c_target_Lot016"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_017",
            "ice_water_chlorine_packhouseline",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            271,
            3,
            1.15,
            80.2,
            "HydrocoolerPulldown_PackhouseLine_ice_water_chlorine_Lot017"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_018",
            "respiration_btu_reefertrunkline",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            84,
            4,
            1.3,
            97.0,
            "HydrocoolerPulldown_ReeferTrunkLine_respiration_btu_Lot018"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_019",
            "dwell_time_22m_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            45,
            5,
            1.45,
            96.4,
            "HydrocoolerPulldown_HyperlocalDarkStore_dwell_time_22m_Lot019"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_020",
            "compressor_kw_load_horecakitchensupply",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            73,
            1,
            1.6,
            93.0,
            "HydrocoolerPulldown_HorecaKitchenSupply_compressor_kw_load_Lot020"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_021",
            "core_temp_5c_target_mandispotauction",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            116,
            2,
            1.75,
            89.2,
            "HydrocoolerPulldown_MandiSpotAuction_core_temp_5c_target_Lot021"
        ));
        return rows;
    }

    private static List<HydrocoolerPulldownControlSpec> loadSortingStageSpecs() {
        List<HydrocoolerPulldownControlSpec> rows = new ArrayList<>(22);
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_022",
            "ice_water_chlorine_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "TableGrapes_HydrocoolerPulldown",
            229,
            3,
            1.9,
            81.4,
            "HydrocoolerPulldown_HyperlocalDarkStore_ice_water_chlorine_Lot022"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_023",
            "respiration_btu_horecakitchensupply",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "HighOilGroundnut_HydrocoolerPulldown",
            42,
            4,
            2.05,
            93.2,
            "HydrocoolerPulldown_HorecaKitchenSupply_respiration_btu_Lot023"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_024",
            "dwell_time_22m_mandispotauction",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "LeafyGreens_HydrocoolerPulldown",
            60,
            5,
            1.0,
            97.0,
            "HydrocoolerPulldown_MandiSpotAuction_dwell_time_22m_Lot024"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_025",
            "compressor_kw_load_pulpprocessingdiv",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "BasmatiPaddy_HydrocoolerPulldown",
            88,
            1,
            1.15,
            94.2,
            "HydrocoolerPulldown_PulpProcessingDiv_compressor_kw_load_Lot025"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_026",
            "core_temp_5c_target_villagecollection",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "ExoticBerries_HydrocoolerPulldown",
            131,
            2,
            1.3,
            90.4,
            "HydrocoolerPulldown_VillageCollection_core_temp_5c_target_Lot026"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_027",
            "ice_water_chlorine_hydrocoolingbay",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "TableGrapes_HydrocoolerPulldown",
            184,
            3,
            1.45,
            85.9,
            "HydrocoolerPulldown_HydroCoolingBay_ice_water_chlorine_Lot027"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_028",
            "respiration_btu_controlledatmos",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "HighOilGroundnut_HydrocoolerPulldown",
            247,
            4,
            1.6,
            81.4,
            "HydrocoolerPulldown_ControlledAtmos_respiration_btu_Lot028"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_029",
            "dwell_time_22m_citycrossdock",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "LeafyGreens_HydrocoolerPulldown",
            60,
            5,
            1.75,
            93.2,
            "HydrocoolerPulldown_CityCrossDock_dwell_time_22m_Lot029"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_030",
            "compressor_kw_load_kiranamorningdrop",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "BasmatiPaddy_HydrocoolerPulldown",
            78,
            1,
            1.9,
            97.0,
            "HydrocoolerPulldown_KiranaMorningDrop_compressor_kw_load_Lot030"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_031",
            "core_temp_5c_target_directharvestbox",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "ExoticBerries_HydrocoolerPulldown",
            106,
            2,
            2.05,
            94.2,
            "HydrocoolerPulldown_DirectHarvestBox_core_temp_5c_target_Lot031"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_032",
            "ice_water_chlorine_exportphytolane",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "TableGrapes_HydrocoolerPulldown",
            149,
            3,
            1.0,
            90.4,
            "HydrocoolerPulldown_ExportPhytoLane_ice_water_chlorine_Lot032"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_033",
            "respiration_btu_foodbankrecovery",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "HighOilGroundnut_HydrocoolerPulldown",
            202,
            4,
            1.15,
            85.9,
            "HydrocoolerPulldown_FoodBankRecovery_respiration_btu_Lot033"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_034",
            "dwell_time_22m_fpoaggregation",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "LeafyGreens_HydrocoolerPulldown",
            265,
            5,
            1.3,
            81.4,
            "HydrocoolerPulldown_FpoAggregation_dwell_time_22m_Lot034"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_035",
            "compressor_kw_load_packhouseline",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "BasmatiPaddy_HydrocoolerPulldown",
            78,
            1,
            1.45,
            93.2,
            "HydrocoolerPulldown_PackhouseLine_compressor_kw_load_Lot035"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_036",
            "core_temp_5c_target_reefertrunkline",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "ExoticBerries_HydrocoolerPulldown",
            96,
            2,
            1.6,
            97.0,
            "HydrocoolerPulldown_ReeferTrunkLine_core_temp_5c_target_Lot036"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_037",
            "ice_water_chlorine_hyperlocaldarkstore",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "TableGrapes_HydrocoolerPulldown",
            124,
            3,
            1.75,
            94.2,
            "HydrocoolerPulldown_HyperlocalDarkStore_ice_water_chlorine_Lot037"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_038",
            "respiration_btu_horecakitchensupply",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "HighOilGroundnut_HydrocoolerPulldown",
            110,
            4,
            1.9,
            90.4,
            "HydrocoolerPulldown_HorecaKitchenSupply_respiration_btu_Lot038"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_039",
            "dwell_time_22m_mandispotauction",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "LeafyGreens_HydrocoolerPulldown",
            163,
            5,
            2.05,
            85.9,
            "HydrocoolerPulldown_MandiSpotAuction_dwell_time_22m_Lot039"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_040",
            "compressor_kw_load_pulpprocessingdiv",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "BasmatiPaddy_HydrocoolerPulldown",
            226,
            1,
            1.0,
            81.4,
            "HydrocoolerPulldown_PulpProcessingDiv_compressor_kw_load_Lot040"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_041",
            "core_temp_5c_target_villagecollection",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "ExoticBerries_HydrocoolerPulldown",
            39,
            2,
            1.15,
            93.2,
            "HydrocoolerPulldown_VillageCollection_core_temp_5c_target_Lot041"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_042",
            "ice_water_chlorine_hydrocoolingbay",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "TableGrapes_HydrocoolerPulldown",
            57,
            3,
            1.3,
            97.0,
            "HydrocoolerPulldown_HydroCoolingBay_ice_water_chlorine_Lot042"
        ));
        return rows;
    }

    private static List<HydrocoolerPulldownControlSpec> loadColdTransitStageSpecs() {
        List<HydrocoolerPulldownControlSpec> rows = new ArrayList<>(22);
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_043",
            "respiration_btu_pulpprocessingdiv",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            125,
            4,
            1.45,
            91.6,
            "HydrocoolerPulldown_PulpProcessingDiv_respiration_btu_Lot043"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_044",
            "dwell_time_22m_villagecollection",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            178,
            5,
            1.6,
            87.1,
            "HydrocoolerPulldown_VillageCollection_dwell_time_22m_Lot044"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_045",
            "compressor_kw_load_hydrocoolingbay",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            241,
            1,
            1.75,
            82.6,
            "HydrocoolerPulldown_HydroCoolingBay_compressor_kw_load_Lot045"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_046",
            "core_temp_5c_target_controlledatmos",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            54,
            2,
            1.9,
            94.4,
            "HydrocoolerPulldown_ControlledAtmos_core_temp_5c_target_Lot046"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_047",
            "ice_water_chlorine_citycrossdock",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            72,
            3,
            2.05,
            91.6,
            "HydrocoolerPulldown_CityCrossDock_ice_water_chlorine_Lot047"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_048",
            "respiration_btu_kiranamorningdrop",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            100,
            4,
            1.0,
            95.4,
            "HydrocoolerPulldown_KiranaMorningDrop_respiration_btu_Lot048"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_049",
            "dwell_time_22m_directharvestbox",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            143,
            5,
            1.15,
            91.6,
            "HydrocoolerPulldown_DirectHarvestBox_dwell_time_22m_Lot049"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_050",
            "compressor_kw_load_exportphytolane",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            196,
            1,
            1.3,
            87.1,
            "HydrocoolerPulldown_ExportPhytoLane_compressor_kw_load_Lot050"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_051",
            "core_temp_5c_target_foodbankrecovery",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            259,
            2,
            1.45,
            82.6,
            "HydrocoolerPulldown_FoodBankRecovery_core_temp_5c_target_Lot051"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_052",
            "ice_water_chlorine_fpoaggregation",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            72,
            3,
            1.6,
            94.4,
            "HydrocoolerPulldown_FpoAggregation_ice_water_chlorine_Lot052"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_053",
            "respiration_btu_packhouseline",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            90,
            4,
            1.75,
            91.6,
            "HydrocoolerPulldown_PackhouseLine_respiration_btu_Lot053"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_054",
            "dwell_time_22m_reefertrunkline",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            118,
            5,
            1.9,
            95.4,
            "HydrocoolerPulldown_ReeferTrunkLine_dwell_time_22m_Lot054"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_055",
            "compressor_kw_load_hyperlocaldarkstore",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            161,
            1,
            2.05,
            91.6,
            "HydrocoolerPulldown_HyperlocalDarkStore_compressor_kw_load_Lot055"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_056",
            "core_temp_5c_target_horecakitchensupply",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            214,
            2,
            1.0,
            87.1,
            "HydrocoolerPulldown_HorecaKitchenSupply_core_temp_5c_target_Lot056"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_057",
            "ice_water_chlorine_mandispotauction",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            220,
            3,
            1.15,
            82.6,
            "HydrocoolerPulldown_MandiSpotAuction_ice_water_chlorine_Lot057"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_058",
            "respiration_btu_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            33,
            4,
            1.3,
            94.4,
            "HydrocoolerPulldown_PulpProcessingDiv_respiration_btu_Lot058"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_059",
            "dwell_time_22m_villagecollection",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            51,
            5,
            1.45,
            91.6,
            "HydrocoolerPulldown_VillageCollection_dwell_time_22m_Lot059"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_060",
            "compressor_kw_load_hydrocoolingbay",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            79,
            1,
            1.6,
            95.4,
            "HydrocoolerPulldown_HydroCoolingBay_compressor_kw_load_Lot060"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_061",
            "core_temp_5c_target_controlledatmos",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            122,
            2,
            1.75,
            91.6,
            "HydrocoolerPulldown_ControlledAtmos_core_temp_5c_target_Lot061"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_062",
            "ice_water_chlorine_citycrossdock",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            175,
            3,
            1.9,
            87.1,
            "HydrocoolerPulldown_CityCrossDock_ice_water_chlorine_Lot062"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_063",
            "respiration_btu_kiranamorningdrop",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            238,
            4,
            2.05,
            82.6,
            "HydrocoolerPulldown_KiranaMorningDrop_respiration_btu_Lot063"
        ));
        return rows;
    }

    private static List<HydrocoolerPulldownControlSpec> loadDarkStoreStageSpecs() {
        List<HydrocoolerPulldownControlSpec> rows = new ArrayList<>(22);
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_064",
            "dwell_time_22m_controlledatmos",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "BasmatiPaddy_HydrocoolerPulldown",
            66,
            5,
            1.0,
            92.8,
            "HydrocoolerPulldown_ControlledAtmos_dwell_time_22m_Lot064"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_065",
            "compressor_kw_load_citycrossdock",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "ExoticBerries_HydrocoolerPulldown",
            94,
            1,
            1.15,
            89.4,
            "HydrocoolerPulldown_CityCrossDock_compressor_kw_load_Lot065"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_066",
            "core_temp_5c_target_kiranamorningdrop",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "TableGrapes_HydrocoolerPulldown",
            137,
            2,
            1.3,
            92.8,
            "HydrocoolerPulldown_KiranaMorningDrop_core_temp_5c_target_Lot066"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_067",
            "ice_water_chlorine_directharvestbox",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "HighOilGroundnut_HydrocoolerPulldown",
            190,
            3,
            1.45,
            88.3,
            "HydrocoolerPulldown_DirectHarvestBox_ice_water_chlorine_Lot067"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_068",
            "respiration_btu_exportphytolane",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "LeafyGreens_HydrocoolerPulldown",
            253,
            4,
            1.6,
            83.8,
            "HydrocoolerPulldown_ExportPhytoLane_respiration_btu_Lot068"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_069",
            "dwell_time_22m_foodbankrecovery",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "BasmatiPaddy_HydrocoolerPulldown",
            66,
            5,
            1.75,
            95.6,
            "HydrocoolerPulldown_FoodBankRecovery_dwell_time_22m_Lot069"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_070",
            "compressor_kw_load_fpoaggregation",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "ExoticBerries_HydrocoolerPulldown",
            84,
            1,
            1.9,
            92.8,
            "HydrocoolerPulldown_FpoAggregation_compressor_kw_load_Lot070"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_071",
            "core_temp_5c_target_packhouseline",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "TableGrapes_HydrocoolerPulldown",
            112,
            2,
            2.05,
            89.4,
            "HydrocoolerPulldown_PackhouseLine_core_temp_5c_target_Lot071"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_072",
            "ice_water_chlorine_reefertrunkline",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "HighOilGroundnut_HydrocoolerPulldown",
            155,
            3,
            1.0,
            92.8,
            "HydrocoolerPulldown_ReeferTrunkLine_ice_water_chlorine_Lot072"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_073",
            "respiration_btu_hyperlocaldarkstore",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "LeafyGreens_HydrocoolerPulldown",
            208,
            4,
            1.15,
            88.3,
            "HydrocoolerPulldown_HyperlocalDarkStore_respiration_btu_Lot073"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_074",
            "dwell_time_22m_horecakitchensupply",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "BasmatiPaddy_HydrocoolerPulldown",
            271,
            5,
            1.3,
            83.8,
            "HydrocoolerPulldown_HorecaKitchenSupply_dwell_time_22m_Lot074"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_075",
            "compressor_kw_load_mandispotauction",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "ExoticBerries_HydrocoolerPulldown",
            84,
            1,
            1.45,
            95.6,
            "HydrocoolerPulldown_MandiSpotAuction_compressor_kw_load_Lot075"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_076",
            "core_temp_5c_target_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "TableGrapes_HydrocoolerPulldown",
            45,
            2,
            1.6,
            92.8,
            "HydrocoolerPulldown_PulpProcessingDiv_core_temp_5c_target_Lot076"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_077",
            "ice_water_chlorine_villagecollection",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "HighOilGroundnut_HydrocoolerPulldown",
            73,
            3,
            1.75,
            89.4,
            "HydrocoolerPulldown_VillageCollection_ice_water_chlorine_Lot077"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_078",
            "respiration_btu_hydrocoolingbay",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "LeafyGreens_HydrocoolerPulldown",
            116,
            4,
            1.9,
            92.8,
            "HydrocoolerPulldown_HydroCoolingBay_respiration_btu_Lot078"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_079",
            "dwell_time_22m_controlledatmos",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "BasmatiPaddy_HydrocoolerPulldown",
            169,
            5,
            2.05,
            88.3,
            "HydrocoolerPulldown_ControlledAtmos_dwell_time_22m_Lot079"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_080",
            "compressor_kw_load_citycrossdock",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "ExoticBerries_HydrocoolerPulldown",
            232,
            1,
            1.0,
            83.8,
            "HydrocoolerPulldown_CityCrossDock_compressor_kw_load_Lot080"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_081",
            "core_temp_5c_target_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "TableGrapes_HydrocoolerPulldown",
            45,
            2,
            1.15,
            95.6,
            "HydrocoolerPulldown_KiranaMorningDrop_core_temp_5c_target_Lot081"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_082",
            "ice_water_chlorine_directharvestbox",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "HighOilGroundnut_HydrocoolerPulldown",
            63,
            3,
            1.3,
            92.8,
            "HydrocoolerPulldown_DirectHarvestBox_ice_water_chlorine_Lot082"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_083",
            "respiration_btu_exportphytolane",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "LeafyGreens_HydrocoolerPulldown",
            91,
            4,
            1.45,
            89.4,
            "HydrocoolerPulldown_ExportPhytoLane_respiration_btu_Lot083"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_084",
            "dwell_time_22m_foodbankrecovery",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "BasmatiPaddy_HydrocoolerPulldown",
            134,
            5,
            1.6,
            92.8,
            "HydrocoolerPulldown_FoodBankRecovery_dwell_time_22m_Lot084"
        ));
        return rows;
    }

    private static List<HydrocoolerPulldownControlSpec> loadSettlementStageSpecs() {
        List<HydrocoolerPulldownControlSpec> rows = new ArrayList<>(22);
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_085",
            "compressor_kw_load_directharvestbox",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            247,
            1,
            1.75,
            85.0,
            "HydrocoolerPulldown_DirectHarvestBox_compressor_kw_load_Lot085"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_086",
            "core_temp_5c_target_exportphytolane",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            60,
            2,
            1.9,
            96.8,
            "HydrocoolerPulldown_ExportPhytoLane_core_temp_5c_target_Lot086"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_087",
            "ice_water_chlorine_foodbankrecovery",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            78,
            3,
            2.05,
            94.0,
            "HydrocoolerPulldown_FoodBankRecovery_ice_water_chlorine_Lot087"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_088",
            "respiration_btu_fpoaggregation",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            106,
            4,
            1.0,
            90.6,
            "HydrocoolerPulldown_FpoAggregation_respiration_btu_Lot088"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_089",
            "dwell_time_22m_packhouseline",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            149,
            5,
            1.15,
            86.8,
            "HydrocoolerPulldown_PackhouseLine_dwell_time_22m_Lot089"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_090",
            "compressor_kw_load_reefertrunkline",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            202,
            1,
            1.3,
            89.5,
            "HydrocoolerPulldown_ReeferTrunkLine_compressor_kw_load_Lot090"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_091",
            "core_temp_5c_target_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            265,
            2,
            1.45,
            85.0,
            "HydrocoolerPulldown_HyperlocalDarkStore_core_temp_5c_target_Lot091"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_092",
            "ice_water_chlorine_horecakitchensupply",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            78,
            3,
            1.6,
            96.8,
            "HydrocoolerPulldown_HorecaKitchenSupply_ice_water_chlorine_Lot092"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_093",
            "respiration_btu_mandispotauction",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            96,
            4,
            1.75,
            94.0,
            "HydrocoolerPulldown_MandiSpotAuction_respiration_btu_Lot093"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_094",
            "dwell_time_22m_pulpprocessingdiv",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            124,
            5,
            1.9,
            90.6,
            "HydrocoolerPulldown_PulpProcessingDiv_dwell_time_22m_Lot094"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_095",
            "compressor_kw_load_villagecollection",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            110,
            1,
            2.05,
            86.8,
            "HydrocoolerPulldown_VillageCollection_compressor_kw_load_Lot095"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_096",
            "core_temp_5c_target_hydrocoolingbay",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            163,
            2,
            1.0,
            89.5,
            "HydrocoolerPulldown_HydroCoolingBay_core_temp_5c_target_Lot096"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_097",
            "ice_water_chlorine_controlledatmos",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            226,
            3,
            1.15,
            85.0,
            "HydrocoolerPulldown_ControlledAtmos_ice_water_chlorine_Lot097"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_098",
            "respiration_btu_citycrossdock",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            39,
            4,
            1.3,
            96.8,
            "HydrocoolerPulldown_CityCrossDock_respiration_btu_Lot098"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_099",
            "dwell_time_22m_kiranamorningdrop",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            57,
            5,
            1.45,
            94.0,
            "HydrocoolerPulldown_KiranaMorningDrop_dwell_time_22m_Lot099"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_100",
            "compressor_kw_load_directharvestbox",
            "UPI_T1_SETTLE_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            85,
            1,
            1.6,
            90.6,
            "HydrocoolerPulldown_DirectHarvestBox_compressor_kw_load_Lot100"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_core_temp_5c_target_101",
            "core_temp_5c_target_exportphytolane",
            "IOT_LORA_POLL_HYDROCOOLERPULLDOWN",
            "SpiceCardamom_HydrocoolerPulldown",
            128,
            2,
            1.75,
            86.8,
            "HydrocoolerPulldown_ExportPhytoLane_core_temp_5c_target_Lot101"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_ice_water_chlorine_102",
            "ice_water_chlorine_foodbankrecovery",
            "VRP_MILK_RUN_HYDROCOOLERPULLDOWN",
            "CitrusOrchards_HydrocoolerPulldown",
            181,
            3,
            1.9,
            89.5,
            "HydrocoolerPulldown_FoodBankRecovery_ice_water_chlorine_Lot102"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_respiration_btu_103",
            "respiration_btu_fpoaggregation",
            "COA_MRL_ASSAY_HYDROCOOLERPULLDOWN",
            "A2DairyColdChain_HydrocoolerPulldown",
            244,
            4,
            2.05,
            85.0,
            "HydrocoolerPulldown_FpoAggregation_respiration_btu_Lot103"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_dwell_time_22m_104",
            "dwell_time_22m_packhouseline",
            "COLD_CHAIN_2_4C_HYDROCOOLERPULLDOWN",
            "SolanaceousVeg_HydrocoolerPulldown",
            57,
            5,
            1.0,
            96.8,
            "HydrocoolerPulldown_PackhouseLine_dwell_time_22m_Lot104"
        ));
        rows.add(new HydrocoolerPulldownControlSpec(
            "ac_hydrocooler_pulldown_compressor_kw_load_105",
            "compressor_kw_load_reefertrunkline",
            "FEFO_LOT_LOCK_HYDROCOOLERPULLDOWN",
            "DurumWheat_HydrocoolerPulldown",
            75,
            1,
            1.15,
            94.0,
            "HydrocoolerPulldown_ReeferTrunkLine_compressor_kw_load_Lot105"
        ));
        return rows;
    }

    public double computeHydrocoolerPulldownCoreTemp5cTargetYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HydrocoolerPulldown.core_temp_5c_target");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHydrocoolerPulldownIceWaterChlorineYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HydrocoolerPulldown.ice_water_chlorine");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHydrocoolerPulldownRespirationBtuYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HydrocoolerPulldown.respiration_btu");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHydrocoolerPulldownDwellTime22mYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HydrocoolerPulldown.dwell_time_22m");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHydrocoolerPulldownCompressorKwLoadYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HydrocoolerPulldown.compressor_kw_load");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
