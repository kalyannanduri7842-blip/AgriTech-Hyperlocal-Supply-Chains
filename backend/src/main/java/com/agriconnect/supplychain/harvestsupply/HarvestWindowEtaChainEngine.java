package com.agriconnect.supplychain.harvestsupply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HarvestWindowEtaChainEngine {

    public record HarvestWindowEtaControlSpec(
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

    public record HarvestWindowEtaComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<HarvestWindowEtaControlSpec> exceptionsFound
    ) {}

    private final Map<String, HarvestWindowEtaControlSpec> specLedger = new LinkedHashMap<>();

    public HarvestWindowEtaChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<HarvestWindowEtaControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public HarvestWindowEtaComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<HarvestWindowEtaControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new HarvestWindowEtaComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<HarvestWindowEtaControlSpec> loadHarvestStageSpecs() {
        List<HarvestWindowEtaControlSpec> rows = new ArrayList<>(22);
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_001",
            "flowering_to_pick_fpoaggregation",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            48,
            2,
            1.15,
            96.4,
            "HarvestWindowEta_FpoAggregation_flowering_to_pick_Lot001"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_002",
            "var_maturity_days_packhouseline",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            76,
            3,
            1.3,
            93.0,
            "HarvestWindowEta_PackhouseLine_var_maturity_days_Lot002"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_003",
            "labor_crew_book_reefertrunkline",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            119,
            4,
            1.45,
            89.2,
            "HarvestWindowEta_ReeferTrunkLine_labor_crew_book_Lot003"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_004",
            "reefer_slot_pin_hyperlocaldarkstore",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            172,
            5,
            1.6,
            84.7,
            "HarvestWindowEta_HyperlocalDarkStore_reefer_slot_pin_Lot004"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_005",
            "rain_harvest_shift_horecakitchensupply",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            235,
            1,
            1.75,
            80.2,
            "HarvestWindowEta_HorecaKitchenSupply_rain_harvest_shift_Lot005"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_006",
            "flowering_to_pick_mandispotauction",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            48,
            2,
            1.9,
            97.0,
            "HarvestWindowEta_MandiSpotAuction_flowering_to_pick_Lot006"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_007",
            "var_maturity_days_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            66,
            3,
            2.05,
            96.4,
            "HarvestWindowEta_PulpProcessingDiv_var_maturity_days_Lot007"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_008",
            "labor_crew_book_villagecollection",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            94,
            4,
            1.0,
            93.0,
            "HarvestWindowEta_VillageCollection_labor_crew_book_Lot008"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_009",
            "reefer_slot_pin_hydrocoolingbay",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            137,
            5,
            1.15,
            89.2,
            "HarvestWindowEta_HydroCoolingBay_reefer_slot_pin_Lot009"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_010",
            "rain_harvest_shift_controlledatmos",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            190,
            1,
            1.3,
            84.7,
            "HarvestWindowEta_ControlledAtmos_rain_harvest_shift_Lot010"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_011",
            "flowering_to_pick_citycrossdock",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            253,
            2,
            1.45,
            80.2,
            "HarvestWindowEta_CityCrossDock_flowering_to_pick_Lot011"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_012",
            "var_maturity_days_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            66,
            3,
            1.6,
            97.0,
            "HarvestWindowEta_KiranaMorningDrop_var_maturity_days_Lot012"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_013",
            "labor_crew_book_directharvestbox",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            84,
            4,
            1.75,
            96.4,
            "HarvestWindowEta_DirectHarvestBox_labor_crew_book_Lot013"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_014",
            "reefer_slot_pin_exportphytolane",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            112,
            5,
            1.9,
            93.0,
            "HarvestWindowEta_ExportPhytoLane_reefer_slot_pin_Lot014"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_015",
            "rain_harvest_shift_foodbankrecovery",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            155,
            1,
            2.05,
            89.2,
            "HarvestWindowEta_FoodBankRecovery_rain_harvest_shift_Lot015"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_016",
            "flowering_to_pick_fpoaggregation",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            208,
            2,
            1.0,
            84.7,
            "HarvestWindowEta_FpoAggregation_flowering_to_pick_Lot016"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_017",
            "var_maturity_days_packhouseline",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            271,
            3,
            1.15,
            80.2,
            "HarvestWindowEta_PackhouseLine_var_maturity_days_Lot017"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_018",
            "labor_crew_book_reefertrunkline",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            84,
            4,
            1.3,
            97.0,
            "HarvestWindowEta_ReeferTrunkLine_labor_crew_book_Lot018"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_019",
            "reefer_slot_pin_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            45,
            5,
            1.45,
            96.4,
            "HarvestWindowEta_HyperlocalDarkStore_reefer_slot_pin_Lot019"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_020",
            "rain_harvest_shift_horecakitchensupply",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            73,
            1,
            1.6,
            93.0,
            "HarvestWindowEta_HorecaKitchenSupply_rain_harvest_shift_Lot020"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_021",
            "flowering_to_pick_mandispotauction",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            116,
            2,
            1.75,
            89.2,
            "HarvestWindowEta_MandiSpotAuction_flowering_to_pick_Lot021"
        ));
        return rows;
    }

    private static List<HarvestWindowEtaControlSpec> loadSortingStageSpecs() {
        List<HarvestWindowEtaControlSpec> rows = new ArrayList<>(22);
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_022",
            "var_maturity_days_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "TableGrapes_HarvestWindowEta",
            229,
            3,
            1.9,
            81.4,
            "HarvestWindowEta_HyperlocalDarkStore_var_maturity_days_Lot022"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_023",
            "labor_crew_book_horecakitchensupply",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "HighOilGroundnut_HarvestWindowEta",
            42,
            4,
            2.05,
            93.2,
            "HarvestWindowEta_HorecaKitchenSupply_labor_crew_book_Lot023"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_024",
            "reefer_slot_pin_mandispotauction",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "LeafyGreens_HarvestWindowEta",
            60,
            5,
            1.0,
            97.0,
            "HarvestWindowEta_MandiSpotAuction_reefer_slot_pin_Lot024"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_025",
            "rain_harvest_shift_pulpprocessingdiv",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "BasmatiPaddy_HarvestWindowEta",
            88,
            1,
            1.15,
            94.2,
            "HarvestWindowEta_PulpProcessingDiv_rain_harvest_shift_Lot025"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_026",
            "flowering_to_pick_villagecollection",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "ExoticBerries_HarvestWindowEta",
            131,
            2,
            1.3,
            90.4,
            "HarvestWindowEta_VillageCollection_flowering_to_pick_Lot026"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_027",
            "var_maturity_days_hydrocoolingbay",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "TableGrapes_HarvestWindowEta",
            184,
            3,
            1.45,
            85.9,
            "HarvestWindowEta_HydroCoolingBay_var_maturity_days_Lot027"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_028",
            "labor_crew_book_controlledatmos",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "HighOilGroundnut_HarvestWindowEta",
            247,
            4,
            1.6,
            81.4,
            "HarvestWindowEta_ControlledAtmos_labor_crew_book_Lot028"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_029",
            "reefer_slot_pin_citycrossdock",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "LeafyGreens_HarvestWindowEta",
            60,
            5,
            1.75,
            93.2,
            "HarvestWindowEta_CityCrossDock_reefer_slot_pin_Lot029"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_030",
            "rain_harvest_shift_kiranamorningdrop",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "BasmatiPaddy_HarvestWindowEta",
            78,
            1,
            1.9,
            97.0,
            "HarvestWindowEta_KiranaMorningDrop_rain_harvest_shift_Lot030"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_031",
            "flowering_to_pick_directharvestbox",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "ExoticBerries_HarvestWindowEta",
            106,
            2,
            2.05,
            94.2,
            "HarvestWindowEta_DirectHarvestBox_flowering_to_pick_Lot031"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_032",
            "var_maturity_days_exportphytolane",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "TableGrapes_HarvestWindowEta",
            149,
            3,
            1.0,
            90.4,
            "HarvestWindowEta_ExportPhytoLane_var_maturity_days_Lot032"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_033",
            "labor_crew_book_foodbankrecovery",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "HighOilGroundnut_HarvestWindowEta",
            202,
            4,
            1.15,
            85.9,
            "HarvestWindowEta_FoodBankRecovery_labor_crew_book_Lot033"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_034",
            "reefer_slot_pin_fpoaggregation",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "LeafyGreens_HarvestWindowEta",
            265,
            5,
            1.3,
            81.4,
            "HarvestWindowEta_FpoAggregation_reefer_slot_pin_Lot034"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_035",
            "rain_harvest_shift_packhouseline",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "BasmatiPaddy_HarvestWindowEta",
            78,
            1,
            1.45,
            93.2,
            "HarvestWindowEta_PackhouseLine_rain_harvest_shift_Lot035"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_036",
            "flowering_to_pick_reefertrunkline",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "ExoticBerries_HarvestWindowEta",
            96,
            2,
            1.6,
            97.0,
            "HarvestWindowEta_ReeferTrunkLine_flowering_to_pick_Lot036"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_037",
            "var_maturity_days_hyperlocaldarkstore",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "TableGrapes_HarvestWindowEta",
            124,
            3,
            1.75,
            94.2,
            "HarvestWindowEta_HyperlocalDarkStore_var_maturity_days_Lot037"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_038",
            "labor_crew_book_horecakitchensupply",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "HighOilGroundnut_HarvestWindowEta",
            110,
            4,
            1.9,
            90.4,
            "HarvestWindowEta_HorecaKitchenSupply_labor_crew_book_Lot038"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_039",
            "reefer_slot_pin_mandispotauction",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "LeafyGreens_HarvestWindowEta",
            163,
            5,
            2.05,
            85.9,
            "HarvestWindowEta_MandiSpotAuction_reefer_slot_pin_Lot039"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_040",
            "rain_harvest_shift_pulpprocessingdiv",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "BasmatiPaddy_HarvestWindowEta",
            226,
            1,
            1.0,
            81.4,
            "HarvestWindowEta_PulpProcessingDiv_rain_harvest_shift_Lot040"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_041",
            "flowering_to_pick_villagecollection",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "ExoticBerries_HarvestWindowEta",
            39,
            2,
            1.15,
            93.2,
            "HarvestWindowEta_VillageCollection_flowering_to_pick_Lot041"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_042",
            "var_maturity_days_hydrocoolingbay",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "TableGrapes_HarvestWindowEta",
            57,
            3,
            1.3,
            97.0,
            "HarvestWindowEta_HydroCoolingBay_var_maturity_days_Lot042"
        ));
        return rows;
    }

    private static List<HarvestWindowEtaControlSpec> loadColdTransitStageSpecs() {
        List<HarvestWindowEtaControlSpec> rows = new ArrayList<>(22);
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_043",
            "labor_crew_book_pulpprocessingdiv",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            125,
            4,
            1.45,
            91.6,
            "HarvestWindowEta_PulpProcessingDiv_labor_crew_book_Lot043"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_044",
            "reefer_slot_pin_villagecollection",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            178,
            5,
            1.6,
            87.1,
            "HarvestWindowEta_VillageCollection_reefer_slot_pin_Lot044"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_045",
            "rain_harvest_shift_hydrocoolingbay",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            241,
            1,
            1.75,
            82.6,
            "HarvestWindowEta_HydroCoolingBay_rain_harvest_shift_Lot045"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_046",
            "flowering_to_pick_controlledatmos",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            54,
            2,
            1.9,
            94.4,
            "HarvestWindowEta_ControlledAtmos_flowering_to_pick_Lot046"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_047",
            "var_maturity_days_citycrossdock",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            72,
            3,
            2.05,
            91.6,
            "HarvestWindowEta_CityCrossDock_var_maturity_days_Lot047"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_048",
            "labor_crew_book_kiranamorningdrop",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            100,
            4,
            1.0,
            95.4,
            "HarvestWindowEta_KiranaMorningDrop_labor_crew_book_Lot048"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_049",
            "reefer_slot_pin_directharvestbox",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            143,
            5,
            1.15,
            91.6,
            "HarvestWindowEta_DirectHarvestBox_reefer_slot_pin_Lot049"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_050",
            "rain_harvest_shift_exportphytolane",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            196,
            1,
            1.3,
            87.1,
            "HarvestWindowEta_ExportPhytoLane_rain_harvest_shift_Lot050"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_051",
            "flowering_to_pick_foodbankrecovery",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            259,
            2,
            1.45,
            82.6,
            "HarvestWindowEta_FoodBankRecovery_flowering_to_pick_Lot051"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_052",
            "var_maturity_days_fpoaggregation",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            72,
            3,
            1.6,
            94.4,
            "HarvestWindowEta_FpoAggregation_var_maturity_days_Lot052"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_053",
            "labor_crew_book_packhouseline",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            90,
            4,
            1.75,
            91.6,
            "HarvestWindowEta_PackhouseLine_labor_crew_book_Lot053"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_054",
            "reefer_slot_pin_reefertrunkline",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            118,
            5,
            1.9,
            95.4,
            "HarvestWindowEta_ReeferTrunkLine_reefer_slot_pin_Lot054"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_055",
            "rain_harvest_shift_hyperlocaldarkstore",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            161,
            1,
            2.05,
            91.6,
            "HarvestWindowEta_HyperlocalDarkStore_rain_harvest_shift_Lot055"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_056",
            "flowering_to_pick_horecakitchensupply",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            214,
            2,
            1.0,
            87.1,
            "HarvestWindowEta_HorecaKitchenSupply_flowering_to_pick_Lot056"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_057",
            "var_maturity_days_mandispotauction",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            220,
            3,
            1.15,
            82.6,
            "HarvestWindowEta_MandiSpotAuction_var_maturity_days_Lot057"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_058",
            "labor_crew_book_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            33,
            4,
            1.3,
            94.4,
            "HarvestWindowEta_PulpProcessingDiv_labor_crew_book_Lot058"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_059",
            "reefer_slot_pin_villagecollection",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            51,
            5,
            1.45,
            91.6,
            "HarvestWindowEta_VillageCollection_reefer_slot_pin_Lot059"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_060",
            "rain_harvest_shift_hydrocoolingbay",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            79,
            1,
            1.6,
            95.4,
            "HarvestWindowEta_HydroCoolingBay_rain_harvest_shift_Lot060"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_061",
            "flowering_to_pick_controlledatmos",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            122,
            2,
            1.75,
            91.6,
            "HarvestWindowEta_ControlledAtmos_flowering_to_pick_Lot061"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_062",
            "var_maturity_days_citycrossdock",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            175,
            3,
            1.9,
            87.1,
            "HarvestWindowEta_CityCrossDock_var_maturity_days_Lot062"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_063",
            "labor_crew_book_kiranamorningdrop",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            238,
            4,
            2.05,
            82.6,
            "HarvestWindowEta_KiranaMorningDrop_labor_crew_book_Lot063"
        ));
        return rows;
    }

    private static List<HarvestWindowEtaControlSpec> loadDarkStoreStageSpecs() {
        List<HarvestWindowEtaControlSpec> rows = new ArrayList<>(22);
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_064",
            "reefer_slot_pin_controlledatmos",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "BasmatiPaddy_HarvestWindowEta",
            66,
            5,
            1.0,
            92.8,
            "HarvestWindowEta_ControlledAtmos_reefer_slot_pin_Lot064"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_065",
            "rain_harvest_shift_citycrossdock",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "ExoticBerries_HarvestWindowEta",
            94,
            1,
            1.15,
            89.4,
            "HarvestWindowEta_CityCrossDock_rain_harvest_shift_Lot065"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_066",
            "flowering_to_pick_kiranamorningdrop",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "TableGrapes_HarvestWindowEta",
            137,
            2,
            1.3,
            92.8,
            "HarvestWindowEta_KiranaMorningDrop_flowering_to_pick_Lot066"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_067",
            "var_maturity_days_directharvestbox",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "HighOilGroundnut_HarvestWindowEta",
            190,
            3,
            1.45,
            88.3,
            "HarvestWindowEta_DirectHarvestBox_var_maturity_days_Lot067"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_068",
            "labor_crew_book_exportphytolane",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "LeafyGreens_HarvestWindowEta",
            253,
            4,
            1.6,
            83.8,
            "HarvestWindowEta_ExportPhytoLane_labor_crew_book_Lot068"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_069",
            "reefer_slot_pin_foodbankrecovery",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "BasmatiPaddy_HarvestWindowEta",
            66,
            5,
            1.75,
            95.6,
            "HarvestWindowEta_FoodBankRecovery_reefer_slot_pin_Lot069"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_070",
            "rain_harvest_shift_fpoaggregation",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "ExoticBerries_HarvestWindowEta",
            84,
            1,
            1.9,
            92.8,
            "HarvestWindowEta_FpoAggregation_rain_harvest_shift_Lot070"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_071",
            "flowering_to_pick_packhouseline",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "TableGrapes_HarvestWindowEta",
            112,
            2,
            2.05,
            89.4,
            "HarvestWindowEta_PackhouseLine_flowering_to_pick_Lot071"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_072",
            "var_maturity_days_reefertrunkline",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "HighOilGroundnut_HarvestWindowEta",
            155,
            3,
            1.0,
            92.8,
            "HarvestWindowEta_ReeferTrunkLine_var_maturity_days_Lot072"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_073",
            "labor_crew_book_hyperlocaldarkstore",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "LeafyGreens_HarvestWindowEta",
            208,
            4,
            1.15,
            88.3,
            "HarvestWindowEta_HyperlocalDarkStore_labor_crew_book_Lot073"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_074",
            "reefer_slot_pin_horecakitchensupply",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "BasmatiPaddy_HarvestWindowEta",
            271,
            5,
            1.3,
            83.8,
            "HarvestWindowEta_HorecaKitchenSupply_reefer_slot_pin_Lot074"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_075",
            "rain_harvest_shift_mandispotauction",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "ExoticBerries_HarvestWindowEta",
            84,
            1,
            1.45,
            95.6,
            "HarvestWindowEta_MandiSpotAuction_rain_harvest_shift_Lot075"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_076",
            "flowering_to_pick_pulpprocessingdiv",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "TableGrapes_HarvestWindowEta",
            45,
            2,
            1.6,
            92.8,
            "HarvestWindowEta_PulpProcessingDiv_flowering_to_pick_Lot076"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_077",
            "var_maturity_days_villagecollection",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "HighOilGroundnut_HarvestWindowEta",
            73,
            3,
            1.75,
            89.4,
            "HarvestWindowEta_VillageCollection_var_maturity_days_Lot077"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_078",
            "labor_crew_book_hydrocoolingbay",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "LeafyGreens_HarvestWindowEta",
            116,
            4,
            1.9,
            92.8,
            "HarvestWindowEta_HydroCoolingBay_labor_crew_book_Lot078"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_079",
            "reefer_slot_pin_controlledatmos",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "BasmatiPaddy_HarvestWindowEta",
            169,
            5,
            2.05,
            88.3,
            "HarvestWindowEta_ControlledAtmos_reefer_slot_pin_Lot079"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_080",
            "rain_harvest_shift_citycrossdock",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "ExoticBerries_HarvestWindowEta",
            232,
            1,
            1.0,
            83.8,
            "HarvestWindowEta_CityCrossDock_rain_harvest_shift_Lot080"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_081",
            "flowering_to_pick_kiranamorningdrop",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "TableGrapes_HarvestWindowEta",
            45,
            2,
            1.15,
            95.6,
            "HarvestWindowEta_KiranaMorningDrop_flowering_to_pick_Lot081"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_082",
            "var_maturity_days_directharvestbox",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "HighOilGroundnut_HarvestWindowEta",
            63,
            3,
            1.3,
            92.8,
            "HarvestWindowEta_DirectHarvestBox_var_maturity_days_Lot082"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_083",
            "labor_crew_book_exportphytolane",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "LeafyGreens_HarvestWindowEta",
            91,
            4,
            1.45,
            89.4,
            "HarvestWindowEta_ExportPhytoLane_labor_crew_book_Lot083"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_084",
            "reefer_slot_pin_foodbankrecovery",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "BasmatiPaddy_HarvestWindowEta",
            134,
            5,
            1.6,
            92.8,
            "HarvestWindowEta_FoodBankRecovery_reefer_slot_pin_Lot084"
        ));
        return rows;
    }

    private static List<HarvestWindowEtaControlSpec> loadSettlementStageSpecs() {
        List<HarvestWindowEtaControlSpec> rows = new ArrayList<>(22);
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_085",
            "rain_harvest_shift_directharvestbox",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            247,
            1,
            1.75,
            85.0,
            "HarvestWindowEta_DirectHarvestBox_rain_harvest_shift_Lot085"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_086",
            "flowering_to_pick_exportphytolane",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            60,
            2,
            1.9,
            96.8,
            "HarvestWindowEta_ExportPhytoLane_flowering_to_pick_Lot086"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_087",
            "var_maturity_days_foodbankrecovery",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            78,
            3,
            2.05,
            94.0,
            "HarvestWindowEta_FoodBankRecovery_var_maturity_days_Lot087"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_088",
            "labor_crew_book_fpoaggregation",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            106,
            4,
            1.0,
            90.6,
            "HarvestWindowEta_FpoAggregation_labor_crew_book_Lot088"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_089",
            "reefer_slot_pin_packhouseline",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            149,
            5,
            1.15,
            86.8,
            "HarvestWindowEta_PackhouseLine_reefer_slot_pin_Lot089"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_090",
            "rain_harvest_shift_reefertrunkline",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            202,
            1,
            1.3,
            89.5,
            "HarvestWindowEta_ReeferTrunkLine_rain_harvest_shift_Lot090"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_091",
            "flowering_to_pick_hyperlocaldarkstore",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            265,
            2,
            1.45,
            85.0,
            "HarvestWindowEta_HyperlocalDarkStore_flowering_to_pick_Lot091"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_092",
            "var_maturity_days_horecakitchensupply",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            78,
            3,
            1.6,
            96.8,
            "HarvestWindowEta_HorecaKitchenSupply_var_maturity_days_Lot092"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_093",
            "labor_crew_book_mandispotauction",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            96,
            4,
            1.75,
            94.0,
            "HarvestWindowEta_MandiSpotAuction_labor_crew_book_Lot093"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_094",
            "reefer_slot_pin_pulpprocessingdiv",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            124,
            5,
            1.9,
            90.6,
            "HarvestWindowEta_PulpProcessingDiv_reefer_slot_pin_Lot094"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_095",
            "rain_harvest_shift_villagecollection",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            110,
            1,
            2.05,
            86.8,
            "HarvestWindowEta_VillageCollection_rain_harvest_shift_Lot095"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_096",
            "flowering_to_pick_hydrocoolingbay",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            163,
            2,
            1.0,
            89.5,
            "HarvestWindowEta_HydroCoolingBay_flowering_to_pick_Lot096"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_097",
            "var_maturity_days_controlledatmos",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            226,
            3,
            1.15,
            85.0,
            "HarvestWindowEta_ControlledAtmos_var_maturity_days_Lot097"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_098",
            "labor_crew_book_citycrossdock",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            39,
            4,
            1.3,
            96.8,
            "HarvestWindowEta_CityCrossDock_labor_crew_book_Lot098"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_099",
            "reefer_slot_pin_kiranamorningdrop",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            57,
            5,
            1.45,
            94.0,
            "HarvestWindowEta_KiranaMorningDrop_reefer_slot_pin_Lot099"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_100",
            "rain_harvest_shift_directharvestbox",
            "UPI_T1_SETTLE_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            85,
            1,
            1.6,
            90.6,
            "HarvestWindowEta_DirectHarvestBox_rain_harvest_shift_Lot100"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_flowering_to_pick_101",
            "flowering_to_pick_exportphytolane",
            "IOT_LORA_POLL_HARVESTWINDOWETA",
            "SpiceCardamom_HarvestWindowEta",
            128,
            2,
            1.75,
            86.8,
            "HarvestWindowEta_ExportPhytoLane_flowering_to_pick_Lot101"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_var_maturity_days_102",
            "var_maturity_days_foodbankrecovery",
            "VRP_MILK_RUN_HARVESTWINDOWETA",
            "CitrusOrchards_HarvestWindowEta",
            181,
            3,
            1.9,
            89.5,
            "HarvestWindowEta_FoodBankRecovery_var_maturity_days_Lot102"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_labor_crew_book_103",
            "labor_crew_book_fpoaggregation",
            "COA_MRL_ASSAY_HARVESTWINDOWETA",
            "A2DairyColdChain_HarvestWindowEta",
            244,
            4,
            2.05,
            85.0,
            "HarvestWindowEta_FpoAggregation_labor_crew_book_Lot103"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_reefer_slot_pin_104",
            "reefer_slot_pin_packhouseline",
            "COLD_CHAIN_2_4C_HARVESTWINDOWETA",
            "SolanaceousVeg_HarvestWindowEta",
            57,
            5,
            1.0,
            96.8,
            "HarvestWindowEta_PackhouseLine_reefer_slot_pin_Lot104"
        ));
        rows.add(new HarvestWindowEtaControlSpec(
            "ac_harvest_window_eta_rain_harvest_shift_105",
            "rain_harvest_shift_reefertrunkline",
            "FEFO_LOT_LOCK_HARVESTWINDOWETA",
            "DurumWheat_HarvestWindowEta",
            75,
            1,
            1.15,
            94.0,
            "HarvestWindowEta_ReeferTrunkLine_rain_harvest_shift_Lot105"
        ));
        return rows;
    }

    public double computeHarvestWindowEtaFloweringToPickYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HarvestWindowEta.flowering_to_pick");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHarvestWindowEtaVarMaturityDaysYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HarvestWindowEta.var_maturity_days");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHarvestWindowEtaLaborCrewBookYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HarvestWindowEta.labor_crew_book");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHarvestWindowEtaReeferSlotPinYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HarvestWindowEta.reefer_slot_pin");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeHarvestWindowEtaRainHarvestShiftYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for HarvestWindowEta.rain_harvest_shift");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
