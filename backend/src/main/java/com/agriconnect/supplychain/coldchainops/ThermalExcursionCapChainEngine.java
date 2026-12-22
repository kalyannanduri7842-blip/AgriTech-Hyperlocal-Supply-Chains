package com.agriconnect.supplychain.coldchainops;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ThermalExcursionCapChainEngine {

    public record ThermalExcursionCapControlSpec(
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

    public record ThermalExcursionCapComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ThermalExcursionCapControlSpec> exceptionsFound
    ) {}

    private final Map<String, ThermalExcursionCapControlSpec> specLedger = new LinkedHashMap<>();

    public ThermalExcursionCapChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ThermalExcursionCapControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ThermalExcursionCapComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ThermalExcursionCapControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ThermalExcursionCapComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ThermalExcursionCapControlSpec> loadHarvestStageSpecs() {
        List<ThermalExcursionCapControlSpec> rows = new ArrayList<>(22);
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_001",
            "degree_hour_breach_fpoaggregation",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            48,
            2,
            1.15,
            96.4,
            "ThermalExcursionCap_FpoAggregation_degree_hour_breach_Lot001"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_002",
            "door_open_180s_alm_packhouseline",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            76,
            3,
            1.3,
            93.0,
            "ThermalExcursionCap_PackhouseLine_door_open_180s_alm_Lot002"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_003",
            "defrost_spike_mask_reefertrunkline",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            119,
            4,
            1.45,
            89.2,
            "ThermalExcursionCap_ReeferTrunkLine_defrost_spike_mask_Lot003"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_004",
            "vaccine_grade_2_8c_hyperlocaldarkstore",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            172,
            5,
            1.6,
            84.7,
            "ThermalExcursionCap_HyperlocalDarkStore_vaccine_grade_2_8c_Lot004"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_005",
            "claim_evidence_log_horecakitchensupply",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            235,
            1,
            1.75,
            80.2,
            "ThermalExcursionCap_HorecaKitchenSupply_claim_evidence_log_Lot005"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_006",
            "degree_hour_breach_mandispotauction",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            48,
            2,
            1.9,
            97.0,
            "ThermalExcursionCap_MandiSpotAuction_degree_hour_breach_Lot006"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_007",
            "door_open_180s_alm_pulpprocessingdiv",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            66,
            3,
            2.05,
            96.4,
            "ThermalExcursionCap_PulpProcessingDiv_door_open_180s_alm_Lot007"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_008",
            "defrost_spike_mask_villagecollection",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            94,
            4,
            1.0,
            93.0,
            "ThermalExcursionCap_VillageCollection_defrost_spike_mask_Lot008"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_009",
            "vaccine_grade_2_8c_hydrocoolingbay",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            137,
            5,
            1.15,
            89.2,
            "ThermalExcursionCap_HydroCoolingBay_vaccine_grade_2_8c_Lot009"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_010",
            "claim_evidence_log_controlledatmos",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            190,
            1,
            1.3,
            84.7,
            "ThermalExcursionCap_ControlledAtmos_claim_evidence_log_Lot010"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_011",
            "degree_hour_breach_citycrossdock",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            253,
            2,
            1.45,
            80.2,
            "ThermalExcursionCap_CityCrossDock_degree_hour_breach_Lot011"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_012",
            "door_open_180s_alm_kiranamorningdrop",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            66,
            3,
            1.6,
            97.0,
            "ThermalExcursionCap_KiranaMorningDrop_door_open_180s_alm_Lot012"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_013",
            "defrost_spike_mask_directharvestbox",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            84,
            4,
            1.75,
            96.4,
            "ThermalExcursionCap_DirectHarvestBox_defrost_spike_mask_Lot013"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_014",
            "vaccine_grade_2_8c_exportphytolane",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            112,
            5,
            1.9,
            93.0,
            "ThermalExcursionCap_ExportPhytoLane_vaccine_grade_2_8c_Lot014"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_015",
            "claim_evidence_log_foodbankrecovery",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            155,
            1,
            2.05,
            89.2,
            "ThermalExcursionCap_FoodBankRecovery_claim_evidence_log_Lot015"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_016",
            "degree_hour_breach_fpoaggregation",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            208,
            2,
            1.0,
            84.7,
            "ThermalExcursionCap_FpoAggregation_degree_hour_breach_Lot016"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_017",
            "door_open_180s_alm_packhouseline",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            271,
            3,
            1.15,
            80.2,
            "ThermalExcursionCap_PackhouseLine_door_open_180s_alm_Lot017"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_018",
            "defrost_spike_mask_reefertrunkline",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            84,
            4,
            1.3,
            97.0,
            "ThermalExcursionCap_ReeferTrunkLine_defrost_spike_mask_Lot018"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_019",
            "vaccine_grade_2_8c_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            45,
            5,
            1.45,
            96.4,
            "ThermalExcursionCap_HyperlocalDarkStore_vaccine_grade_2_8c_Lot019"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_020",
            "claim_evidence_log_horecakitchensupply",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            73,
            1,
            1.6,
            93.0,
            "ThermalExcursionCap_HorecaKitchenSupply_claim_evidence_log_Lot020"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_021",
            "degree_hour_breach_mandispotauction",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            116,
            2,
            1.75,
            89.2,
            "ThermalExcursionCap_MandiSpotAuction_degree_hour_breach_Lot021"
        ));
        return rows;
    }

    private static List<ThermalExcursionCapControlSpec> loadSortingStageSpecs() {
        List<ThermalExcursionCapControlSpec> rows = new ArrayList<>(22);
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_022",
            "door_open_180s_alm_hyperlocaldarkstore",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "TableGrapes_ThermalExcursionCap",
            229,
            3,
            1.9,
            81.4,
            "ThermalExcursionCap_HyperlocalDarkStore_door_open_180s_alm_Lot022"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_023",
            "defrost_spike_mask_horecakitchensupply",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "HighOilGroundnut_ThermalExcursionCap",
            42,
            4,
            2.05,
            93.2,
            "ThermalExcursionCap_HorecaKitchenSupply_defrost_spike_mask_Lot023"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_024",
            "vaccine_grade_2_8c_mandispotauction",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "LeafyGreens_ThermalExcursionCap",
            60,
            5,
            1.0,
            97.0,
            "ThermalExcursionCap_MandiSpotAuction_vaccine_grade_2_8c_Lot024"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_025",
            "claim_evidence_log_pulpprocessingdiv",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "BasmatiPaddy_ThermalExcursionCap",
            88,
            1,
            1.15,
            94.2,
            "ThermalExcursionCap_PulpProcessingDiv_claim_evidence_log_Lot025"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_026",
            "degree_hour_breach_villagecollection",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "ExoticBerries_ThermalExcursionCap",
            131,
            2,
            1.3,
            90.4,
            "ThermalExcursionCap_VillageCollection_degree_hour_breach_Lot026"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_027",
            "door_open_180s_alm_hydrocoolingbay",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "TableGrapes_ThermalExcursionCap",
            184,
            3,
            1.45,
            85.9,
            "ThermalExcursionCap_HydroCoolingBay_door_open_180s_alm_Lot027"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_028",
            "defrost_spike_mask_controlledatmos",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "HighOilGroundnut_ThermalExcursionCap",
            247,
            4,
            1.6,
            81.4,
            "ThermalExcursionCap_ControlledAtmos_defrost_spike_mask_Lot028"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_029",
            "vaccine_grade_2_8c_citycrossdock",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "LeafyGreens_ThermalExcursionCap",
            60,
            5,
            1.75,
            93.2,
            "ThermalExcursionCap_CityCrossDock_vaccine_grade_2_8c_Lot029"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_030",
            "claim_evidence_log_kiranamorningdrop",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "BasmatiPaddy_ThermalExcursionCap",
            78,
            1,
            1.9,
            97.0,
            "ThermalExcursionCap_KiranaMorningDrop_claim_evidence_log_Lot030"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_031",
            "degree_hour_breach_directharvestbox",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "ExoticBerries_ThermalExcursionCap",
            106,
            2,
            2.05,
            94.2,
            "ThermalExcursionCap_DirectHarvestBox_degree_hour_breach_Lot031"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_032",
            "door_open_180s_alm_exportphytolane",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "TableGrapes_ThermalExcursionCap",
            149,
            3,
            1.0,
            90.4,
            "ThermalExcursionCap_ExportPhytoLane_door_open_180s_alm_Lot032"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_033",
            "defrost_spike_mask_foodbankrecovery",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "HighOilGroundnut_ThermalExcursionCap",
            202,
            4,
            1.15,
            85.9,
            "ThermalExcursionCap_FoodBankRecovery_defrost_spike_mask_Lot033"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_034",
            "vaccine_grade_2_8c_fpoaggregation",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "LeafyGreens_ThermalExcursionCap",
            265,
            5,
            1.3,
            81.4,
            "ThermalExcursionCap_FpoAggregation_vaccine_grade_2_8c_Lot034"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_035",
            "claim_evidence_log_packhouseline",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "BasmatiPaddy_ThermalExcursionCap",
            78,
            1,
            1.45,
            93.2,
            "ThermalExcursionCap_PackhouseLine_claim_evidence_log_Lot035"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_036",
            "degree_hour_breach_reefertrunkline",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "ExoticBerries_ThermalExcursionCap",
            96,
            2,
            1.6,
            97.0,
            "ThermalExcursionCap_ReeferTrunkLine_degree_hour_breach_Lot036"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_037",
            "door_open_180s_alm_hyperlocaldarkstore",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "TableGrapes_ThermalExcursionCap",
            124,
            3,
            1.75,
            94.2,
            "ThermalExcursionCap_HyperlocalDarkStore_door_open_180s_alm_Lot037"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_038",
            "defrost_spike_mask_horecakitchensupply",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "HighOilGroundnut_ThermalExcursionCap",
            110,
            4,
            1.9,
            90.4,
            "ThermalExcursionCap_HorecaKitchenSupply_defrost_spike_mask_Lot038"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_039",
            "vaccine_grade_2_8c_mandispotauction",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "LeafyGreens_ThermalExcursionCap",
            163,
            5,
            2.05,
            85.9,
            "ThermalExcursionCap_MandiSpotAuction_vaccine_grade_2_8c_Lot039"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_040",
            "claim_evidence_log_pulpprocessingdiv",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "BasmatiPaddy_ThermalExcursionCap",
            226,
            1,
            1.0,
            81.4,
            "ThermalExcursionCap_PulpProcessingDiv_claim_evidence_log_Lot040"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_041",
            "degree_hour_breach_villagecollection",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "ExoticBerries_ThermalExcursionCap",
            39,
            2,
            1.15,
            93.2,
            "ThermalExcursionCap_VillageCollection_degree_hour_breach_Lot041"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_042",
            "door_open_180s_alm_hydrocoolingbay",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "TableGrapes_ThermalExcursionCap",
            57,
            3,
            1.3,
            97.0,
            "ThermalExcursionCap_HydroCoolingBay_door_open_180s_alm_Lot042"
        ));
        return rows;
    }

    private static List<ThermalExcursionCapControlSpec> loadColdTransitStageSpecs() {
        List<ThermalExcursionCapControlSpec> rows = new ArrayList<>(22);
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_043",
            "defrost_spike_mask_pulpprocessingdiv",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            125,
            4,
            1.45,
            91.6,
            "ThermalExcursionCap_PulpProcessingDiv_defrost_spike_mask_Lot043"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_044",
            "vaccine_grade_2_8c_villagecollection",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            178,
            5,
            1.6,
            87.1,
            "ThermalExcursionCap_VillageCollection_vaccine_grade_2_8c_Lot044"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_045",
            "claim_evidence_log_hydrocoolingbay",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            241,
            1,
            1.75,
            82.6,
            "ThermalExcursionCap_HydroCoolingBay_claim_evidence_log_Lot045"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_046",
            "degree_hour_breach_controlledatmos",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            54,
            2,
            1.9,
            94.4,
            "ThermalExcursionCap_ControlledAtmos_degree_hour_breach_Lot046"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_047",
            "door_open_180s_alm_citycrossdock",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            72,
            3,
            2.05,
            91.6,
            "ThermalExcursionCap_CityCrossDock_door_open_180s_alm_Lot047"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_048",
            "defrost_spike_mask_kiranamorningdrop",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            100,
            4,
            1.0,
            95.4,
            "ThermalExcursionCap_KiranaMorningDrop_defrost_spike_mask_Lot048"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_049",
            "vaccine_grade_2_8c_directharvestbox",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            143,
            5,
            1.15,
            91.6,
            "ThermalExcursionCap_DirectHarvestBox_vaccine_grade_2_8c_Lot049"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_050",
            "claim_evidence_log_exportphytolane",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            196,
            1,
            1.3,
            87.1,
            "ThermalExcursionCap_ExportPhytoLane_claim_evidence_log_Lot050"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_051",
            "degree_hour_breach_foodbankrecovery",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            259,
            2,
            1.45,
            82.6,
            "ThermalExcursionCap_FoodBankRecovery_degree_hour_breach_Lot051"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_052",
            "door_open_180s_alm_fpoaggregation",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            72,
            3,
            1.6,
            94.4,
            "ThermalExcursionCap_FpoAggregation_door_open_180s_alm_Lot052"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_053",
            "defrost_spike_mask_packhouseline",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            90,
            4,
            1.75,
            91.6,
            "ThermalExcursionCap_PackhouseLine_defrost_spike_mask_Lot053"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_054",
            "vaccine_grade_2_8c_reefertrunkline",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            118,
            5,
            1.9,
            95.4,
            "ThermalExcursionCap_ReeferTrunkLine_vaccine_grade_2_8c_Lot054"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_055",
            "claim_evidence_log_hyperlocaldarkstore",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            161,
            1,
            2.05,
            91.6,
            "ThermalExcursionCap_HyperlocalDarkStore_claim_evidence_log_Lot055"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_056",
            "degree_hour_breach_horecakitchensupply",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            214,
            2,
            1.0,
            87.1,
            "ThermalExcursionCap_HorecaKitchenSupply_degree_hour_breach_Lot056"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_057",
            "door_open_180s_alm_mandispotauction",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            220,
            3,
            1.15,
            82.6,
            "ThermalExcursionCap_MandiSpotAuction_door_open_180s_alm_Lot057"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_058",
            "defrost_spike_mask_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            33,
            4,
            1.3,
            94.4,
            "ThermalExcursionCap_PulpProcessingDiv_defrost_spike_mask_Lot058"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_059",
            "vaccine_grade_2_8c_villagecollection",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            51,
            5,
            1.45,
            91.6,
            "ThermalExcursionCap_VillageCollection_vaccine_grade_2_8c_Lot059"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_060",
            "claim_evidence_log_hydrocoolingbay",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            79,
            1,
            1.6,
            95.4,
            "ThermalExcursionCap_HydroCoolingBay_claim_evidence_log_Lot060"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_061",
            "degree_hour_breach_controlledatmos",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            122,
            2,
            1.75,
            91.6,
            "ThermalExcursionCap_ControlledAtmos_degree_hour_breach_Lot061"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_062",
            "door_open_180s_alm_citycrossdock",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            175,
            3,
            1.9,
            87.1,
            "ThermalExcursionCap_CityCrossDock_door_open_180s_alm_Lot062"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_063",
            "defrost_spike_mask_kiranamorningdrop",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            238,
            4,
            2.05,
            82.6,
            "ThermalExcursionCap_KiranaMorningDrop_defrost_spike_mask_Lot063"
        ));
        return rows;
    }

    private static List<ThermalExcursionCapControlSpec> loadDarkStoreStageSpecs() {
        List<ThermalExcursionCapControlSpec> rows = new ArrayList<>(22);
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_064",
            "vaccine_grade_2_8c_controlledatmos",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "BasmatiPaddy_ThermalExcursionCap",
            66,
            5,
            1.0,
            92.8,
            "ThermalExcursionCap_ControlledAtmos_vaccine_grade_2_8c_Lot064"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_065",
            "claim_evidence_log_citycrossdock",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "ExoticBerries_ThermalExcursionCap",
            94,
            1,
            1.15,
            89.4,
            "ThermalExcursionCap_CityCrossDock_claim_evidence_log_Lot065"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_066",
            "degree_hour_breach_kiranamorningdrop",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "TableGrapes_ThermalExcursionCap",
            137,
            2,
            1.3,
            92.8,
            "ThermalExcursionCap_KiranaMorningDrop_degree_hour_breach_Lot066"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_067",
            "door_open_180s_alm_directharvestbox",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "HighOilGroundnut_ThermalExcursionCap",
            190,
            3,
            1.45,
            88.3,
            "ThermalExcursionCap_DirectHarvestBox_door_open_180s_alm_Lot067"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_068",
            "defrost_spike_mask_exportphytolane",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "LeafyGreens_ThermalExcursionCap",
            253,
            4,
            1.6,
            83.8,
            "ThermalExcursionCap_ExportPhytoLane_defrost_spike_mask_Lot068"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_069",
            "vaccine_grade_2_8c_foodbankrecovery",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "BasmatiPaddy_ThermalExcursionCap",
            66,
            5,
            1.75,
            95.6,
            "ThermalExcursionCap_FoodBankRecovery_vaccine_grade_2_8c_Lot069"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_070",
            "claim_evidence_log_fpoaggregation",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "ExoticBerries_ThermalExcursionCap",
            84,
            1,
            1.9,
            92.8,
            "ThermalExcursionCap_FpoAggregation_claim_evidence_log_Lot070"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_071",
            "degree_hour_breach_packhouseline",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "TableGrapes_ThermalExcursionCap",
            112,
            2,
            2.05,
            89.4,
            "ThermalExcursionCap_PackhouseLine_degree_hour_breach_Lot071"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_072",
            "door_open_180s_alm_reefertrunkline",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "HighOilGroundnut_ThermalExcursionCap",
            155,
            3,
            1.0,
            92.8,
            "ThermalExcursionCap_ReeferTrunkLine_door_open_180s_alm_Lot072"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_073",
            "defrost_spike_mask_hyperlocaldarkstore",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "LeafyGreens_ThermalExcursionCap",
            208,
            4,
            1.15,
            88.3,
            "ThermalExcursionCap_HyperlocalDarkStore_defrost_spike_mask_Lot073"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_074",
            "vaccine_grade_2_8c_horecakitchensupply",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "BasmatiPaddy_ThermalExcursionCap",
            271,
            5,
            1.3,
            83.8,
            "ThermalExcursionCap_HorecaKitchenSupply_vaccine_grade_2_8c_Lot074"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_075",
            "claim_evidence_log_mandispotauction",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "ExoticBerries_ThermalExcursionCap",
            84,
            1,
            1.45,
            95.6,
            "ThermalExcursionCap_MandiSpotAuction_claim_evidence_log_Lot075"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_076",
            "degree_hour_breach_pulpprocessingdiv",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "TableGrapes_ThermalExcursionCap",
            45,
            2,
            1.6,
            92.8,
            "ThermalExcursionCap_PulpProcessingDiv_degree_hour_breach_Lot076"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_077",
            "door_open_180s_alm_villagecollection",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "HighOilGroundnut_ThermalExcursionCap",
            73,
            3,
            1.75,
            89.4,
            "ThermalExcursionCap_VillageCollection_door_open_180s_alm_Lot077"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_078",
            "defrost_spike_mask_hydrocoolingbay",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "LeafyGreens_ThermalExcursionCap",
            116,
            4,
            1.9,
            92.8,
            "ThermalExcursionCap_HydroCoolingBay_defrost_spike_mask_Lot078"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_079",
            "vaccine_grade_2_8c_controlledatmos",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "BasmatiPaddy_ThermalExcursionCap",
            169,
            5,
            2.05,
            88.3,
            "ThermalExcursionCap_ControlledAtmos_vaccine_grade_2_8c_Lot079"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_080",
            "claim_evidence_log_citycrossdock",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "ExoticBerries_ThermalExcursionCap",
            232,
            1,
            1.0,
            83.8,
            "ThermalExcursionCap_CityCrossDock_claim_evidence_log_Lot080"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_081",
            "degree_hour_breach_kiranamorningdrop",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "TableGrapes_ThermalExcursionCap",
            45,
            2,
            1.15,
            95.6,
            "ThermalExcursionCap_KiranaMorningDrop_degree_hour_breach_Lot081"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_082",
            "door_open_180s_alm_directharvestbox",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "HighOilGroundnut_ThermalExcursionCap",
            63,
            3,
            1.3,
            92.8,
            "ThermalExcursionCap_DirectHarvestBox_door_open_180s_alm_Lot082"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_083",
            "defrost_spike_mask_exportphytolane",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "LeafyGreens_ThermalExcursionCap",
            91,
            4,
            1.45,
            89.4,
            "ThermalExcursionCap_ExportPhytoLane_defrost_spike_mask_Lot083"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_084",
            "vaccine_grade_2_8c_foodbankrecovery",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "BasmatiPaddy_ThermalExcursionCap",
            134,
            5,
            1.6,
            92.8,
            "ThermalExcursionCap_FoodBankRecovery_vaccine_grade_2_8c_Lot084"
        ));
        return rows;
    }

    private static List<ThermalExcursionCapControlSpec> loadSettlementStageSpecs() {
        List<ThermalExcursionCapControlSpec> rows = new ArrayList<>(22);
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_085",
            "claim_evidence_log_directharvestbox",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            247,
            1,
            1.75,
            85.0,
            "ThermalExcursionCap_DirectHarvestBox_claim_evidence_log_Lot085"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_086",
            "degree_hour_breach_exportphytolane",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            60,
            2,
            1.9,
            96.8,
            "ThermalExcursionCap_ExportPhytoLane_degree_hour_breach_Lot086"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_087",
            "door_open_180s_alm_foodbankrecovery",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            78,
            3,
            2.05,
            94.0,
            "ThermalExcursionCap_FoodBankRecovery_door_open_180s_alm_Lot087"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_088",
            "defrost_spike_mask_fpoaggregation",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            106,
            4,
            1.0,
            90.6,
            "ThermalExcursionCap_FpoAggregation_defrost_spike_mask_Lot088"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_089",
            "vaccine_grade_2_8c_packhouseline",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            149,
            5,
            1.15,
            86.8,
            "ThermalExcursionCap_PackhouseLine_vaccine_grade_2_8c_Lot089"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_090",
            "claim_evidence_log_reefertrunkline",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            202,
            1,
            1.3,
            89.5,
            "ThermalExcursionCap_ReeferTrunkLine_claim_evidence_log_Lot090"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_091",
            "degree_hour_breach_hyperlocaldarkstore",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            265,
            2,
            1.45,
            85.0,
            "ThermalExcursionCap_HyperlocalDarkStore_degree_hour_breach_Lot091"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_092",
            "door_open_180s_alm_horecakitchensupply",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            78,
            3,
            1.6,
            96.8,
            "ThermalExcursionCap_HorecaKitchenSupply_door_open_180s_alm_Lot092"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_093",
            "defrost_spike_mask_mandispotauction",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            96,
            4,
            1.75,
            94.0,
            "ThermalExcursionCap_MandiSpotAuction_defrost_spike_mask_Lot093"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_094",
            "vaccine_grade_2_8c_pulpprocessingdiv",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            124,
            5,
            1.9,
            90.6,
            "ThermalExcursionCap_PulpProcessingDiv_vaccine_grade_2_8c_Lot094"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_095",
            "claim_evidence_log_villagecollection",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            110,
            1,
            2.05,
            86.8,
            "ThermalExcursionCap_VillageCollection_claim_evidence_log_Lot095"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_096",
            "degree_hour_breach_hydrocoolingbay",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            163,
            2,
            1.0,
            89.5,
            "ThermalExcursionCap_HydroCoolingBay_degree_hour_breach_Lot096"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_097",
            "door_open_180s_alm_controlledatmos",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            226,
            3,
            1.15,
            85.0,
            "ThermalExcursionCap_ControlledAtmos_door_open_180s_alm_Lot097"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_098",
            "defrost_spike_mask_citycrossdock",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            39,
            4,
            1.3,
            96.8,
            "ThermalExcursionCap_CityCrossDock_defrost_spike_mask_Lot098"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_099",
            "vaccine_grade_2_8c_kiranamorningdrop",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            57,
            5,
            1.45,
            94.0,
            "ThermalExcursionCap_KiranaMorningDrop_vaccine_grade_2_8c_Lot099"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_100",
            "claim_evidence_log_directharvestbox",
            "UPI_T1_SETTLE_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            85,
            1,
            1.6,
            90.6,
            "ThermalExcursionCap_DirectHarvestBox_claim_evidence_log_Lot100"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_degree_hour_breach_101",
            "degree_hour_breach_exportphytolane",
            "IOT_LORA_POLL_THERMALEXCURSIONCAP",
            "SpiceCardamom_ThermalExcursionCap",
            128,
            2,
            1.75,
            86.8,
            "ThermalExcursionCap_ExportPhytoLane_degree_hour_breach_Lot101"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_door_open_180s_alm_102",
            "door_open_180s_alm_foodbankrecovery",
            "VRP_MILK_RUN_THERMALEXCURSIONCAP",
            "CitrusOrchards_ThermalExcursionCap",
            181,
            3,
            1.9,
            89.5,
            "ThermalExcursionCap_FoodBankRecovery_door_open_180s_alm_Lot102"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_defrost_spike_mask_103",
            "defrost_spike_mask_fpoaggregation",
            "COA_MRL_ASSAY_THERMALEXCURSIONCAP",
            "A2DairyColdChain_ThermalExcursionCap",
            244,
            4,
            2.05,
            85.0,
            "ThermalExcursionCap_FpoAggregation_defrost_spike_mask_Lot103"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_vaccine_grade_2_8c_104",
            "vaccine_grade_2_8c_packhouseline",
            "COLD_CHAIN_2_4C_THERMALEXCURSIONCAP",
            "SolanaceousVeg_ThermalExcursionCap",
            57,
            5,
            1.0,
            96.8,
            "ThermalExcursionCap_PackhouseLine_vaccine_grade_2_8c_Lot104"
        ));
        rows.add(new ThermalExcursionCapControlSpec(
            "ac_thermal_excursion_cap_claim_evidence_log_105",
            "claim_evidence_log_reefertrunkline",
            "FEFO_LOT_LOCK_THERMALEXCURSIONCAP",
            "DurumWheat_ThermalExcursionCap",
            75,
            1,
            1.15,
            94.0,
            "ThermalExcursionCap_ReeferTrunkLine_claim_evidence_log_Lot105"
        ));
        return rows;
    }

    public double computeThermalExcursionCapDegreeHourBreachYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ThermalExcursionCap.degree_hour_breach");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeThermalExcursionCapDoorOpen180sAlmYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ThermalExcursionCap.door_open_180s_alm");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeThermalExcursionCapDefrostSpikeMaskYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ThermalExcursionCap.defrost_spike_mask");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeThermalExcursionCapVaccineGrade28cYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ThermalExcursionCap.vaccine_grade_2_8c");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeThermalExcursionCapClaimEvidenceLogYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ThermalExcursionCap.claim_evidence_log");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
