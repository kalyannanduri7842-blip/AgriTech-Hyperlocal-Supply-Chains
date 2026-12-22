package com.agriconnect.supplychain.supplysecurity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ApiBurstRatelimitChainEngine {

    public record ApiBurstRatelimitControlSpec(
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

    public record ApiBurstRatelimitComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ApiBurstRatelimitControlSpec> exceptionsFound
    ) {}

    private final Map<String, ApiBurstRatelimitControlSpec> specLedger = new LinkedHashMap<>();

    public ApiBurstRatelimitChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ApiBurstRatelimitControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ApiBurstRatelimitComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ApiBurstRatelimitControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ApiBurstRatelimitComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ApiBurstRatelimitControlSpec> loadHarvestStageSpecs() {
        List<ApiBurstRatelimitControlSpec> rows = new ArrayList<>(22);
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_001",
            "iot_ingest_bucket_fpoaggregation",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            48,
            2,
            1.15,
            96.4,
            "ApiBurstRatelimit_FpoAggregation_iot_ingest_bucket_Lot001"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_002",
            "otp_sms_limit_3_packhouseline",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            76,
            3,
            1.3,
            93.0,
            "ApiBurstRatelimit_PackhouseLine_otp_sms_limit_3_Lot002"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_003",
            "checkout_lock_rpm_reefertrunkline",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            119,
            4,
            1.45,
            89.2,
            "ApiBurstRatelimit_ReeferTrunkLine_checkout_lock_rpm_Lot003"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_004",
            "ip_cidr_block_hyperlocaldarkstore",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            172,
            5,
            1.6,
            84.7,
            "ApiBurstRatelimit_HyperlocalDarkStore_ip_cidr_block_Lot004"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_005",
            "retry_after_sec_horecakitchensupply",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            235,
            1,
            1.75,
            80.2,
            "ApiBurstRatelimit_HorecaKitchenSupply_retry_after_sec_Lot005"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_006",
            "iot_ingest_bucket_mandispotauction",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            48,
            2,
            1.9,
            97.0,
            "ApiBurstRatelimit_MandiSpotAuction_iot_ingest_bucket_Lot006"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_007",
            "otp_sms_limit_3_pulpprocessingdiv",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            66,
            3,
            2.05,
            96.4,
            "ApiBurstRatelimit_PulpProcessingDiv_otp_sms_limit_3_Lot007"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_008",
            "checkout_lock_rpm_villagecollection",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            94,
            4,
            1.0,
            93.0,
            "ApiBurstRatelimit_VillageCollection_checkout_lock_rpm_Lot008"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_009",
            "ip_cidr_block_hydrocoolingbay",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            137,
            5,
            1.15,
            89.2,
            "ApiBurstRatelimit_HydroCoolingBay_ip_cidr_block_Lot009"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_010",
            "retry_after_sec_controlledatmos",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            190,
            1,
            1.3,
            84.7,
            "ApiBurstRatelimit_ControlledAtmos_retry_after_sec_Lot010"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_011",
            "iot_ingest_bucket_citycrossdock",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            253,
            2,
            1.45,
            80.2,
            "ApiBurstRatelimit_CityCrossDock_iot_ingest_bucket_Lot011"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_012",
            "otp_sms_limit_3_kiranamorningdrop",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            66,
            3,
            1.6,
            97.0,
            "ApiBurstRatelimit_KiranaMorningDrop_otp_sms_limit_3_Lot012"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_013",
            "checkout_lock_rpm_directharvestbox",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            84,
            4,
            1.75,
            96.4,
            "ApiBurstRatelimit_DirectHarvestBox_checkout_lock_rpm_Lot013"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_014",
            "ip_cidr_block_exportphytolane",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            112,
            5,
            1.9,
            93.0,
            "ApiBurstRatelimit_ExportPhytoLane_ip_cidr_block_Lot014"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_015",
            "retry_after_sec_foodbankrecovery",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            155,
            1,
            2.05,
            89.2,
            "ApiBurstRatelimit_FoodBankRecovery_retry_after_sec_Lot015"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_016",
            "iot_ingest_bucket_fpoaggregation",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            208,
            2,
            1.0,
            84.7,
            "ApiBurstRatelimit_FpoAggregation_iot_ingest_bucket_Lot016"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_017",
            "otp_sms_limit_3_packhouseline",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            271,
            3,
            1.15,
            80.2,
            "ApiBurstRatelimit_PackhouseLine_otp_sms_limit_3_Lot017"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_018",
            "checkout_lock_rpm_reefertrunkline",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            84,
            4,
            1.3,
            97.0,
            "ApiBurstRatelimit_ReeferTrunkLine_checkout_lock_rpm_Lot018"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_019",
            "ip_cidr_block_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            45,
            5,
            1.45,
            96.4,
            "ApiBurstRatelimit_HyperlocalDarkStore_ip_cidr_block_Lot019"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_020",
            "retry_after_sec_horecakitchensupply",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            73,
            1,
            1.6,
            93.0,
            "ApiBurstRatelimit_HorecaKitchenSupply_retry_after_sec_Lot020"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_021",
            "iot_ingest_bucket_mandispotauction",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            116,
            2,
            1.75,
            89.2,
            "ApiBurstRatelimit_MandiSpotAuction_iot_ingest_bucket_Lot021"
        ));
        return rows;
    }

    private static List<ApiBurstRatelimitControlSpec> loadSortingStageSpecs() {
        List<ApiBurstRatelimitControlSpec> rows = new ArrayList<>(22);
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_022",
            "otp_sms_limit_3_hyperlocaldarkstore",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "TableGrapes_ApiBurstRatelimit",
            229,
            3,
            1.9,
            81.4,
            "ApiBurstRatelimit_HyperlocalDarkStore_otp_sms_limit_3_Lot022"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_023",
            "checkout_lock_rpm_horecakitchensupply",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "HighOilGroundnut_ApiBurstRatelimit",
            42,
            4,
            2.05,
            93.2,
            "ApiBurstRatelimit_HorecaKitchenSupply_checkout_lock_rpm_Lot023"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_024",
            "ip_cidr_block_mandispotauction",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "LeafyGreens_ApiBurstRatelimit",
            60,
            5,
            1.0,
            97.0,
            "ApiBurstRatelimit_MandiSpotAuction_ip_cidr_block_Lot024"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_025",
            "retry_after_sec_pulpprocessingdiv",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "BasmatiPaddy_ApiBurstRatelimit",
            88,
            1,
            1.15,
            94.2,
            "ApiBurstRatelimit_PulpProcessingDiv_retry_after_sec_Lot025"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_026",
            "iot_ingest_bucket_villagecollection",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "ExoticBerries_ApiBurstRatelimit",
            131,
            2,
            1.3,
            90.4,
            "ApiBurstRatelimit_VillageCollection_iot_ingest_bucket_Lot026"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_027",
            "otp_sms_limit_3_hydrocoolingbay",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "TableGrapes_ApiBurstRatelimit",
            184,
            3,
            1.45,
            85.9,
            "ApiBurstRatelimit_HydroCoolingBay_otp_sms_limit_3_Lot027"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_028",
            "checkout_lock_rpm_controlledatmos",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "HighOilGroundnut_ApiBurstRatelimit",
            247,
            4,
            1.6,
            81.4,
            "ApiBurstRatelimit_ControlledAtmos_checkout_lock_rpm_Lot028"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_029",
            "ip_cidr_block_citycrossdock",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "LeafyGreens_ApiBurstRatelimit",
            60,
            5,
            1.75,
            93.2,
            "ApiBurstRatelimit_CityCrossDock_ip_cidr_block_Lot029"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_030",
            "retry_after_sec_kiranamorningdrop",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "BasmatiPaddy_ApiBurstRatelimit",
            78,
            1,
            1.9,
            97.0,
            "ApiBurstRatelimit_KiranaMorningDrop_retry_after_sec_Lot030"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_031",
            "iot_ingest_bucket_directharvestbox",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "ExoticBerries_ApiBurstRatelimit",
            106,
            2,
            2.05,
            94.2,
            "ApiBurstRatelimit_DirectHarvestBox_iot_ingest_bucket_Lot031"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_032",
            "otp_sms_limit_3_exportphytolane",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "TableGrapes_ApiBurstRatelimit",
            149,
            3,
            1.0,
            90.4,
            "ApiBurstRatelimit_ExportPhytoLane_otp_sms_limit_3_Lot032"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_033",
            "checkout_lock_rpm_foodbankrecovery",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "HighOilGroundnut_ApiBurstRatelimit",
            202,
            4,
            1.15,
            85.9,
            "ApiBurstRatelimit_FoodBankRecovery_checkout_lock_rpm_Lot033"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_034",
            "ip_cidr_block_fpoaggregation",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "LeafyGreens_ApiBurstRatelimit",
            265,
            5,
            1.3,
            81.4,
            "ApiBurstRatelimit_FpoAggregation_ip_cidr_block_Lot034"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_035",
            "retry_after_sec_packhouseline",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "BasmatiPaddy_ApiBurstRatelimit",
            78,
            1,
            1.45,
            93.2,
            "ApiBurstRatelimit_PackhouseLine_retry_after_sec_Lot035"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_036",
            "iot_ingest_bucket_reefertrunkline",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "ExoticBerries_ApiBurstRatelimit",
            96,
            2,
            1.6,
            97.0,
            "ApiBurstRatelimit_ReeferTrunkLine_iot_ingest_bucket_Lot036"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_037",
            "otp_sms_limit_3_hyperlocaldarkstore",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "TableGrapes_ApiBurstRatelimit",
            124,
            3,
            1.75,
            94.2,
            "ApiBurstRatelimit_HyperlocalDarkStore_otp_sms_limit_3_Lot037"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_038",
            "checkout_lock_rpm_horecakitchensupply",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "HighOilGroundnut_ApiBurstRatelimit",
            110,
            4,
            1.9,
            90.4,
            "ApiBurstRatelimit_HorecaKitchenSupply_checkout_lock_rpm_Lot038"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_039",
            "ip_cidr_block_mandispotauction",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "LeafyGreens_ApiBurstRatelimit",
            163,
            5,
            2.05,
            85.9,
            "ApiBurstRatelimit_MandiSpotAuction_ip_cidr_block_Lot039"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_040",
            "retry_after_sec_pulpprocessingdiv",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "BasmatiPaddy_ApiBurstRatelimit",
            226,
            1,
            1.0,
            81.4,
            "ApiBurstRatelimit_PulpProcessingDiv_retry_after_sec_Lot040"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_041",
            "iot_ingest_bucket_villagecollection",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "ExoticBerries_ApiBurstRatelimit",
            39,
            2,
            1.15,
            93.2,
            "ApiBurstRatelimit_VillageCollection_iot_ingest_bucket_Lot041"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_042",
            "otp_sms_limit_3_hydrocoolingbay",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "TableGrapes_ApiBurstRatelimit",
            57,
            3,
            1.3,
            97.0,
            "ApiBurstRatelimit_HydroCoolingBay_otp_sms_limit_3_Lot042"
        ));
        return rows;
    }

    private static List<ApiBurstRatelimitControlSpec> loadColdTransitStageSpecs() {
        List<ApiBurstRatelimitControlSpec> rows = new ArrayList<>(22);
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_043",
            "checkout_lock_rpm_pulpprocessingdiv",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            125,
            4,
            1.45,
            91.6,
            "ApiBurstRatelimit_PulpProcessingDiv_checkout_lock_rpm_Lot043"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_044",
            "ip_cidr_block_villagecollection",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            178,
            5,
            1.6,
            87.1,
            "ApiBurstRatelimit_VillageCollection_ip_cidr_block_Lot044"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_045",
            "retry_after_sec_hydrocoolingbay",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            241,
            1,
            1.75,
            82.6,
            "ApiBurstRatelimit_HydroCoolingBay_retry_after_sec_Lot045"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_046",
            "iot_ingest_bucket_controlledatmos",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            54,
            2,
            1.9,
            94.4,
            "ApiBurstRatelimit_ControlledAtmos_iot_ingest_bucket_Lot046"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_047",
            "otp_sms_limit_3_citycrossdock",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            72,
            3,
            2.05,
            91.6,
            "ApiBurstRatelimit_CityCrossDock_otp_sms_limit_3_Lot047"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_048",
            "checkout_lock_rpm_kiranamorningdrop",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            100,
            4,
            1.0,
            95.4,
            "ApiBurstRatelimit_KiranaMorningDrop_checkout_lock_rpm_Lot048"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_049",
            "ip_cidr_block_directharvestbox",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            143,
            5,
            1.15,
            91.6,
            "ApiBurstRatelimit_DirectHarvestBox_ip_cidr_block_Lot049"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_050",
            "retry_after_sec_exportphytolane",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            196,
            1,
            1.3,
            87.1,
            "ApiBurstRatelimit_ExportPhytoLane_retry_after_sec_Lot050"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_051",
            "iot_ingest_bucket_foodbankrecovery",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            259,
            2,
            1.45,
            82.6,
            "ApiBurstRatelimit_FoodBankRecovery_iot_ingest_bucket_Lot051"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_052",
            "otp_sms_limit_3_fpoaggregation",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            72,
            3,
            1.6,
            94.4,
            "ApiBurstRatelimit_FpoAggregation_otp_sms_limit_3_Lot052"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_053",
            "checkout_lock_rpm_packhouseline",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            90,
            4,
            1.75,
            91.6,
            "ApiBurstRatelimit_PackhouseLine_checkout_lock_rpm_Lot053"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_054",
            "ip_cidr_block_reefertrunkline",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            118,
            5,
            1.9,
            95.4,
            "ApiBurstRatelimit_ReeferTrunkLine_ip_cidr_block_Lot054"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_055",
            "retry_after_sec_hyperlocaldarkstore",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            161,
            1,
            2.05,
            91.6,
            "ApiBurstRatelimit_HyperlocalDarkStore_retry_after_sec_Lot055"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_056",
            "iot_ingest_bucket_horecakitchensupply",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            214,
            2,
            1.0,
            87.1,
            "ApiBurstRatelimit_HorecaKitchenSupply_iot_ingest_bucket_Lot056"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_057",
            "otp_sms_limit_3_mandispotauction",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            220,
            3,
            1.15,
            82.6,
            "ApiBurstRatelimit_MandiSpotAuction_otp_sms_limit_3_Lot057"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_058",
            "checkout_lock_rpm_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            33,
            4,
            1.3,
            94.4,
            "ApiBurstRatelimit_PulpProcessingDiv_checkout_lock_rpm_Lot058"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_059",
            "ip_cidr_block_villagecollection",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            51,
            5,
            1.45,
            91.6,
            "ApiBurstRatelimit_VillageCollection_ip_cidr_block_Lot059"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_060",
            "retry_after_sec_hydrocoolingbay",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            79,
            1,
            1.6,
            95.4,
            "ApiBurstRatelimit_HydroCoolingBay_retry_after_sec_Lot060"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_061",
            "iot_ingest_bucket_controlledatmos",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            122,
            2,
            1.75,
            91.6,
            "ApiBurstRatelimit_ControlledAtmos_iot_ingest_bucket_Lot061"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_062",
            "otp_sms_limit_3_citycrossdock",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            175,
            3,
            1.9,
            87.1,
            "ApiBurstRatelimit_CityCrossDock_otp_sms_limit_3_Lot062"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_063",
            "checkout_lock_rpm_kiranamorningdrop",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            238,
            4,
            2.05,
            82.6,
            "ApiBurstRatelimit_KiranaMorningDrop_checkout_lock_rpm_Lot063"
        ));
        return rows;
    }

    private static List<ApiBurstRatelimitControlSpec> loadDarkStoreStageSpecs() {
        List<ApiBurstRatelimitControlSpec> rows = new ArrayList<>(22);
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_064",
            "ip_cidr_block_controlledatmos",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "BasmatiPaddy_ApiBurstRatelimit",
            66,
            5,
            1.0,
            92.8,
            "ApiBurstRatelimit_ControlledAtmos_ip_cidr_block_Lot064"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_065",
            "retry_after_sec_citycrossdock",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "ExoticBerries_ApiBurstRatelimit",
            94,
            1,
            1.15,
            89.4,
            "ApiBurstRatelimit_CityCrossDock_retry_after_sec_Lot065"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_066",
            "iot_ingest_bucket_kiranamorningdrop",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "TableGrapes_ApiBurstRatelimit",
            137,
            2,
            1.3,
            92.8,
            "ApiBurstRatelimit_KiranaMorningDrop_iot_ingest_bucket_Lot066"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_067",
            "otp_sms_limit_3_directharvestbox",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "HighOilGroundnut_ApiBurstRatelimit",
            190,
            3,
            1.45,
            88.3,
            "ApiBurstRatelimit_DirectHarvestBox_otp_sms_limit_3_Lot067"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_068",
            "checkout_lock_rpm_exportphytolane",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "LeafyGreens_ApiBurstRatelimit",
            253,
            4,
            1.6,
            83.8,
            "ApiBurstRatelimit_ExportPhytoLane_checkout_lock_rpm_Lot068"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_069",
            "ip_cidr_block_foodbankrecovery",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "BasmatiPaddy_ApiBurstRatelimit",
            66,
            5,
            1.75,
            95.6,
            "ApiBurstRatelimit_FoodBankRecovery_ip_cidr_block_Lot069"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_070",
            "retry_after_sec_fpoaggregation",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "ExoticBerries_ApiBurstRatelimit",
            84,
            1,
            1.9,
            92.8,
            "ApiBurstRatelimit_FpoAggregation_retry_after_sec_Lot070"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_071",
            "iot_ingest_bucket_packhouseline",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "TableGrapes_ApiBurstRatelimit",
            112,
            2,
            2.05,
            89.4,
            "ApiBurstRatelimit_PackhouseLine_iot_ingest_bucket_Lot071"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_072",
            "otp_sms_limit_3_reefertrunkline",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "HighOilGroundnut_ApiBurstRatelimit",
            155,
            3,
            1.0,
            92.8,
            "ApiBurstRatelimit_ReeferTrunkLine_otp_sms_limit_3_Lot072"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_073",
            "checkout_lock_rpm_hyperlocaldarkstore",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "LeafyGreens_ApiBurstRatelimit",
            208,
            4,
            1.15,
            88.3,
            "ApiBurstRatelimit_HyperlocalDarkStore_checkout_lock_rpm_Lot073"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_074",
            "ip_cidr_block_horecakitchensupply",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "BasmatiPaddy_ApiBurstRatelimit",
            271,
            5,
            1.3,
            83.8,
            "ApiBurstRatelimit_HorecaKitchenSupply_ip_cidr_block_Lot074"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_075",
            "retry_after_sec_mandispotauction",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "ExoticBerries_ApiBurstRatelimit",
            84,
            1,
            1.45,
            95.6,
            "ApiBurstRatelimit_MandiSpotAuction_retry_after_sec_Lot075"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_076",
            "iot_ingest_bucket_pulpprocessingdiv",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "TableGrapes_ApiBurstRatelimit",
            45,
            2,
            1.6,
            92.8,
            "ApiBurstRatelimit_PulpProcessingDiv_iot_ingest_bucket_Lot076"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_077",
            "otp_sms_limit_3_villagecollection",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "HighOilGroundnut_ApiBurstRatelimit",
            73,
            3,
            1.75,
            89.4,
            "ApiBurstRatelimit_VillageCollection_otp_sms_limit_3_Lot077"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_078",
            "checkout_lock_rpm_hydrocoolingbay",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "LeafyGreens_ApiBurstRatelimit",
            116,
            4,
            1.9,
            92.8,
            "ApiBurstRatelimit_HydroCoolingBay_checkout_lock_rpm_Lot078"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_079",
            "ip_cidr_block_controlledatmos",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "BasmatiPaddy_ApiBurstRatelimit",
            169,
            5,
            2.05,
            88.3,
            "ApiBurstRatelimit_ControlledAtmos_ip_cidr_block_Lot079"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_080",
            "retry_after_sec_citycrossdock",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "ExoticBerries_ApiBurstRatelimit",
            232,
            1,
            1.0,
            83.8,
            "ApiBurstRatelimit_CityCrossDock_retry_after_sec_Lot080"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_081",
            "iot_ingest_bucket_kiranamorningdrop",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "TableGrapes_ApiBurstRatelimit",
            45,
            2,
            1.15,
            95.6,
            "ApiBurstRatelimit_KiranaMorningDrop_iot_ingest_bucket_Lot081"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_082",
            "otp_sms_limit_3_directharvestbox",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "HighOilGroundnut_ApiBurstRatelimit",
            63,
            3,
            1.3,
            92.8,
            "ApiBurstRatelimit_DirectHarvestBox_otp_sms_limit_3_Lot082"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_083",
            "checkout_lock_rpm_exportphytolane",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "LeafyGreens_ApiBurstRatelimit",
            91,
            4,
            1.45,
            89.4,
            "ApiBurstRatelimit_ExportPhytoLane_checkout_lock_rpm_Lot083"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_084",
            "ip_cidr_block_foodbankrecovery",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "BasmatiPaddy_ApiBurstRatelimit",
            134,
            5,
            1.6,
            92.8,
            "ApiBurstRatelimit_FoodBankRecovery_ip_cidr_block_Lot084"
        ));
        return rows;
    }

    private static List<ApiBurstRatelimitControlSpec> loadSettlementStageSpecs() {
        List<ApiBurstRatelimitControlSpec> rows = new ArrayList<>(22);
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_085",
            "retry_after_sec_directharvestbox",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            247,
            1,
            1.75,
            85.0,
            "ApiBurstRatelimit_DirectHarvestBox_retry_after_sec_Lot085"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_086",
            "iot_ingest_bucket_exportphytolane",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            60,
            2,
            1.9,
            96.8,
            "ApiBurstRatelimit_ExportPhytoLane_iot_ingest_bucket_Lot086"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_087",
            "otp_sms_limit_3_foodbankrecovery",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            78,
            3,
            2.05,
            94.0,
            "ApiBurstRatelimit_FoodBankRecovery_otp_sms_limit_3_Lot087"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_088",
            "checkout_lock_rpm_fpoaggregation",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            106,
            4,
            1.0,
            90.6,
            "ApiBurstRatelimit_FpoAggregation_checkout_lock_rpm_Lot088"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_089",
            "ip_cidr_block_packhouseline",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            149,
            5,
            1.15,
            86.8,
            "ApiBurstRatelimit_PackhouseLine_ip_cidr_block_Lot089"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_090",
            "retry_after_sec_reefertrunkline",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            202,
            1,
            1.3,
            89.5,
            "ApiBurstRatelimit_ReeferTrunkLine_retry_after_sec_Lot090"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_091",
            "iot_ingest_bucket_hyperlocaldarkstore",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            265,
            2,
            1.45,
            85.0,
            "ApiBurstRatelimit_HyperlocalDarkStore_iot_ingest_bucket_Lot091"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_092",
            "otp_sms_limit_3_horecakitchensupply",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            78,
            3,
            1.6,
            96.8,
            "ApiBurstRatelimit_HorecaKitchenSupply_otp_sms_limit_3_Lot092"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_093",
            "checkout_lock_rpm_mandispotauction",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            96,
            4,
            1.75,
            94.0,
            "ApiBurstRatelimit_MandiSpotAuction_checkout_lock_rpm_Lot093"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_094",
            "ip_cidr_block_pulpprocessingdiv",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            124,
            5,
            1.9,
            90.6,
            "ApiBurstRatelimit_PulpProcessingDiv_ip_cidr_block_Lot094"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_095",
            "retry_after_sec_villagecollection",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            110,
            1,
            2.05,
            86.8,
            "ApiBurstRatelimit_VillageCollection_retry_after_sec_Lot095"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_096",
            "iot_ingest_bucket_hydrocoolingbay",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            163,
            2,
            1.0,
            89.5,
            "ApiBurstRatelimit_HydroCoolingBay_iot_ingest_bucket_Lot096"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_097",
            "otp_sms_limit_3_controlledatmos",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            226,
            3,
            1.15,
            85.0,
            "ApiBurstRatelimit_ControlledAtmos_otp_sms_limit_3_Lot097"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_098",
            "checkout_lock_rpm_citycrossdock",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            39,
            4,
            1.3,
            96.8,
            "ApiBurstRatelimit_CityCrossDock_checkout_lock_rpm_Lot098"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_099",
            "ip_cidr_block_kiranamorningdrop",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            57,
            5,
            1.45,
            94.0,
            "ApiBurstRatelimit_KiranaMorningDrop_ip_cidr_block_Lot099"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_100",
            "retry_after_sec_directharvestbox",
            "UPI_T1_SETTLE_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            85,
            1,
            1.6,
            90.6,
            "ApiBurstRatelimit_DirectHarvestBox_retry_after_sec_Lot100"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_iot_ingest_bucket_101",
            "iot_ingest_bucket_exportphytolane",
            "IOT_LORA_POLL_APIBURSTRATELIMIT",
            "SpiceCardamom_ApiBurstRatelimit",
            128,
            2,
            1.75,
            86.8,
            "ApiBurstRatelimit_ExportPhytoLane_iot_ingest_bucket_Lot101"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_otp_sms_limit_3_102",
            "otp_sms_limit_3_foodbankrecovery",
            "VRP_MILK_RUN_APIBURSTRATELIMIT",
            "CitrusOrchards_ApiBurstRatelimit",
            181,
            3,
            1.9,
            89.5,
            "ApiBurstRatelimit_FoodBankRecovery_otp_sms_limit_3_Lot102"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_checkout_lock_rpm_103",
            "checkout_lock_rpm_fpoaggregation",
            "COA_MRL_ASSAY_APIBURSTRATELIMIT",
            "A2DairyColdChain_ApiBurstRatelimit",
            244,
            4,
            2.05,
            85.0,
            "ApiBurstRatelimit_FpoAggregation_checkout_lock_rpm_Lot103"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_ip_cidr_block_104",
            "ip_cidr_block_packhouseline",
            "COLD_CHAIN_2_4C_APIBURSTRATELIMIT",
            "SolanaceousVeg_ApiBurstRatelimit",
            57,
            5,
            1.0,
            96.8,
            "ApiBurstRatelimit_PackhouseLine_ip_cidr_block_Lot104"
        ));
        rows.add(new ApiBurstRatelimitControlSpec(
            "ac_api_burst_ratelimit_retry_after_sec_105",
            "retry_after_sec_reefertrunkline",
            "FEFO_LOT_LOCK_APIBURSTRATELIMIT",
            "DurumWheat_ApiBurstRatelimit",
            75,
            1,
            1.15,
            94.0,
            "ApiBurstRatelimit_ReeferTrunkLine_retry_after_sec_Lot105"
        ));
        return rows;
    }

    public double computeApiBurstRatelimitIotIngestBucketYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ApiBurstRatelimit.iot_ingest_bucket");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeApiBurstRatelimitOtpSmsLimit3YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ApiBurstRatelimit.otp_sms_limit_3");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeApiBurstRatelimitCheckoutLockRpmYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ApiBurstRatelimit.checkout_lock_rpm");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeApiBurstRatelimitIpCidrBlockYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ApiBurstRatelimit.ip_cidr_block");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeApiBurstRatelimitRetryAfterSecYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ApiBurstRatelimit.retry_after_sec");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
