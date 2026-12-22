package com.agriconnect.supplychain.growersettlement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InstantUpiDisburseChainEngine {

    public record InstantUpiDisburseControlSpec(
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

    public record InstantUpiDisburseComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<InstantUpiDisburseControlSpec> exceptionsFound
    ) {}

    private final Map<String, InstantUpiDisburseControlSpec> specLedger = new LinkedHashMap<>();

    public InstantUpiDisburseChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<InstantUpiDisburseControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public InstantUpiDisburseComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<InstantUpiDisburseControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new InstantUpiDisburseComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<InstantUpiDisburseControlSpec> loadHarvestStageSpecs() {
        List<InstantUpiDisburseControlSpec> rows = new ArrayList<>(22);
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_001",
            "npci_imps_rail_fpoaggregation",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            48,
            2,
            1.15,
            96.4,
            "InstantUpiDisburse_FpoAggregation_npci_imps_rail_Lot001"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_002",
            "idempotent_utr_key_packhouseline",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            76,
            3,
            1.3,
            93.0,
            "InstantUpiDisburse_PackhouseLine_idempotent_utr_key_Lot002"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_003",
            "weighbridge_sign_reefertrunkline",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            119,
            4,
            1.45,
            89.2,
            "InstantUpiDisburse_ReeferTrunkLine_weighbridge_sign_Lot003"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_004",
            "retry_bank_timeout_hyperlocaldarkstore",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            172,
            5,
            1.6,
            84.7,
            "InstantUpiDisburse_HyperlocalDarkStore_retry_bank_timeout_Lot004"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_005",
            "t_plus_1_sla_horecakitchensupply",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            235,
            1,
            1.75,
            80.2,
            "InstantUpiDisburse_HorecaKitchenSupply_t_plus_1_sla_Lot005"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_006",
            "npci_imps_rail_mandispotauction",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            48,
            2,
            1.9,
            97.0,
            "InstantUpiDisburse_MandiSpotAuction_npci_imps_rail_Lot006"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_007",
            "idempotent_utr_key_pulpprocessingdiv",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            66,
            3,
            2.05,
            96.4,
            "InstantUpiDisburse_PulpProcessingDiv_idempotent_utr_key_Lot007"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_008",
            "weighbridge_sign_villagecollection",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            94,
            4,
            1.0,
            93.0,
            "InstantUpiDisburse_VillageCollection_weighbridge_sign_Lot008"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_009",
            "retry_bank_timeout_hydrocoolingbay",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            137,
            5,
            1.15,
            89.2,
            "InstantUpiDisburse_HydroCoolingBay_retry_bank_timeout_Lot009"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_010",
            "t_plus_1_sla_controlledatmos",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            190,
            1,
            1.3,
            84.7,
            "InstantUpiDisburse_ControlledAtmos_t_plus_1_sla_Lot010"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_011",
            "npci_imps_rail_citycrossdock",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            253,
            2,
            1.45,
            80.2,
            "InstantUpiDisburse_CityCrossDock_npci_imps_rail_Lot011"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_012",
            "idempotent_utr_key_kiranamorningdrop",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            66,
            3,
            1.6,
            97.0,
            "InstantUpiDisburse_KiranaMorningDrop_idempotent_utr_key_Lot012"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_013",
            "weighbridge_sign_directharvestbox",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            84,
            4,
            1.75,
            96.4,
            "InstantUpiDisburse_DirectHarvestBox_weighbridge_sign_Lot013"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_014",
            "retry_bank_timeout_exportphytolane",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            112,
            5,
            1.9,
            93.0,
            "InstantUpiDisburse_ExportPhytoLane_retry_bank_timeout_Lot014"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_015",
            "t_plus_1_sla_foodbankrecovery",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            155,
            1,
            2.05,
            89.2,
            "InstantUpiDisburse_FoodBankRecovery_t_plus_1_sla_Lot015"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_016",
            "npci_imps_rail_fpoaggregation",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            208,
            2,
            1.0,
            84.7,
            "InstantUpiDisburse_FpoAggregation_npci_imps_rail_Lot016"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_017",
            "idempotent_utr_key_packhouseline",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            271,
            3,
            1.15,
            80.2,
            "InstantUpiDisburse_PackhouseLine_idempotent_utr_key_Lot017"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_018",
            "weighbridge_sign_reefertrunkline",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            84,
            4,
            1.3,
            97.0,
            "InstantUpiDisburse_ReeferTrunkLine_weighbridge_sign_Lot018"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_019",
            "retry_bank_timeout_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            45,
            5,
            1.45,
            96.4,
            "InstantUpiDisburse_HyperlocalDarkStore_retry_bank_timeout_Lot019"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_020",
            "t_plus_1_sla_horecakitchensupply",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            73,
            1,
            1.6,
            93.0,
            "InstantUpiDisburse_HorecaKitchenSupply_t_plus_1_sla_Lot020"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_021",
            "npci_imps_rail_mandispotauction",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            116,
            2,
            1.75,
            89.2,
            "InstantUpiDisburse_MandiSpotAuction_npci_imps_rail_Lot021"
        ));
        return rows;
    }

    private static List<InstantUpiDisburseControlSpec> loadSortingStageSpecs() {
        List<InstantUpiDisburseControlSpec> rows = new ArrayList<>(22);
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_022",
            "idempotent_utr_key_hyperlocaldarkstore",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "TableGrapes_InstantUpiDisburse",
            229,
            3,
            1.9,
            81.4,
            "InstantUpiDisburse_HyperlocalDarkStore_idempotent_utr_key_Lot022"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_023",
            "weighbridge_sign_horecakitchensupply",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "HighOilGroundnut_InstantUpiDisburse",
            42,
            4,
            2.05,
            93.2,
            "InstantUpiDisburse_HorecaKitchenSupply_weighbridge_sign_Lot023"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_024",
            "retry_bank_timeout_mandispotauction",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "LeafyGreens_InstantUpiDisburse",
            60,
            5,
            1.0,
            97.0,
            "InstantUpiDisburse_MandiSpotAuction_retry_bank_timeout_Lot024"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_025",
            "t_plus_1_sla_pulpprocessingdiv",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "BasmatiPaddy_InstantUpiDisburse",
            88,
            1,
            1.15,
            94.2,
            "InstantUpiDisburse_PulpProcessingDiv_t_plus_1_sla_Lot025"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_026",
            "npci_imps_rail_villagecollection",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "ExoticBerries_InstantUpiDisburse",
            131,
            2,
            1.3,
            90.4,
            "InstantUpiDisburse_VillageCollection_npci_imps_rail_Lot026"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_027",
            "idempotent_utr_key_hydrocoolingbay",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "TableGrapes_InstantUpiDisburse",
            184,
            3,
            1.45,
            85.9,
            "InstantUpiDisburse_HydroCoolingBay_idempotent_utr_key_Lot027"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_028",
            "weighbridge_sign_controlledatmos",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "HighOilGroundnut_InstantUpiDisburse",
            247,
            4,
            1.6,
            81.4,
            "InstantUpiDisburse_ControlledAtmos_weighbridge_sign_Lot028"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_029",
            "retry_bank_timeout_citycrossdock",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "LeafyGreens_InstantUpiDisburse",
            60,
            5,
            1.75,
            93.2,
            "InstantUpiDisburse_CityCrossDock_retry_bank_timeout_Lot029"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_030",
            "t_plus_1_sla_kiranamorningdrop",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "BasmatiPaddy_InstantUpiDisburse",
            78,
            1,
            1.9,
            97.0,
            "InstantUpiDisburse_KiranaMorningDrop_t_plus_1_sla_Lot030"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_031",
            "npci_imps_rail_directharvestbox",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "ExoticBerries_InstantUpiDisburse",
            106,
            2,
            2.05,
            94.2,
            "InstantUpiDisburse_DirectHarvestBox_npci_imps_rail_Lot031"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_032",
            "idempotent_utr_key_exportphytolane",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "TableGrapes_InstantUpiDisburse",
            149,
            3,
            1.0,
            90.4,
            "InstantUpiDisburse_ExportPhytoLane_idempotent_utr_key_Lot032"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_033",
            "weighbridge_sign_foodbankrecovery",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "HighOilGroundnut_InstantUpiDisburse",
            202,
            4,
            1.15,
            85.9,
            "InstantUpiDisburse_FoodBankRecovery_weighbridge_sign_Lot033"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_034",
            "retry_bank_timeout_fpoaggregation",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "LeafyGreens_InstantUpiDisburse",
            265,
            5,
            1.3,
            81.4,
            "InstantUpiDisburse_FpoAggregation_retry_bank_timeout_Lot034"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_035",
            "t_plus_1_sla_packhouseline",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "BasmatiPaddy_InstantUpiDisburse",
            78,
            1,
            1.45,
            93.2,
            "InstantUpiDisburse_PackhouseLine_t_plus_1_sla_Lot035"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_036",
            "npci_imps_rail_reefertrunkline",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "ExoticBerries_InstantUpiDisburse",
            96,
            2,
            1.6,
            97.0,
            "InstantUpiDisburse_ReeferTrunkLine_npci_imps_rail_Lot036"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_037",
            "idempotent_utr_key_hyperlocaldarkstore",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "TableGrapes_InstantUpiDisburse",
            124,
            3,
            1.75,
            94.2,
            "InstantUpiDisburse_HyperlocalDarkStore_idempotent_utr_key_Lot037"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_038",
            "weighbridge_sign_horecakitchensupply",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "HighOilGroundnut_InstantUpiDisburse",
            110,
            4,
            1.9,
            90.4,
            "InstantUpiDisburse_HorecaKitchenSupply_weighbridge_sign_Lot038"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_039",
            "retry_bank_timeout_mandispotauction",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "LeafyGreens_InstantUpiDisburse",
            163,
            5,
            2.05,
            85.9,
            "InstantUpiDisburse_MandiSpotAuction_retry_bank_timeout_Lot039"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_040",
            "t_plus_1_sla_pulpprocessingdiv",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "BasmatiPaddy_InstantUpiDisburse",
            226,
            1,
            1.0,
            81.4,
            "InstantUpiDisburse_PulpProcessingDiv_t_plus_1_sla_Lot040"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_041",
            "npci_imps_rail_villagecollection",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "ExoticBerries_InstantUpiDisburse",
            39,
            2,
            1.15,
            93.2,
            "InstantUpiDisburse_VillageCollection_npci_imps_rail_Lot041"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_042",
            "idempotent_utr_key_hydrocoolingbay",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "TableGrapes_InstantUpiDisburse",
            57,
            3,
            1.3,
            97.0,
            "InstantUpiDisburse_HydroCoolingBay_idempotent_utr_key_Lot042"
        ));
        return rows;
    }

    private static List<InstantUpiDisburseControlSpec> loadColdTransitStageSpecs() {
        List<InstantUpiDisburseControlSpec> rows = new ArrayList<>(22);
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_043",
            "weighbridge_sign_pulpprocessingdiv",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            125,
            4,
            1.45,
            91.6,
            "InstantUpiDisburse_PulpProcessingDiv_weighbridge_sign_Lot043"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_044",
            "retry_bank_timeout_villagecollection",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            178,
            5,
            1.6,
            87.1,
            "InstantUpiDisburse_VillageCollection_retry_bank_timeout_Lot044"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_045",
            "t_plus_1_sla_hydrocoolingbay",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            241,
            1,
            1.75,
            82.6,
            "InstantUpiDisburse_HydroCoolingBay_t_plus_1_sla_Lot045"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_046",
            "npci_imps_rail_controlledatmos",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            54,
            2,
            1.9,
            94.4,
            "InstantUpiDisburse_ControlledAtmos_npci_imps_rail_Lot046"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_047",
            "idempotent_utr_key_citycrossdock",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            72,
            3,
            2.05,
            91.6,
            "InstantUpiDisburse_CityCrossDock_idempotent_utr_key_Lot047"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_048",
            "weighbridge_sign_kiranamorningdrop",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            100,
            4,
            1.0,
            95.4,
            "InstantUpiDisburse_KiranaMorningDrop_weighbridge_sign_Lot048"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_049",
            "retry_bank_timeout_directharvestbox",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            143,
            5,
            1.15,
            91.6,
            "InstantUpiDisburse_DirectHarvestBox_retry_bank_timeout_Lot049"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_050",
            "t_plus_1_sla_exportphytolane",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            196,
            1,
            1.3,
            87.1,
            "InstantUpiDisburse_ExportPhytoLane_t_plus_1_sla_Lot050"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_051",
            "npci_imps_rail_foodbankrecovery",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            259,
            2,
            1.45,
            82.6,
            "InstantUpiDisburse_FoodBankRecovery_npci_imps_rail_Lot051"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_052",
            "idempotent_utr_key_fpoaggregation",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            72,
            3,
            1.6,
            94.4,
            "InstantUpiDisburse_FpoAggregation_idempotent_utr_key_Lot052"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_053",
            "weighbridge_sign_packhouseline",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            90,
            4,
            1.75,
            91.6,
            "InstantUpiDisburse_PackhouseLine_weighbridge_sign_Lot053"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_054",
            "retry_bank_timeout_reefertrunkline",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            118,
            5,
            1.9,
            95.4,
            "InstantUpiDisburse_ReeferTrunkLine_retry_bank_timeout_Lot054"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_055",
            "t_plus_1_sla_hyperlocaldarkstore",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            161,
            1,
            2.05,
            91.6,
            "InstantUpiDisburse_HyperlocalDarkStore_t_plus_1_sla_Lot055"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_056",
            "npci_imps_rail_horecakitchensupply",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            214,
            2,
            1.0,
            87.1,
            "InstantUpiDisburse_HorecaKitchenSupply_npci_imps_rail_Lot056"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_057",
            "idempotent_utr_key_mandispotauction",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            220,
            3,
            1.15,
            82.6,
            "InstantUpiDisburse_MandiSpotAuction_idempotent_utr_key_Lot057"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_058",
            "weighbridge_sign_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            33,
            4,
            1.3,
            94.4,
            "InstantUpiDisburse_PulpProcessingDiv_weighbridge_sign_Lot058"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_059",
            "retry_bank_timeout_villagecollection",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            51,
            5,
            1.45,
            91.6,
            "InstantUpiDisburse_VillageCollection_retry_bank_timeout_Lot059"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_060",
            "t_plus_1_sla_hydrocoolingbay",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            79,
            1,
            1.6,
            95.4,
            "InstantUpiDisburse_HydroCoolingBay_t_plus_1_sla_Lot060"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_061",
            "npci_imps_rail_controlledatmos",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            122,
            2,
            1.75,
            91.6,
            "InstantUpiDisburse_ControlledAtmos_npci_imps_rail_Lot061"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_062",
            "idempotent_utr_key_citycrossdock",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            175,
            3,
            1.9,
            87.1,
            "InstantUpiDisburse_CityCrossDock_idempotent_utr_key_Lot062"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_063",
            "weighbridge_sign_kiranamorningdrop",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            238,
            4,
            2.05,
            82.6,
            "InstantUpiDisburse_KiranaMorningDrop_weighbridge_sign_Lot063"
        ));
        return rows;
    }

    private static List<InstantUpiDisburseControlSpec> loadDarkStoreStageSpecs() {
        List<InstantUpiDisburseControlSpec> rows = new ArrayList<>(22);
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_064",
            "retry_bank_timeout_controlledatmos",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "BasmatiPaddy_InstantUpiDisburse",
            66,
            5,
            1.0,
            92.8,
            "InstantUpiDisburse_ControlledAtmos_retry_bank_timeout_Lot064"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_065",
            "t_plus_1_sla_citycrossdock",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "ExoticBerries_InstantUpiDisburse",
            94,
            1,
            1.15,
            89.4,
            "InstantUpiDisburse_CityCrossDock_t_plus_1_sla_Lot065"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_066",
            "npci_imps_rail_kiranamorningdrop",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "TableGrapes_InstantUpiDisburse",
            137,
            2,
            1.3,
            92.8,
            "InstantUpiDisburse_KiranaMorningDrop_npci_imps_rail_Lot066"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_067",
            "idempotent_utr_key_directharvestbox",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "HighOilGroundnut_InstantUpiDisburse",
            190,
            3,
            1.45,
            88.3,
            "InstantUpiDisburse_DirectHarvestBox_idempotent_utr_key_Lot067"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_068",
            "weighbridge_sign_exportphytolane",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "LeafyGreens_InstantUpiDisburse",
            253,
            4,
            1.6,
            83.8,
            "InstantUpiDisburse_ExportPhytoLane_weighbridge_sign_Lot068"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_069",
            "retry_bank_timeout_foodbankrecovery",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "BasmatiPaddy_InstantUpiDisburse",
            66,
            5,
            1.75,
            95.6,
            "InstantUpiDisburse_FoodBankRecovery_retry_bank_timeout_Lot069"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_070",
            "t_plus_1_sla_fpoaggregation",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "ExoticBerries_InstantUpiDisburse",
            84,
            1,
            1.9,
            92.8,
            "InstantUpiDisburse_FpoAggregation_t_plus_1_sla_Lot070"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_071",
            "npci_imps_rail_packhouseline",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "TableGrapes_InstantUpiDisburse",
            112,
            2,
            2.05,
            89.4,
            "InstantUpiDisburse_PackhouseLine_npci_imps_rail_Lot071"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_072",
            "idempotent_utr_key_reefertrunkline",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "HighOilGroundnut_InstantUpiDisburse",
            155,
            3,
            1.0,
            92.8,
            "InstantUpiDisburse_ReeferTrunkLine_idempotent_utr_key_Lot072"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_073",
            "weighbridge_sign_hyperlocaldarkstore",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "LeafyGreens_InstantUpiDisburse",
            208,
            4,
            1.15,
            88.3,
            "InstantUpiDisburse_HyperlocalDarkStore_weighbridge_sign_Lot073"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_074",
            "retry_bank_timeout_horecakitchensupply",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "BasmatiPaddy_InstantUpiDisburse",
            271,
            5,
            1.3,
            83.8,
            "InstantUpiDisburse_HorecaKitchenSupply_retry_bank_timeout_Lot074"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_075",
            "t_plus_1_sla_mandispotauction",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "ExoticBerries_InstantUpiDisburse",
            84,
            1,
            1.45,
            95.6,
            "InstantUpiDisburse_MandiSpotAuction_t_plus_1_sla_Lot075"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_076",
            "npci_imps_rail_pulpprocessingdiv",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "TableGrapes_InstantUpiDisburse",
            45,
            2,
            1.6,
            92.8,
            "InstantUpiDisburse_PulpProcessingDiv_npci_imps_rail_Lot076"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_077",
            "idempotent_utr_key_villagecollection",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "HighOilGroundnut_InstantUpiDisburse",
            73,
            3,
            1.75,
            89.4,
            "InstantUpiDisburse_VillageCollection_idempotent_utr_key_Lot077"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_078",
            "weighbridge_sign_hydrocoolingbay",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "LeafyGreens_InstantUpiDisburse",
            116,
            4,
            1.9,
            92.8,
            "InstantUpiDisburse_HydroCoolingBay_weighbridge_sign_Lot078"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_079",
            "retry_bank_timeout_controlledatmos",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "BasmatiPaddy_InstantUpiDisburse",
            169,
            5,
            2.05,
            88.3,
            "InstantUpiDisburse_ControlledAtmos_retry_bank_timeout_Lot079"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_080",
            "t_plus_1_sla_citycrossdock",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "ExoticBerries_InstantUpiDisburse",
            232,
            1,
            1.0,
            83.8,
            "InstantUpiDisburse_CityCrossDock_t_plus_1_sla_Lot080"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_081",
            "npci_imps_rail_kiranamorningdrop",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "TableGrapes_InstantUpiDisburse",
            45,
            2,
            1.15,
            95.6,
            "InstantUpiDisburse_KiranaMorningDrop_npci_imps_rail_Lot081"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_082",
            "idempotent_utr_key_directharvestbox",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "HighOilGroundnut_InstantUpiDisburse",
            63,
            3,
            1.3,
            92.8,
            "InstantUpiDisburse_DirectHarvestBox_idempotent_utr_key_Lot082"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_083",
            "weighbridge_sign_exportphytolane",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "LeafyGreens_InstantUpiDisburse",
            91,
            4,
            1.45,
            89.4,
            "InstantUpiDisburse_ExportPhytoLane_weighbridge_sign_Lot083"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_084",
            "retry_bank_timeout_foodbankrecovery",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "BasmatiPaddy_InstantUpiDisburse",
            134,
            5,
            1.6,
            92.8,
            "InstantUpiDisburse_FoodBankRecovery_retry_bank_timeout_Lot084"
        ));
        return rows;
    }

    private static List<InstantUpiDisburseControlSpec> loadSettlementStageSpecs() {
        List<InstantUpiDisburseControlSpec> rows = new ArrayList<>(22);
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_085",
            "t_plus_1_sla_directharvestbox",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            247,
            1,
            1.75,
            85.0,
            "InstantUpiDisburse_DirectHarvestBox_t_plus_1_sla_Lot085"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_086",
            "npci_imps_rail_exportphytolane",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            60,
            2,
            1.9,
            96.8,
            "InstantUpiDisburse_ExportPhytoLane_npci_imps_rail_Lot086"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_087",
            "idempotent_utr_key_foodbankrecovery",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            78,
            3,
            2.05,
            94.0,
            "InstantUpiDisburse_FoodBankRecovery_idempotent_utr_key_Lot087"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_088",
            "weighbridge_sign_fpoaggregation",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            106,
            4,
            1.0,
            90.6,
            "InstantUpiDisburse_FpoAggregation_weighbridge_sign_Lot088"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_089",
            "retry_bank_timeout_packhouseline",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            149,
            5,
            1.15,
            86.8,
            "InstantUpiDisburse_PackhouseLine_retry_bank_timeout_Lot089"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_090",
            "t_plus_1_sla_reefertrunkline",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            202,
            1,
            1.3,
            89.5,
            "InstantUpiDisburse_ReeferTrunkLine_t_plus_1_sla_Lot090"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_091",
            "npci_imps_rail_hyperlocaldarkstore",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            265,
            2,
            1.45,
            85.0,
            "InstantUpiDisburse_HyperlocalDarkStore_npci_imps_rail_Lot091"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_092",
            "idempotent_utr_key_horecakitchensupply",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            78,
            3,
            1.6,
            96.8,
            "InstantUpiDisburse_HorecaKitchenSupply_idempotent_utr_key_Lot092"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_093",
            "weighbridge_sign_mandispotauction",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            96,
            4,
            1.75,
            94.0,
            "InstantUpiDisburse_MandiSpotAuction_weighbridge_sign_Lot093"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_094",
            "retry_bank_timeout_pulpprocessingdiv",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            124,
            5,
            1.9,
            90.6,
            "InstantUpiDisburse_PulpProcessingDiv_retry_bank_timeout_Lot094"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_095",
            "t_plus_1_sla_villagecollection",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            110,
            1,
            2.05,
            86.8,
            "InstantUpiDisburse_VillageCollection_t_plus_1_sla_Lot095"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_096",
            "npci_imps_rail_hydrocoolingbay",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            163,
            2,
            1.0,
            89.5,
            "InstantUpiDisburse_HydroCoolingBay_npci_imps_rail_Lot096"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_097",
            "idempotent_utr_key_controlledatmos",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            226,
            3,
            1.15,
            85.0,
            "InstantUpiDisburse_ControlledAtmos_idempotent_utr_key_Lot097"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_098",
            "weighbridge_sign_citycrossdock",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            39,
            4,
            1.3,
            96.8,
            "InstantUpiDisburse_CityCrossDock_weighbridge_sign_Lot098"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_099",
            "retry_bank_timeout_kiranamorningdrop",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            57,
            5,
            1.45,
            94.0,
            "InstantUpiDisburse_KiranaMorningDrop_retry_bank_timeout_Lot099"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_100",
            "t_plus_1_sla_directharvestbox",
            "UPI_T1_SETTLE_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            85,
            1,
            1.6,
            90.6,
            "InstantUpiDisburse_DirectHarvestBox_t_plus_1_sla_Lot100"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_npci_imps_rail_101",
            "npci_imps_rail_exportphytolane",
            "IOT_LORA_POLL_INSTANTUPIDISBURSE",
            "SpiceCardamom_InstantUpiDisburse",
            128,
            2,
            1.75,
            86.8,
            "InstantUpiDisburse_ExportPhytoLane_npci_imps_rail_Lot101"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_idempotent_utr_key_102",
            "idempotent_utr_key_foodbankrecovery",
            "VRP_MILK_RUN_INSTANTUPIDISBURSE",
            "CitrusOrchards_InstantUpiDisburse",
            181,
            3,
            1.9,
            89.5,
            "InstantUpiDisburse_FoodBankRecovery_idempotent_utr_key_Lot102"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_weighbridge_sign_103",
            "weighbridge_sign_fpoaggregation",
            "COA_MRL_ASSAY_INSTANTUPIDISBURSE",
            "A2DairyColdChain_InstantUpiDisburse",
            244,
            4,
            2.05,
            85.0,
            "InstantUpiDisburse_FpoAggregation_weighbridge_sign_Lot103"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_retry_bank_timeout_104",
            "retry_bank_timeout_packhouseline",
            "COLD_CHAIN_2_4C_INSTANTUPIDISBURSE",
            "SolanaceousVeg_InstantUpiDisburse",
            57,
            5,
            1.0,
            96.8,
            "InstantUpiDisburse_PackhouseLine_retry_bank_timeout_Lot104"
        ));
        rows.add(new InstantUpiDisburseControlSpec(
            "ac_instant_upi_disburse_t_plus_1_sla_105",
            "t_plus_1_sla_reefertrunkline",
            "FEFO_LOT_LOCK_INSTANTUPIDISBURSE",
            "DurumWheat_InstantUpiDisburse",
            75,
            1,
            1.15,
            94.0,
            "InstantUpiDisburse_ReeferTrunkLine_t_plus_1_sla_Lot105"
        ));
        return rows;
    }

    public double computeInstantUpiDisburseNpciImpsRailYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InstantUpiDisburse.npci_imps_rail");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInstantUpiDisburseIdempotentUtrKeyYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InstantUpiDisburse.idempotent_utr_key");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInstantUpiDisburseWeighbridgeSignYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InstantUpiDisburse.weighbridge_sign");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInstantUpiDisburseRetryBankTimeoutYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InstantUpiDisburse.retry_bank_timeout");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeInstantUpiDisburseTPlus1SlaYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for InstantUpiDisburse.t_plus_1_sla");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
