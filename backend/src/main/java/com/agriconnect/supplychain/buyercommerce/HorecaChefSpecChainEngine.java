package com.agriconnect.supplychain.buyercommerce;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HorecaChefSpecChainEngine {

    public record HorecaChefSpecControlSpec(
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

    public record HorecaChefSpecComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<HorecaChefSpecControlSpec> exceptionsFound
    ) {}

    private final Map<String, HorecaChefSpecControlSpec> specLedger = new LinkedHashMap<>();

    public HorecaChefSpecChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<HorecaChefSpecControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public HorecaChefSpecComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<HorecaChefSpecControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new HorecaChefSpecComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<HorecaChefSpecControlSpec> loadHarvestStageSpecs() {
        List<HorecaChefSpecControlSpec> rows = new ArrayList<>(22);
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_001",
            "peeled_cut_yield_fpoaggregation",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            48,
            2,
            1.15,
            96.4,
            "HorecaChefSpec_FpoAggregation_peeled_cut_yield_Lot001"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_002",
            "uniform_count_kg_packhouseline",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            76,
            3,
            1.3,
            93.0,
            "HorecaChefSpec_PackhouseLine_uniform_count_kg_Lot002"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_003",
            "standby_backup_lot_reefertrunkline",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            119,
            4,
            1.45,
            89.2,
            "HorecaChefSpec_ReeferTrunkLine_standby_backup_lot_Lot003"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_004",
            "quality_reject_sla_hyperlocaldarkstore",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            172,
            5,
            1.6,
            84.7,
            "HorecaChefSpec_HyperlocalDarkStore_quality_reject_sla_Lot004"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_005",
            "weekly_standing_po_horecakitchensupply",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            235,
            1,
            1.75,
            80.2,
            "HorecaChefSpec_HorecaKitchenSupply_weekly_standing_po_Lot005"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_006",
            "peeled_cut_yield_mandispotauction",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            48,
            2,
            1.9,
            97.0,
            "HorecaChefSpec_MandiSpotAuction_peeled_cut_yield_Lot006"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_007",
            "uniform_count_kg_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            66,
            3,
            2.05,
            96.4,
            "HorecaChefSpec_PulpProcessingDiv_uniform_count_kg_Lot007"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_008",
            "standby_backup_lot_villagecollection",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            94,
            4,
            1.0,
            93.0,
            "HorecaChefSpec_VillageCollection_standby_backup_lot_Lot008"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_009",
            "quality_reject_sla_hydrocoolingbay",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            137,
            5,
            1.15,
            89.2,
            "HorecaChefSpec_HydroCoolingBay_quality_reject_sla_Lot009"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_010",
            "weekly_standing_po_controlledatmos",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            190,
            1,
            1.3,
            84.7,
            "HorecaChefSpec_ControlledAtmos_weekly_standing_po_Lot010"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_011",
            "peeled_cut_yield_citycrossdock",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            253,
            2,
            1.45,
            80.2,
            "HorecaChefSpec_CityCrossDock_peeled_cut_yield_Lot011"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_012",
            "uniform_count_kg_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            66,
            3,
            1.6,
            97.0,
            "HorecaChefSpec_KiranaMorningDrop_uniform_count_kg_Lot012"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_013",
            "standby_backup_lot_directharvestbox",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            84,
            4,
            1.75,
            96.4,
            "HorecaChefSpec_DirectHarvestBox_standby_backup_lot_Lot013"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_014",
            "quality_reject_sla_exportphytolane",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            112,
            5,
            1.9,
            93.0,
            "HorecaChefSpec_ExportPhytoLane_quality_reject_sla_Lot014"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_015",
            "weekly_standing_po_foodbankrecovery",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            155,
            1,
            2.05,
            89.2,
            "HorecaChefSpec_FoodBankRecovery_weekly_standing_po_Lot015"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_016",
            "peeled_cut_yield_fpoaggregation",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            208,
            2,
            1.0,
            84.7,
            "HorecaChefSpec_FpoAggregation_peeled_cut_yield_Lot016"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_017",
            "uniform_count_kg_packhouseline",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            271,
            3,
            1.15,
            80.2,
            "HorecaChefSpec_PackhouseLine_uniform_count_kg_Lot017"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_018",
            "standby_backup_lot_reefertrunkline",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            84,
            4,
            1.3,
            97.0,
            "HorecaChefSpec_ReeferTrunkLine_standby_backup_lot_Lot018"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_019",
            "quality_reject_sla_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            45,
            5,
            1.45,
            96.4,
            "HorecaChefSpec_HyperlocalDarkStore_quality_reject_sla_Lot019"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_020",
            "weekly_standing_po_horecakitchensupply",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            73,
            1,
            1.6,
            93.0,
            "HorecaChefSpec_HorecaKitchenSupply_weekly_standing_po_Lot020"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_021",
            "peeled_cut_yield_mandispotauction",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            116,
            2,
            1.75,
            89.2,
            "HorecaChefSpec_MandiSpotAuction_peeled_cut_yield_Lot021"
        ));
        return rows;
    }

    private static List<HorecaChefSpecControlSpec> loadSortingStageSpecs() {
        List<HorecaChefSpecControlSpec> rows = new ArrayList<>(22);
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_022",
            "uniform_count_kg_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "TableGrapes_HorecaChefSpec",
            229,
            3,
            1.9,
            81.4,
            "HorecaChefSpec_HyperlocalDarkStore_uniform_count_kg_Lot022"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_023",
            "standby_backup_lot_horecakitchensupply",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "HighOilGroundnut_HorecaChefSpec",
            42,
            4,
            2.05,
            93.2,
            "HorecaChefSpec_HorecaKitchenSupply_standby_backup_lot_Lot023"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_024",
            "quality_reject_sla_mandispotauction",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "LeafyGreens_HorecaChefSpec",
            60,
            5,
            1.0,
            97.0,
            "HorecaChefSpec_MandiSpotAuction_quality_reject_sla_Lot024"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_025",
            "weekly_standing_po_pulpprocessingdiv",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "BasmatiPaddy_HorecaChefSpec",
            88,
            1,
            1.15,
            94.2,
            "HorecaChefSpec_PulpProcessingDiv_weekly_standing_po_Lot025"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_026",
            "peeled_cut_yield_villagecollection",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "ExoticBerries_HorecaChefSpec",
            131,
            2,
            1.3,
            90.4,
            "HorecaChefSpec_VillageCollection_peeled_cut_yield_Lot026"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_027",
            "uniform_count_kg_hydrocoolingbay",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "TableGrapes_HorecaChefSpec",
            184,
            3,
            1.45,
            85.9,
            "HorecaChefSpec_HydroCoolingBay_uniform_count_kg_Lot027"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_028",
            "standby_backup_lot_controlledatmos",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "HighOilGroundnut_HorecaChefSpec",
            247,
            4,
            1.6,
            81.4,
            "HorecaChefSpec_ControlledAtmos_standby_backup_lot_Lot028"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_029",
            "quality_reject_sla_citycrossdock",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "LeafyGreens_HorecaChefSpec",
            60,
            5,
            1.75,
            93.2,
            "HorecaChefSpec_CityCrossDock_quality_reject_sla_Lot029"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_030",
            "weekly_standing_po_kiranamorningdrop",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "BasmatiPaddy_HorecaChefSpec",
            78,
            1,
            1.9,
            97.0,
            "HorecaChefSpec_KiranaMorningDrop_weekly_standing_po_Lot030"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_031",
            "peeled_cut_yield_directharvestbox",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "ExoticBerries_HorecaChefSpec",
            106,
            2,
            2.05,
            94.2,
            "HorecaChefSpec_DirectHarvestBox_peeled_cut_yield_Lot031"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_032",
            "uniform_count_kg_exportphytolane",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "TableGrapes_HorecaChefSpec",
            149,
            3,
            1.0,
            90.4,
            "HorecaChefSpec_ExportPhytoLane_uniform_count_kg_Lot032"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_033",
            "standby_backup_lot_foodbankrecovery",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "HighOilGroundnut_HorecaChefSpec",
            202,
            4,
            1.15,
            85.9,
            "HorecaChefSpec_FoodBankRecovery_standby_backup_lot_Lot033"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_034",
            "quality_reject_sla_fpoaggregation",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "LeafyGreens_HorecaChefSpec",
            265,
            5,
            1.3,
            81.4,
            "HorecaChefSpec_FpoAggregation_quality_reject_sla_Lot034"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_035",
            "weekly_standing_po_packhouseline",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "BasmatiPaddy_HorecaChefSpec",
            78,
            1,
            1.45,
            93.2,
            "HorecaChefSpec_PackhouseLine_weekly_standing_po_Lot035"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_036",
            "peeled_cut_yield_reefertrunkline",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "ExoticBerries_HorecaChefSpec",
            96,
            2,
            1.6,
            97.0,
            "HorecaChefSpec_ReeferTrunkLine_peeled_cut_yield_Lot036"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_037",
            "uniform_count_kg_hyperlocaldarkstore",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "TableGrapes_HorecaChefSpec",
            124,
            3,
            1.75,
            94.2,
            "HorecaChefSpec_HyperlocalDarkStore_uniform_count_kg_Lot037"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_038",
            "standby_backup_lot_horecakitchensupply",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "HighOilGroundnut_HorecaChefSpec",
            110,
            4,
            1.9,
            90.4,
            "HorecaChefSpec_HorecaKitchenSupply_standby_backup_lot_Lot038"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_039",
            "quality_reject_sla_mandispotauction",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "LeafyGreens_HorecaChefSpec",
            163,
            5,
            2.05,
            85.9,
            "HorecaChefSpec_MandiSpotAuction_quality_reject_sla_Lot039"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_040",
            "weekly_standing_po_pulpprocessingdiv",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "BasmatiPaddy_HorecaChefSpec",
            226,
            1,
            1.0,
            81.4,
            "HorecaChefSpec_PulpProcessingDiv_weekly_standing_po_Lot040"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_041",
            "peeled_cut_yield_villagecollection",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "ExoticBerries_HorecaChefSpec",
            39,
            2,
            1.15,
            93.2,
            "HorecaChefSpec_VillageCollection_peeled_cut_yield_Lot041"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_042",
            "uniform_count_kg_hydrocoolingbay",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "TableGrapes_HorecaChefSpec",
            57,
            3,
            1.3,
            97.0,
            "HorecaChefSpec_HydroCoolingBay_uniform_count_kg_Lot042"
        ));
        return rows;
    }

    private static List<HorecaChefSpecControlSpec> loadColdTransitStageSpecs() {
        List<HorecaChefSpecControlSpec> rows = new ArrayList<>(22);
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_043",
            "standby_backup_lot_pulpprocessingdiv",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            125,
            4,
            1.45,
            91.6,
            "HorecaChefSpec_PulpProcessingDiv_standby_backup_lot_Lot043"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_044",
            "quality_reject_sla_villagecollection",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            178,
            5,
            1.6,
            87.1,
            "HorecaChefSpec_VillageCollection_quality_reject_sla_Lot044"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_045",
            "weekly_standing_po_hydrocoolingbay",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            241,
            1,
            1.75,
            82.6,
            "HorecaChefSpec_HydroCoolingBay_weekly_standing_po_Lot045"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_046",
            "peeled_cut_yield_controlledatmos",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            54,
            2,
            1.9,
            94.4,
            "HorecaChefSpec_ControlledAtmos_peeled_cut_yield_Lot046"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_047",
            "uniform_count_kg_citycrossdock",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            72,
            3,
            2.05,
            91.6,
            "HorecaChefSpec_CityCrossDock_uniform_count_kg_Lot047"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_048",
            "standby_backup_lot_kiranamorningdrop",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            100,
            4,
            1.0,
            95.4,
            "HorecaChefSpec_KiranaMorningDrop_standby_backup_lot_Lot048"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_049",
            "quality_reject_sla_directharvestbox",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            143,
            5,
            1.15,
            91.6,
            "HorecaChefSpec_DirectHarvestBox_quality_reject_sla_Lot049"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_050",
            "weekly_standing_po_exportphytolane",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            196,
            1,
            1.3,
            87.1,
            "HorecaChefSpec_ExportPhytoLane_weekly_standing_po_Lot050"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_051",
            "peeled_cut_yield_foodbankrecovery",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            259,
            2,
            1.45,
            82.6,
            "HorecaChefSpec_FoodBankRecovery_peeled_cut_yield_Lot051"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_052",
            "uniform_count_kg_fpoaggregation",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            72,
            3,
            1.6,
            94.4,
            "HorecaChefSpec_FpoAggregation_uniform_count_kg_Lot052"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_053",
            "standby_backup_lot_packhouseline",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            90,
            4,
            1.75,
            91.6,
            "HorecaChefSpec_PackhouseLine_standby_backup_lot_Lot053"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_054",
            "quality_reject_sla_reefertrunkline",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            118,
            5,
            1.9,
            95.4,
            "HorecaChefSpec_ReeferTrunkLine_quality_reject_sla_Lot054"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_055",
            "weekly_standing_po_hyperlocaldarkstore",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            161,
            1,
            2.05,
            91.6,
            "HorecaChefSpec_HyperlocalDarkStore_weekly_standing_po_Lot055"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_056",
            "peeled_cut_yield_horecakitchensupply",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            214,
            2,
            1.0,
            87.1,
            "HorecaChefSpec_HorecaKitchenSupply_peeled_cut_yield_Lot056"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_057",
            "uniform_count_kg_mandispotauction",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            220,
            3,
            1.15,
            82.6,
            "HorecaChefSpec_MandiSpotAuction_uniform_count_kg_Lot057"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_058",
            "standby_backup_lot_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            33,
            4,
            1.3,
            94.4,
            "HorecaChefSpec_PulpProcessingDiv_standby_backup_lot_Lot058"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_059",
            "quality_reject_sla_villagecollection",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            51,
            5,
            1.45,
            91.6,
            "HorecaChefSpec_VillageCollection_quality_reject_sla_Lot059"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_060",
            "weekly_standing_po_hydrocoolingbay",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            79,
            1,
            1.6,
            95.4,
            "HorecaChefSpec_HydroCoolingBay_weekly_standing_po_Lot060"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_061",
            "peeled_cut_yield_controlledatmos",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            122,
            2,
            1.75,
            91.6,
            "HorecaChefSpec_ControlledAtmos_peeled_cut_yield_Lot061"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_062",
            "uniform_count_kg_citycrossdock",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            175,
            3,
            1.9,
            87.1,
            "HorecaChefSpec_CityCrossDock_uniform_count_kg_Lot062"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_063",
            "standby_backup_lot_kiranamorningdrop",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            238,
            4,
            2.05,
            82.6,
            "HorecaChefSpec_KiranaMorningDrop_standby_backup_lot_Lot063"
        ));
        return rows;
    }

    private static List<HorecaChefSpecControlSpec> loadDarkStoreStageSpecs() {
        List<HorecaChefSpecControlSpec> rows = new ArrayList<>(22);
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_064",
            "quality_reject_sla_controlledatmos",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "BasmatiPaddy_HorecaChefSpec",
            66,
            5,
            1.0,
            92.8,
            "HorecaChefSpec_ControlledAtmos_quality_reject_sla_Lot064"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_065",
            "weekly_standing_po_citycrossdock",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "ExoticBerries_HorecaChefSpec",
            94,
            1,
            1.15,
            89.4,
            "HorecaChefSpec_CityCrossDock_weekly_standing_po_Lot065"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_066",
            "peeled_cut_yield_kiranamorningdrop",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "TableGrapes_HorecaChefSpec",
            137,
            2,
            1.3,
            92.8,
            "HorecaChefSpec_KiranaMorningDrop_peeled_cut_yield_Lot066"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_067",
            "uniform_count_kg_directharvestbox",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "HighOilGroundnut_HorecaChefSpec",
            190,
            3,
            1.45,
            88.3,
            "HorecaChefSpec_DirectHarvestBox_uniform_count_kg_Lot067"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_068",
            "standby_backup_lot_exportphytolane",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "LeafyGreens_HorecaChefSpec",
            253,
            4,
            1.6,
            83.8,
            "HorecaChefSpec_ExportPhytoLane_standby_backup_lot_Lot068"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_069",
            "quality_reject_sla_foodbankrecovery",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "BasmatiPaddy_HorecaChefSpec",
            66,
            5,
            1.75,
            95.6,
            "HorecaChefSpec_FoodBankRecovery_quality_reject_sla_Lot069"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_070",
            "weekly_standing_po_fpoaggregation",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "ExoticBerries_HorecaChefSpec",
            84,
            1,
            1.9,
            92.8,
            "HorecaChefSpec_FpoAggregation_weekly_standing_po_Lot070"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_071",
            "peeled_cut_yield_packhouseline",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "TableGrapes_HorecaChefSpec",
            112,
            2,
            2.05,
            89.4,
            "HorecaChefSpec_PackhouseLine_peeled_cut_yield_Lot071"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_072",
            "uniform_count_kg_reefertrunkline",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "HighOilGroundnut_HorecaChefSpec",
            155,
            3,
            1.0,
            92.8,
            "HorecaChefSpec_ReeferTrunkLine_uniform_count_kg_Lot072"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_073",
            "standby_backup_lot_hyperlocaldarkstore",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "LeafyGreens_HorecaChefSpec",
            208,
            4,
            1.15,
            88.3,
            "HorecaChefSpec_HyperlocalDarkStore_standby_backup_lot_Lot073"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_074",
            "quality_reject_sla_horecakitchensupply",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "BasmatiPaddy_HorecaChefSpec",
            271,
            5,
            1.3,
            83.8,
            "HorecaChefSpec_HorecaKitchenSupply_quality_reject_sla_Lot074"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_075",
            "weekly_standing_po_mandispotauction",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "ExoticBerries_HorecaChefSpec",
            84,
            1,
            1.45,
            95.6,
            "HorecaChefSpec_MandiSpotAuction_weekly_standing_po_Lot075"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_076",
            "peeled_cut_yield_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "TableGrapes_HorecaChefSpec",
            45,
            2,
            1.6,
            92.8,
            "HorecaChefSpec_PulpProcessingDiv_peeled_cut_yield_Lot076"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_077",
            "uniform_count_kg_villagecollection",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "HighOilGroundnut_HorecaChefSpec",
            73,
            3,
            1.75,
            89.4,
            "HorecaChefSpec_VillageCollection_uniform_count_kg_Lot077"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_078",
            "standby_backup_lot_hydrocoolingbay",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "LeafyGreens_HorecaChefSpec",
            116,
            4,
            1.9,
            92.8,
            "HorecaChefSpec_HydroCoolingBay_standby_backup_lot_Lot078"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_079",
            "quality_reject_sla_controlledatmos",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "BasmatiPaddy_HorecaChefSpec",
            169,
            5,
            2.05,
            88.3,
            "HorecaChefSpec_ControlledAtmos_quality_reject_sla_Lot079"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_080",
            "weekly_standing_po_citycrossdock",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "ExoticBerries_HorecaChefSpec",
            232,
            1,
            1.0,
            83.8,
            "HorecaChefSpec_CityCrossDock_weekly_standing_po_Lot080"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_081",
            "peeled_cut_yield_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "TableGrapes_HorecaChefSpec",
            45,
            2,
            1.15,
            95.6,
            "HorecaChefSpec_KiranaMorningDrop_peeled_cut_yield_Lot081"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_082",
            "uniform_count_kg_directharvestbox",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "HighOilGroundnut_HorecaChefSpec",
            63,
            3,
            1.3,
            92.8,
            "HorecaChefSpec_DirectHarvestBox_uniform_count_kg_Lot082"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_083",
            "standby_backup_lot_exportphytolane",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "LeafyGreens_HorecaChefSpec",
            91,
            4,
            1.45,
            89.4,
            "HorecaChefSpec_ExportPhytoLane_standby_backup_lot_Lot083"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_084",
            "quality_reject_sla_foodbankrecovery",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "BasmatiPaddy_HorecaChefSpec",
            134,
            5,
            1.6,
            92.8,
            "HorecaChefSpec_FoodBankRecovery_quality_reject_sla_Lot084"
        ));
        return rows;
    }

    private static List<HorecaChefSpecControlSpec> loadSettlementStageSpecs() {
        List<HorecaChefSpecControlSpec> rows = new ArrayList<>(22);
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_085",
            "weekly_standing_po_directharvestbox",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            247,
            1,
            1.75,
            85.0,
            "HorecaChefSpec_DirectHarvestBox_weekly_standing_po_Lot085"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_086",
            "peeled_cut_yield_exportphytolane",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            60,
            2,
            1.9,
            96.8,
            "HorecaChefSpec_ExportPhytoLane_peeled_cut_yield_Lot086"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_087",
            "uniform_count_kg_foodbankrecovery",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            78,
            3,
            2.05,
            94.0,
            "HorecaChefSpec_FoodBankRecovery_uniform_count_kg_Lot087"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_088",
            "standby_backup_lot_fpoaggregation",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            106,
            4,
            1.0,
            90.6,
            "HorecaChefSpec_FpoAggregation_standby_backup_lot_Lot088"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_089",
            "quality_reject_sla_packhouseline",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            149,
            5,
            1.15,
            86.8,
            "HorecaChefSpec_PackhouseLine_quality_reject_sla_Lot089"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_090",
            "weekly_standing_po_reefertrunkline",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            202,
            1,
            1.3,
            89.5,
            "HorecaChefSpec_ReeferTrunkLine_weekly_standing_po_Lot090"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_091",
            "peeled_cut_yield_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            265,
            2,
            1.45,
            85.0,
            "HorecaChefSpec_HyperlocalDarkStore_peeled_cut_yield_Lot091"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_092",
            "uniform_count_kg_horecakitchensupply",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            78,
            3,
            1.6,
            96.8,
            "HorecaChefSpec_HorecaKitchenSupply_uniform_count_kg_Lot092"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_093",
            "standby_backup_lot_mandispotauction",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            96,
            4,
            1.75,
            94.0,
            "HorecaChefSpec_MandiSpotAuction_standby_backup_lot_Lot093"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_094",
            "quality_reject_sla_pulpprocessingdiv",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            124,
            5,
            1.9,
            90.6,
            "HorecaChefSpec_PulpProcessingDiv_quality_reject_sla_Lot094"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_095",
            "weekly_standing_po_villagecollection",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            110,
            1,
            2.05,
            86.8,
            "HorecaChefSpec_VillageCollection_weekly_standing_po_Lot095"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_096",
            "peeled_cut_yield_hydrocoolingbay",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            163,
            2,
            1.0,
            89.5,
            "HorecaChefSpec_HydroCoolingBay_peeled_cut_yield_Lot096"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_097",
            "uniform_count_kg_controlledatmos",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            226,
            3,
            1.15,
            85.0,
            "HorecaChefSpec_ControlledAtmos_uniform_count_kg_Lot097"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_098",
            "standby_backup_lot_citycrossdock",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            39,
            4,
            1.3,
            96.8,
            "HorecaChefSpec_CityCrossDock_standby_backup_lot_Lot098"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_099",
            "quality_reject_sla_kiranamorningdrop",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            57,
            5,
            1.45,
            94.0,
            "HorecaChefSpec_KiranaMorningDrop_quality_reject_sla_Lot099"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_100",
            "weekly_standing_po_directharvestbox",
            "UPI_T1_SETTLE_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            85,
            1,
            1.6,
            90.6,
            "HorecaChefSpec_DirectHarvestBox_weekly_standing_po_Lot100"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_peeled_cut_yield_101",
            "peeled_cut_yield_exportphytolane",
            "IOT_LORA_POLL_HORECACHEFSPEC",
            "SpiceCardamom_HorecaChefSpec",
            128,
            2,
            1.75,
            86.8,
            "HorecaChefSpec_ExportPhytoLane_peeled_cut_yield_Lot101"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_uniform_count_kg_102",
            "uniform_count_kg_foodbankrecovery",
            "VRP_MILK_RUN_HORECACHEFSPEC",
            "CitrusOrchards_HorecaChefSpec",
            181,
            3,
            1.9,
            89.5,
            "HorecaChefSpec_FoodBankRecovery_uniform_count_kg_Lot102"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_standby_backup_lot_103",
            "standby_backup_lot_fpoaggregation",
            "COA_MRL_ASSAY_HORECACHEFSPEC",
            "A2DairyColdChain_HorecaChefSpec",
            244,
            4,
            2.05,
            85.0,
            "HorecaChefSpec_FpoAggregation_standby_backup_lot_Lot103"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_quality_reject_sla_104",
            "quality_reject_sla_packhouseline",
            "COLD_CHAIN_2_4C_HORECACHEFSPEC",
            "SolanaceousVeg_HorecaChefSpec",
            57,
            5,
            1.0,
            96.8,
            "HorecaChefSpec_PackhouseLine_quality_reject_sla_Lot104"
        ));
        rows.add(new HorecaChefSpecControlSpec(
            "ac_horeca_chef_spec_weekly_standing_po_105",
            "weekly_standing_po_reefertrunkline",
            "FEFO_LOT_LOCK_HORECACHEFSPEC",
            "DurumWheat_HorecaChefSpec",
            75,
            1,
            1.15,
            94.0,
            "HorecaChefSpec_ReeferTrunkLine_weekly_standing_po_Lot105"
        ));
        return rows;
    }

    public double computeHorecaChefSpecPeeledCutYieldYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HorecaChefSpec.peeled_cut_yield");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHorecaChefSpecUniformCountKgYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HorecaChefSpec.uniform_count_kg");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHorecaChefSpecStandbyBackupLotYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HorecaChefSpec.standby_backup_lot");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHorecaChefSpecQualityRejectSlaYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HorecaChefSpec.quality_reject_sla");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHorecaChefSpecWeeklyStandingPoYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HorecaChefSpec.weekly_standing_po");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
