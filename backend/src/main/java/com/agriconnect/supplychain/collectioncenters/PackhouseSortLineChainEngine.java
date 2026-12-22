package com.agriconnect.supplychain.collectioncenters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PackhouseSortLineChainEngine {

    public record PackhouseSortLineControlSpec(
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

    public record PackhouseSortLineComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<PackhouseSortLineControlSpec> exceptionsFound
    ) {}

    private final Map<String, PackhouseSortLineControlSpec> specLedger = new LinkedHashMap<>();

    public PackhouseSortLineChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<PackhouseSortLineControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public PackhouseSortLineComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<PackhouseSortLineControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new PackhouseSortLineComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<PackhouseSortLineControlSpec> loadHarvestStageSpecs() {
        List<PackhouseSortLineControlSpec> rows = new ArrayList<>(22);
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_001",
            "washer_wax_throughput_fpoaggregation",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            48,
            2,
            1.15,
            96.4,
            "PackhouseSortLine_FpoAggregation_washer_wax_throughput_Lot001"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_002",
            "reject_compost_bin_packhouseline",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            76,
            3,
            1.3,
            93.0,
            "PackhouseSortLine_PackhouseLine_reject_compost_bin_Lot002"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_003",
            "barcode_lot_sticker_reefertrunkline",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            119,
            4,
            1.45,
            89.2,
            "PackhouseSortLine_ReeferTrunkLine_barcode_lot_sticker_Lot003"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_004",
            "pallet_build_ti_hi_hyperlocaldarkstore",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            172,
            5,
            1.6,
            84.7,
            "PackhouseSortLine_HyperlocalDarkStore_pallet_build_ti_hi_Lot004"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_005",
            "qc_sample_pull_horecakitchensupply",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            235,
            1,
            1.75,
            80.2,
            "PackhouseSortLine_HorecaKitchenSupply_qc_sample_pull_Lot005"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_006",
            "washer_wax_throughput_mandispotauction",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            48,
            2,
            1.9,
            97.0,
            "PackhouseSortLine_MandiSpotAuction_washer_wax_throughput_Lot006"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_007",
            "reject_compost_bin_pulpprocessingdiv",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            66,
            3,
            2.05,
            96.4,
            "PackhouseSortLine_PulpProcessingDiv_reject_compost_bin_Lot007"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_008",
            "barcode_lot_sticker_villagecollection",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            94,
            4,
            1.0,
            93.0,
            "PackhouseSortLine_VillageCollection_barcode_lot_sticker_Lot008"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_009",
            "pallet_build_ti_hi_hydrocoolingbay",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            137,
            5,
            1.15,
            89.2,
            "PackhouseSortLine_HydroCoolingBay_pallet_build_ti_hi_Lot009"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_010",
            "qc_sample_pull_controlledatmos",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            190,
            1,
            1.3,
            84.7,
            "PackhouseSortLine_ControlledAtmos_qc_sample_pull_Lot010"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_011",
            "washer_wax_throughput_citycrossdock",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            253,
            2,
            1.45,
            80.2,
            "PackhouseSortLine_CityCrossDock_washer_wax_throughput_Lot011"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_012",
            "reject_compost_bin_kiranamorningdrop",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            66,
            3,
            1.6,
            97.0,
            "PackhouseSortLine_KiranaMorningDrop_reject_compost_bin_Lot012"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_013",
            "barcode_lot_sticker_directharvestbox",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            84,
            4,
            1.75,
            96.4,
            "PackhouseSortLine_DirectHarvestBox_barcode_lot_sticker_Lot013"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_014",
            "pallet_build_ti_hi_exportphytolane",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            112,
            5,
            1.9,
            93.0,
            "PackhouseSortLine_ExportPhytoLane_pallet_build_ti_hi_Lot014"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_015",
            "qc_sample_pull_foodbankrecovery",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            155,
            1,
            2.05,
            89.2,
            "PackhouseSortLine_FoodBankRecovery_qc_sample_pull_Lot015"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_016",
            "washer_wax_throughput_fpoaggregation",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            208,
            2,
            1.0,
            84.7,
            "PackhouseSortLine_FpoAggregation_washer_wax_throughput_Lot016"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_017",
            "reject_compost_bin_packhouseline",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            271,
            3,
            1.15,
            80.2,
            "PackhouseSortLine_PackhouseLine_reject_compost_bin_Lot017"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_018",
            "barcode_lot_sticker_reefertrunkline",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            84,
            4,
            1.3,
            97.0,
            "PackhouseSortLine_ReeferTrunkLine_barcode_lot_sticker_Lot018"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_019",
            "pallet_build_ti_hi_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            45,
            5,
            1.45,
            96.4,
            "PackhouseSortLine_HyperlocalDarkStore_pallet_build_ti_hi_Lot019"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_020",
            "qc_sample_pull_horecakitchensupply",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            73,
            1,
            1.6,
            93.0,
            "PackhouseSortLine_HorecaKitchenSupply_qc_sample_pull_Lot020"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_021",
            "washer_wax_throughput_mandispotauction",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            116,
            2,
            1.75,
            89.2,
            "PackhouseSortLine_MandiSpotAuction_washer_wax_throughput_Lot021"
        ));
        return rows;
    }

    private static List<PackhouseSortLineControlSpec> loadSortingStageSpecs() {
        List<PackhouseSortLineControlSpec> rows = new ArrayList<>(22);
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_022",
            "reject_compost_bin_hyperlocaldarkstore",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "TableGrapes_PackhouseSortLine",
            229,
            3,
            1.9,
            81.4,
            "PackhouseSortLine_HyperlocalDarkStore_reject_compost_bin_Lot022"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_023",
            "barcode_lot_sticker_horecakitchensupply",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "HighOilGroundnut_PackhouseSortLine",
            42,
            4,
            2.05,
            93.2,
            "PackhouseSortLine_HorecaKitchenSupply_barcode_lot_sticker_Lot023"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_024",
            "pallet_build_ti_hi_mandispotauction",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "LeafyGreens_PackhouseSortLine",
            60,
            5,
            1.0,
            97.0,
            "PackhouseSortLine_MandiSpotAuction_pallet_build_ti_hi_Lot024"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_025",
            "qc_sample_pull_pulpprocessingdiv",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "BasmatiPaddy_PackhouseSortLine",
            88,
            1,
            1.15,
            94.2,
            "PackhouseSortLine_PulpProcessingDiv_qc_sample_pull_Lot025"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_026",
            "washer_wax_throughput_villagecollection",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "ExoticBerries_PackhouseSortLine",
            131,
            2,
            1.3,
            90.4,
            "PackhouseSortLine_VillageCollection_washer_wax_throughput_Lot026"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_027",
            "reject_compost_bin_hydrocoolingbay",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "TableGrapes_PackhouseSortLine",
            184,
            3,
            1.45,
            85.9,
            "PackhouseSortLine_HydroCoolingBay_reject_compost_bin_Lot027"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_028",
            "barcode_lot_sticker_controlledatmos",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "HighOilGroundnut_PackhouseSortLine",
            247,
            4,
            1.6,
            81.4,
            "PackhouseSortLine_ControlledAtmos_barcode_lot_sticker_Lot028"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_029",
            "pallet_build_ti_hi_citycrossdock",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "LeafyGreens_PackhouseSortLine",
            60,
            5,
            1.75,
            93.2,
            "PackhouseSortLine_CityCrossDock_pallet_build_ti_hi_Lot029"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_030",
            "qc_sample_pull_kiranamorningdrop",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "BasmatiPaddy_PackhouseSortLine",
            78,
            1,
            1.9,
            97.0,
            "PackhouseSortLine_KiranaMorningDrop_qc_sample_pull_Lot030"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_031",
            "washer_wax_throughput_directharvestbox",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "ExoticBerries_PackhouseSortLine",
            106,
            2,
            2.05,
            94.2,
            "PackhouseSortLine_DirectHarvestBox_washer_wax_throughput_Lot031"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_032",
            "reject_compost_bin_exportphytolane",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "TableGrapes_PackhouseSortLine",
            149,
            3,
            1.0,
            90.4,
            "PackhouseSortLine_ExportPhytoLane_reject_compost_bin_Lot032"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_033",
            "barcode_lot_sticker_foodbankrecovery",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "HighOilGroundnut_PackhouseSortLine",
            202,
            4,
            1.15,
            85.9,
            "PackhouseSortLine_FoodBankRecovery_barcode_lot_sticker_Lot033"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_034",
            "pallet_build_ti_hi_fpoaggregation",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "LeafyGreens_PackhouseSortLine",
            265,
            5,
            1.3,
            81.4,
            "PackhouseSortLine_FpoAggregation_pallet_build_ti_hi_Lot034"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_035",
            "qc_sample_pull_packhouseline",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "BasmatiPaddy_PackhouseSortLine",
            78,
            1,
            1.45,
            93.2,
            "PackhouseSortLine_PackhouseLine_qc_sample_pull_Lot035"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_036",
            "washer_wax_throughput_reefertrunkline",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "ExoticBerries_PackhouseSortLine",
            96,
            2,
            1.6,
            97.0,
            "PackhouseSortLine_ReeferTrunkLine_washer_wax_throughput_Lot036"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_037",
            "reject_compost_bin_hyperlocaldarkstore",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "TableGrapes_PackhouseSortLine",
            124,
            3,
            1.75,
            94.2,
            "PackhouseSortLine_HyperlocalDarkStore_reject_compost_bin_Lot037"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_038",
            "barcode_lot_sticker_horecakitchensupply",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "HighOilGroundnut_PackhouseSortLine",
            110,
            4,
            1.9,
            90.4,
            "PackhouseSortLine_HorecaKitchenSupply_barcode_lot_sticker_Lot038"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_039",
            "pallet_build_ti_hi_mandispotauction",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "LeafyGreens_PackhouseSortLine",
            163,
            5,
            2.05,
            85.9,
            "PackhouseSortLine_MandiSpotAuction_pallet_build_ti_hi_Lot039"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_040",
            "qc_sample_pull_pulpprocessingdiv",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "BasmatiPaddy_PackhouseSortLine",
            226,
            1,
            1.0,
            81.4,
            "PackhouseSortLine_PulpProcessingDiv_qc_sample_pull_Lot040"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_041",
            "washer_wax_throughput_villagecollection",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "ExoticBerries_PackhouseSortLine",
            39,
            2,
            1.15,
            93.2,
            "PackhouseSortLine_VillageCollection_washer_wax_throughput_Lot041"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_042",
            "reject_compost_bin_hydrocoolingbay",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "TableGrapes_PackhouseSortLine",
            57,
            3,
            1.3,
            97.0,
            "PackhouseSortLine_HydroCoolingBay_reject_compost_bin_Lot042"
        ));
        return rows;
    }

    private static List<PackhouseSortLineControlSpec> loadColdTransitStageSpecs() {
        List<PackhouseSortLineControlSpec> rows = new ArrayList<>(22);
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_043",
            "barcode_lot_sticker_pulpprocessingdiv",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            125,
            4,
            1.45,
            91.6,
            "PackhouseSortLine_PulpProcessingDiv_barcode_lot_sticker_Lot043"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_044",
            "pallet_build_ti_hi_villagecollection",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            178,
            5,
            1.6,
            87.1,
            "PackhouseSortLine_VillageCollection_pallet_build_ti_hi_Lot044"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_045",
            "qc_sample_pull_hydrocoolingbay",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            241,
            1,
            1.75,
            82.6,
            "PackhouseSortLine_HydroCoolingBay_qc_sample_pull_Lot045"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_046",
            "washer_wax_throughput_controlledatmos",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            54,
            2,
            1.9,
            94.4,
            "PackhouseSortLine_ControlledAtmos_washer_wax_throughput_Lot046"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_047",
            "reject_compost_bin_citycrossdock",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            72,
            3,
            2.05,
            91.6,
            "PackhouseSortLine_CityCrossDock_reject_compost_bin_Lot047"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_048",
            "barcode_lot_sticker_kiranamorningdrop",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            100,
            4,
            1.0,
            95.4,
            "PackhouseSortLine_KiranaMorningDrop_barcode_lot_sticker_Lot048"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_049",
            "pallet_build_ti_hi_directharvestbox",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            143,
            5,
            1.15,
            91.6,
            "PackhouseSortLine_DirectHarvestBox_pallet_build_ti_hi_Lot049"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_050",
            "qc_sample_pull_exportphytolane",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            196,
            1,
            1.3,
            87.1,
            "PackhouseSortLine_ExportPhytoLane_qc_sample_pull_Lot050"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_051",
            "washer_wax_throughput_foodbankrecovery",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            259,
            2,
            1.45,
            82.6,
            "PackhouseSortLine_FoodBankRecovery_washer_wax_throughput_Lot051"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_052",
            "reject_compost_bin_fpoaggregation",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            72,
            3,
            1.6,
            94.4,
            "PackhouseSortLine_FpoAggregation_reject_compost_bin_Lot052"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_053",
            "barcode_lot_sticker_packhouseline",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            90,
            4,
            1.75,
            91.6,
            "PackhouseSortLine_PackhouseLine_barcode_lot_sticker_Lot053"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_054",
            "pallet_build_ti_hi_reefertrunkline",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            118,
            5,
            1.9,
            95.4,
            "PackhouseSortLine_ReeferTrunkLine_pallet_build_ti_hi_Lot054"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_055",
            "qc_sample_pull_hyperlocaldarkstore",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            161,
            1,
            2.05,
            91.6,
            "PackhouseSortLine_HyperlocalDarkStore_qc_sample_pull_Lot055"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_056",
            "washer_wax_throughput_horecakitchensupply",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            214,
            2,
            1.0,
            87.1,
            "PackhouseSortLine_HorecaKitchenSupply_washer_wax_throughput_Lot056"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_057",
            "reject_compost_bin_mandispotauction",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            220,
            3,
            1.15,
            82.6,
            "PackhouseSortLine_MandiSpotAuction_reject_compost_bin_Lot057"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_058",
            "barcode_lot_sticker_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            33,
            4,
            1.3,
            94.4,
            "PackhouseSortLine_PulpProcessingDiv_barcode_lot_sticker_Lot058"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_059",
            "pallet_build_ti_hi_villagecollection",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            51,
            5,
            1.45,
            91.6,
            "PackhouseSortLine_VillageCollection_pallet_build_ti_hi_Lot059"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_060",
            "qc_sample_pull_hydrocoolingbay",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            79,
            1,
            1.6,
            95.4,
            "PackhouseSortLine_HydroCoolingBay_qc_sample_pull_Lot060"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_061",
            "washer_wax_throughput_controlledatmos",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            122,
            2,
            1.75,
            91.6,
            "PackhouseSortLine_ControlledAtmos_washer_wax_throughput_Lot061"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_062",
            "reject_compost_bin_citycrossdock",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            175,
            3,
            1.9,
            87.1,
            "PackhouseSortLine_CityCrossDock_reject_compost_bin_Lot062"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_063",
            "barcode_lot_sticker_kiranamorningdrop",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            238,
            4,
            2.05,
            82.6,
            "PackhouseSortLine_KiranaMorningDrop_barcode_lot_sticker_Lot063"
        ));
        return rows;
    }

    private static List<PackhouseSortLineControlSpec> loadDarkStoreStageSpecs() {
        List<PackhouseSortLineControlSpec> rows = new ArrayList<>(22);
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_064",
            "pallet_build_ti_hi_controlledatmos",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "BasmatiPaddy_PackhouseSortLine",
            66,
            5,
            1.0,
            92.8,
            "PackhouseSortLine_ControlledAtmos_pallet_build_ti_hi_Lot064"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_065",
            "qc_sample_pull_citycrossdock",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "ExoticBerries_PackhouseSortLine",
            94,
            1,
            1.15,
            89.4,
            "PackhouseSortLine_CityCrossDock_qc_sample_pull_Lot065"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_066",
            "washer_wax_throughput_kiranamorningdrop",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "TableGrapes_PackhouseSortLine",
            137,
            2,
            1.3,
            92.8,
            "PackhouseSortLine_KiranaMorningDrop_washer_wax_throughput_Lot066"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_067",
            "reject_compost_bin_directharvestbox",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "HighOilGroundnut_PackhouseSortLine",
            190,
            3,
            1.45,
            88.3,
            "PackhouseSortLine_DirectHarvestBox_reject_compost_bin_Lot067"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_068",
            "barcode_lot_sticker_exportphytolane",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "LeafyGreens_PackhouseSortLine",
            253,
            4,
            1.6,
            83.8,
            "PackhouseSortLine_ExportPhytoLane_barcode_lot_sticker_Lot068"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_069",
            "pallet_build_ti_hi_foodbankrecovery",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "BasmatiPaddy_PackhouseSortLine",
            66,
            5,
            1.75,
            95.6,
            "PackhouseSortLine_FoodBankRecovery_pallet_build_ti_hi_Lot069"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_070",
            "qc_sample_pull_fpoaggregation",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "ExoticBerries_PackhouseSortLine",
            84,
            1,
            1.9,
            92.8,
            "PackhouseSortLine_FpoAggregation_qc_sample_pull_Lot070"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_071",
            "washer_wax_throughput_packhouseline",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "TableGrapes_PackhouseSortLine",
            112,
            2,
            2.05,
            89.4,
            "PackhouseSortLine_PackhouseLine_washer_wax_throughput_Lot071"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_072",
            "reject_compost_bin_reefertrunkline",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "HighOilGroundnut_PackhouseSortLine",
            155,
            3,
            1.0,
            92.8,
            "PackhouseSortLine_ReeferTrunkLine_reject_compost_bin_Lot072"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_073",
            "barcode_lot_sticker_hyperlocaldarkstore",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "LeafyGreens_PackhouseSortLine",
            208,
            4,
            1.15,
            88.3,
            "PackhouseSortLine_HyperlocalDarkStore_barcode_lot_sticker_Lot073"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_074",
            "pallet_build_ti_hi_horecakitchensupply",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "BasmatiPaddy_PackhouseSortLine",
            271,
            5,
            1.3,
            83.8,
            "PackhouseSortLine_HorecaKitchenSupply_pallet_build_ti_hi_Lot074"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_075",
            "qc_sample_pull_mandispotauction",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "ExoticBerries_PackhouseSortLine",
            84,
            1,
            1.45,
            95.6,
            "PackhouseSortLine_MandiSpotAuction_qc_sample_pull_Lot075"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_076",
            "washer_wax_throughput_pulpprocessingdiv",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "TableGrapes_PackhouseSortLine",
            45,
            2,
            1.6,
            92.8,
            "PackhouseSortLine_PulpProcessingDiv_washer_wax_throughput_Lot076"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_077",
            "reject_compost_bin_villagecollection",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "HighOilGroundnut_PackhouseSortLine",
            73,
            3,
            1.75,
            89.4,
            "PackhouseSortLine_VillageCollection_reject_compost_bin_Lot077"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_078",
            "barcode_lot_sticker_hydrocoolingbay",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "LeafyGreens_PackhouseSortLine",
            116,
            4,
            1.9,
            92.8,
            "PackhouseSortLine_HydroCoolingBay_barcode_lot_sticker_Lot078"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_079",
            "pallet_build_ti_hi_controlledatmos",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "BasmatiPaddy_PackhouseSortLine",
            169,
            5,
            2.05,
            88.3,
            "PackhouseSortLine_ControlledAtmos_pallet_build_ti_hi_Lot079"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_080",
            "qc_sample_pull_citycrossdock",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "ExoticBerries_PackhouseSortLine",
            232,
            1,
            1.0,
            83.8,
            "PackhouseSortLine_CityCrossDock_qc_sample_pull_Lot080"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_081",
            "washer_wax_throughput_kiranamorningdrop",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "TableGrapes_PackhouseSortLine",
            45,
            2,
            1.15,
            95.6,
            "PackhouseSortLine_KiranaMorningDrop_washer_wax_throughput_Lot081"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_082",
            "reject_compost_bin_directharvestbox",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "HighOilGroundnut_PackhouseSortLine",
            63,
            3,
            1.3,
            92.8,
            "PackhouseSortLine_DirectHarvestBox_reject_compost_bin_Lot082"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_083",
            "barcode_lot_sticker_exportphytolane",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "LeafyGreens_PackhouseSortLine",
            91,
            4,
            1.45,
            89.4,
            "PackhouseSortLine_ExportPhytoLane_barcode_lot_sticker_Lot083"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_084",
            "pallet_build_ti_hi_foodbankrecovery",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "BasmatiPaddy_PackhouseSortLine",
            134,
            5,
            1.6,
            92.8,
            "PackhouseSortLine_FoodBankRecovery_pallet_build_ti_hi_Lot084"
        ));
        return rows;
    }

    private static List<PackhouseSortLineControlSpec> loadSettlementStageSpecs() {
        List<PackhouseSortLineControlSpec> rows = new ArrayList<>(22);
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_085",
            "qc_sample_pull_directharvestbox",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            247,
            1,
            1.75,
            85.0,
            "PackhouseSortLine_DirectHarvestBox_qc_sample_pull_Lot085"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_086",
            "washer_wax_throughput_exportphytolane",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            60,
            2,
            1.9,
            96.8,
            "PackhouseSortLine_ExportPhytoLane_washer_wax_throughput_Lot086"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_087",
            "reject_compost_bin_foodbankrecovery",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            78,
            3,
            2.05,
            94.0,
            "PackhouseSortLine_FoodBankRecovery_reject_compost_bin_Lot087"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_088",
            "barcode_lot_sticker_fpoaggregation",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            106,
            4,
            1.0,
            90.6,
            "PackhouseSortLine_FpoAggregation_barcode_lot_sticker_Lot088"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_089",
            "pallet_build_ti_hi_packhouseline",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            149,
            5,
            1.15,
            86.8,
            "PackhouseSortLine_PackhouseLine_pallet_build_ti_hi_Lot089"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_090",
            "qc_sample_pull_reefertrunkline",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            202,
            1,
            1.3,
            89.5,
            "PackhouseSortLine_ReeferTrunkLine_qc_sample_pull_Lot090"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_091",
            "washer_wax_throughput_hyperlocaldarkstore",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            265,
            2,
            1.45,
            85.0,
            "PackhouseSortLine_HyperlocalDarkStore_washer_wax_throughput_Lot091"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_092",
            "reject_compost_bin_horecakitchensupply",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            78,
            3,
            1.6,
            96.8,
            "PackhouseSortLine_HorecaKitchenSupply_reject_compost_bin_Lot092"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_093",
            "barcode_lot_sticker_mandispotauction",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            96,
            4,
            1.75,
            94.0,
            "PackhouseSortLine_MandiSpotAuction_barcode_lot_sticker_Lot093"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_094",
            "pallet_build_ti_hi_pulpprocessingdiv",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            124,
            5,
            1.9,
            90.6,
            "PackhouseSortLine_PulpProcessingDiv_pallet_build_ti_hi_Lot094"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_095",
            "qc_sample_pull_villagecollection",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            110,
            1,
            2.05,
            86.8,
            "PackhouseSortLine_VillageCollection_qc_sample_pull_Lot095"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_096",
            "washer_wax_throughput_hydrocoolingbay",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            163,
            2,
            1.0,
            89.5,
            "PackhouseSortLine_HydroCoolingBay_washer_wax_throughput_Lot096"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_097",
            "reject_compost_bin_controlledatmos",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            226,
            3,
            1.15,
            85.0,
            "PackhouseSortLine_ControlledAtmos_reject_compost_bin_Lot097"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_098",
            "barcode_lot_sticker_citycrossdock",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            39,
            4,
            1.3,
            96.8,
            "PackhouseSortLine_CityCrossDock_barcode_lot_sticker_Lot098"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_099",
            "pallet_build_ti_hi_kiranamorningdrop",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            57,
            5,
            1.45,
            94.0,
            "PackhouseSortLine_KiranaMorningDrop_pallet_build_ti_hi_Lot099"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_100",
            "qc_sample_pull_directharvestbox",
            "UPI_T1_SETTLE_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            85,
            1,
            1.6,
            90.6,
            "PackhouseSortLine_DirectHarvestBox_qc_sample_pull_Lot100"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_washer_wax_throughput_101",
            "washer_wax_throughput_exportphytolane",
            "IOT_LORA_POLL_PACKHOUSESORTLINE",
            "SpiceCardamom_PackhouseSortLine",
            128,
            2,
            1.75,
            86.8,
            "PackhouseSortLine_ExportPhytoLane_washer_wax_throughput_Lot101"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_reject_compost_bin_102",
            "reject_compost_bin_foodbankrecovery",
            "VRP_MILK_RUN_PACKHOUSESORTLINE",
            "CitrusOrchards_PackhouseSortLine",
            181,
            3,
            1.9,
            89.5,
            "PackhouseSortLine_FoodBankRecovery_reject_compost_bin_Lot102"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_barcode_lot_sticker_103",
            "barcode_lot_sticker_fpoaggregation",
            "COA_MRL_ASSAY_PACKHOUSESORTLINE",
            "A2DairyColdChain_PackhouseSortLine",
            244,
            4,
            2.05,
            85.0,
            "PackhouseSortLine_FpoAggregation_barcode_lot_sticker_Lot103"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_pallet_build_ti_hi_104",
            "pallet_build_ti_hi_packhouseline",
            "COLD_CHAIN_2_4C_PACKHOUSESORTLINE",
            "SolanaceousVeg_PackhouseSortLine",
            57,
            5,
            1.0,
            96.8,
            "PackhouseSortLine_PackhouseLine_pallet_build_ti_hi_Lot104"
        ));
        rows.add(new PackhouseSortLineControlSpec(
            "ac_packhouse_sort_line_qc_sample_pull_105",
            "qc_sample_pull_reefertrunkline",
            "FEFO_LOT_LOCK_PACKHOUSESORTLINE",
            "DurumWheat_PackhouseSortLine",
            75,
            1,
            1.15,
            94.0,
            "PackhouseSortLine_ReeferTrunkLine_qc_sample_pull_Lot105"
        ));
        return rows;
    }

    public double computePackhouseSortLineWasherWaxThroughputYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PackhouseSortLine.washer_wax_throughput");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePackhouseSortLineRejectCompostBinYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PackhouseSortLine.reject_compost_bin");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePackhouseSortLineBarcodeLotStickerYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PackhouseSortLine.barcode_lot_sticker");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePackhouseSortLinePalletBuildTiHiYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PackhouseSortLine.pallet_build_ti_hi");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computePackhouseSortLineQcSamplePullYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for PackhouseSortLine.qc_sample_pull");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
