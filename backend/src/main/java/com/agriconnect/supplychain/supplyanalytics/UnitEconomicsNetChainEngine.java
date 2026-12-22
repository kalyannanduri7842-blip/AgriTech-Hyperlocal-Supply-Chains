package com.agriconnect.supplychain.supplyanalytics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class UnitEconomicsNetChainEngine {

    public record UnitEconomicsNetControlSpec(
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

    public record UnitEconomicsNetComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<UnitEconomicsNetControlSpec> exceptionsFound
    ) {}

    private final Map<String, UnitEconomicsNetControlSpec> specLedger = new LinkedHashMap<>();

    public UnitEconomicsNetChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<UnitEconomicsNetControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public UnitEconomicsNetComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<UnitEconomicsNetControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new UnitEconomicsNetComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<UnitEconomicsNetControlSpec> loadHarvestStageSpecs() {
        List<UnitEconomicsNetControlSpec> rows = new ArrayList<>(22);
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_001",
            "gross_margin_kg_fpoaggregation",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            48,
            2,
            1.15,
            96.4,
            "UnitEconomicsNet_FpoAggregation_gross_margin_kg_Lot001"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_002",
            "coldchain_cost_kg_packhouseline",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            76,
            3,
            1.3,
            93.0,
            "UnitEconomicsNet_PackhouseLine_coldchain_cost_kg_Lot002"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_003",
            "lastmile_drop_cost_reefertrunkline",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            119,
            4,
            1.45,
            89.2,
            "UnitEconomicsNet_ReeferTrunkLine_lastmile_drop_cost_Lot003"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_004",
            "crate_amort_unit_hyperlocaldarkstore",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            172,
            5,
            1.6,
            84.7,
            "UnitEconomicsNet_HyperlocalDarkStore_crate_amort_unit_Lot004"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_005",
            "contribution_pct_horecakitchensupply",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            235,
            1,
            1.75,
            80.2,
            "UnitEconomicsNet_HorecaKitchenSupply_contribution_pct_Lot005"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_006",
            "gross_margin_kg_mandispotauction",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            48,
            2,
            1.9,
            97.0,
            "UnitEconomicsNet_MandiSpotAuction_gross_margin_kg_Lot006"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_007",
            "coldchain_cost_kg_pulpprocessingdiv",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            66,
            3,
            2.05,
            96.4,
            "UnitEconomicsNet_PulpProcessingDiv_coldchain_cost_kg_Lot007"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_008",
            "lastmile_drop_cost_villagecollection",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            94,
            4,
            1.0,
            93.0,
            "UnitEconomicsNet_VillageCollection_lastmile_drop_cost_Lot008"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_009",
            "crate_amort_unit_hydrocoolingbay",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            137,
            5,
            1.15,
            89.2,
            "UnitEconomicsNet_HydroCoolingBay_crate_amort_unit_Lot009"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_010",
            "contribution_pct_controlledatmos",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            190,
            1,
            1.3,
            84.7,
            "UnitEconomicsNet_ControlledAtmos_contribution_pct_Lot010"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_011",
            "gross_margin_kg_citycrossdock",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            253,
            2,
            1.45,
            80.2,
            "UnitEconomicsNet_CityCrossDock_gross_margin_kg_Lot011"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_012",
            "coldchain_cost_kg_kiranamorningdrop",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            66,
            3,
            1.6,
            97.0,
            "UnitEconomicsNet_KiranaMorningDrop_coldchain_cost_kg_Lot012"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_013",
            "lastmile_drop_cost_directharvestbox",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            84,
            4,
            1.75,
            96.4,
            "UnitEconomicsNet_DirectHarvestBox_lastmile_drop_cost_Lot013"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_014",
            "crate_amort_unit_exportphytolane",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            112,
            5,
            1.9,
            93.0,
            "UnitEconomicsNet_ExportPhytoLane_crate_amort_unit_Lot014"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_015",
            "contribution_pct_foodbankrecovery",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            155,
            1,
            2.05,
            89.2,
            "UnitEconomicsNet_FoodBankRecovery_contribution_pct_Lot015"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_016",
            "gross_margin_kg_fpoaggregation",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            208,
            2,
            1.0,
            84.7,
            "UnitEconomicsNet_FpoAggregation_gross_margin_kg_Lot016"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_017",
            "coldchain_cost_kg_packhouseline",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            271,
            3,
            1.15,
            80.2,
            "UnitEconomicsNet_PackhouseLine_coldchain_cost_kg_Lot017"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_018",
            "lastmile_drop_cost_reefertrunkline",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            84,
            4,
            1.3,
            97.0,
            "UnitEconomicsNet_ReeferTrunkLine_lastmile_drop_cost_Lot018"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_019",
            "crate_amort_unit_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            45,
            5,
            1.45,
            96.4,
            "UnitEconomicsNet_HyperlocalDarkStore_crate_amort_unit_Lot019"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_020",
            "contribution_pct_horecakitchensupply",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            73,
            1,
            1.6,
            93.0,
            "UnitEconomicsNet_HorecaKitchenSupply_contribution_pct_Lot020"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_021",
            "gross_margin_kg_mandispotauction",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            116,
            2,
            1.75,
            89.2,
            "UnitEconomicsNet_MandiSpotAuction_gross_margin_kg_Lot021"
        ));
        return rows;
    }

    private static List<UnitEconomicsNetControlSpec> loadSortingStageSpecs() {
        List<UnitEconomicsNetControlSpec> rows = new ArrayList<>(22);
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_022",
            "coldchain_cost_kg_hyperlocaldarkstore",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "TableGrapes_UnitEconomicsNet",
            229,
            3,
            1.9,
            81.4,
            "UnitEconomicsNet_HyperlocalDarkStore_coldchain_cost_kg_Lot022"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_023",
            "lastmile_drop_cost_horecakitchensupply",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "HighOilGroundnut_UnitEconomicsNet",
            42,
            4,
            2.05,
            93.2,
            "UnitEconomicsNet_HorecaKitchenSupply_lastmile_drop_cost_Lot023"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_024",
            "crate_amort_unit_mandispotauction",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "LeafyGreens_UnitEconomicsNet",
            60,
            5,
            1.0,
            97.0,
            "UnitEconomicsNet_MandiSpotAuction_crate_amort_unit_Lot024"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_025",
            "contribution_pct_pulpprocessingdiv",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "BasmatiPaddy_UnitEconomicsNet",
            88,
            1,
            1.15,
            94.2,
            "UnitEconomicsNet_PulpProcessingDiv_contribution_pct_Lot025"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_026",
            "gross_margin_kg_villagecollection",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "ExoticBerries_UnitEconomicsNet",
            131,
            2,
            1.3,
            90.4,
            "UnitEconomicsNet_VillageCollection_gross_margin_kg_Lot026"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_027",
            "coldchain_cost_kg_hydrocoolingbay",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "TableGrapes_UnitEconomicsNet",
            184,
            3,
            1.45,
            85.9,
            "UnitEconomicsNet_HydroCoolingBay_coldchain_cost_kg_Lot027"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_028",
            "lastmile_drop_cost_controlledatmos",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "HighOilGroundnut_UnitEconomicsNet",
            247,
            4,
            1.6,
            81.4,
            "UnitEconomicsNet_ControlledAtmos_lastmile_drop_cost_Lot028"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_029",
            "crate_amort_unit_citycrossdock",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "LeafyGreens_UnitEconomicsNet",
            60,
            5,
            1.75,
            93.2,
            "UnitEconomicsNet_CityCrossDock_crate_amort_unit_Lot029"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_030",
            "contribution_pct_kiranamorningdrop",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "BasmatiPaddy_UnitEconomicsNet",
            78,
            1,
            1.9,
            97.0,
            "UnitEconomicsNet_KiranaMorningDrop_contribution_pct_Lot030"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_031",
            "gross_margin_kg_directharvestbox",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "ExoticBerries_UnitEconomicsNet",
            106,
            2,
            2.05,
            94.2,
            "UnitEconomicsNet_DirectHarvestBox_gross_margin_kg_Lot031"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_032",
            "coldchain_cost_kg_exportphytolane",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "TableGrapes_UnitEconomicsNet",
            149,
            3,
            1.0,
            90.4,
            "UnitEconomicsNet_ExportPhytoLane_coldchain_cost_kg_Lot032"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_033",
            "lastmile_drop_cost_foodbankrecovery",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "HighOilGroundnut_UnitEconomicsNet",
            202,
            4,
            1.15,
            85.9,
            "UnitEconomicsNet_FoodBankRecovery_lastmile_drop_cost_Lot033"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_034",
            "crate_amort_unit_fpoaggregation",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "LeafyGreens_UnitEconomicsNet",
            265,
            5,
            1.3,
            81.4,
            "UnitEconomicsNet_FpoAggregation_crate_amort_unit_Lot034"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_035",
            "contribution_pct_packhouseline",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "BasmatiPaddy_UnitEconomicsNet",
            78,
            1,
            1.45,
            93.2,
            "UnitEconomicsNet_PackhouseLine_contribution_pct_Lot035"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_036",
            "gross_margin_kg_reefertrunkline",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "ExoticBerries_UnitEconomicsNet",
            96,
            2,
            1.6,
            97.0,
            "UnitEconomicsNet_ReeferTrunkLine_gross_margin_kg_Lot036"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_037",
            "coldchain_cost_kg_hyperlocaldarkstore",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "TableGrapes_UnitEconomicsNet",
            124,
            3,
            1.75,
            94.2,
            "UnitEconomicsNet_HyperlocalDarkStore_coldchain_cost_kg_Lot037"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_038",
            "lastmile_drop_cost_horecakitchensupply",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "HighOilGroundnut_UnitEconomicsNet",
            110,
            4,
            1.9,
            90.4,
            "UnitEconomicsNet_HorecaKitchenSupply_lastmile_drop_cost_Lot038"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_039",
            "crate_amort_unit_mandispotauction",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "LeafyGreens_UnitEconomicsNet",
            163,
            5,
            2.05,
            85.9,
            "UnitEconomicsNet_MandiSpotAuction_crate_amort_unit_Lot039"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_040",
            "contribution_pct_pulpprocessingdiv",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "BasmatiPaddy_UnitEconomicsNet",
            226,
            1,
            1.0,
            81.4,
            "UnitEconomicsNet_PulpProcessingDiv_contribution_pct_Lot040"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_041",
            "gross_margin_kg_villagecollection",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "ExoticBerries_UnitEconomicsNet",
            39,
            2,
            1.15,
            93.2,
            "UnitEconomicsNet_VillageCollection_gross_margin_kg_Lot041"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_042",
            "coldchain_cost_kg_hydrocoolingbay",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "TableGrapes_UnitEconomicsNet",
            57,
            3,
            1.3,
            97.0,
            "UnitEconomicsNet_HydroCoolingBay_coldchain_cost_kg_Lot042"
        ));
        return rows;
    }

    private static List<UnitEconomicsNetControlSpec> loadColdTransitStageSpecs() {
        List<UnitEconomicsNetControlSpec> rows = new ArrayList<>(22);
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_043",
            "lastmile_drop_cost_pulpprocessingdiv",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            125,
            4,
            1.45,
            91.6,
            "UnitEconomicsNet_PulpProcessingDiv_lastmile_drop_cost_Lot043"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_044",
            "crate_amort_unit_villagecollection",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            178,
            5,
            1.6,
            87.1,
            "UnitEconomicsNet_VillageCollection_crate_amort_unit_Lot044"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_045",
            "contribution_pct_hydrocoolingbay",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            241,
            1,
            1.75,
            82.6,
            "UnitEconomicsNet_HydroCoolingBay_contribution_pct_Lot045"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_046",
            "gross_margin_kg_controlledatmos",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            54,
            2,
            1.9,
            94.4,
            "UnitEconomicsNet_ControlledAtmos_gross_margin_kg_Lot046"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_047",
            "coldchain_cost_kg_citycrossdock",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            72,
            3,
            2.05,
            91.6,
            "UnitEconomicsNet_CityCrossDock_coldchain_cost_kg_Lot047"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_048",
            "lastmile_drop_cost_kiranamorningdrop",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            100,
            4,
            1.0,
            95.4,
            "UnitEconomicsNet_KiranaMorningDrop_lastmile_drop_cost_Lot048"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_049",
            "crate_amort_unit_directharvestbox",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            143,
            5,
            1.15,
            91.6,
            "UnitEconomicsNet_DirectHarvestBox_crate_amort_unit_Lot049"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_050",
            "contribution_pct_exportphytolane",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            196,
            1,
            1.3,
            87.1,
            "UnitEconomicsNet_ExportPhytoLane_contribution_pct_Lot050"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_051",
            "gross_margin_kg_foodbankrecovery",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            259,
            2,
            1.45,
            82.6,
            "UnitEconomicsNet_FoodBankRecovery_gross_margin_kg_Lot051"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_052",
            "coldchain_cost_kg_fpoaggregation",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            72,
            3,
            1.6,
            94.4,
            "UnitEconomicsNet_FpoAggregation_coldchain_cost_kg_Lot052"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_053",
            "lastmile_drop_cost_packhouseline",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            90,
            4,
            1.75,
            91.6,
            "UnitEconomicsNet_PackhouseLine_lastmile_drop_cost_Lot053"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_054",
            "crate_amort_unit_reefertrunkline",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            118,
            5,
            1.9,
            95.4,
            "UnitEconomicsNet_ReeferTrunkLine_crate_amort_unit_Lot054"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_055",
            "contribution_pct_hyperlocaldarkstore",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            161,
            1,
            2.05,
            91.6,
            "UnitEconomicsNet_HyperlocalDarkStore_contribution_pct_Lot055"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_056",
            "gross_margin_kg_horecakitchensupply",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            214,
            2,
            1.0,
            87.1,
            "UnitEconomicsNet_HorecaKitchenSupply_gross_margin_kg_Lot056"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_057",
            "coldchain_cost_kg_mandispotauction",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            220,
            3,
            1.15,
            82.6,
            "UnitEconomicsNet_MandiSpotAuction_coldchain_cost_kg_Lot057"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_058",
            "lastmile_drop_cost_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            33,
            4,
            1.3,
            94.4,
            "UnitEconomicsNet_PulpProcessingDiv_lastmile_drop_cost_Lot058"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_059",
            "crate_amort_unit_villagecollection",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            51,
            5,
            1.45,
            91.6,
            "UnitEconomicsNet_VillageCollection_crate_amort_unit_Lot059"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_060",
            "contribution_pct_hydrocoolingbay",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            79,
            1,
            1.6,
            95.4,
            "UnitEconomicsNet_HydroCoolingBay_contribution_pct_Lot060"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_061",
            "gross_margin_kg_controlledatmos",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            122,
            2,
            1.75,
            91.6,
            "UnitEconomicsNet_ControlledAtmos_gross_margin_kg_Lot061"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_062",
            "coldchain_cost_kg_citycrossdock",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            175,
            3,
            1.9,
            87.1,
            "UnitEconomicsNet_CityCrossDock_coldchain_cost_kg_Lot062"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_063",
            "lastmile_drop_cost_kiranamorningdrop",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            238,
            4,
            2.05,
            82.6,
            "UnitEconomicsNet_KiranaMorningDrop_lastmile_drop_cost_Lot063"
        ));
        return rows;
    }

    private static List<UnitEconomicsNetControlSpec> loadDarkStoreStageSpecs() {
        List<UnitEconomicsNetControlSpec> rows = new ArrayList<>(22);
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_064",
            "crate_amort_unit_controlledatmos",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "BasmatiPaddy_UnitEconomicsNet",
            66,
            5,
            1.0,
            92.8,
            "UnitEconomicsNet_ControlledAtmos_crate_amort_unit_Lot064"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_065",
            "contribution_pct_citycrossdock",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "ExoticBerries_UnitEconomicsNet",
            94,
            1,
            1.15,
            89.4,
            "UnitEconomicsNet_CityCrossDock_contribution_pct_Lot065"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_066",
            "gross_margin_kg_kiranamorningdrop",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "TableGrapes_UnitEconomicsNet",
            137,
            2,
            1.3,
            92.8,
            "UnitEconomicsNet_KiranaMorningDrop_gross_margin_kg_Lot066"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_067",
            "coldchain_cost_kg_directharvestbox",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "HighOilGroundnut_UnitEconomicsNet",
            190,
            3,
            1.45,
            88.3,
            "UnitEconomicsNet_DirectHarvestBox_coldchain_cost_kg_Lot067"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_068",
            "lastmile_drop_cost_exportphytolane",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "LeafyGreens_UnitEconomicsNet",
            253,
            4,
            1.6,
            83.8,
            "UnitEconomicsNet_ExportPhytoLane_lastmile_drop_cost_Lot068"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_069",
            "crate_amort_unit_foodbankrecovery",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "BasmatiPaddy_UnitEconomicsNet",
            66,
            5,
            1.75,
            95.6,
            "UnitEconomicsNet_FoodBankRecovery_crate_amort_unit_Lot069"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_070",
            "contribution_pct_fpoaggregation",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "ExoticBerries_UnitEconomicsNet",
            84,
            1,
            1.9,
            92.8,
            "UnitEconomicsNet_FpoAggregation_contribution_pct_Lot070"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_071",
            "gross_margin_kg_packhouseline",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "TableGrapes_UnitEconomicsNet",
            112,
            2,
            2.05,
            89.4,
            "UnitEconomicsNet_PackhouseLine_gross_margin_kg_Lot071"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_072",
            "coldchain_cost_kg_reefertrunkline",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "HighOilGroundnut_UnitEconomicsNet",
            155,
            3,
            1.0,
            92.8,
            "UnitEconomicsNet_ReeferTrunkLine_coldchain_cost_kg_Lot072"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_073",
            "lastmile_drop_cost_hyperlocaldarkstore",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "LeafyGreens_UnitEconomicsNet",
            208,
            4,
            1.15,
            88.3,
            "UnitEconomicsNet_HyperlocalDarkStore_lastmile_drop_cost_Lot073"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_074",
            "crate_amort_unit_horecakitchensupply",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "BasmatiPaddy_UnitEconomicsNet",
            271,
            5,
            1.3,
            83.8,
            "UnitEconomicsNet_HorecaKitchenSupply_crate_amort_unit_Lot074"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_075",
            "contribution_pct_mandispotauction",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "ExoticBerries_UnitEconomicsNet",
            84,
            1,
            1.45,
            95.6,
            "UnitEconomicsNet_MandiSpotAuction_contribution_pct_Lot075"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_076",
            "gross_margin_kg_pulpprocessingdiv",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "TableGrapes_UnitEconomicsNet",
            45,
            2,
            1.6,
            92.8,
            "UnitEconomicsNet_PulpProcessingDiv_gross_margin_kg_Lot076"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_077",
            "coldchain_cost_kg_villagecollection",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "HighOilGroundnut_UnitEconomicsNet",
            73,
            3,
            1.75,
            89.4,
            "UnitEconomicsNet_VillageCollection_coldchain_cost_kg_Lot077"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_078",
            "lastmile_drop_cost_hydrocoolingbay",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "LeafyGreens_UnitEconomicsNet",
            116,
            4,
            1.9,
            92.8,
            "UnitEconomicsNet_HydroCoolingBay_lastmile_drop_cost_Lot078"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_079",
            "crate_amort_unit_controlledatmos",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "BasmatiPaddy_UnitEconomicsNet",
            169,
            5,
            2.05,
            88.3,
            "UnitEconomicsNet_ControlledAtmos_crate_amort_unit_Lot079"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_080",
            "contribution_pct_citycrossdock",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "ExoticBerries_UnitEconomicsNet",
            232,
            1,
            1.0,
            83.8,
            "UnitEconomicsNet_CityCrossDock_contribution_pct_Lot080"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_081",
            "gross_margin_kg_kiranamorningdrop",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "TableGrapes_UnitEconomicsNet",
            45,
            2,
            1.15,
            95.6,
            "UnitEconomicsNet_KiranaMorningDrop_gross_margin_kg_Lot081"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_082",
            "coldchain_cost_kg_directharvestbox",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "HighOilGroundnut_UnitEconomicsNet",
            63,
            3,
            1.3,
            92.8,
            "UnitEconomicsNet_DirectHarvestBox_coldchain_cost_kg_Lot082"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_083",
            "lastmile_drop_cost_exportphytolane",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "LeafyGreens_UnitEconomicsNet",
            91,
            4,
            1.45,
            89.4,
            "UnitEconomicsNet_ExportPhytoLane_lastmile_drop_cost_Lot083"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_084",
            "crate_amort_unit_foodbankrecovery",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "BasmatiPaddy_UnitEconomicsNet",
            134,
            5,
            1.6,
            92.8,
            "UnitEconomicsNet_FoodBankRecovery_crate_amort_unit_Lot084"
        ));
        return rows;
    }

    private static List<UnitEconomicsNetControlSpec> loadSettlementStageSpecs() {
        List<UnitEconomicsNetControlSpec> rows = new ArrayList<>(22);
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_085",
            "contribution_pct_directharvestbox",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            247,
            1,
            1.75,
            85.0,
            "UnitEconomicsNet_DirectHarvestBox_contribution_pct_Lot085"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_086",
            "gross_margin_kg_exportphytolane",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            60,
            2,
            1.9,
            96.8,
            "UnitEconomicsNet_ExportPhytoLane_gross_margin_kg_Lot086"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_087",
            "coldchain_cost_kg_foodbankrecovery",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            78,
            3,
            2.05,
            94.0,
            "UnitEconomicsNet_FoodBankRecovery_coldchain_cost_kg_Lot087"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_088",
            "lastmile_drop_cost_fpoaggregation",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            106,
            4,
            1.0,
            90.6,
            "UnitEconomicsNet_FpoAggregation_lastmile_drop_cost_Lot088"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_089",
            "crate_amort_unit_packhouseline",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            149,
            5,
            1.15,
            86.8,
            "UnitEconomicsNet_PackhouseLine_crate_amort_unit_Lot089"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_090",
            "contribution_pct_reefertrunkline",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            202,
            1,
            1.3,
            89.5,
            "UnitEconomicsNet_ReeferTrunkLine_contribution_pct_Lot090"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_091",
            "gross_margin_kg_hyperlocaldarkstore",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            265,
            2,
            1.45,
            85.0,
            "UnitEconomicsNet_HyperlocalDarkStore_gross_margin_kg_Lot091"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_092",
            "coldchain_cost_kg_horecakitchensupply",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            78,
            3,
            1.6,
            96.8,
            "UnitEconomicsNet_HorecaKitchenSupply_coldchain_cost_kg_Lot092"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_093",
            "lastmile_drop_cost_mandispotauction",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            96,
            4,
            1.75,
            94.0,
            "UnitEconomicsNet_MandiSpotAuction_lastmile_drop_cost_Lot093"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_094",
            "crate_amort_unit_pulpprocessingdiv",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            124,
            5,
            1.9,
            90.6,
            "UnitEconomicsNet_PulpProcessingDiv_crate_amort_unit_Lot094"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_095",
            "contribution_pct_villagecollection",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            110,
            1,
            2.05,
            86.8,
            "UnitEconomicsNet_VillageCollection_contribution_pct_Lot095"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_096",
            "gross_margin_kg_hydrocoolingbay",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            163,
            2,
            1.0,
            89.5,
            "UnitEconomicsNet_HydroCoolingBay_gross_margin_kg_Lot096"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_097",
            "coldchain_cost_kg_controlledatmos",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            226,
            3,
            1.15,
            85.0,
            "UnitEconomicsNet_ControlledAtmos_coldchain_cost_kg_Lot097"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_098",
            "lastmile_drop_cost_citycrossdock",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            39,
            4,
            1.3,
            96.8,
            "UnitEconomicsNet_CityCrossDock_lastmile_drop_cost_Lot098"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_099",
            "crate_amort_unit_kiranamorningdrop",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            57,
            5,
            1.45,
            94.0,
            "UnitEconomicsNet_KiranaMorningDrop_crate_amort_unit_Lot099"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_100",
            "contribution_pct_directharvestbox",
            "UPI_T1_SETTLE_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            85,
            1,
            1.6,
            90.6,
            "UnitEconomicsNet_DirectHarvestBox_contribution_pct_Lot100"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_gross_margin_kg_101",
            "gross_margin_kg_exportphytolane",
            "IOT_LORA_POLL_UNITECONOMICSNET",
            "SpiceCardamom_UnitEconomicsNet",
            128,
            2,
            1.75,
            86.8,
            "UnitEconomicsNet_ExportPhytoLane_gross_margin_kg_Lot101"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_coldchain_cost_kg_102",
            "coldchain_cost_kg_foodbankrecovery",
            "VRP_MILK_RUN_UNITECONOMICSNET",
            "CitrusOrchards_UnitEconomicsNet",
            181,
            3,
            1.9,
            89.5,
            "UnitEconomicsNet_FoodBankRecovery_coldchain_cost_kg_Lot102"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_lastmile_drop_cost_103",
            "lastmile_drop_cost_fpoaggregation",
            "COA_MRL_ASSAY_UNITECONOMICSNET",
            "A2DairyColdChain_UnitEconomicsNet",
            244,
            4,
            2.05,
            85.0,
            "UnitEconomicsNet_FpoAggregation_lastmile_drop_cost_Lot103"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_crate_amort_unit_104",
            "crate_amort_unit_packhouseline",
            "COLD_CHAIN_2_4C_UNITECONOMICSNET",
            "SolanaceousVeg_UnitEconomicsNet",
            57,
            5,
            1.0,
            96.8,
            "UnitEconomicsNet_PackhouseLine_crate_amort_unit_Lot104"
        ));
        rows.add(new UnitEconomicsNetControlSpec(
            "ac_unit_economics_net_contribution_pct_105",
            "contribution_pct_reefertrunkline",
            "FEFO_LOT_LOCK_UNITECONOMICSNET",
            "DurumWheat_UnitEconomicsNet",
            75,
            1,
            1.15,
            94.0,
            "UnitEconomicsNet_ReeferTrunkLine_contribution_pct_Lot105"
        ));
        return rows;
    }

    public double computeUnitEconomicsNetGrossMarginKgYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for UnitEconomicsNet.gross_margin_kg");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeUnitEconomicsNetColdchainCostKgYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for UnitEconomicsNet.coldchain_cost_kg");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeUnitEconomicsNetLastmileDropCostYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for UnitEconomicsNet.lastmile_drop_cost");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeUnitEconomicsNetCrateAmortUnitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for UnitEconomicsNet.crate_amort_unit");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeUnitEconomicsNetContributionPctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for UnitEconomicsNet.contribution_pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
