package com.agriconnect.supplychain.perishableinventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TranspirationShrinkChainEngine {

    public record TranspirationShrinkControlSpec(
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

    public record TranspirationShrinkComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<TranspirationShrinkControlSpec> exceptionsFound
    ) {}

    private final Map<String, TranspirationShrinkControlSpec> specLedger = new LinkedHashMap<>();

    public TranspirationShrinkChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<TranspirationShrinkControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public TranspirationShrinkComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<TranspirationShrinkControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new TranspirationShrinkComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<TranspirationShrinkControlSpec> loadHarvestStageSpecs() {
        List<TranspirationShrinkControlSpec> rows = new ArrayList<>(22);
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_001",
            "evap_weight_loss_2_fpoaggregation",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            48,
            2,
            1.15,
            96.4,
            "TranspirationShrink_FpoAggregation_evap_weight_loss_2_Lot001"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_002",
            "leafy_mist_offset_packhouseline",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            76,
            3,
            1.3,
            93.0,
            "TranspirationShrink_PackhouseLine_leafy_mist_offset_Lot002"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_003",
            "grn_net_variance_reefertrunkline",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            119,
            4,
            1.45,
            89.2,
            "TranspirationShrink_ReeferTrunkLine_grn_net_variance_Lot003"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_004",
            "tolerance_band_pct_hyperlocaldarkstore",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            172,
            5,
            1.6,
            84.7,
            "TranspirationShrink_HyperlocalDarkStore_tolerance_band_pct_Lot004"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_005",
            "writeoff_approval_horecakitchensupply",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            235,
            1,
            1.75,
            80.2,
            "TranspirationShrink_HorecaKitchenSupply_writeoff_approval_Lot005"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_006",
            "evap_weight_loss_2_mandispotauction",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            48,
            2,
            1.9,
            97.0,
            "TranspirationShrink_MandiSpotAuction_evap_weight_loss_2_Lot006"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_007",
            "leafy_mist_offset_pulpprocessingdiv",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            66,
            3,
            2.05,
            96.4,
            "TranspirationShrink_PulpProcessingDiv_leafy_mist_offset_Lot007"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_008",
            "grn_net_variance_villagecollection",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            94,
            4,
            1.0,
            93.0,
            "TranspirationShrink_VillageCollection_grn_net_variance_Lot008"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_009",
            "tolerance_band_pct_hydrocoolingbay",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            137,
            5,
            1.15,
            89.2,
            "TranspirationShrink_HydroCoolingBay_tolerance_band_pct_Lot009"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_010",
            "writeoff_approval_controlledatmos",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            190,
            1,
            1.3,
            84.7,
            "TranspirationShrink_ControlledAtmos_writeoff_approval_Lot010"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_011",
            "evap_weight_loss_2_citycrossdock",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            253,
            2,
            1.45,
            80.2,
            "TranspirationShrink_CityCrossDock_evap_weight_loss_2_Lot011"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_012",
            "leafy_mist_offset_kiranamorningdrop",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            66,
            3,
            1.6,
            97.0,
            "TranspirationShrink_KiranaMorningDrop_leafy_mist_offset_Lot012"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_013",
            "grn_net_variance_directharvestbox",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            84,
            4,
            1.75,
            96.4,
            "TranspirationShrink_DirectHarvestBox_grn_net_variance_Lot013"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_014",
            "tolerance_band_pct_exportphytolane",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            112,
            5,
            1.9,
            93.0,
            "TranspirationShrink_ExportPhytoLane_tolerance_band_pct_Lot014"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_015",
            "writeoff_approval_foodbankrecovery",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            155,
            1,
            2.05,
            89.2,
            "TranspirationShrink_FoodBankRecovery_writeoff_approval_Lot015"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_016",
            "evap_weight_loss_2_fpoaggregation",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            208,
            2,
            1.0,
            84.7,
            "TranspirationShrink_FpoAggregation_evap_weight_loss_2_Lot016"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_017",
            "leafy_mist_offset_packhouseline",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            271,
            3,
            1.15,
            80.2,
            "TranspirationShrink_PackhouseLine_leafy_mist_offset_Lot017"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_018",
            "grn_net_variance_reefertrunkline",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            84,
            4,
            1.3,
            97.0,
            "TranspirationShrink_ReeferTrunkLine_grn_net_variance_Lot018"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_019",
            "tolerance_band_pct_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            45,
            5,
            1.45,
            96.4,
            "TranspirationShrink_HyperlocalDarkStore_tolerance_band_pct_Lot019"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_020",
            "writeoff_approval_horecakitchensupply",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            73,
            1,
            1.6,
            93.0,
            "TranspirationShrink_HorecaKitchenSupply_writeoff_approval_Lot020"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_021",
            "evap_weight_loss_2_mandispotauction",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            116,
            2,
            1.75,
            89.2,
            "TranspirationShrink_MandiSpotAuction_evap_weight_loss_2_Lot021"
        ));
        return rows;
    }

    private static List<TranspirationShrinkControlSpec> loadSortingStageSpecs() {
        List<TranspirationShrinkControlSpec> rows = new ArrayList<>(22);
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_022",
            "leafy_mist_offset_hyperlocaldarkstore",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "TableGrapes_TranspirationShrink",
            229,
            3,
            1.9,
            81.4,
            "TranspirationShrink_HyperlocalDarkStore_leafy_mist_offset_Lot022"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_023",
            "grn_net_variance_horecakitchensupply",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "HighOilGroundnut_TranspirationShrink",
            42,
            4,
            2.05,
            93.2,
            "TranspirationShrink_HorecaKitchenSupply_grn_net_variance_Lot023"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_024",
            "tolerance_band_pct_mandispotauction",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "LeafyGreens_TranspirationShrink",
            60,
            5,
            1.0,
            97.0,
            "TranspirationShrink_MandiSpotAuction_tolerance_band_pct_Lot024"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_025",
            "writeoff_approval_pulpprocessingdiv",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "BasmatiPaddy_TranspirationShrink",
            88,
            1,
            1.15,
            94.2,
            "TranspirationShrink_PulpProcessingDiv_writeoff_approval_Lot025"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_026",
            "evap_weight_loss_2_villagecollection",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "ExoticBerries_TranspirationShrink",
            131,
            2,
            1.3,
            90.4,
            "TranspirationShrink_VillageCollection_evap_weight_loss_2_Lot026"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_027",
            "leafy_mist_offset_hydrocoolingbay",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "TableGrapes_TranspirationShrink",
            184,
            3,
            1.45,
            85.9,
            "TranspirationShrink_HydroCoolingBay_leafy_mist_offset_Lot027"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_028",
            "grn_net_variance_controlledatmos",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "HighOilGroundnut_TranspirationShrink",
            247,
            4,
            1.6,
            81.4,
            "TranspirationShrink_ControlledAtmos_grn_net_variance_Lot028"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_029",
            "tolerance_band_pct_citycrossdock",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "LeafyGreens_TranspirationShrink",
            60,
            5,
            1.75,
            93.2,
            "TranspirationShrink_CityCrossDock_tolerance_band_pct_Lot029"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_030",
            "writeoff_approval_kiranamorningdrop",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "BasmatiPaddy_TranspirationShrink",
            78,
            1,
            1.9,
            97.0,
            "TranspirationShrink_KiranaMorningDrop_writeoff_approval_Lot030"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_031",
            "evap_weight_loss_2_directharvestbox",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "ExoticBerries_TranspirationShrink",
            106,
            2,
            2.05,
            94.2,
            "TranspirationShrink_DirectHarvestBox_evap_weight_loss_2_Lot031"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_032",
            "leafy_mist_offset_exportphytolane",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "TableGrapes_TranspirationShrink",
            149,
            3,
            1.0,
            90.4,
            "TranspirationShrink_ExportPhytoLane_leafy_mist_offset_Lot032"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_033",
            "grn_net_variance_foodbankrecovery",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "HighOilGroundnut_TranspirationShrink",
            202,
            4,
            1.15,
            85.9,
            "TranspirationShrink_FoodBankRecovery_grn_net_variance_Lot033"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_034",
            "tolerance_band_pct_fpoaggregation",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "LeafyGreens_TranspirationShrink",
            265,
            5,
            1.3,
            81.4,
            "TranspirationShrink_FpoAggregation_tolerance_band_pct_Lot034"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_035",
            "writeoff_approval_packhouseline",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "BasmatiPaddy_TranspirationShrink",
            78,
            1,
            1.45,
            93.2,
            "TranspirationShrink_PackhouseLine_writeoff_approval_Lot035"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_036",
            "evap_weight_loss_2_reefertrunkline",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "ExoticBerries_TranspirationShrink",
            96,
            2,
            1.6,
            97.0,
            "TranspirationShrink_ReeferTrunkLine_evap_weight_loss_2_Lot036"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_037",
            "leafy_mist_offset_hyperlocaldarkstore",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "TableGrapes_TranspirationShrink",
            124,
            3,
            1.75,
            94.2,
            "TranspirationShrink_HyperlocalDarkStore_leafy_mist_offset_Lot037"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_038",
            "grn_net_variance_horecakitchensupply",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "HighOilGroundnut_TranspirationShrink",
            110,
            4,
            1.9,
            90.4,
            "TranspirationShrink_HorecaKitchenSupply_grn_net_variance_Lot038"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_039",
            "tolerance_band_pct_mandispotauction",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "LeafyGreens_TranspirationShrink",
            163,
            5,
            2.05,
            85.9,
            "TranspirationShrink_MandiSpotAuction_tolerance_band_pct_Lot039"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_040",
            "writeoff_approval_pulpprocessingdiv",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "BasmatiPaddy_TranspirationShrink",
            226,
            1,
            1.0,
            81.4,
            "TranspirationShrink_PulpProcessingDiv_writeoff_approval_Lot040"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_041",
            "evap_weight_loss_2_villagecollection",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "ExoticBerries_TranspirationShrink",
            39,
            2,
            1.15,
            93.2,
            "TranspirationShrink_VillageCollection_evap_weight_loss_2_Lot041"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_042",
            "leafy_mist_offset_hydrocoolingbay",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "TableGrapes_TranspirationShrink",
            57,
            3,
            1.3,
            97.0,
            "TranspirationShrink_HydroCoolingBay_leafy_mist_offset_Lot042"
        ));
        return rows;
    }

    private static List<TranspirationShrinkControlSpec> loadColdTransitStageSpecs() {
        List<TranspirationShrinkControlSpec> rows = new ArrayList<>(22);
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_043",
            "grn_net_variance_pulpprocessingdiv",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            125,
            4,
            1.45,
            91.6,
            "TranspirationShrink_PulpProcessingDiv_grn_net_variance_Lot043"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_044",
            "tolerance_band_pct_villagecollection",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            178,
            5,
            1.6,
            87.1,
            "TranspirationShrink_VillageCollection_tolerance_band_pct_Lot044"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_045",
            "writeoff_approval_hydrocoolingbay",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            241,
            1,
            1.75,
            82.6,
            "TranspirationShrink_HydroCoolingBay_writeoff_approval_Lot045"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_046",
            "evap_weight_loss_2_controlledatmos",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            54,
            2,
            1.9,
            94.4,
            "TranspirationShrink_ControlledAtmos_evap_weight_loss_2_Lot046"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_047",
            "leafy_mist_offset_citycrossdock",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            72,
            3,
            2.05,
            91.6,
            "TranspirationShrink_CityCrossDock_leafy_mist_offset_Lot047"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_048",
            "grn_net_variance_kiranamorningdrop",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            100,
            4,
            1.0,
            95.4,
            "TranspirationShrink_KiranaMorningDrop_grn_net_variance_Lot048"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_049",
            "tolerance_band_pct_directharvestbox",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            143,
            5,
            1.15,
            91.6,
            "TranspirationShrink_DirectHarvestBox_tolerance_band_pct_Lot049"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_050",
            "writeoff_approval_exportphytolane",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            196,
            1,
            1.3,
            87.1,
            "TranspirationShrink_ExportPhytoLane_writeoff_approval_Lot050"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_051",
            "evap_weight_loss_2_foodbankrecovery",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            259,
            2,
            1.45,
            82.6,
            "TranspirationShrink_FoodBankRecovery_evap_weight_loss_2_Lot051"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_052",
            "leafy_mist_offset_fpoaggregation",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            72,
            3,
            1.6,
            94.4,
            "TranspirationShrink_FpoAggregation_leafy_mist_offset_Lot052"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_053",
            "grn_net_variance_packhouseline",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            90,
            4,
            1.75,
            91.6,
            "TranspirationShrink_PackhouseLine_grn_net_variance_Lot053"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_054",
            "tolerance_band_pct_reefertrunkline",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            118,
            5,
            1.9,
            95.4,
            "TranspirationShrink_ReeferTrunkLine_tolerance_band_pct_Lot054"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_055",
            "writeoff_approval_hyperlocaldarkstore",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            161,
            1,
            2.05,
            91.6,
            "TranspirationShrink_HyperlocalDarkStore_writeoff_approval_Lot055"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_056",
            "evap_weight_loss_2_horecakitchensupply",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            214,
            2,
            1.0,
            87.1,
            "TranspirationShrink_HorecaKitchenSupply_evap_weight_loss_2_Lot056"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_057",
            "leafy_mist_offset_mandispotauction",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            220,
            3,
            1.15,
            82.6,
            "TranspirationShrink_MandiSpotAuction_leafy_mist_offset_Lot057"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_058",
            "grn_net_variance_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            33,
            4,
            1.3,
            94.4,
            "TranspirationShrink_PulpProcessingDiv_grn_net_variance_Lot058"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_059",
            "tolerance_band_pct_villagecollection",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            51,
            5,
            1.45,
            91.6,
            "TranspirationShrink_VillageCollection_tolerance_band_pct_Lot059"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_060",
            "writeoff_approval_hydrocoolingbay",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            79,
            1,
            1.6,
            95.4,
            "TranspirationShrink_HydroCoolingBay_writeoff_approval_Lot060"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_061",
            "evap_weight_loss_2_controlledatmos",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            122,
            2,
            1.75,
            91.6,
            "TranspirationShrink_ControlledAtmos_evap_weight_loss_2_Lot061"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_062",
            "leafy_mist_offset_citycrossdock",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            175,
            3,
            1.9,
            87.1,
            "TranspirationShrink_CityCrossDock_leafy_mist_offset_Lot062"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_063",
            "grn_net_variance_kiranamorningdrop",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            238,
            4,
            2.05,
            82.6,
            "TranspirationShrink_KiranaMorningDrop_grn_net_variance_Lot063"
        ));
        return rows;
    }

    private static List<TranspirationShrinkControlSpec> loadDarkStoreStageSpecs() {
        List<TranspirationShrinkControlSpec> rows = new ArrayList<>(22);
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_064",
            "tolerance_band_pct_controlledatmos",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "BasmatiPaddy_TranspirationShrink",
            66,
            5,
            1.0,
            92.8,
            "TranspirationShrink_ControlledAtmos_tolerance_band_pct_Lot064"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_065",
            "writeoff_approval_citycrossdock",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "ExoticBerries_TranspirationShrink",
            94,
            1,
            1.15,
            89.4,
            "TranspirationShrink_CityCrossDock_writeoff_approval_Lot065"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_066",
            "evap_weight_loss_2_kiranamorningdrop",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "TableGrapes_TranspirationShrink",
            137,
            2,
            1.3,
            92.8,
            "TranspirationShrink_KiranaMorningDrop_evap_weight_loss_2_Lot066"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_067",
            "leafy_mist_offset_directharvestbox",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "HighOilGroundnut_TranspirationShrink",
            190,
            3,
            1.45,
            88.3,
            "TranspirationShrink_DirectHarvestBox_leafy_mist_offset_Lot067"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_068",
            "grn_net_variance_exportphytolane",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "LeafyGreens_TranspirationShrink",
            253,
            4,
            1.6,
            83.8,
            "TranspirationShrink_ExportPhytoLane_grn_net_variance_Lot068"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_069",
            "tolerance_band_pct_foodbankrecovery",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "BasmatiPaddy_TranspirationShrink",
            66,
            5,
            1.75,
            95.6,
            "TranspirationShrink_FoodBankRecovery_tolerance_band_pct_Lot069"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_070",
            "writeoff_approval_fpoaggregation",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "ExoticBerries_TranspirationShrink",
            84,
            1,
            1.9,
            92.8,
            "TranspirationShrink_FpoAggregation_writeoff_approval_Lot070"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_071",
            "evap_weight_loss_2_packhouseline",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "TableGrapes_TranspirationShrink",
            112,
            2,
            2.05,
            89.4,
            "TranspirationShrink_PackhouseLine_evap_weight_loss_2_Lot071"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_072",
            "leafy_mist_offset_reefertrunkline",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "HighOilGroundnut_TranspirationShrink",
            155,
            3,
            1.0,
            92.8,
            "TranspirationShrink_ReeferTrunkLine_leafy_mist_offset_Lot072"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_073",
            "grn_net_variance_hyperlocaldarkstore",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "LeafyGreens_TranspirationShrink",
            208,
            4,
            1.15,
            88.3,
            "TranspirationShrink_HyperlocalDarkStore_grn_net_variance_Lot073"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_074",
            "tolerance_band_pct_horecakitchensupply",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "BasmatiPaddy_TranspirationShrink",
            271,
            5,
            1.3,
            83.8,
            "TranspirationShrink_HorecaKitchenSupply_tolerance_band_pct_Lot074"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_075",
            "writeoff_approval_mandispotauction",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "ExoticBerries_TranspirationShrink",
            84,
            1,
            1.45,
            95.6,
            "TranspirationShrink_MandiSpotAuction_writeoff_approval_Lot075"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_076",
            "evap_weight_loss_2_pulpprocessingdiv",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "TableGrapes_TranspirationShrink",
            45,
            2,
            1.6,
            92.8,
            "TranspirationShrink_PulpProcessingDiv_evap_weight_loss_2_Lot076"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_077",
            "leafy_mist_offset_villagecollection",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "HighOilGroundnut_TranspirationShrink",
            73,
            3,
            1.75,
            89.4,
            "TranspirationShrink_VillageCollection_leafy_mist_offset_Lot077"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_078",
            "grn_net_variance_hydrocoolingbay",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "LeafyGreens_TranspirationShrink",
            116,
            4,
            1.9,
            92.8,
            "TranspirationShrink_HydroCoolingBay_grn_net_variance_Lot078"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_079",
            "tolerance_band_pct_controlledatmos",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "BasmatiPaddy_TranspirationShrink",
            169,
            5,
            2.05,
            88.3,
            "TranspirationShrink_ControlledAtmos_tolerance_band_pct_Lot079"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_080",
            "writeoff_approval_citycrossdock",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "ExoticBerries_TranspirationShrink",
            232,
            1,
            1.0,
            83.8,
            "TranspirationShrink_CityCrossDock_writeoff_approval_Lot080"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_081",
            "evap_weight_loss_2_kiranamorningdrop",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "TableGrapes_TranspirationShrink",
            45,
            2,
            1.15,
            95.6,
            "TranspirationShrink_KiranaMorningDrop_evap_weight_loss_2_Lot081"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_082",
            "leafy_mist_offset_directharvestbox",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "HighOilGroundnut_TranspirationShrink",
            63,
            3,
            1.3,
            92.8,
            "TranspirationShrink_DirectHarvestBox_leafy_mist_offset_Lot082"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_083",
            "grn_net_variance_exportphytolane",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "LeafyGreens_TranspirationShrink",
            91,
            4,
            1.45,
            89.4,
            "TranspirationShrink_ExportPhytoLane_grn_net_variance_Lot083"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_084",
            "tolerance_band_pct_foodbankrecovery",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "BasmatiPaddy_TranspirationShrink",
            134,
            5,
            1.6,
            92.8,
            "TranspirationShrink_FoodBankRecovery_tolerance_band_pct_Lot084"
        ));
        return rows;
    }

    private static List<TranspirationShrinkControlSpec> loadSettlementStageSpecs() {
        List<TranspirationShrinkControlSpec> rows = new ArrayList<>(22);
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_085",
            "writeoff_approval_directharvestbox",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            247,
            1,
            1.75,
            85.0,
            "TranspirationShrink_DirectHarvestBox_writeoff_approval_Lot085"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_086",
            "evap_weight_loss_2_exportphytolane",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            60,
            2,
            1.9,
            96.8,
            "TranspirationShrink_ExportPhytoLane_evap_weight_loss_2_Lot086"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_087",
            "leafy_mist_offset_foodbankrecovery",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            78,
            3,
            2.05,
            94.0,
            "TranspirationShrink_FoodBankRecovery_leafy_mist_offset_Lot087"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_088",
            "grn_net_variance_fpoaggregation",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            106,
            4,
            1.0,
            90.6,
            "TranspirationShrink_FpoAggregation_grn_net_variance_Lot088"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_089",
            "tolerance_band_pct_packhouseline",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            149,
            5,
            1.15,
            86.8,
            "TranspirationShrink_PackhouseLine_tolerance_band_pct_Lot089"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_090",
            "writeoff_approval_reefertrunkline",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            202,
            1,
            1.3,
            89.5,
            "TranspirationShrink_ReeferTrunkLine_writeoff_approval_Lot090"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_091",
            "evap_weight_loss_2_hyperlocaldarkstore",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            265,
            2,
            1.45,
            85.0,
            "TranspirationShrink_HyperlocalDarkStore_evap_weight_loss_2_Lot091"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_092",
            "leafy_mist_offset_horecakitchensupply",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            78,
            3,
            1.6,
            96.8,
            "TranspirationShrink_HorecaKitchenSupply_leafy_mist_offset_Lot092"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_093",
            "grn_net_variance_mandispotauction",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            96,
            4,
            1.75,
            94.0,
            "TranspirationShrink_MandiSpotAuction_grn_net_variance_Lot093"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_094",
            "tolerance_band_pct_pulpprocessingdiv",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            124,
            5,
            1.9,
            90.6,
            "TranspirationShrink_PulpProcessingDiv_tolerance_band_pct_Lot094"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_095",
            "writeoff_approval_villagecollection",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            110,
            1,
            2.05,
            86.8,
            "TranspirationShrink_VillageCollection_writeoff_approval_Lot095"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_096",
            "evap_weight_loss_2_hydrocoolingbay",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            163,
            2,
            1.0,
            89.5,
            "TranspirationShrink_HydroCoolingBay_evap_weight_loss_2_Lot096"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_097",
            "leafy_mist_offset_controlledatmos",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            226,
            3,
            1.15,
            85.0,
            "TranspirationShrink_ControlledAtmos_leafy_mist_offset_Lot097"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_098",
            "grn_net_variance_citycrossdock",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            39,
            4,
            1.3,
            96.8,
            "TranspirationShrink_CityCrossDock_grn_net_variance_Lot098"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_099",
            "tolerance_band_pct_kiranamorningdrop",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            57,
            5,
            1.45,
            94.0,
            "TranspirationShrink_KiranaMorningDrop_tolerance_band_pct_Lot099"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_100",
            "writeoff_approval_directharvestbox",
            "UPI_T1_SETTLE_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            85,
            1,
            1.6,
            90.6,
            "TranspirationShrink_DirectHarvestBox_writeoff_approval_Lot100"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_evap_weight_loss_2_101",
            "evap_weight_loss_2_exportphytolane",
            "IOT_LORA_POLL_TRANSPIRATIONSHRINK",
            "SpiceCardamom_TranspirationShrink",
            128,
            2,
            1.75,
            86.8,
            "TranspirationShrink_ExportPhytoLane_evap_weight_loss_2_Lot101"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_leafy_mist_offset_102",
            "leafy_mist_offset_foodbankrecovery",
            "VRP_MILK_RUN_TRANSPIRATIONSHRINK",
            "CitrusOrchards_TranspirationShrink",
            181,
            3,
            1.9,
            89.5,
            "TranspirationShrink_FoodBankRecovery_leafy_mist_offset_Lot102"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_grn_net_variance_103",
            "grn_net_variance_fpoaggregation",
            "COA_MRL_ASSAY_TRANSPIRATIONSHRINK",
            "A2DairyColdChain_TranspirationShrink",
            244,
            4,
            2.05,
            85.0,
            "TranspirationShrink_FpoAggregation_grn_net_variance_Lot103"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_tolerance_band_pct_104",
            "tolerance_band_pct_packhouseline",
            "COLD_CHAIN_2_4C_TRANSPIRATIONSHRINK",
            "SolanaceousVeg_TranspirationShrink",
            57,
            5,
            1.0,
            96.8,
            "TranspirationShrink_PackhouseLine_tolerance_band_pct_Lot104"
        ));
        rows.add(new TranspirationShrinkControlSpec(
            "ac_transpiration_shrink_writeoff_approval_105",
            "writeoff_approval_reefertrunkline",
            "FEFO_LOT_LOCK_TRANSPIRATIONSHRINK",
            "DurumWheat_TranspirationShrink",
            75,
            1,
            1.15,
            94.0,
            "TranspirationShrink_ReeferTrunkLine_writeoff_approval_Lot105"
        ));
        return rows;
    }

    public double computeTranspirationShrinkEvapWeightLoss2YieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TranspirationShrink.evap_weight_loss_2");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTranspirationShrinkLeafyMistOffsetYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TranspirationShrink.leafy_mist_offset");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTranspirationShrinkGrnNetVarianceYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TranspirationShrink.grn_net_variance");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTranspirationShrinkToleranceBandPctYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TranspirationShrink.tolerance_band_pct");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeTranspirationShrinkWriteoffApprovalYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for TranspirationShrink.writeoff_approval");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
