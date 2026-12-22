package com.agriconnect.supplychain.buyercommerce;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SplitVendorRouterChainEngine {

    public record SplitVendorRouterControlSpec(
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

    public record SplitVendorRouterComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<SplitVendorRouterControlSpec> exceptionsFound
    ) {}

    private final Map<String, SplitVendorRouterControlSpec> specLedger = new LinkedHashMap<>();

    public SplitVendorRouterChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<SplitVendorRouterControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public SplitVendorRouterComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<SplitVendorRouterControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new SplitVendorRouterComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<SplitVendorRouterControlSpec> loadHarvestStageSpecs() {
        List<SplitVendorRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_001",
            "closest_hub_assign_fpoaggregation",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            48,
            2,
            1.15,
            96.4,
            "SplitVendorRouter_FpoAggregation_closest_hub_assign_Lot001"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_002",
            "cold_ambient_split_packhouseline",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            76,
            3,
            1.3,
            93.0,
            "SplitVendorRouter_PackhouseLine_cold_ambient_split_Lot002"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_003",
            "delivery_fee_cap_reefertrunkline",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            119,
            4,
            1.45,
            89.2,
            "SplitVendorRouter_ReeferTrunkLine_delivery_fee_cap_Lot003"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_004",
            "partial_cancel_calc_hyperlocaldarkstore",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            172,
            5,
            1.6,
            84.7,
            "SplitVendorRouter_HyperlocalDarkStore_partial_cancel_calc_Lot004"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_005",
            "eta_window_sync_horecakitchensupply",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            235,
            1,
            1.75,
            80.2,
            "SplitVendorRouter_HorecaKitchenSupply_eta_window_sync_Lot005"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_006",
            "closest_hub_assign_mandispotauction",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            48,
            2,
            1.9,
            97.0,
            "SplitVendorRouter_MandiSpotAuction_closest_hub_assign_Lot006"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_007",
            "cold_ambient_split_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            66,
            3,
            2.05,
            96.4,
            "SplitVendorRouter_PulpProcessingDiv_cold_ambient_split_Lot007"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_008",
            "delivery_fee_cap_villagecollection",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            94,
            4,
            1.0,
            93.0,
            "SplitVendorRouter_VillageCollection_delivery_fee_cap_Lot008"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_009",
            "partial_cancel_calc_hydrocoolingbay",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            137,
            5,
            1.15,
            89.2,
            "SplitVendorRouter_HydroCoolingBay_partial_cancel_calc_Lot009"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_010",
            "eta_window_sync_controlledatmos",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            190,
            1,
            1.3,
            84.7,
            "SplitVendorRouter_ControlledAtmos_eta_window_sync_Lot010"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_011",
            "closest_hub_assign_citycrossdock",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            253,
            2,
            1.45,
            80.2,
            "SplitVendorRouter_CityCrossDock_closest_hub_assign_Lot011"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_012",
            "cold_ambient_split_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            66,
            3,
            1.6,
            97.0,
            "SplitVendorRouter_KiranaMorningDrop_cold_ambient_split_Lot012"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_013",
            "delivery_fee_cap_directharvestbox",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            84,
            4,
            1.75,
            96.4,
            "SplitVendorRouter_DirectHarvestBox_delivery_fee_cap_Lot013"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_014",
            "partial_cancel_calc_exportphytolane",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            112,
            5,
            1.9,
            93.0,
            "SplitVendorRouter_ExportPhytoLane_partial_cancel_calc_Lot014"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_015",
            "eta_window_sync_foodbankrecovery",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            155,
            1,
            2.05,
            89.2,
            "SplitVendorRouter_FoodBankRecovery_eta_window_sync_Lot015"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_016",
            "closest_hub_assign_fpoaggregation",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            208,
            2,
            1.0,
            84.7,
            "SplitVendorRouter_FpoAggregation_closest_hub_assign_Lot016"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_017",
            "cold_ambient_split_packhouseline",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            271,
            3,
            1.15,
            80.2,
            "SplitVendorRouter_PackhouseLine_cold_ambient_split_Lot017"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_018",
            "delivery_fee_cap_reefertrunkline",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            84,
            4,
            1.3,
            97.0,
            "SplitVendorRouter_ReeferTrunkLine_delivery_fee_cap_Lot018"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_019",
            "partial_cancel_calc_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            45,
            5,
            1.45,
            96.4,
            "SplitVendorRouter_HyperlocalDarkStore_partial_cancel_calc_Lot019"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_020",
            "eta_window_sync_horecakitchensupply",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            73,
            1,
            1.6,
            93.0,
            "SplitVendorRouter_HorecaKitchenSupply_eta_window_sync_Lot020"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_021",
            "closest_hub_assign_mandispotauction",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            116,
            2,
            1.75,
            89.2,
            "SplitVendorRouter_MandiSpotAuction_closest_hub_assign_Lot021"
        ));
        return rows;
    }

    private static List<SplitVendorRouterControlSpec> loadSortingStageSpecs() {
        List<SplitVendorRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_022",
            "cold_ambient_split_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "TableGrapes_SplitVendorRouter",
            229,
            3,
            1.9,
            81.4,
            "SplitVendorRouter_HyperlocalDarkStore_cold_ambient_split_Lot022"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_023",
            "delivery_fee_cap_horecakitchensupply",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "HighOilGroundnut_SplitVendorRouter",
            42,
            4,
            2.05,
            93.2,
            "SplitVendorRouter_HorecaKitchenSupply_delivery_fee_cap_Lot023"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_024",
            "partial_cancel_calc_mandispotauction",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "LeafyGreens_SplitVendorRouter",
            60,
            5,
            1.0,
            97.0,
            "SplitVendorRouter_MandiSpotAuction_partial_cancel_calc_Lot024"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_025",
            "eta_window_sync_pulpprocessingdiv",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "BasmatiPaddy_SplitVendorRouter",
            88,
            1,
            1.15,
            94.2,
            "SplitVendorRouter_PulpProcessingDiv_eta_window_sync_Lot025"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_026",
            "closest_hub_assign_villagecollection",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "ExoticBerries_SplitVendorRouter",
            131,
            2,
            1.3,
            90.4,
            "SplitVendorRouter_VillageCollection_closest_hub_assign_Lot026"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_027",
            "cold_ambient_split_hydrocoolingbay",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "TableGrapes_SplitVendorRouter",
            184,
            3,
            1.45,
            85.9,
            "SplitVendorRouter_HydroCoolingBay_cold_ambient_split_Lot027"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_028",
            "delivery_fee_cap_controlledatmos",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "HighOilGroundnut_SplitVendorRouter",
            247,
            4,
            1.6,
            81.4,
            "SplitVendorRouter_ControlledAtmos_delivery_fee_cap_Lot028"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_029",
            "partial_cancel_calc_citycrossdock",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "LeafyGreens_SplitVendorRouter",
            60,
            5,
            1.75,
            93.2,
            "SplitVendorRouter_CityCrossDock_partial_cancel_calc_Lot029"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_030",
            "eta_window_sync_kiranamorningdrop",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "BasmatiPaddy_SplitVendorRouter",
            78,
            1,
            1.9,
            97.0,
            "SplitVendorRouter_KiranaMorningDrop_eta_window_sync_Lot030"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_031",
            "closest_hub_assign_directharvestbox",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "ExoticBerries_SplitVendorRouter",
            106,
            2,
            2.05,
            94.2,
            "SplitVendorRouter_DirectHarvestBox_closest_hub_assign_Lot031"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_032",
            "cold_ambient_split_exportphytolane",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "TableGrapes_SplitVendorRouter",
            149,
            3,
            1.0,
            90.4,
            "SplitVendorRouter_ExportPhytoLane_cold_ambient_split_Lot032"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_033",
            "delivery_fee_cap_foodbankrecovery",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "HighOilGroundnut_SplitVendorRouter",
            202,
            4,
            1.15,
            85.9,
            "SplitVendorRouter_FoodBankRecovery_delivery_fee_cap_Lot033"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_034",
            "partial_cancel_calc_fpoaggregation",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "LeafyGreens_SplitVendorRouter",
            265,
            5,
            1.3,
            81.4,
            "SplitVendorRouter_FpoAggregation_partial_cancel_calc_Lot034"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_035",
            "eta_window_sync_packhouseline",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "BasmatiPaddy_SplitVendorRouter",
            78,
            1,
            1.45,
            93.2,
            "SplitVendorRouter_PackhouseLine_eta_window_sync_Lot035"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_036",
            "closest_hub_assign_reefertrunkline",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "ExoticBerries_SplitVendorRouter",
            96,
            2,
            1.6,
            97.0,
            "SplitVendorRouter_ReeferTrunkLine_closest_hub_assign_Lot036"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_037",
            "cold_ambient_split_hyperlocaldarkstore",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "TableGrapes_SplitVendorRouter",
            124,
            3,
            1.75,
            94.2,
            "SplitVendorRouter_HyperlocalDarkStore_cold_ambient_split_Lot037"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_038",
            "delivery_fee_cap_horecakitchensupply",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "HighOilGroundnut_SplitVendorRouter",
            110,
            4,
            1.9,
            90.4,
            "SplitVendorRouter_HorecaKitchenSupply_delivery_fee_cap_Lot038"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_039",
            "partial_cancel_calc_mandispotauction",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "LeafyGreens_SplitVendorRouter",
            163,
            5,
            2.05,
            85.9,
            "SplitVendorRouter_MandiSpotAuction_partial_cancel_calc_Lot039"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_040",
            "eta_window_sync_pulpprocessingdiv",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "BasmatiPaddy_SplitVendorRouter",
            226,
            1,
            1.0,
            81.4,
            "SplitVendorRouter_PulpProcessingDiv_eta_window_sync_Lot040"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_041",
            "closest_hub_assign_villagecollection",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "ExoticBerries_SplitVendorRouter",
            39,
            2,
            1.15,
            93.2,
            "SplitVendorRouter_VillageCollection_closest_hub_assign_Lot041"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_042",
            "cold_ambient_split_hydrocoolingbay",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "TableGrapes_SplitVendorRouter",
            57,
            3,
            1.3,
            97.0,
            "SplitVendorRouter_HydroCoolingBay_cold_ambient_split_Lot042"
        ));
        return rows;
    }

    private static List<SplitVendorRouterControlSpec> loadColdTransitStageSpecs() {
        List<SplitVendorRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_043",
            "delivery_fee_cap_pulpprocessingdiv",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            125,
            4,
            1.45,
            91.6,
            "SplitVendorRouter_PulpProcessingDiv_delivery_fee_cap_Lot043"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_044",
            "partial_cancel_calc_villagecollection",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            178,
            5,
            1.6,
            87.1,
            "SplitVendorRouter_VillageCollection_partial_cancel_calc_Lot044"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_045",
            "eta_window_sync_hydrocoolingbay",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            241,
            1,
            1.75,
            82.6,
            "SplitVendorRouter_HydroCoolingBay_eta_window_sync_Lot045"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_046",
            "closest_hub_assign_controlledatmos",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            54,
            2,
            1.9,
            94.4,
            "SplitVendorRouter_ControlledAtmos_closest_hub_assign_Lot046"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_047",
            "cold_ambient_split_citycrossdock",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            72,
            3,
            2.05,
            91.6,
            "SplitVendorRouter_CityCrossDock_cold_ambient_split_Lot047"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_048",
            "delivery_fee_cap_kiranamorningdrop",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            100,
            4,
            1.0,
            95.4,
            "SplitVendorRouter_KiranaMorningDrop_delivery_fee_cap_Lot048"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_049",
            "partial_cancel_calc_directharvestbox",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            143,
            5,
            1.15,
            91.6,
            "SplitVendorRouter_DirectHarvestBox_partial_cancel_calc_Lot049"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_050",
            "eta_window_sync_exportphytolane",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            196,
            1,
            1.3,
            87.1,
            "SplitVendorRouter_ExportPhytoLane_eta_window_sync_Lot050"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_051",
            "closest_hub_assign_foodbankrecovery",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            259,
            2,
            1.45,
            82.6,
            "SplitVendorRouter_FoodBankRecovery_closest_hub_assign_Lot051"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_052",
            "cold_ambient_split_fpoaggregation",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            72,
            3,
            1.6,
            94.4,
            "SplitVendorRouter_FpoAggregation_cold_ambient_split_Lot052"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_053",
            "delivery_fee_cap_packhouseline",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            90,
            4,
            1.75,
            91.6,
            "SplitVendorRouter_PackhouseLine_delivery_fee_cap_Lot053"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_054",
            "partial_cancel_calc_reefertrunkline",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            118,
            5,
            1.9,
            95.4,
            "SplitVendorRouter_ReeferTrunkLine_partial_cancel_calc_Lot054"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_055",
            "eta_window_sync_hyperlocaldarkstore",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            161,
            1,
            2.05,
            91.6,
            "SplitVendorRouter_HyperlocalDarkStore_eta_window_sync_Lot055"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_056",
            "closest_hub_assign_horecakitchensupply",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            214,
            2,
            1.0,
            87.1,
            "SplitVendorRouter_HorecaKitchenSupply_closest_hub_assign_Lot056"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_057",
            "cold_ambient_split_mandispotauction",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            220,
            3,
            1.15,
            82.6,
            "SplitVendorRouter_MandiSpotAuction_cold_ambient_split_Lot057"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_058",
            "delivery_fee_cap_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            33,
            4,
            1.3,
            94.4,
            "SplitVendorRouter_PulpProcessingDiv_delivery_fee_cap_Lot058"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_059",
            "partial_cancel_calc_villagecollection",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            51,
            5,
            1.45,
            91.6,
            "SplitVendorRouter_VillageCollection_partial_cancel_calc_Lot059"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_060",
            "eta_window_sync_hydrocoolingbay",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            79,
            1,
            1.6,
            95.4,
            "SplitVendorRouter_HydroCoolingBay_eta_window_sync_Lot060"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_061",
            "closest_hub_assign_controlledatmos",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            122,
            2,
            1.75,
            91.6,
            "SplitVendorRouter_ControlledAtmos_closest_hub_assign_Lot061"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_062",
            "cold_ambient_split_citycrossdock",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            175,
            3,
            1.9,
            87.1,
            "SplitVendorRouter_CityCrossDock_cold_ambient_split_Lot062"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_063",
            "delivery_fee_cap_kiranamorningdrop",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            238,
            4,
            2.05,
            82.6,
            "SplitVendorRouter_KiranaMorningDrop_delivery_fee_cap_Lot063"
        ));
        return rows;
    }

    private static List<SplitVendorRouterControlSpec> loadDarkStoreStageSpecs() {
        List<SplitVendorRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_064",
            "partial_cancel_calc_controlledatmos",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "BasmatiPaddy_SplitVendorRouter",
            66,
            5,
            1.0,
            92.8,
            "SplitVendorRouter_ControlledAtmos_partial_cancel_calc_Lot064"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_065",
            "eta_window_sync_citycrossdock",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "ExoticBerries_SplitVendorRouter",
            94,
            1,
            1.15,
            89.4,
            "SplitVendorRouter_CityCrossDock_eta_window_sync_Lot065"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_066",
            "closest_hub_assign_kiranamorningdrop",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "TableGrapes_SplitVendorRouter",
            137,
            2,
            1.3,
            92.8,
            "SplitVendorRouter_KiranaMorningDrop_closest_hub_assign_Lot066"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_067",
            "cold_ambient_split_directharvestbox",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "HighOilGroundnut_SplitVendorRouter",
            190,
            3,
            1.45,
            88.3,
            "SplitVendorRouter_DirectHarvestBox_cold_ambient_split_Lot067"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_068",
            "delivery_fee_cap_exportphytolane",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "LeafyGreens_SplitVendorRouter",
            253,
            4,
            1.6,
            83.8,
            "SplitVendorRouter_ExportPhytoLane_delivery_fee_cap_Lot068"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_069",
            "partial_cancel_calc_foodbankrecovery",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "BasmatiPaddy_SplitVendorRouter",
            66,
            5,
            1.75,
            95.6,
            "SplitVendorRouter_FoodBankRecovery_partial_cancel_calc_Lot069"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_070",
            "eta_window_sync_fpoaggregation",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "ExoticBerries_SplitVendorRouter",
            84,
            1,
            1.9,
            92.8,
            "SplitVendorRouter_FpoAggregation_eta_window_sync_Lot070"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_071",
            "closest_hub_assign_packhouseline",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "TableGrapes_SplitVendorRouter",
            112,
            2,
            2.05,
            89.4,
            "SplitVendorRouter_PackhouseLine_closest_hub_assign_Lot071"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_072",
            "cold_ambient_split_reefertrunkline",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "HighOilGroundnut_SplitVendorRouter",
            155,
            3,
            1.0,
            92.8,
            "SplitVendorRouter_ReeferTrunkLine_cold_ambient_split_Lot072"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_073",
            "delivery_fee_cap_hyperlocaldarkstore",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "LeafyGreens_SplitVendorRouter",
            208,
            4,
            1.15,
            88.3,
            "SplitVendorRouter_HyperlocalDarkStore_delivery_fee_cap_Lot073"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_074",
            "partial_cancel_calc_horecakitchensupply",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "BasmatiPaddy_SplitVendorRouter",
            271,
            5,
            1.3,
            83.8,
            "SplitVendorRouter_HorecaKitchenSupply_partial_cancel_calc_Lot074"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_075",
            "eta_window_sync_mandispotauction",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "ExoticBerries_SplitVendorRouter",
            84,
            1,
            1.45,
            95.6,
            "SplitVendorRouter_MandiSpotAuction_eta_window_sync_Lot075"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_076",
            "closest_hub_assign_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "TableGrapes_SplitVendorRouter",
            45,
            2,
            1.6,
            92.8,
            "SplitVendorRouter_PulpProcessingDiv_closest_hub_assign_Lot076"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_077",
            "cold_ambient_split_villagecollection",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "HighOilGroundnut_SplitVendorRouter",
            73,
            3,
            1.75,
            89.4,
            "SplitVendorRouter_VillageCollection_cold_ambient_split_Lot077"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_078",
            "delivery_fee_cap_hydrocoolingbay",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "LeafyGreens_SplitVendorRouter",
            116,
            4,
            1.9,
            92.8,
            "SplitVendorRouter_HydroCoolingBay_delivery_fee_cap_Lot078"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_079",
            "partial_cancel_calc_controlledatmos",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "BasmatiPaddy_SplitVendorRouter",
            169,
            5,
            2.05,
            88.3,
            "SplitVendorRouter_ControlledAtmos_partial_cancel_calc_Lot079"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_080",
            "eta_window_sync_citycrossdock",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "ExoticBerries_SplitVendorRouter",
            232,
            1,
            1.0,
            83.8,
            "SplitVendorRouter_CityCrossDock_eta_window_sync_Lot080"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_081",
            "closest_hub_assign_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "TableGrapes_SplitVendorRouter",
            45,
            2,
            1.15,
            95.6,
            "SplitVendorRouter_KiranaMorningDrop_closest_hub_assign_Lot081"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_082",
            "cold_ambient_split_directharvestbox",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "HighOilGroundnut_SplitVendorRouter",
            63,
            3,
            1.3,
            92.8,
            "SplitVendorRouter_DirectHarvestBox_cold_ambient_split_Lot082"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_083",
            "delivery_fee_cap_exportphytolane",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "LeafyGreens_SplitVendorRouter",
            91,
            4,
            1.45,
            89.4,
            "SplitVendorRouter_ExportPhytoLane_delivery_fee_cap_Lot083"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_084",
            "partial_cancel_calc_foodbankrecovery",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "BasmatiPaddy_SplitVendorRouter",
            134,
            5,
            1.6,
            92.8,
            "SplitVendorRouter_FoodBankRecovery_partial_cancel_calc_Lot084"
        ));
        return rows;
    }

    private static List<SplitVendorRouterControlSpec> loadSettlementStageSpecs() {
        List<SplitVendorRouterControlSpec> rows = new ArrayList<>(22);
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_085",
            "eta_window_sync_directharvestbox",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            247,
            1,
            1.75,
            85.0,
            "SplitVendorRouter_DirectHarvestBox_eta_window_sync_Lot085"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_086",
            "closest_hub_assign_exportphytolane",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            60,
            2,
            1.9,
            96.8,
            "SplitVendorRouter_ExportPhytoLane_closest_hub_assign_Lot086"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_087",
            "cold_ambient_split_foodbankrecovery",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            78,
            3,
            2.05,
            94.0,
            "SplitVendorRouter_FoodBankRecovery_cold_ambient_split_Lot087"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_088",
            "delivery_fee_cap_fpoaggregation",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            106,
            4,
            1.0,
            90.6,
            "SplitVendorRouter_FpoAggregation_delivery_fee_cap_Lot088"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_089",
            "partial_cancel_calc_packhouseline",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            149,
            5,
            1.15,
            86.8,
            "SplitVendorRouter_PackhouseLine_partial_cancel_calc_Lot089"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_090",
            "eta_window_sync_reefertrunkline",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            202,
            1,
            1.3,
            89.5,
            "SplitVendorRouter_ReeferTrunkLine_eta_window_sync_Lot090"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_091",
            "closest_hub_assign_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            265,
            2,
            1.45,
            85.0,
            "SplitVendorRouter_HyperlocalDarkStore_closest_hub_assign_Lot091"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_092",
            "cold_ambient_split_horecakitchensupply",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            78,
            3,
            1.6,
            96.8,
            "SplitVendorRouter_HorecaKitchenSupply_cold_ambient_split_Lot092"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_093",
            "delivery_fee_cap_mandispotauction",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            96,
            4,
            1.75,
            94.0,
            "SplitVendorRouter_MandiSpotAuction_delivery_fee_cap_Lot093"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_094",
            "partial_cancel_calc_pulpprocessingdiv",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            124,
            5,
            1.9,
            90.6,
            "SplitVendorRouter_PulpProcessingDiv_partial_cancel_calc_Lot094"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_095",
            "eta_window_sync_villagecollection",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            110,
            1,
            2.05,
            86.8,
            "SplitVendorRouter_VillageCollection_eta_window_sync_Lot095"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_096",
            "closest_hub_assign_hydrocoolingbay",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            163,
            2,
            1.0,
            89.5,
            "SplitVendorRouter_HydroCoolingBay_closest_hub_assign_Lot096"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_097",
            "cold_ambient_split_controlledatmos",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            226,
            3,
            1.15,
            85.0,
            "SplitVendorRouter_ControlledAtmos_cold_ambient_split_Lot097"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_098",
            "delivery_fee_cap_citycrossdock",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            39,
            4,
            1.3,
            96.8,
            "SplitVendorRouter_CityCrossDock_delivery_fee_cap_Lot098"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_099",
            "partial_cancel_calc_kiranamorningdrop",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            57,
            5,
            1.45,
            94.0,
            "SplitVendorRouter_KiranaMorningDrop_partial_cancel_calc_Lot099"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_100",
            "eta_window_sync_directharvestbox",
            "UPI_T1_SETTLE_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            85,
            1,
            1.6,
            90.6,
            "SplitVendorRouter_DirectHarvestBox_eta_window_sync_Lot100"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_closest_hub_assign_101",
            "closest_hub_assign_exportphytolane",
            "IOT_LORA_POLL_SPLITVENDORROUTER",
            "SpiceCardamom_SplitVendorRouter",
            128,
            2,
            1.75,
            86.8,
            "SplitVendorRouter_ExportPhytoLane_closest_hub_assign_Lot101"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_cold_ambient_split_102",
            "cold_ambient_split_foodbankrecovery",
            "VRP_MILK_RUN_SPLITVENDORROUTER",
            "CitrusOrchards_SplitVendorRouter",
            181,
            3,
            1.9,
            89.5,
            "SplitVendorRouter_FoodBankRecovery_cold_ambient_split_Lot102"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_delivery_fee_cap_103",
            "delivery_fee_cap_fpoaggregation",
            "COA_MRL_ASSAY_SPLITVENDORROUTER",
            "A2DairyColdChain_SplitVendorRouter",
            244,
            4,
            2.05,
            85.0,
            "SplitVendorRouter_FpoAggregation_delivery_fee_cap_Lot103"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_partial_cancel_calc_104",
            "partial_cancel_calc_packhouseline",
            "COLD_CHAIN_2_4C_SPLITVENDORROUTER",
            "SolanaceousVeg_SplitVendorRouter",
            57,
            5,
            1.0,
            96.8,
            "SplitVendorRouter_PackhouseLine_partial_cancel_calc_Lot104"
        ));
        rows.add(new SplitVendorRouterControlSpec(
            "ac_split_vendor_router_eta_window_sync_105",
            "eta_window_sync_reefertrunkline",
            "FEFO_LOT_LOCK_SPLITVENDORROUTER",
            "DurumWheat_SplitVendorRouter",
            75,
            1,
            1.15,
            94.0,
            "SplitVendorRouter_ReeferTrunkLine_eta_window_sync_Lot105"
        ));
        return rows;
    }

    public double computeSplitVendorRouterClosestHubAssignYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitVendorRouter.closest_hub_assign");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitVendorRouterColdAmbientSplitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitVendorRouter.cold_ambient_split");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitVendorRouterDeliveryFeeCapYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitVendorRouter.delivery_fee_cap");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitVendorRouterPartialCancelCalcYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitVendorRouter.partial_cancel_calc");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSplitVendorRouterEtaWindowSyncYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SplitVendorRouter.eta_window_sync");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
