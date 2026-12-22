package com.agriconnect.supplychain.collectioncenters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ReturnableCratePoolChainEngine {

    public record ReturnableCratePoolControlSpec(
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

    public record ReturnableCratePoolComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ReturnableCratePoolControlSpec> exceptionsFound
    ) {}

    private final Map<String, ReturnableCratePoolControlSpec> specLedger = new LinkedHashMap<>();

    public ReturnableCratePoolChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ReturnableCratePoolControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ReturnableCratePoolComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ReturnableCratePoolControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ReturnableCratePoolComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ReturnableCratePoolControlSpec> loadHarvestStageSpecs() {
        List<ReturnableCratePoolControlSpec> rows = new ArrayList<>(22);
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_001",
            "rfid_rpc_crate_id_fpoaggregation",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            48,
            2,
            1.15,
            96.4,
            "ReturnableCratePool_FpoAggregation_rfid_rpc_crate_id_Lot001"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_002",
            "deposit_escrow_fee_packhouseline",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            76,
            3,
            1.3,
            93.0,
            "ReturnableCratePool_PackhouseLine_deposit_escrow_fee_Lot002"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_003",
            "sanitize_wash_pass_reefertrunkline",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            119,
            4,
            1.45,
            89.2,
            "ReturnableCratePool_ReeferTrunkLine_sanitize_wash_pass_Lot003"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_004",
            "loss_shrinkage_rate_hyperlocaldarkstore",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            172,
            5,
            1.6,
            84.7,
            "ReturnableCratePool_HyperlocalDarkStore_loss_shrinkage_rate_Lot004"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_005",
            "hub_imbalance_move_horecakitchensupply",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            235,
            1,
            1.75,
            80.2,
            "ReturnableCratePool_HorecaKitchenSupply_hub_imbalance_move_Lot005"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_006",
            "rfid_rpc_crate_id_mandispotauction",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            48,
            2,
            1.9,
            97.0,
            "ReturnableCratePool_MandiSpotAuction_rfid_rpc_crate_id_Lot006"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_007",
            "deposit_escrow_fee_pulpprocessingdiv",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            66,
            3,
            2.05,
            96.4,
            "ReturnableCratePool_PulpProcessingDiv_deposit_escrow_fee_Lot007"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_008",
            "sanitize_wash_pass_villagecollection",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            94,
            4,
            1.0,
            93.0,
            "ReturnableCratePool_VillageCollection_sanitize_wash_pass_Lot008"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_009",
            "loss_shrinkage_rate_hydrocoolingbay",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            137,
            5,
            1.15,
            89.2,
            "ReturnableCratePool_HydroCoolingBay_loss_shrinkage_rate_Lot009"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_010",
            "hub_imbalance_move_controlledatmos",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            190,
            1,
            1.3,
            84.7,
            "ReturnableCratePool_ControlledAtmos_hub_imbalance_move_Lot010"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_011",
            "rfid_rpc_crate_id_citycrossdock",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            253,
            2,
            1.45,
            80.2,
            "ReturnableCratePool_CityCrossDock_rfid_rpc_crate_id_Lot011"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_012",
            "deposit_escrow_fee_kiranamorningdrop",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            66,
            3,
            1.6,
            97.0,
            "ReturnableCratePool_KiranaMorningDrop_deposit_escrow_fee_Lot012"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_013",
            "sanitize_wash_pass_directharvestbox",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            84,
            4,
            1.75,
            96.4,
            "ReturnableCratePool_DirectHarvestBox_sanitize_wash_pass_Lot013"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_014",
            "loss_shrinkage_rate_exportphytolane",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            112,
            5,
            1.9,
            93.0,
            "ReturnableCratePool_ExportPhytoLane_loss_shrinkage_rate_Lot014"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_015",
            "hub_imbalance_move_foodbankrecovery",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            155,
            1,
            2.05,
            89.2,
            "ReturnableCratePool_FoodBankRecovery_hub_imbalance_move_Lot015"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_016",
            "rfid_rpc_crate_id_fpoaggregation",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            208,
            2,
            1.0,
            84.7,
            "ReturnableCratePool_FpoAggregation_rfid_rpc_crate_id_Lot016"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_017",
            "deposit_escrow_fee_packhouseline",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            271,
            3,
            1.15,
            80.2,
            "ReturnableCratePool_PackhouseLine_deposit_escrow_fee_Lot017"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_018",
            "sanitize_wash_pass_reefertrunkline",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            84,
            4,
            1.3,
            97.0,
            "ReturnableCratePool_ReeferTrunkLine_sanitize_wash_pass_Lot018"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_019",
            "loss_shrinkage_rate_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            45,
            5,
            1.45,
            96.4,
            "ReturnableCratePool_HyperlocalDarkStore_loss_shrinkage_rate_Lot019"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_020",
            "hub_imbalance_move_horecakitchensupply",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            73,
            1,
            1.6,
            93.0,
            "ReturnableCratePool_HorecaKitchenSupply_hub_imbalance_move_Lot020"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_021",
            "rfid_rpc_crate_id_mandispotauction",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            116,
            2,
            1.75,
            89.2,
            "ReturnableCratePool_MandiSpotAuction_rfid_rpc_crate_id_Lot021"
        ));
        return rows;
    }

    private static List<ReturnableCratePoolControlSpec> loadSortingStageSpecs() {
        List<ReturnableCratePoolControlSpec> rows = new ArrayList<>(22);
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_022",
            "deposit_escrow_fee_hyperlocaldarkstore",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "TableGrapes_ReturnableCratePool",
            229,
            3,
            1.9,
            81.4,
            "ReturnableCratePool_HyperlocalDarkStore_deposit_escrow_fee_Lot022"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_023",
            "sanitize_wash_pass_horecakitchensupply",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "HighOilGroundnut_ReturnableCratePool",
            42,
            4,
            2.05,
            93.2,
            "ReturnableCratePool_HorecaKitchenSupply_sanitize_wash_pass_Lot023"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_024",
            "loss_shrinkage_rate_mandispotauction",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "LeafyGreens_ReturnableCratePool",
            60,
            5,
            1.0,
            97.0,
            "ReturnableCratePool_MandiSpotAuction_loss_shrinkage_rate_Lot024"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_025",
            "hub_imbalance_move_pulpprocessingdiv",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "BasmatiPaddy_ReturnableCratePool",
            88,
            1,
            1.15,
            94.2,
            "ReturnableCratePool_PulpProcessingDiv_hub_imbalance_move_Lot025"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_026",
            "rfid_rpc_crate_id_villagecollection",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "ExoticBerries_ReturnableCratePool",
            131,
            2,
            1.3,
            90.4,
            "ReturnableCratePool_VillageCollection_rfid_rpc_crate_id_Lot026"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_027",
            "deposit_escrow_fee_hydrocoolingbay",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "TableGrapes_ReturnableCratePool",
            184,
            3,
            1.45,
            85.9,
            "ReturnableCratePool_HydroCoolingBay_deposit_escrow_fee_Lot027"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_028",
            "sanitize_wash_pass_controlledatmos",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "HighOilGroundnut_ReturnableCratePool",
            247,
            4,
            1.6,
            81.4,
            "ReturnableCratePool_ControlledAtmos_sanitize_wash_pass_Lot028"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_029",
            "loss_shrinkage_rate_citycrossdock",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "LeafyGreens_ReturnableCratePool",
            60,
            5,
            1.75,
            93.2,
            "ReturnableCratePool_CityCrossDock_loss_shrinkage_rate_Lot029"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_030",
            "hub_imbalance_move_kiranamorningdrop",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "BasmatiPaddy_ReturnableCratePool",
            78,
            1,
            1.9,
            97.0,
            "ReturnableCratePool_KiranaMorningDrop_hub_imbalance_move_Lot030"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_031",
            "rfid_rpc_crate_id_directharvestbox",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "ExoticBerries_ReturnableCratePool",
            106,
            2,
            2.05,
            94.2,
            "ReturnableCratePool_DirectHarvestBox_rfid_rpc_crate_id_Lot031"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_032",
            "deposit_escrow_fee_exportphytolane",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "TableGrapes_ReturnableCratePool",
            149,
            3,
            1.0,
            90.4,
            "ReturnableCratePool_ExportPhytoLane_deposit_escrow_fee_Lot032"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_033",
            "sanitize_wash_pass_foodbankrecovery",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "HighOilGroundnut_ReturnableCratePool",
            202,
            4,
            1.15,
            85.9,
            "ReturnableCratePool_FoodBankRecovery_sanitize_wash_pass_Lot033"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_034",
            "loss_shrinkage_rate_fpoaggregation",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "LeafyGreens_ReturnableCratePool",
            265,
            5,
            1.3,
            81.4,
            "ReturnableCratePool_FpoAggregation_loss_shrinkage_rate_Lot034"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_035",
            "hub_imbalance_move_packhouseline",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "BasmatiPaddy_ReturnableCratePool",
            78,
            1,
            1.45,
            93.2,
            "ReturnableCratePool_PackhouseLine_hub_imbalance_move_Lot035"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_036",
            "rfid_rpc_crate_id_reefertrunkline",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "ExoticBerries_ReturnableCratePool",
            96,
            2,
            1.6,
            97.0,
            "ReturnableCratePool_ReeferTrunkLine_rfid_rpc_crate_id_Lot036"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_037",
            "deposit_escrow_fee_hyperlocaldarkstore",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "TableGrapes_ReturnableCratePool",
            124,
            3,
            1.75,
            94.2,
            "ReturnableCratePool_HyperlocalDarkStore_deposit_escrow_fee_Lot037"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_038",
            "sanitize_wash_pass_horecakitchensupply",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "HighOilGroundnut_ReturnableCratePool",
            110,
            4,
            1.9,
            90.4,
            "ReturnableCratePool_HorecaKitchenSupply_sanitize_wash_pass_Lot038"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_039",
            "loss_shrinkage_rate_mandispotauction",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "LeafyGreens_ReturnableCratePool",
            163,
            5,
            2.05,
            85.9,
            "ReturnableCratePool_MandiSpotAuction_loss_shrinkage_rate_Lot039"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_040",
            "hub_imbalance_move_pulpprocessingdiv",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "BasmatiPaddy_ReturnableCratePool",
            226,
            1,
            1.0,
            81.4,
            "ReturnableCratePool_PulpProcessingDiv_hub_imbalance_move_Lot040"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_041",
            "rfid_rpc_crate_id_villagecollection",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "ExoticBerries_ReturnableCratePool",
            39,
            2,
            1.15,
            93.2,
            "ReturnableCratePool_VillageCollection_rfid_rpc_crate_id_Lot041"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_042",
            "deposit_escrow_fee_hydrocoolingbay",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "TableGrapes_ReturnableCratePool",
            57,
            3,
            1.3,
            97.0,
            "ReturnableCratePool_HydroCoolingBay_deposit_escrow_fee_Lot042"
        ));
        return rows;
    }

    private static List<ReturnableCratePoolControlSpec> loadColdTransitStageSpecs() {
        List<ReturnableCratePoolControlSpec> rows = new ArrayList<>(22);
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_043",
            "sanitize_wash_pass_pulpprocessingdiv",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            125,
            4,
            1.45,
            91.6,
            "ReturnableCratePool_PulpProcessingDiv_sanitize_wash_pass_Lot043"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_044",
            "loss_shrinkage_rate_villagecollection",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            178,
            5,
            1.6,
            87.1,
            "ReturnableCratePool_VillageCollection_loss_shrinkage_rate_Lot044"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_045",
            "hub_imbalance_move_hydrocoolingbay",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            241,
            1,
            1.75,
            82.6,
            "ReturnableCratePool_HydroCoolingBay_hub_imbalance_move_Lot045"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_046",
            "rfid_rpc_crate_id_controlledatmos",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            54,
            2,
            1.9,
            94.4,
            "ReturnableCratePool_ControlledAtmos_rfid_rpc_crate_id_Lot046"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_047",
            "deposit_escrow_fee_citycrossdock",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            72,
            3,
            2.05,
            91.6,
            "ReturnableCratePool_CityCrossDock_deposit_escrow_fee_Lot047"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_048",
            "sanitize_wash_pass_kiranamorningdrop",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            100,
            4,
            1.0,
            95.4,
            "ReturnableCratePool_KiranaMorningDrop_sanitize_wash_pass_Lot048"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_049",
            "loss_shrinkage_rate_directharvestbox",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            143,
            5,
            1.15,
            91.6,
            "ReturnableCratePool_DirectHarvestBox_loss_shrinkage_rate_Lot049"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_050",
            "hub_imbalance_move_exportphytolane",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            196,
            1,
            1.3,
            87.1,
            "ReturnableCratePool_ExportPhytoLane_hub_imbalance_move_Lot050"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_051",
            "rfid_rpc_crate_id_foodbankrecovery",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            259,
            2,
            1.45,
            82.6,
            "ReturnableCratePool_FoodBankRecovery_rfid_rpc_crate_id_Lot051"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_052",
            "deposit_escrow_fee_fpoaggregation",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            72,
            3,
            1.6,
            94.4,
            "ReturnableCratePool_FpoAggregation_deposit_escrow_fee_Lot052"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_053",
            "sanitize_wash_pass_packhouseline",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            90,
            4,
            1.75,
            91.6,
            "ReturnableCratePool_PackhouseLine_sanitize_wash_pass_Lot053"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_054",
            "loss_shrinkage_rate_reefertrunkline",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            118,
            5,
            1.9,
            95.4,
            "ReturnableCratePool_ReeferTrunkLine_loss_shrinkage_rate_Lot054"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_055",
            "hub_imbalance_move_hyperlocaldarkstore",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            161,
            1,
            2.05,
            91.6,
            "ReturnableCratePool_HyperlocalDarkStore_hub_imbalance_move_Lot055"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_056",
            "rfid_rpc_crate_id_horecakitchensupply",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            214,
            2,
            1.0,
            87.1,
            "ReturnableCratePool_HorecaKitchenSupply_rfid_rpc_crate_id_Lot056"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_057",
            "deposit_escrow_fee_mandispotauction",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            220,
            3,
            1.15,
            82.6,
            "ReturnableCratePool_MandiSpotAuction_deposit_escrow_fee_Lot057"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_058",
            "sanitize_wash_pass_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            33,
            4,
            1.3,
            94.4,
            "ReturnableCratePool_PulpProcessingDiv_sanitize_wash_pass_Lot058"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_059",
            "loss_shrinkage_rate_villagecollection",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            51,
            5,
            1.45,
            91.6,
            "ReturnableCratePool_VillageCollection_loss_shrinkage_rate_Lot059"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_060",
            "hub_imbalance_move_hydrocoolingbay",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            79,
            1,
            1.6,
            95.4,
            "ReturnableCratePool_HydroCoolingBay_hub_imbalance_move_Lot060"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_061",
            "rfid_rpc_crate_id_controlledatmos",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            122,
            2,
            1.75,
            91.6,
            "ReturnableCratePool_ControlledAtmos_rfid_rpc_crate_id_Lot061"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_062",
            "deposit_escrow_fee_citycrossdock",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            175,
            3,
            1.9,
            87.1,
            "ReturnableCratePool_CityCrossDock_deposit_escrow_fee_Lot062"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_063",
            "sanitize_wash_pass_kiranamorningdrop",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            238,
            4,
            2.05,
            82.6,
            "ReturnableCratePool_KiranaMorningDrop_sanitize_wash_pass_Lot063"
        ));
        return rows;
    }

    private static List<ReturnableCratePoolControlSpec> loadDarkStoreStageSpecs() {
        List<ReturnableCratePoolControlSpec> rows = new ArrayList<>(22);
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_064",
            "loss_shrinkage_rate_controlledatmos",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "BasmatiPaddy_ReturnableCratePool",
            66,
            5,
            1.0,
            92.8,
            "ReturnableCratePool_ControlledAtmos_loss_shrinkage_rate_Lot064"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_065",
            "hub_imbalance_move_citycrossdock",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "ExoticBerries_ReturnableCratePool",
            94,
            1,
            1.15,
            89.4,
            "ReturnableCratePool_CityCrossDock_hub_imbalance_move_Lot065"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_066",
            "rfid_rpc_crate_id_kiranamorningdrop",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "TableGrapes_ReturnableCratePool",
            137,
            2,
            1.3,
            92.8,
            "ReturnableCratePool_KiranaMorningDrop_rfid_rpc_crate_id_Lot066"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_067",
            "deposit_escrow_fee_directharvestbox",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "HighOilGroundnut_ReturnableCratePool",
            190,
            3,
            1.45,
            88.3,
            "ReturnableCratePool_DirectHarvestBox_deposit_escrow_fee_Lot067"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_068",
            "sanitize_wash_pass_exportphytolane",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "LeafyGreens_ReturnableCratePool",
            253,
            4,
            1.6,
            83.8,
            "ReturnableCratePool_ExportPhytoLane_sanitize_wash_pass_Lot068"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_069",
            "loss_shrinkage_rate_foodbankrecovery",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "BasmatiPaddy_ReturnableCratePool",
            66,
            5,
            1.75,
            95.6,
            "ReturnableCratePool_FoodBankRecovery_loss_shrinkage_rate_Lot069"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_070",
            "hub_imbalance_move_fpoaggregation",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "ExoticBerries_ReturnableCratePool",
            84,
            1,
            1.9,
            92.8,
            "ReturnableCratePool_FpoAggregation_hub_imbalance_move_Lot070"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_071",
            "rfid_rpc_crate_id_packhouseline",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "TableGrapes_ReturnableCratePool",
            112,
            2,
            2.05,
            89.4,
            "ReturnableCratePool_PackhouseLine_rfid_rpc_crate_id_Lot071"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_072",
            "deposit_escrow_fee_reefertrunkline",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "HighOilGroundnut_ReturnableCratePool",
            155,
            3,
            1.0,
            92.8,
            "ReturnableCratePool_ReeferTrunkLine_deposit_escrow_fee_Lot072"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_073",
            "sanitize_wash_pass_hyperlocaldarkstore",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "LeafyGreens_ReturnableCratePool",
            208,
            4,
            1.15,
            88.3,
            "ReturnableCratePool_HyperlocalDarkStore_sanitize_wash_pass_Lot073"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_074",
            "loss_shrinkage_rate_horecakitchensupply",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "BasmatiPaddy_ReturnableCratePool",
            271,
            5,
            1.3,
            83.8,
            "ReturnableCratePool_HorecaKitchenSupply_loss_shrinkage_rate_Lot074"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_075",
            "hub_imbalance_move_mandispotauction",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "ExoticBerries_ReturnableCratePool",
            84,
            1,
            1.45,
            95.6,
            "ReturnableCratePool_MandiSpotAuction_hub_imbalance_move_Lot075"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_076",
            "rfid_rpc_crate_id_pulpprocessingdiv",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "TableGrapes_ReturnableCratePool",
            45,
            2,
            1.6,
            92.8,
            "ReturnableCratePool_PulpProcessingDiv_rfid_rpc_crate_id_Lot076"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_077",
            "deposit_escrow_fee_villagecollection",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "HighOilGroundnut_ReturnableCratePool",
            73,
            3,
            1.75,
            89.4,
            "ReturnableCratePool_VillageCollection_deposit_escrow_fee_Lot077"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_078",
            "sanitize_wash_pass_hydrocoolingbay",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "LeafyGreens_ReturnableCratePool",
            116,
            4,
            1.9,
            92.8,
            "ReturnableCratePool_HydroCoolingBay_sanitize_wash_pass_Lot078"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_079",
            "loss_shrinkage_rate_controlledatmos",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "BasmatiPaddy_ReturnableCratePool",
            169,
            5,
            2.05,
            88.3,
            "ReturnableCratePool_ControlledAtmos_loss_shrinkage_rate_Lot079"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_080",
            "hub_imbalance_move_citycrossdock",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "ExoticBerries_ReturnableCratePool",
            232,
            1,
            1.0,
            83.8,
            "ReturnableCratePool_CityCrossDock_hub_imbalance_move_Lot080"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_081",
            "rfid_rpc_crate_id_kiranamorningdrop",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "TableGrapes_ReturnableCratePool",
            45,
            2,
            1.15,
            95.6,
            "ReturnableCratePool_KiranaMorningDrop_rfid_rpc_crate_id_Lot081"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_082",
            "deposit_escrow_fee_directharvestbox",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "HighOilGroundnut_ReturnableCratePool",
            63,
            3,
            1.3,
            92.8,
            "ReturnableCratePool_DirectHarvestBox_deposit_escrow_fee_Lot082"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_083",
            "sanitize_wash_pass_exportphytolane",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "LeafyGreens_ReturnableCratePool",
            91,
            4,
            1.45,
            89.4,
            "ReturnableCratePool_ExportPhytoLane_sanitize_wash_pass_Lot083"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_084",
            "loss_shrinkage_rate_foodbankrecovery",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "BasmatiPaddy_ReturnableCratePool",
            134,
            5,
            1.6,
            92.8,
            "ReturnableCratePool_FoodBankRecovery_loss_shrinkage_rate_Lot084"
        ));
        return rows;
    }

    private static List<ReturnableCratePoolControlSpec> loadSettlementStageSpecs() {
        List<ReturnableCratePoolControlSpec> rows = new ArrayList<>(22);
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_085",
            "hub_imbalance_move_directharvestbox",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            247,
            1,
            1.75,
            85.0,
            "ReturnableCratePool_DirectHarvestBox_hub_imbalance_move_Lot085"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_086",
            "rfid_rpc_crate_id_exportphytolane",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            60,
            2,
            1.9,
            96.8,
            "ReturnableCratePool_ExportPhytoLane_rfid_rpc_crate_id_Lot086"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_087",
            "deposit_escrow_fee_foodbankrecovery",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            78,
            3,
            2.05,
            94.0,
            "ReturnableCratePool_FoodBankRecovery_deposit_escrow_fee_Lot087"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_088",
            "sanitize_wash_pass_fpoaggregation",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            106,
            4,
            1.0,
            90.6,
            "ReturnableCratePool_FpoAggregation_sanitize_wash_pass_Lot088"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_089",
            "loss_shrinkage_rate_packhouseline",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            149,
            5,
            1.15,
            86.8,
            "ReturnableCratePool_PackhouseLine_loss_shrinkage_rate_Lot089"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_090",
            "hub_imbalance_move_reefertrunkline",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            202,
            1,
            1.3,
            89.5,
            "ReturnableCratePool_ReeferTrunkLine_hub_imbalance_move_Lot090"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_091",
            "rfid_rpc_crate_id_hyperlocaldarkstore",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            265,
            2,
            1.45,
            85.0,
            "ReturnableCratePool_HyperlocalDarkStore_rfid_rpc_crate_id_Lot091"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_092",
            "deposit_escrow_fee_horecakitchensupply",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            78,
            3,
            1.6,
            96.8,
            "ReturnableCratePool_HorecaKitchenSupply_deposit_escrow_fee_Lot092"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_093",
            "sanitize_wash_pass_mandispotauction",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            96,
            4,
            1.75,
            94.0,
            "ReturnableCratePool_MandiSpotAuction_sanitize_wash_pass_Lot093"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_094",
            "loss_shrinkage_rate_pulpprocessingdiv",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            124,
            5,
            1.9,
            90.6,
            "ReturnableCratePool_PulpProcessingDiv_loss_shrinkage_rate_Lot094"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_095",
            "hub_imbalance_move_villagecollection",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            110,
            1,
            2.05,
            86.8,
            "ReturnableCratePool_VillageCollection_hub_imbalance_move_Lot095"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_096",
            "rfid_rpc_crate_id_hydrocoolingbay",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            163,
            2,
            1.0,
            89.5,
            "ReturnableCratePool_HydroCoolingBay_rfid_rpc_crate_id_Lot096"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_097",
            "deposit_escrow_fee_controlledatmos",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            226,
            3,
            1.15,
            85.0,
            "ReturnableCratePool_ControlledAtmos_deposit_escrow_fee_Lot097"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_098",
            "sanitize_wash_pass_citycrossdock",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            39,
            4,
            1.3,
            96.8,
            "ReturnableCratePool_CityCrossDock_sanitize_wash_pass_Lot098"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_099",
            "loss_shrinkage_rate_kiranamorningdrop",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            57,
            5,
            1.45,
            94.0,
            "ReturnableCratePool_KiranaMorningDrop_loss_shrinkage_rate_Lot099"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_100",
            "hub_imbalance_move_directharvestbox",
            "UPI_T1_SETTLE_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            85,
            1,
            1.6,
            90.6,
            "ReturnableCratePool_DirectHarvestBox_hub_imbalance_move_Lot100"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_rfid_rpc_crate_id_101",
            "rfid_rpc_crate_id_exportphytolane",
            "IOT_LORA_POLL_RETURNABLECRATEPOOL",
            "SpiceCardamom_ReturnableCratePool",
            128,
            2,
            1.75,
            86.8,
            "ReturnableCratePool_ExportPhytoLane_rfid_rpc_crate_id_Lot101"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_deposit_escrow_fee_102",
            "deposit_escrow_fee_foodbankrecovery",
            "VRP_MILK_RUN_RETURNABLECRATEPOOL",
            "CitrusOrchards_ReturnableCratePool",
            181,
            3,
            1.9,
            89.5,
            "ReturnableCratePool_FoodBankRecovery_deposit_escrow_fee_Lot102"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_sanitize_wash_pass_103",
            "sanitize_wash_pass_fpoaggregation",
            "COA_MRL_ASSAY_RETURNABLECRATEPOOL",
            "A2DairyColdChain_ReturnableCratePool",
            244,
            4,
            2.05,
            85.0,
            "ReturnableCratePool_FpoAggregation_sanitize_wash_pass_Lot103"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_loss_shrinkage_rate_104",
            "loss_shrinkage_rate_packhouseline",
            "COLD_CHAIN_2_4C_RETURNABLECRATEPOOL",
            "SolanaceousVeg_ReturnableCratePool",
            57,
            5,
            1.0,
            96.8,
            "ReturnableCratePool_PackhouseLine_loss_shrinkage_rate_Lot104"
        ));
        rows.add(new ReturnableCratePoolControlSpec(
            "ac_returnable_crate_pool_hub_imbalance_move_105",
            "hub_imbalance_move_reefertrunkline",
            "FEFO_LOT_LOCK_RETURNABLECRATEPOOL",
            "DurumWheat_ReturnableCratePool",
            75,
            1,
            1.15,
            94.0,
            "ReturnableCratePool_ReeferTrunkLine_hub_imbalance_move_Lot105"
        ));
        return rows;
    }

    public double computeReturnableCratePoolRfidRpcCrateIdYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ReturnableCratePool.rfid_rpc_crate_id");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeReturnableCratePoolDepositEscrowFeeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ReturnableCratePool.deposit_escrow_fee");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeReturnableCratePoolSanitizeWashPassYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ReturnableCratePool.sanitize_wash_pass");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeReturnableCratePoolLossShrinkageRateYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ReturnableCratePool.loss_shrinkage_rate");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeReturnableCratePoolHubImbalanceMoveYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ReturnableCratePool.hub_imbalance_move");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
