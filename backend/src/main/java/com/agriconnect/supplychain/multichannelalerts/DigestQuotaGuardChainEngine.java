package com.agriconnect.supplychain.multichannelalerts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DigestQuotaGuardChainEngine {

    public record DigestQuotaGuardControlSpec(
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

    public record DigestQuotaGuardComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<DigestQuotaGuardControlSpec> exceptionsFound
    ) {}

    private final Map<String, DigestQuotaGuardControlSpec> specLedger = new LinkedHashMap<>();

    public DigestQuotaGuardChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<DigestQuotaGuardControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public DigestQuotaGuardComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<DigestQuotaGuardControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new DigestQuotaGuardComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<DigestQuotaGuardControlSpec> loadHarvestStageSpecs() {
        List<DigestQuotaGuardControlSpec> rows = new ArrayList<>(22);
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_001",
            "sms_burst_budget_fpoaggregation",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            48,
            2,
            1.15,
            96.4,
            "DigestQuotaGuard_FpoAggregation_sms_burst_budget_Lot001"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_002",
            "dedupe_alert_10m_packhouseline",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            76,
            3,
            1.3,
            93.0,
            "DigestQuotaGuard_PackhouseLine_dedupe_alert_10m_Lot002"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_003",
            "channel_pref_sync_reefertrunkline",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            119,
            4,
            1.45,
            89.2,
            "DigestQuotaGuard_ReeferTrunkLine_channel_pref_sync_Lot003"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_004",
            "dead_sim_suppress_hyperlocaldarkstore",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            172,
            5,
            1.6,
            84.7,
            "DigestQuotaGuard_HyperlocalDarkStore_dead_sim_suppress_Lot004"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_005",
            "cost_per_alert_horecakitchensupply",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            235,
            1,
            1.75,
            80.2,
            "DigestQuotaGuard_HorecaKitchenSupply_cost_per_alert_Lot005"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_006",
            "sms_burst_budget_mandispotauction",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            48,
            2,
            1.9,
            97.0,
            "DigestQuotaGuard_MandiSpotAuction_sms_burst_budget_Lot006"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_007",
            "dedupe_alert_10m_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            66,
            3,
            2.05,
            96.4,
            "DigestQuotaGuard_PulpProcessingDiv_dedupe_alert_10m_Lot007"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_008",
            "channel_pref_sync_villagecollection",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            94,
            4,
            1.0,
            93.0,
            "DigestQuotaGuard_VillageCollection_channel_pref_sync_Lot008"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_009",
            "dead_sim_suppress_hydrocoolingbay",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            137,
            5,
            1.15,
            89.2,
            "DigestQuotaGuard_HydroCoolingBay_dead_sim_suppress_Lot009"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_010",
            "cost_per_alert_controlledatmos",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            190,
            1,
            1.3,
            84.7,
            "DigestQuotaGuard_ControlledAtmos_cost_per_alert_Lot010"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_011",
            "sms_burst_budget_citycrossdock",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            253,
            2,
            1.45,
            80.2,
            "DigestQuotaGuard_CityCrossDock_sms_burst_budget_Lot011"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_012",
            "dedupe_alert_10m_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            66,
            3,
            1.6,
            97.0,
            "DigestQuotaGuard_KiranaMorningDrop_dedupe_alert_10m_Lot012"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_013",
            "channel_pref_sync_directharvestbox",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            84,
            4,
            1.75,
            96.4,
            "DigestQuotaGuard_DirectHarvestBox_channel_pref_sync_Lot013"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_014",
            "dead_sim_suppress_exportphytolane",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            112,
            5,
            1.9,
            93.0,
            "DigestQuotaGuard_ExportPhytoLane_dead_sim_suppress_Lot014"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_015",
            "cost_per_alert_foodbankrecovery",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            155,
            1,
            2.05,
            89.2,
            "DigestQuotaGuard_FoodBankRecovery_cost_per_alert_Lot015"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_016",
            "sms_burst_budget_fpoaggregation",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            208,
            2,
            1.0,
            84.7,
            "DigestQuotaGuard_FpoAggregation_sms_burst_budget_Lot016"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_017",
            "dedupe_alert_10m_packhouseline",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            271,
            3,
            1.15,
            80.2,
            "DigestQuotaGuard_PackhouseLine_dedupe_alert_10m_Lot017"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_018",
            "channel_pref_sync_reefertrunkline",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            84,
            4,
            1.3,
            97.0,
            "DigestQuotaGuard_ReeferTrunkLine_channel_pref_sync_Lot018"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_019",
            "dead_sim_suppress_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            45,
            5,
            1.45,
            96.4,
            "DigestQuotaGuard_HyperlocalDarkStore_dead_sim_suppress_Lot019"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_020",
            "cost_per_alert_horecakitchensupply",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            73,
            1,
            1.6,
            93.0,
            "DigestQuotaGuard_HorecaKitchenSupply_cost_per_alert_Lot020"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_021",
            "sms_burst_budget_mandispotauction",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            116,
            2,
            1.75,
            89.2,
            "DigestQuotaGuard_MandiSpotAuction_sms_burst_budget_Lot021"
        ));
        return rows;
    }

    private static List<DigestQuotaGuardControlSpec> loadSortingStageSpecs() {
        List<DigestQuotaGuardControlSpec> rows = new ArrayList<>(22);
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_022",
            "dedupe_alert_10m_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "TableGrapes_DigestQuotaGuard",
            229,
            3,
            1.9,
            81.4,
            "DigestQuotaGuard_HyperlocalDarkStore_dedupe_alert_10m_Lot022"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_023",
            "channel_pref_sync_horecakitchensupply",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "HighOilGroundnut_DigestQuotaGuard",
            42,
            4,
            2.05,
            93.2,
            "DigestQuotaGuard_HorecaKitchenSupply_channel_pref_sync_Lot023"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_024",
            "dead_sim_suppress_mandispotauction",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "LeafyGreens_DigestQuotaGuard",
            60,
            5,
            1.0,
            97.0,
            "DigestQuotaGuard_MandiSpotAuction_dead_sim_suppress_Lot024"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_025",
            "cost_per_alert_pulpprocessingdiv",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "BasmatiPaddy_DigestQuotaGuard",
            88,
            1,
            1.15,
            94.2,
            "DigestQuotaGuard_PulpProcessingDiv_cost_per_alert_Lot025"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_026",
            "sms_burst_budget_villagecollection",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "ExoticBerries_DigestQuotaGuard",
            131,
            2,
            1.3,
            90.4,
            "DigestQuotaGuard_VillageCollection_sms_burst_budget_Lot026"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_027",
            "dedupe_alert_10m_hydrocoolingbay",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "TableGrapes_DigestQuotaGuard",
            184,
            3,
            1.45,
            85.9,
            "DigestQuotaGuard_HydroCoolingBay_dedupe_alert_10m_Lot027"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_028",
            "channel_pref_sync_controlledatmos",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "HighOilGroundnut_DigestQuotaGuard",
            247,
            4,
            1.6,
            81.4,
            "DigestQuotaGuard_ControlledAtmos_channel_pref_sync_Lot028"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_029",
            "dead_sim_suppress_citycrossdock",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "LeafyGreens_DigestQuotaGuard",
            60,
            5,
            1.75,
            93.2,
            "DigestQuotaGuard_CityCrossDock_dead_sim_suppress_Lot029"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_030",
            "cost_per_alert_kiranamorningdrop",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "BasmatiPaddy_DigestQuotaGuard",
            78,
            1,
            1.9,
            97.0,
            "DigestQuotaGuard_KiranaMorningDrop_cost_per_alert_Lot030"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_031",
            "sms_burst_budget_directharvestbox",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "ExoticBerries_DigestQuotaGuard",
            106,
            2,
            2.05,
            94.2,
            "DigestQuotaGuard_DirectHarvestBox_sms_burst_budget_Lot031"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_032",
            "dedupe_alert_10m_exportphytolane",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "TableGrapes_DigestQuotaGuard",
            149,
            3,
            1.0,
            90.4,
            "DigestQuotaGuard_ExportPhytoLane_dedupe_alert_10m_Lot032"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_033",
            "channel_pref_sync_foodbankrecovery",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "HighOilGroundnut_DigestQuotaGuard",
            202,
            4,
            1.15,
            85.9,
            "DigestQuotaGuard_FoodBankRecovery_channel_pref_sync_Lot033"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_034",
            "dead_sim_suppress_fpoaggregation",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "LeafyGreens_DigestQuotaGuard",
            265,
            5,
            1.3,
            81.4,
            "DigestQuotaGuard_FpoAggregation_dead_sim_suppress_Lot034"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_035",
            "cost_per_alert_packhouseline",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "BasmatiPaddy_DigestQuotaGuard",
            78,
            1,
            1.45,
            93.2,
            "DigestQuotaGuard_PackhouseLine_cost_per_alert_Lot035"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_036",
            "sms_burst_budget_reefertrunkline",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "ExoticBerries_DigestQuotaGuard",
            96,
            2,
            1.6,
            97.0,
            "DigestQuotaGuard_ReeferTrunkLine_sms_burst_budget_Lot036"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_037",
            "dedupe_alert_10m_hyperlocaldarkstore",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "TableGrapes_DigestQuotaGuard",
            124,
            3,
            1.75,
            94.2,
            "DigestQuotaGuard_HyperlocalDarkStore_dedupe_alert_10m_Lot037"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_038",
            "channel_pref_sync_horecakitchensupply",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "HighOilGroundnut_DigestQuotaGuard",
            110,
            4,
            1.9,
            90.4,
            "DigestQuotaGuard_HorecaKitchenSupply_channel_pref_sync_Lot038"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_039",
            "dead_sim_suppress_mandispotauction",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "LeafyGreens_DigestQuotaGuard",
            163,
            5,
            2.05,
            85.9,
            "DigestQuotaGuard_MandiSpotAuction_dead_sim_suppress_Lot039"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_040",
            "cost_per_alert_pulpprocessingdiv",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "BasmatiPaddy_DigestQuotaGuard",
            226,
            1,
            1.0,
            81.4,
            "DigestQuotaGuard_PulpProcessingDiv_cost_per_alert_Lot040"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_041",
            "sms_burst_budget_villagecollection",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "ExoticBerries_DigestQuotaGuard",
            39,
            2,
            1.15,
            93.2,
            "DigestQuotaGuard_VillageCollection_sms_burst_budget_Lot041"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_042",
            "dedupe_alert_10m_hydrocoolingbay",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "TableGrapes_DigestQuotaGuard",
            57,
            3,
            1.3,
            97.0,
            "DigestQuotaGuard_HydroCoolingBay_dedupe_alert_10m_Lot042"
        ));
        return rows;
    }

    private static List<DigestQuotaGuardControlSpec> loadColdTransitStageSpecs() {
        List<DigestQuotaGuardControlSpec> rows = new ArrayList<>(22);
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_043",
            "channel_pref_sync_pulpprocessingdiv",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            125,
            4,
            1.45,
            91.6,
            "DigestQuotaGuard_PulpProcessingDiv_channel_pref_sync_Lot043"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_044",
            "dead_sim_suppress_villagecollection",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            178,
            5,
            1.6,
            87.1,
            "DigestQuotaGuard_VillageCollection_dead_sim_suppress_Lot044"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_045",
            "cost_per_alert_hydrocoolingbay",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            241,
            1,
            1.75,
            82.6,
            "DigestQuotaGuard_HydroCoolingBay_cost_per_alert_Lot045"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_046",
            "sms_burst_budget_controlledatmos",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            54,
            2,
            1.9,
            94.4,
            "DigestQuotaGuard_ControlledAtmos_sms_burst_budget_Lot046"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_047",
            "dedupe_alert_10m_citycrossdock",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            72,
            3,
            2.05,
            91.6,
            "DigestQuotaGuard_CityCrossDock_dedupe_alert_10m_Lot047"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_048",
            "channel_pref_sync_kiranamorningdrop",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            100,
            4,
            1.0,
            95.4,
            "DigestQuotaGuard_KiranaMorningDrop_channel_pref_sync_Lot048"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_049",
            "dead_sim_suppress_directharvestbox",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            143,
            5,
            1.15,
            91.6,
            "DigestQuotaGuard_DirectHarvestBox_dead_sim_suppress_Lot049"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_050",
            "cost_per_alert_exportphytolane",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            196,
            1,
            1.3,
            87.1,
            "DigestQuotaGuard_ExportPhytoLane_cost_per_alert_Lot050"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_051",
            "sms_burst_budget_foodbankrecovery",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            259,
            2,
            1.45,
            82.6,
            "DigestQuotaGuard_FoodBankRecovery_sms_burst_budget_Lot051"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_052",
            "dedupe_alert_10m_fpoaggregation",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            72,
            3,
            1.6,
            94.4,
            "DigestQuotaGuard_FpoAggregation_dedupe_alert_10m_Lot052"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_053",
            "channel_pref_sync_packhouseline",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            90,
            4,
            1.75,
            91.6,
            "DigestQuotaGuard_PackhouseLine_channel_pref_sync_Lot053"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_054",
            "dead_sim_suppress_reefertrunkline",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            118,
            5,
            1.9,
            95.4,
            "DigestQuotaGuard_ReeferTrunkLine_dead_sim_suppress_Lot054"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_055",
            "cost_per_alert_hyperlocaldarkstore",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            161,
            1,
            2.05,
            91.6,
            "DigestQuotaGuard_HyperlocalDarkStore_cost_per_alert_Lot055"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_056",
            "sms_burst_budget_horecakitchensupply",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            214,
            2,
            1.0,
            87.1,
            "DigestQuotaGuard_HorecaKitchenSupply_sms_burst_budget_Lot056"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_057",
            "dedupe_alert_10m_mandispotauction",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            220,
            3,
            1.15,
            82.6,
            "DigestQuotaGuard_MandiSpotAuction_dedupe_alert_10m_Lot057"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_058",
            "channel_pref_sync_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            33,
            4,
            1.3,
            94.4,
            "DigestQuotaGuard_PulpProcessingDiv_channel_pref_sync_Lot058"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_059",
            "dead_sim_suppress_villagecollection",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            51,
            5,
            1.45,
            91.6,
            "DigestQuotaGuard_VillageCollection_dead_sim_suppress_Lot059"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_060",
            "cost_per_alert_hydrocoolingbay",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            79,
            1,
            1.6,
            95.4,
            "DigestQuotaGuard_HydroCoolingBay_cost_per_alert_Lot060"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_061",
            "sms_burst_budget_controlledatmos",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            122,
            2,
            1.75,
            91.6,
            "DigestQuotaGuard_ControlledAtmos_sms_burst_budget_Lot061"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_062",
            "dedupe_alert_10m_citycrossdock",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            175,
            3,
            1.9,
            87.1,
            "DigestQuotaGuard_CityCrossDock_dedupe_alert_10m_Lot062"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_063",
            "channel_pref_sync_kiranamorningdrop",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            238,
            4,
            2.05,
            82.6,
            "DigestQuotaGuard_KiranaMorningDrop_channel_pref_sync_Lot063"
        ));
        return rows;
    }

    private static List<DigestQuotaGuardControlSpec> loadDarkStoreStageSpecs() {
        List<DigestQuotaGuardControlSpec> rows = new ArrayList<>(22);
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_064",
            "dead_sim_suppress_controlledatmos",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "BasmatiPaddy_DigestQuotaGuard",
            66,
            5,
            1.0,
            92.8,
            "DigestQuotaGuard_ControlledAtmos_dead_sim_suppress_Lot064"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_065",
            "cost_per_alert_citycrossdock",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "ExoticBerries_DigestQuotaGuard",
            94,
            1,
            1.15,
            89.4,
            "DigestQuotaGuard_CityCrossDock_cost_per_alert_Lot065"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_066",
            "sms_burst_budget_kiranamorningdrop",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "TableGrapes_DigestQuotaGuard",
            137,
            2,
            1.3,
            92.8,
            "DigestQuotaGuard_KiranaMorningDrop_sms_burst_budget_Lot066"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_067",
            "dedupe_alert_10m_directharvestbox",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "HighOilGroundnut_DigestQuotaGuard",
            190,
            3,
            1.45,
            88.3,
            "DigestQuotaGuard_DirectHarvestBox_dedupe_alert_10m_Lot067"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_068",
            "channel_pref_sync_exportphytolane",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "LeafyGreens_DigestQuotaGuard",
            253,
            4,
            1.6,
            83.8,
            "DigestQuotaGuard_ExportPhytoLane_channel_pref_sync_Lot068"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_069",
            "dead_sim_suppress_foodbankrecovery",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "BasmatiPaddy_DigestQuotaGuard",
            66,
            5,
            1.75,
            95.6,
            "DigestQuotaGuard_FoodBankRecovery_dead_sim_suppress_Lot069"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_070",
            "cost_per_alert_fpoaggregation",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "ExoticBerries_DigestQuotaGuard",
            84,
            1,
            1.9,
            92.8,
            "DigestQuotaGuard_FpoAggregation_cost_per_alert_Lot070"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_071",
            "sms_burst_budget_packhouseline",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "TableGrapes_DigestQuotaGuard",
            112,
            2,
            2.05,
            89.4,
            "DigestQuotaGuard_PackhouseLine_sms_burst_budget_Lot071"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_072",
            "dedupe_alert_10m_reefertrunkline",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "HighOilGroundnut_DigestQuotaGuard",
            155,
            3,
            1.0,
            92.8,
            "DigestQuotaGuard_ReeferTrunkLine_dedupe_alert_10m_Lot072"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_073",
            "channel_pref_sync_hyperlocaldarkstore",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "LeafyGreens_DigestQuotaGuard",
            208,
            4,
            1.15,
            88.3,
            "DigestQuotaGuard_HyperlocalDarkStore_channel_pref_sync_Lot073"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_074",
            "dead_sim_suppress_horecakitchensupply",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "BasmatiPaddy_DigestQuotaGuard",
            271,
            5,
            1.3,
            83.8,
            "DigestQuotaGuard_HorecaKitchenSupply_dead_sim_suppress_Lot074"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_075",
            "cost_per_alert_mandispotauction",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "ExoticBerries_DigestQuotaGuard",
            84,
            1,
            1.45,
            95.6,
            "DigestQuotaGuard_MandiSpotAuction_cost_per_alert_Lot075"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_076",
            "sms_burst_budget_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "TableGrapes_DigestQuotaGuard",
            45,
            2,
            1.6,
            92.8,
            "DigestQuotaGuard_PulpProcessingDiv_sms_burst_budget_Lot076"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_077",
            "dedupe_alert_10m_villagecollection",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "HighOilGroundnut_DigestQuotaGuard",
            73,
            3,
            1.75,
            89.4,
            "DigestQuotaGuard_VillageCollection_dedupe_alert_10m_Lot077"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_078",
            "channel_pref_sync_hydrocoolingbay",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "LeafyGreens_DigestQuotaGuard",
            116,
            4,
            1.9,
            92.8,
            "DigestQuotaGuard_HydroCoolingBay_channel_pref_sync_Lot078"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_079",
            "dead_sim_suppress_controlledatmos",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "BasmatiPaddy_DigestQuotaGuard",
            169,
            5,
            2.05,
            88.3,
            "DigestQuotaGuard_ControlledAtmos_dead_sim_suppress_Lot079"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_080",
            "cost_per_alert_citycrossdock",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "ExoticBerries_DigestQuotaGuard",
            232,
            1,
            1.0,
            83.8,
            "DigestQuotaGuard_CityCrossDock_cost_per_alert_Lot080"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_081",
            "sms_burst_budget_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "TableGrapes_DigestQuotaGuard",
            45,
            2,
            1.15,
            95.6,
            "DigestQuotaGuard_KiranaMorningDrop_sms_burst_budget_Lot081"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_082",
            "dedupe_alert_10m_directharvestbox",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "HighOilGroundnut_DigestQuotaGuard",
            63,
            3,
            1.3,
            92.8,
            "DigestQuotaGuard_DirectHarvestBox_dedupe_alert_10m_Lot082"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_083",
            "channel_pref_sync_exportphytolane",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "LeafyGreens_DigestQuotaGuard",
            91,
            4,
            1.45,
            89.4,
            "DigestQuotaGuard_ExportPhytoLane_channel_pref_sync_Lot083"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_084",
            "dead_sim_suppress_foodbankrecovery",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "BasmatiPaddy_DigestQuotaGuard",
            134,
            5,
            1.6,
            92.8,
            "DigestQuotaGuard_FoodBankRecovery_dead_sim_suppress_Lot084"
        ));
        return rows;
    }

    private static List<DigestQuotaGuardControlSpec> loadSettlementStageSpecs() {
        List<DigestQuotaGuardControlSpec> rows = new ArrayList<>(22);
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_085",
            "cost_per_alert_directharvestbox",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            247,
            1,
            1.75,
            85.0,
            "DigestQuotaGuard_DirectHarvestBox_cost_per_alert_Lot085"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_086",
            "sms_burst_budget_exportphytolane",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            60,
            2,
            1.9,
            96.8,
            "DigestQuotaGuard_ExportPhytoLane_sms_burst_budget_Lot086"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_087",
            "dedupe_alert_10m_foodbankrecovery",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            78,
            3,
            2.05,
            94.0,
            "DigestQuotaGuard_FoodBankRecovery_dedupe_alert_10m_Lot087"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_088",
            "channel_pref_sync_fpoaggregation",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            106,
            4,
            1.0,
            90.6,
            "DigestQuotaGuard_FpoAggregation_channel_pref_sync_Lot088"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_089",
            "dead_sim_suppress_packhouseline",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            149,
            5,
            1.15,
            86.8,
            "DigestQuotaGuard_PackhouseLine_dead_sim_suppress_Lot089"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_090",
            "cost_per_alert_reefertrunkline",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            202,
            1,
            1.3,
            89.5,
            "DigestQuotaGuard_ReeferTrunkLine_cost_per_alert_Lot090"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_091",
            "sms_burst_budget_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            265,
            2,
            1.45,
            85.0,
            "DigestQuotaGuard_HyperlocalDarkStore_sms_burst_budget_Lot091"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_092",
            "dedupe_alert_10m_horecakitchensupply",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            78,
            3,
            1.6,
            96.8,
            "DigestQuotaGuard_HorecaKitchenSupply_dedupe_alert_10m_Lot092"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_093",
            "channel_pref_sync_mandispotauction",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            96,
            4,
            1.75,
            94.0,
            "DigestQuotaGuard_MandiSpotAuction_channel_pref_sync_Lot093"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_094",
            "dead_sim_suppress_pulpprocessingdiv",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            124,
            5,
            1.9,
            90.6,
            "DigestQuotaGuard_PulpProcessingDiv_dead_sim_suppress_Lot094"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_095",
            "cost_per_alert_villagecollection",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            110,
            1,
            2.05,
            86.8,
            "DigestQuotaGuard_VillageCollection_cost_per_alert_Lot095"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_096",
            "sms_burst_budget_hydrocoolingbay",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            163,
            2,
            1.0,
            89.5,
            "DigestQuotaGuard_HydroCoolingBay_sms_burst_budget_Lot096"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_097",
            "dedupe_alert_10m_controlledatmos",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            226,
            3,
            1.15,
            85.0,
            "DigestQuotaGuard_ControlledAtmos_dedupe_alert_10m_Lot097"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_098",
            "channel_pref_sync_citycrossdock",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            39,
            4,
            1.3,
            96.8,
            "DigestQuotaGuard_CityCrossDock_channel_pref_sync_Lot098"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_099",
            "dead_sim_suppress_kiranamorningdrop",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            57,
            5,
            1.45,
            94.0,
            "DigestQuotaGuard_KiranaMorningDrop_dead_sim_suppress_Lot099"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_100",
            "cost_per_alert_directharvestbox",
            "UPI_T1_SETTLE_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            85,
            1,
            1.6,
            90.6,
            "DigestQuotaGuard_DirectHarvestBox_cost_per_alert_Lot100"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_sms_burst_budget_101",
            "sms_burst_budget_exportphytolane",
            "IOT_LORA_POLL_DIGESTQUOTAGUARD",
            "SpiceCardamom_DigestQuotaGuard",
            128,
            2,
            1.75,
            86.8,
            "DigestQuotaGuard_ExportPhytoLane_sms_burst_budget_Lot101"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dedupe_alert_10m_102",
            "dedupe_alert_10m_foodbankrecovery",
            "VRP_MILK_RUN_DIGESTQUOTAGUARD",
            "CitrusOrchards_DigestQuotaGuard",
            181,
            3,
            1.9,
            89.5,
            "DigestQuotaGuard_FoodBankRecovery_dedupe_alert_10m_Lot102"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_channel_pref_sync_103",
            "channel_pref_sync_fpoaggregation",
            "COA_MRL_ASSAY_DIGESTQUOTAGUARD",
            "A2DairyColdChain_DigestQuotaGuard",
            244,
            4,
            2.05,
            85.0,
            "DigestQuotaGuard_FpoAggregation_channel_pref_sync_Lot103"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_dead_sim_suppress_104",
            "dead_sim_suppress_packhouseline",
            "COLD_CHAIN_2_4C_DIGESTQUOTAGUARD",
            "SolanaceousVeg_DigestQuotaGuard",
            57,
            5,
            1.0,
            96.8,
            "DigestQuotaGuard_PackhouseLine_dead_sim_suppress_Lot104"
        ));
        rows.add(new DigestQuotaGuardControlSpec(
            "ac_digest_quota_guard_cost_per_alert_105",
            "cost_per_alert_reefertrunkline",
            "FEFO_LOT_LOCK_DIGESTQUOTAGUARD",
            "DurumWheat_DigestQuotaGuard",
            75,
            1,
            1.15,
            94.0,
            "DigestQuotaGuard_ReeferTrunkLine_cost_per_alert_Lot105"
        ));
        return rows;
    }

    public double computeDigestQuotaGuardSmsBurstBudgetYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DigestQuotaGuard.sms_burst_budget");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDigestQuotaGuardDedupeAlert10mYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DigestQuotaGuard.dedupe_alert_10m");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDigestQuotaGuardChannelPrefSyncYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DigestQuotaGuard.channel_pref_sync");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDigestQuotaGuardDeadSimSuppressYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DigestQuotaGuard.dead_sim_suppress");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDigestQuotaGuardCostPerAlertYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DigestQuotaGuard.cost_per_alert");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
