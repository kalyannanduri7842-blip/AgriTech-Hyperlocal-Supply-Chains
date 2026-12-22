package com.agriconnect.supplychain.producegrading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AflatoxinMycotoxinChainEngine {

    public record AflatoxinMycotoxinControlSpec(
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

    public record AflatoxinMycotoxinComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<AflatoxinMycotoxinControlSpec> exceptionsFound
    ) {}

    private final Map<String, AflatoxinMycotoxinControlSpec> specLedger = new LinkedHashMap<>();

    public AflatoxinMycotoxinChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<AflatoxinMycotoxinControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public AflatoxinMycotoxinComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<AflatoxinMycotoxinControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new AflatoxinMycotoxinComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<AflatoxinMycotoxinControlSpec> loadHarvestStageSpecs() {
        List<AflatoxinMycotoxinControlSpec> rows = new ArrayList<>(22);
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_001",
            "ppb_elisa_limit_fpoaggregation",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            48,
            2,
            1.15,
            96.4,
            "AflatoxinMycotoxin_FpoAggregation_ppb_elisa_limit_Lot001"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_002",
            "groundnut_lot_hold_packhouseline",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            76,
            3,
            1.3,
            93.0,
            "AflatoxinMycotoxin_PackhouseLine_groundnut_lot_hold_Lot002"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_003",
            "silo_moisture_spike_reefertrunkline",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            119,
            4,
            1.45,
            89.2,
            "AflatoxinMycotoxin_ReeferTrunkLine_silo_moisture_spike_Lot003"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_004",
            "blender_ban_rule_hyperlocaldarkstore",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            172,
            5,
            1.6,
            84.7,
            "AflatoxinMycotoxin_HyperlocalDarkStore_blender_ban_rule_Lot004"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_005",
            "fssai_reject_tag_horecakitchensupply",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            235,
            1,
            1.75,
            80.2,
            "AflatoxinMycotoxin_HorecaKitchenSupply_fssai_reject_tag_Lot005"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_006",
            "ppb_elisa_limit_mandispotauction",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            48,
            2,
            1.9,
            97.0,
            "AflatoxinMycotoxin_MandiSpotAuction_ppb_elisa_limit_Lot006"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_007",
            "groundnut_lot_hold_pulpprocessingdiv",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            66,
            3,
            2.05,
            96.4,
            "AflatoxinMycotoxin_PulpProcessingDiv_groundnut_lot_hold_Lot007"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_008",
            "silo_moisture_spike_villagecollection",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            94,
            4,
            1.0,
            93.0,
            "AflatoxinMycotoxin_VillageCollection_silo_moisture_spike_Lot008"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_009",
            "blender_ban_rule_hydrocoolingbay",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            137,
            5,
            1.15,
            89.2,
            "AflatoxinMycotoxin_HydroCoolingBay_blender_ban_rule_Lot009"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_010",
            "fssai_reject_tag_controlledatmos",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            190,
            1,
            1.3,
            84.7,
            "AflatoxinMycotoxin_ControlledAtmos_fssai_reject_tag_Lot010"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_011",
            "ppb_elisa_limit_citycrossdock",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            253,
            2,
            1.45,
            80.2,
            "AflatoxinMycotoxin_CityCrossDock_ppb_elisa_limit_Lot011"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_012",
            "groundnut_lot_hold_kiranamorningdrop",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            66,
            3,
            1.6,
            97.0,
            "AflatoxinMycotoxin_KiranaMorningDrop_groundnut_lot_hold_Lot012"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_013",
            "silo_moisture_spike_directharvestbox",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            84,
            4,
            1.75,
            96.4,
            "AflatoxinMycotoxin_DirectHarvestBox_silo_moisture_spike_Lot013"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_014",
            "blender_ban_rule_exportphytolane",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            112,
            5,
            1.9,
            93.0,
            "AflatoxinMycotoxin_ExportPhytoLane_blender_ban_rule_Lot014"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_015",
            "fssai_reject_tag_foodbankrecovery",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            155,
            1,
            2.05,
            89.2,
            "AflatoxinMycotoxin_FoodBankRecovery_fssai_reject_tag_Lot015"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_016",
            "ppb_elisa_limit_fpoaggregation",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            208,
            2,
            1.0,
            84.7,
            "AflatoxinMycotoxin_FpoAggregation_ppb_elisa_limit_Lot016"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_017",
            "groundnut_lot_hold_packhouseline",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            271,
            3,
            1.15,
            80.2,
            "AflatoxinMycotoxin_PackhouseLine_groundnut_lot_hold_Lot017"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_018",
            "silo_moisture_spike_reefertrunkline",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            84,
            4,
            1.3,
            97.0,
            "AflatoxinMycotoxin_ReeferTrunkLine_silo_moisture_spike_Lot018"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_019",
            "blender_ban_rule_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            45,
            5,
            1.45,
            96.4,
            "AflatoxinMycotoxin_HyperlocalDarkStore_blender_ban_rule_Lot019"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_020",
            "fssai_reject_tag_horecakitchensupply",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            73,
            1,
            1.6,
            93.0,
            "AflatoxinMycotoxin_HorecaKitchenSupply_fssai_reject_tag_Lot020"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_021",
            "ppb_elisa_limit_mandispotauction",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            116,
            2,
            1.75,
            89.2,
            "AflatoxinMycotoxin_MandiSpotAuction_ppb_elisa_limit_Lot021"
        ));
        return rows;
    }

    private static List<AflatoxinMycotoxinControlSpec> loadSortingStageSpecs() {
        List<AflatoxinMycotoxinControlSpec> rows = new ArrayList<>(22);
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_022",
            "groundnut_lot_hold_hyperlocaldarkstore",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "TableGrapes_AflatoxinMycotoxin",
            229,
            3,
            1.9,
            81.4,
            "AflatoxinMycotoxin_HyperlocalDarkStore_groundnut_lot_hold_Lot022"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_023",
            "silo_moisture_spike_horecakitchensupply",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "HighOilGroundnut_AflatoxinMycotoxin",
            42,
            4,
            2.05,
            93.2,
            "AflatoxinMycotoxin_HorecaKitchenSupply_silo_moisture_spike_Lot023"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_024",
            "blender_ban_rule_mandispotauction",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "LeafyGreens_AflatoxinMycotoxin",
            60,
            5,
            1.0,
            97.0,
            "AflatoxinMycotoxin_MandiSpotAuction_blender_ban_rule_Lot024"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_025",
            "fssai_reject_tag_pulpprocessingdiv",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "BasmatiPaddy_AflatoxinMycotoxin",
            88,
            1,
            1.15,
            94.2,
            "AflatoxinMycotoxin_PulpProcessingDiv_fssai_reject_tag_Lot025"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_026",
            "ppb_elisa_limit_villagecollection",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "ExoticBerries_AflatoxinMycotoxin",
            131,
            2,
            1.3,
            90.4,
            "AflatoxinMycotoxin_VillageCollection_ppb_elisa_limit_Lot026"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_027",
            "groundnut_lot_hold_hydrocoolingbay",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "TableGrapes_AflatoxinMycotoxin",
            184,
            3,
            1.45,
            85.9,
            "AflatoxinMycotoxin_HydroCoolingBay_groundnut_lot_hold_Lot027"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_028",
            "silo_moisture_spike_controlledatmos",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "HighOilGroundnut_AflatoxinMycotoxin",
            247,
            4,
            1.6,
            81.4,
            "AflatoxinMycotoxin_ControlledAtmos_silo_moisture_spike_Lot028"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_029",
            "blender_ban_rule_citycrossdock",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "LeafyGreens_AflatoxinMycotoxin",
            60,
            5,
            1.75,
            93.2,
            "AflatoxinMycotoxin_CityCrossDock_blender_ban_rule_Lot029"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_030",
            "fssai_reject_tag_kiranamorningdrop",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "BasmatiPaddy_AflatoxinMycotoxin",
            78,
            1,
            1.9,
            97.0,
            "AflatoxinMycotoxin_KiranaMorningDrop_fssai_reject_tag_Lot030"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_031",
            "ppb_elisa_limit_directharvestbox",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "ExoticBerries_AflatoxinMycotoxin",
            106,
            2,
            2.05,
            94.2,
            "AflatoxinMycotoxin_DirectHarvestBox_ppb_elisa_limit_Lot031"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_032",
            "groundnut_lot_hold_exportphytolane",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "TableGrapes_AflatoxinMycotoxin",
            149,
            3,
            1.0,
            90.4,
            "AflatoxinMycotoxin_ExportPhytoLane_groundnut_lot_hold_Lot032"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_033",
            "silo_moisture_spike_foodbankrecovery",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "HighOilGroundnut_AflatoxinMycotoxin",
            202,
            4,
            1.15,
            85.9,
            "AflatoxinMycotoxin_FoodBankRecovery_silo_moisture_spike_Lot033"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_034",
            "blender_ban_rule_fpoaggregation",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "LeafyGreens_AflatoxinMycotoxin",
            265,
            5,
            1.3,
            81.4,
            "AflatoxinMycotoxin_FpoAggregation_blender_ban_rule_Lot034"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_035",
            "fssai_reject_tag_packhouseline",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "BasmatiPaddy_AflatoxinMycotoxin",
            78,
            1,
            1.45,
            93.2,
            "AflatoxinMycotoxin_PackhouseLine_fssai_reject_tag_Lot035"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_036",
            "ppb_elisa_limit_reefertrunkline",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "ExoticBerries_AflatoxinMycotoxin",
            96,
            2,
            1.6,
            97.0,
            "AflatoxinMycotoxin_ReeferTrunkLine_ppb_elisa_limit_Lot036"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_037",
            "groundnut_lot_hold_hyperlocaldarkstore",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "TableGrapes_AflatoxinMycotoxin",
            124,
            3,
            1.75,
            94.2,
            "AflatoxinMycotoxin_HyperlocalDarkStore_groundnut_lot_hold_Lot037"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_038",
            "silo_moisture_spike_horecakitchensupply",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "HighOilGroundnut_AflatoxinMycotoxin",
            110,
            4,
            1.9,
            90.4,
            "AflatoxinMycotoxin_HorecaKitchenSupply_silo_moisture_spike_Lot038"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_039",
            "blender_ban_rule_mandispotauction",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "LeafyGreens_AflatoxinMycotoxin",
            163,
            5,
            2.05,
            85.9,
            "AflatoxinMycotoxin_MandiSpotAuction_blender_ban_rule_Lot039"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_040",
            "fssai_reject_tag_pulpprocessingdiv",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "BasmatiPaddy_AflatoxinMycotoxin",
            226,
            1,
            1.0,
            81.4,
            "AflatoxinMycotoxin_PulpProcessingDiv_fssai_reject_tag_Lot040"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_041",
            "ppb_elisa_limit_villagecollection",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "ExoticBerries_AflatoxinMycotoxin",
            39,
            2,
            1.15,
            93.2,
            "AflatoxinMycotoxin_VillageCollection_ppb_elisa_limit_Lot041"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_042",
            "groundnut_lot_hold_hydrocoolingbay",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "TableGrapes_AflatoxinMycotoxin",
            57,
            3,
            1.3,
            97.0,
            "AflatoxinMycotoxin_HydroCoolingBay_groundnut_lot_hold_Lot042"
        ));
        return rows;
    }

    private static List<AflatoxinMycotoxinControlSpec> loadColdTransitStageSpecs() {
        List<AflatoxinMycotoxinControlSpec> rows = new ArrayList<>(22);
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_043",
            "silo_moisture_spike_pulpprocessingdiv",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            125,
            4,
            1.45,
            91.6,
            "AflatoxinMycotoxin_PulpProcessingDiv_silo_moisture_spike_Lot043"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_044",
            "blender_ban_rule_villagecollection",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            178,
            5,
            1.6,
            87.1,
            "AflatoxinMycotoxin_VillageCollection_blender_ban_rule_Lot044"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_045",
            "fssai_reject_tag_hydrocoolingbay",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            241,
            1,
            1.75,
            82.6,
            "AflatoxinMycotoxin_HydroCoolingBay_fssai_reject_tag_Lot045"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_046",
            "ppb_elisa_limit_controlledatmos",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            54,
            2,
            1.9,
            94.4,
            "AflatoxinMycotoxin_ControlledAtmos_ppb_elisa_limit_Lot046"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_047",
            "groundnut_lot_hold_citycrossdock",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            72,
            3,
            2.05,
            91.6,
            "AflatoxinMycotoxin_CityCrossDock_groundnut_lot_hold_Lot047"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_048",
            "silo_moisture_spike_kiranamorningdrop",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            100,
            4,
            1.0,
            95.4,
            "AflatoxinMycotoxin_KiranaMorningDrop_silo_moisture_spike_Lot048"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_049",
            "blender_ban_rule_directharvestbox",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            143,
            5,
            1.15,
            91.6,
            "AflatoxinMycotoxin_DirectHarvestBox_blender_ban_rule_Lot049"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_050",
            "fssai_reject_tag_exportphytolane",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            196,
            1,
            1.3,
            87.1,
            "AflatoxinMycotoxin_ExportPhytoLane_fssai_reject_tag_Lot050"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_051",
            "ppb_elisa_limit_foodbankrecovery",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            259,
            2,
            1.45,
            82.6,
            "AflatoxinMycotoxin_FoodBankRecovery_ppb_elisa_limit_Lot051"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_052",
            "groundnut_lot_hold_fpoaggregation",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            72,
            3,
            1.6,
            94.4,
            "AflatoxinMycotoxin_FpoAggregation_groundnut_lot_hold_Lot052"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_053",
            "silo_moisture_spike_packhouseline",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            90,
            4,
            1.75,
            91.6,
            "AflatoxinMycotoxin_PackhouseLine_silo_moisture_spike_Lot053"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_054",
            "blender_ban_rule_reefertrunkline",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            118,
            5,
            1.9,
            95.4,
            "AflatoxinMycotoxin_ReeferTrunkLine_blender_ban_rule_Lot054"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_055",
            "fssai_reject_tag_hyperlocaldarkstore",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            161,
            1,
            2.05,
            91.6,
            "AflatoxinMycotoxin_HyperlocalDarkStore_fssai_reject_tag_Lot055"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_056",
            "ppb_elisa_limit_horecakitchensupply",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            214,
            2,
            1.0,
            87.1,
            "AflatoxinMycotoxin_HorecaKitchenSupply_ppb_elisa_limit_Lot056"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_057",
            "groundnut_lot_hold_mandispotauction",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            220,
            3,
            1.15,
            82.6,
            "AflatoxinMycotoxin_MandiSpotAuction_groundnut_lot_hold_Lot057"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_058",
            "silo_moisture_spike_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            33,
            4,
            1.3,
            94.4,
            "AflatoxinMycotoxin_PulpProcessingDiv_silo_moisture_spike_Lot058"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_059",
            "blender_ban_rule_villagecollection",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            51,
            5,
            1.45,
            91.6,
            "AflatoxinMycotoxin_VillageCollection_blender_ban_rule_Lot059"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_060",
            "fssai_reject_tag_hydrocoolingbay",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            79,
            1,
            1.6,
            95.4,
            "AflatoxinMycotoxin_HydroCoolingBay_fssai_reject_tag_Lot060"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_061",
            "ppb_elisa_limit_controlledatmos",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            122,
            2,
            1.75,
            91.6,
            "AflatoxinMycotoxin_ControlledAtmos_ppb_elisa_limit_Lot061"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_062",
            "groundnut_lot_hold_citycrossdock",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            175,
            3,
            1.9,
            87.1,
            "AflatoxinMycotoxin_CityCrossDock_groundnut_lot_hold_Lot062"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_063",
            "silo_moisture_spike_kiranamorningdrop",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            238,
            4,
            2.05,
            82.6,
            "AflatoxinMycotoxin_KiranaMorningDrop_silo_moisture_spike_Lot063"
        ));
        return rows;
    }

    private static List<AflatoxinMycotoxinControlSpec> loadDarkStoreStageSpecs() {
        List<AflatoxinMycotoxinControlSpec> rows = new ArrayList<>(22);
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_064",
            "blender_ban_rule_controlledatmos",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "BasmatiPaddy_AflatoxinMycotoxin",
            66,
            5,
            1.0,
            92.8,
            "AflatoxinMycotoxin_ControlledAtmos_blender_ban_rule_Lot064"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_065",
            "fssai_reject_tag_citycrossdock",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "ExoticBerries_AflatoxinMycotoxin",
            94,
            1,
            1.15,
            89.4,
            "AflatoxinMycotoxin_CityCrossDock_fssai_reject_tag_Lot065"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_066",
            "ppb_elisa_limit_kiranamorningdrop",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "TableGrapes_AflatoxinMycotoxin",
            137,
            2,
            1.3,
            92.8,
            "AflatoxinMycotoxin_KiranaMorningDrop_ppb_elisa_limit_Lot066"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_067",
            "groundnut_lot_hold_directharvestbox",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "HighOilGroundnut_AflatoxinMycotoxin",
            190,
            3,
            1.45,
            88.3,
            "AflatoxinMycotoxin_DirectHarvestBox_groundnut_lot_hold_Lot067"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_068",
            "silo_moisture_spike_exportphytolane",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "LeafyGreens_AflatoxinMycotoxin",
            253,
            4,
            1.6,
            83.8,
            "AflatoxinMycotoxin_ExportPhytoLane_silo_moisture_spike_Lot068"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_069",
            "blender_ban_rule_foodbankrecovery",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "BasmatiPaddy_AflatoxinMycotoxin",
            66,
            5,
            1.75,
            95.6,
            "AflatoxinMycotoxin_FoodBankRecovery_blender_ban_rule_Lot069"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_070",
            "fssai_reject_tag_fpoaggregation",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "ExoticBerries_AflatoxinMycotoxin",
            84,
            1,
            1.9,
            92.8,
            "AflatoxinMycotoxin_FpoAggregation_fssai_reject_tag_Lot070"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_071",
            "ppb_elisa_limit_packhouseline",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "TableGrapes_AflatoxinMycotoxin",
            112,
            2,
            2.05,
            89.4,
            "AflatoxinMycotoxin_PackhouseLine_ppb_elisa_limit_Lot071"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_072",
            "groundnut_lot_hold_reefertrunkline",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "HighOilGroundnut_AflatoxinMycotoxin",
            155,
            3,
            1.0,
            92.8,
            "AflatoxinMycotoxin_ReeferTrunkLine_groundnut_lot_hold_Lot072"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_073",
            "silo_moisture_spike_hyperlocaldarkstore",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "LeafyGreens_AflatoxinMycotoxin",
            208,
            4,
            1.15,
            88.3,
            "AflatoxinMycotoxin_HyperlocalDarkStore_silo_moisture_spike_Lot073"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_074",
            "blender_ban_rule_horecakitchensupply",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "BasmatiPaddy_AflatoxinMycotoxin",
            271,
            5,
            1.3,
            83.8,
            "AflatoxinMycotoxin_HorecaKitchenSupply_blender_ban_rule_Lot074"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_075",
            "fssai_reject_tag_mandispotauction",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "ExoticBerries_AflatoxinMycotoxin",
            84,
            1,
            1.45,
            95.6,
            "AflatoxinMycotoxin_MandiSpotAuction_fssai_reject_tag_Lot075"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_076",
            "ppb_elisa_limit_pulpprocessingdiv",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "TableGrapes_AflatoxinMycotoxin",
            45,
            2,
            1.6,
            92.8,
            "AflatoxinMycotoxin_PulpProcessingDiv_ppb_elisa_limit_Lot076"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_077",
            "groundnut_lot_hold_villagecollection",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "HighOilGroundnut_AflatoxinMycotoxin",
            73,
            3,
            1.75,
            89.4,
            "AflatoxinMycotoxin_VillageCollection_groundnut_lot_hold_Lot077"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_078",
            "silo_moisture_spike_hydrocoolingbay",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "LeafyGreens_AflatoxinMycotoxin",
            116,
            4,
            1.9,
            92.8,
            "AflatoxinMycotoxin_HydroCoolingBay_silo_moisture_spike_Lot078"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_079",
            "blender_ban_rule_controlledatmos",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "BasmatiPaddy_AflatoxinMycotoxin",
            169,
            5,
            2.05,
            88.3,
            "AflatoxinMycotoxin_ControlledAtmos_blender_ban_rule_Lot079"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_080",
            "fssai_reject_tag_citycrossdock",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "ExoticBerries_AflatoxinMycotoxin",
            232,
            1,
            1.0,
            83.8,
            "AflatoxinMycotoxin_CityCrossDock_fssai_reject_tag_Lot080"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_081",
            "ppb_elisa_limit_kiranamorningdrop",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "TableGrapes_AflatoxinMycotoxin",
            45,
            2,
            1.15,
            95.6,
            "AflatoxinMycotoxin_KiranaMorningDrop_ppb_elisa_limit_Lot081"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_082",
            "groundnut_lot_hold_directharvestbox",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "HighOilGroundnut_AflatoxinMycotoxin",
            63,
            3,
            1.3,
            92.8,
            "AflatoxinMycotoxin_DirectHarvestBox_groundnut_lot_hold_Lot082"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_083",
            "silo_moisture_spike_exportphytolane",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "LeafyGreens_AflatoxinMycotoxin",
            91,
            4,
            1.45,
            89.4,
            "AflatoxinMycotoxin_ExportPhytoLane_silo_moisture_spike_Lot083"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_084",
            "blender_ban_rule_foodbankrecovery",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "BasmatiPaddy_AflatoxinMycotoxin",
            134,
            5,
            1.6,
            92.8,
            "AflatoxinMycotoxin_FoodBankRecovery_blender_ban_rule_Lot084"
        ));
        return rows;
    }

    private static List<AflatoxinMycotoxinControlSpec> loadSettlementStageSpecs() {
        List<AflatoxinMycotoxinControlSpec> rows = new ArrayList<>(22);
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_085",
            "fssai_reject_tag_directharvestbox",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            247,
            1,
            1.75,
            85.0,
            "AflatoxinMycotoxin_DirectHarvestBox_fssai_reject_tag_Lot085"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_086",
            "ppb_elisa_limit_exportphytolane",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            60,
            2,
            1.9,
            96.8,
            "AflatoxinMycotoxin_ExportPhytoLane_ppb_elisa_limit_Lot086"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_087",
            "groundnut_lot_hold_foodbankrecovery",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            78,
            3,
            2.05,
            94.0,
            "AflatoxinMycotoxin_FoodBankRecovery_groundnut_lot_hold_Lot087"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_088",
            "silo_moisture_spike_fpoaggregation",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            106,
            4,
            1.0,
            90.6,
            "AflatoxinMycotoxin_FpoAggregation_silo_moisture_spike_Lot088"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_089",
            "blender_ban_rule_packhouseline",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            149,
            5,
            1.15,
            86.8,
            "AflatoxinMycotoxin_PackhouseLine_blender_ban_rule_Lot089"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_090",
            "fssai_reject_tag_reefertrunkline",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            202,
            1,
            1.3,
            89.5,
            "AflatoxinMycotoxin_ReeferTrunkLine_fssai_reject_tag_Lot090"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_091",
            "ppb_elisa_limit_hyperlocaldarkstore",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            265,
            2,
            1.45,
            85.0,
            "AflatoxinMycotoxin_HyperlocalDarkStore_ppb_elisa_limit_Lot091"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_092",
            "groundnut_lot_hold_horecakitchensupply",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            78,
            3,
            1.6,
            96.8,
            "AflatoxinMycotoxin_HorecaKitchenSupply_groundnut_lot_hold_Lot092"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_093",
            "silo_moisture_spike_mandispotauction",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            96,
            4,
            1.75,
            94.0,
            "AflatoxinMycotoxin_MandiSpotAuction_silo_moisture_spike_Lot093"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_094",
            "blender_ban_rule_pulpprocessingdiv",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            124,
            5,
            1.9,
            90.6,
            "AflatoxinMycotoxin_PulpProcessingDiv_blender_ban_rule_Lot094"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_095",
            "fssai_reject_tag_villagecollection",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            110,
            1,
            2.05,
            86.8,
            "AflatoxinMycotoxin_VillageCollection_fssai_reject_tag_Lot095"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_096",
            "ppb_elisa_limit_hydrocoolingbay",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            163,
            2,
            1.0,
            89.5,
            "AflatoxinMycotoxin_HydroCoolingBay_ppb_elisa_limit_Lot096"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_097",
            "groundnut_lot_hold_controlledatmos",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            226,
            3,
            1.15,
            85.0,
            "AflatoxinMycotoxin_ControlledAtmos_groundnut_lot_hold_Lot097"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_098",
            "silo_moisture_spike_citycrossdock",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            39,
            4,
            1.3,
            96.8,
            "AflatoxinMycotoxin_CityCrossDock_silo_moisture_spike_Lot098"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_099",
            "blender_ban_rule_kiranamorningdrop",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            57,
            5,
            1.45,
            94.0,
            "AflatoxinMycotoxin_KiranaMorningDrop_blender_ban_rule_Lot099"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_100",
            "fssai_reject_tag_directharvestbox",
            "UPI_T1_SETTLE_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            85,
            1,
            1.6,
            90.6,
            "AflatoxinMycotoxin_DirectHarvestBox_fssai_reject_tag_Lot100"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_ppb_elisa_limit_101",
            "ppb_elisa_limit_exportphytolane",
            "IOT_LORA_POLL_AFLATOXINMYCOTOXIN",
            "SpiceCardamom_AflatoxinMycotoxin",
            128,
            2,
            1.75,
            86.8,
            "AflatoxinMycotoxin_ExportPhytoLane_ppb_elisa_limit_Lot101"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_groundnut_lot_hold_102",
            "groundnut_lot_hold_foodbankrecovery",
            "VRP_MILK_RUN_AFLATOXINMYCOTOXIN",
            "CitrusOrchards_AflatoxinMycotoxin",
            181,
            3,
            1.9,
            89.5,
            "AflatoxinMycotoxin_FoodBankRecovery_groundnut_lot_hold_Lot102"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_silo_moisture_spike_103",
            "silo_moisture_spike_fpoaggregation",
            "COA_MRL_ASSAY_AFLATOXINMYCOTOXIN",
            "A2DairyColdChain_AflatoxinMycotoxin",
            244,
            4,
            2.05,
            85.0,
            "AflatoxinMycotoxin_FpoAggregation_silo_moisture_spike_Lot103"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_blender_ban_rule_104",
            "blender_ban_rule_packhouseline",
            "COLD_CHAIN_2_4C_AFLATOXINMYCOTOXIN",
            "SolanaceousVeg_AflatoxinMycotoxin",
            57,
            5,
            1.0,
            96.8,
            "AflatoxinMycotoxin_PackhouseLine_blender_ban_rule_Lot104"
        ));
        rows.add(new AflatoxinMycotoxinControlSpec(
            "ac_aflatoxin_mycotoxin_fssai_reject_tag_105",
            "fssai_reject_tag_reefertrunkline",
            "FEFO_LOT_LOCK_AFLATOXINMYCOTOXIN",
            "DurumWheat_AflatoxinMycotoxin",
            75,
            1,
            1.15,
            94.0,
            "AflatoxinMycotoxin_ReeferTrunkLine_fssai_reject_tag_Lot105"
        ));
        return rows;
    }

    public double computeAflatoxinMycotoxinPpbElisaLimitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AflatoxinMycotoxin.ppb_elisa_limit");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAflatoxinMycotoxinGroundnutLotHoldYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AflatoxinMycotoxin.groundnut_lot_hold");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAflatoxinMycotoxinSiloMoistureSpikeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AflatoxinMycotoxin.silo_moisture_spike");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAflatoxinMycotoxinBlenderBanRuleYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AflatoxinMycotoxin.blender_ban_rule");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeAflatoxinMycotoxinFssaiRejectTagYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for AflatoxinMycotoxin.fssai_reject_tag");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
