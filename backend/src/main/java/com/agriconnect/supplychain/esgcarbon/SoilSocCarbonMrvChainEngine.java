package com.agriconnect.supplychain.esgcarbon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SoilSocCarbonMrvChainEngine {

    public record SoilSocCarbonMrvControlSpec(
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

    public record SoilSocCarbonMrvComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<SoilSocCarbonMrvControlSpec> exceptionsFound
    ) {}

    private final Map<String, SoilSocCarbonMrvControlSpec> specLedger = new LinkedHashMap<>();

    public SoilSocCarbonMrvChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<SoilSocCarbonMrvControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public SoilSocCarbonMrvComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<SoilSocCarbonMrvControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new SoilSocCarbonMrvComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<SoilSocCarbonMrvControlSpec> loadHarvestStageSpecs() {
        List<SoilSocCarbonMrvControlSpec> rows = new ArrayList<>(22);
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_001",
            "no_till_085t_ha_fpoaggregation",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            48,
            2,
            1.15,
            96.4,
            "SoilSocCarbonMrv_FpoAggregation_no_till_085t_ha_Lot001"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_002",
            "cover_crop_055t_packhouseline",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            76,
            3,
            1.3,
            93.0,
            "SoilSocCarbonMrv_PackhouseLine_cover_crop_055t_Lot002"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_003",
            "biochar_sequester_reefertrunkline",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            119,
            4,
            1.45,
            89.2,
            "SoilSocCarbonMrv_ReeferTrunkLine_biochar_sequester_Lot003"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_004",
            "verra_audit_sample_hyperlocaldarkstore",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            172,
            5,
            1.6,
            84.7,
            "SoilSocCarbonMrv_HyperlocalDarkStore_verra_audit_sample_Lot004"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_005",
            "grower_70pct_pay_horecakitchensupply",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            235,
            1,
            1.75,
            80.2,
            "SoilSocCarbonMrv_HorecaKitchenSupply_grower_70pct_pay_Lot005"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_006",
            "no_till_085t_ha_mandispotauction",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            48,
            2,
            1.9,
            97.0,
            "SoilSocCarbonMrv_MandiSpotAuction_no_till_085t_ha_Lot006"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_007",
            "cover_crop_055t_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            66,
            3,
            2.05,
            96.4,
            "SoilSocCarbonMrv_PulpProcessingDiv_cover_crop_055t_Lot007"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_008",
            "biochar_sequester_villagecollection",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            94,
            4,
            1.0,
            93.0,
            "SoilSocCarbonMrv_VillageCollection_biochar_sequester_Lot008"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_009",
            "verra_audit_sample_hydrocoolingbay",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            137,
            5,
            1.15,
            89.2,
            "SoilSocCarbonMrv_HydroCoolingBay_verra_audit_sample_Lot009"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_010",
            "grower_70pct_pay_controlledatmos",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            190,
            1,
            1.3,
            84.7,
            "SoilSocCarbonMrv_ControlledAtmos_grower_70pct_pay_Lot010"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_011",
            "no_till_085t_ha_citycrossdock",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            253,
            2,
            1.45,
            80.2,
            "SoilSocCarbonMrv_CityCrossDock_no_till_085t_ha_Lot011"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_012",
            "cover_crop_055t_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            66,
            3,
            1.6,
            97.0,
            "SoilSocCarbonMrv_KiranaMorningDrop_cover_crop_055t_Lot012"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_013",
            "biochar_sequester_directharvestbox",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            84,
            4,
            1.75,
            96.4,
            "SoilSocCarbonMrv_DirectHarvestBox_biochar_sequester_Lot013"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_014",
            "verra_audit_sample_exportphytolane",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            112,
            5,
            1.9,
            93.0,
            "SoilSocCarbonMrv_ExportPhytoLane_verra_audit_sample_Lot014"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_015",
            "grower_70pct_pay_foodbankrecovery",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            155,
            1,
            2.05,
            89.2,
            "SoilSocCarbonMrv_FoodBankRecovery_grower_70pct_pay_Lot015"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_016",
            "no_till_085t_ha_fpoaggregation",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            208,
            2,
            1.0,
            84.7,
            "SoilSocCarbonMrv_FpoAggregation_no_till_085t_ha_Lot016"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_017",
            "cover_crop_055t_packhouseline",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            271,
            3,
            1.15,
            80.2,
            "SoilSocCarbonMrv_PackhouseLine_cover_crop_055t_Lot017"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_018",
            "biochar_sequester_reefertrunkline",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            84,
            4,
            1.3,
            97.0,
            "SoilSocCarbonMrv_ReeferTrunkLine_biochar_sequester_Lot018"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_019",
            "verra_audit_sample_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            45,
            5,
            1.45,
            96.4,
            "SoilSocCarbonMrv_HyperlocalDarkStore_verra_audit_sample_Lot019"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_020",
            "grower_70pct_pay_horecakitchensupply",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            73,
            1,
            1.6,
            93.0,
            "SoilSocCarbonMrv_HorecaKitchenSupply_grower_70pct_pay_Lot020"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_021",
            "no_till_085t_ha_mandispotauction",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            116,
            2,
            1.75,
            89.2,
            "SoilSocCarbonMrv_MandiSpotAuction_no_till_085t_ha_Lot021"
        ));
        return rows;
    }

    private static List<SoilSocCarbonMrvControlSpec> loadSortingStageSpecs() {
        List<SoilSocCarbonMrvControlSpec> rows = new ArrayList<>(22);
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_022",
            "cover_crop_055t_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "TableGrapes_SoilSocCarbonMrv",
            229,
            3,
            1.9,
            81.4,
            "SoilSocCarbonMrv_HyperlocalDarkStore_cover_crop_055t_Lot022"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_023",
            "biochar_sequester_horecakitchensupply",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "HighOilGroundnut_SoilSocCarbonMrv",
            42,
            4,
            2.05,
            93.2,
            "SoilSocCarbonMrv_HorecaKitchenSupply_biochar_sequester_Lot023"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_024",
            "verra_audit_sample_mandispotauction",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "LeafyGreens_SoilSocCarbonMrv",
            60,
            5,
            1.0,
            97.0,
            "SoilSocCarbonMrv_MandiSpotAuction_verra_audit_sample_Lot024"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_025",
            "grower_70pct_pay_pulpprocessingdiv",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "BasmatiPaddy_SoilSocCarbonMrv",
            88,
            1,
            1.15,
            94.2,
            "SoilSocCarbonMrv_PulpProcessingDiv_grower_70pct_pay_Lot025"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_026",
            "no_till_085t_ha_villagecollection",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "ExoticBerries_SoilSocCarbonMrv",
            131,
            2,
            1.3,
            90.4,
            "SoilSocCarbonMrv_VillageCollection_no_till_085t_ha_Lot026"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_027",
            "cover_crop_055t_hydrocoolingbay",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "TableGrapes_SoilSocCarbonMrv",
            184,
            3,
            1.45,
            85.9,
            "SoilSocCarbonMrv_HydroCoolingBay_cover_crop_055t_Lot027"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_028",
            "biochar_sequester_controlledatmos",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "HighOilGroundnut_SoilSocCarbonMrv",
            247,
            4,
            1.6,
            81.4,
            "SoilSocCarbonMrv_ControlledAtmos_biochar_sequester_Lot028"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_029",
            "verra_audit_sample_citycrossdock",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "LeafyGreens_SoilSocCarbonMrv",
            60,
            5,
            1.75,
            93.2,
            "SoilSocCarbonMrv_CityCrossDock_verra_audit_sample_Lot029"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_030",
            "grower_70pct_pay_kiranamorningdrop",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "BasmatiPaddy_SoilSocCarbonMrv",
            78,
            1,
            1.9,
            97.0,
            "SoilSocCarbonMrv_KiranaMorningDrop_grower_70pct_pay_Lot030"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_031",
            "no_till_085t_ha_directharvestbox",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "ExoticBerries_SoilSocCarbonMrv",
            106,
            2,
            2.05,
            94.2,
            "SoilSocCarbonMrv_DirectHarvestBox_no_till_085t_ha_Lot031"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_032",
            "cover_crop_055t_exportphytolane",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "TableGrapes_SoilSocCarbonMrv",
            149,
            3,
            1.0,
            90.4,
            "SoilSocCarbonMrv_ExportPhytoLane_cover_crop_055t_Lot032"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_033",
            "biochar_sequester_foodbankrecovery",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "HighOilGroundnut_SoilSocCarbonMrv",
            202,
            4,
            1.15,
            85.9,
            "SoilSocCarbonMrv_FoodBankRecovery_biochar_sequester_Lot033"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_034",
            "verra_audit_sample_fpoaggregation",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "LeafyGreens_SoilSocCarbonMrv",
            265,
            5,
            1.3,
            81.4,
            "SoilSocCarbonMrv_FpoAggregation_verra_audit_sample_Lot034"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_035",
            "grower_70pct_pay_packhouseline",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "BasmatiPaddy_SoilSocCarbonMrv",
            78,
            1,
            1.45,
            93.2,
            "SoilSocCarbonMrv_PackhouseLine_grower_70pct_pay_Lot035"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_036",
            "no_till_085t_ha_reefertrunkline",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "ExoticBerries_SoilSocCarbonMrv",
            96,
            2,
            1.6,
            97.0,
            "SoilSocCarbonMrv_ReeferTrunkLine_no_till_085t_ha_Lot036"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_037",
            "cover_crop_055t_hyperlocaldarkstore",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "TableGrapes_SoilSocCarbonMrv",
            124,
            3,
            1.75,
            94.2,
            "SoilSocCarbonMrv_HyperlocalDarkStore_cover_crop_055t_Lot037"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_038",
            "biochar_sequester_horecakitchensupply",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "HighOilGroundnut_SoilSocCarbonMrv",
            110,
            4,
            1.9,
            90.4,
            "SoilSocCarbonMrv_HorecaKitchenSupply_biochar_sequester_Lot038"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_039",
            "verra_audit_sample_mandispotauction",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "LeafyGreens_SoilSocCarbonMrv",
            163,
            5,
            2.05,
            85.9,
            "SoilSocCarbonMrv_MandiSpotAuction_verra_audit_sample_Lot039"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_040",
            "grower_70pct_pay_pulpprocessingdiv",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "BasmatiPaddy_SoilSocCarbonMrv",
            226,
            1,
            1.0,
            81.4,
            "SoilSocCarbonMrv_PulpProcessingDiv_grower_70pct_pay_Lot040"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_041",
            "no_till_085t_ha_villagecollection",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "ExoticBerries_SoilSocCarbonMrv",
            39,
            2,
            1.15,
            93.2,
            "SoilSocCarbonMrv_VillageCollection_no_till_085t_ha_Lot041"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_042",
            "cover_crop_055t_hydrocoolingbay",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "TableGrapes_SoilSocCarbonMrv",
            57,
            3,
            1.3,
            97.0,
            "SoilSocCarbonMrv_HydroCoolingBay_cover_crop_055t_Lot042"
        ));
        return rows;
    }

    private static List<SoilSocCarbonMrvControlSpec> loadColdTransitStageSpecs() {
        List<SoilSocCarbonMrvControlSpec> rows = new ArrayList<>(22);
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_043",
            "biochar_sequester_pulpprocessingdiv",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            125,
            4,
            1.45,
            91.6,
            "SoilSocCarbonMrv_PulpProcessingDiv_biochar_sequester_Lot043"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_044",
            "verra_audit_sample_villagecollection",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            178,
            5,
            1.6,
            87.1,
            "SoilSocCarbonMrv_VillageCollection_verra_audit_sample_Lot044"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_045",
            "grower_70pct_pay_hydrocoolingbay",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            241,
            1,
            1.75,
            82.6,
            "SoilSocCarbonMrv_HydroCoolingBay_grower_70pct_pay_Lot045"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_046",
            "no_till_085t_ha_controlledatmos",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            54,
            2,
            1.9,
            94.4,
            "SoilSocCarbonMrv_ControlledAtmos_no_till_085t_ha_Lot046"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_047",
            "cover_crop_055t_citycrossdock",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            72,
            3,
            2.05,
            91.6,
            "SoilSocCarbonMrv_CityCrossDock_cover_crop_055t_Lot047"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_048",
            "biochar_sequester_kiranamorningdrop",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            100,
            4,
            1.0,
            95.4,
            "SoilSocCarbonMrv_KiranaMorningDrop_biochar_sequester_Lot048"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_049",
            "verra_audit_sample_directharvestbox",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            143,
            5,
            1.15,
            91.6,
            "SoilSocCarbonMrv_DirectHarvestBox_verra_audit_sample_Lot049"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_050",
            "grower_70pct_pay_exportphytolane",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            196,
            1,
            1.3,
            87.1,
            "SoilSocCarbonMrv_ExportPhytoLane_grower_70pct_pay_Lot050"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_051",
            "no_till_085t_ha_foodbankrecovery",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            259,
            2,
            1.45,
            82.6,
            "SoilSocCarbonMrv_FoodBankRecovery_no_till_085t_ha_Lot051"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_052",
            "cover_crop_055t_fpoaggregation",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            72,
            3,
            1.6,
            94.4,
            "SoilSocCarbonMrv_FpoAggregation_cover_crop_055t_Lot052"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_053",
            "biochar_sequester_packhouseline",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            90,
            4,
            1.75,
            91.6,
            "SoilSocCarbonMrv_PackhouseLine_biochar_sequester_Lot053"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_054",
            "verra_audit_sample_reefertrunkline",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            118,
            5,
            1.9,
            95.4,
            "SoilSocCarbonMrv_ReeferTrunkLine_verra_audit_sample_Lot054"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_055",
            "grower_70pct_pay_hyperlocaldarkstore",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            161,
            1,
            2.05,
            91.6,
            "SoilSocCarbonMrv_HyperlocalDarkStore_grower_70pct_pay_Lot055"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_056",
            "no_till_085t_ha_horecakitchensupply",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            214,
            2,
            1.0,
            87.1,
            "SoilSocCarbonMrv_HorecaKitchenSupply_no_till_085t_ha_Lot056"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_057",
            "cover_crop_055t_mandispotauction",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            220,
            3,
            1.15,
            82.6,
            "SoilSocCarbonMrv_MandiSpotAuction_cover_crop_055t_Lot057"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_058",
            "biochar_sequester_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            33,
            4,
            1.3,
            94.4,
            "SoilSocCarbonMrv_PulpProcessingDiv_biochar_sequester_Lot058"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_059",
            "verra_audit_sample_villagecollection",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            51,
            5,
            1.45,
            91.6,
            "SoilSocCarbonMrv_VillageCollection_verra_audit_sample_Lot059"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_060",
            "grower_70pct_pay_hydrocoolingbay",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            79,
            1,
            1.6,
            95.4,
            "SoilSocCarbonMrv_HydroCoolingBay_grower_70pct_pay_Lot060"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_061",
            "no_till_085t_ha_controlledatmos",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            122,
            2,
            1.75,
            91.6,
            "SoilSocCarbonMrv_ControlledAtmos_no_till_085t_ha_Lot061"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_062",
            "cover_crop_055t_citycrossdock",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            175,
            3,
            1.9,
            87.1,
            "SoilSocCarbonMrv_CityCrossDock_cover_crop_055t_Lot062"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_063",
            "biochar_sequester_kiranamorningdrop",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            238,
            4,
            2.05,
            82.6,
            "SoilSocCarbonMrv_KiranaMorningDrop_biochar_sequester_Lot063"
        ));
        return rows;
    }

    private static List<SoilSocCarbonMrvControlSpec> loadDarkStoreStageSpecs() {
        List<SoilSocCarbonMrvControlSpec> rows = new ArrayList<>(22);
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_064",
            "verra_audit_sample_controlledatmos",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "BasmatiPaddy_SoilSocCarbonMrv",
            66,
            5,
            1.0,
            92.8,
            "SoilSocCarbonMrv_ControlledAtmos_verra_audit_sample_Lot064"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_065",
            "grower_70pct_pay_citycrossdock",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "ExoticBerries_SoilSocCarbonMrv",
            94,
            1,
            1.15,
            89.4,
            "SoilSocCarbonMrv_CityCrossDock_grower_70pct_pay_Lot065"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_066",
            "no_till_085t_ha_kiranamorningdrop",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "TableGrapes_SoilSocCarbonMrv",
            137,
            2,
            1.3,
            92.8,
            "SoilSocCarbonMrv_KiranaMorningDrop_no_till_085t_ha_Lot066"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_067",
            "cover_crop_055t_directharvestbox",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "HighOilGroundnut_SoilSocCarbonMrv",
            190,
            3,
            1.45,
            88.3,
            "SoilSocCarbonMrv_DirectHarvestBox_cover_crop_055t_Lot067"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_068",
            "biochar_sequester_exportphytolane",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "LeafyGreens_SoilSocCarbonMrv",
            253,
            4,
            1.6,
            83.8,
            "SoilSocCarbonMrv_ExportPhytoLane_biochar_sequester_Lot068"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_069",
            "verra_audit_sample_foodbankrecovery",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "BasmatiPaddy_SoilSocCarbonMrv",
            66,
            5,
            1.75,
            95.6,
            "SoilSocCarbonMrv_FoodBankRecovery_verra_audit_sample_Lot069"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_070",
            "grower_70pct_pay_fpoaggregation",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "ExoticBerries_SoilSocCarbonMrv",
            84,
            1,
            1.9,
            92.8,
            "SoilSocCarbonMrv_FpoAggregation_grower_70pct_pay_Lot070"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_071",
            "no_till_085t_ha_packhouseline",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "TableGrapes_SoilSocCarbonMrv",
            112,
            2,
            2.05,
            89.4,
            "SoilSocCarbonMrv_PackhouseLine_no_till_085t_ha_Lot071"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_072",
            "cover_crop_055t_reefertrunkline",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "HighOilGroundnut_SoilSocCarbonMrv",
            155,
            3,
            1.0,
            92.8,
            "SoilSocCarbonMrv_ReeferTrunkLine_cover_crop_055t_Lot072"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_073",
            "biochar_sequester_hyperlocaldarkstore",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "LeafyGreens_SoilSocCarbonMrv",
            208,
            4,
            1.15,
            88.3,
            "SoilSocCarbonMrv_HyperlocalDarkStore_biochar_sequester_Lot073"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_074",
            "verra_audit_sample_horecakitchensupply",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "BasmatiPaddy_SoilSocCarbonMrv",
            271,
            5,
            1.3,
            83.8,
            "SoilSocCarbonMrv_HorecaKitchenSupply_verra_audit_sample_Lot074"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_075",
            "grower_70pct_pay_mandispotauction",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "ExoticBerries_SoilSocCarbonMrv",
            84,
            1,
            1.45,
            95.6,
            "SoilSocCarbonMrv_MandiSpotAuction_grower_70pct_pay_Lot075"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_076",
            "no_till_085t_ha_pulpprocessingdiv",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "TableGrapes_SoilSocCarbonMrv",
            45,
            2,
            1.6,
            92.8,
            "SoilSocCarbonMrv_PulpProcessingDiv_no_till_085t_ha_Lot076"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_077",
            "cover_crop_055t_villagecollection",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "HighOilGroundnut_SoilSocCarbonMrv",
            73,
            3,
            1.75,
            89.4,
            "SoilSocCarbonMrv_VillageCollection_cover_crop_055t_Lot077"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_078",
            "biochar_sequester_hydrocoolingbay",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "LeafyGreens_SoilSocCarbonMrv",
            116,
            4,
            1.9,
            92.8,
            "SoilSocCarbonMrv_HydroCoolingBay_biochar_sequester_Lot078"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_079",
            "verra_audit_sample_controlledatmos",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "BasmatiPaddy_SoilSocCarbonMrv",
            169,
            5,
            2.05,
            88.3,
            "SoilSocCarbonMrv_ControlledAtmos_verra_audit_sample_Lot079"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_080",
            "grower_70pct_pay_citycrossdock",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "ExoticBerries_SoilSocCarbonMrv",
            232,
            1,
            1.0,
            83.8,
            "SoilSocCarbonMrv_CityCrossDock_grower_70pct_pay_Lot080"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_081",
            "no_till_085t_ha_kiranamorningdrop",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "TableGrapes_SoilSocCarbonMrv",
            45,
            2,
            1.15,
            95.6,
            "SoilSocCarbonMrv_KiranaMorningDrop_no_till_085t_ha_Lot081"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_082",
            "cover_crop_055t_directharvestbox",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "HighOilGroundnut_SoilSocCarbonMrv",
            63,
            3,
            1.3,
            92.8,
            "SoilSocCarbonMrv_DirectHarvestBox_cover_crop_055t_Lot082"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_083",
            "biochar_sequester_exportphytolane",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "LeafyGreens_SoilSocCarbonMrv",
            91,
            4,
            1.45,
            89.4,
            "SoilSocCarbonMrv_ExportPhytoLane_biochar_sequester_Lot083"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_084",
            "verra_audit_sample_foodbankrecovery",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "BasmatiPaddy_SoilSocCarbonMrv",
            134,
            5,
            1.6,
            92.8,
            "SoilSocCarbonMrv_FoodBankRecovery_verra_audit_sample_Lot084"
        ));
        return rows;
    }

    private static List<SoilSocCarbonMrvControlSpec> loadSettlementStageSpecs() {
        List<SoilSocCarbonMrvControlSpec> rows = new ArrayList<>(22);
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_085",
            "grower_70pct_pay_directharvestbox",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            247,
            1,
            1.75,
            85.0,
            "SoilSocCarbonMrv_DirectHarvestBox_grower_70pct_pay_Lot085"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_086",
            "no_till_085t_ha_exportphytolane",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            60,
            2,
            1.9,
            96.8,
            "SoilSocCarbonMrv_ExportPhytoLane_no_till_085t_ha_Lot086"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_087",
            "cover_crop_055t_foodbankrecovery",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            78,
            3,
            2.05,
            94.0,
            "SoilSocCarbonMrv_FoodBankRecovery_cover_crop_055t_Lot087"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_088",
            "biochar_sequester_fpoaggregation",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            106,
            4,
            1.0,
            90.6,
            "SoilSocCarbonMrv_FpoAggregation_biochar_sequester_Lot088"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_089",
            "verra_audit_sample_packhouseline",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            149,
            5,
            1.15,
            86.8,
            "SoilSocCarbonMrv_PackhouseLine_verra_audit_sample_Lot089"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_090",
            "grower_70pct_pay_reefertrunkline",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            202,
            1,
            1.3,
            89.5,
            "SoilSocCarbonMrv_ReeferTrunkLine_grower_70pct_pay_Lot090"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_091",
            "no_till_085t_ha_hyperlocaldarkstore",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            265,
            2,
            1.45,
            85.0,
            "SoilSocCarbonMrv_HyperlocalDarkStore_no_till_085t_ha_Lot091"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_092",
            "cover_crop_055t_horecakitchensupply",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            78,
            3,
            1.6,
            96.8,
            "SoilSocCarbonMrv_HorecaKitchenSupply_cover_crop_055t_Lot092"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_093",
            "biochar_sequester_mandispotauction",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            96,
            4,
            1.75,
            94.0,
            "SoilSocCarbonMrv_MandiSpotAuction_biochar_sequester_Lot093"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_094",
            "verra_audit_sample_pulpprocessingdiv",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            124,
            5,
            1.9,
            90.6,
            "SoilSocCarbonMrv_PulpProcessingDiv_verra_audit_sample_Lot094"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_095",
            "grower_70pct_pay_villagecollection",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            110,
            1,
            2.05,
            86.8,
            "SoilSocCarbonMrv_VillageCollection_grower_70pct_pay_Lot095"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_096",
            "no_till_085t_ha_hydrocoolingbay",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            163,
            2,
            1.0,
            89.5,
            "SoilSocCarbonMrv_HydroCoolingBay_no_till_085t_ha_Lot096"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_097",
            "cover_crop_055t_controlledatmos",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            226,
            3,
            1.15,
            85.0,
            "SoilSocCarbonMrv_ControlledAtmos_cover_crop_055t_Lot097"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_098",
            "biochar_sequester_citycrossdock",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            39,
            4,
            1.3,
            96.8,
            "SoilSocCarbonMrv_CityCrossDock_biochar_sequester_Lot098"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_099",
            "verra_audit_sample_kiranamorningdrop",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            57,
            5,
            1.45,
            94.0,
            "SoilSocCarbonMrv_KiranaMorningDrop_verra_audit_sample_Lot099"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_100",
            "grower_70pct_pay_directharvestbox",
            "UPI_T1_SETTLE_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            85,
            1,
            1.6,
            90.6,
            "SoilSocCarbonMrv_DirectHarvestBox_grower_70pct_pay_Lot100"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_no_till_085t_ha_101",
            "no_till_085t_ha_exportphytolane",
            "IOT_LORA_POLL_SOILSOCCARBONMRV",
            "SpiceCardamom_SoilSocCarbonMrv",
            128,
            2,
            1.75,
            86.8,
            "SoilSocCarbonMrv_ExportPhytoLane_no_till_085t_ha_Lot101"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_cover_crop_055t_102",
            "cover_crop_055t_foodbankrecovery",
            "VRP_MILK_RUN_SOILSOCCARBONMRV",
            "CitrusOrchards_SoilSocCarbonMrv",
            181,
            3,
            1.9,
            89.5,
            "SoilSocCarbonMrv_FoodBankRecovery_cover_crop_055t_Lot102"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_biochar_sequester_103",
            "biochar_sequester_fpoaggregation",
            "COA_MRL_ASSAY_SOILSOCCARBONMRV",
            "A2DairyColdChain_SoilSocCarbonMrv",
            244,
            4,
            2.05,
            85.0,
            "SoilSocCarbonMrv_FpoAggregation_biochar_sequester_Lot103"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_verra_audit_sample_104",
            "verra_audit_sample_packhouseline",
            "COLD_CHAIN_2_4C_SOILSOCCARBONMRV",
            "SolanaceousVeg_SoilSocCarbonMrv",
            57,
            5,
            1.0,
            96.8,
            "SoilSocCarbonMrv_PackhouseLine_verra_audit_sample_Lot104"
        ));
        rows.add(new SoilSocCarbonMrvControlSpec(
            "ac_soil_soc_carbon_mrv_grower_70pct_pay_105",
            "grower_70pct_pay_reefertrunkline",
            "FEFO_LOT_LOCK_SOILSOCCARBONMRV",
            "DurumWheat_SoilSocCarbonMrv",
            75,
            1,
            1.15,
            94.0,
            "SoilSocCarbonMrv_ReeferTrunkLine_grower_70pct_pay_Lot105"
        ));
        return rows;
    }

    public double computeSoilSocCarbonMrvNoTill085tHaYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SoilSocCarbonMrv.no_till_085t_ha");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSoilSocCarbonMrvCoverCrop055tYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SoilSocCarbonMrv.cover_crop_055t");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSoilSocCarbonMrvBiocharSequesterYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SoilSocCarbonMrv.biochar_sequester");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSoilSocCarbonMrvVerraAuditSampleYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SoilSocCarbonMrv.verra_audit_sample");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeSoilSocCarbonMrvGrower70pctPayYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for SoilSocCarbonMrv.grower_70pct_pay");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
