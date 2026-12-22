package com.agriconnect.supplychain.mandipriceengine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AuctionDutchTickChainEngine {

    public record AuctionDutchTickControlSpec(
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

    public record AuctionDutchTickComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<AuctionDutchTickControlSpec> exceptionsFound
    ) {}

    private final Map<String, AuctionDutchTickControlSpec> specLedger = new LinkedHashMap<>();

    public AuctionDutchTickChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<AuctionDutchTickControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public AuctionDutchTickComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<AuctionDutchTickControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new AuctionDutchTickComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<AuctionDutchTickControlSpec> loadHarvestStageSpecs() {
        List<AuctionDutchTickControlSpec> rows = new ArrayList<>(22);
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_001",
            "reserve_price_min_fpoaggregation",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            48,
            2,
            1.15,
            96.4,
            "AuctionDutchTick_FpoAggregation_reserve_price_min_Lot001"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_002",
            "clock_step_decrement_packhouseline",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            76,
            3,
            1.3,
            93.0,
            "AuctionDutchTick_PackhouseLine_clock_step_decrement_Lot002"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_003",
            "bidder_deposit_hold_reefertrunkline",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            119,
            4,
            1.45,
            89.2,
            "AuctionDutchTick_ReeferTrunkLine_bidder_deposit_hold_Lot003"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_004",
            "tie_latency_seq_hyperlocaldarkstore",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            172,
            5,
            1.6,
            84.7,
            "AuctionDutchTick_HyperlocalDarkStore_tie_latency_seq_Lot004"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_005",
            "lot_clear_settle_horecakitchensupply",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            235,
            1,
            1.75,
            80.2,
            "AuctionDutchTick_HorecaKitchenSupply_lot_clear_settle_Lot005"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_006",
            "reserve_price_min_mandispotauction",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            48,
            2,
            1.9,
            97.0,
            "AuctionDutchTick_MandiSpotAuction_reserve_price_min_Lot006"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_007",
            "clock_step_decrement_pulpprocessingdiv",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            66,
            3,
            2.05,
            96.4,
            "AuctionDutchTick_PulpProcessingDiv_clock_step_decrement_Lot007"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_008",
            "bidder_deposit_hold_villagecollection",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            94,
            4,
            1.0,
            93.0,
            "AuctionDutchTick_VillageCollection_bidder_deposit_hold_Lot008"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_009",
            "tie_latency_seq_hydrocoolingbay",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            137,
            5,
            1.15,
            89.2,
            "AuctionDutchTick_HydroCoolingBay_tie_latency_seq_Lot009"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_010",
            "lot_clear_settle_controlledatmos",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            190,
            1,
            1.3,
            84.7,
            "AuctionDutchTick_ControlledAtmos_lot_clear_settle_Lot010"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_011",
            "reserve_price_min_citycrossdock",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            253,
            2,
            1.45,
            80.2,
            "AuctionDutchTick_CityCrossDock_reserve_price_min_Lot011"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_012",
            "clock_step_decrement_kiranamorningdrop",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            66,
            3,
            1.6,
            97.0,
            "AuctionDutchTick_KiranaMorningDrop_clock_step_decrement_Lot012"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_013",
            "bidder_deposit_hold_directharvestbox",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            84,
            4,
            1.75,
            96.4,
            "AuctionDutchTick_DirectHarvestBox_bidder_deposit_hold_Lot013"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_014",
            "tie_latency_seq_exportphytolane",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            112,
            5,
            1.9,
            93.0,
            "AuctionDutchTick_ExportPhytoLane_tie_latency_seq_Lot014"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_015",
            "lot_clear_settle_foodbankrecovery",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            155,
            1,
            2.05,
            89.2,
            "AuctionDutchTick_FoodBankRecovery_lot_clear_settle_Lot015"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_016",
            "reserve_price_min_fpoaggregation",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            208,
            2,
            1.0,
            84.7,
            "AuctionDutchTick_FpoAggregation_reserve_price_min_Lot016"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_017",
            "clock_step_decrement_packhouseline",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            271,
            3,
            1.15,
            80.2,
            "AuctionDutchTick_PackhouseLine_clock_step_decrement_Lot017"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_018",
            "bidder_deposit_hold_reefertrunkline",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            84,
            4,
            1.3,
            97.0,
            "AuctionDutchTick_ReeferTrunkLine_bidder_deposit_hold_Lot018"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_019",
            "tie_latency_seq_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            45,
            5,
            1.45,
            96.4,
            "AuctionDutchTick_HyperlocalDarkStore_tie_latency_seq_Lot019"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_020",
            "lot_clear_settle_horecakitchensupply",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            73,
            1,
            1.6,
            93.0,
            "AuctionDutchTick_HorecaKitchenSupply_lot_clear_settle_Lot020"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_021",
            "reserve_price_min_mandispotauction",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            116,
            2,
            1.75,
            89.2,
            "AuctionDutchTick_MandiSpotAuction_reserve_price_min_Lot021"
        ));
        return rows;
    }

    private static List<AuctionDutchTickControlSpec> loadSortingStageSpecs() {
        List<AuctionDutchTickControlSpec> rows = new ArrayList<>(22);
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_022",
            "clock_step_decrement_hyperlocaldarkstore",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "TableGrapes_AuctionDutchTick",
            229,
            3,
            1.9,
            81.4,
            "AuctionDutchTick_HyperlocalDarkStore_clock_step_decrement_Lot022"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_023",
            "bidder_deposit_hold_horecakitchensupply",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "HighOilGroundnut_AuctionDutchTick",
            42,
            4,
            2.05,
            93.2,
            "AuctionDutchTick_HorecaKitchenSupply_bidder_deposit_hold_Lot023"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_024",
            "tie_latency_seq_mandispotauction",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "LeafyGreens_AuctionDutchTick",
            60,
            5,
            1.0,
            97.0,
            "AuctionDutchTick_MandiSpotAuction_tie_latency_seq_Lot024"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_025",
            "lot_clear_settle_pulpprocessingdiv",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "BasmatiPaddy_AuctionDutchTick",
            88,
            1,
            1.15,
            94.2,
            "AuctionDutchTick_PulpProcessingDiv_lot_clear_settle_Lot025"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_026",
            "reserve_price_min_villagecollection",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "ExoticBerries_AuctionDutchTick",
            131,
            2,
            1.3,
            90.4,
            "AuctionDutchTick_VillageCollection_reserve_price_min_Lot026"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_027",
            "clock_step_decrement_hydrocoolingbay",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "TableGrapes_AuctionDutchTick",
            184,
            3,
            1.45,
            85.9,
            "AuctionDutchTick_HydroCoolingBay_clock_step_decrement_Lot027"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_028",
            "bidder_deposit_hold_controlledatmos",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "HighOilGroundnut_AuctionDutchTick",
            247,
            4,
            1.6,
            81.4,
            "AuctionDutchTick_ControlledAtmos_bidder_deposit_hold_Lot028"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_029",
            "tie_latency_seq_citycrossdock",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "LeafyGreens_AuctionDutchTick",
            60,
            5,
            1.75,
            93.2,
            "AuctionDutchTick_CityCrossDock_tie_latency_seq_Lot029"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_030",
            "lot_clear_settle_kiranamorningdrop",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "BasmatiPaddy_AuctionDutchTick",
            78,
            1,
            1.9,
            97.0,
            "AuctionDutchTick_KiranaMorningDrop_lot_clear_settle_Lot030"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_031",
            "reserve_price_min_directharvestbox",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "ExoticBerries_AuctionDutchTick",
            106,
            2,
            2.05,
            94.2,
            "AuctionDutchTick_DirectHarvestBox_reserve_price_min_Lot031"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_032",
            "clock_step_decrement_exportphytolane",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "TableGrapes_AuctionDutchTick",
            149,
            3,
            1.0,
            90.4,
            "AuctionDutchTick_ExportPhytoLane_clock_step_decrement_Lot032"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_033",
            "bidder_deposit_hold_foodbankrecovery",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "HighOilGroundnut_AuctionDutchTick",
            202,
            4,
            1.15,
            85.9,
            "AuctionDutchTick_FoodBankRecovery_bidder_deposit_hold_Lot033"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_034",
            "tie_latency_seq_fpoaggregation",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "LeafyGreens_AuctionDutchTick",
            265,
            5,
            1.3,
            81.4,
            "AuctionDutchTick_FpoAggregation_tie_latency_seq_Lot034"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_035",
            "lot_clear_settle_packhouseline",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "BasmatiPaddy_AuctionDutchTick",
            78,
            1,
            1.45,
            93.2,
            "AuctionDutchTick_PackhouseLine_lot_clear_settle_Lot035"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_036",
            "reserve_price_min_reefertrunkline",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "ExoticBerries_AuctionDutchTick",
            96,
            2,
            1.6,
            97.0,
            "AuctionDutchTick_ReeferTrunkLine_reserve_price_min_Lot036"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_037",
            "clock_step_decrement_hyperlocaldarkstore",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "TableGrapes_AuctionDutchTick",
            124,
            3,
            1.75,
            94.2,
            "AuctionDutchTick_HyperlocalDarkStore_clock_step_decrement_Lot037"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_038",
            "bidder_deposit_hold_horecakitchensupply",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "HighOilGroundnut_AuctionDutchTick",
            110,
            4,
            1.9,
            90.4,
            "AuctionDutchTick_HorecaKitchenSupply_bidder_deposit_hold_Lot038"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_039",
            "tie_latency_seq_mandispotauction",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "LeafyGreens_AuctionDutchTick",
            163,
            5,
            2.05,
            85.9,
            "AuctionDutchTick_MandiSpotAuction_tie_latency_seq_Lot039"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_040",
            "lot_clear_settle_pulpprocessingdiv",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "BasmatiPaddy_AuctionDutchTick",
            226,
            1,
            1.0,
            81.4,
            "AuctionDutchTick_PulpProcessingDiv_lot_clear_settle_Lot040"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_041",
            "reserve_price_min_villagecollection",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "ExoticBerries_AuctionDutchTick",
            39,
            2,
            1.15,
            93.2,
            "AuctionDutchTick_VillageCollection_reserve_price_min_Lot041"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_042",
            "clock_step_decrement_hydrocoolingbay",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "TableGrapes_AuctionDutchTick",
            57,
            3,
            1.3,
            97.0,
            "AuctionDutchTick_HydroCoolingBay_clock_step_decrement_Lot042"
        ));
        return rows;
    }

    private static List<AuctionDutchTickControlSpec> loadColdTransitStageSpecs() {
        List<AuctionDutchTickControlSpec> rows = new ArrayList<>(22);
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_043",
            "bidder_deposit_hold_pulpprocessingdiv",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            125,
            4,
            1.45,
            91.6,
            "AuctionDutchTick_PulpProcessingDiv_bidder_deposit_hold_Lot043"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_044",
            "tie_latency_seq_villagecollection",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            178,
            5,
            1.6,
            87.1,
            "AuctionDutchTick_VillageCollection_tie_latency_seq_Lot044"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_045",
            "lot_clear_settle_hydrocoolingbay",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            241,
            1,
            1.75,
            82.6,
            "AuctionDutchTick_HydroCoolingBay_lot_clear_settle_Lot045"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_046",
            "reserve_price_min_controlledatmos",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            54,
            2,
            1.9,
            94.4,
            "AuctionDutchTick_ControlledAtmos_reserve_price_min_Lot046"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_047",
            "clock_step_decrement_citycrossdock",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            72,
            3,
            2.05,
            91.6,
            "AuctionDutchTick_CityCrossDock_clock_step_decrement_Lot047"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_048",
            "bidder_deposit_hold_kiranamorningdrop",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            100,
            4,
            1.0,
            95.4,
            "AuctionDutchTick_KiranaMorningDrop_bidder_deposit_hold_Lot048"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_049",
            "tie_latency_seq_directharvestbox",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            143,
            5,
            1.15,
            91.6,
            "AuctionDutchTick_DirectHarvestBox_tie_latency_seq_Lot049"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_050",
            "lot_clear_settle_exportphytolane",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            196,
            1,
            1.3,
            87.1,
            "AuctionDutchTick_ExportPhytoLane_lot_clear_settle_Lot050"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_051",
            "reserve_price_min_foodbankrecovery",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            259,
            2,
            1.45,
            82.6,
            "AuctionDutchTick_FoodBankRecovery_reserve_price_min_Lot051"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_052",
            "clock_step_decrement_fpoaggregation",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            72,
            3,
            1.6,
            94.4,
            "AuctionDutchTick_FpoAggregation_clock_step_decrement_Lot052"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_053",
            "bidder_deposit_hold_packhouseline",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            90,
            4,
            1.75,
            91.6,
            "AuctionDutchTick_PackhouseLine_bidder_deposit_hold_Lot053"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_054",
            "tie_latency_seq_reefertrunkline",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            118,
            5,
            1.9,
            95.4,
            "AuctionDutchTick_ReeferTrunkLine_tie_latency_seq_Lot054"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_055",
            "lot_clear_settle_hyperlocaldarkstore",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            161,
            1,
            2.05,
            91.6,
            "AuctionDutchTick_HyperlocalDarkStore_lot_clear_settle_Lot055"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_056",
            "reserve_price_min_horecakitchensupply",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            214,
            2,
            1.0,
            87.1,
            "AuctionDutchTick_HorecaKitchenSupply_reserve_price_min_Lot056"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_057",
            "clock_step_decrement_mandispotauction",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            220,
            3,
            1.15,
            82.6,
            "AuctionDutchTick_MandiSpotAuction_clock_step_decrement_Lot057"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_058",
            "bidder_deposit_hold_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            33,
            4,
            1.3,
            94.4,
            "AuctionDutchTick_PulpProcessingDiv_bidder_deposit_hold_Lot058"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_059",
            "tie_latency_seq_villagecollection",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            51,
            5,
            1.45,
            91.6,
            "AuctionDutchTick_VillageCollection_tie_latency_seq_Lot059"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_060",
            "lot_clear_settle_hydrocoolingbay",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            79,
            1,
            1.6,
            95.4,
            "AuctionDutchTick_HydroCoolingBay_lot_clear_settle_Lot060"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_061",
            "reserve_price_min_controlledatmos",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            122,
            2,
            1.75,
            91.6,
            "AuctionDutchTick_ControlledAtmos_reserve_price_min_Lot061"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_062",
            "clock_step_decrement_citycrossdock",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            175,
            3,
            1.9,
            87.1,
            "AuctionDutchTick_CityCrossDock_clock_step_decrement_Lot062"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_063",
            "bidder_deposit_hold_kiranamorningdrop",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            238,
            4,
            2.05,
            82.6,
            "AuctionDutchTick_KiranaMorningDrop_bidder_deposit_hold_Lot063"
        ));
        return rows;
    }

    private static List<AuctionDutchTickControlSpec> loadDarkStoreStageSpecs() {
        List<AuctionDutchTickControlSpec> rows = new ArrayList<>(22);
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_064",
            "tie_latency_seq_controlledatmos",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "BasmatiPaddy_AuctionDutchTick",
            66,
            5,
            1.0,
            92.8,
            "AuctionDutchTick_ControlledAtmos_tie_latency_seq_Lot064"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_065",
            "lot_clear_settle_citycrossdock",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "ExoticBerries_AuctionDutchTick",
            94,
            1,
            1.15,
            89.4,
            "AuctionDutchTick_CityCrossDock_lot_clear_settle_Lot065"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_066",
            "reserve_price_min_kiranamorningdrop",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "TableGrapes_AuctionDutchTick",
            137,
            2,
            1.3,
            92.8,
            "AuctionDutchTick_KiranaMorningDrop_reserve_price_min_Lot066"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_067",
            "clock_step_decrement_directharvestbox",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "HighOilGroundnut_AuctionDutchTick",
            190,
            3,
            1.45,
            88.3,
            "AuctionDutchTick_DirectHarvestBox_clock_step_decrement_Lot067"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_068",
            "bidder_deposit_hold_exportphytolane",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "LeafyGreens_AuctionDutchTick",
            253,
            4,
            1.6,
            83.8,
            "AuctionDutchTick_ExportPhytoLane_bidder_deposit_hold_Lot068"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_069",
            "tie_latency_seq_foodbankrecovery",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "BasmatiPaddy_AuctionDutchTick",
            66,
            5,
            1.75,
            95.6,
            "AuctionDutchTick_FoodBankRecovery_tie_latency_seq_Lot069"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_070",
            "lot_clear_settle_fpoaggregation",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "ExoticBerries_AuctionDutchTick",
            84,
            1,
            1.9,
            92.8,
            "AuctionDutchTick_FpoAggregation_lot_clear_settle_Lot070"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_071",
            "reserve_price_min_packhouseline",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "TableGrapes_AuctionDutchTick",
            112,
            2,
            2.05,
            89.4,
            "AuctionDutchTick_PackhouseLine_reserve_price_min_Lot071"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_072",
            "clock_step_decrement_reefertrunkline",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "HighOilGroundnut_AuctionDutchTick",
            155,
            3,
            1.0,
            92.8,
            "AuctionDutchTick_ReeferTrunkLine_clock_step_decrement_Lot072"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_073",
            "bidder_deposit_hold_hyperlocaldarkstore",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "LeafyGreens_AuctionDutchTick",
            208,
            4,
            1.15,
            88.3,
            "AuctionDutchTick_HyperlocalDarkStore_bidder_deposit_hold_Lot073"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_074",
            "tie_latency_seq_horecakitchensupply",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "BasmatiPaddy_AuctionDutchTick",
            271,
            5,
            1.3,
            83.8,
            "AuctionDutchTick_HorecaKitchenSupply_tie_latency_seq_Lot074"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_075",
            "lot_clear_settle_mandispotauction",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "ExoticBerries_AuctionDutchTick",
            84,
            1,
            1.45,
            95.6,
            "AuctionDutchTick_MandiSpotAuction_lot_clear_settle_Lot075"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_076",
            "reserve_price_min_pulpprocessingdiv",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "TableGrapes_AuctionDutchTick",
            45,
            2,
            1.6,
            92.8,
            "AuctionDutchTick_PulpProcessingDiv_reserve_price_min_Lot076"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_077",
            "clock_step_decrement_villagecollection",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "HighOilGroundnut_AuctionDutchTick",
            73,
            3,
            1.75,
            89.4,
            "AuctionDutchTick_VillageCollection_clock_step_decrement_Lot077"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_078",
            "bidder_deposit_hold_hydrocoolingbay",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "LeafyGreens_AuctionDutchTick",
            116,
            4,
            1.9,
            92.8,
            "AuctionDutchTick_HydroCoolingBay_bidder_deposit_hold_Lot078"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_079",
            "tie_latency_seq_controlledatmos",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "BasmatiPaddy_AuctionDutchTick",
            169,
            5,
            2.05,
            88.3,
            "AuctionDutchTick_ControlledAtmos_tie_latency_seq_Lot079"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_080",
            "lot_clear_settle_citycrossdock",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "ExoticBerries_AuctionDutchTick",
            232,
            1,
            1.0,
            83.8,
            "AuctionDutchTick_CityCrossDock_lot_clear_settle_Lot080"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_081",
            "reserve_price_min_kiranamorningdrop",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "TableGrapes_AuctionDutchTick",
            45,
            2,
            1.15,
            95.6,
            "AuctionDutchTick_KiranaMorningDrop_reserve_price_min_Lot081"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_082",
            "clock_step_decrement_directharvestbox",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "HighOilGroundnut_AuctionDutchTick",
            63,
            3,
            1.3,
            92.8,
            "AuctionDutchTick_DirectHarvestBox_clock_step_decrement_Lot082"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_083",
            "bidder_deposit_hold_exportphytolane",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "LeafyGreens_AuctionDutchTick",
            91,
            4,
            1.45,
            89.4,
            "AuctionDutchTick_ExportPhytoLane_bidder_deposit_hold_Lot083"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_084",
            "tie_latency_seq_foodbankrecovery",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "BasmatiPaddy_AuctionDutchTick",
            134,
            5,
            1.6,
            92.8,
            "AuctionDutchTick_FoodBankRecovery_tie_latency_seq_Lot084"
        ));
        return rows;
    }

    private static List<AuctionDutchTickControlSpec> loadSettlementStageSpecs() {
        List<AuctionDutchTickControlSpec> rows = new ArrayList<>(22);
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_085",
            "lot_clear_settle_directharvestbox",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            247,
            1,
            1.75,
            85.0,
            "AuctionDutchTick_DirectHarvestBox_lot_clear_settle_Lot085"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_086",
            "reserve_price_min_exportphytolane",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            60,
            2,
            1.9,
            96.8,
            "AuctionDutchTick_ExportPhytoLane_reserve_price_min_Lot086"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_087",
            "clock_step_decrement_foodbankrecovery",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            78,
            3,
            2.05,
            94.0,
            "AuctionDutchTick_FoodBankRecovery_clock_step_decrement_Lot087"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_088",
            "bidder_deposit_hold_fpoaggregation",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            106,
            4,
            1.0,
            90.6,
            "AuctionDutchTick_FpoAggregation_bidder_deposit_hold_Lot088"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_089",
            "tie_latency_seq_packhouseline",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            149,
            5,
            1.15,
            86.8,
            "AuctionDutchTick_PackhouseLine_tie_latency_seq_Lot089"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_090",
            "lot_clear_settle_reefertrunkline",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            202,
            1,
            1.3,
            89.5,
            "AuctionDutchTick_ReeferTrunkLine_lot_clear_settle_Lot090"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_091",
            "reserve_price_min_hyperlocaldarkstore",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            265,
            2,
            1.45,
            85.0,
            "AuctionDutchTick_HyperlocalDarkStore_reserve_price_min_Lot091"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_092",
            "clock_step_decrement_horecakitchensupply",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            78,
            3,
            1.6,
            96.8,
            "AuctionDutchTick_HorecaKitchenSupply_clock_step_decrement_Lot092"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_093",
            "bidder_deposit_hold_mandispotauction",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            96,
            4,
            1.75,
            94.0,
            "AuctionDutchTick_MandiSpotAuction_bidder_deposit_hold_Lot093"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_094",
            "tie_latency_seq_pulpprocessingdiv",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            124,
            5,
            1.9,
            90.6,
            "AuctionDutchTick_PulpProcessingDiv_tie_latency_seq_Lot094"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_095",
            "lot_clear_settle_villagecollection",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            110,
            1,
            2.05,
            86.8,
            "AuctionDutchTick_VillageCollection_lot_clear_settle_Lot095"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_096",
            "reserve_price_min_hydrocoolingbay",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            163,
            2,
            1.0,
            89.5,
            "AuctionDutchTick_HydroCoolingBay_reserve_price_min_Lot096"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_097",
            "clock_step_decrement_controlledatmos",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            226,
            3,
            1.15,
            85.0,
            "AuctionDutchTick_ControlledAtmos_clock_step_decrement_Lot097"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_098",
            "bidder_deposit_hold_citycrossdock",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            39,
            4,
            1.3,
            96.8,
            "AuctionDutchTick_CityCrossDock_bidder_deposit_hold_Lot098"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_099",
            "tie_latency_seq_kiranamorningdrop",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            57,
            5,
            1.45,
            94.0,
            "AuctionDutchTick_KiranaMorningDrop_tie_latency_seq_Lot099"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_100",
            "lot_clear_settle_directharvestbox",
            "UPI_T1_SETTLE_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            85,
            1,
            1.6,
            90.6,
            "AuctionDutchTick_DirectHarvestBox_lot_clear_settle_Lot100"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_reserve_price_min_101",
            "reserve_price_min_exportphytolane",
            "IOT_LORA_POLL_AUCTIONDUTCHTICK",
            "SpiceCardamom_AuctionDutchTick",
            128,
            2,
            1.75,
            86.8,
            "AuctionDutchTick_ExportPhytoLane_reserve_price_min_Lot101"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_clock_step_decrement_102",
            "clock_step_decrement_foodbankrecovery",
            "VRP_MILK_RUN_AUCTIONDUTCHTICK",
            "CitrusOrchards_AuctionDutchTick",
            181,
            3,
            1.9,
            89.5,
            "AuctionDutchTick_FoodBankRecovery_clock_step_decrement_Lot102"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_bidder_deposit_hold_103",
            "bidder_deposit_hold_fpoaggregation",
            "COA_MRL_ASSAY_AUCTIONDUTCHTICK",
            "A2DairyColdChain_AuctionDutchTick",
            244,
            4,
            2.05,
            85.0,
            "AuctionDutchTick_FpoAggregation_bidder_deposit_hold_Lot103"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_tie_latency_seq_104",
            "tie_latency_seq_packhouseline",
            "COLD_CHAIN_2_4C_AUCTIONDUTCHTICK",
            "SolanaceousVeg_AuctionDutchTick",
            57,
            5,
            1.0,
            96.8,
            "AuctionDutchTick_PackhouseLine_tie_latency_seq_Lot104"
        ));
        rows.add(new AuctionDutchTickControlSpec(
            "ac_auction_dutch_tick_lot_clear_settle_105",
            "lot_clear_settle_reefertrunkline",
            "FEFO_LOT_LOCK_AUCTIONDUTCHTICK",
            "DurumWheat_AuctionDutchTick",
            75,
            1,
            1.15,
            94.0,
            "AuctionDutchTick_ReeferTrunkLine_lot_clear_settle_Lot105"
        ));
        return rows;
    }

    public double computeAuctionDutchTickReservePriceMinYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AuctionDutchTick.reserve_price_min");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAuctionDutchTickClockStepDecrementYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AuctionDutchTick.clock_step_decrement");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAuctionDutchTickBidderDepositHoldYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AuctionDutchTick.bidder_deposit_hold");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAuctionDutchTickTieLatencySeqYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AuctionDutchTick.tie_latency_seq");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAuctionDutchTickLotClearSettleYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AuctionDutchTick.lot_clear_settle");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
