package com.agriconnect.supplychain.parametricrisk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TransitSpoilageInsChainEngine {

    public record TransitSpoilageInsControlSpec(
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

    public record TransitSpoilageInsComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<TransitSpoilageInsControlSpec> exceptionsFound
    ) {}

    private final Map<String, TransitSpoilageInsControlSpec> specLedger = new LinkedHashMap<>();

    public TransitSpoilageInsChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<TransitSpoilageInsControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public TransitSpoilageInsComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<TransitSpoilageInsControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new TransitSpoilageInsComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<TransitSpoilageInsControlSpec> loadHarvestStageSpecs() {
        List<TransitSpoilageInsControlSpec> rows = new ArrayList<>(22);
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_001",
            "reefer_fail_claim_fpoaggregation",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            48,
            2,
            1.15,
            96.4,
            "TransitSpoilageIns_FpoAggregation_reefer_fail_claim_Lot001"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_002",
            "highway_block_48h_packhouseline",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            76,
            3,
            1.3,
            93.0,
            "TransitSpoilageIns_PackhouseLine_highway_block_48h_Lot002"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_003",
            "surveyor_photo_pin_reefertrunkline",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            119,
            4,
            1.45,
            89.2,
            "TransitSpoilageIns_ReeferTrunkLine_surveyor_photo_pin_Lot003"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_004",
            "salvage_pulp_offset_hyperlocaldarkstore",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            172,
            5,
            1.6,
            84.7,
            "TransitSpoilageIns_HyperlocalDarkStore_salvage_pulp_offset_Lot004"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_005",
            "carrier_subrogat_horecakitchensupply",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            235,
            1,
            1.75,
            80.2,
            "TransitSpoilageIns_HorecaKitchenSupply_carrier_subrogat_Lot005"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_006",
            "reefer_fail_claim_mandispotauction",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            48,
            2,
            1.9,
            97.0,
            "TransitSpoilageIns_MandiSpotAuction_reefer_fail_claim_Lot006"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_007",
            "highway_block_48h_pulpprocessingdiv",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            66,
            3,
            2.05,
            96.4,
            "TransitSpoilageIns_PulpProcessingDiv_highway_block_48h_Lot007"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_008",
            "surveyor_photo_pin_villagecollection",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            94,
            4,
            1.0,
            93.0,
            "TransitSpoilageIns_VillageCollection_surveyor_photo_pin_Lot008"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_009",
            "salvage_pulp_offset_hydrocoolingbay",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            137,
            5,
            1.15,
            89.2,
            "TransitSpoilageIns_HydroCoolingBay_salvage_pulp_offset_Lot009"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_010",
            "carrier_subrogat_controlledatmos",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            190,
            1,
            1.3,
            84.7,
            "TransitSpoilageIns_ControlledAtmos_carrier_subrogat_Lot010"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_011",
            "reefer_fail_claim_citycrossdock",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            253,
            2,
            1.45,
            80.2,
            "TransitSpoilageIns_CityCrossDock_reefer_fail_claim_Lot011"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_012",
            "highway_block_48h_kiranamorningdrop",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            66,
            3,
            1.6,
            97.0,
            "TransitSpoilageIns_KiranaMorningDrop_highway_block_48h_Lot012"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_013",
            "surveyor_photo_pin_directharvestbox",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            84,
            4,
            1.75,
            96.4,
            "TransitSpoilageIns_DirectHarvestBox_surveyor_photo_pin_Lot013"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_014",
            "salvage_pulp_offset_exportphytolane",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            112,
            5,
            1.9,
            93.0,
            "TransitSpoilageIns_ExportPhytoLane_salvage_pulp_offset_Lot014"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_015",
            "carrier_subrogat_foodbankrecovery",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            155,
            1,
            2.05,
            89.2,
            "TransitSpoilageIns_FoodBankRecovery_carrier_subrogat_Lot015"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_016",
            "reefer_fail_claim_fpoaggregation",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            208,
            2,
            1.0,
            84.7,
            "TransitSpoilageIns_FpoAggregation_reefer_fail_claim_Lot016"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_017",
            "highway_block_48h_packhouseline",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            271,
            3,
            1.15,
            80.2,
            "TransitSpoilageIns_PackhouseLine_highway_block_48h_Lot017"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_018",
            "surveyor_photo_pin_reefertrunkline",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            84,
            4,
            1.3,
            97.0,
            "TransitSpoilageIns_ReeferTrunkLine_surveyor_photo_pin_Lot018"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_019",
            "salvage_pulp_offset_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            45,
            5,
            1.45,
            96.4,
            "TransitSpoilageIns_HyperlocalDarkStore_salvage_pulp_offset_Lot019"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_020",
            "carrier_subrogat_horecakitchensupply",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            73,
            1,
            1.6,
            93.0,
            "TransitSpoilageIns_HorecaKitchenSupply_carrier_subrogat_Lot020"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_021",
            "reefer_fail_claim_mandispotauction",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            116,
            2,
            1.75,
            89.2,
            "TransitSpoilageIns_MandiSpotAuction_reefer_fail_claim_Lot021"
        ));
        return rows;
    }

    private static List<TransitSpoilageInsControlSpec> loadSortingStageSpecs() {
        List<TransitSpoilageInsControlSpec> rows = new ArrayList<>(22);
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_022",
            "highway_block_48h_hyperlocaldarkstore",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "TableGrapes_TransitSpoilageIns",
            229,
            3,
            1.9,
            81.4,
            "TransitSpoilageIns_HyperlocalDarkStore_highway_block_48h_Lot022"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_023",
            "surveyor_photo_pin_horecakitchensupply",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "HighOilGroundnut_TransitSpoilageIns",
            42,
            4,
            2.05,
            93.2,
            "TransitSpoilageIns_HorecaKitchenSupply_surveyor_photo_pin_Lot023"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_024",
            "salvage_pulp_offset_mandispotauction",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "LeafyGreens_TransitSpoilageIns",
            60,
            5,
            1.0,
            97.0,
            "TransitSpoilageIns_MandiSpotAuction_salvage_pulp_offset_Lot024"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_025",
            "carrier_subrogat_pulpprocessingdiv",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "BasmatiPaddy_TransitSpoilageIns",
            88,
            1,
            1.15,
            94.2,
            "TransitSpoilageIns_PulpProcessingDiv_carrier_subrogat_Lot025"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_026",
            "reefer_fail_claim_villagecollection",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "ExoticBerries_TransitSpoilageIns",
            131,
            2,
            1.3,
            90.4,
            "TransitSpoilageIns_VillageCollection_reefer_fail_claim_Lot026"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_027",
            "highway_block_48h_hydrocoolingbay",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "TableGrapes_TransitSpoilageIns",
            184,
            3,
            1.45,
            85.9,
            "TransitSpoilageIns_HydroCoolingBay_highway_block_48h_Lot027"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_028",
            "surveyor_photo_pin_controlledatmos",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "HighOilGroundnut_TransitSpoilageIns",
            247,
            4,
            1.6,
            81.4,
            "TransitSpoilageIns_ControlledAtmos_surveyor_photo_pin_Lot028"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_029",
            "salvage_pulp_offset_citycrossdock",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "LeafyGreens_TransitSpoilageIns",
            60,
            5,
            1.75,
            93.2,
            "TransitSpoilageIns_CityCrossDock_salvage_pulp_offset_Lot029"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_030",
            "carrier_subrogat_kiranamorningdrop",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "BasmatiPaddy_TransitSpoilageIns",
            78,
            1,
            1.9,
            97.0,
            "TransitSpoilageIns_KiranaMorningDrop_carrier_subrogat_Lot030"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_031",
            "reefer_fail_claim_directharvestbox",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "ExoticBerries_TransitSpoilageIns",
            106,
            2,
            2.05,
            94.2,
            "TransitSpoilageIns_DirectHarvestBox_reefer_fail_claim_Lot031"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_032",
            "highway_block_48h_exportphytolane",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "TableGrapes_TransitSpoilageIns",
            149,
            3,
            1.0,
            90.4,
            "TransitSpoilageIns_ExportPhytoLane_highway_block_48h_Lot032"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_033",
            "surveyor_photo_pin_foodbankrecovery",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "HighOilGroundnut_TransitSpoilageIns",
            202,
            4,
            1.15,
            85.9,
            "TransitSpoilageIns_FoodBankRecovery_surveyor_photo_pin_Lot033"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_034",
            "salvage_pulp_offset_fpoaggregation",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "LeafyGreens_TransitSpoilageIns",
            265,
            5,
            1.3,
            81.4,
            "TransitSpoilageIns_FpoAggregation_salvage_pulp_offset_Lot034"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_035",
            "carrier_subrogat_packhouseline",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "BasmatiPaddy_TransitSpoilageIns",
            78,
            1,
            1.45,
            93.2,
            "TransitSpoilageIns_PackhouseLine_carrier_subrogat_Lot035"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_036",
            "reefer_fail_claim_reefertrunkline",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "ExoticBerries_TransitSpoilageIns",
            96,
            2,
            1.6,
            97.0,
            "TransitSpoilageIns_ReeferTrunkLine_reefer_fail_claim_Lot036"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_037",
            "highway_block_48h_hyperlocaldarkstore",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "TableGrapes_TransitSpoilageIns",
            124,
            3,
            1.75,
            94.2,
            "TransitSpoilageIns_HyperlocalDarkStore_highway_block_48h_Lot037"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_038",
            "surveyor_photo_pin_horecakitchensupply",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "HighOilGroundnut_TransitSpoilageIns",
            110,
            4,
            1.9,
            90.4,
            "TransitSpoilageIns_HorecaKitchenSupply_surveyor_photo_pin_Lot038"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_039",
            "salvage_pulp_offset_mandispotauction",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "LeafyGreens_TransitSpoilageIns",
            163,
            5,
            2.05,
            85.9,
            "TransitSpoilageIns_MandiSpotAuction_salvage_pulp_offset_Lot039"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_040",
            "carrier_subrogat_pulpprocessingdiv",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "BasmatiPaddy_TransitSpoilageIns",
            226,
            1,
            1.0,
            81.4,
            "TransitSpoilageIns_PulpProcessingDiv_carrier_subrogat_Lot040"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_041",
            "reefer_fail_claim_villagecollection",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "ExoticBerries_TransitSpoilageIns",
            39,
            2,
            1.15,
            93.2,
            "TransitSpoilageIns_VillageCollection_reefer_fail_claim_Lot041"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_042",
            "highway_block_48h_hydrocoolingbay",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "TableGrapes_TransitSpoilageIns",
            57,
            3,
            1.3,
            97.0,
            "TransitSpoilageIns_HydroCoolingBay_highway_block_48h_Lot042"
        ));
        return rows;
    }

    private static List<TransitSpoilageInsControlSpec> loadColdTransitStageSpecs() {
        List<TransitSpoilageInsControlSpec> rows = new ArrayList<>(22);
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_043",
            "surveyor_photo_pin_pulpprocessingdiv",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            125,
            4,
            1.45,
            91.6,
            "TransitSpoilageIns_PulpProcessingDiv_surveyor_photo_pin_Lot043"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_044",
            "salvage_pulp_offset_villagecollection",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            178,
            5,
            1.6,
            87.1,
            "TransitSpoilageIns_VillageCollection_salvage_pulp_offset_Lot044"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_045",
            "carrier_subrogat_hydrocoolingbay",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            241,
            1,
            1.75,
            82.6,
            "TransitSpoilageIns_HydroCoolingBay_carrier_subrogat_Lot045"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_046",
            "reefer_fail_claim_controlledatmos",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            54,
            2,
            1.9,
            94.4,
            "TransitSpoilageIns_ControlledAtmos_reefer_fail_claim_Lot046"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_047",
            "highway_block_48h_citycrossdock",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            72,
            3,
            2.05,
            91.6,
            "TransitSpoilageIns_CityCrossDock_highway_block_48h_Lot047"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_048",
            "surveyor_photo_pin_kiranamorningdrop",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            100,
            4,
            1.0,
            95.4,
            "TransitSpoilageIns_KiranaMorningDrop_surveyor_photo_pin_Lot048"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_049",
            "salvage_pulp_offset_directharvestbox",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            143,
            5,
            1.15,
            91.6,
            "TransitSpoilageIns_DirectHarvestBox_salvage_pulp_offset_Lot049"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_050",
            "carrier_subrogat_exportphytolane",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            196,
            1,
            1.3,
            87.1,
            "TransitSpoilageIns_ExportPhytoLane_carrier_subrogat_Lot050"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_051",
            "reefer_fail_claim_foodbankrecovery",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            259,
            2,
            1.45,
            82.6,
            "TransitSpoilageIns_FoodBankRecovery_reefer_fail_claim_Lot051"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_052",
            "highway_block_48h_fpoaggregation",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            72,
            3,
            1.6,
            94.4,
            "TransitSpoilageIns_FpoAggregation_highway_block_48h_Lot052"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_053",
            "surveyor_photo_pin_packhouseline",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            90,
            4,
            1.75,
            91.6,
            "TransitSpoilageIns_PackhouseLine_surveyor_photo_pin_Lot053"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_054",
            "salvage_pulp_offset_reefertrunkline",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            118,
            5,
            1.9,
            95.4,
            "TransitSpoilageIns_ReeferTrunkLine_salvage_pulp_offset_Lot054"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_055",
            "carrier_subrogat_hyperlocaldarkstore",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            161,
            1,
            2.05,
            91.6,
            "TransitSpoilageIns_HyperlocalDarkStore_carrier_subrogat_Lot055"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_056",
            "reefer_fail_claim_horecakitchensupply",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            214,
            2,
            1.0,
            87.1,
            "TransitSpoilageIns_HorecaKitchenSupply_reefer_fail_claim_Lot056"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_057",
            "highway_block_48h_mandispotauction",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            220,
            3,
            1.15,
            82.6,
            "TransitSpoilageIns_MandiSpotAuction_highway_block_48h_Lot057"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_058",
            "surveyor_photo_pin_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            33,
            4,
            1.3,
            94.4,
            "TransitSpoilageIns_PulpProcessingDiv_surveyor_photo_pin_Lot058"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_059",
            "salvage_pulp_offset_villagecollection",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            51,
            5,
            1.45,
            91.6,
            "TransitSpoilageIns_VillageCollection_salvage_pulp_offset_Lot059"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_060",
            "carrier_subrogat_hydrocoolingbay",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            79,
            1,
            1.6,
            95.4,
            "TransitSpoilageIns_HydroCoolingBay_carrier_subrogat_Lot060"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_061",
            "reefer_fail_claim_controlledatmos",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            122,
            2,
            1.75,
            91.6,
            "TransitSpoilageIns_ControlledAtmos_reefer_fail_claim_Lot061"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_062",
            "highway_block_48h_citycrossdock",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            175,
            3,
            1.9,
            87.1,
            "TransitSpoilageIns_CityCrossDock_highway_block_48h_Lot062"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_063",
            "surveyor_photo_pin_kiranamorningdrop",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            238,
            4,
            2.05,
            82.6,
            "TransitSpoilageIns_KiranaMorningDrop_surveyor_photo_pin_Lot063"
        ));
        return rows;
    }

    private static List<TransitSpoilageInsControlSpec> loadDarkStoreStageSpecs() {
        List<TransitSpoilageInsControlSpec> rows = new ArrayList<>(22);
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_064",
            "salvage_pulp_offset_controlledatmos",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "BasmatiPaddy_TransitSpoilageIns",
            66,
            5,
            1.0,
            92.8,
            "TransitSpoilageIns_ControlledAtmos_salvage_pulp_offset_Lot064"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_065",
            "carrier_subrogat_citycrossdock",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "ExoticBerries_TransitSpoilageIns",
            94,
            1,
            1.15,
            89.4,
            "TransitSpoilageIns_CityCrossDock_carrier_subrogat_Lot065"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_066",
            "reefer_fail_claim_kiranamorningdrop",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "TableGrapes_TransitSpoilageIns",
            137,
            2,
            1.3,
            92.8,
            "TransitSpoilageIns_KiranaMorningDrop_reefer_fail_claim_Lot066"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_067",
            "highway_block_48h_directharvestbox",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "HighOilGroundnut_TransitSpoilageIns",
            190,
            3,
            1.45,
            88.3,
            "TransitSpoilageIns_DirectHarvestBox_highway_block_48h_Lot067"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_068",
            "surveyor_photo_pin_exportphytolane",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "LeafyGreens_TransitSpoilageIns",
            253,
            4,
            1.6,
            83.8,
            "TransitSpoilageIns_ExportPhytoLane_surveyor_photo_pin_Lot068"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_069",
            "salvage_pulp_offset_foodbankrecovery",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "BasmatiPaddy_TransitSpoilageIns",
            66,
            5,
            1.75,
            95.6,
            "TransitSpoilageIns_FoodBankRecovery_salvage_pulp_offset_Lot069"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_070",
            "carrier_subrogat_fpoaggregation",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "ExoticBerries_TransitSpoilageIns",
            84,
            1,
            1.9,
            92.8,
            "TransitSpoilageIns_FpoAggregation_carrier_subrogat_Lot070"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_071",
            "reefer_fail_claim_packhouseline",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "TableGrapes_TransitSpoilageIns",
            112,
            2,
            2.05,
            89.4,
            "TransitSpoilageIns_PackhouseLine_reefer_fail_claim_Lot071"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_072",
            "highway_block_48h_reefertrunkline",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "HighOilGroundnut_TransitSpoilageIns",
            155,
            3,
            1.0,
            92.8,
            "TransitSpoilageIns_ReeferTrunkLine_highway_block_48h_Lot072"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_073",
            "surveyor_photo_pin_hyperlocaldarkstore",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "LeafyGreens_TransitSpoilageIns",
            208,
            4,
            1.15,
            88.3,
            "TransitSpoilageIns_HyperlocalDarkStore_surveyor_photo_pin_Lot073"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_074",
            "salvage_pulp_offset_horecakitchensupply",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "BasmatiPaddy_TransitSpoilageIns",
            271,
            5,
            1.3,
            83.8,
            "TransitSpoilageIns_HorecaKitchenSupply_salvage_pulp_offset_Lot074"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_075",
            "carrier_subrogat_mandispotauction",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "ExoticBerries_TransitSpoilageIns",
            84,
            1,
            1.45,
            95.6,
            "TransitSpoilageIns_MandiSpotAuction_carrier_subrogat_Lot075"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_076",
            "reefer_fail_claim_pulpprocessingdiv",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "TableGrapes_TransitSpoilageIns",
            45,
            2,
            1.6,
            92.8,
            "TransitSpoilageIns_PulpProcessingDiv_reefer_fail_claim_Lot076"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_077",
            "highway_block_48h_villagecollection",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "HighOilGroundnut_TransitSpoilageIns",
            73,
            3,
            1.75,
            89.4,
            "TransitSpoilageIns_VillageCollection_highway_block_48h_Lot077"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_078",
            "surveyor_photo_pin_hydrocoolingbay",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "LeafyGreens_TransitSpoilageIns",
            116,
            4,
            1.9,
            92.8,
            "TransitSpoilageIns_HydroCoolingBay_surveyor_photo_pin_Lot078"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_079",
            "salvage_pulp_offset_controlledatmos",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "BasmatiPaddy_TransitSpoilageIns",
            169,
            5,
            2.05,
            88.3,
            "TransitSpoilageIns_ControlledAtmos_salvage_pulp_offset_Lot079"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_080",
            "carrier_subrogat_citycrossdock",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "ExoticBerries_TransitSpoilageIns",
            232,
            1,
            1.0,
            83.8,
            "TransitSpoilageIns_CityCrossDock_carrier_subrogat_Lot080"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_081",
            "reefer_fail_claim_kiranamorningdrop",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "TableGrapes_TransitSpoilageIns",
            45,
            2,
            1.15,
            95.6,
            "TransitSpoilageIns_KiranaMorningDrop_reefer_fail_claim_Lot081"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_082",
            "highway_block_48h_directharvestbox",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "HighOilGroundnut_TransitSpoilageIns",
            63,
            3,
            1.3,
            92.8,
            "TransitSpoilageIns_DirectHarvestBox_highway_block_48h_Lot082"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_083",
            "surveyor_photo_pin_exportphytolane",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "LeafyGreens_TransitSpoilageIns",
            91,
            4,
            1.45,
            89.4,
            "TransitSpoilageIns_ExportPhytoLane_surveyor_photo_pin_Lot083"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_084",
            "salvage_pulp_offset_foodbankrecovery",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "BasmatiPaddy_TransitSpoilageIns",
            134,
            5,
            1.6,
            92.8,
            "TransitSpoilageIns_FoodBankRecovery_salvage_pulp_offset_Lot084"
        ));
        return rows;
    }

    private static List<TransitSpoilageInsControlSpec> loadSettlementStageSpecs() {
        List<TransitSpoilageInsControlSpec> rows = new ArrayList<>(22);
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_085",
            "carrier_subrogat_directharvestbox",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            247,
            1,
            1.75,
            85.0,
            "TransitSpoilageIns_DirectHarvestBox_carrier_subrogat_Lot085"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_086",
            "reefer_fail_claim_exportphytolane",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            60,
            2,
            1.9,
            96.8,
            "TransitSpoilageIns_ExportPhytoLane_reefer_fail_claim_Lot086"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_087",
            "highway_block_48h_foodbankrecovery",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            78,
            3,
            2.05,
            94.0,
            "TransitSpoilageIns_FoodBankRecovery_highway_block_48h_Lot087"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_088",
            "surveyor_photo_pin_fpoaggregation",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            106,
            4,
            1.0,
            90.6,
            "TransitSpoilageIns_FpoAggregation_surveyor_photo_pin_Lot088"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_089",
            "salvage_pulp_offset_packhouseline",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            149,
            5,
            1.15,
            86.8,
            "TransitSpoilageIns_PackhouseLine_salvage_pulp_offset_Lot089"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_090",
            "carrier_subrogat_reefertrunkline",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            202,
            1,
            1.3,
            89.5,
            "TransitSpoilageIns_ReeferTrunkLine_carrier_subrogat_Lot090"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_091",
            "reefer_fail_claim_hyperlocaldarkstore",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            265,
            2,
            1.45,
            85.0,
            "TransitSpoilageIns_HyperlocalDarkStore_reefer_fail_claim_Lot091"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_092",
            "highway_block_48h_horecakitchensupply",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            78,
            3,
            1.6,
            96.8,
            "TransitSpoilageIns_HorecaKitchenSupply_highway_block_48h_Lot092"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_093",
            "surveyor_photo_pin_mandispotauction",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            96,
            4,
            1.75,
            94.0,
            "TransitSpoilageIns_MandiSpotAuction_surveyor_photo_pin_Lot093"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_094",
            "salvage_pulp_offset_pulpprocessingdiv",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            124,
            5,
            1.9,
            90.6,
            "TransitSpoilageIns_PulpProcessingDiv_salvage_pulp_offset_Lot094"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_095",
            "carrier_subrogat_villagecollection",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            110,
            1,
            2.05,
            86.8,
            "TransitSpoilageIns_VillageCollection_carrier_subrogat_Lot095"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_096",
            "reefer_fail_claim_hydrocoolingbay",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            163,
            2,
            1.0,
            89.5,
            "TransitSpoilageIns_HydroCoolingBay_reefer_fail_claim_Lot096"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_097",
            "highway_block_48h_controlledatmos",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            226,
            3,
            1.15,
            85.0,
            "TransitSpoilageIns_ControlledAtmos_highway_block_48h_Lot097"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_098",
            "surveyor_photo_pin_citycrossdock",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            39,
            4,
            1.3,
            96.8,
            "TransitSpoilageIns_CityCrossDock_surveyor_photo_pin_Lot098"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_099",
            "salvage_pulp_offset_kiranamorningdrop",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            57,
            5,
            1.45,
            94.0,
            "TransitSpoilageIns_KiranaMorningDrop_salvage_pulp_offset_Lot099"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_100",
            "carrier_subrogat_directharvestbox",
            "UPI_T1_SETTLE_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            85,
            1,
            1.6,
            90.6,
            "TransitSpoilageIns_DirectHarvestBox_carrier_subrogat_Lot100"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_reefer_fail_claim_101",
            "reefer_fail_claim_exportphytolane",
            "IOT_LORA_POLL_TRANSITSPOILAGEINS",
            "SpiceCardamom_TransitSpoilageIns",
            128,
            2,
            1.75,
            86.8,
            "TransitSpoilageIns_ExportPhytoLane_reefer_fail_claim_Lot101"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_highway_block_48h_102",
            "highway_block_48h_foodbankrecovery",
            "VRP_MILK_RUN_TRANSITSPOILAGEINS",
            "CitrusOrchards_TransitSpoilageIns",
            181,
            3,
            1.9,
            89.5,
            "TransitSpoilageIns_FoodBankRecovery_highway_block_48h_Lot102"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_surveyor_photo_pin_103",
            "surveyor_photo_pin_fpoaggregation",
            "COA_MRL_ASSAY_TRANSITSPOILAGEINS",
            "A2DairyColdChain_TransitSpoilageIns",
            244,
            4,
            2.05,
            85.0,
            "TransitSpoilageIns_FpoAggregation_surveyor_photo_pin_Lot103"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_salvage_pulp_offset_104",
            "salvage_pulp_offset_packhouseline",
            "COLD_CHAIN_2_4C_TRANSITSPOILAGEINS",
            "SolanaceousVeg_TransitSpoilageIns",
            57,
            5,
            1.0,
            96.8,
            "TransitSpoilageIns_PackhouseLine_salvage_pulp_offset_Lot104"
        ));
        rows.add(new TransitSpoilageInsControlSpec(
            "ac_transit_spoilage_ins_carrier_subrogat_105",
            "carrier_subrogat_reefertrunkline",
            "FEFO_LOT_LOCK_TRANSITSPOILAGEINS",
            "DurumWheat_TransitSpoilageIns",
            75,
            1,
            1.15,
            94.0,
            "TransitSpoilageIns_ReeferTrunkLine_carrier_subrogat_Lot105"
        ));
        return rows;
    }

    public double computeTransitSpoilageInsReeferFailClaimYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TransitSpoilageIns.reefer_fail_claim");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTransitSpoilageInsHighwayBlock48hYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TransitSpoilageIns.highway_block_48h");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTransitSpoilageInsSurveyorPhotoPinYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TransitSpoilageIns.surveyor_photo_pin");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTransitSpoilageInsSalvagePulpOffsetYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TransitSpoilageIns.salvage_pulp_offset");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTransitSpoilageInsCarrierSubrogatYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TransitSpoilageIns.carrier_subrogat");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
