package com.agriconnect.supplychain.producerregistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LandParcelPolygonChainEngine {

    public record LandParcelPolygonControlSpec(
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

    public record LandParcelPolygonComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<LandParcelPolygonControlSpec> exceptionsFound
    ) {}

    private final Map<String, LandParcelPolygonControlSpec> specLedger = new LinkedHashMap<>();

    public LandParcelPolygonChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<LandParcelPolygonControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public LandParcelPolygonComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<LandParcelPolygonControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new LandParcelPolygonComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<LandParcelPolygonControlSpec> loadHarvestStageSpecs() {
        List<LandParcelPolygonControlSpec> rows = new ArrayList<>(22);
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_001",
            "survey_geo_fencing_fpoaggregation",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            48,
            2,
            1.15,
            96.4,
            "LandParcelPolygon_FpoAggregation_survey_geo_fencing_Lot001"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_002",
            "acreage_shoelace_packhouseline",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            76,
            3,
            1.3,
            93.0,
            "LandParcelPolygon_PackhouseLine_acreage_shoelace_Lot002"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_003",
            "crop_season_kharif_reefertrunkline",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            119,
            4,
            1.45,
            89.2,
            "LandParcelPolygon_ReeferTrunkLine_crop_season_kharif_Lot003"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_004",
            "soil_zone_map_hyperlocaldarkstore",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            172,
            5,
            1.6,
            84.7,
            "LandParcelPolygon_HyperlocalDarkStore_soil_zone_map_Lot004"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_005",
            "lease_deed_ok_horecakitchensupply",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            235,
            1,
            1.75,
            80.2,
            "LandParcelPolygon_HorecaKitchenSupply_lease_deed_ok_Lot005"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_006",
            "survey_geo_fencing_mandispotauction",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            48,
            2,
            1.9,
            97.0,
            "LandParcelPolygon_MandiSpotAuction_survey_geo_fencing_Lot006"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_007",
            "acreage_shoelace_pulpprocessingdiv",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            66,
            3,
            2.05,
            96.4,
            "LandParcelPolygon_PulpProcessingDiv_acreage_shoelace_Lot007"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_008",
            "crop_season_kharif_villagecollection",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            94,
            4,
            1.0,
            93.0,
            "LandParcelPolygon_VillageCollection_crop_season_kharif_Lot008"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_009",
            "soil_zone_map_hydrocoolingbay",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            137,
            5,
            1.15,
            89.2,
            "LandParcelPolygon_HydroCoolingBay_soil_zone_map_Lot009"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_010",
            "lease_deed_ok_controlledatmos",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            190,
            1,
            1.3,
            84.7,
            "LandParcelPolygon_ControlledAtmos_lease_deed_ok_Lot010"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_011",
            "survey_geo_fencing_citycrossdock",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            253,
            2,
            1.45,
            80.2,
            "LandParcelPolygon_CityCrossDock_survey_geo_fencing_Lot011"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_012",
            "acreage_shoelace_kiranamorningdrop",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            66,
            3,
            1.6,
            97.0,
            "LandParcelPolygon_KiranaMorningDrop_acreage_shoelace_Lot012"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_013",
            "crop_season_kharif_directharvestbox",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            84,
            4,
            1.75,
            96.4,
            "LandParcelPolygon_DirectHarvestBox_crop_season_kharif_Lot013"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_014",
            "soil_zone_map_exportphytolane",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            112,
            5,
            1.9,
            93.0,
            "LandParcelPolygon_ExportPhytoLane_soil_zone_map_Lot014"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_015",
            "lease_deed_ok_foodbankrecovery",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            155,
            1,
            2.05,
            89.2,
            "LandParcelPolygon_FoodBankRecovery_lease_deed_ok_Lot015"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_016",
            "survey_geo_fencing_fpoaggregation",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            208,
            2,
            1.0,
            84.7,
            "LandParcelPolygon_FpoAggregation_survey_geo_fencing_Lot016"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_017",
            "acreage_shoelace_packhouseline",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            271,
            3,
            1.15,
            80.2,
            "LandParcelPolygon_PackhouseLine_acreage_shoelace_Lot017"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_018",
            "crop_season_kharif_reefertrunkline",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            84,
            4,
            1.3,
            97.0,
            "LandParcelPolygon_ReeferTrunkLine_crop_season_kharif_Lot018"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_019",
            "soil_zone_map_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            45,
            5,
            1.45,
            96.4,
            "LandParcelPolygon_HyperlocalDarkStore_soil_zone_map_Lot019"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_020",
            "lease_deed_ok_horecakitchensupply",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            73,
            1,
            1.6,
            93.0,
            "LandParcelPolygon_HorecaKitchenSupply_lease_deed_ok_Lot020"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_021",
            "survey_geo_fencing_mandispotauction",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            116,
            2,
            1.75,
            89.2,
            "LandParcelPolygon_MandiSpotAuction_survey_geo_fencing_Lot021"
        ));
        return rows;
    }

    private static List<LandParcelPolygonControlSpec> loadSortingStageSpecs() {
        List<LandParcelPolygonControlSpec> rows = new ArrayList<>(22);
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_022",
            "acreage_shoelace_hyperlocaldarkstore",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "TableGrapes_LandParcelPolygon",
            229,
            3,
            1.9,
            81.4,
            "LandParcelPolygon_HyperlocalDarkStore_acreage_shoelace_Lot022"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_023",
            "crop_season_kharif_horecakitchensupply",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "HighOilGroundnut_LandParcelPolygon",
            42,
            4,
            2.05,
            93.2,
            "LandParcelPolygon_HorecaKitchenSupply_crop_season_kharif_Lot023"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_024",
            "soil_zone_map_mandispotauction",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "LeafyGreens_LandParcelPolygon",
            60,
            5,
            1.0,
            97.0,
            "LandParcelPolygon_MandiSpotAuction_soil_zone_map_Lot024"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_025",
            "lease_deed_ok_pulpprocessingdiv",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "BasmatiPaddy_LandParcelPolygon",
            88,
            1,
            1.15,
            94.2,
            "LandParcelPolygon_PulpProcessingDiv_lease_deed_ok_Lot025"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_026",
            "survey_geo_fencing_villagecollection",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "ExoticBerries_LandParcelPolygon",
            131,
            2,
            1.3,
            90.4,
            "LandParcelPolygon_VillageCollection_survey_geo_fencing_Lot026"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_027",
            "acreage_shoelace_hydrocoolingbay",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "TableGrapes_LandParcelPolygon",
            184,
            3,
            1.45,
            85.9,
            "LandParcelPolygon_HydroCoolingBay_acreage_shoelace_Lot027"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_028",
            "crop_season_kharif_controlledatmos",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "HighOilGroundnut_LandParcelPolygon",
            247,
            4,
            1.6,
            81.4,
            "LandParcelPolygon_ControlledAtmos_crop_season_kharif_Lot028"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_029",
            "soil_zone_map_citycrossdock",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "LeafyGreens_LandParcelPolygon",
            60,
            5,
            1.75,
            93.2,
            "LandParcelPolygon_CityCrossDock_soil_zone_map_Lot029"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_030",
            "lease_deed_ok_kiranamorningdrop",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "BasmatiPaddy_LandParcelPolygon",
            78,
            1,
            1.9,
            97.0,
            "LandParcelPolygon_KiranaMorningDrop_lease_deed_ok_Lot030"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_031",
            "survey_geo_fencing_directharvestbox",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "ExoticBerries_LandParcelPolygon",
            106,
            2,
            2.05,
            94.2,
            "LandParcelPolygon_DirectHarvestBox_survey_geo_fencing_Lot031"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_032",
            "acreage_shoelace_exportphytolane",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "TableGrapes_LandParcelPolygon",
            149,
            3,
            1.0,
            90.4,
            "LandParcelPolygon_ExportPhytoLane_acreage_shoelace_Lot032"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_033",
            "crop_season_kharif_foodbankrecovery",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "HighOilGroundnut_LandParcelPolygon",
            202,
            4,
            1.15,
            85.9,
            "LandParcelPolygon_FoodBankRecovery_crop_season_kharif_Lot033"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_034",
            "soil_zone_map_fpoaggregation",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "LeafyGreens_LandParcelPolygon",
            265,
            5,
            1.3,
            81.4,
            "LandParcelPolygon_FpoAggregation_soil_zone_map_Lot034"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_035",
            "lease_deed_ok_packhouseline",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "BasmatiPaddy_LandParcelPolygon",
            78,
            1,
            1.45,
            93.2,
            "LandParcelPolygon_PackhouseLine_lease_deed_ok_Lot035"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_036",
            "survey_geo_fencing_reefertrunkline",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "ExoticBerries_LandParcelPolygon",
            96,
            2,
            1.6,
            97.0,
            "LandParcelPolygon_ReeferTrunkLine_survey_geo_fencing_Lot036"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_037",
            "acreage_shoelace_hyperlocaldarkstore",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "TableGrapes_LandParcelPolygon",
            124,
            3,
            1.75,
            94.2,
            "LandParcelPolygon_HyperlocalDarkStore_acreage_shoelace_Lot037"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_038",
            "crop_season_kharif_horecakitchensupply",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "HighOilGroundnut_LandParcelPolygon",
            110,
            4,
            1.9,
            90.4,
            "LandParcelPolygon_HorecaKitchenSupply_crop_season_kharif_Lot038"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_039",
            "soil_zone_map_mandispotauction",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "LeafyGreens_LandParcelPolygon",
            163,
            5,
            2.05,
            85.9,
            "LandParcelPolygon_MandiSpotAuction_soil_zone_map_Lot039"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_040",
            "lease_deed_ok_pulpprocessingdiv",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "BasmatiPaddy_LandParcelPolygon",
            226,
            1,
            1.0,
            81.4,
            "LandParcelPolygon_PulpProcessingDiv_lease_deed_ok_Lot040"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_041",
            "survey_geo_fencing_villagecollection",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "ExoticBerries_LandParcelPolygon",
            39,
            2,
            1.15,
            93.2,
            "LandParcelPolygon_VillageCollection_survey_geo_fencing_Lot041"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_042",
            "acreage_shoelace_hydrocoolingbay",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "TableGrapes_LandParcelPolygon",
            57,
            3,
            1.3,
            97.0,
            "LandParcelPolygon_HydroCoolingBay_acreage_shoelace_Lot042"
        ));
        return rows;
    }

    private static List<LandParcelPolygonControlSpec> loadColdTransitStageSpecs() {
        List<LandParcelPolygonControlSpec> rows = new ArrayList<>(22);
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_043",
            "crop_season_kharif_pulpprocessingdiv",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            125,
            4,
            1.45,
            91.6,
            "LandParcelPolygon_PulpProcessingDiv_crop_season_kharif_Lot043"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_044",
            "soil_zone_map_villagecollection",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            178,
            5,
            1.6,
            87.1,
            "LandParcelPolygon_VillageCollection_soil_zone_map_Lot044"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_045",
            "lease_deed_ok_hydrocoolingbay",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            241,
            1,
            1.75,
            82.6,
            "LandParcelPolygon_HydroCoolingBay_lease_deed_ok_Lot045"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_046",
            "survey_geo_fencing_controlledatmos",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            54,
            2,
            1.9,
            94.4,
            "LandParcelPolygon_ControlledAtmos_survey_geo_fencing_Lot046"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_047",
            "acreage_shoelace_citycrossdock",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            72,
            3,
            2.05,
            91.6,
            "LandParcelPolygon_CityCrossDock_acreage_shoelace_Lot047"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_048",
            "crop_season_kharif_kiranamorningdrop",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            100,
            4,
            1.0,
            95.4,
            "LandParcelPolygon_KiranaMorningDrop_crop_season_kharif_Lot048"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_049",
            "soil_zone_map_directharvestbox",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            143,
            5,
            1.15,
            91.6,
            "LandParcelPolygon_DirectHarvestBox_soil_zone_map_Lot049"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_050",
            "lease_deed_ok_exportphytolane",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            196,
            1,
            1.3,
            87.1,
            "LandParcelPolygon_ExportPhytoLane_lease_deed_ok_Lot050"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_051",
            "survey_geo_fencing_foodbankrecovery",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            259,
            2,
            1.45,
            82.6,
            "LandParcelPolygon_FoodBankRecovery_survey_geo_fencing_Lot051"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_052",
            "acreage_shoelace_fpoaggregation",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            72,
            3,
            1.6,
            94.4,
            "LandParcelPolygon_FpoAggregation_acreage_shoelace_Lot052"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_053",
            "crop_season_kharif_packhouseline",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            90,
            4,
            1.75,
            91.6,
            "LandParcelPolygon_PackhouseLine_crop_season_kharif_Lot053"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_054",
            "soil_zone_map_reefertrunkline",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            118,
            5,
            1.9,
            95.4,
            "LandParcelPolygon_ReeferTrunkLine_soil_zone_map_Lot054"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_055",
            "lease_deed_ok_hyperlocaldarkstore",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            161,
            1,
            2.05,
            91.6,
            "LandParcelPolygon_HyperlocalDarkStore_lease_deed_ok_Lot055"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_056",
            "survey_geo_fencing_horecakitchensupply",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            214,
            2,
            1.0,
            87.1,
            "LandParcelPolygon_HorecaKitchenSupply_survey_geo_fencing_Lot056"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_057",
            "acreage_shoelace_mandispotauction",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            220,
            3,
            1.15,
            82.6,
            "LandParcelPolygon_MandiSpotAuction_acreage_shoelace_Lot057"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_058",
            "crop_season_kharif_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            33,
            4,
            1.3,
            94.4,
            "LandParcelPolygon_PulpProcessingDiv_crop_season_kharif_Lot058"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_059",
            "soil_zone_map_villagecollection",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            51,
            5,
            1.45,
            91.6,
            "LandParcelPolygon_VillageCollection_soil_zone_map_Lot059"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_060",
            "lease_deed_ok_hydrocoolingbay",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            79,
            1,
            1.6,
            95.4,
            "LandParcelPolygon_HydroCoolingBay_lease_deed_ok_Lot060"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_061",
            "survey_geo_fencing_controlledatmos",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            122,
            2,
            1.75,
            91.6,
            "LandParcelPolygon_ControlledAtmos_survey_geo_fencing_Lot061"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_062",
            "acreage_shoelace_citycrossdock",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            175,
            3,
            1.9,
            87.1,
            "LandParcelPolygon_CityCrossDock_acreage_shoelace_Lot062"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_063",
            "crop_season_kharif_kiranamorningdrop",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            238,
            4,
            2.05,
            82.6,
            "LandParcelPolygon_KiranaMorningDrop_crop_season_kharif_Lot063"
        ));
        return rows;
    }

    private static List<LandParcelPolygonControlSpec> loadDarkStoreStageSpecs() {
        List<LandParcelPolygonControlSpec> rows = new ArrayList<>(22);
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_064",
            "soil_zone_map_controlledatmos",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "BasmatiPaddy_LandParcelPolygon",
            66,
            5,
            1.0,
            92.8,
            "LandParcelPolygon_ControlledAtmos_soil_zone_map_Lot064"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_065",
            "lease_deed_ok_citycrossdock",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "ExoticBerries_LandParcelPolygon",
            94,
            1,
            1.15,
            89.4,
            "LandParcelPolygon_CityCrossDock_lease_deed_ok_Lot065"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_066",
            "survey_geo_fencing_kiranamorningdrop",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "TableGrapes_LandParcelPolygon",
            137,
            2,
            1.3,
            92.8,
            "LandParcelPolygon_KiranaMorningDrop_survey_geo_fencing_Lot066"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_067",
            "acreage_shoelace_directharvestbox",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "HighOilGroundnut_LandParcelPolygon",
            190,
            3,
            1.45,
            88.3,
            "LandParcelPolygon_DirectHarvestBox_acreage_shoelace_Lot067"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_068",
            "crop_season_kharif_exportphytolane",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "LeafyGreens_LandParcelPolygon",
            253,
            4,
            1.6,
            83.8,
            "LandParcelPolygon_ExportPhytoLane_crop_season_kharif_Lot068"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_069",
            "soil_zone_map_foodbankrecovery",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "BasmatiPaddy_LandParcelPolygon",
            66,
            5,
            1.75,
            95.6,
            "LandParcelPolygon_FoodBankRecovery_soil_zone_map_Lot069"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_070",
            "lease_deed_ok_fpoaggregation",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "ExoticBerries_LandParcelPolygon",
            84,
            1,
            1.9,
            92.8,
            "LandParcelPolygon_FpoAggregation_lease_deed_ok_Lot070"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_071",
            "survey_geo_fencing_packhouseline",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "TableGrapes_LandParcelPolygon",
            112,
            2,
            2.05,
            89.4,
            "LandParcelPolygon_PackhouseLine_survey_geo_fencing_Lot071"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_072",
            "acreage_shoelace_reefertrunkline",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "HighOilGroundnut_LandParcelPolygon",
            155,
            3,
            1.0,
            92.8,
            "LandParcelPolygon_ReeferTrunkLine_acreage_shoelace_Lot072"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_073",
            "crop_season_kharif_hyperlocaldarkstore",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "LeafyGreens_LandParcelPolygon",
            208,
            4,
            1.15,
            88.3,
            "LandParcelPolygon_HyperlocalDarkStore_crop_season_kharif_Lot073"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_074",
            "soil_zone_map_horecakitchensupply",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "BasmatiPaddy_LandParcelPolygon",
            271,
            5,
            1.3,
            83.8,
            "LandParcelPolygon_HorecaKitchenSupply_soil_zone_map_Lot074"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_075",
            "lease_deed_ok_mandispotauction",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "ExoticBerries_LandParcelPolygon",
            84,
            1,
            1.45,
            95.6,
            "LandParcelPolygon_MandiSpotAuction_lease_deed_ok_Lot075"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_076",
            "survey_geo_fencing_pulpprocessingdiv",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "TableGrapes_LandParcelPolygon",
            45,
            2,
            1.6,
            92.8,
            "LandParcelPolygon_PulpProcessingDiv_survey_geo_fencing_Lot076"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_077",
            "acreage_shoelace_villagecollection",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "HighOilGroundnut_LandParcelPolygon",
            73,
            3,
            1.75,
            89.4,
            "LandParcelPolygon_VillageCollection_acreage_shoelace_Lot077"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_078",
            "crop_season_kharif_hydrocoolingbay",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "LeafyGreens_LandParcelPolygon",
            116,
            4,
            1.9,
            92.8,
            "LandParcelPolygon_HydroCoolingBay_crop_season_kharif_Lot078"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_079",
            "soil_zone_map_controlledatmos",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "BasmatiPaddy_LandParcelPolygon",
            169,
            5,
            2.05,
            88.3,
            "LandParcelPolygon_ControlledAtmos_soil_zone_map_Lot079"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_080",
            "lease_deed_ok_citycrossdock",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "ExoticBerries_LandParcelPolygon",
            232,
            1,
            1.0,
            83.8,
            "LandParcelPolygon_CityCrossDock_lease_deed_ok_Lot080"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_081",
            "survey_geo_fencing_kiranamorningdrop",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "TableGrapes_LandParcelPolygon",
            45,
            2,
            1.15,
            95.6,
            "LandParcelPolygon_KiranaMorningDrop_survey_geo_fencing_Lot081"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_082",
            "acreage_shoelace_directharvestbox",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "HighOilGroundnut_LandParcelPolygon",
            63,
            3,
            1.3,
            92.8,
            "LandParcelPolygon_DirectHarvestBox_acreage_shoelace_Lot082"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_083",
            "crop_season_kharif_exportphytolane",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "LeafyGreens_LandParcelPolygon",
            91,
            4,
            1.45,
            89.4,
            "LandParcelPolygon_ExportPhytoLane_crop_season_kharif_Lot083"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_084",
            "soil_zone_map_foodbankrecovery",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "BasmatiPaddy_LandParcelPolygon",
            134,
            5,
            1.6,
            92.8,
            "LandParcelPolygon_FoodBankRecovery_soil_zone_map_Lot084"
        ));
        return rows;
    }

    private static List<LandParcelPolygonControlSpec> loadSettlementStageSpecs() {
        List<LandParcelPolygonControlSpec> rows = new ArrayList<>(22);
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_085",
            "lease_deed_ok_directharvestbox",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            247,
            1,
            1.75,
            85.0,
            "LandParcelPolygon_DirectHarvestBox_lease_deed_ok_Lot085"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_086",
            "survey_geo_fencing_exportphytolane",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            60,
            2,
            1.9,
            96.8,
            "LandParcelPolygon_ExportPhytoLane_survey_geo_fencing_Lot086"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_087",
            "acreage_shoelace_foodbankrecovery",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            78,
            3,
            2.05,
            94.0,
            "LandParcelPolygon_FoodBankRecovery_acreage_shoelace_Lot087"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_088",
            "crop_season_kharif_fpoaggregation",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            106,
            4,
            1.0,
            90.6,
            "LandParcelPolygon_FpoAggregation_crop_season_kharif_Lot088"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_089",
            "soil_zone_map_packhouseline",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            149,
            5,
            1.15,
            86.8,
            "LandParcelPolygon_PackhouseLine_soil_zone_map_Lot089"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_090",
            "lease_deed_ok_reefertrunkline",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            202,
            1,
            1.3,
            89.5,
            "LandParcelPolygon_ReeferTrunkLine_lease_deed_ok_Lot090"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_091",
            "survey_geo_fencing_hyperlocaldarkstore",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            265,
            2,
            1.45,
            85.0,
            "LandParcelPolygon_HyperlocalDarkStore_survey_geo_fencing_Lot091"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_092",
            "acreage_shoelace_horecakitchensupply",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            78,
            3,
            1.6,
            96.8,
            "LandParcelPolygon_HorecaKitchenSupply_acreage_shoelace_Lot092"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_093",
            "crop_season_kharif_mandispotauction",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            96,
            4,
            1.75,
            94.0,
            "LandParcelPolygon_MandiSpotAuction_crop_season_kharif_Lot093"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_094",
            "soil_zone_map_pulpprocessingdiv",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            124,
            5,
            1.9,
            90.6,
            "LandParcelPolygon_PulpProcessingDiv_soil_zone_map_Lot094"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_095",
            "lease_deed_ok_villagecollection",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            110,
            1,
            2.05,
            86.8,
            "LandParcelPolygon_VillageCollection_lease_deed_ok_Lot095"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_096",
            "survey_geo_fencing_hydrocoolingbay",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            163,
            2,
            1.0,
            89.5,
            "LandParcelPolygon_HydroCoolingBay_survey_geo_fencing_Lot096"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_097",
            "acreage_shoelace_controlledatmos",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            226,
            3,
            1.15,
            85.0,
            "LandParcelPolygon_ControlledAtmos_acreage_shoelace_Lot097"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_098",
            "crop_season_kharif_citycrossdock",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            39,
            4,
            1.3,
            96.8,
            "LandParcelPolygon_CityCrossDock_crop_season_kharif_Lot098"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_099",
            "soil_zone_map_kiranamorningdrop",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            57,
            5,
            1.45,
            94.0,
            "LandParcelPolygon_KiranaMorningDrop_soil_zone_map_Lot099"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_100",
            "lease_deed_ok_directharvestbox",
            "UPI_T1_SETTLE_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            85,
            1,
            1.6,
            90.6,
            "LandParcelPolygon_DirectHarvestBox_lease_deed_ok_Lot100"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_survey_geo_fencing_101",
            "survey_geo_fencing_exportphytolane",
            "IOT_LORA_POLL_LANDPARCELPOLYGON",
            "SpiceCardamom_LandParcelPolygon",
            128,
            2,
            1.75,
            86.8,
            "LandParcelPolygon_ExportPhytoLane_survey_geo_fencing_Lot101"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_acreage_shoelace_102",
            "acreage_shoelace_foodbankrecovery",
            "VRP_MILK_RUN_LANDPARCELPOLYGON",
            "CitrusOrchards_LandParcelPolygon",
            181,
            3,
            1.9,
            89.5,
            "LandParcelPolygon_FoodBankRecovery_acreage_shoelace_Lot102"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_crop_season_kharif_103",
            "crop_season_kharif_fpoaggregation",
            "COA_MRL_ASSAY_LANDPARCELPOLYGON",
            "A2DairyColdChain_LandParcelPolygon",
            244,
            4,
            2.05,
            85.0,
            "LandParcelPolygon_FpoAggregation_crop_season_kharif_Lot103"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_soil_zone_map_104",
            "soil_zone_map_packhouseline",
            "COLD_CHAIN_2_4C_LANDPARCELPOLYGON",
            "SolanaceousVeg_LandParcelPolygon",
            57,
            5,
            1.0,
            96.8,
            "LandParcelPolygon_PackhouseLine_soil_zone_map_Lot104"
        ));
        rows.add(new LandParcelPolygonControlSpec(
            "ac_land_parcel_polygon_lease_deed_ok_105",
            "lease_deed_ok_reefertrunkline",
            "FEFO_LOT_LOCK_LANDPARCELPOLYGON",
            "DurumWheat_LandParcelPolygon",
            75,
            1,
            1.15,
            94.0,
            "LandParcelPolygon_ReeferTrunkLine_lease_deed_ok_Lot105"
        ));
        return rows;
    }

    public double computeLandParcelPolygonSurveyGeoFencingYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LandParcelPolygon.survey_geo_fencing");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLandParcelPolygonAcreageShoelaceYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LandParcelPolygon.acreage_shoelace");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLandParcelPolygonCropSeasonKharifYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LandParcelPolygon.crop_season_kharif");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLandParcelPolygonSoilZoneMapYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LandParcelPolygon.soil_zone_map");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLandParcelPolygonLeaseDeedOkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LandParcelPolygon.lease_deed_ok");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
