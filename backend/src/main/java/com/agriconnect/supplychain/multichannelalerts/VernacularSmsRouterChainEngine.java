package com.agriconnect.supplychain.multichannelalerts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class VernacularSmsRouterChainEngine {

    public record VernacularSmsRouterControlSpec(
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

    public record VernacularSmsRouterComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<VernacularSmsRouterControlSpec> exceptionsFound
    ) {}

    private final Map<String, VernacularSmsRouterControlSpec> specLedger = new LinkedHashMap<>();

    public VernacularSmsRouterChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<VernacularSmsRouterControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public VernacularSmsRouterComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<VernacularSmsRouterControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new VernacularSmsRouterComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<VernacularSmsRouterControlSpec> loadHarvestStageSpecs() {
        List<VernacularSmsRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_001",
            "dlt_template_id_fpoaggregation",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            48,
            2,
            1.15,
            96.4,
            "VernacularSmsRouter_FpoAggregation_dlt_template_id_Lot001"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_002",
            "unicode_utf16_len_packhouseline",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            76,
            3,
            1.3,
            93.0,
            "VernacularSmsRouter_PackhouseLine_unicode_utf16_len_Lot002"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_003",
            "whatsapp_fallback_reefertrunkline",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            119,
            4,
            1.45,
            89.2,
            "VernacularSmsRouter_ReeferTrunkLine_whatsapp_fallback_Lot003"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_004",
            "delivery_dlr_ack_hyperlocaldarkstore",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            172,
            5,
            1.6,
            84.7,
            "VernacularSmsRouter_HyperlocalDarkStore_delivery_dlr_ack_Lot004"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_005",
            "quiet_night_hold_horecakitchensupply",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            235,
            1,
            1.75,
            80.2,
            "VernacularSmsRouter_HorecaKitchenSupply_quiet_night_hold_Lot005"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_006",
            "dlt_template_id_mandispotauction",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            48,
            2,
            1.9,
            97.0,
            "VernacularSmsRouter_MandiSpotAuction_dlt_template_id_Lot006"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_007",
            "unicode_utf16_len_pulpprocessingdiv",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            66,
            3,
            2.05,
            96.4,
            "VernacularSmsRouter_PulpProcessingDiv_unicode_utf16_len_Lot007"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_008",
            "whatsapp_fallback_villagecollection",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            94,
            4,
            1.0,
            93.0,
            "VernacularSmsRouter_VillageCollection_whatsapp_fallback_Lot008"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_009",
            "delivery_dlr_ack_hydrocoolingbay",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            137,
            5,
            1.15,
            89.2,
            "VernacularSmsRouter_HydroCoolingBay_delivery_dlr_ack_Lot009"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_010",
            "quiet_night_hold_controlledatmos",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            190,
            1,
            1.3,
            84.7,
            "VernacularSmsRouter_ControlledAtmos_quiet_night_hold_Lot010"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_011",
            "dlt_template_id_citycrossdock",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            253,
            2,
            1.45,
            80.2,
            "VernacularSmsRouter_CityCrossDock_dlt_template_id_Lot011"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_012",
            "unicode_utf16_len_kiranamorningdrop",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            66,
            3,
            1.6,
            97.0,
            "VernacularSmsRouter_KiranaMorningDrop_unicode_utf16_len_Lot012"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_013",
            "whatsapp_fallback_directharvestbox",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            84,
            4,
            1.75,
            96.4,
            "VernacularSmsRouter_DirectHarvestBox_whatsapp_fallback_Lot013"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_014",
            "delivery_dlr_ack_exportphytolane",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            112,
            5,
            1.9,
            93.0,
            "VernacularSmsRouter_ExportPhytoLane_delivery_dlr_ack_Lot014"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_015",
            "quiet_night_hold_foodbankrecovery",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            155,
            1,
            2.05,
            89.2,
            "VernacularSmsRouter_FoodBankRecovery_quiet_night_hold_Lot015"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_016",
            "dlt_template_id_fpoaggregation",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            208,
            2,
            1.0,
            84.7,
            "VernacularSmsRouter_FpoAggregation_dlt_template_id_Lot016"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_017",
            "unicode_utf16_len_packhouseline",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            271,
            3,
            1.15,
            80.2,
            "VernacularSmsRouter_PackhouseLine_unicode_utf16_len_Lot017"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_018",
            "whatsapp_fallback_reefertrunkline",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            84,
            4,
            1.3,
            97.0,
            "VernacularSmsRouter_ReeferTrunkLine_whatsapp_fallback_Lot018"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_019",
            "delivery_dlr_ack_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            45,
            5,
            1.45,
            96.4,
            "VernacularSmsRouter_HyperlocalDarkStore_delivery_dlr_ack_Lot019"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_020",
            "quiet_night_hold_horecakitchensupply",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            73,
            1,
            1.6,
            93.0,
            "VernacularSmsRouter_HorecaKitchenSupply_quiet_night_hold_Lot020"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_021",
            "dlt_template_id_mandispotauction",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            116,
            2,
            1.75,
            89.2,
            "VernacularSmsRouter_MandiSpotAuction_dlt_template_id_Lot021"
        ));
        return rows;
    }

    private static List<VernacularSmsRouterControlSpec> loadSortingStageSpecs() {
        List<VernacularSmsRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_022",
            "unicode_utf16_len_hyperlocaldarkstore",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "TableGrapes_VernacularSmsRouter",
            229,
            3,
            1.9,
            81.4,
            "VernacularSmsRouter_HyperlocalDarkStore_unicode_utf16_len_Lot022"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_023",
            "whatsapp_fallback_horecakitchensupply",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "HighOilGroundnut_VernacularSmsRouter",
            42,
            4,
            2.05,
            93.2,
            "VernacularSmsRouter_HorecaKitchenSupply_whatsapp_fallback_Lot023"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_024",
            "delivery_dlr_ack_mandispotauction",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "LeafyGreens_VernacularSmsRouter",
            60,
            5,
            1.0,
            97.0,
            "VernacularSmsRouter_MandiSpotAuction_delivery_dlr_ack_Lot024"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_025",
            "quiet_night_hold_pulpprocessingdiv",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "BasmatiPaddy_VernacularSmsRouter",
            88,
            1,
            1.15,
            94.2,
            "VernacularSmsRouter_PulpProcessingDiv_quiet_night_hold_Lot025"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_026",
            "dlt_template_id_villagecollection",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "ExoticBerries_VernacularSmsRouter",
            131,
            2,
            1.3,
            90.4,
            "VernacularSmsRouter_VillageCollection_dlt_template_id_Lot026"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_027",
            "unicode_utf16_len_hydrocoolingbay",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "TableGrapes_VernacularSmsRouter",
            184,
            3,
            1.45,
            85.9,
            "VernacularSmsRouter_HydroCoolingBay_unicode_utf16_len_Lot027"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_028",
            "whatsapp_fallback_controlledatmos",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "HighOilGroundnut_VernacularSmsRouter",
            247,
            4,
            1.6,
            81.4,
            "VernacularSmsRouter_ControlledAtmos_whatsapp_fallback_Lot028"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_029",
            "delivery_dlr_ack_citycrossdock",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "LeafyGreens_VernacularSmsRouter",
            60,
            5,
            1.75,
            93.2,
            "VernacularSmsRouter_CityCrossDock_delivery_dlr_ack_Lot029"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_030",
            "quiet_night_hold_kiranamorningdrop",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "BasmatiPaddy_VernacularSmsRouter",
            78,
            1,
            1.9,
            97.0,
            "VernacularSmsRouter_KiranaMorningDrop_quiet_night_hold_Lot030"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_031",
            "dlt_template_id_directharvestbox",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "ExoticBerries_VernacularSmsRouter",
            106,
            2,
            2.05,
            94.2,
            "VernacularSmsRouter_DirectHarvestBox_dlt_template_id_Lot031"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_032",
            "unicode_utf16_len_exportphytolane",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "TableGrapes_VernacularSmsRouter",
            149,
            3,
            1.0,
            90.4,
            "VernacularSmsRouter_ExportPhytoLane_unicode_utf16_len_Lot032"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_033",
            "whatsapp_fallback_foodbankrecovery",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "HighOilGroundnut_VernacularSmsRouter",
            202,
            4,
            1.15,
            85.9,
            "VernacularSmsRouter_FoodBankRecovery_whatsapp_fallback_Lot033"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_034",
            "delivery_dlr_ack_fpoaggregation",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "LeafyGreens_VernacularSmsRouter",
            265,
            5,
            1.3,
            81.4,
            "VernacularSmsRouter_FpoAggregation_delivery_dlr_ack_Lot034"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_035",
            "quiet_night_hold_packhouseline",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "BasmatiPaddy_VernacularSmsRouter",
            78,
            1,
            1.45,
            93.2,
            "VernacularSmsRouter_PackhouseLine_quiet_night_hold_Lot035"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_036",
            "dlt_template_id_reefertrunkline",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "ExoticBerries_VernacularSmsRouter",
            96,
            2,
            1.6,
            97.0,
            "VernacularSmsRouter_ReeferTrunkLine_dlt_template_id_Lot036"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_037",
            "unicode_utf16_len_hyperlocaldarkstore",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "TableGrapes_VernacularSmsRouter",
            124,
            3,
            1.75,
            94.2,
            "VernacularSmsRouter_HyperlocalDarkStore_unicode_utf16_len_Lot037"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_038",
            "whatsapp_fallback_horecakitchensupply",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "HighOilGroundnut_VernacularSmsRouter",
            110,
            4,
            1.9,
            90.4,
            "VernacularSmsRouter_HorecaKitchenSupply_whatsapp_fallback_Lot038"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_039",
            "delivery_dlr_ack_mandispotauction",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "LeafyGreens_VernacularSmsRouter",
            163,
            5,
            2.05,
            85.9,
            "VernacularSmsRouter_MandiSpotAuction_delivery_dlr_ack_Lot039"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_040",
            "quiet_night_hold_pulpprocessingdiv",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "BasmatiPaddy_VernacularSmsRouter",
            226,
            1,
            1.0,
            81.4,
            "VernacularSmsRouter_PulpProcessingDiv_quiet_night_hold_Lot040"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_041",
            "dlt_template_id_villagecollection",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "ExoticBerries_VernacularSmsRouter",
            39,
            2,
            1.15,
            93.2,
            "VernacularSmsRouter_VillageCollection_dlt_template_id_Lot041"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_042",
            "unicode_utf16_len_hydrocoolingbay",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "TableGrapes_VernacularSmsRouter",
            57,
            3,
            1.3,
            97.0,
            "VernacularSmsRouter_HydroCoolingBay_unicode_utf16_len_Lot042"
        ));
        return rows;
    }

    private static List<VernacularSmsRouterControlSpec> loadColdTransitStageSpecs() {
        List<VernacularSmsRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_043",
            "whatsapp_fallback_pulpprocessingdiv",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            125,
            4,
            1.45,
            91.6,
            "VernacularSmsRouter_PulpProcessingDiv_whatsapp_fallback_Lot043"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_044",
            "delivery_dlr_ack_villagecollection",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            178,
            5,
            1.6,
            87.1,
            "VernacularSmsRouter_VillageCollection_delivery_dlr_ack_Lot044"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_045",
            "quiet_night_hold_hydrocoolingbay",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            241,
            1,
            1.75,
            82.6,
            "VernacularSmsRouter_HydroCoolingBay_quiet_night_hold_Lot045"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_046",
            "dlt_template_id_controlledatmos",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            54,
            2,
            1.9,
            94.4,
            "VernacularSmsRouter_ControlledAtmos_dlt_template_id_Lot046"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_047",
            "unicode_utf16_len_citycrossdock",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            72,
            3,
            2.05,
            91.6,
            "VernacularSmsRouter_CityCrossDock_unicode_utf16_len_Lot047"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_048",
            "whatsapp_fallback_kiranamorningdrop",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            100,
            4,
            1.0,
            95.4,
            "VernacularSmsRouter_KiranaMorningDrop_whatsapp_fallback_Lot048"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_049",
            "delivery_dlr_ack_directharvestbox",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            143,
            5,
            1.15,
            91.6,
            "VernacularSmsRouter_DirectHarvestBox_delivery_dlr_ack_Lot049"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_050",
            "quiet_night_hold_exportphytolane",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            196,
            1,
            1.3,
            87.1,
            "VernacularSmsRouter_ExportPhytoLane_quiet_night_hold_Lot050"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_051",
            "dlt_template_id_foodbankrecovery",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            259,
            2,
            1.45,
            82.6,
            "VernacularSmsRouter_FoodBankRecovery_dlt_template_id_Lot051"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_052",
            "unicode_utf16_len_fpoaggregation",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            72,
            3,
            1.6,
            94.4,
            "VernacularSmsRouter_FpoAggregation_unicode_utf16_len_Lot052"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_053",
            "whatsapp_fallback_packhouseline",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            90,
            4,
            1.75,
            91.6,
            "VernacularSmsRouter_PackhouseLine_whatsapp_fallback_Lot053"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_054",
            "delivery_dlr_ack_reefertrunkline",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            118,
            5,
            1.9,
            95.4,
            "VernacularSmsRouter_ReeferTrunkLine_delivery_dlr_ack_Lot054"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_055",
            "quiet_night_hold_hyperlocaldarkstore",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            161,
            1,
            2.05,
            91.6,
            "VernacularSmsRouter_HyperlocalDarkStore_quiet_night_hold_Lot055"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_056",
            "dlt_template_id_horecakitchensupply",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            214,
            2,
            1.0,
            87.1,
            "VernacularSmsRouter_HorecaKitchenSupply_dlt_template_id_Lot056"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_057",
            "unicode_utf16_len_mandispotauction",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            220,
            3,
            1.15,
            82.6,
            "VernacularSmsRouter_MandiSpotAuction_unicode_utf16_len_Lot057"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_058",
            "whatsapp_fallback_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            33,
            4,
            1.3,
            94.4,
            "VernacularSmsRouter_PulpProcessingDiv_whatsapp_fallback_Lot058"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_059",
            "delivery_dlr_ack_villagecollection",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            51,
            5,
            1.45,
            91.6,
            "VernacularSmsRouter_VillageCollection_delivery_dlr_ack_Lot059"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_060",
            "quiet_night_hold_hydrocoolingbay",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            79,
            1,
            1.6,
            95.4,
            "VernacularSmsRouter_HydroCoolingBay_quiet_night_hold_Lot060"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_061",
            "dlt_template_id_controlledatmos",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            122,
            2,
            1.75,
            91.6,
            "VernacularSmsRouter_ControlledAtmos_dlt_template_id_Lot061"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_062",
            "unicode_utf16_len_citycrossdock",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            175,
            3,
            1.9,
            87.1,
            "VernacularSmsRouter_CityCrossDock_unicode_utf16_len_Lot062"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_063",
            "whatsapp_fallback_kiranamorningdrop",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            238,
            4,
            2.05,
            82.6,
            "VernacularSmsRouter_KiranaMorningDrop_whatsapp_fallback_Lot063"
        ));
        return rows;
    }

    private static List<VernacularSmsRouterControlSpec> loadDarkStoreStageSpecs() {
        List<VernacularSmsRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_064",
            "delivery_dlr_ack_controlledatmos",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "BasmatiPaddy_VernacularSmsRouter",
            66,
            5,
            1.0,
            92.8,
            "VernacularSmsRouter_ControlledAtmos_delivery_dlr_ack_Lot064"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_065",
            "quiet_night_hold_citycrossdock",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "ExoticBerries_VernacularSmsRouter",
            94,
            1,
            1.15,
            89.4,
            "VernacularSmsRouter_CityCrossDock_quiet_night_hold_Lot065"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_066",
            "dlt_template_id_kiranamorningdrop",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "TableGrapes_VernacularSmsRouter",
            137,
            2,
            1.3,
            92.8,
            "VernacularSmsRouter_KiranaMorningDrop_dlt_template_id_Lot066"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_067",
            "unicode_utf16_len_directharvestbox",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "HighOilGroundnut_VernacularSmsRouter",
            190,
            3,
            1.45,
            88.3,
            "VernacularSmsRouter_DirectHarvestBox_unicode_utf16_len_Lot067"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_068",
            "whatsapp_fallback_exportphytolane",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "LeafyGreens_VernacularSmsRouter",
            253,
            4,
            1.6,
            83.8,
            "VernacularSmsRouter_ExportPhytoLane_whatsapp_fallback_Lot068"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_069",
            "delivery_dlr_ack_foodbankrecovery",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "BasmatiPaddy_VernacularSmsRouter",
            66,
            5,
            1.75,
            95.6,
            "VernacularSmsRouter_FoodBankRecovery_delivery_dlr_ack_Lot069"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_070",
            "quiet_night_hold_fpoaggregation",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "ExoticBerries_VernacularSmsRouter",
            84,
            1,
            1.9,
            92.8,
            "VernacularSmsRouter_FpoAggregation_quiet_night_hold_Lot070"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_071",
            "dlt_template_id_packhouseline",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "TableGrapes_VernacularSmsRouter",
            112,
            2,
            2.05,
            89.4,
            "VernacularSmsRouter_PackhouseLine_dlt_template_id_Lot071"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_072",
            "unicode_utf16_len_reefertrunkline",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "HighOilGroundnut_VernacularSmsRouter",
            155,
            3,
            1.0,
            92.8,
            "VernacularSmsRouter_ReeferTrunkLine_unicode_utf16_len_Lot072"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_073",
            "whatsapp_fallback_hyperlocaldarkstore",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "LeafyGreens_VernacularSmsRouter",
            208,
            4,
            1.15,
            88.3,
            "VernacularSmsRouter_HyperlocalDarkStore_whatsapp_fallback_Lot073"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_074",
            "delivery_dlr_ack_horecakitchensupply",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "BasmatiPaddy_VernacularSmsRouter",
            271,
            5,
            1.3,
            83.8,
            "VernacularSmsRouter_HorecaKitchenSupply_delivery_dlr_ack_Lot074"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_075",
            "quiet_night_hold_mandispotauction",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "ExoticBerries_VernacularSmsRouter",
            84,
            1,
            1.45,
            95.6,
            "VernacularSmsRouter_MandiSpotAuction_quiet_night_hold_Lot075"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_076",
            "dlt_template_id_pulpprocessingdiv",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "TableGrapes_VernacularSmsRouter",
            45,
            2,
            1.6,
            92.8,
            "VernacularSmsRouter_PulpProcessingDiv_dlt_template_id_Lot076"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_077",
            "unicode_utf16_len_villagecollection",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "HighOilGroundnut_VernacularSmsRouter",
            73,
            3,
            1.75,
            89.4,
            "VernacularSmsRouter_VillageCollection_unicode_utf16_len_Lot077"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_078",
            "whatsapp_fallback_hydrocoolingbay",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "LeafyGreens_VernacularSmsRouter",
            116,
            4,
            1.9,
            92.8,
            "VernacularSmsRouter_HydroCoolingBay_whatsapp_fallback_Lot078"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_079",
            "delivery_dlr_ack_controlledatmos",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "BasmatiPaddy_VernacularSmsRouter",
            169,
            5,
            2.05,
            88.3,
            "VernacularSmsRouter_ControlledAtmos_delivery_dlr_ack_Lot079"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_080",
            "quiet_night_hold_citycrossdock",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "ExoticBerries_VernacularSmsRouter",
            232,
            1,
            1.0,
            83.8,
            "VernacularSmsRouter_CityCrossDock_quiet_night_hold_Lot080"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_081",
            "dlt_template_id_kiranamorningdrop",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "TableGrapes_VernacularSmsRouter",
            45,
            2,
            1.15,
            95.6,
            "VernacularSmsRouter_KiranaMorningDrop_dlt_template_id_Lot081"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_082",
            "unicode_utf16_len_directharvestbox",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "HighOilGroundnut_VernacularSmsRouter",
            63,
            3,
            1.3,
            92.8,
            "VernacularSmsRouter_DirectHarvestBox_unicode_utf16_len_Lot082"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_083",
            "whatsapp_fallback_exportphytolane",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "LeafyGreens_VernacularSmsRouter",
            91,
            4,
            1.45,
            89.4,
            "VernacularSmsRouter_ExportPhytoLane_whatsapp_fallback_Lot083"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_084",
            "delivery_dlr_ack_foodbankrecovery",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "BasmatiPaddy_VernacularSmsRouter",
            134,
            5,
            1.6,
            92.8,
            "VernacularSmsRouter_FoodBankRecovery_delivery_dlr_ack_Lot084"
        ));
        return rows;
    }

    private static List<VernacularSmsRouterControlSpec> loadSettlementStageSpecs() {
        List<VernacularSmsRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_085",
            "quiet_night_hold_directharvestbox",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            247,
            1,
            1.75,
            85.0,
            "VernacularSmsRouter_DirectHarvestBox_quiet_night_hold_Lot085"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_086",
            "dlt_template_id_exportphytolane",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            60,
            2,
            1.9,
            96.8,
            "VernacularSmsRouter_ExportPhytoLane_dlt_template_id_Lot086"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_087",
            "unicode_utf16_len_foodbankrecovery",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            78,
            3,
            2.05,
            94.0,
            "VernacularSmsRouter_FoodBankRecovery_unicode_utf16_len_Lot087"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_088",
            "whatsapp_fallback_fpoaggregation",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            106,
            4,
            1.0,
            90.6,
            "VernacularSmsRouter_FpoAggregation_whatsapp_fallback_Lot088"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_089",
            "delivery_dlr_ack_packhouseline",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            149,
            5,
            1.15,
            86.8,
            "VernacularSmsRouter_PackhouseLine_delivery_dlr_ack_Lot089"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_090",
            "quiet_night_hold_reefertrunkline",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            202,
            1,
            1.3,
            89.5,
            "VernacularSmsRouter_ReeferTrunkLine_quiet_night_hold_Lot090"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_091",
            "dlt_template_id_hyperlocaldarkstore",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            265,
            2,
            1.45,
            85.0,
            "VernacularSmsRouter_HyperlocalDarkStore_dlt_template_id_Lot091"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_092",
            "unicode_utf16_len_horecakitchensupply",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            78,
            3,
            1.6,
            96.8,
            "VernacularSmsRouter_HorecaKitchenSupply_unicode_utf16_len_Lot092"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_093",
            "whatsapp_fallback_mandispotauction",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            96,
            4,
            1.75,
            94.0,
            "VernacularSmsRouter_MandiSpotAuction_whatsapp_fallback_Lot093"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_094",
            "delivery_dlr_ack_pulpprocessingdiv",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            124,
            5,
            1.9,
            90.6,
            "VernacularSmsRouter_PulpProcessingDiv_delivery_dlr_ack_Lot094"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_095",
            "quiet_night_hold_villagecollection",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            110,
            1,
            2.05,
            86.8,
            "VernacularSmsRouter_VillageCollection_quiet_night_hold_Lot095"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_096",
            "dlt_template_id_hydrocoolingbay",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            163,
            2,
            1.0,
            89.5,
            "VernacularSmsRouter_HydroCoolingBay_dlt_template_id_Lot096"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_097",
            "unicode_utf16_len_controlledatmos",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            226,
            3,
            1.15,
            85.0,
            "VernacularSmsRouter_ControlledAtmos_unicode_utf16_len_Lot097"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_098",
            "whatsapp_fallback_citycrossdock",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            39,
            4,
            1.3,
            96.8,
            "VernacularSmsRouter_CityCrossDock_whatsapp_fallback_Lot098"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_099",
            "delivery_dlr_ack_kiranamorningdrop",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            57,
            5,
            1.45,
            94.0,
            "VernacularSmsRouter_KiranaMorningDrop_delivery_dlr_ack_Lot099"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_100",
            "quiet_night_hold_directharvestbox",
            "UPI_T1_SETTLE_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            85,
            1,
            1.6,
            90.6,
            "VernacularSmsRouter_DirectHarvestBox_quiet_night_hold_Lot100"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_dlt_template_id_101",
            "dlt_template_id_exportphytolane",
            "IOT_LORA_POLL_VERNACULARSMSROUTER",
            "SpiceCardamom_VernacularSmsRouter",
            128,
            2,
            1.75,
            86.8,
            "VernacularSmsRouter_ExportPhytoLane_dlt_template_id_Lot101"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_unicode_utf16_len_102",
            "unicode_utf16_len_foodbankrecovery",
            "VRP_MILK_RUN_VERNACULARSMSROUTER",
            "CitrusOrchards_VernacularSmsRouter",
            181,
            3,
            1.9,
            89.5,
            "VernacularSmsRouter_FoodBankRecovery_unicode_utf16_len_Lot102"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_whatsapp_fallback_103",
            "whatsapp_fallback_fpoaggregation",
            "COA_MRL_ASSAY_VERNACULARSMSROUTER",
            "A2DairyColdChain_VernacularSmsRouter",
            244,
            4,
            2.05,
            85.0,
            "VernacularSmsRouter_FpoAggregation_whatsapp_fallback_Lot103"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_delivery_dlr_ack_104",
            "delivery_dlr_ack_packhouseline",
            "COLD_CHAIN_2_4C_VERNACULARSMSROUTER",
            "SolanaceousVeg_VernacularSmsRouter",
            57,
            5,
            1.0,
            96.8,
            "VernacularSmsRouter_PackhouseLine_delivery_dlr_ack_Lot104"
        ));
        rows.add(new VernacularSmsRouterControlSpec(
            "ac_vernacular_sms_router_quiet_night_hold_105",
            "quiet_night_hold_reefertrunkline",
            "FEFO_LOT_LOCK_VERNACULARSMSROUTER",
            "DurumWheat_VernacularSmsRouter",
            75,
            1,
            1.15,
            94.0,
            "VernacularSmsRouter_ReeferTrunkLine_quiet_night_hold_Lot105"
        ));
        return rows;
    }

    public double computeVernacularSmsRouterDltTemplateIdYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for VernacularSmsRouter.dlt_template_id");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeVernacularSmsRouterUnicodeUtf16LenYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for VernacularSmsRouter.unicode_utf16_len");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeVernacularSmsRouterWhatsappFallbackYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for VernacularSmsRouter.whatsapp_fallback");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeVernacularSmsRouterDeliveryDlrAckYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for VernacularSmsRouter.delivery_dlr_ack");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeVernacularSmsRouterQuietNightHoldYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for VernacularSmsRouter.quiet_night_hold");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
