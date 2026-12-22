package com.agriconnect.supplychain.perishableinventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DarkstoreSafetyParChainEngine {

    public record DarkstoreSafetyParControlSpec(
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

    public record DarkstoreSafetyParComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<DarkstoreSafetyParControlSpec> exceptionsFound
    ) {}

    private final Map<String, DarkstoreSafetyParControlSpec> specLedger = new LinkedHashMap<>();

    public DarkstoreSafetyParChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<DarkstoreSafetyParControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public DarkstoreSafetyParComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<DarkstoreSafetyParControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new DarkstoreSafetyParComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<DarkstoreSafetyParControlSpec> loadHarvestStageSpecs() {
        List<DarkstoreSafetyParControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_001",
            "lead_time_hrs_6_fpoaggregation",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            48,
            2,
            1.15,
            96.4,
            "DarkstoreSafetyPar_FpoAggregation_lead_time_hrs_6_Lot001"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_002",
            "morning_surge_wt_packhouseline",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            76,
            3,
            1.3,
            93.0,
            "DarkstoreSafetyPar_PackhouseLine_morning_surge_wt_Lot002"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_003",
            "expiry_spoil_trade_reefertrunkline",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            119,
            4,
            1.45,
            89.2,
            "DarkstoreSafetyPar_ReeferTrunkLine_expiry_spoil_trade_Lot003"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_004",
            "auto_po_trigger_hyperlocaldarkstore",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            172,
            5,
            1.6,
            84.7,
            "DarkstoreSafetyPar_HyperlocalDarkStore_auto_po_trigger_Lot004"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_005",
            "substitute_link_horecakitchensupply",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            235,
            1,
            1.75,
            80.2,
            "DarkstoreSafetyPar_HorecaKitchenSupply_substitute_link_Lot005"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_006",
            "lead_time_hrs_6_mandispotauction",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            48,
            2,
            1.9,
            97.0,
            "DarkstoreSafetyPar_MandiSpotAuction_lead_time_hrs_6_Lot006"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_007",
            "morning_surge_wt_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            66,
            3,
            2.05,
            96.4,
            "DarkstoreSafetyPar_PulpProcessingDiv_morning_surge_wt_Lot007"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_008",
            "expiry_spoil_trade_villagecollection",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            94,
            4,
            1.0,
            93.0,
            "DarkstoreSafetyPar_VillageCollection_expiry_spoil_trade_Lot008"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_009",
            "auto_po_trigger_hydrocoolingbay",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            137,
            5,
            1.15,
            89.2,
            "DarkstoreSafetyPar_HydroCoolingBay_auto_po_trigger_Lot009"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_010",
            "substitute_link_controlledatmos",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            190,
            1,
            1.3,
            84.7,
            "DarkstoreSafetyPar_ControlledAtmos_substitute_link_Lot010"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_011",
            "lead_time_hrs_6_citycrossdock",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            253,
            2,
            1.45,
            80.2,
            "DarkstoreSafetyPar_CityCrossDock_lead_time_hrs_6_Lot011"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_012",
            "morning_surge_wt_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            66,
            3,
            1.6,
            97.0,
            "DarkstoreSafetyPar_KiranaMorningDrop_morning_surge_wt_Lot012"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_013",
            "expiry_spoil_trade_directharvestbox",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            84,
            4,
            1.75,
            96.4,
            "DarkstoreSafetyPar_DirectHarvestBox_expiry_spoil_trade_Lot013"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_014",
            "auto_po_trigger_exportphytolane",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            112,
            5,
            1.9,
            93.0,
            "DarkstoreSafetyPar_ExportPhytoLane_auto_po_trigger_Lot014"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_015",
            "substitute_link_foodbankrecovery",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            155,
            1,
            2.05,
            89.2,
            "DarkstoreSafetyPar_FoodBankRecovery_substitute_link_Lot015"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_016",
            "lead_time_hrs_6_fpoaggregation",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            208,
            2,
            1.0,
            84.7,
            "DarkstoreSafetyPar_FpoAggregation_lead_time_hrs_6_Lot016"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_017",
            "morning_surge_wt_packhouseline",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            271,
            3,
            1.15,
            80.2,
            "DarkstoreSafetyPar_PackhouseLine_morning_surge_wt_Lot017"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_018",
            "expiry_spoil_trade_reefertrunkline",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            84,
            4,
            1.3,
            97.0,
            "DarkstoreSafetyPar_ReeferTrunkLine_expiry_spoil_trade_Lot018"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_019",
            "auto_po_trigger_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            45,
            5,
            1.45,
            96.4,
            "DarkstoreSafetyPar_HyperlocalDarkStore_auto_po_trigger_Lot019"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_020",
            "substitute_link_horecakitchensupply",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            73,
            1,
            1.6,
            93.0,
            "DarkstoreSafetyPar_HorecaKitchenSupply_substitute_link_Lot020"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_021",
            "lead_time_hrs_6_mandispotauction",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            116,
            2,
            1.75,
            89.2,
            "DarkstoreSafetyPar_MandiSpotAuction_lead_time_hrs_6_Lot021"
        ));
        return rows;
    }

    private static List<DarkstoreSafetyParControlSpec> loadSortingStageSpecs() {
        List<DarkstoreSafetyParControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_022",
            "morning_surge_wt_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "TableGrapes_DarkstoreSafetyPar",
            229,
            3,
            1.9,
            81.4,
            "DarkstoreSafetyPar_HyperlocalDarkStore_morning_surge_wt_Lot022"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_023",
            "expiry_spoil_trade_horecakitchensupply",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "HighOilGroundnut_DarkstoreSafetyPar",
            42,
            4,
            2.05,
            93.2,
            "DarkstoreSafetyPar_HorecaKitchenSupply_expiry_spoil_trade_Lot023"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_024",
            "auto_po_trigger_mandispotauction",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "LeafyGreens_DarkstoreSafetyPar",
            60,
            5,
            1.0,
            97.0,
            "DarkstoreSafetyPar_MandiSpotAuction_auto_po_trigger_Lot024"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_025",
            "substitute_link_pulpprocessingdiv",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "BasmatiPaddy_DarkstoreSafetyPar",
            88,
            1,
            1.15,
            94.2,
            "DarkstoreSafetyPar_PulpProcessingDiv_substitute_link_Lot025"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_026",
            "lead_time_hrs_6_villagecollection",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "ExoticBerries_DarkstoreSafetyPar",
            131,
            2,
            1.3,
            90.4,
            "DarkstoreSafetyPar_VillageCollection_lead_time_hrs_6_Lot026"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_027",
            "morning_surge_wt_hydrocoolingbay",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "TableGrapes_DarkstoreSafetyPar",
            184,
            3,
            1.45,
            85.9,
            "DarkstoreSafetyPar_HydroCoolingBay_morning_surge_wt_Lot027"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_028",
            "expiry_spoil_trade_controlledatmos",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "HighOilGroundnut_DarkstoreSafetyPar",
            247,
            4,
            1.6,
            81.4,
            "DarkstoreSafetyPar_ControlledAtmos_expiry_spoil_trade_Lot028"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_029",
            "auto_po_trigger_citycrossdock",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "LeafyGreens_DarkstoreSafetyPar",
            60,
            5,
            1.75,
            93.2,
            "DarkstoreSafetyPar_CityCrossDock_auto_po_trigger_Lot029"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_030",
            "substitute_link_kiranamorningdrop",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "BasmatiPaddy_DarkstoreSafetyPar",
            78,
            1,
            1.9,
            97.0,
            "DarkstoreSafetyPar_KiranaMorningDrop_substitute_link_Lot030"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_031",
            "lead_time_hrs_6_directharvestbox",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "ExoticBerries_DarkstoreSafetyPar",
            106,
            2,
            2.05,
            94.2,
            "DarkstoreSafetyPar_DirectHarvestBox_lead_time_hrs_6_Lot031"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_032",
            "morning_surge_wt_exportphytolane",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "TableGrapes_DarkstoreSafetyPar",
            149,
            3,
            1.0,
            90.4,
            "DarkstoreSafetyPar_ExportPhytoLane_morning_surge_wt_Lot032"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_033",
            "expiry_spoil_trade_foodbankrecovery",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "HighOilGroundnut_DarkstoreSafetyPar",
            202,
            4,
            1.15,
            85.9,
            "DarkstoreSafetyPar_FoodBankRecovery_expiry_spoil_trade_Lot033"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_034",
            "auto_po_trigger_fpoaggregation",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "LeafyGreens_DarkstoreSafetyPar",
            265,
            5,
            1.3,
            81.4,
            "DarkstoreSafetyPar_FpoAggregation_auto_po_trigger_Lot034"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_035",
            "substitute_link_packhouseline",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "BasmatiPaddy_DarkstoreSafetyPar",
            78,
            1,
            1.45,
            93.2,
            "DarkstoreSafetyPar_PackhouseLine_substitute_link_Lot035"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_036",
            "lead_time_hrs_6_reefertrunkline",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "ExoticBerries_DarkstoreSafetyPar",
            96,
            2,
            1.6,
            97.0,
            "DarkstoreSafetyPar_ReeferTrunkLine_lead_time_hrs_6_Lot036"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_037",
            "morning_surge_wt_hyperlocaldarkstore",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "TableGrapes_DarkstoreSafetyPar",
            124,
            3,
            1.75,
            94.2,
            "DarkstoreSafetyPar_HyperlocalDarkStore_morning_surge_wt_Lot037"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_038",
            "expiry_spoil_trade_horecakitchensupply",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "HighOilGroundnut_DarkstoreSafetyPar",
            110,
            4,
            1.9,
            90.4,
            "DarkstoreSafetyPar_HorecaKitchenSupply_expiry_spoil_trade_Lot038"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_039",
            "auto_po_trigger_mandispotauction",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "LeafyGreens_DarkstoreSafetyPar",
            163,
            5,
            2.05,
            85.9,
            "DarkstoreSafetyPar_MandiSpotAuction_auto_po_trigger_Lot039"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_040",
            "substitute_link_pulpprocessingdiv",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "BasmatiPaddy_DarkstoreSafetyPar",
            226,
            1,
            1.0,
            81.4,
            "DarkstoreSafetyPar_PulpProcessingDiv_substitute_link_Lot040"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_041",
            "lead_time_hrs_6_villagecollection",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "ExoticBerries_DarkstoreSafetyPar",
            39,
            2,
            1.15,
            93.2,
            "DarkstoreSafetyPar_VillageCollection_lead_time_hrs_6_Lot041"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_042",
            "morning_surge_wt_hydrocoolingbay",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "TableGrapes_DarkstoreSafetyPar",
            57,
            3,
            1.3,
            97.0,
            "DarkstoreSafetyPar_HydroCoolingBay_morning_surge_wt_Lot042"
        ));
        return rows;
    }

    private static List<DarkstoreSafetyParControlSpec> loadColdTransitStageSpecs() {
        List<DarkstoreSafetyParControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_043",
            "expiry_spoil_trade_pulpprocessingdiv",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            125,
            4,
            1.45,
            91.6,
            "DarkstoreSafetyPar_PulpProcessingDiv_expiry_spoil_trade_Lot043"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_044",
            "auto_po_trigger_villagecollection",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            178,
            5,
            1.6,
            87.1,
            "DarkstoreSafetyPar_VillageCollection_auto_po_trigger_Lot044"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_045",
            "substitute_link_hydrocoolingbay",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            241,
            1,
            1.75,
            82.6,
            "DarkstoreSafetyPar_HydroCoolingBay_substitute_link_Lot045"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_046",
            "lead_time_hrs_6_controlledatmos",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            54,
            2,
            1.9,
            94.4,
            "DarkstoreSafetyPar_ControlledAtmos_lead_time_hrs_6_Lot046"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_047",
            "morning_surge_wt_citycrossdock",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            72,
            3,
            2.05,
            91.6,
            "DarkstoreSafetyPar_CityCrossDock_morning_surge_wt_Lot047"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_048",
            "expiry_spoil_trade_kiranamorningdrop",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            100,
            4,
            1.0,
            95.4,
            "DarkstoreSafetyPar_KiranaMorningDrop_expiry_spoil_trade_Lot048"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_049",
            "auto_po_trigger_directharvestbox",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            143,
            5,
            1.15,
            91.6,
            "DarkstoreSafetyPar_DirectHarvestBox_auto_po_trigger_Lot049"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_050",
            "substitute_link_exportphytolane",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            196,
            1,
            1.3,
            87.1,
            "DarkstoreSafetyPar_ExportPhytoLane_substitute_link_Lot050"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_051",
            "lead_time_hrs_6_foodbankrecovery",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            259,
            2,
            1.45,
            82.6,
            "DarkstoreSafetyPar_FoodBankRecovery_lead_time_hrs_6_Lot051"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_052",
            "morning_surge_wt_fpoaggregation",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            72,
            3,
            1.6,
            94.4,
            "DarkstoreSafetyPar_FpoAggregation_morning_surge_wt_Lot052"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_053",
            "expiry_spoil_trade_packhouseline",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            90,
            4,
            1.75,
            91.6,
            "DarkstoreSafetyPar_PackhouseLine_expiry_spoil_trade_Lot053"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_054",
            "auto_po_trigger_reefertrunkline",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            118,
            5,
            1.9,
            95.4,
            "DarkstoreSafetyPar_ReeferTrunkLine_auto_po_trigger_Lot054"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_055",
            "substitute_link_hyperlocaldarkstore",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            161,
            1,
            2.05,
            91.6,
            "DarkstoreSafetyPar_HyperlocalDarkStore_substitute_link_Lot055"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_056",
            "lead_time_hrs_6_horecakitchensupply",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            214,
            2,
            1.0,
            87.1,
            "DarkstoreSafetyPar_HorecaKitchenSupply_lead_time_hrs_6_Lot056"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_057",
            "morning_surge_wt_mandispotauction",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            220,
            3,
            1.15,
            82.6,
            "DarkstoreSafetyPar_MandiSpotAuction_morning_surge_wt_Lot057"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_058",
            "expiry_spoil_trade_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            33,
            4,
            1.3,
            94.4,
            "DarkstoreSafetyPar_PulpProcessingDiv_expiry_spoil_trade_Lot058"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_059",
            "auto_po_trigger_villagecollection",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            51,
            5,
            1.45,
            91.6,
            "DarkstoreSafetyPar_VillageCollection_auto_po_trigger_Lot059"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_060",
            "substitute_link_hydrocoolingbay",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            79,
            1,
            1.6,
            95.4,
            "DarkstoreSafetyPar_HydroCoolingBay_substitute_link_Lot060"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_061",
            "lead_time_hrs_6_controlledatmos",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            122,
            2,
            1.75,
            91.6,
            "DarkstoreSafetyPar_ControlledAtmos_lead_time_hrs_6_Lot061"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_062",
            "morning_surge_wt_citycrossdock",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            175,
            3,
            1.9,
            87.1,
            "DarkstoreSafetyPar_CityCrossDock_morning_surge_wt_Lot062"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_063",
            "expiry_spoil_trade_kiranamorningdrop",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            238,
            4,
            2.05,
            82.6,
            "DarkstoreSafetyPar_KiranaMorningDrop_expiry_spoil_trade_Lot063"
        ));
        return rows;
    }

    private static List<DarkstoreSafetyParControlSpec> loadDarkStoreStageSpecs() {
        List<DarkstoreSafetyParControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_064",
            "auto_po_trigger_controlledatmos",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "BasmatiPaddy_DarkstoreSafetyPar",
            66,
            5,
            1.0,
            92.8,
            "DarkstoreSafetyPar_ControlledAtmos_auto_po_trigger_Lot064"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_065",
            "substitute_link_citycrossdock",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "ExoticBerries_DarkstoreSafetyPar",
            94,
            1,
            1.15,
            89.4,
            "DarkstoreSafetyPar_CityCrossDock_substitute_link_Lot065"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_066",
            "lead_time_hrs_6_kiranamorningdrop",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "TableGrapes_DarkstoreSafetyPar",
            137,
            2,
            1.3,
            92.8,
            "DarkstoreSafetyPar_KiranaMorningDrop_lead_time_hrs_6_Lot066"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_067",
            "morning_surge_wt_directharvestbox",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "HighOilGroundnut_DarkstoreSafetyPar",
            190,
            3,
            1.45,
            88.3,
            "DarkstoreSafetyPar_DirectHarvestBox_morning_surge_wt_Lot067"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_068",
            "expiry_spoil_trade_exportphytolane",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "LeafyGreens_DarkstoreSafetyPar",
            253,
            4,
            1.6,
            83.8,
            "DarkstoreSafetyPar_ExportPhytoLane_expiry_spoil_trade_Lot068"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_069",
            "auto_po_trigger_foodbankrecovery",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "BasmatiPaddy_DarkstoreSafetyPar",
            66,
            5,
            1.75,
            95.6,
            "DarkstoreSafetyPar_FoodBankRecovery_auto_po_trigger_Lot069"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_070",
            "substitute_link_fpoaggregation",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "ExoticBerries_DarkstoreSafetyPar",
            84,
            1,
            1.9,
            92.8,
            "DarkstoreSafetyPar_FpoAggregation_substitute_link_Lot070"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_071",
            "lead_time_hrs_6_packhouseline",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "TableGrapes_DarkstoreSafetyPar",
            112,
            2,
            2.05,
            89.4,
            "DarkstoreSafetyPar_PackhouseLine_lead_time_hrs_6_Lot071"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_072",
            "morning_surge_wt_reefertrunkline",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "HighOilGroundnut_DarkstoreSafetyPar",
            155,
            3,
            1.0,
            92.8,
            "DarkstoreSafetyPar_ReeferTrunkLine_morning_surge_wt_Lot072"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_073",
            "expiry_spoil_trade_hyperlocaldarkstore",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "LeafyGreens_DarkstoreSafetyPar",
            208,
            4,
            1.15,
            88.3,
            "DarkstoreSafetyPar_HyperlocalDarkStore_expiry_spoil_trade_Lot073"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_074",
            "auto_po_trigger_horecakitchensupply",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "BasmatiPaddy_DarkstoreSafetyPar",
            271,
            5,
            1.3,
            83.8,
            "DarkstoreSafetyPar_HorecaKitchenSupply_auto_po_trigger_Lot074"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_075",
            "substitute_link_mandispotauction",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "ExoticBerries_DarkstoreSafetyPar",
            84,
            1,
            1.45,
            95.6,
            "DarkstoreSafetyPar_MandiSpotAuction_substitute_link_Lot075"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_076",
            "lead_time_hrs_6_pulpprocessingdiv",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "TableGrapes_DarkstoreSafetyPar",
            45,
            2,
            1.6,
            92.8,
            "DarkstoreSafetyPar_PulpProcessingDiv_lead_time_hrs_6_Lot076"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_077",
            "morning_surge_wt_villagecollection",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "HighOilGroundnut_DarkstoreSafetyPar",
            73,
            3,
            1.75,
            89.4,
            "DarkstoreSafetyPar_VillageCollection_morning_surge_wt_Lot077"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_078",
            "expiry_spoil_trade_hydrocoolingbay",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "LeafyGreens_DarkstoreSafetyPar",
            116,
            4,
            1.9,
            92.8,
            "DarkstoreSafetyPar_HydroCoolingBay_expiry_spoil_trade_Lot078"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_079",
            "auto_po_trigger_controlledatmos",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "BasmatiPaddy_DarkstoreSafetyPar",
            169,
            5,
            2.05,
            88.3,
            "DarkstoreSafetyPar_ControlledAtmos_auto_po_trigger_Lot079"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_080",
            "substitute_link_citycrossdock",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "ExoticBerries_DarkstoreSafetyPar",
            232,
            1,
            1.0,
            83.8,
            "DarkstoreSafetyPar_CityCrossDock_substitute_link_Lot080"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_081",
            "lead_time_hrs_6_kiranamorningdrop",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "TableGrapes_DarkstoreSafetyPar",
            45,
            2,
            1.15,
            95.6,
            "DarkstoreSafetyPar_KiranaMorningDrop_lead_time_hrs_6_Lot081"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_082",
            "morning_surge_wt_directharvestbox",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "HighOilGroundnut_DarkstoreSafetyPar",
            63,
            3,
            1.3,
            92.8,
            "DarkstoreSafetyPar_DirectHarvestBox_morning_surge_wt_Lot082"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_083",
            "expiry_spoil_trade_exportphytolane",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "LeafyGreens_DarkstoreSafetyPar",
            91,
            4,
            1.45,
            89.4,
            "DarkstoreSafetyPar_ExportPhytoLane_expiry_spoil_trade_Lot083"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_084",
            "auto_po_trigger_foodbankrecovery",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "BasmatiPaddy_DarkstoreSafetyPar",
            134,
            5,
            1.6,
            92.8,
            "DarkstoreSafetyPar_FoodBankRecovery_auto_po_trigger_Lot084"
        ));
        return rows;
    }

    private static List<DarkstoreSafetyParControlSpec> loadSettlementStageSpecs() {
        List<DarkstoreSafetyParControlSpec> rows = new ArrayList<>(22);
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_085",
            "substitute_link_directharvestbox",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            247,
            1,
            1.75,
            85.0,
            "DarkstoreSafetyPar_DirectHarvestBox_substitute_link_Lot085"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_086",
            "lead_time_hrs_6_exportphytolane",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            60,
            2,
            1.9,
            96.8,
            "DarkstoreSafetyPar_ExportPhytoLane_lead_time_hrs_6_Lot086"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_087",
            "morning_surge_wt_foodbankrecovery",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            78,
            3,
            2.05,
            94.0,
            "DarkstoreSafetyPar_FoodBankRecovery_morning_surge_wt_Lot087"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_088",
            "expiry_spoil_trade_fpoaggregation",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            106,
            4,
            1.0,
            90.6,
            "DarkstoreSafetyPar_FpoAggregation_expiry_spoil_trade_Lot088"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_089",
            "auto_po_trigger_packhouseline",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            149,
            5,
            1.15,
            86.8,
            "DarkstoreSafetyPar_PackhouseLine_auto_po_trigger_Lot089"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_090",
            "substitute_link_reefertrunkline",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            202,
            1,
            1.3,
            89.5,
            "DarkstoreSafetyPar_ReeferTrunkLine_substitute_link_Lot090"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_091",
            "lead_time_hrs_6_hyperlocaldarkstore",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            265,
            2,
            1.45,
            85.0,
            "DarkstoreSafetyPar_HyperlocalDarkStore_lead_time_hrs_6_Lot091"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_092",
            "morning_surge_wt_horecakitchensupply",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            78,
            3,
            1.6,
            96.8,
            "DarkstoreSafetyPar_HorecaKitchenSupply_morning_surge_wt_Lot092"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_093",
            "expiry_spoil_trade_mandispotauction",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            96,
            4,
            1.75,
            94.0,
            "DarkstoreSafetyPar_MandiSpotAuction_expiry_spoil_trade_Lot093"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_094",
            "auto_po_trigger_pulpprocessingdiv",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            124,
            5,
            1.9,
            90.6,
            "DarkstoreSafetyPar_PulpProcessingDiv_auto_po_trigger_Lot094"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_095",
            "substitute_link_villagecollection",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            110,
            1,
            2.05,
            86.8,
            "DarkstoreSafetyPar_VillageCollection_substitute_link_Lot095"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_096",
            "lead_time_hrs_6_hydrocoolingbay",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            163,
            2,
            1.0,
            89.5,
            "DarkstoreSafetyPar_HydroCoolingBay_lead_time_hrs_6_Lot096"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_097",
            "morning_surge_wt_controlledatmos",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            226,
            3,
            1.15,
            85.0,
            "DarkstoreSafetyPar_ControlledAtmos_morning_surge_wt_Lot097"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_098",
            "expiry_spoil_trade_citycrossdock",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            39,
            4,
            1.3,
            96.8,
            "DarkstoreSafetyPar_CityCrossDock_expiry_spoil_trade_Lot098"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_099",
            "auto_po_trigger_kiranamorningdrop",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            57,
            5,
            1.45,
            94.0,
            "DarkstoreSafetyPar_KiranaMorningDrop_auto_po_trigger_Lot099"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_100",
            "substitute_link_directharvestbox",
            "UPI_T1_SETTLE_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            85,
            1,
            1.6,
            90.6,
            "DarkstoreSafetyPar_DirectHarvestBox_substitute_link_Lot100"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_lead_time_hrs_6_101",
            "lead_time_hrs_6_exportphytolane",
            "IOT_LORA_POLL_DARKSTORESAFETYPAR",
            "SpiceCardamom_DarkstoreSafetyPar",
            128,
            2,
            1.75,
            86.8,
            "DarkstoreSafetyPar_ExportPhytoLane_lead_time_hrs_6_Lot101"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_morning_surge_wt_102",
            "morning_surge_wt_foodbankrecovery",
            "VRP_MILK_RUN_DARKSTORESAFETYPAR",
            "CitrusOrchards_DarkstoreSafetyPar",
            181,
            3,
            1.9,
            89.5,
            "DarkstoreSafetyPar_FoodBankRecovery_morning_surge_wt_Lot102"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_expiry_spoil_trade_103",
            "expiry_spoil_trade_fpoaggregation",
            "COA_MRL_ASSAY_DARKSTORESAFETYPAR",
            "A2DairyColdChain_DarkstoreSafetyPar",
            244,
            4,
            2.05,
            85.0,
            "DarkstoreSafetyPar_FpoAggregation_expiry_spoil_trade_Lot103"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_auto_po_trigger_104",
            "auto_po_trigger_packhouseline",
            "COLD_CHAIN_2_4C_DARKSTORESAFETYPAR",
            "SolanaceousVeg_DarkstoreSafetyPar",
            57,
            5,
            1.0,
            96.8,
            "DarkstoreSafetyPar_PackhouseLine_auto_po_trigger_Lot104"
        ));
        rows.add(new DarkstoreSafetyParControlSpec(
            "ac_darkstore_safety_par_substitute_link_105",
            "substitute_link_reefertrunkline",
            "FEFO_LOT_LOCK_DARKSTORESAFETYPAR",
            "DurumWheat_DarkstoreSafetyPar",
            75,
            1,
            1.15,
            94.0,
            "DarkstoreSafetyPar_ReeferTrunkLine_substitute_link_Lot105"
        ));
        return rows;
    }

    public double computeDarkstoreSafetyParLeadTimeHrs6YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreSafetyPar.lead_time_hrs_6");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreSafetyParMorningSurgeWtYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreSafetyPar.morning_surge_wt");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreSafetyParExpirySpoilTradeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreSafetyPar.expiry_spoil_trade");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreSafetyParAutoPoTriggerYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreSafetyPar.auto_po_trigger");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeDarkstoreSafetyParSubstituteLinkYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for DarkstoreSafetyPar.substitute_link");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
