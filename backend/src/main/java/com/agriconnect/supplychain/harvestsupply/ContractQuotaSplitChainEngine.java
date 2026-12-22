package com.agriconnect.supplychain.harvestsupply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ContractQuotaSplitChainEngine {

    public record ContractQuotaSplitControlSpec(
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

    public record ContractQuotaSplitComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ContractQuotaSplitControlSpec> exceptionsFound
    ) {}

    private final Map<String, ContractQuotaSplitControlSpec> specLedger = new LinkedHashMap<>();

    public ContractQuotaSplitChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ContractQuotaSplitControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ContractQuotaSplitComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ContractQuotaSplitControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ContractQuotaSplitComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ContractQuotaSplitControlSpec> loadHarvestStageSpecs() {
        List<ContractQuotaSplitControlSpec> rows = new ArrayList<>(22);
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_001",
            "plot_yield_commit_fpoaggregation",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            48,
            2,
            1.15,
            96.4,
            "ContractQuotaSplit_FpoAggregation_plot_yield_commit_Lot001"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_002",
            "force_majeure_hail_packhouseline",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            76,
            3,
            1.3,
            93.0,
            "ContractQuotaSplit_PackhouseLine_force_majeure_hail_Lot002"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_003",
            "side_selling_alert_reefertrunkline",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            119,
            4,
            1.45,
            89.2,
            "ContractQuotaSplit_ReeferTrunkLine_side_selling_alert_Lot003"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_004",
            "bonus_grade_a_pct_hyperlocaldarkstore",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            172,
            5,
            1.6,
            84.7,
            "ContractQuotaSplit_HyperlocalDarkStore_bonus_grade_a_pct_Lot004"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_005",
            "escrow_seed_deduct_horecakitchensupply",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            235,
            1,
            1.75,
            80.2,
            "ContractQuotaSplit_HorecaKitchenSupply_escrow_seed_deduct_Lot005"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_006",
            "plot_yield_commit_mandispotauction",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            48,
            2,
            1.9,
            97.0,
            "ContractQuotaSplit_MandiSpotAuction_plot_yield_commit_Lot006"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_007",
            "force_majeure_hail_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            66,
            3,
            2.05,
            96.4,
            "ContractQuotaSplit_PulpProcessingDiv_force_majeure_hail_Lot007"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_008",
            "side_selling_alert_villagecollection",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            94,
            4,
            1.0,
            93.0,
            "ContractQuotaSplit_VillageCollection_side_selling_alert_Lot008"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_009",
            "bonus_grade_a_pct_hydrocoolingbay",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            137,
            5,
            1.15,
            89.2,
            "ContractQuotaSplit_HydroCoolingBay_bonus_grade_a_pct_Lot009"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_010",
            "escrow_seed_deduct_controlledatmos",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            190,
            1,
            1.3,
            84.7,
            "ContractQuotaSplit_ControlledAtmos_escrow_seed_deduct_Lot010"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_011",
            "plot_yield_commit_citycrossdock",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            253,
            2,
            1.45,
            80.2,
            "ContractQuotaSplit_CityCrossDock_plot_yield_commit_Lot011"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_012",
            "force_majeure_hail_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            66,
            3,
            1.6,
            97.0,
            "ContractQuotaSplit_KiranaMorningDrop_force_majeure_hail_Lot012"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_013",
            "side_selling_alert_directharvestbox",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            84,
            4,
            1.75,
            96.4,
            "ContractQuotaSplit_DirectHarvestBox_side_selling_alert_Lot013"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_014",
            "bonus_grade_a_pct_exportphytolane",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            112,
            5,
            1.9,
            93.0,
            "ContractQuotaSplit_ExportPhytoLane_bonus_grade_a_pct_Lot014"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_015",
            "escrow_seed_deduct_foodbankrecovery",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            155,
            1,
            2.05,
            89.2,
            "ContractQuotaSplit_FoodBankRecovery_escrow_seed_deduct_Lot015"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_016",
            "plot_yield_commit_fpoaggregation",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            208,
            2,
            1.0,
            84.7,
            "ContractQuotaSplit_FpoAggregation_plot_yield_commit_Lot016"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_017",
            "force_majeure_hail_packhouseline",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            271,
            3,
            1.15,
            80.2,
            "ContractQuotaSplit_PackhouseLine_force_majeure_hail_Lot017"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_018",
            "side_selling_alert_reefertrunkline",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            84,
            4,
            1.3,
            97.0,
            "ContractQuotaSplit_ReeferTrunkLine_side_selling_alert_Lot018"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_019",
            "bonus_grade_a_pct_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            45,
            5,
            1.45,
            96.4,
            "ContractQuotaSplit_HyperlocalDarkStore_bonus_grade_a_pct_Lot019"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_020",
            "escrow_seed_deduct_horecakitchensupply",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            73,
            1,
            1.6,
            93.0,
            "ContractQuotaSplit_HorecaKitchenSupply_escrow_seed_deduct_Lot020"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_021",
            "plot_yield_commit_mandispotauction",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            116,
            2,
            1.75,
            89.2,
            "ContractQuotaSplit_MandiSpotAuction_plot_yield_commit_Lot021"
        ));
        return rows;
    }

    private static List<ContractQuotaSplitControlSpec> loadSortingStageSpecs() {
        List<ContractQuotaSplitControlSpec> rows = new ArrayList<>(22);
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_022",
            "force_majeure_hail_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "TableGrapes_ContractQuotaSplit",
            229,
            3,
            1.9,
            81.4,
            "ContractQuotaSplit_HyperlocalDarkStore_force_majeure_hail_Lot022"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_023",
            "side_selling_alert_horecakitchensupply",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "HighOilGroundnut_ContractQuotaSplit",
            42,
            4,
            2.05,
            93.2,
            "ContractQuotaSplit_HorecaKitchenSupply_side_selling_alert_Lot023"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_024",
            "bonus_grade_a_pct_mandispotauction",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "LeafyGreens_ContractQuotaSplit",
            60,
            5,
            1.0,
            97.0,
            "ContractQuotaSplit_MandiSpotAuction_bonus_grade_a_pct_Lot024"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_025",
            "escrow_seed_deduct_pulpprocessingdiv",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "BasmatiPaddy_ContractQuotaSplit",
            88,
            1,
            1.15,
            94.2,
            "ContractQuotaSplit_PulpProcessingDiv_escrow_seed_deduct_Lot025"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_026",
            "plot_yield_commit_villagecollection",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "ExoticBerries_ContractQuotaSplit",
            131,
            2,
            1.3,
            90.4,
            "ContractQuotaSplit_VillageCollection_plot_yield_commit_Lot026"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_027",
            "force_majeure_hail_hydrocoolingbay",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "TableGrapes_ContractQuotaSplit",
            184,
            3,
            1.45,
            85.9,
            "ContractQuotaSplit_HydroCoolingBay_force_majeure_hail_Lot027"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_028",
            "side_selling_alert_controlledatmos",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "HighOilGroundnut_ContractQuotaSplit",
            247,
            4,
            1.6,
            81.4,
            "ContractQuotaSplit_ControlledAtmos_side_selling_alert_Lot028"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_029",
            "bonus_grade_a_pct_citycrossdock",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "LeafyGreens_ContractQuotaSplit",
            60,
            5,
            1.75,
            93.2,
            "ContractQuotaSplit_CityCrossDock_bonus_grade_a_pct_Lot029"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_030",
            "escrow_seed_deduct_kiranamorningdrop",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "BasmatiPaddy_ContractQuotaSplit",
            78,
            1,
            1.9,
            97.0,
            "ContractQuotaSplit_KiranaMorningDrop_escrow_seed_deduct_Lot030"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_031",
            "plot_yield_commit_directharvestbox",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "ExoticBerries_ContractQuotaSplit",
            106,
            2,
            2.05,
            94.2,
            "ContractQuotaSplit_DirectHarvestBox_plot_yield_commit_Lot031"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_032",
            "force_majeure_hail_exportphytolane",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "TableGrapes_ContractQuotaSplit",
            149,
            3,
            1.0,
            90.4,
            "ContractQuotaSplit_ExportPhytoLane_force_majeure_hail_Lot032"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_033",
            "side_selling_alert_foodbankrecovery",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "HighOilGroundnut_ContractQuotaSplit",
            202,
            4,
            1.15,
            85.9,
            "ContractQuotaSplit_FoodBankRecovery_side_selling_alert_Lot033"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_034",
            "bonus_grade_a_pct_fpoaggregation",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "LeafyGreens_ContractQuotaSplit",
            265,
            5,
            1.3,
            81.4,
            "ContractQuotaSplit_FpoAggregation_bonus_grade_a_pct_Lot034"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_035",
            "escrow_seed_deduct_packhouseline",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "BasmatiPaddy_ContractQuotaSplit",
            78,
            1,
            1.45,
            93.2,
            "ContractQuotaSplit_PackhouseLine_escrow_seed_deduct_Lot035"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_036",
            "plot_yield_commit_reefertrunkline",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "ExoticBerries_ContractQuotaSplit",
            96,
            2,
            1.6,
            97.0,
            "ContractQuotaSplit_ReeferTrunkLine_plot_yield_commit_Lot036"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_037",
            "force_majeure_hail_hyperlocaldarkstore",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "TableGrapes_ContractQuotaSplit",
            124,
            3,
            1.75,
            94.2,
            "ContractQuotaSplit_HyperlocalDarkStore_force_majeure_hail_Lot037"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_038",
            "side_selling_alert_horecakitchensupply",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "HighOilGroundnut_ContractQuotaSplit",
            110,
            4,
            1.9,
            90.4,
            "ContractQuotaSplit_HorecaKitchenSupply_side_selling_alert_Lot038"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_039",
            "bonus_grade_a_pct_mandispotauction",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "LeafyGreens_ContractQuotaSplit",
            163,
            5,
            2.05,
            85.9,
            "ContractQuotaSplit_MandiSpotAuction_bonus_grade_a_pct_Lot039"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_040",
            "escrow_seed_deduct_pulpprocessingdiv",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "BasmatiPaddy_ContractQuotaSplit",
            226,
            1,
            1.0,
            81.4,
            "ContractQuotaSplit_PulpProcessingDiv_escrow_seed_deduct_Lot040"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_041",
            "plot_yield_commit_villagecollection",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "ExoticBerries_ContractQuotaSplit",
            39,
            2,
            1.15,
            93.2,
            "ContractQuotaSplit_VillageCollection_plot_yield_commit_Lot041"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_042",
            "force_majeure_hail_hydrocoolingbay",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "TableGrapes_ContractQuotaSplit",
            57,
            3,
            1.3,
            97.0,
            "ContractQuotaSplit_HydroCoolingBay_force_majeure_hail_Lot042"
        ));
        return rows;
    }

    private static List<ContractQuotaSplitControlSpec> loadColdTransitStageSpecs() {
        List<ContractQuotaSplitControlSpec> rows = new ArrayList<>(22);
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_043",
            "side_selling_alert_pulpprocessingdiv",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            125,
            4,
            1.45,
            91.6,
            "ContractQuotaSplit_PulpProcessingDiv_side_selling_alert_Lot043"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_044",
            "bonus_grade_a_pct_villagecollection",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            178,
            5,
            1.6,
            87.1,
            "ContractQuotaSplit_VillageCollection_bonus_grade_a_pct_Lot044"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_045",
            "escrow_seed_deduct_hydrocoolingbay",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            241,
            1,
            1.75,
            82.6,
            "ContractQuotaSplit_HydroCoolingBay_escrow_seed_deduct_Lot045"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_046",
            "plot_yield_commit_controlledatmos",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            54,
            2,
            1.9,
            94.4,
            "ContractQuotaSplit_ControlledAtmos_plot_yield_commit_Lot046"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_047",
            "force_majeure_hail_citycrossdock",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            72,
            3,
            2.05,
            91.6,
            "ContractQuotaSplit_CityCrossDock_force_majeure_hail_Lot047"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_048",
            "side_selling_alert_kiranamorningdrop",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            100,
            4,
            1.0,
            95.4,
            "ContractQuotaSplit_KiranaMorningDrop_side_selling_alert_Lot048"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_049",
            "bonus_grade_a_pct_directharvestbox",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            143,
            5,
            1.15,
            91.6,
            "ContractQuotaSplit_DirectHarvestBox_bonus_grade_a_pct_Lot049"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_050",
            "escrow_seed_deduct_exportphytolane",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            196,
            1,
            1.3,
            87.1,
            "ContractQuotaSplit_ExportPhytoLane_escrow_seed_deduct_Lot050"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_051",
            "plot_yield_commit_foodbankrecovery",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            259,
            2,
            1.45,
            82.6,
            "ContractQuotaSplit_FoodBankRecovery_plot_yield_commit_Lot051"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_052",
            "force_majeure_hail_fpoaggregation",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            72,
            3,
            1.6,
            94.4,
            "ContractQuotaSplit_FpoAggregation_force_majeure_hail_Lot052"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_053",
            "side_selling_alert_packhouseline",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            90,
            4,
            1.75,
            91.6,
            "ContractQuotaSplit_PackhouseLine_side_selling_alert_Lot053"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_054",
            "bonus_grade_a_pct_reefertrunkline",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            118,
            5,
            1.9,
            95.4,
            "ContractQuotaSplit_ReeferTrunkLine_bonus_grade_a_pct_Lot054"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_055",
            "escrow_seed_deduct_hyperlocaldarkstore",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            161,
            1,
            2.05,
            91.6,
            "ContractQuotaSplit_HyperlocalDarkStore_escrow_seed_deduct_Lot055"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_056",
            "plot_yield_commit_horecakitchensupply",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            214,
            2,
            1.0,
            87.1,
            "ContractQuotaSplit_HorecaKitchenSupply_plot_yield_commit_Lot056"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_057",
            "force_majeure_hail_mandispotauction",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            220,
            3,
            1.15,
            82.6,
            "ContractQuotaSplit_MandiSpotAuction_force_majeure_hail_Lot057"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_058",
            "side_selling_alert_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            33,
            4,
            1.3,
            94.4,
            "ContractQuotaSplit_PulpProcessingDiv_side_selling_alert_Lot058"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_059",
            "bonus_grade_a_pct_villagecollection",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            51,
            5,
            1.45,
            91.6,
            "ContractQuotaSplit_VillageCollection_bonus_grade_a_pct_Lot059"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_060",
            "escrow_seed_deduct_hydrocoolingbay",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            79,
            1,
            1.6,
            95.4,
            "ContractQuotaSplit_HydroCoolingBay_escrow_seed_deduct_Lot060"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_061",
            "plot_yield_commit_controlledatmos",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            122,
            2,
            1.75,
            91.6,
            "ContractQuotaSplit_ControlledAtmos_plot_yield_commit_Lot061"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_062",
            "force_majeure_hail_citycrossdock",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            175,
            3,
            1.9,
            87.1,
            "ContractQuotaSplit_CityCrossDock_force_majeure_hail_Lot062"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_063",
            "side_selling_alert_kiranamorningdrop",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            238,
            4,
            2.05,
            82.6,
            "ContractQuotaSplit_KiranaMorningDrop_side_selling_alert_Lot063"
        ));
        return rows;
    }

    private static List<ContractQuotaSplitControlSpec> loadDarkStoreStageSpecs() {
        List<ContractQuotaSplitControlSpec> rows = new ArrayList<>(22);
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_064",
            "bonus_grade_a_pct_controlledatmos",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "BasmatiPaddy_ContractQuotaSplit",
            66,
            5,
            1.0,
            92.8,
            "ContractQuotaSplit_ControlledAtmos_bonus_grade_a_pct_Lot064"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_065",
            "escrow_seed_deduct_citycrossdock",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "ExoticBerries_ContractQuotaSplit",
            94,
            1,
            1.15,
            89.4,
            "ContractQuotaSplit_CityCrossDock_escrow_seed_deduct_Lot065"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_066",
            "plot_yield_commit_kiranamorningdrop",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "TableGrapes_ContractQuotaSplit",
            137,
            2,
            1.3,
            92.8,
            "ContractQuotaSplit_KiranaMorningDrop_plot_yield_commit_Lot066"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_067",
            "force_majeure_hail_directharvestbox",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "HighOilGroundnut_ContractQuotaSplit",
            190,
            3,
            1.45,
            88.3,
            "ContractQuotaSplit_DirectHarvestBox_force_majeure_hail_Lot067"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_068",
            "side_selling_alert_exportphytolane",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "LeafyGreens_ContractQuotaSplit",
            253,
            4,
            1.6,
            83.8,
            "ContractQuotaSplit_ExportPhytoLane_side_selling_alert_Lot068"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_069",
            "bonus_grade_a_pct_foodbankrecovery",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "BasmatiPaddy_ContractQuotaSplit",
            66,
            5,
            1.75,
            95.6,
            "ContractQuotaSplit_FoodBankRecovery_bonus_grade_a_pct_Lot069"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_070",
            "escrow_seed_deduct_fpoaggregation",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "ExoticBerries_ContractQuotaSplit",
            84,
            1,
            1.9,
            92.8,
            "ContractQuotaSplit_FpoAggregation_escrow_seed_deduct_Lot070"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_071",
            "plot_yield_commit_packhouseline",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "TableGrapes_ContractQuotaSplit",
            112,
            2,
            2.05,
            89.4,
            "ContractQuotaSplit_PackhouseLine_plot_yield_commit_Lot071"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_072",
            "force_majeure_hail_reefertrunkline",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "HighOilGroundnut_ContractQuotaSplit",
            155,
            3,
            1.0,
            92.8,
            "ContractQuotaSplit_ReeferTrunkLine_force_majeure_hail_Lot072"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_073",
            "side_selling_alert_hyperlocaldarkstore",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "LeafyGreens_ContractQuotaSplit",
            208,
            4,
            1.15,
            88.3,
            "ContractQuotaSplit_HyperlocalDarkStore_side_selling_alert_Lot073"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_074",
            "bonus_grade_a_pct_horecakitchensupply",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "BasmatiPaddy_ContractQuotaSplit",
            271,
            5,
            1.3,
            83.8,
            "ContractQuotaSplit_HorecaKitchenSupply_bonus_grade_a_pct_Lot074"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_075",
            "escrow_seed_deduct_mandispotauction",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "ExoticBerries_ContractQuotaSplit",
            84,
            1,
            1.45,
            95.6,
            "ContractQuotaSplit_MandiSpotAuction_escrow_seed_deduct_Lot075"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_076",
            "plot_yield_commit_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "TableGrapes_ContractQuotaSplit",
            45,
            2,
            1.6,
            92.8,
            "ContractQuotaSplit_PulpProcessingDiv_plot_yield_commit_Lot076"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_077",
            "force_majeure_hail_villagecollection",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "HighOilGroundnut_ContractQuotaSplit",
            73,
            3,
            1.75,
            89.4,
            "ContractQuotaSplit_VillageCollection_force_majeure_hail_Lot077"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_078",
            "side_selling_alert_hydrocoolingbay",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "LeafyGreens_ContractQuotaSplit",
            116,
            4,
            1.9,
            92.8,
            "ContractQuotaSplit_HydroCoolingBay_side_selling_alert_Lot078"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_079",
            "bonus_grade_a_pct_controlledatmos",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "BasmatiPaddy_ContractQuotaSplit",
            169,
            5,
            2.05,
            88.3,
            "ContractQuotaSplit_ControlledAtmos_bonus_grade_a_pct_Lot079"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_080",
            "escrow_seed_deduct_citycrossdock",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "ExoticBerries_ContractQuotaSplit",
            232,
            1,
            1.0,
            83.8,
            "ContractQuotaSplit_CityCrossDock_escrow_seed_deduct_Lot080"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_081",
            "plot_yield_commit_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "TableGrapes_ContractQuotaSplit",
            45,
            2,
            1.15,
            95.6,
            "ContractQuotaSplit_KiranaMorningDrop_plot_yield_commit_Lot081"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_082",
            "force_majeure_hail_directharvestbox",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "HighOilGroundnut_ContractQuotaSplit",
            63,
            3,
            1.3,
            92.8,
            "ContractQuotaSplit_DirectHarvestBox_force_majeure_hail_Lot082"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_083",
            "side_selling_alert_exportphytolane",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "LeafyGreens_ContractQuotaSplit",
            91,
            4,
            1.45,
            89.4,
            "ContractQuotaSplit_ExportPhytoLane_side_selling_alert_Lot083"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_084",
            "bonus_grade_a_pct_foodbankrecovery",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "BasmatiPaddy_ContractQuotaSplit",
            134,
            5,
            1.6,
            92.8,
            "ContractQuotaSplit_FoodBankRecovery_bonus_grade_a_pct_Lot084"
        ));
        return rows;
    }

    private static List<ContractQuotaSplitControlSpec> loadSettlementStageSpecs() {
        List<ContractQuotaSplitControlSpec> rows = new ArrayList<>(22);
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_085",
            "escrow_seed_deduct_directharvestbox",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            247,
            1,
            1.75,
            85.0,
            "ContractQuotaSplit_DirectHarvestBox_escrow_seed_deduct_Lot085"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_086",
            "plot_yield_commit_exportphytolane",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            60,
            2,
            1.9,
            96.8,
            "ContractQuotaSplit_ExportPhytoLane_plot_yield_commit_Lot086"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_087",
            "force_majeure_hail_foodbankrecovery",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            78,
            3,
            2.05,
            94.0,
            "ContractQuotaSplit_FoodBankRecovery_force_majeure_hail_Lot087"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_088",
            "side_selling_alert_fpoaggregation",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            106,
            4,
            1.0,
            90.6,
            "ContractQuotaSplit_FpoAggregation_side_selling_alert_Lot088"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_089",
            "bonus_grade_a_pct_packhouseline",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            149,
            5,
            1.15,
            86.8,
            "ContractQuotaSplit_PackhouseLine_bonus_grade_a_pct_Lot089"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_090",
            "escrow_seed_deduct_reefertrunkline",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            202,
            1,
            1.3,
            89.5,
            "ContractQuotaSplit_ReeferTrunkLine_escrow_seed_deduct_Lot090"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_091",
            "plot_yield_commit_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            265,
            2,
            1.45,
            85.0,
            "ContractQuotaSplit_HyperlocalDarkStore_plot_yield_commit_Lot091"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_092",
            "force_majeure_hail_horecakitchensupply",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            78,
            3,
            1.6,
            96.8,
            "ContractQuotaSplit_HorecaKitchenSupply_force_majeure_hail_Lot092"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_093",
            "side_selling_alert_mandispotauction",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            96,
            4,
            1.75,
            94.0,
            "ContractQuotaSplit_MandiSpotAuction_side_selling_alert_Lot093"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_094",
            "bonus_grade_a_pct_pulpprocessingdiv",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            124,
            5,
            1.9,
            90.6,
            "ContractQuotaSplit_PulpProcessingDiv_bonus_grade_a_pct_Lot094"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_095",
            "escrow_seed_deduct_villagecollection",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            110,
            1,
            2.05,
            86.8,
            "ContractQuotaSplit_VillageCollection_escrow_seed_deduct_Lot095"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_096",
            "plot_yield_commit_hydrocoolingbay",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            163,
            2,
            1.0,
            89.5,
            "ContractQuotaSplit_HydroCoolingBay_plot_yield_commit_Lot096"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_097",
            "force_majeure_hail_controlledatmos",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            226,
            3,
            1.15,
            85.0,
            "ContractQuotaSplit_ControlledAtmos_force_majeure_hail_Lot097"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_098",
            "side_selling_alert_citycrossdock",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            39,
            4,
            1.3,
            96.8,
            "ContractQuotaSplit_CityCrossDock_side_selling_alert_Lot098"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_099",
            "bonus_grade_a_pct_kiranamorningdrop",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            57,
            5,
            1.45,
            94.0,
            "ContractQuotaSplit_KiranaMorningDrop_bonus_grade_a_pct_Lot099"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_100",
            "escrow_seed_deduct_directharvestbox",
            "UPI_T1_SETTLE_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            85,
            1,
            1.6,
            90.6,
            "ContractQuotaSplit_DirectHarvestBox_escrow_seed_deduct_Lot100"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_plot_yield_commit_101",
            "plot_yield_commit_exportphytolane",
            "IOT_LORA_POLL_CONTRACTQUOTASPLIT",
            "SpiceCardamom_ContractQuotaSplit",
            128,
            2,
            1.75,
            86.8,
            "ContractQuotaSplit_ExportPhytoLane_plot_yield_commit_Lot101"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_force_majeure_hail_102",
            "force_majeure_hail_foodbankrecovery",
            "VRP_MILK_RUN_CONTRACTQUOTASPLIT",
            "CitrusOrchards_ContractQuotaSplit",
            181,
            3,
            1.9,
            89.5,
            "ContractQuotaSplit_FoodBankRecovery_force_majeure_hail_Lot102"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_side_selling_alert_103",
            "side_selling_alert_fpoaggregation",
            "COA_MRL_ASSAY_CONTRACTQUOTASPLIT",
            "A2DairyColdChain_ContractQuotaSplit",
            244,
            4,
            2.05,
            85.0,
            "ContractQuotaSplit_FpoAggregation_side_selling_alert_Lot103"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_bonus_grade_a_pct_104",
            "bonus_grade_a_pct_packhouseline",
            "COLD_CHAIN_2_4C_CONTRACTQUOTASPLIT",
            "SolanaceousVeg_ContractQuotaSplit",
            57,
            5,
            1.0,
            96.8,
            "ContractQuotaSplit_PackhouseLine_bonus_grade_a_pct_Lot104"
        ));
        rows.add(new ContractQuotaSplitControlSpec(
            "ac_contract_quota_split_escrow_seed_deduct_105",
            "escrow_seed_deduct_reefertrunkline",
            "FEFO_LOT_LOCK_CONTRACTQUOTASPLIT",
            "DurumWheat_ContractQuotaSplit",
            75,
            1,
            1.15,
            94.0,
            "ContractQuotaSplit_ReeferTrunkLine_escrow_seed_deduct_Lot105"
        ));
        return rows;
    }

    public double computeContractQuotaSplitPlotYieldCommitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ContractQuotaSplit.plot_yield_commit");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeContractQuotaSplitForceMajeureHailYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ContractQuotaSplit.force_majeure_hail");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeContractQuotaSplitSideSellingAlertYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ContractQuotaSplit.side_selling_alert");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeContractQuotaSplitBonusGradeAPctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ContractQuotaSplit.bonus_grade_a_pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeContractQuotaSplitEscrowSeedDeductYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ContractQuotaSplit.escrow_seed_deduct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
