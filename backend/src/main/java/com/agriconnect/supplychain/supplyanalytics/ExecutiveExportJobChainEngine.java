package com.agriconnect.supplychain.supplyanalytics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ExecutiveExportJobChainEngine {

    public record ExecutiveExportJobControlSpec(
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

    public record ExecutiveExportJobComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ExecutiveExportJobControlSpec> exceptionsFound
    ) {}

    private final Map<String, ExecutiveExportJobControlSpec> specLedger = new LinkedHashMap<>();

    public ExecutiveExportJobChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ExecutiveExportJobControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ExecutiveExportJobComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ExecutiveExportJobControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ExecutiveExportJobComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ExecutiveExportJobControlSpec> loadHarvestStageSpecs() {
        List<ExecutiveExportJobControlSpec> rows = new ArrayList<>(22);
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_001",
            "csv_formula_guard_fpoaggregation",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            48,
            2,
            1.15,
            96.4,
            "ExecutiveExportJob_FpoAggregation_csv_formula_guard_Lot001"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_002",
            "pdf_summary_tables_packhouseline",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            76,
            3,
            1.3,
            93.0,
            "ExecutiveExportJob_PackhouseLine_pdf_summary_tables_Lot002"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_003",
            "role_pii_mask_reefertrunkline",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            119,
            4,
            1.45,
            89.2,
            "ExecutiveExportJob_ReeferTrunkLine_role_pii_mask_Lot003"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_004",
            "signed_s3_link_hyperlocaldarkstore",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            172,
            5,
            1.6,
            84.7,
            "ExecutiveExportJob_HyperlocalDarkStore_signed_s3_link_Lot004"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_005",
            "audit_dl_stamp_horecakitchensupply",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            235,
            1,
            1.75,
            80.2,
            "ExecutiveExportJob_HorecaKitchenSupply_audit_dl_stamp_Lot005"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_006",
            "csv_formula_guard_mandispotauction",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            48,
            2,
            1.9,
            97.0,
            "ExecutiveExportJob_MandiSpotAuction_csv_formula_guard_Lot006"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_007",
            "pdf_summary_tables_pulpprocessingdiv",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            66,
            3,
            2.05,
            96.4,
            "ExecutiveExportJob_PulpProcessingDiv_pdf_summary_tables_Lot007"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_008",
            "role_pii_mask_villagecollection",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            94,
            4,
            1.0,
            93.0,
            "ExecutiveExportJob_VillageCollection_role_pii_mask_Lot008"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_009",
            "signed_s3_link_hydrocoolingbay",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            137,
            5,
            1.15,
            89.2,
            "ExecutiveExportJob_HydroCoolingBay_signed_s3_link_Lot009"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_010",
            "audit_dl_stamp_controlledatmos",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            190,
            1,
            1.3,
            84.7,
            "ExecutiveExportJob_ControlledAtmos_audit_dl_stamp_Lot010"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_011",
            "csv_formula_guard_citycrossdock",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            253,
            2,
            1.45,
            80.2,
            "ExecutiveExportJob_CityCrossDock_csv_formula_guard_Lot011"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_012",
            "pdf_summary_tables_kiranamorningdrop",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            66,
            3,
            1.6,
            97.0,
            "ExecutiveExportJob_KiranaMorningDrop_pdf_summary_tables_Lot012"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_013",
            "role_pii_mask_directharvestbox",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            84,
            4,
            1.75,
            96.4,
            "ExecutiveExportJob_DirectHarvestBox_role_pii_mask_Lot013"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_014",
            "signed_s3_link_exportphytolane",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            112,
            5,
            1.9,
            93.0,
            "ExecutiveExportJob_ExportPhytoLane_signed_s3_link_Lot014"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_015",
            "audit_dl_stamp_foodbankrecovery",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            155,
            1,
            2.05,
            89.2,
            "ExecutiveExportJob_FoodBankRecovery_audit_dl_stamp_Lot015"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_016",
            "csv_formula_guard_fpoaggregation",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            208,
            2,
            1.0,
            84.7,
            "ExecutiveExportJob_FpoAggregation_csv_formula_guard_Lot016"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_017",
            "pdf_summary_tables_packhouseline",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            271,
            3,
            1.15,
            80.2,
            "ExecutiveExportJob_PackhouseLine_pdf_summary_tables_Lot017"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_018",
            "role_pii_mask_reefertrunkline",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            84,
            4,
            1.3,
            97.0,
            "ExecutiveExportJob_ReeferTrunkLine_role_pii_mask_Lot018"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_019",
            "signed_s3_link_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            45,
            5,
            1.45,
            96.4,
            "ExecutiveExportJob_HyperlocalDarkStore_signed_s3_link_Lot019"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_020",
            "audit_dl_stamp_horecakitchensupply",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            73,
            1,
            1.6,
            93.0,
            "ExecutiveExportJob_HorecaKitchenSupply_audit_dl_stamp_Lot020"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_021",
            "csv_formula_guard_mandispotauction",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            116,
            2,
            1.75,
            89.2,
            "ExecutiveExportJob_MandiSpotAuction_csv_formula_guard_Lot021"
        ));
        return rows;
    }

    private static List<ExecutiveExportJobControlSpec> loadSortingStageSpecs() {
        List<ExecutiveExportJobControlSpec> rows = new ArrayList<>(22);
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_022",
            "pdf_summary_tables_hyperlocaldarkstore",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "TableGrapes_ExecutiveExportJob",
            229,
            3,
            1.9,
            81.4,
            "ExecutiveExportJob_HyperlocalDarkStore_pdf_summary_tables_Lot022"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_023",
            "role_pii_mask_horecakitchensupply",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "HighOilGroundnut_ExecutiveExportJob",
            42,
            4,
            2.05,
            93.2,
            "ExecutiveExportJob_HorecaKitchenSupply_role_pii_mask_Lot023"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_024",
            "signed_s3_link_mandispotauction",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "LeafyGreens_ExecutiveExportJob",
            60,
            5,
            1.0,
            97.0,
            "ExecutiveExportJob_MandiSpotAuction_signed_s3_link_Lot024"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_025",
            "audit_dl_stamp_pulpprocessingdiv",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "BasmatiPaddy_ExecutiveExportJob",
            88,
            1,
            1.15,
            94.2,
            "ExecutiveExportJob_PulpProcessingDiv_audit_dl_stamp_Lot025"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_026",
            "csv_formula_guard_villagecollection",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "ExoticBerries_ExecutiveExportJob",
            131,
            2,
            1.3,
            90.4,
            "ExecutiveExportJob_VillageCollection_csv_formula_guard_Lot026"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_027",
            "pdf_summary_tables_hydrocoolingbay",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "TableGrapes_ExecutiveExportJob",
            184,
            3,
            1.45,
            85.9,
            "ExecutiveExportJob_HydroCoolingBay_pdf_summary_tables_Lot027"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_028",
            "role_pii_mask_controlledatmos",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "HighOilGroundnut_ExecutiveExportJob",
            247,
            4,
            1.6,
            81.4,
            "ExecutiveExportJob_ControlledAtmos_role_pii_mask_Lot028"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_029",
            "signed_s3_link_citycrossdock",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "LeafyGreens_ExecutiveExportJob",
            60,
            5,
            1.75,
            93.2,
            "ExecutiveExportJob_CityCrossDock_signed_s3_link_Lot029"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_030",
            "audit_dl_stamp_kiranamorningdrop",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "BasmatiPaddy_ExecutiveExportJob",
            78,
            1,
            1.9,
            97.0,
            "ExecutiveExportJob_KiranaMorningDrop_audit_dl_stamp_Lot030"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_031",
            "csv_formula_guard_directharvestbox",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "ExoticBerries_ExecutiveExportJob",
            106,
            2,
            2.05,
            94.2,
            "ExecutiveExportJob_DirectHarvestBox_csv_formula_guard_Lot031"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_032",
            "pdf_summary_tables_exportphytolane",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "TableGrapes_ExecutiveExportJob",
            149,
            3,
            1.0,
            90.4,
            "ExecutiveExportJob_ExportPhytoLane_pdf_summary_tables_Lot032"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_033",
            "role_pii_mask_foodbankrecovery",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "HighOilGroundnut_ExecutiveExportJob",
            202,
            4,
            1.15,
            85.9,
            "ExecutiveExportJob_FoodBankRecovery_role_pii_mask_Lot033"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_034",
            "signed_s3_link_fpoaggregation",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "LeafyGreens_ExecutiveExportJob",
            265,
            5,
            1.3,
            81.4,
            "ExecutiveExportJob_FpoAggregation_signed_s3_link_Lot034"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_035",
            "audit_dl_stamp_packhouseline",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "BasmatiPaddy_ExecutiveExportJob",
            78,
            1,
            1.45,
            93.2,
            "ExecutiveExportJob_PackhouseLine_audit_dl_stamp_Lot035"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_036",
            "csv_formula_guard_reefertrunkline",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "ExoticBerries_ExecutiveExportJob",
            96,
            2,
            1.6,
            97.0,
            "ExecutiveExportJob_ReeferTrunkLine_csv_formula_guard_Lot036"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_037",
            "pdf_summary_tables_hyperlocaldarkstore",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "TableGrapes_ExecutiveExportJob",
            124,
            3,
            1.75,
            94.2,
            "ExecutiveExportJob_HyperlocalDarkStore_pdf_summary_tables_Lot037"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_038",
            "role_pii_mask_horecakitchensupply",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "HighOilGroundnut_ExecutiveExportJob",
            110,
            4,
            1.9,
            90.4,
            "ExecutiveExportJob_HorecaKitchenSupply_role_pii_mask_Lot038"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_039",
            "signed_s3_link_mandispotauction",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "LeafyGreens_ExecutiveExportJob",
            163,
            5,
            2.05,
            85.9,
            "ExecutiveExportJob_MandiSpotAuction_signed_s3_link_Lot039"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_040",
            "audit_dl_stamp_pulpprocessingdiv",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "BasmatiPaddy_ExecutiveExportJob",
            226,
            1,
            1.0,
            81.4,
            "ExecutiveExportJob_PulpProcessingDiv_audit_dl_stamp_Lot040"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_041",
            "csv_formula_guard_villagecollection",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "ExoticBerries_ExecutiveExportJob",
            39,
            2,
            1.15,
            93.2,
            "ExecutiveExportJob_VillageCollection_csv_formula_guard_Lot041"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_042",
            "pdf_summary_tables_hydrocoolingbay",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "TableGrapes_ExecutiveExportJob",
            57,
            3,
            1.3,
            97.0,
            "ExecutiveExportJob_HydroCoolingBay_pdf_summary_tables_Lot042"
        ));
        return rows;
    }

    private static List<ExecutiveExportJobControlSpec> loadColdTransitStageSpecs() {
        List<ExecutiveExportJobControlSpec> rows = new ArrayList<>(22);
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_043",
            "role_pii_mask_pulpprocessingdiv",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            125,
            4,
            1.45,
            91.6,
            "ExecutiveExportJob_PulpProcessingDiv_role_pii_mask_Lot043"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_044",
            "signed_s3_link_villagecollection",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            178,
            5,
            1.6,
            87.1,
            "ExecutiveExportJob_VillageCollection_signed_s3_link_Lot044"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_045",
            "audit_dl_stamp_hydrocoolingbay",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            241,
            1,
            1.75,
            82.6,
            "ExecutiveExportJob_HydroCoolingBay_audit_dl_stamp_Lot045"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_046",
            "csv_formula_guard_controlledatmos",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            54,
            2,
            1.9,
            94.4,
            "ExecutiveExportJob_ControlledAtmos_csv_formula_guard_Lot046"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_047",
            "pdf_summary_tables_citycrossdock",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            72,
            3,
            2.05,
            91.6,
            "ExecutiveExportJob_CityCrossDock_pdf_summary_tables_Lot047"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_048",
            "role_pii_mask_kiranamorningdrop",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            100,
            4,
            1.0,
            95.4,
            "ExecutiveExportJob_KiranaMorningDrop_role_pii_mask_Lot048"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_049",
            "signed_s3_link_directharvestbox",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            143,
            5,
            1.15,
            91.6,
            "ExecutiveExportJob_DirectHarvestBox_signed_s3_link_Lot049"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_050",
            "audit_dl_stamp_exportphytolane",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            196,
            1,
            1.3,
            87.1,
            "ExecutiveExportJob_ExportPhytoLane_audit_dl_stamp_Lot050"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_051",
            "csv_formula_guard_foodbankrecovery",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            259,
            2,
            1.45,
            82.6,
            "ExecutiveExportJob_FoodBankRecovery_csv_formula_guard_Lot051"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_052",
            "pdf_summary_tables_fpoaggregation",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            72,
            3,
            1.6,
            94.4,
            "ExecutiveExportJob_FpoAggregation_pdf_summary_tables_Lot052"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_053",
            "role_pii_mask_packhouseline",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            90,
            4,
            1.75,
            91.6,
            "ExecutiveExportJob_PackhouseLine_role_pii_mask_Lot053"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_054",
            "signed_s3_link_reefertrunkline",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            118,
            5,
            1.9,
            95.4,
            "ExecutiveExportJob_ReeferTrunkLine_signed_s3_link_Lot054"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_055",
            "audit_dl_stamp_hyperlocaldarkstore",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            161,
            1,
            2.05,
            91.6,
            "ExecutiveExportJob_HyperlocalDarkStore_audit_dl_stamp_Lot055"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_056",
            "csv_formula_guard_horecakitchensupply",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            214,
            2,
            1.0,
            87.1,
            "ExecutiveExportJob_HorecaKitchenSupply_csv_formula_guard_Lot056"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_057",
            "pdf_summary_tables_mandispotauction",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            220,
            3,
            1.15,
            82.6,
            "ExecutiveExportJob_MandiSpotAuction_pdf_summary_tables_Lot057"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_058",
            "role_pii_mask_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            33,
            4,
            1.3,
            94.4,
            "ExecutiveExportJob_PulpProcessingDiv_role_pii_mask_Lot058"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_059",
            "signed_s3_link_villagecollection",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            51,
            5,
            1.45,
            91.6,
            "ExecutiveExportJob_VillageCollection_signed_s3_link_Lot059"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_060",
            "audit_dl_stamp_hydrocoolingbay",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            79,
            1,
            1.6,
            95.4,
            "ExecutiveExportJob_HydroCoolingBay_audit_dl_stamp_Lot060"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_061",
            "csv_formula_guard_controlledatmos",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            122,
            2,
            1.75,
            91.6,
            "ExecutiveExportJob_ControlledAtmos_csv_formula_guard_Lot061"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_062",
            "pdf_summary_tables_citycrossdock",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            175,
            3,
            1.9,
            87.1,
            "ExecutiveExportJob_CityCrossDock_pdf_summary_tables_Lot062"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_063",
            "role_pii_mask_kiranamorningdrop",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            238,
            4,
            2.05,
            82.6,
            "ExecutiveExportJob_KiranaMorningDrop_role_pii_mask_Lot063"
        ));
        return rows;
    }

    private static List<ExecutiveExportJobControlSpec> loadDarkStoreStageSpecs() {
        List<ExecutiveExportJobControlSpec> rows = new ArrayList<>(22);
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_064",
            "signed_s3_link_controlledatmos",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "BasmatiPaddy_ExecutiveExportJob",
            66,
            5,
            1.0,
            92.8,
            "ExecutiveExportJob_ControlledAtmos_signed_s3_link_Lot064"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_065",
            "audit_dl_stamp_citycrossdock",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "ExoticBerries_ExecutiveExportJob",
            94,
            1,
            1.15,
            89.4,
            "ExecutiveExportJob_CityCrossDock_audit_dl_stamp_Lot065"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_066",
            "csv_formula_guard_kiranamorningdrop",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "TableGrapes_ExecutiveExportJob",
            137,
            2,
            1.3,
            92.8,
            "ExecutiveExportJob_KiranaMorningDrop_csv_formula_guard_Lot066"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_067",
            "pdf_summary_tables_directharvestbox",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "HighOilGroundnut_ExecutiveExportJob",
            190,
            3,
            1.45,
            88.3,
            "ExecutiveExportJob_DirectHarvestBox_pdf_summary_tables_Lot067"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_068",
            "role_pii_mask_exportphytolane",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "LeafyGreens_ExecutiveExportJob",
            253,
            4,
            1.6,
            83.8,
            "ExecutiveExportJob_ExportPhytoLane_role_pii_mask_Lot068"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_069",
            "signed_s3_link_foodbankrecovery",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "BasmatiPaddy_ExecutiveExportJob",
            66,
            5,
            1.75,
            95.6,
            "ExecutiveExportJob_FoodBankRecovery_signed_s3_link_Lot069"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_070",
            "audit_dl_stamp_fpoaggregation",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "ExoticBerries_ExecutiveExportJob",
            84,
            1,
            1.9,
            92.8,
            "ExecutiveExportJob_FpoAggregation_audit_dl_stamp_Lot070"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_071",
            "csv_formula_guard_packhouseline",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "TableGrapes_ExecutiveExportJob",
            112,
            2,
            2.05,
            89.4,
            "ExecutiveExportJob_PackhouseLine_csv_formula_guard_Lot071"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_072",
            "pdf_summary_tables_reefertrunkline",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "HighOilGroundnut_ExecutiveExportJob",
            155,
            3,
            1.0,
            92.8,
            "ExecutiveExportJob_ReeferTrunkLine_pdf_summary_tables_Lot072"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_073",
            "role_pii_mask_hyperlocaldarkstore",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "LeafyGreens_ExecutiveExportJob",
            208,
            4,
            1.15,
            88.3,
            "ExecutiveExportJob_HyperlocalDarkStore_role_pii_mask_Lot073"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_074",
            "signed_s3_link_horecakitchensupply",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "BasmatiPaddy_ExecutiveExportJob",
            271,
            5,
            1.3,
            83.8,
            "ExecutiveExportJob_HorecaKitchenSupply_signed_s3_link_Lot074"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_075",
            "audit_dl_stamp_mandispotauction",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "ExoticBerries_ExecutiveExportJob",
            84,
            1,
            1.45,
            95.6,
            "ExecutiveExportJob_MandiSpotAuction_audit_dl_stamp_Lot075"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_076",
            "csv_formula_guard_pulpprocessingdiv",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "TableGrapes_ExecutiveExportJob",
            45,
            2,
            1.6,
            92.8,
            "ExecutiveExportJob_PulpProcessingDiv_csv_formula_guard_Lot076"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_077",
            "pdf_summary_tables_villagecollection",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "HighOilGroundnut_ExecutiveExportJob",
            73,
            3,
            1.75,
            89.4,
            "ExecutiveExportJob_VillageCollection_pdf_summary_tables_Lot077"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_078",
            "role_pii_mask_hydrocoolingbay",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "LeafyGreens_ExecutiveExportJob",
            116,
            4,
            1.9,
            92.8,
            "ExecutiveExportJob_HydroCoolingBay_role_pii_mask_Lot078"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_079",
            "signed_s3_link_controlledatmos",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "BasmatiPaddy_ExecutiveExportJob",
            169,
            5,
            2.05,
            88.3,
            "ExecutiveExportJob_ControlledAtmos_signed_s3_link_Lot079"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_080",
            "audit_dl_stamp_citycrossdock",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "ExoticBerries_ExecutiveExportJob",
            232,
            1,
            1.0,
            83.8,
            "ExecutiveExportJob_CityCrossDock_audit_dl_stamp_Lot080"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_081",
            "csv_formula_guard_kiranamorningdrop",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "TableGrapes_ExecutiveExportJob",
            45,
            2,
            1.15,
            95.6,
            "ExecutiveExportJob_KiranaMorningDrop_csv_formula_guard_Lot081"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_082",
            "pdf_summary_tables_directharvestbox",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "HighOilGroundnut_ExecutiveExportJob",
            63,
            3,
            1.3,
            92.8,
            "ExecutiveExportJob_DirectHarvestBox_pdf_summary_tables_Lot082"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_083",
            "role_pii_mask_exportphytolane",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "LeafyGreens_ExecutiveExportJob",
            91,
            4,
            1.45,
            89.4,
            "ExecutiveExportJob_ExportPhytoLane_role_pii_mask_Lot083"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_084",
            "signed_s3_link_foodbankrecovery",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "BasmatiPaddy_ExecutiveExportJob",
            134,
            5,
            1.6,
            92.8,
            "ExecutiveExportJob_FoodBankRecovery_signed_s3_link_Lot084"
        ));
        return rows;
    }

    private static List<ExecutiveExportJobControlSpec> loadSettlementStageSpecs() {
        List<ExecutiveExportJobControlSpec> rows = new ArrayList<>(22);
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_085",
            "audit_dl_stamp_directharvestbox",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            247,
            1,
            1.75,
            85.0,
            "ExecutiveExportJob_DirectHarvestBox_audit_dl_stamp_Lot085"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_086",
            "csv_formula_guard_exportphytolane",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            60,
            2,
            1.9,
            96.8,
            "ExecutiveExportJob_ExportPhytoLane_csv_formula_guard_Lot086"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_087",
            "pdf_summary_tables_foodbankrecovery",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            78,
            3,
            2.05,
            94.0,
            "ExecutiveExportJob_FoodBankRecovery_pdf_summary_tables_Lot087"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_088",
            "role_pii_mask_fpoaggregation",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            106,
            4,
            1.0,
            90.6,
            "ExecutiveExportJob_FpoAggregation_role_pii_mask_Lot088"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_089",
            "signed_s3_link_packhouseline",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            149,
            5,
            1.15,
            86.8,
            "ExecutiveExportJob_PackhouseLine_signed_s3_link_Lot089"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_090",
            "audit_dl_stamp_reefertrunkline",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            202,
            1,
            1.3,
            89.5,
            "ExecutiveExportJob_ReeferTrunkLine_audit_dl_stamp_Lot090"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_091",
            "csv_formula_guard_hyperlocaldarkstore",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            265,
            2,
            1.45,
            85.0,
            "ExecutiveExportJob_HyperlocalDarkStore_csv_formula_guard_Lot091"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_092",
            "pdf_summary_tables_horecakitchensupply",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            78,
            3,
            1.6,
            96.8,
            "ExecutiveExportJob_HorecaKitchenSupply_pdf_summary_tables_Lot092"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_093",
            "role_pii_mask_mandispotauction",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            96,
            4,
            1.75,
            94.0,
            "ExecutiveExportJob_MandiSpotAuction_role_pii_mask_Lot093"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_094",
            "signed_s3_link_pulpprocessingdiv",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            124,
            5,
            1.9,
            90.6,
            "ExecutiveExportJob_PulpProcessingDiv_signed_s3_link_Lot094"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_095",
            "audit_dl_stamp_villagecollection",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            110,
            1,
            2.05,
            86.8,
            "ExecutiveExportJob_VillageCollection_audit_dl_stamp_Lot095"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_096",
            "csv_formula_guard_hydrocoolingbay",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            163,
            2,
            1.0,
            89.5,
            "ExecutiveExportJob_HydroCoolingBay_csv_formula_guard_Lot096"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_097",
            "pdf_summary_tables_controlledatmos",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            226,
            3,
            1.15,
            85.0,
            "ExecutiveExportJob_ControlledAtmos_pdf_summary_tables_Lot097"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_098",
            "role_pii_mask_citycrossdock",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            39,
            4,
            1.3,
            96.8,
            "ExecutiveExportJob_CityCrossDock_role_pii_mask_Lot098"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_099",
            "signed_s3_link_kiranamorningdrop",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            57,
            5,
            1.45,
            94.0,
            "ExecutiveExportJob_KiranaMorningDrop_signed_s3_link_Lot099"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_100",
            "audit_dl_stamp_directharvestbox",
            "UPI_T1_SETTLE_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            85,
            1,
            1.6,
            90.6,
            "ExecutiveExportJob_DirectHarvestBox_audit_dl_stamp_Lot100"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_csv_formula_guard_101",
            "csv_formula_guard_exportphytolane",
            "IOT_LORA_POLL_EXECUTIVEEXPORTJOB",
            "SpiceCardamom_ExecutiveExportJob",
            128,
            2,
            1.75,
            86.8,
            "ExecutiveExportJob_ExportPhytoLane_csv_formula_guard_Lot101"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_pdf_summary_tables_102",
            "pdf_summary_tables_foodbankrecovery",
            "VRP_MILK_RUN_EXECUTIVEEXPORTJOB",
            "CitrusOrchards_ExecutiveExportJob",
            181,
            3,
            1.9,
            89.5,
            "ExecutiveExportJob_FoodBankRecovery_pdf_summary_tables_Lot102"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_role_pii_mask_103",
            "role_pii_mask_fpoaggregation",
            "COA_MRL_ASSAY_EXECUTIVEEXPORTJOB",
            "A2DairyColdChain_ExecutiveExportJob",
            244,
            4,
            2.05,
            85.0,
            "ExecutiveExportJob_FpoAggregation_role_pii_mask_Lot103"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_signed_s3_link_104",
            "signed_s3_link_packhouseline",
            "COLD_CHAIN_2_4C_EXECUTIVEEXPORTJOB",
            "SolanaceousVeg_ExecutiveExportJob",
            57,
            5,
            1.0,
            96.8,
            "ExecutiveExportJob_PackhouseLine_signed_s3_link_Lot104"
        ));
        rows.add(new ExecutiveExportJobControlSpec(
            "ac_executive_export_job_audit_dl_stamp_105",
            "audit_dl_stamp_reefertrunkline",
            "FEFO_LOT_LOCK_EXECUTIVEEXPORTJOB",
            "DurumWheat_ExecutiveExportJob",
            75,
            1,
            1.15,
            94.0,
            "ExecutiveExportJob_ReeferTrunkLine_audit_dl_stamp_Lot105"
        ));
        return rows;
    }

    public double computeExecutiveExportJobCsvFormulaGuardYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ExecutiveExportJob.csv_formula_guard");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeExecutiveExportJobPdfSummaryTablesYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ExecutiveExportJob.pdf_summary_tables");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeExecutiveExportJobRolePiiMaskYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ExecutiveExportJob.role_pii_mask");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeExecutiveExportJobSignedS3LinkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ExecutiveExportJob.signed_s3_link");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeExecutiveExportJobAuditDlStampYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ExecutiveExportJob.audit_dl_stamp");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
