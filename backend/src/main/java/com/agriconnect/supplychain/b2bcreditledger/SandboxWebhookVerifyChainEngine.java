package com.agriconnect.supplychain.b2bcreditledger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SandboxWebhookVerifyChainEngine {

    public record SandboxWebhookVerifyControlSpec(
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

    public record SandboxWebhookVerifyComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<SandboxWebhookVerifyControlSpec> exceptionsFound
    ) {}

    private final Map<String, SandboxWebhookVerifyControlSpec> specLedger = new LinkedHashMap<>();

    public SandboxWebhookVerifyChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<SandboxWebhookVerifyControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public SandboxWebhookVerifyComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<SandboxWebhookVerifyControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new SandboxWebhookVerifyComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<SandboxWebhookVerifyControlSpec> loadHarvestStageSpecs() {
        List<SandboxWebhookVerifyControlSpec> rows = new ArrayList<>(22);
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_001",
            "hmac_sha256_sig_fpoaggregation",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            48,
            2,
            1.15,
            96.4,
            "SandboxWebhookVerify_FpoAggregation_hmac_sha256_sig_Lot001"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_002",
            "replay_nonce_ttl_packhouseline",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            76,
            3,
            1.3,
            93.0,
            "SandboxWebhookVerify_PackhouseLine_replay_nonce_ttl_Lot002"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_003",
            "paise_exact_match_reefertrunkline",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            119,
            4,
            1.45,
            89.2,
            "SandboxWebhookVerify_ReeferTrunkLine_paise_exact_match_Lot003"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_004",
            "state_fsm_guard_hyperlocaldarkstore",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            172,
            5,
            1.6,
            84.7,
            "SandboxWebhookVerify_HyperlocalDarkStore_state_fsm_guard_Lot004"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_005",
            "dlq_recon_job_horecakitchensupply",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            235,
            1,
            1.75,
            80.2,
            "SandboxWebhookVerify_HorecaKitchenSupply_dlq_recon_job_Lot005"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_006",
            "hmac_sha256_sig_mandispotauction",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            48,
            2,
            1.9,
            97.0,
            "SandboxWebhookVerify_MandiSpotAuction_hmac_sha256_sig_Lot006"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_007",
            "replay_nonce_ttl_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            66,
            3,
            2.05,
            96.4,
            "SandboxWebhookVerify_PulpProcessingDiv_replay_nonce_ttl_Lot007"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_008",
            "paise_exact_match_villagecollection",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            94,
            4,
            1.0,
            93.0,
            "SandboxWebhookVerify_VillageCollection_paise_exact_match_Lot008"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_009",
            "state_fsm_guard_hydrocoolingbay",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            137,
            5,
            1.15,
            89.2,
            "SandboxWebhookVerify_HydroCoolingBay_state_fsm_guard_Lot009"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_010",
            "dlq_recon_job_controlledatmos",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            190,
            1,
            1.3,
            84.7,
            "SandboxWebhookVerify_ControlledAtmos_dlq_recon_job_Lot010"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_011",
            "hmac_sha256_sig_citycrossdock",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            253,
            2,
            1.45,
            80.2,
            "SandboxWebhookVerify_CityCrossDock_hmac_sha256_sig_Lot011"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_012",
            "replay_nonce_ttl_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            66,
            3,
            1.6,
            97.0,
            "SandboxWebhookVerify_KiranaMorningDrop_replay_nonce_ttl_Lot012"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_013",
            "paise_exact_match_directharvestbox",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            84,
            4,
            1.75,
            96.4,
            "SandboxWebhookVerify_DirectHarvestBox_paise_exact_match_Lot013"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_014",
            "state_fsm_guard_exportphytolane",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            112,
            5,
            1.9,
            93.0,
            "SandboxWebhookVerify_ExportPhytoLane_state_fsm_guard_Lot014"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_015",
            "dlq_recon_job_foodbankrecovery",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            155,
            1,
            2.05,
            89.2,
            "SandboxWebhookVerify_FoodBankRecovery_dlq_recon_job_Lot015"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_016",
            "hmac_sha256_sig_fpoaggregation",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            208,
            2,
            1.0,
            84.7,
            "SandboxWebhookVerify_FpoAggregation_hmac_sha256_sig_Lot016"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_017",
            "replay_nonce_ttl_packhouseline",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            271,
            3,
            1.15,
            80.2,
            "SandboxWebhookVerify_PackhouseLine_replay_nonce_ttl_Lot017"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_018",
            "paise_exact_match_reefertrunkline",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            84,
            4,
            1.3,
            97.0,
            "SandboxWebhookVerify_ReeferTrunkLine_paise_exact_match_Lot018"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_019",
            "state_fsm_guard_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            45,
            5,
            1.45,
            96.4,
            "SandboxWebhookVerify_HyperlocalDarkStore_state_fsm_guard_Lot019"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_020",
            "dlq_recon_job_horecakitchensupply",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            73,
            1,
            1.6,
            93.0,
            "SandboxWebhookVerify_HorecaKitchenSupply_dlq_recon_job_Lot020"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_021",
            "hmac_sha256_sig_mandispotauction",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            116,
            2,
            1.75,
            89.2,
            "SandboxWebhookVerify_MandiSpotAuction_hmac_sha256_sig_Lot021"
        ));
        return rows;
    }

    private static List<SandboxWebhookVerifyControlSpec> loadSortingStageSpecs() {
        List<SandboxWebhookVerifyControlSpec> rows = new ArrayList<>(22);
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_022",
            "replay_nonce_ttl_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "TableGrapes_SandboxWebhookVerify",
            229,
            3,
            1.9,
            81.4,
            "SandboxWebhookVerify_HyperlocalDarkStore_replay_nonce_ttl_Lot022"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_023",
            "paise_exact_match_horecakitchensupply",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "HighOilGroundnut_SandboxWebhookVerify",
            42,
            4,
            2.05,
            93.2,
            "SandboxWebhookVerify_HorecaKitchenSupply_paise_exact_match_Lot023"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_024",
            "state_fsm_guard_mandispotauction",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "LeafyGreens_SandboxWebhookVerify",
            60,
            5,
            1.0,
            97.0,
            "SandboxWebhookVerify_MandiSpotAuction_state_fsm_guard_Lot024"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_025",
            "dlq_recon_job_pulpprocessingdiv",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "BasmatiPaddy_SandboxWebhookVerify",
            88,
            1,
            1.15,
            94.2,
            "SandboxWebhookVerify_PulpProcessingDiv_dlq_recon_job_Lot025"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_026",
            "hmac_sha256_sig_villagecollection",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "ExoticBerries_SandboxWebhookVerify",
            131,
            2,
            1.3,
            90.4,
            "SandboxWebhookVerify_VillageCollection_hmac_sha256_sig_Lot026"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_027",
            "replay_nonce_ttl_hydrocoolingbay",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "TableGrapes_SandboxWebhookVerify",
            184,
            3,
            1.45,
            85.9,
            "SandboxWebhookVerify_HydroCoolingBay_replay_nonce_ttl_Lot027"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_028",
            "paise_exact_match_controlledatmos",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "HighOilGroundnut_SandboxWebhookVerify",
            247,
            4,
            1.6,
            81.4,
            "SandboxWebhookVerify_ControlledAtmos_paise_exact_match_Lot028"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_029",
            "state_fsm_guard_citycrossdock",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "LeafyGreens_SandboxWebhookVerify",
            60,
            5,
            1.75,
            93.2,
            "SandboxWebhookVerify_CityCrossDock_state_fsm_guard_Lot029"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_030",
            "dlq_recon_job_kiranamorningdrop",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "BasmatiPaddy_SandboxWebhookVerify",
            78,
            1,
            1.9,
            97.0,
            "SandboxWebhookVerify_KiranaMorningDrop_dlq_recon_job_Lot030"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_031",
            "hmac_sha256_sig_directharvestbox",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "ExoticBerries_SandboxWebhookVerify",
            106,
            2,
            2.05,
            94.2,
            "SandboxWebhookVerify_DirectHarvestBox_hmac_sha256_sig_Lot031"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_032",
            "replay_nonce_ttl_exportphytolane",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "TableGrapes_SandboxWebhookVerify",
            149,
            3,
            1.0,
            90.4,
            "SandboxWebhookVerify_ExportPhytoLane_replay_nonce_ttl_Lot032"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_033",
            "paise_exact_match_foodbankrecovery",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "HighOilGroundnut_SandboxWebhookVerify",
            202,
            4,
            1.15,
            85.9,
            "SandboxWebhookVerify_FoodBankRecovery_paise_exact_match_Lot033"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_034",
            "state_fsm_guard_fpoaggregation",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "LeafyGreens_SandboxWebhookVerify",
            265,
            5,
            1.3,
            81.4,
            "SandboxWebhookVerify_FpoAggregation_state_fsm_guard_Lot034"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_035",
            "dlq_recon_job_packhouseline",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "BasmatiPaddy_SandboxWebhookVerify",
            78,
            1,
            1.45,
            93.2,
            "SandboxWebhookVerify_PackhouseLine_dlq_recon_job_Lot035"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_036",
            "hmac_sha256_sig_reefertrunkline",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "ExoticBerries_SandboxWebhookVerify",
            96,
            2,
            1.6,
            97.0,
            "SandboxWebhookVerify_ReeferTrunkLine_hmac_sha256_sig_Lot036"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_037",
            "replay_nonce_ttl_hyperlocaldarkstore",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "TableGrapes_SandboxWebhookVerify",
            124,
            3,
            1.75,
            94.2,
            "SandboxWebhookVerify_HyperlocalDarkStore_replay_nonce_ttl_Lot037"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_038",
            "paise_exact_match_horecakitchensupply",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "HighOilGroundnut_SandboxWebhookVerify",
            110,
            4,
            1.9,
            90.4,
            "SandboxWebhookVerify_HorecaKitchenSupply_paise_exact_match_Lot038"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_039",
            "state_fsm_guard_mandispotauction",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "LeafyGreens_SandboxWebhookVerify",
            163,
            5,
            2.05,
            85.9,
            "SandboxWebhookVerify_MandiSpotAuction_state_fsm_guard_Lot039"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_040",
            "dlq_recon_job_pulpprocessingdiv",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "BasmatiPaddy_SandboxWebhookVerify",
            226,
            1,
            1.0,
            81.4,
            "SandboxWebhookVerify_PulpProcessingDiv_dlq_recon_job_Lot040"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_041",
            "hmac_sha256_sig_villagecollection",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "ExoticBerries_SandboxWebhookVerify",
            39,
            2,
            1.15,
            93.2,
            "SandboxWebhookVerify_VillageCollection_hmac_sha256_sig_Lot041"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_042",
            "replay_nonce_ttl_hydrocoolingbay",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "TableGrapes_SandboxWebhookVerify",
            57,
            3,
            1.3,
            97.0,
            "SandboxWebhookVerify_HydroCoolingBay_replay_nonce_ttl_Lot042"
        ));
        return rows;
    }

    private static List<SandboxWebhookVerifyControlSpec> loadColdTransitStageSpecs() {
        List<SandboxWebhookVerifyControlSpec> rows = new ArrayList<>(22);
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_043",
            "paise_exact_match_pulpprocessingdiv",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            125,
            4,
            1.45,
            91.6,
            "SandboxWebhookVerify_PulpProcessingDiv_paise_exact_match_Lot043"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_044",
            "state_fsm_guard_villagecollection",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            178,
            5,
            1.6,
            87.1,
            "SandboxWebhookVerify_VillageCollection_state_fsm_guard_Lot044"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_045",
            "dlq_recon_job_hydrocoolingbay",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            241,
            1,
            1.75,
            82.6,
            "SandboxWebhookVerify_HydroCoolingBay_dlq_recon_job_Lot045"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_046",
            "hmac_sha256_sig_controlledatmos",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            54,
            2,
            1.9,
            94.4,
            "SandboxWebhookVerify_ControlledAtmos_hmac_sha256_sig_Lot046"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_047",
            "replay_nonce_ttl_citycrossdock",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            72,
            3,
            2.05,
            91.6,
            "SandboxWebhookVerify_CityCrossDock_replay_nonce_ttl_Lot047"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_048",
            "paise_exact_match_kiranamorningdrop",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            100,
            4,
            1.0,
            95.4,
            "SandboxWebhookVerify_KiranaMorningDrop_paise_exact_match_Lot048"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_049",
            "state_fsm_guard_directharvestbox",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            143,
            5,
            1.15,
            91.6,
            "SandboxWebhookVerify_DirectHarvestBox_state_fsm_guard_Lot049"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_050",
            "dlq_recon_job_exportphytolane",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            196,
            1,
            1.3,
            87.1,
            "SandboxWebhookVerify_ExportPhytoLane_dlq_recon_job_Lot050"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_051",
            "hmac_sha256_sig_foodbankrecovery",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            259,
            2,
            1.45,
            82.6,
            "SandboxWebhookVerify_FoodBankRecovery_hmac_sha256_sig_Lot051"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_052",
            "replay_nonce_ttl_fpoaggregation",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            72,
            3,
            1.6,
            94.4,
            "SandboxWebhookVerify_FpoAggregation_replay_nonce_ttl_Lot052"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_053",
            "paise_exact_match_packhouseline",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            90,
            4,
            1.75,
            91.6,
            "SandboxWebhookVerify_PackhouseLine_paise_exact_match_Lot053"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_054",
            "state_fsm_guard_reefertrunkline",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            118,
            5,
            1.9,
            95.4,
            "SandboxWebhookVerify_ReeferTrunkLine_state_fsm_guard_Lot054"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_055",
            "dlq_recon_job_hyperlocaldarkstore",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            161,
            1,
            2.05,
            91.6,
            "SandboxWebhookVerify_HyperlocalDarkStore_dlq_recon_job_Lot055"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_056",
            "hmac_sha256_sig_horecakitchensupply",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            214,
            2,
            1.0,
            87.1,
            "SandboxWebhookVerify_HorecaKitchenSupply_hmac_sha256_sig_Lot056"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_057",
            "replay_nonce_ttl_mandispotauction",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            220,
            3,
            1.15,
            82.6,
            "SandboxWebhookVerify_MandiSpotAuction_replay_nonce_ttl_Lot057"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_058",
            "paise_exact_match_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            33,
            4,
            1.3,
            94.4,
            "SandboxWebhookVerify_PulpProcessingDiv_paise_exact_match_Lot058"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_059",
            "state_fsm_guard_villagecollection",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            51,
            5,
            1.45,
            91.6,
            "SandboxWebhookVerify_VillageCollection_state_fsm_guard_Lot059"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_060",
            "dlq_recon_job_hydrocoolingbay",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            79,
            1,
            1.6,
            95.4,
            "SandboxWebhookVerify_HydroCoolingBay_dlq_recon_job_Lot060"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_061",
            "hmac_sha256_sig_controlledatmos",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            122,
            2,
            1.75,
            91.6,
            "SandboxWebhookVerify_ControlledAtmos_hmac_sha256_sig_Lot061"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_062",
            "replay_nonce_ttl_citycrossdock",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            175,
            3,
            1.9,
            87.1,
            "SandboxWebhookVerify_CityCrossDock_replay_nonce_ttl_Lot062"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_063",
            "paise_exact_match_kiranamorningdrop",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            238,
            4,
            2.05,
            82.6,
            "SandboxWebhookVerify_KiranaMorningDrop_paise_exact_match_Lot063"
        ));
        return rows;
    }

    private static List<SandboxWebhookVerifyControlSpec> loadDarkStoreStageSpecs() {
        List<SandboxWebhookVerifyControlSpec> rows = new ArrayList<>(22);
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_064",
            "state_fsm_guard_controlledatmos",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "BasmatiPaddy_SandboxWebhookVerify",
            66,
            5,
            1.0,
            92.8,
            "SandboxWebhookVerify_ControlledAtmos_state_fsm_guard_Lot064"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_065",
            "dlq_recon_job_citycrossdock",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "ExoticBerries_SandboxWebhookVerify",
            94,
            1,
            1.15,
            89.4,
            "SandboxWebhookVerify_CityCrossDock_dlq_recon_job_Lot065"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_066",
            "hmac_sha256_sig_kiranamorningdrop",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "TableGrapes_SandboxWebhookVerify",
            137,
            2,
            1.3,
            92.8,
            "SandboxWebhookVerify_KiranaMorningDrop_hmac_sha256_sig_Lot066"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_067",
            "replay_nonce_ttl_directharvestbox",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "HighOilGroundnut_SandboxWebhookVerify",
            190,
            3,
            1.45,
            88.3,
            "SandboxWebhookVerify_DirectHarvestBox_replay_nonce_ttl_Lot067"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_068",
            "paise_exact_match_exportphytolane",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "LeafyGreens_SandboxWebhookVerify",
            253,
            4,
            1.6,
            83.8,
            "SandboxWebhookVerify_ExportPhytoLane_paise_exact_match_Lot068"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_069",
            "state_fsm_guard_foodbankrecovery",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "BasmatiPaddy_SandboxWebhookVerify",
            66,
            5,
            1.75,
            95.6,
            "SandboxWebhookVerify_FoodBankRecovery_state_fsm_guard_Lot069"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_070",
            "dlq_recon_job_fpoaggregation",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "ExoticBerries_SandboxWebhookVerify",
            84,
            1,
            1.9,
            92.8,
            "SandboxWebhookVerify_FpoAggregation_dlq_recon_job_Lot070"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_071",
            "hmac_sha256_sig_packhouseline",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "TableGrapes_SandboxWebhookVerify",
            112,
            2,
            2.05,
            89.4,
            "SandboxWebhookVerify_PackhouseLine_hmac_sha256_sig_Lot071"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_072",
            "replay_nonce_ttl_reefertrunkline",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "HighOilGroundnut_SandboxWebhookVerify",
            155,
            3,
            1.0,
            92.8,
            "SandboxWebhookVerify_ReeferTrunkLine_replay_nonce_ttl_Lot072"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_073",
            "paise_exact_match_hyperlocaldarkstore",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "LeafyGreens_SandboxWebhookVerify",
            208,
            4,
            1.15,
            88.3,
            "SandboxWebhookVerify_HyperlocalDarkStore_paise_exact_match_Lot073"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_074",
            "state_fsm_guard_horecakitchensupply",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "BasmatiPaddy_SandboxWebhookVerify",
            271,
            5,
            1.3,
            83.8,
            "SandboxWebhookVerify_HorecaKitchenSupply_state_fsm_guard_Lot074"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_075",
            "dlq_recon_job_mandispotauction",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "ExoticBerries_SandboxWebhookVerify",
            84,
            1,
            1.45,
            95.6,
            "SandboxWebhookVerify_MandiSpotAuction_dlq_recon_job_Lot075"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_076",
            "hmac_sha256_sig_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "TableGrapes_SandboxWebhookVerify",
            45,
            2,
            1.6,
            92.8,
            "SandboxWebhookVerify_PulpProcessingDiv_hmac_sha256_sig_Lot076"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_077",
            "replay_nonce_ttl_villagecollection",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "HighOilGroundnut_SandboxWebhookVerify",
            73,
            3,
            1.75,
            89.4,
            "SandboxWebhookVerify_VillageCollection_replay_nonce_ttl_Lot077"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_078",
            "paise_exact_match_hydrocoolingbay",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "LeafyGreens_SandboxWebhookVerify",
            116,
            4,
            1.9,
            92.8,
            "SandboxWebhookVerify_HydroCoolingBay_paise_exact_match_Lot078"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_079",
            "state_fsm_guard_controlledatmos",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "BasmatiPaddy_SandboxWebhookVerify",
            169,
            5,
            2.05,
            88.3,
            "SandboxWebhookVerify_ControlledAtmos_state_fsm_guard_Lot079"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_080",
            "dlq_recon_job_citycrossdock",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "ExoticBerries_SandboxWebhookVerify",
            232,
            1,
            1.0,
            83.8,
            "SandboxWebhookVerify_CityCrossDock_dlq_recon_job_Lot080"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_081",
            "hmac_sha256_sig_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "TableGrapes_SandboxWebhookVerify",
            45,
            2,
            1.15,
            95.6,
            "SandboxWebhookVerify_KiranaMorningDrop_hmac_sha256_sig_Lot081"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_082",
            "replay_nonce_ttl_directharvestbox",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "HighOilGroundnut_SandboxWebhookVerify",
            63,
            3,
            1.3,
            92.8,
            "SandboxWebhookVerify_DirectHarvestBox_replay_nonce_ttl_Lot082"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_083",
            "paise_exact_match_exportphytolane",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "LeafyGreens_SandboxWebhookVerify",
            91,
            4,
            1.45,
            89.4,
            "SandboxWebhookVerify_ExportPhytoLane_paise_exact_match_Lot083"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_084",
            "state_fsm_guard_foodbankrecovery",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "BasmatiPaddy_SandboxWebhookVerify",
            134,
            5,
            1.6,
            92.8,
            "SandboxWebhookVerify_FoodBankRecovery_state_fsm_guard_Lot084"
        ));
        return rows;
    }

    private static List<SandboxWebhookVerifyControlSpec> loadSettlementStageSpecs() {
        List<SandboxWebhookVerifyControlSpec> rows = new ArrayList<>(22);
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_085",
            "dlq_recon_job_directharvestbox",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            247,
            1,
            1.75,
            85.0,
            "SandboxWebhookVerify_DirectHarvestBox_dlq_recon_job_Lot085"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_086",
            "hmac_sha256_sig_exportphytolane",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            60,
            2,
            1.9,
            96.8,
            "SandboxWebhookVerify_ExportPhytoLane_hmac_sha256_sig_Lot086"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_087",
            "replay_nonce_ttl_foodbankrecovery",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            78,
            3,
            2.05,
            94.0,
            "SandboxWebhookVerify_FoodBankRecovery_replay_nonce_ttl_Lot087"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_088",
            "paise_exact_match_fpoaggregation",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            106,
            4,
            1.0,
            90.6,
            "SandboxWebhookVerify_FpoAggregation_paise_exact_match_Lot088"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_089",
            "state_fsm_guard_packhouseline",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            149,
            5,
            1.15,
            86.8,
            "SandboxWebhookVerify_PackhouseLine_state_fsm_guard_Lot089"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_090",
            "dlq_recon_job_reefertrunkline",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            202,
            1,
            1.3,
            89.5,
            "SandboxWebhookVerify_ReeferTrunkLine_dlq_recon_job_Lot090"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_091",
            "hmac_sha256_sig_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            265,
            2,
            1.45,
            85.0,
            "SandboxWebhookVerify_HyperlocalDarkStore_hmac_sha256_sig_Lot091"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_092",
            "replay_nonce_ttl_horecakitchensupply",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            78,
            3,
            1.6,
            96.8,
            "SandboxWebhookVerify_HorecaKitchenSupply_replay_nonce_ttl_Lot092"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_093",
            "paise_exact_match_mandispotauction",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            96,
            4,
            1.75,
            94.0,
            "SandboxWebhookVerify_MandiSpotAuction_paise_exact_match_Lot093"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_094",
            "state_fsm_guard_pulpprocessingdiv",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            124,
            5,
            1.9,
            90.6,
            "SandboxWebhookVerify_PulpProcessingDiv_state_fsm_guard_Lot094"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_095",
            "dlq_recon_job_villagecollection",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            110,
            1,
            2.05,
            86.8,
            "SandboxWebhookVerify_VillageCollection_dlq_recon_job_Lot095"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_096",
            "hmac_sha256_sig_hydrocoolingbay",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            163,
            2,
            1.0,
            89.5,
            "SandboxWebhookVerify_HydroCoolingBay_hmac_sha256_sig_Lot096"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_097",
            "replay_nonce_ttl_controlledatmos",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            226,
            3,
            1.15,
            85.0,
            "SandboxWebhookVerify_ControlledAtmos_replay_nonce_ttl_Lot097"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_098",
            "paise_exact_match_citycrossdock",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            39,
            4,
            1.3,
            96.8,
            "SandboxWebhookVerify_CityCrossDock_paise_exact_match_Lot098"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_099",
            "state_fsm_guard_kiranamorningdrop",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            57,
            5,
            1.45,
            94.0,
            "SandboxWebhookVerify_KiranaMorningDrop_state_fsm_guard_Lot099"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_100",
            "dlq_recon_job_directharvestbox",
            "UPI_T1_SETTLE_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            85,
            1,
            1.6,
            90.6,
            "SandboxWebhookVerify_DirectHarvestBox_dlq_recon_job_Lot100"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_hmac_sha256_sig_101",
            "hmac_sha256_sig_exportphytolane",
            "IOT_LORA_POLL_SANDBOXWEBHOOKVERIFY",
            "SpiceCardamom_SandboxWebhookVerify",
            128,
            2,
            1.75,
            86.8,
            "SandboxWebhookVerify_ExportPhytoLane_hmac_sha256_sig_Lot101"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_replay_nonce_ttl_102",
            "replay_nonce_ttl_foodbankrecovery",
            "VRP_MILK_RUN_SANDBOXWEBHOOKVERIFY",
            "CitrusOrchards_SandboxWebhookVerify",
            181,
            3,
            1.9,
            89.5,
            "SandboxWebhookVerify_FoodBankRecovery_replay_nonce_ttl_Lot102"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_paise_exact_match_103",
            "paise_exact_match_fpoaggregation",
            "COA_MRL_ASSAY_SANDBOXWEBHOOKVERIFY",
            "A2DairyColdChain_SandboxWebhookVerify",
            244,
            4,
            2.05,
            85.0,
            "SandboxWebhookVerify_FpoAggregation_paise_exact_match_Lot103"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_state_fsm_guard_104",
            "state_fsm_guard_packhouseline",
            "COLD_CHAIN_2_4C_SANDBOXWEBHOOKVERIFY",
            "SolanaceousVeg_SandboxWebhookVerify",
            57,
            5,
            1.0,
            96.8,
            "SandboxWebhookVerify_PackhouseLine_state_fsm_guard_Lot104"
        ));
        rows.add(new SandboxWebhookVerifyControlSpec(
            "ac_sandbox_webhook_verify_dlq_recon_job_105",
            "dlq_recon_job_reefertrunkline",
            "FEFO_LOT_LOCK_SANDBOXWEBHOOKVERIFY",
            "DurumWheat_SandboxWebhookVerify",
            75,
            1,
            1.15,
            94.0,
            "SandboxWebhookVerify_ReeferTrunkLine_dlq_recon_job_Lot105"
        ));
        return rows;
    }

    public double computeSandboxWebhookVerifyHmacSha256SigYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SandboxWebhookVerify.hmac_sha256_sig");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSandboxWebhookVerifyReplayNonceTtlYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SandboxWebhookVerify.replay_nonce_ttl");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSandboxWebhookVerifyPaiseExactMatchYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SandboxWebhookVerify.paise_exact_match");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSandboxWebhookVerifyStateFsmGuardYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SandboxWebhookVerify.state_fsm_guard");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSandboxWebhookVerifyDlqReconJobYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SandboxWebhookVerify.dlq_recon_job");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
