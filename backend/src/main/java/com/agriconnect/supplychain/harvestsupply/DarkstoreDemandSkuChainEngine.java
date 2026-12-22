package com.agriconnect.supplychain.harvestsupply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DarkstoreDemandSkuChainEngine {

    public record DarkstoreDemandSkuControlSpec(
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

    public record DarkstoreDemandSkuComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<DarkstoreDemandSkuControlSpec> exceptionsFound
    ) {}

    private final Map<String, DarkstoreDemandSkuControlSpec> specLedger = new LinkedHashMap<>();

    public DarkstoreDemandSkuChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<DarkstoreDemandSkuControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public DarkstoreDemandSkuComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<DarkstoreDemandSkuControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new DarkstoreDemandSkuComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<DarkstoreDemandSkuControlSpec> loadHarvestStageSpecs() {
        List<DarkstoreDemandSkuControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_001",
            "holy_day_spike_2x_fpoaggregation",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            48,
            2,
            1.15,
            96.4,
            "DarkstoreDemandSku_FpoAggregation_holy_day_spike_2x_Lot001"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_002",
            "monsoon_leafy_drag_packhouseline",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            76,
            3,
            1.3,
            93.0,
            "DarkstoreDemandSku_PackhouseLine_monsoon_leafy_drag_Lot002"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_003",
            "safety_stock_15pct_reefertrunkline",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            119,
            4,
            1.45,
            89.2,
            "DarkstoreDemandSku_ReeferTrunkLine_safety_stock_15pct_Lot003"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_004",
            "stockout_substit_hyperlocaldarkstore",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            172,
            5,
            1.6,
            84.7,
            "DarkstoreDemandSku_HyperlocalDarkStore_stockout_substit_Lot004"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_005",
            "spoilage_feedback_horecakitchensupply",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            235,
            1,
            1.75,
            80.2,
            "DarkstoreDemandSku_HorecaKitchenSupply_spoilage_feedback_Lot005"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_006",
            "holy_day_spike_2x_mandispotauction",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            48,
            2,
            1.9,
            97.0,
            "DarkstoreDemandSku_MandiSpotAuction_holy_day_spike_2x_Lot006"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_007",
            "monsoon_leafy_drag_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            66,
            3,
            2.05,
            96.4,
            "DarkstoreDemandSku_PulpProcessingDiv_monsoon_leafy_drag_Lot007"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_008",
            "safety_stock_15pct_villagecollection",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            94,
            4,
            1.0,
            93.0,
            "DarkstoreDemandSku_VillageCollection_safety_stock_15pct_Lot008"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_009",
            "stockout_substit_hydrocoolingbay",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            137,
            5,
            1.15,
            89.2,
            "DarkstoreDemandSku_HydroCoolingBay_stockout_substit_Lot009"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_010",
            "spoilage_feedback_controlledatmos",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            190,
            1,
            1.3,
            84.7,
            "DarkstoreDemandSku_ControlledAtmos_spoilage_feedback_Lot010"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_011",
            "holy_day_spike_2x_citycrossdock",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            253,
            2,
            1.45,
            80.2,
            "DarkstoreDemandSku_CityCrossDock_holy_day_spike_2x_Lot011"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_012",
            "monsoon_leafy_drag_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            66,
            3,
            1.6,
            97.0,
            "DarkstoreDemandSku_KiranaMorningDrop_monsoon_leafy_drag_Lot012"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_013",
            "safety_stock_15pct_directharvestbox",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            84,
            4,
            1.75,
            96.4,
            "DarkstoreDemandSku_DirectHarvestBox_safety_stock_15pct_Lot013"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_014",
            "stockout_substit_exportphytolane",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            112,
            5,
            1.9,
            93.0,
            "DarkstoreDemandSku_ExportPhytoLane_stockout_substit_Lot014"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_015",
            "spoilage_feedback_foodbankrecovery",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            155,
            1,
            2.05,
            89.2,
            "DarkstoreDemandSku_FoodBankRecovery_spoilage_feedback_Lot015"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_016",
            "holy_day_spike_2x_fpoaggregation",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            208,
            2,
            1.0,
            84.7,
            "DarkstoreDemandSku_FpoAggregation_holy_day_spike_2x_Lot016"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_017",
            "monsoon_leafy_drag_packhouseline",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            271,
            3,
            1.15,
            80.2,
            "DarkstoreDemandSku_PackhouseLine_monsoon_leafy_drag_Lot017"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_018",
            "safety_stock_15pct_reefertrunkline",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            84,
            4,
            1.3,
            97.0,
            "DarkstoreDemandSku_ReeferTrunkLine_safety_stock_15pct_Lot018"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_019",
            "stockout_substit_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            45,
            5,
            1.45,
            96.4,
            "DarkstoreDemandSku_HyperlocalDarkStore_stockout_substit_Lot019"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_020",
            "spoilage_feedback_horecakitchensupply",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            73,
            1,
            1.6,
            93.0,
            "DarkstoreDemandSku_HorecaKitchenSupply_spoilage_feedback_Lot020"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_021",
            "holy_day_spike_2x_mandispotauction",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            116,
            2,
            1.75,
            89.2,
            "DarkstoreDemandSku_MandiSpotAuction_holy_day_spike_2x_Lot021"
        ));
        return rows;
    }

    private static List<DarkstoreDemandSkuControlSpec> loadSortingStageSpecs() {
        List<DarkstoreDemandSkuControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_022",
            "monsoon_leafy_drag_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "TableGrapes_DarkstoreDemandSku",
            229,
            3,
            1.9,
            81.4,
            "DarkstoreDemandSku_HyperlocalDarkStore_monsoon_leafy_drag_Lot022"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_023",
            "safety_stock_15pct_horecakitchensupply",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "HighOilGroundnut_DarkstoreDemandSku",
            42,
            4,
            2.05,
            93.2,
            "DarkstoreDemandSku_HorecaKitchenSupply_safety_stock_15pct_Lot023"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_024",
            "stockout_substit_mandispotauction",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "LeafyGreens_DarkstoreDemandSku",
            60,
            5,
            1.0,
            97.0,
            "DarkstoreDemandSku_MandiSpotAuction_stockout_substit_Lot024"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_025",
            "spoilage_feedback_pulpprocessingdiv",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "BasmatiPaddy_DarkstoreDemandSku",
            88,
            1,
            1.15,
            94.2,
            "DarkstoreDemandSku_PulpProcessingDiv_spoilage_feedback_Lot025"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_026",
            "holy_day_spike_2x_villagecollection",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "ExoticBerries_DarkstoreDemandSku",
            131,
            2,
            1.3,
            90.4,
            "DarkstoreDemandSku_VillageCollection_holy_day_spike_2x_Lot026"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_027",
            "monsoon_leafy_drag_hydrocoolingbay",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "TableGrapes_DarkstoreDemandSku",
            184,
            3,
            1.45,
            85.9,
            "DarkstoreDemandSku_HydroCoolingBay_monsoon_leafy_drag_Lot027"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_028",
            "safety_stock_15pct_controlledatmos",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "HighOilGroundnut_DarkstoreDemandSku",
            247,
            4,
            1.6,
            81.4,
            "DarkstoreDemandSku_ControlledAtmos_safety_stock_15pct_Lot028"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_029",
            "stockout_substit_citycrossdock",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "LeafyGreens_DarkstoreDemandSku",
            60,
            5,
            1.75,
            93.2,
            "DarkstoreDemandSku_CityCrossDock_stockout_substit_Lot029"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_030",
            "spoilage_feedback_kiranamorningdrop",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "BasmatiPaddy_DarkstoreDemandSku",
            78,
            1,
            1.9,
            97.0,
            "DarkstoreDemandSku_KiranaMorningDrop_spoilage_feedback_Lot030"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_031",
            "holy_day_spike_2x_directharvestbox",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "ExoticBerries_DarkstoreDemandSku",
            106,
            2,
            2.05,
            94.2,
            "DarkstoreDemandSku_DirectHarvestBox_holy_day_spike_2x_Lot031"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_032",
            "monsoon_leafy_drag_exportphytolane",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "TableGrapes_DarkstoreDemandSku",
            149,
            3,
            1.0,
            90.4,
            "DarkstoreDemandSku_ExportPhytoLane_monsoon_leafy_drag_Lot032"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_033",
            "safety_stock_15pct_foodbankrecovery",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "HighOilGroundnut_DarkstoreDemandSku",
            202,
            4,
            1.15,
            85.9,
            "DarkstoreDemandSku_FoodBankRecovery_safety_stock_15pct_Lot033"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_034",
            "stockout_substit_fpoaggregation",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "LeafyGreens_DarkstoreDemandSku",
            265,
            5,
            1.3,
            81.4,
            "DarkstoreDemandSku_FpoAggregation_stockout_substit_Lot034"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_035",
            "spoilage_feedback_packhouseline",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "BasmatiPaddy_DarkstoreDemandSku",
            78,
            1,
            1.45,
            93.2,
            "DarkstoreDemandSku_PackhouseLine_spoilage_feedback_Lot035"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_036",
            "holy_day_spike_2x_reefertrunkline",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "ExoticBerries_DarkstoreDemandSku",
            96,
            2,
            1.6,
            97.0,
            "DarkstoreDemandSku_ReeferTrunkLine_holy_day_spike_2x_Lot036"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_037",
            "monsoon_leafy_drag_hyperlocaldarkstore",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "TableGrapes_DarkstoreDemandSku",
            124,
            3,
            1.75,
            94.2,
            "DarkstoreDemandSku_HyperlocalDarkStore_monsoon_leafy_drag_Lot037"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_038",
            "safety_stock_15pct_horecakitchensupply",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "HighOilGroundnut_DarkstoreDemandSku",
            110,
            4,
            1.9,
            90.4,
            "DarkstoreDemandSku_HorecaKitchenSupply_safety_stock_15pct_Lot038"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_039",
            "stockout_substit_mandispotauction",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "LeafyGreens_DarkstoreDemandSku",
            163,
            5,
            2.05,
            85.9,
            "DarkstoreDemandSku_MandiSpotAuction_stockout_substit_Lot039"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_040",
            "spoilage_feedback_pulpprocessingdiv",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "BasmatiPaddy_DarkstoreDemandSku",
            226,
            1,
            1.0,
            81.4,
            "DarkstoreDemandSku_PulpProcessingDiv_spoilage_feedback_Lot040"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_041",
            "holy_day_spike_2x_villagecollection",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "ExoticBerries_DarkstoreDemandSku",
            39,
            2,
            1.15,
            93.2,
            "DarkstoreDemandSku_VillageCollection_holy_day_spike_2x_Lot041"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_042",
            "monsoon_leafy_drag_hydrocoolingbay",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "TableGrapes_DarkstoreDemandSku",
            57,
            3,
            1.3,
            97.0,
            "DarkstoreDemandSku_HydroCoolingBay_monsoon_leafy_drag_Lot042"
        ));
        return rows;
    }

    private static List<DarkstoreDemandSkuControlSpec> loadColdTransitStageSpecs() {
        List<DarkstoreDemandSkuControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_043",
            "safety_stock_15pct_pulpprocessingdiv",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            125,
            4,
            1.45,
            91.6,
            "DarkstoreDemandSku_PulpProcessingDiv_safety_stock_15pct_Lot043"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_044",
            "stockout_substit_villagecollection",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            178,
            5,
            1.6,
            87.1,
            "DarkstoreDemandSku_VillageCollection_stockout_substit_Lot044"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_045",
            "spoilage_feedback_hydrocoolingbay",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            241,
            1,
            1.75,
            82.6,
            "DarkstoreDemandSku_HydroCoolingBay_spoilage_feedback_Lot045"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_046",
            "holy_day_spike_2x_controlledatmos",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            54,
            2,
            1.9,
            94.4,
            "DarkstoreDemandSku_ControlledAtmos_holy_day_spike_2x_Lot046"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_047",
            "monsoon_leafy_drag_citycrossdock",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            72,
            3,
            2.05,
            91.6,
            "DarkstoreDemandSku_CityCrossDock_monsoon_leafy_drag_Lot047"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_048",
            "safety_stock_15pct_kiranamorningdrop",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            100,
            4,
            1.0,
            95.4,
            "DarkstoreDemandSku_KiranaMorningDrop_safety_stock_15pct_Lot048"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_049",
            "stockout_substit_directharvestbox",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            143,
            5,
            1.15,
            91.6,
            "DarkstoreDemandSku_DirectHarvestBox_stockout_substit_Lot049"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_050",
            "spoilage_feedback_exportphytolane",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            196,
            1,
            1.3,
            87.1,
            "DarkstoreDemandSku_ExportPhytoLane_spoilage_feedback_Lot050"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_051",
            "holy_day_spike_2x_foodbankrecovery",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            259,
            2,
            1.45,
            82.6,
            "DarkstoreDemandSku_FoodBankRecovery_holy_day_spike_2x_Lot051"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_052",
            "monsoon_leafy_drag_fpoaggregation",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            72,
            3,
            1.6,
            94.4,
            "DarkstoreDemandSku_FpoAggregation_monsoon_leafy_drag_Lot052"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_053",
            "safety_stock_15pct_packhouseline",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            90,
            4,
            1.75,
            91.6,
            "DarkstoreDemandSku_PackhouseLine_safety_stock_15pct_Lot053"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_054",
            "stockout_substit_reefertrunkline",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            118,
            5,
            1.9,
            95.4,
            "DarkstoreDemandSku_ReeferTrunkLine_stockout_substit_Lot054"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_055",
            "spoilage_feedback_hyperlocaldarkstore",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            161,
            1,
            2.05,
            91.6,
            "DarkstoreDemandSku_HyperlocalDarkStore_spoilage_feedback_Lot055"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_056",
            "holy_day_spike_2x_horecakitchensupply",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            214,
            2,
            1.0,
            87.1,
            "DarkstoreDemandSku_HorecaKitchenSupply_holy_day_spike_2x_Lot056"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_057",
            "monsoon_leafy_drag_mandispotauction",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            220,
            3,
            1.15,
            82.6,
            "DarkstoreDemandSku_MandiSpotAuction_monsoon_leafy_drag_Lot057"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_058",
            "safety_stock_15pct_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            33,
            4,
            1.3,
            94.4,
            "DarkstoreDemandSku_PulpProcessingDiv_safety_stock_15pct_Lot058"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_059",
            "stockout_substit_villagecollection",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            51,
            5,
            1.45,
            91.6,
            "DarkstoreDemandSku_VillageCollection_stockout_substit_Lot059"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_060",
            "spoilage_feedback_hydrocoolingbay",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            79,
            1,
            1.6,
            95.4,
            "DarkstoreDemandSku_HydroCoolingBay_spoilage_feedback_Lot060"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_061",
            "holy_day_spike_2x_controlledatmos",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            122,
            2,
            1.75,
            91.6,
            "DarkstoreDemandSku_ControlledAtmos_holy_day_spike_2x_Lot061"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_062",
            "monsoon_leafy_drag_citycrossdock",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            175,
            3,
            1.9,
            87.1,
            "DarkstoreDemandSku_CityCrossDock_monsoon_leafy_drag_Lot062"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_063",
            "safety_stock_15pct_kiranamorningdrop",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            238,
            4,
            2.05,
            82.6,
            "DarkstoreDemandSku_KiranaMorningDrop_safety_stock_15pct_Lot063"
        ));
        return rows;
    }

    private static List<DarkstoreDemandSkuControlSpec> loadDarkStoreStageSpecs() {
        List<DarkstoreDemandSkuControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_064",
            "stockout_substit_controlledatmos",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "BasmatiPaddy_DarkstoreDemandSku",
            66,
            5,
            1.0,
            92.8,
            "DarkstoreDemandSku_ControlledAtmos_stockout_substit_Lot064"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_065",
            "spoilage_feedback_citycrossdock",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "ExoticBerries_DarkstoreDemandSku",
            94,
            1,
            1.15,
            89.4,
            "DarkstoreDemandSku_CityCrossDock_spoilage_feedback_Lot065"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_066",
            "holy_day_spike_2x_kiranamorningdrop",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "TableGrapes_DarkstoreDemandSku",
            137,
            2,
            1.3,
            92.8,
            "DarkstoreDemandSku_KiranaMorningDrop_holy_day_spike_2x_Lot066"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_067",
            "monsoon_leafy_drag_directharvestbox",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "HighOilGroundnut_DarkstoreDemandSku",
            190,
            3,
            1.45,
            88.3,
            "DarkstoreDemandSku_DirectHarvestBox_monsoon_leafy_drag_Lot067"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_068",
            "safety_stock_15pct_exportphytolane",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "LeafyGreens_DarkstoreDemandSku",
            253,
            4,
            1.6,
            83.8,
            "DarkstoreDemandSku_ExportPhytoLane_safety_stock_15pct_Lot068"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_069",
            "stockout_substit_foodbankrecovery",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "BasmatiPaddy_DarkstoreDemandSku",
            66,
            5,
            1.75,
            95.6,
            "DarkstoreDemandSku_FoodBankRecovery_stockout_substit_Lot069"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_070",
            "spoilage_feedback_fpoaggregation",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "ExoticBerries_DarkstoreDemandSku",
            84,
            1,
            1.9,
            92.8,
            "DarkstoreDemandSku_FpoAggregation_spoilage_feedback_Lot070"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_071",
            "holy_day_spike_2x_packhouseline",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "TableGrapes_DarkstoreDemandSku",
            112,
            2,
            2.05,
            89.4,
            "DarkstoreDemandSku_PackhouseLine_holy_day_spike_2x_Lot071"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_072",
            "monsoon_leafy_drag_reefertrunkline",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "HighOilGroundnut_DarkstoreDemandSku",
            155,
            3,
            1.0,
            92.8,
            "DarkstoreDemandSku_ReeferTrunkLine_monsoon_leafy_drag_Lot072"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_073",
            "safety_stock_15pct_hyperlocaldarkstore",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "LeafyGreens_DarkstoreDemandSku",
            208,
            4,
            1.15,
            88.3,
            "DarkstoreDemandSku_HyperlocalDarkStore_safety_stock_15pct_Lot073"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_074",
            "stockout_substit_horecakitchensupply",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "BasmatiPaddy_DarkstoreDemandSku",
            271,
            5,
            1.3,
            83.8,
            "DarkstoreDemandSku_HorecaKitchenSupply_stockout_substit_Lot074"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_075",
            "spoilage_feedback_mandispotauction",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "ExoticBerries_DarkstoreDemandSku",
            84,
            1,
            1.45,
            95.6,
            "DarkstoreDemandSku_MandiSpotAuction_spoilage_feedback_Lot075"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_076",
            "holy_day_spike_2x_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "TableGrapes_DarkstoreDemandSku",
            45,
            2,
            1.6,
            92.8,
            "DarkstoreDemandSku_PulpProcessingDiv_holy_day_spike_2x_Lot076"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_077",
            "monsoon_leafy_drag_villagecollection",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "HighOilGroundnut_DarkstoreDemandSku",
            73,
            3,
            1.75,
            89.4,
            "DarkstoreDemandSku_VillageCollection_monsoon_leafy_drag_Lot077"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_078",
            "safety_stock_15pct_hydrocoolingbay",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "LeafyGreens_DarkstoreDemandSku",
            116,
            4,
            1.9,
            92.8,
            "DarkstoreDemandSku_HydroCoolingBay_safety_stock_15pct_Lot078"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_079",
            "stockout_substit_controlledatmos",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "BasmatiPaddy_DarkstoreDemandSku",
            169,
            5,
            2.05,
            88.3,
            "DarkstoreDemandSku_ControlledAtmos_stockout_substit_Lot079"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_080",
            "spoilage_feedback_citycrossdock",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "ExoticBerries_DarkstoreDemandSku",
            232,
            1,
            1.0,
            83.8,
            "DarkstoreDemandSku_CityCrossDock_spoilage_feedback_Lot080"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_081",
            "holy_day_spike_2x_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "TableGrapes_DarkstoreDemandSku",
            45,
            2,
            1.15,
            95.6,
            "DarkstoreDemandSku_KiranaMorningDrop_holy_day_spike_2x_Lot081"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_082",
            "monsoon_leafy_drag_directharvestbox",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "HighOilGroundnut_DarkstoreDemandSku",
            63,
            3,
            1.3,
            92.8,
            "DarkstoreDemandSku_DirectHarvestBox_monsoon_leafy_drag_Lot082"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_083",
            "safety_stock_15pct_exportphytolane",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "LeafyGreens_DarkstoreDemandSku",
            91,
            4,
            1.45,
            89.4,
            "DarkstoreDemandSku_ExportPhytoLane_safety_stock_15pct_Lot083"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_084",
            "stockout_substit_foodbankrecovery",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "BasmatiPaddy_DarkstoreDemandSku",
            134,
            5,
            1.6,
            92.8,
            "DarkstoreDemandSku_FoodBankRecovery_stockout_substit_Lot084"
        ));
        return rows;
    }

    private static List<DarkstoreDemandSkuControlSpec> loadSettlementStageSpecs() {
        List<DarkstoreDemandSkuControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_085",
            "spoilage_feedback_directharvestbox",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            247,
            1,
            1.75,
            85.0,
            "DarkstoreDemandSku_DirectHarvestBox_spoilage_feedback_Lot085"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_086",
            "holy_day_spike_2x_exportphytolane",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            60,
            2,
            1.9,
            96.8,
            "DarkstoreDemandSku_ExportPhytoLane_holy_day_spike_2x_Lot086"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_087",
            "monsoon_leafy_drag_foodbankrecovery",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            78,
            3,
            2.05,
            94.0,
            "DarkstoreDemandSku_FoodBankRecovery_monsoon_leafy_drag_Lot087"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_088",
            "safety_stock_15pct_fpoaggregation",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            106,
            4,
            1.0,
            90.6,
            "DarkstoreDemandSku_FpoAggregation_safety_stock_15pct_Lot088"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_089",
            "stockout_substit_packhouseline",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            149,
            5,
            1.15,
            86.8,
            "DarkstoreDemandSku_PackhouseLine_stockout_substit_Lot089"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_090",
            "spoilage_feedback_reefertrunkline",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            202,
            1,
            1.3,
            89.5,
            "DarkstoreDemandSku_ReeferTrunkLine_spoilage_feedback_Lot090"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_091",
            "holy_day_spike_2x_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            265,
            2,
            1.45,
            85.0,
            "DarkstoreDemandSku_HyperlocalDarkStore_holy_day_spike_2x_Lot091"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_092",
            "monsoon_leafy_drag_horecakitchensupply",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            78,
            3,
            1.6,
            96.8,
            "DarkstoreDemandSku_HorecaKitchenSupply_monsoon_leafy_drag_Lot092"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_093",
            "safety_stock_15pct_mandispotauction",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            96,
            4,
            1.75,
            94.0,
            "DarkstoreDemandSku_MandiSpotAuction_safety_stock_15pct_Lot093"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_094",
            "stockout_substit_pulpprocessingdiv",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            124,
            5,
            1.9,
            90.6,
            "DarkstoreDemandSku_PulpProcessingDiv_stockout_substit_Lot094"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_095",
            "spoilage_feedback_villagecollection",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            110,
            1,
            2.05,
            86.8,
            "DarkstoreDemandSku_VillageCollection_spoilage_feedback_Lot095"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_096",
            "holy_day_spike_2x_hydrocoolingbay",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            163,
            2,
            1.0,
            89.5,
            "DarkstoreDemandSku_HydroCoolingBay_holy_day_spike_2x_Lot096"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_097",
            "monsoon_leafy_drag_controlledatmos",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            226,
            3,
            1.15,
            85.0,
            "DarkstoreDemandSku_ControlledAtmos_monsoon_leafy_drag_Lot097"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_098",
            "safety_stock_15pct_citycrossdock",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            39,
            4,
            1.3,
            96.8,
            "DarkstoreDemandSku_CityCrossDock_safety_stock_15pct_Lot098"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_099",
            "stockout_substit_kiranamorningdrop",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            57,
            5,
            1.45,
            94.0,
            "DarkstoreDemandSku_KiranaMorningDrop_stockout_substit_Lot099"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_100",
            "spoilage_feedback_directharvestbox",
            "UPI_T1_SETTLE_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            85,
            1,
            1.6,
            90.6,
            "DarkstoreDemandSku_DirectHarvestBox_spoilage_feedback_Lot100"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_holy_day_spike_2x_101",
            "holy_day_spike_2x_exportphytolane",
            "IOT_LORA_POLL_DARKSTOREDEMANDSKU",
            "SpiceCardamom_DarkstoreDemandSku",
            128,
            2,
            1.75,
            86.8,
            "DarkstoreDemandSku_ExportPhytoLane_holy_day_spike_2x_Lot101"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_monsoon_leafy_drag_102",
            "monsoon_leafy_drag_foodbankrecovery",
            "VRP_MILK_RUN_DARKSTOREDEMANDSKU",
            "CitrusOrchards_DarkstoreDemandSku",
            181,
            3,
            1.9,
            89.5,
            "DarkstoreDemandSku_FoodBankRecovery_monsoon_leafy_drag_Lot102"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_safety_stock_15pct_103",
            "safety_stock_15pct_fpoaggregation",
            "COA_MRL_ASSAY_DARKSTOREDEMANDSKU",
            "A2DairyColdChain_DarkstoreDemandSku",
            244,
            4,
            2.05,
            85.0,
            "DarkstoreDemandSku_FpoAggregation_safety_stock_15pct_Lot103"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_stockout_substit_104",
            "stockout_substit_packhouseline",
            "COLD_CHAIN_2_4C_DARKSTOREDEMANDSKU",
            "SolanaceousVeg_DarkstoreDemandSku",
            57,
            5,
            1.0,
            96.8,
            "DarkstoreDemandSku_PackhouseLine_stockout_substit_Lot104"
        ));
        rows.add(new DarkstoreDemandSkuControlSpec(
            "ac_darkstore_demand_sku_spoilage_feedback_105",
            "spoilage_feedback_reefertrunkline",
            "FEFO_LOT_LOCK_DARKSTOREDEMANDSKU",
            "DurumWheat_DarkstoreDemandSku",
            75,
            1,
            1.15,
            94.0,
            "DarkstoreDemandSku_ReeferTrunkLine_spoilage_feedback_Lot105"
        ));
        return rows;
    }

    public double computeDarkstoreDemandSkuHolyDaySpike2xYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreDemandSku.holy_day_spike_2x");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreDemandSkuMonsoonLeafyDragYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreDemandSku.monsoon_leafy_drag");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreDemandSkuSafetyStock15pctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreDemandSku.safety_stock_15pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreDemandSkuStockoutSubstitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreDemandSku.stockout_substit");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreDemandSkuSpoilageFeedbackYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreDemandSku.spoilage_feedback");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
