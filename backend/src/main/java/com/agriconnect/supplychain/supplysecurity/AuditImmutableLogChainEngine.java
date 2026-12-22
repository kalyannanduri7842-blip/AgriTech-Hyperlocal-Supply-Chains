package com.agriconnect.supplychain.supplysecurity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AuditImmutableLogChainEngine {

    public record AuditImmutableLogControlSpec(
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

    public record AuditImmutableLogComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<AuditImmutableLogControlSpec> exceptionsFound
    ) {}

    private final Map<String, AuditImmutableLogControlSpec> specLedger = new LinkedHashMap<>();

    public AuditImmutableLogChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<AuditImmutableLogControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public AuditImmutableLogComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<AuditImmutableLogControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new AuditImmutableLogComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<AuditImmutableLogControlSpec> loadHarvestStageSpecs() {
        List<AuditImmutableLogControlSpec> rows = new ArrayList<>(22);
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_001",
            "sha256_prev_link_fpoaggregation",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            48,
            2,
            1.15,
            96.4,
            "AuditImmutableLog_FpoAggregation_sha256_prev_link_Lot001"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_002",
            "price_edit_diff_packhouseline",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            76,
            3,
            1.3,
            93.0,
            "AuditImmutableLog_PackhouseLine_price_edit_diff_Lot002"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_003",
            "weight_override_reefertrunkline",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            119,
            4,
            1.45,
            89.2,
            "AuditImmutableLog_ReeferTrunkLine_weight_override_Lot003"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_004",
            "payout_approval_hyperlocaldarkstore",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            172,
            5,
            1.6,
            84.7,
            "AuditImmutableLog_HyperlocalDarkStore_payout_approval_Lot004"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_005",
            "soc_export_dump_horecakitchensupply",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            235,
            1,
            1.75,
            80.2,
            "AuditImmutableLog_HorecaKitchenSupply_soc_export_dump_Lot005"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_006",
            "sha256_prev_link_mandispotauction",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            48,
            2,
            1.9,
            97.0,
            "AuditImmutableLog_MandiSpotAuction_sha256_prev_link_Lot006"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_007",
            "price_edit_diff_pulpprocessingdiv",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            66,
            3,
            2.05,
            96.4,
            "AuditImmutableLog_PulpProcessingDiv_price_edit_diff_Lot007"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_008",
            "weight_override_villagecollection",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            94,
            4,
            1.0,
            93.0,
            "AuditImmutableLog_VillageCollection_weight_override_Lot008"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_009",
            "payout_approval_hydrocoolingbay",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            137,
            5,
            1.15,
            89.2,
            "AuditImmutableLog_HydroCoolingBay_payout_approval_Lot009"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_010",
            "soc_export_dump_controlledatmos",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            190,
            1,
            1.3,
            84.7,
            "AuditImmutableLog_ControlledAtmos_soc_export_dump_Lot010"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_011",
            "sha256_prev_link_citycrossdock",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            253,
            2,
            1.45,
            80.2,
            "AuditImmutableLog_CityCrossDock_sha256_prev_link_Lot011"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_012",
            "price_edit_diff_kiranamorningdrop",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            66,
            3,
            1.6,
            97.0,
            "AuditImmutableLog_KiranaMorningDrop_price_edit_diff_Lot012"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_013",
            "weight_override_directharvestbox",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            84,
            4,
            1.75,
            96.4,
            "AuditImmutableLog_DirectHarvestBox_weight_override_Lot013"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_014",
            "payout_approval_exportphytolane",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            112,
            5,
            1.9,
            93.0,
            "AuditImmutableLog_ExportPhytoLane_payout_approval_Lot014"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_015",
            "soc_export_dump_foodbankrecovery",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            155,
            1,
            2.05,
            89.2,
            "AuditImmutableLog_FoodBankRecovery_soc_export_dump_Lot015"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_016",
            "sha256_prev_link_fpoaggregation",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            208,
            2,
            1.0,
            84.7,
            "AuditImmutableLog_FpoAggregation_sha256_prev_link_Lot016"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_017",
            "price_edit_diff_packhouseline",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            271,
            3,
            1.15,
            80.2,
            "AuditImmutableLog_PackhouseLine_price_edit_diff_Lot017"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_018",
            "weight_override_reefertrunkline",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            84,
            4,
            1.3,
            97.0,
            "AuditImmutableLog_ReeferTrunkLine_weight_override_Lot018"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_019",
            "payout_approval_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            45,
            5,
            1.45,
            96.4,
            "AuditImmutableLog_HyperlocalDarkStore_payout_approval_Lot019"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_020",
            "soc_export_dump_horecakitchensupply",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            73,
            1,
            1.6,
            93.0,
            "AuditImmutableLog_HorecaKitchenSupply_soc_export_dump_Lot020"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_021",
            "sha256_prev_link_mandispotauction",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            116,
            2,
            1.75,
            89.2,
            "AuditImmutableLog_MandiSpotAuction_sha256_prev_link_Lot021"
        ));
        return rows;
    }

    private static List<AuditImmutableLogControlSpec> loadSortingStageSpecs() {
        List<AuditImmutableLogControlSpec> rows = new ArrayList<>(22);
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_022",
            "price_edit_diff_hyperlocaldarkstore",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "TableGrapes_AuditImmutableLog",
            229,
            3,
            1.9,
            81.4,
            "AuditImmutableLog_HyperlocalDarkStore_price_edit_diff_Lot022"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_023",
            "weight_override_horecakitchensupply",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "HighOilGroundnut_AuditImmutableLog",
            42,
            4,
            2.05,
            93.2,
            "AuditImmutableLog_HorecaKitchenSupply_weight_override_Lot023"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_024",
            "payout_approval_mandispotauction",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "LeafyGreens_AuditImmutableLog",
            60,
            5,
            1.0,
            97.0,
            "AuditImmutableLog_MandiSpotAuction_payout_approval_Lot024"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_025",
            "soc_export_dump_pulpprocessingdiv",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "BasmatiPaddy_AuditImmutableLog",
            88,
            1,
            1.15,
            94.2,
            "AuditImmutableLog_PulpProcessingDiv_soc_export_dump_Lot025"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_026",
            "sha256_prev_link_villagecollection",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "ExoticBerries_AuditImmutableLog",
            131,
            2,
            1.3,
            90.4,
            "AuditImmutableLog_VillageCollection_sha256_prev_link_Lot026"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_027",
            "price_edit_diff_hydrocoolingbay",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "TableGrapes_AuditImmutableLog",
            184,
            3,
            1.45,
            85.9,
            "AuditImmutableLog_HydroCoolingBay_price_edit_diff_Lot027"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_028",
            "weight_override_controlledatmos",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "HighOilGroundnut_AuditImmutableLog",
            247,
            4,
            1.6,
            81.4,
            "AuditImmutableLog_ControlledAtmos_weight_override_Lot028"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_029",
            "payout_approval_citycrossdock",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "LeafyGreens_AuditImmutableLog",
            60,
            5,
            1.75,
            93.2,
            "AuditImmutableLog_CityCrossDock_payout_approval_Lot029"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_030",
            "soc_export_dump_kiranamorningdrop",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "BasmatiPaddy_AuditImmutableLog",
            78,
            1,
            1.9,
            97.0,
            "AuditImmutableLog_KiranaMorningDrop_soc_export_dump_Lot030"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_031",
            "sha256_prev_link_directharvestbox",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "ExoticBerries_AuditImmutableLog",
            106,
            2,
            2.05,
            94.2,
            "AuditImmutableLog_DirectHarvestBox_sha256_prev_link_Lot031"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_032",
            "price_edit_diff_exportphytolane",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "TableGrapes_AuditImmutableLog",
            149,
            3,
            1.0,
            90.4,
            "AuditImmutableLog_ExportPhytoLane_price_edit_diff_Lot032"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_033",
            "weight_override_foodbankrecovery",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "HighOilGroundnut_AuditImmutableLog",
            202,
            4,
            1.15,
            85.9,
            "AuditImmutableLog_FoodBankRecovery_weight_override_Lot033"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_034",
            "payout_approval_fpoaggregation",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "LeafyGreens_AuditImmutableLog",
            265,
            5,
            1.3,
            81.4,
            "AuditImmutableLog_FpoAggregation_payout_approval_Lot034"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_035",
            "soc_export_dump_packhouseline",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "BasmatiPaddy_AuditImmutableLog",
            78,
            1,
            1.45,
            93.2,
            "AuditImmutableLog_PackhouseLine_soc_export_dump_Lot035"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_036",
            "sha256_prev_link_reefertrunkline",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "ExoticBerries_AuditImmutableLog",
            96,
            2,
            1.6,
            97.0,
            "AuditImmutableLog_ReeferTrunkLine_sha256_prev_link_Lot036"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_037",
            "price_edit_diff_hyperlocaldarkstore",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "TableGrapes_AuditImmutableLog",
            124,
            3,
            1.75,
            94.2,
            "AuditImmutableLog_HyperlocalDarkStore_price_edit_diff_Lot037"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_038",
            "weight_override_horecakitchensupply",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "HighOilGroundnut_AuditImmutableLog",
            110,
            4,
            1.9,
            90.4,
            "AuditImmutableLog_HorecaKitchenSupply_weight_override_Lot038"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_039",
            "payout_approval_mandispotauction",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "LeafyGreens_AuditImmutableLog",
            163,
            5,
            2.05,
            85.9,
            "AuditImmutableLog_MandiSpotAuction_payout_approval_Lot039"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_040",
            "soc_export_dump_pulpprocessingdiv",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "BasmatiPaddy_AuditImmutableLog",
            226,
            1,
            1.0,
            81.4,
            "AuditImmutableLog_PulpProcessingDiv_soc_export_dump_Lot040"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_041",
            "sha256_prev_link_villagecollection",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "ExoticBerries_AuditImmutableLog",
            39,
            2,
            1.15,
            93.2,
            "AuditImmutableLog_VillageCollection_sha256_prev_link_Lot041"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_042",
            "price_edit_diff_hydrocoolingbay",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "TableGrapes_AuditImmutableLog",
            57,
            3,
            1.3,
            97.0,
            "AuditImmutableLog_HydroCoolingBay_price_edit_diff_Lot042"
        ));
        return rows;
    }

    private static List<AuditImmutableLogControlSpec> loadColdTransitStageSpecs() {
        List<AuditImmutableLogControlSpec> rows = new ArrayList<>(22);
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_043",
            "weight_override_pulpprocessingdiv",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            125,
            4,
            1.45,
            91.6,
            "AuditImmutableLog_PulpProcessingDiv_weight_override_Lot043"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_044",
            "payout_approval_villagecollection",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            178,
            5,
            1.6,
            87.1,
            "AuditImmutableLog_VillageCollection_payout_approval_Lot044"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_045",
            "soc_export_dump_hydrocoolingbay",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            241,
            1,
            1.75,
            82.6,
            "AuditImmutableLog_HydroCoolingBay_soc_export_dump_Lot045"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_046",
            "sha256_prev_link_controlledatmos",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            54,
            2,
            1.9,
            94.4,
            "AuditImmutableLog_ControlledAtmos_sha256_prev_link_Lot046"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_047",
            "price_edit_diff_citycrossdock",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            72,
            3,
            2.05,
            91.6,
            "AuditImmutableLog_CityCrossDock_price_edit_diff_Lot047"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_048",
            "weight_override_kiranamorningdrop",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            100,
            4,
            1.0,
            95.4,
            "AuditImmutableLog_KiranaMorningDrop_weight_override_Lot048"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_049",
            "payout_approval_directharvestbox",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            143,
            5,
            1.15,
            91.6,
            "AuditImmutableLog_DirectHarvestBox_payout_approval_Lot049"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_050",
            "soc_export_dump_exportphytolane",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            196,
            1,
            1.3,
            87.1,
            "AuditImmutableLog_ExportPhytoLane_soc_export_dump_Lot050"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_051",
            "sha256_prev_link_foodbankrecovery",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            259,
            2,
            1.45,
            82.6,
            "AuditImmutableLog_FoodBankRecovery_sha256_prev_link_Lot051"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_052",
            "price_edit_diff_fpoaggregation",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            72,
            3,
            1.6,
            94.4,
            "AuditImmutableLog_FpoAggregation_price_edit_diff_Lot052"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_053",
            "weight_override_packhouseline",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            90,
            4,
            1.75,
            91.6,
            "AuditImmutableLog_PackhouseLine_weight_override_Lot053"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_054",
            "payout_approval_reefertrunkline",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            118,
            5,
            1.9,
            95.4,
            "AuditImmutableLog_ReeferTrunkLine_payout_approval_Lot054"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_055",
            "soc_export_dump_hyperlocaldarkstore",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            161,
            1,
            2.05,
            91.6,
            "AuditImmutableLog_HyperlocalDarkStore_soc_export_dump_Lot055"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_056",
            "sha256_prev_link_horecakitchensupply",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            214,
            2,
            1.0,
            87.1,
            "AuditImmutableLog_HorecaKitchenSupply_sha256_prev_link_Lot056"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_057",
            "price_edit_diff_mandispotauction",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            220,
            3,
            1.15,
            82.6,
            "AuditImmutableLog_MandiSpotAuction_price_edit_diff_Lot057"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_058",
            "weight_override_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            33,
            4,
            1.3,
            94.4,
            "AuditImmutableLog_PulpProcessingDiv_weight_override_Lot058"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_059",
            "payout_approval_villagecollection",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            51,
            5,
            1.45,
            91.6,
            "AuditImmutableLog_VillageCollection_payout_approval_Lot059"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_060",
            "soc_export_dump_hydrocoolingbay",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            79,
            1,
            1.6,
            95.4,
            "AuditImmutableLog_HydroCoolingBay_soc_export_dump_Lot060"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_061",
            "sha256_prev_link_controlledatmos",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            122,
            2,
            1.75,
            91.6,
            "AuditImmutableLog_ControlledAtmos_sha256_prev_link_Lot061"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_062",
            "price_edit_diff_citycrossdock",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            175,
            3,
            1.9,
            87.1,
            "AuditImmutableLog_CityCrossDock_price_edit_diff_Lot062"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_063",
            "weight_override_kiranamorningdrop",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            238,
            4,
            2.05,
            82.6,
            "AuditImmutableLog_KiranaMorningDrop_weight_override_Lot063"
        ));
        return rows;
    }

    private static List<AuditImmutableLogControlSpec> loadDarkStoreStageSpecs() {
        List<AuditImmutableLogControlSpec> rows = new ArrayList<>(22);
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_064",
            "payout_approval_controlledatmos",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "BasmatiPaddy_AuditImmutableLog",
            66,
            5,
            1.0,
            92.8,
            "AuditImmutableLog_ControlledAtmos_payout_approval_Lot064"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_065",
            "soc_export_dump_citycrossdock",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "ExoticBerries_AuditImmutableLog",
            94,
            1,
            1.15,
            89.4,
            "AuditImmutableLog_CityCrossDock_soc_export_dump_Lot065"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_066",
            "sha256_prev_link_kiranamorningdrop",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "TableGrapes_AuditImmutableLog",
            137,
            2,
            1.3,
            92.8,
            "AuditImmutableLog_KiranaMorningDrop_sha256_prev_link_Lot066"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_067",
            "price_edit_diff_directharvestbox",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "HighOilGroundnut_AuditImmutableLog",
            190,
            3,
            1.45,
            88.3,
            "AuditImmutableLog_DirectHarvestBox_price_edit_diff_Lot067"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_068",
            "weight_override_exportphytolane",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "LeafyGreens_AuditImmutableLog",
            253,
            4,
            1.6,
            83.8,
            "AuditImmutableLog_ExportPhytoLane_weight_override_Lot068"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_069",
            "payout_approval_foodbankrecovery",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "BasmatiPaddy_AuditImmutableLog",
            66,
            5,
            1.75,
            95.6,
            "AuditImmutableLog_FoodBankRecovery_payout_approval_Lot069"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_070",
            "soc_export_dump_fpoaggregation",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "ExoticBerries_AuditImmutableLog",
            84,
            1,
            1.9,
            92.8,
            "AuditImmutableLog_FpoAggregation_soc_export_dump_Lot070"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_071",
            "sha256_prev_link_packhouseline",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "TableGrapes_AuditImmutableLog",
            112,
            2,
            2.05,
            89.4,
            "AuditImmutableLog_PackhouseLine_sha256_prev_link_Lot071"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_072",
            "price_edit_diff_reefertrunkline",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "HighOilGroundnut_AuditImmutableLog",
            155,
            3,
            1.0,
            92.8,
            "AuditImmutableLog_ReeferTrunkLine_price_edit_diff_Lot072"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_073",
            "weight_override_hyperlocaldarkstore",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "LeafyGreens_AuditImmutableLog",
            208,
            4,
            1.15,
            88.3,
            "AuditImmutableLog_HyperlocalDarkStore_weight_override_Lot073"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_074",
            "payout_approval_horecakitchensupply",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "BasmatiPaddy_AuditImmutableLog",
            271,
            5,
            1.3,
            83.8,
            "AuditImmutableLog_HorecaKitchenSupply_payout_approval_Lot074"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_075",
            "soc_export_dump_mandispotauction",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "ExoticBerries_AuditImmutableLog",
            84,
            1,
            1.45,
            95.6,
            "AuditImmutableLog_MandiSpotAuction_soc_export_dump_Lot075"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_076",
            "sha256_prev_link_pulpprocessingdiv",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "TableGrapes_AuditImmutableLog",
            45,
            2,
            1.6,
            92.8,
            "AuditImmutableLog_PulpProcessingDiv_sha256_prev_link_Lot076"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_077",
            "price_edit_diff_villagecollection",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "HighOilGroundnut_AuditImmutableLog",
            73,
            3,
            1.75,
            89.4,
            "AuditImmutableLog_VillageCollection_price_edit_diff_Lot077"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_078",
            "weight_override_hydrocoolingbay",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "LeafyGreens_AuditImmutableLog",
            116,
            4,
            1.9,
            92.8,
            "AuditImmutableLog_HydroCoolingBay_weight_override_Lot078"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_079",
            "payout_approval_controlledatmos",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "BasmatiPaddy_AuditImmutableLog",
            169,
            5,
            2.05,
            88.3,
            "AuditImmutableLog_ControlledAtmos_payout_approval_Lot079"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_080",
            "soc_export_dump_citycrossdock",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "ExoticBerries_AuditImmutableLog",
            232,
            1,
            1.0,
            83.8,
            "AuditImmutableLog_CityCrossDock_soc_export_dump_Lot080"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_081",
            "sha256_prev_link_kiranamorningdrop",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "TableGrapes_AuditImmutableLog",
            45,
            2,
            1.15,
            95.6,
            "AuditImmutableLog_KiranaMorningDrop_sha256_prev_link_Lot081"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_082",
            "price_edit_diff_directharvestbox",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "HighOilGroundnut_AuditImmutableLog",
            63,
            3,
            1.3,
            92.8,
            "AuditImmutableLog_DirectHarvestBox_price_edit_diff_Lot082"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_083",
            "weight_override_exportphytolane",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "LeafyGreens_AuditImmutableLog",
            91,
            4,
            1.45,
            89.4,
            "AuditImmutableLog_ExportPhytoLane_weight_override_Lot083"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_084",
            "payout_approval_foodbankrecovery",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "BasmatiPaddy_AuditImmutableLog",
            134,
            5,
            1.6,
            92.8,
            "AuditImmutableLog_FoodBankRecovery_payout_approval_Lot084"
        ));
        return rows;
    }

    private static List<AuditImmutableLogControlSpec> loadSettlementStageSpecs() {
        List<AuditImmutableLogControlSpec> rows = new ArrayList<>(22);
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_085",
            "soc_export_dump_directharvestbox",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            247,
            1,
            1.75,
            85.0,
            "AuditImmutableLog_DirectHarvestBox_soc_export_dump_Lot085"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_086",
            "sha256_prev_link_exportphytolane",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            60,
            2,
            1.9,
            96.8,
            "AuditImmutableLog_ExportPhytoLane_sha256_prev_link_Lot086"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_087",
            "price_edit_diff_foodbankrecovery",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            78,
            3,
            2.05,
            94.0,
            "AuditImmutableLog_FoodBankRecovery_price_edit_diff_Lot087"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_088",
            "weight_override_fpoaggregation",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            106,
            4,
            1.0,
            90.6,
            "AuditImmutableLog_FpoAggregation_weight_override_Lot088"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_089",
            "payout_approval_packhouseline",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            149,
            5,
            1.15,
            86.8,
            "AuditImmutableLog_PackhouseLine_payout_approval_Lot089"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_090",
            "soc_export_dump_reefertrunkline",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            202,
            1,
            1.3,
            89.5,
            "AuditImmutableLog_ReeferTrunkLine_soc_export_dump_Lot090"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_091",
            "sha256_prev_link_hyperlocaldarkstore",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            265,
            2,
            1.45,
            85.0,
            "AuditImmutableLog_HyperlocalDarkStore_sha256_prev_link_Lot091"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_092",
            "price_edit_diff_horecakitchensupply",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            78,
            3,
            1.6,
            96.8,
            "AuditImmutableLog_HorecaKitchenSupply_price_edit_diff_Lot092"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_093",
            "weight_override_mandispotauction",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            96,
            4,
            1.75,
            94.0,
            "AuditImmutableLog_MandiSpotAuction_weight_override_Lot093"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_094",
            "payout_approval_pulpprocessingdiv",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            124,
            5,
            1.9,
            90.6,
            "AuditImmutableLog_PulpProcessingDiv_payout_approval_Lot094"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_095",
            "soc_export_dump_villagecollection",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            110,
            1,
            2.05,
            86.8,
            "AuditImmutableLog_VillageCollection_soc_export_dump_Lot095"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_096",
            "sha256_prev_link_hydrocoolingbay",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            163,
            2,
            1.0,
            89.5,
            "AuditImmutableLog_HydroCoolingBay_sha256_prev_link_Lot096"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_097",
            "price_edit_diff_controlledatmos",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            226,
            3,
            1.15,
            85.0,
            "AuditImmutableLog_ControlledAtmos_price_edit_diff_Lot097"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_098",
            "weight_override_citycrossdock",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            39,
            4,
            1.3,
            96.8,
            "AuditImmutableLog_CityCrossDock_weight_override_Lot098"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_099",
            "payout_approval_kiranamorningdrop",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            57,
            5,
            1.45,
            94.0,
            "AuditImmutableLog_KiranaMorningDrop_payout_approval_Lot099"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_100",
            "soc_export_dump_directharvestbox",
            "UPI_T1_SETTLE_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            85,
            1,
            1.6,
            90.6,
            "AuditImmutableLog_DirectHarvestBox_soc_export_dump_Lot100"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_sha256_prev_link_101",
            "sha256_prev_link_exportphytolane",
            "IOT_LORA_POLL_AUDITIMMUTABLELOG",
            "SpiceCardamom_AuditImmutableLog",
            128,
            2,
            1.75,
            86.8,
            "AuditImmutableLog_ExportPhytoLane_sha256_prev_link_Lot101"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_price_edit_diff_102",
            "price_edit_diff_foodbankrecovery",
            "VRP_MILK_RUN_AUDITIMMUTABLELOG",
            "CitrusOrchards_AuditImmutableLog",
            181,
            3,
            1.9,
            89.5,
            "AuditImmutableLog_FoodBankRecovery_price_edit_diff_Lot102"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_weight_override_103",
            "weight_override_fpoaggregation",
            "COA_MRL_ASSAY_AUDITIMMUTABLELOG",
            "A2DairyColdChain_AuditImmutableLog",
            244,
            4,
            2.05,
            85.0,
            "AuditImmutableLog_FpoAggregation_weight_override_Lot103"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_payout_approval_104",
            "payout_approval_packhouseline",
            "COLD_CHAIN_2_4C_AUDITIMMUTABLELOG",
            "SolanaceousVeg_AuditImmutableLog",
            57,
            5,
            1.0,
            96.8,
            "AuditImmutableLog_PackhouseLine_payout_approval_Lot104"
        ));
        rows.add(new AuditImmutableLogControlSpec(
            "ac_audit_immutable_log_soc_export_dump_105",
            "soc_export_dump_reefertrunkline",
            "FEFO_LOT_LOCK_AUDITIMMUTABLELOG",
            "DurumWheat_AuditImmutableLog",
            75,
            1,
            1.15,
            94.0,
            "AuditImmutableLog_ReeferTrunkLine_soc_export_dump_Lot105"
        ));
        return rows;
    }

    public double computeAuditImmutableLogSha256PrevLinkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AuditImmutableLog.sha256_prev_link");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAuditImmutableLogPriceEditDiffYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AuditImmutableLog.price_edit_diff");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAuditImmutableLogWeightOverrideYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AuditImmutableLog.weight_override");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAuditImmutableLogPayoutApprovalYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AuditImmutableLog.payout_approval");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAuditImmutableLogSocExportDumpYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AuditImmutableLog.soc_export_dump");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
