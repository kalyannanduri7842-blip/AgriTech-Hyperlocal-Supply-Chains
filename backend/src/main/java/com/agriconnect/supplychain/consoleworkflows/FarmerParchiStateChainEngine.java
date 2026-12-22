package com.agriconnect.supplychain.consoleworkflows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FarmerParchiStateChainEngine {

    public record FarmerParchiStateControlSpec(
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

    public record FarmerParchiStateComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<FarmerParchiStateControlSpec> exceptionsFound
    ) {}

    private final Map<String, FarmerParchiStateControlSpec> specLedger = new LinkedHashMap<>();

    public FarmerParchiStateChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<FarmerParchiStateControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public FarmerParchiStateComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<FarmerParchiStateControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new FarmerParchiStateComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<FarmerParchiStateControlSpec> loadHarvestStageSpecs() {
        List<FarmerParchiStateControlSpec> rows = new ArrayList<>(22);
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_001",
            "offline_draft_idb_fpoaggregation",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            48,
            2,
            1.15,
            96.4,
            "FarmerParchiState_FpoAggregation_offline_draft_idb_Lot001"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_002",
            "photo_grade_upload_packhouseline",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            76,
            3,
            1.3,
            93.0,
            "FarmerParchiState_PackhouseLine_photo_grade_upload_Lot002"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_003",
            "upi_payout_badge_reefertrunkline",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            119,
            4,
            1.45,
            89.2,
            "FarmerParchiState_ReeferTrunkLine_upi_payout_badge_Lot003"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_004",
            "mandi_rate_ticker_hyperlocaldarkstore",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            172,
            5,
            1.6,
            84.7,
            "FarmerParchiState_HyperlocalDarkStore_mandi_rate_ticker_Lot004"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_005",
            "a11y_icon_labels_horecakitchensupply",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            235,
            1,
            1.75,
            80.2,
            "FarmerParchiState_HorecaKitchenSupply_a11y_icon_labels_Lot005"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_006",
            "offline_draft_idb_mandispotauction",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            48,
            2,
            1.9,
            97.0,
            "FarmerParchiState_MandiSpotAuction_offline_draft_idb_Lot006"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_007",
            "photo_grade_upload_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            66,
            3,
            2.05,
            96.4,
            "FarmerParchiState_PulpProcessingDiv_photo_grade_upload_Lot007"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_008",
            "upi_payout_badge_villagecollection",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            94,
            4,
            1.0,
            93.0,
            "FarmerParchiState_VillageCollection_upi_payout_badge_Lot008"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_009",
            "mandi_rate_ticker_hydrocoolingbay",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            137,
            5,
            1.15,
            89.2,
            "FarmerParchiState_HydroCoolingBay_mandi_rate_ticker_Lot009"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_010",
            "a11y_icon_labels_controlledatmos",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            190,
            1,
            1.3,
            84.7,
            "FarmerParchiState_ControlledAtmos_a11y_icon_labels_Lot010"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_011",
            "offline_draft_idb_citycrossdock",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            253,
            2,
            1.45,
            80.2,
            "FarmerParchiState_CityCrossDock_offline_draft_idb_Lot011"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_012",
            "photo_grade_upload_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            66,
            3,
            1.6,
            97.0,
            "FarmerParchiState_KiranaMorningDrop_photo_grade_upload_Lot012"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_013",
            "upi_payout_badge_directharvestbox",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            84,
            4,
            1.75,
            96.4,
            "FarmerParchiState_DirectHarvestBox_upi_payout_badge_Lot013"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_014",
            "mandi_rate_ticker_exportphytolane",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            112,
            5,
            1.9,
            93.0,
            "FarmerParchiState_ExportPhytoLane_mandi_rate_ticker_Lot014"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_015",
            "a11y_icon_labels_foodbankrecovery",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            155,
            1,
            2.05,
            89.2,
            "FarmerParchiState_FoodBankRecovery_a11y_icon_labels_Lot015"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_016",
            "offline_draft_idb_fpoaggregation",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            208,
            2,
            1.0,
            84.7,
            "FarmerParchiState_FpoAggregation_offline_draft_idb_Lot016"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_017",
            "photo_grade_upload_packhouseline",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            271,
            3,
            1.15,
            80.2,
            "FarmerParchiState_PackhouseLine_photo_grade_upload_Lot017"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_018",
            "upi_payout_badge_reefertrunkline",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            84,
            4,
            1.3,
            97.0,
            "FarmerParchiState_ReeferTrunkLine_upi_payout_badge_Lot018"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_019",
            "mandi_rate_ticker_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            45,
            5,
            1.45,
            96.4,
            "FarmerParchiState_HyperlocalDarkStore_mandi_rate_ticker_Lot019"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_020",
            "a11y_icon_labels_horecakitchensupply",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            73,
            1,
            1.6,
            93.0,
            "FarmerParchiState_HorecaKitchenSupply_a11y_icon_labels_Lot020"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_021",
            "offline_draft_idb_mandispotauction",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            116,
            2,
            1.75,
            89.2,
            "FarmerParchiState_MandiSpotAuction_offline_draft_idb_Lot021"
        ));
        return rows;
    }

    private static List<FarmerParchiStateControlSpec> loadSortingStageSpecs() {
        List<FarmerParchiStateControlSpec> rows = new ArrayList<>(22);
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_022",
            "photo_grade_upload_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "TableGrapes_FarmerParchiState",
            229,
            3,
            1.9,
            81.4,
            "FarmerParchiState_HyperlocalDarkStore_photo_grade_upload_Lot022"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_023",
            "upi_payout_badge_horecakitchensupply",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "HighOilGroundnut_FarmerParchiState",
            42,
            4,
            2.05,
            93.2,
            "FarmerParchiState_HorecaKitchenSupply_upi_payout_badge_Lot023"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_024",
            "mandi_rate_ticker_mandispotauction",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "LeafyGreens_FarmerParchiState",
            60,
            5,
            1.0,
            97.0,
            "FarmerParchiState_MandiSpotAuction_mandi_rate_ticker_Lot024"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_025",
            "a11y_icon_labels_pulpprocessingdiv",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "BasmatiPaddy_FarmerParchiState",
            88,
            1,
            1.15,
            94.2,
            "FarmerParchiState_PulpProcessingDiv_a11y_icon_labels_Lot025"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_026",
            "offline_draft_idb_villagecollection",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "ExoticBerries_FarmerParchiState",
            131,
            2,
            1.3,
            90.4,
            "FarmerParchiState_VillageCollection_offline_draft_idb_Lot026"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_027",
            "photo_grade_upload_hydrocoolingbay",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "TableGrapes_FarmerParchiState",
            184,
            3,
            1.45,
            85.9,
            "FarmerParchiState_HydroCoolingBay_photo_grade_upload_Lot027"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_028",
            "upi_payout_badge_controlledatmos",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "HighOilGroundnut_FarmerParchiState",
            247,
            4,
            1.6,
            81.4,
            "FarmerParchiState_ControlledAtmos_upi_payout_badge_Lot028"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_029",
            "mandi_rate_ticker_citycrossdock",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "LeafyGreens_FarmerParchiState",
            60,
            5,
            1.75,
            93.2,
            "FarmerParchiState_CityCrossDock_mandi_rate_ticker_Lot029"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_030",
            "a11y_icon_labels_kiranamorningdrop",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "BasmatiPaddy_FarmerParchiState",
            78,
            1,
            1.9,
            97.0,
            "FarmerParchiState_KiranaMorningDrop_a11y_icon_labels_Lot030"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_031",
            "offline_draft_idb_directharvestbox",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "ExoticBerries_FarmerParchiState",
            106,
            2,
            2.05,
            94.2,
            "FarmerParchiState_DirectHarvestBox_offline_draft_idb_Lot031"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_032",
            "photo_grade_upload_exportphytolane",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "TableGrapes_FarmerParchiState",
            149,
            3,
            1.0,
            90.4,
            "FarmerParchiState_ExportPhytoLane_photo_grade_upload_Lot032"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_033",
            "upi_payout_badge_foodbankrecovery",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "HighOilGroundnut_FarmerParchiState",
            202,
            4,
            1.15,
            85.9,
            "FarmerParchiState_FoodBankRecovery_upi_payout_badge_Lot033"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_034",
            "mandi_rate_ticker_fpoaggregation",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "LeafyGreens_FarmerParchiState",
            265,
            5,
            1.3,
            81.4,
            "FarmerParchiState_FpoAggregation_mandi_rate_ticker_Lot034"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_035",
            "a11y_icon_labels_packhouseline",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "BasmatiPaddy_FarmerParchiState",
            78,
            1,
            1.45,
            93.2,
            "FarmerParchiState_PackhouseLine_a11y_icon_labels_Lot035"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_036",
            "offline_draft_idb_reefertrunkline",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "ExoticBerries_FarmerParchiState",
            96,
            2,
            1.6,
            97.0,
            "FarmerParchiState_ReeferTrunkLine_offline_draft_idb_Lot036"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_037",
            "photo_grade_upload_hyperlocaldarkstore",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "TableGrapes_FarmerParchiState",
            124,
            3,
            1.75,
            94.2,
            "FarmerParchiState_HyperlocalDarkStore_photo_grade_upload_Lot037"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_038",
            "upi_payout_badge_horecakitchensupply",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "HighOilGroundnut_FarmerParchiState",
            110,
            4,
            1.9,
            90.4,
            "FarmerParchiState_HorecaKitchenSupply_upi_payout_badge_Lot038"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_039",
            "mandi_rate_ticker_mandispotauction",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "LeafyGreens_FarmerParchiState",
            163,
            5,
            2.05,
            85.9,
            "FarmerParchiState_MandiSpotAuction_mandi_rate_ticker_Lot039"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_040",
            "a11y_icon_labels_pulpprocessingdiv",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "BasmatiPaddy_FarmerParchiState",
            226,
            1,
            1.0,
            81.4,
            "FarmerParchiState_PulpProcessingDiv_a11y_icon_labels_Lot040"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_041",
            "offline_draft_idb_villagecollection",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "ExoticBerries_FarmerParchiState",
            39,
            2,
            1.15,
            93.2,
            "FarmerParchiState_VillageCollection_offline_draft_idb_Lot041"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_042",
            "photo_grade_upload_hydrocoolingbay",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "TableGrapes_FarmerParchiState",
            57,
            3,
            1.3,
            97.0,
            "FarmerParchiState_HydroCoolingBay_photo_grade_upload_Lot042"
        ));
        return rows;
    }

    private static List<FarmerParchiStateControlSpec> loadColdTransitStageSpecs() {
        List<FarmerParchiStateControlSpec> rows = new ArrayList<>(22);
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_043",
            "upi_payout_badge_pulpprocessingdiv",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            125,
            4,
            1.45,
            91.6,
            "FarmerParchiState_PulpProcessingDiv_upi_payout_badge_Lot043"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_044",
            "mandi_rate_ticker_villagecollection",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            178,
            5,
            1.6,
            87.1,
            "FarmerParchiState_VillageCollection_mandi_rate_ticker_Lot044"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_045",
            "a11y_icon_labels_hydrocoolingbay",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            241,
            1,
            1.75,
            82.6,
            "FarmerParchiState_HydroCoolingBay_a11y_icon_labels_Lot045"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_046",
            "offline_draft_idb_controlledatmos",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            54,
            2,
            1.9,
            94.4,
            "FarmerParchiState_ControlledAtmos_offline_draft_idb_Lot046"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_047",
            "photo_grade_upload_citycrossdock",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            72,
            3,
            2.05,
            91.6,
            "FarmerParchiState_CityCrossDock_photo_grade_upload_Lot047"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_048",
            "upi_payout_badge_kiranamorningdrop",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            100,
            4,
            1.0,
            95.4,
            "FarmerParchiState_KiranaMorningDrop_upi_payout_badge_Lot048"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_049",
            "mandi_rate_ticker_directharvestbox",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            143,
            5,
            1.15,
            91.6,
            "FarmerParchiState_DirectHarvestBox_mandi_rate_ticker_Lot049"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_050",
            "a11y_icon_labels_exportphytolane",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            196,
            1,
            1.3,
            87.1,
            "FarmerParchiState_ExportPhytoLane_a11y_icon_labels_Lot050"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_051",
            "offline_draft_idb_foodbankrecovery",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            259,
            2,
            1.45,
            82.6,
            "FarmerParchiState_FoodBankRecovery_offline_draft_idb_Lot051"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_052",
            "photo_grade_upload_fpoaggregation",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            72,
            3,
            1.6,
            94.4,
            "FarmerParchiState_FpoAggregation_photo_grade_upload_Lot052"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_053",
            "upi_payout_badge_packhouseline",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            90,
            4,
            1.75,
            91.6,
            "FarmerParchiState_PackhouseLine_upi_payout_badge_Lot053"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_054",
            "mandi_rate_ticker_reefertrunkline",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            118,
            5,
            1.9,
            95.4,
            "FarmerParchiState_ReeferTrunkLine_mandi_rate_ticker_Lot054"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_055",
            "a11y_icon_labels_hyperlocaldarkstore",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            161,
            1,
            2.05,
            91.6,
            "FarmerParchiState_HyperlocalDarkStore_a11y_icon_labels_Lot055"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_056",
            "offline_draft_idb_horecakitchensupply",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            214,
            2,
            1.0,
            87.1,
            "FarmerParchiState_HorecaKitchenSupply_offline_draft_idb_Lot056"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_057",
            "photo_grade_upload_mandispotauction",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            220,
            3,
            1.15,
            82.6,
            "FarmerParchiState_MandiSpotAuction_photo_grade_upload_Lot057"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_058",
            "upi_payout_badge_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            33,
            4,
            1.3,
            94.4,
            "FarmerParchiState_PulpProcessingDiv_upi_payout_badge_Lot058"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_059",
            "mandi_rate_ticker_villagecollection",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            51,
            5,
            1.45,
            91.6,
            "FarmerParchiState_VillageCollection_mandi_rate_ticker_Lot059"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_060",
            "a11y_icon_labels_hydrocoolingbay",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            79,
            1,
            1.6,
            95.4,
            "FarmerParchiState_HydroCoolingBay_a11y_icon_labels_Lot060"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_061",
            "offline_draft_idb_controlledatmos",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            122,
            2,
            1.75,
            91.6,
            "FarmerParchiState_ControlledAtmos_offline_draft_idb_Lot061"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_062",
            "photo_grade_upload_citycrossdock",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            175,
            3,
            1.9,
            87.1,
            "FarmerParchiState_CityCrossDock_photo_grade_upload_Lot062"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_063",
            "upi_payout_badge_kiranamorningdrop",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            238,
            4,
            2.05,
            82.6,
            "FarmerParchiState_KiranaMorningDrop_upi_payout_badge_Lot063"
        ));
        return rows;
    }

    private static List<FarmerParchiStateControlSpec> loadDarkStoreStageSpecs() {
        List<FarmerParchiStateControlSpec> rows = new ArrayList<>(22);
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_064",
            "mandi_rate_ticker_controlledatmos",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "BasmatiPaddy_FarmerParchiState",
            66,
            5,
            1.0,
            92.8,
            "FarmerParchiState_ControlledAtmos_mandi_rate_ticker_Lot064"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_065",
            "a11y_icon_labels_citycrossdock",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "ExoticBerries_FarmerParchiState",
            94,
            1,
            1.15,
            89.4,
            "FarmerParchiState_CityCrossDock_a11y_icon_labels_Lot065"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_066",
            "offline_draft_idb_kiranamorningdrop",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "TableGrapes_FarmerParchiState",
            137,
            2,
            1.3,
            92.8,
            "FarmerParchiState_KiranaMorningDrop_offline_draft_idb_Lot066"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_067",
            "photo_grade_upload_directharvestbox",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "HighOilGroundnut_FarmerParchiState",
            190,
            3,
            1.45,
            88.3,
            "FarmerParchiState_DirectHarvestBox_photo_grade_upload_Lot067"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_068",
            "upi_payout_badge_exportphytolane",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "LeafyGreens_FarmerParchiState",
            253,
            4,
            1.6,
            83.8,
            "FarmerParchiState_ExportPhytoLane_upi_payout_badge_Lot068"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_069",
            "mandi_rate_ticker_foodbankrecovery",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "BasmatiPaddy_FarmerParchiState",
            66,
            5,
            1.75,
            95.6,
            "FarmerParchiState_FoodBankRecovery_mandi_rate_ticker_Lot069"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_070",
            "a11y_icon_labels_fpoaggregation",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "ExoticBerries_FarmerParchiState",
            84,
            1,
            1.9,
            92.8,
            "FarmerParchiState_FpoAggregation_a11y_icon_labels_Lot070"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_071",
            "offline_draft_idb_packhouseline",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "TableGrapes_FarmerParchiState",
            112,
            2,
            2.05,
            89.4,
            "FarmerParchiState_PackhouseLine_offline_draft_idb_Lot071"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_072",
            "photo_grade_upload_reefertrunkline",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "HighOilGroundnut_FarmerParchiState",
            155,
            3,
            1.0,
            92.8,
            "FarmerParchiState_ReeferTrunkLine_photo_grade_upload_Lot072"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_073",
            "upi_payout_badge_hyperlocaldarkstore",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "LeafyGreens_FarmerParchiState",
            208,
            4,
            1.15,
            88.3,
            "FarmerParchiState_HyperlocalDarkStore_upi_payout_badge_Lot073"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_074",
            "mandi_rate_ticker_horecakitchensupply",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "BasmatiPaddy_FarmerParchiState",
            271,
            5,
            1.3,
            83.8,
            "FarmerParchiState_HorecaKitchenSupply_mandi_rate_ticker_Lot074"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_075",
            "a11y_icon_labels_mandispotauction",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "ExoticBerries_FarmerParchiState",
            84,
            1,
            1.45,
            95.6,
            "FarmerParchiState_MandiSpotAuction_a11y_icon_labels_Lot075"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_076",
            "offline_draft_idb_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "TableGrapes_FarmerParchiState",
            45,
            2,
            1.6,
            92.8,
            "FarmerParchiState_PulpProcessingDiv_offline_draft_idb_Lot076"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_077",
            "photo_grade_upload_villagecollection",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "HighOilGroundnut_FarmerParchiState",
            73,
            3,
            1.75,
            89.4,
            "FarmerParchiState_VillageCollection_photo_grade_upload_Lot077"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_078",
            "upi_payout_badge_hydrocoolingbay",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "LeafyGreens_FarmerParchiState",
            116,
            4,
            1.9,
            92.8,
            "FarmerParchiState_HydroCoolingBay_upi_payout_badge_Lot078"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_079",
            "mandi_rate_ticker_controlledatmos",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "BasmatiPaddy_FarmerParchiState",
            169,
            5,
            2.05,
            88.3,
            "FarmerParchiState_ControlledAtmos_mandi_rate_ticker_Lot079"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_080",
            "a11y_icon_labels_citycrossdock",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "ExoticBerries_FarmerParchiState",
            232,
            1,
            1.0,
            83.8,
            "FarmerParchiState_CityCrossDock_a11y_icon_labels_Lot080"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_081",
            "offline_draft_idb_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "TableGrapes_FarmerParchiState",
            45,
            2,
            1.15,
            95.6,
            "FarmerParchiState_KiranaMorningDrop_offline_draft_idb_Lot081"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_082",
            "photo_grade_upload_directharvestbox",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "HighOilGroundnut_FarmerParchiState",
            63,
            3,
            1.3,
            92.8,
            "FarmerParchiState_DirectHarvestBox_photo_grade_upload_Lot082"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_083",
            "upi_payout_badge_exportphytolane",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "LeafyGreens_FarmerParchiState",
            91,
            4,
            1.45,
            89.4,
            "FarmerParchiState_ExportPhytoLane_upi_payout_badge_Lot083"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_084",
            "mandi_rate_ticker_foodbankrecovery",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "BasmatiPaddy_FarmerParchiState",
            134,
            5,
            1.6,
            92.8,
            "FarmerParchiState_FoodBankRecovery_mandi_rate_ticker_Lot084"
        ));
        return rows;
    }

    private static List<FarmerParchiStateControlSpec> loadSettlementStageSpecs() {
        List<FarmerParchiStateControlSpec> rows = new ArrayList<>(22);
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_085",
            "a11y_icon_labels_directharvestbox",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            247,
            1,
            1.75,
            85.0,
            "FarmerParchiState_DirectHarvestBox_a11y_icon_labels_Lot085"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_086",
            "offline_draft_idb_exportphytolane",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            60,
            2,
            1.9,
            96.8,
            "FarmerParchiState_ExportPhytoLane_offline_draft_idb_Lot086"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_087",
            "photo_grade_upload_foodbankrecovery",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            78,
            3,
            2.05,
            94.0,
            "FarmerParchiState_FoodBankRecovery_photo_grade_upload_Lot087"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_088",
            "upi_payout_badge_fpoaggregation",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            106,
            4,
            1.0,
            90.6,
            "FarmerParchiState_FpoAggregation_upi_payout_badge_Lot088"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_089",
            "mandi_rate_ticker_packhouseline",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            149,
            5,
            1.15,
            86.8,
            "FarmerParchiState_PackhouseLine_mandi_rate_ticker_Lot089"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_090",
            "a11y_icon_labels_reefertrunkline",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            202,
            1,
            1.3,
            89.5,
            "FarmerParchiState_ReeferTrunkLine_a11y_icon_labels_Lot090"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_091",
            "offline_draft_idb_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            265,
            2,
            1.45,
            85.0,
            "FarmerParchiState_HyperlocalDarkStore_offline_draft_idb_Lot091"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_092",
            "photo_grade_upload_horecakitchensupply",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            78,
            3,
            1.6,
            96.8,
            "FarmerParchiState_HorecaKitchenSupply_photo_grade_upload_Lot092"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_093",
            "upi_payout_badge_mandispotauction",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            96,
            4,
            1.75,
            94.0,
            "FarmerParchiState_MandiSpotAuction_upi_payout_badge_Lot093"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_094",
            "mandi_rate_ticker_pulpprocessingdiv",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            124,
            5,
            1.9,
            90.6,
            "FarmerParchiState_PulpProcessingDiv_mandi_rate_ticker_Lot094"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_095",
            "a11y_icon_labels_villagecollection",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            110,
            1,
            2.05,
            86.8,
            "FarmerParchiState_VillageCollection_a11y_icon_labels_Lot095"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_096",
            "offline_draft_idb_hydrocoolingbay",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            163,
            2,
            1.0,
            89.5,
            "FarmerParchiState_HydroCoolingBay_offline_draft_idb_Lot096"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_097",
            "photo_grade_upload_controlledatmos",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            226,
            3,
            1.15,
            85.0,
            "FarmerParchiState_ControlledAtmos_photo_grade_upload_Lot097"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_098",
            "upi_payout_badge_citycrossdock",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            39,
            4,
            1.3,
            96.8,
            "FarmerParchiState_CityCrossDock_upi_payout_badge_Lot098"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_099",
            "mandi_rate_ticker_kiranamorningdrop",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            57,
            5,
            1.45,
            94.0,
            "FarmerParchiState_KiranaMorningDrop_mandi_rate_ticker_Lot099"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_100",
            "a11y_icon_labels_directharvestbox",
            "UPI_T1_SETTLE_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            85,
            1,
            1.6,
            90.6,
            "FarmerParchiState_DirectHarvestBox_a11y_icon_labels_Lot100"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_offline_draft_idb_101",
            "offline_draft_idb_exportphytolane",
            "IOT_LORA_POLL_FARMERPARCHISTATE",
            "SpiceCardamom_FarmerParchiState",
            128,
            2,
            1.75,
            86.8,
            "FarmerParchiState_ExportPhytoLane_offline_draft_idb_Lot101"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_photo_grade_upload_102",
            "photo_grade_upload_foodbankrecovery",
            "VRP_MILK_RUN_FARMERPARCHISTATE",
            "CitrusOrchards_FarmerParchiState",
            181,
            3,
            1.9,
            89.5,
            "FarmerParchiState_FoodBankRecovery_photo_grade_upload_Lot102"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_upi_payout_badge_103",
            "upi_payout_badge_fpoaggregation",
            "COA_MRL_ASSAY_FARMERPARCHISTATE",
            "A2DairyColdChain_FarmerParchiState",
            244,
            4,
            2.05,
            85.0,
            "FarmerParchiState_FpoAggregation_upi_payout_badge_Lot103"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_mandi_rate_ticker_104",
            "mandi_rate_ticker_packhouseline",
            "COLD_CHAIN_2_4C_FARMERPARCHISTATE",
            "SolanaceousVeg_FarmerParchiState",
            57,
            5,
            1.0,
            96.8,
            "FarmerParchiState_PackhouseLine_mandi_rate_ticker_Lot104"
        ));
        rows.add(new FarmerParchiStateControlSpec(
            "ac_farmer_parchi_state_a11y_icon_labels_105",
            "a11y_icon_labels_reefertrunkline",
            "FEFO_LOT_LOCK_FARMERPARCHISTATE",
            "DurumWheat_FarmerParchiState",
            75,
            1,
            1.15,
            94.0,
            "FarmerParchiState_ReeferTrunkLine_a11y_icon_labels_Lot105"
        ));
        return rows;
    }

    public double computeFarmerParchiStateOfflineDraftIdbYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FarmerParchiState.offline_draft_idb");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFarmerParchiStatePhotoGradeUploadYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FarmerParchiState.photo_grade_upload");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFarmerParchiStateUpiPayoutBadgeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FarmerParchiState.upi_payout_badge");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFarmerParchiStateMandiRateTickerYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FarmerParchiState.mandi_rate_ticker");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFarmerParchiStateA11yIconLabelsYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FarmerParchiState.a11y_icon_labels");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
