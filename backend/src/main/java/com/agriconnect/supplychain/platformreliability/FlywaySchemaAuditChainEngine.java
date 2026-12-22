package com.agriconnect.supplychain.platformreliability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FlywaySchemaAuditChainEngine {

    public record FlywaySchemaAuditControlSpec(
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

    public record FlywaySchemaAuditComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<FlywaySchemaAuditControlSpec> exceptionsFound
    ) {}

    private final Map<String, FlywaySchemaAuditControlSpec> specLedger = new LinkedHashMap<>();

    public FlywaySchemaAuditChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<FlywaySchemaAuditControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public FlywaySchemaAuditComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<FlywaySchemaAuditControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new FlywaySchemaAuditComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<FlywaySchemaAuditControlSpec> loadHarvestStageSpecs() {
        List<FlywaySchemaAuditControlSpec> rows = new ArrayList<>(22);
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_001",
            "fk_index_enforce_fpoaggregation",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            48,
            2,
            1.15,
            96.4,
            "FlywaySchemaAudit_FpoAggregation_fk_index_enforce_Lot001"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_002",
            "decimal_12_3_wt_packhouseline",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            76,
            3,
            1.3,
            93.0,
            "FlywaySchemaAudit_PackhouseLine_decimal_12_3_wt_Lot002"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_003",
            "nullable_mig_safe_reefertrunkline",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            119,
            4,
            1.45,
            89.2,
            "FlywaySchemaAudit_ReeferTrunkLine_nullable_mig_safe_Lot003"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_004",
            "enum_back_compat_hyperlocaldarkstore",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            172,
            5,
            1.6,
            84.7,
            "FlywaySchemaAudit_HyperlocalDarkStore_enum_back_compat_Lot004"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_005",
            "checksum_verify_horecakitchensupply",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            235,
            1,
            1.75,
            80.2,
            "FlywaySchemaAudit_HorecaKitchenSupply_checksum_verify_Lot005"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_006",
            "fk_index_enforce_mandispotauction",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            48,
            2,
            1.9,
            97.0,
            "FlywaySchemaAudit_MandiSpotAuction_fk_index_enforce_Lot006"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_007",
            "decimal_12_3_wt_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            66,
            3,
            2.05,
            96.4,
            "FlywaySchemaAudit_PulpProcessingDiv_decimal_12_3_wt_Lot007"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_008",
            "nullable_mig_safe_villagecollection",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            94,
            4,
            1.0,
            93.0,
            "FlywaySchemaAudit_VillageCollection_nullable_mig_safe_Lot008"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_009",
            "enum_back_compat_hydrocoolingbay",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            137,
            5,
            1.15,
            89.2,
            "FlywaySchemaAudit_HydroCoolingBay_enum_back_compat_Lot009"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_010",
            "checksum_verify_controlledatmos",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            190,
            1,
            1.3,
            84.7,
            "FlywaySchemaAudit_ControlledAtmos_checksum_verify_Lot010"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_011",
            "fk_index_enforce_citycrossdock",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            253,
            2,
            1.45,
            80.2,
            "FlywaySchemaAudit_CityCrossDock_fk_index_enforce_Lot011"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_012",
            "decimal_12_3_wt_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            66,
            3,
            1.6,
            97.0,
            "FlywaySchemaAudit_KiranaMorningDrop_decimal_12_3_wt_Lot012"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_013",
            "nullable_mig_safe_directharvestbox",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            84,
            4,
            1.75,
            96.4,
            "FlywaySchemaAudit_DirectHarvestBox_nullable_mig_safe_Lot013"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_014",
            "enum_back_compat_exportphytolane",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            112,
            5,
            1.9,
            93.0,
            "FlywaySchemaAudit_ExportPhytoLane_enum_back_compat_Lot014"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_015",
            "checksum_verify_foodbankrecovery",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            155,
            1,
            2.05,
            89.2,
            "FlywaySchemaAudit_FoodBankRecovery_checksum_verify_Lot015"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_016",
            "fk_index_enforce_fpoaggregation",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            208,
            2,
            1.0,
            84.7,
            "FlywaySchemaAudit_FpoAggregation_fk_index_enforce_Lot016"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_017",
            "decimal_12_3_wt_packhouseline",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            271,
            3,
            1.15,
            80.2,
            "FlywaySchemaAudit_PackhouseLine_decimal_12_3_wt_Lot017"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_018",
            "nullable_mig_safe_reefertrunkline",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            84,
            4,
            1.3,
            97.0,
            "FlywaySchemaAudit_ReeferTrunkLine_nullable_mig_safe_Lot018"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_019",
            "enum_back_compat_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            45,
            5,
            1.45,
            96.4,
            "FlywaySchemaAudit_HyperlocalDarkStore_enum_back_compat_Lot019"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_020",
            "checksum_verify_horecakitchensupply",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            73,
            1,
            1.6,
            93.0,
            "FlywaySchemaAudit_HorecaKitchenSupply_checksum_verify_Lot020"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_021",
            "fk_index_enforce_mandispotauction",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            116,
            2,
            1.75,
            89.2,
            "FlywaySchemaAudit_MandiSpotAuction_fk_index_enforce_Lot021"
        ));
        return rows;
    }

    private static List<FlywaySchemaAuditControlSpec> loadSortingStageSpecs() {
        List<FlywaySchemaAuditControlSpec> rows = new ArrayList<>(22);
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_022",
            "decimal_12_3_wt_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "TableGrapes_FlywaySchemaAudit",
            229,
            3,
            1.9,
            81.4,
            "FlywaySchemaAudit_HyperlocalDarkStore_decimal_12_3_wt_Lot022"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_023",
            "nullable_mig_safe_horecakitchensupply",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "HighOilGroundnut_FlywaySchemaAudit",
            42,
            4,
            2.05,
            93.2,
            "FlywaySchemaAudit_HorecaKitchenSupply_nullable_mig_safe_Lot023"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_024",
            "enum_back_compat_mandispotauction",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "LeafyGreens_FlywaySchemaAudit",
            60,
            5,
            1.0,
            97.0,
            "FlywaySchemaAudit_MandiSpotAuction_enum_back_compat_Lot024"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_025",
            "checksum_verify_pulpprocessingdiv",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "BasmatiPaddy_FlywaySchemaAudit",
            88,
            1,
            1.15,
            94.2,
            "FlywaySchemaAudit_PulpProcessingDiv_checksum_verify_Lot025"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_026",
            "fk_index_enforce_villagecollection",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "ExoticBerries_FlywaySchemaAudit",
            131,
            2,
            1.3,
            90.4,
            "FlywaySchemaAudit_VillageCollection_fk_index_enforce_Lot026"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_027",
            "decimal_12_3_wt_hydrocoolingbay",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "TableGrapes_FlywaySchemaAudit",
            184,
            3,
            1.45,
            85.9,
            "FlywaySchemaAudit_HydroCoolingBay_decimal_12_3_wt_Lot027"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_028",
            "nullable_mig_safe_controlledatmos",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "HighOilGroundnut_FlywaySchemaAudit",
            247,
            4,
            1.6,
            81.4,
            "FlywaySchemaAudit_ControlledAtmos_nullable_mig_safe_Lot028"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_029",
            "enum_back_compat_citycrossdock",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "LeafyGreens_FlywaySchemaAudit",
            60,
            5,
            1.75,
            93.2,
            "FlywaySchemaAudit_CityCrossDock_enum_back_compat_Lot029"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_030",
            "checksum_verify_kiranamorningdrop",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "BasmatiPaddy_FlywaySchemaAudit",
            78,
            1,
            1.9,
            97.0,
            "FlywaySchemaAudit_KiranaMorningDrop_checksum_verify_Lot030"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_031",
            "fk_index_enforce_directharvestbox",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "ExoticBerries_FlywaySchemaAudit",
            106,
            2,
            2.05,
            94.2,
            "FlywaySchemaAudit_DirectHarvestBox_fk_index_enforce_Lot031"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_032",
            "decimal_12_3_wt_exportphytolane",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "TableGrapes_FlywaySchemaAudit",
            149,
            3,
            1.0,
            90.4,
            "FlywaySchemaAudit_ExportPhytoLane_decimal_12_3_wt_Lot032"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_033",
            "nullable_mig_safe_foodbankrecovery",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "HighOilGroundnut_FlywaySchemaAudit",
            202,
            4,
            1.15,
            85.9,
            "FlywaySchemaAudit_FoodBankRecovery_nullable_mig_safe_Lot033"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_034",
            "enum_back_compat_fpoaggregation",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "LeafyGreens_FlywaySchemaAudit",
            265,
            5,
            1.3,
            81.4,
            "FlywaySchemaAudit_FpoAggregation_enum_back_compat_Lot034"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_035",
            "checksum_verify_packhouseline",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "BasmatiPaddy_FlywaySchemaAudit",
            78,
            1,
            1.45,
            93.2,
            "FlywaySchemaAudit_PackhouseLine_checksum_verify_Lot035"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_036",
            "fk_index_enforce_reefertrunkline",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "ExoticBerries_FlywaySchemaAudit",
            96,
            2,
            1.6,
            97.0,
            "FlywaySchemaAudit_ReeferTrunkLine_fk_index_enforce_Lot036"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_037",
            "decimal_12_3_wt_hyperlocaldarkstore",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "TableGrapes_FlywaySchemaAudit",
            124,
            3,
            1.75,
            94.2,
            "FlywaySchemaAudit_HyperlocalDarkStore_decimal_12_3_wt_Lot037"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_038",
            "nullable_mig_safe_horecakitchensupply",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "HighOilGroundnut_FlywaySchemaAudit",
            110,
            4,
            1.9,
            90.4,
            "FlywaySchemaAudit_HorecaKitchenSupply_nullable_mig_safe_Lot038"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_039",
            "enum_back_compat_mandispotauction",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "LeafyGreens_FlywaySchemaAudit",
            163,
            5,
            2.05,
            85.9,
            "FlywaySchemaAudit_MandiSpotAuction_enum_back_compat_Lot039"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_040",
            "checksum_verify_pulpprocessingdiv",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "BasmatiPaddy_FlywaySchemaAudit",
            226,
            1,
            1.0,
            81.4,
            "FlywaySchemaAudit_PulpProcessingDiv_checksum_verify_Lot040"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_041",
            "fk_index_enforce_villagecollection",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "ExoticBerries_FlywaySchemaAudit",
            39,
            2,
            1.15,
            93.2,
            "FlywaySchemaAudit_VillageCollection_fk_index_enforce_Lot041"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_042",
            "decimal_12_3_wt_hydrocoolingbay",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "TableGrapes_FlywaySchemaAudit",
            57,
            3,
            1.3,
            97.0,
            "FlywaySchemaAudit_HydroCoolingBay_decimal_12_3_wt_Lot042"
        ));
        return rows;
    }

    private static List<FlywaySchemaAuditControlSpec> loadColdTransitStageSpecs() {
        List<FlywaySchemaAuditControlSpec> rows = new ArrayList<>(22);
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_043",
            "nullable_mig_safe_pulpprocessingdiv",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            125,
            4,
            1.45,
            91.6,
            "FlywaySchemaAudit_PulpProcessingDiv_nullable_mig_safe_Lot043"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_044",
            "enum_back_compat_villagecollection",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            178,
            5,
            1.6,
            87.1,
            "FlywaySchemaAudit_VillageCollection_enum_back_compat_Lot044"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_045",
            "checksum_verify_hydrocoolingbay",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            241,
            1,
            1.75,
            82.6,
            "FlywaySchemaAudit_HydroCoolingBay_checksum_verify_Lot045"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_046",
            "fk_index_enforce_controlledatmos",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            54,
            2,
            1.9,
            94.4,
            "FlywaySchemaAudit_ControlledAtmos_fk_index_enforce_Lot046"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_047",
            "decimal_12_3_wt_citycrossdock",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            72,
            3,
            2.05,
            91.6,
            "FlywaySchemaAudit_CityCrossDock_decimal_12_3_wt_Lot047"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_048",
            "nullable_mig_safe_kiranamorningdrop",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            100,
            4,
            1.0,
            95.4,
            "FlywaySchemaAudit_KiranaMorningDrop_nullable_mig_safe_Lot048"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_049",
            "enum_back_compat_directharvestbox",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            143,
            5,
            1.15,
            91.6,
            "FlywaySchemaAudit_DirectHarvestBox_enum_back_compat_Lot049"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_050",
            "checksum_verify_exportphytolane",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            196,
            1,
            1.3,
            87.1,
            "FlywaySchemaAudit_ExportPhytoLane_checksum_verify_Lot050"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_051",
            "fk_index_enforce_foodbankrecovery",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            259,
            2,
            1.45,
            82.6,
            "FlywaySchemaAudit_FoodBankRecovery_fk_index_enforce_Lot051"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_052",
            "decimal_12_3_wt_fpoaggregation",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            72,
            3,
            1.6,
            94.4,
            "FlywaySchemaAudit_FpoAggregation_decimal_12_3_wt_Lot052"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_053",
            "nullable_mig_safe_packhouseline",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            90,
            4,
            1.75,
            91.6,
            "FlywaySchemaAudit_PackhouseLine_nullable_mig_safe_Lot053"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_054",
            "enum_back_compat_reefertrunkline",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            118,
            5,
            1.9,
            95.4,
            "FlywaySchemaAudit_ReeferTrunkLine_enum_back_compat_Lot054"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_055",
            "checksum_verify_hyperlocaldarkstore",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            161,
            1,
            2.05,
            91.6,
            "FlywaySchemaAudit_HyperlocalDarkStore_checksum_verify_Lot055"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_056",
            "fk_index_enforce_horecakitchensupply",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            214,
            2,
            1.0,
            87.1,
            "FlywaySchemaAudit_HorecaKitchenSupply_fk_index_enforce_Lot056"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_057",
            "decimal_12_3_wt_mandispotauction",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            220,
            3,
            1.15,
            82.6,
            "FlywaySchemaAudit_MandiSpotAuction_decimal_12_3_wt_Lot057"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_058",
            "nullable_mig_safe_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            33,
            4,
            1.3,
            94.4,
            "FlywaySchemaAudit_PulpProcessingDiv_nullable_mig_safe_Lot058"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_059",
            "enum_back_compat_villagecollection",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            51,
            5,
            1.45,
            91.6,
            "FlywaySchemaAudit_VillageCollection_enum_back_compat_Lot059"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_060",
            "checksum_verify_hydrocoolingbay",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            79,
            1,
            1.6,
            95.4,
            "FlywaySchemaAudit_HydroCoolingBay_checksum_verify_Lot060"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_061",
            "fk_index_enforce_controlledatmos",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            122,
            2,
            1.75,
            91.6,
            "FlywaySchemaAudit_ControlledAtmos_fk_index_enforce_Lot061"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_062",
            "decimal_12_3_wt_citycrossdock",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            175,
            3,
            1.9,
            87.1,
            "FlywaySchemaAudit_CityCrossDock_decimal_12_3_wt_Lot062"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_063",
            "nullable_mig_safe_kiranamorningdrop",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            238,
            4,
            2.05,
            82.6,
            "FlywaySchemaAudit_KiranaMorningDrop_nullable_mig_safe_Lot063"
        ));
        return rows;
    }

    private static List<FlywaySchemaAuditControlSpec> loadDarkStoreStageSpecs() {
        List<FlywaySchemaAuditControlSpec> rows = new ArrayList<>(22);
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_064",
            "enum_back_compat_controlledatmos",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "BasmatiPaddy_FlywaySchemaAudit",
            66,
            5,
            1.0,
            92.8,
            "FlywaySchemaAudit_ControlledAtmos_enum_back_compat_Lot064"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_065",
            "checksum_verify_citycrossdock",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "ExoticBerries_FlywaySchemaAudit",
            94,
            1,
            1.15,
            89.4,
            "FlywaySchemaAudit_CityCrossDock_checksum_verify_Lot065"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_066",
            "fk_index_enforce_kiranamorningdrop",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "TableGrapes_FlywaySchemaAudit",
            137,
            2,
            1.3,
            92.8,
            "FlywaySchemaAudit_KiranaMorningDrop_fk_index_enforce_Lot066"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_067",
            "decimal_12_3_wt_directharvestbox",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "HighOilGroundnut_FlywaySchemaAudit",
            190,
            3,
            1.45,
            88.3,
            "FlywaySchemaAudit_DirectHarvestBox_decimal_12_3_wt_Lot067"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_068",
            "nullable_mig_safe_exportphytolane",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "LeafyGreens_FlywaySchemaAudit",
            253,
            4,
            1.6,
            83.8,
            "FlywaySchemaAudit_ExportPhytoLane_nullable_mig_safe_Lot068"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_069",
            "enum_back_compat_foodbankrecovery",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "BasmatiPaddy_FlywaySchemaAudit",
            66,
            5,
            1.75,
            95.6,
            "FlywaySchemaAudit_FoodBankRecovery_enum_back_compat_Lot069"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_070",
            "checksum_verify_fpoaggregation",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "ExoticBerries_FlywaySchemaAudit",
            84,
            1,
            1.9,
            92.8,
            "FlywaySchemaAudit_FpoAggregation_checksum_verify_Lot070"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_071",
            "fk_index_enforce_packhouseline",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "TableGrapes_FlywaySchemaAudit",
            112,
            2,
            2.05,
            89.4,
            "FlywaySchemaAudit_PackhouseLine_fk_index_enforce_Lot071"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_072",
            "decimal_12_3_wt_reefertrunkline",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "HighOilGroundnut_FlywaySchemaAudit",
            155,
            3,
            1.0,
            92.8,
            "FlywaySchemaAudit_ReeferTrunkLine_decimal_12_3_wt_Lot072"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_073",
            "nullable_mig_safe_hyperlocaldarkstore",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "LeafyGreens_FlywaySchemaAudit",
            208,
            4,
            1.15,
            88.3,
            "FlywaySchemaAudit_HyperlocalDarkStore_nullable_mig_safe_Lot073"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_074",
            "enum_back_compat_horecakitchensupply",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "BasmatiPaddy_FlywaySchemaAudit",
            271,
            5,
            1.3,
            83.8,
            "FlywaySchemaAudit_HorecaKitchenSupply_enum_back_compat_Lot074"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_075",
            "checksum_verify_mandispotauction",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "ExoticBerries_FlywaySchemaAudit",
            84,
            1,
            1.45,
            95.6,
            "FlywaySchemaAudit_MandiSpotAuction_checksum_verify_Lot075"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_076",
            "fk_index_enforce_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "TableGrapes_FlywaySchemaAudit",
            45,
            2,
            1.6,
            92.8,
            "FlywaySchemaAudit_PulpProcessingDiv_fk_index_enforce_Lot076"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_077",
            "decimal_12_3_wt_villagecollection",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "HighOilGroundnut_FlywaySchemaAudit",
            73,
            3,
            1.75,
            89.4,
            "FlywaySchemaAudit_VillageCollection_decimal_12_3_wt_Lot077"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_078",
            "nullable_mig_safe_hydrocoolingbay",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "LeafyGreens_FlywaySchemaAudit",
            116,
            4,
            1.9,
            92.8,
            "FlywaySchemaAudit_HydroCoolingBay_nullable_mig_safe_Lot078"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_079",
            "enum_back_compat_controlledatmos",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "BasmatiPaddy_FlywaySchemaAudit",
            169,
            5,
            2.05,
            88.3,
            "FlywaySchemaAudit_ControlledAtmos_enum_back_compat_Lot079"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_080",
            "checksum_verify_citycrossdock",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "ExoticBerries_FlywaySchemaAudit",
            232,
            1,
            1.0,
            83.8,
            "FlywaySchemaAudit_CityCrossDock_checksum_verify_Lot080"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_081",
            "fk_index_enforce_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "TableGrapes_FlywaySchemaAudit",
            45,
            2,
            1.15,
            95.6,
            "FlywaySchemaAudit_KiranaMorningDrop_fk_index_enforce_Lot081"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_082",
            "decimal_12_3_wt_directharvestbox",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "HighOilGroundnut_FlywaySchemaAudit",
            63,
            3,
            1.3,
            92.8,
            "FlywaySchemaAudit_DirectHarvestBox_decimal_12_3_wt_Lot082"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_083",
            "nullable_mig_safe_exportphytolane",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "LeafyGreens_FlywaySchemaAudit",
            91,
            4,
            1.45,
            89.4,
            "FlywaySchemaAudit_ExportPhytoLane_nullable_mig_safe_Lot083"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_084",
            "enum_back_compat_foodbankrecovery",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "BasmatiPaddy_FlywaySchemaAudit",
            134,
            5,
            1.6,
            92.8,
            "FlywaySchemaAudit_FoodBankRecovery_enum_back_compat_Lot084"
        ));
        return rows;
    }

    private static List<FlywaySchemaAuditControlSpec> loadSettlementStageSpecs() {
        List<FlywaySchemaAuditControlSpec> rows = new ArrayList<>(22);
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_085",
            "checksum_verify_directharvestbox",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            247,
            1,
            1.75,
            85.0,
            "FlywaySchemaAudit_DirectHarvestBox_checksum_verify_Lot085"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_086",
            "fk_index_enforce_exportphytolane",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            60,
            2,
            1.9,
            96.8,
            "FlywaySchemaAudit_ExportPhytoLane_fk_index_enforce_Lot086"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_087",
            "decimal_12_3_wt_foodbankrecovery",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            78,
            3,
            2.05,
            94.0,
            "FlywaySchemaAudit_FoodBankRecovery_decimal_12_3_wt_Lot087"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_088",
            "nullable_mig_safe_fpoaggregation",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            106,
            4,
            1.0,
            90.6,
            "FlywaySchemaAudit_FpoAggregation_nullable_mig_safe_Lot088"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_089",
            "enum_back_compat_packhouseline",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            149,
            5,
            1.15,
            86.8,
            "FlywaySchemaAudit_PackhouseLine_enum_back_compat_Lot089"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_090",
            "checksum_verify_reefertrunkline",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            202,
            1,
            1.3,
            89.5,
            "FlywaySchemaAudit_ReeferTrunkLine_checksum_verify_Lot090"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_091",
            "fk_index_enforce_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            265,
            2,
            1.45,
            85.0,
            "FlywaySchemaAudit_HyperlocalDarkStore_fk_index_enforce_Lot091"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_092",
            "decimal_12_3_wt_horecakitchensupply",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            78,
            3,
            1.6,
            96.8,
            "FlywaySchemaAudit_HorecaKitchenSupply_decimal_12_3_wt_Lot092"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_093",
            "nullable_mig_safe_mandispotauction",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            96,
            4,
            1.75,
            94.0,
            "FlywaySchemaAudit_MandiSpotAuction_nullable_mig_safe_Lot093"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_094",
            "enum_back_compat_pulpprocessingdiv",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            124,
            5,
            1.9,
            90.6,
            "FlywaySchemaAudit_PulpProcessingDiv_enum_back_compat_Lot094"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_095",
            "checksum_verify_villagecollection",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            110,
            1,
            2.05,
            86.8,
            "FlywaySchemaAudit_VillageCollection_checksum_verify_Lot095"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_096",
            "fk_index_enforce_hydrocoolingbay",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            163,
            2,
            1.0,
            89.5,
            "FlywaySchemaAudit_HydroCoolingBay_fk_index_enforce_Lot096"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_097",
            "decimal_12_3_wt_controlledatmos",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            226,
            3,
            1.15,
            85.0,
            "FlywaySchemaAudit_ControlledAtmos_decimal_12_3_wt_Lot097"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_098",
            "nullable_mig_safe_citycrossdock",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            39,
            4,
            1.3,
            96.8,
            "FlywaySchemaAudit_CityCrossDock_nullable_mig_safe_Lot098"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_099",
            "enum_back_compat_kiranamorningdrop",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            57,
            5,
            1.45,
            94.0,
            "FlywaySchemaAudit_KiranaMorningDrop_enum_back_compat_Lot099"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_100",
            "checksum_verify_directharvestbox",
            "UPI_T1_SETTLE_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            85,
            1,
            1.6,
            90.6,
            "FlywaySchemaAudit_DirectHarvestBox_checksum_verify_Lot100"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_fk_index_enforce_101",
            "fk_index_enforce_exportphytolane",
            "IOT_LORA_POLL_FLYWAYSCHEMAAUDIT",
            "SpiceCardamom_FlywaySchemaAudit",
            128,
            2,
            1.75,
            86.8,
            "FlywaySchemaAudit_ExportPhytoLane_fk_index_enforce_Lot101"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_decimal_12_3_wt_102",
            "decimal_12_3_wt_foodbankrecovery",
            "VRP_MILK_RUN_FLYWAYSCHEMAAUDIT",
            "CitrusOrchards_FlywaySchemaAudit",
            181,
            3,
            1.9,
            89.5,
            "FlywaySchemaAudit_FoodBankRecovery_decimal_12_3_wt_Lot102"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_nullable_mig_safe_103",
            "nullable_mig_safe_fpoaggregation",
            "COA_MRL_ASSAY_FLYWAYSCHEMAAUDIT",
            "A2DairyColdChain_FlywaySchemaAudit",
            244,
            4,
            2.05,
            85.0,
            "FlywaySchemaAudit_FpoAggregation_nullable_mig_safe_Lot103"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_enum_back_compat_104",
            "enum_back_compat_packhouseline",
            "COLD_CHAIN_2_4C_FLYWAYSCHEMAAUDIT",
            "SolanaceousVeg_FlywaySchemaAudit",
            57,
            5,
            1.0,
            96.8,
            "FlywaySchemaAudit_PackhouseLine_enum_back_compat_Lot104"
        ));
        rows.add(new FlywaySchemaAuditControlSpec(
            "ac_flyway_schema_audit_checksum_verify_105",
            "checksum_verify_reefertrunkline",
            "FEFO_LOT_LOCK_FLYWAYSCHEMAAUDIT",
            "DurumWheat_FlywaySchemaAudit",
            75,
            1,
            1.15,
            94.0,
            "FlywaySchemaAudit_ReeferTrunkLine_checksum_verify_Lot105"
        ));
        return rows;
    }

    public double computeFlywaySchemaAuditFkIndexEnforceYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FlywaySchemaAudit.fk_index_enforce");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFlywaySchemaAuditDecimal123WtYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FlywaySchemaAudit.decimal_12_3_wt");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFlywaySchemaAuditNullableMigSafeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FlywaySchemaAudit.nullable_mig_safe");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFlywaySchemaAuditEnumBackCompatYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FlywaySchemaAudit.enum_back_compat");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFlywaySchemaAuditChecksumVerifyYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FlywaySchemaAudit.checksum_verify");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
