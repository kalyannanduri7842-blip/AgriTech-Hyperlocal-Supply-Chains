package com.agriconnect.supplychain.esgcarbon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class WaterFootprintDropChainEngine {

    public record WaterFootprintDropControlSpec(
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

    public record WaterFootprintDropComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<WaterFootprintDropControlSpec> exceptionsFound
    ) {}

    private final Map<String, WaterFootprintDropControlSpec> specLedger = new LinkedHashMap<>();

    public WaterFootprintDropChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<WaterFootprintDropControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public WaterFootprintDropComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<WaterFootprintDropControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new WaterFootprintDropComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<WaterFootprintDropControlSpec> loadHarvestStageSpecs() {
        List<WaterFootprintDropControlSpec> rows = new ArrayList<>(22);
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_001",
            "drip_vs_flood_save_fpoaggregation",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            48,
            2,
            1.15,
            96.4,
            "WaterFootprintDrop_FpoAggregation_drip_vs_flood_save_Lot001"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_002",
            "liter_per_kg_crop_packhouseline",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            76,
            3,
            1.3,
            93.0,
            "WaterFootprintDrop_PackhouseLine_liter_per_kg_crop_Lot002"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_003",
            "solar_pump_kwh_reefertrunkline",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            119,
            4,
            1.45,
            89.2,
            "WaterFootprintDrop_ReeferTrunkLine_solar_pump_kwh_Lot003"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_004",
            "aquifer_stress_idx_hyperlocaldarkstore",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            172,
            5,
            1.6,
            84.7,
            "WaterFootprintDrop_HyperlocalDarkStore_aquifer_stress_idx_Lot004"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_005",
            "conservation_badge_horecakitchensupply",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            235,
            1,
            1.75,
            80.2,
            "WaterFootprintDrop_HorecaKitchenSupply_conservation_badge_Lot005"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_006",
            "drip_vs_flood_save_mandispotauction",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            48,
            2,
            1.9,
            97.0,
            "WaterFootprintDrop_MandiSpotAuction_drip_vs_flood_save_Lot006"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_007",
            "liter_per_kg_crop_pulpprocessingdiv",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            66,
            3,
            2.05,
            96.4,
            "WaterFootprintDrop_PulpProcessingDiv_liter_per_kg_crop_Lot007"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_008",
            "solar_pump_kwh_villagecollection",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            94,
            4,
            1.0,
            93.0,
            "WaterFootprintDrop_VillageCollection_solar_pump_kwh_Lot008"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_009",
            "aquifer_stress_idx_hydrocoolingbay",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            137,
            5,
            1.15,
            89.2,
            "WaterFootprintDrop_HydroCoolingBay_aquifer_stress_idx_Lot009"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_010",
            "conservation_badge_controlledatmos",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            190,
            1,
            1.3,
            84.7,
            "WaterFootprintDrop_ControlledAtmos_conservation_badge_Lot010"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_011",
            "drip_vs_flood_save_citycrossdock",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            253,
            2,
            1.45,
            80.2,
            "WaterFootprintDrop_CityCrossDock_drip_vs_flood_save_Lot011"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_012",
            "liter_per_kg_crop_kiranamorningdrop",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            66,
            3,
            1.6,
            97.0,
            "WaterFootprintDrop_KiranaMorningDrop_liter_per_kg_crop_Lot012"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_013",
            "solar_pump_kwh_directharvestbox",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            84,
            4,
            1.75,
            96.4,
            "WaterFootprintDrop_DirectHarvestBox_solar_pump_kwh_Lot013"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_014",
            "aquifer_stress_idx_exportphytolane",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            112,
            5,
            1.9,
            93.0,
            "WaterFootprintDrop_ExportPhytoLane_aquifer_stress_idx_Lot014"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_015",
            "conservation_badge_foodbankrecovery",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            155,
            1,
            2.05,
            89.2,
            "WaterFootprintDrop_FoodBankRecovery_conservation_badge_Lot015"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_016",
            "drip_vs_flood_save_fpoaggregation",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            208,
            2,
            1.0,
            84.7,
            "WaterFootprintDrop_FpoAggregation_drip_vs_flood_save_Lot016"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_017",
            "liter_per_kg_crop_packhouseline",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            271,
            3,
            1.15,
            80.2,
            "WaterFootprintDrop_PackhouseLine_liter_per_kg_crop_Lot017"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_018",
            "solar_pump_kwh_reefertrunkline",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            84,
            4,
            1.3,
            97.0,
            "WaterFootprintDrop_ReeferTrunkLine_solar_pump_kwh_Lot018"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_019",
            "aquifer_stress_idx_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            45,
            5,
            1.45,
            96.4,
            "WaterFootprintDrop_HyperlocalDarkStore_aquifer_stress_idx_Lot019"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_020",
            "conservation_badge_horecakitchensupply",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            73,
            1,
            1.6,
            93.0,
            "WaterFootprintDrop_HorecaKitchenSupply_conservation_badge_Lot020"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_021",
            "drip_vs_flood_save_mandispotauction",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            116,
            2,
            1.75,
            89.2,
            "WaterFootprintDrop_MandiSpotAuction_drip_vs_flood_save_Lot021"
        ));
        return rows;
    }

    private static List<WaterFootprintDropControlSpec> loadSortingStageSpecs() {
        List<WaterFootprintDropControlSpec> rows = new ArrayList<>(22);
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_022",
            "liter_per_kg_crop_hyperlocaldarkstore",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "TableGrapes_WaterFootprintDrop",
            229,
            3,
            1.9,
            81.4,
            "WaterFootprintDrop_HyperlocalDarkStore_liter_per_kg_crop_Lot022"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_023",
            "solar_pump_kwh_horecakitchensupply",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "HighOilGroundnut_WaterFootprintDrop",
            42,
            4,
            2.05,
            93.2,
            "WaterFootprintDrop_HorecaKitchenSupply_solar_pump_kwh_Lot023"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_024",
            "aquifer_stress_idx_mandispotauction",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "LeafyGreens_WaterFootprintDrop",
            60,
            5,
            1.0,
            97.0,
            "WaterFootprintDrop_MandiSpotAuction_aquifer_stress_idx_Lot024"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_025",
            "conservation_badge_pulpprocessingdiv",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "BasmatiPaddy_WaterFootprintDrop",
            88,
            1,
            1.15,
            94.2,
            "WaterFootprintDrop_PulpProcessingDiv_conservation_badge_Lot025"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_026",
            "drip_vs_flood_save_villagecollection",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "ExoticBerries_WaterFootprintDrop",
            131,
            2,
            1.3,
            90.4,
            "WaterFootprintDrop_VillageCollection_drip_vs_flood_save_Lot026"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_027",
            "liter_per_kg_crop_hydrocoolingbay",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "TableGrapes_WaterFootprintDrop",
            184,
            3,
            1.45,
            85.9,
            "WaterFootprintDrop_HydroCoolingBay_liter_per_kg_crop_Lot027"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_028",
            "solar_pump_kwh_controlledatmos",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "HighOilGroundnut_WaterFootprintDrop",
            247,
            4,
            1.6,
            81.4,
            "WaterFootprintDrop_ControlledAtmos_solar_pump_kwh_Lot028"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_029",
            "aquifer_stress_idx_citycrossdock",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "LeafyGreens_WaterFootprintDrop",
            60,
            5,
            1.75,
            93.2,
            "WaterFootprintDrop_CityCrossDock_aquifer_stress_idx_Lot029"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_030",
            "conservation_badge_kiranamorningdrop",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "BasmatiPaddy_WaterFootprintDrop",
            78,
            1,
            1.9,
            97.0,
            "WaterFootprintDrop_KiranaMorningDrop_conservation_badge_Lot030"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_031",
            "drip_vs_flood_save_directharvestbox",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "ExoticBerries_WaterFootprintDrop",
            106,
            2,
            2.05,
            94.2,
            "WaterFootprintDrop_DirectHarvestBox_drip_vs_flood_save_Lot031"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_032",
            "liter_per_kg_crop_exportphytolane",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "TableGrapes_WaterFootprintDrop",
            149,
            3,
            1.0,
            90.4,
            "WaterFootprintDrop_ExportPhytoLane_liter_per_kg_crop_Lot032"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_033",
            "solar_pump_kwh_foodbankrecovery",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "HighOilGroundnut_WaterFootprintDrop",
            202,
            4,
            1.15,
            85.9,
            "WaterFootprintDrop_FoodBankRecovery_solar_pump_kwh_Lot033"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_034",
            "aquifer_stress_idx_fpoaggregation",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "LeafyGreens_WaterFootprintDrop",
            265,
            5,
            1.3,
            81.4,
            "WaterFootprintDrop_FpoAggregation_aquifer_stress_idx_Lot034"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_035",
            "conservation_badge_packhouseline",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "BasmatiPaddy_WaterFootprintDrop",
            78,
            1,
            1.45,
            93.2,
            "WaterFootprintDrop_PackhouseLine_conservation_badge_Lot035"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_036",
            "drip_vs_flood_save_reefertrunkline",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "ExoticBerries_WaterFootprintDrop",
            96,
            2,
            1.6,
            97.0,
            "WaterFootprintDrop_ReeferTrunkLine_drip_vs_flood_save_Lot036"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_037",
            "liter_per_kg_crop_hyperlocaldarkstore",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "TableGrapes_WaterFootprintDrop",
            124,
            3,
            1.75,
            94.2,
            "WaterFootprintDrop_HyperlocalDarkStore_liter_per_kg_crop_Lot037"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_038",
            "solar_pump_kwh_horecakitchensupply",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "HighOilGroundnut_WaterFootprintDrop",
            110,
            4,
            1.9,
            90.4,
            "WaterFootprintDrop_HorecaKitchenSupply_solar_pump_kwh_Lot038"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_039",
            "aquifer_stress_idx_mandispotauction",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "LeafyGreens_WaterFootprintDrop",
            163,
            5,
            2.05,
            85.9,
            "WaterFootprintDrop_MandiSpotAuction_aquifer_stress_idx_Lot039"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_040",
            "conservation_badge_pulpprocessingdiv",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "BasmatiPaddy_WaterFootprintDrop",
            226,
            1,
            1.0,
            81.4,
            "WaterFootprintDrop_PulpProcessingDiv_conservation_badge_Lot040"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_041",
            "drip_vs_flood_save_villagecollection",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "ExoticBerries_WaterFootprintDrop",
            39,
            2,
            1.15,
            93.2,
            "WaterFootprintDrop_VillageCollection_drip_vs_flood_save_Lot041"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_042",
            "liter_per_kg_crop_hydrocoolingbay",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "TableGrapes_WaterFootprintDrop",
            57,
            3,
            1.3,
            97.0,
            "WaterFootprintDrop_HydroCoolingBay_liter_per_kg_crop_Lot042"
        ));
        return rows;
    }

    private static List<WaterFootprintDropControlSpec> loadColdTransitStageSpecs() {
        List<WaterFootprintDropControlSpec> rows = new ArrayList<>(22);
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_043",
            "solar_pump_kwh_pulpprocessingdiv",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            125,
            4,
            1.45,
            91.6,
            "WaterFootprintDrop_PulpProcessingDiv_solar_pump_kwh_Lot043"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_044",
            "aquifer_stress_idx_villagecollection",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            178,
            5,
            1.6,
            87.1,
            "WaterFootprintDrop_VillageCollection_aquifer_stress_idx_Lot044"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_045",
            "conservation_badge_hydrocoolingbay",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            241,
            1,
            1.75,
            82.6,
            "WaterFootprintDrop_HydroCoolingBay_conservation_badge_Lot045"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_046",
            "drip_vs_flood_save_controlledatmos",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            54,
            2,
            1.9,
            94.4,
            "WaterFootprintDrop_ControlledAtmos_drip_vs_flood_save_Lot046"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_047",
            "liter_per_kg_crop_citycrossdock",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            72,
            3,
            2.05,
            91.6,
            "WaterFootprintDrop_CityCrossDock_liter_per_kg_crop_Lot047"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_048",
            "solar_pump_kwh_kiranamorningdrop",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            100,
            4,
            1.0,
            95.4,
            "WaterFootprintDrop_KiranaMorningDrop_solar_pump_kwh_Lot048"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_049",
            "aquifer_stress_idx_directharvestbox",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            143,
            5,
            1.15,
            91.6,
            "WaterFootprintDrop_DirectHarvestBox_aquifer_stress_idx_Lot049"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_050",
            "conservation_badge_exportphytolane",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            196,
            1,
            1.3,
            87.1,
            "WaterFootprintDrop_ExportPhytoLane_conservation_badge_Lot050"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_051",
            "drip_vs_flood_save_foodbankrecovery",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            259,
            2,
            1.45,
            82.6,
            "WaterFootprintDrop_FoodBankRecovery_drip_vs_flood_save_Lot051"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_052",
            "liter_per_kg_crop_fpoaggregation",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            72,
            3,
            1.6,
            94.4,
            "WaterFootprintDrop_FpoAggregation_liter_per_kg_crop_Lot052"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_053",
            "solar_pump_kwh_packhouseline",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            90,
            4,
            1.75,
            91.6,
            "WaterFootprintDrop_PackhouseLine_solar_pump_kwh_Lot053"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_054",
            "aquifer_stress_idx_reefertrunkline",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            118,
            5,
            1.9,
            95.4,
            "WaterFootprintDrop_ReeferTrunkLine_aquifer_stress_idx_Lot054"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_055",
            "conservation_badge_hyperlocaldarkstore",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            161,
            1,
            2.05,
            91.6,
            "WaterFootprintDrop_HyperlocalDarkStore_conservation_badge_Lot055"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_056",
            "drip_vs_flood_save_horecakitchensupply",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            214,
            2,
            1.0,
            87.1,
            "WaterFootprintDrop_HorecaKitchenSupply_drip_vs_flood_save_Lot056"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_057",
            "liter_per_kg_crop_mandispotauction",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            220,
            3,
            1.15,
            82.6,
            "WaterFootprintDrop_MandiSpotAuction_liter_per_kg_crop_Lot057"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_058",
            "solar_pump_kwh_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            33,
            4,
            1.3,
            94.4,
            "WaterFootprintDrop_PulpProcessingDiv_solar_pump_kwh_Lot058"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_059",
            "aquifer_stress_idx_villagecollection",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            51,
            5,
            1.45,
            91.6,
            "WaterFootprintDrop_VillageCollection_aquifer_stress_idx_Lot059"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_060",
            "conservation_badge_hydrocoolingbay",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            79,
            1,
            1.6,
            95.4,
            "WaterFootprintDrop_HydroCoolingBay_conservation_badge_Lot060"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_061",
            "drip_vs_flood_save_controlledatmos",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            122,
            2,
            1.75,
            91.6,
            "WaterFootprintDrop_ControlledAtmos_drip_vs_flood_save_Lot061"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_062",
            "liter_per_kg_crop_citycrossdock",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            175,
            3,
            1.9,
            87.1,
            "WaterFootprintDrop_CityCrossDock_liter_per_kg_crop_Lot062"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_063",
            "solar_pump_kwh_kiranamorningdrop",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            238,
            4,
            2.05,
            82.6,
            "WaterFootprintDrop_KiranaMorningDrop_solar_pump_kwh_Lot063"
        ));
        return rows;
    }

    private static List<WaterFootprintDropControlSpec> loadDarkStoreStageSpecs() {
        List<WaterFootprintDropControlSpec> rows = new ArrayList<>(22);
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_064",
            "aquifer_stress_idx_controlledatmos",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "BasmatiPaddy_WaterFootprintDrop",
            66,
            5,
            1.0,
            92.8,
            "WaterFootprintDrop_ControlledAtmos_aquifer_stress_idx_Lot064"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_065",
            "conservation_badge_citycrossdock",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "ExoticBerries_WaterFootprintDrop",
            94,
            1,
            1.15,
            89.4,
            "WaterFootprintDrop_CityCrossDock_conservation_badge_Lot065"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_066",
            "drip_vs_flood_save_kiranamorningdrop",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "TableGrapes_WaterFootprintDrop",
            137,
            2,
            1.3,
            92.8,
            "WaterFootprintDrop_KiranaMorningDrop_drip_vs_flood_save_Lot066"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_067",
            "liter_per_kg_crop_directharvestbox",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "HighOilGroundnut_WaterFootprintDrop",
            190,
            3,
            1.45,
            88.3,
            "WaterFootprintDrop_DirectHarvestBox_liter_per_kg_crop_Lot067"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_068",
            "solar_pump_kwh_exportphytolane",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "LeafyGreens_WaterFootprintDrop",
            253,
            4,
            1.6,
            83.8,
            "WaterFootprintDrop_ExportPhytoLane_solar_pump_kwh_Lot068"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_069",
            "aquifer_stress_idx_foodbankrecovery",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "BasmatiPaddy_WaterFootprintDrop",
            66,
            5,
            1.75,
            95.6,
            "WaterFootprintDrop_FoodBankRecovery_aquifer_stress_idx_Lot069"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_070",
            "conservation_badge_fpoaggregation",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "ExoticBerries_WaterFootprintDrop",
            84,
            1,
            1.9,
            92.8,
            "WaterFootprintDrop_FpoAggregation_conservation_badge_Lot070"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_071",
            "drip_vs_flood_save_packhouseline",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "TableGrapes_WaterFootprintDrop",
            112,
            2,
            2.05,
            89.4,
            "WaterFootprintDrop_PackhouseLine_drip_vs_flood_save_Lot071"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_072",
            "liter_per_kg_crop_reefertrunkline",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "HighOilGroundnut_WaterFootprintDrop",
            155,
            3,
            1.0,
            92.8,
            "WaterFootprintDrop_ReeferTrunkLine_liter_per_kg_crop_Lot072"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_073",
            "solar_pump_kwh_hyperlocaldarkstore",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "LeafyGreens_WaterFootprintDrop",
            208,
            4,
            1.15,
            88.3,
            "WaterFootprintDrop_HyperlocalDarkStore_solar_pump_kwh_Lot073"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_074",
            "aquifer_stress_idx_horecakitchensupply",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "BasmatiPaddy_WaterFootprintDrop",
            271,
            5,
            1.3,
            83.8,
            "WaterFootprintDrop_HorecaKitchenSupply_aquifer_stress_idx_Lot074"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_075",
            "conservation_badge_mandispotauction",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "ExoticBerries_WaterFootprintDrop",
            84,
            1,
            1.45,
            95.6,
            "WaterFootprintDrop_MandiSpotAuction_conservation_badge_Lot075"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_076",
            "drip_vs_flood_save_pulpprocessingdiv",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "TableGrapes_WaterFootprintDrop",
            45,
            2,
            1.6,
            92.8,
            "WaterFootprintDrop_PulpProcessingDiv_drip_vs_flood_save_Lot076"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_077",
            "liter_per_kg_crop_villagecollection",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "HighOilGroundnut_WaterFootprintDrop",
            73,
            3,
            1.75,
            89.4,
            "WaterFootprintDrop_VillageCollection_liter_per_kg_crop_Lot077"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_078",
            "solar_pump_kwh_hydrocoolingbay",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "LeafyGreens_WaterFootprintDrop",
            116,
            4,
            1.9,
            92.8,
            "WaterFootprintDrop_HydroCoolingBay_solar_pump_kwh_Lot078"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_079",
            "aquifer_stress_idx_controlledatmos",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "BasmatiPaddy_WaterFootprintDrop",
            169,
            5,
            2.05,
            88.3,
            "WaterFootprintDrop_ControlledAtmos_aquifer_stress_idx_Lot079"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_080",
            "conservation_badge_citycrossdock",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "ExoticBerries_WaterFootprintDrop",
            232,
            1,
            1.0,
            83.8,
            "WaterFootprintDrop_CityCrossDock_conservation_badge_Lot080"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_081",
            "drip_vs_flood_save_kiranamorningdrop",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "TableGrapes_WaterFootprintDrop",
            45,
            2,
            1.15,
            95.6,
            "WaterFootprintDrop_KiranaMorningDrop_drip_vs_flood_save_Lot081"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_082",
            "liter_per_kg_crop_directharvestbox",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "HighOilGroundnut_WaterFootprintDrop",
            63,
            3,
            1.3,
            92.8,
            "WaterFootprintDrop_DirectHarvestBox_liter_per_kg_crop_Lot082"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_083",
            "solar_pump_kwh_exportphytolane",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "LeafyGreens_WaterFootprintDrop",
            91,
            4,
            1.45,
            89.4,
            "WaterFootprintDrop_ExportPhytoLane_solar_pump_kwh_Lot083"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_084",
            "aquifer_stress_idx_foodbankrecovery",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "BasmatiPaddy_WaterFootprintDrop",
            134,
            5,
            1.6,
            92.8,
            "WaterFootprintDrop_FoodBankRecovery_aquifer_stress_idx_Lot084"
        ));
        return rows;
    }

    private static List<WaterFootprintDropControlSpec> loadSettlementStageSpecs() {
        List<WaterFootprintDropControlSpec> rows = new ArrayList<>(22);
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_085",
            "conservation_badge_directharvestbox",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            247,
            1,
            1.75,
            85.0,
            "WaterFootprintDrop_DirectHarvestBox_conservation_badge_Lot085"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_086",
            "drip_vs_flood_save_exportphytolane",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            60,
            2,
            1.9,
            96.8,
            "WaterFootprintDrop_ExportPhytoLane_drip_vs_flood_save_Lot086"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_087",
            "liter_per_kg_crop_foodbankrecovery",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            78,
            3,
            2.05,
            94.0,
            "WaterFootprintDrop_FoodBankRecovery_liter_per_kg_crop_Lot087"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_088",
            "solar_pump_kwh_fpoaggregation",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            106,
            4,
            1.0,
            90.6,
            "WaterFootprintDrop_FpoAggregation_solar_pump_kwh_Lot088"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_089",
            "aquifer_stress_idx_packhouseline",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            149,
            5,
            1.15,
            86.8,
            "WaterFootprintDrop_PackhouseLine_aquifer_stress_idx_Lot089"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_090",
            "conservation_badge_reefertrunkline",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            202,
            1,
            1.3,
            89.5,
            "WaterFootprintDrop_ReeferTrunkLine_conservation_badge_Lot090"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_091",
            "drip_vs_flood_save_hyperlocaldarkstore",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            265,
            2,
            1.45,
            85.0,
            "WaterFootprintDrop_HyperlocalDarkStore_drip_vs_flood_save_Lot091"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_092",
            "liter_per_kg_crop_horecakitchensupply",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            78,
            3,
            1.6,
            96.8,
            "WaterFootprintDrop_HorecaKitchenSupply_liter_per_kg_crop_Lot092"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_093",
            "solar_pump_kwh_mandispotauction",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            96,
            4,
            1.75,
            94.0,
            "WaterFootprintDrop_MandiSpotAuction_solar_pump_kwh_Lot093"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_094",
            "aquifer_stress_idx_pulpprocessingdiv",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            124,
            5,
            1.9,
            90.6,
            "WaterFootprintDrop_PulpProcessingDiv_aquifer_stress_idx_Lot094"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_095",
            "conservation_badge_villagecollection",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            110,
            1,
            2.05,
            86.8,
            "WaterFootprintDrop_VillageCollection_conservation_badge_Lot095"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_096",
            "drip_vs_flood_save_hydrocoolingbay",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            163,
            2,
            1.0,
            89.5,
            "WaterFootprintDrop_HydroCoolingBay_drip_vs_flood_save_Lot096"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_097",
            "liter_per_kg_crop_controlledatmos",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            226,
            3,
            1.15,
            85.0,
            "WaterFootprintDrop_ControlledAtmos_liter_per_kg_crop_Lot097"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_098",
            "solar_pump_kwh_citycrossdock",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            39,
            4,
            1.3,
            96.8,
            "WaterFootprintDrop_CityCrossDock_solar_pump_kwh_Lot098"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_099",
            "aquifer_stress_idx_kiranamorningdrop",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            57,
            5,
            1.45,
            94.0,
            "WaterFootprintDrop_KiranaMorningDrop_aquifer_stress_idx_Lot099"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_100",
            "conservation_badge_directharvestbox",
            "UPI_T1_SETTLE_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            85,
            1,
            1.6,
            90.6,
            "WaterFootprintDrop_DirectHarvestBox_conservation_badge_Lot100"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_drip_vs_flood_save_101",
            "drip_vs_flood_save_exportphytolane",
            "IOT_LORA_POLL_WATERFOOTPRINTDROP",
            "SpiceCardamom_WaterFootprintDrop",
            128,
            2,
            1.75,
            86.8,
            "WaterFootprintDrop_ExportPhytoLane_drip_vs_flood_save_Lot101"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_liter_per_kg_crop_102",
            "liter_per_kg_crop_foodbankrecovery",
            "VRP_MILK_RUN_WATERFOOTPRINTDROP",
            "CitrusOrchards_WaterFootprintDrop",
            181,
            3,
            1.9,
            89.5,
            "WaterFootprintDrop_FoodBankRecovery_liter_per_kg_crop_Lot102"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_solar_pump_kwh_103",
            "solar_pump_kwh_fpoaggregation",
            "COA_MRL_ASSAY_WATERFOOTPRINTDROP",
            "A2DairyColdChain_WaterFootprintDrop",
            244,
            4,
            2.05,
            85.0,
            "WaterFootprintDrop_FpoAggregation_solar_pump_kwh_Lot103"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_aquifer_stress_idx_104",
            "aquifer_stress_idx_packhouseline",
            "COLD_CHAIN_2_4C_WATERFOOTPRINTDROP",
            "SolanaceousVeg_WaterFootprintDrop",
            57,
            5,
            1.0,
            96.8,
            "WaterFootprintDrop_PackhouseLine_aquifer_stress_idx_Lot104"
        ));
        rows.add(new WaterFootprintDropControlSpec(
            "ac_water_footprint_drop_conservation_badge_105",
            "conservation_badge_reefertrunkline",
            "FEFO_LOT_LOCK_WATERFOOTPRINTDROP",
            "DurumWheat_WaterFootprintDrop",
            75,
            1,
            1.15,
            94.0,
            "WaterFootprintDrop_ReeferTrunkLine_conservation_badge_Lot105"
        ));
        return rows;
    }

    public double computeWaterFootprintDropDripVsFloodSaveYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WaterFootprintDrop.drip_vs_flood_save");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWaterFootprintDropLiterPerKgCropYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WaterFootprintDrop.liter_per_kg_crop");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWaterFootprintDropSolarPumpKwhYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WaterFootprintDrop.solar_pump_kwh");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWaterFootprintDropAquiferStressIdxYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WaterFootprintDrop.aquifer_stress_idx");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWaterFootprintDropConservationBadgeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WaterFootprintDrop.conservation_badge");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
