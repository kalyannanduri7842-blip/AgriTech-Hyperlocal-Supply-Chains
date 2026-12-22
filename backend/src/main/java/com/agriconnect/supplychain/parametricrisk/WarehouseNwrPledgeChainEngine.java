package com.agriconnect.supplychain.parametricrisk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class WarehouseNwrPledgeChainEngine {

    public record WarehouseNwrPledgeControlSpec(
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

    public record WarehouseNwrPledgeComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<WarehouseNwrPledgeControlSpec> exceptionsFound
    ) {}

    private final Map<String, WarehouseNwrPledgeControlSpec> specLedger = new LinkedHashMap<>();

    public WarehouseNwrPledgeChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<WarehouseNwrPledgeControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public WarehouseNwrPledgeComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<WarehouseNwrPledgeControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new WarehouseNwrPledgeComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<WarehouseNwrPledgeControlSpec> loadHarvestStageSpecs() {
        List<WarehouseNwrPledgeControlSpec> rows = new ArrayList<>(22);
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_001",
            "ewr_70pct_ltv_fpoaggregation",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            48,
            2,
            1.15,
            96.4,
            "WarehouseNwrPledge_FpoAggregation_ewr_70pct_ltv_Lot001"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_002",
            "margin_call_price_packhouseline",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            76,
            3,
            1.3,
            93.0,
            "WarehouseNwrPledge_PackhouseLine_margin_call_price_Lot002"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_003",
            "fumigation_cert_ok_reefertrunkline",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            119,
            4,
            1.45,
            89.2,
            "WarehouseNwrPledge_ReeferTrunkLine_fumigation_cert_ok_Lot003"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_004",
            "moisture_below_13_hyperlocaldarkstore",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            172,
            5,
            1.6,
            84.7,
            "WarehouseNwrPledge_HyperlocalDarkStore_moisture_below_13_Lot004"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_005",
            "lien_release_sync_horecakitchensupply",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            235,
            1,
            1.75,
            80.2,
            "WarehouseNwrPledge_HorecaKitchenSupply_lien_release_sync_Lot005"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_006",
            "ewr_70pct_ltv_mandispotauction",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            48,
            2,
            1.9,
            97.0,
            "WarehouseNwrPledge_MandiSpotAuction_ewr_70pct_ltv_Lot006"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_007",
            "margin_call_price_pulpprocessingdiv",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            66,
            3,
            2.05,
            96.4,
            "WarehouseNwrPledge_PulpProcessingDiv_margin_call_price_Lot007"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_008",
            "fumigation_cert_ok_villagecollection",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            94,
            4,
            1.0,
            93.0,
            "WarehouseNwrPledge_VillageCollection_fumigation_cert_ok_Lot008"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_009",
            "moisture_below_13_hydrocoolingbay",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            137,
            5,
            1.15,
            89.2,
            "WarehouseNwrPledge_HydroCoolingBay_moisture_below_13_Lot009"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_010",
            "lien_release_sync_controlledatmos",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            190,
            1,
            1.3,
            84.7,
            "WarehouseNwrPledge_ControlledAtmos_lien_release_sync_Lot010"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_011",
            "ewr_70pct_ltv_citycrossdock",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            253,
            2,
            1.45,
            80.2,
            "WarehouseNwrPledge_CityCrossDock_ewr_70pct_ltv_Lot011"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_012",
            "margin_call_price_kiranamorningdrop",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            66,
            3,
            1.6,
            97.0,
            "WarehouseNwrPledge_KiranaMorningDrop_margin_call_price_Lot012"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_013",
            "fumigation_cert_ok_directharvestbox",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            84,
            4,
            1.75,
            96.4,
            "WarehouseNwrPledge_DirectHarvestBox_fumigation_cert_ok_Lot013"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_014",
            "moisture_below_13_exportphytolane",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            112,
            5,
            1.9,
            93.0,
            "WarehouseNwrPledge_ExportPhytoLane_moisture_below_13_Lot014"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_015",
            "lien_release_sync_foodbankrecovery",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            155,
            1,
            2.05,
            89.2,
            "WarehouseNwrPledge_FoodBankRecovery_lien_release_sync_Lot015"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_016",
            "ewr_70pct_ltv_fpoaggregation",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            208,
            2,
            1.0,
            84.7,
            "WarehouseNwrPledge_FpoAggregation_ewr_70pct_ltv_Lot016"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_017",
            "margin_call_price_packhouseline",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            271,
            3,
            1.15,
            80.2,
            "WarehouseNwrPledge_PackhouseLine_margin_call_price_Lot017"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_018",
            "fumigation_cert_ok_reefertrunkline",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            84,
            4,
            1.3,
            97.0,
            "WarehouseNwrPledge_ReeferTrunkLine_fumigation_cert_ok_Lot018"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_019",
            "moisture_below_13_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            45,
            5,
            1.45,
            96.4,
            "WarehouseNwrPledge_HyperlocalDarkStore_moisture_below_13_Lot019"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_020",
            "lien_release_sync_horecakitchensupply",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            73,
            1,
            1.6,
            93.0,
            "WarehouseNwrPledge_HorecaKitchenSupply_lien_release_sync_Lot020"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_021",
            "ewr_70pct_ltv_mandispotauction",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            116,
            2,
            1.75,
            89.2,
            "WarehouseNwrPledge_MandiSpotAuction_ewr_70pct_ltv_Lot021"
        ));
        return rows;
    }

    private static List<WarehouseNwrPledgeControlSpec> loadSortingStageSpecs() {
        List<WarehouseNwrPledgeControlSpec> rows = new ArrayList<>(22);
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_022",
            "margin_call_price_hyperlocaldarkstore",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "TableGrapes_WarehouseNwrPledge",
            229,
            3,
            1.9,
            81.4,
            "WarehouseNwrPledge_HyperlocalDarkStore_margin_call_price_Lot022"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_023",
            "fumigation_cert_ok_horecakitchensupply",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "HighOilGroundnut_WarehouseNwrPledge",
            42,
            4,
            2.05,
            93.2,
            "WarehouseNwrPledge_HorecaKitchenSupply_fumigation_cert_ok_Lot023"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_024",
            "moisture_below_13_mandispotauction",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "LeafyGreens_WarehouseNwrPledge",
            60,
            5,
            1.0,
            97.0,
            "WarehouseNwrPledge_MandiSpotAuction_moisture_below_13_Lot024"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_025",
            "lien_release_sync_pulpprocessingdiv",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "BasmatiPaddy_WarehouseNwrPledge",
            88,
            1,
            1.15,
            94.2,
            "WarehouseNwrPledge_PulpProcessingDiv_lien_release_sync_Lot025"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_026",
            "ewr_70pct_ltv_villagecollection",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "ExoticBerries_WarehouseNwrPledge",
            131,
            2,
            1.3,
            90.4,
            "WarehouseNwrPledge_VillageCollection_ewr_70pct_ltv_Lot026"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_027",
            "margin_call_price_hydrocoolingbay",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "TableGrapes_WarehouseNwrPledge",
            184,
            3,
            1.45,
            85.9,
            "WarehouseNwrPledge_HydroCoolingBay_margin_call_price_Lot027"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_028",
            "fumigation_cert_ok_controlledatmos",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "HighOilGroundnut_WarehouseNwrPledge",
            247,
            4,
            1.6,
            81.4,
            "WarehouseNwrPledge_ControlledAtmos_fumigation_cert_ok_Lot028"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_029",
            "moisture_below_13_citycrossdock",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "LeafyGreens_WarehouseNwrPledge",
            60,
            5,
            1.75,
            93.2,
            "WarehouseNwrPledge_CityCrossDock_moisture_below_13_Lot029"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_030",
            "lien_release_sync_kiranamorningdrop",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "BasmatiPaddy_WarehouseNwrPledge",
            78,
            1,
            1.9,
            97.0,
            "WarehouseNwrPledge_KiranaMorningDrop_lien_release_sync_Lot030"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_031",
            "ewr_70pct_ltv_directharvestbox",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "ExoticBerries_WarehouseNwrPledge",
            106,
            2,
            2.05,
            94.2,
            "WarehouseNwrPledge_DirectHarvestBox_ewr_70pct_ltv_Lot031"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_032",
            "margin_call_price_exportphytolane",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "TableGrapes_WarehouseNwrPledge",
            149,
            3,
            1.0,
            90.4,
            "WarehouseNwrPledge_ExportPhytoLane_margin_call_price_Lot032"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_033",
            "fumigation_cert_ok_foodbankrecovery",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "HighOilGroundnut_WarehouseNwrPledge",
            202,
            4,
            1.15,
            85.9,
            "WarehouseNwrPledge_FoodBankRecovery_fumigation_cert_ok_Lot033"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_034",
            "moisture_below_13_fpoaggregation",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "LeafyGreens_WarehouseNwrPledge",
            265,
            5,
            1.3,
            81.4,
            "WarehouseNwrPledge_FpoAggregation_moisture_below_13_Lot034"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_035",
            "lien_release_sync_packhouseline",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "BasmatiPaddy_WarehouseNwrPledge",
            78,
            1,
            1.45,
            93.2,
            "WarehouseNwrPledge_PackhouseLine_lien_release_sync_Lot035"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_036",
            "ewr_70pct_ltv_reefertrunkline",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "ExoticBerries_WarehouseNwrPledge",
            96,
            2,
            1.6,
            97.0,
            "WarehouseNwrPledge_ReeferTrunkLine_ewr_70pct_ltv_Lot036"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_037",
            "margin_call_price_hyperlocaldarkstore",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "TableGrapes_WarehouseNwrPledge",
            124,
            3,
            1.75,
            94.2,
            "WarehouseNwrPledge_HyperlocalDarkStore_margin_call_price_Lot037"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_038",
            "fumigation_cert_ok_horecakitchensupply",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "HighOilGroundnut_WarehouseNwrPledge",
            110,
            4,
            1.9,
            90.4,
            "WarehouseNwrPledge_HorecaKitchenSupply_fumigation_cert_ok_Lot038"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_039",
            "moisture_below_13_mandispotauction",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "LeafyGreens_WarehouseNwrPledge",
            163,
            5,
            2.05,
            85.9,
            "WarehouseNwrPledge_MandiSpotAuction_moisture_below_13_Lot039"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_040",
            "lien_release_sync_pulpprocessingdiv",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "BasmatiPaddy_WarehouseNwrPledge",
            226,
            1,
            1.0,
            81.4,
            "WarehouseNwrPledge_PulpProcessingDiv_lien_release_sync_Lot040"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_041",
            "ewr_70pct_ltv_villagecollection",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "ExoticBerries_WarehouseNwrPledge",
            39,
            2,
            1.15,
            93.2,
            "WarehouseNwrPledge_VillageCollection_ewr_70pct_ltv_Lot041"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_042",
            "margin_call_price_hydrocoolingbay",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "TableGrapes_WarehouseNwrPledge",
            57,
            3,
            1.3,
            97.0,
            "WarehouseNwrPledge_HydroCoolingBay_margin_call_price_Lot042"
        ));
        return rows;
    }

    private static List<WarehouseNwrPledgeControlSpec> loadColdTransitStageSpecs() {
        List<WarehouseNwrPledgeControlSpec> rows = new ArrayList<>(22);
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_043",
            "fumigation_cert_ok_pulpprocessingdiv",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            125,
            4,
            1.45,
            91.6,
            "WarehouseNwrPledge_PulpProcessingDiv_fumigation_cert_ok_Lot043"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_044",
            "moisture_below_13_villagecollection",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            178,
            5,
            1.6,
            87.1,
            "WarehouseNwrPledge_VillageCollection_moisture_below_13_Lot044"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_045",
            "lien_release_sync_hydrocoolingbay",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            241,
            1,
            1.75,
            82.6,
            "WarehouseNwrPledge_HydroCoolingBay_lien_release_sync_Lot045"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_046",
            "ewr_70pct_ltv_controlledatmos",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            54,
            2,
            1.9,
            94.4,
            "WarehouseNwrPledge_ControlledAtmos_ewr_70pct_ltv_Lot046"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_047",
            "margin_call_price_citycrossdock",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            72,
            3,
            2.05,
            91.6,
            "WarehouseNwrPledge_CityCrossDock_margin_call_price_Lot047"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_048",
            "fumigation_cert_ok_kiranamorningdrop",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            100,
            4,
            1.0,
            95.4,
            "WarehouseNwrPledge_KiranaMorningDrop_fumigation_cert_ok_Lot048"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_049",
            "moisture_below_13_directharvestbox",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            143,
            5,
            1.15,
            91.6,
            "WarehouseNwrPledge_DirectHarvestBox_moisture_below_13_Lot049"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_050",
            "lien_release_sync_exportphytolane",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            196,
            1,
            1.3,
            87.1,
            "WarehouseNwrPledge_ExportPhytoLane_lien_release_sync_Lot050"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_051",
            "ewr_70pct_ltv_foodbankrecovery",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            259,
            2,
            1.45,
            82.6,
            "WarehouseNwrPledge_FoodBankRecovery_ewr_70pct_ltv_Lot051"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_052",
            "margin_call_price_fpoaggregation",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            72,
            3,
            1.6,
            94.4,
            "WarehouseNwrPledge_FpoAggregation_margin_call_price_Lot052"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_053",
            "fumigation_cert_ok_packhouseline",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            90,
            4,
            1.75,
            91.6,
            "WarehouseNwrPledge_PackhouseLine_fumigation_cert_ok_Lot053"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_054",
            "moisture_below_13_reefertrunkline",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            118,
            5,
            1.9,
            95.4,
            "WarehouseNwrPledge_ReeferTrunkLine_moisture_below_13_Lot054"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_055",
            "lien_release_sync_hyperlocaldarkstore",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            161,
            1,
            2.05,
            91.6,
            "WarehouseNwrPledge_HyperlocalDarkStore_lien_release_sync_Lot055"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_056",
            "ewr_70pct_ltv_horecakitchensupply",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            214,
            2,
            1.0,
            87.1,
            "WarehouseNwrPledge_HorecaKitchenSupply_ewr_70pct_ltv_Lot056"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_057",
            "margin_call_price_mandispotauction",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            220,
            3,
            1.15,
            82.6,
            "WarehouseNwrPledge_MandiSpotAuction_margin_call_price_Lot057"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_058",
            "fumigation_cert_ok_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            33,
            4,
            1.3,
            94.4,
            "WarehouseNwrPledge_PulpProcessingDiv_fumigation_cert_ok_Lot058"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_059",
            "moisture_below_13_villagecollection",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            51,
            5,
            1.45,
            91.6,
            "WarehouseNwrPledge_VillageCollection_moisture_below_13_Lot059"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_060",
            "lien_release_sync_hydrocoolingbay",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            79,
            1,
            1.6,
            95.4,
            "WarehouseNwrPledge_HydroCoolingBay_lien_release_sync_Lot060"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_061",
            "ewr_70pct_ltv_controlledatmos",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            122,
            2,
            1.75,
            91.6,
            "WarehouseNwrPledge_ControlledAtmos_ewr_70pct_ltv_Lot061"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_062",
            "margin_call_price_citycrossdock",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            175,
            3,
            1.9,
            87.1,
            "WarehouseNwrPledge_CityCrossDock_margin_call_price_Lot062"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_063",
            "fumigation_cert_ok_kiranamorningdrop",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            238,
            4,
            2.05,
            82.6,
            "WarehouseNwrPledge_KiranaMorningDrop_fumigation_cert_ok_Lot063"
        ));
        return rows;
    }

    private static List<WarehouseNwrPledgeControlSpec> loadDarkStoreStageSpecs() {
        List<WarehouseNwrPledgeControlSpec> rows = new ArrayList<>(22);
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_064",
            "moisture_below_13_controlledatmos",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "BasmatiPaddy_WarehouseNwrPledge",
            66,
            5,
            1.0,
            92.8,
            "WarehouseNwrPledge_ControlledAtmos_moisture_below_13_Lot064"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_065",
            "lien_release_sync_citycrossdock",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "ExoticBerries_WarehouseNwrPledge",
            94,
            1,
            1.15,
            89.4,
            "WarehouseNwrPledge_CityCrossDock_lien_release_sync_Lot065"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_066",
            "ewr_70pct_ltv_kiranamorningdrop",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "TableGrapes_WarehouseNwrPledge",
            137,
            2,
            1.3,
            92.8,
            "WarehouseNwrPledge_KiranaMorningDrop_ewr_70pct_ltv_Lot066"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_067",
            "margin_call_price_directharvestbox",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "HighOilGroundnut_WarehouseNwrPledge",
            190,
            3,
            1.45,
            88.3,
            "WarehouseNwrPledge_DirectHarvestBox_margin_call_price_Lot067"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_068",
            "fumigation_cert_ok_exportphytolane",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "LeafyGreens_WarehouseNwrPledge",
            253,
            4,
            1.6,
            83.8,
            "WarehouseNwrPledge_ExportPhytoLane_fumigation_cert_ok_Lot068"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_069",
            "moisture_below_13_foodbankrecovery",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "BasmatiPaddy_WarehouseNwrPledge",
            66,
            5,
            1.75,
            95.6,
            "WarehouseNwrPledge_FoodBankRecovery_moisture_below_13_Lot069"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_070",
            "lien_release_sync_fpoaggregation",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "ExoticBerries_WarehouseNwrPledge",
            84,
            1,
            1.9,
            92.8,
            "WarehouseNwrPledge_FpoAggregation_lien_release_sync_Lot070"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_071",
            "ewr_70pct_ltv_packhouseline",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "TableGrapes_WarehouseNwrPledge",
            112,
            2,
            2.05,
            89.4,
            "WarehouseNwrPledge_PackhouseLine_ewr_70pct_ltv_Lot071"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_072",
            "margin_call_price_reefertrunkline",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "HighOilGroundnut_WarehouseNwrPledge",
            155,
            3,
            1.0,
            92.8,
            "WarehouseNwrPledge_ReeferTrunkLine_margin_call_price_Lot072"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_073",
            "fumigation_cert_ok_hyperlocaldarkstore",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "LeafyGreens_WarehouseNwrPledge",
            208,
            4,
            1.15,
            88.3,
            "WarehouseNwrPledge_HyperlocalDarkStore_fumigation_cert_ok_Lot073"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_074",
            "moisture_below_13_horecakitchensupply",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "BasmatiPaddy_WarehouseNwrPledge",
            271,
            5,
            1.3,
            83.8,
            "WarehouseNwrPledge_HorecaKitchenSupply_moisture_below_13_Lot074"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_075",
            "lien_release_sync_mandispotauction",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "ExoticBerries_WarehouseNwrPledge",
            84,
            1,
            1.45,
            95.6,
            "WarehouseNwrPledge_MandiSpotAuction_lien_release_sync_Lot075"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_076",
            "ewr_70pct_ltv_pulpprocessingdiv",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "TableGrapes_WarehouseNwrPledge",
            45,
            2,
            1.6,
            92.8,
            "WarehouseNwrPledge_PulpProcessingDiv_ewr_70pct_ltv_Lot076"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_077",
            "margin_call_price_villagecollection",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "HighOilGroundnut_WarehouseNwrPledge",
            73,
            3,
            1.75,
            89.4,
            "WarehouseNwrPledge_VillageCollection_margin_call_price_Lot077"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_078",
            "fumigation_cert_ok_hydrocoolingbay",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "LeafyGreens_WarehouseNwrPledge",
            116,
            4,
            1.9,
            92.8,
            "WarehouseNwrPledge_HydroCoolingBay_fumigation_cert_ok_Lot078"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_079",
            "moisture_below_13_controlledatmos",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "BasmatiPaddy_WarehouseNwrPledge",
            169,
            5,
            2.05,
            88.3,
            "WarehouseNwrPledge_ControlledAtmos_moisture_below_13_Lot079"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_080",
            "lien_release_sync_citycrossdock",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "ExoticBerries_WarehouseNwrPledge",
            232,
            1,
            1.0,
            83.8,
            "WarehouseNwrPledge_CityCrossDock_lien_release_sync_Lot080"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_081",
            "ewr_70pct_ltv_kiranamorningdrop",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "TableGrapes_WarehouseNwrPledge",
            45,
            2,
            1.15,
            95.6,
            "WarehouseNwrPledge_KiranaMorningDrop_ewr_70pct_ltv_Lot081"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_082",
            "margin_call_price_directharvestbox",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "HighOilGroundnut_WarehouseNwrPledge",
            63,
            3,
            1.3,
            92.8,
            "WarehouseNwrPledge_DirectHarvestBox_margin_call_price_Lot082"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_083",
            "fumigation_cert_ok_exportphytolane",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "LeafyGreens_WarehouseNwrPledge",
            91,
            4,
            1.45,
            89.4,
            "WarehouseNwrPledge_ExportPhytoLane_fumigation_cert_ok_Lot083"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_084",
            "moisture_below_13_foodbankrecovery",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "BasmatiPaddy_WarehouseNwrPledge",
            134,
            5,
            1.6,
            92.8,
            "WarehouseNwrPledge_FoodBankRecovery_moisture_below_13_Lot084"
        ));
        return rows;
    }

    private static List<WarehouseNwrPledgeControlSpec> loadSettlementStageSpecs() {
        List<WarehouseNwrPledgeControlSpec> rows = new ArrayList<>(22);
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_085",
            "lien_release_sync_directharvestbox",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            247,
            1,
            1.75,
            85.0,
            "WarehouseNwrPledge_DirectHarvestBox_lien_release_sync_Lot085"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_086",
            "ewr_70pct_ltv_exportphytolane",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            60,
            2,
            1.9,
            96.8,
            "WarehouseNwrPledge_ExportPhytoLane_ewr_70pct_ltv_Lot086"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_087",
            "margin_call_price_foodbankrecovery",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            78,
            3,
            2.05,
            94.0,
            "WarehouseNwrPledge_FoodBankRecovery_margin_call_price_Lot087"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_088",
            "fumigation_cert_ok_fpoaggregation",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            106,
            4,
            1.0,
            90.6,
            "WarehouseNwrPledge_FpoAggregation_fumigation_cert_ok_Lot088"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_089",
            "moisture_below_13_packhouseline",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            149,
            5,
            1.15,
            86.8,
            "WarehouseNwrPledge_PackhouseLine_moisture_below_13_Lot089"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_090",
            "lien_release_sync_reefertrunkline",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            202,
            1,
            1.3,
            89.5,
            "WarehouseNwrPledge_ReeferTrunkLine_lien_release_sync_Lot090"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_091",
            "ewr_70pct_ltv_hyperlocaldarkstore",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            265,
            2,
            1.45,
            85.0,
            "WarehouseNwrPledge_HyperlocalDarkStore_ewr_70pct_ltv_Lot091"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_092",
            "margin_call_price_horecakitchensupply",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            78,
            3,
            1.6,
            96.8,
            "WarehouseNwrPledge_HorecaKitchenSupply_margin_call_price_Lot092"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_093",
            "fumigation_cert_ok_mandispotauction",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            96,
            4,
            1.75,
            94.0,
            "WarehouseNwrPledge_MandiSpotAuction_fumigation_cert_ok_Lot093"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_094",
            "moisture_below_13_pulpprocessingdiv",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            124,
            5,
            1.9,
            90.6,
            "WarehouseNwrPledge_PulpProcessingDiv_moisture_below_13_Lot094"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_095",
            "lien_release_sync_villagecollection",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            110,
            1,
            2.05,
            86.8,
            "WarehouseNwrPledge_VillageCollection_lien_release_sync_Lot095"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_096",
            "ewr_70pct_ltv_hydrocoolingbay",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            163,
            2,
            1.0,
            89.5,
            "WarehouseNwrPledge_HydroCoolingBay_ewr_70pct_ltv_Lot096"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_097",
            "margin_call_price_controlledatmos",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            226,
            3,
            1.15,
            85.0,
            "WarehouseNwrPledge_ControlledAtmos_margin_call_price_Lot097"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_098",
            "fumigation_cert_ok_citycrossdock",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            39,
            4,
            1.3,
            96.8,
            "WarehouseNwrPledge_CityCrossDock_fumigation_cert_ok_Lot098"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_099",
            "moisture_below_13_kiranamorningdrop",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            57,
            5,
            1.45,
            94.0,
            "WarehouseNwrPledge_KiranaMorningDrop_moisture_below_13_Lot099"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_100",
            "lien_release_sync_directharvestbox",
            "UPI_T1_SETTLE_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            85,
            1,
            1.6,
            90.6,
            "WarehouseNwrPledge_DirectHarvestBox_lien_release_sync_Lot100"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_ewr_70pct_ltv_101",
            "ewr_70pct_ltv_exportphytolane",
            "IOT_LORA_POLL_WAREHOUSENWRPLEDGE",
            "SpiceCardamom_WarehouseNwrPledge",
            128,
            2,
            1.75,
            86.8,
            "WarehouseNwrPledge_ExportPhytoLane_ewr_70pct_ltv_Lot101"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_margin_call_price_102",
            "margin_call_price_foodbankrecovery",
            "VRP_MILK_RUN_WAREHOUSENWRPLEDGE",
            "CitrusOrchards_WarehouseNwrPledge",
            181,
            3,
            1.9,
            89.5,
            "WarehouseNwrPledge_FoodBankRecovery_margin_call_price_Lot102"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_fumigation_cert_ok_103",
            "fumigation_cert_ok_fpoaggregation",
            "COA_MRL_ASSAY_WAREHOUSENWRPLEDGE",
            "A2DairyColdChain_WarehouseNwrPledge",
            244,
            4,
            2.05,
            85.0,
            "WarehouseNwrPledge_FpoAggregation_fumigation_cert_ok_Lot103"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_moisture_below_13_104",
            "moisture_below_13_packhouseline",
            "COLD_CHAIN_2_4C_WAREHOUSENWRPLEDGE",
            "SolanaceousVeg_WarehouseNwrPledge",
            57,
            5,
            1.0,
            96.8,
            "WarehouseNwrPledge_PackhouseLine_moisture_below_13_Lot104"
        ));
        rows.add(new WarehouseNwrPledgeControlSpec(
            "ac_warehouse_nwr_pledge_lien_release_sync_105",
            "lien_release_sync_reefertrunkline",
            "FEFO_LOT_LOCK_WAREHOUSENWRPLEDGE",
            "DurumWheat_WarehouseNwrPledge",
            75,
            1,
            1.15,
            94.0,
            "WarehouseNwrPledge_ReeferTrunkLine_lien_release_sync_Lot105"
        ));
        return rows;
    }

    public double computeWarehouseNwrPledgeEwr70pctLtvYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WarehouseNwrPledge.ewr_70pct_ltv");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWarehouseNwrPledgeMarginCallPriceYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WarehouseNwrPledge.margin_call_price");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWarehouseNwrPledgeFumigationCertOkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WarehouseNwrPledge.fumigation_cert_ok");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWarehouseNwrPledgeMoistureBelow13YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WarehouseNwrPledge.moisture_below_13");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeWarehouseNwrPledgeLienReleaseSyncYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for WarehouseNwrPledge.lien_release_sync");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
