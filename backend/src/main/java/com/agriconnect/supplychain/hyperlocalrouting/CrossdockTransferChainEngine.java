package com.agriconnect.supplychain.hyperlocalrouting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CrossdockTransferChainEngine {

    public record CrossdockTransferControlSpec(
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

    public record CrossdockTransferComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<CrossdockTransferControlSpec> exceptionsFound
    ) {}

    private final Map<String, CrossdockTransferControlSpec> specLedger = new LinkedHashMap<>();

    public CrossdockTransferChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<CrossdockTransferControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public CrossdockTransferComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<CrossdockTransferControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new CrossdockTransferComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<CrossdockTransferControlSpec> loadHarvestStageSpecs() {
        List<CrossdockTransferControlSpec> rows = new ArrayList<>(22);
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_001",
            "inbound_out_2h_cap_fpoaggregation",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            48,
            2,
            1.15,
            96.4,
            "CrossdockTransfer_FpoAggregation_inbound_out_2h_cap_Lot001"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_002",
            "pallet_split_store_packhouseline",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            76,
            3,
            1.3,
            93.0,
            "CrossdockTransfer_PackhouseLine_pallet_split_store_Lot002"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_003",
            "dock_door_assign_reefertrunkline",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            119,
            4,
            1.45,
            89.2,
            "CrossdockTransfer_ReeferTrunkLine_dock_door_assign_Lot003"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_004",
            "shortage_backfill_hyperlocaldarkstore",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            172,
            5,
            1.6,
            84.7,
            "CrossdockTransfer_HyperlocalDarkStore_shortage_backfill_Lot004"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_005",
            "seal_tag_mismatch_horecakitchensupply",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            235,
            1,
            1.75,
            80.2,
            "CrossdockTransfer_HorecaKitchenSupply_seal_tag_mismatch_Lot005"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_006",
            "inbound_out_2h_cap_mandispotauction",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            48,
            2,
            1.9,
            97.0,
            "CrossdockTransfer_MandiSpotAuction_inbound_out_2h_cap_Lot006"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_007",
            "pallet_split_store_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            66,
            3,
            2.05,
            96.4,
            "CrossdockTransfer_PulpProcessingDiv_pallet_split_store_Lot007"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_008",
            "dock_door_assign_villagecollection",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            94,
            4,
            1.0,
            93.0,
            "CrossdockTransfer_VillageCollection_dock_door_assign_Lot008"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_009",
            "shortage_backfill_hydrocoolingbay",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            137,
            5,
            1.15,
            89.2,
            "CrossdockTransfer_HydroCoolingBay_shortage_backfill_Lot009"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_010",
            "seal_tag_mismatch_controlledatmos",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            190,
            1,
            1.3,
            84.7,
            "CrossdockTransfer_ControlledAtmos_seal_tag_mismatch_Lot010"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_011",
            "inbound_out_2h_cap_citycrossdock",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            253,
            2,
            1.45,
            80.2,
            "CrossdockTransfer_CityCrossDock_inbound_out_2h_cap_Lot011"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_012",
            "pallet_split_store_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            66,
            3,
            1.6,
            97.0,
            "CrossdockTransfer_KiranaMorningDrop_pallet_split_store_Lot012"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_013",
            "dock_door_assign_directharvestbox",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            84,
            4,
            1.75,
            96.4,
            "CrossdockTransfer_DirectHarvestBox_dock_door_assign_Lot013"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_014",
            "shortage_backfill_exportphytolane",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            112,
            5,
            1.9,
            93.0,
            "CrossdockTransfer_ExportPhytoLane_shortage_backfill_Lot014"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_015",
            "seal_tag_mismatch_foodbankrecovery",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            155,
            1,
            2.05,
            89.2,
            "CrossdockTransfer_FoodBankRecovery_seal_tag_mismatch_Lot015"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_016",
            "inbound_out_2h_cap_fpoaggregation",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            208,
            2,
            1.0,
            84.7,
            "CrossdockTransfer_FpoAggregation_inbound_out_2h_cap_Lot016"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_017",
            "pallet_split_store_packhouseline",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            271,
            3,
            1.15,
            80.2,
            "CrossdockTransfer_PackhouseLine_pallet_split_store_Lot017"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_018",
            "dock_door_assign_reefertrunkline",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            84,
            4,
            1.3,
            97.0,
            "CrossdockTransfer_ReeferTrunkLine_dock_door_assign_Lot018"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_019",
            "shortage_backfill_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            45,
            5,
            1.45,
            96.4,
            "CrossdockTransfer_HyperlocalDarkStore_shortage_backfill_Lot019"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_020",
            "seal_tag_mismatch_horecakitchensupply",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            73,
            1,
            1.6,
            93.0,
            "CrossdockTransfer_HorecaKitchenSupply_seal_tag_mismatch_Lot020"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_021",
            "inbound_out_2h_cap_mandispotauction",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            116,
            2,
            1.75,
            89.2,
            "CrossdockTransfer_MandiSpotAuction_inbound_out_2h_cap_Lot021"
        ));
        return rows;
    }

    private static List<CrossdockTransferControlSpec> loadSortingStageSpecs() {
        List<CrossdockTransferControlSpec> rows = new ArrayList<>(22);
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_022",
            "pallet_split_store_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "TableGrapes_CrossdockTransfer",
            229,
            3,
            1.9,
            81.4,
            "CrossdockTransfer_HyperlocalDarkStore_pallet_split_store_Lot022"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_023",
            "dock_door_assign_horecakitchensupply",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "HighOilGroundnut_CrossdockTransfer",
            42,
            4,
            2.05,
            93.2,
            "CrossdockTransfer_HorecaKitchenSupply_dock_door_assign_Lot023"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_024",
            "shortage_backfill_mandispotauction",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "LeafyGreens_CrossdockTransfer",
            60,
            5,
            1.0,
            97.0,
            "CrossdockTransfer_MandiSpotAuction_shortage_backfill_Lot024"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_025",
            "seal_tag_mismatch_pulpprocessingdiv",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "BasmatiPaddy_CrossdockTransfer",
            88,
            1,
            1.15,
            94.2,
            "CrossdockTransfer_PulpProcessingDiv_seal_tag_mismatch_Lot025"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_026",
            "inbound_out_2h_cap_villagecollection",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "ExoticBerries_CrossdockTransfer",
            131,
            2,
            1.3,
            90.4,
            "CrossdockTransfer_VillageCollection_inbound_out_2h_cap_Lot026"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_027",
            "pallet_split_store_hydrocoolingbay",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "TableGrapes_CrossdockTransfer",
            184,
            3,
            1.45,
            85.9,
            "CrossdockTransfer_HydroCoolingBay_pallet_split_store_Lot027"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_028",
            "dock_door_assign_controlledatmos",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "HighOilGroundnut_CrossdockTransfer",
            247,
            4,
            1.6,
            81.4,
            "CrossdockTransfer_ControlledAtmos_dock_door_assign_Lot028"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_029",
            "shortage_backfill_citycrossdock",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "LeafyGreens_CrossdockTransfer",
            60,
            5,
            1.75,
            93.2,
            "CrossdockTransfer_CityCrossDock_shortage_backfill_Lot029"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_030",
            "seal_tag_mismatch_kiranamorningdrop",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "BasmatiPaddy_CrossdockTransfer",
            78,
            1,
            1.9,
            97.0,
            "CrossdockTransfer_KiranaMorningDrop_seal_tag_mismatch_Lot030"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_031",
            "inbound_out_2h_cap_directharvestbox",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "ExoticBerries_CrossdockTransfer",
            106,
            2,
            2.05,
            94.2,
            "CrossdockTransfer_DirectHarvestBox_inbound_out_2h_cap_Lot031"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_032",
            "pallet_split_store_exportphytolane",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "TableGrapes_CrossdockTransfer",
            149,
            3,
            1.0,
            90.4,
            "CrossdockTransfer_ExportPhytoLane_pallet_split_store_Lot032"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_033",
            "dock_door_assign_foodbankrecovery",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "HighOilGroundnut_CrossdockTransfer",
            202,
            4,
            1.15,
            85.9,
            "CrossdockTransfer_FoodBankRecovery_dock_door_assign_Lot033"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_034",
            "shortage_backfill_fpoaggregation",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "LeafyGreens_CrossdockTransfer",
            265,
            5,
            1.3,
            81.4,
            "CrossdockTransfer_FpoAggregation_shortage_backfill_Lot034"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_035",
            "seal_tag_mismatch_packhouseline",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "BasmatiPaddy_CrossdockTransfer",
            78,
            1,
            1.45,
            93.2,
            "CrossdockTransfer_PackhouseLine_seal_tag_mismatch_Lot035"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_036",
            "inbound_out_2h_cap_reefertrunkline",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "ExoticBerries_CrossdockTransfer",
            96,
            2,
            1.6,
            97.0,
            "CrossdockTransfer_ReeferTrunkLine_inbound_out_2h_cap_Lot036"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_037",
            "pallet_split_store_hyperlocaldarkstore",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "TableGrapes_CrossdockTransfer",
            124,
            3,
            1.75,
            94.2,
            "CrossdockTransfer_HyperlocalDarkStore_pallet_split_store_Lot037"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_038",
            "dock_door_assign_horecakitchensupply",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "HighOilGroundnut_CrossdockTransfer",
            110,
            4,
            1.9,
            90.4,
            "CrossdockTransfer_HorecaKitchenSupply_dock_door_assign_Lot038"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_039",
            "shortage_backfill_mandispotauction",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "LeafyGreens_CrossdockTransfer",
            163,
            5,
            2.05,
            85.9,
            "CrossdockTransfer_MandiSpotAuction_shortage_backfill_Lot039"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_040",
            "seal_tag_mismatch_pulpprocessingdiv",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "BasmatiPaddy_CrossdockTransfer",
            226,
            1,
            1.0,
            81.4,
            "CrossdockTransfer_PulpProcessingDiv_seal_tag_mismatch_Lot040"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_041",
            "inbound_out_2h_cap_villagecollection",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "ExoticBerries_CrossdockTransfer",
            39,
            2,
            1.15,
            93.2,
            "CrossdockTransfer_VillageCollection_inbound_out_2h_cap_Lot041"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_042",
            "pallet_split_store_hydrocoolingbay",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "TableGrapes_CrossdockTransfer",
            57,
            3,
            1.3,
            97.0,
            "CrossdockTransfer_HydroCoolingBay_pallet_split_store_Lot042"
        ));
        return rows;
    }

    private static List<CrossdockTransferControlSpec> loadColdTransitStageSpecs() {
        List<CrossdockTransferControlSpec> rows = new ArrayList<>(22);
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_043",
            "dock_door_assign_pulpprocessingdiv",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            125,
            4,
            1.45,
            91.6,
            "CrossdockTransfer_PulpProcessingDiv_dock_door_assign_Lot043"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_044",
            "shortage_backfill_villagecollection",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            178,
            5,
            1.6,
            87.1,
            "CrossdockTransfer_VillageCollection_shortage_backfill_Lot044"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_045",
            "seal_tag_mismatch_hydrocoolingbay",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            241,
            1,
            1.75,
            82.6,
            "CrossdockTransfer_HydroCoolingBay_seal_tag_mismatch_Lot045"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_046",
            "inbound_out_2h_cap_controlledatmos",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            54,
            2,
            1.9,
            94.4,
            "CrossdockTransfer_ControlledAtmos_inbound_out_2h_cap_Lot046"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_047",
            "pallet_split_store_citycrossdock",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            72,
            3,
            2.05,
            91.6,
            "CrossdockTransfer_CityCrossDock_pallet_split_store_Lot047"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_048",
            "dock_door_assign_kiranamorningdrop",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            100,
            4,
            1.0,
            95.4,
            "CrossdockTransfer_KiranaMorningDrop_dock_door_assign_Lot048"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_049",
            "shortage_backfill_directharvestbox",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            143,
            5,
            1.15,
            91.6,
            "CrossdockTransfer_DirectHarvestBox_shortage_backfill_Lot049"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_050",
            "seal_tag_mismatch_exportphytolane",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            196,
            1,
            1.3,
            87.1,
            "CrossdockTransfer_ExportPhytoLane_seal_tag_mismatch_Lot050"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_051",
            "inbound_out_2h_cap_foodbankrecovery",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            259,
            2,
            1.45,
            82.6,
            "CrossdockTransfer_FoodBankRecovery_inbound_out_2h_cap_Lot051"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_052",
            "pallet_split_store_fpoaggregation",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            72,
            3,
            1.6,
            94.4,
            "CrossdockTransfer_FpoAggregation_pallet_split_store_Lot052"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_053",
            "dock_door_assign_packhouseline",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            90,
            4,
            1.75,
            91.6,
            "CrossdockTransfer_PackhouseLine_dock_door_assign_Lot053"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_054",
            "shortage_backfill_reefertrunkline",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            118,
            5,
            1.9,
            95.4,
            "CrossdockTransfer_ReeferTrunkLine_shortage_backfill_Lot054"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_055",
            "seal_tag_mismatch_hyperlocaldarkstore",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            161,
            1,
            2.05,
            91.6,
            "CrossdockTransfer_HyperlocalDarkStore_seal_tag_mismatch_Lot055"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_056",
            "inbound_out_2h_cap_horecakitchensupply",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            214,
            2,
            1.0,
            87.1,
            "CrossdockTransfer_HorecaKitchenSupply_inbound_out_2h_cap_Lot056"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_057",
            "pallet_split_store_mandispotauction",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            220,
            3,
            1.15,
            82.6,
            "CrossdockTransfer_MandiSpotAuction_pallet_split_store_Lot057"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_058",
            "dock_door_assign_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            33,
            4,
            1.3,
            94.4,
            "CrossdockTransfer_PulpProcessingDiv_dock_door_assign_Lot058"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_059",
            "shortage_backfill_villagecollection",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            51,
            5,
            1.45,
            91.6,
            "CrossdockTransfer_VillageCollection_shortage_backfill_Lot059"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_060",
            "seal_tag_mismatch_hydrocoolingbay",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            79,
            1,
            1.6,
            95.4,
            "CrossdockTransfer_HydroCoolingBay_seal_tag_mismatch_Lot060"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_061",
            "inbound_out_2h_cap_controlledatmos",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            122,
            2,
            1.75,
            91.6,
            "CrossdockTransfer_ControlledAtmos_inbound_out_2h_cap_Lot061"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_062",
            "pallet_split_store_citycrossdock",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            175,
            3,
            1.9,
            87.1,
            "CrossdockTransfer_CityCrossDock_pallet_split_store_Lot062"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_063",
            "dock_door_assign_kiranamorningdrop",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            238,
            4,
            2.05,
            82.6,
            "CrossdockTransfer_KiranaMorningDrop_dock_door_assign_Lot063"
        ));
        return rows;
    }

    private static List<CrossdockTransferControlSpec> loadDarkStoreStageSpecs() {
        List<CrossdockTransferControlSpec> rows = new ArrayList<>(22);
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_064",
            "shortage_backfill_controlledatmos",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "BasmatiPaddy_CrossdockTransfer",
            66,
            5,
            1.0,
            92.8,
            "CrossdockTransfer_ControlledAtmos_shortage_backfill_Lot064"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_065",
            "seal_tag_mismatch_citycrossdock",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "ExoticBerries_CrossdockTransfer",
            94,
            1,
            1.15,
            89.4,
            "CrossdockTransfer_CityCrossDock_seal_tag_mismatch_Lot065"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_066",
            "inbound_out_2h_cap_kiranamorningdrop",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "TableGrapes_CrossdockTransfer",
            137,
            2,
            1.3,
            92.8,
            "CrossdockTransfer_KiranaMorningDrop_inbound_out_2h_cap_Lot066"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_067",
            "pallet_split_store_directharvestbox",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "HighOilGroundnut_CrossdockTransfer",
            190,
            3,
            1.45,
            88.3,
            "CrossdockTransfer_DirectHarvestBox_pallet_split_store_Lot067"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_068",
            "dock_door_assign_exportphytolane",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "LeafyGreens_CrossdockTransfer",
            253,
            4,
            1.6,
            83.8,
            "CrossdockTransfer_ExportPhytoLane_dock_door_assign_Lot068"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_069",
            "shortage_backfill_foodbankrecovery",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "BasmatiPaddy_CrossdockTransfer",
            66,
            5,
            1.75,
            95.6,
            "CrossdockTransfer_FoodBankRecovery_shortage_backfill_Lot069"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_070",
            "seal_tag_mismatch_fpoaggregation",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "ExoticBerries_CrossdockTransfer",
            84,
            1,
            1.9,
            92.8,
            "CrossdockTransfer_FpoAggregation_seal_tag_mismatch_Lot070"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_071",
            "inbound_out_2h_cap_packhouseline",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "TableGrapes_CrossdockTransfer",
            112,
            2,
            2.05,
            89.4,
            "CrossdockTransfer_PackhouseLine_inbound_out_2h_cap_Lot071"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_072",
            "pallet_split_store_reefertrunkline",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "HighOilGroundnut_CrossdockTransfer",
            155,
            3,
            1.0,
            92.8,
            "CrossdockTransfer_ReeferTrunkLine_pallet_split_store_Lot072"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_073",
            "dock_door_assign_hyperlocaldarkstore",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "LeafyGreens_CrossdockTransfer",
            208,
            4,
            1.15,
            88.3,
            "CrossdockTransfer_HyperlocalDarkStore_dock_door_assign_Lot073"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_074",
            "shortage_backfill_horecakitchensupply",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "BasmatiPaddy_CrossdockTransfer",
            271,
            5,
            1.3,
            83.8,
            "CrossdockTransfer_HorecaKitchenSupply_shortage_backfill_Lot074"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_075",
            "seal_tag_mismatch_mandispotauction",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "ExoticBerries_CrossdockTransfer",
            84,
            1,
            1.45,
            95.6,
            "CrossdockTransfer_MandiSpotAuction_seal_tag_mismatch_Lot075"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_076",
            "inbound_out_2h_cap_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "TableGrapes_CrossdockTransfer",
            45,
            2,
            1.6,
            92.8,
            "CrossdockTransfer_PulpProcessingDiv_inbound_out_2h_cap_Lot076"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_077",
            "pallet_split_store_villagecollection",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "HighOilGroundnut_CrossdockTransfer",
            73,
            3,
            1.75,
            89.4,
            "CrossdockTransfer_VillageCollection_pallet_split_store_Lot077"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_078",
            "dock_door_assign_hydrocoolingbay",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "LeafyGreens_CrossdockTransfer",
            116,
            4,
            1.9,
            92.8,
            "CrossdockTransfer_HydroCoolingBay_dock_door_assign_Lot078"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_079",
            "shortage_backfill_controlledatmos",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "BasmatiPaddy_CrossdockTransfer",
            169,
            5,
            2.05,
            88.3,
            "CrossdockTransfer_ControlledAtmos_shortage_backfill_Lot079"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_080",
            "seal_tag_mismatch_citycrossdock",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "ExoticBerries_CrossdockTransfer",
            232,
            1,
            1.0,
            83.8,
            "CrossdockTransfer_CityCrossDock_seal_tag_mismatch_Lot080"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_081",
            "inbound_out_2h_cap_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "TableGrapes_CrossdockTransfer",
            45,
            2,
            1.15,
            95.6,
            "CrossdockTransfer_KiranaMorningDrop_inbound_out_2h_cap_Lot081"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_082",
            "pallet_split_store_directharvestbox",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "HighOilGroundnut_CrossdockTransfer",
            63,
            3,
            1.3,
            92.8,
            "CrossdockTransfer_DirectHarvestBox_pallet_split_store_Lot082"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_083",
            "dock_door_assign_exportphytolane",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "LeafyGreens_CrossdockTransfer",
            91,
            4,
            1.45,
            89.4,
            "CrossdockTransfer_ExportPhytoLane_dock_door_assign_Lot083"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_084",
            "shortage_backfill_foodbankrecovery",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "BasmatiPaddy_CrossdockTransfer",
            134,
            5,
            1.6,
            92.8,
            "CrossdockTransfer_FoodBankRecovery_shortage_backfill_Lot084"
        ));
        return rows;
    }

    private static List<CrossdockTransferControlSpec> loadSettlementStageSpecs() {
        List<CrossdockTransferControlSpec> rows = new ArrayList<>(22);
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_085",
            "seal_tag_mismatch_directharvestbox",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            247,
            1,
            1.75,
            85.0,
            "CrossdockTransfer_DirectHarvestBox_seal_tag_mismatch_Lot085"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_086",
            "inbound_out_2h_cap_exportphytolane",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            60,
            2,
            1.9,
            96.8,
            "CrossdockTransfer_ExportPhytoLane_inbound_out_2h_cap_Lot086"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_087",
            "pallet_split_store_foodbankrecovery",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            78,
            3,
            2.05,
            94.0,
            "CrossdockTransfer_FoodBankRecovery_pallet_split_store_Lot087"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_088",
            "dock_door_assign_fpoaggregation",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            106,
            4,
            1.0,
            90.6,
            "CrossdockTransfer_FpoAggregation_dock_door_assign_Lot088"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_089",
            "shortage_backfill_packhouseline",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            149,
            5,
            1.15,
            86.8,
            "CrossdockTransfer_PackhouseLine_shortage_backfill_Lot089"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_090",
            "seal_tag_mismatch_reefertrunkline",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            202,
            1,
            1.3,
            89.5,
            "CrossdockTransfer_ReeferTrunkLine_seal_tag_mismatch_Lot090"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_091",
            "inbound_out_2h_cap_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            265,
            2,
            1.45,
            85.0,
            "CrossdockTransfer_HyperlocalDarkStore_inbound_out_2h_cap_Lot091"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_092",
            "pallet_split_store_horecakitchensupply",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            78,
            3,
            1.6,
            96.8,
            "CrossdockTransfer_HorecaKitchenSupply_pallet_split_store_Lot092"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_093",
            "dock_door_assign_mandispotauction",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            96,
            4,
            1.75,
            94.0,
            "CrossdockTransfer_MandiSpotAuction_dock_door_assign_Lot093"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_094",
            "shortage_backfill_pulpprocessingdiv",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            124,
            5,
            1.9,
            90.6,
            "CrossdockTransfer_PulpProcessingDiv_shortage_backfill_Lot094"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_095",
            "seal_tag_mismatch_villagecollection",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            110,
            1,
            2.05,
            86.8,
            "CrossdockTransfer_VillageCollection_seal_tag_mismatch_Lot095"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_096",
            "inbound_out_2h_cap_hydrocoolingbay",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            163,
            2,
            1.0,
            89.5,
            "CrossdockTransfer_HydroCoolingBay_inbound_out_2h_cap_Lot096"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_097",
            "pallet_split_store_controlledatmos",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            226,
            3,
            1.15,
            85.0,
            "CrossdockTransfer_ControlledAtmos_pallet_split_store_Lot097"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_098",
            "dock_door_assign_citycrossdock",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            39,
            4,
            1.3,
            96.8,
            "CrossdockTransfer_CityCrossDock_dock_door_assign_Lot098"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_099",
            "shortage_backfill_kiranamorningdrop",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            57,
            5,
            1.45,
            94.0,
            "CrossdockTransfer_KiranaMorningDrop_shortage_backfill_Lot099"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_100",
            "seal_tag_mismatch_directharvestbox",
            "UPI_T1_SETTLE_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            85,
            1,
            1.6,
            90.6,
            "CrossdockTransfer_DirectHarvestBox_seal_tag_mismatch_Lot100"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_inbound_out_2h_cap_101",
            "inbound_out_2h_cap_exportphytolane",
            "IOT_LORA_POLL_CROSSDOCKTRANSFER",
            "SpiceCardamom_CrossdockTransfer",
            128,
            2,
            1.75,
            86.8,
            "CrossdockTransfer_ExportPhytoLane_inbound_out_2h_cap_Lot101"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_pallet_split_store_102",
            "pallet_split_store_foodbankrecovery",
            "VRP_MILK_RUN_CROSSDOCKTRANSFER",
            "CitrusOrchards_CrossdockTransfer",
            181,
            3,
            1.9,
            89.5,
            "CrossdockTransfer_FoodBankRecovery_pallet_split_store_Lot102"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_dock_door_assign_103",
            "dock_door_assign_fpoaggregation",
            "COA_MRL_ASSAY_CROSSDOCKTRANSFER",
            "A2DairyColdChain_CrossdockTransfer",
            244,
            4,
            2.05,
            85.0,
            "CrossdockTransfer_FpoAggregation_dock_door_assign_Lot103"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_shortage_backfill_104",
            "shortage_backfill_packhouseline",
            "COLD_CHAIN_2_4C_CROSSDOCKTRANSFER",
            "SolanaceousVeg_CrossdockTransfer",
            57,
            5,
            1.0,
            96.8,
            "CrossdockTransfer_PackhouseLine_shortage_backfill_Lot104"
        ));
        rows.add(new CrossdockTransferControlSpec(
            "ac_crossdock_transfer_seal_tag_mismatch_105",
            "seal_tag_mismatch_reefertrunkline",
            "FEFO_LOT_LOCK_CROSSDOCKTRANSFER",
            "DurumWheat_CrossdockTransfer",
            75,
            1,
            1.15,
            94.0,
            "CrossdockTransfer_ReeferTrunkLine_seal_tag_mismatch_Lot105"
        ));
        return rows;
    }

    public double computeCrossdockTransferInboundOut2hCapYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CrossdockTransfer.inbound_out_2h_cap");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCrossdockTransferPalletSplitStoreYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CrossdockTransfer.pallet_split_store");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCrossdockTransferDockDoorAssignYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CrossdockTransfer.dock_door_assign");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCrossdockTransferShortageBackfillYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CrossdockTransfer.shortage_backfill");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeCrossdockTransferSealTagMismatchYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for CrossdockTransfer.seal_tag_mismatch");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
