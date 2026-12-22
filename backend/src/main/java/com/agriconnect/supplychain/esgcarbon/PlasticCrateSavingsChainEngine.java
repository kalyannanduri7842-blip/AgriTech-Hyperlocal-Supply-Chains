package com.agriconnect.supplychain.esgcarbon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PlasticCrateSavingsChainEngine {

    public record PlasticCrateSavingsControlSpec(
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

    public record PlasticCrateSavingsComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<PlasticCrateSavingsControlSpec> exceptionsFound
    ) {}

    private final Map<String, PlasticCrateSavingsControlSpec> specLedger = new LinkedHashMap<>();

    public PlasticCrateSavingsChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<PlasticCrateSavingsControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public PlasticCrateSavingsComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<PlasticCrateSavingsControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new PlasticCrateSavingsComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<PlasticCrateSavingsControlSpec> loadHarvestStageSpecs() {
        List<PlasticCrateSavingsControlSpec> rows = new ArrayList<>(22);
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_001",
            "single_use_avoided_fpoaggregation",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            48,
            2,
            1.15,
            96.4,
            "PlasticCrateSavings_FpoAggregation_single_use_avoided_Lot001"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_002",
            "rpc_reuse_cycles_packhouseline",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            76,
            3,
            1.3,
            93.0,
            "PlasticCrateSavings_PackhouseLine_rpc_reuse_cycles_Lot002"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_003",
            "jute_liner_ratio_reefertrunkline",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            119,
            4,
            1.45,
            89.2,
            "PlasticCrateSavings_ReeferTrunkLine_jute_liner_ratio_Lot003"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_004",
            "zero_landfill_kg_hyperlocaldarkstore",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            172,
            5,
            1.6,
            84.7,
            "PlasticCrateSavings_HyperlocalDarkStore_zero_landfill_kg_Lot004"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_005",
            "retailer_esg_pdf_horecakitchensupply",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            235,
            1,
            1.75,
            80.2,
            "PlasticCrateSavings_HorecaKitchenSupply_retailer_esg_pdf_Lot005"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_006",
            "single_use_avoided_mandispotauction",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            48,
            2,
            1.9,
            97.0,
            "PlasticCrateSavings_MandiSpotAuction_single_use_avoided_Lot006"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_007",
            "rpc_reuse_cycles_pulpprocessingdiv",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            66,
            3,
            2.05,
            96.4,
            "PlasticCrateSavings_PulpProcessingDiv_rpc_reuse_cycles_Lot007"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_008",
            "jute_liner_ratio_villagecollection",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            94,
            4,
            1.0,
            93.0,
            "PlasticCrateSavings_VillageCollection_jute_liner_ratio_Lot008"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_009",
            "zero_landfill_kg_hydrocoolingbay",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            137,
            5,
            1.15,
            89.2,
            "PlasticCrateSavings_HydroCoolingBay_zero_landfill_kg_Lot009"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_010",
            "retailer_esg_pdf_controlledatmos",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            190,
            1,
            1.3,
            84.7,
            "PlasticCrateSavings_ControlledAtmos_retailer_esg_pdf_Lot010"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_011",
            "single_use_avoided_citycrossdock",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            253,
            2,
            1.45,
            80.2,
            "PlasticCrateSavings_CityCrossDock_single_use_avoided_Lot011"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_012",
            "rpc_reuse_cycles_kiranamorningdrop",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            66,
            3,
            1.6,
            97.0,
            "PlasticCrateSavings_KiranaMorningDrop_rpc_reuse_cycles_Lot012"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_013",
            "jute_liner_ratio_directharvestbox",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            84,
            4,
            1.75,
            96.4,
            "PlasticCrateSavings_DirectHarvestBox_jute_liner_ratio_Lot013"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_014",
            "zero_landfill_kg_exportphytolane",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            112,
            5,
            1.9,
            93.0,
            "PlasticCrateSavings_ExportPhytoLane_zero_landfill_kg_Lot014"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_015",
            "retailer_esg_pdf_foodbankrecovery",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            155,
            1,
            2.05,
            89.2,
            "PlasticCrateSavings_FoodBankRecovery_retailer_esg_pdf_Lot015"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_016",
            "single_use_avoided_fpoaggregation",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            208,
            2,
            1.0,
            84.7,
            "PlasticCrateSavings_FpoAggregation_single_use_avoided_Lot016"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_017",
            "rpc_reuse_cycles_packhouseline",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            271,
            3,
            1.15,
            80.2,
            "PlasticCrateSavings_PackhouseLine_rpc_reuse_cycles_Lot017"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_018",
            "jute_liner_ratio_reefertrunkline",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            84,
            4,
            1.3,
            97.0,
            "PlasticCrateSavings_ReeferTrunkLine_jute_liner_ratio_Lot018"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_019",
            "zero_landfill_kg_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            45,
            5,
            1.45,
            96.4,
            "PlasticCrateSavings_HyperlocalDarkStore_zero_landfill_kg_Lot019"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_020",
            "retailer_esg_pdf_horecakitchensupply",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            73,
            1,
            1.6,
            93.0,
            "PlasticCrateSavings_HorecaKitchenSupply_retailer_esg_pdf_Lot020"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_021",
            "single_use_avoided_mandispotauction",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            116,
            2,
            1.75,
            89.2,
            "PlasticCrateSavings_MandiSpotAuction_single_use_avoided_Lot021"
        ));
        return rows;
    }

    private static List<PlasticCrateSavingsControlSpec> loadSortingStageSpecs() {
        List<PlasticCrateSavingsControlSpec> rows = new ArrayList<>(22);
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_022",
            "rpc_reuse_cycles_hyperlocaldarkstore",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "TableGrapes_PlasticCrateSavings",
            229,
            3,
            1.9,
            81.4,
            "PlasticCrateSavings_HyperlocalDarkStore_rpc_reuse_cycles_Lot022"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_023",
            "jute_liner_ratio_horecakitchensupply",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "HighOilGroundnut_PlasticCrateSavings",
            42,
            4,
            2.05,
            93.2,
            "PlasticCrateSavings_HorecaKitchenSupply_jute_liner_ratio_Lot023"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_024",
            "zero_landfill_kg_mandispotauction",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "LeafyGreens_PlasticCrateSavings",
            60,
            5,
            1.0,
            97.0,
            "PlasticCrateSavings_MandiSpotAuction_zero_landfill_kg_Lot024"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_025",
            "retailer_esg_pdf_pulpprocessingdiv",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "BasmatiPaddy_PlasticCrateSavings",
            88,
            1,
            1.15,
            94.2,
            "PlasticCrateSavings_PulpProcessingDiv_retailer_esg_pdf_Lot025"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_026",
            "single_use_avoided_villagecollection",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "ExoticBerries_PlasticCrateSavings",
            131,
            2,
            1.3,
            90.4,
            "PlasticCrateSavings_VillageCollection_single_use_avoided_Lot026"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_027",
            "rpc_reuse_cycles_hydrocoolingbay",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "TableGrapes_PlasticCrateSavings",
            184,
            3,
            1.45,
            85.9,
            "PlasticCrateSavings_HydroCoolingBay_rpc_reuse_cycles_Lot027"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_028",
            "jute_liner_ratio_controlledatmos",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "HighOilGroundnut_PlasticCrateSavings",
            247,
            4,
            1.6,
            81.4,
            "PlasticCrateSavings_ControlledAtmos_jute_liner_ratio_Lot028"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_029",
            "zero_landfill_kg_citycrossdock",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "LeafyGreens_PlasticCrateSavings",
            60,
            5,
            1.75,
            93.2,
            "PlasticCrateSavings_CityCrossDock_zero_landfill_kg_Lot029"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_030",
            "retailer_esg_pdf_kiranamorningdrop",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "BasmatiPaddy_PlasticCrateSavings",
            78,
            1,
            1.9,
            97.0,
            "PlasticCrateSavings_KiranaMorningDrop_retailer_esg_pdf_Lot030"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_031",
            "single_use_avoided_directharvestbox",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "ExoticBerries_PlasticCrateSavings",
            106,
            2,
            2.05,
            94.2,
            "PlasticCrateSavings_DirectHarvestBox_single_use_avoided_Lot031"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_032",
            "rpc_reuse_cycles_exportphytolane",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "TableGrapes_PlasticCrateSavings",
            149,
            3,
            1.0,
            90.4,
            "PlasticCrateSavings_ExportPhytoLane_rpc_reuse_cycles_Lot032"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_033",
            "jute_liner_ratio_foodbankrecovery",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "HighOilGroundnut_PlasticCrateSavings",
            202,
            4,
            1.15,
            85.9,
            "PlasticCrateSavings_FoodBankRecovery_jute_liner_ratio_Lot033"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_034",
            "zero_landfill_kg_fpoaggregation",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "LeafyGreens_PlasticCrateSavings",
            265,
            5,
            1.3,
            81.4,
            "PlasticCrateSavings_FpoAggregation_zero_landfill_kg_Lot034"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_035",
            "retailer_esg_pdf_packhouseline",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "BasmatiPaddy_PlasticCrateSavings",
            78,
            1,
            1.45,
            93.2,
            "PlasticCrateSavings_PackhouseLine_retailer_esg_pdf_Lot035"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_036",
            "single_use_avoided_reefertrunkline",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "ExoticBerries_PlasticCrateSavings",
            96,
            2,
            1.6,
            97.0,
            "PlasticCrateSavings_ReeferTrunkLine_single_use_avoided_Lot036"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_037",
            "rpc_reuse_cycles_hyperlocaldarkstore",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "TableGrapes_PlasticCrateSavings",
            124,
            3,
            1.75,
            94.2,
            "PlasticCrateSavings_HyperlocalDarkStore_rpc_reuse_cycles_Lot037"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_038",
            "jute_liner_ratio_horecakitchensupply",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "HighOilGroundnut_PlasticCrateSavings",
            110,
            4,
            1.9,
            90.4,
            "PlasticCrateSavings_HorecaKitchenSupply_jute_liner_ratio_Lot038"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_039",
            "zero_landfill_kg_mandispotauction",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "LeafyGreens_PlasticCrateSavings",
            163,
            5,
            2.05,
            85.9,
            "PlasticCrateSavings_MandiSpotAuction_zero_landfill_kg_Lot039"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_040",
            "retailer_esg_pdf_pulpprocessingdiv",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "BasmatiPaddy_PlasticCrateSavings",
            226,
            1,
            1.0,
            81.4,
            "PlasticCrateSavings_PulpProcessingDiv_retailer_esg_pdf_Lot040"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_041",
            "single_use_avoided_villagecollection",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "ExoticBerries_PlasticCrateSavings",
            39,
            2,
            1.15,
            93.2,
            "PlasticCrateSavings_VillageCollection_single_use_avoided_Lot041"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_042",
            "rpc_reuse_cycles_hydrocoolingbay",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "TableGrapes_PlasticCrateSavings",
            57,
            3,
            1.3,
            97.0,
            "PlasticCrateSavings_HydroCoolingBay_rpc_reuse_cycles_Lot042"
        ));
        return rows;
    }

    private static List<PlasticCrateSavingsControlSpec> loadColdTransitStageSpecs() {
        List<PlasticCrateSavingsControlSpec> rows = new ArrayList<>(22);
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_043",
            "jute_liner_ratio_pulpprocessingdiv",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            125,
            4,
            1.45,
            91.6,
            "PlasticCrateSavings_PulpProcessingDiv_jute_liner_ratio_Lot043"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_044",
            "zero_landfill_kg_villagecollection",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            178,
            5,
            1.6,
            87.1,
            "PlasticCrateSavings_VillageCollection_zero_landfill_kg_Lot044"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_045",
            "retailer_esg_pdf_hydrocoolingbay",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            241,
            1,
            1.75,
            82.6,
            "PlasticCrateSavings_HydroCoolingBay_retailer_esg_pdf_Lot045"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_046",
            "single_use_avoided_controlledatmos",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            54,
            2,
            1.9,
            94.4,
            "PlasticCrateSavings_ControlledAtmos_single_use_avoided_Lot046"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_047",
            "rpc_reuse_cycles_citycrossdock",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            72,
            3,
            2.05,
            91.6,
            "PlasticCrateSavings_CityCrossDock_rpc_reuse_cycles_Lot047"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_048",
            "jute_liner_ratio_kiranamorningdrop",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            100,
            4,
            1.0,
            95.4,
            "PlasticCrateSavings_KiranaMorningDrop_jute_liner_ratio_Lot048"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_049",
            "zero_landfill_kg_directharvestbox",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            143,
            5,
            1.15,
            91.6,
            "PlasticCrateSavings_DirectHarvestBox_zero_landfill_kg_Lot049"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_050",
            "retailer_esg_pdf_exportphytolane",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            196,
            1,
            1.3,
            87.1,
            "PlasticCrateSavings_ExportPhytoLane_retailer_esg_pdf_Lot050"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_051",
            "single_use_avoided_foodbankrecovery",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            259,
            2,
            1.45,
            82.6,
            "PlasticCrateSavings_FoodBankRecovery_single_use_avoided_Lot051"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_052",
            "rpc_reuse_cycles_fpoaggregation",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            72,
            3,
            1.6,
            94.4,
            "PlasticCrateSavings_FpoAggregation_rpc_reuse_cycles_Lot052"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_053",
            "jute_liner_ratio_packhouseline",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            90,
            4,
            1.75,
            91.6,
            "PlasticCrateSavings_PackhouseLine_jute_liner_ratio_Lot053"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_054",
            "zero_landfill_kg_reefertrunkline",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            118,
            5,
            1.9,
            95.4,
            "PlasticCrateSavings_ReeferTrunkLine_zero_landfill_kg_Lot054"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_055",
            "retailer_esg_pdf_hyperlocaldarkstore",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            161,
            1,
            2.05,
            91.6,
            "PlasticCrateSavings_HyperlocalDarkStore_retailer_esg_pdf_Lot055"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_056",
            "single_use_avoided_horecakitchensupply",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            214,
            2,
            1.0,
            87.1,
            "PlasticCrateSavings_HorecaKitchenSupply_single_use_avoided_Lot056"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_057",
            "rpc_reuse_cycles_mandispotauction",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            220,
            3,
            1.15,
            82.6,
            "PlasticCrateSavings_MandiSpotAuction_rpc_reuse_cycles_Lot057"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_058",
            "jute_liner_ratio_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            33,
            4,
            1.3,
            94.4,
            "PlasticCrateSavings_PulpProcessingDiv_jute_liner_ratio_Lot058"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_059",
            "zero_landfill_kg_villagecollection",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            51,
            5,
            1.45,
            91.6,
            "PlasticCrateSavings_VillageCollection_zero_landfill_kg_Lot059"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_060",
            "retailer_esg_pdf_hydrocoolingbay",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            79,
            1,
            1.6,
            95.4,
            "PlasticCrateSavings_HydroCoolingBay_retailer_esg_pdf_Lot060"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_061",
            "single_use_avoided_controlledatmos",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            122,
            2,
            1.75,
            91.6,
            "PlasticCrateSavings_ControlledAtmos_single_use_avoided_Lot061"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_062",
            "rpc_reuse_cycles_citycrossdock",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            175,
            3,
            1.9,
            87.1,
            "PlasticCrateSavings_CityCrossDock_rpc_reuse_cycles_Lot062"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_063",
            "jute_liner_ratio_kiranamorningdrop",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            238,
            4,
            2.05,
            82.6,
            "PlasticCrateSavings_KiranaMorningDrop_jute_liner_ratio_Lot063"
        ));
        return rows;
    }

    private static List<PlasticCrateSavingsControlSpec> loadDarkStoreStageSpecs() {
        List<PlasticCrateSavingsControlSpec> rows = new ArrayList<>(22);
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_064",
            "zero_landfill_kg_controlledatmos",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "BasmatiPaddy_PlasticCrateSavings",
            66,
            5,
            1.0,
            92.8,
            "PlasticCrateSavings_ControlledAtmos_zero_landfill_kg_Lot064"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_065",
            "retailer_esg_pdf_citycrossdock",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "ExoticBerries_PlasticCrateSavings",
            94,
            1,
            1.15,
            89.4,
            "PlasticCrateSavings_CityCrossDock_retailer_esg_pdf_Lot065"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_066",
            "single_use_avoided_kiranamorningdrop",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "TableGrapes_PlasticCrateSavings",
            137,
            2,
            1.3,
            92.8,
            "PlasticCrateSavings_KiranaMorningDrop_single_use_avoided_Lot066"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_067",
            "rpc_reuse_cycles_directharvestbox",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "HighOilGroundnut_PlasticCrateSavings",
            190,
            3,
            1.45,
            88.3,
            "PlasticCrateSavings_DirectHarvestBox_rpc_reuse_cycles_Lot067"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_068",
            "jute_liner_ratio_exportphytolane",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "LeafyGreens_PlasticCrateSavings",
            253,
            4,
            1.6,
            83.8,
            "PlasticCrateSavings_ExportPhytoLane_jute_liner_ratio_Lot068"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_069",
            "zero_landfill_kg_foodbankrecovery",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "BasmatiPaddy_PlasticCrateSavings",
            66,
            5,
            1.75,
            95.6,
            "PlasticCrateSavings_FoodBankRecovery_zero_landfill_kg_Lot069"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_070",
            "retailer_esg_pdf_fpoaggregation",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "ExoticBerries_PlasticCrateSavings",
            84,
            1,
            1.9,
            92.8,
            "PlasticCrateSavings_FpoAggregation_retailer_esg_pdf_Lot070"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_071",
            "single_use_avoided_packhouseline",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "TableGrapes_PlasticCrateSavings",
            112,
            2,
            2.05,
            89.4,
            "PlasticCrateSavings_PackhouseLine_single_use_avoided_Lot071"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_072",
            "rpc_reuse_cycles_reefertrunkline",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "HighOilGroundnut_PlasticCrateSavings",
            155,
            3,
            1.0,
            92.8,
            "PlasticCrateSavings_ReeferTrunkLine_rpc_reuse_cycles_Lot072"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_073",
            "jute_liner_ratio_hyperlocaldarkstore",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "LeafyGreens_PlasticCrateSavings",
            208,
            4,
            1.15,
            88.3,
            "PlasticCrateSavings_HyperlocalDarkStore_jute_liner_ratio_Lot073"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_074",
            "zero_landfill_kg_horecakitchensupply",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "BasmatiPaddy_PlasticCrateSavings",
            271,
            5,
            1.3,
            83.8,
            "PlasticCrateSavings_HorecaKitchenSupply_zero_landfill_kg_Lot074"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_075",
            "retailer_esg_pdf_mandispotauction",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "ExoticBerries_PlasticCrateSavings",
            84,
            1,
            1.45,
            95.6,
            "PlasticCrateSavings_MandiSpotAuction_retailer_esg_pdf_Lot075"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_076",
            "single_use_avoided_pulpprocessingdiv",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "TableGrapes_PlasticCrateSavings",
            45,
            2,
            1.6,
            92.8,
            "PlasticCrateSavings_PulpProcessingDiv_single_use_avoided_Lot076"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_077",
            "rpc_reuse_cycles_villagecollection",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "HighOilGroundnut_PlasticCrateSavings",
            73,
            3,
            1.75,
            89.4,
            "PlasticCrateSavings_VillageCollection_rpc_reuse_cycles_Lot077"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_078",
            "jute_liner_ratio_hydrocoolingbay",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "LeafyGreens_PlasticCrateSavings",
            116,
            4,
            1.9,
            92.8,
            "PlasticCrateSavings_HydroCoolingBay_jute_liner_ratio_Lot078"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_079",
            "zero_landfill_kg_controlledatmos",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "BasmatiPaddy_PlasticCrateSavings",
            169,
            5,
            2.05,
            88.3,
            "PlasticCrateSavings_ControlledAtmos_zero_landfill_kg_Lot079"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_080",
            "retailer_esg_pdf_citycrossdock",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "ExoticBerries_PlasticCrateSavings",
            232,
            1,
            1.0,
            83.8,
            "PlasticCrateSavings_CityCrossDock_retailer_esg_pdf_Lot080"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_081",
            "single_use_avoided_kiranamorningdrop",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "TableGrapes_PlasticCrateSavings",
            45,
            2,
            1.15,
            95.6,
            "PlasticCrateSavings_KiranaMorningDrop_single_use_avoided_Lot081"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_082",
            "rpc_reuse_cycles_directharvestbox",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "HighOilGroundnut_PlasticCrateSavings",
            63,
            3,
            1.3,
            92.8,
            "PlasticCrateSavings_DirectHarvestBox_rpc_reuse_cycles_Lot082"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_083",
            "jute_liner_ratio_exportphytolane",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "LeafyGreens_PlasticCrateSavings",
            91,
            4,
            1.45,
            89.4,
            "PlasticCrateSavings_ExportPhytoLane_jute_liner_ratio_Lot083"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_084",
            "zero_landfill_kg_foodbankrecovery",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "BasmatiPaddy_PlasticCrateSavings",
            134,
            5,
            1.6,
            92.8,
            "PlasticCrateSavings_FoodBankRecovery_zero_landfill_kg_Lot084"
        ));
        return rows;
    }

    private static List<PlasticCrateSavingsControlSpec> loadSettlementStageSpecs() {
        List<PlasticCrateSavingsControlSpec> rows = new ArrayList<>(22);
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_085",
            "retailer_esg_pdf_directharvestbox",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            247,
            1,
            1.75,
            85.0,
            "PlasticCrateSavings_DirectHarvestBox_retailer_esg_pdf_Lot085"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_086",
            "single_use_avoided_exportphytolane",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            60,
            2,
            1.9,
            96.8,
            "PlasticCrateSavings_ExportPhytoLane_single_use_avoided_Lot086"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_087",
            "rpc_reuse_cycles_foodbankrecovery",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            78,
            3,
            2.05,
            94.0,
            "PlasticCrateSavings_FoodBankRecovery_rpc_reuse_cycles_Lot087"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_088",
            "jute_liner_ratio_fpoaggregation",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            106,
            4,
            1.0,
            90.6,
            "PlasticCrateSavings_FpoAggregation_jute_liner_ratio_Lot088"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_089",
            "zero_landfill_kg_packhouseline",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            149,
            5,
            1.15,
            86.8,
            "PlasticCrateSavings_PackhouseLine_zero_landfill_kg_Lot089"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_090",
            "retailer_esg_pdf_reefertrunkline",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            202,
            1,
            1.3,
            89.5,
            "PlasticCrateSavings_ReeferTrunkLine_retailer_esg_pdf_Lot090"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_091",
            "single_use_avoided_hyperlocaldarkstore",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            265,
            2,
            1.45,
            85.0,
            "PlasticCrateSavings_HyperlocalDarkStore_single_use_avoided_Lot091"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_092",
            "rpc_reuse_cycles_horecakitchensupply",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            78,
            3,
            1.6,
            96.8,
            "PlasticCrateSavings_HorecaKitchenSupply_rpc_reuse_cycles_Lot092"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_093",
            "jute_liner_ratio_mandispotauction",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            96,
            4,
            1.75,
            94.0,
            "PlasticCrateSavings_MandiSpotAuction_jute_liner_ratio_Lot093"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_094",
            "zero_landfill_kg_pulpprocessingdiv",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            124,
            5,
            1.9,
            90.6,
            "PlasticCrateSavings_PulpProcessingDiv_zero_landfill_kg_Lot094"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_095",
            "retailer_esg_pdf_villagecollection",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            110,
            1,
            2.05,
            86.8,
            "PlasticCrateSavings_VillageCollection_retailer_esg_pdf_Lot095"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_096",
            "single_use_avoided_hydrocoolingbay",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            163,
            2,
            1.0,
            89.5,
            "PlasticCrateSavings_HydroCoolingBay_single_use_avoided_Lot096"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_097",
            "rpc_reuse_cycles_controlledatmos",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            226,
            3,
            1.15,
            85.0,
            "PlasticCrateSavings_ControlledAtmos_rpc_reuse_cycles_Lot097"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_098",
            "jute_liner_ratio_citycrossdock",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            39,
            4,
            1.3,
            96.8,
            "PlasticCrateSavings_CityCrossDock_jute_liner_ratio_Lot098"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_099",
            "zero_landfill_kg_kiranamorningdrop",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            57,
            5,
            1.45,
            94.0,
            "PlasticCrateSavings_KiranaMorningDrop_zero_landfill_kg_Lot099"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_100",
            "retailer_esg_pdf_directharvestbox",
            "UPI_T1_SETTLE_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            85,
            1,
            1.6,
            90.6,
            "PlasticCrateSavings_DirectHarvestBox_retailer_esg_pdf_Lot100"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_single_use_avoided_101",
            "single_use_avoided_exportphytolane",
            "IOT_LORA_POLL_PLASTICCRATESAVINGS",
            "SpiceCardamom_PlasticCrateSavings",
            128,
            2,
            1.75,
            86.8,
            "PlasticCrateSavings_ExportPhytoLane_single_use_avoided_Lot101"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_rpc_reuse_cycles_102",
            "rpc_reuse_cycles_foodbankrecovery",
            "VRP_MILK_RUN_PLASTICCRATESAVINGS",
            "CitrusOrchards_PlasticCrateSavings",
            181,
            3,
            1.9,
            89.5,
            "PlasticCrateSavings_FoodBankRecovery_rpc_reuse_cycles_Lot102"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_jute_liner_ratio_103",
            "jute_liner_ratio_fpoaggregation",
            "COA_MRL_ASSAY_PLASTICCRATESAVINGS",
            "A2DairyColdChain_PlasticCrateSavings",
            244,
            4,
            2.05,
            85.0,
            "PlasticCrateSavings_FpoAggregation_jute_liner_ratio_Lot103"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_zero_landfill_kg_104",
            "zero_landfill_kg_packhouseline",
            "COLD_CHAIN_2_4C_PLASTICCRATESAVINGS",
            "SolanaceousVeg_PlasticCrateSavings",
            57,
            5,
            1.0,
            96.8,
            "PlasticCrateSavings_PackhouseLine_zero_landfill_kg_Lot104"
        ));
        rows.add(new PlasticCrateSavingsControlSpec(
            "ac_plastic_crate_savings_retailer_esg_pdf_105",
            "retailer_esg_pdf_reefertrunkline",
            "FEFO_LOT_LOCK_PLASTICCRATESAVINGS",
            "DurumWheat_PlasticCrateSavings",
            75,
            1,
            1.15,
            94.0,
            "PlasticCrateSavings_ReeferTrunkLine_retailer_esg_pdf_Lot105"
        ));
        return rows;
    }

    public double computePlasticCrateSavingsSingleUseAvoidedYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PlasticCrateSavings.single_use_avoided");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePlasticCrateSavingsRpcReuseCyclesYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PlasticCrateSavings.rpc_reuse_cycles");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePlasticCrateSavingsJuteLinerRatioYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PlasticCrateSavings.jute_liner_ratio");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePlasticCrateSavingsZeroLandfillKgYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PlasticCrateSavings.zero_landfill_kg");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePlasticCrateSavingsRetailerEsgPdfYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PlasticCrateSavings.retailer_esg_pdf");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
