package com.agriconnect.supplychain.producerregistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class KisanKycVerifierChainEngine {

    public record KisanKycVerifierControlSpec(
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

    public record KisanKycVerifierComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<KisanKycVerifierControlSpec> exceptionsFound
    ) {}

    private final Map<String, KisanKycVerifierControlSpec> specLedger = new LinkedHashMap<>();

    public KisanKycVerifierChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<KisanKycVerifierControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public KisanKycVerifierComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<KisanKycVerifierControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new KisanKycVerifierComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<KisanKycVerifierControlSpec> loadHarvestStageSpecs() {
        List<KisanKycVerifierControlSpec> rows = new ArrayList<>(22);
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_001",
            "aadhaar_ekyc_token_fpoaggregation",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            48,
            2,
            1.15,
            96.4,
            "KisanKycVerifier_FpoAggregation_aadhaar_ekyc_token_Lot001"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_002",
            "bank_penny_drop_packhouseline",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            76,
            3,
            1.3,
            93.0,
            "KisanKycVerifier_PackhouseLine_bank_penny_drop_Lot002"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_003",
            "pmkisan_registry_reefertrunkline",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            119,
            4,
            1.45,
            89.2,
            "KisanKycVerifier_ReeferTrunkLine_pmkisan_registry_Lot003"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_004",
            "fpo_member_bind_hyperlocaldarkstore",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            172,
            5,
            1.6,
            84.7,
            "KisanKycVerifier_HyperlocalDarkStore_fpo_member_bind_Lot004"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_005",
            "fraud_dup_check_horecakitchensupply",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            235,
            1,
            1.75,
            80.2,
            "KisanKycVerifier_HorecaKitchenSupply_fraud_dup_check_Lot005"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_006",
            "aadhaar_ekyc_token_mandispotauction",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            48,
            2,
            1.9,
            97.0,
            "KisanKycVerifier_MandiSpotAuction_aadhaar_ekyc_token_Lot006"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_007",
            "bank_penny_drop_pulpprocessingdiv",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            66,
            3,
            2.05,
            96.4,
            "KisanKycVerifier_PulpProcessingDiv_bank_penny_drop_Lot007"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_008",
            "pmkisan_registry_villagecollection",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            94,
            4,
            1.0,
            93.0,
            "KisanKycVerifier_VillageCollection_pmkisan_registry_Lot008"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_009",
            "fpo_member_bind_hydrocoolingbay",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            137,
            5,
            1.15,
            89.2,
            "KisanKycVerifier_HydroCoolingBay_fpo_member_bind_Lot009"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_010",
            "fraud_dup_check_controlledatmos",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            190,
            1,
            1.3,
            84.7,
            "KisanKycVerifier_ControlledAtmos_fraud_dup_check_Lot010"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_011",
            "aadhaar_ekyc_token_citycrossdock",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            253,
            2,
            1.45,
            80.2,
            "KisanKycVerifier_CityCrossDock_aadhaar_ekyc_token_Lot011"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_012",
            "bank_penny_drop_kiranamorningdrop",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            66,
            3,
            1.6,
            97.0,
            "KisanKycVerifier_KiranaMorningDrop_bank_penny_drop_Lot012"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_013",
            "pmkisan_registry_directharvestbox",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            84,
            4,
            1.75,
            96.4,
            "KisanKycVerifier_DirectHarvestBox_pmkisan_registry_Lot013"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_014",
            "fpo_member_bind_exportphytolane",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            112,
            5,
            1.9,
            93.0,
            "KisanKycVerifier_ExportPhytoLane_fpo_member_bind_Lot014"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_015",
            "fraud_dup_check_foodbankrecovery",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            155,
            1,
            2.05,
            89.2,
            "KisanKycVerifier_FoodBankRecovery_fraud_dup_check_Lot015"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_016",
            "aadhaar_ekyc_token_fpoaggregation",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            208,
            2,
            1.0,
            84.7,
            "KisanKycVerifier_FpoAggregation_aadhaar_ekyc_token_Lot016"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_017",
            "bank_penny_drop_packhouseline",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            271,
            3,
            1.15,
            80.2,
            "KisanKycVerifier_PackhouseLine_bank_penny_drop_Lot017"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_018",
            "pmkisan_registry_reefertrunkline",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            84,
            4,
            1.3,
            97.0,
            "KisanKycVerifier_ReeferTrunkLine_pmkisan_registry_Lot018"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_019",
            "fpo_member_bind_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            45,
            5,
            1.45,
            96.4,
            "KisanKycVerifier_HyperlocalDarkStore_fpo_member_bind_Lot019"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_020",
            "fraud_dup_check_horecakitchensupply",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            73,
            1,
            1.6,
            93.0,
            "KisanKycVerifier_HorecaKitchenSupply_fraud_dup_check_Lot020"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_021",
            "aadhaar_ekyc_token_mandispotauction",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            116,
            2,
            1.75,
            89.2,
            "KisanKycVerifier_MandiSpotAuction_aadhaar_ekyc_token_Lot021"
        ));
        return rows;
    }

    private static List<KisanKycVerifierControlSpec> loadSortingStageSpecs() {
        List<KisanKycVerifierControlSpec> rows = new ArrayList<>(22);
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_022",
            "bank_penny_drop_hyperlocaldarkstore",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "TableGrapes_KisanKycVerifier",
            229,
            3,
            1.9,
            81.4,
            "KisanKycVerifier_HyperlocalDarkStore_bank_penny_drop_Lot022"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_023",
            "pmkisan_registry_horecakitchensupply",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "HighOilGroundnut_KisanKycVerifier",
            42,
            4,
            2.05,
            93.2,
            "KisanKycVerifier_HorecaKitchenSupply_pmkisan_registry_Lot023"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_024",
            "fpo_member_bind_mandispotauction",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "LeafyGreens_KisanKycVerifier",
            60,
            5,
            1.0,
            97.0,
            "KisanKycVerifier_MandiSpotAuction_fpo_member_bind_Lot024"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_025",
            "fraud_dup_check_pulpprocessingdiv",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "BasmatiPaddy_KisanKycVerifier",
            88,
            1,
            1.15,
            94.2,
            "KisanKycVerifier_PulpProcessingDiv_fraud_dup_check_Lot025"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_026",
            "aadhaar_ekyc_token_villagecollection",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "ExoticBerries_KisanKycVerifier",
            131,
            2,
            1.3,
            90.4,
            "KisanKycVerifier_VillageCollection_aadhaar_ekyc_token_Lot026"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_027",
            "bank_penny_drop_hydrocoolingbay",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "TableGrapes_KisanKycVerifier",
            184,
            3,
            1.45,
            85.9,
            "KisanKycVerifier_HydroCoolingBay_bank_penny_drop_Lot027"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_028",
            "pmkisan_registry_controlledatmos",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "HighOilGroundnut_KisanKycVerifier",
            247,
            4,
            1.6,
            81.4,
            "KisanKycVerifier_ControlledAtmos_pmkisan_registry_Lot028"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_029",
            "fpo_member_bind_citycrossdock",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "LeafyGreens_KisanKycVerifier",
            60,
            5,
            1.75,
            93.2,
            "KisanKycVerifier_CityCrossDock_fpo_member_bind_Lot029"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_030",
            "fraud_dup_check_kiranamorningdrop",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "BasmatiPaddy_KisanKycVerifier",
            78,
            1,
            1.9,
            97.0,
            "KisanKycVerifier_KiranaMorningDrop_fraud_dup_check_Lot030"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_031",
            "aadhaar_ekyc_token_directharvestbox",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "ExoticBerries_KisanKycVerifier",
            106,
            2,
            2.05,
            94.2,
            "KisanKycVerifier_DirectHarvestBox_aadhaar_ekyc_token_Lot031"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_032",
            "bank_penny_drop_exportphytolane",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "TableGrapes_KisanKycVerifier",
            149,
            3,
            1.0,
            90.4,
            "KisanKycVerifier_ExportPhytoLane_bank_penny_drop_Lot032"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_033",
            "pmkisan_registry_foodbankrecovery",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "HighOilGroundnut_KisanKycVerifier",
            202,
            4,
            1.15,
            85.9,
            "KisanKycVerifier_FoodBankRecovery_pmkisan_registry_Lot033"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_034",
            "fpo_member_bind_fpoaggregation",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "LeafyGreens_KisanKycVerifier",
            265,
            5,
            1.3,
            81.4,
            "KisanKycVerifier_FpoAggregation_fpo_member_bind_Lot034"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_035",
            "fraud_dup_check_packhouseline",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "BasmatiPaddy_KisanKycVerifier",
            78,
            1,
            1.45,
            93.2,
            "KisanKycVerifier_PackhouseLine_fraud_dup_check_Lot035"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_036",
            "aadhaar_ekyc_token_reefertrunkline",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "ExoticBerries_KisanKycVerifier",
            96,
            2,
            1.6,
            97.0,
            "KisanKycVerifier_ReeferTrunkLine_aadhaar_ekyc_token_Lot036"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_037",
            "bank_penny_drop_hyperlocaldarkstore",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "TableGrapes_KisanKycVerifier",
            124,
            3,
            1.75,
            94.2,
            "KisanKycVerifier_HyperlocalDarkStore_bank_penny_drop_Lot037"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_038",
            "pmkisan_registry_horecakitchensupply",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "HighOilGroundnut_KisanKycVerifier",
            110,
            4,
            1.9,
            90.4,
            "KisanKycVerifier_HorecaKitchenSupply_pmkisan_registry_Lot038"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_039",
            "fpo_member_bind_mandispotauction",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "LeafyGreens_KisanKycVerifier",
            163,
            5,
            2.05,
            85.9,
            "KisanKycVerifier_MandiSpotAuction_fpo_member_bind_Lot039"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_040",
            "fraud_dup_check_pulpprocessingdiv",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "BasmatiPaddy_KisanKycVerifier",
            226,
            1,
            1.0,
            81.4,
            "KisanKycVerifier_PulpProcessingDiv_fraud_dup_check_Lot040"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_041",
            "aadhaar_ekyc_token_villagecollection",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "ExoticBerries_KisanKycVerifier",
            39,
            2,
            1.15,
            93.2,
            "KisanKycVerifier_VillageCollection_aadhaar_ekyc_token_Lot041"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_042",
            "bank_penny_drop_hydrocoolingbay",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "TableGrapes_KisanKycVerifier",
            57,
            3,
            1.3,
            97.0,
            "KisanKycVerifier_HydroCoolingBay_bank_penny_drop_Lot042"
        ));
        return rows;
    }

    private static List<KisanKycVerifierControlSpec> loadColdTransitStageSpecs() {
        List<KisanKycVerifierControlSpec> rows = new ArrayList<>(22);
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_043",
            "pmkisan_registry_pulpprocessingdiv",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            125,
            4,
            1.45,
            91.6,
            "KisanKycVerifier_PulpProcessingDiv_pmkisan_registry_Lot043"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_044",
            "fpo_member_bind_villagecollection",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            178,
            5,
            1.6,
            87.1,
            "KisanKycVerifier_VillageCollection_fpo_member_bind_Lot044"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_045",
            "fraud_dup_check_hydrocoolingbay",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            241,
            1,
            1.75,
            82.6,
            "KisanKycVerifier_HydroCoolingBay_fraud_dup_check_Lot045"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_046",
            "aadhaar_ekyc_token_controlledatmos",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            54,
            2,
            1.9,
            94.4,
            "KisanKycVerifier_ControlledAtmos_aadhaar_ekyc_token_Lot046"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_047",
            "bank_penny_drop_citycrossdock",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            72,
            3,
            2.05,
            91.6,
            "KisanKycVerifier_CityCrossDock_bank_penny_drop_Lot047"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_048",
            "pmkisan_registry_kiranamorningdrop",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            100,
            4,
            1.0,
            95.4,
            "KisanKycVerifier_KiranaMorningDrop_pmkisan_registry_Lot048"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_049",
            "fpo_member_bind_directharvestbox",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            143,
            5,
            1.15,
            91.6,
            "KisanKycVerifier_DirectHarvestBox_fpo_member_bind_Lot049"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_050",
            "fraud_dup_check_exportphytolane",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            196,
            1,
            1.3,
            87.1,
            "KisanKycVerifier_ExportPhytoLane_fraud_dup_check_Lot050"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_051",
            "aadhaar_ekyc_token_foodbankrecovery",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            259,
            2,
            1.45,
            82.6,
            "KisanKycVerifier_FoodBankRecovery_aadhaar_ekyc_token_Lot051"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_052",
            "bank_penny_drop_fpoaggregation",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            72,
            3,
            1.6,
            94.4,
            "KisanKycVerifier_FpoAggregation_bank_penny_drop_Lot052"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_053",
            "pmkisan_registry_packhouseline",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            90,
            4,
            1.75,
            91.6,
            "KisanKycVerifier_PackhouseLine_pmkisan_registry_Lot053"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_054",
            "fpo_member_bind_reefertrunkline",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            118,
            5,
            1.9,
            95.4,
            "KisanKycVerifier_ReeferTrunkLine_fpo_member_bind_Lot054"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_055",
            "fraud_dup_check_hyperlocaldarkstore",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            161,
            1,
            2.05,
            91.6,
            "KisanKycVerifier_HyperlocalDarkStore_fraud_dup_check_Lot055"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_056",
            "aadhaar_ekyc_token_horecakitchensupply",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            214,
            2,
            1.0,
            87.1,
            "KisanKycVerifier_HorecaKitchenSupply_aadhaar_ekyc_token_Lot056"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_057",
            "bank_penny_drop_mandispotauction",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            220,
            3,
            1.15,
            82.6,
            "KisanKycVerifier_MandiSpotAuction_bank_penny_drop_Lot057"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_058",
            "pmkisan_registry_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            33,
            4,
            1.3,
            94.4,
            "KisanKycVerifier_PulpProcessingDiv_pmkisan_registry_Lot058"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_059",
            "fpo_member_bind_villagecollection",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            51,
            5,
            1.45,
            91.6,
            "KisanKycVerifier_VillageCollection_fpo_member_bind_Lot059"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_060",
            "fraud_dup_check_hydrocoolingbay",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            79,
            1,
            1.6,
            95.4,
            "KisanKycVerifier_HydroCoolingBay_fraud_dup_check_Lot060"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_061",
            "aadhaar_ekyc_token_controlledatmos",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            122,
            2,
            1.75,
            91.6,
            "KisanKycVerifier_ControlledAtmos_aadhaar_ekyc_token_Lot061"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_062",
            "bank_penny_drop_citycrossdock",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            175,
            3,
            1.9,
            87.1,
            "KisanKycVerifier_CityCrossDock_bank_penny_drop_Lot062"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_063",
            "pmkisan_registry_kiranamorningdrop",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            238,
            4,
            2.05,
            82.6,
            "KisanKycVerifier_KiranaMorningDrop_pmkisan_registry_Lot063"
        ));
        return rows;
    }

    private static List<KisanKycVerifierControlSpec> loadDarkStoreStageSpecs() {
        List<KisanKycVerifierControlSpec> rows = new ArrayList<>(22);
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_064",
            "fpo_member_bind_controlledatmos",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "BasmatiPaddy_KisanKycVerifier",
            66,
            5,
            1.0,
            92.8,
            "KisanKycVerifier_ControlledAtmos_fpo_member_bind_Lot064"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_065",
            "fraud_dup_check_citycrossdock",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "ExoticBerries_KisanKycVerifier",
            94,
            1,
            1.15,
            89.4,
            "KisanKycVerifier_CityCrossDock_fraud_dup_check_Lot065"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_066",
            "aadhaar_ekyc_token_kiranamorningdrop",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "TableGrapes_KisanKycVerifier",
            137,
            2,
            1.3,
            92.8,
            "KisanKycVerifier_KiranaMorningDrop_aadhaar_ekyc_token_Lot066"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_067",
            "bank_penny_drop_directharvestbox",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "HighOilGroundnut_KisanKycVerifier",
            190,
            3,
            1.45,
            88.3,
            "KisanKycVerifier_DirectHarvestBox_bank_penny_drop_Lot067"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_068",
            "pmkisan_registry_exportphytolane",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "LeafyGreens_KisanKycVerifier",
            253,
            4,
            1.6,
            83.8,
            "KisanKycVerifier_ExportPhytoLane_pmkisan_registry_Lot068"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_069",
            "fpo_member_bind_foodbankrecovery",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "BasmatiPaddy_KisanKycVerifier",
            66,
            5,
            1.75,
            95.6,
            "KisanKycVerifier_FoodBankRecovery_fpo_member_bind_Lot069"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_070",
            "fraud_dup_check_fpoaggregation",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "ExoticBerries_KisanKycVerifier",
            84,
            1,
            1.9,
            92.8,
            "KisanKycVerifier_FpoAggregation_fraud_dup_check_Lot070"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_071",
            "aadhaar_ekyc_token_packhouseline",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "TableGrapes_KisanKycVerifier",
            112,
            2,
            2.05,
            89.4,
            "KisanKycVerifier_PackhouseLine_aadhaar_ekyc_token_Lot071"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_072",
            "bank_penny_drop_reefertrunkline",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "HighOilGroundnut_KisanKycVerifier",
            155,
            3,
            1.0,
            92.8,
            "KisanKycVerifier_ReeferTrunkLine_bank_penny_drop_Lot072"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_073",
            "pmkisan_registry_hyperlocaldarkstore",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "LeafyGreens_KisanKycVerifier",
            208,
            4,
            1.15,
            88.3,
            "KisanKycVerifier_HyperlocalDarkStore_pmkisan_registry_Lot073"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_074",
            "fpo_member_bind_horecakitchensupply",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "BasmatiPaddy_KisanKycVerifier",
            271,
            5,
            1.3,
            83.8,
            "KisanKycVerifier_HorecaKitchenSupply_fpo_member_bind_Lot074"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_075",
            "fraud_dup_check_mandispotauction",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "ExoticBerries_KisanKycVerifier",
            84,
            1,
            1.45,
            95.6,
            "KisanKycVerifier_MandiSpotAuction_fraud_dup_check_Lot075"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_076",
            "aadhaar_ekyc_token_pulpprocessingdiv",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "TableGrapes_KisanKycVerifier",
            45,
            2,
            1.6,
            92.8,
            "KisanKycVerifier_PulpProcessingDiv_aadhaar_ekyc_token_Lot076"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_077",
            "bank_penny_drop_villagecollection",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "HighOilGroundnut_KisanKycVerifier",
            73,
            3,
            1.75,
            89.4,
            "KisanKycVerifier_VillageCollection_bank_penny_drop_Lot077"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_078",
            "pmkisan_registry_hydrocoolingbay",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "LeafyGreens_KisanKycVerifier",
            116,
            4,
            1.9,
            92.8,
            "KisanKycVerifier_HydroCoolingBay_pmkisan_registry_Lot078"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_079",
            "fpo_member_bind_controlledatmos",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "BasmatiPaddy_KisanKycVerifier",
            169,
            5,
            2.05,
            88.3,
            "KisanKycVerifier_ControlledAtmos_fpo_member_bind_Lot079"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_080",
            "fraud_dup_check_citycrossdock",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "ExoticBerries_KisanKycVerifier",
            232,
            1,
            1.0,
            83.8,
            "KisanKycVerifier_CityCrossDock_fraud_dup_check_Lot080"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_081",
            "aadhaar_ekyc_token_kiranamorningdrop",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "TableGrapes_KisanKycVerifier",
            45,
            2,
            1.15,
            95.6,
            "KisanKycVerifier_KiranaMorningDrop_aadhaar_ekyc_token_Lot081"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_082",
            "bank_penny_drop_directharvestbox",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "HighOilGroundnut_KisanKycVerifier",
            63,
            3,
            1.3,
            92.8,
            "KisanKycVerifier_DirectHarvestBox_bank_penny_drop_Lot082"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_083",
            "pmkisan_registry_exportphytolane",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "LeafyGreens_KisanKycVerifier",
            91,
            4,
            1.45,
            89.4,
            "KisanKycVerifier_ExportPhytoLane_pmkisan_registry_Lot083"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_084",
            "fpo_member_bind_foodbankrecovery",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "BasmatiPaddy_KisanKycVerifier",
            134,
            5,
            1.6,
            92.8,
            "KisanKycVerifier_FoodBankRecovery_fpo_member_bind_Lot084"
        ));
        return rows;
    }

    private static List<KisanKycVerifierControlSpec> loadSettlementStageSpecs() {
        List<KisanKycVerifierControlSpec> rows = new ArrayList<>(22);
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_085",
            "fraud_dup_check_directharvestbox",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            247,
            1,
            1.75,
            85.0,
            "KisanKycVerifier_DirectHarvestBox_fraud_dup_check_Lot085"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_086",
            "aadhaar_ekyc_token_exportphytolane",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            60,
            2,
            1.9,
            96.8,
            "KisanKycVerifier_ExportPhytoLane_aadhaar_ekyc_token_Lot086"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_087",
            "bank_penny_drop_foodbankrecovery",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            78,
            3,
            2.05,
            94.0,
            "KisanKycVerifier_FoodBankRecovery_bank_penny_drop_Lot087"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_088",
            "pmkisan_registry_fpoaggregation",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            106,
            4,
            1.0,
            90.6,
            "KisanKycVerifier_FpoAggregation_pmkisan_registry_Lot088"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_089",
            "fpo_member_bind_packhouseline",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            149,
            5,
            1.15,
            86.8,
            "KisanKycVerifier_PackhouseLine_fpo_member_bind_Lot089"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_090",
            "fraud_dup_check_reefertrunkline",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            202,
            1,
            1.3,
            89.5,
            "KisanKycVerifier_ReeferTrunkLine_fraud_dup_check_Lot090"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_091",
            "aadhaar_ekyc_token_hyperlocaldarkstore",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            265,
            2,
            1.45,
            85.0,
            "KisanKycVerifier_HyperlocalDarkStore_aadhaar_ekyc_token_Lot091"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_092",
            "bank_penny_drop_horecakitchensupply",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            78,
            3,
            1.6,
            96.8,
            "KisanKycVerifier_HorecaKitchenSupply_bank_penny_drop_Lot092"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_093",
            "pmkisan_registry_mandispotauction",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            96,
            4,
            1.75,
            94.0,
            "KisanKycVerifier_MandiSpotAuction_pmkisan_registry_Lot093"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_094",
            "fpo_member_bind_pulpprocessingdiv",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            124,
            5,
            1.9,
            90.6,
            "KisanKycVerifier_PulpProcessingDiv_fpo_member_bind_Lot094"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_095",
            "fraud_dup_check_villagecollection",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            110,
            1,
            2.05,
            86.8,
            "KisanKycVerifier_VillageCollection_fraud_dup_check_Lot095"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_096",
            "aadhaar_ekyc_token_hydrocoolingbay",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            163,
            2,
            1.0,
            89.5,
            "KisanKycVerifier_HydroCoolingBay_aadhaar_ekyc_token_Lot096"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_097",
            "bank_penny_drop_controlledatmos",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            226,
            3,
            1.15,
            85.0,
            "KisanKycVerifier_ControlledAtmos_bank_penny_drop_Lot097"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_098",
            "pmkisan_registry_citycrossdock",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            39,
            4,
            1.3,
            96.8,
            "KisanKycVerifier_CityCrossDock_pmkisan_registry_Lot098"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_099",
            "fpo_member_bind_kiranamorningdrop",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            57,
            5,
            1.45,
            94.0,
            "KisanKycVerifier_KiranaMorningDrop_fpo_member_bind_Lot099"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_100",
            "fraud_dup_check_directharvestbox",
            "UPI_T1_SETTLE_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            85,
            1,
            1.6,
            90.6,
            "KisanKycVerifier_DirectHarvestBox_fraud_dup_check_Lot100"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_aadhaar_ekyc_token_101",
            "aadhaar_ekyc_token_exportphytolane",
            "IOT_LORA_POLL_KISANKYCVERIFIER",
            "SpiceCardamom_KisanKycVerifier",
            128,
            2,
            1.75,
            86.8,
            "KisanKycVerifier_ExportPhytoLane_aadhaar_ekyc_token_Lot101"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_bank_penny_drop_102",
            "bank_penny_drop_foodbankrecovery",
            "VRP_MILK_RUN_KISANKYCVERIFIER",
            "CitrusOrchards_KisanKycVerifier",
            181,
            3,
            1.9,
            89.5,
            "KisanKycVerifier_FoodBankRecovery_bank_penny_drop_Lot102"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_pmkisan_registry_103",
            "pmkisan_registry_fpoaggregation",
            "COA_MRL_ASSAY_KISANKYCVERIFIER",
            "A2DairyColdChain_KisanKycVerifier",
            244,
            4,
            2.05,
            85.0,
            "KisanKycVerifier_FpoAggregation_pmkisan_registry_Lot103"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fpo_member_bind_104",
            "fpo_member_bind_packhouseline",
            "COLD_CHAIN_2_4C_KISANKYCVERIFIER",
            "SolanaceousVeg_KisanKycVerifier",
            57,
            5,
            1.0,
            96.8,
            "KisanKycVerifier_PackhouseLine_fpo_member_bind_Lot104"
        ));
        rows.add(new KisanKycVerifierControlSpec(
            "ac_kisan_kyc_verifier_fraud_dup_check_105",
            "fraud_dup_check_reefertrunkline",
            "FEFO_LOT_LOCK_KISANKYCVERIFIER",
            "DurumWheat_KisanKycVerifier",
            75,
            1,
            1.15,
            94.0,
            "KisanKycVerifier_ReeferTrunkLine_fraud_dup_check_Lot105"
        ));
        return rows;
    }

    public double computeKisanKycVerifierAadhaarEkycTokenYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KisanKycVerifier.aadhaar_ekyc_token");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKisanKycVerifierBankPennyDropYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KisanKycVerifier.bank_penny_drop");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKisanKycVerifierPmkisanRegistryYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KisanKycVerifier.pmkisan_registry");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKisanKycVerifierFpoMemberBindYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KisanKycVerifier.fpo_member_bind");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKisanKycVerifierFraudDupCheckYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KisanKycVerifier.fraud_dup_check");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
