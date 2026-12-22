package com.agriconnect.supplychain.producegrading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MrlResidueScreenChainEngine {

    public record MrlResidueScreenControlSpec(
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

    public record MrlResidueScreenComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<MrlResidueScreenControlSpec> exceptionsFound
    ) {}

    private final Map<String, MrlResidueScreenControlSpec> specLedger = new LinkedHashMap<>();

    public MrlResidueScreenChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<MrlResidueScreenControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public MrlResidueScreenComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<MrlResidueScreenControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new MrlResidueScreenComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<MrlResidueScreenControlSpec> loadHarvestStageSpecs() {
        List<MrlResidueScreenControlSpec> rows = new ArrayList<>(22);
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_001",
            "eu_codex_mrl_cap_fpoaggregation",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            48,
            2,
            1.15,
            96.4,
            "MrlResidueScreen_FpoAggregation_eu_codex_mrl_cap_Lot001"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_002",
            "phi_days_cleared_packhouseline",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            76,
            3,
            1.3,
            93.0,
            "MrlResidueScreen_PackhouseLine_phi_days_cleared_Lot002"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_003",
            "batch_lab_coa_hash_reefertrunkline",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            119,
            4,
            1.45,
            89.2,
            "MrlResidueScreen_ReeferTrunkLine_batch_lab_coa_hash_Lot003"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_004",
            "organic_npop_clean_hyperlocaldarkstore",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            172,
            5,
            1.6,
            84.7,
            "MrlResidueScreen_HyperlocalDarkStore_organic_npop_clean_Lot004"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_005",
            "recall_quarantine_horecakitchensupply",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            235,
            1,
            1.75,
            80.2,
            "MrlResidueScreen_HorecaKitchenSupply_recall_quarantine_Lot005"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_006",
            "eu_codex_mrl_cap_mandispotauction",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            48,
            2,
            1.9,
            97.0,
            "MrlResidueScreen_MandiSpotAuction_eu_codex_mrl_cap_Lot006"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_007",
            "phi_days_cleared_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            66,
            3,
            2.05,
            96.4,
            "MrlResidueScreen_PulpProcessingDiv_phi_days_cleared_Lot007"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_008",
            "batch_lab_coa_hash_villagecollection",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            94,
            4,
            1.0,
            93.0,
            "MrlResidueScreen_VillageCollection_batch_lab_coa_hash_Lot008"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_009",
            "organic_npop_clean_hydrocoolingbay",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            137,
            5,
            1.15,
            89.2,
            "MrlResidueScreen_HydroCoolingBay_organic_npop_clean_Lot009"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_010",
            "recall_quarantine_controlledatmos",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            190,
            1,
            1.3,
            84.7,
            "MrlResidueScreen_ControlledAtmos_recall_quarantine_Lot010"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_011",
            "eu_codex_mrl_cap_citycrossdock",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            253,
            2,
            1.45,
            80.2,
            "MrlResidueScreen_CityCrossDock_eu_codex_mrl_cap_Lot011"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_012",
            "phi_days_cleared_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            66,
            3,
            1.6,
            97.0,
            "MrlResidueScreen_KiranaMorningDrop_phi_days_cleared_Lot012"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_013",
            "batch_lab_coa_hash_directharvestbox",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            84,
            4,
            1.75,
            96.4,
            "MrlResidueScreen_DirectHarvestBox_batch_lab_coa_hash_Lot013"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_014",
            "organic_npop_clean_exportphytolane",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            112,
            5,
            1.9,
            93.0,
            "MrlResidueScreen_ExportPhytoLane_organic_npop_clean_Lot014"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_015",
            "recall_quarantine_foodbankrecovery",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            155,
            1,
            2.05,
            89.2,
            "MrlResidueScreen_FoodBankRecovery_recall_quarantine_Lot015"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_016",
            "eu_codex_mrl_cap_fpoaggregation",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            208,
            2,
            1.0,
            84.7,
            "MrlResidueScreen_FpoAggregation_eu_codex_mrl_cap_Lot016"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_017",
            "phi_days_cleared_packhouseline",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            271,
            3,
            1.15,
            80.2,
            "MrlResidueScreen_PackhouseLine_phi_days_cleared_Lot017"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_018",
            "batch_lab_coa_hash_reefertrunkline",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            84,
            4,
            1.3,
            97.0,
            "MrlResidueScreen_ReeferTrunkLine_batch_lab_coa_hash_Lot018"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_019",
            "organic_npop_clean_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            45,
            5,
            1.45,
            96.4,
            "MrlResidueScreen_HyperlocalDarkStore_organic_npop_clean_Lot019"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_020",
            "recall_quarantine_horecakitchensupply",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            73,
            1,
            1.6,
            93.0,
            "MrlResidueScreen_HorecaKitchenSupply_recall_quarantine_Lot020"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_021",
            "eu_codex_mrl_cap_mandispotauction",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            116,
            2,
            1.75,
            89.2,
            "MrlResidueScreen_MandiSpotAuction_eu_codex_mrl_cap_Lot021"
        ));
        return rows;
    }

    private static List<MrlResidueScreenControlSpec> loadSortingStageSpecs() {
        List<MrlResidueScreenControlSpec> rows = new ArrayList<>(22);
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_022",
            "phi_days_cleared_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "TableGrapes_MrlResidueScreen",
            229,
            3,
            1.9,
            81.4,
            "MrlResidueScreen_HyperlocalDarkStore_phi_days_cleared_Lot022"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_023",
            "batch_lab_coa_hash_horecakitchensupply",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "HighOilGroundnut_MrlResidueScreen",
            42,
            4,
            2.05,
            93.2,
            "MrlResidueScreen_HorecaKitchenSupply_batch_lab_coa_hash_Lot023"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_024",
            "organic_npop_clean_mandispotauction",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "LeafyGreens_MrlResidueScreen",
            60,
            5,
            1.0,
            97.0,
            "MrlResidueScreen_MandiSpotAuction_organic_npop_clean_Lot024"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_025",
            "recall_quarantine_pulpprocessingdiv",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "BasmatiPaddy_MrlResidueScreen",
            88,
            1,
            1.15,
            94.2,
            "MrlResidueScreen_PulpProcessingDiv_recall_quarantine_Lot025"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_026",
            "eu_codex_mrl_cap_villagecollection",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "ExoticBerries_MrlResidueScreen",
            131,
            2,
            1.3,
            90.4,
            "MrlResidueScreen_VillageCollection_eu_codex_mrl_cap_Lot026"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_027",
            "phi_days_cleared_hydrocoolingbay",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "TableGrapes_MrlResidueScreen",
            184,
            3,
            1.45,
            85.9,
            "MrlResidueScreen_HydroCoolingBay_phi_days_cleared_Lot027"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_028",
            "batch_lab_coa_hash_controlledatmos",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "HighOilGroundnut_MrlResidueScreen",
            247,
            4,
            1.6,
            81.4,
            "MrlResidueScreen_ControlledAtmos_batch_lab_coa_hash_Lot028"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_029",
            "organic_npop_clean_citycrossdock",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "LeafyGreens_MrlResidueScreen",
            60,
            5,
            1.75,
            93.2,
            "MrlResidueScreen_CityCrossDock_organic_npop_clean_Lot029"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_030",
            "recall_quarantine_kiranamorningdrop",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "BasmatiPaddy_MrlResidueScreen",
            78,
            1,
            1.9,
            97.0,
            "MrlResidueScreen_KiranaMorningDrop_recall_quarantine_Lot030"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_031",
            "eu_codex_mrl_cap_directharvestbox",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "ExoticBerries_MrlResidueScreen",
            106,
            2,
            2.05,
            94.2,
            "MrlResidueScreen_DirectHarvestBox_eu_codex_mrl_cap_Lot031"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_032",
            "phi_days_cleared_exportphytolane",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "TableGrapes_MrlResidueScreen",
            149,
            3,
            1.0,
            90.4,
            "MrlResidueScreen_ExportPhytoLane_phi_days_cleared_Lot032"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_033",
            "batch_lab_coa_hash_foodbankrecovery",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "HighOilGroundnut_MrlResidueScreen",
            202,
            4,
            1.15,
            85.9,
            "MrlResidueScreen_FoodBankRecovery_batch_lab_coa_hash_Lot033"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_034",
            "organic_npop_clean_fpoaggregation",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "LeafyGreens_MrlResidueScreen",
            265,
            5,
            1.3,
            81.4,
            "MrlResidueScreen_FpoAggregation_organic_npop_clean_Lot034"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_035",
            "recall_quarantine_packhouseline",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "BasmatiPaddy_MrlResidueScreen",
            78,
            1,
            1.45,
            93.2,
            "MrlResidueScreen_PackhouseLine_recall_quarantine_Lot035"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_036",
            "eu_codex_mrl_cap_reefertrunkline",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "ExoticBerries_MrlResidueScreen",
            96,
            2,
            1.6,
            97.0,
            "MrlResidueScreen_ReeferTrunkLine_eu_codex_mrl_cap_Lot036"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_037",
            "phi_days_cleared_hyperlocaldarkstore",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "TableGrapes_MrlResidueScreen",
            124,
            3,
            1.75,
            94.2,
            "MrlResidueScreen_HyperlocalDarkStore_phi_days_cleared_Lot037"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_038",
            "batch_lab_coa_hash_horecakitchensupply",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "HighOilGroundnut_MrlResidueScreen",
            110,
            4,
            1.9,
            90.4,
            "MrlResidueScreen_HorecaKitchenSupply_batch_lab_coa_hash_Lot038"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_039",
            "organic_npop_clean_mandispotauction",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "LeafyGreens_MrlResidueScreen",
            163,
            5,
            2.05,
            85.9,
            "MrlResidueScreen_MandiSpotAuction_organic_npop_clean_Lot039"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_040",
            "recall_quarantine_pulpprocessingdiv",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "BasmatiPaddy_MrlResidueScreen",
            226,
            1,
            1.0,
            81.4,
            "MrlResidueScreen_PulpProcessingDiv_recall_quarantine_Lot040"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_041",
            "eu_codex_mrl_cap_villagecollection",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "ExoticBerries_MrlResidueScreen",
            39,
            2,
            1.15,
            93.2,
            "MrlResidueScreen_VillageCollection_eu_codex_mrl_cap_Lot041"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_042",
            "phi_days_cleared_hydrocoolingbay",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "TableGrapes_MrlResidueScreen",
            57,
            3,
            1.3,
            97.0,
            "MrlResidueScreen_HydroCoolingBay_phi_days_cleared_Lot042"
        ));
        return rows;
    }

    private static List<MrlResidueScreenControlSpec> loadColdTransitStageSpecs() {
        List<MrlResidueScreenControlSpec> rows = new ArrayList<>(22);
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_043",
            "batch_lab_coa_hash_pulpprocessingdiv",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            125,
            4,
            1.45,
            91.6,
            "MrlResidueScreen_PulpProcessingDiv_batch_lab_coa_hash_Lot043"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_044",
            "organic_npop_clean_villagecollection",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            178,
            5,
            1.6,
            87.1,
            "MrlResidueScreen_VillageCollection_organic_npop_clean_Lot044"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_045",
            "recall_quarantine_hydrocoolingbay",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            241,
            1,
            1.75,
            82.6,
            "MrlResidueScreen_HydroCoolingBay_recall_quarantine_Lot045"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_046",
            "eu_codex_mrl_cap_controlledatmos",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            54,
            2,
            1.9,
            94.4,
            "MrlResidueScreen_ControlledAtmos_eu_codex_mrl_cap_Lot046"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_047",
            "phi_days_cleared_citycrossdock",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            72,
            3,
            2.05,
            91.6,
            "MrlResidueScreen_CityCrossDock_phi_days_cleared_Lot047"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_048",
            "batch_lab_coa_hash_kiranamorningdrop",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            100,
            4,
            1.0,
            95.4,
            "MrlResidueScreen_KiranaMorningDrop_batch_lab_coa_hash_Lot048"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_049",
            "organic_npop_clean_directharvestbox",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            143,
            5,
            1.15,
            91.6,
            "MrlResidueScreen_DirectHarvestBox_organic_npop_clean_Lot049"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_050",
            "recall_quarantine_exportphytolane",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            196,
            1,
            1.3,
            87.1,
            "MrlResidueScreen_ExportPhytoLane_recall_quarantine_Lot050"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_051",
            "eu_codex_mrl_cap_foodbankrecovery",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            259,
            2,
            1.45,
            82.6,
            "MrlResidueScreen_FoodBankRecovery_eu_codex_mrl_cap_Lot051"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_052",
            "phi_days_cleared_fpoaggregation",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            72,
            3,
            1.6,
            94.4,
            "MrlResidueScreen_FpoAggregation_phi_days_cleared_Lot052"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_053",
            "batch_lab_coa_hash_packhouseline",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            90,
            4,
            1.75,
            91.6,
            "MrlResidueScreen_PackhouseLine_batch_lab_coa_hash_Lot053"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_054",
            "organic_npop_clean_reefertrunkline",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            118,
            5,
            1.9,
            95.4,
            "MrlResidueScreen_ReeferTrunkLine_organic_npop_clean_Lot054"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_055",
            "recall_quarantine_hyperlocaldarkstore",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            161,
            1,
            2.05,
            91.6,
            "MrlResidueScreen_HyperlocalDarkStore_recall_quarantine_Lot055"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_056",
            "eu_codex_mrl_cap_horecakitchensupply",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            214,
            2,
            1.0,
            87.1,
            "MrlResidueScreen_HorecaKitchenSupply_eu_codex_mrl_cap_Lot056"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_057",
            "phi_days_cleared_mandispotauction",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            220,
            3,
            1.15,
            82.6,
            "MrlResidueScreen_MandiSpotAuction_phi_days_cleared_Lot057"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_058",
            "batch_lab_coa_hash_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            33,
            4,
            1.3,
            94.4,
            "MrlResidueScreen_PulpProcessingDiv_batch_lab_coa_hash_Lot058"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_059",
            "organic_npop_clean_villagecollection",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            51,
            5,
            1.45,
            91.6,
            "MrlResidueScreen_VillageCollection_organic_npop_clean_Lot059"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_060",
            "recall_quarantine_hydrocoolingbay",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            79,
            1,
            1.6,
            95.4,
            "MrlResidueScreen_HydroCoolingBay_recall_quarantine_Lot060"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_061",
            "eu_codex_mrl_cap_controlledatmos",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            122,
            2,
            1.75,
            91.6,
            "MrlResidueScreen_ControlledAtmos_eu_codex_mrl_cap_Lot061"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_062",
            "phi_days_cleared_citycrossdock",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            175,
            3,
            1.9,
            87.1,
            "MrlResidueScreen_CityCrossDock_phi_days_cleared_Lot062"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_063",
            "batch_lab_coa_hash_kiranamorningdrop",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            238,
            4,
            2.05,
            82.6,
            "MrlResidueScreen_KiranaMorningDrop_batch_lab_coa_hash_Lot063"
        ));
        return rows;
    }

    private static List<MrlResidueScreenControlSpec> loadDarkStoreStageSpecs() {
        List<MrlResidueScreenControlSpec> rows = new ArrayList<>(22);
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_064",
            "organic_npop_clean_controlledatmos",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "BasmatiPaddy_MrlResidueScreen",
            66,
            5,
            1.0,
            92.8,
            "MrlResidueScreen_ControlledAtmos_organic_npop_clean_Lot064"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_065",
            "recall_quarantine_citycrossdock",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "ExoticBerries_MrlResidueScreen",
            94,
            1,
            1.15,
            89.4,
            "MrlResidueScreen_CityCrossDock_recall_quarantine_Lot065"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_066",
            "eu_codex_mrl_cap_kiranamorningdrop",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "TableGrapes_MrlResidueScreen",
            137,
            2,
            1.3,
            92.8,
            "MrlResidueScreen_KiranaMorningDrop_eu_codex_mrl_cap_Lot066"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_067",
            "phi_days_cleared_directharvestbox",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "HighOilGroundnut_MrlResidueScreen",
            190,
            3,
            1.45,
            88.3,
            "MrlResidueScreen_DirectHarvestBox_phi_days_cleared_Lot067"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_068",
            "batch_lab_coa_hash_exportphytolane",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "LeafyGreens_MrlResidueScreen",
            253,
            4,
            1.6,
            83.8,
            "MrlResidueScreen_ExportPhytoLane_batch_lab_coa_hash_Lot068"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_069",
            "organic_npop_clean_foodbankrecovery",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "BasmatiPaddy_MrlResidueScreen",
            66,
            5,
            1.75,
            95.6,
            "MrlResidueScreen_FoodBankRecovery_organic_npop_clean_Lot069"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_070",
            "recall_quarantine_fpoaggregation",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "ExoticBerries_MrlResidueScreen",
            84,
            1,
            1.9,
            92.8,
            "MrlResidueScreen_FpoAggregation_recall_quarantine_Lot070"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_071",
            "eu_codex_mrl_cap_packhouseline",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "TableGrapes_MrlResidueScreen",
            112,
            2,
            2.05,
            89.4,
            "MrlResidueScreen_PackhouseLine_eu_codex_mrl_cap_Lot071"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_072",
            "phi_days_cleared_reefertrunkline",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "HighOilGroundnut_MrlResidueScreen",
            155,
            3,
            1.0,
            92.8,
            "MrlResidueScreen_ReeferTrunkLine_phi_days_cleared_Lot072"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_073",
            "batch_lab_coa_hash_hyperlocaldarkstore",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "LeafyGreens_MrlResidueScreen",
            208,
            4,
            1.15,
            88.3,
            "MrlResidueScreen_HyperlocalDarkStore_batch_lab_coa_hash_Lot073"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_074",
            "organic_npop_clean_horecakitchensupply",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "BasmatiPaddy_MrlResidueScreen",
            271,
            5,
            1.3,
            83.8,
            "MrlResidueScreen_HorecaKitchenSupply_organic_npop_clean_Lot074"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_075",
            "recall_quarantine_mandispotauction",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "ExoticBerries_MrlResidueScreen",
            84,
            1,
            1.45,
            95.6,
            "MrlResidueScreen_MandiSpotAuction_recall_quarantine_Lot075"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_076",
            "eu_codex_mrl_cap_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "TableGrapes_MrlResidueScreen",
            45,
            2,
            1.6,
            92.8,
            "MrlResidueScreen_PulpProcessingDiv_eu_codex_mrl_cap_Lot076"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_077",
            "phi_days_cleared_villagecollection",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "HighOilGroundnut_MrlResidueScreen",
            73,
            3,
            1.75,
            89.4,
            "MrlResidueScreen_VillageCollection_phi_days_cleared_Lot077"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_078",
            "batch_lab_coa_hash_hydrocoolingbay",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "LeafyGreens_MrlResidueScreen",
            116,
            4,
            1.9,
            92.8,
            "MrlResidueScreen_HydroCoolingBay_batch_lab_coa_hash_Lot078"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_079",
            "organic_npop_clean_controlledatmos",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "BasmatiPaddy_MrlResidueScreen",
            169,
            5,
            2.05,
            88.3,
            "MrlResidueScreen_ControlledAtmos_organic_npop_clean_Lot079"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_080",
            "recall_quarantine_citycrossdock",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "ExoticBerries_MrlResidueScreen",
            232,
            1,
            1.0,
            83.8,
            "MrlResidueScreen_CityCrossDock_recall_quarantine_Lot080"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_081",
            "eu_codex_mrl_cap_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "TableGrapes_MrlResidueScreen",
            45,
            2,
            1.15,
            95.6,
            "MrlResidueScreen_KiranaMorningDrop_eu_codex_mrl_cap_Lot081"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_082",
            "phi_days_cleared_directharvestbox",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "HighOilGroundnut_MrlResidueScreen",
            63,
            3,
            1.3,
            92.8,
            "MrlResidueScreen_DirectHarvestBox_phi_days_cleared_Lot082"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_083",
            "batch_lab_coa_hash_exportphytolane",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "LeafyGreens_MrlResidueScreen",
            91,
            4,
            1.45,
            89.4,
            "MrlResidueScreen_ExportPhytoLane_batch_lab_coa_hash_Lot083"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_084",
            "organic_npop_clean_foodbankrecovery",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "BasmatiPaddy_MrlResidueScreen",
            134,
            5,
            1.6,
            92.8,
            "MrlResidueScreen_FoodBankRecovery_organic_npop_clean_Lot084"
        ));
        return rows;
    }

    private static List<MrlResidueScreenControlSpec> loadSettlementStageSpecs() {
        List<MrlResidueScreenControlSpec> rows = new ArrayList<>(22);
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_085",
            "recall_quarantine_directharvestbox",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            247,
            1,
            1.75,
            85.0,
            "MrlResidueScreen_DirectHarvestBox_recall_quarantine_Lot085"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_086",
            "eu_codex_mrl_cap_exportphytolane",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            60,
            2,
            1.9,
            96.8,
            "MrlResidueScreen_ExportPhytoLane_eu_codex_mrl_cap_Lot086"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_087",
            "phi_days_cleared_foodbankrecovery",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            78,
            3,
            2.05,
            94.0,
            "MrlResidueScreen_FoodBankRecovery_phi_days_cleared_Lot087"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_088",
            "batch_lab_coa_hash_fpoaggregation",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            106,
            4,
            1.0,
            90.6,
            "MrlResidueScreen_FpoAggregation_batch_lab_coa_hash_Lot088"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_089",
            "organic_npop_clean_packhouseline",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            149,
            5,
            1.15,
            86.8,
            "MrlResidueScreen_PackhouseLine_organic_npop_clean_Lot089"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_090",
            "recall_quarantine_reefertrunkline",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            202,
            1,
            1.3,
            89.5,
            "MrlResidueScreen_ReeferTrunkLine_recall_quarantine_Lot090"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_091",
            "eu_codex_mrl_cap_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            265,
            2,
            1.45,
            85.0,
            "MrlResidueScreen_HyperlocalDarkStore_eu_codex_mrl_cap_Lot091"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_092",
            "phi_days_cleared_horecakitchensupply",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            78,
            3,
            1.6,
            96.8,
            "MrlResidueScreen_HorecaKitchenSupply_phi_days_cleared_Lot092"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_093",
            "batch_lab_coa_hash_mandispotauction",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            96,
            4,
            1.75,
            94.0,
            "MrlResidueScreen_MandiSpotAuction_batch_lab_coa_hash_Lot093"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_094",
            "organic_npop_clean_pulpprocessingdiv",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            124,
            5,
            1.9,
            90.6,
            "MrlResidueScreen_PulpProcessingDiv_organic_npop_clean_Lot094"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_095",
            "recall_quarantine_villagecollection",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            110,
            1,
            2.05,
            86.8,
            "MrlResidueScreen_VillageCollection_recall_quarantine_Lot095"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_096",
            "eu_codex_mrl_cap_hydrocoolingbay",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            163,
            2,
            1.0,
            89.5,
            "MrlResidueScreen_HydroCoolingBay_eu_codex_mrl_cap_Lot096"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_097",
            "phi_days_cleared_controlledatmos",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            226,
            3,
            1.15,
            85.0,
            "MrlResidueScreen_ControlledAtmos_phi_days_cleared_Lot097"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_098",
            "batch_lab_coa_hash_citycrossdock",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            39,
            4,
            1.3,
            96.8,
            "MrlResidueScreen_CityCrossDock_batch_lab_coa_hash_Lot098"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_099",
            "organic_npop_clean_kiranamorningdrop",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            57,
            5,
            1.45,
            94.0,
            "MrlResidueScreen_KiranaMorningDrop_organic_npop_clean_Lot099"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_100",
            "recall_quarantine_directharvestbox",
            "UPI_T1_SETTLE_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            85,
            1,
            1.6,
            90.6,
            "MrlResidueScreen_DirectHarvestBox_recall_quarantine_Lot100"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_eu_codex_mrl_cap_101",
            "eu_codex_mrl_cap_exportphytolane",
            "IOT_LORA_POLL_MRLRESIDUESCREEN",
            "SpiceCardamom_MrlResidueScreen",
            128,
            2,
            1.75,
            86.8,
            "MrlResidueScreen_ExportPhytoLane_eu_codex_mrl_cap_Lot101"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_phi_days_cleared_102",
            "phi_days_cleared_foodbankrecovery",
            "VRP_MILK_RUN_MRLRESIDUESCREEN",
            "CitrusOrchards_MrlResidueScreen",
            181,
            3,
            1.9,
            89.5,
            "MrlResidueScreen_FoodBankRecovery_phi_days_cleared_Lot102"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_batch_lab_coa_hash_103",
            "batch_lab_coa_hash_fpoaggregation",
            "COA_MRL_ASSAY_MRLRESIDUESCREEN",
            "A2DairyColdChain_MrlResidueScreen",
            244,
            4,
            2.05,
            85.0,
            "MrlResidueScreen_FpoAggregation_batch_lab_coa_hash_Lot103"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_organic_npop_clean_104",
            "organic_npop_clean_packhouseline",
            "COLD_CHAIN_2_4C_MRLRESIDUESCREEN",
            "SolanaceousVeg_MrlResidueScreen",
            57,
            5,
            1.0,
            96.8,
            "MrlResidueScreen_PackhouseLine_organic_npop_clean_Lot104"
        ));
        rows.add(new MrlResidueScreenControlSpec(
            "ac_mrl_residue_screen_recall_quarantine_105",
            "recall_quarantine_reefertrunkline",
            "FEFO_LOT_LOCK_MRLRESIDUESCREEN",
            "DurumWheat_MrlResidueScreen",
            75,
            1,
            1.15,
            94.0,
            "MrlResidueScreen_ReeferTrunkLine_recall_quarantine_Lot105"
        ));
        return rows;
    }

    public double computeMrlResidueScreenEuCodexMrlCapYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MrlResidueScreen.eu_codex_mrl_cap");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMrlResidueScreenPhiDaysClearedYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MrlResidueScreen.phi_days_cleared");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMrlResidueScreenBatchLabCoaHashYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MrlResidueScreen.batch_lab_coa_hash");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMrlResidueScreenOrganicNpopCleanYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MrlResidueScreen.organic_npop_clean");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMrlResidueScreenRecallQuarantineYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MrlResidueScreen.recall_quarantine");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
