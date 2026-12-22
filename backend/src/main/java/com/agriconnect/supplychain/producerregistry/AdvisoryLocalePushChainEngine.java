package com.agriconnect.supplychain.producerregistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AdvisoryLocalePushChainEngine {

    public record AdvisoryLocalePushControlSpec(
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

    public record AdvisoryLocalePushComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<AdvisoryLocalePushControlSpec> exceptionsFound
    ) {}

    private final Map<String, AdvisoryLocalePushControlSpec> specLedger = new LinkedHashMap<>();

    public AdvisoryLocalePushChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<AdvisoryLocalePushControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public AdvisoryLocalePushComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<AdvisoryLocalePushControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new AdvisoryLocalePushComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<AdvisoryLocalePushControlSpec> loadHarvestStageSpecs() {
        List<AdvisoryLocalePushControlSpec> rows = new ArrayList<>(22);
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_001",
            "ivr_vernacular_sms_fpoaggregation",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            48,
            2,
            1.15,
            96.4,
            "AdvisoryLocalePush_FpoAggregation_ivr_vernacular_sms_Lot001"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_002",
            "mandi_rate_digest_packhouseline",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            76,
            3,
            1.3,
            93.0,
            "AdvisoryLocalePush_PackhouseLine_mandi_rate_digest_Lot002"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_003",
            "weather_hail_warn_reefertrunkline",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            119,
            4,
            1.45,
            89.2,
            "AdvisoryLocalePush_ReeferTrunkLine_weather_hail_warn_Lot003"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_004",
            "sowing_window_hyperlocaldarkstore",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            172,
            5,
            1.6,
            84.7,
            "AdvisoryLocalePush_HyperlocalDarkStore_sowing_window_Lot004"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_005",
            "opt_out_guard_horecakitchensupply",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            235,
            1,
            1.75,
            80.2,
            "AdvisoryLocalePush_HorecaKitchenSupply_opt_out_guard_Lot005"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_006",
            "ivr_vernacular_sms_mandispotauction",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            48,
            2,
            1.9,
            97.0,
            "AdvisoryLocalePush_MandiSpotAuction_ivr_vernacular_sms_Lot006"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_007",
            "mandi_rate_digest_pulpprocessingdiv",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            66,
            3,
            2.05,
            96.4,
            "AdvisoryLocalePush_PulpProcessingDiv_mandi_rate_digest_Lot007"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_008",
            "weather_hail_warn_villagecollection",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            94,
            4,
            1.0,
            93.0,
            "AdvisoryLocalePush_VillageCollection_weather_hail_warn_Lot008"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_009",
            "sowing_window_hydrocoolingbay",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            137,
            5,
            1.15,
            89.2,
            "AdvisoryLocalePush_HydroCoolingBay_sowing_window_Lot009"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_010",
            "opt_out_guard_controlledatmos",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            190,
            1,
            1.3,
            84.7,
            "AdvisoryLocalePush_ControlledAtmos_opt_out_guard_Lot010"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_011",
            "ivr_vernacular_sms_citycrossdock",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            253,
            2,
            1.45,
            80.2,
            "AdvisoryLocalePush_CityCrossDock_ivr_vernacular_sms_Lot011"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_012",
            "mandi_rate_digest_kiranamorningdrop",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            66,
            3,
            1.6,
            97.0,
            "AdvisoryLocalePush_KiranaMorningDrop_mandi_rate_digest_Lot012"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_013",
            "weather_hail_warn_directharvestbox",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            84,
            4,
            1.75,
            96.4,
            "AdvisoryLocalePush_DirectHarvestBox_weather_hail_warn_Lot013"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_014",
            "sowing_window_exportphytolane",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            112,
            5,
            1.9,
            93.0,
            "AdvisoryLocalePush_ExportPhytoLane_sowing_window_Lot014"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_015",
            "opt_out_guard_foodbankrecovery",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            155,
            1,
            2.05,
            89.2,
            "AdvisoryLocalePush_FoodBankRecovery_opt_out_guard_Lot015"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_016",
            "ivr_vernacular_sms_fpoaggregation",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            208,
            2,
            1.0,
            84.7,
            "AdvisoryLocalePush_FpoAggregation_ivr_vernacular_sms_Lot016"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_017",
            "mandi_rate_digest_packhouseline",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            271,
            3,
            1.15,
            80.2,
            "AdvisoryLocalePush_PackhouseLine_mandi_rate_digest_Lot017"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_018",
            "weather_hail_warn_reefertrunkline",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            84,
            4,
            1.3,
            97.0,
            "AdvisoryLocalePush_ReeferTrunkLine_weather_hail_warn_Lot018"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_019",
            "sowing_window_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            45,
            5,
            1.45,
            96.4,
            "AdvisoryLocalePush_HyperlocalDarkStore_sowing_window_Lot019"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_020",
            "opt_out_guard_horecakitchensupply",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            73,
            1,
            1.6,
            93.0,
            "AdvisoryLocalePush_HorecaKitchenSupply_opt_out_guard_Lot020"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_021",
            "ivr_vernacular_sms_mandispotauction",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            116,
            2,
            1.75,
            89.2,
            "AdvisoryLocalePush_MandiSpotAuction_ivr_vernacular_sms_Lot021"
        ));
        return rows;
    }

    private static List<AdvisoryLocalePushControlSpec> loadSortingStageSpecs() {
        List<AdvisoryLocalePushControlSpec> rows = new ArrayList<>(22);
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_022",
            "mandi_rate_digest_hyperlocaldarkstore",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "TableGrapes_AdvisoryLocalePush",
            229,
            3,
            1.9,
            81.4,
            "AdvisoryLocalePush_HyperlocalDarkStore_mandi_rate_digest_Lot022"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_023",
            "weather_hail_warn_horecakitchensupply",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "HighOilGroundnut_AdvisoryLocalePush",
            42,
            4,
            2.05,
            93.2,
            "AdvisoryLocalePush_HorecaKitchenSupply_weather_hail_warn_Lot023"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_024",
            "sowing_window_mandispotauction",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "LeafyGreens_AdvisoryLocalePush",
            60,
            5,
            1.0,
            97.0,
            "AdvisoryLocalePush_MandiSpotAuction_sowing_window_Lot024"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_025",
            "opt_out_guard_pulpprocessingdiv",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "BasmatiPaddy_AdvisoryLocalePush",
            88,
            1,
            1.15,
            94.2,
            "AdvisoryLocalePush_PulpProcessingDiv_opt_out_guard_Lot025"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_026",
            "ivr_vernacular_sms_villagecollection",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "ExoticBerries_AdvisoryLocalePush",
            131,
            2,
            1.3,
            90.4,
            "AdvisoryLocalePush_VillageCollection_ivr_vernacular_sms_Lot026"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_027",
            "mandi_rate_digest_hydrocoolingbay",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "TableGrapes_AdvisoryLocalePush",
            184,
            3,
            1.45,
            85.9,
            "AdvisoryLocalePush_HydroCoolingBay_mandi_rate_digest_Lot027"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_028",
            "weather_hail_warn_controlledatmos",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "HighOilGroundnut_AdvisoryLocalePush",
            247,
            4,
            1.6,
            81.4,
            "AdvisoryLocalePush_ControlledAtmos_weather_hail_warn_Lot028"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_029",
            "sowing_window_citycrossdock",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "LeafyGreens_AdvisoryLocalePush",
            60,
            5,
            1.75,
            93.2,
            "AdvisoryLocalePush_CityCrossDock_sowing_window_Lot029"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_030",
            "opt_out_guard_kiranamorningdrop",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "BasmatiPaddy_AdvisoryLocalePush",
            78,
            1,
            1.9,
            97.0,
            "AdvisoryLocalePush_KiranaMorningDrop_opt_out_guard_Lot030"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_031",
            "ivr_vernacular_sms_directharvestbox",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "ExoticBerries_AdvisoryLocalePush",
            106,
            2,
            2.05,
            94.2,
            "AdvisoryLocalePush_DirectHarvestBox_ivr_vernacular_sms_Lot031"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_032",
            "mandi_rate_digest_exportphytolane",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "TableGrapes_AdvisoryLocalePush",
            149,
            3,
            1.0,
            90.4,
            "AdvisoryLocalePush_ExportPhytoLane_mandi_rate_digest_Lot032"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_033",
            "weather_hail_warn_foodbankrecovery",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "HighOilGroundnut_AdvisoryLocalePush",
            202,
            4,
            1.15,
            85.9,
            "AdvisoryLocalePush_FoodBankRecovery_weather_hail_warn_Lot033"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_034",
            "sowing_window_fpoaggregation",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "LeafyGreens_AdvisoryLocalePush",
            265,
            5,
            1.3,
            81.4,
            "AdvisoryLocalePush_FpoAggregation_sowing_window_Lot034"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_035",
            "opt_out_guard_packhouseline",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "BasmatiPaddy_AdvisoryLocalePush",
            78,
            1,
            1.45,
            93.2,
            "AdvisoryLocalePush_PackhouseLine_opt_out_guard_Lot035"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_036",
            "ivr_vernacular_sms_reefertrunkline",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "ExoticBerries_AdvisoryLocalePush",
            96,
            2,
            1.6,
            97.0,
            "AdvisoryLocalePush_ReeferTrunkLine_ivr_vernacular_sms_Lot036"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_037",
            "mandi_rate_digest_hyperlocaldarkstore",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "TableGrapes_AdvisoryLocalePush",
            124,
            3,
            1.75,
            94.2,
            "AdvisoryLocalePush_HyperlocalDarkStore_mandi_rate_digest_Lot037"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_038",
            "weather_hail_warn_horecakitchensupply",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "HighOilGroundnut_AdvisoryLocalePush",
            110,
            4,
            1.9,
            90.4,
            "AdvisoryLocalePush_HorecaKitchenSupply_weather_hail_warn_Lot038"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_039",
            "sowing_window_mandispotauction",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "LeafyGreens_AdvisoryLocalePush",
            163,
            5,
            2.05,
            85.9,
            "AdvisoryLocalePush_MandiSpotAuction_sowing_window_Lot039"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_040",
            "opt_out_guard_pulpprocessingdiv",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "BasmatiPaddy_AdvisoryLocalePush",
            226,
            1,
            1.0,
            81.4,
            "AdvisoryLocalePush_PulpProcessingDiv_opt_out_guard_Lot040"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_041",
            "ivr_vernacular_sms_villagecollection",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "ExoticBerries_AdvisoryLocalePush",
            39,
            2,
            1.15,
            93.2,
            "AdvisoryLocalePush_VillageCollection_ivr_vernacular_sms_Lot041"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_042",
            "mandi_rate_digest_hydrocoolingbay",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "TableGrapes_AdvisoryLocalePush",
            57,
            3,
            1.3,
            97.0,
            "AdvisoryLocalePush_HydroCoolingBay_mandi_rate_digest_Lot042"
        ));
        return rows;
    }

    private static List<AdvisoryLocalePushControlSpec> loadColdTransitStageSpecs() {
        List<AdvisoryLocalePushControlSpec> rows = new ArrayList<>(22);
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_043",
            "weather_hail_warn_pulpprocessingdiv",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            125,
            4,
            1.45,
            91.6,
            "AdvisoryLocalePush_PulpProcessingDiv_weather_hail_warn_Lot043"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_044",
            "sowing_window_villagecollection",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            178,
            5,
            1.6,
            87.1,
            "AdvisoryLocalePush_VillageCollection_sowing_window_Lot044"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_045",
            "opt_out_guard_hydrocoolingbay",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            241,
            1,
            1.75,
            82.6,
            "AdvisoryLocalePush_HydroCoolingBay_opt_out_guard_Lot045"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_046",
            "ivr_vernacular_sms_controlledatmos",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            54,
            2,
            1.9,
            94.4,
            "AdvisoryLocalePush_ControlledAtmos_ivr_vernacular_sms_Lot046"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_047",
            "mandi_rate_digest_citycrossdock",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            72,
            3,
            2.05,
            91.6,
            "AdvisoryLocalePush_CityCrossDock_mandi_rate_digest_Lot047"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_048",
            "weather_hail_warn_kiranamorningdrop",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            100,
            4,
            1.0,
            95.4,
            "AdvisoryLocalePush_KiranaMorningDrop_weather_hail_warn_Lot048"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_049",
            "sowing_window_directharvestbox",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            143,
            5,
            1.15,
            91.6,
            "AdvisoryLocalePush_DirectHarvestBox_sowing_window_Lot049"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_050",
            "opt_out_guard_exportphytolane",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            196,
            1,
            1.3,
            87.1,
            "AdvisoryLocalePush_ExportPhytoLane_opt_out_guard_Lot050"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_051",
            "ivr_vernacular_sms_foodbankrecovery",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            259,
            2,
            1.45,
            82.6,
            "AdvisoryLocalePush_FoodBankRecovery_ivr_vernacular_sms_Lot051"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_052",
            "mandi_rate_digest_fpoaggregation",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            72,
            3,
            1.6,
            94.4,
            "AdvisoryLocalePush_FpoAggregation_mandi_rate_digest_Lot052"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_053",
            "weather_hail_warn_packhouseline",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            90,
            4,
            1.75,
            91.6,
            "AdvisoryLocalePush_PackhouseLine_weather_hail_warn_Lot053"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_054",
            "sowing_window_reefertrunkline",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            118,
            5,
            1.9,
            95.4,
            "AdvisoryLocalePush_ReeferTrunkLine_sowing_window_Lot054"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_055",
            "opt_out_guard_hyperlocaldarkstore",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            161,
            1,
            2.05,
            91.6,
            "AdvisoryLocalePush_HyperlocalDarkStore_opt_out_guard_Lot055"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_056",
            "ivr_vernacular_sms_horecakitchensupply",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            214,
            2,
            1.0,
            87.1,
            "AdvisoryLocalePush_HorecaKitchenSupply_ivr_vernacular_sms_Lot056"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_057",
            "mandi_rate_digest_mandispotauction",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            220,
            3,
            1.15,
            82.6,
            "AdvisoryLocalePush_MandiSpotAuction_mandi_rate_digest_Lot057"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_058",
            "weather_hail_warn_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            33,
            4,
            1.3,
            94.4,
            "AdvisoryLocalePush_PulpProcessingDiv_weather_hail_warn_Lot058"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_059",
            "sowing_window_villagecollection",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            51,
            5,
            1.45,
            91.6,
            "AdvisoryLocalePush_VillageCollection_sowing_window_Lot059"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_060",
            "opt_out_guard_hydrocoolingbay",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            79,
            1,
            1.6,
            95.4,
            "AdvisoryLocalePush_HydroCoolingBay_opt_out_guard_Lot060"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_061",
            "ivr_vernacular_sms_controlledatmos",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            122,
            2,
            1.75,
            91.6,
            "AdvisoryLocalePush_ControlledAtmos_ivr_vernacular_sms_Lot061"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_062",
            "mandi_rate_digest_citycrossdock",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            175,
            3,
            1.9,
            87.1,
            "AdvisoryLocalePush_CityCrossDock_mandi_rate_digest_Lot062"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_063",
            "weather_hail_warn_kiranamorningdrop",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            238,
            4,
            2.05,
            82.6,
            "AdvisoryLocalePush_KiranaMorningDrop_weather_hail_warn_Lot063"
        ));
        return rows;
    }

    private static List<AdvisoryLocalePushControlSpec> loadDarkStoreStageSpecs() {
        List<AdvisoryLocalePushControlSpec> rows = new ArrayList<>(22);
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_064",
            "sowing_window_controlledatmos",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "BasmatiPaddy_AdvisoryLocalePush",
            66,
            5,
            1.0,
            92.8,
            "AdvisoryLocalePush_ControlledAtmos_sowing_window_Lot064"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_065",
            "opt_out_guard_citycrossdock",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "ExoticBerries_AdvisoryLocalePush",
            94,
            1,
            1.15,
            89.4,
            "AdvisoryLocalePush_CityCrossDock_opt_out_guard_Lot065"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_066",
            "ivr_vernacular_sms_kiranamorningdrop",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "TableGrapes_AdvisoryLocalePush",
            137,
            2,
            1.3,
            92.8,
            "AdvisoryLocalePush_KiranaMorningDrop_ivr_vernacular_sms_Lot066"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_067",
            "mandi_rate_digest_directharvestbox",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "HighOilGroundnut_AdvisoryLocalePush",
            190,
            3,
            1.45,
            88.3,
            "AdvisoryLocalePush_DirectHarvestBox_mandi_rate_digest_Lot067"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_068",
            "weather_hail_warn_exportphytolane",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "LeafyGreens_AdvisoryLocalePush",
            253,
            4,
            1.6,
            83.8,
            "AdvisoryLocalePush_ExportPhytoLane_weather_hail_warn_Lot068"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_069",
            "sowing_window_foodbankrecovery",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "BasmatiPaddy_AdvisoryLocalePush",
            66,
            5,
            1.75,
            95.6,
            "AdvisoryLocalePush_FoodBankRecovery_sowing_window_Lot069"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_070",
            "opt_out_guard_fpoaggregation",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "ExoticBerries_AdvisoryLocalePush",
            84,
            1,
            1.9,
            92.8,
            "AdvisoryLocalePush_FpoAggregation_opt_out_guard_Lot070"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_071",
            "ivr_vernacular_sms_packhouseline",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "TableGrapes_AdvisoryLocalePush",
            112,
            2,
            2.05,
            89.4,
            "AdvisoryLocalePush_PackhouseLine_ivr_vernacular_sms_Lot071"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_072",
            "mandi_rate_digest_reefertrunkline",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "HighOilGroundnut_AdvisoryLocalePush",
            155,
            3,
            1.0,
            92.8,
            "AdvisoryLocalePush_ReeferTrunkLine_mandi_rate_digest_Lot072"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_073",
            "weather_hail_warn_hyperlocaldarkstore",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "LeafyGreens_AdvisoryLocalePush",
            208,
            4,
            1.15,
            88.3,
            "AdvisoryLocalePush_HyperlocalDarkStore_weather_hail_warn_Lot073"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_074",
            "sowing_window_horecakitchensupply",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "BasmatiPaddy_AdvisoryLocalePush",
            271,
            5,
            1.3,
            83.8,
            "AdvisoryLocalePush_HorecaKitchenSupply_sowing_window_Lot074"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_075",
            "opt_out_guard_mandispotauction",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "ExoticBerries_AdvisoryLocalePush",
            84,
            1,
            1.45,
            95.6,
            "AdvisoryLocalePush_MandiSpotAuction_opt_out_guard_Lot075"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_076",
            "ivr_vernacular_sms_pulpprocessingdiv",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "TableGrapes_AdvisoryLocalePush",
            45,
            2,
            1.6,
            92.8,
            "AdvisoryLocalePush_PulpProcessingDiv_ivr_vernacular_sms_Lot076"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_077",
            "mandi_rate_digest_villagecollection",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "HighOilGroundnut_AdvisoryLocalePush",
            73,
            3,
            1.75,
            89.4,
            "AdvisoryLocalePush_VillageCollection_mandi_rate_digest_Lot077"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_078",
            "weather_hail_warn_hydrocoolingbay",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "LeafyGreens_AdvisoryLocalePush",
            116,
            4,
            1.9,
            92.8,
            "AdvisoryLocalePush_HydroCoolingBay_weather_hail_warn_Lot078"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_079",
            "sowing_window_controlledatmos",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "BasmatiPaddy_AdvisoryLocalePush",
            169,
            5,
            2.05,
            88.3,
            "AdvisoryLocalePush_ControlledAtmos_sowing_window_Lot079"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_080",
            "opt_out_guard_citycrossdock",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "ExoticBerries_AdvisoryLocalePush",
            232,
            1,
            1.0,
            83.8,
            "AdvisoryLocalePush_CityCrossDock_opt_out_guard_Lot080"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_081",
            "ivr_vernacular_sms_kiranamorningdrop",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "TableGrapes_AdvisoryLocalePush",
            45,
            2,
            1.15,
            95.6,
            "AdvisoryLocalePush_KiranaMorningDrop_ivr_vernacular_sms_Lot081"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_082",
            "mandi_rate_digest_directharvestbox",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "HighOilGroundnut_AdvisoryLocalePush",
            63,
            3,
            1.3,
            92.8,
            "AdvisoryLocalePush_DirectHarvestBox_mandi_rate_digest_Lot082"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_083",
            "weather_hail_warn_exportphytolane",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "LeafyGreens_AdvisoryLocalePush",
            91,
            4,
            1.45,
            89.4,
            "AdvisoryLocalePush_ExportPhytoLane_weather_hail_warn_Lot083"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_084",
            "sowing_window_foodbankrecovery",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "BasmatiPaddy_AdvisoryLocalePush",
            134,
            5,
            1.6,
            92.8,
            "AdvisoryLocalePush_FoodBankRecovery_sowing_window_Lot084"
        ));
        return rows;
    }

    private static List<AdvisoryLocalePushControlSpec> loadSettlementStageSpecs() {
        List<AdvisoryLocalePushControlSpec> rows = new ArrayList<>(22);
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_085",
            "opt_out_guard_directharvestbox",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            247,
            1,
            1.75,
            85.0,
            "AdvisoryLocalePush_DirectHarvestBox_opt_out_guard_Lot085"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_086",
            "ivr_vernacular_sms_exportphytolane",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            60,
            2,
            1.9,
            96.8,
            "AdvisoryLocalePush_ExportPhytoLane_ivr_vernacular_sms_Lot086"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_087",
            "mandi_rate_digest_foodbankrecovery",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            78,
            3,
            2.05,
            94.0,
            "AdvisoryLocalePush_FoodBankRecovery_mandi_rate_digest_Lot087"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_088",
            "weather_hail_warn_fpoaggregation",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            106,
            4,
            1.0,
            90.6,
            "AdvisoryLocalePush_FpoAggregation_weather_hail_warn_Lot088"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_089",
            "sowing_window_packhouseline",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            149,
            5,
            1.15,
            86.8,
            "AdvisoryLocalePush_PackhouseLine_sowing_window_Lot089"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_090",
            "opt_out_guard_reefertrunkline",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            202,
            1,
            1.3,
            89.5,
            "AdvisoryLocalePush_ReeferTrunkLine_opt_out_guard_Lot090"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_091",
            "ivr_vernacular_sms_hyperlocaldarkstore",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            265,
            2,
            1.45,
            85.0,
            "AdvisoryLocalePush_HyperlocalDarkStore_ivr_vernacular_sms_Lot091"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_092",
            "mandi_rate_digest_horecakitchensupply",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            78,
            3,
            1.6,
            96.8,
            "AdvisoryLocalePush_HorecaKitchenSupply_mandi_rate_digest_Lot092"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_093",
            "weather_hail_warn_mandispotauction",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            96,
            4,
            1.75,
            94.0,
            "AdvisoryLocalePush_MandiSpotAuction_weather_hail_warn_Lot093"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_094",
            "sowing_window_pulpprocessingdiv",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            124,
            5,
            1.9,
            90.6,
            "AdvisoryLocalePush_PulpProcessingDiv_sowing_window_Lot094"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_095",
            "opt_out_guard_villagecollection",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            110,
            1,
            2.05,
            86.8,
            "AdvisoryLocalePush_VillageCollection_opt_out_guard_Lot095"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_096",
            "ivr_vernacular_sms_hydrocoolingbay",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            163,
            2,
            1.0,
            89.5,
            "AdvisoryLocalePush_HydroCoolingBay_ivr_vernacular_sms_Lot096"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_097",
            "mandi_rate_digest_controlledatmos",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            226,
            3,
            1.15,
            85.0,
            "AdvisoryLocalePush_ControlledAtmos_mandi_rate_digest_Lot097"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_098",
            "weather_hail_warn_citycrossdock",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            39,
            4,
            1.3,
            96.8,
            "AdvisoryLocalePush_CityCrossDock_weather_hail_warn_Lot098"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_099",
            "sowing_window_kiranamorningdrop",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            57,
            5,
            1.45,
            94.0,
            "AdvisoryLocalePush_KiranaMorningDrop_sowing_window_Lot099"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_100",
            "opt_out_guard_directharvestbox",
            "UPI_T1_SETTLE_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            85,
            1,
            1.6,
            90.6,
            "AdvisoryLocalePush_DirectHarvestBox_opt_out_guard_Lot100"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_ivr_vernacular_sms_101",
            "ivr_vernacular_sms_exportphytolane",
            "IOT_LORA_POLL_ADVISORYLOCALEPUSH",
            "SpiceCardamom_AdvisoryLocalePush",
            128,
            2,
            1.75,
            86.8,
            "AdvisoryLocalePush_ExportPhytoLane_ivr_vernacular_sms_Lot101"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_mandi_rate_digest_102",
            "mandi_rate_digest_foodbankrecovery",
            "VRP_MILK_RUN_ADVISORYLOCALEPUSH",
            "CitrusOrchards_AdvisoryLocalePush",
            181,
            3,
            1.9,
            89.5,
            "AdvisoryLocalePush_FoodBankRecovery_mandi_rate_digest_Lot102"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_weather_hail_warn_103",
            "weather_hail_warn_fpoaggregation",
            "COA_MRL_ASSAY_ADVISORYLOCALEPUSH",
            "A2DairyColdChain_AdvisoryLocalePush",
            244,
            4,
            2.05,
            85.0,
            "AdvisoryLocalePush_FpoAggregation_weather_hail_warn_Lot103"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_sowing_window_104",
            "sowing_window_packhouseline",
            "COLD_CHAIN_2_4C_ADVISORYLOCALEPUSH",
            "SolanaceousVeg_AdvisoryLocalePush",
            57,
            5,
            1.0,
            96.8,
            "AdvisoryLocalePush_PackhouseLine_sowing_window_Lot104"
        ));
        rows.add(new AdvisoryLocalePushControlSpec(
            "ac_advisory_locale_push_opt_out_guard_105",
            "opt_out_guard_reefertrunkline",
            "FEFO_LOT_LOCK_ADVISORYLOCALEPUSH",
            "DurumWheat_AdvisoryLocalePush",
            75,
            1,
            1.15,
            94.0,
            "AdvisoryLocalePush_ReeferTrunkLine_opt_out_guard_Lot105"
        ));
        return rows;
    }

    public double computeAdvisoryLocalePushIvrVernacularSmsYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AdvisoryLocalePush.ivr_vernacular_sms");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAdvisoryLocalePushMandiRateDigestYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AdvisoryLocalePush.mandi_rate_digest");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAdvisoryLocalePushWeatherHailWarnYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AdvisoryLocalePush.weather_hail_warn");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAdvisoryLocalePushSowingWindowYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AdvisoryLocalePush.sowing_window");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAdvisoryLocalePushOptOutGuardYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AdvisoryLocalePush.opt_out_guard");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
