package com.agriconnect.supplychain.multichannelalerts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DispatchEtaTrackerChainEngine {

    public record DispatchEtaTrackerControlSpec(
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

    public record DispatchEtaTrackerComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<DispatchEtaTrackerControlSpec> exceptionsFound
    ) {}

    private final Map<String, DispatchEtaTrackerControlSpec> specLedger = new LinkedHashMap<>();

    public DispatchEtaTrackerChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<DispatchEtaTrackerControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public DispatchEtaTrackerComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<DispatchEtaTrackerControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new DispatchEtaTrackerComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<DispatchEtaTrackerControlSpec> loadHarvestStageSpecs() {
        List<DispatchEtaTrackerControlSpec> rows = new ArrayList<>(22);
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_001",
            "gate_arrival_15m_fpoaggregation",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            48,
            2,
            1.15,
            96.4,
            "DispatchEtaTracker_FpoAggregation_gate_arrival_15m_Lot001"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_002",
            "loading_delay_note_packhouseline",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            76,
            3,
            1.3,
            93.0,
            "DispatchEtaTracker_PackhouseLine_loading_delay_note_Lot002"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_003",
            "pod_otp_customer_reefertrunkline",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            119,
            4,
            1.45,
            89.2,
            "DispatchEtaTracker_ReeferTrunkLine_pod_otp_customer_Lot003"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_004",
            "live_map_token_hyperlocaldarkstore",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            172,
            5,
            1.6,
            84.7,
            "DispatchEtaTracker_HyperlocalDarkStore_live_map_token_Lot004"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_005",
            "rating_prompt_horecakitchensupply",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            235,
            1,
            1.75,
            80.2,
            "DispatchEtaTracker_HorecaKitchenSupply_rating_prompt_Lot005"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_006",
            "gate_arrival_15m_mandispotauction",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            48,
            2,
            1.9,
            97.0,
            "DispatchEtaTracker_MandiSpotAuction_gate_arrival_15m_Lot006"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_007",
            "loading_delay_note_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            66,
            3,
            2.05,
            96.4,
            "DispatchEtaTracker_PulpProcessingDiv_loading_delay_note_Lot007"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_008",
            "pod_otp_customer_villagecollection",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            94,
            4,
            1.0,
            93.0,
            "DispatchEtaTracker_VillageCollection_pod_otp_customer_Lot008"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_009",
            "live_map_token_hydrocoolingbay",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            137,
            5,
            1.15,
            89.2,
            "DispatchEtaTracker_HydroCoolingBay_live_map_token_Lot009"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_010",
            "rating_prompt_controlledatmos",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            190,
            1,
            1.3,
            84.7,
            "DispatchEtaTracker_ControlledAtmos_rating_prompt_Lot010"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_011",
            "gate_arrival_15m_citycrossdock",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            253,
            2,
            1.45,
            80.2,
            "DispatchEtaTracker_CityCrossDock_gate_arrival_15m_Lot011"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_012",
            "loading_delay_note_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            66,
            3,
            1.6,
            97.0,
            "DispatchEtaTracker_KiranaMorningDrop_loading_delay_note_Lot012"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_013",
            "pod_otp_customer_directharvestbox",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            84,
            4,
            1.75,
            96.4,
            "DispatchEtaTracker_DirectHarvestBox_pod_otp_customer_Lot013"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_014",
            "live_map_token_exportphytolane",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            112,
            5,
            1.9,
            93.0,
            "DispatchEtaTracker_ExportPhytoLane_live_map_token_Lot014"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_015",
            "rating_prompt_foodbankrecovery",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            155,
            1,
            2.05,
            89.2,
            "DispatchEtaTracker_FoodBankRecovery_rating_prompt_Lot015"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_016",
            "gate_arrival_15m_fpoaggregation",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            208,
            2,
            1.0,
            84.7,
            "DispatchEtaTracker_FpoAggregation_gate_arrival_15m_Lot016"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_017",
            "loading_delay_note_packhouseline",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            271,
            3,
            1.15,
            80.2,
            "DispatchEtaTracker_PackhouseLine_loading_delay_note_Lot017"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_018",
            "pod_otp_customer_reefertrunkline",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            84,
            4,
            1.3,
            97.0,
            "DispatchEtaTracker_ReeferTrunkLine_pod_otp_customer_Lot018"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_019",
            "live_map_token_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            45,
            5,
            1.45,
            96.4,
            "DispatchEtaTracker_HyperlocalDarkStore_live_map_token_Lot019"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_020",
            "rating_prompt_horecakitchensupply",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            73,
            1,
            1.6,
            93.0,
            "DispatchEtaTracker_HorecaKitchenSupply_rating_prompt_Lot020"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_021",
            "gate_arrival_15m_mandispotauction",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            116,
            2,
            1.75,
            89.2,
            "DispatchEtaTracker_MandiSpotAuction_gate_arrival_15m_Lot021"
        ));
        return rows;
    }

    private static List<DispatchEtaTrackerControlSpec> loadSortingStageSpecs() {
        List<DispatchEtaTrackerControlSpec> rows = new ArrayList<>(22);
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_022",
            "loading_delay_note_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "TableGrapes_DispatchEtaTracker",
            229,
            3,
            1.9,
            81.4,
            "DispatchEtaTracker_HyperlocalDarkStore_loading_delay_note_Lot022"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_023",
            "pod_otp_customer_horecakitchensupply",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "HighOilGroundnut_DispatchEtaTracker",
            42,
            4,
            2.05,
            93.2,
            "DispatchEtaTracker_HorecaKitchenSupply_pod_otp_customer_Lot023"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_024",
            "live_map_token_mandispotauction",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "LeafyGreens_DispatchEtaTracker",
            60,
            5,
            1.0,
            97.0,
            "DispatchEtaTracker_MandiSpotAuction_live_map_token_Lot024"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_025",
            "rating_prompt_pulpprocessingdiv",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "BasmatiPaddy_DispatchEtaTracker",
            88,
            1,
            1.15,
            94.2,
            "DispatchEtaTracker_PulpProcessingDiv_rating_prompt_Lot025"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_026",
            "gate_arrival_15m_villagecollection",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "ExoticBerries_DispatchEtaTracker",
            131,
            2,
            1.3,
            90.4,
            "DispatchEtaTracker_VillageCollection_gate_arrival_15m_Lot026"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_027",
            "loading_delay_note_hydrocoolingbay",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "TableGrapes_DispatchEtaTracker",
            184,
            3,
            1.45,
            85.9,
            "DispatchEtaTracker_HydroCoolingBay_loading_delay_note_Lot027"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_028",
            "pod_otp_customer_controlledatmos",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "HighOilGroundnut_DispatchEtaTracker",
            247,
            4,
            1.6,
            81.4,
            "DispatchEtaTracker_ControlledAtmos_pod_otp_customer_Lot028"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_029",
            "live_map_token_citycrossdock",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "LeafyGreens_DispatchEtaTracker",
            60,
            5,
            1.75,
            93.2,
            "DispatchEtaTracker_CityCrossDock_live_map_token_Lot029"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_030",
            "rating_prompt_kiranamorningdrop",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "BasmatiPaddy_DispatchEtaTracker",
            78,
            1,
            1.9,
            97.0,
            "DispatchEtaTracker_KiranaMorningDrop_rating_prompt_Lot030"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_031",
            "gate_arrival_15m_directharvestbox",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "ExoticBerries_DispatchEtaTracker",
            106,
            2,
            2.05,
            94.2,
            "DispatchEtaTracker_DirectHarvestBox_gate_arrival_15m_Lot031"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_032",
            "loading_delay_note_exportphytolane",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "TableGrapes_DispatchEtaTracker",
            149,
            3,
            1.0,
            90.4,
            "DispatchEtaTracker_ExportPhytoLane_loading_delay_note_Lot032"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_033",
            "pod_otp_customer_foodbankrecovery",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "HighOilGroundnut_DispatchEtaTracker",
            202,
            4,
            1.15,
            85.9,
            "DispatchEtaTracker_FoodBankRecovery_pod_otp_customer_Lot033"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_034",
            "live_map_token_fpoaggregation",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "LeafyGreens_DispatchEtaTracker",
            265,
            5,
            1.3,
            81.4,
            "DispatchEtaTracker_FpoAggregation_live_map_token_Lot034"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_035",
            "rating_prompt_packhouseline",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "BasmatiPaddy_DispatchEtaTracker",
            78,
            1,
            1.45,
            93.2,
            "DispatchEtaTracker_PackhouseLine_rating_prompt_Lot035"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_036",
            "gate_arrival_15m_reefertrunkline",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "ExoticBerries_DispatchEtaTracker",
            96,
            2,
            1.6,
            97.0,
            "DispatchEtaTracker_ReeferTrunkLine_gate_arrival_15m_Lot036"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_037",
            "loading_delay_note_hyperlocaldarkstore",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "TableGrapes_DispatchEtaTracker",
            124,
            3,
            1.75,
            94.2,
            "DispatchEtaTracker_HyperlocalDarkStore_loading_delay_note_Lot037"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_038",
            "pod_otp_customer_horecakitchensupply",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "HighOilGroundnut_DispatchEtaTracker",
            110,
            4,
            1.9,
            90.4,
            "DispatchEtaTracker_HorecaKitchenSupply_pod_otp_customer_Lot038"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_039",
            "live_map_token_mandispotauction",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "LeafyGreens_DispatchEtaTracker",
            163,
            5,
            2.05,
            85.9,
            "DispatchEtaTracker_MandiSpotAuction_live_map_token_Lot039"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_040",
            "rating_prompt_pulpprocessingdiv",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "BasmatiPaddy_DispatchEtaTracker",
            226,
            1,
            1.0,
            81.4,
            "DispatchEtaTracker_PulpProcessingDiv_rating_prompt_Lot040"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_041",
            "gate_arrival_15m_villagecollection",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "ExoticBerries_DispatchEtaTracker",
            39,
            2,
            1.15,
            93.2,
            "DispatchEtaTracker_VillageCollection_gate_arrival_15m_Lot041"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_042",
            "loading_delay_note_hydrocoolingbay",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "TableGrapes_DispatchEtaTracker",
            57,
            3,
            1.3,
            97.0,
            "DispatchEtaTracker_HydroCoolingBay_loading_delay_note_Lot042"
        ));
        return rows;
    }

    private static List<DispatchEtaTrackerControlSpec> loadColdTransitStageSpecs() {
        List<DispatchEtaTrackerControlSpec> rows = new ArrayList<>(22);
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_043",
            "pod_otp_customer_pulpprocessingdiv",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            125,
            4,
            1.45,
            91.6,
            "DispatchEtaTracker_PulpProcessingDiv_pod_otp_customer_Lot043"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_044",
            "live_map_token_villagecollection",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            178,
            5,
            1.6,
            87.1,
            "DispatchEtaTracker_VillageCollection_live_map_token_Lot044"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_045",
            "rating_prompt_hydrocoolingbay",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            241,
            1,
            1.75,
            82.6,
            "DispatchEtaTracker_HydroCoolingBay_rating_prompt_Lot045"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_046",
            "gate_arrival_15m_controlledatmos",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            54,
            2,
            1.9,
            94.4,
            "DispatchEtaTracker_ControlledAtmos_gate_arrival_15m_Lot046"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_047",
            "loading_delay_note_citycrossdock",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            72,
            3,
            2.05,
            91.6,
            "DispatchEtaTracker_CityCrossDock_loading_delay_note_Lot047"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_048",
            "pod_otp_customer_kiranamorningdrop",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            100,
            4,
            1.0,
            95.4,
            "DispatchEtaTracker_KiranaMorningDrop_pod_otp_customer_Lot048"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_049",
            "live_map_token_directharvestbox",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            143,
            5,
            1.15,
            91.6,
            "DispatchEtaTracker_DirectHarvestBox_live_map_token_Lot049"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_050",
            "rating_prompt_exportphytolane",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            196,
            1,
            1.3,
            87.1,
            "DispatchEtaTracker_ExportPhytoLane_rating_prompt_Lot050"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_051",
            "gate_arrival_15m_foodbankrecovery",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            259,
            2,
            1.45,
            82.6,
            "DispatchEtaTracker_FoodBankRecovery_gate_arrival_15m_Lot051"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_052",
            "loading_delay_note_fpoaggregation",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            72,
            3,
            1.6,
            94.4,
            "DispatchEtaTracker_FpoAggregation_loading_delay_note_Lot052"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_053",
            "pod_otp_customer_packhouseline",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            90,
            4,
            1.75,
            91.6,
            "DispatchEtaTracker_PackhouseLine_pod_otp_customer_Lot053"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_054",
            "live_map_token_reefertrunkline",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            118,
            5,
            1.9,
            95.4,
            "DispatchEtaTracker_ReeferTrunkLine_live_map_token_Lot054"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_055",
            "rating_prompt_hyperlocaldarkstore",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            161,
            1,
            2.05,
            91.6,
            "DispatchEtaTracker_HyperlocalDarkStore_rating_prompt_Lot055"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_056",
            "gate_arrival_15m_horecakitchensupply",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            214,
            2,
            1.0,
            87.1,
            "DispatchEtaTracker_HorecaKitchenSupply_gate_arrival_15m_Lot056"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_057",
            "loading_delay_note_mandispotauction",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            220,
            3,
            1.15,
            82.6,
            "DispatchEtaTracker_MandiSpotAuction_loading_delay_note_Lot057"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_058",
            "pod_otp_customer_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            33,
            4,
            1.3,
            94.4,
            "DispatchEtaTracker_PulpProcessingDiv_pod_otp_customer_Lot058"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_059",
            "live_map_token_villagecollection",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            51,
            5,
            1.45,
            91.6,
            "DispatchEtaTracker_VillageCollection_live_map_token_Lot059"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_060",
            "rating_prompt_hydrocoolingbay",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            79,
            1,
            1.6,
            95.4,
            "DispatchEtaTracker_HydroCoolingBay_rating_prompt_Lot060"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_061",
            "gate_arrival_15m_controlledatmos",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            122,
            2,
            1.75,
            91.6,
            "DispatchEtaTracker_ControlledAtmos_gate_arrival_15m_Lot061"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_062",
            "loading_delay_note_citycrossdock",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            175,
            3,
            1.9,
            87.1,
            "DispatchEtaTracker_CityCrossDock_loading_delay_note_Lot062"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_063",
            "pod_otp_customer_kiranamorningdrop",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            238,
            4,
            2.05,
            82.6,
            "DispatchEtaTracker_KiranaMorningDrop_pod_otp_customer_Lot063"
        ));
        return rows;
    }

    private static List<DispatchEtaTrackerControlSpec> loadDarkStoreStageSpecs() {
        List<DispatchEtaTrackerControlSpec> rows = new ArrayList<>(22);
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_064",
            "live_map_token_controlledatmos",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "BasmatiPaddy_DispatchEtaTracker",
            66,
            5,
            1.0,
            92.8,
            "DispatchEtaTracker_ControlledAtmos_live_map_token_Lot064"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_065",
            "rating_prompt_citycrossdock",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "ExoticBerries_DispatchEtaTracker",
            94,
            1,
            1.15,
            89.4,
            "DispatchEtaTracker_CityCrossDock_rating_prompt_Lot065"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_066",
            "gate_arrival_15m_kiranamorningdrop",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "TableGrapes_DispatchEtaTracker",
            137,
            2,
            1.3,
            92.8,
            "DispatchEtaTracker_KiranaMorningDrop_gate_arrival_15m_Lot066"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_067",
            "loading_delay_note_directharvestbox",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "HighOilGroundnut_DispatchEtaTracker",
            190,
            3,
            1.45,
            88.3,
            "DispatchEtaTracker_DirectHarvestBox_loading_delay_note_Lot067"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_068",
            "pod_otp_customer_exportphytolane",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "LeafyGreens_DispatchEtaTracker",
            253,
            4,
            1.6,
            83.8,
            "DispatchEtaTracker_ExportPhytoLane_pod_otp_customer_Lot068"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_069",
            "live_map_token_foodbankrecovery",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "BasmatiPaddy_DispatchEtaTracker",
            66,
            5,
            1.75,
            95.6,
            "DispatchEtaTracker_FoodBankRecovery_live_map_token_Lot069"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_070",
            "rating_prompt_fpoaggregation",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "ExoticBerries_DispatchEtaTracker",
            84,
            1,
            1.9,
            92.8,
            "DispatchEtaTracker_FpoAggregation_rating_prompt_Lot070"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_071",
            "gate_arrival_15m_packhouseline",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "TableGrapes_DispatchEtaTracker",
            112,
            2,
            2.05,
            89.4,
            "DispatchEtaTracker_PackhouseLine_gate_arrival_15m_Lot071"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_072",
            "loading_delay_note_reefertrunkline",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "HighOilGroundnut_DispatchEtaTracker",
            155,
            3,
            1.0,
            92.8,
            "DispatchEtaTracker_ReeferTrunkLine_loading_delay_note_Lot072"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_073",
            "pod_otp_customer_hyperlocaldarkstore",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "LeafyGreens_DispatchEtaTracker",
            208,
            4,
            1.15,
            88.3,
            "DispatchEtaTracker_HyperlocalDarkStore_pod_otp_customer_Lot073"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_074",
            "live_map_token_horecakitchensupply",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "BasmatiPaddy_DispatchEtaTracker",
            271,
            5,
            1.3,
            83.8,
            "DispatchEtaTracker_HorecaKitchenSupply_live_map_token_Lot074"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_075",
            "rating_prompt_mandispotauction",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "ExoticBerries_DispatchEtaTracker",
            84,
            1,
            1.45,
            95.6,
            "DispatchEtaTracker_MandiSpotAuction_rating_prompt_Lot075"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_076",
            "gate_arrival_15m_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "TableGrapes_DispatchEtaTracker",
            45,
            2,
            1.6,
            92.8,
            "DispatchEtaTracker_PulpProcessingDiv_gate_arrival_15m_Lot076"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_077",
            "loading_delay_note_villagecollection",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "HighOilGroundnut_DispatchEtaTracker",
            73,
            3,
            1.75,
            89.4,
            "DispatchEtaTracker_VillageCollection_loading_delay_note_Lot077"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_078",
            "pod_otp_customer_hydrocoolingbay",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "LeafyGreens_DispatchEtaTracker",
            116,
            4,
            1.9,
            92.8,
            "DispatchEtaTracker_HydroCoolingBay_pod_otp_customer_Lot078"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_079",
            "live_map_token_controlledatmos",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "BasmatiPaddy_DispatchEtaTracker",
            169,
            5,
            2.05,
            88.3,
            "DispatchEtaTracker_ControlledAtmos_live_map_token_Lot079"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_080",
            "rating_prompt_citycrossdock",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "ExoticBerries_DispatchEtaTracker",
            232,
            1,
            1.0,
            83.8,
            "DispatchEtaTracker_CityCrossDock_rating_prompt_Lot080"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_081",
            "gate_arrival_15m_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "TableGrapes_DispatchEtaTracker",
            45,
            2,
            1.15,
            95.6,
            "DispatchEtaTracker_KiranaMorningDrop_gate_arrival_15m_Lot081"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_082",
            "loading_delay_note_directharvestbox",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "HighOilGroundnut_DispatchEtaTracker",
            63,
            3,
            1.3,
            92.8,
            "DispatchEtaTracker_DirectHarvestBox_loading_delay_note_Lot082"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_083",
            "pod_otp_customer_exportphytolane",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "LeafyGreens_DispatchEtaTracker",
            91,
            4,
            1.45,
            89.4,
            "DispatchEtaTracker_ExportPhytoLane_pod_otp_customer_Lot083"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_084",
            "live_map_token_foodbankrecovery",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "BasmatiPaddy_DispatchEtaTracker",
            134,
            5,
            1.6,
            92.8,
            "DispatchEtaTracker_FoodBankRecovery_live_map_token_Lot084"
        ));
        return rows;
    }

    private static List<DispatchEtaTrackerControlSpec> loadSettlementStageSpecs() {
        List<DispatchEtaTrackerControlSpec> rows = new ArrayList<>(22);
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_085",
            "rating_prompt_directharvestbox",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            247,
            1,
            1.75,
            85.0,
            "DispatchEtaTracker_DirectHarvestBox_rating_prompt_Lot085"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_086",
            "gate_arrival_15m_exportphytolane",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            60,
            2,
            1.9,
            96.8,
            "DispatchEtaTracker_ExportPhytoLane_gate_arrival_15m_Lot086"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_087",
            "loading_delay_note_foodbankrecovery",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            78,
            3,
            2.05,
            94.0,
            "DispatchEtaTracker_FoodBankRecovery_loading_delay_note_Lot087"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_088",
            "pod_otp_customer_fpoaggregation",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            106,
            4,
            1.0,
            90.6,
            "DispatchEtaTracker_FpoAggregation_pod_otp_customer_Lot088"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_089",
            "live_map_token_packhouseline",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            149,
            5,
            1.15,
            86.8,
            "DispatchEtaTracker_PackhouseLine_live_map_token_Lot089"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_090",
            "rating_prompt_reefertrunkline",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            202,
            1,
            1.3,
            89.5,
            "DispatchEtaTracker_ReeferTrunkLine_rating_prompt_Lot090"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_091",
            "gate_arrival_15m_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            265,
            2,
            1.45,
            85.0,
            "DispatchEtaTracker_HyperlocalDarkStore_gate_arrival_15m_Lot091"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_092",
            "loading_delay_note_horecakitchensupply",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            78,
            3,
            1.6,
            96.8,
            "DispatchEtaTracker_HorecaKitchenSupply_loading_delay_note_Lot092"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_093",
            "pod_otp_customer_mandispotauction",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            96,
            4,
            1.75,
            94.0,
            "DispatchEtaTracker_MandiSpotAuction_pod_otp_customer_Lot093"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_094",
            "live_map_token_pulpprocessingdiv",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            124,
            5,
            1.9,
            90.6,
            "DispatchEtaTracker_PulpProcessingDiv_live_map_token_Lot094"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_095",
            "rating_prompt_villagecollection",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            110,
            1,
            2.05,
            86.8,
            "DispatchEtaTracker_VillageCollection_rating_prompt_Lot095"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_096",
            "gate_arrival_15m_hydrocoolingbay",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            163,
            2,
            1.0,
            89.5,
            "DispatchEtaTracker_HydroCoolingBay_gate_arrival_15m_Lot096"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_097",
            "loading_delay_note_controlledatmos",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            226,
            3,
            1.15,
            85.0,
            "DispatchEtaTracker_ControlledAtmos_loading_delay_note_Lot097"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_098",
            "pod_otp_customer_citycrossdock",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            39,
            4,
            1.3,
            96.8,
            "DispatchEtaTracker_CityCrossDock_pod_otp_customer_Lot098"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_099",
            "live_map_token_kiranamorningdrop",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            57,
            5,
            1.45,
            94.0,
            "DispatchEtaTracker_KiranaMorningDrop_live_map_token_Lot099"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_100",
            "rating_prompt_directharvestbox",
            "UPI_T1_SETTLE_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            85,
            1,
            1.6,
            90.6,
            "DispatchEtaTracker_DirectHarvestBox_rating_prompt_Lot100"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_gate_arrival_15m_101",
            "gate_arrival_15m_exportphytolane",
            "IOT_LORA_POLL_DISPATCHETATRACKER",
            "SpiceCardamom_DispatchEtaTracker",
            128,
            2,
            1.75,
            86.8,
            "DispatchEtaTracker_ExportPhytoLane_gate_arrival_15m_Lot101"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_loading_delay_note_102",
            "loading_delay_note_foodbankrecovery",
            "VRP_MILK_RUN_DISPATCHETATRACKER",
            "CitrusOrchards_DispatchEtaTracker",
            181,
            3,
            1.9,
            89.5,
            "DispatchEtaTracker_FoodBankRecovery_loading_delay_note_Lot102"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_pod_otp_customer_103",
            "pod_otp_customer_fpoaggregation",
            "COA_MRL_ASSAY_DISPATCHETATRACKER",
            "A2DairyColdChain_DispatchEtaTracker",
            244,
            4,
            2.05,
            85.0,
            "DispatchEtaTracker_FpoAggregation_pod_otp_customer_Lot103"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_live_map_token_104",
            "live_map_token_packhouseline",
            "COLD_CHAIN_2_4C_DISPATCHETATRACKER",
            "SolanaceousVeg_DispatchEtaTracker",
            57,
            5,
            1.0,
            96.8,
            "DispatchEtaTracker_PackhouseLine_live_map_token_Lot104"
        ));
        rows.add(new DispatchEtaTrackerControlSpec(
            "ac_dispatch_eta_tracker_rating_prompt_105",
            "rating_prompt_reefertrunkline",
            "FEFO_LOT_LOCK_DISPATCHETATRACKER",
            "DurumWheat_DispatchEtaTracker",
            75,
            1,
            1.15,
            94.0,
            "DispatchEtaTracker_ReeferTrunkLine_rating_prompt_Lot105"
        ));
        return rows;
    }

    public double computeDispatchEtaTrackerGateArrival15mYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DispatchEtaTracker.gate_arrival_15m");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDispatchEtaTrackerLoadingDelayNoteYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DispatchEtaTracker.loading_delay_note");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDispatchEtaTrackerPodOtpCustomerYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DispatchEtaTracker.pod_otp_customer");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDispatchEtaTrackerLiveMapTokenYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DispatchEtaTracker.live_map_token");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDispatchEtaTrackerRatingPromptYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DispatchEtaTracker.rating_prompt");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
