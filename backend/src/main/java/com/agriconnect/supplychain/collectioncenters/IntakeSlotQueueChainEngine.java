package com.agriconnect.supplychain.collectioncenters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class IntakeSlotQueueChainEngine {

    public record IntakeSlotQueueControlSpec(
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

    public record IntakeSlotQueueComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<IntakeSlotQueueControlSpec> exceptionsFound
    ) {}

    private final Map<String, IntakeSlotQueueControlSpec> specLedger = new LinkedHashMap<>();

    public IntakeSlotQueueChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<IntakeSlotQueueControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public IntakeSlotQueueComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<IntakeSlotQueueControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new IntakeSlotQueueComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<IntakeSlotQueueControlSpec> loadHarvestStageSpecs() {
        List<IntakeSlotQueueControlSpec> rows = new ArrayList<>(22);
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_001",
            "tractor_dock_turn_fpoaggregation",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            48,
            2,
            1.15,
            96.4,
            "IntakeSlotQueue_FpoAggregation_tractor_dock_turn_Lot001"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_002",
            "weighbridge_sla_8m_packhouseline",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            76,
            3,
            1.3,
            93.0,
            "IntakeSlotQueue_PackhouseLine_weighbridge_sla_8m_Lot002"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_003",
            "perishable_fastlane_reefertrunkline",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            119,
            4,
            1.45,
            89.2,
            "IntakeSlotQueue_ReeferTrunkLine_perishable_fastlane_Lot003"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_004",
            "overlap_cap_guard_hyperlocaldarkstore",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            172,
            5,
            1.6,
            84.7,
            "IntakeSlotQueue_HyperlocalDarkStore_overlap_cap_guard_Lot004"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_005",
            "peak_token_sms_horecakitchensupply",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            235,
            1,
            1.75,
            80.2,
            "IntakeSlotQueue_HorecaKitchenSupply_peak_token_sms_Lot005"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_006",
            "tractor_dock_turn_mandispotauction",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            48,
            2,
            1.9,
            97.0,
            "IntakeSlotQueue_MandiSpotAuction_tractor_dock_turn_Lot006"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_007",
            "weighbridge_sla_8m_pulpprocessingdiv",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            66,
            3,
            2.05,
            96.4,
            "IntakeSlotQueue_PulpProcessingDiv_weighbridge_sla_8m_Lot007"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_008",
            "perishable_fastlane_villagecollection",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            94,
            4,
            1.0,
            93.0,
            "IntakeSlotQueue_VillageCollection_perishable_fastlane_Lot008"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_009",
            "overlap_cap_guard_hydrocoolingbay",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            137,
            5,
            1.15,
            89.2,
            "IntakeSlotQueue_HydroCoolingBay_overlap_cap_guard_Lot009"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_010",
            "peak_token_sms_controlledatmos",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            190,
            1,
            1.3,
            84.7,
            "IntakeSlotQueue_ControlledAtmos_peak_token_sms_Lot010"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_011",
            "tractor_dock_turn_citycrossdock",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            253,
            2,
            1.45,
            80.2,
            "IntakeSlotQueue_CityCrossDock_tractor_dock_turn_Lot011"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_012",
            "weighbridge_sla_8m_kiranamorningdrop",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            66,
            3,
            1.6,
            97.0,
            "IntakeSlotQueue_KiranaMorningDrop_weighbridge_sla_8m_Lot012"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_013",
            "perishable_fastlane_directharvestbox",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            84,
            4,
            1.75,
            96.4,
            "IntakeSlotQueue_DirectHarvestBox_perishable_fastlane_Lot013"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_014",
            "overlap_cap_guard_exportphytolane",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            112,
            5,
            1.9,
            93.0,
            "IntakeSlotQueue_ExportPhytoLane_overlap_cap_guard_Lot014"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_015",
            "peak_token_sms_foodbankrecovery",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            155,
            1,
            2.05,
            89.2,
            "IntakeSlotQueue_FoodBankRecovery_peak_token_sms_Lot015"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_016",
            "tractor_dock_turn_fpoaggregation",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            208,
            2,
            1.0,
            84.7,
            "IntakeSlotQueue_FpoAggregation_tractor_dock_turn_Lot016"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_017",
            "weighbridge_sla_8m_packhouseline",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            271,
            3,
            1.15,
            80.2,
            "IntakeSlotQueue_PackhouseLine_weighbridge_sla_8m_Lot017"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_018",
            "perishable_fastlane_reefertrunkline",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            84,
            4,
            1.3,
            97.0,
            "IntakeSlotQueue_ReeferTrunkLine_perishable_fastlane_Lot018"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_019",
            "overlap_cap_guard_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            45,
            5,
            1.45,
            96.4,
            "IntakeSlotQueue_HyperlocalDarkStore_overlap_cap_guard_Lot019"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_020",
            "peak_token_sms_horecakitchensupply",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            73,
            1,
            1.6,
            93.0,
            "IntakeSlotQueue_HorecaKitchenSupply_peak_token_sms_Lot020"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_021",
            "tractor_dock_turn_mandispotauction",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            116,
            2,
            1.75,
            89.2,
            "IntakeSlotQueue_MandiSpotAuction_tractor_dock_turn_Lot021"
        ));
        return rows;
    }

    private static List<IntakeSlotQueueControlSpec> loadSortingStageSpecs() {
        List<IntakeSlotQueueControlSpec> rows = new ArrayList<>(22);
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_022",
            "weighbridge_sla_8m_hyperlocaldarkstore",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "TableGrapes_IntakeSlotQueue",
            229,
            3,
            1.9,
            81.4,
            "IntakeSlotQueue_HyperlocalDarkStore_weighbridge_sla_8m_Lot022"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_023",
            "perishable_fastlane_horecakitchensupply",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "HighOilGroundnut_IntakeSlotQueue",
            42,
            4,
            2.05,
            93.2,
            "IntakeSlotQueue_HorecaKitchenSupply_perishable_fastlane_Lot023"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_024",
            "overlap_cap_guard_mandispotauction",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "LeafyGreens_IntakeSlotQueue",
            60,
            5,
            1.0,
            97.0,
            "IntakeSlotQueue_MandiSpotAuction_overlap_cap_guard_Lot024"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_025",
            "peak_token_sms_pulpprocessingdiv",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "BasmatiPaddy_IntakeSlotQueue",
            88,
            1,
            1.15,
            94.2,
            "IntakeSlotQueue_PulpProcessingDiv_peak_token_sms_Lot025"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_026",
            "tractor_dock_turn_villagecollection",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "ExoticBerries_IntakeSlotQueue",
            131,
            2,
            1.3,
            90.4,
            "IntakeSlotQueue_VillageCollection_tractor_dock_turn_Lot026"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_027",
            "weighbridge_sla_8m_hydrocoolingbay",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "TableGrapes_IntakeSlotQueue",
            184,
            3,
            1.45,
            85.9,
            "IntakeSlotQueue_HydroCoolingBay_weighbridge_sla_8m_Lot027"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_028",
            "perishable_fastlane_controlledatmos",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "HighOilGroundnut_IntakeSlotQueue",
            247,
            4,
            1.6,
            81.4,
            "IntakeSlotQueue_ControlledAtmos_perishable_fastlane_Lot028"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_029",
            "overlap_cap_guard_citycrossdock",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "LeafyGreens_IntakeSlotQueue",
            60,
            5,
            1.75,
            93.2,
            "IntakeSlotQueue_CityCrossDock_overlap_cap_guard_Lot029"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_030",
            "peak_token_sms_kiranamorningdrop",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "BasmatiPaddy_IntakeSlotQueue",
            78,
            1,
            1.9,
            97.0,
            "IntakeSlotQueue_KiranaMorningDrop_peak_token_sms_Lot030"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_031",
            "tractor_dock_turn_directharvestbox",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "ExoticBerries_IntakeSlotQueue",
            106,
            2,
            2.05,
            94.2,
            "IntakeSlotQueue_DirectHarvestBox_tractor_dock_turn_Lot031"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_032",
            "weighbridge_sla_8m_exportphytolane",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "TableGrapes_IntakeSlotQueue",
            149,
            3,
            1.0,
            90.4,
            "IntakeSlotQueue_ExportPhytoLane_weighbridge_sla_8m_Lot032"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_033",
            "perishable_fastlane_foodbankrecovery",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "HighOilGroundnut_IntakeSlotQueue",
            202,
            4,
            1.15,
            85.9,
            "IntakeSlotQueue_FoodBankRecovery_perishable_fastlane_Lot033"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_034",
            "overlap_cap_guard_fpoaggregation",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "LeafyGreens_IntakeSlotQueue",
            265,
            5,
            1.3,
            81.4,
            "IntakeSlotQueue_FpoAggregation_overlap_cap_guard_Lot034"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_035",
            "peak_token_sms_packhouseline",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "BasmatiPaddy_IntakeSlotQueue",
            78,
            1,
            1.45,
            93.2,
            "IntakeSlotQueue_PackhouseLine_peak_token_sms_Lot035"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_036",
            "tractor_dock_turn_reefertrunkline",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "ExoticBerries_IntakeSlotQueue",
            96,
            2,
            1.6,
            97.0,
            "IntakeSlotQueue_ReeferTrunkLine_tractor_dock_turn_Lot036"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_037",
            "weighbridge_sla_8m_hyperlocaldarkstore",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "TableGrapes_IntakeSlotQueue",
            124,
            3,
            1.75,
            94.2,
            "IntakeSlotQueue_HyperlocalDarkStore_weighbridge_sla_8m_Lot037"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_038",
            "perishable_fastlane_horecakitchensupply",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "HighOilGroundnut_IntakeSlotQueue",
            110,
            4,
            1.9,
            90.4,
            "IntakeSlotQueue_HorecaKitchenSupply_perishable_fastlane_Lot038"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_039",
            "overlap_cap_guard_mandispotauction",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "LeafyGreens_IntakeSlotQueue",
            163,
            5,
            2.05,
            85.9,
            "IntakeSlotQueue_MandiSpotAuction_overlap_cap_guard_Lot039"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_040",
            "peak_token_sms_pulpprocessingdiv",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "BasmatiPaddy_IntakeSlotQueue",
            226,
            1,
            1.0,
            81.4,
            "IntakeSlotQueue_PulpProcessingDiv_peak_token_sms_Lot040"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_041",
            "tractor_dock_turn_villagecollection",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "ExoticBerries_IntakeSlotQueue",
            39,
            2,
            1.15,
            93.2,
            "IntakeSlotQueue_VillageCollection_tractor_dock_turn_Lot041"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_042",
            "weighbridge_sla_8m_hydrocoolingbay",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "TableGrapes_IntakeSlotQueue",
            57,
            3,
            1.3,
            97.0,
            "IntakeSlotQueue_HydroCoolingBay_weighbridge_sla_8m_Lot042"
        ));
        return rows;
    }

    private static List<IntakeSlotQueueControlSpec> loadColdTransitStageSpecs() {
        List<IntakeSlotQueueControlSpec> rows = new ArrayList<>(22);
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_043",
            "perishable_fastlane_pulpprocessingdiv",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            125,
            4,
            1.45,
            91.6,
            "IntakeSlotQueue_PulpProcessingDiv_perishable_fastlane_Lot043"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_044",
            "overlap_cap_guard_villagecollection",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            178,
            5,
            1.6,
            87.1,
            "IntakeSlotQueue_VillageCollection_overlap_cap_guard_Lot044"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_045",
            "peak_token_sms_hydrocoolingbay",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            241,
            1,
            1.75,
            82.6,
            "IntakeSlotQueue_HydroCoolingBay_peak_token_sms_Lot045"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_046",
            "tractor_dock_turn_controlledatmos",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            54,
            2,
            1.9,
            94.4,
            "IntakeSlotQueue_ControlledAtmos_tractor_dock_turn_Lot046"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_047",
            "weighbridge_sla_8m_citycrossdock",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            72,
            3,
            2.05,
            91.6,
            "IntakeSlotQueue_CityCrossDock_weighbridge_sla_8m_Lot047"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_048",
            "perishable_fastlane_kiranamorningdrop",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            100,
            4,
            1.0,
            95.4,
            "IntakeSlotQueue_KiranaMorningDrop_perishable_fastlane_Lot048"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_049",
            "overlap_cap_guard_directharvestbox",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            143,
            5,
            1.15,
            91.6,
            "IntakeSlotQueue_DirectHarvestBox_overlap_cap_guard_Lot049"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_050",
            "peak_token_sms_exportphytolane",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            196,
            1,
            1.3,
            87.1,
            "IntakeSlotQueue_ExportPhytoLane_peak_token_sms_Lot050"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_051",
            "tractor_dock_turn_foodbankrecovery",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            259,
            2,
            1.45,
            82.6,
            "IntakeSlotQueue_FoodBankRecovery_tractor_dock_turn_Lot051"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_052",
            "weighbridge_sla_8m_fpoaggregation",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            72,
            3,
            1.6,
            94.4,
            "IntakeSlotQueue_FpoAggregation_weighbridge_sla_8m_Lot052"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_053",
            "perishable_fastlane_packhouseline",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            90,
            4,
            1.75,
            91.6,
            "IntakeSlotQueue_PackhouseLine_perishable_fastlane_Lot053"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_054",
            "overlap_cap_guard_reefertrunkline",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            118,
            5,
            1.9,
            95.4,
            "IntakeSlotQueue_ReeferTrunkLine_overlap_cap_guard_Lot054"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_055",
            "peak_token_sms_hyperlocaldarkstore",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            161,
            1,
            2.05,
            91.6,
            "IntakeSlotQueue_HyperlocalDarkStore_peak_token_sms_Lot055"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_056",
            "tractor_dock_turn_horecakitchensupply",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            214,
            2,
            1.0,
            87.1,
            "IntakeSlotQueue_HorecaKitchenSupply_tractor_dock_turn_Lot056"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_057",
            "weighbridge_sla_8m_mandispotauction",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            220,
            3,
            1.15,
            82.6,
            "IntakeSlotQueue_MandiSpotAuction_weighbridge_sla_8m_Lot057"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_058",
            "perishable_fastlane_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            33,
            4,
            1.3,
            94.4,
            "IntakeSlotQueue_PulpProcessingDiv_perishable_fastlane_Lot058"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_059",
            "overlap_cap_guard_villagecollection",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            51,
            5,
            1.45,
            91.6,
            "IntakeSlotQueue_VillageCollection_overlap_cap_guard_Lot059"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_060",
            "peak_token_sms_hydrocoolingbay",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            79,
            1,
            1.6,
            95.4,
            "IntakeSlotQueue_HydroCoolingBay_peak_token_sms_Lot060"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_061",
            "tractor_dock_turn_controlledatmos",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            122,
            2,
            1.75,
            91.6,
            "IntakeSlotQueue_ControlledAtmos_tractor_dock_turn_Lot061"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_062",
            "weighbridge_sla_8m_citycrossdock",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            175,
            3,
            1.9,
            87.1,
            "IntakeSlotQueue_CityCrossDock_weighbridge_sla_8m_Lot062"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_063",
            "perishable_fastlane_kiranamorningdrop",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            238,
            4,
            2.05,
            82.6,
            "IntakeSlotQueue_KiranaMorningDrop_perishable_fastlane_Lot063"
        ));
        return rows;
    }

    private static List<IntakeSlotQueueControlSpec> loadDarkStoreStageSpecs() {
        List<IntakeSlotQueueControlSpec> rows = new ArrayList<>(22);
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_064",
            "overlap_cap_guard_controlledatmos",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "BasmatiPaddy_IntakeSlotQueue",
            66,
            5,
            1.0,
            92.8,
            "IntakeSlotQueue_ControlledAtmos_overlap_cap_guard_Lot064"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_065",
            "peak_token_sms_citycrossdock",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "ExoticBerries_IntakeSlotQueue",
            94,
            1,
            1.15,
            89.4,
            "IntakeSlotQueue_CityCrossDock_peak_token_sms_Lot065"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_066",
            "tractor_dock_turn_kiranamorningdrop",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "TableGrapes_IntakeSlotQueue",
            137,
            2,
            1.3,
            92.8,
            "IntakeSlotQueue_KiranaMorningDrop_tractor_dock_turn_Lot066"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_067",
            "weighbridge_sla_8m_directharvestbox",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "HighOilGroundnut_IntakeSlotQueue",
            190,
            3,
            1.45,
            88.3,
            "IntakeSlotQueue_DirectHarvestBox_weighbridge_sla_8m_Lot067"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_068",
            "perishable_fastlane_exportphytolane",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "LeafyGreens_IntakeSlotQueue",
            253,
            4,
            1.6,
            83.8,
            "IntakeSlotQueue_ExportPhytoLane_perishable_fastlane_Lot068"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_069",
            "overlap_cap_guard_foodbankrecovery",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "BasmatiPaddy_IntakeSlotQueue",
            66,
            5,
            1.75,
            95.6,
            "IntakeSlotQueue_FoodBankRecovery_overlap_cap_guard_Lot069"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_070",
            "peak_token_sms_fpoaggregation",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "ExoticBerries_IntakeSlotQueue",
            84,
            1,
            1.9,
            92.8,
            "IntakeSlotQueue_FpoAggregation_peak_token_sms_Lot070"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_071",
            "tractor_dock_turn_packhouseline",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "TableGrapes_IntakeSlotQueue",
            112,
            2,
            2.05,
            89.4,
            "IntakeSlotQueue_PackhouseLine_tractor_dock_turn_Lot071"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_072",
            "weighbridge_sla_8m_reefertrunkline",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "HighOilGroundnut_IntakeSlotQueue",
            155,
            3,
            1.0,
            92.8,
            "IntakeSlotQueue_ReeferTrunkLine_weighbridge_sla_8m_Lot072"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_073",
            "perishable_fastlane_hyperlocaldarkstore",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "LeafyGreens_IntakeSlotQueue",
            208,
            4,
            1.15,
            88.3,
            "IntakeSlotQueue_HyperlocalDarkStore_perishable_fastlane_Lot073"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_074",
            "overlap_cap_guard_horecakitchensupply",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "BasmatiPaddy_IntakeSlotQueue",
            271,
            5,
            1.3,
            83.8,
            "IntakeSlotQueue_HorecaKitchenSupply_overlap_cap_guard_Lot074"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_075",
            "peak_token_sms_mandispotauction",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "ExoticBerries_IntakeSlotQueue",
            84,
            1,
            1.45,
            95.6,
            "IntakeSlotQueue_MandiSpotAuction_peak_token_sms_Lot075"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_076",
            "tractor_dock_turn_pulpprocessingdiv",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "TableGrapes_IntakeSlotQueue",
            45,
            2,
            1.6,
            92.8,
            "IntakeSlotQueue_PulpProcessingDiv_tractor_dock_turn_Lot076"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_077",
            "weighbridge_sla_8m_villagecollection",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "HighOilGroundnut_IntakeSlotQueue",
            73,
            3,
            1.75,
            89.4,
            "IntakeSlotQueue_VillageCollection_weighbridge_sla_8m_Lot077"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_078",
            "perishable_fastlane_hydrocoolingbay",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "LeafyGreens_IntakeSlotQueue",
            116,
            4,
            1.9,
            92.8,
            "IntakeSlotQueue_HydroCoolingBay_perishable_fastlane_Lot078"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_079",
            "overlap_cap_guard_controlledatmos",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "BasmatiPaddy_IntakeSlotQueue",
            169,
            5,
            2.05,
            88.3,
            "IntakeSlotQueue_ControlledAtmos_overlap_cap_guard_Lot079"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_080",
            "peak_token_sms_citycrossdock",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "ExoticBerries_IntakeSlotQueue",
            232,
            1,
            1.0,
            83.8,
            "IntakeSlotQueue_CityCrossDock_peak_token_sms_Lot080"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_081",
            "tractor_dock_turn_kiranamorningdrop",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "TableGrapes_IntakeSlotQueue",
            45,
            2,
            1.15,
            95.6,
            "IntakeSlotQueue_KiranaMorningDrop_tractor_dock_turn_Lot081"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_082",
            "weighbridge_sla_8m_directharvestbox",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "HighOilGroundnut_IntakeSlotQueue",
            63,
            3,
            1.3,
            92.8,
            "IntakeSlotQueue_DirectHarvestBox_weighbridge_sla_8m_Lot082"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_083",
            "perishable_fastlane_exportphytolane",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "LeafyGreens_IntakeSlotQueue",
            91,
            4,
            1.45,
            89.4,
            "IntakeSlotQueue_ExportPhytoLane_perishable_fastlane_Lot083"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_084",
            "overlap_cap_guard_foodbankrecovery",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "BasmatiPaddy_IntakeSlotQueue",
            134,
            5,
            1.6,
            92.8,
            "IntakeSlotQueue_FoodBankRecovery_overlap_cap_guard_Lot084"
        ));
        return rows;
    }

    private static List<IntakeSlotQueueControlSpec> loadSettlementStageSpecs() {
        List<IntakeSlotQueueControlSpec> rows = new ArrayList<>(22);
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_085",
            "peak_token_sms_directharvestbox",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            247,
            1,
            1.75,
            85.0,
            "IntakeSlotQueue_DirectHarvestBox_peak_token_sms_Lot085"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_086",
            "tractor_dock_turn_exportphytolane",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            60,
            2,
            1.9,
            96.8,
            "IntakeSlotQueue_ExportPhytoLane_tractor_dock_turn_Lot086"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_087",
            "weighbridge_sla_8m_foodbankrecovery",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            78,
            3,
            2.05,
            94.0,
            "IntakeSlotQueue_FoodBankRecovery_weighbridge_sla_8m_Lot087"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_088",
            "perishable_fastlane_fpoaggregation",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            106,
            4,
            1.0,
            90.6,
            "IntakeSlotQueue_FpoAggregation_perishable_fastlane_Lot088"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_089",
            "overlap_cap_guard_packhouseline",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            149,
            5,
            1.15,
            86.8,
            "IntakeSlotQueue_PackhouseLine_overlap_cap_guard_Lot089"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_090",
            "peak_token_sms_reefertrunkline",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            202,
            1,
            1.3,
            89.5,
            "IntakeSlotQueue_ReeferTrunkLine_peak_token_sms_Lot090"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_091",
            "tractor_dock_turn_hyperlocaldarkstore",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            265,
            2,
            1.45,
            85.0,
            "IntakeSlotQueue_HyperlocalDarkStore_tractor_dock_turn_Lot091"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_092",
            "weighbridge_sla_8m_horecakitchensupply",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            78,
            3,
            1.6,
            96.8,
            "IntakeSlotQueue_HorecaKitchenSupply_weighbridge_sla_8m_Lot092"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_093",
            "perishable_fastlane_mandispotauction",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            96,
            4,
            1.75,
            94.0,
            "IntakeSlotQueue_MandiSpotAuction_perishable_fastlane_Lot093"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_094",
            "overlap_cap_guard_pulpprocessingdiv",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            124,
            5,
            1.9,
            90.6,
            "IntakeSlotQueue_PulpProcessingDiv_overlap_cap_guard_Lot094"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_095",
            "peak_token_sms_villagecollection",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            110,
            1,
            2.05,
            86.8,
            "IntakeSlotQueue_VillageCollection_peak_token_sms_Lot095"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_096",
            "tractor_dock_turn_hydrocoolingbay",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            163,
            2,
            1.0,
            89.5,
            "IntakeSlotQueue_HydroCoolingBay_tractor_dock_turn_Lot096"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_097",
            "weighbridge_sla_8m_controlledatmos",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            226,
            3,
            1.15,
            85.0,
            "IntakeSlotQueue_ControlledAtmos_weighbridge_sla_8m_Lot097"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_098",
            "perishable_fastlane_citycrossdock",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            39,
            4,
            1.3,
            96.8,
            "IntakeSlotQueue_CityCrossDock_perishable_fastlane_Lot098"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_099",
            "overlap_cap_guard_kiranamorningdrop",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            57,
            5,
            1.45,
            94.0,
            "IntakeSlotQueue_KiranaMorningDrop_overlap_cap_guard_Lot099"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_100",
            "peak_token_sms_directharvestbox",
            "UPI_T1_SETTLE_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            85,
            1,
            1.6,
            90.6,
            "IntakeSlotQueue_DirectHarvestBox_peak_token_sms_Lot100"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_tractor_dock_turn_101",
            "tractor_dock_turn_exportphytolane",
            "IOT_LORA_POLL_INTAKESLOTQUEUE",
            "SpiceCardamom_IntakeSlotQueue",
            128,
            2,
            1.75,
            86.8,
            "IntakeSlotQueue_ExportPhytoLane_tractor_dock_turn_Lot101"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_weighbridge_sla_8m_102",
            "weighbridge_sla_8m_foodbankrecovery",
            "VRP_MILK_RUN_INTAKESLOTQUEUE",
            "CitrusOrchards_IntakeSlotQueue",
            181,
            3,
            1.9,
            89.5,
            "IntakeSlotQueue_FoodBankRecovery_weighbridge_sla_8m_Lot102"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_perishable_fastlane_103",
            "perishable_fastlane_fpoaggregation",
            "COA_MRL_ASSAY_INTAKESLOTQUEUE",
            "A2DairyColdChain_IntakeSlotQueue",
            244,
            4,
            2.05,
            85.0,
            "IntakeSlotQueue_FpoAggregation_perishable_fastlane_Lot103"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_overlap_cap_guard_104",
            "overlap_cap_guard_packhouseline",
            "COLD_CHAIN_2_4C_INTAKESLOTQUEUE",
            "SolanaceousVeg_IntakeSlotQueue",
            57,
            5,
            1.0,
            96.8,
            "IntakeSlotQueue_PackhouseLine_overlap_cap_guard_Lot104"
        ));
        rows.add(new IntakeSlotQueueControlSpec(
            "ac_intake_slot_queue_peak_token_sms_105",
            "peak_token_sms_reefertrunkline",
            "FEFO_LOT_LOCK_INTAKESLOTQUEUE",
            "DurumWheat_IntakeSlotQueue",
            75,
            1,
            1.15,
            94.0,
            "IntakeSlotQueue_ReeferTrunkLine_peak_token_sms_Lot105"
        ));
        return rows;
    }

    public double computeIntakeSlotQueueTractorDockTurnYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for IntakeSlotQueue.tractor_dock_turn");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeIntakeSlotQueueWeighbridgeSla8mYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for IntakeSlotQueue.weighbridge_sla_8m");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeIntakeSlotQueuePerishableFastlaneYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for IntakeSlotQueue.perishable_fastlane");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeIntakeSlotQueueOverlapCapGuardYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for IntakeSlotQueue.overlap_cap_guard");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeIntakeSlotQueuePeakTokenSmsYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for IntakeSlotQueue.peak_token_sms");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
