package com.agriconnect.supplychain.farmtotabletrace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FssaiHygieneLedgerChainEngine {

    public record FssaiHygieneLedgerControlSpec(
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

    public record FssaiHygieneLedgerComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<FssaiHygieneLedgerControlSpec> exceptionsFound
    ) {}

    private final Map<String, FssaiHygieneLedgerControlSpec> specLedger = new LinkedHashMap<>();

    public FssaiHygieneLedgerChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<FssaiHygieneLedgerControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public FssaiHygieneLedgerComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<FssaiHygieneLedgerControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new FssaiHygieneLedgerComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<FssaiHygieneLedgerControlSpec> loadHarvestStageSpecs() {
        List<FssaiHygieneLedgerControlSpec> rows = new ArrayList<>(22);
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_001",
            "license_expiry_chk_fpoaggregation",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            48,
            2,
            1.15,
            96.4,
            "FssaiHygieneLedger_FpoAggregation_license_expiry_chk_Lot001"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_002",
            "pest_audit_trail_packhouseline",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            76,
            3,
            1.3,
            93.0,
            "FssaiHygieneLedger_PackhouseLine_pest_audit_trail_Lot002"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_003",
            "water_potable_test_reefertrunkline",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            119,
            4,
            1.45,
            89.2,
            "FssaiHygieneLedger_ReeferTrunkLine_water_potable_test_Lot003"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_004",
            "handler_med_cert_hyperlocaldarkstore",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            172,
            5,
            1.6,
            84.7,
            "FssaiHygieneLedger_HyperlocalDarkStore_handler_med_cert_Lot004"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_005",
            "crate_sanit_log_horecakitchensupply",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            235,
            1,
            1.75,
            80.2,
            "FssaiHygieneLedger_HorecaKitchenSupply_crate_sanit_log_Lot005"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_006",
            "license_expiry_chk_mandispotauction",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            48,
            2,
            1.9,
            97.0,
            "FssaiHygieneLedger_MandiSpotAuction_license_expiry_chk_Lot006"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_007",
            "pest_audit_trail_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            66,
            3,
            2.05,
            96.4,
            "FssaiHygieneLedger_PulpProcessingDiv_pest_audit_trail_Lot007"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_008",
            "water_potable_test_villagecollection",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            94,
            4,
            1.0,
            93.0,
            "FssaiHygieneLedger_VillageCollection_water_potable_test_Lot008"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_009",
            "handler_med_cert_hydrocoolingbay",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            137,
            5,
            1.15,
            89.2,
            "FssaiHygieneLedger_HydroCoolingBay_handler_med_cert_Lot009"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_010",
            "crate_sanit_log_controlledatmos",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            190,
            1,
            1.3,
            84.7,
            "FssaiHygieneLedger_ControlledAtmos_crate_sanit_log_Lot010"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_011",
            "license_expiry_chk_citycrossdock",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            253,
            2,
            1.45,
            80.2,
            "FssaiHygieneLedger_CityCrossDock_license_expiry_chk_Lot011"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_012",
            "pest_audit_trail_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            66,
            3,
            1.6,
            97.0,
            "FssaiHygieneLedger_KiranaMorningDrop_pest_audit_trail_Lot012"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_013",
            "water_potable_test_directharvestbox",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            84,
            4,
            1.75,
            96.4,
            "FssaiHygieneLedger_DirectHarvestBox_water_potable_test_Lot013"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_014",
            "handler_med_cert_exportphytolane",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            112,
            5,
            1.9,
            93.0,
            "FssaiHygieneLedger_ExportPhytoLane_handler_med_cert_Lot014"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_015",
            "crate_sanit_log_foodbankrecovery",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            155,
            1,
            2.05,
            89.2,
            "FssaiHygieneLedger_FoodBankRecovery_crate_sanit_log_Lot015"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_016",
            "license_expiry_chk_fpoaggregation",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            208,
            2,
            1.0,
            84.7,
            "FssaiHygieneLedger_FpoAggregation_license_expiry_chk_Lot016"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_017",
            "pest_audit_trail_packhouseline",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            271,
            3,
            1.15,
            80.2,
            "FssaiHygieneLedger_PackhouseLine_pest_audit_trail_Lot017"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_018",
            "water_potable_test_reefertrunkline",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            84,
            4,
            1.3,
            97.0,
            "FssaiHygieneLedger_ReeferTrunkLine_water_potable_test_Lot018"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_019",
            "handler_med_cert_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            45,
            5,
            1.45,
            96.4,
            "FssaiHygieneLedger_HyperlocalDarkStore_handler_med_cert_Lot019"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_020",
            "crate_sanit_log_horecakitchensupply",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            73,
            1,
            1.6,
            93.0,
            "FssaiHygieneLedger_HorecaKitchenSupply_crate_sanit_log_Lot020"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_021",
            "license_expiry_chk_mandispotauction",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            116,
            2,
            1.75,
            89.2,
            "FssaiHygieneLedger_MandiSpotAuction_license_expiry_chk_Lot021"
        ));
        return rows;
    }

    private static List<FssaiHygieneLedgerControlSpec> loadSortingStageSpecs() {
        List<FssaiHygieneLedgerControlSpec> rows = new ArrayList<>(22);
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_022",
            "pest_audit_trail_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "TableGrapes_FssaiHygieneLedger",
            229,
            3,
            1.9,
            81.4,
            "FssaiHygieneLedger_HyperlocalDarkStore_pest_audit_trail_Lot022"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_023",
            "water_potable_test_horecakitchensupply",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "HighOilGroundnut_FssaiHygieneLedger",
            42,
            4,
            2.05,
            93.2,
            "FssaiHygieneLedger_HorecaKitchenSupply_water_potable_test_Lot023"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_024",
            "handler_med_cert_mandispotauction",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "LeafyGreens_FssaiHygieneLedger",
            60,
            5,
            1.0,
            97.0,
            "FssaiHygieneLedger_MandiSpotAuction_handler_med_cert_Lot024"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_025",
            "crate_sanit_log_pulpprocessingdiv",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "BasmatiPaddy_FssaiHygieneLedger",
            88,
            1,
            1.15,
            94.2,
            "FssaiHygieneLedger_PulpProcessingDiv_crate_sanit_log_Lot025"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_026",
            "license_expiry_chk_villagecollection",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "ExoticBerries_FssaiHygieneLedger",
            131,
            2,
            1.3,
            90.4,
            "FssaiHygieneLedger_VillageCollection_license_expiry_chk_Lot026"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_027",
            "pest_audit_trail_hydrocoolingbay",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "TableGrapes_FssaiHygieneLedger",
            184,
            3,
            1.45,
            85.9,
            "FssaiHygieneLedger_HydroCoolingBay_pest_audit_trail_Lot027"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_028",
            "water_potable_test_controlledatmos",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "HighOilGroundnut_FssaiHygieneLedger",
            247,
            4,
            1.6,
            81.4,
            "FssaiHygieneLedger_ControlledAtmos_water_potable_test_Lot028"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_029",
            "handler_med_cert_citycrossdock",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "LeafyGreens_FssaiHygieneLedger",
            60,
            5,
            1.75,
            93.2,
            "FssaiHygieneLedger_CityCrossDock_handler_med_cert_Lot029"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_030",
            "crate_sanit_log_kiranamorningdrop",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "BasmatiPaddy_FssaiHygieneLedger",
            78,
            1,
            1.9,
            97.0,
            "FssaiHygieneLedger_KiranaMorningDrop_crate_sanit_log_Lot030"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_031",
            "license_expiry_chk_directharvestbox",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "ExoticBerries_FssaiHygieneLedger",
            106,
            2,
            2.05,
            94.2,
            "FssaiHygieneLedger_DirectHarvestBox_license_expiry_chk_Lot031"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_032",
            "pest_audit_trail_exportphytolane",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "TableGrapes_FssaiHygieneLedger",
            149,
            3,
            1.0,
            90.4,
            "FssaiHygieneLedger_ExportPhytoLane_pest_audit_trail_Lot032"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_033",
            "water_potable_test_foodbankrecovery",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "HighOilGroundnut_FssaiHygieneLedger",
            202,
            4,
            1.15,
            85.9,
            "FssaiHygieneLedger_FoodBankRecovery_water_potable_test_Lot033"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_034",
            "handler_med_cert_fpoaggregation",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "LeafyGreens_FssaiHygieneLedger",
            265,
            5,
            1.3,
            81.4,
            "FssaiHygieneLedger_FpoAggregation_handler_med_cert_Lot034"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_035",
            "crate_sanit_log_packhouseline",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "BasmatiPaddy_FssaiHygieneLedger",
            78,
            1,
            1.45,
            93.2,
            "FssaiHygieneLedger_PackhouseLine_crate_sanit_log_Lot035"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_036",
            "license_expiry_chk_reefertrunkline",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "ExoticBerries_FssaiHygieneLedger",
            96,
            2,
            1.6,
            97.0,
            "FssaiHygieneLedger_ReeferTrunkLine_license_expiry_chk_Lot036"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_037",
            "pest_audit_trail_hyperlocaldarkstore",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "TableGrapes_FssaiHygieneLedger",
            124,
            3,
            1.75,
            94.2,
            "FssaiHygieneLedger_HyperlocalDarkStore_pest_audit_trail_Lot037"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_038",
            "water_potable_test_horecakitchensupply",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "HighOilGroundnut_FssaiHygieneLedger",
            110,
            4,
            1.9,
            90.4,
            "FssaiHygieneLedger_HorecaKitchenSupply_water_potable_test_Lot038"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_039",
            "handler_med_cert_mandispotauction",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "LeafyGreens_FssaiHygieneLedger",
            163,
            5,
            2.05,
            85.9,
            "FssaiHygieneLedger_MandiSpotAuction_handler_med_cert_Lot039"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_040",
            "crate_sanit_log_pulpprocessingdiv",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "BasmatiPaddy_FssaiHygieneLedger",
            226,
            1,
            1.0,
            81.4,
            "FssaiHygieneLedger_PulpProcessingDiv_crate_sanit_log_Lot040"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_041",
            "license_expiry_chk_villagecollection",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "ExoticBerries_FssaiHygieneLedger",
            39,
            2,
            1.15,
            93.2,
            "FssaiHygieneLedger_VillageCollection_license_expiry_chk_Lot041"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_042",
            "pest_audit_trail_hydrocoolingbay",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "TableGrapes_FssaiHygieneLedger",
            57,
            3,
            1.3,
            97.0,
            "FssaiHygieneLedger_HydroCoolingBay_pest_audit_trail_Lot042"
        ));
        return rows;
    }

    private static List<FssaiHygieneLedgerControlSpec> loadColdTransitStageSpecs() {
        List<FssaiHygieneLedgerControlSpec> rows = new ArrayList<>(22);
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_043",
            "water_potable_test_pulpprocessingdiv",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            125,
            4,
            1.45,
            91.6,
            "FssaiHygieneLedger_PulpProcessingDiv_water_potable_test_Lot043"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_044",
            "handler_med_cert_villagecollection",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            178,
            5,
            1.6,
            87.1,
            "FssaiHygieneLedger_VillageCollection_handler_med_cert_Lot044"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_045",
            "crate_sanit_log_hydrocoolingbay",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            241,
            1,
            1.75,
            82.6,
            "FssaiHygieneLedger_HydroCoolingBay_crate_sanit_log_Lot045"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_046",
            "license_expiry_chk_controlledatmos",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            54,
            2,
            1.9,
            94.4,
            "FssaiHygieneLedger_ControlledAtmos_license_expiry_chk_Lot046"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_047",
            "pest_audit_trail_citycrossdock",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            72,
            3,
            2.05,
            91.6,
            "FssaiHygieneLedger_CityCrossDock_pest_audit_trail_Lot047"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_048",
            "water_potable_test_kiranamorningdrop",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            100,
            4,
            1.0,
            95.4,
            "FssaiHygieneLedger_KiranaMorningDrop_water_potable_test_Lot048"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_049",
            "handler_med_cert_directharvestbox",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            143,
            5,
            1.15,
            91.6,
            "FssaiHygieneLedger_DirectHarvestBox_handler_med_cert_Lot049"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_050",
            "crate_sanit_log_exportphytolane",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            196,
            1,
            1.3,
            87.1,
            "FssaiHygieneLedger_ExportPhytoLane_crate_sanit_log_Lot050"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_051",
            "license_expiry_chk_foodbankrecovery",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            259,
            2,
            1.45,
            82.6,
            "FssaiHygieneLedger_FoodBankRecovery_license_expiry_chk_Lot051"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_052",
            "pest_audit_trail_fpoaggregation",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            72,
            3,
            1.6,
            94.4,
            "FssaiHygieneLedger_FpoAggregation_pest_audit_trail_Lot052"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_053",
            "water_potable_test_packhouseline",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            90,
            4,
            1.75,
            91.6,
            "FssaiHygieneLedger_PackhouseLine_water_potable_test_Lot053"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_054",
            "handler_med_cert_reefertrunkline",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            118,
            5,
            1.9,
            95.4,
            "FssaiHygieneLedger_ReeferTrunkLine_handler_med_cert_Lot054"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_055",
            "crate_sanit_log_hyperlocaldarkstore",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            161,
            1,
            2.05,
            91.6,
            "FssaiHygieneLedger_HyperlocalDarkStore_crate_sanit_log_Lot055"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_056",
            "license_expiry_chk_horecakitchensupply",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            214,
            2,
            1.0,
            87.1,
            "FssaiHygieneLedger_HorecaKitchenSupply_license_expiry_chk_Lot056"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_057",
            "pest_audit_trail_mandispotauction",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            220,
            3,
            1.15,
            82.6,
            "FssaiHygieneLedger_MandiSpotAuction_pest_audit_trail_Lot057"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_058",
            "water_potable_test_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            33,
            4,
            1.3,
            94.4,
            "FssaiHygieneLedger_PulpProcessingDiv_water_potable_test_Lot058"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_059",
            "handler_med_cert_villagecollection",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            51,
            5,
            1.45,
            91.6,
            "FssaiHygieneLedger_VillageCollection_handler_med_cert_Lot059"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_060",
            "crate_sanit_log_hydrocoolingbay",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            79,
            1,
            1.6,
            95.4,
            "FssaiHygieneLedger_HydroCoolingBay_crate_sanit_log_Lot060"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_061",
            "license_expiry_chk_controlledatmos",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            122,
            2,
            1.75,
            91.6,
            "FssaiHygieneLedger_ControlledAtmos_license_expiry_chk_Lot061"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_062",
            "pest_audit_trail_citycrossdock",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            175,
            3,
            1.9,
            87.1,
            "FssaiHygieneLedger_CityCrossDock_pest_audit_trail_Lot062"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_063",
            "water_potable_test_kiranamorningdrop",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            238,
            4,
            2.05,
            82.6,
            "FssaiHygieneLedger_KiranaMorningDrop_water_potable_test_Lot063"
        ));
        return rows;
    }

    private static List<FssaiHygieneLedgerControlSpec> loadDarkStoreStageSpecs() {
        List<FssaiHygieneLedgerControlSpec> rows = new ArrayList<>(22);
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_064",
            "handler_med_cert_controlledatmos",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "BasmatiPaddy_FssaiHygieneLedger",
            66,
            5,
            1.0,
            92.8,
            "FssaiHygieneLedger_ControlledAtmos_handler_med_cert_Lot064"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_065",
            "crate_sanit_log_citycrossdock",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "ExoticBerries_FssaiHygieneLedger",
            94,
            1,
            1.15,
            89.4,
            "FssaiHygieneLedger_CityCrossDock_crate_sanit_log_Lot065"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_066",
            "license_expiry_chk_kiranamorningdrop",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "TableGrapes_FssaiHygieneLedger",
            137,
            2,
            1.3,
            92.8,
            "FssaiHygieneLedger_KiranaMorningDrop_license_expiry_chk_Lot066"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_067",
            "pest_audit_trail_directharvestbox",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "HighOilGroundnut_FssaiHygieneLedger",
            190,
            3,
            1.45,
            88.3,
            "FssaiHygieneLedger_DirectHarvestBox_pest_audit_trail_Lot067"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_068",
            "water_potable_test_exportphytolane",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "LeafyGreens_FssaiHygieneLedger",
            253,
            4,
            1.6,
            83.8,
            "FssaiHygieneLedger_ExportPhytoLane_water_potable_test_Lot068"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_069",
            "handler_med_cert_foodbankrecovery",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "BasmatiPaddy_FssaiHygieneLedger",
            66,
            5,
            1.75,
            95.6,
            "FssaiHygieneLedger_FoodBankRecovery_handler_med_cert_Lot069"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_070",
            "crate_sanit_log_fpoaggregation",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "ExoticBerries_FssaiHygieneLedger",
            84,
            1,
            1.9,
            92.8,
            "FssaiHygieneLedger_FpoAggregation_crate_sanit_log_Lot070"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_071",
            "license_expiry_chk_packhouseline",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "TableGrapes_FssaiHygieneLedger",
            112,
            2,
            2.05,
            89.4,
            "FssaiHygieneLedger_PackhouseLine_license_expiry_chk_Lot071"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_072",
            "pest_audit_trail_reefertrunkline",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "HighOilGroundnut_FssaiHygieneLedger",
            155,
            3,
            1.0,
            92.8,
            "FssaiHygieneLedger_ReeferTrunkLine_pest_audit_trail_Lot072"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_073",
            "water_potable_test_hyperlocaldarkstore",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "LeafyGreens_FssaiHygieneLedger",
            208,
            4,
            1.15,
            88.3,
            "FssaiHygieneLedger_HyperlocalDarkStore_water_potable_test_Lot073"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_074",
            "handler_med_cert_horecakitchensupply",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "BasmatiPaddy_FssaiHygieneLedger",
            271,
            5,
            1.3,
            83.8,
            "FssaiHygieneLedger_HorecaKitchenSupply_handler_med_cert_Lot074"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_075",
            "crate_sanit_log_mandispotauction",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "ExoticBerries_FssaiHygieneLedger",
            84,
            1,
            1.45,
            95.6,
            "FssaiHygieneLedger_MandiSpotAuction_crate_sanit_log_Lot075"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_076",
            "license_expiry_chk_pulpprocessingdiv",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "TableGrapes_FssaiHygieneLedger",
            45,
            2,
            1.6,
            92.8,
            "FssaiHygieneLedger_PulpProcessingDiv_license_expiry_chk_Lot076"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_077",
            "pest_audit_trail_villagecollection",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "HighOilGroundnut_FssaiHygieneLedger",
            73,
            3,
            1.75,
            89.4,
            "FssaiHygieneLedger_VillageCollection_pest_audit_trail_Lot077"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_078",
            "water_potable_test_hydrocoolingbay",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "LeafyGreens_FssaiHygieneLedger",
            116,
            4,
            1.9,
            92.8,
            "FssaiHygieneLedger_HydroCoolingBay_water_potable_test_Lot078"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_079",
            "handler_med_cert_controlledatmos",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "BasmatiPaddy_FssaiHygieneLedger",
            169,
            5,
            2.05,
            88.3,
            "FssaiHygieneLedger_ControlledAtmos_handler_med_cert_Lot079"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_080",
            "crate_sanit_log_citycrossdock",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "ExoticBerries_FssaiHygieneLedger",
            232,
            1,
            1.0,
            83.8,
            "FssaiHygieneLedger_CityCrossDock_crate_sanit_log_Lot080"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_081",
            "license_expiry_chk_kiranamorningdrop",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "TableGrapes_FssaiHygieneLedger",
            45,
            2,
            1.15,
            95.6,
            "FssaiHygieneLedger_KiranaMorningDrop_license_expiry_chk_Lot081"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_082",
            "pest_audit_trail_directharvestbox",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "HighOilGroundnut_FssaiHygieneLedger",
            63,
            3,
            1.3,
            92.8,
            "FssaiHygieneLedger_DirectHarvestBox_pest_audit_trail_Lot082"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_083",
            "water_potable_test_exportphytolane",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "LeafyGreens_FssaiHygieneLedger",
            91,
            4,
            1.45,
            89.4,
            "FssaiHygieneLedger_ExportPhytoLane_water_potable_test_Lot083"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_084",
            "handler_med_cert_foodbankrecovery",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "BasmatiPaddy_FssaiHygieneLedger",
            134,
            5,
            1.6,
            92.8,
            "FssaiHygieneLedger_FoodBankRecovery_handler_med_cert_Lot084"
        ));
        return rows;
    }

    private static List<FssaiHygieneLedgerControlSpec> loadSettlementStageSpecs() {
        List<FssaiHygieneLedgerControlSpec> rows = new ArrayList<>(22);
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_085",
            "crate_sanit_log_directharvestbox",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            247,
            1,
            1.75,
            85.0,
            "FssaiHygieneLedger_DirectHarvestBox_crate_sanit_log_Lot085"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_086",
            "license_expiry_chk_exportphytolane",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            60,
            2,
            1.9,
            96.8,
            "FssaiHygieneLedger_ExportPhytoLane_license_expiry_chk_Lot086"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_087",
            "pest_audit_trail_foodbankrecovery",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            78,
            3,
            2.05,
            94.0,
            "FssaiHygieneLedger_FoodBankRecovery_pest_audit_trail_Lot087"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_088",
            "water_potable_test_fpoaggregation",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            106,
            4,
            1.0,
            90.6,
            "FssaiHygieneLedger_FpoAggregation_water_potable_test_Lot088"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_089",
            "handler_med_cert_packhouseline",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            149,
            5,
            1.15,
            86.8,
            "FssaiHygieneLedger_PackhouseLine_handler_med_cert_Lot089"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_090",
            "crate_sanit_log_reefertrunkline",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            202,
            1,
            1.3,
            89.5,
            "FssaiHygieneLedger_ReeferTrunkLine_crate_sanit_log_Lot090"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_091",
            "license_expiry_chk_hyperlocaldarkstore",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            265,
            2,
            1.45,
            85.0,
            "FssaiHygieneLedger_HyperlocalDarkStore_license_expiry_chk_Lot091"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_092",
            "pest_audit_trail_horecakitchensupply",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            78,
            3,
            1.6,
            96.8,
            "FssaiHygieneLedger_HorecaKitchenSupply_pest_audit_trail_Lot092"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_093",
            "water_potable_test_mandispotauction",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            96,
            4,
            1.75,
            94.0,
            "FssaiHygieneLedger_MandiSpotAuction_water_potable_test_Lot093"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_094",
            "handler_med_cert_pulpprocessingdiv",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            124,
            5,
            1.9,
            90.6,
            "FssaiHygieneLedger_PulpProcessingDiv_handler_med_cert_Lot094"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_095",
            "crate_sanit_log_villagecollection",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            110,
            1,
            2.05,
            86.8,
            "FssaiHygieneLedger_VillageCollection_crate_sanit_log_Lot095"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_096",
            "license_expiry_chk_hydrocoolingbay",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            163,
            2,
            1.0,
            89.5,
            "FssaiHygieneLedger_HydroCoolingBay_license_expiry_chk_Lot096"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_097",
            "pest_audit_trail_controlledatmos",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            226,
            3,
            1.15,
            85.0,
            "FssaiHygieneLedger_ControlledAtmos_pest_audit_trail_Lot097"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_098",
            "water_potable_test_citycrossdock",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            39,
            4,
            1.3,
            96.8,
            "FssaiHygieneLedger_CityCrossDock_water_potable_test_Lot098"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_099",
            "handler_med_cert_kiranamorningdrop",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            57,
            5,
            1.45,
            94.0,
            "FssaiHygieneLedger_KiranaMorningDrop_handler_med_cert_Lot099"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_100",
            "crate_sanit_log_directharvestbox",
            "UPI_T1_SETTLE_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            85,
            1,
            1.6,
            90.6,
            "FssaiHygieneLedger_DirectHarvestBox_crate_sanit_log_Lot100"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_license_expiry_chk_101",
            "license_expiry_chk_exportphytolane",
            "IOT_LORA_POLL_FSSAIHYGIENELEDGER",
            "SpiceCardamom_FssaiHygieneLedger",
            128,
            2,
            1.75,
            86.8,
            "FssaiHygieneLedger_ExportPhytoLane_license_expiry_chk_Lot101"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_pest_audit_trail_102",
            "pest_audit_trail_foodbankrecovery",
            "VRP_MILK_RUN_FSSAIHYGIENELEDGER",
            "CitrusOrchards_FssaiHygieneLedger",
            181,
            3,
            1.9,
            89.5,
            "FssaiHygieneLedger_FoodBankRecovery_pest_audit_trail_Lot102"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_water_potable_test_103",
            "water_potable_test_fpoaggregation",
            "COA_MRL_ASSAY_FSSAIHYGIENELEDGER",
            "A2DairyColdChain_FssaiHygieneLedger",
            244,
            4,
            2.05,
            85.0,
            "FssaiHygieneLedger_FpoAggregation_water_potable_test_Lot103"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_handler_med_cert_104",
            "handler_med_cert_packhouseline",
            "COLD_CHAIN_2_4C_FSSAIHYGIENELEDGER",
            "SolanaceousVeg_FssaiHygieneLedger",
            57,
            5,
            1.0,
            96.8,
            "FssaiHygieneLedger_PackhouseLine_handler_med_cert_Lot104"
        ));
        rows.add(new FssaiHygieneLedgerControlSpec(
            "ac_fssai_hygiene_ledger_crate_sanit_log_105",
            "crate_sanit_log_reefertrunkline",
            "FEFO_LOT_LOCK_FSSAIHYGIENELEDGER",
            "DurumWheat_FssaiHygieneLedger",
            75,
            1,
            1.15,
            94.0,
            "FssaiHygieneLedger_ReeferTrunkLine_crate_sanit_log_Lot105"
        ));
        return rows;
    }

    public double computeFssaiHygieneLedgerLicenseExpiryChkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FssaiHygieneLedger.license_expiry_chk");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFssaiHygieneLedgerPestAuditTrailYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FssaiHygieneLedger.pest_audit_trail");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFssaiHygieneLedgerWaterPotableTestYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FssaiHygieneLedger.water_potable_test");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFssaiHygieneLedgerHandlerMedCertYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FssaiHygieneLedger.handler_med_cert");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeFssaiHygieneLedgerCrateSanitLogYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for FssaiHygieneLedger.crate_sanit_log");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
