package com.agriconnect.supplychain.b2bcreditledger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DamageCreditNoteChainEngine {

    public record DamageCreditNoteControlSpec(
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

    public record DamageCreditNoteComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<DamageCreditNoteControlSpec> exceptionsFound
    ) {}

    private final Map<String, DamageCreditNoteControlSpec> specLedger = new LinkedHashMap<>();

    public DamageCreditNoteChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<DamageCreditNoteControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public DamageCreditNoteComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<DamageCreditNoteControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new DamageCreditNoteComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<DamageCreditNoteControlSpec> loadHarvestStageSpecs() {
        List<DamageCreditNoteControlSpec> rows = new ArrayList<>(22);
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_001",
            "spoilage_photo_ai_fpoaggregation",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            48,
            2,
            1.15,
            96.4,
            "DamageCreditNote_FpoAggregation_spoilage_photo_ai_Lot001"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_002",
            "instant_wallet_cr_packhouseline",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            76,
            3,
            1.3,
            93.0,
            "DamageCreditNote_PackhouseLine_instant_wallet_cr_Lot002"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_003",
            "under_300_auto_reefertrunkline",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            119,
            4,
            1.45,
            89.2,
            "DamageCreditNote_ReeferTrunkLine_under_300_auto_Lot003"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_004",
            "courier_fault_tag_hyperlocaldarkstore",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            172,
            5,
            1.6,
            84.7,
            "DamageCreditNote_HyperlocalDarkStore_courier_fault_tag_Lot004"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_005",
            "gst_credit_adj_horecakitchensupply",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            235,
            1,
            1.75,
            80.2,
            "DamageCreditNote_HorecaKitchenSupply_gst_credit_adj_Lot005"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_006",
            "spoilage_photo_ai_mandispotauction",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            48,
            2,
            1.9,
            97.0,
            "DamageCreditNote_MandiSpotAuction_spoilage_photo_ai_Lot006"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_007",
            "instant_wallet_cr_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            66,
            3,
            2.05,
            96.4,
            "DamageCreditNote_PulpProcessingDiv_instant_wallet_cr_Lot007"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_008",
            "under_300_auto_villagecollection",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            94,
            4,
            1.0,
            93.0,
            "DamageCreditNote_VillageCollection_under_300_auto_Lot008"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_009",
            "courier_fault_tag_hydrocoolingbay",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            137,
            5,
            1.15,
            89.2,
            "DamageCreditNote_HydroCoolingBay_courier_fault_tag_Lot009"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_010",
            "gst_credit_adj_controlledatmos",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            190,
            1,
            1.3,
            84.7,
            "DamageCreditNote_ControlledAtmos_gst_credit_adj_Lot010"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_011",
            "spoilage_photo_ai_citycrossdock",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            253,
            2,
            1.45,
            80.2,
            "DamageCreditNote_CityCrossDock_spoilage_photo_ai_Lot011"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_012",
            "instant_wallet_cr_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            66,
            3,
            1.6,
            97.0,
            "DamageCreditNote_KiranaMorningDrop_instant_wallet_cr_Lot012"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_013",
            "under_300_auto_directharvestbox",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            84,
            4,
            1.75,
            96.4,
            "DamageCreditNote_DirectHarvestBox_under_300_auto_Lot013"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_014",
            "courier_fault_tag_exportphytolane",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            112,
            5,
            1.9,
            93.0,
            "DamageCreditNote_ExportPhytoLane_courier_fault_tag_Lot014"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_015",
            "gst_credit_adj_foodbankrecovery",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            155,
            1,
            2.05,
            89.2,
            "DamageCreditNote_FoodBankRecovery_gst_credit_adj_Lot015"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_016",
            "spoilage_photo_ai_fpoaggregation",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            208,
            2,
            1.0,
            84.7,
            "DamageCreditNote_FpoAggregation_spoilage_photo_ai_Lot016"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_017",
            "instant_wallet_cr_packhouseline",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            271,
            3,
            1.15,
            80.2,
            "DamageCreditNote_PackhouseLine_instant_wallet_cr_Lot017"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_018",
            "under_300_auto_reefertrunkline",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            84,
            4,
            1.3,
            97.0,
            "DamageCreditNote_ReeferTrunkLine_under_300_auto_Lot018"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_019",
            "courier_fault_tag_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            45,
            5,
            1.45,
            96.4,
            "DamageCreditNote_HyperlocalDarkStore_courier_fault_tag_Lot019"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_020",
            "gst_credit_adj_horecakitchensupply",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            73,
            1,
            1.6,
            93.0,
            "DamageCreditNote_HorecaKitchenSupply_gst_credit_adj_Lot020"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_021",
            "spoilage_photo_ai_mandispotauction",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            116,
            2,
            1.75,
            89.2,
            "DamageCreditNote_MandiSpotAuction_spoilage_photo_ai_Lot021"
        ));
        return rows;
    }

    private static List<DamageCreditNoteControlSpec> loadSortingStageSpecs() {
        List<DamageCreditNoteControlSpec> rows = new ArrayList<>(22);
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_022",
            "instant_wallet_cr_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "TableGrapes_DamageCreditNote",
            229,
            3,
            1.9,
            81.4,
            "DamageCreditNote_HyperlocalDarkStore_instant_wallet_cr_Lot022"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_023",
            "under_300_auto_horecakitchensupply",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "HighOilGroundnut_DamageCreditNote",
            42,
            4,
            2.05,
            93.2,
            "DamageCreditNote_HorecaKitchenSupply_under_300_auto_Lot023"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_024",
            "courier_fault_tag_mandispotauction",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "LeafyGreens_DamageCreditNote",
            60,
            5,
            1.0,
            97.0,
            "DamageCreditNote_MandiSpotAuction_courier_fault_tag_Lot024"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_025",
            "gst_credit_adj_pulpprocessingdiv",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "BasmatiPaddy_DamageCreditNote",
            88,
            1,
            1.15,
            94.2,
            "DamageCreditNote_PulpProcessingDiv_gst_credit_adj_Lot025"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_026",
            "spoilage_photo_ai_villagecollection",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "ExoticBerries_DamageCreditNote",
            131,
            2,
            1.3,
            90.4,
            "DamageCreditNote_VillageCollection_spoilage_photo_ai_Lot026"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_027",
            "instant_wallet_cr_hydrocoolingbay",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "TableGrapes_DamageCreditNote",
            184,
            3,
            1.45,
            85.9,
            "DamageCreditNote_HydroCoolingBay_instant_wallet_cr_Lot027"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_028",
            "under_300_auto_controlledatmos",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "HighOilGroundnut_DamageCreditNote",
            247,
            4,
            1.6,
            81.4,
            "DamageCreditNote_ControlledAtmos_under_300_auto_Lot028"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_029",
            "courier_fault_tag_citycrossdock",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "LeafyGreens_DamageCreditNote",
            60,
            5,
            1.75,
            93.2,
            "DamageCreditNote_CityCrossDock_courier_fault_tag_Lot029"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_030",
            "gst_credit_adj_kiranamorningdrop",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "BasmatiPaddy_DamageCreditNote",
            78,
            1,
            1.9,
            97.0,
            "DamageCreditNote_KiranaMorningDrop_gst_credit_adj_Lot030"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_031",
            "spoilage_photo_ai_directharvestbox",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "ExoticBerries_DamageCreditNote",
            106,
            2,
            2.05,
            94.2,
            "DamageCreditNote_DirectHarvestBox_spoilage_photo_ai_Lot031"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_032",
            "instant_wallet_cr_exportphytolane",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "TableGrapes_DamageCreditNote",
            149,
            3,
            1.0,
            90.4,
            "DamageCreditNote_ExportPhytoLane_instant_wallet_cr_Lot032"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_033",
            "under_300_auto_foodbankrecovery",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "HighOilGroundnut_DamageCreditNote",
            202,
            4,
            1.15,
            85.9,
            "DamageCreditNote_FoodBankRecovery_under_300_auto_Lot033"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_034",
            "courier_fault_tag_fpoaggregation",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "LeafyGreens_DamageCreditNote",
            265,
            5,
            1.3,
            81.4,
            "DamageCreditNote_FpoAggregation_courier_fault_tag_Lot034"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_035",
            "gst_credit_adj_packhouseline",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "BasmatiPaddy_DamageCreditNote",
            78,
            1,
            1.45,
            93.2,
            "DamageCreditNote_PackhouseLine_gst_credit_adj_Lot035"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_036",
            "spoilage_photo_ai_reefertrunkline",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "ExoticBerries_DamageCreditNote",
            96,
            2,
            1.6,
            97.0,
            "DamageCreditNote_ReeferTrunkLine_spoilage_photo_ai_Lot036"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_037",
            "instant_wallet_cr_hyperlocaldarkstore",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "TableGrapes_DamageCreditNote",
            124,
            3,
            1.75,
            94.2,
            "DamageCreditNote_HyperlocalDarkStore_instant_wallet_cr_Lot037"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_038",
            "under_300_auto_horecakitchensupply",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "HighOilGroundnut_DamageCreditNote",
            110,
            4,
            1.9,
            90.4,
            "DamageCreditNote_HorecaKitchenSupply_under_300_auto_Lot038"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_039",
            "courier_fault_tag_mandispotauction",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "LeafyGreens_DamageCreditNote",
            163,
            5,
            2.05,
            85.9,
            "DamageCreditNote_MandiSpotAuction_courier_fault_tag_Lot039"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_040",
            "gst_credit_adj_pulpprocessingdiv",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "BasmatiPaddy_DamageCreditNote",
            226,
            1,
            1.0,
            81.4,
            "DamageCreditNote_PulpProcessingDiv_gst_credit_adj_Lot040"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_041",
            "spoilage_photo_ai_villagecollection",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "ExoticBerries_DamageCreditNote",
            39,
            2,
            1.15,
            93.2,
            "DamageCreditNote_VillageCollection_spoilage_photo_ai_Lot041"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_042",
            "instant_wallet_cr_hydrocoolingbay",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "TableGrapes_DamageCreditNote",
            57,
            3,
            1.3,
            97.0,
            "DamageCreditNote_HydroCoolingBay_instant_wallet_cr_Lot042"
        ));
        return rows;
    }

    private static List<DamageCreditNoteControlSpec> loadColdTransitStageSpecs() {
        List<DamageCreditNoteControlSpec> rows = new ArrayList<>(22);
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_043",
            "under_300_auto_pulpprocessingdiv",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            125,
            4,
            1.45,
            91.6,
            "DamageCreditNote_PulpProcessingDiv_under_300_auto_Lot043"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_044",
            "courier_fault_tag_villagecollection",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            178,
            5,
            1.6,
            87.1,
            "DamageCreditNote_VillageCollection_courier_fault_tag_Lot044"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_045",
            "gst_credit_adj_hydrocoolingbay",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            241,
            1,
            1.75,
            82.6,
            "DamageCreditNote_HydroCoolingBay_gst_credit_adj_Lot045"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_046",
            "spoilage_photo_ai_controlledatmos",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            54,
            2,
            1.9,
            94.4,
            "DamageCreditNote_ControlledAtmos_spoilage_photo_ai_Lot046"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_047",
            "instant_wallet_cr_citycrossdock",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            72,
            3,
            2.05,
            91.6,
            "DamageCreditNote_CityCrossDock_instant_wallet_cr_Lot047"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_048",
            "under_300_auto_kiranamorningdrop",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            100,
            4,
            1.0,
            95.4,
            "DamageCreditNote_KiranaMorningDrop_under_300_auto_Lot048"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_049",
            "courier_fault_tag_directharvestbox",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            143,
            5,
            1.15,
            91.6,
            "DamageCreditNote_DirectHarvestBox_courier_fault_tag_Lot049"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_050",
            "gst_credit_adj_exportphytolane",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            196,
            1,
            1.3,
            87.1,
            "DamageCreditNote_ExportPhytoLane_gst_credit_adj_Lot050"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_051",
            "spoilage_photo_ai_foodbankrecovery",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            259,
            2,
            1.45,
            82.6,
            "DamageCreditNote_FoodBankRecovery_spoilage_photo_ai_Lot051"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_052",
            "instant_wallet_cr_fpoaggregation",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            72,
            3,
            1.6,
            94.4,
            "DamageCreditNote_FpoAggregation_instant_wallet_cr_Lot052"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_053",
            "under_300_auto_packhouseline",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            90,
            4,
            1.75,
            91.6,
            "DamageCreditNote_PackhouseLine_under_300_auto_Lot053"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_054",
            "courier_fault_tag_reefertrunkline",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            118,
            5,
            1.9,
            95.4,
            "DamageCreditNote_ReeferTrunkLine_courier_fault_tag_Lot054"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_055",
            "gst_credit_adj_hyperlocaldarkstore",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            161,
            1,
            2.05,
            91.6,
            "DamageCreditNote_HyperlocalDarkStore_gst_credit_adj_Lot055"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_056",
            "spoilage_photo_ai_horecakitchensupply",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            214,
            2,
            1.0,
            87.1,
            "DamageCreditNote_HorecaKitchenSupply_spoilage_photo_ai_Lot056"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_057",
            "instant_wallet_cr_mandispotauction",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            220,
            3,
            1.15,
            82.6,
            "DamageCreditNote_MandiSpotAuction_instant_wallet_cr_Lot057"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_058",
            "under_300_auto_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            33,
            4,
            1.3,
            94.4,
            "DamageCreditNote_PulpProcessingDiv_under_300_auto_Lot058"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_059",
            "courier_fault_tag_villagecollection",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            51,
            5,
            1.45,
            91.6,
            "DamageCreditNote_VillageCollection_courier_fault_tag_Lot059"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_060",
            "gst_credit_adj_hydrocoolingbay",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            79,
            1,
            1.6,
            95.4,
            "DamageCreditNote_HydroCoolingBay_gst_credit_adj_Lot060"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_061",
            "spoilage_photo_ai_controlledatmos",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            122,
            2,
            1.75,
            91.6,
            "DamageCreditNote_ControlledAtmos_spoilage_photo_ai_Lot061"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_062",
            "instant_wallet_cr_citycrossdock",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            175,
            3,
            1.9,
            87.1,
            "DamageCreditNote_CityCrossDock_instant_wallet_cr_Lot062"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_063",
            "under_300_auto_kiranamorningdrop",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            238,
            4,
            2.05,
            82.6,
            "DamageCreditNote_KiranaMorningDrop_under_300_auto_Lot063"
        ));
        return rows;
    }

    private static List<DamageCreditNoteControlSpec> loadDarkStoreStageSpecs() {
        List<DamageCreditNoteControlSpec> rows = new ArrayList<>(22);
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_064",
            "courier_fault_tag_controlledatmos",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "BasmatiPaddy_DamageCreditNote",
            66,
            5,
            1.0,
            92.8,
            "DamageCreditNote_ControlledAtmos_courier_fault_tag_Lot064"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_065",
            "gst_credit_adj_citycrossdock",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "ExoticBerries_DamageCreditNote",
            94,
            1,
            1.15,
            89.4,
            "DamageCreditNote_CityCrossDock_gst_credit_adj_Lot065"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_066",
            "spoilage_photo_ai_kiranamorningdrop",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "TableGrapes_DamageCreditNote",
            137,
            2,
            1.3,
            92.8,
            "DamageCreditNote_KiranaMorningDrop_spoilage_photo_ai_Lot066"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_067",
            "instant_wallet_cr_directharvestbox",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "HighOilGroundnut_DamageCreditNote",
            190,
            3,
            1.45,
            88.3,
            "DamageCreditNote_DirectHarvestBox_instant_wallet_cr_Lot067"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_068",
            "under_300_auto_exportphytolane",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "LeafyGreens_DamageCreditNote",
            253,
            4,
            1.6,
            83.8,
            "DamageCreditNote_ExportPhytoLane_under_300_auto_Lot068"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_069",
            "courier_fault_tag_foodbankrecovery",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "BasmatiPaddy_DamageCreditNote",
            66,
            5,
            1.75,
            95.6,
            "DamageCreditNote_FoodBankRecovery_courier_fault_tag_Lot069"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_070",
            "gst_credit_adj_fpoaggregation",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "ExoticBerries_DamageCreditNote",
            84,
            1,
            1.9,
            92.8,
            "DamageCreditNote_FpoAggregation_gst_credit_adj_Lot070"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_071",
            "spoilage_photo_ai_packhouseline",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "TableGrapes_DamageCreditNote",
            112,
            2,
            2.05,
            89.4,
            "DamageCreditNote_PackhouseLine_spoilage_photo_ai_Lot071"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_072",
            "instant_wallet_cr_reefertrunkline",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "HighOilGroundnut_DamageCreditNote",
            155,
            3,
            1.0,
            92.8,
            "DamageCreditNote_ReeferTrunkLine_instant_wallet_cr_Lot072"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_073",
            "under_300_auto_hyperlocaldarkstore",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "LeafyGreens_DamageCreditNote",
            208,
            4,
            1.15,
            88.3,
            "DamageCreditNote_HyperlocalDarkStore_under_300_auto_Lot073"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_074",
            "courier_fault_tag_horecakitchensupply",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "BasmatiPaddy_DamageCreditNote",
            271,
            5,
            1.3,
            83.8,
            "DamageCreditNote_HorecaKitchenSupply_courier_fault_tag_Lot074"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_075",
            "gst_credit_adj_mandispotauction",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "ExoticBerries_DamageCreditNote",
            84,
            1,
            1.45,
            95.6,
            "DamageCreditNote_MandiSpotAuction_gst_credit_adj_Lot075"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_076",
            "spoilage_photo_ai_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "TableGrapes_DamageCreditNote",
            45,
            2,
            1.6,
            92.8,
            "DamageCreditNote_PulpProcessingDiv_spoilage_photo_ai_Lot076"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_077",
            "instant_wallet_cr_villagecollection",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "HighOilGroundnut_DamageCreditNote",
            73,
            3,
            1.75,
            89.4,
            "DamageCreditNote_VillageCollection_instant_wallet_cr_Lot077"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_078",
            "under_300_auto_hydrocoolingbay",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "LeafyGreens_DamageCreditNote",
            116,
            4,
            1.9,
            92.8,
            "DamageCreditNote_HydroCoolingBay_under_300_auto_Lot078"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_079",
            "courier_fault_tag_controlledatmos",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "BasmatiPaddy_DamageCreditNote",
            169,
            5,
            2.05,
            88.3,
            "DamageCreditNote_ControlledAtmos_courier_fault_tag_Lot079"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_080",
            "gst_credit_adj_citycrossdock",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "ExoticBerries_DamageCreditNote",
            232,
            1,
            1.0,
            83.8,
            "DamageCreditNote_CityCrossDock_gst_credit_adj_Lot080"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_081",
            "spoilage_photo_ai_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "TableGrapes_DamageCreditNote",
            45,
            2,
            1.15,
            95.6,
            "DamageCreditNote_KiranaMorningDrop_spoilage_photo_ai_Lot081"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_082",
            "instant_wallet_cr_directharvestbox",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "HighOilGroundnut_DamageCreditNote",
            63,
            3,
            1.3,
            92.8,
            "DamageCreditNote_DirectHarvestBox_instant_wallet_cr_Lot082"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_083",
            "under_300_auto_exportphytolane",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "LeafyGreens_DamageCreditNote",
            91,
            4,
            1.45,
            89.4,
            "DamageCreditNote_ExportPhytoLane_under_300_auto_Lot083"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_084",
            "courier_fault_tag_foodbankrecovery",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "BasmatiPaddy_DamageCreditNote",
            134,
            5,
            1.6,
            92.8,
            "DamageCreditNote_FoodBankRecovery_courier_fault_tag_Lot084"
        ));
        return rows;
    }

    private static List<DamageCreditNoteControlSpec> loadSettlementStageSpecs() {
        List<DamageCreditNoteControlSpec> rows = new ArrayList<>(22);
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_085",
            "gst_credit_adj_directharvestbox",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            247,
            1,
            1.75,
            85.0,
            "DamageCreditNote_DirectHarvestBox_gst_credit_adj_Lot085"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_086",
            "spoilage_photo_ai_exportphytolane",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            60,
            2,
            1.9,
            96.8,
            "DamageCreditNote_ExportPhytoLane_spoilage_photo_ai_Lot086"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_087",
            "instant_wallet_cr_foodbankrecovery",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            78,
            3,
            2.05,
            94.0,
            "DamageCreditNote_FoodBankRecovery_instant_wallet_cr_Lot087"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_088",
            "under_300_auto_fpoaggregation",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            106,
            4,
            1.0,
            90.6,
            "DamageCreditNote_FpoAggregation_under_300_auto_Lot088"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_089",
            "courier_fault_tag_packhouseline",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            149,
            5,
            1.15,
            86.8,
            "DamageCreditNote_PackhouseLine_courier_fault_tag_Lot089"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_090",
            "gst_credit_adj_reefertrunkline",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            202,
            1,
            1.3,
            89.5,
            "DamageCreditNote_ReeferTrunkLine_gst_credit_adj_Lot090"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_091",
            "spoilage_photo_ai_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            265,
            2,
            1.45,
            85.0,
            "DamageCreditNote_HyperlocalDarkStore_spoilage_photo_ai_Lot091"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_092",
            "instant_wallet_cr_horecakitchensupply",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            78,
            3,
            1.6,
            96.8,
            "DamageCreditNote_HorecaKitchenSupply_instant_wallet_cr_Lot092"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_093",
            "under_300_auto_mandispotauction",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            96,
            4,
            1.75,
            94.0,
            "DamageCreditNote_MandiSpotAuction_under_300_auto_Lot093"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_094",
            "courier_fault_tag_pulpprocessingdiv",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            124,
            5,
            1.9,
            90.6,
            "DamageCreditNote_PulpProcessingDiv_courier_fault_tag_Lot094"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_095",
            "gst_credit_adj_villagecollection",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            110,
            1,
            2.05,
            86.8,
            "DamageCreditNote_VillageCollection_gst_credit_adj_Lot095"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_096",
            "spoilage_photo_ai_hydrocoolingbay",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            163,
            2,
            1.0,
            89.5,
            "DamageCreditNote_HydroCoolingBay_spoilage_photo_ai_Lot096"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_097",
            "instant_wallet_cr_controlledatmos",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            226,
            3,
            1.15,
            85.0,
            "DamageCreditNote_ControlledAtmos_instant_wallet_cr_Lot097"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_098",
            "under_300_auto_citycrossdock",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            39,
            4,
            1.3,
            96.8,
            "DamageCreditNote_CityCrossDock_under_300_auto_Lot098"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_099",
            "courier_fault_tag_kiranamorningdrop",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            57,
            5,
            1.45,
            94.0,
            "DamageCreditNote_KiranaMorningDrop_courier_fault_tag_Lot099"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_100",
            "gst_credit_adj_directharvestbox",
            "UPI_T1_SETTLE_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            85,
            1,
            1.6,
            90.6,
            "DamageCreditNote_DirectHarvestBox_gst_credit_adj_Lot100"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_spoilage_photo_ai_101",
            "spoilage_photo_ai_exportphytolane",
            "IOT_LORA_POLL_DAMAGECREDITNOTE",
            "SpiceCardamom_DamageCreditNote",
            128,
            2,
            1.75,
            86.8,
            "DamageCreditNote_ExportPhytoLane_spoilage_photo_ai_Lot101"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_instant_wallet_cr_102",
            "instant_wallet_cr_foodbankrecovery",
            "VRP_MILK_RUN_DAMAGECREDITNOTE",
            "CitrusOrchards_DamageCreditNote",
            181,
            3,
            1.9,
            89.5,
            "DamageCreditNote_FoodBankRecovery_instant_wallet_cr_Lot102"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_under_300_auto_103",
            "under_300_auto_fpoaggregation",
            "COA_MRL_ASSAY_DAMAGECREDITNOTE",
            "A2DairyColdChain_DamageCreditNote",
            244,
            4,
            2.05,
            85.0,
            "DamageCreditNote_FpoAggregation_under_300_auto_Lot103"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_courier_fault_tag_104",
            "courier_fault_tag_packhouseline",
            "COLD_CHAIN_2_4C_DAMAGECREDITNOTE",
            "SolanaceousVeg_DamageCreditNote",
            57,
            5,
            1.0,
            96.8,
            "DamageCreditNote_PackhouseLine_courier_fault_tag_Lot104"
        ));
        rows.add(new DamageCreditNoteControlSpec(
            "ac_damage_credit_note_gst_credit_adj_105",
            "gst_credit_adj_reefertrunkline",
            "FEFO_LOT_LOCK_DAMAGECREDITNOTE",
            "DurumWheat_DamageCreditNote",
            75,
            1,
            1.15,
            94.0,
            "DamageCreditNote_ReeferTrunkLine_gst_credit_adj_Lot105"
        ));
        return rows;
    }

    public double computeDamageCreditNoteSpoilagePhotoAiYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DamageCreditNote.spoilage_photo_ai");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDamageCreditNoteInstantWalletCrYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DamageCreditNote.instant_wallet_cr");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDamageCreditNoteUnder300AutoYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DamageCreditNote.under_300_auto");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDamageCreditNoteCourierFaultTagYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DamageCreditNote.courier_fault_tag");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDamageCreditNoteGstCreditAdjYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DamageCreditNote.gst_credit_adj");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
