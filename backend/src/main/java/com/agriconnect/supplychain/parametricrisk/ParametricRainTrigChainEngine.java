package com.agriconnect.supplychain.parametricrisk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ParametricRainTrigChainEngine {

    public record ParametricRainTrigControlSpec(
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

    public record ParametricRainTrigComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ParametricRainTrigControlSpec> exceptionsFound
    ) {}

    private final Map<String, ParametricRainTrigControlSpec> specLedger = new LinkedHashMap<>();

    public ParametricRainTrigChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ParametricRainTrigControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ParametricRainTrigComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ParametricRainTrigControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ParametricRainTrigComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ParametricRainTrigControlSpec> loadHarvestStageSpecs() {
        List<ParametricRainTrigControlSpec> rows = new ArrayList<>(22);
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_001",
            "aws_rain_deficit_fpoaggregation",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            48,
            2,
            1.15,
            96.4,
            "ParametricRainTrig_FpoAggregation_aws_rain_deficit_Lot001"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_002",
            "consecutive_dry_14_packhouseline",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            76,
            3,
            1.3,
            93.0,
            "ParametricRainTrig_PackhouseLine_consecutive_dry_14_Lot002"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_003",
            "excess_monsoon_mm_reefertrunkline",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            119,
            4,
            1.45,
            89.2,
            "ParametricRainTrig_ReeferTrunkLine_excess_monsoon_mm_Lot003"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_004",
            "satellite_chirps_hyperlocaldarkstore",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            172,
            5,
            1.6,
            84.7,
            "ParametricRainTrig_HyperlocalDarkStore_satellite_chirps_Lot004"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_005",
            "auto_claim_mint_horecakitchensupply",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            235,
            1,
            1.75,
            80.2,
            "ParametricRainTrig_HorecaKitchenSupply_auto_claim_mint_Lot005"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_006",
            "aws_rain_deficit_mandispotauction",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            48,
            2,
            1.9,
            97.0,
            "ParametricRainTrig_MandiSpotAuction_aws_rain_deficit_Lot006"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_007",
            "consecutive_dry_14_pulpprocessingdiv",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            66,
            3,
            2.05,
            96.4,
            "ParametricRainTrig_PulpProcessingDiv_consecutive_dry_14_Lot007"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_008",
            "excess_monsoon_mm_villagecollection",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            94,
            4,
            1.0,
            93.0,
            "ParametricRainTrig_VillageCollection_excess_monsoon_mm_Lot008"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_009",
            "satellite_chirps_hydrocoolingbay",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            137,
            5,
            1.15,
            89.2,
            "ParametricRainTrig_HydroCoolingBay_satellite_chirps_Lot009"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_010",
            "auto_claim_mint_controlledatmos",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            190,
            1,
            1.3,
            84.7,
            "ParametricRainTrig_ControlledAtmos_auto_claim_mint_Lot010"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_011",
            "aws_rain_deficit_citycrossdock",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            253,
            2,
            1.45,
            80.2,
            "ParametricRainTrig_CityCrossDock_aws_rain_deficit_Lot011"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_012",
            "consecutive_dry_14_kiranamorningdrop",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            66,
            3,
            1.6,
            97.0,
            "ParametricRainTrig_KiranaMorningDrop_consecutive_dry_14_Lot012"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_013",
            "excess_monsoon_mm_directharvestbox",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            84,
            4,
            1.75,
            96.4,
            "ParametricRainTrig_DirectHarvestBox_excess_monsoon_mm_Lot013"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_014",
            "satellite_chirps_exportphytolane",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            112,
            5,
            1.9,
            93.0,
            "ParametricRainTrig_ExportPhytoLane_satellite_chirps_Lot014"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_015",
            "auto_claim_mint_foodbankrecovery",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            155,
            1,
            2.05,
            89.2,
            "ParametricRainTrig_FoodBankRecovery_auto_claim_mint_Lot015"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_016",
            "aws_rain_deficit_fpoaggregation",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            208,
            2,
            1.0,
            84.7,
            "ParametricRainTrig_FpoAggregation_aws_rain_deficit_Lot016"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_017",
            "consecutive_dry_14_packhouseline",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            271,
            3,
            1.15,
            80.2,
            "ParametricRainTrig_PackhouseLine_consecutive_dry_14_Lot017"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_018",
            "excess_monsoon_mm_reefertrunkline",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            84,
            4,
            1.3,
            97.0,
            "ParametricRainTrig_ReeferTrunkLine_excess_monsoon_mm_Lot018"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_019",
            "satellite_chirps_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            45,
            5,
            1.45,
            96.4,
            "ParametricRainTrig_HyperlocalDarkStore_satellite_chirps_Lot019"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_020",
            "auto_claim_mint_horecakitchensupply",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            73,
            1,
            1.6,
            93.0,
            "ParametricRainTrig_HorecaKitchenSupply_auto_claim_mint_Lot020"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_021",
            "aws_rain_deficit_mandispotauction",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            116,
            2,
            1.75,
            89.2,
            "ParametricRainTrig_MandiSpotAuction_aws_rain_deficit_Lot021"
        ));
        return rows;
    }

    private static List<ParametricRainTrigControlSpec> loadSortingStageSpecs() {
        List<ParametricRainTrigControlSpec> rows = new ArrayList<>(22);
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_022",
            "consecutive_dry_14_hyperlocaldarkstore",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "TableGrapes_ParametricRainTrig",
            229,
            3,
            1.9,
            81.4,
            "ParametricRainTrig_HyperlocalDarkStore_consecutive_dry_14_Lot022"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_023",
            "excess_monsoon_mm_horecakitchensupply",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "HighOilGroundnut_ParametricRainTrig",
            42,
            4,
            2.05,
            93.2,
            "ParametricRainTrig_HorecaKitchenSupply_excess_monsoon_mm_Lot023"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_024",
            "satellite_chirps_mandispotauction",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "LeafyGreens_ParametricRainTrig",
            60,
            5,
            1.0,
            97.0,
            "ParametricRainTrig_MandiSpotAuction_satellite_chirps_Lot024"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_025",
            "auto_claim_mint_pulpprocessingdiv",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "BasmatiPaddy_ParametricRainTrig",
            88,
            1,
            1.15,
            94.2,
            "ParametricRainTrig_PulpProcessingDiv_auto_claim_mint_Lot025"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_026",
            "aws_rain_deficit_villagecollection",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "ExoticBerries_ParametricRainTrig",
            131,
            2,
            1.3,
            90.4,
            "ParametricRainTrig_VillageCollection_aws_rain_deficit_Lot026"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_027",
            "consecutive_dry_14_hydrocoolingbay",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "TableGrapes_ParametricRainTrig",
            184,
            3,
            1.45,
            85.9,
            "ParametricRainTrig_HydroCoolingBay_consecutive_dry_14_Lot027"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_028",
            "excess_monsoon_mm_controlledatmos",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "HighOilGroundnut_ParametricRainTrig",
            247,
            4,
            1.6,
            81.4,
            "ParametricRainTrig_ControlledAtmos_excess_monsoon_mm_Lot028"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_029",
            "satellite_chirps_citycrossdock",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "LeafyGreens_ParametricRainTrig",
            60,
            5,
            1.75,
            93.2,
            "ParametricRainTrig_CityCrossDock_satellite_chirps_Lot029"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_030",
            "auto_claim_mint_kiranamorningdrop",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "BasmatiPaddy_ParametricRainTrig",
            78,
            1,
            1.9,
            97.0,
            "ParametricRainTrig_KiranaMorningDrop_auto_claim_mint_Lot030"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_031",
            "aws_rain_deficit_directharvestbox",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "ExoticBerries_ParametricRainTrig",
            106,
            2,
            2.05,
            94.2,
            "ParametricRainTrig_DirectHarvestBox_aws_rain_deficit_Lot031"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_032",
            "consecutive_dry_14_exportphytolane",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "TableGrapes_ParametricRainTrig",
            149,
            3,
            1.0,
            90.4,
            "ParametricRainTrig_ExportPhytoLane_consecutive_dry_14_Lot032"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_033",
            "excess_monsoon_mm_foodbankrecovery",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "HighOilGroundnut_ParametricRainTrig",
            202,
            4,
            1.15,
            85.9,
            "ParametricRainTrig_FoodBankRecovery_excess_monsoon_mm_Lot033"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_034",
            "satellite_chirps_fpoaggregation",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "LeafyGreens_ParametricRainTrig",
            265,
            5,
            1.3,
            81.4,
            "ParametricRainTrig_FpoAggregation_satellite_chirps_Lot034"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_035",
            "auto_claim_mint_packhouseline",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "BasmatiPaddy_ParametricRainTrig",
            78,
            1,
            1.45,
            93.2,
            "ParametricRainTrig_PackhouseLine_auto_claim_mint_Lot035"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_036",
            "aws_rain_deficit_reefertrunkline",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "ExoticBerries_ParametricRainTrig",
            96,
            2,
            1.6,
            97.0,
            "ParametricRainTrig_ReeferTrunkLine_aws_rain_deficit_Lot036"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_037",
            "consecutive_dry_14_hyperlocaldarkstore",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "TableGrapes_ParametricRainTrig",
            124,
            3,
            1.75,
            94.2,
            "ParametricRainTrig_HyperlocalDarkStore_consecutive_dry_14_Lot037"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_038",
            "excess_monsoon_mm_horecakitchensupply",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "HighOilGroundnut_ParametricRainTrig",
            110,
            4,
            1.9,
            90.4,
            "ParametricRainTrig_HorecaKitchenSupply_excess_monsoon_mm_Lot038"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_039",
            "satellite_chirps_mandispotauction",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "LeafyGreens_ParametricRainTrig",
            163,
            5,
            2.05,
            85.9,
            "ParametricRainTrig_MandiSpotAuction_satellite_chirps_Lot039"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_040",
            "auto_claim_mint_pulpprocessingdiv",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "BasmatiPaddy_ParametricRainTrig",
            226,
            1,
            1.0,
            81.4,
            "ParametricRainTrig_PulpProcessingDiv_auto_claim_mint_Lot040"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_041",
            "aws_rain_deficit_villagecollection",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "ExoticBerries_ParametricRainTrig",
            39,
            2,
            1.15,
            93.2,
            "ParametricRainTrig_VillageCollection_aws_rain_deficit_Lot041"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_042",
            "consecutive_dry_14_hydrocoolingbay",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "TableGrapes_ParametricRainTrig",
            57,
            3,
            1.3,
            97.0,
            "ParametricRainTrig_HydroCoolingBay_consecutive_dry_14_Lot042"
        ));
        return rows;
    }

    private static List<ParametricRainTrigControlSpec> loadColdTransitStageSpecs() {
        List<ParametricRainTrigControlSpec> rows = new ArrayList<>(22);
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_043",
            "excess_monsoon_mm_pulpprocessingdiv",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            125,
            4,
            1.45,
            91.6,
            "ParametricRainTrig_PulpProcessingDiv_excess_monsoon_mm_Lot043"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_044",
            "satellite_chirps_villagecollection",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            178,
            5,
            1.6,
            87.1,
            "ParametricRainTrig_VillageCollection_satellite_chirps_Lot044"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_045",
            "auto_claim_mint_hydrocoolingbay",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            241,
            1,
            1.75,
            82.6,
            "ParametricRainTrig_HydroCoolingBay_auto_claim_mint_Lot045"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_046",
            "aws_rain_deficit_controlledatmos",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            54,
            2,
            1.9,
            94.4,
            "ParametricRainTrig_ControlledAtmos_aws_rain_deficit_Lot046"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_047",
            "consecutive_dry_14_citycrossdock",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            72,
            3,
            2.05,
            91.6,
            "ParametricRainTrig_CityCrossDock_consecutive_dry_14_Lot047"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_048",
            "excess_monsoon_mm_kiranamorningdrop",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            100,
            4,
            1.0,
            95.4,
            "ParametricRainTrig_KiranaMorningDrop_excess_monsoon_mm_Lot048"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_049",
            "satellite_chirps_directharvestbox",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            143,
            5,
            1.15,
            91.6,
            "ParametricRainTrig_DirectHarvestBox_satellite_chirps_Lot049"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_050",
            "auto_claim_mint_exportphytolane",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            196,
            1,
            1.3,
            87.1,
            "ParametricRainTrig_ExportPhytoLane_auto_claim_mint_Lot050"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_051",
            "aws_rain_deficit_foodbankrecovery",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            259,
            2,
            1.45,
            82.6,
            "ParametricRainTrig_FoodBankRecovery_aws_rain_deficit_Lot051"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_052",
            "consecutive_dry_14_fpoaggregation",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            72,
            3,
            1.6,
            94.4,
            "ParametricRainTrig_FpoAggregation_consecutive_dry_14_Lot052"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_053",
            "excess_monsoon_mm_packhouseline",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            90,
            4,
            1.75,
            91.6,
            "ParametricRainTrig_PackhouseLine_excess_monsoon_mm_Lot053"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_054",
            "satellite_chirps_reefertrunkline",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            118,
            5,
            1.9,
            95.4,
            "ParametricRainTrig_ReeferTrunkLine_satellite_chirps_Lot054"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_055",
            "auto_claim_mint_hyperlocaldarkstore",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            161,
            1,
            2.05,
            91.6,
            "ParametricRainTrig_HyperlocalDarkStore_auto_claim_mint_Lot055"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_056",
            "aws_rain_deficit_horecakitchensupply",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            214,
            2,
            1.0,
            87.1,
            "ParametricRainTrig_HorecaKitchenSupply_aws_rain_deficit_Lot056"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_057",
            "consecutive_dry_14_mandispotauction",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            220,
            3,
            1.15,
            82.6,
            "ParametricRainTrig_MandiSpotAuction_consecutive_dry_14_Lot057"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_058",
            "excess_monsoon_mm_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            33,
            4,
            1.3,
            94.4,
            "ParametricRainTrig_PulpProcessingDiv_excess_monsoon_mm_Lot058"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_059",
            "satellite_chirps_villagecollection",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            51,
            5,
            1.45,
            91.6,
            "ParametricRainTrig_VillageCollection_satellite_chirps_Lot059"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_060",
            "auto_claim_mint_hydrocoolingbay",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            79,
            1,
            1.6,
            95.4,
            "ParametricRainTrig_HydroCoolingBay_auto_claim_mint_Lot060"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_061",
            "aws_rain_deficit_controlledatmos",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            122,
            2,
            1.75,
            91.6,
            "ParametricRainTrig_ControlledAtmos_aws_rain_deficit_Lot061"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_062",
            "consecutive_dry_14_citycrossdock",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            175,
            3,
            1.9,
            87.1,
            "ParametricRainTrig_CityCrossDock_consecutive_dry_14_Lot062"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_063",
            "excess_monsoon_mm_kiranamorningdrop",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            238,
            4,
            2.05,
            82.6,
            "ParametricRainTrig_KiranaMorningDrop_excess_monsoon_mm_Lot063"
        ));
        return rows;
    }

    private static List<ParametricRainTrigControlSpec> loadDarkStoreStageSpecs() {
        List<ParametricRainTrigControlSpec> rows = new ArrayList<>(22);
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_064",
            "satellite_chirps_controlledatmos",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "BasmatiPaddy_ParametricRainTrig",
            66,
            5,
            1.0,
            92.8,
            "ParametricRainTrig_ControlledAtmos_satellite_chirps_Lot064"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_065",
            "auto_claim_mint_citycrossdock",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "ExoticBerries_ParametricRainTrig",
            94,
            1,
            1.15,
            89.4,
            "ParametricRainTrig_CityCrossDock_auto_claim_mint_Lot065"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_066",
            "aws_rain_deficit_kiranamorningdrop",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "TableGrapes_ParametricRainTrig",
            137,
            2,
            1.3,
            92.8,
            "ParametricRainTrig_KiranaMorningDrop_aws_rain_deficit_Lot066"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_067",
            "consecutive_dry_14_directharvestbox",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "HighOilGroundnut_ParametricRainTrig",
            190,
            3,
            1.45,
            88.3,
            "ParametricRainTrig_DirectHarvestBox_consecutive_dry_14_Lot067"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_068",
            "excess_monsoon_mm_exportphytolane",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "LeafyGreens_ParametricRainTrig",
            253,
            4,
            1.6,
            83.8,
            "ParametricRainTrig_ExportPhytoLane_excess_monsoon_mm_Lot068"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_069",
            "satellite_chirps_foodbankrecovery",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "BasmatiPaddy_ParametricRainTrig",
            66,
            5,
            1.75,
            95.6,
            "ParametricRainTrig_FoodBankRecovery_satellite_chirps_Lot069"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_070",
            "auto_claim_mint_fpoaggregation",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "ExoticBerries_ParametricRainTrig",
            84,
            1,
            1.9,
            92.8,
            "ParametricRainTrig_FpoAggregation_auto_claim_mint_Lot070"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_071",
            "aws_rain_deficit_packhouseline",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "TableGrapes_ParametricRainTrig",
            112,
            2,
            2.05,
            89.4,
            "ParametricRainTrig_PackhouseLine_aws_rain_deficit_Lot071"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_072",
            "consecutive_dry_14_reefertrunkline",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "HighOilGroundnut_ParametricRainTrig",
            155,
            3,
            1.0,
            92.8,
            "ParametricRainTrig_ReeferTrunkLine_consecutive_dry_14_Lot072"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_073",
            "excess_monsoon_mm_hyperlocaldarkstore",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "LeafyGreens_ParametricRainTrig",
            208,
            4,
            1.15,
            88.3,
            "ParametricRainTrig_HyperlocalDarkStore_excess_monsoon_mm_Lot073"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_074",
            "satellite_chirps_horecakitchensupply",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "BasmatiPaddy_ParametricRainTrig",
            271,
            5,
            1.3,
            83.8,
            "ParametricRainTrig_HorecaKitchenSupply_satellite_chirps_Lot074"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_075",
            "auto_claim_mint_mandispotauction",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "ExoticBerries_ParametricRainTrig",
            84,
            1,
            1.45,
            95.6,
            "ParametricRainTrig_MandiSpotAuction_auto_claim_mint_Lot075"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_076",
            "aws_rain_deficit_pulpprocessingdiv",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "TableGrapes_ParametricRainTrig",
            45,
            2,
            1.6,
            92.8,
            "ParametricRainTrig_PulpProcessingDiv_aws_rain_deficit_Lot076"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_077",
            "consecutive_dry_14_villagecollection",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "HighOilGroundnut_ParametricRainTrig",
            73,
            3,
            1.75,
            89.4,
            "ParametricRainTrig_VillageCollection_consecutive_dry_14_Lot077"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_078",
            "excess_monsoon_mm_hydrocoolingbay",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "LeafyGreens_ParametricRainTrig",
            116,
            4,
            1.9,
            92.8,
            "ParametricRainTrig_HydroCoolingBay_excess_monsoon_mm_Lot078"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_079",
            "satellite_chirps_controlledatmos",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "BasmatiPaddy_ParametricRainTrig",
            169,
            5,
            2.05,
            88.3,
            "ParametricRainTrig_ControlledAtmos_satellite_chirps_Lot079"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_080",
            "auto_claim_mint_citycrossdock",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "ExoticBerries_ParametricRainTrig",
            232,
            1,
            1.0,
            83.8,
            "ParametricRainTrig_CityCrossDock_auto_claim_mint_Lot080"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_081",
            "aws_rain_deficit_kiranamorningdrop",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "TableGrapes_ParametricRainTrig",
            45,
            2,
            1.15,
            95.6,
            "ParametricRainTrig_KiranaMorningDrop_aws_rain_deficit_Lot081"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_082",
            "consecutive_dry_14_directharvestbox",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "HighOilGroundnut_ParametricRainTrig",
            63,
            3,
            1.3,
            92.8,
            "ParametricRainTrig_DirectHarvestBox_consecutive_dry_14_Lot082"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_083",
            "excess_monsoon_mm_exportphytolane",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "LeafyGreens_ParametricRainTrig",
            91,
            4,
            1.45,
            89.4,
            "ParametricRainTrig_ExportPhytoLane_excess_monsoon_mm_Lot083"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_084",
            "satellite_chirps_foodbankrecovery",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "BasmatiPaddy_ParametricRainTrig",
            134,
            5,
            1.6,
            92.8,
            "ParametricRainTrig_FoodBankRecovery_satellite_chirps_Lot084"
        ));
        return rows;
    }

    private static List<ParametricRainTrigControlSpec> loadSettlementStageSpecs() {
        List<ParametricRainTrigControlSpec> rows = new ArrayList<>(22);
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_085",
            "auto_claim_mint_directharvestbox",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            247,
            1,
            1.75,
            85.0,
            "ParametricRainTrig_DirectHarvestBox_auto_claim_mint_Lot085"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_086",
            "aws_rain_deficit_exportphytolane",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            60,
            2,
            1.9,
            96.8,
            "ParametricRainTrig_ExportPhytoLane_aws_rain_deficit_Lot086"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_087",
            "consecutive_dry_14_foodbankrecovery",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            78,
            3,
            2.05,
            94.0,
            "ParametricRainTrig_FoodBankRecovery_consecutive_dry_14_Lot087"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_088",
            "excess_monsoon_mm_fpoaggregation",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            106,
            4,
            1.0,
            90.6,
            "ParametricRainTrig_FpoAggregation_excess_monsoon_mm_Lot088"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_089",
            "satellite_chirps_packhouseline",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            149,
            5,
            1.15,
            86.8,
            "ParametricRainTrig_PackhouseLine_satellite_chirps_Lot089"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_090",
            "auto_claim_mint_reefertrunkline",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            202,
            1,
            1.3,
            89.5,
            "ParametricRainTrig_ReeferTrunkLine_auto_claim_mint_Lot090"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_091",
            "aws_rain_deficit_hyperlocaldarkstore",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            265,
            2,
            1.45,
            85.0,
            "ParametricRainTrig_HyperlocalDarkStore_aws_rain_deficit_Lot091"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_092",
            "consecutive_dry_14_horecakitchensupply",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            78,
            3,
            1.6,
            96.8,
            "ParametricRainTrig_HorecaKitchenSupply_consecutive_dry_14_Lot092"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_093",
            "excess_monsoon_mm_mandispotauction",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            96,
            4,
            1.75,
            94.0,
            "ParametricRainTrig_MandiSpotAuction_excess_monsoon_mm_Lot093"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_094",
            "satellite_chirps_pulpprocessingdiv",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            124,
            5,
            1.9,
            90.6,
            "ParametricRainTrig_PulpProcessingDiv_satellite_chirps_Lot094"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_095",
            "auto_claim_mint_villagecollection",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            110,
            1,
            2.05,
            86.8,
            "ParametricRainTrig_VillageCollection_auto_claim_mint_Lot095"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_096",
            "aws_rain_deficit_hydrocoolingbay",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            163,
            2,
            1.0,
            89.5,
            "ParametricRainTrig_HydroCoolingBay_aws_rain_deficit_Lot096"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_097",
            "consecutive_dry_14_controlledatmos",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            226,
            3,
            1.15,
            85.0,
            "ParametricRainTrig_ControlledAtmos_consecutive_dry_14_Lot097"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_098",
            "excess_monsoon_mm_citycrossdock",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            39,
            4,
            1.3,
            96.8,
            "ParametricRainTrig_CityCrossDock_excess_monsoon_mm_Lot098"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_099",
            "satellite_chirps_kiranamorningdrop",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            57,
            5,
            1.45,
            94.0,
            "ParametricRainTrig_KiranaMorningDrop_satellite_chirps_Lot099"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_100",
            "auto_claim_mint_directharvestbox",
            "UPI_T1_SETTLE_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            85,
            1,
            1.6,
            90.6,
            "ParametricRainTrig_DirectHarvestBox_auto_claim_mint_Lot100"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_aws_rain_deficit_101",
            "aws_rain_deficit_exportphytolane",
            "IOT_LORA_POLL_PARAMETRICRAINTRIG",
            "SpiceCardamom_ParametricRainTrig",
            128,
            2,
            1.75,
            86.8,
            "ParametricRainTrig_ExportPhytoLane_aws_rain_deficit_Lot101"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_consecutive_dry_14_102",
            "consecutive_dry_14_foodbankrecovery",
            "VRP_MILK_RUN_PARAMETRICRAINTRIG",
            "CitrusOrchards_ParametricRainTrig",
            181,
            3,
            1.9,
            89.5,
            "ParametricRainTrig_FoodBankRecovery_consecutive_dry_14_Lot102"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_excess_monsoon_mm_103",
            "excess_monsoon_mm_fpoaggregation",
            "COA_MRL_ASSAY_PARAMETRICRAINTRIG",
            "A2DairyColdChain_ParametricRainTrig",
            244,
            4,
            2.05,
            85.0,
            "ParametricRainTrig_FpoAggregation_excess_monsoon_mm_Lot103"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_satellite_chirps_104",
            "satellite_chirps_packhouseline",
            "COLD_CHAIN_2_4C_PARAMETRICRAINTRIG",
            "SolanaceousVeg_ParametricRainTrig",
            57,
            5,
            1.0,
            96.8,
            "ParametricRainTrig_PackhouseLine_satellite_chirps_Lot104"
        ));
        rows.add(new ParametricRainTrigControlSpec(
            "ac_parametric_rain_trig_auto_claim_mint_105",
            "auto_claim_mint_reefertrunkline",
            "FEFO_LOT_LOCK_PARAMETRICRAINTRIG",
            "DurumWheat_ParametricRainTrig",
            75,
            1,
            1.15,
            94.0,
            "ParametricRainTrig_ReeferTrunkLine_auto_claim_mint_Lot105"
        ));
        return rows;
    }

    public double computeParametricRainTrigAwsRainDeficitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ParametricRainTrig.aws_rain_deficit");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeParametricRainTrigConsecutiveDry14YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ParametricRainTrig.consecutive_dry_14");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeParametricRainTrigExcessMonsoonMmYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ParametricRainTrig.excess_monsoon_mm");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeParametricRainTrigSatelliteChirpsYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ParametricRainTrig.satellite_chirps");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeParametricRainTrigAutoClaimMintYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ParametricRainTrig.auto_claim_mint");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
