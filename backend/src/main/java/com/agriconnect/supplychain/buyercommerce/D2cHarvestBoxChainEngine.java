package com.agriconnect.supplychain.buyercommerce;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class D2cHarvestBoxChainEngine {

    public record D2cHarvestBoxControlSpec(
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

    public record D2cHarvestBoxComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<D2cHarvestBoxControlSpec> exceptionsFound
    ) {}

    private final Map<String, D2cHarvestBoxControlSpec> specLedger = new LinkedHashMap<>();

    public D2cHarvestBoxChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<D2cHarvestBoxControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public D2cHarvestBoxComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<D2cHarvestBoxControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new D2cHarvestBoxComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<D2cHarvestBoxControlSpec> loadHarvestStageSpecs() {
        List<D2cHarvestBoxControlSpec> rows = new ArrayList<>(22);
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_001",
            "seasonal_crop_mix_fpoaggregation",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            48,
            2,
            1.15,
            96.4,
            "D2cHarvestBox_FpoAggregation_seasonal_crop_mix_Lot001"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_002",
            "pause_skip_cutoff_packhouseline",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            76,
            3,
            1.3,
            93.0,
            "D2cHarvestBox_PackhouseLine_pause_skip_cutoff_Lot002"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_003",
            "organic_addon_upsell_reefertrunkline",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            119,
            4,
            1.45,
            89.2,
            "D2cHarvestBox_ReeferTrunkLine_organic_addon_upsell_Lot003"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_004",
            "zero_plastic_jute_hyperlocaldarkstore",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            172,
            5,
            1.6,
            84.7,
            "D2cHarvestBox_HyperlocalDarkStore_zero_plastic_jute_Lot004"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_005",
            "morning_milk_pair_horecakitchensupply",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            235,
            1,
            1.75,
            80.2,
            "D2cHarvestBox_HorecaKitchenSupply_morning_milk_pair_Lot005"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_006",
            "seasonal_crop_mix_mandispotauction",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            48,
            2,
            1.9,
            97.0,
            "D2cHarvestBox_MandiSpotAuction_seasonal_crop_mix_Lot006"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_007",
            "pause_skip_cutoff_pulpprocessingdiv",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            66,
            3,
            2.05,
            96.4,
            "D2cHarvestBox_PulpProcessingDiv_pause_skip_cutoff_Lot007"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_008",
            "organic_addon_upsell_villagecollection",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            94,
            4,
            1.0,
            93.0,
            "D2cHarvestBox_VillageCollection_organic_addon_upsell_Lot008"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_009",
            "zero_plastic_jute_hydrocoolingbay",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            137,
            5,
            1.15,
            89.2,
            "D2cHarvestBox_HydroCoolingBay_zero_plastic_jute_Lot009"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_010",
            "morning_milk_pair_controlledatmos",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            190,
            1,
            1.3,
            84.7,
            "D2cHarvestBox_ControlledAtmos_morning_milk_pair_Lot010"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_011",
            "seasonal_crop_mix_citycrossdock",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            253,
            2,
            1.45,
            80.2,
            "D2cHarvestBox_CityCrossDock_seasonal_crop_mix_Lot011"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_012",
            "pause_skip_cutoff_kiranamorningdrop",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            66,
            3,
            1.6,
            97.0,
            "D2cHarvestBox_KiranaMorningDrop_pause_skip_cutoff_Lot012"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_013",
            "organic_addon_upsell_directharvestbox",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            84,
            4,
            1.75,
            96.4,
            "D2cHarvestBox_DirectHarvestBox_organic_addon_upsell_Lot013"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_014",
            "zero_plastic_jute_exportphytolane",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            112,
            5,
            1.9,
            93.0,
            "D2cHarvestBox_ExportPhytoLane_zero_plastic_jute_Lot014"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_015",
            "morning_milk_pair_foodbankrecovery",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            155,
            1,
            2.05,
            89.2,
            "D2cHarvestBox_FoodBankRecovery_morning_milk_pair_Lot015"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_016",
            "seasonal_crop_mix_fpoaggregation",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            208,
            2,
            1.0,
            84.7,
            "D2cHarvestBox_FpoAggregation_seasonal_crop_mix_Lot016"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_017",
            "pause_skip_cutoff_packhouseline",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            271,
            3,
            1.15,
            80.2,
            "D2cHarvestBox_PackhouseLine_pause_skip_cutoff_Lot017"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_018",
            "organic_addon_upsell_reefertrunkline",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            84,
            4,
            1.3,
            97.0,
            "D2cHarvestBox_ReeferTrunkLine_organic_addon_upsell_Lot018"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_019",
            "zero_plastic_jute_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            45,
            5,
            1.45,
            96.4,
            "D2cHarvestBox_HyperlocalDarkStore_zero_plastic_jute_Lot019"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_020",
            "morning_milk_pair_horecakitchensupply",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            73,
            1,
            1.6,
            93.0,
            "D2cHarvestBox_HorecaKitchenSupply_morning_milk_pair_Lot020"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_021",
            "seasonal_crop_mix_mandispotauction",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            116,
            2,
            1.75,
            89.2,
            "D2cHarvestBox_MandiSpotAuction_seasonal_crop_mix_Lot021"
        ));
        return rows;
    }

    private static List<D2cHarvestBoxControlSpec> loadSortingStageSpecs() {
        List<D2cHarvestBoxControlSpec> rows = new ArrayList<>(22);
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_022",
            "pause_skip_cutoff_hyperlocaldarkstore",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "TableGrapes_D2cHarvestBox",
            229,
            3,
            1.9,
            81.4,
            "D2cHarvestBox_HyperlocalDarkStore_pause_skip_cutoff_Lot022"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_023",
            "organic_addon_upsell_horecakitchensupply",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "HighOilGroundnut_D2cHarvestBox",
            42,
            4,
            2.05,
            93.2,
            "D2cHarvestBox_HorecaKitchenSupply_organic_addon_upsell_Lot023"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_024",
            "zero_plastic_jute_mandispotauction",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "LeafyGreens_D2cHarvestBox",
            60,
            5,
            1.0,
            97.0,
            "D2cHarvestBox_MandiSpotAuction_zero_plastic_jute_Lot024"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_025",
            "morning_milk_pair_pulpprocessingdiv",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "BasmatiPaddy_D2cHarvestBox",
            88,
            1,
            1.15,
            94.2,
            "D2cHarvestBox_PulpProcessingDiv_morning_milk_pair_Lot025"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_026",
            "seasonal_crop_mix_villagecollection",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "ExoticBerries_D2cHarvestBox",
            131,
            2,
            1.3,
            90.4,
            "D2cHarvestBox_VillageCollection_seasonal_crop_mix_Lot026"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_027",
            "pause_skip_cutoff_hydrocoolingbay",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "TableGrapes_D2cHarvestBox",
            184,
            3,
            1.45,
            85.9,
            "D2cHarvestBox_HydroCoolingBay_pause_skip_cutoff_Lot027"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_028",
            "organic_addon_upsell_controlledatmos",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "HighOilGroundnut_D2cHarvestBox",
            247,
            4,
            1.6,
            81.4,
            "D2cHarvestBox_ControlledAtmos_organic_addon_upsell_Lot028"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_029",
            "zero_plastic_jute_citycrossdock",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "LeafyGreens_D2cHarvestBox",
            60,
            5,
            1.75,
            93.2,
            "D2cHarvestBox_CityCrossDock_zero_plastic_jute_Lot029"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_030",
            "morning_milk_pair_kiranamorningdrop",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "BasmatiPaddy_D2cHarvestBox",
            78,
            1,
            1.9,
            97.0,
            "D2cHarvestBox_KiranaMorningDrop_morning_milk_pair_Lot030"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_031",
            "seasonal_crop_mix_directharvestbox",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "ExoticBerries_D2cHarvestBox",
            106,
            2,
            2.05,
            94.2,
            "D2cHarvestBox_DirectHarvestBox_seasonal_crop_mix_Lot031"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_032",
            "pause_skip_cutoff_exportphytolane",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "TableGrapes_D2cHarvestBox",
            149,
            3,
            1.0,
            90.4,
            "D2cHarvestBox_ExportPhytoLane_pause_skip_cutoff_Lot032"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_033",
            "organic_addon_upsell_foodbankrecovery",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "HighOilGroundnut_D2cHarvestBox",
            202,
            4,
            1.15,
            85.9,
            "D2cHarvestBox_FoodBankRecovery_organic_addon_upsell_Lot033"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_034",
            "zero_plastic_jute_fpoaggregation",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "LeafyGreens_D2cHarvestBox",
            265,
            5,
            1.3,
            81.4,
            "D2cHarvestBox_FpoAggregation_zero_plastic_jute_Lot034"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_035",
            "morning_milk_pair_packhouseline",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "BasmatiPaddy_D2cHarvestBox",
            78,
            1,
            1.45,
            93.2,
            "D2cHarvestBox_PackhouseLine_morning_milk_pair_Lot035"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_036",
            "seasonal_crop_mix_reefertrunkline",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "ExoticBerries_D2cHarvestBox",
            96,
            2,
            1.6,
            97.0,
            "D2cHarvestBox_ReeferTrunkLine_seasonal_crop_mix_Lot036"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_037",
            "pause_skip_cutoff_hyperlocaldarkstore",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "TableGrapes_D2cHarvestBox",
            124,
            3,
            1.75,
            94.2,
            "D2cHarvestBox_HyperlocalDarkStore_pause_skip_cutoff_Lot037"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_038",
            "organic_addon_upsell_horecakitchensupply",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "HighOilGroundnut_D2cHarvestBox",
            110,
            4,
            1.9,
            90.4,
            "D2cHarvestBox_HorecaKitchenSupply_organic_addon_upsell_Lot038"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_039",
            "zero_plastic_jute_mandispotauction",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "LeafyGreens_D2cHarvestBox",
            163,
            5,
            2.05,
            85.9,
            "D2cHarvestBox_MandiSpotAuction_zero_plastic_jute_Lot039"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_040",
            "morning_milk_pair_pulpprocessingdiv",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "BasmatiPaddy_D2cHarvestBox",
            226,
            1,
            1.0,
            81.4,
            "D2cHarvestBox_PulpProcessingDiv_morning_milk_pair_Lot040"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_041",
            "seasonal_crop_mix_villagecollection",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "ExoticBerries_D2cHarvestBox",
            39,
            2,
            1.15,
            93.2,
            "D2cHarvestBox_VillageCollection_seasonal_crop_mix_Lot041"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_042",
            "pause_skip_cutoff_hydrocoolingbay",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "TableGrapes_D2cHarvestBox",
            57,
            3,
            1.3,
            97.0,
            "D2cHarvestBox_HydroCoolingBay_pause_skip_cutoff_Lot042"
        ));
        return rows;
    }

    private static List<D2cHarvestBoxControlSpec> loadColdTransitStageSpecs() {
        List<D2cHarvestBoxControlSpec> rows = new ArrayList<>(22);
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_043",
            "organic_addon_upsell_pulpprocessingdiv",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            125,
            4,
            1.45,
            91.6,
            "D2cHarvestBox_PulpProcessingDiv_organic_addon_upsell_Lot043"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_044",
            "zero_plastic_jute_villagecollection",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            178,
            5,
            1.6,
            87.1,
            "D2cHarvestBox_VillageCollection_zero_plastic_jute_Lot044"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_045",
            "morning_milk_pair_hydrocoolingbay",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            241,
            1,
            1.75,
            82.6,
            "D2cHarvestBox_HydroCoolingBay_morning_milk_pair_Lot045"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_046",
            "seasonal_crop_mix_controlledatmos",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            54,
            2,
            1.9,
            94.4,
            "D2cHarvestBox_ControlledAtmos_seasonal_crop_mix_Lot046"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_047",
            "pause_skip_cutoff_citycrossdock",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            72,
            3,
            2.05,
            91.6,
            "D2cHarvestBox_CityCrossDock_pause_skip_cutoff_Lot047"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_048",
            "organic_addon_upsell_kiranamorningdrop",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            100,
            4,
            1.0,
            95.4,
            "D2cHarvestBox_KiranaMorningDrop_organic_addon_upsell_Lot048"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_049",
            "zero_plastic_jute_directharvestbox",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            143,
            5,
            1.15,
            91.6,
            "D2cHarvestBox_DirectHarvestBox_zero_plastic_jute_Lot049"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_050",
            "morning_milk_pair_exportphytolane",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            196,
            1,
            1.3,
            87.1,
            "D2cHarvestBox_ExportPhytoLane_morning_milk_pair_Lot050"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_051",
            "seasonal_crop_mix_foodbankrecovery",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            259,
            2,
            1.45,
            82.6,
            "D2cHarvestBox_FoodBankRecovery_seasonal_crop_mix_Lot051"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_052",
            "pause_skip_cutoff_fpoaggregation",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            72,
            3,
            1.6,
            94.4,
            "D2cHarvestBox_FpoAggregation_pause_skip_cutoff_Lot052"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_053",
            "organic_addon_upsell_packhouseline",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            90,
            4,
            1.75,
            91.6,
            "D2cHarvestBox_PackhouseLine_organic_addon_upsell_Lot053"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_054",
            "zero_plastic_jute_reefertrunkline",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            118,
            5,
            1.9,
            95.4,
            "D2cHarvestBox_ReeferTrunkLine_zero_plastic_jute_Lot054"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_055",
            "morning_milk_pair_hyperlocaldarkstore",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            161,
            1,
            2.05,
            91.6,
            "D2cHarvestBox_HyperlocalDarkStore_morning_milk_pair_Lot055"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_056",
            "seasonal_crop_mix_horecakitchensupply",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            214,
            2,
            1.0,
            87.1,
            "D2cHarvestBox_HorecaKitchenSupply_seasonal_crop_mix_Lot056"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_057",
            "pause_skip_cutoff_mandispotauction",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            220,
            3,
            1.15,
            82.6,
            "D2cHarvestBox_MandiSpotAuction_pause_skip_cutoff_Lot057"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_058",
            "organic_addon_upsell_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            33,
            4,
            1.3,
            94.4,
            "D2cHarvestBox_PulpProcessingDiv_organic_addon_upsell_Lot058"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_059",
            "zero_plastic_jute_villagecollection",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            51,
            5,
            1.45,
            91.6,
            "D2cHarvestBox_VillageCollection_zero_plastic_jute_Lot059"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_060",
            "morning_milk_pair_hydrocoolingbay",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            79,
            1,
            1.6,
            95.4,
            "D2cHarvestBox_HydroCoolingBay_morning_milk_pair_Lot060"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_061",
            "seasonal_crop_mix_controlledatmos",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            122,
            2,
            1.75,
            91.6,
            "D2cHarvestBox_ControlledAtmos_seasonal_crop_mix_Lot061"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_062",
            "pause_skip_cutoff_citycrossdock",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            175,
            3,
            1.9,
            87.1,
            "D2cHarvestBox_CityCrossDock_pause_skip_cutoff_Lot062"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_063",
            "organic_addon_upsell_kiranamorningdrop",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            238,
            4,
            2.05,
            82.6,
            "D2cHarvestBox_KiranaMorningDrop_organic_addon_upsell_Lot063"
        ));
        return rows;
    }

    private static List<D2cHarvestBoxControlSpec> loadDarkStoreStageSpecs() {
        List<D2cHarvestBoxControlSpec> rows = new ArrayList<>(22);
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_064",
            "zero_plastic_jute_controlledatmos",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "BasmatiPaddy_D2cHarvestBox",
            66,
            5,
            1.0,
            92.8,
            "D2cHarvestBox_ControlledAtmos_zero_plastic_jute_Lot064"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_065",
            "morning_milk_pair_citycrossdock",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "ExoticBerries_D2cHarvestBox",
            94,
            1,
            1.15,
            89.4,
            "D2cHarvestBox_CityCrossDock_morning_milk_pair_Lot065"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_066",
            "seasonal_crop_mix_kiranamorningdrop",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "TableGrapes_D2cHarvestBox",
            137,
            2,
            1.3,
            92.8,
            "D2cHarvestBox_KiranaMorningDrop_seasonal_crop_mix_Lot066"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_067",
            "pause_skip_cutoff_directharvestbox",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "HighOilGroundnut_D2cHarvestBox",
            190,
            3,
            1.45,
            88.3,
            "D2cHarvestBox_DirectHarvestBox_pause_skip_cutoff_Lot067"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_068",
            "organic_addon_upsell_exportphytolane",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "LeafyGreens_D2cHarvestBox",
            253,
            4,
            1.6,
            83.8,
            "D2cHarvestBox_ExportPhytoLane_organic_addon_upsell_Lot068"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_069",
            "zero_plastic_jute_foodbankrecovery",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "BasmatiPaddy_D2cHarvestBox",
            66,
            5,
            1.75,
            95.6,
            "D2cHarvestBox_FoodBankRecovery_zero_plastic_jute_Lot069"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_070",
            "morning_milk_pair_fpoaggregation",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "ExoticBerries_D2cHarvestBox",
            84,
            1,
            1.9,
            92.8,
            "D2cHarvestBox_FpoAggregation_morning_milk_pair_Lot070"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_071",
            "seasonal_crop_mix_packhouseline",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "TableGrapes_D2cHarvestBox",
            112,
            2,
            2.05,
            89.4,
            "D2cHarvestBox_PackhouseLine_seasonal_crop_mix_Lot071"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_072",
            "pause_skip_cutoff_reefertrunkline",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "HighOilGroundnut_D2cHarvestBox",
            155,
            3,
            1.0,
            92.8,
            "D2cHarvestBox_ReeferTrunkLine_pause_skip_cutoff_Lot072"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_073",
            "organic_addon_upsell_hyperlocaldarkstore",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "LeafyGreens_D2cHarvestBox",
            208,
            4,
            1.15,
            88.3,
            "D2cHarvestBox_HyperlocalDarkStore_organic_addon_upsell_Lot073"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_074",
            "zero_plastic_jute_horecakitchensupply",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "BasmatiPaddy_D2cHarvestBox",
            271,
            5,
            1.3,
            83.8,
            "D2cHarvestBox_HorecaKitchenSupply_zero_plastic_jute_Lot074"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_075",
            "morning_milk_pair_mandispotauction",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "ExoticBerries_D2cHarvestBox",
            84,
            1,
            1.45,
            95.6,
            "D2cHarvestBox_MandiSpotAuction_morning_milk_pair_Lot075"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_076",
            "seasonal_crop_mix_pulpprocessingdiv",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "TableGrapes_D2cHarvestBox",
            45,
            2,
            1.6,
            92.8,
            "D2cHarvestBox_PulpProcessingDiv_seasonal_crop_mix_Lot076"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_077",
            "pause_skip_cutoff_villagecollection",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "HighOilGroundnut_D2cHarvestBox",
            73,
            3,
            1.75,
            89.4,
            "D2cHarvestBox_VillageCollection_pause_skip_cutoff_Lot077"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_078",
            "organic_addon_upsell_hydrocoolingbay",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "LeafyGreens_D2cHarvestBox",
            116,
            4,
            1.9,
            92.8,
            "D2cHarvestBox_HydroCoolingBay_organic_addon_upsell_Lot078"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_079",
            "zero_plastic_jute_controlledatmos",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "BasmatiPaddy_D2cHarvestBox",
            169,
            5,
            2.05,
            88.3,
            "D2cHarvestBox_ControlledAtmos_zero_plastic_jute_Lot079"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_080",
            "morning_milk_pair_citycrossdock",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "ExoticBerries_D2cHarvestBox",
            232,
            1,
            1.0,
            83.8,
            "D2cHarvestBox_CityCrossDock_morning_milk_pair_Lot080"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_081",
            "seasonal_crop_mix_kiranamorningdrop",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "TableGrapes_D2cHarvestBox",
            45,
            2,
            1.15,
            95.6,
            "D2cHarvestBox_KiranaMorningDrop_seasonal_crop_mix_Lot081"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_082",
            "pause_skip_cutoff_directharvestbox",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "HighOilGroundnut_D2cHarvestBox",
            63,
            3,
            1.3,
            92.8,
            "D2cHarvestBox_DirectHarvestBox_pause_skip_cutoff_Lot082"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_083",
            "organic_addon_upsell_exportphytolane",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "LeafyGreens_D2cHarvestBox",
            91,
            4,
            1.45,
            89.4,
            "D2cHarvestBox_ExportPhytoLane_organic_addon_upsell_Lot083"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_084",
            "zero_plastic_jute_foodbankrecovery",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "BasmatiPaddy_D2cHarvestBox",
            134,
            5,
            1.6,
            92.8,
            "D2cHarvestBox_FoodBankRecovery_zero_plastic_jute_Lot084"
        ));
        return rows;
    }

    private static List<D2cHarvestBoxControlSpec> loadSettlementStageSpecs() {
        List<D2cHarvestBoxControlSpec> rows = new ArrayList<>(22);
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_085",
            "morning_milk_pair_directharvestbox",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            247,
            1,
            1.75,
            85.0,
            "D2cHarvestBox_DirectHarvestBox_morning_milk_pair_Lot085"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_086",
            "seasonal_crop_mix_exportphytolane",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            60,
            2,
            1.9,
            96.8,
            "D2cHarvestBox_ExportPhytoLane_seasonal_crop_mix_Lot086"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_087",
            "pause_skip_cutoff_foodbankrecovery",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            78,
            3,
            2.05,
            94.0,
            "D2cHarvestBox_FoodBankRecovery_pause_skip_cutoff_Lot087"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_088",
            "organic_addon_upsell_fpoaggregation",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            106,
            4,
            1.0,
            90.6,
            "D2cHarvestBox_FpoAggregation_organic_addon_upsell_Lot088"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_089",
            "zero_plastic_jute_packhouseline",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            149,
            5,
            1.15,
            86.8,
            "D2cHarvestBox_PackhouseLine_zero_plastic_jute_Lot089"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_090",
            "morning_milk_pair_reefertrunkline",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            202,
            1,
            1.3,
            89.5,
            "D2cHarvestBox_ReeferTrunkLine_morning_milk_pair_Lot090"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_091",
            "seasonal_crop_mix_hyperlocaldarkstore",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            265,
            2,
            1.45,
            85.0,
            "D2cHarvestBox_HyperlocalDarkStore_seasonal_crop_mix_Lot091"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_092",
            "pause_skip_cutoff_horecakitchensupply",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            78,
            3,
            1.6,
            96.8,
            "D2cHarvestBox_HorecaKitchenSupply_pause_skip_cutoff_Lot092"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_093",
            "organic_addon_upsell_mandispotauction",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            96,
            4,
            1.75,
            94.0,
            "D2cHarvestBox_MandiSpotAuction_organic_addon_upsell_Lot093"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_094",
            "zero_plastic_jute_pulpprocessingdiv",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            124,
            5,
            1.9,
            90.6,
            "D2cHarvestBox_PulpProcessingDiv_zero_plastic_jute_Lot094"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_095",
            "morning_milk_pair_villagecollection",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            110,
            1,
            2.05,
            86.8,
            "D2cHarvestBox_VillageCollection_morning_milk_pair_Lot095"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_096",
            "seasonal_crop_mix_hydrocoolingbay",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            163,
            2,
            1.0,
            89.5,
            "D2cHarvestBox_HydroCoolingBay_seasonal_crop_mix_Lot096"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_097",
            "pause_skip_cutoff_controlledatmos",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            226,
            3,
            1.15,
            85.0,
            "D2cHarvestBox_ControlledAtmos_pause_skip_cutoff_Lot097"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_098",
            "organic_addon_upsell_citycrossdock",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            39,
            4,
            1.3,
            96.8,
            "D2cHarvestBox_CityCrossDock_organic_addon_upsell_Lot098"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_099",
            "zero_plastic_jute_kiranamorningdrop",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            57,
            5,
            1.45,
            94.0,
            "D2cHarvestBox_KiranaMorningDrop_zero_plastic_jute_Lot099"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_100",
            "morning_milk_pair_directharvestbox",
            "UPI_T1_SETTLE_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            85,
            1,
            1.6,
            90.6,
            "D2cHarvestBox_DirectHarvestBox_morning_milk_pair_Lot100"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_seasonal_crop_mix_101",
            "seasonal_crop_mix_exportphytolane",
            "IOT_LORA_POLL_D2CHARVESTBOX",
            "SpiceCardamom_D2cHarvestBox",
            128,
            2,
            1.75,
            86.8,
            "D2cHarvestBox_ExportPhytoLane_seasonal_crop_mix_Lot101"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_pause_skip_cutoff_102",
            "pause_skip_cutoff_foodbankrecovery",
            "VRP_MILK_RUN_D2CHARVESTBOX",
            "CitrusOrchards_D2cHarvestBox",
            181,
            3,
            1.9,
            89.5,
            "D2cHarvestBox_FoodBankRecovery_pause_skip_cutoff_Lot102"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_organic_addon_upsell_103",
            "organic_addon_upsell_fpoaggregation",
            "COA_MRL_ASSAY_D2CHARVESTBOX",
            "A2DairyColdChain_D2cHarvestBox",
            244,
            4,
            2.05,
            85.0,
            "D2cHarvestBox_FpoAggregation_organic_addon_upsell_Lot103"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_zero_plastic_jute_104",
            "zero_plastic_jute_packhouseline",
            "COLD_CHAIN_2_4C_D2CHARVESTBOX",
            "SolanaceousVeg_D2cHarvestBox",
            57,
            5,
            1.0,
            96.8,
            "D2cHarvestBox_PackhouseLine_zero_plastic_jute_Lot104"
        ));
        rows.add(new D2cHarvestBoxControlSpec(
            "ac_d2c_harvest_box_morning_milk_pair_105",
            "morning_milk_pair_reefertrunkline",
            "FEFO_LOT_LOCK_D2CHARVESTBOX",
            "DurumWheat_D2cHarvestBox",
            75,
            1,
            1.15,
            94.0,
            "D2cHarvestBox_ReeferTrunkLine_morning_milk_pair_Lot105"
        ));
        return rows;
    }

    public double computeD2cHarvestBoxSeasonalCropMixYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for D2cHarvestBox.seasonal_crop_mix");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeD2cHarvestBoxPauseSkipCutoffYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for D2cHarvestBox.pause_skip_cutoff");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeD2cHarvestBoxOrganicAddonUpsellYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for D2cHarvestBox.organic_addon_upsell");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeD2cHarvestBoxZeroPlasticJuteYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for D2cHarvestBox.zero_plastic_jute");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeD2cHarvestBoxMorningMilkPairYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for D2cHarvestBox.morning_milk_pair");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
