package com.agriconnect.supplychain.b2bcreditledger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SplitMarketplaceTxChainEngine {

    public record SplitMarketplaceTxControlSpec(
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

    public record SplitMarketplaceTxComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<SplitMarketplaceTxControlSpec> exceptionsFound
    ) {}

    private final Map<String, SplitMarketplaceTxControlSpec> specLedger = new LinkedHashMap<>();

    public SplitMarketplaceTxChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<SplitMarketplaceTxControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public SplitMarketplaceTxComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<SplitMarketplaceTxControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new SplitMarketplaceTxComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<SplitMarketplaceTxControlSpec> loadHarvestStageSpecs() {
        List<SplitMarketplaceTxControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_001",
            "farmer_pool_share_fpoaggregation",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            48,
            2,
            1.15,
            96.4,
            "SplitMarketplaceTx_FpoAggregation_farmer_pool_share_Lot001"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_002",
            "transporter_leg_packhouseline",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            76,
            3,
            1.3,
            93.0,
            "SplitMarketplaceTx_PackhouseLine_transporter_leg_Lot002"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_003",
            "hub_sorting_fee_reefertrunkline",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            119,
            4,
            1.45,
            89.2,
            "SplitMarketplaceTx_ReeferTrunkLine_hub_sorting_fee_Lot003"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_004",
            "platform_margin_hyperlocaldarkstore",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            172,
            5,
            1.6,
            84.7,
            "SplitMarketplaceTx_HyperlocalDarkStore_platform_margin_Lot004"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_005",
            "gst_commission_horecakitchensupply",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            235,
            1,
            1.75,
            80.2,
            "SplitMarketplaceTx_HorecaKitchenSupply_gst_commission_Lot005"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_006",
            "farmer_pool_share_mandispotauction",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            48,
            2,
            1.9,
            97.0,
            "SplitMarketplaceTx_MandiSpotAuction_farmer_pool_share_Lot006"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_007",
            "transporter_leg_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            66,
            3,
            2.05,
            96.4,
            "SplitMarketplaceTx_PulpProcessingDiv_transporter_leg_Lot007"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_008",
            "hub_sorting_fee_villagecollection",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            94,
            4,
            1.0,
            93.0,
            "SplitMarketplaceTx_VillageCollection_hub_sorting_fee_Lot008"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_009",
            "platform_margin_hydrocoolingbay",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            137,
            5,
            1.15,
            89.2,
            "SplitMarketplaceTx_HydroCoolingBay_platform_margin_Lot009"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_010",
            "gst_commission_controlledatmos",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            190,
            1,
            1.3,
            84.7,
            "SplitMarketplaceTx_ControlledAtmos_gst_commission_Lot010"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_011",
            "farmer_pool_share_citycrossdock",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            253,
            2,
            1.45,
            80.2,
            "SplitMarketplaceTx_CityCrossDock_farmer_pool_share_Lot011"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_012",
            "transporter_leg_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            66,
            3,
            1.6,
            97.0,
            "SplitMarketplaceTx_KiranaMorningDrop_transporter_leg_Lot012"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_013",
            "hub_sorting_fee_directharvestbox",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            84,
            4,
            1.75,
            96.4,
            "SplitMarketplaceTx_DirectHarvestBox_hub_sorting_fee_Lot013"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_014",
            "platform_margin_exportphytolane",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            112,
            5,
            1.9,
            93.0,
            "SplitMarketplaceTx_ExportPhytoLane_platform_margin_Lot014"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_015",
            "gst_commission_foodbankrecovery",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            155,
            1,
            2.05,
            89.2,
            "SplitMarketplaceTx_FoodBankRecovery_gst_commission_Lot015"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_016",
            "farmer_pool_share_fpoaggregation",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            208,
            2,
            1.0,
            84.7,
            "SplitMarketplaceTx_FpoAggregation_farmer_pool_share_Lot016"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_017",
            "transporter_leg_packhouseline",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            271,
            3,
            1.15,
            80.2,
            "SplitMarketplaceTx_PackhouseLine_transporter_leg_Lot017"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_018",
            "hub_sorting_fee_reefertrunkline",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            84,
            4,
            1.3,
            97.0,
            "SplitMarketplaceTx_ReeferTrunkLine_hub_sorting_fee_Lot018"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_019",
            "platform_margin_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            45,
            5,
            1.45,
            96.4,
            "SplitMarketplaceTx_HyperlocalDarkStore_platform_margin_Lot019"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_020",
            "gst_commission_horecakitchensupply",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            73,
            1,
            1.6,
            93.0,
            "SplitMarketplaceTx_HorecaKitchenSupply_gst_commission_Lot020"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_021",
            "farmer_pool_share_mandispotauction",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            116,
            2,
            1.75,
            89.2,
            "SplitMarketplaceTx_MandiSpotAuction_farmer_pool_share_Lot021"
        ));
        return rows;
    }

    private static List<SplitMarketplaceTxControlSpec> loadSortingStageSpecs() {
        List<SplitMarketplaceTxControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_022",
            "transporter_leg_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "TableGrapes_SplitMarketplaceTx",
            229,
            3,
            1.9,
            81.4,
            "SplitMarketplaceTx_HyperlocalDarkStore_transporter_leg_Lot022"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_023",
            "hub_sorting_fee_horecakitchensupply",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "HighOilGroundnut_SplitMarketplaceTx",
            42,
            4,
            2.05,
            93.2,
            "SplitMarketplaceTx_HorecaKitchenSupply_hub_sorting_fee_Lot023"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_024",
            "platform_margin_mandispotauction",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "LeafyGreens_SplitMarketplaceTx",
            60,
            5,
            1.0,
            97.0,
            "SplitMarketplaceTx_MandiSpotAuction_platform_margin_Lot024"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_025",
            "gst_commission_pulpprocessingdiv",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "BasmatiPaddy_SplitMarketplaceTx",
            88,
            1,
            1.15,
            94.2,
            "SplitMarketplaceTx_PulpProcessingDiv_gst_commission_Lot025"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_026",
            "farmer_pool_share_villagecollection",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "ExoticBerries_SplitMarketplaceTx",
            131,
            2,
            1.3,
            90.4,
            "SplitMarketplaceTx_VillageCollection_farmer_pool_share_Lot026"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_027",
            "transporter_leg_hydrocoolingbay",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "TableGrapes_SplitMarketplaceTx",
            184,
            3,
            1.45,
            85.9,
            "SplitMarketplaceTx_HydroCoolingBay_transporter_leg_Lot027"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_028",
            "hub_sorting_fee_controlledatmos",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "HighOilGroundnut_SplitMarketplaceTx",
            247,
            4,
            1.6,
            81.4,
            "SplitMarketplaceTx_ControlledAtmos_hub_sorting_fee_Lot028"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_029",
            "platform_margin_citycrossdock",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "LeafyGreens_SplitMarketplaceTx",
            60,
            5,
            1.75,
            93.2,
            "SplitMarketplaceTx_CityCrossDock_platform_margin_Lot029"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_030",
            "gst_commission_kiranamorningdrop",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "BasmatiPaddy_SplitMarketplaceTx",
            78,
            1,
            1.9,
            97.0,
            "SplitMarketplaceTx_KiranaMorningDrop_gst_commission_Lot030"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_031",
            "farmer_pool_share_directharvestbox",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "ExoticBerries_SplitMarketplaceTx",
            106,
            2,
            2.05,
            94.2,
            "SplitMarketplaceTx_DirectHarvestBox_farmer_pool_share_Lot031"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_032",
            "transporter_leg_exportphytolane",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "TableGrapes_SplitMarketplaceTx",
            149,
            3,
            1.0,
            90.4,
            "SplitMarketplaceTx_ExportPhytoLane_transporter_leg_Lot032"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_033",
            "hub_sorting_fee_foodbankrecovery",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "HighOilGroundnut_SplitMarketplaceTx",
            202,
            4,
            1.15,
            85.9,
            "SplitMarketplaceTx_FoodBankRecovery_hub_sorting_fee_Lot033"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_034",
            "platform_margin_fpoaggregation",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "LeafyGreens_SplitMarketplaceTx",
            265,
            5,
            1.3,
            81.4,
            "SplitMarketplaceTx_FpoAggregation_platform_margin_Lot034"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_035",
            "gst_commission_packhouseline",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "BasmatiPaddy_SplitMarketplaceTx",
            78,
            1,
            1.45,
            93.2,
            "SplitMarketplaceTx_PackhouseLine_gst_commission_Lot035"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_036",
            "farmer_pool_share_reefertrunkline",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "ExoticBerries_SplitMarketplaceTx",
            96,
            2,
            1.6,
            97.0,
            "SplitMarketplaceTx_ReeferTrunkLine_farmer_pool_share_Lot036"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_037",
            "transporter_leg_hyperlocaldarkstore",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "TableGrapes_SplitMarketplaceTx",
            124,
            3,
            1.75,
            94.2,
            "SplitMarketplaceTx_HyperlocalDarkStore_transporter_leg_Lot037"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_038",
            "hub_sorting_fee_horecakitchensupply",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "HighOilGroundnut_SplitMarketplaceTx",
            110,
            4,
            1.9,
            90.4,
            "SplitMarketplaceTx_HorecaKitchenSupply_hub_sorting_fee_Lot038"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_039",
            "platform_margin_mandispotauction",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "LeafyGreens_SplitMarketplaceTx",
            163,
            5,
            2.05,
            85.9,
            "SplitMarketplaceTx_MandiSpotAuction_platform_margin_Lot039"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_040",
            "gst_commission_pulpprocessingdiv",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "BasmatiPaddy_SplitMarketplaceTx",
            226,
            1,
            1.0,
            81.4,
            "SplitMarketplaceTx_PulpProcessingDiv_gst_commission_Lot040"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_041",
            "farmer_pool_share_villagecollection",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "ExoticBerries_SplitMarketplaceTx",
            39,
            2,
            1.15,
            93.2,
            "SplitMarketplaceTx_VillageCollection_farmer_pool_share_Lot041"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_042",
            "transporter_leg_hydrocoolingbay",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "TableGrapes_SplitMarketplaceTx",
            57,
            3,
            1.3,
            97.0,
            "SplitMarketplaceTx_HydroCoolingBay_transporter_leg_Lot042"
        ));
        return rows;
    }

    private static List<SplitMarketplaceTxControlSpec> loadColdTransitStageSpecs() {
        List<SplitMarketplaceTxControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_043",
            "hub_sorting_fee_pulpprocessingdiv",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            125,
            4,
            1.45,
            91.6,
            "SplitMarketplaceTx_PulpProcessingDiv_hub_sorting_fee_Lot043"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_044",
            "platform_margin_villagecollection",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            178,
            5,
            1.6,
            87.1,
            "SplitMarketplaceTx_VillageCollection_platform_margin_Lot044"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_045",
            "gst_commission_hydrocoolingbay",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            241,
            1,
            1.75,
            82.6,
            "SplitMarketplaceTx_HydroCoolingBay_gst_commission_Lot045"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_046",
            "farmer_pool_share_controlledatmos",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            54,
            2,
            1.9,
            94.4,
            "SplitMarketplaceTx_ControlledAtmos_farmer_pool_share_Lot046"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_047",
            "transporter_leg_citycrossdock",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            72,
            3,
            2.05,
            91.6,
            "SplitMarketplaceTx_CityCrossDock_transporter_leg_Lot047"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_048",
            "hub_sorting_fee_kiranamorningdrop",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            100,
            4,
            1.0,
            95.4,
            "SplitMarketplaceTx_KiranaMorningDrop_hub_sorting_fee_Lot048"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_049",
            "platform_margin_directharvestbox",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            143,
            5,
            1.15,
            91.6,
            "SplitMarketplaceTx_DirectHarvestBox_platform_margin_Lot049"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_050",
            "gst_commission_exportphytolane",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            196,
            1,
            1.3,
            87.1,
            "SplitMarketplaceTx_ExportPhytoLane_gst_commission_Lot050"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_051",
            "farmer_pool_share_foodbankrecovery",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            259,
            2,
            1.45,
            82.6,
            "SplitMarketplaceTx_FoodBankRecovery_farmer_pool_share_Lot051"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_052",
            "transporter_leg_fpoaggregation",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            72,
            3,
            1.6,
            94.4,
            "SplitMarketplaceTx_FpoAggregation_transporter_leg_Lot052"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_053",
            "hub_sorting_fee_packhouseline",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            90,
            4,
            1.75,
            91.6,
            "SplitMarketplaceTx_PackhouseLine_hub_sorting_fee_Lot053"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_054",
            "platform_margin_reefertrunkline",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            118,
            5,
            1.9,
            95.4,
            "SplitMarketplaceTx_ReeferTrunkLine_platform_margin_Lot054"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_055",
            "gst_commission_hyperlocaldarkstore",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            161,
            1,
            2.05,
            91.6,
            "SplitMarketplaceTx_HyperlocalDarkStore_gst_commission_Lot055"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_056",
            "farmer_pool_share_horecakitchensupply",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            214,
            2,
            1.0,
            87.1,
            "SplitMarketplaceTx_HorecaKitchenSupply_farmer_pool_share_Lot056"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_057",
            "transporter_leg_mandispotauction",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            220,
            3,
            1.15,
            82.6,
            "SplitMarketplaceTx_MandiSpotAuction_transporter_leg_Lot057"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_058",
            "hub_sorting_fee_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            33,
            4,
            1.3,
            94.4,
            "SplitMarketplaceTx_PulpProcessingDiv_hub_sorting_fee_Lot058"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_059",
            "platform_margin_villagecollection",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            51,
            5,
            1.45,
            91.6,
            "SplitMarketplaceTx_VillageCollection_platform_margin_Lot059"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_060",
            "gst_commission_hydrocoolingbay",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            79,
            1,
            1.6,
            95.4,
            "SplitMarketplaceTx_HydroCoolingBay_gst_commission_Lot060"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_061",
            "farmer_pool_share_controlledatmos",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            122,
            2,
            1.75,
            91.6,
            "SplitMarketplaceTx_ControlledAtmos_farmer_pool_share_Lot061"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_062",
            "transporter_leg_citycrossdock",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            175,
            3,
            1.9,
            87.1,
            "SplitMarketplaceTx_CityCrossDock_transporter_leg_Lot062"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_063",
            "hub_sorting_fee_kiranamorningdrop",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            238,
            4,
            2.05,
            82.6,
            "SplitMarketplaceTx_KiranaMorningDrop_hub_sorting_fee_Lot063"
        ));
        return rows;
    }

    private static List<SplitMarketplaceTxControlSpec> loadDarkStoreStageSpecs() {
        List<SplitMarketplaceTxControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_064",
            "platform_margin_controlledatmos",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "BasmatiPaddy_SplitMarketplaceTx",
            66,
            5,
            1.0,
            92.8,
            "SplitMarketplaceTx_ControlledAtmos_platform_margin_Lot064"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_065",
            "gst_commission_citycrossdock",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "ExoticBerries_SplitMarketplaceTx",
            94,
            1,
            1.15,
            89.4,
            "SplitMarketplaceTx_CityCrossDock_gst_commission_Lot065"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_066",
            "farmer_pool_share_kiranamorningdrop",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "TableGrapes_SplitMarketplaceTx",
            137,
            2,
            1.3,
            92.8,
            "SplitMarketplaceTx_KiranaMorningDrop_farmer_pool_share_Lot066"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_067",
            "transporter_leg_directharvestbox",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "HighOilGroundnut_SplitMarketplaceTx",
            190,
            3,
            1.45,
            88.3,
            "SplitMarketplaceTx_DirectHarvestBox_transporter_leg_Lot067"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_068",
            "hub_sorting_fee_exportphytolane",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "LeafyGreens_SplitMarketplaceTx",
            253,
            4,
            1.6,
            83.8,
            "SplitMarketplaceTx_ExportPhytoLane_hub_sorting_fee_Lot068"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_069",
            "platform_margin_foodbankrecovery",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "BasmatiPaddy_SplitMarketplaceTx",
            66,
            5,
            1.75,
            95.6,
            "SplitMarketplaceTx_FoodBankRecovery_platform_margin_Lot069"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_070",
            "gst_commission_fpoaggregation",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "ExoticBerries_SplitMarketplaceTx",
            84,
            1,
            1.9,
            92.8,
            "SplitMarketplaceTx_FpoAggregation_gst_commission_Lot070"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_071",
            "farmer_pool_share_packhouseline",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "TableGrapes_SplitMarketplaceTx",
            112,
            2,
            2.05,
            89.4,
            "SplitMarketplaceTx_PackhouseLine_farmer_pool_share_Lot071"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_072",
            "transporter_leg_reefertrunkline",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "HighOilGroundnut_SplitMarketplaceTx",
            155,
            3,
            1.0,
            92.8,
            "SplitMarketplaceTx_ReeferTrunkLine_transporter_leg_Lot072"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_073",
            "hub_sorting_fee_hyperlocaldarkstore",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "LeafyGreens_SplitMarketplaceTx",
            208,
            4,
            1.15,
            88.3,
            "SplitMarketplaceTx_HyperlocalDarkStore_hub_sorting_fee_Lot073"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_074",
            "platform_margin_horecakitchensupply",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "BasmatiPaddy_SplitMarketplaceTx",
            271,
            5,
            1.3,
            83.8,
            "SplitMarketplaceTx_HorecaKitchenSupply_platform_margin_Lot074"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_075",
            "gst_commission_mandispotauction",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "ExoticBerries_SplitMarketplaceTx",
            84,
            1,
            1.45,
            95.6,
            "SplitMarketplaceTx_MandiSpotAuction_gst_commission_Lot075"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_076",
            "farmer_pool_share_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "TableGrapes_SplitMarketplaceTx",
            45,
            2,
            1.6,
            92.8,
            "SplitMarketplaceTx_PulpProcessingDiv_farmer_pool_share_Lot076"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_077",
            "transporter_leg_villagecollection",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "HighOilGroundnut_SplitMarketplaceTx",
            73,
            3,
            1.75,
            89.4,
            "SplitMarketplaceTx_VillageCollection_transporter_leg_Lot077"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_078",
            "hub_sorting_fee_hydrocoolingbay",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "LeafyGreens_SplitMarketplaceTx",
            116,
            4,
            1.9,
            92.8,
            "SplitMarketplaceTx_HydroCoolingBay_hub_sorting_fee_Lot078"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_079",
            "platform_margin_controlledatmos",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "BasmatiPaddy_SplitMarketplaceTx",
            169,
            5,
            2.05,
            88.3,
            "SplitMarketplaceTx_ControlledAtmos_platform_margin_Lot079"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_080",
            "gst_commission_citycrossdock",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "ExoticBerries_SplitMarketplaceTx",
            232,
            1,
            1.0,
            83.8,
            "SplitMarketplaceTx_CityCrossDock_gst_commission_Lot080"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_081",
            "farmer_pool_share_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "TableGrapes_SplitMarketplaceTx",
            45,
            2,
            1.15,
            95.6,
            "SplitMarketplaceTx_KiranaMorningDrop_farmer_pool_share_Lot081"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_082",
            "transporter_leg_directharvestbox",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "HighOilGroundnut_SplitMarketplaceTx",
            63,
            3,
            1.3,
            92.8,
            "SplitMarketplaceTx_DirectHarvestBox_transporter_leg_Lot082"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_083",
            "hub_sorting_fee_exportphytolane",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "LeafyGreens_SplitMarketplaceTx",
            91,
            4,
            1.45,
            89.4,
            "SplitMarketplaceTx_ExportPhytoLane_hub_sorting_fee_Lot083"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_084",
            "platform_margin_foodbankrecovery",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "BasmatiPaddy_SplitMarketplaceTx",
            134,
            5,
            1.6,
            92.8,
            "SplitMarketplaceTx_FoodBankRecovery_platform_margin_Lot084"
        ));
        return rows;
    }

    private static List<SplitMarketplaceTxControlSpec> loadSettlementStageSpecs() {
        List<SplitMarketplaceTxControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_085",
            "gst_commission_directharvestbox",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            247,
            1,
            1.75,
            85.0,
            "SplitMarketplaceTx_DirectHarvestBox_gst_commission_Lot085"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_086",
            "farmer_pool_share_exportphytolane",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            60,
            2,
            1.9,
            96.8,
            "SplitMarketplaceTx_ExportPhytoLane_farmer_pool_share_Lot086"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_087",
            "transporter_leg_foodbankrecovery",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            78,
            3,
            2.05,
            94.0,
            "SplitMarketplaceTx_FoodBankRecovery_transporter_leg_Lot087"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_088",
            "hub_sorting_fee_fpoaggregation",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            106,
            4,
            1.0,
            90.6,
            "SplitMarketplaceTx_FpoAggregation_hub_sorting_fee_Lot088"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_089",
            "platform_margin_packhouseline",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            149,
            5,
            1.15,
            86.8,
            "SplitMarketplaceTx_PackhouseLine_platform_margin_Lot089"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_090",
            "gst_commission_reefertrunkline",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            202,
            1,
            1.3,
            89.5,
            "SplitMarketplaceTx_ReeferTrunkLine_gst_commission_Lot090"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_091",
            "farmer_pool_share_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            265,
            2,
            1.45,
            85.0,
            "SplitMarketplaceTx_HyperlocalDarkStore_farmer_pool_share_Lot091"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_092",
            "transporter_leg_horecakitchensupply",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            78,
            3,
            1.6,
            96.8,
            "SplitMarketplaceTx_HorecaKitchenSupply_transporter_leg_Lot092"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_093",
            "hub_sorting_fee_mandispotauction",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            96,
            4,
            1.75,
            94.0,
            "SplitMarketplaceTx_MandiSpotAuction_hub_sorting_fee_Lot093"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_094",
            "platform_margin_pulpprocessingdiv",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            124,
            5,
            1.9,
            90.6,
            "SplitMarketplaceTx_PulpProcessingDiv_platform_margin_Lot094"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_095",
            "gst_commission_villagecollection",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            110,
            1,
            2.05,
            86.8,
            "SplitMarketplaceTx_VillageCollection_gst_commission_Lot095"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_096",
            "farmer_pool_share_hydrocoolingbay",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            163,
            2,
            1.0,
            89.5,
            "SplitMarketplaceTx_HydroCoolingBay_farmer_pool_share_Lot096"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_097",
            "transporter_leg_controlledatmos",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            226,
            3,
            1.15,
            85.0,
            "SplitMarketplaceTx_ControlledAtmos_transporter_leg_Lot097"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_098",
            "hub_sorting_fee_citycrossdock",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            39,
            4,
            1.3,
            96.8,
            "SplitMarketplaceTx_CityCrossDock_hub_sorting_fee_Lot098"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_099",
            "platform_margin_kiranamorningdrop",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            57,
            5,
            1.45,
            94.0,
            "SplitMarketplaceTx_KiranaMorningDrop_platform_margin_Lot099"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_100",
            "gst_commission_directharvestbox",
            "UPI_T1_SETTLE_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            85,
            1,
            1.6,
            90.6,
            "SplitMarketplaceTx_DirectHarvestBox_gst_commission_Lot100"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_farmer_pool_share_101",
            "farmer_pool_share_exportphytolane",
            "IOT_LORA_POLL_SPLITMARKETPLACETX",
            "SpiceCardamom_SplitMarketplaceTx",
            128,
            2,
            1.75,
            86.8,
            "SplitMarketplaceTx_ExportPhytoLane_farmer_pool_share_Lot101"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_transporter_leg_102",
            "transporter_leg_foodbankrecovery",
            "VRP_MILK_RUN_SPLITMARKETPLACETX",
            "CitrusOrchards_SplitMarketplaceTx",
            181,
            3,
            1.9,
            89.5,
            "SplitMarketplaceTx_FoodBankRecovery_transporter_leg_Lot102"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_hub_sorting_fee_103",
            "hub_sorting_fee_fpoaggregation",
            "COA_MRL_ASSAY_SPLITMARKETPLACETX",
            "A2DairyColdChain_SplitMarketplaceTx",
            244,
            4,
            2.05,
            85.0,
            "SplitMarketplaceTx_FpoAggregation_hub_sorting_fee_Lot103"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_platform_margin_104",
            "platform_margin_packhouseline",
            "COLD_CHAIN_2_4C_SPLITMARKETPLACETX",
            "SolanaceousVeg_SplitMarketplaceTx",
            57,
            5,
            1.0,
            96.8,
            "SplitMarketplaceTx_PackhouseLine_platform_margin_Lot104"
        ));
        rows.add(new SplitMarketplaceTxControlSpec(
            "ac_split_marketplace_tx_gst_commission_105",
            "gst_commission_reefertrunkline",
            "FEFO_LOT_LOCK_SPLITMARKETPLACETX",
            "DurumWheat_SplitMarketplaceTx",
            75,
            1,
            1.15,
            94.0,
            "SplitMarketplaceTx_ReeferTrunkLine_gst_commission_Lot105"
        ));
        return rows;
    }

    public double computeSplitMarketplaceTxFarmerPoolShareYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitMarketplaceTx.farmer_pool_share");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitMarketplaceTxTransporterLegYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitMarketplaceTx.transporter_leg");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitMarketplaceTxHubSortingFeeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitMarketplaceTx.hub_sorting_fee");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitMarketplaceTxPlatformMarginYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitMarketplaceTx.platform_margin");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitMarketplaceTxGstCommissionYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitMarketplaceTx.gst_commission");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
