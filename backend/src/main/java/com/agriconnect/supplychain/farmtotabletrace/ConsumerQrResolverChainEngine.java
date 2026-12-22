package com.agriconnect.supplychain.farmtotabletrace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ConsumerQrResolverChainEngine {

    public record ConsumerQrResolverControlSpec(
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

    public record ConsumerQrResolverComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<ConsumerQrResolverControlSpec> exceptionsFound
    ) {}

    private final Map<String, ConsumerQrResolverControlSpec> specLedger = new LinkedHashMap<>();

    public ConsumerQrResolverChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<ConsumerQrResolverControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public ConsumerQrResolverComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<ConsumerQrResolverControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new ConsumerQrResolverComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<ConsumerQrResolverControlSpec> loadHarvestStageSpecs() {
        List<ConsumerQrResolverControlSpec> rows = new ArrayList<>(22);
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_001",
            "scan_sub100ms_hit_fpoaggregation",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            48,
            2,
            1.15,
            96.4,
            "ConsumerQrResolver_FpoAggregation_scan_sub100ms_hit_Lot001"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_002",
            "harvest_age_hrs_packhouseline",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            76,
            3,
            1.3,
            93.0,
            "ConsumerQrResolver_PackhouseLine_harvest_age_hrs_Lot002"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_003",
            "farmer_story_card_reefertrunkline",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            119,
            4,
            1.45,
            89.2,
            "ConsumerQrResolver_ReeferTrunkLine_farmer_story_card_Lot003"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_004",
            "mrl_pass_badge_hyperlocaldarkstore",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            172,
            5,
            1.6,
            84.7,
            "ConsumerQrResolver_HyperlocalDarkStore_mrl_pass_badge_Lot004"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_005",
            "recalled_warning_horecakitchensupply",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            235,
            1,
            1.75,
            80.2,
            "ConsumerQrResolver_HorecaKitchenSupply_recalled_warning_Lot005"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_006",
            "scan_sub100ms_hit_mandispotauction",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            48,
            2,
            1.9,
            97.0,
            "ConsumerQrResolver_MandiSpotAuction_scan_sub100ms_hit_Lot006"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_007",
            "harvest_age_hrs_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            66,
            3,
            2.05,
            96.4,
            "ConsumerQrResolver_PulpProcessingDiv_harvest_age_hrs_Lot007"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_008",
            "farmer_story_card_villagecollection",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            94,
            4,
            1.0,
            93.0,
            "ConsumerQrResolver_VillageCollection_farmer_story_card_Lot008"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_009",
            "mrl_pass_badge_hydrocoolingbay",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            137,
            5,
            1.15,
            89.2,
            "ConsumerQrResolver_HydroCoolingBay_mrl_pass_badge_Lot009"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_010",
            "recalled_warning_controlledatmos",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            190,
            1,
            1.3,
            84.7,
            "ConsumerQrResolver_ControlledAtmos_recalled_warning_Lot010"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_011",
            "scan_sub100ms_hit_citycrossdock",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            253,
            2,
            1.45,
            80.2,
            "ConsumerQrResolver_CityCrossDock_scan_sub100ms_hit_Lot011"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_012",
            "harvest_age_hrs_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            66,
            3,
            1.6,
            97.0,
            "ConsumerQrResolver_KiranaMorningDrop_harvest_age_hrs_Lot012"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_013",
            "farmer_story_card_directharvestbox",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            84,
            4,
            1.75,
            96.4,
            "ConsumerQrResolver_DirectHarvestBox_farmer_story_card_Lot013"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_014",
            "mrl_pass_badge_exportphytolane",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            112,
            5,
            1.9,
            93.0,
            "ConsumerQrResolver_ExportPhytoLane_mrl_pass_badge_Lot014"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_015",
            "recalled_warning_foodbankrecovery",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            155,
            1,
            2.05,
            89.2,
            "ConsumerQrResolver_FoodBankRecovery_recalled_warning_Lot015"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_016",
            "scan_sub100ms_hit_fpoaggregation",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            208,
            2,
            1.0,
            84.7,
            "ConsumerQrResolver_FpoAggregation_scan_sub100ms_hit_Lot016"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_017",
            "harvest_age_hrs_packhouseline",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            271,
            3,
            1.15,
            80.2,
            "ConsumerQrResolver_PackhouseLine_harvest_age_hrs_Lot017"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_018",
            "farmer_story_card_reefertrunkline",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            84,
            4,
            1.3,
            97.0,
            "ConsumerQrResolver_ReeferTrunkLine_farmer_story_card_Lot018"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_019",
            "mrl_pass_badge_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            45,
            5,
            1.45,
            96.4,
            "ConsumerQrResolver_HyperlocalDarkStore_mrl_pass_badge_Lot019"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_020",
            "recalled_warning_horecakitchensupply",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            73,
            1,
            1.6,
            93.0,
            "ConsumerQrResolver_HorecaKitchenSupply_recalled_warning_Lot020"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_021",
            "scan_sub100ms_hit_mandispotauction",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            116,
            2,
            1.75,
            89.2,
            "ConsumerQrResolver_MandiSpotAuction_scan_sub100ms_hit_Lot021"
        ));
        return rows;
    }

    private static List<ConsumerQrResolverControlSpec> loadSortingStageSpecs() {
        List<ConsumerQrResolverControlSpec> rows = new ArrayList<>(22);
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_022",
            "harvest_age_hrs_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "TableGrapes_ConsumerQrResolver",
            229,
            3,
            1.9,
            81.4,
            "ConsumerQrResolver_HyperlocalDarkStore_harvest_age_hrs_Lot022"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_023",
            "farmer_story_card_horecakitchensupply",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "HighOilGroundnut_ConsumerQrResolver",
            42,
            4,
            2.05,
            93.2,
            "ConsumerQrResolver_HorecaKitchenSupply_farmer_story_card_Lot023"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_024",
            "mrl_pass_badge_mandispotauction",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "LeafyGreens_ConsumerQrResolver",
            60,
            5,
            1.0,
            97.0,
            "ConsumerQrResolver_MandiSpotAuction_mrl_pass_badge_Lot024"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_025",
            "recalled_warning_pulpprocessingdiv",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "BasmatiPaddy_ConsumerQrResolver",
            88,
            1,
            1.15,
            94.2,
            "ConsumerQrResolver_PulpProcessingDiv_recalled_warning_Lot025"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_026",
            "scan_sub100ms_hit_villagecollection",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "ExoticBerries_ConsumerQrResolver",
            131,
            2,
            1.3,
            90.4,
            "ConsumerQrResolver_VillageCollection_scan_sub100ms_hit_Lot026"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_027",
            "harvest_age_hrs_hydrocoolingbay",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "TableGrapes_ConsumerQrResolver",
            184,
            3,
            1.45,
            85.9,
            "ConsumerQrResolver_HydroCoolingBay_harvest_age_hrs_Lot027"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_028",
            "farmer_story_card_controlledatmos",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "HighOilGroundnut_ConsumerQrResolver",
            247,
            4,
            1.6,
            81.4,
            "ConsumerQrResolver_ControlledAtmos_farmer_story_card_Lot028"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_029",
            "mrl_pass_badge_citycrossdock",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "LeafyGreens_ConsumerQrResolver",
            60,
            5,
            1.75,
            93.2,
            "ConsumerQrResolver_CityCrossDock_mrl_pass_badge_Lot029"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_030",
            "recalled_warning_kiranamorningdrop",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "BasmatiPaddy_ConsumerQrResolver",
            78,
            1,
            1.9,
            97.0,
            "ConsumerQrResolver_KiranaMorningDrop_recalled_warning_Lot030"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_031",
            "scan_sub100ms_hit_directharvestbox",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "ExoticBerries_ConsumerQrResolver",
            106,
            2,
            2.05,
            94.2,
            "ConsumerQrResolver_DirectHarvestBox_scan_sub100ms_hit_Lot031"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_032",
            "harvest_age_hrs_exportphytolane",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "TableGrapes_ConsumerQrResolver",
            149,
            3,
            1.0,
            90.4,
            "ConsumerQrResolver_ExportPhytoLane_harvest_age_hrs_Lot032"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_033",
            "farmer_story_card_foodbankrecovery",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "HighOilGroundnut_ConsumerQrResolver",
            202,
            4,
            1.15,
            85.9,
            "ConsumerQrResolver_FoodBankRecovery_farmer_story_card_Lot033"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_034",
            "mrl_pass_badge_fpoaggregation",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "LeafyGreens_ConsumerQrResolver",
            265,
            5,
            1.3,
            81.4,
            "ConsumerQrResolver_FpoAggregation_mrl_pass_badge_Lot034"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_035",
            "recalled_warning_packhouseline",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "BasmatiPaddy_ConsumerQrResolver",
            78,
            1,
            1.45,
            93.2,
            "ConsumerQrResolver_PackhouseLine_recalled_warning_Lot035"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_036",
            "scan_sub100ms_hit_reefertrunkline",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "ExoticBerries_ConsumerQrResolver",
            96,
            2,
            1.6,
            97.0,
            "ConsumerQrResolver_ReeferTrunkLine_scan_sub100ms_hit_Lot036"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_037",
            "harvest_age_hrs_hyperlocaldarkstore",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "TableGrapes_ConsumerQrResolver",
            124,
            3,
            1.75,
            94.2,
            "ConsumerQrResolver_HyperlocalDarkStore_harvest_age_hrs_Lot037"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_038",
            "farmer_story_card_horecakitchensupply",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "HighOilGroundnut_ConsumerQrResolver",
            110,
            4,
            1.9,
            90.4,
            "ConsumerQrResolver_HorecaKitchenSupply_farmer_story_card_Lot038"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_039",
            "mrl_pass_badge_mandispotauction",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "LeafyGreens_ConsumerQrResolver",
            163,
            5,
            2.05,
            85.9,
            "ConsumerQrResolver_MandiSpotAuction_mrl_pass_badge_Lot039"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_040",
            "recalled_warning_pulpprocessingdiv",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "BasmatiPaddy_ConsumerQrResolver",
            226,
            1,
            1.0,
            81.4,
            "ConsumerQrResolver_PulpProcessingDiv_recalled_warning_Lot040"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_041",
            "scan_sub100ms_hit_villagecollection",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "ExoticBerries_ConsumerQrResolver",
            39,
            2,
            1.15,
            93.2,
            "ConsumerQrResolver_VillageCollection_scan_sub100ms_hit_Lot041"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_042",
            "harvest_age_hrs_hydrocoolingbay",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "TableGrapes_ConsumerQrResolver",
            57,
            3,
            1.3,
            97.0,
            "ConsumerQrResolver_HydroCoolingBay_harvest_age_hrs_Lot042"
        ));
        return rows;
    }

    private static List<ConsumerQrResolverControlSpec> loadColdTransitStageSpecs() {
        List<ConsumerQrResolverControlSpec> rows = new ArrayList<>(22);
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_043",
            "farmer_story_card_pulpprocessingdiv",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            125,
            4,
            1.45,
            91.6,
            "ConsumerQrResolver_PulpProcessingDiv_farmer_story_card_Lot043"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_044",
            "mrl_pass_badge_villagecollection",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            178,
            5,
            1.6,
            87.1,
            "ConsumerQrResolver_VillageCollection_mrl_pass_badge_Lot044"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_045",
            "recalled_warning_hydrocoolingbay",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            241,
            1,
            1.75,
            82.6,
            "ConsumerQrResolver_HydroCoolingBay_recalled_warning_Lot045"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_046",
            "scan_sub100ms_hit_controlledatmos",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            54,
            2,
            1.9,
            94.4,
            "ConsumerQrResolver_ControlledAtmos_scan_sub100ms_hit_Lot046"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_047",
            "harvest_age_hrs_citycrossdock",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            72,
            3,
            2.05,
            91.6,
            "ConsumerQrResolver_CityCrossDock_harvest_age_hrs_Lot047"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_048",
            "farmer_story_card_kiranamorningdrop",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            100,
            4,
            1.0,
            95.4,
            "ConsumerQrResolver_KiranaMorningDrop_farmer_story_card_Lot048"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_049",
            "mrl_pass_badge_directharvestbox",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            143,
            5,
            1.15,
            91.6,
            "ConsumerQrResolver_DirectHarvestBox_mrl_pass_badge_Lot049"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_050",
            "recalled_warning_exportphytolane",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            196,
            1,
            1.3,
            87.1,
            "ConsumerQrResolver_ExportPhytoLane_recalled_warning_Lot050"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_051",
            "scan_sub100ms_hit_foodbankrecovery",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            259,
            2,
            1.45,
            82.6,
            "ConsumerQrResolver_FoodBankRecovery_scan_sub100ms_hit_Lot051"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_052",
            "harvest_age_hrs_fpoaggregation",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            72,
            3,
            1.6,
            94.4,
            "ConsumerQrResolver_FpoAggregation_harvest_age_hrs_Lot052"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_053",
            "farmer_story_card_packhouseline",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            90,
            4,
            1.75,
            91.6,
            "ConsumerQrResolver_PackhouseLine_farmer_story_card_Lot053"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_054",
            "mrl_pass_badge_reefertrunkline",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            118,
            5,
            1.9,
            95.4,
            "ConsumerQrResolver_ReeferTrunkLine_mrl_pass_badge_Lot054"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_055",
            "recalled_warning_hyperlocaldarkstore",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            161,
            1,
            2.05,
            91.6,
            "ConsumerQrResolver_HyperlocalDarkStore_recalled_warning_Lot055"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_056",
            "scan_sub100ms_hit_horecakitchensupply",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            214,
            2,
            1.0,
            87.1,
            "ConsumerQrResolver_HorecaKitchenSupply_scan_sub100ms_hit_Lot056"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_057",
            "harvest_age_hrs_mandispotauction",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            220,
            3,
            1.15,
            82.6,
            "ConsumerQrResolver_MandiSpotAuction_harvest_age_hrs_Lot057"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_058",
            "farmer_story_card_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            33,
            4,
            1.3,
            94.4,
            "ConsumerQrResolver_PulpProcessingDiv_farmer_story_card_Lot058"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_059",
            "mrl_pass_badge_villagecollection",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            51,
            5,
            1.45,
            91.6,
            "ConsumerQrResolver_VillageCollection_mrl_pass_badge_Lot059"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_060",
            "recalled_warning_hydrocoolingbay",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            79,
            1,
            1.6,
            95.4,
            "ConsumerQrResolver_HydroCoolingBay_recalled_warning_Lot060"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_061",
            "scan_sub100ms_hit_controlledatmos",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            122,
            2,
            1.75,
            91.6,
            "ConsumerQrResolver_ControlledAtmos_scan_sub100ms_hit_Lot061"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_062",
            "harvest_age_hrs_citycrossdock",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            175,
            3,
            1.9,
            87.1,
            "ConsumerQrResolver_CityCrossDock_harvest_age_hrs_Lot062"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_063",
            "farmer_story_card_kiranamorningdrop",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            238,
            4,
            2.05,
            82.6,
            "ConsumerQrResolver_KiranaMorningDrop_farmer_story_card_Lot063"
        ));
        return rows;
    }

    private static List<ConsumerQrResolverControlSpec> loadDarkStoreStageSpecs() {
        List<ConsumerQrResolverControlSpec> rows = new ArrayList<>(22);
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_064",
            "mrl_pass_badge_controlledatmos",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "BasmatiPaddy_ConsumerQrResolver",
            66,
            5,
            1.0,
            92.8,
            "ConsumerQrResolver_ControlledAtmos_mrl_pass_badge_Lot064"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_065",
            "recalled_warning_citycrossdock",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "ExoticBerries_ConsumerQrResolver",
            94,
            1,
            1.15,
            89.4,
            "ConsumerQrResolver_CityCrossDock_recalled_warning_Lot065"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_066",
            "scan_sub100ms_hit_kiranamorningdrop",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "TableGrapes_ConsumerQrResolver",
            137,
            2,
            1.3,
            92.8,
            "ConsumerQrResolver_KiranaMorningDrop_scan_sub100ms_hit_Lot066"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_067",
            "harvest_age_hrs_directharvestbox",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "HighOilGroundnut_ConsumerQrResolver",
            190,
            3,
            1.45,
            88.3,
            "ConsumerQrResolver_DirectHarvestBox_harvest_age_hrs_Lot067"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_068",
            "farmer_story_card_exportphytolane",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "LeafyGreens_ConsumerQrResolver",
            253,
            4,
            1.6,
            83.8,
            "ConsumerQrResolver_ExportPhytoLane_farmer_story_card_Lot068"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_069",
            "mrl_pass_badge_foodbankrecovery",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "BasmatiPaddy_ConsumerQrResolver",
            66,
            5,
            1.75,
            95.6,
            "ConsumerQrResolver_FoodBankRecovery_mrl_pass_badge_Lot069"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_070",
            "recalled_warning_fpoaggregation",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "ExoticBerries_ConsumerQrResolver",
            84,
            1,
            1.9,
            92.8,
            "ConsumerQrResolver_FpoAggregation_recalled_warning_Lot070"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_071",
            "scan_sub100ms_hit_packhouseline",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "TableGrapes_ConsumerQrResolver",
            112,
            2,
            2.05,
            89.4,
            "ConsumerQrResolver_PackhouseLine_scan_sub100ms_hit_Lot071"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_072",
            "harvest_age_hrs_reefertrunkline",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "HighOilGroundnut_ConsumerQrResolver",
            155,
            3,
            1.0,
            92.8,
            "ConsumerQrResolver_ReeferTrunkLine_harvest_age_hrs_Lot072"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_073",
            "farmer_story_card_hyperlocaldarkstore",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "LeafyGreens_ConsumerQrResolver",
            208,
            4,
            1.15,
            88.3,
            "ConsumerQrResolver_HyperlocalDarkStore_farmer_story_card_Lot073"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_074",
            "mrl_pass_badge_horecakitchensupply",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "BasmatiPaddy_ConsumerQrResolver",
            271,
            5,
            1.3,
            83.8,
            "ConsumerQrResolver_HorecaKitchenSupply_mrl_pass_badge_Lot074"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_075",
            "recalled_warning_mandispotauction",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "ExoticBerries_ConsumerQrResolver",
            84,
            1,
            1.45,
            95.6,
            "ConsumerQrResolver_MandiSpotAuction_recalled_warning_Lot075"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_076",
            "scan_sub100ms_hit_pulpprocessingdiv",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "TableGrapes_ConsumerQrResolver",
            45,
            2,
            1.6,
            92.8,
            "ConsumerQrResolver_PulpProcessingDiv_scan_sub100ms_hit_Lot076"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_077",
            "harvest_age_hrs_villagecollection",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "HighOilGroundnut_ConsumerQrResolver",
            73,
            3,
            1.75,
            89.4,
            "ConsumerQrResolver_VillageCollection_harvest_age_hrs_Lot077"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_078",
            "farmer_story_card_hydrocoolingbay",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "LeafyGreens_ConsumerQrResolver",
            116,
            4,
            1.9,
            92.8,
            "ConsumerQrResolver_HydroCoolingBay_farmer_story_card_Lot078"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_079",
            "mrl_pass_badge_controlledatmos",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "BasmatiPaddy_ConsumerQrResolver",
            169,
            5,
            2.05,
            88.3,
            "ConsumerQrResolver_ControlledAtmos_mrl_pass_badge_Lot079"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_080",
            "recalled_warning_citycrossdock",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "ExoticBerries_ConsumerQrResolver",
            232,
            1,
            1.0,
            83.8,
            "ConsumerQrResolver_CityCrossDock_recalled_warning_Lot080"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_081",
            "scan_sub100ms_hit_kiranamorningdrop",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "TableGrapes_ConsumerQrResolver",
            45,
            2,
            1.15,
            95.6,
            "ConsumerQrResolver_KiranaMorningDrop_scan_sub100ms_hit_Lot081"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_082",
            "harvest_age_hrs_directharvestbox",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "HighOilGroundnut_ConsumerQrResolver",
            63,
            3,
            1.3,
            92.8,
            "ConsumerQrResolver_DirectHarvestBox_harvest_age_hrs_Lot082"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_083",
            "farmer_story_card_exportphytolane",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "LeafyGreens_ConsumerQrResolver",
            91,
            4,
            1.45,
            89.4,
            "ConsumerQrResolver_ExportPhytoLane_farmer_story_card_Lot083"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_084",
            "mrl_pass_badge_foodbankrecovery",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "BasmatiPaddy_ConsumerQrResolver",
            134,
            5,
            1.6,
            92.8,
            "ConsumerQrResolver_FoodBankRecovery_mrl_pass_badge_Lot084"
        ));
        return rows;
    }

    private static List<ConsumerQrResolverControlSpec> loadSettlementStageSpecs() {
        List<ConsumerQrResolverControlSpec> rows = new ArrayList<>(22);
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_085",
            "recalled_warning_directharvestbox",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            247,
            1,
            1.75,
            85.0,
            "ConsumerQrResolver_DirectHarvestBox_recalled_warning_Lot085"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_086",
            "scan_sub100ms_hit_exportphytolane",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            60,
            2,
            1.9,
            96.8,
            "ConsumerQrResolver_ExportPhytoLane_scan_sub100ms_hit_Lot086"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_087",
            "harvest_age_hrs_foodbankrecovery",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            78,
            3,
            2.05,
            94.0,
            "ConsumerQrResolver_FoodBankRecovery_harvest_age_hrs_Lot087"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_088",
            "farmer_story_card_fpoaggregation",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            106,
            4,
            1.0,
            90.6,
            "ConsumerQrResolver_FpoAggregation_farmer_story_card_Lot088"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_089",
            "mrl_pass_badge_packhouseline",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            149,
            5,
            1.15,
            86.8,
            "ConsumerQrResolver_PackhouseLine_mrl_pass_badge_Lot089"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_090",
            "recalled_warning_reefertrunkline",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            202,
            1,
            1.3,
            89.5,
            "ConsumerQrResolver_ReeferTrunkLine_recalled_warning_Lot090"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_091",
            "scan_sub100ms_hit_hyperlocaldarkstore",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            265,
            2,
            1.45,
            85.0,
            "ConsumerQrResolver_HyperlocalDarkStore_scan_sub100ms_hit_Lot091"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_092",
            "harvest_age_hrs_horecakitchensupply",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            78,
            3,
            1.6,
            96.8,
            "ConsumerQrResolver_HorecaKitchenSupply_harvest_age_hrs_Lot092"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_093",
            "farmer_story_card_mandispotauction",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            96,
            4,
            1.75,
            94.0,
            "ConsumerQrResolver_MandiSpotAuction_farmer_story_card_Lot093"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_094",
            "mrl_pass_badge_pulpprocessingdiv",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            124,
            5,
            1.9,
            90.6,
            "ConsumerQrResolver_PulpProcessingDiv_mrl_pass_badge_Lot094"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_095",
            "recalled_warning_villagecollection",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            110,
            1,
            2.05,
            86.8,
            "ConsumerQrResolver_VillageCollection_recalled_warning_Lot095"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_096",
            "scan_sub100ms_hit_hydrocoolingbay",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            163,
            2,
            1.0,
            89.5,
            "ConsumerQrResolver_HydroCoolingBay_scan_sub100ms_hit_Lot096"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_097",
            "harvest_age_hrs_controlledatmos",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            226,
            3,
            1.15,
            85.0,
            "ConsumerQrResolver_ControlledAtmos_harvest_age_hrs_Lot097"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_098",
            "farmer_story_card_citycrossdock",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            39,
            4,
            1.3,
            96.8,
            "ConsumerQrResolver_CityCrossDock_farmer_story_card_Lot098"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_099",
            "mrl_pass_badge_kiranamorningdrop",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            57,
            5,
            1.45,
            94.0,
            "ConsumerQrResolver_KiranaMorningDrop_mrl_pass_badge_Lot099"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_100",
            "recalled_warning_directharvestbox",
            "UPI_T1_SETTLE_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            85,
            1,
            1.6,
            90.6,
            "ConsumerQrResolver_DirectHarvestBox_recalled_warning_Lot100"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_scan_sub100ms_hit_101",
            "scan_sub100ms_hit_exportphytolane",
            "IOT_LORA_POLL_CONSUMERQRRESOLVER",
            "SpiceCardamom_ConsumerQrResolver",
            128,
            2,
            1.75,
            86.8,
            "ConsumerQrResolver_ExportPhytoLane_scan_sub100ms_hit_Lot101"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_harvest_age_hrs_102",
            "harvest_age_hrs_foodbankrecovery",
            "VRP_MILK_RUN_CONSUMERQRRESOLVER",
            "CitrusOrchards_ConsumerQrResolver",
            181,
            3,
            1.9,
            89.5,
            "ConsumerQrResolver_FoodBankRecovery_harvest_age_hrs_Lot102"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_farmer_story_card_103",
            "farmer_story_card_fpoaggregation",
            "COA_MRL_ASSAY_CONSUMERQRRESOLVER",
            "A2DairyColdChain_ConsumerQrResolver",
            244,
            4,
            2.05,
            85.0,
            "ConsumerQrResolver_FpoAggregation_farmer_story_card_Lot103"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_mrl_pass_badge_104",
            "mrl_pass_badge_packhouseline",
            "COLD_CHAIN_2_4C_CONSUMERQRRESOLVER",
            "SolanaceousVeg_ConsumerQrResolver",
            57,
            5,
            1.0,
            96.8,
            "ConsumerQrResolver_PackhouseLine_mrl_pass_badge_Lot104"
        ));
        rows.add(new ConsumerQrResolverControlSpec(
            "ac_consumer_qr_resolver_recalled_warning_105",
            "recalled_warning_reefertrunkline",
            "FEFO_LOT_LOCK_CONSUMERQRRESOLVER",
            "DurumWheat_ConsumerQrResolver",
            75,
            1,
            1.15,
            94.0,
            "ConsumerQrResolver_ReeferTrunkLine_recalled_warning_Lot105"
        ));
        return rows;
    }

    public double computeConsumerQrResolverScanSub100msHitYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ConsumerQrResolver.scan_sub100ms_hit");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeConsumerQrResolverHarvestAgeHrsYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ConsumerQrResolver.harvest_age_hrs");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeConsumerQrResolverFarmerStoryCardYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ConsumerQrResolver.farmer_story_card");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeConsumerQrResolverMrlPassBadgeYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ConsumerQrResolver.mrl_pass_badge");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeConsumerQrResolverRecalledWarningYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for ConsumerQrResolver.recalled_warning");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
