package com.agriconnect.supplychain.platformreliability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PessimisticStockTxChainEngine {

    public record PessimisticStockTxControlSpec(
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

    public record PessimisticStockTxComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<PessimisticStockTxControlSpec> exceptionsFound
    ) {}

    private final Map<String, PessimisticStockTxControlSpec> specLedger = new LinkedHashMap<>();

    public PessimisticStockTxChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<PessimisticStockTxControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public PessimisticStockTxComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<PessimisticStockTxControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new PessimisticStockTxComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<PessimisticStockTxControlSpec> loadHarvestStageSpecs() {
        List<PessimisticStockTxControlSpec> rows = new ArrayList<>(22);
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_001",
            "select_for_update_fpoaggregation",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            48,
            2,
            1.15,
            96.4,
            "PessimisticStockTx_FpoAggregation_select_for_update_Lot001"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_002",
            "lock_timeout_2s_packhouseline",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            76,
            3,
            1.3,
            93.0,
            "PessimisticStockTx_PackhouseLine_lock_timeout_2s_Lot002"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_003",
            "deadlock_canon_id_reefertrunkline",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            119,
            4,
            1.45,
            89.2,
            "PessimisticStockTx_ReeferTrunkLine_deadlock_canon_id_Lot003"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_004",
            "retry_idempotent_hyperlocaldarkstore",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            172,
            5,
            1.6,
            84.7,
            "PessimisticStockTx_HyperlocalDarkStore_retry_idempotent_Lot004"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_005",
            "tx_bound_check_horecakitchensupply",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            235,
            1,
            1.75,
            80.2,
            "PessimisticStockTx_HorecaKitchenSupply_tx_bound_check_Lot005"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_006",
            "select_for_update_mandispotauction",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            48,
            2,
            1.9,
            97.0,
            "PessimisticStockTx_MandiSpotAuction_select_for_update_Lot006"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_007",
            "lock_timeout_2s_pulpprocessingdiv",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            66,
            3,
            2.05,
            96.4,
            "PessimisticStockTx_PulpProcessingDiv_lock_timeout_2s_Lot007"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_008",
            "deadlock_canon_id_villagecollection",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            94,
            4,
            1.0,
            93.0,
            "PessimisticStockTx_VillageCollection_deadlock_canon_id_Lot008"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_009",
            "retry_idempotent_hydrocoolingbay",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            137,
            5,
            1.15,
            89.2,
            "PessimisticStockTx_HydroCoolingBay_retry_idempotent_Lot009"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_010",
            "tx_bound_check_controlledatmos",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            190,
            1,
            1.3,
            84.7,
            "PessimisticStockTx_ControlledAtmos_tx_bound_check_Lot010"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_011",
            "select_for_update_citycrossdock",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            253,
            2,
            1.45,
            80.2,
            "PessimisticStockTx_CityCrossDock_select_for_update_Lot011"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_012",
            "lock_timeout_2s_kiranamorningdrop",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            66,
            3,
            1.6,
            97.0,
            "PessimisticStockTx_KiranaMorningDrop_lock_timeout_2s_Lot012"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_013",
            "deadlock_canon_id_directharvestbox",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            84,
            4,
            1.75,
            96.4,
            "PessimisticStockTx_DirectHarvestBox_deadlock_canon_id_Lot013"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_014",
            "retry_idempotent_exportphytolane",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            112,
            5,
            1.9,
            93.0,
            "PessimisticStockTx_ExportPhytoLane_retry_idempotent_Lot014"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_015",
            "tx_bound_check_foodbankrecovery",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            155,
            1,
            2.05,
            89.2,
            "PessimisticStockTx_FoodBankRecovery_tx_bound_check_Lot015"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_016",
            "select_for_update_fpoaggregation",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            208,
            2,
            1.0,
            84.7,
            "PessimisticStockTx_FpoAggregation_select_for_update_Lot016"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_017",
            "lock_timeout_2s_packhouseline",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            271,
            3,
            1.15,
            80.2,
            "PessimisticStockTx_PackhouseLine_lock_timeout_2s_Lot017"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_018",
            "deadlock_canon_id_reefertrunkline",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            84,
            4,
            1.3,
            97.0,
            "PessimisticStockTx_ReeferTrunkLine_deadlock_canon_id_Lot018"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_019",
            "retry_idempotent_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            45,
            5,
            1.45,
            96.4,
            "PessimisticStockTx_HyperlocalDarkStore_retry_idempotent_Lot019"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_020",
            "tx_bound_check_horecakitchensupply",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            73,
            1,
            1.6,
            93.0,
            "PessimisticStockTx_HorecaKitchenSupply_tx_bound_check_Lot020"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_021",
            "select_for_update_mandispotauction",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            116,
            2,
            1.75,
            89.2,
            "PessimisticStockTx_MandiSpotAuction_select_for_update_Lot021"
        ));
        return rows;
    }

    private static List<PessimisticStockTxControlSpec> loadSortingStageSpecs() {
        List<PessimisticStockTxControlSpec> rows = new ArrayList<>(22);
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_022",
            "lock_timeout_2s_hyperlocaldarkstore",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "TableGrapes_PessimisticStockTx",
            229,
            3,
            1.9,
            81.4,
            "PessimisticStockTx_HyperlocalDarkStore_lock_timeout_2s_Lot022"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_023",
            "deadlock_canon_id_horecakitchensupply",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "HighOilGroundnut_PessimisticStockTx",
            42,
            4,
            2.05,
            93.2,
            "PessimisticStockTx_HorecaKitchenSupply_deadlock_canon_id_Lot023"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_024",
            "retry_idempotent_mandispotauction",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "LeafyGreens_PessimisticStockTx",
            60,
            5,
            1.0,
            97.0,
            "PessimisticStockTx_MandiSpotAuction_retry_idempotent_Lot024"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_025",
            "tx_bound_check_pulpprocessingdiv",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "BasmatiPaddy_PessimisticStockTx",
            88,
            1,
            1.15,
            94.2,
            "PessimisticStockTx_PulpProcessingDiv_tx_bound_check_Lot025"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_026",
            "select_for_update_villagecollection",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "ExoticBerries_PessimisticStockTx",
            131,
            2,
            1.3,
            90.4,
            "PessimisticStockTx_VillageCollection_select_for_update_Lot026"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_027",
            "lock_timeout_2s_hydrocoolingbay",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "TableGrapes_PessimisticStockTx",
            184,
            3,
            1.45,
            85.9,
            "PessimisticStockTx_HydroCoolingBay_lock_timeout_2s_Lot027"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_028",
            "deadlock_canon_id_controlledatmos",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "HighOilGroundnut_PessimisticStockTx",
            247,
            4,
            1.6,
            81.4,
            "PessimisticStockTx_ControlledAtmos_deadlock_canon_id_Lot028"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_029",
            "retry_idempotent_citycrossdock",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "LeafyGreens_PessimisticStockTx",
            60,
            5,
            1.75,
            93.2,
            "PessimisticStockTx_CityCrossDock_retry_idempotent_Lot029"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_030",
            "tx_bound_check_kiranamorningdrop",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "BasmatiPaddy_PessimisticStockTx",
            78,
            1,
            1.9,
            97.0,
            "PessimisticStockTx_KiranaMorningDrop_tx_bound_check_Lot030"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_031",
            "select_for_update_directharvestbox",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "ExoticBerries_PessimisticStockTx",
            106,
            2,
            2.05,
            94.2,
            "PessimisticStockTx_DirectHarvestBox_select_for_update_Lot031"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_032",
            "lock_timeout_2s_exportphytolane",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "TableGrapes_PessimisticStockTx",
            149,
            3,
            1.0,
            90.4,
            "PessimisticStockTx_ExportPhytoLane_lock_timeout_2s_Lot032"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_033",
            "deadlock_canon_id_foodbankrecovery",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "HighOilGroundnut_PessimisticStockTx",
            202,
            4,
            1.15,
            85.9,
            "PessimisticStockTx_FoodBankRecovery_deadlock_canon_id_Lot033"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_034",
            "retry_idempotent_fpoaggregation",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "LeafyGreens_PessimisticStockTx",
            265,
            5,
            1.3,
            81.4,
            "PessimisticStockTx_FpoAggregation_retry_idempotent_Lot034"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_035",
            "tx_bound_check_packhouseline",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "BasmatiPaddy_PessimisticStockTx",
            78,
            1,
            1.45,
            93.2,
            "PessimisticStockTx_PackhouseLine_tx_bound_check_Lot035"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_036",
            "select_for_update_reefertrunkline",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "ExoticBerries_PessimisticStockTx",
            96,
            2,
            1.6,
            97.0,
            "PessimisticStockTx_ReeferTrunkLine_select_for_update_Lot036"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_037",
            "lock_timeout_2s_hyperlocaldarkstore",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "TableGrapes_PessimisticStockTx",
            124,
            3,
            1.75,
            94.2,
            "PessimisticStockTx_HyperlocalDarkStore_lock_timeout_2s_Lot037"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_038",
            "deadlock_canon_id_horecakitchensupply",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "HighOilGroundnut_PessimisticStockTx",
            110,
            4,
            1.9,
            90.4,
            "PessimisticStockTx_HorecaKitchenSupply_deadlock_canon_id_Lot038"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_039",
            "retry_idempotent_mandispotauction",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "LeafyGreens_PessimisticStockTx",
            163,
            5,
            2.05,
            85.9,
            "PessimisticStockTx_MandiSpotAuction_retry_idempotent_Lot039"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_040",
            "tx_bound_check_pulpprocessingdiv",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "BasmatiPaddy_PessimisticStockTx",
            226,
            1,
            1.0,
            81.4,
            "PessimisticStockTx_PulpProcessingDiv_tx_bound_check_Lot040"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_041",
            "select_for_update_villagecollection",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "ExoticBerries_PessimisticStockTx",
            39,
            2,
            1.15,
            93.2,
            "PessimisticStockTx_VillageCollection_select_for_update_Lot041"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_042",
            "lock_timeout_2s_hydrocoolingbay",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "TableGrapes_PessimisticStockTx",
            57,
            3,
            1.3,
            97.0,
            "PessimisticStockTx_HydroCoolingBay_lock_timeout_2s_Lot042"
        ));
        return rows;
    }

    private static List<PessimisticStockTxControlSpec> loadColdTransitStageSpecs() {
        List<PessimisticStockTxControlSpec> rows = new ArrayList<>(22);
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_043",
            "deadlock_canon_id_pulpprocessingdiv",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            125,
            4,
            1.45,
            91.6,
            "PessimisticStockTx_PulpProcessingDiv_deadlock_canon_id_Lot043"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_044",
            "retry_idempotent_villagecollection",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            178,
            5,
            1.6,
            87.1,
            "PessimisticStockTx_VillageCollection_retry_idempotent_Lot044"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_045",
            "tx_bound_check_hydrocoolingbay",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            241,
            1,
            1.75,
            82.6,
            "PessimisticStockTx_HydroCoolingBay_tx_bound_check_Lot045"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_046",
            "select_for_update_controlledatmos",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            54,
            2,
            1.9,
            94.4,
            "PessimisticStockTx_ControlledAtmos_select_for_update_Lot046"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_047",
            "lock_timeout_2s_citycrossdock",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            72,
            3,
            2.05,
            91.6,
            "PessimisticStockTx_CityCrossDock_lock_timeout_2s_Lot047"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_048",
            "deadlock_canon_id_kiranamorningdrop",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            100,
            4,
            1.0,
            95.4,
            "PessimisticStockTx_KiranaMorningDrop_deadlock_canon_id_Lot048"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_049",
            "retry_idempotent_directharvestbox",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            143,
            5,
            1.15,
            91.6,
            "PessimisticStockTx_DirectHarvestBox_retry_idempotent_Lot049"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_050",
            "tx_bound_check_exportphytolane",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            196,
            1,
            1.3,
            87.1,
            "PessimisticStockTx_ExportPhytoLane_tx_bound_check_Lot050"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_051",
            "select_for_update_foodbankrecovery",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            259,
            2,
            1.45,
            82.6,
            "PessimisticStockTx_FoodBankRecovery_select_for_update_Lot051"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_052",
            "lock_timeout_2s_fpoaggregation",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            72,
            3,
            1.6,
            94.4,
            "PessimisticStockTx_FpoAggregation_lock_timeout_2s_Lot052"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_053",
            "deadlock_canon_id_packhouseline",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            90,
            4,
            1.75,
            91.6,
            "PessimisticStockTx_PackhouseLine_deadlock_canon_id_Lot053"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_054",
            "retry_idempotent_reefertrunkline",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            118,
            5,
            1.9,
            95.4,
            "PessimisticStockTx_ReeferTrunkLine_retry_idempotent_Lot054"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_055",
            "tx_bound_check_hyperlocaldarkstore",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            161,
            1,
            2.05,
            91.6,
            "PessimisticStockTx_HyperlocalDarkStore_tx_bound_check_Lot055"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_056",
            "select_for_update_horecakitchensupply",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            214,
            2,
            1.0,
            87.1,
            "PessimisticStockTx_HorecaKitchenSupply_select_for_update_Lot056"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_057",
            "lock_timeout_2s_mandispotauction",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            220,
            3,
            1.15,
            82.6,
            "PessimisticStockTx_MandiSpotAuction_lock_timeout_2s_Lot057"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_058",
            "deadlock_canon_id_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            33,
            4,
            1.3,
            94.4,
            "PessimisticStockTx_PulpProcessingDiv_deadlock_canon_id_Lot058"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_059",
            "retry_idempotent_villagecollection",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            51,
            5,
            1.45,
            91.6,
            "PessimisticStockTx_VillageCollection_retry_idempotent_Lot059"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_060",
            "tx_bound_check_hydrocoolingbay",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            79,
            1,
            1.6,
            95.4,
            "PessimisticStockTx_HydroCoolingBay_tx_bound_check_Lot060"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_061",
            "select_for_update_controlledatmos",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            122,
            2,
            1.75,
            91.6,
            "PessimisticStockTx_ControlledAtmos_select_for_update_Lot061"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_062",
            "lock_timeout_2s_citycrossdock",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            175,
            3,
            1.9,
            87.1,
            "PessimisticStockTx_CityCrossDock_lock_timeout_2s_Lot062"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_063",
            "deadlock_canon_id_kiranamorningdrop",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            238,
            4,
            2.05,
            82.6,
            "PessimisticStockTx_KiranaMorningDrop_deadlock_canon_id_Lot063"
        ));
        return rows;
    }

    private static List<PessimisticStockTxControlSpec> loadDarkStoreStageSpecs() {
        List<PessimisticStockTxControlSpec> rows = new ArrayList<>(22);
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_064",
            "retry_idempotent_controlledatmos",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "BasmatiPaddy_PessimisticStockTx",
            66,
            5,
            1.0,
            92.8,
            "PessimisticStockTx_ControlledAtmos_retry_idempotent_Lot064"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_065",
            "tx_bound_check_citycrossdock",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "ExoticBerries_PessimisticStockTx",
            94,
            1,
            1.15,
            89.4,
            "PessimisticStockTx_CityCrossDock_tx_bound_check_Lot065"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_066",
            "select_for_update_kiranamorningdrop",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "TableGrapes_PessimisticStockTx",
            137,
            2,
            1.3,
            92.8,
            "PessimisticStockTx_KiranaMorningDrop_select_for_update_Lot066"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_067",
            "lock_timeout_2s_directharvestbox",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "HighOilGroundnut_PessimisticStockTx",
            190,
            3,
            1.45,
            88.3,
            "PessimisticStockTx_DirectHarvestBox_lock_timeout_2s_Lot067"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_068",
            "deadlock_canon_id_exportphytolane",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "LeafyGreens_PessimisticStockTx",
            253,
            4,
            1.6,
            83.8,
            "PessimisticStockTx_ExportPhytoLane_deadlock_canon_id_Lot068"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_069",
            "retry_idempotent_foodbankrecovery",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "BasmatiPaddy_PessimisticStockTx",
            66,
            5,
            1.75,
            95.6,
            "PessimisticStockTx_FoodBankRecovery_retry_idempotent_Lot069"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_070",
            "tx_bound_check_fpoaggregation",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "ExoticBerries_PessimisticStockTx",
            84,
            1,
            1.9,
            92.8,
            "PessimisticStockTx_FpoAggregation_tx_bound_check_Lot070"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_071",
            "select_for_update_packhouseline",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "TableGrapes_PessimisticStockTx",
            112,
            2,
            2.05,
            89.4,
            "PessimisticStockTx_PackhouseLine_select_for_update_Lot071"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_072",
            "lock_timeout_2s_reefertrunkline",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "HighOilGroundnut_PessimisticStockTx",
            155,
            3,
            1.0,
            92.8,
            "PessimisticStockTx_ReeferTrunkLine_lock_timeout_2s_Lot072"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_073",
            "deadlock_canon_id_hyperlocaldarkstore",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "LeafyGreens_PessimisticStockTx",
            208,
            4,
            1.15,
            88.3,
            "PessimisticStockTx_HyperlocalDarkStore_deadlock_canon_id_Lot073"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_074",
            "retry_idempotent_horecakitchensupply",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "BasmatiPaddy_PessimisticStockTx",
            271,
            5,
            1.3,
            83.8,
            "PessimisticStockTx_HorecaKitchenSupply_retry_idempotent_Lot074"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_075",
            "tx_bound_check_mandispotauction",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "ExoticBerries_PessimisticStockTx",
            84,
            1,
            1.45,
            95.6,
            "PessimisticStockTx_MandiSpotAuction_tx_bound_check_Lot075"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_076",
            "select_for_update_pulpprocessingdiv",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "TableGrapes_PessimisticStockTx",
            45,
            2,
            1.6,
            92.8,
            "PessimisticStockTx_PulpProcessingDiv_select_for_update_Lot076"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_077",
            "lock_timeout_2s_villagecollection",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "HighOilGroundnut_PessimisticStockTx",
            73,
            3,
            1.75,
            89.4,
            "PessimisticStockTx_VillageCollection_lock_timeout_2s_Lot077"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_078",
            "deadlock_canon_id_hydrocoolingbay",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "LeafyGreens_PessimisticStockTx",
            116,
            4,
            1.9,
            92.8,
            "PessimisticStockTx_HydroCoolingBay_deadlock_canon_id_Lot078"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_079",
            "retry_idempotent_controlledatmos",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "BasmatiPaddy_PessimisticStockTx",
            169,
            5,
            2.05,
            88.3,
            "PessimisticStockTx_ControlledAtmos_retry_idempotent_Lot079"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_080",
            "tx_bound_check_citycrossdock",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "ExoticBerries_PessimisticStockTx",
            232,
            1,
            1.0,
            83.8,
            "PessimisticStockTx_CityCrossDock_tx_bound_check_Lot080"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_081",
            "select_for_update_kiranamorningdrop",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "TableGrapes_PessimisticStockTx",
            45,
            2,
            1.15,
            95.6,
            "PessimisticStockTx_KiranaMorningDrop_select_for_update_Lot081"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_082",
            "lock_timeout_2s_directharvestbox",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "HighOilGroundnut_PessimisticStockTx",
            63,
            3,
            1.3,
            92.8,
            "PessimisticStockTx_DirectHarvestBox_lock_timeout_2s_Lot082"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_083",
            "deadlock_canon_id_exportphytolane",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "LeafyGreens_PessimisticStockTx",
            91,
            4,
            1.45,
            89.4,
            "PessimisticStockTx_ExportPhytoLane_deadlock_canon_id_Lot083"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_084",
            "retry_idempotent_foodbankrecovery",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "BasmatiPaddy_PessimisticStockTx",
            134,
            5,
            1.6,
            92.8,
            "PessimisticStockTx_FoodBankRecovery_retry_idempotent_Lot084"
        ));
        return rows;
    }

    private static List<PessimisticStockTxControlSpec> loadSettlementStageSpecs() {
        List<PessimisticStockTxControlSpec> rows = new ArrayList<>(22);
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_085",
            "tx_bound_check_directharvestbox",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            247,
            1,
            1.75,
            85.0,
            "PessimisticStockTx_DirectHarvestBox_tx_bound_check_Lot085"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_086",
            "select_for_update_exportphytolane",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            60,
            2,
            1.9,
            96.8,
            "PessimisticStockTx_ExportPhytoLane_select_for_update_Lot086"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_087",
            "lock_timeout_2s_foodbankrecovery",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            78,
            3,
            2.05,
            94.0,
            "PessimisticStockTx_FoodBankRecovery_lock_timeout_2s_Lot087"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_088",
            "deadlock_canon_id_fpoaggregation",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            106,
            4,
            1.0,
            90.6,
            "PessimisticStockTx_FpoAggregation_deadlock_canon_id_Lot088"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_089",
            "retry_idempotent_packhouseline",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            149,
            5,
            1.15,
            86.8,
            "PessimisticStockTx_PackhouseLine_retry_idempotent_Lot089"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_090",
            "tx_bound_check_reefertrunkline",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            202,
            1,
            1.3,
            89.5,
            "PessimisticStockTx_ReeferTrunkLine_tx_bound_check_Lot090"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_091",
            "select_for_update_hyperlocaldarkstore",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            265,
            2,
            1.45,
            85.0,
            "PessimisticStockTx_HyperlocalDarkStore_select_for_update_Lot091"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_092",
            "lock_timeout_2s_horecakitchensupply",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            78,
            3,
            1.6,
            96.8,
            "PessimisticStockTx_HorecaKitchenSupply_lock_timeout_2s_Lot092"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_093",
            "deadlock_canon_id_mandispotauction",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            96,
            4,
            1.75,
            94.0,
            "PessimisticStockTx_MandiSpotAuction_deadlock_canon_id_Lot093"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_094",
            "retry_idempotent_pulpprocessingdiv",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            124,
            5,
            1.9,
            90.6,
            "PessimisticStockTx_PulpProcessingDiv_retry_idempotent_Lot094"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_095",
            "tx_bound_check_villagecollection",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            110,
            1,
            2.05,
            86.8,
            "PessimisticStockTx_VillageCollection_tx_bound_check_Lot095"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_096",
            "select_for_update_hydrocoolingbay",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            163,
            2,
            1.0,
            89.5,
            "PessimisticStockTx_HydroCoolingBay_select_for_update_Lot096"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_097",
            "lock_timeout_2s_controlledatmos",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            226,
            3,
            1.15,
            85.0,
            "PessimisticStockTx_ControlledAtmos_lock_timeout_2s_Lot097"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_098",
            "deadlock_canon_id_citycrossdock",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            39,
            4,
            1.3,
            96.8,
            "PessimisticStockTx_CityCrossDock_deadlock_canon_id_Lot098"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_099",
            "retry_idempotent_kiranamorningdrop",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            57,
            5,
            1.45,
            94.0,
            "PessimisticStockTx_KiranaMorningDrop_retry_idempotent_Lot099"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_100",
            "tx_bound_check_directharvestbox",
            "UPI_T1_SETTLE_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            85,
            1,
            1.6,
            90.6,
            "PessimisticStockTx_DirectHarvestBox_tx_bound_check_Lot100"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_select_for_update_101",
            "select_for_update_exportphytolane",
            "IOT_LORA_POLL_PESSIMISTICSTOCKTX",
            "SpiceCardamom_PessimisticStockTx",
            128,
            2,
            1.75,
            86.8,
            "PessimisticStockTx_ExportPhytoLane_select_for_update_Lot101"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_lock_timeout_2s_102",
            "lock_timeout_2s_foodbankrecovery",
            "VRP_MILK_RUN_PESSIMISTICSTOCKTX",
            "CitrusOrchards_PessimisticStockTx",
            181,
            3,
            1.9,
            89.5,
            "PessimisticStockTx_FoodBankRecovery_lock_timeout_2s_Lot102"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_deadlock_canon_id_103",
            "deadlock_canon_id_fpoaggregation",
            "COA_MRL_ASSAY_PESSIMISTICSTOCKTX",
            "A2DairyColdChain_PessimisticStockTx",
            244,
            4,
            2.05,
            85.0,
            "PessimisticStockTx_FpoAggregation_deadlock_canon_id_Lot103"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_retry_idempotent_104",
            "retry_idempotent_packhouseline",
            "COLD_CHAIN_2_4C_PESSIMISTICSTOCKTX",
            "SolanaceousVeg_PessimisticStockTx",
            57,
            5,
            1.0,
            96.8,
            "PessimisticStockTx_PackhouseLine_retry_idempotent_Lot104"
        ));
        rows.add(new PessimisticStockTxControlSpec(
            "ac_pessimistic_stock_tx_tx_bound_check_105",
            "tx_bound_check_reefertrunkline",
            "FEFO_LOT_LOCK_PESSIMISTICSTOCKTX",
            "DurumWheat_PessimisticStockTx",
            75,
            1,
            1.15,
            94.0,
            "PessimisticStockTx_ReeferTrunkLine_tx_bound_check_Lot105"
        ));
        return rows;
    }

    public double computePessimisticStockTxSelectForUpdateYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PessimisticStockTx.select_for_update");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePessimisticStockTxLockTimeout2sYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PessimisticStockTx.lock_timeout_2s");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePessimisticStockTxDeadlockCanonIdYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PessimisticStockTx.deadlock_canon_id");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePessimisticStockTxRetryIdempotentYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PessimisticStockTx.retry_idempotent");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePessimisticStockTxTxBoundCheckYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PessimisticStockTx.tx_bound_check");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
