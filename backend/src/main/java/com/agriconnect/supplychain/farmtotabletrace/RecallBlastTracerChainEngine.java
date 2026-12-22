package com.agriconnect.supplychain.farmtotabletrace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RecallBlastTracerChainEngine {

    public record RecallBlastTracerControlSpec(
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

    public record RecallBlastTracerComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<RecallBlastTracerControlSpec> exceptionsFound
    ) {}

    private final Map<String, RecallBlastTracerControlSpec> specLedger = new LinkedHashMap<>();

    public RecallBlastTracerChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<RecallBlastTracerControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public RecallBlastTracerComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<RecallBlastTracerControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new RecallBlastTracerComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<RecallBlastTracerControlSpec> loadHarvestStageSpecs() {
        List<RecallBlastTracerControlSpec> rows = new ArrayList<>(22);
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_001",
            "one_up_one_down_fpoaggregation",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            48,
            2,
            1.15,
            96.4,
            "RecallBlastTracer_FpoAggregation_one_up_one_down_Lot001"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_002",
            "affected_store_ids_packhouseline",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            76,
            3,
            1.3,
            93.0,
            "RecallBlastTracer_PackhouseLine_affected_store_ids_Lot002"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_003",
            "buyer_sms_notify_reefertrunkline",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            119,
            4,
            1.45,
            89.2,
            "RecallBlastTracer_ReeferTrunkLine_buyer_sms_notify_Lot003"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_004",
            "refund_batch_auto_hyperlocaldarkstore",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            172,
            5,
            1.6,
            84.7,
            "RecallBlastTracer_HyperlocalDarkStore_refund_batch_auto_Lot004"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_005",
            "regulator_pdf_dmp_horecakitchensupply",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            235,
            1,
            1.75,
            80.2,
            "RecallBlastTracer_HorecaKitchenSupply_regulator_pdf_dmp_Lot005"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_006",
            "one_up_one_down_mandispotauction",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            48,
            2,
            1.9,
            97.0,
            "RecallBlastTracer_MandiSpotAuction_one_up_one_down_Lot006"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_007",
            "affected_store_ids_pulpprocessingdiv",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            66,
            3,
            2.05,
            96.4,
            "RecallBlastTracer_PulpProcessingDiv_affected_store_ids_Lot007"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_008",
            "buyer_sms_notify_villagecollection",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            94,
            4,
            1.0,
            93.0,
            "RecallBlastTracer_VillageCollection_buyer_sms_notify_Lot008"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_009",
            "refund_batch_auto_hydrocoolingbay",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            137,
            5,
            1.15,
            89.2,
            "RecallBlastTracer_HydroCoolingBay_refund_batch_auto_Lot009"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_010",
            "regulator_pdf_dmp_controlledatmos",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            190,
            1,
            1.3,
            84.7,
            "RecallBlastTracer_ControlledAtmos_regulator_pdf_dmp_Lot010"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_011",
            "one_up_one_down_citycrossdock",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            253,
            2,
            1.45,
            80.2,
            "RecallBlastTracer_CityCrossDock_one_up_one_down_Lot011"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_012",
            "affected_store_ids_kiranamorningdrop",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            66,
            3,
            1.6,
            97.0,
            "RecallBlastTracer_KiranaMorningDrop_affected_store_ids_Lot012"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_013",
            "buyer_sms_notify_directharvestbox",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            84,
            4,
            1.75,
            96.4,
            "RecallBlastTracer_DirectHarvestBox_buyer_sms_notify_Lot013"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_014",
            "refund_batch_auto_exportphytolane",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            112,
            5,
            1.9,
            93.0,
            "RecallBlastTracer_ExportPhytoLane_refund_batch_auto_Lot014"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_015",
            "regulator_pdf_dmp_foodbankrecovery",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            155,
            1,
            2.05,
            89.2,
            "RecallBlastTracer_FoodBankRecovery_regulator_pdf_dmp_Lot015"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_016",
            "one_up_one_down_fpoaggregation",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            208,
            2,
            1.0,
            84.7,
            "RecallBlastTracer_FpoAggregation_one_up_one_down_Lot016"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_017",
            "affected_store_ids_packhouseline",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            271,
            3,
            1.15,
            80.2,
            "RecallBlastTracer_PackhouseLine_affected_store_ids_Lot017"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_018",
            "buyer_sms_notify_reefertrunkline",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            84,
            4,
            1.3,
            97.0,
            "RecallBlastTracer_ReeferTrunkLine_buyer_sms_notify_Lot018"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_019",
            "refund_batch_auto_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            45,
            5,
            1.45,
            96.4,
            "RecallBlastTracer_HyperlocalDarkStore_refund_batch_auto_Lot019"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_020",
            "regulator_pdf_dmp_horecakitchensupply",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            73,
            1,
            1.6,
            93.0,
            "RecallBlastTracer_HorecaKitchenSupply_regulator_pdf_dmp_Lot020"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_021",
            "one_up_one_down_mandispotauction",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            116,
            2,
            1.75,
            89.2,
            "RecallBlastTracer_MandiSpotAuction_one_up_one_down_Lot021"
        ));
        return rows;
    }

    private static List<RecallBlastTracerControlSpec> loadSortingStageSpecs() {
        List<RecallBlastTracerControlSpec> rows = new ArrayList<>(22);
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_022",
            "affected_store_ids_hyperlocaldarkstore",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "TableGrapes_RecallBlastTracer",
            229,
            3,
            1.9,
            81.4,
            "RecallBlastTracer_HyperlocalDarkStore_affected_store_ids_Lot022"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_023",
            "buyer_sms_notify_horecakitchensupply",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "HighOilGroundnut_RecallBlastTracer",
            42,
            4,
            2.05,
            93.2,
            "RecallBlastTracer_HorecaKitchenSupply_buyer_sms_notify_Lot023"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_024",
            "refund_batch_auto_mandispotauction",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "LeafyGreens_RecallBlastTracer",
            60,
            5,
            1.0,
            97.0,
            "RecallBlastTracer_MandiSpotAuction_refund_batch_auto_Lot024"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_025",
            "regulator_pdf_dmp_pulpprocessingdiv",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "BasmatiPaddy_RecallBlastTracer",
            88,
            1,
            1.15,
            94.2,
            "RecallBlastTracer_PulpProcessingDiv_regulator_pdf_dmp_Lot025"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_026",
            "one_up_one_down_villagecollection",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "ExoticBerries_RecallBlastTracer",
            131,
            2,
            1.3,
            90.4,
            "RecallBlastTracer_VillageCollection_one_up_one_down_Lot026"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_027",
            "affected_store_ids_hydrocoolingbay",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "TableGrapes_RecallBlastTracer",
            184,
            3,
            1.45,
            85.9,
            "RecallBlastTracer_HydroCoolingBay_affected_store_ids_Lot027"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_028",
            "buyer_sms_notify_controlledatmos",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "HighOilGroundnut_RecallBlastTracer",
            247,
            4,
            1.6,
            81.4,
            "RecallBlastTracer_ControlledAtmos_buyer_sms_notify_Lot028"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_029",
            "refund_batch_auto_citycrossdock",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "LeafyGreens_RecallBlastTracer",
            60,
            5,
            1.75,
            93.2,
            "RecallBlastTracer_CityCrossDock_refund_batch_auto_Lot029"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_030",
            "regulator_pdf_dmp_kiranamorningdrop",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "BasmatiPaddy_RecallBlastTracer",
            78,
            1,
            1.9,
            97.0,
            "RecallBlastTracer_KiranaMorningDrop_regulator_pdf_dmp_Lot030"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_031",
            "one_up_one_down_directharvestbox",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "ExoticBerries_RecallBlastTracer",
            106,
            2,
            2.05,
            94.2,
            "RecallBlastTracer_DirectHarvestBox_one_up_one_down_Lot031"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_032",
            "affected_store_ids_exportphytolane",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "TableGrapes_RecallBlastTracer",
            149,
            3,
            1.0,
            90.4,
            "RecallBlastTracer_ExportPhytoLane_affected_store_ids_Lot032"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_033",
            "buyer_sms_notify_foodbankrecovery",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "HighOilGroundnut_RecallBlastTracer",
            202,
            4,
            1.15,
            85.9,
            "RecallBlastTracer_FoodBankRecovery_buyer_sms_notify_Lot033"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_034",
            "refund_batch_auto_fpoaggregation",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "LeafyGreens_RecallBlastTracer",
            265,
            5,
            1.3,
            81.4,
            "RecallBlastTracer_FpoAggregation_refund_batch_auto_Lot034"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_035",
            "regulator_pdf_dmp_packhouseline",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "BasmatiPaddy_RecallBlastTracer",
            78,
            1,
            1.45,
            93.2,
            "RecallBlastTracer_PackhouseLine_regulator_pdf_dmp_Lot035"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_036",
            "one_up_one_down_reefertrunkline",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "ExoticBerries_RecallBlastTracer",
            96,
            2,
            1.6,
            97.0,
            "RecallBlastTracer_ReeferTrunkLine_one_up_one_down_Lot036"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_037",
            "affected_store_ids_hyperlocaldarkstore",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "TableGrapes_RecallBlastTracer",
            124,
            3,
            1.75,
            94.2,
            "RecallBlastTracer_HyperlocalDarkStore_affected_store_ids_Lot037"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_038",
            "buyer_sms_notify_horecakitchensupply",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "HighOilGroundnut_RecallBlastTracer",
            110,
            4,
            1.9,
            90.4,
            "RecallBlastTracer_HorecaKitchenSupply_buyer_sms_notify_Lot038"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_039",
            "refund_batch_auto_mandispotauction",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "LeafyGreens_RecallBlastTracer",
            163,
            5,
            2.05,
            85.9,
            "RecallBlastTracer_MandiSpotAuction_refund_batch_auto_Lot039"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_040",
            "regulator_pdf_dmp_pulpprocessingdiv",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "BasmatiPaddy_RecallBlastTracer",
            226,
            1,
            1.0,
            81.4,
            "RecallBlastTracer_PulpProcessingDiv_regulator_pdf_dmp_Lot040"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_041",
            "one_up_one_down_villagecollection",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "ExoticBerries_RecallBlastTracer",
            39,
            2,
            1.15,
            93.2,
            "RecallBlastTracer_VillageCollection_one_up_one_down_Lot041"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_042",
            "affected_store_ids_hydrocoolingbay",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "TableGrapes_RecallBlastTracer",
            57,
            3,
            1.3,
            97.0,
            "RecallBlastTracer_HydroCoolingBay_affected_store_ids_Lot042"
        ));
        return rows;
    }

    private static List<RecallBlastTracerControlSpec> loadColdTransitStageSpecs() {
        List<RecallBlastTracerControlSpec> rows = new ArrayList<>(22);
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_043",
            "buyer_sms_notify_pulpprocessingdiv",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            125,
            4,
            1.45,
            91.6,
            "RecallBlastTracer_PulpProcessingDiv_buyer_sms_notify_Lot043"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_044",
            "refund_batch_auto_villagecollection",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            178,
            5,
            1.6,
            87.1,
            "RecallBlastTracer_VillageCollection_refund_batch_auto_Lot044"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_045",
            "regulator_pdf_dmp_hydrocoolingbay",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            241,
            1,
            1.75,
            82.6,
            "RecallBlastTracer_HydroCoolingBay_regulator_pdf_dmp_Lot045"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_046",
            "one_up_one_down_controlledatmos",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            54,
            2,
            1.9,
            94.4,
            "RecallBlastTracer_ControlledAtmos_one_up_one_down_Lot046"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_047",
            "affected_store_ids_citycrossdock",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            72,
            3,
            2.05,
            91.6,
            "RecallBlastTracer_CityCrossDock_affected_store_ids_Lot047"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_048",
            "buyer_sms_notify_kiranamorningdrop",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            100,
            4,
            1.0,
            95.4,
            "RecallBlastTracer_KiranaMorningDrop_buyer_sms_notify_Lot048"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_049",
            "refund_batch_auto_directharvestbox",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            143,
            5,
            1.15,
            91.6,
            "RecallBlastTracer_DirectHarvestBox_refund_batch_auto_Lot049"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_050",
            "regulator_pdf_dmp_exportphytolane",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            196,
            1,
            1.3,
            87.1,
            "RecallBlastTracer_ExportPhytoLane_regulator_pdf_dmp_Lot050"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_051",
            "one_up_one_down_foodbankrecovery",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            259,
            2,
            1.45,
            82.6,
            "RecallBlastTracer_FoodBankRecovery_one_up_one_down_Lot051"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_052",
            "affected_store_ids_fpoaggregation",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            72,
            3,
            1.6,
            94.4,
            "RecallBlastTracer_FpoAggregation_affected_store_ids_Lot052"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_053",
            "buyer_sms_notify_packhouseline",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            90,
            4,
            1.75,
            91.6,
            "RecallBlastTracer_PackhouseLine_buyer_sms_notify_Lot053"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_054",
            "refund_batch_auto_reefertrunkline",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            118,
            5,
            1.9,
            95.4,
            "RecallBlastTracer_ReeferTrunkLine_refund_batch_auto_Lot054"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_055",
            "regulator_pdf_dmp_hyperlocaldarkstore",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            161,
            1,
            2.05,
            91.6,
            "RecallBlastTracer_HyperlocalDarkStore_regulator_pdf_dmp_Lot055"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_056",
            "one_up_one_down_horecakitchensupply",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            214,
            2,
            1.0,
            87.1,
            "RecallBlastTracer_HorecaKitchenSupply_one_up_one_down_Lot056"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_057",
            "affected_store_ids_mandispotauction",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            220,
            3,
            1.15,
            82.6,
            "RecallBlastTracer_MandiSpotAuction_affected_store_ids_Lot057"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_058",
            "buyer_sms_notify_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            33,
            4,
            1.3,
            94.4,
            "RecallBlastTracer_PulpProcessingDiv_buyer_sms_notify_Lot058"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_059",
            "refund_batch_auto_villagecollection",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            51,
            5,
            1.45,
            91.6,
            "RecallBlastTracer_VillageCollection_refund_batch_auto_Lot059"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_060",
            "regulator_pdf_dmp_hydrocoolingbay",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            79,
            1,
            1.6,
            95.4,
            "RecallBlastTracer_HydroCoolingBay_regulator_pdf_dmp_Lot060"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_061",
            "one_up_one_down_controlledatmos",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            122,
            2,
            1.75,
            91.6,
            "RecallBlastTracer_ControlledAtmos_one_up_one_down_Lot061"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_062",
            "affected_store_ids_citycrossdock",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            175,
            3,
            1.9,
            87.1,
            "RecallBlastTracer_CityCrossDock_affected_store_ids_Lot062"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_063",
            "buyer_sms_notify_kiranamorningdrop",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            238,
            4,
            2.05,
            82.6,
            "RecallBlastTracer_KiranaMorningDrop_buyer_sms_notify_Lot063"
        ));
        return rows;
    }

    private static List<RecallBlastTracerControlSpec> loadDarkStoreStageSpecs() {
        List<RecallBlastTracerControlSpec> rows = new ArrayList<>(22);
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_064",
            "refund_batch_auto_controlledatmos",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "BasmatiPaddy_RecallBlastTracer",
            66,
            5,
            1.0,
            92.8,
            "RecallBlastTracer_ControlledAtmos_refund_batch_auto_Lot064"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_065",
            "regulator_pdf_dmp_citycrossdock",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "ExoticBerries_RecallBlastTracer",
            94,
            1,
            1.15,
            89.4,
            "RecallBlastTracer_CityCrossDock_regulator_pdf_dmp_Lot065"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_066",
            "one_up_one_down_kiranamorningdrop",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "TableGrapes_RecallBlastTracer",
            137,
            2,
            1.3,
            92.8,
            "RecallBlastTracer_KiranaMorningDrop_one_up_one_down_Lot066"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_067",
            "affected_store_ids_directharvestbox",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "HighOilGroundnut_RecallBlastTracer",
            190,
            3,
            1.45,
            88.3,
            "RecallBlastTracer_DirectHarvestBox_affected_store_ids_Lot067"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_068",
            "buyer_sms_notify_exportphytolane",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "LeafyGreens_RecallBlastTracer",
            253,
            4,
            1.6,
            83.8,
            "RecallBlastTracer_ExportPhytoLane_buyer_sms_notify_Lot068"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_069",
            "refund_batch_auto_foodbankrecovery",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "BasmatiPaddy_RecallBlastTracer",
            66,
            5,
            1.75,
            95.6,
            "RecallBlastTracer_FoodBankRecovery_refund_batch_auto_Lot069"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_070",
            "regulator_pdf_dmp_fpoaggregation",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "ExoticBerries_RecallBlastTracer",
            84,
            1,
            1.9,
            92.8,
            "RecallBlastTracer_FpoAggregation_regulator_pdf_dmp_Lot070"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_071",
            "one_up_one_down_packhouseline",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "TableGrapes_RecallBlastTracer",
            112,
            2,
            2.05,
            89.4,
            "RecallBlastTracer_PackhouseLine_one_up_one_down_Lot071"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_072",
            "affected_store_ids_reefertrunkline",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "HighOilGroundnut_RecallBlastTracer",
            155,
            3,
            1.0,
            92.8,
            "RecallBlastTracer_ReeferTrunkLine_affected_store_ids_Lot072"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_073",
            "buyer_sms_notify_hyperlocaldarkstore",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "LeafyGreens_RecallBlastTracer",
            208,
            4,
            1.15,
            88.3,
            "RecallBlastTracer_HyperlocalDarkStore_buyer_sms_notify_Lot073"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_074",
            "refund_batch_auto_horecakitchensupply",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "BasmatiPaddy_RecallBlastTracer",
            271,
            5,
            1.3,
            83.8,
            "RecallBlastTracer_HorecaKitchenSupply_refund_batch_auto_Lot074"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_075",
            "regulator_pdf_dmp_mandispotauction",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "ExoticBerries_RecallBlastTracer",
            84,
            1,
            1.45,
            95.6,
            "RecallBlastTracer_MandiSpotAuction_regulator_pdf_dmp_Lot075"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_076",
            "one_up_one_down_pulpprocessingdiv",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "TableGrapes_RecallBlastTracer",
            45,
            2,
            1.6,
            92.8,
            "RecallBlastTracer_PulpProcessingDiv_one_up_one_down_Lot076"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_077",
            "affected_store_ids_villagecollection",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "HighOilGroundnut_RecallBlastTracer",
            73,
            3,
            1.75,
            89.4,
            "RecallBlastTracer_VillageCollection_affected_store_ids_Lot077"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_078",
            "buyer_sms_notify_hydrocoolingbay",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "LeafyGreens_RecallBlastTracer",
            116,
            4,
            1.9,
            92.8,
            "RecallBlastTracer_HydroCoolingBay_buyer_sms_notify_Lot078"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_079",
            "refund_batch_auto_controlledatmos",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "BasmatiPaddy_RecallBlastTracer",
            169,
            5,
            2.05,
            88.3,
            "RecallBlastTracer_ControlledAtmos_refund_batch_auto_Lot079"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_080",
            "regulator_pdf_dmp_citycrossdock",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "ExoticBerries_RecallBlastTracer",
            232,
            1,
            1.0,
            83.8,
            "RecallBlastTracer_CityCrossDock_regulator_pdf_dmp_Lot080"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_081",
            "one_up_one_down_kiranamorningdrop",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "TableGrapes_RecallBlastTracer",
            45,
            2,
            1.15,
            95.6,
            "RecallBlastTracer_KiranaMorningDrop_one_up_one_down_Lot081"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_082",
            "affected_store_ids_directharvestbox",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "HighOilGroundnut_RecallBlastTracer",
            63,
            3,
            1.3,
            92.8,
            "RecallBlastTracer_DirectHarvestBox_affected_store_ids_Lot082"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_083",
            "buyer_sms_notify_exportphytolane",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "LeafyGreens_RecallBlastTracer",
            91,
            4,
            1.45,
            89.4,
            "RecallBlastTracer_ExportPhytoLane_buyer_sms_notify_Lot083"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_084",
            "refund_batch_auto_foodbankrecovery",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "BasmatiPaddy_RecallBlastTracer",
            134,
            5,
            1.6,
            92.8,
            "RecallBlastTracer_FoodBankRecovery_refund_batch_auto_Lot084"
        ));
        return rows;
    }

    private static List<RecallBlastTracerControlSpec> loadSettlementStageSpecs() {
        List<RecallBlastTracerControlSpec> rows = new ArrayList<>(22);
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_085",
            "regulator_pdf_dmp_directharvestbox",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            247,
            1,
            1.75,
            85.0,
            "RecallBlastTracer_DirectHarvestBox_regulator_pdf_dmp_Lot085"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_086",
            "one_up_one_down_exportphytolane",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            60,
            2,
            1.9,
            96.8,
            "RecallBlastTracer_ExportPhytoLane_one_up_one_down_Lot086"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_087",
            "affected_store_ids_foodbankrecovery",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            78,
            3,
            2.05,
            94.0,
            "RecallBlastTracer_FoodBankRecovery_affected_store_ids_Lot087"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_088",
            "buyer_sms_notify_fpoaggregation",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            106,
            4,
            1.0,
            90.6,
            "RecallBlastTracer_FpoAggregation_buyer_sms_notify_Lot088"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_089",
            "refund_batch_auto_packhouseline",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            149,
            5,
            1.15,
            86.8,
            "RecallBlastTracer_PackhouseLine_refund_batch_auto_Lot089"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_090",
            "regulator_pdf_dmp_reefertrunkline",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            202,
            1,
            1.3,
            89.5,
            "RecallBlastTracer_ReeferTrunkLine_regulator_pdf_dmp_Lot090"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_091",
            "one_up_one_down_hyperlocaldarkstore",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            265,
            2,
            1.45,
            85.0,
            "RecallBlastTracer_HyperlocalDarkStore_one_up_one_down_Lot091"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_092",
            "affected_store_ids_horecakitchensupply",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            78,
            3,
            1.6,
            96.8,
            "RecallBlastTracer_HorecaKitchenSupply_affected_store_ids_Lot092"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_093",
            "buyer_sms_notify_mandispotauction",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            96,
            4,
            1.75,
            94.0,
            "RecallBlastTracer_MandiSpotAuction_buyer_sms_notify_Lot093"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_094",
            "refund_batch_auto_pulpprocessingdiv",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            124,
            5,
            1.9,
            90.6,
            "RecallBlastTracer_PulpProcessingDiv_refund_batch_auto_Lot094"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_095",
            "regulator_pdf_dmp_villagecollection",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            110,
            1,
            2.05,
            86.8,
            "RecallBlastTracer_VillageCollection_regulator_pdf_dmp_Lot095"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_096",
            "one_up_one_down_hydrocoolingbay",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            163,
            2,
            1.0,
            89.5,
            "RecallBlastTracer_HydroCoolingBay_one_up_one_down_Lot096"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_097",
            "affected_store_ids_controlledatmos",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            226,
            3,
            1.15,
            85.0,
            "RecallBlastTracer_ControlledAtmos_affected_store_ids_Lot097"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_098",
            "buyer_sms_notify_citycrossdock",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            39,
            4,
            1.3,
            96.8,
            "RecallBlastTracer_CityCrossDock_buyer_sms_notify_Lot098"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_099",
            "refund_batch_auto_kiranamorningdrop",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            57,
            5,
            1.45,
            94.0,
            "RecallBlastTracer_KiranaMorningDrop_refund_batch_auto_Lot099"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_100",
            "regulator_pdf_dmp_directharvestbox",
            "UPI_T1_SETTLE_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            85,
            1,
            1.6,
            90.6,
            "RecallBlastTracer_DirectHarvestBox_regulator_pdf_dmp_Lot100"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_one_up_one_down_101",
            "one_up_one_down_exportphytolane",
            "IOT_LORA_POLL_RECALLBLASTTRACER",
            "SpiceCardamom_RecallBlastTracer",
            128,
            2,
            1.75,
            86.8,
            "RecallBlastTracer_ExportPhytoLane_one_up_one_down_Lot101"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_affected_store_ids_102",
            "affected_store_ids_foodbankrecovery",
            "VRP_MILK_RUN_RECALLBLASTTRACER",
            "CitrusOrchards_RecallBlastTracer",
            181,
            3,
            1.9,
            89.5,
            "RecallBlastTracer_FoodBankRecovery_affected_store_ids_Lot102"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_buyer_sms_notify_103",
            "buyer_sms_notify_fpoaggregation",
            "COA_MRL_ASSAY_RECALLBLASTTRACER",
            "A2DairyColdChain_RecallBlastTracer",
            244,
            4,
            2.05,
            85.0,
            "RecallBlastTracer_FpoAggregation_buyer_sms_notify_Lot103"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_refund_batch_auto_104",
            "refund_batch_auto_packhouseline",
            "COLD_CHAIN_2_4C_RECALLBLASTTRACER",
            "SolanaceousVeg_RecallBlastTracer",
            57,
            5,
            1.0,
            96.8,
            "RecallBlastTracer_PackhouseLine_refund_batch_auto_Lot104"
        ));
        rows.add(new RecallBlastTracerControlSpec(
            "ac_recall_blast_tracer_regulator_pdf_dmp_105",
            "regulator_pdf_dmp_reefertrunkline",
            "FEFO_LOT_LOCK_RECALLBLASTTRACER",
            "DurumWheat_RecallBlastTracer",
            75,
            1,
            1.15,
            94.0,
            "RecallBlastTracer_ReeferTrunkLine_regulator_pdf_dmp_Lot105"
        ));
        return rows;
    }

    public double computeRecallBlastTracerOneUpOneDownYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for RecallBlastTracer.one_up_one_down");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeRecallBlastTracerAffectedStoreIdsYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for RecallBlastTracer.affected_store_ids");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeRecallBlastTracerBuyerSmsNotifyYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for RecallBlastTracer.buyer_sms_notify");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeRecallBlastTracerRefundBatchAutoYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for RecallBlastTracer.refund_batch_auto");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeRecallBlastTracerRegulatorPdfDmpYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for RecallBlastTracer.regulator_pdf_dmp");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
