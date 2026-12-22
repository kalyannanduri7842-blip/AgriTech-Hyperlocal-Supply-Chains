package com.agriconnect.supplychain.producegrading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MilkFatSnfLactoChainEngine {

    public record MilkFatSnfLactoControlSpec(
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

    public record MilkFatSnfLactoComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<MilkFatSnfLactoControlSpec> exceptionsFound
    ) {}

    private final Map<String, MilkFatSnfLactoControlSpec> specLedger = new LinkedHashMap<>();

    public MilkFatSnfLactoChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<MilkFatSnfLactoControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public MilkFatSnfLactoComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<MilkFatSnfLactoControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new MilkFatSnfLactoComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<MilkFatSnfLactoControlSpec> loadHarvestStageSpecs() {
        List<MilkFatSnfLactoControlSpec> rows = new ArrayList<>(22);
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_001",
            "gerber_fat_pct_fpoaggregation",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            48,
            2,
            1.15,
            96.4,
            "MilkFatSnfLacto_FpoAggregation_gerber_fat_pct_Lot001"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_002",
            "lactometer_snf_packhouseline",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            76,
            3,
            1.3,
            93.0,
            "MilkFatSnfLacto_PackhouseLine_lactometer_snf_Lot002"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_003",
            "adulterant_urea_neg_reefertrunkline",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            119,
            4,
            1.45,
            89.2,
            "MilkFatSnfLacto_ReeferTrunkLine_adulterant_urea_neg_Lot003"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_004",
            "somatic_cell_cap_hyperlocaldarkstore",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            172,
            5,
            1.6,
            84.7,
            "MilkFatSnfLacto_HyperlocalDarkStore_somatic_cell_cap_Lot004"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_005",
            "bmc_chiller_temp_horecakitchensupply",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            235,
            1,
            1.75,
            80.2,
            "MilkFatSnfLacto_HorecaKitchenSupply_bmc_chiller_temp_Lot005"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_006",
            "gerber_fat_pct_mandispotauction",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            48,
            2,
            1.9,
            97.0,
            "MilkFatSnfLacto_MandiSpotAuction_gerber_fat_pct_Lot006"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_007",
            "lactometer_snf_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            66,
            3,
            2.05,
            96.4,
            "MilkFatSnfLacto_PulpProcessingDiv_lactometer_snf_Lot007"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_008",
            "adulterant_urea_neg_villagecollection",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            94,
            4,
            1.0,
            93.0,
            "MilkFatSnfLacto_VillageCollection_adulterant_urea_neg_Lot008"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_009",
            "somatic_cell_cap_hydrocoolingbay",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            137,
            5,
            1.15,
            89.2,
            "MilkFatSnfLacto_HydroCoolingBay_somatic_cell_cap_Lot009"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_010",
            "bmc_chiller_temp_controlledatmos",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            190,
            1,
            1.3,
            84.7,
            "MilkFatSnfLacto_ControlledAtmos_bmc_chiller_temp_Lot010"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_011",
            "gerber_fat_pct_citycrossdock",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            253,
            2,
            1.45,
            80.2,
            "MilkFatSnfLacto_CityCrossDock_gerber_fat_pct_Lot011"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_012",
            "lactometer_snf_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            66,
            3,
            1.6,
            97.0,
            "MilkFatSnfLacto_KiranaMorningDrop_lactometer_snf_Lot012"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_013",
            "adulterant_urea_neg_directharvestbox",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            84,
            4,
            1.75,
            96.4,
            "MilkFatSnfLacto_DirectHarvestBox_adulterant_urea_neg_Lot013"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_014",
            "somatic_cell_cap_exportphytolane",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            112,
            5,
            1.9,
            93.0,
            "MilkFatSnfLacto_ExportPhytoLane_somatic_cell_cap_Lot014"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_015",
            "bmc_chiller_temp_foodbankrecovery",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            155,
            1,
            2.05,
            89.2,
            "MilkFatSnfLacto_FoodBankRecovery_bmc_chiller_temp_Lot015"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_016",
            "gerber_fat_pct_fpoaggregation",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            208,
            2,
            1.0,
            84.7,
            "MilkFatSnfLacto_FpoAggregation_gerber_fat_pct_Lot016"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_017",
            "lactometer_snf_packhouseline",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            271,
            3,
            1.15,
            80.2,
            "MilkFatSnfLacto_PackhouseLine_lactometer_snf_Lot017"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_018",
            "adulterant_urea_neg_reefertrunkline",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            84,
            4,
            1.3,
            97.0,
            "MilkFatSnfLacto_ReeferTrunkLine_adulterant_urea_neg_Lot018"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_019",
            "somatic_cell_cap_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            45,
            5,
            1.45,
            96.4,
            "MilkFatSnfLacto_HyperlocalDarkStore_somatic_cell_cap_Lot019"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_020",
            "bmc_chiller_temp_horecakitchensupply",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            73,
            1,
            1.6,
            93.0,
            "MilkFatSnfLacto_HorecaKitchenSupply_bmc_chiller_temp_Lot020"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_021",
            "gerber_fat_pct_mandispotauction",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            116,
            2,
            1.75,
            89.2,
            "MilkFatSnfLacto_MandiSpotAuction_gerber_fat_pct_Lot021"
        ));
        return rows;
    }

    private static List<MilkFatSnfLactoControlSpec> loadSortingStageSpecs() {
        List<MilkFatSnfLactoControlSpec> rows = new ArrayList<>(22);
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_022",
            "lactometer_snf_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "TableGrapes_MilkFatSnfLacto",
            229,
            3,
            1.9,
            81.4,
            "MilkFatSnfLacto_HyperlocalDarkStore_lactometer_snf_Lot022"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_023",
            "adulterant_urea_neg_horecakitchensupply",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "HighOilGroundnut_MilkFatSnfLacto",
            42,
            4,
            2.05,
            93.2,
            "MilkFatSnfLacto_HorecaKitchenSupply_adulterant_urea_neg_Lot023"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_024",
            "somatic_cell_cap_mandispotauction",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "LeafyGreens_MilkFatSnfLacto",
            60,
            5,
            1.0,
            97.0,
            "MilkFatSnfLacto_MandiSpotAuction_somatic_cell_cap_Lot024"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_025",
            "bmc_chiller_temp_pulpprocessingdiv",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "BasmatiPaddy_MilkFatSnfLacto",
            88,
            1,
            1.15,
            94.2,
            "MilkFatSnfLacto_PulpProcessingDiv_bmc_chiller_temp_Lot025"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_026",
            "gerber_fat_pct_villagecollection",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "ExoticBerries_MilkFatSnfLacto",
            131,
            2,
            1.3,
            90.4,
            "MilkFatSnfLacto_VillageCollection_gerber_fat_pct_Lot026"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_027",
            "lactometer_snf_hydrocoolingbay",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "TableGrapes_MilkFatSnfLacto",
            184,
            3,
            1.45,
            85.9,
            "MilkFatSnfLacto_HydroCoolingBay_lactometer_snf_Lot027"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_028",
            "adulterant_urea_neg_controlledatmos",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "HighOilGroundnut_MilkFatSnfLacto",
            247,
            4,
            1.6,
            81.4,
            "MilkFatSnfLacto_ControlledAtmos_adulterant_urea_neg_Lot028"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_029",
            "somatic_cell_cap_citycrossdock",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "LeafyGreens_MilkFatSnfLacto",
            60,
            5,
            1.75,
            93.2,
            "MilkFatSnfLacto_CityCrossDock_somatic_cell_cap_Lot029"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_030",
            "bmc_chiller_temp_kiranamorningdrop",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "BasmatiPaddy_MilkFatSnfLacto",
            78,
            1,
            1.9,
            97.0,
            "MilkFatSnfLacto_KiranaMorningDrop_bmc_chiller_temp_Lot030"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_031",
            "gerber_fat_pct_directharvestbox",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "ExoticBerries_MilkFatSnfLacto",
            106,
            2,
            2.05,
            94.2,
            "MilkFatSnfLacto_DirectHarvestBox_gerber_fat_pct_Lot031"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_032",
            "lactometer_snf_exportphytolane",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "TableGrapes_MilkFatSnfLacto",
            149,
            3,
            1.0,
            90.4,
            "MilkFatSnfLacto_ExportPhytoLane_lactometer_snf_Lot032"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_033",
            "adulterant_urea_neg_foodbankrecovery",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "HighOilGroundnut_MilkFatSnfLacto",
            202,
            4,
            1.15,
            85.9,
            "MilkFatSnfLacto_FoodBankRecovery_adulterant_urea_neg_Lot033"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_034",
            "somatic_cell_cap_fpoaggregation",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "LeafyGreens_MilkFatSnfLacto",
            265,
            5,
            1.3,
            81.4,
            "MilkFatSnfLacto_FpoAggregation_somatic_cell_cap_Lot034"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_035",
            "bmc_chiller_temp_packhouseline",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "BasmatiPaddy_MilkFatSnfLacto",
            78,
            1,
            1.45,
            93.2,
            "MilkFatSnfLacto_PackhouseLine_bmc_chiller_temp_Lot035"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_036",
            "gerber_fat_pct_reefertrunkline",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "ExoticBerries_MilkFatSnfLacto",
            96,
            2,
            1.6,
            97.0,
            "MilkFatSnfLacto_ReeferTrunkLine_gerber_fat_pct_Lot036"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_037",
            "lactometer_snf_hyperlocaldarkstore",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "TableGrapes_MilkFatSnfLacto",
            124,
            3,
            1.75,
            94.2,
            "MilkFatSnfLacto_HyperlocalDarkStore_lactometer_snf_Lot037"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_038",
            "adulterant_urea_neg_horecakitchensupply",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "HighOilGroundnut_MilkFatSnfLacto",
            110,
            4,
            1.9,
            90.4,
            "MilkFatSnfLacto_HorecaKitchenSupply_adulterant_urea_neg_Lot038"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_039",
            "somatic_cell_cap_mandispotauction",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "LeafyGreens_MilkFatSnfLacto",
            163,
            5,
            2.05,
            85.9,
            "MilkFatSnfLacto_MandiSpotAuction_somatic_cell_cap_Lot039"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_040",
            "bmc_chiller_temp_pulpprocessingdiv",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "BasmatiPaddy_MilkFatSnfLacto",
            226,
            1,
            1.0,
            81.4,
            "MilkFatSnfLacto_PulpProcessingDiv_bmc_chiller_temp_Lot040"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_041",
            "gerber_fat_pct_villagecollection",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "ExoticBerries_MilkFatSnfLacto",
            39,
            2,
            1.15,
            93.2,
            "MilkFatSnfLacto_VillageCollection_gerber_fat_pct_Lot041"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_042",
            "lactometer_snf_hydrocoolingbay",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "TableGrapes_MilkFatSnfLacto",
            57,
            3,
            1.3,
            97.0,
            "MilkFatSnfLacto_HydroCoolingBay_lactometer_snf_Lot042"
        ));
        return rows;
    }

    private static List<MilkFatSnfLactoControlSpec> loadColdTransitStageSpecs() {
        List<MilkFatSnfLactoControlSpec> rows = new ArrayList<>(22);
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_043",
            "adulterant_urea_neg_pulpprocessingdiv",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            125,
            4,
            1.45,
            91.6,
            "MilkFatSnfLacto_PulpProcessingDiv_adulterant_urea_neg_Lot043"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_044",
            "somatic_cell_cap_villagecollection",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            178,
            5,
            1.6,
            87.1,
            "MilkFatSnfLacto_VillageCollection_somatic_cell_cap_Lot044"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_045",
            "bmc_chiller_temp_hydrocoolingbay",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            241,
            1,
            1.75,
            82.6,
            "MilkFatSnfLacto_HydroCoolingBay_bmc_chiller_temp_Lot045"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_046",
            "gerber_fat_pct_controlledatmos",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            54,
            2,
            1.9,
            94.4,
            "MilkFatSnfLacto_ControlledAtmos_gerber_fat_pct_Lot046"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_047",
            "lactometer_snf_citycrossdock",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            72,
            3,
            2.05,
            91.6,
            "MilkFatSnfLacto_CityCrossDock_lactometer_snf_Lot047"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_048",
            "adulterant_urea_neg_kiranamorningdrop",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            100,
            4,
            1.0,
            95.4,
            "MilkFatSnfLacto_KiranaMorningDrop_adulterant_urea_neg_Lot048"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_049",
            "somatic_cell_cap_directharvestbox",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            143,
            5,
            1.15,
            91.6,
            "MilkFatSnfLacto_DirectHarvestBox_somatic_cell_cap_Lot049"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_050",
            "bmc_chiller_temp_exportphytolane",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            196,
            1,
            1.3,
            87.1,
            "MilkFatSnfLacto_ExportPhytoLane_bmc_chiller_temp_Lot050"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_051",
            "gerber_fat_pct_foodbankrecovery",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            259,
            2,
            1.45,
            82.6,
            "MilkFatSnfLacto_FoodBankRecovery_gerber_fat_pct_Lot051"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_052",
            "lactometer_snf_fpoaggregation",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            72,
            3,
            1.6,
            94.4,
            "MilkFatSnfLacto_FpoAggregation_lactometer_snf_Lot052"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_053",
            "adulterant_urea_neg_packhouseline",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            90,
            4,
            1.75,
            91.6,
            "MilkFatSnfLacto_PackhouseLine_adulterant_urea_neg_Lot053"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_054",
            "somatic_cell_cap_reefertrunkline",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            118,
            5,
            1.9,
            95.4,
            "MilkFatSnfLacto_ReeferTrunkLine_somatic_cell_cap_Lot054"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_055",
            "bmc_chiller_temp_hyperlocaldarkstore",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            161,
            1,
            2.05,
            91.6,
            "MilkFatSnfLacto_HyperlocalDarkStore_bmc_chiller_temp_Lot055"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_056",
            "gerber_fat_pct_horecakitchensupply",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            214,
            2,
            1.0,
            87.1,
            "MilkFatSnfLacto_HorecaKitchenSupply_gerber_fat_pct_Lot056"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_057",
            "lactometer_snf_mandispotauction",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            220,
            3,
            1.15,
            82.6,
            "MilkFatSnfLacto_MandiSpotAuction_lactometer_snf_Lot057"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_058",
            "adulterant_urea_neg_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            33,
            4,
            1.3,
            94.4,
            "MilkFatSnfLacto_PulpProcessingDiv_adulterant_urea_neg_Lot058"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_059",
            "somatic_cell_cap_villagecollection",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            51,
            5,
            1.45,
            91.6,
            "MilkFatSnfLacto_VillageCollection_somatic_cell_cap_Lot059"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_060",
            "bmc_chiller_temp_hydrocoolingbay",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            79,
            1,
            1.6,
            95.4,
            "MilkFatSnfLacto_HydroCoolingBay_bmc_chiller_temp_Lot060"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_061",
            "gerber_fat_pct_controlledatmos",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            122,
            2,
            1.75,
            91.6,
            "MilkFatSnfLacto_ControlledAtmos_gerber_fat_pct_Lot061"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_062",
            "lactometer_snf_citycrossdock",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            175,
            3,
            1.9,
            87.1,
            "MilkFatSnfLacto_CityCrossDock_lactometer_snf_Lot062"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_063",
            "adulterant_urea_neg_kiranamorningdrop",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            238,
            4,
            2.05,
            82.6,
            "MilkFatSnfLacto_KiranaMorningDrop_adulterant_urea_neg_Lot063"
        ));
        return rows;
    }

    private static List<MilkFatSnfLactoControlSpec> loadDarkStoreStageSpecs() {
        List<MilkFatSnfLactoControlSpec> rows = new ArrayList<>(22);
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_064",
            "somatic_cell_cap_controlledatmos",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "BasmatiPaddy_MilkFatSnfLacto",
            66,
            5,
            1.0,
            92.8,
            "MilkFatSnfLacto_ControlledAtmos_somatic_cell_cap_Lot064"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_065",
            "bmc_chiller_temp_citycrossdock",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "ExoticBerries_MilkFatSnfLacto",
            94,
            1,
            1.15,
            89.4,
            "MilkFatSnfLacto_CityCrossDock_bmc_chiller_temp_Lot065"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_066",
            "gerber_fat_pct_kiranamorningdrop",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "TableGrapes_MilkFatSnfLacto",
            137,
            2,
            1.3,
            92.8,
            "MilkFatSnfLacto_KiranaMorningDrop_gerber_fat_pct_Lot066"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_067",
            "lactometer_snf_directharvestbox",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "HighOilGroundnut_MilkFatSnfLacto",
            190,
            3,
            1.45,
            88.3,
            "MilkFatSnfLacto_DirectHarvestBox_lactometer_snf_Lot067"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_068",
            "adulterant_urea_neg_exportphytolane",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "LeafyGreens_MilkFatSnfLacto",
            253,
            4,
            1.6,
            83.8,
            "MilkFatSnfLacto_ExportPhytoLane_adulterant_urea_neg_Lot068"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_069",
            "somatic_cell_cap_foodbankrecovery",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "BasmatiPaddy_MilkFatSnfLacto",
            66,
            5,
            1.75,
            95.6,
            "MilkFatSnfLacto_FoodBankRecovery_somatic_cell_cap_Lot069"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_070",
            "bmc_chiller_temp_fpoaggregation",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "ExoticBerries_MilkFatSnfLacto",
            84,
            1,
            1.9,
            92.8,
            "MilkFatSnfLacto_FpoAggregation_bmc_chiller_temp_Lot070"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_071",
            "gerber_fat_pct_packhouseline",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "TableGrapes_MilkFatSnfLacto",
            112,
            2,
            2.05,
            89.4,
            "MilkFatSnfLacto_PackhouseLine_gerber_fat_pct_Lot071"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_072",
            "lactometer_snf_reefertrunkline",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "HighOilGroundnut_MilkFatSnfLacto",
            155,
            3,
            1.0,
            92.8,
            "MilkFatSnfLacto_ReeferTrunkLine_lactometer_snf_Lot072"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_073",
            "adulterant_urea_neg_hyperlocaldarkstore",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "LeafyGreens_MilkFatSnfLacto",
            208,
            4,
            1.15,
            88.3,
            "MilkFatSnfLacto_HyperlocalDarkStore_adulterant_urea_neg_Lot073"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_074",
            "somatic_cell_cap_horecakitchensupply",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "BasmatiPaddy_MilkFatSnfLacto",
            271,
            5,
            1.3,
            83.8,
            "MilkFatSnfLacto_HorecaKitchenSupply_somatic_cell_cap_Lot074"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_075",
            "bmc_chiller_temp_mandispotauction",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "ExoticBerries_MilkFatSnfLacto",
            84,
            1,
            1.45,
            95.6,
            "MilkFatSnfLacto_MandiSpotAuction_bmc_chiller_temp_Lot075"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_076",
            "gerber_fat_pct_pulpprocessingdiv",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "TableGrapes_MilkFatSnfLacto",
            45,
            2,
            1.6,
            92.8,
            "MilkFatSnfLacto_PulpProcessingDiv_gerber_fat_pct_Lot076"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_077",
            "lactometer_snf_villagecollection",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "HighOilGroundnut_MilkFatSnfLacto",
            73,
            3,
            1.75,
            89.4,
            "MilkFatSnfLacto_VillageCollection_lactometer_snf_Lot077"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_078",
            "adulterant_urea_neg_hydrocoolingbay",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "LeafyGreens_MilkFatSnfLacto",
            116,
            4,
            1.9,
            92.8,
            "MilkFatSnfLacto_HydroCoolingBay_adulterant_urea_neg_Lot078"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_079",
            "somatic_cell_cap_controlledatmos",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "BasmatiPaddy_MilkFatSnfLacto",
            169,
            5,
            2.05,
            88.3,
            "MilkFatSnfLacto_ControlledAtmos_somatic_cell_cap_Lot079"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_080",
            "bmc_chiller_temp_citycrossdock",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "ExoticBerries_MilkFatSnfLacto",
            232,
            1,
            1.0,
            83.8,
            "MilkFatSnfLacto_CityCrossDock_bmc_chiller_temp_Lot080"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_081",
            "gerber_fat_pct_kiranamorningdrop",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "TableGrapes_MilkFatSnfLacto",
            45,
            2,
            1.15,
            95.6,
            "MilkFatSnfLacto_KiranaMorningDrop_gerber_fat_pct_Lot081"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_082",
            "lactometer_snf_directharvestbox",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "HighOilGroundnut_MilkFatSnfLacto",
            63,
            3,
            1.3,
            92.8,
            "MilkFatSnfLacto_DirectHarvestBox_lactometer_snf_Lot082"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_083",
            "adulterant_urea_neg_exportphytolane",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "LeafyGreens_MilkFatSnfLacto",
            91,
            4,
            1.45,
            89.4,
            "MilkFatSnfLacto_ExportPhytoLane_adulterant_urea_neg_Lot083"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_084",
            "somatic_cell_cap_foodbankrecovery",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "BasmatiPaddy_MilkFatSnfLacto",
            134,
            5,
            1.6,
            92.8,
            "MilkFatSnfLacto_FoodBankRecovery_somatic_cell_cap_Lot084"
        ));
        return rows;
    }

    private static List<MilkFatSnfLactoControlSpec> loadSettlementStageSpecs() {
        List<MilkFatSnfLactoControlSpec> rows = new ArrayList<>(22);
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_085",
            "bmc_chiller_temp_directharvestbox",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            247,
            1,
            1.75,
            85.0,
            "MilkFatSnfLacto_DirectHarvestBox_bmc_chiller_temp_Lot085"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_086",
            "gerber_fat_pct_exportphytolane",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            60,
            2,
            1.9,
            96.8,
            "MilkFatSnfLacto_ExportPhytoLane_gerber_fat_pct_Lot086"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_087",
            "lactometer_snf_foodbankrecovery",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            78,
            3,
            2.05,
            94.0,
            "MilkFatSnfLacto_FoodBankRecovery_lactometer_snf_Lot087"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_088",
            "adulterant_urea_neg_fpoaggregation",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            106,
            4,
            1.0,
            90.6,
            "MilkFatSnfLacto_FpoAggregation_adulterant_urea_neg_Lot088"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_089",
            "somatic_cell_cap_packhouseline",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            149,
            5,
            1.15,
            86.8,
            "MilkFatSnfLacto_PackhouseLine_somatic_cell_cap_Lot089"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_090",
            "bmc_chiller_temp_reefertrunkline",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            202,
            1,
            1.3,
            89.5,
            "MilkFatSnfLacto_ReeferTrunkLine_bmc_chiller_temp_Lot090"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_091",
            "gerber_fat_pct_hyperlocaldarkstore",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            265,
            2,
            1.45,
            85.0,
            "MilkFatSnfLacto_HyperlocalDarkStore_gerber_fat_pct_Lot091"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_092",
            "lactometer_snf_horecakitchensupply",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            78,
            3,
            1.6,
            96.8,
            "MilkFatSnfLacto_HorecaKitchenSupply_lactometer_snf_Lot092"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_093",
            "adulterant_urea_neg_mandispotauction",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            96,
            4,
            1.75,
            94.0,
            "MilkFatSnfLacto_MandiSpotAuction_adulterant_urea_neg_Lot093"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_094",
            "somatic_cell_cap_pulpprocessingdiv",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            124,
            5,
            1.9,
            90.6,
            "MilkFatSnfLacto_PulpProcessingDiv_somatic_cell_cap_Lot094"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_095",
            "bmc_chiller_temp_villagecollection",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            110,
            1,
            2.05,
            86.8,
            "MilkFatSnfLacto_VillageCollection_bmc_chiller_temp_Lot095"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_096",
            "gerber_fat_pct_hydrocoolingbay",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            163,
            2,
            1.0,
            89.5,
            "MilkFatSnfLacto_HydroCoolingBay_gerber_fat_pct_Lot096"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_097",
            "lactometer_snf_controlledatmos",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            226,
            3,
            1.15,
            85.0,
            "MilkFatSnfLacto_ControlledAtmos_lactometer_snf_Lot097"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_098",
            "adulterant_urea_neg_citycrossdock",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            39,
            4,
            1.3,
            96.8,
            "MilkFatSnfLacto_CityCrossDock_adulterant_urea_neg_Lot098"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_099",
            "somatic_cell_cap_kiranamorningdrop",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            57,
            5,
            1.45,
            94.0,
            "MilkFatSnfLacto_KiranaMorningDrop_somatic_cell_cap_Lot099"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_100",
            "bmc_chiller_temp_directharvestbox",
            "UPI_T1_SETTLE_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            85,
            1,
            1.6,
            90.6,
            "MilkFatSnfLacto_DirectHarvestBox_bmc_chiller_temp_Lot100"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_gerber_fat_pct_101",
            "gerber_fat_pct_exportphytolane",
            "IOT_LORA_POLL_MILKFATSNFLACTO",
            "SpiceCardamom_MilkFatSnfLacto",
            128,
            2,
            1.75,
            86.8,
            "MilkFatSnfLacto_ExportPhytoLane_gerber_fat_pct_Lot101"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_lactometer_snf_102",
            "lactometer_snf_foodbankrecovery",
            "VRP_MILK_RUN_MILKFATSNFLACTO",
            "CitrusOrchards_MilkFatSnfLacto",
            181,
            3,
            1.9,
            89.5,
            "MilkFatSnfLacto_FoodBankRecovery_lactometer_snf_Lot102"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_adulterant_urea_neg_103",
            "adulterant_urea_neg_fpoaggregation",
            "COA_MRL_ASSAY_MILKFATSNFLACTO",
            "A2DairyColdChain_MilkFatSnfLacto",
            244,
            4,
            2.05,
            85.0,
            "MilkFatSnfLacto_FpoAggregation_adulterant_urea_neg_Lot103"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_somatic_cell_cap_104",
            "somatic_cell_cap_packhouseline",
            "COLD_CHAIN_2_4C_MILKFATSNFLACTO",
            "SolanaceousVeg_MilkFatSnfLacto",
            57,
            5,
            1.0,
            96.8,
            "MilkFatSnfLacto_PackhouseLine_somatic_cell_cap_Lot104"
        ));
        rows.add(new MilkFatSnfLactoControlSpec(
            "ac_milk_fat_snf_lacto_bmc_chiller_temp_105",
            "bmc_chiller_temp_reefertrunkline",
            "FEFO_LOT_LOCK_MILKFATSNFLACTO",
            "DurumWheat_MilkFatSnfLacto",
            75,
            1,
            1.15,
            94.0,
            "MilkFatSnfLacto_ReeferTrunkLine_bmc_chiller_temp_Lot105"
        ));
        return rows;
    }

    public double computeMilkFatSnfLactoGerberFatPctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MilkFatSnfLacto.gerber_fat_pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMilkFatSnfLactoLactometerSnfYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MilkFatSnfLacto.lactometer_snf");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMilkFatSnfLactoAdulterantUreaNegYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MilkFatSnfLacto.adulterant_urea_neg");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMilkFatSnfLactoSomaticCellCapYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MilkFatSnfLacto.somatic_cell_cap");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeMilkFatSnfLactoBmcChillerTempYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for MilkFatSnfLacto.bmc_chiller_temp");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
