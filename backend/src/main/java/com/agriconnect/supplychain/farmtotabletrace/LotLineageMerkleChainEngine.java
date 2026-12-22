package com.agriconnect.supplychain.farmtotabletrace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LotLineageMerkleChainEngine {

    public record LotLineageMerkleControlSpec(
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

    public record LotLineageMerkleComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<LotLineageMerkleControlSpec> exceptionsFound
    ) {}

    private final Map<String, LotLineageMerkleControlSpec> specLedger = new LinkedHashMap<>();

    public LotLineageMerkleChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<LotLineageMerkleControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public LotLineageMerkleComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<LotLineageMerkleControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new LotLineageMerkleComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<LotLineageMerkleControlSpec> loadHarvestStageSpecs() {
        List<LotLineageMerkleControlSpec> rows = new ArrayList<>(22);
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_001",
            "seed_lot_origin_fpoaggregation",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            48,
            2,
            1.15,
            96.4,
            "LotLineageMerkle_FpoAggregation_seed_lot_origin_Lot001"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_002",
            "spray_ledger_hash_packhouseline",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            76,
            3,
            1.3,
            93.0,
            "LotLineageMerkle_PackhouseLine_spray_ledger_hash_Lot002"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_003",
            "harvest_geo_stamp_reefertrunkline",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            119,
            4,
            1.45,
            89.2,
            "LotLineageMerkle_ReeferTrunkLine_harvest_geo_stamp_Lot003"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_004",
            "packhouse_split_hyperlocaldarkstore",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            172,
            5,
            1.6,
            84.7,
            "LotLineageMerkle_HyperlocalDarkStore_packhouse_split_Lot004"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_005",
            "immutable_chain_horecakitchensupply",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            235,
            1,
            1.75,
            80.2,
            "LotLineageMerkle_HorecaKitchenSupply_immutable_chain_Lot005"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_006",
            "seed_lot_origin_mandispotauction",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            48,
            2,
            1.9,
            97.0,
            "LotLineageMerkle_MandiSpotAuction_seed_lot_origin_Lot006"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_007",
            "spray_ledger_hash_pulpprocessingdiv",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            66,
            3,
            2.05,
            96.4,
            "LotLineageMerkle_PulpProcessingDiv_spray_ledger_hash_Lot007"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_008",
            "harvest_geo_stamp_villagecollection",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            94,
            4,
            1.0,
            93.0,
            "LotLineageMerkle_VillageCollection_harvest_geo_stamp_Lot008"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_009",
            "packhouse_split_hydrocoolingbay",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            137,
            5,
            1.15,
            89.2,
            "LotLineageMerkle_HydroCoolingBay_packhouse_split_Lot009"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_010",
            "immutable_chain_controlledatmos",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            190,
            1,
            1.3,
            84.7,
            "LotLineageMerkle_ControlledAtmos_immutable_chain_Lot010"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_011",
            "seed_lot_origin_citycrossdock",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            253,
            2,
            1.45,
            80.2,
            "LotLineageMerkle_CityCrossDock_seed_lot_origin_Lot011"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_012",
            "spray_ledger_hash_kiranamorningdrop",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            66,
            3,
            1.6,
            97.0,
            "LotLineageMerkle_KiranaMorningDrop_spray_ledger_hash_Lot012"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_013",
            "harvest_geo_stamp_directharvestbox",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            84,
            4,
            1.75,
            96.4,
            "LotLineageMerkle_DirectHarvestBox_harvest_geo_stamp_Lot013"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_014",
            "packhouse_split_exportphytolane",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            112,
            5,
            1.9,
            93.0,
            "LotLineageMerkle_ExportPhytoLane_packhouse_split_Lot014"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_015",
            "immutable_chain_foodbankrecovery",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            155,
            1,
            2.05,
            89.2,
            "LotLineageMerkle_FoodBankRecovery_immutable_chain_Lot015"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_016",
            "seed_lot_origin_fpoaggregation",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            208,
            2,
            1.0,
            84.7,
            "LotLineageMerkle_FpoAggregation_seed_lot_origin_Lot016"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_017",
            "spray_ledger_hash_packhouseline",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            271,
            3,
            1.15,
            80.2,
            "LotLineageMerkle_PackhouseLine_spray_ledger_hash_Lot017"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_018",
            "harvest_geo_stamp_reefertrunkline",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            84,
            4,
            1.3,
            97.0,
            "LotLineageMerkle_ReeferTrunkLine_harvest_geo_stamp_Lot018"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_019",
            "packhouse_split_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            45,
            5,
            1.45,
            96.4,
            "LotLineageMerkle_HyperlocalDarkStore_packhouse_split_Lot019"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_020",
            "immutable_chain_horecakitchensupply",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            73,
            1,
            1.6,
            93.0,
            "LotLineageMerkle_HorecaKitchenSupply_immutable_chain_Lot020"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_021",
            "seed_lot_origin_mandispotauction",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            116,
            2,
            1.75,
            89.2,
            "LotLineageMerkle_MandiSpotAuction_seed_lot_origin_Lot021"
        ));
        return rows;
    }

    private static List<LotLineageMerkleControlSpec> loadSortingStageSpecs() {
        List<LotLineageMerkleControlSpec> rows = new ArrayList<>(22);
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_022",
            "spray_ledger_hash_hyperlocaldarkstore",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "TableGrapes_LotLineageMerkle",
            229,
            3,
            1.9,
            81.4,
            "LotLineageMerkle_HyperlocalDarkStore_spray_ledger_hash_Lot022"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_023",
            "harvest_geo_stamp_horecakitchensupply",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "HighOilGroundnut_LotLineageMerkle",
            42,
            4,
            2.05,
            93.2,
            "LotLineageMerkle_HorecaKitchenSupply_harvest_geo_stamp_Lot023"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_024",
            "packhouse_split_mandispotauction",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "LeafyGreens_LotLineageMerkle",
            60,
            5,
            1.0,
            97.0,
            "LotLineageMerkle_MandiSpotAuction_packhouse_split_Lot024"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_025",
            "immutable_chain_pulpprocessingdiv",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "BasmatiPaddy_LotLineageMerkle",
            88,
            1,
            1.15,
            94.2,
            "LotLineageMerkle_PulpProcessingDiv_immutable_chain_Lot025"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_026",
            "seed_lot_origin_villagecollection",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "ExoticBerries_LotLineageMerkle",
            131,
            2,
            1.3,
            90.4,
            "LotLineageMerkle_VillageCollection_seed_lot_origin_Lot026"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_027",
            "spray_ledger_hash_hydrocoolingbay",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "TableGrapes_LotLineageMerkle",
            184,
            3,
            1.45,
            85.9,
            "LotLineageMerkle_HydroCoolingBay_spray_ledger_hash_Lot027"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_028",
            "harvest_geo_stamp_controlledatmos",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "HighOilGroundnut_LotLineageMerkle",
            247,
            4,
            1.6,
            81.4,
            "LotLineageMerkle_ControlledAtmos_harvest_geo_stamp_Lot028"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_029",
            "packhouse_split_citycrossdock",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "LeafyGreens_LotLineageMerkle",
            60,
            5,
            1.75,
            93.2,
            "LotLineageMerkle_CityCrossDock_packhouse_split_Lot029"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_030",
            "immutable_chain_kiranamorningdrop",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "BasmatiPaddy_LotLineageMerkle",
            78,
            1,
            1.9,
            97.0,
            "LotLineageMerkle_KiranaMorningDrop_immutable_chain_Lot030"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_031",
            "seed_lot_origin_directharvestbox",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "ExoticBerries_LotLineageMerkle",
            106,
            2,
            2.05,
            94.2,
            "LotLineageMerkle_DirectHarvestBox_seed_lot_origin_Lot031"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_032",
            "spray_ledger_hash_exportphytolane",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "TableGrapes_LotLineageMerkle",
            149,
            3,
            1.0,
            90.4,
            "LotLineageMerkle_ExportPhytoLane_spray_ledger_hash_Lot032"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_033",
            "harvest_geo_stamp_foodbankrecovery",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "HighOilGroundnut_LotLineageMerkle",
            202,
            4,
            1.15,
            85.9,
            "LotLineageMerkle_FoodBankRecovery_harvest_geo_stamp_Lot033"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_034",
            "packhouse_split_fpoaggregation",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "LeafyGreens_LotLineageMerkle",
            265,
            5,
            1.3,
            81.4,
            "LotLineageMerkle_FpoAggregation_packhouse_split_Lot034"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_035",
            "immutable_chain_packhouseline",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "BasmatiPaddy_LotLineageMerkle",
            78,
            1,
            1.45,
            93.2,
            "LotLineageMerkle_PackhouseLine_immutable_chain_Lot035"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_036",
            "seed_lot_origin_reefertrunkline",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "ExoticBerries_LotLineageMerkle",
            96,
            2,
            1.6,
            97.0,
            "LotLineageMerkle_ReeferTrunkLine_seed_lot_origin_Lot036"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_037",
            "spray_ledger_hash_hyperlocaldarkstore",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "TableGrapes_LotLineageMerkle",
            124,
            3,
            1.75,
            94.2,
            "LotLineageMerkle_HyperlocalDarkStore_spray_ledger_hash_Lot037"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_038",
            "harvest_geo_stamp_horecakitchensupply",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "HighOilGroundnut_LotLineageMerkle",
            110,
            4,
            1.9,
            90.4,
            "LotLineageMerkle_HorecaKitchenSupply_harvest_geo_stamp_Lot038"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_039",
            "packhouse_split_mandispotauction",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "LeafyGreens_LotLineageMerkle",
            163,
            5,
            2.05,
            85.9,
            "LotLineageMerkle_MandiSpotAuction_packhouse_split_Lot039"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_040",
            "immutable_chain_pulpprocessingdiv",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "BasmatiPaddy_LotLineageMerkle",
            226,
            1,
            1.0,
            81.4,
            "LotLineageMerkle_PulpProcessingDiv_immutable_chain_Lot040"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_041",
            "seed_lot_origin_villagecollection",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "ExoticBerries_LotLineageMerkle",
            39,
            2,
            1.15,
            93.2,
            "LotLineageMerkle_VillageCollection_seed_lot_origin_Lot041"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_042",
            "spray_ledger_hash_hydrocoolingbay",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "TableGrapes_LotLineageMerkle",
            57,
            3,
            1.3,
            97.0,
            "LotLineageMerkle_HydroCoolingBay_spray_ledger_hash_Lot042"
        ));
        return rows;
    }

    private static List<LotLineageMerkleControlSpec> loadColdTransitStageSpecs() {
        List<LotLineageMerkleControlSpec> rows = new ArrayList<>(22);
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_043",
            "harvest_geo_stamp_pulpprocessingdiv",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            125,
            4,
            1.45,
            91.6,
            "LotLineageMerkle_PulpProcessingDiv_harvest_geo_stamp_Lot043"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_044",
            "packhouse_split_villagecollection",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            178,
            5,
            1.6,
            87.1,
            "LotLineageMerkle_VillageCollection_packhouse_split_Lot044"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_045",
            "immutable_chain_hydrocoolingbay",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            241,
            1,
            1.75,
            82.6,
            "LotLineageMerkle_HydroCoolingBay_immutable_chain_Lot045"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_046",
            "seed_lot_origin_controlledatmos",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            54,
            2,
            1.9,
            94.4,
            "LotLineageMerkle_ControlledAtmos_seed_lot_origin_Lot046"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_047",
            "spray_ledger_hash_citycrossdock",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            72,
            3,
            2.05,
            91.6,
            "LotLineageMerkle_CityCrossDock_spray_ledger_hash_Lot047"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_048",
            "harvest_geo_stamp_kiranamorningdrop",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            100,
            4,
            1.0,
            95.4,
            "LotLineageMerkle_KiranaMorningDrop_harvest_geo_stamp_Lot048"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_049",
            "packhouse_split_directharvestbox",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            143,
            5,
            1.15,
            91.6,
            "LotLineageMerkle_DirectHarvestBox_packhouse_split_Lot049"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_050",
            "immutable_chain_exportphytolane",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            196,
            1,
            1.3,
            87.1,
            "LotLineageMerkle_ExportPhytoLane_immutable_chain_Lot050"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_051",
            "seed_lot_origin_foodbankrecovery",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            259,
            2,
            1.45,
            82.6,
            "LotLineageMerkle_FoodBankRecovery_seed_lot_origin_Lot051"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_052",
            "spray_ledger_hash_fpoaggregation",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            72,
            3,
            1.6,
            94.4,
            "LotLineageMerkle_FpoAggregation_spray_ledger_hash_Lot052"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_053",
            "harvest_geo_stamp_packhouseline",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            90,
            4,
            1.75,
            91.6,
            "LotLineageMerkle_PackhouseLine_harvest_geo_stamp_Lot053"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_054",
            "packhouse_split_reefertrunkline",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            118,
            5,
            1.9,
            95.4,
            "LotLineageMerkle_ReeferTrunkLine_packhouse_split_Lot054"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_055",
            "immutable_chain_hyperlocaldarkstore",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            161,
            1,
            2.05,
            91.6,
            "LotLineageMerkle_HyperlocalDarkStore_immutable_chain_Lot055"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_056",
            "seed_lot_origin_horecakitchensupply",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            214,
            2,
            1.0,
            87.1,
            "LotLineageMerkle_HorecaKitchenSupply_seed_lot_origin_Lot056"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_057",
            "spray_ledger_hash_mandispotauction",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            220,
            3,
            1.15,
            82.6,
            "LotLineageMerkle_MandiSpotAuction_spray_ledger_hash_Lot057"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_058",
            "harvest_geo_stamp_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            33,
            4,
            1.3,
            94.4,
            "LotLineageMerkle_PulpProcessingDiv_harvest_geo_stamp_Lot058"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_059",
            "packhouse_split_villagecollection",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            51,
            5,
            1.45,
            91.6,
            "LotLineageMerkle_VillageCollection_packhouse_split_Lot059"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_060",
            "immutable_chain_hydrocoolingbay",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            79,
            1,
            1.6,
            95.4,
            "LotLineageMerkle_HydroCoolingBay_immutable_chain_Lot060"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_061",
            "seed_lot_origin_controlledatmos",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            122,
            2,
            1.75,
            91.6,
            "LotLineageMerkle_ControlledAtmos_seed_lot_origin_Lot061"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_062",
            "spray_ledger_hash_citycrossdock",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            175,
            3,
            1.9,
            87.1,
            "LotLineageMerkle_CityCrossDock_spray_ledger_hash_Lot062"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_063",
            "harvest_geo_stamp_kiranamorningdrop",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            238,
            4,
            2.05,
            82.6,
            "LotLineageMerkle_KiranaMorningDrop_harvest_geo_stamp_Lot063"
        ));
        return rows;
    }

    private static List<LotLineageMerkleControlSpec> loadDarkStoreStageSpecs() {
        List<LotLineageMerkleControlSpec> rows = new ArrayList<>(22);
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_064",
            "packhouse_split_controlledatmos",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "BasmatiPaddy_LotLineageMerkle",
            66,
            5,
            1.0,
            92.8,
            "LotLineageMerkle_ControlledAtmos_packhouse_split_Lot064"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_065",
            "immutable_chain_citycrossdock",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "ExoticBerries_LotLineageMerkle",
            94,
            1,
            1.15,
            89.4,
            "LotLineageMerkle_CityCrossDock_immutable_chain_Lot065"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_066",
            "seed_lot_origin_kiranamorningdrop",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "TableGrapes_LotLineageMerkle",
            137,
            2,
            1.3,
            92.8,
            "LotLineageMerkle_KiranaMorningDrop_seed_lot_origin_Lot066"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_067",
            "spray_ledger_hash_directharvestbox",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "HighOilGroundnut_LotLineageMerkle",
            190,
            3,
            1.45,
            88.3,
            "LotLineageMerkle_DirectHarvestBox_spray_ledger_hash_Lot067"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_068",
            "harvest_geo_stamp_exportphytolane",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "LeafyGreens_LotLineageMerkle",
            253,
            4,
            1.6,
            83.8,
            "LotLineageMerkle_ExportPhytoLane_harvest_geo_stamp_Lot068"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_069",
            "packhouse_split_foodbankrecovery",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "BasmatiPaddy_LotLineageMerkle",
            66,
            5,
            1.75,
            95.6,
            "LotLineageMerkle_FoodBankRecovery_packhouse_split_Lot069"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_070",
            "immutable_chain_fpoaggregation",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "ExoticBerries_LotLineageMerkle",
            84,
            1,
            1.9,
            92.8,
            "LotLineageMerkle_FpoAggregation_immutable_chain_Lot070"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_071",
            "seed_lot_origin_packhouseline",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "TableGrapes_LotLineageMerkle",
            112,
            2,
            2.05,
            89.4,
            "LotLineageMerkle_PackhouseLine_seed_lot_origin_Lot071"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_072",
            "spray_ledger_hash_reefertrunkline",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "HighOilGroundnut_LotLineageMerkle",
            155,
            3,
            1.0,
            92.8,
            "LotLineageMerkle_ReeferTrunkLine_spray_ledger_hash_Lot072"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_073",
            "harvest_geo_stamp_hyperlocaldarkstore",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "LeafyGreens_LotLineageMerkle",
            208,
            4,
            1.15,
            88.3,
            "LotLineageMerkle_HyperlocalDarkStore_harvest_geo_stamp_Lot073"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_074",
            "packhouse_split_horecakitchensupply",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "BasmatiPaddy_LotLineageMerkle",
            271,
            5,
            1.3,
            83.8,
            "LotLineageMerkle_HorecaKitchenSupply_packhouse_split_Lot074"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_075",
            "immutable_chain_mandispotauction",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "ExoticBerries_LotLineageMerkle",
            84,
            1,
            1.45,
            95.6,
            "LotLineageMerkle_MandiSpotAuction_immutable_chain_Lot075"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_076",
            "seed_lot_origin_pulpprocessingdiv",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "TableGrapes_LotLineageMerkle",
            45,
            2,
            1.6,
            92.8,
            "LotLineageMerkle_PulpProcessingDiv_seed_lot_origin_Lot076"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_077",
            "spray_ledger_hash_villagecollection",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "HighOilGroundnut_LotLineageMerkle",
            73,
            3,
            1.75,
            89.4,
            "LotLineageMerkle_VillageCollection_spray_ledger_hash_Lot077"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_078",
            "harvest_geo_stamp_hydrocoolingbay",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "LeafyGreens_LotLineageMerkle",
            116,
            4,
            1.9,
            92.8,
            "LotLineageMerkle_HydroCoolingBay_harvest_geo_stamp_Lot078"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_079",
            "packhouse_split_controlledatmos",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "BasmatiPaddy_LotLineageMerkle",
            169,
            5,
            2.05,
            88.3,
            "LotLineageMerkle_ControlledAtmos_packhouse_split_Lot079"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_080",
            "immutable_chain_citycrossdock",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "ExoticBerries_LotLineageMerkle",
            232,
            1,
            1.0,
            83.8,
            "LotLineageMerkle_CityCrossDock_immutable_chain_Lot080"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_081",
            "seed_lot_origin_kiranamorningdrop",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "TableGrapes_LotLineageMerkle",
            45,
            2,
            1.15,
            95.6,
            "LotLineageMerkle_KiranaMorningDrop_seed_lot_origin_Lot081"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_082",
            "spray_ledger_hash_directharvestbox",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "HighOilGroundnut_LotLineageMerkle",
            63,
            3,
            1.3,
            92.8,
            "LotLineageMerkle_DirectHarvestBox_spray_ledger_hash_Lot082"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_083",
            "harvest_geo_stamp_exportphytolane",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "LeafyGreens_LotLineageMerkle",
            91,
            4,
            1.45,
            89.4,
            "LotLineageMerkle_ExportPhytoLane_harvest_geo_stamp_Lot083"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_084",
            "packhouse_split_foodbankrecovery",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "BasmatiPaddy_LotLineageMerkle",
            134,
            5,
            1.6,
            92.8,
            "LotLineageMerkle_FoodBankRecovery_packhouse_split_Lot084"
        ));
        return rows;
    }

    private static List<LotLineageMerkleControlSpec> loadSettlementStageSpecs() {
        List<LotLineageMerkleControlSpec> rows = new ArrayList<>(22);
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_085",
            "immutable_chain_directharvestbox",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            247,
            1,
            1.75,
            85.0,
            "LotLineageMerkle_DirectHarvestBox_immutable_chain_Lot085"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_086",
            "seed_lot_origin_exportphytolane",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            60,
            2,
            1.9,
            96.8,
            "LotLineageMerkle_ExportPhytoLane_seed_lot_origin_Lot086"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_087",
            "spray_ledger_hash_foodbankrecovery",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            78,
            3,
            2.05,
            94.0,
            "LotLineageMerkle_FoodBankRecovery_spray_ledger_hash_Lot087"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_088",
            "harvest_geo_stamp_fpoaggregation",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            106,
            4,
            1.0,
            90.6,
            "LotLineageMerkle_FpoAggregation_harvest_geo_stamp_Lot088"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_089",
            "packhouse_split_packhouseline",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            149,
            5,
            1.15,
            86.8,
            "LotLineageMerkle_PackhouseLine_packhouse_split_Lot089"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_090",
            "immutable_chain_reefertrunkline",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            202,
            1,
            1.3,
            89.5,
            "LotLineageMerkle_ReeferTrunkLine_immutable_chain_Lot090"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_091",
            "seed_lot_origin_hyperlocaldarkstore",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            265,
            2,
            1.45,
            85.0,
            "LotLineageMerkle_HyperlocalDarkStore_seed_lot_origin_Lot091"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_092",
            "spray_ledger_hash_horecakitchensupply",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            78,
            3,
            1.6,
            96.8,
            "LotLineageMerkle_HorecaKitchenSupply_spray_ledger_hash_Lot092"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_093",
            "harvest_geo_stamp_mandispotauction",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            96,
            4,
            1.75,
            94.0,
            "LotLineageMerkle_MandiSpotAuction_harvest_geo_stamp_Lot093"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_094",
            "packhouse_split_pulpprocessingdiv",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            124,
            5,
            1.9,
            90.6,
            "LotLineageMerkle_PulpProcessingDiv_packhouse_split_Lot094"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_095",
            "immutable_chain_villagecollection",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            110,
            1,
            2.05,
            86.8,
            "LotLineageMerkle_VillageCollection_immutable_chain_Lot095"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_096",
            "seed_lot_origin_hydrocoolingbay",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            163,
            2,
            1.0,
            89.5,
            "LotLineageMerkle_HydroCoolingBay_seed_lot_origin_Lot096"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_097",
            "spray_ledger_hash_controlledatmos",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            226,
            3,
            1.15,
            85.0,
            "LotLineageMerkle_ControlledAtmos_spray_ledger_hash_Lot097"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_098",
            "harvest_geo_stamp_citycrossdock",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            39,
            4,
            1.3,
            96.8,
            "LotLineageMerkle_CityCrossDock_harvest_geo_stamp_Lot098"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_099",
            "packhouse_split_kiranamorningdrop",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            57,
            5,
            1.45,
            94.0,
            "LotLineageMerkle_KiranaMorningDrop_packhouse_split_Lot099"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_100",
            "immutable_chain_directharvestbox",
            "UPI_T1_SETTLE_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            85,
            1,
            1.6,
            90.6,
            "LotLineageMerkle_DirectHarvestBox_immutable_chain_Lot100"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_seed_lot_origin_101",
            "seed_lot_origin_exportphytolane",
            "IOT_LORA_POLL_LOTLINEAGEMERKLE",
            "SpiceCardamom_LotLineageMerkle",
            128,
            2,
            1.75,
            86.8,
            "LotLineageMerkle_ExportPhytoLane_seed_lot_origin_Lot101"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_spray_ledger_hash_102",
            "spray_ledger_hash_foodbankrecovery",
            "VRP_MILK_RUN_LOTLINEAGEMERKLE",
            "CitrusOrchards_LotLineageMerkle",
            181,
            3,
            1.9,
            89.5,
            "LotLineageMerkle_FoodBankRecovery_spray_ledger_hash_Lot102"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_harvest_geo_stamp_103",
            "harvest_geo_stamp_fpoaggregation",
            "COA_MRL_ASSAY_LOTLINEAGEMERKLE",
            "A2DairyColdChain_LotLineageMerkle",
            244,
            4,
            2.05,
            85.0,
            "LotLineageMerkle_FpoAggregation_harvest_geo_stamp_Lot103"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_packhouse_split_104",
            "packhouse_split_packhouseline",
            "COLD_CHAIN_2_4C_LOTLINEAGEMERKLE",
            "SolanaceousVeg_LotLineageMerkle",
            57,
            5,
            1.0,
            96.8,
            "LotLineageMerkle_PackhouseLine_packhouse_split_Lot104"
        ));
        rows.add(new LotLineageMerkleControlSpec(
            "ac_lot_lineage_merkle_immutable_chain_105",
            "immutable_chain_reefertrunkline",
            "FEFO_LOT_LOCK_LOTLINEAGEMERKLE",
            "DurumWheat_LotLineageMerkle",
            75,
            1,
            1.15,
            94.0,
            "LotLineageMerkle_ReeferTrunkLine_immutable_chain_Lot105"
        ));
        return rows;
    }

    public double computeLotLineageMerkleSeedLotOriginYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LotLineageMerkle.seed_lot_origin");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLotLineageMerkleSprayLedgerHashYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LotLineageMerkle.spray_ledger_hash");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLotLineageMerkleHarvestGeoStampYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LotLineageMerkle.harvest_geo_stamp");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLotLineageMerklePackhouseSplitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LotLineageMerkle.packhouse_split");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeLotLineageMerkleImmutableChainYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for LotLineageMerkle.immutable_chain");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
