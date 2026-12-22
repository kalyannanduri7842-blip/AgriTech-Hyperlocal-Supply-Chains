package com.agriconnect.supplychain.growersettlement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DisputeWeightEscrowChainEngine {

    public record DisputeWeightEscrowControlSpec(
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

    public record DisputeWeightEscrowComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<DisputeWeightEscrowControlSpec> exceptionsFound
    ) {}

    private final Map<String, DisputeWeightEscrowControlSpec> specLedger = new LinkedHashMap<>();

    public DisputeWeightEscrowChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<DisputeWeightEscrowControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public DisputeWeightEscrowComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<DisputeWeightEscrowControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new DisputeWeightEscrowComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<DisputeWeightEscrowControlSpec> loadHarvestStageSpecs() {
        List<DisputeWeightEscrowControlSpec> rows = new ArrayList<>(22);
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_001",
            "shrink_over_thresh_fpoaggregation",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            48,
            2,
            1.15,
            96.4,
            "DisputeWeightEscrow_FpoAggregation_shrink_over_thresh_Lot001"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_002",
            "moisture_retest_arb_packhouseline",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            76,
            3,
            1.3,
            93.0,
            "DisputeWeightEscrow_PackhouseLine_moisture_retest_arb_Lot002"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_003",
            "evidence_photo_cmp_reefertrunkline",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            119,
            4,
            1.45,
            89.2,
            "DisputeWeightEscrow_ReeferTrunkLine_evidence_photo_cmp_Lot003"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_004",
            "split_loss_verdict_hyperlocaldarkstore",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            172,
            5,
            1.6,
            84.7,
            "DisputeWeightEscrow_HyperlocalDarkStore_split_loss_verdict_Lot004"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_005",
            "release_48h_ttl_horecakitchensupply",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            235,
            1,
            1.75,
            80.2,
            "DisputeWeightEscrow_HorecaKitchenSupply_release_48h_ttl_Lot005"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_006",
            "shrink_over_thresh_mandispotauction",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            48,
            2,
            1.9,
            97.0,
            "DisputeWeightEscrow_MandiSpotAuction_shrink_over_thresh_Lot006"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_007",
            "moisture_retest_arb_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            66,
            3,
            2.05,
            96.4,
            "DisputeWeightEscrow_PulpProcessingDiv_moisture_retest_arb_Lot007"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_008",
            "evidence_photo_cmp_villagecollection",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            94,
            4,
            1.0,
            93.0,
            "DisputeWeightEscrow_VillageCollection_evidence_photo_cmp_Lot008"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_009",
            "split_loss_verdict_hydrocoolingbay",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            137,
            5,
            1.15,
            89.2,
            "DisputeWeightEscrow_HydroCoolingBay_split_loss_verdict_Lot009"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_010",
            "release_48h_ttl_controlledatmos",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            190,
            1,
            1.3,
            84.7,
            "DisputeWeightEscrow_ControlledAtmos_release_48h_ttl_Lot010"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_011",
            "shrink_over_thresh_citycrossdock",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            253,
            2,
            1.45,
            80.2,
            "DisputeWeightEscrow_CityCrossDock_shrink_over_thresh_Lot011"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_012",
            "moisture_retest_arb_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            66,
            3,
            1.6,
            97.0,
            "DisputeWeightEscrow_KiranaMorningDrop_moisture_retest_arb_Lot012"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_013",
            "evidence_photo_cmp_directharvestbox",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            84,
            4,
            1.75,
            96.4,
            "DisputeWeightEscrow_DirectHarvestBox_evidence_photo_cmp_Lot013"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_014",
            "split_loss_verdict_exportphytolane",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            112,
            5,
            1.9,
            93.0,
            "DisputeWeightEscrow_ExportPhytoLane_split_loss_verdict_Lot014"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_015",
            "release_48h_ttl_foodbankrecovery",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            155,
            1,
            2.05,
            89.2,
            "DisputeWeightEscrow_FoodBankRecovery_release_48h_ttl_Lot015"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_016",
            "shrink_over_thresh_fpoaggregation",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            208,
            2,
            1.0,
            84.7,
            "DisputeWeightEscrow_FpoAggregation_shrink_over_thresh_Lot016"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_017",
            "moisture_retest_arb_packhouseline",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            271,
            3,
            1.15,
            80.2,
            "DisputeWeightEscrow_PackhouseLine_moisture_retest_arb_Lot017"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_018",
            "evidence_photo_cmp_reefertrunkline",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            84,
            4,
            1.3,
            97.0,
            "DisputeWeightEscrow_ReeferTrunkLine_evidence_photo_cmp_Lot018"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_019",
            "split_loss_verdict_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            45,
            5,
            1.45,
            96.4,
            "DisputeWeightEscrow_HyperlocalDarkStore_split_loss_verdict_Lot019"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_020",
            "release_48h_ttl_horecakitchensupply",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            73,
            1,
            1.6,
            93.0,
            "DisputeWeightEscrow_HorecaKitchenSupply_release_48h_ttl_Lot020"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_021",
            "shrink_over_thresh_mandispotauction",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            116,
            2,
            1.75,
            89.2,
            "DisputeWeightEscrow_MandiSpotAuction_shrink_over_thresh_Lot021"
        ));
        return rows;
    }

    private static List<DisputeWeightEscrowControlSpec> loadSortingStageSpecs() {
        List<DisputeWeightEscrowControlSpec> rows = new ArrayList<>(22);
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_022",
            "moisture_retest_arb_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "TableGrapes_DisputeWeightEscrow",
            229,
            3,
            1.9,
            81.4,
            "DisputeWeightEscrow_HyperlocalDarkStore_moisture_retest_arb_Lot022"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_023",
            "evidence_photo_cmp_horecakitchensupply",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "HighOilGroundnut_DisputeWeightEscrow",
            42,
            4,
            2.05,
            93.2,
            "DisputeWeightEscrow_HorecaKitchenSupply_evidence_photo_cmp_Lot023"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_024",
            "split_loss_verdict_mandispotauction",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "LeafyGreens_DisputeWeightEscrow",
            60,
            5,
            1.0,
            97.0,
            "DisputeWeightEscrow_MandiSpotAuction_split_loss_verdict_Lot024"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_025",
            "release_48h_ttl_pulpprocessingdiv",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "BasmatiPaddy_DisputeWeightEscrow",
            88,
            1,
            1.15,
            94.2,
            "DisputeWeightEscrow_PulpProcessingDiv_release_48h_ttl_Lot025"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_026",
            "shrink_over_thresh_villagecollection",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "ExoticBerries_DisputeWeightEscrow",
            131,
            2,
            1.3,
            90.4,
            "DisputeWeightEscrow_VillageCollection_shrink_over_thresh_Lot026"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_027",
            "moisture_retest_arb_hydrocoolingbay",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "TableGrapes_DisputeWeightEscrow",
            184,
            3,
            1.45,
            85.9,
            "DisputeWeightEscrow_HydroCoolingBay_moisture_retest_arb_Lot027"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_028",
            "evidence_photo_cmp_controlledatmos",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "HighOilGroundnut_DisputeWeightEscrow",
            247,
            4,
            1.6,
            81.4,
            "DisputeWeightEscrow_ControlledAtmos_evidence_photo_cmp_Lot028"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_029",
            "split_loss_verdict_citycrossdock",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "LeafyGreens_DisputeWeightEscrow",
            60,
            5,
            1.75,
            93.2,
            "DisputeWeightEscrow_CityCrossDock_split_loss_verdict_Lot029"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_030",
            "release_48h_ttl_kiranamorningdrop",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "BasmatiPaddy_DisputeWeightEscrow",
            78,
            1,
            1.9,
            97.0,
            "DisputeWeightEscrow_KiranaMorningDrop_release_48h_ttl_Lot030"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_031",
            "shrink_over_thresh_directharvestbox",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "ExoticBerries_DisputeWeightEscrow",
            106,
            2,
            2.05,
            94.2,
            "DisputeWeightEscrow_DirectHarvestBox_shrink_over_thresh_Lot031"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_032",
            "moisture_retest_arb_exportphytolane",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "TableGrapes_DisputeWeightEscrow",
            149,
            3,
            1.0,
            90.4,
            "DisputeWeightEscrow_ExportPhytoLane_moisture_retest_arb_Lot032"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_033",
            "evidence_photo_cmp_foodbankrecovery",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "HighOilGroundnut_DisputeWeightEscrow",
            202,
            4,
            1.15,
            85.9,
            "DisputeWeightEscrow_FoodBankRecovery_evidence_photo_cmp_Lot033"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_034",
            "split_loss_verdict_fpoaggregation",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "LeafyGreens_DisputeWeightEscrow",
            265,
            5,
            1.3,
            81.4,
            "DisputeWeightEscrow_FpoAggregation_split_loss_verdict_Lot034"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_035",
            "release_48h_ttl_packhouseline",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "BasmatiPaddy_DisputeWeightEscrow",
            78,
            1,
            1.45,
            93.2,
            "DisputeWeightEscrow_PackhouseLine_release_48h_ttl_Lot035"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_036",
            "shrink_over_thresh_reefertrunkline",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "ExoticBerries_DisputeWeightEscrow",
            96,
            2,
            1.6,
            97.0,
            "DisputeWeightEscrow_ReeferTrunkLine_shrink_over_thresh_Lot036"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_037",
            "moisture_retest_arb_hyperlocaldarkstore",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "TableGrapes_DisputeWeightEscrow",
            124,
            3,
            1.75,
            94.2,
            "DisputeWeightEscrow_HyperlocalDarkStore_moisture_retest_arb_Lot037"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_038",
            "evidence_photo_cmp_horecakitchensupply",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "HighOilGroundnut_DisputeWeightEscrow",
            110,
            4,
            1.9,
            90.4,
            "DisputeWeightEscrow_HorecaKitchenSupply_evidence_photo_cmp_Lot038"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_039",
            "split_loss_verdict_mandispotauction",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "LeafyGreens_DisputeWeightEscrow",
            163,
            5,
            2.05,
            85.9,
            "DisputeWeightEscrow_MandiSpotAuction_split_loss_verdict_Lot039"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_040",
            "release_48h_ttl_pulpprocessingdiv",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "BasmatiPaddy_DisputeWeightEscrow",
            226,
            1,
            1.0,
            81.4,
            "DisputeWeightEscrow_PulpProcessingDiv_release_48h_ttl_Lot040"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_041",
            "shrink_over_thresh_villagecollection",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "ExoticBerries_DisputeWeightEscrow",
            39,
            2,
            1.15,
            93.2,
            "DisputeWeightEscrow_VillageCollection_shrink_over_thresh_Lot041"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_042",
            "moisture_retest_arb_hydrocoolingbay",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "TableGrapes_DisputeWeightEscrow",
            57,
            3,
            1.3,
            97.0,
            "DisputeWeightEscrow_HydroCoolingBay_moisture_retest_arb_Lot042"
        ));
        return rows;
    }

    private static List<DisputeWeightEscrowControlSpec> loadColdTransitStageSpecs() {
        List<DisputeWeightEscrowControlSpec> rows = new ArrayList<>(22);
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_043",
            "evidence_photo_cmp_pulpprocessingdiv",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            125,
            4,
            1.45,
            91.6,
            "DisputeWeightEscrow_PulpProcessingDiv_evidence_photo_cmp_Lot043"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_044",
            "split_loss_verdict_villagecollection",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            178,
            5,
            1.6,
            87.1,
            "DisputeWeightEscrow_VillageCollection_split_loss_verdict_Lot044"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_045",
            "release_48h_ttl_hydrocoolingbay",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            241,
            1,
            1.75,
            82.6,
            "DisputeWeightEscrow_HydroCoolingBay_release_48h_ttl_Lot045"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_046",
            "shrink_over_thresh_controlledatmos",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            54,
            2,
            1.9,
            94.4,
            "DisputeWeightEscrow_ControlledAtmos_shrink_over_thresh_Lot046"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_047",
            "moisture_retest_arb_citycrossdock",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            72,
            3,
            2.05,
            91.6,
            "DisputeWeightEscrow_CityCrossDock_moisture_retest_arb_Lot047"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_048",
            "evidence_photo_cmp_kiranamorningdrop",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            100,
            4,
            1.0,
            95.4,
            "DisputeWeightEscrow_KiranaMorningDrop_evidence_photo_cmp_Lot048"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_049",
            "split_loss_verdict_directharvestbox",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            143,
            5,
            1.15,
            91.6,
            "DisputeWeightEscrow_DirectHarvestBox_split_loss_verdict_Lot049"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_050",
            "release_48h_ttl_exportphytolane",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            196,
            1,
            1.3,
            87.1,
            "DisputeWeightEscrow_ExportPhytoLane_release_48h_ttl_Lot050"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_051",
            "shrink_over_thresh_foodbankrecovery",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            259,
            2,
            1.45,
            82.6,
            "DisputeWeightEscrow_FoodBankRecovery_shrink_over_thresh_Lot051"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_052",
            "moisture_retest_arb_fpoaggregation",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            72,
            3,
            1.6,
            94.4,
            "DisputeWeightEscrow_FpoAggregation_moisture_retest_arb_Lot052"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_053",
            "evidence_photo_cmp_packhouseline",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            90,
            4,
            1.75,
            91.6,
            "DisputeWeightEscrow_PackhouseLine_evidence_photo_cmp_Lot053"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_054",
            "split_loss_verdict_reefertrunkline",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            118,
            5,
            1.9,
            95.4,
            "DisputeWeightEscrow_ReeferTrunkLine_split_loss_verdict_Lot054"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_055",
            "release_48h_ttl_hyperlocaldarkstore",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            161,
            1,
            2.05,
            91.6,
            "DisputeWeightEscrow_HyperlocalDarkStore_release_48h_ttl_Lot055"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_056",
            "shrink_over_thresh_horecakitchensupply",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            214,
            2,
            1.0,
            87.1,
            "DisputeWeightEscrow_HorecaKitchenSupply_shrink_over_thresh_Lot056"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_057",
            "moisture_retest_arb_mandispotauction",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            220,
            3,
            1.15,
            82.6,
            "DisputeWeightEscrow_MandiSpotAuction_moisture_retest_arb_Lot057"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_058",
            "evidence_photo_cmp_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            33,
            4,
            1.3,
            94.4,
            "DisputeWeightEscrow_PulpProcessingDiv_evidence_photo_cmp_Lot058"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_059",
            "split_loss_verdict_villagecollection",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            51,
            5,
            1.45,
            91.6,
            "DisputeWeightEscrow_VillageCollection_split_loss_verdict_Lot059"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_060",
            "release_48h_ttl_hydrocoolingbay",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            79,
            1,
            1.6,
            95.4,
            "DisputeWeightEscrow_HydroCoolingBay_release_48h_ttl_Lot060"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_061",
            "shrink_over_thresh_controlledatmos",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            122,
            2,
            1.75,
            91.6,
            "DisputeWeightEscrow_ControlledAtmos_shrink_over_thresh_Lot061"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_062",
            "moisture_retest_arb_citycrossdock",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            175,
            3,
            1.9,
            87.1,
            "DisputeWeightEscrow_CityCrossDock_moisture_retest_arb_Lot062"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_063",
            "evidence_photo_cmp_kiranamorningdrop",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            238,
            4,
            2.05,
            82.6,
            "DisputeWeightEscrow_KiranaMorningDrop_evidence_photo_cmp_Lot063"
        ));
        return rows;
    }

    private static List<DisputeWeightEscrowControlSpec> loadDarkStoreStageSpecs() {
        List<DisputeWeightEscrowControlSpec> rows = new ArrayList<>(22);
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_064",
            "split_loss_verdict_controlledatmos",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "BasmatiPaddy_DisputeWeightEscrow",
            66,
            5,
            1.0,
            92.8,
            "DisputeWeightEscrow_ControlledAtmos_split_loss_verdict_Lot064"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_065",
            "release_48h_ttl_citycrossdock",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "ExoticBerries_DisputeWeightEscrow",
            94,
            1,
            1.15,
            89.4,
            "DisputeWeightEscrow_CityCrossDock_release_48h_ttl_Lot065"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_066",
            "shrink_over_thresh_kiranamorningdrop",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "TableGrapes_DisputeWeightEscrow",
            137,
            2,
            1.3,
            92.8,
            "DisputeWeightEscrow_KiranaMorningDrop_shrink_over_thresh_Lot066"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_067",
            "moisture_retest_arb_directharvestbox",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "HighOilGroundnut_DisputeWeightEscrow",
            190,
            3,
            1.45,
            88.3,
            "DisputeWeightEscrow_DirectHarvestBox_moisture_retest_arb_Lot067"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_068",
            "evidence_photo_cmp_exportphytolane",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "LeafyGreens_DisputeWeightEscrow",
            253,
            4,
            1.6,
            83.8,
            "DisputeWeightEscrow_ExportPhytoLane_evidence_photo_cmp_Lot068"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_069",
            "split_loss_verdict_foodbankrecovery",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "BasmatiPaddy_DisputeWeightEscrow",
            66,
            5,
            1.75,
            95.6,
            "DisputeWeightEscrow_FoodBankRecovery_split_loss_verdict_Lot069"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_070",
            "release_48h_ttl_fpoaggregation",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "ExoticBerries_DisputeWeightEscrow",
            84,
            1,
            1.9,
            92.8,
            "DisputeWeightEscrow_FpoAggregation_release_48h_ttl_Lot070"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_071",
            "shrink_over_thresh_packhouseline",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "TableGrapes_DisputeWeightEscrow",
            112,
            2,
            2.05,
            89.4,
            "DisputeWeightEscrow_PackhouseLine_shrink_over_thresh_Lot071"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_072",
            "moisture_retest_arb_reefertrunkline",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "HighOilGroundnut_DisputeWeightEscrow",
            155,
            3,
            1.0,
            92.8,
            "DisputeWeightEscrow_ReeferTrunkLine_moisture_retest_arb_Lot072"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_073",
            "evidence_photo_cmp_hyperlocaldarkstore",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "LeafyGreens_DisputeWeightEscrow",
            208,
            4,
            1.15,
            88.3,
            "DisputeWeightEscrow_HyperlocalDarkStore_evidence_photo_cmp_Lot073"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_074",
            "split_loss_verdict_horecakitchensupply",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "BasmatiPaddy_DisputeWeightEscrow",
            271,
            5,
            1.3,
            83.8,
            "DisputeWeightEscrow_HorecaKitchenSupply_split_loss_verdict_Lot074"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_075",
            "release_48h_ttl_mandispotauction",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "ExoticBerries_DisputeWeightEscrow",
            84,
            1,
            1.45,
            95.6,
            "DisputeWeightEscrow_MandiSpotAuction_release_48h_ttl_Lot075"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_076",
            "shrink_over_thresh_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "TableGrapes_DisputeWeightEscrow",
            45,
            2,
            1.6,
            92.8,
            "DisputeWeightEscrow_PulpProcessingDiv_shrink_over_thresh_Lot076"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_077",
            "moisture_retest_arb_villagecollection",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "HighOilGroundnut_DisputeWeightEscrow",
            73,
            3,
            1.75,
            89.4,
            "DisputeWeightEscrow_VillageCollection_moisture_retest_arb_Lot077"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_078",
            "evidence_photo_cmp_hydrocoolingbay",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "LeafyGreens_DisputeWeightEscrow",
            116,
            4,
            1.9,
            92.8,
            "DisputeWeightEscrow_HydroCoolingBay_evidence_photo_cmp_Lot078"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_079",
            "split_loss_verdict_controlledatmos",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "BasmatiPaddy_DisputeWeightEscrow",
            169,
            5,
            2.05,
            88.3,
            "DisputeWeightEscrow_ControlledAtmos_split_loss_verdict_Lot079"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_080",
            "release_48h_ttl_citycrossdock",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "ExoticBerries_DisputeWeightEscrow",
            232,
            1,
            1.0,
            83.8,
            "DisputeWeightEscrow_CityCrossDock_release_48h_ttl_Lot080"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_081",
            "shrink_over_thresh_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "TableGrapes_DisputeWeightEscrow",
            45,
            2,
            1.15,
            95.6,
            "DisputeWeightEscrow_KiranaMorningDrop_shrink_over_thresh_Lot081"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_082",
            "moisture_retest_arb_directharvestbox",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "HighOilGroundnut_DisputeWeightEscrow",
            63,
            3,
            1.3,
            92.8,
            "DisputeWeightEscrow_DirectHarvestBox_moisture_retest_arb_Lot082"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_083",
            "evidence_photo_cmp_exportphytolane",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "LeafyGreens_DisputeWeightEscrow",
            91,
            4,
            1.45,
            89.4,
            "DisputeWeightEscrow_ExportPhytoLane_evidence_photo_cmp_Lot083"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_084",
            "split_loss_verdict_foodbankrecovery",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "BasmatiPaddy_DisputeWeightEscrow",
            134,
            5,
            1.6,
            92.8,
            "DisputeWeightEscrow_FoodBankRecovery_split_loss_verdict_Lot084"
        ));
        return rows;
    }

    private static List<DisputeWeightEscrowControlSpec> loadSettlementStageSpecs() {
        List<DisputeWeightEscrowControlSpec> rows = new ArrayList<>(22);
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_085",
            "release_48h_ttl_directharvestbox",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            247,
            1,
            1.75,
            85.0,
            "DisputeWeightEscrow_DirectHarvestBox_release_48h_ttl_Lot085"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_086",
            "shrink_over_thresh_exportphytolane",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            60,
            2,
            1.9,
            96.8,
            "DisputeWeightEscrow_ExportPhytoLane_shrink_over_thresh_Lot086"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_087",
            "moisture_retest_arb_foodbankrecovery",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            78,
            3,
            2.05,
            94.0,
            "DisputeWeightEscrow_FoodBankRecovery_moisture_retest_arb_Lot087"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_088",
            "evidence_photo_cmp_fpoaggregation",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            106,
            4,
            1.0,
            90.6,
            "DisputeWeightEscrow_FpoAggregation_evidence_photo_cmp_Lot088"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_089",
            "split_loss_verdict_packhouseline",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            149,
            5,
            1.15,
            86.8,
            "DisputeWeightEscrow_PackhouseLine_split_loss_verdict_Lot089"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_090",
            "release_48h_ttl_reefertrunkline",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            202,
            1,
            1.3,
            89.5,
            "DisputeWeightEscrow_ReeferTrunkLine_release_48h_ttl_Lot090"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_091",
            "shrink_over_thresh_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            265,
            2,
            1.45,
            85.0,
            "DisputeWeightEscrow_HyperlocalDarkStore_shrink_over_thresh_Lot091"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_092",
            "moisture_retest_arb_horecakitchensupply",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            78,
            3,
            1.6,
            96.8,
            "DisputeWeightEscrow_HorecaKitchenSupply_moisture_retest_arb_Lot092"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_093",
            "evidence_photo_cmp_mandispotauction",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            96,
            4,
            1.75,
            94.0,
            "DisputeWeightEscrow_MandiSpotAuction_evidence_photo_cmp_Lot093"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_094",
            "split_loss_verdict_pulpprocessingdiv",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            124,
            5,
            1.9,
            90.6,
            "DisputeWeightEscrow_PulpProcessingDiv_split_loss_verdict_Lot094"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_095",
            "release_48h_ttl_villagecollection",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            110,
            1,
            2.05,
            86.8,
            "DisputeWeightEscrow_VillageCollection_release_48h_ttl_Lot095"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_096",
            "shrink_over_thresh_hydrocoolingbay",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            163,
            2,
            1.0,
            89.5,
            "DisputeWeightEscrow_HydroCoolingBay_shrink_over_thresh_Lot096"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_097",
            "moisture_retest_arb_controlledatmos",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            226,
            3,
            1.15,
            85.0,
            "DisputeWeightEscrow_ControlledAtmos_moisture_retest_arb_Lot097"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_098",
            "evidence_photo_cmp_citycrossdock",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            39,
            4,
            1.3,
            96.8,
            "DisputeWeightEscrow_CityCrossDock_evidence_photo_cmp_Lot098"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_099",
            "split_loss_verdict_kiranamorningdrop",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            57,
            5,
            1.45,
            94.0,
            "DisputeWeightEscrow_KiranaMorningDrop_split_loss_verdict_Lot099"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_100",
            "release_48h_ttl_directharvestbox",
            "UPI_T1_SETTLE_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            85,
            1,
            1.6,
            90.6,
            "DisputeWeightEscrow_DirectHarvestBox_release_48h_ttl_Lot100"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_shrink_over_thresh_101",
            "shrink_over_thresh_exportphytolane",
            "IOT_LORA_POLL_DISPUTEWEIGHTESCROW",
            "SpiceCardamom_DisputeWeightEscrow",
            128,
            2,
            1.75,
            86.8,
            "DisputeWeightEscrow_ExportPhytoLane_shrink_over_thresh_Lot101"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_moisture_retest_arb_102",
            "moisture_retest_arb_foodbankrecovery",
            "VRP_MILK_RUN_DISPUTEWEIGHTESCROW",
            "CitrusOrchards_DisputeWeightEscrow",
            181,
            3,
            1.9,
            89.5,
            "DisputeWeightEscrow_FoodBankRecovery_moisture_retest_arb_Lot102"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_evidence_photo_cmp_103",
            "evidence_photo_cmp_fpoaggregation",
            "COA_MRL_ASSAY_DISPUTEWEIGHTESCROW",
            "A2DairyColdChain_DisputeWeightEscrow",
            244,
            4,
            2.05,
            85.0,
            "DisputeWeightEscrow_FpoAggregation_evidence_photo_cmp_Lot103"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_split_loss_verdict_104",
            "split_loss_verdict_packhouseline",
            "COLD_CHAIN_2_4C_DISPUTEWEIGHTESCROW",
            "SolanaceousVeg_DisputeWeightEscrow",
            57,
            5,
            1.0,
            96.8,
            "DisputeWeightEscrow_PackhouseLine_split_loss_verdict_Lot104"
        ));
        rows.add(new DisputeWeightEscrowControlSpec(
            "ac_dispute_weight_escrow_release_48h_ttl_105",
            "release_48h_ttl_reefertrunkline",
            "FEFO_LOT_LOCK_DISPUTEWEIGHTESCROW",
            "DurumWheat_DisputeWeightEscrow",
            75,
            1,
            1.15,
            94.0,
            "DisputeWeightEscrow_ReeferTrunkLine_release_48h_ttl_Lot105"
        ));
        return rows;
    }

    public double computeDisputeWeightEscrowShrinkOverThreshYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DisputeWeightEscrow.shrink_over_thresh");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDisputeWeightEscrowMoistureRetestArbYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DisputeWeightEscrow.moisture_retest_arb");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDisputeWeightEscrowEvidencePhotoCmpYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DisputeWeightEscrow.evidence_photo_cmp");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDisputeWeightEscrowSplitLossVerdictYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DisputeWeightEscrow.split_loss_verdict");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDisputeWeightEscrowRelease48hTtlYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DisputeWeightEscrow.release_48h_ttl");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
