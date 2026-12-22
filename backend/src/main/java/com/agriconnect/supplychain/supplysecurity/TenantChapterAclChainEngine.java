package com.agriconnect.supplychain.supplysecurity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TenantChapterAclChainEngine {

    public record TenantChapterAclControlSpec(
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

    public record TenantChapterAclComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<TenantChapterAclControlSpec> exceptionsFound
    ) {}

    private final Map<String, TenantChapterAclControlSpec> specLedger = new LinkedHashMap<>();

    public TenantChapterAclChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<TenantChapterAclControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public TenantChapterAclComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<TenantChapterAclControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new TenantChapterAclComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<TenantChapterAclControlSpec> loadHarvestStageSpecs() {
        List<TenantChapterAclControlSpec> rows = new ArrayList<>(22);
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_001",
            "fpo_row_isolation_fpoaggregation",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            48,
            2,
            1.15,
            96.4,
            "TenantChapterAcl_FpoAggregation_fpo_row_isolation_Lot001"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_002",
            "driver_trip_scope_packhouseline",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            76,
            3,
            1.3,
            93.0,
            "TenantChapterAcl_PackhouseLine_driver_trip_scope_Lot002"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_003",
            "buyer_order_check_reefertrunkline",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            119,
            4,
            1.45,
            89.2,
            "TenantChapterAcl_ReeferTrunkLine_buyer_order_check_Lot003"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_004",
            "admin_breakglass_hyperlocaldarkstore",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            172,
            5,
            1.6,
            84.7,
            "TenantChapterAcl_HyperlocalDarkStore_admin_breakglass_Lot004"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_005",
            "jwt_claim_bind_horecakitchensupply",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            235,
            1,
            1.75,
            80.2,
            "TenantChapterAcl_HorecaKitchenSupply_jwt_claim_bind_Lot005"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_006",
            "fpo_row_isolation_mandispotauction",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            48,
            2,
            1.9,
            97.0,
            "TenantChapterAcl_MandiSpotAuction_fpo_row_isolation_Lot006"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_007",
            "driver_trip_scope_pulpprocessingdiv",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            66,
            3,
            2.05,
            96.4,
            "TenantChapterAcl_PulpProcessingDiv_driver_trip_scope_Lot007"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_008",
            "buyer_order_check_villagecollection",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            94,
            4,
            1.0,
            93.0,
            "TenantChapterAcl_VillageCollection_buyer_order_check_Lot008"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_009",
            "admin_breakglass_hydrocoolingbay",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            137,
            5,
            1.15,
            89.2,
            "TenantChapterAcl_HydroCoolingBay_admin_breakglass_Lot009"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_010",
            "jwt_claim_bind_controlledatmos",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            190,
            1,
            1.3,
            84.7,
            "TenantChapterAcl_ControlledAtmos_jwt_claim_bind_Lot010"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_011",
            "fpo_row_isolation_citycrossdock",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            253,
            2,
            1.45,
            80.2,
            "TenantChapterAcl_CityCrossDock_fpo_row_isolation_Lot011"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_012",
            "driver_trip_scope_kiranamorningdrop",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            66,
            3,
            1.6,
            97.0,
            "TenantChapterAcl_KiranaMorningDrop_driver_trip_scope_Lot012"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_013",
            "buyer_order_check_directharvestbox",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            84,
            4,
            1.75,
            96.4,
            "TenantChapterAcl_DirectHarvestBox_buyer_order_check_Lot013"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_014",
            "admin_breakglass_exportphytolane",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            112,
            5,
            1.9,
            93.0,
            "TenantChapterAcl_ExportPhytoLane_admin_breakglass_Lot014"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_015",
            "jwt_claim_bind_foodbankrecovery",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            155,
            1,
            2.05,
            89.2,
            "TenantChapterAcl_FoodBankRecovery_jwt_claim_bind_Lot015"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_016",
            "fpo_row_isolation_fpoaggregation",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            208,
            2,
            1.0,
            84.7,
            "TenantChapterAcl_FpoAggregation_fpo_row_isolation_Lot016"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_017",
            "driver_trip_scope_packhouseline",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            271,
            3,
            1.15,
            80.2,
            "TenantChapterAcl_PackhouseLine_driver_trip_scope_Lot017"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_018",
            "buyer_order_check_reefertrunkline",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            84,
            4,
            1.3,
            97.0,
            "TenantChapterAcl_ReeferTrunkLine_buyer_order_check_Lot018"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_019",
            "admin_breakglass_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            45,
            5,
            1.45,
            96.4,
            "TenantChapterAcl_HyperlocalDarkStore_admin_breakglass_Lot019"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_020",
            "jwt_claim_bind_horecakitchensupply",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            73,
            1,
            1.6,
            93.0,
            "TenantChapterAcl_HorecaKitchenSupply_jwt_claim_bind_Lot020"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_021",
            "fpo_row_isolation_mandispotauction",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            116,
            2,
            1.75,
            89.2,
            "TenantChapterAcl_MandiSpotAuction_fpo_row_isolation_Lot021"
        ));
        return rows;
    }

    private static List<TenantChapterAclControlSpec> loadSortingStageSpecs() {
        List<TenantChapterAclControlSpec> rows = new ArrayList<>(22);
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_022",
            "driver_trip_scope_hyperlocaldarkstore",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "TableGrapes_TenantChapterAcl",
            229,
            3,
            1.9,
            81.4,
            "TenantChapterAcl_HyperlocalDarkStore_driver_trip_scope_Lot022"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_023",
            "buyer_order_check_horecakitchensupply",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "HighOilGroundnut_TenantChapterAcl",
            42,
            4,
            2.05,
            93.2,
            "TenantChapterAcl_HorecaKitchenSupply_buyer_order_check_Lot023"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_024",
            "admin_breakglass_mandispotauction",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "LeafyGreens_TenantChapterAcl",
            60,
            5,
            1.0,
            97.0,
            "TenantChapterAcl_MandiSpotAuction_admin_breakglass_Lot024"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_025",
            "jwt_claim_bind_pulpprocessingdiv",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "BasmatiPaddy_TenantChapterAcl",
            88,
            1,
            1.15,
            94.2,
            "TenantChapterAcl_PulpProcessingDiv_jwt_claim_bind_Lot025"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_026",
            "fpo_row_isolation_villagecollection",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "ExoticBerries_TenantChapterAcl",
            131,
            2,
            1.3,
            90.4,
            "TenantChapterAcl_VillageCollection_fpo_row_isolation_Lot026"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_027",
            "driver_trip_scope_hydrocoolingbay",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "TableGrapes_TenantChapterAcl",
            184,
            3,
            1.45,
            85.9,
            "TenantChapterAcl_HydroCoolingBay_driver_trip_scope_Lot027"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_028",
            "buyer_order_check_controlledatmos",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "HighOilGroundnut_TenantChapterAcl",
            247,
            4,
            1.6,
            81.4,
            "TenantChapterAcl_ControlledAtmos_buyer_order_check_Lot028"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_029",
            "admin_breakglass_citycrossdock",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "LeafyGreens_TenantChapterAcl",
            60,
            5,
            1.75,
            93.2,
            "TenantChapterAcl_CityCrossDock_admin_breakglass_Lot029"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_030",
            "jwt_claim_bind_kiranamorningdrop",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "BasmatiPaddy_TenantChapterAcl",
            78,
            1,
            1.9,
            97.0,
            "TenantChapterAcl_KiranaMorningDrop_jwt_claim_bind_Lot030"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_031",
            "fpo_row_isolation_directharvestbox",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "ExoticBerries_TenantChapterAcl",
            106,
            2,
            2.05,
            94.2,
            "TenantChapterAcl_DirectHarvestBox_fpo_row_isolation_Lot031"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_032",
            "driver_trip_scope_exportphytolane",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "TableGrapes_TenantChapterAcl",
            149,
            3,
            1.0,
            90.4,
            "TenantChapterAcl_ExportPhytoLane_driver_trip_scope_Lot032"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_033",
            "buyer_order_check_foodbankrecovery",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "HighOilGroundnut_TenantChapterAcl",
            202,
            4,
            1.15,
            85.9,
            "TenantChapterAcl_FoodBankRecovery_buyer_order_check_Lot033"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_034",
            "admin_breakglass_fpoaggregation",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "LeafyGreens_TenantChapterAcl",
            265,
            5,
            1.3,
            81.4,
            "TenantChapterAcl_FpoAggregation_admin_breakglass_Lot034"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_035",
            "jwt_claim_bind_packhouseline",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "BasmatiPaddy_TenantChapterAcl",
            78,
            1,
            1.45,
            93.2,
            "TenantChapterAcl_PackhouseLine_jwt_claim_bind_Lot035"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_036",
            "fpo_row_isolation_reefertrunkline",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "ExoticBerries_TenantChapterAcl",
            96,
            2,
            1.6,
            97.0,
            "TenantChapterAcl_ReeferTrunkLine_fpo_row_isolation_Lot036"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_037",
            "driver_trip_scope_hyperlocaldarkstore",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "TableGrapes_TenantChapterAcl",
            124,
            3,
            1.75,
            94.2,
            "TenantChapterAcl_HyperlocalDarkStore_driver_trip_scope_Lot037"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_038",
            "buyer_order_check_horecakitchensupply",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "HighOilGroundnut_TenantChapterAcl",
            110,
            4,
            1.9,
            90.4,
            "TenantChapterAcl_HorecaKitchenSupply_buyer_order_check_Lot038"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_039",
            "admin_breakglass_mandispotauction",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "LeafyGreens_TenantChapterAcl",
            163,
            5,
            2.05,
            85.9,
            "TenantChapterAcl_MandiSpotAuction_admin_breakglass_Lot039"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_040",
            "jwt_claim_bind_pulpprocessingdiv",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "BasmatiPaddy_TenantChapterAcl",
            226,
            1,
            1.0,
            81.4,
            "TenantChapterAcl_PulpProcessingDiv_jwt_claim_bind_Lot040"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_041",
            "fpo_row_isolation_villagecollection",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "ExoticBerries_TenantChapterAcl",
            39,
            2,
            1.15,
            93.2,
            "TenantChapterAcl_VillageCollection_fpo_row_isolation_Lot041"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_042",
            "driver_trip_scope_hydrocoolingbay",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "TableGrapes_TenantChapterAcl",
            57,
            3,
            1.3,
            97.0,
            "TenantChapterAcl_HydroCoolingBay_driver_trip_scope_Lot042"
        ));
        return rows;
    }

    private static List<TenantChapterAclControlSpec> loadColdTransitStageSpecs() {
        List<TenantChapterAclControlSpec> rows = new ArrayList<>(22);
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_043",
            "buyer_order_check_pulpprocessingdiv",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            125,
            4,
            1.45,
            91.6,
            "TenantChapterAcl_PulpProcessingDiv_buyer_order_check_Lot043"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_044",
            "admin_breakglass_villagecollection",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            178,
            5,
            1.6,
            87.1,
            "TenantChapterAcl_VillageCollection_admin_breakglass_Lot044"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_045",
            "jwt_claim_bind_hydrocoolingbay",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            241,
            1,
            1.75,
            82.6,
            "TenantChapterAcl_HydroCoolingBay_jwt_claim_bind_Lot045"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_046",
            "fpo_row_isolation_controlledatmos",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            54,
            2,
            1.9,
            94.4,
            "TenantChapterAcl_ControlledAtmos_fpo_row_isolation_Lot046"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_047",
            "driver_trip_scope_citycrossdock",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            72,
            3,
            2.05,
            91.6,
            "TenantChapterAcl_CityCrossDock_driver_trip_scope_Lot047"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_048",
            "buyer_order_check_kiranamorningdrop",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            100,
            4,
            1.0,
            95.4,
            "TenantChapterAcl_KiranaMorningDrop_buyer_order_check_Lot048"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_049",
            "admin_breakglass_directharvestbox",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            143,
            5,
            1.15,
            91.6,
            "TenantChapterAcl_DirectHarvestBox_admin_breakglass_Lot049"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_050",
            "jwt_claim_bind_exportphytolane",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            196,
            1,
            1.3,
            87.1,
            "TenantChapterAcl_ExportPhytoLane_jwt_claim_bind_Lot050"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_051",
            "fpo_row_isolation_foodbankrecovery",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            259,
            2,
            1.45,
            82.6,
            "TenantChapterAcl_FoodBankRecovery_fpo_row_isolation_Lot051"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_052",
            "driver_trip_scope_fpoaggregation",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            72,
            3,
            1.6,
            94.4,
            "TenantChapterAcl_FpoAggregation_driver_trip_scope_Lot052"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_053",
            "buyer_order_check_packhouseline",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            90,
            4,
            1.75,
            91.6,
            "TenantChapterAcl_PackhouseLine_buyer_order_check_Lot053"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_054",
            "admin_breakglass_reefertrunkline",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            118,
            5,
            1.9,
            95.4,
            "TenantChapterAcl_ReeferTrunkLine_admin_breakglass_Lot054"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_055",
            "jwt_claim_bind_hyperlocaldarkstore",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            161,
            1,
            2.05,
            91.6,
            "TenantChapterAcl_HyperlocalDarkStore_jwt_claim_bind_Lot055"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_056",
            "fpo_row_isolation_horecakitchensupply",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            214,
            2,
            1.0,
            87.1,
            "TenantChapterAcl_HorecaKitchenSupply_fpo_row_isolation_Lot056"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_057",
            "driver_trip_scope_mandispotauction",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            220,
            3,
            1.15,
            82.6,
            "TenantChapterAcl_MandiSpotAuction_driver_trip_scope_Lot057"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_058",
            "buyer_order_check_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            33,
            4,
            1.3,
            94.4,
            "TenantChapterAcl_PulpProcessingDiv_buyer_order_check_Lot058"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_059",
            "admin_breakglass_villagecollection",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            51,
            5,
            1.45,
            91.6,
            "TenantChapterAcl_VillageCollection_admin_breakglass_Lot059"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_060",
            "jwt_claim_bind_hydrocoolingbay",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            79,
            1,
            1.6,
            95.4,
            "TenantChapterAcl_HydroCoolingBay_jwt_claim_bind_Lot060"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_061",
            "fpo_row_isolation_controlledatmos",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            122,
            2,
            1.75,
            91.6,
            "TenantChapterAcl_ControlledAtmos_fpo_row_isolation_Lot061"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_062",
            "driver_trip_scope_citycrossdock",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            175,
            3,
            1.9,
            87.1,
            "TenantChapterAcl_CityCrossDock_driver_trip_scope_Lot062"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_063",
            "buyer_order_check_kiranamorningdrop",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            238,
            4,
            2.05,
            82.6,
            "TenantChapterAcl_KiranaMorningDrop_buyer_order_check_Lot063"
        ));
        return rows;
    }

    private static List<TenantChapterAclControlSpec> loadDarkStoreStageSpecs() {
        List<TenantChapterAclControlSpec> rows = new ArrayList<>(22);
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_064",
            "admin_breakglass_controlledatmos",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "BasmatiPaddy_TenantChapterAcl",
            66,
            5,
            1.0,
            92.8,
            "TenantChapterAcl_ControlledAtmos_admin_breakglass_Lot064"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_065",
            "jwt_claim_bind_citycrossdock",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "ExoticBerries_TenantChapterAcl",
            94,
            1,
            1.15,
            89.4,
            "TenantChapterAcl_CityCrossDock_jwt_claim_bind_Lot065"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_066",
            "fpo_row_isolation_kiranamorningdrop",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "TableGrapes_TenantChapterAcl",
            137,
            2,
            1.3,
            92.8,
            "TenantChapterAcl_KiranaMorningDrop_fpo_row_isolation_Lot066"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_067",
            "driver_trip_scope_directharvestbox",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "HighOilGroundnut_TenantChapterAcl",
            190,
            3,
            1.45,
            88.3,
            "TenantChapterAcl_DirectHarvestBox_driver_trip_scope_Lot067"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_068",
            "buyer_order_check_exportphytolane",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "LeafyGreens_TenantChapterAcl",
            253,
            4,
            1.6,
            83.8,
            "TenantChapterAcl_ExportPhytoLane_buyer_order_check_Lot068"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_069",
            "admin_breakglass_foodbankrecovery",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "BasmatiPaddy_TenantChapterAcl",
            66,
            5,
            1.75,
            95.6,
            "TenantChapterAcl_FoodBankRecovery_admin_breakglass_Lot069"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_070",
            "jwt_claim_bind_fpoaggregation",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "ExoticBerries_TenantChapterAcl",
            84,
            1,
            1.9,
            92.8,
            "TenantChapterAcl_FpoAggregation_jwt_claim_bind_Lot070"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_071",
            "fpo_row_isolation_packhouseline",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "TableGrapes_TenantChapterAcl",
            112,
            2,
            2.05,
            89.4,
            "TenantChapterAcl_PackhouseLine_fpo_row_isolation_Lot071"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_072",
            "driver_trip_scope_reefertrunkline",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "HighOilGroundnut_TenantChapterAcl",
            155,
            3,
            1.0,
            92.8,
            "TenantChapterAcl_ReeferTrunkLine_driver_trip_scope_Lot072"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_073",
            "buyer_order_check_hyperlocaldarkstore",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "LeafyGreens_TenantChapterAcl",
            208,
            4,
            1.15,
            88.3,
            "TenantChapterAcl_HyperlocalDarkStore_buyer_order_check_Lot073"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_074",
            "admin_breakglass_horecakitchensupply",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "BasmatiPaddy_TenantChapterAcl",
            271,
            5,
            1.3,
            83.8,
            "TenantChapterAcl_HorecaKitchenSupply_admin_breakglass_Lot074"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_075",
            "jwt_claim_bind_mandispotauction",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "ExoticBerries_TenantChapterAcl",
            84,
            1,
            1.45,
            95.6,
            "TenantChapterAcl_MandiSpotAuction_jwt_claim_bind_Lot075"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_076",
            "fpo_row_isolation_pulpprocessingdiv",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "TableGrapes_TenantChapterAcl",
            45,
            2,
            1.6,
            92.8,
            "TenantChapterAcl_PulpProcessingDiv_fpo_row_isolation_Lot076"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_077",
            "driver_trip_scope_villagecollection",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "HighOilGroundnut_TenantChapterAcl",
            73,
            3,
            1.75,
            89.4,
            "TenantChapterAcl_VillageCollection_driver_trip_scope_Lot077"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_078",
            "buyer_order_check_hydrocoolingbay",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "LeafyGreens_TenantChapterAcl",
            116,
            4,
            1.9,
            92.8,
            "TenantChapterAcl_HydroCoolingBay_buyer_order_check_Lot078"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_079",
            "admin_breakglass_controlledatmos",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "BasmatiPaddy_TenantChapterAcl",
            169,
            5,
            2.05,
            88.3,
            "TenantChapterAcl_ControlledAtmos_admin_breakglass_Lot079"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_080",
            "jwt_claim_bind_citycrossdock",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "ExoticBerries_TenantChapterAcl",
            232,
            1,
            1.0,
            83.8,
            "TenantChapterAcl_CityCrossDock_jwt_claim_bind_Lot080"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_081",
            "fpo_row_isolation_kiranamorningdrop",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "TableGrapes_TenantChapterAcl",
            45,
            2,
            1.15,
            95.6,
            "TenantChapterAcl_KiranaMorningDrop_fpo_row_isolation_Lot081"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_082",
            "driver_trip_scope_directharvestbox",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "HighOilGroundnut_TenantChapterAcl",
            63,
            3,
            1.3,
            92.8,
            "TenantChapterAcl_DirectHarvestBox_driver_trip_scope_Lot082"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_083",
            "buyer_order_check_exportphytolane",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "LeafyGreens_TenantChapterAcl",
            91,
            4,
            1.45,
            89.4,
            "TenantChapterAcl_ExportPhytoLane_buyer_order_check_Lot083"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_084",
            "admin_breakglass_foodbankrecovery",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "BasmatiPaddy_TenantChapterAcl",
            134,
            5,
            1.6,
            92.8,
            "TenantChapterAcl_FoodBankRecovery_admin_breakglass_Lot084"
        ));
        return rows;
    }

    private static List<TenantChapterAclControlSpec> loadSettlementStageSpecs() {
        List<TenantChapterAclControlSpec> rows = new ArrayList<>(22);
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_085",
            "jwt_claim_bind_directharvestbox",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            247,
            1,
            1.75,
            85.0,
            "TenantChapterAcl_DirectHarvestBox_jwt_claim_bind_Lot085"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_086",
            "fpo_row_isolation_exportphytolane",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            60,
            2,
            1.9,
            96.8,
            "TenantChapterAcl_ExportPhytoLane_fpo_row_isolation_Lot086"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_087",
            "driver_trip_scope_foodbankrecovery",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            78,
            3,
            2.05,
            94.0,
            "TenantChapterAcl_FoodBankRecovery_driver_trip_scope_Lot087"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_088",
            "buyer_order_check_fpoaggregation",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            106,
            4,
            1.0,
            90.6,
            "TenantChapterAcl_FpoAggregation_buyer_order_check_Lot088"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_089",
            "admin_breakglass_packhouseline",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            149,
            5,
            1.15,
            86.8,
            "TenantChapterAcl_PackhouseLine_admin_breakglass_Lot089"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_090",
            "jwt_claim_bind_reefertrunkline",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            202,
            1,
            1.3,
            89.5,
            "TenantChapterAcl_ReeferTrunkLine_jwt_claim_bind_Lot090"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_091",
            "fpo_row_isolation_hyperlocaldarkstore",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            265,
            2,
            1.45,
            85.0,
            "TenantChapterAcl_HyperlocalDarkStore_fpo_row_isolation_Lot091"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_092",
            "driver_trip_scope_horecakitchensupply",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            78,
            3,
            1.6,
            96.8,
            "TenantChapterAcl_HorecaKitchenSupply_driver_trip_scope_Lot092"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_093",
            "buyer_order_check_mandispotauction",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            96,
            4,
            1.75,
            94.0,
            "TenantChapterAcl_MandiSpotAuction_buyer_order_check_Lot093"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_094",
            "admin_breakglass_pulpprocessingdiv",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            124,
            5,
            1.9,
            90.6,
            "TenantChapterAcl_PulpProcessingDiv_admin_breakglass_Lot094"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_095",
            "jwt_claim_bind_villagecollection",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            110,
            1,
            2.05,
            86.8,
            "TenantChapterAcl_VillageCollection_jwt_claim_bind_Lot095"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_096",
            "fpo_row_isolation_hydrocoolingbay",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            163,
            2,
            1.0,
            89.5,
            "TenantChapterAcl_HydroCoolingBay_fpo_row_isolation_Lot096"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_097",
            "driver_trip_scope_controlledatmos",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            226,
            3,
            1.15,
            85.0,
            "TenantChapterAcl_ControlledAtmos_driver_trip_scope_Lot097"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_098",
            "buyer_order_check_citycrossdock",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            39,
            4,
            1.3,
            96.8,
            "TenantChapterAcl_CityCrossDock_buyer_order_check_Lot098"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_099",
            "admin_breakglass_kiranamorningdrop",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            57,
            5,
            1.45,
            94.0,
            "TenantChapterAcl_KiranaMorningDrop_admin_breakglass_Lot099"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_100",
            "jwt_claim_bind_directharvestbox",
            "UPI_T1_SETTLE_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            85,
            1,
            1.6,
            90.6,
            "TenantChapterAcl_DirectHarvestBox_jwt_claim_bind_Lot100"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_fpo_row_isolation_101",
            "fpo_row_isolation_exportphytolane",
            "IOT_LORA_POLL_TENANTCHAPTERACL",
            "SpiceCardamom_TenantChapterAcl",
            128,
            2,
            1.75,
            86.8,
            "TenantChapterAcl_ExportPhytoLane_fpo_row_isolation_Lot101"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_driver_trip_scope_102",
            "driver_trip_scope_foodbankrecovery",
            "VRP_MILK_RUN_TENANTCHAPTERACL",
            "CitrusOrchards_TenantChapterAcl",
            181,
            3,
            1.9,
            89.5,
            "TenantChapterAcl_FoodBankRecovery_driver_trip_scope_Lot102"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_buyer_order_check_103",
            "buyer_order_check_fpoaggregation",
            "COA_MRL_ASSAY_TENANTCHAPTERACL",
            "A2DairyColdChain_TenantChapterAcl",
            244,
            4,
            2.05,
            85.0,
            "TenantChapterAcl_FpoAggregation_buyer_order_check_Lot103"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_admin_breakglass_104",
            "admin_breakglass_packhouseline",
            "COLD_CHAIN_2_4C_TENANTCHAPTERACL",
            "SolanaceousVeg_TenantChapterAcl",
            57,
            5,
            1.0,
            96.8,
            "TenantChapterAcl_PackhouseLine_admin_breakglass_Lot104"
        ));
        rows.add(new TenantChapterAclControlSpec(
            "ac_tenant_chapter_acl_jwt_claim_bind_105",
            "jwt_claim_bind_reefertrunkline",
            "FEFO_LOT_LOCK_TENANTCHAPTERACL",
            "DurumWheat_TenantChapterAcl",
            75,
            1,
            1.15,
            94.0,
            "TenantChapterAcl_ReeferTrunkLine_jwt_claim_bind_Lot105"
        ));
        return rows;
    }

    public double computeTenantChapterAclFpoRowIsolationYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TenantChapterAcl.fpo_row_isolation");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTenantChapterAclDriverTripScopeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TenantChapterAcl.driver_trip_scope");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTenantChapterAclBuyerOrderCheckYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TenantChapterAcl.buyer_order_check");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTenantChapterAclAdminBreakglassYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TenantChapterAcl.admin_breakglass");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTenantChapterAclJwtClaimBindYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TenantChapterAcl.jwt_claim_bind");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
