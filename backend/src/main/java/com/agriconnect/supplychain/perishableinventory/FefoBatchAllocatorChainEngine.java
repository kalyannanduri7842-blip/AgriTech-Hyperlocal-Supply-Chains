package com.agriconnect.supplychain.perishableinventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FefoBatchAllocatorChainEngine {

    public record FefoBatchAllocatorControlSpec(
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

    public record FefoBatchAllocatorComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<FefoBatchAllocatorControlSpec> exceptionsFound
    ) {}

    private final Map<String, FefoBatchAllocatorControlSpec> specLedger = new LinkedHashMap<>();

    public FefoBatchAllocatorChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<FefoBatchAllocatorControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public FefoBatchAllocatorComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<FefoBatchAllocatorControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new FefoBatchAllocatorComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<FefoBatchAllocatorControlSpec> loadHarvestStageSpecs() {
        List<FefoBatchAllocatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_001",
            "lot_expiry_sort_fpoaggregation",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            48,
            2,
            1.15,
            96.4,
            "FefoBatchAllocator_FpoAggregation_lot_expiry_sort_Lot001"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_002",
            "version_row_lock_packhouseline",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            76,
            3,
            1.3,
            93.0,
            "FefoBatchAllocator_PackhouseLine_version_row_lock_Lot002"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_003",
            "min_rem_life_60pct_reefertrunkline",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            119,
            4,
            1.45,
            89.2,
            "FefoBatchAllocator_ReeferTrunkLine_min_rem_life_60pct_Lot003"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_004",
            "mixed_lot_split_ok_hyperlocaldarkstore",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            172,
            5,
            1.6,
            84.7,
            "FefoBatchAllocator_HyperlocalDarkStore_mixed_lot_split_ok_Lot004"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_005",
            "oversell_zero_guard_horecakitchensupply",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            235,
            1,
            1.75,
            80.2,
            "FefoBatchAllocator_HorecaKitchenSupply_oversell_zero_guard_Lot005"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_006",
            "lot_expiry_sort_mandispotauction",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            48,
            2,
            1.9,
            97.0,
            "FefoBatchAllocator_MandiSpotAuction_lot_expiry_sort_Lot006"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_007",
            "version_row_lock_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            66,
            3,
            2.05,
            96.4,
            "FefoBatchAllocator_PulpProcessingDiv_version_row_lock_Lot007"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_008",
            "min_rem_life_60pct_villagecollection",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            94,
            4,
            1.0,
            93.0,
            "FefoBatchAllocator_VillageCollection_min_rem_life_60pct_Lot008"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_009",
            "mixed_lot_split_ok_hydrocoolingbay",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            137,
            5,
            1.15,
            89.2,
            "FefoBatchAllocator_HydroCoolingBay_mixed_lot_split_ok_Lot009"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_010",
            "oversell_zero_guard_controlledatmos",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            190,
            1,
            1.3,
            84.7,
            "FefoBatchAllocator_ControlledAtmos_oversell_zero_guard_Lot010"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_011",
            "lot_expiry_sort_citycrossdock",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            253,
            2,
            1.45,
            80.2,
            "FefoBatchAllocator_CityCrossDock_lot_expiry_sort_Lot011"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_012",
            "version_row_lock_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            66,
            3,
            1.6,
            97.0,
            "FefoBatchAllocator_KiranaMorningDrop_version_row_lock_Lot012"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_013",
            "min_rem_life_60pct_directharvestbox",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            84,
            4,
            1.75,
            96.4,
            "FefoBatchAllocator_DirectHarvestBox_min_rem_life_60pct_Lot013"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_014",
            "mixed_lot_split_ok_exportphytolane",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            112,
            5,
            1.9,
            93.0,
            "FefoBatchAllocator_ExportPhytoLane_mixed_lot_split_ok_Lot014"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_015",
            "oversell_zero_guard_foodbankrecovery",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            155,
            1,
            2.05,
            89.2,
            "FefoBatchAllocator_FoodBankRecovery_oversell_zero_guard_Lot015"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_016",
            "lot_expiry_sort_fpoaggregation",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            208,
            2,
            1.0,
            84.7,
            "FefoBatchAllocator_FpoAggregation_lot_expiry_sort_Lot016"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_017",
            "version_row_lock_packhouseline",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            271,
            3,
            1.15,
            80.2,
            "FefoBatchAllocator_PackhouseLine_version_row_lock_Lot017"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_018",
            "min_rem_life_60pct_reefertrunkline",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            84,
            4,
            1.3,
            97.0,
            "FefoBatchAllocator_ReeferTrunkLine_min_rem_life_60pct_Lot018"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_019",
            "mixed_lot_split_ok_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            45,
            5,
            1.45,
            96.4,
            "FefoBatchAllocator_HyperlocalDarkStore_mixed_lot_split_ok_Lot019"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_020",
            "oversell_zero_guard_horecakitchensupply",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            73,
            1,
            1.6,
            93.0,
            "FefoBatchAllocator_HorecaKitchenSupply_oversell_zero_guard_Lot020"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_021",
            "lot_expiry_sort_mandispotauction",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            116,
            2,
            1.75,
            89.2,
            "FefoBatchAllocator_MandiSpotAuction_lot_expiry_sort_Lot021"
        ));
        return rows;
    }

    private static List<FefoBatchAllocatorControlSpec> loadSortingStageSpecs() {
        List<FefoBatchAllocatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_022",
            "version_row_lock_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "TableGrapes_FefoBatchAllocator",
            229,
            3,
            1.9,
            81.4,
            "FefoBatchAllocator_HyperlocalDarkStore_version_row_lock_Lot022"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_023",
            "min_rem_life_60pct_horecakitchensupply",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "HighOilGroundnut_FefoBatchAllocator",
            42,
            4,
            2.05,
            93.2,
            "FefoBatchAllocator_HorecaKitchenSupply_min_rem_life_60pct_Lot023"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_024",
            "mixed_lot_split_ok_mandispotauction",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "LeafyGreens_FefoBatchAllocator",
            60,
            5,
            1.0,
            97.0,
            "FefoBatchAllocator_MandiSpotAuction_mixed_lot_split_ok_Lot024"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_025",
            "oversell_zero_guard_pulpprocessingdiv",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "BasmatiPaddy_FefoBatchAllocator",
            88,
            1,
            1.15,
            94.2,
            "FefoBatchAllocator_PulpProcessingDiv_oversell_zero_guard_Lot025"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_026",
            "lot_expiry_sort_villagecollection",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "ExoticBerries_FefoBatchAllocator",
            131,
            2,
            1.3,
            90.4,
            "FefoBatchAllocator_VillageCollection_lot_expiry_sort_Lot026"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_027",
            "version_row_lock_hydrocoolingbay",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "TableGrapes_FefoBatchAllocator",
            184,
            3,
            1.45,
            85.9,
            "FefoBatchAllocator_HydroCoolingBay_version_row_lock_Lot027"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_028",
            "min_rem_life_60pct_controlledatmos",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "HighOilGroundnut_FefoBatchAllocator",
            247,
            4,
            1.6,
            81.4,
            "FefoBatchAllocator_ControlledAtmos_min_rem_life_60pct_Lot028"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_029",
            "mixed_lot_split_ok_citycrossdock",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "LeafyGreens_FefoBatchAllocator",
            60,
            5,
            1.75,
            93.2,
            "FefoBatchAllocator_CityCrossDock_mixed_lot_split_ok_Lot029"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_030",
            "oversell_zero_guard_kiranamorningdrop",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "BasmatiPaddy_FefoBatchAllocator",
            78,
            1,
            1.9,
            97.0,
            "FefoBatchAllocator_KiranaMorningDrop_oversell_zero_guard_Lot030"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_031",
            "lot_expiry_sort_directharvestbox",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "ExoticBerries_FefoBatchAllocator",
            106,
            2,
            2.05,
            94.2,
            "FefoBatchAllocator_DirectHarvestBox_lot_expiry_sort_Lot031"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_032",
            "version_row_lock_exportphytolane",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "TableGrapes_FefoBatchAllocator",
            149,
            3,
            1.0,
            90.4,
            "FefoBatchAllocator_ExportPhytoLane_version_row_lock_Lot032"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_033",
            "min_rem_life_60pct_foodbankrecovery",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "HighOilGroundnut_FefoBatchAllocator",
            202,
            4,
            1.15,
            85.9,
            "FefoBatchAllocator_FoodBankRecovery_min_rem_life_60pct_Lot033"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_034",
            "mixed_lot_split_ok_fpoaggregation",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "LeafyGreens_FefoBatchAllocator",
            265,
            5,
            1.3,
            81.4,
            "FefoBatchAllocator_FpoAggregation_mixed_lot_split_ok_Lot034"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_035",
            "oversell_zero_guard_packhouseline",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "BasmatiPaddy_FefoBatchAllocator",
            78,
            1,
            1.45,
            93.2,
            "FefoBatchAllocator_PackhouseLine_oversell_zero_guard_Lot035"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_036",
            "lot_expiry_sort_reefertrunkline",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "ExoticBerries_FefoBatchAllocator",
            96,
            2,
            1.6,
            97.0,
            "FefoBatchAllocator_ReeferTrunkLine_lot_expiry_sort_Lot036"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_037",
            "version_row_lock_hyperlocaldarkstore",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "TableGrapes_FefoBatchAllocator",
            124,
            3,
            1.75,
            94.2,
            "FefoBatchAllocator_HyperlocalDarkStore_version_row_lock_Lot037"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_038",
            "min_rem_life_60pct_horecakitchensupply",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "HighOilGroundnut_FefoBatchAllocator",
            110,
            4,
            1.9,
            90.4,
            "FefoBatchAllocator_HorecaKitchenSupply_min_rem_life_60pct_Lot038"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_039",
            "mixed_lot_split_ok_mandispotauction",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "LeafyGreens_FefoBatchAllocator",
            163,
            5,
            2.05,
            85.9,
            "FefoBatchAllocator_MandiSpotAuction_mixed_lot_split_ok_Lot039"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_040",
            "oversell_zero_guard_pulpprocessingdiv",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "BasmatiPaddy_FefoBatchAllocator",
            226,
            1,
            1.0,
            81.4,
            "FefoBatchAllocator_PulpProcessingDiv_oversell_zero_guard_Lot040"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_041",
            "lot_expiry_sort_villagecollection",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "ExoticBerries_FefoBatchAllocator",
            39,
            2,
            1.15,
            93.2,
            "FefoBatchAllocator_VillageCollection_lot_expiry_sort_Lot041"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_042",
            "version_row_lock_hydrocoolingbay",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "TableGrapes_FefoBatchAllocator",
            57,
            3,
            1.3,
            97.0,
            "FefoBatchAllocator_HydroCoolingBay_version_row_lock_Lot042"
        ));
        return rows;
    }

    private static List<FefoBatchAllocatorControlSpec> loadColdTransitStageSpecs() {
        List<FefoBatchAllocatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_043",
            "min_rem_life_60pct_pulpprocessingdiv",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            125,
            4,
            1.45,
            91.6,
            "FefoBatchAllocator_PulpProcessingDiv_min_rem_life_60pct_Lot043"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_044",
            "mixed_lot_split_ok_villagecollection",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            178,
            5,
            1.6,
            87.1,
            "FefoBatchAllocator_VillageCollection_mixed_lot_split_ok_Lot044"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_045",
            "oversell_zero_guard_hydrocoolingbay",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            241,
            1,
            1.75,
            82.6,
            "FefoBatchAllocator_HydroCoolingBay_oversell_zero_guard_Lot045"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_046",
            "lot_expiry_sort_controlledatmos",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            54,
            2,
            1.9,
            94.4,
            "FefoBatchAllocator_ControlledAtmos_lot_expiry_sort_Lot046"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_047",
            "version_row_lock_citycrossdock",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            72,
            3,
            2.05,
            91.6,
            "FefoBatchAllocator_CityCrossDock_version_row_lock_Lot047"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_048",
            "min_rem_life_60pct_kiranamorningdrop",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            100,
            4,
            1.0,
            95.4,
            "FefoBatchAllocator_KiranaMorningDrop_min_rem_life_60pct_Lot048"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_049",
            "mixed_lot_split_ok_directharvestbox",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            143,
            5,
            1.15,
            91.6,
            "FefoBatchAllocator_DirectHarvestBox_mixed_lot_split_ok_Lot049"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_050",
            "oversell_zero_guard_exportphytolane",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            196,
            1,
            1.3,
            87.1,
            "FefoBatchAllocator_ExportPhytoLane_oversell_zero_guard_Lot050"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_051",
            "lot_expiry_sort_foodbankrecovery",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            259,
            2,
            1.45,
            82.6,
            "FefoBatchAllocator_FoodBankRecovery_lot_expiry_sort_Lot051"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_052",
            "version_row_lock_fpoaggregation",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            72,
            3,
            1.6,
            94.4,
            "FefoBatchAllocator_FpoAggregation_version_row_lock_Lot052"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_053",
            "min_rem_life_60pct_packhouseline",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            90,
            4,
            1.75,
            91.6,
            "FefoBatchAllocator_PackhouseLine_min_rem_life_60pct_Lot053"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_054",
            "mixed_lot_split_ok_reefertrunkline",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            118,
            5,
            1.9,
            95.4,
            "FefoBatchAllocator_ReeferTrunkLine_mixed_lot_split_ok_Lot054"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_055",
            "oversell_zero_guard_hyperlocaldarkstore",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            161,
            1,
            2.05,
            91.6,
            "FefoBatchAllocator_HyperlocalDarkStore_oversell_zero_guard_Lot055"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_056",
            "lot_expiry_sort_horecakitchensupply",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            214,
            2,
            1.0,
            87.1,
            "FefoBatchAllocator_HorecaKitchenSupply_lot_expiry_sort_Lot056"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_057",
            "version_row_lock_mandispotauction",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            220,
            3,
            1.15,
            82.6,
            "FefoBatchAllocator_MandiSpotAuction_version_row_lock_Lot057"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_058",
            "min_rem_life_60pct_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            33,
            4,
            1.3,
            94.4,
            "FefoBatchAllocator_PulpProcessingDiv_min_rem_life_60pct_Lot058"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_059",
            "mixed_lot_split_ok_villagecollection",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            51,
            5,
            1.45,
            91.6,
            "FefoBatchAllocator_VillageCollection_mixed_lot_split_ok_Lot059"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_060",
            "oversell_zero_guard_hydrocoolingbay",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            79,
            1,
            1.6,
            95.4,
            "FefoBatchAllocator_HydroCoolingBay_oversell_zero_guard_Lot060"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_061",
            "lot_expiry_sort_controlledatmos",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            122,
            2,
            1.75,
            91.6,
            "FefoBatchAllocator_ControlledAtmos_lot_expiry_sort_Lot061"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_062",
            "version_row_lock_citycrossdock",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            175,
            3,
            1.9,
            87.1,
            "FefoBatchAllocator_CityCrossDock_version_row_lock_Lot062"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_063",
            "min_rem_life_60pct_kiranamorningdrop",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            238,
            4,
            2.05,
            82.6,
            "FefoBatchAllocator_KiranaMorningDrop_min_rem_life_60pct_Lot063"
        ));
        return rows;
    }

    private static List<FefoBatchAllocatorControlSpec> loadDarkStoreStageSpecs() {
        List<FefoBatchAllocatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_064",
            "mixed_lot_split_ok_controlledatmos",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "BasmatiPaddy_FefoBatchAllocator",
            66,
            5,
            1.0,
            92.8,
            "FefoBatchAllocator_ControlledAtmos_mixed_lot_split_ok_Lot064"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_065",
            "oversell_zero_guard_citycrossdock",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "ExoticBerries_FefoBatchAllocator",
            94,
            1,
            1.15,
            89.4,
            "FefoBatchAllocator_CityCrossDock_oversell_zero_guard_Lot065"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_066",
            "lot_expiry_sort_kiranamorningdrop",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "TableGrapes_FefoBatchAllocator",
            137,
            2,
            1.3,
            92.8,
            "FefoBatchAllocator_KiranaMorningDrop_lot_expiry_sort_Lot066"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_067",
            "version_row_lock_directharvestbox",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "HighOilGroundnut_FefoBatchAllocator",
            190,
            3,
            1.45,
            88.3,
            "FefoBatchAllocator_DirectHarvestBox_version_row_lock_Lot067"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_068",
            "min_rem_life_60pct_exportphytolane",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "LeafyGreens_FefoBatchAllocator",
            253,
            4,
            1.6,
            83.8,
            "FefoBatchAllocator_ExportPhytoLane_min_rem_life_60pct_Lot068"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_069",
            "mixed_lot_split_ok_foodbankrecovery",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "BasmatiPaddy_FefoBatchAllocator",
            66,
            5,
            1.75,
            95.6,
            "FefoBatchAllocator_FoodBankRecovery_mixed_lot_split_ok_Lot069"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_070",
            "oversell_zero_guard_fpoaggregation",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "ExoticBerries_FefoBatchAllocator",
            84,
            1,
            1.9,
            92.8,
            "FefoBatchAllocator_FpoAggregation_oversell_zero_guard_Lot070"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_071",
            "lot_expiry_sort_packhouseline",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "TableGrapes_FefoBatchAllocator",
            112,
            2,
            2.05,
            89.4,
            "FefoBatchAllocator_PackhouseLine_lot_expiry_sort_Lot071"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_072",
            "version_row_lock_reefertrunkline",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "HighOilGroundnut_FefoBatchAllocator",
            155,
            3,
            1.0,
            92.8,
            "FefoBatchAllocator_ReeferTrunkLine_version_row_lock_Lot072"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_073",
            "min_rem_life_60pct_hyperlocaldarkstore",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "LeafyGreens_FefoBatchAllocator",
            208,
            4,
            1.15,
            88.3,
            "FefoBatchAllocator_HyperlocalDarkStore_min_rem_life_60pct_Lot073"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_074",
            "mixed_lot_split_ok_horecakitchensupply",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "BasmatiPaddy_FefoBatchAllocator",
            271,
            5,
            1.3,
            83.8,
            "FefoBatchAllocator_HorecaKitchenSupply_mixed_lot_split_ok_Lot074"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_075",
            "oversell_zero_guard_mandispotauction",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "ExoticBerries_FefoBatchAllocator",
            84,
            1,
            1.45,
            95.6,
            "FefoBatchAllocator_MandiSpotAuction_oversell_zero_guard_Lot075"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_076",
            "lot_expiry_sort_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "TableGrapes_FefoBatchAllocator",
            45,
            2,
            1.6,
            92.8,
            "FefoBatchAllocator_PulpProcessingDiv_lot_expiry_sort_Lot076"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_077",
            "version_row_lock_villagecollection",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "HighOilGroundnut_FefoBatchAllocator",
            73,
            3,
            1.75,
            89.4,
            "FefoBatchAllocator_VillageCollection_version_row_lock_Lot077"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_078",
            "min_rem_life_60pct_hydrocoolingbay",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "LeafyGreens_FefoBatchAllocator",
            116,
            4,
            1.9,
            92.8,
            "FefoBatchAllocator_HydroCoolingBay_min_rem_life_60pct_Lot078"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_079",
            "mixed_lot_split_ok_controlledatmos",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "BasmatiPaddy_FefoBatchAllocator",
            169,
            5,
            2.05,
            88.3,
            "FefoBatchAllocator_ControlledAtmos_mixed_lot_split_ok_Lot079"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_080",
            "oversell_zero_guard_citycrossdock",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "ExoticBerries_FefoBatchAllocator",
            232,
            1,
            1.0,
            83.8,
            "FefoBatchAllocator_CityCrossDock_oversell_zero_guard_Lot080"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_081",
            "lot_expiry_sort_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "TableGrapes_FefoBatchAllocator",
            45,
            2,
            1.15,
            95.6,
            "FefoBatchAllocator_KiranaMorningDrop_lot_expiry_sort_Lot081"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_082",
            "version_row_lock_directharvestbox",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "HighOilGroundnut_FefoBatchAllocator",
            63,
            3,
            1.3,
            92.8,
            "FefoBatchAllocator_DirectHarvestBox_version_row_lock_Lot082"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_083",
            "min_rem_life_60pct_exportphytolane",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "LeafyGreens_FefoBatchAllocator",
            91,
            4,
            1.45,
            89.4,
            "FefoBatchAllocator_ExportPhytoLane_min_rem_life_60pct_Lot083"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_084",
            "mixed_lot_split_ok_foodbankrecovery",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "BasmatiPaddy_FefoBatchAllocator",
            134,
            5,
            1.6,
            92.8,
            "FefoBatchAllocator_FoodBankRecovery_mixed_lot_split_ok_Lot084"
        ));
        return rows;
    }

    private static List<FefoBatchAllocatorControlSpec> loadSettlementStageSpecs() {
        List<FefoBatchAllocatorControlSpec> rows = new ArrayList<>(22);
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_085",
            "oversell_zero_guard_directharvestbox",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            247,
            1,
            1.75,
            85.0,
            "FefoBatchAllocator_DirectHarvestBox_oversell_zero_guard_Lot085"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_086",
            "lot_expiry_sort_exportphytolane",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            60,
            2,
            1.9,
            96.8,
            "FefoBatchAllocator_ExportPhytoLane_lot_expiry_sort_Lot086"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_087",
            "version_row_lock_foodbankrecovery",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            78,
            3,
            2.05,
            94.0,
            "FefoBatchAllocator_FoodBankRecovery_version_row_lock_Lot087"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_088",
            "min_rem_life_60pct_fpoaggregation",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            106,
            4,
            1.0,
            90.6,
            "FefoBatchAllocator_FpoAggregation_min_rem_life_60pct_Lot088"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_089",
            "mixed_lot_split_ok_packhouseline",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            149,
            5,
            1.15,
            86.8,
            "FefoBatchAllocator_PackhouseLine_mixed_lot_split_ok_Lot089"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_090",
            "oversell_zero_guard_reefertrunkline",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            202,
            1,
            1.3,
            89.5,
            "FefoBatchAllocator_ReeferTrunkLine_oversell_zero_guard_Lot090"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_091",
            "lot_expiry_sort_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            265,
            2,
            1.45,
            85.0,
            "FefoBatchAllocator_HyperlocalDarkStore_lot_expiry_sort_Lot091"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_092",
            "version_row_lock_horecakitchensupply",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            78,
            3,
            1.6,
            96.8,
            "FefoBatchAllocator_HorecaKitchenSupply_version_row_lock_Lot092"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_093",
            "min_rem_life_60pct_mandispotauction",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            96,
            4,
            1.75,
            94.0,
            "FefoBatchAllocator_MandiSpotAuction_min_rem_life_60pct_Lot093"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_094",
            "mixed_lot_split_ok_pulpprocessingdiv",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            124,
            5,
            1.9,
            90.6,
            "FefoBatchAllocator_PulpProcessingDiv_mixed_lot_split_ok_Lot094"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_095",
            "oversell_zero_guard_villagecollection",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            110,
            1,
            2.05,
            86.8,
            "FefoBatchAllocator_VillageCollection_oversell_zero_guard_Lot095"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_096",
            "lot_expiry_sort_hydrocoolingbay",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            163,
            2,
            1.0,
            89.5,
            "FefoBatchAllocator_HydroCoolingBay_lot_expiry_sort_Lot096"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_097",
            "version_row_lock_controlledatmos",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            226,
            3,
            1.15,
            85.0,
            "FefoBatchAllocator_ControlledAtmos_version_row_lock_Lot097"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_098",
            "min_rem_life_60pct_citycrossdock",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            39,
            4,
            1.3,
            96.8,
            "FefoBatchAllocator_CityCrossDock_min_rem_life_60pct_Lot098"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_099",
            "mixed_lot_split_ok_kiranamorningdrop",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            57,
            5,
            1.45,
            94.0,
            "FefoBatchAllocator_KiranaMorningDrop_mixed_lot_split_ok_Lot099"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_100",
            "oversell_zero_guard_directharvestbox",
            "UPI_T1_SETTLE_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            85,
            1,
            1.6,
            90.6,
            "FefoBatchAllocator_DirectHarvestBox_oversell_zero_guard_Lot100"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_lot_expiry_sort_101",
            "lot_expiry_sort_exportphytolane",
            "IOT_LORA_POLL_FEFOBATCHALLOCATOR",
            "SpiceCardamom_FefoBatchAllocator",
            128,
            2,
            1.75,
            86.8,
            "FefoBatchAllocator_ExportPhytoLane_lot_expiry_sort_Lot101"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_version_row_lock_102",
            "version_row_lock_foodbankrecovery",
            "VRP_MILK_RUN_FEFOBATCHALLOCATOR",
            "CitrusOrchards_FefoBatchAllocator",
            181,
            3,
            1.9,
            89.5,
            "FefoBatchAllocator_FoodBankRecovery_version_row_lock_Lot102"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_min_rem_life_60pct_103",
            "min_rem_life_60pct_fpoaggregation",
            "COA_MRL_ASSAY_FEFOBATCHALLOCATOR",
            "A2DairyColdChain_FefoBatchAllocator",
            244,
            4,
            2.05,
            85.0,
            "FefoBatchAllocator_FpoAggregation_min_rem_life_60pct_Lot103"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_mixed_lot_split_ok_104",
            "mixed_lot_split_ok_packhouseline",
            "COLD_CHAIN_2_4C_FEFOBATCHALLOCATOR",
            "SolanaceousVeg_FefoBatchAllocator",
            57,
            5,
            1.0,
            96.8,
            "FefoBatchAllocator_PackhouseLine_mixed_lot_split_ok_Lot104"
        ));
        rows.add(new FefoBatchAllocatorControlSpec(
            "ac_fefo_batch_allocator_oversell_zero_guard_105",
            "oversell_zero_guard_reefertrunkline",
            "FEFO_LOT_LOCK_FEFOBATCHALLOCATOR",
            "DurumWheat_FefoBatchAllocator",
            75,
            1,
            1.15,
            94.0,
            "FefoBatchAllocator_ReeferTrunkLine_oversell_zero_guard_Lot105"
        ));
        return rows;
    }

    public double computeFefoBatchAllocatorLotExpirySortYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FefoBatchAllocator.lot_expiry_sort");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFefoBatchAllocatorVersionRowLockYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FefoBatchAllocator.version_row_lock");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFefoBatchAllocatorMinRemLife60pctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FefoBatchAllocator.min_rem_life_60pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFefoBatchAllocatorMixedLotSplitOkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FefoBatchAllocator.mixed_lot_split_ok");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFefoBatchAllocatorOversellZeroGuardYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FefoBatchAllocator.oversell_zero_guard");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
