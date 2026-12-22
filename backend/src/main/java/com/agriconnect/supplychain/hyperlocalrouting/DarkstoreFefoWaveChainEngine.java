package com.agriconnect.supplychain.hyperlocalrouting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DarkstoreFefoWaveChainEngine {

    public record DarkstoreFefoWaveControlSpec(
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

    public record DarkstoreFefoWaveComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<DarkstoreFefoWaveControlSpec> exceptionsFound
    ) {}

    private final Map<String, DarkstoreFefoWaveControlSpec> specLedger = new LinkedHashMap<>();

    public DarkstoreFefoWaveChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<DarkstoreFefoWaveControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public DarkstoreFefoWaveComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<DarkstoreFefoWaveControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new DarkstoreFefoWaveComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<DarkstoreFefoWaveControlSpec> loadHarvestStageSpecs() {
        List<DarkstoreFefoWaveControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_001",
            "fefo_earliest_exp_fpoaggregation",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            48,
            2,
            1.15,
            96.4,
            "DarkstoreFefoWave_FpoAggregation_fefo_earliest_exp_Lot001"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_002",
            "morning_5am_drop_packhouseline",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            76,
            3,
            1.3,
            93.0,
            "DarkstoreFefoWave_PackhouseLine_morning_5am_drop_Lot002"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_003",
            "slot_wave_batch_reefertrunkline",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            119,
            4,
            1.45,
            89.2,
            "DarkstoreFefoWave_ReeferTrunkLine_slot_wave_batch_Lot003"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_004",
            "shelf_life_pct_70_hyperlocaldarkstore",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            172,
            5,
            1.6,
            84.7,
            "DarkstoreFefoWave_HyperlocalDarkStore_shelf_life_pct_70_Lot004"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_005",
            "shrink_markdown_mv_horecakitchensupply",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            235,
            1,
            1.75,
            80.2,
            "DarkstoreFefoWave_HorecaKitchenSupply_shrink_markdown_mv_Lot005"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_006",
            "fefo_earliest_exp_mandispotauction",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            48,
            2,
            1.9,
            97.0,
            "DarkstoreFefoWave_MandiSpotAuction_fefo_earliest_exp_Lot006"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_007",
            "morning_5am_drop_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            66,
            3,
            2.05,
            96.4,
            "DarkstoreFefoWave_PulpProcessingDiv_morning_5am_drop_Lot007"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_008",
            "slot_wave_batch_villagecollection",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            94,
            4,
            1.0,
            93.0,
            "DarkstoreFefoWave_VillageCollection_slot_wave_batch_Lot008"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_009",
            "shelf_life_pct_70_hydrocoolingbay",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            137,
            5,
            1.15,
            89.2,
            "DarkstoreFefoWave_HydroCoolingBay_shelf_life_pct_70_Lot009"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_010",
            "shrink_markdown_mv_controlledatmos",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            190,
            1,
            1.3,
            84.7,
            "DarkstoreFefoWave_ControlledAtmos_shrink_markdown_mv_Lot010"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_011",
            "fefo_earliest_exp_citycrossdock",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            253,
            2,
            1.45,
            80.2,
            "DarkstoreFefoWave_CityCrossDock_fefo_earliest_exp_Lot011"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_012",
            "morning_5am_drop_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            66,
            3,
            1.6,
            97.0,
            "DarkstoreFefoWave_KiranaMorningDrop_morning_5am_drop_Lot012"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_013",
            "slot_wave_batch_directharvestbox",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            84,
            4,
            1.75,
            96.4,
            "DarkstoreFefoWave_DirectHarvestBox_slot_wave_batch_Lot013"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_014",
            "shelf_life_pct_70_exportphytolane",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            112,
            5,
            1.9,
            93.0,
            "DarkstoreFefoWave_ExportPhytoLane_shelf_life_pct_70_Lot014"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_015",
            "shrink_markdown_mv_foodbankrecovery",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            155,
            1,
            2.05,
            89.2,
            "DarkstoreFefoWave_FoodBankRecovery_shrink_markdown_mv_Lot015"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_016",
            "fefo_earliest_exp_fpoaggregation",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            208,
            2,
            1.0,
            84.7,
            "DarkstoreFefoWave_FpoAggregation_fefo_earliest_exp_Lot016"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_017",
            "morning_5am_drop_packhouseline",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            271,
            3,
            1.15,
            80.2,
            "DarkstoreFefoWave_PackhouseLine_morning_5am_drop_Lot017"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_018",
            "slot_wave_batch_reefertrunkline",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            84,
            4,
            1.3,
            97.0,
            "DarkstoreFefoWave_ReeferTrunkLine_slot_wave_batch_Lot018"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_019",
            "shelf_life_pct_70_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            45,
            5,
            1.45,
            96.4,
            "DarkstoreFefoWave_HyperlocalDarkStore_shelf_life_pct_70_Lot019"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_020",
            "shrink_markdown_mv_horecakitchensupply",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            73,
            1,
            1.6,
            93.0,
            "DarkstoreFefoWave_HorecaKitchenSupply_shrink_markdown_mv_Lot020"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_021",
            "fefo_earliest_exp_mandispotauction",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            116,
            2,
            1.75,
            89.2,
            "DarkstoreFefoWave_MandiSpotAuction_fefo_earliest_exp_Lot021"
        ));
        return rows;
    }

    private static List<DarkstoreFefoWaveControlSpec> loadSortingStageSpecs() {
        List<DarkstoreFefoWaveControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_022",
            "morning_5am_drop_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "TableGrapes_DarkstoreFefoWave",
            229,
            3,
            1.9,
            81.4,
            "DarkstoreFefoWave_HyperlocalDarkStore_morning_5am_drop_Lot022"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_023",
            "slot_wave_batch_horecakitchensupply",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "HighOilGroundnut_DarkstoreFefoWave",
            42,
            4,
            2.05,
            93.2,
            "DarkstoreFefoWave_HorecaKitchenSupply_slot_wave_batch_Lot023"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_024",
            "shelf_life_pct_70_mandispotauction",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "LeafyGreens_DarkstoreFefoWave",
            60,
            5,
            1.0,
            97.0,
            "DarkstoreFefoWave_MandiSpotAuction_shelf_life_pct_70_Lot024"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_025",
            "shrink_markdown_mv_pulpprocessingdiv",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "BasmatiPaddy_DarkstoreFefoWave",
            88,
            1,
            1.15,
            94.2,
            "DarkstoreFefoWave_PulpProcessingDiv_shrink_markdown_mv_Lot025"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_026",
            "fefo_earliest_exp_villagecollection",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "ExoticBerries_DarkstoreFefoWave",
            131,
            2,
            1.3,
            90.4,
            "DarkstoreFefoWave_VillageCollection_fefo_earliest_exp_Lot026"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_027",
            "morning_5am_drop_hydrocoolingbay",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "TableGrapes_DarkstoreFefoWave",
            184,
            3,
            1.45,
            85.9,
            "DarkstoreFefoWave_HydroCoolingBay_morning_5am_drop_Lot027"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_028",
            "slot_wave_batch_controlledatmos",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "HighOilGroundnut_DarkstoreFefoWave",
            247,
            4,
            1.6,
            81.4,
            "DarkstoreFefoWave_ControlledAtmos_slot_wave_batch_Lot028"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_029",
            "shelf_life_pct_70_citycrossdock",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "LeafyGreens_DarkstoreFefoWave",
            60,
            5,
            1.75,
            93.2,
            "DarkstoreFefoWave_CityCrossDock_shelf_life_pct_70_Lot029"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_030",
            "shrink_markdown_mv_kiranamorningdrop",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "BasmatiPaddy_DarkstoreFefoWave",
            78,
            1,
            1.9,
            97.0,
            "DarkstoreFefoWave_KiranaMorningDrop_shrink_markdown_mv_Lot030"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_031",
            "fefo_earliest_exp_directharvestbox",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "ExoticBerries_DarkstoreFefoWave",
            106,
            2,
            2.05,
            94.2,
            "DarkstoreFefoWave_DirectHarvestBox_fefo_earliest_exp_Lot031"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_032",
            "morning_5am_drop_exportphytolane",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "TableGrapes_DarkstoreFefoWave",
            149,
            3,
            1.0,
            90.4,
            "DarkstoreFefoWave_ExportPhytoLane_morning_5am_drop_Lot032"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_033",
            "slot_wave_batch_foodbankrecovery",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "HighOilGroundnut_DarkstoreFefoWave",
            202,
            4,
            1.15,
            85.9,
            "DarkstoreFefoWave_FoodBankRecovery_slot_wave_batch_Lot033"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_034",
            "shelf_life_pct_70_fpoaggregation",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "LeafyGreens_DarkstoreFefoWave",
            265,
            5,
            1.3,
            81.4,
            "DarkstoreFefoWave_FpoAggregation_shelf_life_pct_70_Lot034"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_035",
            "shrink_markdown_mv_packhouseline",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "BasmatiPaddy_DarkstoreFefoWave",
            78,
            1,
            1.45,
            93.2,
            "DarkstoreFefoWave_PackhouseLine_shrink_markdown_mv_Lot035"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_036",
            "fefo_earliest_exp_reefertrunkline",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "ExoticBerries_DarkstoreFefoWave",
            96,
            2,
            1.6,
            97.0,
            "DarkstoreFefoWave_ReeferTrunkLine_fefo_earliest_exp_Lot036"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_037",
            "morning_5am_drop_hyperlocaldarkstore",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "TableGrapes_DarkstoreFefoWave",
            124,
            3,
            1.75,
            94.2,
            "DarkstoreFefoWave_HyperlocalDarkStore_morning_5am_drop_Lot037"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_038",
            "slot_wave_batch_horecakitchensupply",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "HighOilGroundnut_DarkstoreFefoWave",
            110,
            4,
            1.9,
            90.4,
            "DarkstoreFefoWave_HorecaKitchenSupply_slot_wave_batch_Lot038"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_039",
            "shelf_life_pct_70_mandispotauction",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "LeafyGreens_DarkstoreFefoWave",
            163,
            5,
            2.05,
            85.9,
            "DarkstoreFefoWave_MandiSpotAuction_shelf_life_pct_70_Lot039"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_040",
            "shrink_markdown_mv_pulpprocessingdiv",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "BasmatiPaddy_DarkstoreFefoWave",
            226,
            1,
            1.0,
            81.4,
            "DarkstoreFefoWave_PulpProcessingDiv_shrink_markdown_mv_Lot040"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_041",
            "fefo_earliest_exp_villagecollection",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "ExoticBerries_DarkstoreFefoWave",
            39,
            2,
            1.15,
            93.2,
            "DarkstoreFefoWave_VillageCollection_fefo_earliest_exp_Lot041"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_042",
            "morning_5am_drop_hydrocoolingbay",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "TableGrapes_DarkstoreFefoWave",
            57,
            3,
            1.3,
            97.0,
            "DarkstoreFefoWave_HydroCoolingBay_morning_5am_drop_Lot042"
        ));
        return rows;
    }

    private static List<DarkstoreFefoWaveControlSpec> loadColdTransitStageSpecs() {
        List<DarkstoreFefoWaveControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_043",
            "slot_wave_batch_pulpprocessingdiv",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            125,
            4,
            1.45,
            91.6,
            "DarkstoreFefoWave_PulpProcessingDiv_slot_wave_batch_Lot043"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_044",
            "shelf_life_pct_70_villagecollection",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            178,
            5,
            1.6,
            87.1,
            "DarkstoreFefoWave_VillageCollection_shelf_life_pct_70_Lot044"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_045",
            "shrink_markdown_mv_hydrocoolingbay",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            241,
            1,
            1.75,
            82.6,
            "DarkstoreFefoWave_HydroCoolingBay_shrink_markdown_mv_Lot045"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_046",
            "fefo_earliest_exp_controlledatmos",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            54,
            2,
            1.9,
            94.4,
            "DarkstoreFefoWave_ControlledAtmos_fefo_earliest_exp_Lot046"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_047",
            "morning_5am_drop_citycrossdock",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            72,
            3,
            2.05,
            91.6,
            "DarkstoreFefoWave_CityCrossDock_morning_5am_drop_Lot047"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_048",
            "slot_wave_batch_kiranamorningdrop",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            100,
            4,
            1.0,
            95.4,
            "DarkstoreFefoWave_KiranaMorningDrop_slot_wave_batch_Lot048"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_049",
            "shelf_life_pct_70_directharvestbox",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            143,
            5,
            1.15,
            91.6,
            "DarkstoreFefoWave_DirectHarvestBox_shelf_life_pct_70_Lot049"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_050",
            "shrink_markdown_mv_exportphytolane",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            196,
            1,
            1.3,
            87.1,
            "DarkstoreFefoWave_ExportPhytoLane_shrink_markdown_mv_Lot050"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_051",
            "fefo_earliest_exp_foodbankrecovery",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            259,
            2,
            1.45,
            82.6,
            "DarkstoreFefoWave_FoodBankRecovery_fefo_earliest_exp_Lot051"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_052",
            "morning_5am_drop_fpoaggregation",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            72,
            3,
            1.6,
            94.4,
            "DarkstoreFefoWave_FpoAggregation_morning_5am_drop_Lot052"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_053",
            "slot_wave_batch_packhouseline",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            90,
            4,
            1.75,
            91.6,
            "DarkstoreFefoWave_PackhouseLine_slot_wave_batch_Lot053"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_054",
            "shelf_life_pct_70_reefertrunkline",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            118,
            5,
            1.9,
            95.4,
            "DarkstoreFefoWave_ReeferTrunkLine_shelf_life_pct_70_Lot054"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_055",
            "shrink_markdown_mv_hyperlocaldarkstore",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            161,
            1,
            2.05,
            91.6,
            "DarkstoreFefoWave_HyperlocalDarkStore_shrink_markdown_mv_Lot055"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_056",
            "fefo_earliest_exp_horecakitchensupply",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            214,
            2,
            1.0,
            87.1,
            "DarkstoreFefoWave_HorecaKitchenSupply_fefo_earliest_exp_Lot056"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_057",
            "morning_5am_drop_mandispotauction",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            220,
            3,
            1.15,
            82.6,
            "DarkstoreFefoWave_MandiSpotAuction_morning_5am_drop_Lot057"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_058",
            "slot_wave_batch_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            33,
            4,
            1.3,
            94.4,
            "DarkstoreFefoWave_PulpProcessingDiv_slot_wave_batch_Lot058"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_059",
            "shelf_life_pct_70_villagecollection",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            51,
            5,
            1.45,
            91.6,
            "DarkstoreFefoWave_VillageCollection_shelf_life_pct_70_Lot059"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_060",
            "shrink_markdown_mv_hydrocoolingbay",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            79,
            1,
            1.6,
            95.4,
            "DarkstoreFefoWave_HydroCoolingBay_shrink_markdown_mv_Lot060"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_061",
            "fefo_earliest_exp_controlledatmos",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            122,
            2,
            1.75,
            91.6,
            "DarkstoreFefoWave_ControlledAtmos_fefo_earliest_exp_Lot061"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_062",
            "morning_5am_drop_citycrossdock",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            175,
            3,
            1.9,
            87.1,
            "DarkstoreFefoWave_CityCrossDock_morning_5am_drop_Lot062"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_063",
            "slot_wave_batch_kiranamorningdrop",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            238,
            4,
            2.05,
            82.6,
            "DarkstoreFefoWave_KiranaMorningDrop_slot_wave_batch_Lot063"
        ));
        return rows;
    }

    private static List<DarkstoreFefoWaveControlSpec> loadDarkStoreStageSpecs() {
        List<DarkstoreFefoWaveControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_064",
            "shelf_life_pct_70_controlledatmos",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "BasmatiPaddy_DarkstoreFefoWave",
            66,
            5,
            1.0,
            92.8,
            "DarkstoreFefoWave_ControlledAtmos_shelf_life_pct_70_Lot064"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_065",
            "shrink_markdown_mv_citycrossdock",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "ExoticBerries_DarkstoreFefoWave",
            94,
            1,
            1.15,
            89.4,
            "DarkstoreFefoWave_CityCrossDock_shrink_markdown_mv_Lot065"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_066",
            "fefo_earliest_exp_kiranamorningdrop",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "TableGrapes_DarkstoreFefoWave",
            137,
            2,
            1.3,
            92.8,
            "DarkstoreFefoWave_KiranaMorningDrop_fefo_earliest_exp_Lot066"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_067",
            "morning_5am_drop_directharvestbox",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "HighOilGroundnut_DarkstoreFefoWave",
            190,
            3,
            1.45,
            88.3,
            "DarkstoreFefoWave_DirectHarvestBox_morning_5am_drop_Lot067"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_068",
            "slot_wave_batch_exportphytolane",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "LeafyGreens_DarkstoreFefoWave",
            253,
            4,
            1.6,
            83.8,
            "DarkstoreFefoWave_ExportPhytoLane_slot_wave_batch_Lot068"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_069",
            "shelf_life_pct_70_foodbankrecovery",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "BasmatiPaddy_DarkstoreFefoWave",
            66,
            5,
            1.75,
            95.6,
            "DarkstoreFefoWave_FoodBankRecovery_shelf_life_pct_70_Lot069"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_070",
            "shrink_markdown_mv_fpoaggregation",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "ExoticBerries_DarkstoreFefoWave",
            84,
            1,
            1.9,
            92.8,
            "DarkstoreFefoWave_FpoAggregation_shrink_markdown_mv_Lot070"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_071",
            "fefo_earliest_exp_packhouseline",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "TableGrapes_DarkstoreFefoWave",
            112,
            2,
            2.05,
            89.4,
            "DarkstoreFefoWave_PackhouseLine_fefo_earliest_exp_Lot071"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_072",
            "morning_5am_drop_reefertrunkline",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "HighOilGroundnut_DarkstoreFefoWave",
            155,
            3,
            1.0,
            92.8,
            "DarkstoreFefoWave_ReeferTrunkLine_morning_5am_drop_Lot072"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_073",
            "slot_wave_batch_hyperlocaldarkstore",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "LeafyGreens_DarkstoreFefoWave",
            208,
            4,
            1.15,
            88.3,
            "DarkstoreFefoWave_HyperlocalDarkStore_slot_wave_batch_Lot073"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_074",
            "shelf_life_pct_70_horecakitchensupply",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "BasmatiPaddy_DarkstoreFefoWave",
            271,
            5,
            1.3,
            83.8,
            "DarkstoreFefoWave_HorecaKitchenSupply_shelf_life_pct_70_Lot074"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_075",
            "shrink_markdown_mv_mandispotauction",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "ExoticBerries_DarkstoreFefoWave",
            84,
            1,
            1.45,
            95.6,
            "DarkstoreFefoWave_MandiSpotAuction_shrink_markdown_mv_Lot075"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_076",
            "fefo_earliest_exp_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "TableGrapes_DarkstoreFefoWave",
            45,
            2,
            1.6,
            92.8,
            "DarkstoreFefoWave_PulpProcessingDiv_fefo_earliest_exp_Lot076"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_077",
            "morning_5am_drop_villagecollection",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "HighOilGroundnut_DarkstoreFefoWave",
            73,
            3,
            1.75,
            89.4,
            "DarkstoreFefoWave_VillageCollection_morning_5am_drop_Lot077"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_078",
            "slot_wave_batch_hydrocoolingbay",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "LeafyGreens_DarkstoreFefoWave",
            116,
            4,
            1.9,
            92.8,
            "DarkstoreFefoWave_HydroCoolingBay_slot_wave_batch_Lot078"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_079",
            "shelf_life_pct_70_controlledatmos",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "BasmatiPaddy_DarkstoreFefoWave",
            169,
            5,
            2.05,
            88.3,
            "DarkstoreFefoWave_ControlledAtmos_shelf_life_pct_70_Lot079"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_080",
            "shrink_markdown_mv_citycrossdock",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "ExoticBerries_DarkstoreFefoWave",
            232,
            1,
            1.0,
            83.8,
            "DarkstoreFefoWave_CityCrossDock_shrink_markdown_mv_Lot080"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_081",
            "fefo_earliest_exp_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "TableGrapes_DarkstoreFefoWave",
            45,
            2,
            1.15,
            95.6,
            "DarkstoreFefoWave_KiranaMorningDrop_fefo_earliest_exp_Lot081"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_082",
            "morning_5am_drop_directharvestbox",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "HighOilGroundnut_DarkstoreFefoWave",
            63,
            3,
            1.3,
            92.8,
            "DarkstoreFefoWave_DirectHarvestBox_morning_5am_drop_Lot082"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_083",
            "slot_wave_batch_exportphytolane",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "LeafyGreens_DarkstoreFefoWave",
            91,
            4,
            1.45,
            89.4,
            "DarkstoreFefoWave_ExportPhytoLane_slot_wave_batch_Lot083"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_084",
            "shelf_life_pct_70_foodbankrecovery",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "BasmatiPaddy_DarkstoreFefoWave",
            134,
            5,
            1.6,
            92.8,
            "DarkstoreFefoWave_FoodBankRecovery_shelf_life_pct_70_Lot084"
        ));
        return rows;
    }

    private static List<DarkstoreFefoWaveControlSpec> loadSettlementStageSpecs() {
        List<DarkstoreFefoWaveControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_085",
            "shrink_markdown_mv_directharvestbox",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            247,
            1,
            1.75,
            85.0,
            "DarkstoreFefoWave_DirectHarvestBox_shrink_markdown_mv_Lot085"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_086",
            "fefo_earliest_exp_exportphytolane",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            60,
            2,
            1.9,
            96.8,
            "DarkstoreFefoWave_ExportPhytoLane_fefo_earliest_exp_Lot086"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_087",
            "morning_5am_drop_foodbankrecovery",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            78,
            3,
            2.05,
            94.0,
            "DarkstoreFefoWave_FoodBankRecovery_morning_5am_drop_Lot087"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_088",
            "slot_wave_batch_fpoaggregation",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            106,
            4,
            1.0,
            90.6,
            "DarkstoreFefoWave_FpoAggregation_slot_wave_batch_Lot088"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_089",
            "shelf_life_pct_70_packhouseline",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            149,
            5,
            1.15,
            86.8,
            "DarkstoreFefoWave_PackhouseLine_shelf_life_pct_70_Lot089"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_090",
            "shrink_markdown_mv_reefertrunkline",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            202,
            1,
            1.3,
            89.5,
            "DarkstoreFefoWave_ReeferTrunkLine_shrink_markdown_mv_Lot090"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_091",
            "fefo_earliest_exp_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            265,
            2,
            1.45,
            85.0,
            "DarkstoreFefoWave_HyperlocalDarkStore_fefo_earliest_exp_Lot091"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_092",
            "morning_5am_drop_horecakitchensupply",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            78,
            3,
            1.6,
            96.8,
            "DarkstoreFefoWave_HorecaKitchenSupply_morning_5am_drop_Lot092"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_093",
            "slot_wave_batch_mandispotauction",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            96,
            4,
            1.75,
            94.0,
            "DarkstoreFefoWave_MandiSpotAuction_slot_wave_batch_Lot093"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_094",
            "shelf_life_pct_70_pulpprocessingdiv",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            124,
            5,
            1.9,
            90.6,
            "DarkstoreFefoWave_PulpProcessingDiv_shelf_life_pct_70_Lot094"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_095",
            "shrink_markdown_mv_villagecollection",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            110,
            1,
            2.05,
            86.8,
            "DarkstoreFefoWave_VillageCollection_shrink_markdown_mv_Lot095"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_096",
            "fefo_earliest_exp_hydrocoolingbay",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            163,
            2,
            1.0,
            89.5,
            "DarkstoreFefoWave_HydroCoolingBay_fefo_earliest_exp_Lot096"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_097",
            "morning_5am_drop_controlledatmos",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            226,
            3,
            1.15,
            85.0,
            "DarkstoreFefoWave_ControlledAtmos_morning_5am_drop_Lot097"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_098",
            "slot_wave_batch_citycrossdock",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            39,
            4,
            1.3,
            96.8,
            "DarkstoreFefoWave_CityCrossDock_slot_wave_batch_Lot098"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_099",
            "shelf_life_pct_70_kiranamorningdrop",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            57,
            5,
            1.45,
            94.0,
            "DarkstoreFefoWave_KiranaMorningDrop_shelf_life_pct_70_Lot099"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_100",
            "shrink_markdown_mv_directharvestbox",
            "UPI_T1_SETTLE_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            85,
            1,
            1.6,
            90.6,
            "DarkstoreFefoWave_DirectHarvestBox_shrink_markdown_mv_Lot100"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_fefo_earliest_exp_101",
            "fefo_earliest_exp_exportphytolane",
            "IOT_LORA_POLL_DARKSTOREFEFOWAVE",
            "SpiceCardamom_DarkstoreFefoWave",
            128,
            2,
            1.75,
            86.8,
            "DarkstoreFefoWave_ExportPhytoLane_fefo_earliest_exp_Lot101"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_morning_5am_drop_102",
            "morning_5am_drop_foodbankrecovery",
            "VRP_MILK_RUN_DARKSTOREFEFOWAVE",
            "CitrusOrchards_DarkstoreFefoWave",
            181,
            3,
            1.9,
            89.5,
            "DarkstoreFefoWave_FoodBankRecovery_morning_5am_drop_Lot102"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_slot_wave_batch_103",
            "slot_wave_batch_fpoaggregation",
            "COA_MRL_ASSAY_DARKSTOREFEFOWAVE",
            "A2DairyColdChain_DarkstoreFefoWave",
            244,
            4,
            2.05,
            85.0,
            "DarkstoreFefoWave_FpoAggregation_slot_wave_batch_Lot103"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shelf_life_pct_70_104",
            "shelf_life_pct_70_packhouseline",
            "COLD_CHAIN_2_4C_DARKSTOREFEFOWAVE",
            "SolanaceousVeg_DarkstoreFefoWave",
            57,
            5,
            1.0,
            96.8,
            "DarkstoreFefoWave_PackhouseLine_shelf_life_pct_70_Lot104"
        ));
        rows.add(new DarkstoreFefoWaveControlSpec(
            "ac_darkstore_fefo_wave_shrink_markdown_mv_105",
            "shrink_markdown_mv_reefertrunkline",
            "FEFO_LOT_LOCK_DARKSTOREFEFOWAVE",
            "DurumWheat_DarkstoreFefoWave",
            75,
            1,
            1.15,
            94.0,
            "DarkstoreFefoWave_ReeferTrunkLine_shrink_markdown_mv_Lot105"
        ));
        return rows;
    }

    public double computeDarkstoreFefoWaveFefoEarliestExpYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreFefoWave.fefo_earliest_exp");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreFefoWaveMorning5amDropYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreFefoWave.morning_5am_drop");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreFefoWaveSlotWaveBatchYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreFefoWave.slot_wave_batch");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreFefoWaveShelfLifePct70YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreFefoWave.shelf_life_pct_70");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreFefoWaveShrinkMarkdownMvYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreFefoWave.shrink_markdown_mv");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
