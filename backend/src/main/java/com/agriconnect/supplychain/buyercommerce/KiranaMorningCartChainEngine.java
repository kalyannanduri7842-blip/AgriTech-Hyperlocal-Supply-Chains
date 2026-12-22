package com.agriconnect.supplychain.buyercommerce;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class KiranaMorningCartChainEngine {

    public record KiranaMorningCartControlSpec(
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

    public record KiranaMorningCartComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<KiranaMorningCartControlSpec> exceptionsFound
    ) {}

    private final Map<String, KiranaMorningCartControlSpec> specLedger = new LinkedHashMap<>();

    public KiranaMorningCartChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<KiranaMorningCartControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public KiranaMorningCartComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<KiranaMorningCartControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new KiranaMorningCartComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<KiranaMorningCartControlSpec> loadHarvestStageSpecs() {
        List<KiranaMorningCartControlSpec> rows = new ArrayList<>(22);
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_001",
            "cutoff_10pm_slot_fpoaggregation",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            48,
            2,
            1.15,
            96.4,
            "KiranaMorningCart_FpoAggregation_cutoff_10pm_slot_Lot001"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_002",
            "credit_net_7d_cap_packhouseline",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            76,
            3,
            1.3,
            93.0,
            "KiranaMorningCart_PackhouseLine_credit_net_7d_cap_Lot002"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_003",
            "grade_bundle_moq_reefertrunkline",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            119,
            4,
            1.45,
            89.2,
            "KiranaMorningCart_ReeferTrunkLine_grade_bundle_moq_Lot003"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_004",
            "crate_deposit_line_hyperlocaldarkstore",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            172,
            5,
            1.6,
            84.7,
            "KiranaMorningCart_HyperlocalDarkStore_crate_deposit_line_Lot004"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_005",
            "dawn_6am_drop_horecakitchensupply",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            235,
            1,
            1.75,
            80.2,
            "KiranaMorningCart_HorecaKitchenSupply_dawn_6am_drop_Lot005"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_006",
            "cutoff_10pm_slot_mandispotauction",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            48,
            2,
            1.9,
            97.0,
            "KiranaMorningCart_MandiSpotAuction_cutoff_10pm_slot_Lot006"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_007",
            "credit_net_7d_cap_pulpprocessingdiv",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            66,
            3,
            2.05,
            96.4,
            "KiranaMorningCart_PulpProcessingDiv_credit_net_7d_cap_Lot007"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_008",
            "grade_bundle_moq_villagecollection",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            94,
            4,
            1.0,
            93.0,
            "KiranaMorningCart_VillageCollection_grade_bundle_moq_Lot008"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_009",
            "crate_deposit_line_hydrocoolingbay",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            137,
            5,
            1.15,
            89.2,
            "KiranaMorningCart_HydroCoolingBay_crate_deposit_line_Lot009"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_010",
            "dawn_6am_drop_controlledatmos",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            190,
            1,
            1.3,
            84.7,
            "KiranaMorningCart_ControlledAtmos_dawn_6am_drop_Lot010"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_011",
            "cutoff_10pm_slot_citycrossdock",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            253,
            2,
            1.45,
            80.2,
            "KiranaMorningCart_CityCrossDock_cutoff_10pm_slot_Lot011"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_012",
            "credit_net_7d_cap_kiranamorningdrop",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            66,
            3,
            1.6,
            97.0,
            "KiranaMorningCart_KiranaMorningDrop_credit_net_7d_cap_Lot012"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_013",
            "grade_bundle_moq_directharvestbox",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            84,
            4,
            1.75,
            96.4,
            "KiranaMorningCart_DirectHarvestBox_grade_bundle_moq_Lot013"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_014",
            "crate_deposit_line_exportphytolane",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            112,
            5,
            1.9,
            93.0,
            "KiranaMorningCart_ExportPhytoLane_crate_deposit_line_Lot014"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_015",
            "dawn_6am_drop_foodbankrecovery",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            155,
            1,
            2.05,
            89.2,
            "KiranaMorningCart_FoodBankRecovery_dawn_6am_drop_Lot015"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_016",
            "cutoff_10pm_slot_fpoaggregation",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            208,
            2,
            1.0,
            84.7,
            "KiranaMorningCart_FpoAggregation_cutoff_10pm_slot_Lot016"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_017",
            "credit_net_7d_cap_packhouseline",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            271,
            3,
            1.15,
            80.2,
            "KiranaMorningCart_PackhouseLine_credit_net_7d_cap_Lot017"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_018",
            "grade_bundle_moq_reefertrunkline",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            84,
            4,
            1.3,
            97.0,
            "KiranaMorningCart_ReeferTrunkLine_grade_bundle_moq_Lot018"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_019",
            "crate_deposit_line_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            45,
            5,
            1.45,
            96.4,
            "KiranaMorningCart_HyperlocalDarkStore_crate_deposit_line_Lot019"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_020",
            "dawn_6am_drop_horecakitchensupply",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            73,
            1,
            1.6,
            93.0,
            "KiranaMorningCart_HorecaKitchenSupply_dawn_6am_drop_Lot020"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_021",
            "cutoff_10pm_slot_mandispotauction",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            116,
            2,
            1.75,
            89.2,
            "KiranaMorningCart_MandiSpotAuction_cutoff_10pm_slot_Lot021"
        ));
        return rows;
    }

    private static List<KiranaMorningCartControlSpec> loadSortingStageSpecs() {
        List<KiranaMorningCartControlSpec> rows = new ArrayList<>(22);
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_022",
            "credit_net_7d_cap_hyperlocaldarkstore",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "TableGrapes_KiranaMorningCart",
            229,
            3,
            1.9,
            81.4,
            "KiranaMorningCart_HyperlocalDarkStore_credit_net_7d_cap_Lot022"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_023",
            "grade_bundle_moq_horecakitchensupply",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "HighOilGroundnut_KiranaMorningCart",
            42,
            4,
            2.05,
            93.2,
            "KiranaMorningCart_HorecaKitchenSupply_grade_bundle_moq_Lot023"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_024",
            "crate_deposit_line_mandispotauction",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "LeafyGreens_KiranaMorningCart",
            60,
            5,
            1.0,
            97.0,
            "KiranaMorningCart_MandiSpotAuction_crate_deposit_line_Lot024"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_025",
            "dawn_6am_drop_pulpprocessingdiv",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "BasmatiPaddy_KiranaMorningCart",
            88,
            1,
            1.15,
            94.2,
            "KiranaMorningCart_PulpProcessingDiv_dawn_6am_drop_Lot025"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_026",
            "cutoff_10pm_slot_villagecollection",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "ExoticBerries_KiranaMorningCart",
            131,
            2,
            1.3,
            90.4,
            "KiranaMorningCart_VillageCollection_cutoff_10pm_slot_Lot026"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_027",
            "credit_net_7d_cap_hydrocoolingbay",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "TableGrapes_KiranaMorningCart",
            184,
            3,
            1.45,
            85.9,
            "KiranaMorningCart_HydroCoolingBay_credit_net_7d_cap_Lot027"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_028",
            "grade_bundle_moq_controlledatmos",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "HighOilGroundnut_KiranaMorningCart",
            247,
            4,
            1.6,
            81.4,
            "KiranaMorningCart_ControlledAtmos_grade_bundle_moq_Lot028"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_029",
            "crate_deposit_line_citycrossdock",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "LeafyGreens_KiranaMorningCart",
            60,
            5,
            1.75,
            93.2,
            "KiranaMorningCart_CityCrossDock_crate_deposit_line_Lot029"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_030",
            "dawn_6am_drop_kiranamorningdrop",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "BasmatiPaddy_KiranaMorningCart",
            78,
            1,
            1.9,
            97.0,
            "KiranaMorningCart_KiranaMorningDrop_dawn_6am_drop_Lot030"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_031",
            "cutoff_10pm_slot_directharvestbox",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "ExoticBerries_KiranaMorningCart",
            106,
            2,
            2.05,
            94.2,
            "KiranaMorningCart_DirectHarvestBox_cutoff_10pm_slot_Lot031"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_032",
            "credit_net_7d_cap_exportphytolane",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "TableGrapes_KiranaMorningCart",
            149,
            3,
            1.0,
            90.4,
            "KiranaMorningCart_ExportPhytoLane_credit_net_7d_cap_Lot032"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_033",
            "grade_bundle_moq_foodbankrecovery",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "HighOilGroundnut_KiranaMorningCart",
            202,
            4,
            1.15,
            85.9,
            "KiranaMorningCart_FoodBankRecovery_grade_bundle_moq_Lot033"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_034",
            "crate_deposit_line_fpoaggregation",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "LeafyGreens_KiranaMorningCart",
            265,
            5,
            1.3,
            81.4,
            "KiranaMorningCart_FpoAggregation_crate_deposit_line_Lot034"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_035",
            "dawn_6am_drop_packhouseline",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "BasmatiPaddy_KiranaMorningCart",
            78,
            1,
            1.45,
            93.2,
            "KiranaMorningCart_PackhouseLine_dawn_6am_drop_Lot035"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_036",
            "cutoff_10pm_slot_reefertrunkline",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "ExoticBerries_KiranaMorningCart",
            96,
            2,
            1.6,
            97.0,
            "KiranaMorningCart_ReeferTrunkLine_cutoff_10pm_slot_Lot036"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_037",
            "credit_net_7d_cap_hyperlocaldarkstore",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "TableGrapes_KiranaMorningCart",
            124,
            3,
            1.75,
            94.2,
            "KiranaMorningCart_HyperlocalDarkStore_credit_net_7d_cap_Lot037"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_038",
            "grade_bundle_moq_horecakitchensupply",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "HighOilGroundnut_KiranaMorningCart",
            110,
            4,
            1.9,
            90.4,
            "KiranaMorningCart_HorecaKitchenSupply_grade_bundle_moq_Lot038"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_039",
            "crate_deposit_line_mandispotauction",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "LeafyGreens_KiranaMorningCart",
            163,
            5,
            2.05,
            85.9,
            "KiranaMorningCart_MandiSpotAuction_crate_deposit_line_Lot039"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_040",
            "dawn_6am_drop_pulpprocessingdiv",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "BasmatiPaddy_KiranaMorningCart",
            226,
            1,
            1.0,
            81.4,
            "KiranaMorningCart_PulpProcessingDiv_dawn_6am_drop_Lot040"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_041",
            "cutoff_10pm_slot_villagecollection",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "ExoticBerries_KiranaMorningCart",
            39,
            2,
            1.15,
            93.2,
            "KiranaMorningCart_VillageCollection_cutoff_10pm_slot_Lot041"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_042",
            "credit_net_7d_cap_hydrocoolingbay",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "TableGrapes_KiranaMorningCart",
            57,
            3,
            1.3,
            97.0,
            "KiranaMorningCart_HydroCoolingBay_credit_net_7d_cap_Lot042"
        ));
        return rows;
    }

    private static List<KiranaMorningCartControlSpec> loadColdTransitStageSpecs() {
        List<KiranaMorningCartControlSpec> rows = new ArrayList<>(22);
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_043",
            "grade_bundle_moq_pulpprocessingdiv",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            125,
            4,
            1.45,
            91.6,
            "KiranaMorningCart_PulpProcessingDiv_grade_bundle_moq_Lot043"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_044",
            "crate_deposit_line_villagecollection",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            178,
            5,
            1.6,
            87.1,
            "KiranaMorningCart_VillageCollection_crate_deposit_line_Lot044"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_045",
            "dawn_6am_drop_hydrocoolingbay",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            241,
            1,
            1.75,
            82.6,
            "KiranaMorningCart_HydroCoolingBay_dawn_6am_drop_Lot045"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_046",
            "cutoff_10pm_slot_controlledatmos",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            54,
            2,
            1.9,
            94.4,
            "KiranaMorningCart_ControlledAtmos_cutoff_10pm_slot_Lot046"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_047",
            "credit_net_7d_cap_citycrossdock",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            72,
            3,
            2.05,
            91.6,
            "KiranaMorningCart_CityCrossDock_credit_net_7d_cap_Lot047"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_048",
            "grade_bundle_moq_kiranamorningdrop",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            100,
            4,
            1.0,
            95.4,
            "KiranaMorningCart_KiranaMorningDrop_grade_bundle_moq_Lot048"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_049",
            "crate_deposit_line_directharvestbox",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            143,
            5,
            1.15,
            91.6,
            "KiranaMorningCart_DirectHarvestBox_crate_deposit_line_Lot049"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_050",
            "dawn_6am_drop_exportphytolane",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            196,
            1,
            1.3,
            87.1,
            "KiranaMorningCart_ExportPhytoLane_dawn_6am_drop_Lot050"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_051",
            "cutoff_10pm_slot_foodbankrecovery",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            259,
            2,
            1.45,
            82.6,
            "KiranaMorningCart_FoodBankRecovery_cutoff_10pm_slot_Lot051"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_052",
            "credit_net_7d_cap_fpoaggregation",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            72,
            3,
            1.6,
            94.4,
            "KiranaMorningCart_FpoAggregation_credit_net_7d_cap_Lot052"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_053",
            "grade_bundle_moq_packhouseline",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            90,
            4,
            1.75,
            91.6,
            "KiranaMorningCart_PackhouseLine_grade_bundle_moq_Lot053"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_054",
            "crate_deposit_line_reefertrunkline",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            118,
            5,
            1.9,
            95.4,
            "KiranaMorningCart_ReeferTrunkLine_crate_deposit_line_Lot054"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_055",
            "dawn_6am_drop_hyperlocaldarkstore",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            161,
            1,
            2.05,
            91.6,
            "KiranaMorningCart_HyperlocalDarkStore_dawn_6am_drop_Lot055"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_056",
            "cutoff_10pm_slot_horecakitchensupply",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            214,
            2,
            1.0,
            87.1,
            "KiranaMorningCart_HorecaKitchenSupply_cutoff_10pm_slot_Lot056"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_057",
            "credit_net_7d_cap_mandispotauction",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            220,
            3,
            1.15,
            82.6,
            "KiranaMorningCart_MandiSpotAuction_credit_net_7d_cap_Lot057"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_058",
            "grade_bundle_moq_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            33,
            4,
            1.3,
            94.4,
            "KiranaMorningCart_PulpProcessingDiv_grade_bundle_moq_Lot058"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_059",
            "crate_deposit_line_villagecollection",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            51,
            5,
            1.45,
            91.6,
            "KiranaMorningCart_VillageCollection_crate_deposit_line_Lot059"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_060",
            "dawn_6am_drop_hydrocoolingbay",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            79,
            1,
            1.6,
            95.4,
            "KiranaMorningCart_HydroCoolingBay_dawn_6am_drop_Lot060"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_061",
            "cutoff_10pm_slot_controlledatmos",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            122,
            2,
            1.75,
            91.6,
            "KiranaMorningCart_ControlledAtmos_cutoff_10pm_slot_Lot061"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_062",
            "credit_net_7d_cap_citycrossdock",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            175,
            3,
            1.9,
            87.1,
            "KiranaMorningCart_CityCrossDock_credit_net_7d_cap_Lot062"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_063",
            "grade_bundle_moq_kiranamorningdrop",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            238,
            4,
            2.05,
            82.6,
            "KiranaMorningCart_KiranaMorningDrop_grade_bundle_moq_Lot063"
        ));
        return rows;
    }

    private static List<KiranaMorningCartControlSpec> loadDarkStoreStageSpecs() {
        List<KiranaMorningCartControlSpec> rows = new ArrayList<>(22);
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_064",
            "crate_deposit_line_controlledatmos",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "BasmatiPaddy_KiranaMorningCart",
            66,
            5,
            1.0,
            92.8,
            "KiranaMorningCart_ControlledAtmos_crate_deposit_line_Lot064"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_065",
            "dawn_6am_drop_citycrossdock",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "ExoticBerries_KiranaMorningCart",
            94,
            1,
            1.15,
            89.4,
            "KiranaMorningCart_CityCrossDock_dawn_6am_drop_Lot065"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_066",
            "cutoff_10pm_slot_kiranamorningdrop",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "TableGrapes_KiranaMorningCart",
            137,
            2,
            1.3,
            92.8,
            "KiranaMorningCart_KiranaMorningDrop_cutoff_10pm_slot_Lot066"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_067",
            "credit_net_7d_cap_directharvestbox",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "HighOilGroundnut_KiranaMorningCart",
            190,
            3,
            1.45,
            88.3,
            "KiranaMorningCart_DirectHarvestBox_credit_net_7d_cap_Lot067"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_068",
            "grade_bundle_moq_exportphytolane",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "LeafyGreens_KiranaMorningCart",
            253,
            4,
            1.6,
            83.8,
            "KiranaMorningCart_ExportPhytoLane_grade_bundle_moq_Lot068"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_069",
            "crate_deposit_line_foodbankrecovery",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "BasmatiPaddy_KiranaMorningCart",
            66,
            5,
            1.75,
            95.6,
            "KiranaMorningCart_FoodBankRecovery_crate_deposit_line_Lot069"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_070",
            "dawn_6am_drop_fpoaggregation",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "ExoticBerries_KiranaMorningCart",
            84,
            1,
            1.9,
            92.8,
            "KiranaMorningCart_FpoAggregation_dawn_6am_drop_Lot070"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_071",
            "cutoff_10pm_slot_packhouseline",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "TableGrapes_KiranaMorningCart",
            112,
            2,
            2.05,
            89.4,
            "KiranaMorningCart_PackhouseLine_cutoff_10pm_slot_Lot071"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_072",
            "credit_net_7d_cap_reefertrunkline",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "HighOilGroundnut_KiranaMorningCart",
            155,
            3,
            1.0,
            92.8,
            "KiranaMorningCart_ReeferTrunkLine_credit_net_7d_cap_Lot072"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_073",
            "grade_bundle_moq_hyperlocaldarkstore",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "LeafyGreens_KiranaMorningCart",
            208,
            4,
            1.15,
            88.3,
            "KiranaMorningCart_HyperlocalDarkStore_grade_bundle_moq_Lot073"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_074",
            "crate_deposit_line_horecakitchensupply",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "BasmatiPaddy_KiranaMorningCart",
            271,
            5,
            1.3,
            83.8,
            "KiranaMorningCart_HorecaKitchenSupply_crate_deposit_line_Lot074"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_075",
            "dawn_6am_drop_mandispotauction",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "ExoticBerries_KiranaMorningCart",
            84,
            1,
            1.45,
            95.6,
            "KiranaMorningCart_MandiSpotAuction_dawn_6am_drop_Lot075"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_076",
            "cutoff_10pm_slot_pulpprocessingdiv",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "TableGrapes_KiranaMorningCart",
            45,
            2,
            1.6,
            92.8,
            "KiranaMorningCart_PulpProcessingDiv_cutoff_10pm_slot_Lot076"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_077",
            "credit_net_7d_cap_villagecollection",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "HighOilGroundnut_KiranaMorningCart",
            73,
            3,
            1.75,
            89.4,
            "KiranaMorningCart_VillageCollection_credit_net_7d_cap_Lot077"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_078",
            "grade_bundle_moq_hydrocoolingbay",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "LeafyGreens_KiranaMorningCart",
            116,
            4,
            1.9,
            92.8,
            "KiranaMorningCart_HydroCoolingBay_grade_bundle_moq_Lot078"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_079",
            "crate_deposit_line_controlledatmos",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "BasmatiPaddy_KiranaMorningCart",
            169,
            5,
            2.05,
            88.3,
            "KiranaMorningCart_ControlledAtmos_crate_deposit_line_Lot079"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_080",
            "dawn_6am_drop_citycrossdock",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "ExoticBerries_KiranaMorningCart",
            232,
            1,
            1.0,
            83.8,
            "KiranaMorningCart_CityCrossDock_dawn_6am_drop_Lot080"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_081",
            "cutoff_10pm_slot_kiranamorningdrop",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "TableGrapes_KiranaMorningCart",
            45,
            2,
            1.15,
            95.6,
            "KiranaMorningCart_KiranaMorningDrop_cutoff_10pm_slot_Lot081"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_082",
            "credit_net_7d_cap_directharvestbox",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "HighOilGroundnut_KiranaMorningCart",
            63,
            3,
            1.3,
            92.8,
            "KiranaMorningCart_DirectHarvestBox_credit_net_7d_cap_Lot082"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_083",
            "grade_bundle_moq_exportphytolane",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "LeafyGreens_KiranaMorningCart",
            91,
            4,
            1.45,
            89.4,
            "KiranaMorningCart_ExportPhytoLane_grade_bundle_moq_Lot083"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_084",
            "crate_deposit_line_foodbankrecovery",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "BasmatiPaddy_KiranaMorningCart",
            134,
            5,
            1.6,
            92.8,
            "KiranaMorningCart_FoodBankRecovery_crate_deposit_line_Lot084"
        ));
        return rows;
    }

    private static List<KiranaMorningCartControlSpec> loadSettlementStageSpecs() {
        List<KiranaMorningCartControlSpec> rows = new ArrayList<>(22);
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_085",
            "dawn_6am_drop_directharvestbox",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            247,
            1,
            1.75,
            85.0,
            "KiranaMorningCart_DirectHarvestBox_dawn_6am_drop_Lot085"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_086",
            "cutoff_10pm_slot_exportphytolane",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            60,
            2,
            1.9,
            96.8,
            "KiranaMorningCart_ExportPhytoLane_cutoff_10pm_slot_Lot086"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_087",
            "credit_net_7d_cap_foodbankrecovery",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            78,
            3,
            2.05,
            94.0,
            "KiranaMorningCart_FoodBankRecovery_credit_net_7d_cap_Lot087"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_088",
            "grade_bundle_moq_fpoaggregation",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            106,
            4,
            1.0,
            90.6,
            "KiranaMorningCart_FpoAggregation_grade_bundle_moq_Lot088"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_089",
            "crate_deposit_line_packhouseline",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            149,
            5,
            1.15,
            86.8,
            "KiranaMorningCart_PackhouseLine_crate_deposit_line_Lot089"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_090",
            "dawn_6am_drop_reefertrunkline",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            202,
            1,
            1.3,
            89.5,
            "KiranaMorningCart_ReeferTrunkLine_dawn_6am_drop_Lot090"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_091",
            "cutoff_10pm_slot_hyperlocaldarkstore",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            265,
            2,
            1.45,
            85.0,
            "KiranaMorningCart_HyperlocalDarkStore_cutoff_10pm_slot_Lot091"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_092",
            "credit_net_7d_cap_horecakitchensupply",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            78,
            3,
            1.6,
            96.8,
            "KiranaMorningCart_HorecaKitchenSupply_credit_net_7d_cap_Lot092"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_093",
            "grade_bundle_moq_mandispotauction",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            96,
            4,
            1.75,
            94.0,
            "KiranaMorningCart_MandiSpotAuction_grade_bundle_moq_Lot093"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_094",
            "crate_deposit_line_pulpprocessingdiv",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            124,
            5,
            1.9,
            90.6,
            "KiranaMorningCart_PulpProcessingDiv_crate_deposit_line_Lot094"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_095",
            "dawn_6am_drop_villagecollection",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            110,
            1,
            2.05,
            86.8,
            "KiranaMorningCart_VillageCollection_dawn_6am_drop_Lot095"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_096",
            "cutoff_10pm_slot_hydrocoolingbay",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            163,
            2,
            1.0,
            89.5,
            "KiranaMorningCart_HydroCoolingBay_cutoff_10pm_slot_Lot096"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_097",
            "credit_net_7d_cap_controlledatmos",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            226,
            3,
            1.15,
            85.0,
            "KiranaMorningCart_ControlledAtmos_credit_net_7d_cap_Lot097"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_098",
            "grade_bundle_moq_citycrossdock",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            39,
            4,
            1.3,
            96.8,
            "KiranaMorningCart_CityCrossDock_grade_bundle_moq_Lot098"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_099",
            "crate_deposit_line_kiranamorningdrop",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            57,
            5,
            1.45,
            94.0,
            "KiranaMorningCart_KiranaMorningDrop_crate_deposit_line_Lot099"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_100",
            "dawn_6am_drop_directharvestbox",
            "UPI_T1_SETTLE_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            85,
            1,
            1.6,
            90.6,
            "KiranaMorningCart_DirectHarvestBox_dawn_6am_drop_Lot100"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_cutoff_10pm_slot_101",
            "cutoff_10pm_slot_exportphytolane",
            "IOT_LORA_POLL_KIRANAMORNINGCART",
            "SpiceCardamom_KiranaMorningCart",
            128,
            2,
            1.75,
            86.8,
            "KiranaMorningCart_ExportPhytoLane_cutoff_10pm_slot_Lot101"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_credit_net_7d_cap_102",
            "credit_net_7d_cap_foodbankrecovery",
            "VRP_MILK_RUN_KIRANAMORNINGCART",
            "CitrusOrchards_KiranaMorningCart",
            181,
            3,
            1.9,
            89.5,
            "KiranaMorningCart_FoodBankRecovery_credit_net_7d_cap_Lot102"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_grade_bundle_moq_103",
            "grade_bundle_moq_fpoaggregation",
            "COA_MRL_ASSAY_KIRANAMORNINGCART",
            "A2DairyColdChain_KiranaMorningCart",
            244,
            4,
            2.05,
            85.0,
            "KiranaMorningCart_FpoAggregation_grade_bundle_moq_Lot103"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_crate_deposit_line_104",
            "crate_deposit_line_packhouseline",
            "COLD_CHAIN_2_4C_KIRANAMORNINGCART",
            "SolanaceousVeg_KiranaMorningCart",
            57,
            5,
            1.0,
            96.8,
            "KiranaMorningCart_PackhouseLine_crate_deposit_line_Lot104"
        ));
        rows.add(new KiranaMorningCartControlSpec(
            "ac_kirana_morning_cart_dawn_6am_drop_105",
            "dawn_6am_drop_reefertrunkline",
            "FEFO_LOT_LOCK_KIRANAMORNINGCART",
            "DurumWheat_KiranaMorningCart",
            75,
            1,
            1.15,
            94.0,
            "KiranaMorningCart_ReeferTrunkLine_dawn_6am_drop_Lot105"
        ));
        return rows;
    }

    public double computeKiranaMorningCartCutoff10pmSlotYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KiranaMorningCart.cutoff_10pm_slot");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKiranaMorningCartCreditNet7dCapYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KiranaMorningCart.credit_net_7d_cap");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKiranaMorningCartGradeBundleMoqYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KiranaMorningCart.grade_bundle_moq");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKiranaMorningCartCrateDepositLineYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KiranaMorningCart.crate_deposit_line");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeKiranaMorningCartDawn6amDropYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for KiranaMorningCart.dawn_6am_drop");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
