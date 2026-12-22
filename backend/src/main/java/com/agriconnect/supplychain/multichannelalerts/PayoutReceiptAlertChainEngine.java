package com.agriconnect.supplychain.multichannelalerts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PayoutReceiptAlertChainEngine {

    public record PayoutReceiptAlertControlSpec(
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

    public record PayoutReceiptAlertComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<PayoutReceiptAlertControlSpec> exceptionsFound
    ) {}

    private final Map<String, PayoutReceiptAlertControlSpec> specLedger = new LinkedHashMap<>();

    public PayoutReceiptAlertChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<PayoutReceiptAlertControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public PayoutReceiptAlertComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<PayoutReceiptAlertControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new PayoutReceiptAlertComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<PayoutReceiptAlertControlSpec> loadHarvestStageSpecs() {
        List<PayoutReceiptAlertControlSpec> rows = new ArrayList<>(22);
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_001",
            "utr_ref_sms_fpoaggregation",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            48,
            2,
            1.15,
            96.4,
            "PayoutReceiptAlert_FpoAggregation_utr_ref_sms_Lot001"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_002",
            "pdf_mandi_parchi_packhouseline",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            76,
            3,
            1.3,
            93.0,
            "PayoutReceiptAlert_PackhouseLine_pdf_mandi_parchi_Lot002"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_003",
            "whatsapp_bill_img_reefertrunkline",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            119,
            4,
            1.45,
            89.2,
            "PayoutReceiptAlert_ReeferTrunkLine_whatsapp_bill_img_Lot003"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_004",
            "deduction_itemized_hyperlocaldarkstore",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            172,
            5,
            1.6,
            84.7,
            "PayoutReceiptAlert_HyperlocalDarkStore_deduction_itemized_Lot004"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_005",
            "bounce_retry_q_horecakitchensupply",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            235,
            1,
            1.75,
            80.2,
            "PayoutReceiptAlert_HorecaKitchenSupply_bounce_retry_q_Lot005"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_006",
            "utr_ref_sms_mandispotauction",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            48,
            2,
            1.9,
            97.0,
            "PayoutReceiptAlert_MandiSpotAuction_utr_ref_sms_Lot006"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_007",
            "pdf_mandi_parchi_pulpprocessingdiv",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            66,
            3,
            2.05,
            96.4,
            "PayoutReceiptAlert_PulpProcessingDiv_pdf_mandi_parchi_Lot007"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_008",
            "whatsapp_bill_img_villagecollection",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            94,
            4,
            1.0,
            93.0,
            "PayoutReceiptAlert_VillageCollection_whatsapp_bill_img_Lot008"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_009",
            "deduction_itemized_hydrocoolingbay",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            137,
            5,
            1.15,
            89.2,
            "PayoutReceiptAlert_HydroCoolingBay_deduction_itemized_Lot009"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_010",
            "bounce_retry_q_controlledatmos",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            190,
            1,
            1.3,
            84.7,
            "PayoutReceiptAlert_ControlledAtmos_bounce_retry_q_Lot010"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_011",
            "utr_ref_sms_citycrossdock",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            253,
            2,
            1.45,
            80.2,
            "PayoutReceiptAlert_CityCrossDock_utr_ref_sms_Lot011"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_012",
            "pdf_mandi_parchi_kiranamorningdrop",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            66,
            3,
            1.6,
            97.0,
            "PayoutReceiptAlert_KiranaMorningDrop_pdf_mandi_parchi_Lot012"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_013",
            "whatsapp_bill_img_directharvestbox",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            84,
            4,
            1.75,
            96.4,
            "PayoutReceiptAlert_DirectHarvestBox_whatsapp_bill_img_Lot013"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_014",
            "deduction_itemized_exportphytolane",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            112,
            5,
            1.9,
            93.0,
            "PayoutReceiptAlert_ExportPhytoLane_deduction_itemized_Lot014"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_015",
            "bounce_retry_q_foodbankrecovery",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            155,
            1,
            2.05,
            89.2,
            "PayoutReceiptAlert_FoodBankRecovery_bounce_retry_q_Lot015"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_016",
            "utr_ref_sms_fpoaggregation",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            208,
            2,
            1.0,
            84.7,
            "PayoutReceiptAlert_FpoAggregation_utr_ref_sms_Lot016"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_017",
            "pdf_mandi_parchi_packhouseline",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            271,
            3,
            1.15,
            80.2,
            "PayoutReceiptAlert_PackhouseLine_pdf_mandi_parchi_Lot017"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_018",
            "whatsapp_bill_img_reefertrunkline",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            84,
            4,
            1.3,
            97.0,
            "PayoutReceiptAlert_ReeferTrunkLine_whatsapp_bill_img_Lot018"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_019",
            "deduction_itemized_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            45,
            5,
            1.45,
            96.4,
            "PayoutReceiptAlert_HyperlocalDarkStore_deduction_itemized_Lot019"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_020",
            "bounce_retry_q_horecakitchensupply",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            73,
            1,
            1.6,
            93.0,
            "PayoutReceiptAlert_HorecaKitchenSupply_bounce_retry_q_Lot020"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_021",
            "utr_ref_sms_mandispotauction",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            116,
            2,
            1.75,
            89.2,
            "PayoutReceiptAlert_MandiSpotAuction_utr_ref_sms_Lot021"
        ));
        return rows;
    }

    private static List<PayoutReceiptAlertControlSpec> loadSortingStageSpecs() {
        List<PayoutReceiptAlertControlSpec> rows = new ArrayList<>(22);
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_022",
            "pdf_mandi_parchi_hyperlocaldarkstore",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "TableGrapes_PayoutReceiptAlert",
            229,
            3,
            1.9,
            81.4,
            "PayoutReceiptAlert_HyperlocalDarkStore_pdf_mandi_parchi_Lot022"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_023",
            "whatsapp_bill_img_horecakitchensupply",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "HighOilGroundnut_PayoutReceiptAlert",
            42,
            4,
            2.05,
            93.2,
            "PayoutReceiptAlert_HorecaKitchenSupply_whatsapp_bill_img_Lot023"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_024",
            "deduction_itemized_mandispotauction",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "LeafyGreens_PayoutReceiptAlert",
            60,
            5,
            1.0,
            97.0,
            "PayoutReceiptAlert_MandiSpotAuction_deduction_itemized_Lot024"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_025",
            "bounce_retry_q_pulpprocessingdiv",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "BasmatiPaddy_PayoutReceiptAlert",
            88,
            1,
            1.15,
            94.2,
            "PayoutReceiptAlert_PulpProcessingDiv_bounce_retry_q_Lot025"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_026",
            "utr_ref_sms_villagecollection",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "ExoticBerries_PayoutReceiptAlert",
            131,
            2,
            1.3,
            90.4,
            "PayoutReceiptAlert_VillageCollection_utr_ref_sms_Lot026"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_027",
            "pdf_mandi_parchi_hydrocoolingbay",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "TableGrapes_PayoutReceiptAlert",
            184,
            3,
            1.45,
            85.9,
            "PayoutReceiptAlert_HydroCoolingBay_pdf_mandi_parchi_Lot027"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_028",
            "whatsapp_bill_img_controlledatmos",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "HighOilGroundnut_PayoutReceiptAlert",
            247,
            4,
            1.6,
            81.4,
            "PayoutReceiptAlert_ControlledAtmos_whatsapp_bill_img_Lot028"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_029",
            "deduction_itemized_citycrossdock",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "LeafyGreens_PayoutReceiptAlert",
            60,
            5,
            1.75,
            93.2,
            "PayoutReceiptAlert_CityCrossDock_deduction_itemized_Lot029"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_030",
            "bounce_retry_q_kiranamorningdrop",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "BasmatiPaddy_PayoutReceiptAlert",
            78,
            1,
            1.9,
            97.0,
            "PayoutReceiptAlert_KiranaMorningDrop_bounce_retry_q_Lot030"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_031",
            "utr_ref_sms_directharvestbox",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "ExoticBerries_PayoutReceiptAlert",
            106,
            2,
            2.05,
            94.2,
            "PayoutReceiptAlert_DirectHarvestBox_utr_ref_sms_Lot031"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_032",
            "pdf_mandi_parchi_exportphytolane",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "TableGrapes_PayoutReceiptAlert",
            149,
            3,
            1.0,
            90.4,
            "PayoutReceiptAlert_ExportPhytoLane_pdf_mandi_parchi_Lot032"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_033",
            "whatsapp_bill_img_foodbankrecovery",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "HighOilGroundnut_PayoutReceiptAlert",
            202,
            4,
            1.15,
            85.9,
            "PayoutReceiptAlert_FoodBankRecovery_whatsapp_bill_img_Lot033"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_034",
            "deduction_itemized_fpoaggregation",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "LeafyGreens_PayoutReceiptAlert",
            265,
            5,
            1.3,
            81.4,
            "PayoutReceiptAlert_FpoAggregation_deduction_itemized_Lot034"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_035",
            "bounce_retry_q_packhouseline",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "BasmatiPaddy_PayoutReceiptAlert",
            78,
            1,
            1.45,
            93.2,
            "PayoutReceiptAlert_PackhouseLine_bounce_retry_q_Lot035"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_036",
            "utr_ref_sms_reefertrunkline",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "ExoticBerries_PayoutReceiptAlert",
            96,
            2,
            1.6,
            97.0,
            "PayoutReceiptAlert_ReeferTrunkLine_utr_ref_sms_Lot036"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_037",
            "pdf_mandi_parchi_hyperlocaldarkstore",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "TableGrapes_PayoutReceiptAlert",
            124,
            3,
            1.75,
            94.2,
            "PayoutReceiptAlert_HyperlocalDarkStore_pdf_mandi_parchi_Lot037"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_038",
            "whatsapp_bill_img_horecakitchensupply",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "HighOilGroundnut_PayoutReceiptAlert",
            110,
            4,
            1.9,
            90.4,
            "PayoutReceiptAlert_HorecaKitchenSupply_whatsapp_bill_img_Lot038"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_039",
            "deduction_itemized_mandispotauction",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "LeafyGreens_PayoutReceiptAlert",
            163,
            5,
            2.05,
            85.9,
            "PayoutReceiptAlert_MandiSpotAuction_deduction_itemized_Lot039"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_040",
            "bounce_retry_q_pulpprocessingdiv",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "BasmatiPaddy_PayoutReceiptAlert",
            226,
            1,
            1.0,
            81.4,
            "PayoutReceiptAlert_PulpProcessingDiv_bounce_retry_q_Lot040"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_041",
            "utr_ref_sms_villagecollection",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "ExoticBerries_PayoutReceiptAlert",
            39,
            2,
            1.15,
            93.2,
            "PayoutReceiptAlert_VillageCollection_utr_ref_sms_Lot041"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_042",
            "pdf_mandi_parchi_hydrocoolingbay",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "TableGrapes_PayoutReceiptAlert",
            57,
            3,
            1.3,
            97.0,
            "PayoutReceiptAlert_HydroCoolingBay_pdf_mandi_parchi_Lot042"
        ));
        return rows;
    }

    private static List<PayoutReceiptAlertControlSpec> loadColdTransitStageSpecs() {
        List<PayoutReceiptAlertControlSpec> rows = new ArrayList<>(22);
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_043",
            "whatsapp_bill_img_pulpprocessingdiv",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            125,
            4,
            1.45,
            91.6,
            "PayoutReceiptAlert_PulpProcessingDiv_whatsapp_bill_img_Lot043"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_044",
            "deduction_itemized_villagecollection",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            178,
            5,
            1.6,
            87.1,
            "PayoutReceiptAlert_VillageCollection_deduction_itemized_Lot044"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_045",
            "bounce_retry_q_hydrocoolingbay",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            241,
            1,
            1.75,
            82.6,
            "PayoutReceiptAlert_HydroCoolingBay_bounce_retry_q_Lot045"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_046",
            "utr_ref_sms_controlledatmos",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            54,
            2,
            1.9,
            94.4,
            "PayoutReceiptAlert_ControlledAtmos_utr_ref_sms_Lot046"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_047",
            "pdf_mandi_parchi_citycrossdock",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            72,
            3,
            2.05,
            91.6,
            "PayoutReceiptAlert_CityCrossDock_pdf_mandi_parchi_Lot047"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_048",
            "whatsapp_bill_img_kiranamorningdrop",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            100,
            4,
            1.0,
            95.4,
            "PayoutReceiptAlert_KiranaMorningDrop_whatsapp_bill_img_Lot048"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_049",
            "deduction_itemized_directharvestbox",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            143,
            5,
            1.15,
            91.6,
            "PayoutReceiptAlert_DirectHarvestBox_deduction_itemized_Lot049"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_050",
            "bounce_retry_q_exportphytolane",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            196,
            1,
            1.3,
            87.1,
            "PayoutReceiptAlert_ExportPhytoLane_bounce_retry_q_Lot050"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_051",
            "utr_ref_sms_foodbankrecovery",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            259,
            2,
            1.45,
            82.6,
            "PayoutReceiptAlert_FoodBankRecovery_utr_ref_sms_Lot051"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_052",
            "pdf_mandi_parchi_fpoaggregation",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            72,
            3,
            1.6,
            94.4,
            "PayoutReceiptAlert_FpoAggregation_pdf_mandi_parchi_Lot052"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_053",
            "whatsapp_bill_img_packhouseline",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            90,
            4,
            1.75,
            91.6,
            "PayoutReceiptAlert_PackhouseLine_whatsapp_bill_img_Lot053"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_054",
            "deduction_itemized_reefertrunkline",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            118,
            5,
            1.9,
            95.4,
            "PayoutReceiptAlert_ReeferTrunkLine_deduction_itemized_Lot054"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_055",
            "bounce_retry_q_hyperlocaldarkstore",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            161,
            1,
            2.05,
            91.6,
            "PayoutReceiptAlert_HyperlocalDarkStore_bounce_retry_q_Lot055"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_056",
            "utr_ref_sms_horecakitchensupply",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            214,
            2,
            1.0,
            87.1,
            "PayoutReceiptAlert_HorecaKitchenSupply_utr_ref_sms_Lot056"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_057",
            "pdf_mandi_parchi_mandispotauction",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            220,
            3,
            1.15,
            82.6,
            "PayoutReceiptAlert_MandiSpotAuction_pdf_mandi_parchi_Lot057"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_058",
            "whatsapp_bill_img_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            33,
            4,
            1.3,
            94.4,
            "PayoutReceiptAlert_PulpProcessingDiv_whatsapp_bill_img_Lot058"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_059",
            "deduction_itemized_villagecollection",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            51,
            5,
            1.45,
            91.6,
            "PayoutReceiptAlert_VillageCollection_deduction_itemized_Lot059"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_060",
            "bounce_retry_q_hydrocoolingbay",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            79,
            1,
            1.6,
            95.4,
            "PayoutReceiptAlert_HydroCoolingBay_bounce_retry_q_Lot060"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_061",
            "utr_ref_sms_controlledatmos",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            122,
            2,
            1.75,
            91.6,
            "PayoutReceiptAlert_ControlledAtmos_utr_ref_sms_Lot061"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_062",
            "pdf_mandi_parchi_citycrossdock",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            175,
            3,
            1.9,
            87.1,
            "PayoutReceiptAlert_CityCrossDock_pdf_mandi_parchi_Lot062"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_063",
            "whatsapp_bill_img_kiranamorningdrop",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            238,
            4,
            2.05,
            82.6,
            "PayoutReceiptAlert_KiranaMorningDrop_whatsapp_bill_img_Lot063"
        ));
        return rows;
    }

    private static List<PayoutReceiptAlertControlSpec> loadDarkStoreStageSpecs() {
        List<PayoutReceiptAlertControlSpec> rows = new ArrayList<>(22);
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_064",
            "deduction_itemized_controlledatmos",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "BasmatiPaddy_PayoutReceiptAlert",
            66,
            5,
            1.0,
            92.8,
            "PayoutReceiptAlert_ControlledAtmos_deduction_itemized_Lot064"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_065",
            "bounce_retry_q_citycrossdock",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "ExoticBerries_PayoutReceiptAlert",
            94,
            1,
            1.15,
            89.4,
            "PayoutReceiptAlert_CityCrossDock_bounce_retry_q_Lot065"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_066",
            "utr_ref_sms_kiranamorningdrop",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "TableGrapes_PayoutReceiptAlert",
            137,
            2,
            1.3,
            92.8,
            "PayoutReceiptAlert_KiranaMorningDrop_utr_ref_sms_Lot066"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_067",
            "pdf_mandi_parchi_directharvestbox",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "HighOilGroundnut_PayoutReceiptAlert",
            190,
            3,
            1.45,
            88.3,
            "PayoutReceiptAlert_DirectHarvestBox_pdf_mandi_parchi_Lot067"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_068",
            "whatsapp_bill_img_exportphytolane",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "LeafyGreens_PayoutReceiptAlert",
            253,
            4,
            1.6,
            83.8,
            "PayoutReceiptAlert_ExportPhytoLane_whatsapp_bill_img_Lot068"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_069",
            "deduction_itemized_foodbankrecovery",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "BasmatiPaddy_PayoutReceiptAlert",
            66,
            5,
            1.75,
            95.6,
            "PayoutReceiptAlert_FoodBankRecovery_deduction_itemized_Lot069"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_070",
            "bounce_retry_q_fpoaggregation",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "ExoticBerries_PayoutReceiptAlert",
            84,
            1,
            1.9,
            92.8,
            "PayoutReceiptAlert_FpoAggregation_bounce_retry_q_Lot070"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_071",
            "utr_ref_sms_packhouseline",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "TableGrapes_PayoutReceiptAlert",
            112,
            2,
            2.05,
            89.4,
            "PayoutReceiptAlert_PackhouseLine_utr_ref_sms_Lot071"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_072",
            "pdf_mandi_parchi_reefertrunkline",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "HighOilGroundnut_PayoutReceiptAlert",
            155,
            3,
            1.0,
            92.8,
            "PayoutReceiptAlert_ReeferTrunkLine_pdf_mandi_parchi_Lot072"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_073",
            "whatsapp_bill_img_hyperlocaldarkstore",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "LeafyGreens_PayoutReceiptAlert",
            208,
            4,
            1.15,
            88.3,
            "PayoutReceiptAlert_HyperlocalDarkStore_whatsapp_bill_img_Lot073"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_074",
            "deduction_itemized_horecakitchensupply",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "BasmatiPaddy_PayoutReceiptAlert",
            271,
            5,
            1.3,
            83.8,
            "PayoutReceiptAlert_HorecaKitchenSupply_deduction_itemized_Lot074"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_075",
            "bounce_retry_q_mandispotauction",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "ExoticBerries_PayoutReceiptAlert",
            84,
            1,
            1.45,
            95.6,
            "PayoutReceiptAlert_MandiSpotAuction_bounce_retry_q_Lot075"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_076",
            "utr_ref_sms_pulpprocessingdiv",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "TableGrapes_PayoutReceiptAlert",
            45,
            2,
            1.6,
            92.8,
            "PayoutReceiptAlert_PulpProcessingDiv_utr_ref_sms_Lot076"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_077",
            "pdf_mandi_parchi_villagecollection",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "HighOilGroundnut_PayoutReceiptAlert",
            73,
            3,
            1.75,
            89.4,
            "PayoutReceiptAlert_VillageCollection_pdf_mandi_parchi_Lot077"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_078",
            "whatsapp_bill_img_hydrocoolingbay",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "LeafyGreens_PayoutReceiptAlert",
            116,
            4,
            1.9,
            92.8,
            "PayoutReceiptAlert_HydroCoolingBay_whatsapp_bill_img_Lot078"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_079",
            "deduction_itemized_controlledatmos",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "BasmatiPaddy_PayoutReceiptAlert",
            169,
            5,
            2.05,
            88.3,
            "PayoutReceiptAlert_ControlledAtmos_deduction_itemized_Lot079"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_080",
            "bounce_retry_q_citycrossdock",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "ExoticBerries_PayoutReceiptAlert",
            232,
            1,
            1.0,
            83.8,
            "PayoutReceiptAlert_CityCrossDock_bounce_retry_q_Lot080"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_081",
            "utr_ref_sms_kiranamorningdrop",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "TableGrapes_PayoutReceiptAlert",
            45,
            2,
            1.15,
            95.6,
            "PayoutReceiptAlert_KiranaMorningDrop_utr_ref_sms_Lot081"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_082",
            "pdf_mandi_parchi_directharvestbox",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "HighOilGroundnut_PayoutReceiptAlert",
            63,
            3,
            1.3,
            92.8,
            "PayoutReceiptAlert_DirectHarvestBox_pdf_mandi_parchi_Lot082"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_083",
            "whatsapp_bill_img_exportphytolane",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "LeafyGreens_PayoutReceiptAlert",
            91,
            4,
            1.45,
            89.4,
            "PayoutReceiptAlert_ExportPhytoLane_whatsapp_bill_img_Lot083"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_084",
            "deduction_itemized_foodbankrecovery",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "BasmatiPaddy_PayoutReceiptAlert",
            134,
            5,
            1.6,
            92.8,
            "PayoutReceiptAlert_FoodBankRecovery_deduction_itemized_Lot084"
        ));
        return rows;
    }

    private static List<PayoutReceiptAlertControlSpec> loadSettlementStageSpecs() {
        List<PayoutReceiptAlertControlSpec> rows = new ArrayList<>(22);
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_085",
            "bounce_retry_q_directharvestbox",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            247,
            1,
            1.75,
            85.0,
            "PayoutReceiptAlert_DirectHarvestBox_bounce_retry_q_Lot085"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_086",
            "utr_ref_sms_exportphytolane",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            60,
            2,
            1.9,
            96.8,
            "PayoutReceiptAlert_ExportPhytoLane_utr_ref_sms_Lot086"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_087",
            "pdf_mandi_parchi_foodbankrecovery",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            78,
            3,
            2.05,
            94.0,
            "PayoutReceiptAlert_FoodBankRecovery_pdf_mandi_parchi_Lot087"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_088",
            "whatsapp_bill_img_fpoaggregation",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            106,
            4,
            1.0,
            90.6,
            "PayoutReceiptAlert_FpoAggregation_whatsapp_bill_img_Lot088"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_089",
            "deduction_itemized_packhouseline",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            149,
            5,
            1.15,
            86.8,
            "PayoutReceiptAlert_PackhouseLine_deduction_itemized_Lot089"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_090",
            "bounce_retry_q_reefertrunkline",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            202,
            1,
            1.3,
            89.5,
            "PayoutReceiptAlert_ReeferTrunkLine_bounce_retry_q_Lot090"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_091",
            "utr_ref_sms_hyperlocaldarkstore",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            265,
            2,
            1.45,
            85.0,
            "PayoutReceiptAlert_HyperlocalDarkStore_utr_ref_sms_Lot091"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_092",
            "pdf_mandi_parchi_horecakitchensupply",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            78,
            3,
            1.6,
            96.8,
            "PayoutReceiptAlert_HorecaKitchenSupply_pdf_mandi_parchi_Lot092"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_093",
            "whatsapp_bill_img_mandispotauction",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            96,
            4,
            1.75,
            94.0,
            "PayoutReceiptAlert_MandiSpotAuction_whatsapp_bill_img_Lot093"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_094",
            "deduction_itemized_pulpprocessingdiv",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            124,
            5,
            1.9,
            90.6,
            "PayoutReceiptAlert_PulpProcessingDiv_deduction_itemized_Lot094"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_095",
            "bounce_retry_q_villagecollection",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            110,
            1,
            2.05,
            86.8,
            "PayoutReceiptAlert_VillageCollection_bounce_retry_q_Lot095"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_096",
            "utr_ref_sms_hydrocoolingbay",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            163,
            2,
            1.0,
            89.5,
            "PayoutReceiptAlert_HydroCoolingBay_utr_ref_sms_Lot096"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_097",
            "pdf_mandi_parchi_controlledatmos",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            226,
            3,
            1.15,
            85.0,
            "PayoutReceiptAlert_ControlledAtmos_pdf_mandi_parchi_Lot097"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_098",
            "whatsapp_bill_img_citycrossdock",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            39,
            4,
            1.3,
            96.8,
            "PayoutReceiptAlert_CityCrossDock_whatsapp_bill_img_Lot098"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_099",
            "deduction_itemized_kiranamorningdrop",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            57,
            5,
            1.45,
            94.0,
            "PayoutReceiptAlert_KiranaMorningDrop_deduction_itemized_Lot099"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_100",
            "bounce_retry_q_directharvestbox",
            "UPI_T1_SETTLE_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            85,
            1,
            1.6,
            90.6,
            "PayoutReceiptAlert_DirectHarvestBox_bounce_retry_q_Lot100"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_utr_ref_sms_101",
            "utr_ref_sms_exportphytolane",
            "IOT_LORA_POLL_PAYOUTRECEIPTALERT",
            "SpiceCardamom_PayoutReceiptAlert",
            128,
            2,
            1.75,
            86.8,
            "PayoutReceiptAlert_ExportPhytoLane_utr_ref_sms_Lot101"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_pdf_mandi_parchi_102",
            "pdf_mandi_parchi_foodbankrecovery",
            "VRP_MILK_RUN_PAYOUTRECEIPTALERT",
            "CitrusOrchards_PayoutReceiptAlert",
            181,
            3,
            1.9,
            89.5,
            "PayoutReceiptAlert_FoodBankRecovery_pdf_mandi_parchi_Lot102"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_whatsapp_bill_img_103",
            "whatsapp_bill_img_fpoaggregation",
            "COA_MRL_ASSAY_PAYOUTRECEIPTALERT",
            "A2DairyColdChain_PayoutReceiptAlert",
            244,
            4,
            2.05,
            85.0,
            "PayoutReceiptAlert_FpoAggregation_whatsapp_bill_img_Lot103"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_deduction_itemized_104",
            "deduction_itemized_packhouseline",
            "COLD_CHAIN_2_4C_PAYOUTRECEIPTALERT",
            "SolanaceousVeg_PayoutReceiptAlert",
            57,
            5,
            1.0,
            96.8,
            "PayoutReceiptAlert_PackhouseLine_deduction_itemized_Lot104"
        ));
        rows.add(new PayoutReceiptAlertControlSpec(
            "ac_payout_receipt_alert_bounce_retry_q_105",
            "bounce_retry_q_reefertrunkline",
            "FEFO_LOT_LOCK_PAYOUTRECEIPTALERT",
            "DurumWheat_PayoutReceiptAlert",
            75,
            1,
            1.15,
            94.0,
            "PayoutReceiptAlert_ReeferTrunkLine_bounce_retry_q_Lot105"
        ));
        return rows;
    }

    public double computePayoutReceiptAlertUtrRefSmsYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PayoutReceiptAlert.utr_ref_sms");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePayoutReceiptAlertPdfMandiParchiYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PayoutReceiptAlert.pdf_mandi_parchi");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePayoutReceiptAlertWhatsappBillImgYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PayoutReceiptAlert.whatsapp_bill_img");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePayoutReceiptAlertDeductionItemizedYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PayoutReceiptAlert.deduction_itemized");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePayoutReceiptAlertBounceRetryQYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PayoutReceiptAlert.bounce_retry_q");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
