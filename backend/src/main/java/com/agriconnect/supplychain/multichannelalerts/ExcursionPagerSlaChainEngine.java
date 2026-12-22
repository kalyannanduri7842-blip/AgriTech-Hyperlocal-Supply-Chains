package com.agriconnect.supplychain.multichannelalerts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ExcursionPagerSlaChainEngine {

    public record ExcursionPagerSlaControlSpec(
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

    public record ExcursionPagerSlaComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ExcursionPagerSlaControlSpec> exceptionsFound
    ) {}

    private final Map<String, ExcursionPagerSlaControlSpec> specLedger = new LinkedHashMap<>();

    public ExcursionPagerSlaChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ExcursionPagerSlaControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ExcursionPagerSlaComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ExcursionPagerSlaControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ExcursionPagerSlaComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ExcursionPagerSlaControlSpec> loadHarvestStageSpecs() {
        List<ExcursionPagerSlaControlSpec> rows = new ArrayList<>(22);
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_001",
            "p1_ammonia_call_fpoaggregation",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            48,
            2,
            1.15,
            96.4,
            "ExcursionPagerSla_FpoAggregation_p1_ammonia_call_Lot001"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_002",
            "p2_temp_drift_5m_packhouseline",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            76,
            3,
            1.3,
            93.0,
            "ExcursionPagerSla_PackhouseLine_p2_temp_drift_5m_Lot002"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_003",
            "esc_chain_hub_mgr_reefertrunkline",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            119,
            4,
            1.45,
            89.2,
            "ExcursionPagerSla_ReeferTrunkLine_esc_chain_hub_mgr_Lot003"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_004",
            "ack_snooze_15m_hyperlocaldarkstore",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            172,
            5,
            1.6,
            84.7,
            "ExcursionPagerSla_HyperlocalDarkStore_ack_snooze_15m_Lot004"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_005",
            "incident_auto_open_horecakitchensupply",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            235,
            1,
            1.75,
            80.2,
            "ExcursionPagerSla_HorecaKitchenSupply_incident_auto_open_Lot005"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_006",
            "p1_ammonia_call_mandispotauction",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            48,
            2,
            1.9,
            97.0,
            "ExcursionPagerSla_MandiSpotAuction_p1_ammonia_call_Lot006"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_007",
            "p2_temp_drift_5m_pulpprocessingdiv",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            66,
            3,
            2.05,
            96.4,
            "ExcursionPagerSla_PulpProcessingDiv_p2_temp_drift_5m_Lot007"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_008",
            "esc_chain_hub_mgr_villagecollection",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            94,
            4,
            1.0,
            93.0,
            "ExcursionPagerSla_VillageCollection_esc_chain_hub_mgr_Lot008"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_009",
            "ack_snooze_15m_hydrocoolingbay",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            137,
            5,
            1.15,
            89.2,
            "ExcursionPagerSla_HydroCoolingBay_ack_snooze_15m_Lot009"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_010",
            "incident_auto_open_controlledatmos",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            190,
            1,
            1.3,
            84.7,
            "ExcursionPagerSla_ControlledAtmos_incident_auto_open_Lot010"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_011",
            "p1_ammonia_call_citycrossdock",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            253,
            2,
            1.45,
            80.2,
            "ExcursionPagerSla_CityCrossDock_p1_ammonia_call_Lot011"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_012",
            "p2_temp_drift_5m_kiranamorningdrop",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            66,
            3,
            1.6,
            97.0,
            "ExcursionPagerSla_KiranaMorningDrop_p2_temp_drift_5m_Lot012"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_013",
            "esc_chain_hub_mgr_directharvestbox",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            84,
            4,
            1.75,
            96.4,
            "ExcursionPagerSla_DirectHarvestBox_esc_chain_hub_mgr_Lot013"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_014",
            "ack_snooze_15m_exportphytolane",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            112,
            5,
            1.9,
            93.0,
            "ExcursionPagerSla_ExportPhytoLane_ack_snooze_15m_Lot014"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_015",
            "incident_auto_open_foodbankrecovery",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            155,
            1,
            2.05,
            89.2,
            "ExcursionPagerSla_FoodBankRecovery_incident_auto_open_Lot015"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_016",
            "p1_ammonia_call_fpoaggregation",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            208,
            2,
            1.0,
            84.7,
            "ExcursionPagerSla_FpoAggregation_p1_ammonia_call_Lot016"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_017",
            "p2_temp_drift_5m_packhouseline",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            271,
            3,
            1.15,
            80.2,
            "ExcursionPagerSla_PackhouseLine_p2_temp_drift_5m_Lot017"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_018",
            "esc_chain_hub_mgr_reefertrunkline",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            84,
            4,
            1.3,
            97.0,
            "ExcursionPagerSla_ReeferTrunkLine_esc_chain_hub_mgr_Lot018"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_019",
            "ack_snooze_15m_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            45,
            5,
            1.45,
            96.4,
            "ExcursionPagerSla_HyperlocalDarkStore_ack_snooze_15m_Lot019"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_020",
            "incident_auto_open_horecakitchensupply",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            73,
            1,
            1.6,
            93.0,
            "ExcursionPagerSla_HorecaKitchenSupply_incident_auto_open_Lot020"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_021",
            "p1_ammonia_call_mandispotauction",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            116,
            2,
            1.75,
            89.2,
            "ExcursionPagerSla_MandiSpotAuction_p1_ammonia_call_Lot021"
        ));
        return rows;
    }

    private static List<ExcursionPagerSlaControlSpec> loadSortingStageSpecs() {
        List<ExcursionPagerSlaControlSpec> rows = new ArrayList<>(22);
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_022",
            "p2_temp_drift_5m_hyperlocaldarkstore",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "TableGrapes_ExcursionPagerSla",
            229,
            3,
            1.9,
            81.4,
            "ExcursionPagerSla_HyperlocalDarkStore_p2_temp_drift_5m_Lot022"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_023",
            "esc_chain_hub_mgr_horecakitchensupply",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "HighOilGroundnut_ExcursionPagerSla",
            42,
            4,
            2.05,
            93.2,
            "ExcursionPagerSla_HorecaKitchenSupply_esc_chain_hub_mgr_Lot023"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_024",
            "ack_snooze_15m_mandispotauction",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "LeafyGreens_ExcursionPagerSla",
            60,
            5,
            1.0,
            97.0,
            "ExcursionPagerSla_MandiSpotAuction_ack_snooze_15m_Lot024"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_025",
            "incident_auto_open_pulpprocessingdiv",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "BasmatiPaddy_ExcursionPagerSla",
            88,
            1,
            1.15,
            94.2,
            "ExcursionPagerSla_PulpProcessingDiv_incident_auto_open_Lot025"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_026",
            "p1_ammonia_call_villagecollection",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "ExoticBerries_ExcursionPagerSla",
            131,
            2,
            1.3,
            90.4,
            "ExcursionPagerSla_VillageCollection_p1_ammonia_call_Lot026"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_027",
            "p2_temp_drift_5m_hydrocoolingbay",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "TableGrapes_ExcursionPagerSla",
            184,
            3,
            1.45,
            85.9,
            "ExcursionPagerSla_HydroCoolingBay_p2_temp_drift_5m_Lot027"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_028",
            "esc_chain_hub_mgr_controlledatmos",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "HighOilGroundnut_ExcursionPagerSla",
            247,
            4,
            1.6,
            81.4,
            "ExcursionPagerSla_ControlledAtmos_esc_chain_hub_mgr_Lot028"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_029",
            "ack_snooze_15m_citycrossdock",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "LeafyGreens_ExcursionPagerSla",
            60,
            5,
            1.75,
            93.2,
            "ExcursionPagerSla_CityCrossDock_ack_snooze_15m_Lot029"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_030",
            "incident_auto_open_kiranamorningdrop",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "BasmatiPaddy_ExcursionPagerSla",
            78,
            1,
            1.9,
            97.0,
            "ExcursionPagerSla_KiranaMorningDrop_incident_auto_open_Lot030"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_031",
            "p1_ammonia_call_directharvestbox",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "ExoticBerries_ExcursionPagerSla",
            106,
            2,
            2.05,
            94.2,
            "ExcursionPagerSla_DirectHarvestBox_p1_ammonia_call_Lot031"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_032",
            "p2_temp_drift_5m_exportphytolane",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "TableGrapes_ExcursionPagerSla",
            149,
            3,
            1.0,
            90.4,
            "ExcursionPagerSla_ExportPhytoLane_p2_temp_drift_5m_Lot032"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_033",
            "esc_chain_hub_mgr_foodbankrecovery",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "HighOilGroundnut_ExcursionPagerSla",
            202,
            4,
            1.15,
            85.9,
            "ExcursionPagerSla_FoodBankRecovery_esc_chain_hub_mgr_Lot033"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_034",
            "ack_snooze_15m_fpoaggregation",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "LeafyGreens_ExcursionPagerSla",
            265,
            5,
            1.3,
            81.4,
            "ExcursionPagerSla_FpoAggregation_ack_snooze_15m_Lot034"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_035",
            "incident_auto_open_packhouseline",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "BasmatiPaddy_ExcursionPagerSla",
            78,
            1,
            1.45,
            93.2,
            "ExcursionPagerSla_PackhouseLine_incident_auto_open_Lot035"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_036",
            "p1_ammonia_call_reefertrunkline",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "ExoticBerries_ExcursionPagerSla",
            96,
            2,
            1.6,
            97.0,
            "ExcursionPagerSla_ReeferTrunkLine_p1_ammonia_call_Lot036"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_037",
            "p2_temp_drift_5m_hyperlocaldarkstore",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "TableGrapes_ExcursionPagerSla",
            124,
            3,
            1.75,
            94.2,
            "ExcursionPagerSla_HyperlocalDarkStore_p2_temp_drift_5m_Lot037"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_038",
            "esc_chain_hub_mgr_horecakitchensupply",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "HighOilGroundnut_ExcursionPagerSla",
            110,
            4,
            1.9,
            90.4,
            "ExcursionPagerSla_HorecaKitchenSupply_esc_chain_hub_mgr_Lot038"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_039",
            "ack_snooze_15m_mandispotauction",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "LeafyGreens_ExcursionPagerSla",
            163,
            5,
            2.05,
            85.9,
            "ExcursionPagerSla_MandiSpotAuction_ack_snooze_15m_Lot039"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_040",
            "incident_auto_open_pulpprocessingdiv",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "BasmatiPaddy_ExcursionPagerSla",
            226,
            1,
            1.0,
            81.4,
            "ExcursionPagerSla_PulpProcessingDiv_incident_auto_open_Lot040"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_041",
            "p1_ammonia_call_villagecollection",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "ExoticBerries_ExcursionPagerSla",
            39,
            2,
            1.15,
            93.2,
            "ExcursionPagerSla_VillageCollection_p1_ammonia_call_Lot041"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_042",
            "p2_temp_drift_5m_hydrocoolingbay",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "TableGrapes_ExcursionPagerSla",
            57,
            3,
            1.3,
            97.0,
            "ExcursionPagerSla_HydroCoolingBay_p2_temp_drift_5m_Lot042"
        ));
        return rows;
    }

    private static List<ExcursionPagerSlaControlSpec> loadColdTransitStageSpecs() {
        List<ExcursionPagerSlaControlSpec> rows = new ArrayList<>(22);
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_043",
            "esc_chain_hub_mgr_pulpprocessingdiv",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            125,
            4,
            1.45,
            91.6,
            "ExcursionPagerSla_PulpProcessingDiv_esc_chain_hub_mgr_Lot043"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_044",
            "ack_snooze_15m_villagecollection",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            178,
            5,
            1.6,
            87.1,
            "ExcursionPagerSla_VillageCollection_ack_snooze_15m_Lot044"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_045",
            "incident_auto_open_hydrocoolingbay",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            241,
            1,
            1.75,
            82.6,
            "ExcursionPagerSla_HydroCoolingBay_incident_auto_open_Lot045"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_046",
            "p1_ammonia_call_controlledatmos",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            54,
            2,
            1.9,
            94.4,
            "ExcursionPagerSla_ControlledAtmos_p1_ammonia_call_Lot046"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_047",
            "p2_temp_drift_5m_citycrossdock",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            72,
            3,
            2.05,
            91.6,
            "ExcursionPagerSla_CityCrossDock_p2_temp_drift_5m_Lot047"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_048",
            "esc_chain_hub_mgr_kiranamorningdrop",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            100,
            4,
            1.0,
            95.4,
            "ExcursionPagerSla_KiranaMorningDrop_esc_chain_hub_mgr_Lot048"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_049",
            "ack_snooze_15m_directharvestbox",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            143,
            5,
            1.15,
            91.6,
            "ExcursionPagerSla_DirectHarvestBox_ack_snooze_15m_Lot049"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_050",
            "incident_auto_open_exportphytolane",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            196,
            1,
            1.3,
            87.1,
            "ExcursionPagerSla_ExportPhytoLane_incident_auto_open_Lot050"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_051",
            "p1_ammonia_call_foodbankrecovery",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            259,
            2,
            1.45,
            82.6,
            "ExcursionPagerSla_FoodBankRecovery_p1_ammonia_call_Lot051"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_052",
            "p2_temp_drift_5m_fpoaggregation",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            72,
            3,
            1.6,
            94.4,
            "ExcursionPagerSla_FpoAggregation_p2_temp_drift_5m_Lot052"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_053",
            "esc_chain_hub_mgr_packhouseline",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            90,
            4,
            1.75,
            91.6,
            "ExcursionPagerSla_PackhouseLine_esc_chain_hub_mgr_Lot053"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_054",
            "ack_snooze_15m_reefertrunkline",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            118,
            5,
            1.9,
            95.4,
            "ExcursionPagerSla_ReeferTrunkLine_ack_snooze_15m_Lot054"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_055",
            "incident_auto_open_hyperlocaldarkstore",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            161,
            1,
            2.05,
            91.6,
            "ExcursionPagerSla_HyperlocalDarkStore_incident_auto_open_Lot055"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_056",
            "p1_ammonia_call_horecakitchensupply",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            214,
            2,
            1.0,
            87.1,
            "ExcursionPagerSla_HorecaKitchenSupply_p1_ammonia_call_Lot056"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_057",
            "p2_temp_drift_5m_mandispotauction",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            220,
            3,
            1.15,
            82.6,
            "ExcursionPagerSla_MandiSpotAuction_p2_temp_drift_5m_Lot057"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_058",
            "esc_chain_hub_mgr_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            33,
            4,
            1.3,
            94.4,
            "ExcursionPagerSla_PulpProcessingDiv_esc_chain_hub_mgr_Lot058"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_059",
            "ack_snooze_15m_villagecollection",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            51,
            5,
            1.45,
            91.6,
            "ExcursionPagerSla_VillageCollection_ack_snooze_15m_Lot059"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_060",
            "incident_auto_open_hydrocoolingbay",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            79,
            1,
            1.6,
            95.4,
            "ExcursionPagerSla_HydroCoolingBay_incident_auto_open_Lot060"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_061",
            "p1_ammonia_call_controlledatmos",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            122,
            2,
            1.75,
            91.6,
            "ExcursionPagerSla_ControlledAtmos_p1_ammonia_call_Lot061"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_062",
            "p2_temp_drift_5m_citycrossdock",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            175,
            3,
            1.9,
            87.1,
            "ExcursionPagerSla_CityCrossDock_p2_temp_drift_5m_Lot062"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_063",
            "esc_chain_hub_mgr_kiranamorningdrop",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            238,
            4,
            2.05,
            82.6,
            "ExcursionPagerSla_KiranaMorningDrop_esc_chain_hub_mgr_Lot063"
        ));
        return rows;
    }

    private static List<ExcursionPagerSlaControlSpec> loadDarkStoreStageSpecs() {
        List<ExcursionPagerSlaControlSpec> rows = new ArrayList<>(22);
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_064",
            "ack_snooze_15m_controlledatmos",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "BasmatiPaddy_ExcursionPagerSla",
            66,
            5,
            1.0,
            92.8,
            "ExcursionPagerSla_ControlledAtmos_ack_snooze_15m_Lot064"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_065",
            "incident_auto_open_citycrossdock",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "ExoticBerries_ExcursionPagerSla",
            94,
            1,
            1.15,
            89.4,
            "ExcursionPagerSla_CityCrossDock_incident_auto_open_Lot065"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_066",
            "p1_ammonia_call_kiranamorningdrop",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "TableGrapes_ExcursionPagerSla",
            137,
            2,
            1.3,
            92.8,
            "ExcursionPagerSla_KiranaMorningDrop_p1_ammonia_call_Lot066"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_067",
            "p2_temp_drift_5m_directharvestbox",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "HighOilGroundnut_ExcursionPagerSla",
            190,
            3,
            1.45,
            88.3,
            "ExcursionPagerSla_DirectHarvestBox_p2_temp_drift_5m_Lot067"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_068",
            "esc_chain_hub_mgr_exportphytolane",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "LeafyGreens_ExcursionPagerSla",
            253,
            4,
            1.6,
            83.8,
            "ExcursionPagerSla_ExportPhytoLane_esc_chain_hub_mgr_Lot068"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_069",
            "ack_snooze_15m_foodbankrecovery",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "BasmatiPaddy_ExcursionPagerSla",
            66,
            5,
            1.75,
            95.6,
            "ExcursionPagerSla_FoodBankRecovery_ack_snooze_15m_Lot069"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_070",
            "incident_auto_open_fpoaggregation",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "ExoticBerries_ExcursionPagerSla",
            84,
            1,
            1.9,
            92.8,
            "ExcursionPagerSla_FpoAggregation_incident_auto_open_Lot070"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_071",
            "p1_ammonia_call_packhouseline",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "TableGrapes_ExcursionPagerSla",
            112,
            2,
            2.05,
            89.4,
            "ExcursionPagerSla_PackhouseLine_p1_ammonia_call_Lot071"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_072",
            "p2_temp_drift_5m_reefertrunkline",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "HighOilGroundnut_ExcursionPagerSla",
            155,
            3,
            1.0,
            92.8,
            "ExcursionPagerSla_ReeferTrunkLine_p2_temp_drift_5m_Lot072"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_073",
            "esc_chain_hub_mgr_hyperlocaldarkstore",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "LeafyGreens_ExcursionPagerSla",
            208,
            4,
            1.15,
            88.3,
            "ExcursionPagerSla_HyperlocalDarkStore_esc_chain_hub_mgr_Lot073"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_074",
            "ack_snooze_15m_horecakitchensupply",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "BasmatiPaddy_ExcursionPagerSla",
            271,
            5,
            1.3,
            83.8,
            "ExcursionPagerSla_HorecaKitchenSupply_ack_snooze_15m_Lot074"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_075",
            "incident_auto_open_mandispotauction",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "ExoticBerries_ExcursionPagerSla",
            84,
            1,
            1.45,
            95.6,
            "ExcursionPagerSla_MandiSpotAuction_incident_auto_open_Lot075"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_076",
            "p1_ammonia_call_pulpprocessingdiv",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "TableGrapes_ExcursionPagerSla",
            45,
            2,
            1.6,
            92.8,
            "ExcursionPagerSla_PulpProcessingDiv_p1_ammonia_call_Lot076"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_077",
            "p2_temp_drift_5m_villagecollection",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "HighOilGroundnut_ExcursionPagerSla",
            73,
            3,
            1.75,
            89.4,
            "ExcursionPagerSla_VillageCollection_p2_temp_drift_5m_Lot077"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_078",
            "esc_chain_hub_mgr_hydrocoolingbay",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "LeafyGreens_ExcursionPagerSla",
            116,
            4,
            1.9,
            92.8,
            "ExcursionPagerSla_HydroCoolingBay_esc_chain_hub_mgr_Lot078"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_079",
            "ack_snooze_15m_controlledatmos",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "BasmatiPaddy_ExcursionPagerSla",
            169,
            5,
            2.05,
            88.3,
            "ExcursionPagerSla_ControlledAtmos_ack_snooze_15m_Lot079"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_080",
            "incident_auto_open_citycrossdock",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "ExoticBerries_ExcursionPagerSla",
            232,
            1,
            1.0,
            83.8,
            "ExcursionPagerSla_CityCrossDock_incident_auto_open_Lot080"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_081",
            "p1_ammonia_call_kiranamorningdrop",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "TableGrapes_ExcursionPagerSla",
            45,
            2,
            1.15,
            95.6,
            "ExcursionPagerSla_KiranaMorningDrop_p1_ammonia_call_Lot081"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_082",
            "p2_temp_drift_5m_directharvestbox",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "HighOilGroundnut_ExcursionPagerSla",
            63,
            3,
            1.3,
            92.8,
            "ExcursionPagerSla_DirectHarvestBox_p2_temp_drift_5m_Lot082"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_083",
            "esc_chain_hub_mgr_exportphytolane",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "LeafyGreens_ExcursionPagerSla",
            91,
            4,
            1.45,
            89.4,
            "ExcursionPagerSla_ExportPhytoLane_esc_chain_hub_mgr_Lot083"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_084",
            "ack_snooze_15m_foodbankrecovery",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "BasmatiPaddy_ExcursionPagerSla",
            134,
            5,
            1.6,
            92.8,
            "ExcursionPagerSla_FoodBankRecovery_ack_snooze_15m_Lot084"
        ));
        return rows;
    }

    private static List<ExcursionPagerSlaControlSpec> loadSettlementStageSpecs() {
        List<ExcursionPagerSlaControlSpec> rows = new ArrayList<>(22);
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_085",
            "incident_auto_open_directharvestbox",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            247,
            1,
            1.75,
            85.0,
            "ExcursionPagerSla_DirectHarvestBox_incident_auto_open_Lot085"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_086",
            "p1_ammonia_call_exportphytolane",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            60,
            2,
            1.9,
            96.8,
            "ExcursionPagerSla_ExportPhytoLane_p1_ammonia_call_Lot086"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_087",
            "p2_temp_drift_5m_foodbankrecovery",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            78,
            3,
            2.05,
            94.0,
            "ExcursionPagerSla_FoodBankRecovery_p2_temp_drift_5m_Lot087"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_088",
            "esc_chain_hub_mgr_fpoaggregation",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            106,
            4,
            1.0,
            90.6,
            "ExcursionPagerSla_FpoAggregation_esc_chain_hub_mgr_Lot088"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_089",
            "ack_snooze_15m_packhouseline",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            149,
            5,
            1.15,
            86.8,
            "ExcursionPagerSla_PackhouseLine_ack_snooze_15m_Lot089"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_090",
            "incident_auto_open_reefertrunkline",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            202,
            1,
            1.3,
            89.5,
            "ExcursionPagerSla_ReeferTrunkLine_incident_auto_open_Lot090"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_091",
            "p1_ammonia_call_hyperlocaldarkstore",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            265,
            2,
            1.45,
            85.0,
            "ExcursionPagerSla_HyperlocalDarkStore_p1_ammonia_call_Lot091"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_092",
            "p2_temp_drift_5m_horecakitchensupply",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            78,
            3,
            1.6,
            96.8,
            "ExcursionPagerSla_HorecaKitchenSupply_p2_temp_drift_5m_Lot092"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_093",
            "esc_chain_hub_mgr_mandispotauction",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            96,
            4,
            1.75,
            94.0,
            "ExcursionPagerSla_MandiSpotAuction_esc_chain_hub_mgr_Lot093"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_094",
            "ack_snooze_15m_pulpprocessingdiv",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            124,
            5,
            1.9,
            90.6,
            "ExcursionPagerSla_PulpProcessingDiv_ack_snooze_15m_Lot094"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_095",
            "incident_auto_open_villagecollection",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            110,
            1,
            2.05,
            86.8,
            "ExcursionPagerSla_VillageCollection_incident_auto_open_Lot095"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_096",
            "p1_ammonia_call_hydrocoolingbay",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            163,
            2,
            1.0,
            89.5,
            "ExcursionPagerSla_HydroCoolingBay_p1_ammonia_call_Lot096"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_097",
            "p2_temp_drift_5m_controlledatmos",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            226,
            3,
            1.15,
            85.0,
            "ExcursionPagerSla_ControlledAtmos_p2_temp_drift_5m_Lot097"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_098",
            "esc_chain_hub_mgr_citycrossdock",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            39,
            4,
            1.3,
            96.8,
            "ExcursionPagerSla_CityCrossDock_esc_chain_hub_mgr_Lot098"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_099",
            "ack_snooze_15m_kiranamorningdrop",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            57,
            5,
            1.45,
            94.0,
            "ExcursionPagerSla_KiranaMorningDrop_ack_snooze_15m_Lot099"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_100",
            "incident_auto_open_directharvestbox",
            "UPI_T1_SETTLE_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            85,
            1,
            1.6,
            90.6,
            "ExcursionPagerSla_DirectHarvestBox_incident_auto_open_Lot100"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p1_ammonia_call_101",
            "p1_ammonia_call_exportphytolane",
            "IOT_LORA_POLL_EXCURSIONPAGERSLA",
            "SpiceCardamom_ExcursionPagerSla",
            128,
            2,
            1.75,
            86.8,
            "ExcursionPagerSla_ExportPhytoLane_p1_ammonia_call_Lot101"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_p2_temp_drift_5m_102",
            "p2_temp_drift_5m_foodbankrecovery",
            "VRP_MILK_RUN_EXCURSIONPAGERSLA",
            "CitrusOrchards_ExcursionPagerSla",
            181,
            3,
            1.9,
            89.5,
            "ExcursionPagerSla_FoodBankRecovery_p2_temp_drift_5m_Lot102"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_esc_chain_hub_mgr_103",
            "esc_chain_hub_mgr_fpoaggregation",
            "COA_MRL_ASSAY_EXCURSIONPAGERSLA",
            "A2DairyColdChain_ExcursionPagerSla",
            244,
            4,
            2.05,
            85.0,
            "ExcursionPagerSla_FpoAggregation_esc_chain_hub_mgr_Lot103"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_ack_snooze_15m_104",
            "ack_snooze_15m_packhouseline",
            "COLD_CHAIN_2_4C_EXCURSIONPAGERSLA",
            "SolanaceousVeg_ExcursionPagerSla",
            57,
            5,
            1.0,
            96.8,
            "ExcursionPagerSla_PackhouseLine_ack_snooze_15m_Lot104"
        ));
        rows.add(new ExcursionPagerSlaControlSpec(
            "ac_excursion_pager_sla_incident_auto_open_105",
            "incident_auto_open_reefertrunkline",
            "FEFO_LOT_LOCK_EXCURSIONPAGERSLA",
            "DurumWheat_ExcursionPagerSla",
            75,
            1,
            1.15,
            94.0,
            "ExcursionPagerSla_ReeferTrunkLine_incident_auto_open_Lot105"
        ));
        return rows;
    }

    public double computeExcursionPagerSlaP1AmmoniaCallYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ExcursionPagerSla.p1_ammonia_call");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeExcursionPagerSlaP2TempDrift5mYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ExcursionPagerSla.p2_temp_drift_5m");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeExcursionPagerSlaEscChainHubMgrYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ExcursionPagerSla.esc_chain_hub_mgr");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeExcursionPagerSlaAckSnooze15mYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ExcursionPagerSla.ack_snooze_15m");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeExcursionPagerSlaIncidentAutoOpenYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ExcursionPagerSla.incident_auto_open");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
