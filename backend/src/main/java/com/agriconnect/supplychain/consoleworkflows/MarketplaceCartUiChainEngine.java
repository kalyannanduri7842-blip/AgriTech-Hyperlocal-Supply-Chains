package com.agriconnect.supplychain.consoleworkflows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MarketplaceCartUiChainEngine {

    public record MarketplaceCartUiControlSpec(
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

    public record MarketplaceCartUiComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<MarketplaceCartUiControlSpec> exceptionsFound
    ) {}

    private final Map<String, MarketplaceCartUiControlSpec> specLedger = new LinkedHashMap<>();

    public MarketplaceCartUiChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<MarketplaceCartUiControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public MarketplaceCartUiComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<MarketplaceCartUiControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new MarketplaceCartUiComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<MarketplaceCartUiControlSpec> loadHarvestStageSpecs() {
        List<MarketplaceCartUiControlSpec> rows = new ArrayList<>(22);
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_001",
            "moq_step_spinner_fpoaggregation",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            48,
            2,
            1.15,
            96.4,
            "MarketplaceCartUi_FpoAggregation_moq_step_spinner_Lot001"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_002",
            "slot_cutoff_timer_packhouseline",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            76,
            3,
            1.3,
            93.0,
            "MarketplaceCartUi_PackhouseLine_slot_cutoff_timer_Lot002"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_003",
            "wallet_credit_bar_reefertrunkline",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            119,
            4,
            1.45,
            89.2,
            "MarketplaceCartUi_ReeferTrunkLine_wallet_credit_bar_Lot003"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_004",
            "split_cold_notice_hyperlocaldarkstore",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            172,
            5,
            1.6,
            84.7,
            "MarketplaceCartUi_HyperlocalDarkStore_split_cold_notice_Lot004"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_005",
            "quick_reorder_horecakitchensupply",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            235,
            1,
            1.75,
            80.2,
            "MarketplaceCartUi_HorecaKitchenSupply_quick_reorder_Lot005"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_006",
            "moq_step_spinner_mandispotauction",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            48,
            2,
            1.9,
            97.0,
            "MarketplaceCartUi_MandiSpotAuction_moq_step_spinner_Lot006"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_007",
            "slot_cutoff_timer_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            66,
            3,
            2.05,
            96.4,
            "MarketplaceCartUi_PulpProcessingDiv_slot_cutoff_timer_Lot007"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_008",
            "wallet_credit_bar_villagecollection",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            94,
            4,
            1.0,
            93.0,
            "MarketplaceCartUi_VillageCollection_wallet_credit_bar_Lot008"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_009",
            "split_cold_notice_hydrocoolingbay",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            137,
            5,
            1.15,
            89.2,
            "MarketplaceCartUi_HydroCoolingBay_split_cold_notice_Lot009"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_010",
            "quick_reorder_controlledatmos",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            190,
            1,
            1.3,
            84.7,
            "MarketplaceCartUi_ControlledAtmos_quick_reorder_Lot010"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_011",
            "moq_step_spinner_citycrossdock",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            253,
            2,
            1.45,
            80.2,
            "MarketplaceCartUi_CityCrossDock_moq_step_spinner_Lot011"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_012",
            "slot_cutoff_timer_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            66,
            3,
            1.6,
            97.0,
            "MarketplaceCartUi_KiranaMorningDrop_slot_cutoff_timer_Lot012"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_013",
            "wallet_credit_bar_directharvestbox",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            84,
            4,
            1.75,
            96.4,
            "MarketplaceCartUi_DirectHarvestBox_wallet_credit_bar_Lot013"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_014",
            "split_cold_notice_exportphytolane",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            112,
            5,
            1.9,
            93.0,
            "MarketplaceCartUi_ExportPhytoLane_split_cold_notice_Lot014"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_015",
            "quick_reorder_foodbankrecovery",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            155,
            1,
            2.05,
            89.2,
            "MarketplaceCartUi_FoodBankRecovery_quick_reorder_Lot015"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_016",
            "moq_step_spinner_fpoaggregation",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            208,
            2,
            1.0,
            84.7,
            "MarketplaceCartUi_FpoAggregation_moq_step_spinner_Lot016"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_017",
            "slot_cutoff_timer_packhouseline",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            271,
            3,
            1.15,
            80.2,
            "MarketplaceCartUi_PackhouseLine_slot_cutoff_timer_Lot017"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_018",
            "wallet_credit_bar_reefertrunkline",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            84,
            4,
            1.3,
            97.0,
            "MarketplaceCartUi_ReeferTrunkLine_wallet_credit_bar_Lot018"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_019",
            "split_cold_notice_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            45,
            5,
            1.45,
            96.4,
            "MarketplaceCartUi_HyperlocalDarkStore_split_cold_notice_Lot019"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_020",
            "quick_reorder_horecakitchensupply",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            73,
            1,
            1.6,
            93.0,
            "MarketplaceCartUi_HorecaKitchenSupply_quick_reorder_Lot020"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_021",
            "moq_step_spinner_mandispotauction",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            116,
            2,
            1.75,
            89.2,
            "MarketplaceCartUi_MandiSpotAuction_moq_step_spinner_Lot021"
        ));
        return rows;
    }

    private static List<MarketplaceCartUiControlSpec> loadSortingStageSpecs() {
        List<MarketplaceCartUiControlSpec> rows = new ArrayList<>(22);
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_022",
            "slot_cutoff_timer_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "TableGrapes_MarketplaceCartUi",
            229,
            3,
            1.9,
            81.4,
            "MarketplaceCartUi_HyperlocalDarkStore_slot_cutoff_timer_Lot022"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_023",
            "wallet_credit_bar_horecakitchensupply",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "HighOilGroundnut_MarketplaceCartUi",
            42,
            4,
            2.05,
            93.2,
            "MarketplaceCartUi_HorecaKitchenSupply_wallet_credit_bar_Lot023"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_024",
            "split_cold_notice_mandispotauction",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "LeafyGreens_MarketplaceCartUi",
            60,
            5,
            1.0,
            97.0,
            "MarketplaceCartUi_MandiSpotAuction_split_cold_notice_Lot024"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_025",
            "quick_reorder_pulpprocessingdiv",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "BasmatiPaddy_MarketplaceCartUi",
            88,
            1,
            1.15,
            94.2,
            "MarketplaceCartUi_PulpProcessingDiv_quick_reorder_Lot025"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_026",
            "moq_step_spinner_villagecollection",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "ExoticBerries_MarketplaceCartUi",
            131,
            2,
            1.3,
            90.4,
            "MarketplaceCartUi_VillageCollection_moq_step_spinner_Lot026"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_027",
            "slot_cutoff_timer_hydrocoolingbay",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "TableGrapes_MarketplaceCartUi",
            184,
            3,
            1.45,
            85.9,
            "MarketplaceCartUi_HydroCoolingBay_slot_cutoff_timer_Lot027"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_028",
            "wallet_credit_bar_controlledatmos",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "HighOilGroundnut_MarketplaceCartUi",
            247,
            4,
            1.6,
            81.4,
            "MarketplaceCartUi_ControlledAtmos_wallet_credit_bar_Lot028"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_029",
            "split_cold_notice_citycrossdock",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "LeafyGreens_MarketplaceCartUi",
            60,
            5,
            1.75,
            93.2,
            "MarketplaceCartUi_CityCrossDock_split_cold_notice_Lot029"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_030",
            "quick_reorder_kiranamorningdrop",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "BasmatiPaddy_MarketplaceCartUi",
            78,
            1,
            1.9,
            97.0,
            "MarketplaceCartUi_KiranaMorningDrop_quick_reorder_Lot030"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_031",
            "moq_step_spinner_directharvestbox",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "ExoticBerries_MarketplaceCartUi",
            106,
            2,
            2.05,
            94.2,
            "MarketplaceCartUi_DirectHarvestBox_moq_step_spinner_Lot031"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_032",
            "slot_cutoff_timer_exportphytolane",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "TableGrapes_MarketplaceCartUi",
            149,
            3,
            1.0,
            90.4,
            "MarketplaceCartUi_ExportPhytoLane_slot_cutoff_timer_Lot032"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_033",
            "wallet_credit_bar_foodbankrecovery",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "HighOilGroundnut_MarketplaceCartUi",
            202,
            4,
            1.15,
            85.9,
            "MarketplaceCartUi_FoodBankRecovery_wallet_credit_bar_Lot033"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_034",
            "split_cold_notice_fpoaggregation",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "LeafyGreens_MarketplaceCartUi",
            265,
            5,
            1.3,
            81.4,
            "MarketplaceCartUi_FpoAggregation_split_cold_notice_Lot034"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_035",
            "quick_reorder_packhouseline",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "BasmatiPaddy_MarketplaceCartUi",
            78,
            1,
            1.45,
            93.2,
            "MarketplaceCartUi_PackhouseLine_quick_reorder_Lot035"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_036",
            "moq_step_spinner_reefertrunkline",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "ExoticBerries_MarketplaceCartUi",
            96,
            2,
            1.6,
            97.0,
            "MarketplaceCartUi_ReeferTrunkLine_moq_step_spinner_Lot036"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_037",
            "slot_cutoff_timer_hyperlocaldarkstore",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "TableGrapes_MarketplaceCartUi",
            124,
            3,
            1.75,
            94.2,
            "MarketplaceCartUi_HyperlocalDarkStore_slot_cutoff_timer_Lot037"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_038",
            "wallet_credit_bar_horecakitchensupply",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "HighOilGroundnut_MarketplaceCartUi",
            110,
            4,
            1.9,
            90.4,
            "MarketplaceCartUi_HorecaKitchenSupply_wallet_credit_bar_Lot038"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_039",
            "split_cold_notice_mandispotauction",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "LeafyGreens_MarketplaceCartUi",
            163,
            5,
            2.05,
            85.9,
            "MarketplaceCartUi_MandiSpotAuction_split_cold_notice_Lot039"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_040",
            "quick_reorder_pulpprocessingdiv",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "BasmatiPaddy_MarketplaceCartUi",
            226,
            1,
            1.0,
            81.4,
            "MarketplaceCartUi_PulpProcessingDiv_quick_reorder_Lot040"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_041",
            "moq_step_spinner_villagecollection",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "ExoticBerries_MarketplaceCartUi",
            39,
            2,
            1.15,
            93.2,
            "MarketplaceCartUi_VillageCollection_moq_step_spinner_Lot041"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_042",
            "slot_cutoff_timer_hydrocoolingbay",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "TableGrapes_MarketplaceCartUi",
            57,
            3,
            1.3,
            97.0,
            "MarketplaceCartUi_HydroCoolingBay_slot_cutoff_timer_Lot042"
        ));
        return rows;
    }

    private static List<MarketplaceCartUiControlSpec> loadColdTransitStageSpecs() {
        List<MarketplaceCartUiControlSpec> rows = new ArrayList<>(22);
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_043",
            "wallet_credit_bar_pulpprocessingdiv",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            125,
            4,
            1.45,
            91.6,
            "MarketplaceCartUi_PulpProcessingDiv_wallet_credit_bar_Lot043"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_044",
            "split_cold_notice_villagecollection",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            178,
            5,
            1.6,
            87.1,
            "MarketplaceCartUi_VillageCollection_split_cold_notice_Lot044"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_045",
            "quick_reorder_hydrocoolingbay",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            241,
            1,
            1.75,
            82.6,
            "MarketplaceCartUi_HydroCoolingBay_quick_reorder_Lot045"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_046",
            "moq_step_spinner_controlledatmos",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            54,
            2,
            1.9,
            94.4,
            "MarketplaceCartUi_ControlledAtmos_moq_step_spinner_Lot046"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_047",
            "slot_cutoff_timer_citycrossdock",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            72,
            3,
            2.05,
            91.6,
            "MarketplaceCartUi_CityCrossDock_slot_cutoff_timer_Lot047"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_048",
            "wallet_credit_bar_kiranamorningdrop",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            100,
            4,
            1.0,
            95.4,
            "MarketplaceCartUi_KiranaMorningDrop_wallet_credit_bar_Lot048"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_049",
            "split_cold_notice_directharvestbox",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            143,
            5,
            1.15,
            91.6,
            "MarketplaceCartUi_DirectHarvestBox_split_cold_notice_Lot049"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_050",
            "quick_reorder_exportphytolane",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            196,
            1,
            1.3,
            87.1,
            "MarketplaceCartUi_ExportPhytoLane_quick_reorder_Lot050"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_051",
            "moq_step_spinner_foodbankrecovery",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            259,
            2,
            1.45,
            82.6,
            "MarketplaceCartUi_FoodBankRecovery_moq_step_spinner_Lot051"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_052",
            "slot_cutoff_timer_fpoaggregation",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            72,
            3,
            1.6,
            94.4,
            "MarketplaceCartUi_FpoAggregation_slot_cutoff_timer_Lot052"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_053",
            "wallet_credit_bar_packhouseline",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            90,
            4,
            1.75,
            91.6,
            "MarketplaceCartUi_PackhouseLine_wallet_credit_bar_Lot053"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_054",
            "split_cold_notice_reefertrunkline",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            118,
            5,
            1.9,
            95.4,
            "MarketplaceCartUi_ReeferTrunkLine_split_cold_notice_Lot054"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_055",
            "quick_reorder_hyperlocaldarkstore",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            161,
            1,
            2.05,
            91.6,
            "MarketplaceCartUi_HyperlocalDarkStore_quick_reorder_Lot055"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_056",
            "moq_step_spinner_horecakitchensupply",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            214,
            2,
            1.0,
            87.1,
            "MarketplaceCartUi_HorecaKitchenSupply_moq_step_spinner_Lot056"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_057",
            "slot_cutoff_timer_mandispotauction",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            220,
            3,
            1.15,
            82.6,
            "MarketplaceCartUi_MandiSpotAuction_slot_cutoff_timer_Lot057"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_058",
            "wallet_credit_bar_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            33,
            4,
            1.3,
            94.4,
            "MarketplaceCartUi_PulpProcessingDiv_wallet_credit_bar_Lot058"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_059",
            "split_cold_notice_villagecollection",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            51,
            5,
            1.45,
            91.6,
            "MarketplaceCartUi_VillageCollection_split_cold_notice_Lot059"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_060",
            "quick_reorder_hydrocoolingbay",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            79,
            1,
            1.6,
            95.4,
            "MarketplaceCartUi_HydroCoolingBay_quick_reorder_Lot060"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_061",
            "moq_step_spinner_controlledatmos",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            122,
            2,
            1.75,
            91.6,
            "MarketplaceCartUi_ControlledAtmos_moq_step_spinner_Lot061"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_062",
            "slot_cutoff_timer_citycrossdock",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            175,
            3,
            1.9,
            87.1,
            "MarketplaceCartUi_CityCrossDock_slot_cutoff_timer_Lot062"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_063",
            "wallet_credit_bar_kiranamorningdrop",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            238,
            4,
            2.05,
            82.6,
            "MarketplaceCartUi_KiranaMorningDrop_wallet_credit_bar_Lot063"
        ));
        return rows;
    }

    private static List<MarketplaceCartUiControlSpec> loadDarkStoreStageSpecs() {
        List<MarketplaceCartUiControlSpec> rows = new ArrayList<>(22);
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_064",
            "split_cold_notice_controlledatmos",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "BasmatiPaddy_MarketplaceCartUi",
            66,
            5,
            1.0,
            92.8,
            "MarketplaceCartUi_ControlledAtmos_split_cold_notice_Lot064"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_065",
            "quick_reorder_citycrossdock",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "ExoticBerries_MarketplaceCartUi",
            94,
            1,
            1.15,
            89.4,
            "MarketplaceCartUi_CityCrossDock_quick_reorder_Lot065"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_066",
            "moq_step_spinner_kiranamorningdrop",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "TableGrapes_MarketplaceCartUi",
            137,
            2,
            1.3,
            92.8,
            "MarketplaceCartUi_KiranaMorningDrop_moq_step_spinner_Lot066"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_067",
            "slot_cutoff_timer_directharvestbox",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "HighOilGroundnut_MarketplaceCartUi",
            190,
            3,
            1.45,
            88.3,
            "MarketplaceCartUi_DirectHarvestBox_slot_cutoff_timer_Lot067"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_068",
            "wallet_credit_bar_exportphytolane",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "LeafyGreens_MarketplaceCartUi",
            253,
            4,
            1.6,
            83.8,
            "MarketplaceCartUi_ExportPhytoLane_wallet_credit_bar_Lot068"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_069",
            "split_cold_notice_foodbankrecovery",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "BasmatiPaddy_MarketplaceCartUi",
            66,
            5,
            1.75,
            95.6,
            "MarketplaceCartUi_FoodBankRecovery_split_cold_notice_Lot069"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_070",
            "quick_reorder_fpoaggregation",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "ExoticBerries_MarketplaceCartUi",
            84,
            1,
            1.9,
            92.8,
            "MarketplaceCartUi_FpoAggregation_quick_reorder_Lot070"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_071",
            "moq_step_spinner_packhouseline",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "TableGrapes_MarketplaceCartUi",
            112,
            2,
            2.05,
            89.4,
            "MarketplaceCartUi_PackhouseLine_moq_step_spinner_Lot071"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_072",
            "slot_cutoff_timer_reefertrunkline",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "HighOilGroundnut_MarketplaceCartUi",
            155,
            3,
            1.0,
            92.8,
            "MarketplaceCartUi_ReeferTrunkLine_slot_cutoff_timer_Lot072"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_073",
            "wallet_credit_bar_hyperlocaldarkstore",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "LeafyGreens_MarketplaceCartUi",
            208,
            4,
            1.15,
            88.3,
            "MarketplaceCartUi_HyperlocalDarkStore_wallet_credit_bar_Lot073"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_074",
            "split_cold_notice_horecakitchensupply",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "BasmatiPaddy_MarketplaceCartUi",
            271,
            5,
            1.3,
            83.8,
            "MarketplaceCartUi_HorecaKitchenSupply_split_cold_notice_Lot074"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_075",
            "quick_reorder_mandispotauction",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "ExoticBerries_MarketplaceCartUi",
            84,
            1,
            1.45,
            95.6,
            "MarketplaceCartUi_MandiSpotAuction_quick_reorder_Lot075"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_076",
            "moq_step_spinner_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "TableGrapes_MarketplaceCartUi",
            45,
            2,
            1.6,
            92.8,
            "MarketplaceCartUi_PulpProcessingDiv_moq_step_spinner_Lot076"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_077",
            "slot_cutoff_timer_villagecollection",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "HighOilGroundnut_MarketplaceCartUi",
            73,
            3,
            1.75,
            89.4,
            "MarketplaceCartUi_VillageCollection_slot_cutoff_timer_Lot077"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_078",
            "wallet_credit_bar_hydrocoolingbay",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "LeafyGreens_MarketplaceCartUi",
            116,
            4,
            1.9,
            92.8,
            "MarketplaceCartUi_HydroCoolingBay_wallet_credit_bar_Lot078"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_079",
            "split_cold_notice_controlledatmos",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "BasmatiPaddy_MarketplaceCartUi",
            169,
            5,
            2.05,
            88.3,
            "MarketplaceCartUi_ControlledAtmos_split_cold_notice_Lot079"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_080",
            "quick_reorder_citycrossdock",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "ExoticBerries_MarketplaceCartUi",
            232,
            1,
            1.0,
            83.8,
            "MarketplaceCartUi_CityCrossDock_quick_reorder_Lot080"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_081",
            "moq_step_spinner_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "TableGrapes_MarketplaceCartUi",
            45,
            2,
            1.15,
            95.6,
            "MarketplaceCartUi_KiranaMorningDrop_moq_step_spinner_Lot081"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_082",
            "slot_cutoff_timer_directharvestbox",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "HighOilGroundnut_MarketplaceCartUi",
            63,
            3,
            1.3,
            92.8,
            "MarketplaceCartUi_DirectHarvestBox_slot_cutoff_timer_Lot082"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_083",
            "wallet_credit_bar_exportphytolane",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "LeafyGreens_MarketplaceCartUi",
            91,
            4,
            1.45,
            89.4,
            "MarketplaceCartUi_ExportPhytoLane_wallet_credit_bar_Lot083"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_084",
            "split_cold_notice_foodbankrecovery",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "BasmatiPaddy_MarketplaceCartUi",
            134,
            5,
            1.6,
            92.8,
            "MarketplaceCartUi_FoodBankRecovery_split_cold_notice_Lot084"
        ));
        return rows;
    }

    private static List<MarketplaceCartUiControlSpec> loadSettlementStageSpecs() {
        List<MarketplaceCartUiControlSpec> rows = new ArrayList<>(22);
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_085",
            "quick_reorder_directharvestbox",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            247,
            1,
            1.75,
            85.0,
            "MarketplaceCartUi_DirectHarvestBox_quick_reorder_Lot085"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_086",
            "moq_step_spinner_exportphytolane",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            60,
            2,
            1.9,
            96.8,
            "MarketplaceCartUi_ExportPhytoLane_moq_step_spinner_Lot086"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_087",
            "slot_cutoff_timer_foodbankrecovery",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            78,
            3,
            2.05,
            94.0,
            "MarketplaceCartUi_FoodBankRecovery_slot_cutoff_timer_Lot087"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_088",
            "wallet_credit_bar_fpoaggregation",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            106,
            4,
            1.0,
            90.6,
            "MarketplaceCartUi_FpoAggregation_wallet_credit_bar_Lot088"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_089",
            "split_cold_notice_packhouseline",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            149,
            5,
            1.15,
            86.8,
            "MarketplaceCartUi_PackhouseLine_split_cold_notice_Lot089"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_090",
            "quick_reorder_reefertrunkline",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            202,
            1,
            1.3,
            89.5,
            "MarketplaceCartUi_ReeferTrunkLine_quick_reorder_Lot090"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_091",
            "moq_step_spinner_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            265,
            2,
            1.45,
            85.0,
            "MarketplaceCartUi_HyperlocalDarkStore_moq_step_spinner_Lot091"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_092",
            "slot_cutoff_timer_horecakitchensupply",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            78,
            3,
            1.6,
            96.8,
            "MarketplaceCartUi_HorecaKitchenSupply_slot_cutoff_timer_Lot092"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_093",
            "wallet_credit_bar_mandispotauction",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            96,
            4,
            1.75,
            94.0,
            "MarketplaceCartUi_MandiSpotAuction_wallet_credit_bar_Lot093"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_094",
            "split_cold_notice_pulpprocessingdiv",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            124,
            5,
            1.9,
            90.6,
            "MarketplaceCartUi_PulpProcessingDiv_split_cold_notice_Lot094"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_095",
            "quick_reorder_villagecollection",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            110,
            1,
            2.05,
            86.8,
            "MarketplaceCartUi_VillageCollection_quick_reorder_Lot095"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_096",
            "moq_step_spinner_hydrocoolingbay",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            163,
            2,
            1.0,
            89.5,
            "MarketplaceCartUi_HydroCoolingBay_moq_step_spinner_Lot096"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_097",
            "slot_cutoff_timer_controlledatmos",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            226,
            3,
            1.15,
            85.0,
            "MarketplaceCartUi_ControlledAtmos_slot_cutoff_timer_Lot097"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_098",
            "wallet_credit_bar_citycrossdock",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            39,
            4,
            1.3,
            96.8,
            "MarketplaceCartUi_CityCrossDock_wallet_credit_bar_Lot098"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_099",
            "split_cold_notice_kiranamorningdrop",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            57,
            5,
            1.45,
            94.0,
            "MarketplaceCartUi_KiranaMorningDrop_split_cold_notice_Lot099"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_100",
            "quick_reorder_directharvestbox",
            "UPI_T1_SETTLE_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            85,
            1,
            1.6,
            90.6,
            "MarketplaceCartUi_DirectHarvestBox_quick_reorder_Lot100"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_moq_step_spinner_101",
            "moq_step_spinner_exportphytolane",
            "IOT_LORA_POLL_MARKETPLACECARTUI",
            "SpiceCardamom_MarketplaceCartUi",
            128,
            2,
            1.75,
            86.8,
            "MarketplaceCartUi_ExportPhytoLane_moq_step_spinner_Lot101"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_slot_cutoff_timer_102",
            "slot_cutoff_timer_foodbankrecovery",
            "VRP_MILK_RUN_MARKETPLACECARTUI",
            "CitrusOrchards_MarketplaceCartUi",
            181,
            3,
            1.9,
            89.5,
            "MarketplaceCartUi_FoodBankRecovery_slot_cutoff_timer_Lot102"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_wallet_credit_bar_103",
            "wallet_credit_bar_fpoaggregation",
            "COA_MRL_ASSAY_MARKETPLACECARTUI",
            "A2DairyColdChain_MarketplaceCartUi",
            244,
            4,
            2.05,
            85.0,
            "MarketplaceCartUi_FpoAggregation_wallet_credit_bar_Lot103"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_split_cold_notice_104",
            "split_cold_notice_packhouseline",
            "COLD_CHAIN_2_4C_MARKETPLACECARTUI",
            "SolanaceousVeg_MarketplaceCartUi",
            57,
            5,
            1.0,
            96.8,
            "MarketplaceCartUi_PackhouseLine_split_cold_notice_Lot104"
        ));
        rows.add(new MarketplaceCartUiControlSpec(
            "ac_marketplace_cart_ui_quick_reorder_105",
            "quick_reorder_reefertrunkline",
            "FEFO_LOT_LOCK_MARKETPLACECARTUI",
            "DurumWheat_MarketplaceCartUi",
            75,
            1,
            1.15,
            94.0,
            "MarketplaceCartUi_ReeferTrunkLine_quick_reorder_Lot105"
        ));
        return rows;
    }

    public double computeMarketplaceCartUiMoqStepSpinnerYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MarketplaceCartUi.moq_step_spinner");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMarketplaceCartUiSlotCutoffTimerYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MarketplaceCartUi.slot_cutoff_timer");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMarketplaceCartUiWalletCreditBarYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MarketplaceCartUi.wallet_credit_bar");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMarketplaceCartUiSplitColdNoticeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MarketplaceCartUi.split_cold_notice");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMarketplaceCartUiQuickReorderYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MarketplaceCartUi.quick_reorder");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
