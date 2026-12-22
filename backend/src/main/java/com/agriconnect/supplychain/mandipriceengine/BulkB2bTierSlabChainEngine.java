package com.agriconnect.supplychain.mandipriceengine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BulkB2bTierSlabChainEngine {

    public record BulkB2bTierSlabControlSpec(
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

    public record BulkB2bTierSlabComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<BulkB2bTierSlabControlSpec> exceptionsFound
    ) {}

    private final Map<String, BulkB2bTierSlabControlSpec> specLedger = new LinkedHashMap<>();

    public BulkB2bTierSlabChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<BulkB2bTierSlabControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public BulkB2bTierSlabComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<BulkB2bTierSlabControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new BulkB2bTierSlabComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<BulkB2bTierSlabControlSpec> loadHarvestStageSpecs() {
        List<BulkB2bTierSlabControlSpec> rows = new ArrayList<>(22);
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_001",
            "horeca_crate_tier_fpoaggregation",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            48,
            2,
            1.15,
            96.4,
            "BulkB2bTierSlab_FpoAggregation_horeca_crate_tier_Lot001"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_002",
            "kirana_daily_moq_packhouseline",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            76,
            3,
            1.3,
            93.0,
            "BulkB2bTierSlab_PackhouseLine_kirana_daily_moq_Lot002"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_003",
            "contract_lock_price_reefertrunkline",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            119,
            4,
            1.45,
            89.2,
            "BulkB2bTierSlab_ReeferTrunkLine_contract_lock_price_Lot003"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_004",
            "volatility_collar_hyperlocaldarkstore",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            172,
            5,
            1.6,
            84.7,
            "BulkB2bTierSlab_HyperlocalDarkStore_volatility_collar_Lot004"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_005",
            "volume_rebate_pool_horecakitchensupply",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            235,
            1,
            1.75,
            80.2,
            "BulkB2bTierSlab_HorecaKitchenSupply_volume_rebate_pool_Lot005"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_006",
            "horeca_crate_tier_mandispotauction",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            48,
            2,
            1.9,
            97.0,
            "BulkB2bTierSlab_MandiSpotAuction_horeca_crate_tier_Lot006"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_007",
            "kirana_daily_moq_pulpprocessingdiv",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            66,
            3,
            2.05,
            96.4,
            "BulkB2bTierSlab_PulpProcessingDiv_kirana_daily_moq_Lot007"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_008",
            "contract_lock_price_villagecollection",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            94,
            4,
            1.0,
            93.0,
            "BulkB2bTierSlab_VillageCollection_contract_lock_price_Lot008"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_009",
            "volatility_collar_hydrocoolingbay",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            137,
            5,
            1.15,
            89.2,
            "BulkB2bTierSlab_HydroCoolingBay_volatility_collar_Lot009"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_010",
            "volume_rebate_pool_controlledatmos",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            190,
            1,
            1.3,
            84.7,
            "BulkB2bTierSlab_ControlledAtmos_volume_rebate_pool_Lot010"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_011",
            "horeca_crate_tier_citycrossdock",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            253,
            2,
            1.45,
            80.2,
            "BulkB2bTierSlab_CityCrossDock_horeca_crate_tier_Lot011"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_012",
            "kirana_daily_moq_kiranamorningdrop",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            66,
            3,
            1.6,
            97.0,
            "BulkB2bTierSlab_KiranaMorningDrop_kirana_daily_moq_Lot012"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_013",
            "contract_lock_price_directharvestbox",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            84,
            4,
            1.75,
            96.4,
            "BulkB2bTierSlab_DirectHarvestBox_contract_lock_price_Lot013"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_014",
            "volatility_collar_exportphytolane",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            112,
            5,
            1.9,
            93.0,
            "BulkB2bTierSlab_ExportPhytoLane_volatility_collar_Lot014"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_015",
            "volume_rebate_pool_foodbankrecovery",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            155,
            1,
            2.05,
            89.2,
            "BulkB2bTierSlab_FoodBankRecovery_volume_rebate_pool_Lot015"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_016",
            "horeca_crate_tier_fpoaggregation",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            208,
            2,
            1.0,
            84.7,
            "BulkB2bTierSlab_FpoAggregation_horeca_crate_tier_Lot016"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_017",
            "kirana_daily_moq_packhouseline",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            271,
            3,
            1.15,
            80.2,
            "BulkB2bTierSlab_PackhouseLine_kirana_daily_moq_Lot017"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_018",
            "contract_lock_price_reefertrunkline",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            84,
            4,
            1.3,
            97.0,
            "BulkB2bTierSlab_ReeferTrunkLine_contract_lock_price_Lot018"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_019",
            "volatility_collar_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            45,
            5,
            1.45,
            96.4,
            "BulkB2bTierSlab_HyperlocalDarkStore_volatility_collar_Lot019"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_020",
            "volume_rebate_pool_horecakitchensupply",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            73,
            1,
            1.6,
            93.0,
            "BulkB2bTierSlab_HorecaKitchenSupply_volume_rebate_pool_Lot020"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_021",
            "horeca_crate_tier_mandispotauction",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            116,
            2,
            1.75,
            89.2,
            "BulkB2bTierSlab_MandiSpotAuction_horeca_crate_tier_Lot021"
        ));
        return rows;
    }

    private static List<BulkB2bTierSlabControlSpec> loadSortingStageSpecs() {
        List<BulkB2bTierSlabControlSpec> rows = new ArrayList<>(22);
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_022",
            "kirana_daily_moq_hyperlocaldarkstore",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "TableGrapes_BulkB2bTierSlab",
            229,
            3,
            1.9,
            81.4,
            "BulkB2bTierSlab_HyperlocalDarkStore_kirana_daily_moq_Lot022"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_023",
            "contract_lock_price_horecakitchensupply",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "HighOilGroundnut_BulkB2bTierSlab",
            42,
            4,
            2.05,
            93.2,
            "BulkB2bTierSlab_HorecaKitchenSupply_contract_lock_price_Lot023"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_024",
            "volatility_collar_mandispotauction",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "LeafyGreens_BulkB2bTierSlab",
            60,
            5,
            1.0,
            97.0,
            "BulkB2bTierSlab_MandiSpotAuction_volatility_collar_Lot024"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_025",
            "volume_rebate_pool_pulpprocessingdiv",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "BasmatiPaddy_BulkB2bTierSlab",
            88,
            1,
            1.15,
            94.2,
            "BulkB2bTierSlab_PulpProcessingDiv_volume_rebate_pool_Lot025"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_026",
            "horeca_crate_tier_villagecollection",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "ExoticBerries_BulkB2bTierSlab",
            131,
            2,
            1.3,
            90.4,
            "BulkB2bTierSlab_VillageCollection_horeca_crate_tier_Lot026"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_027",
            "kirana_daily_moq_hydrocoolingbay",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "TableGrapes_BulkB2bTierSlab",
            184,
            3,
            1.45,
            85.9,
            "BulkB2bTierSlab_HydroCoolingBay_kirana_daily_moq_Lot027"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_028",
            "contract_lock_price_controlledatmos",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "HighOilGroundnut_BulkB2bTierSlab",
            247,
            4,
            1.6,
            81.4,
            "BulkB2bTierSlab_ControlledAtmos_contract_lock_price_Lot028"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_029",
            "volatility_collar_citycrossdock",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "LeafyGreens_BulkB2bTierSlab",
            60,
            5,
            1.75,
            93.2,
            "BulkB2bTierSlab_CityCrossDock_volatility_collar_Lot029"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_030",
            "volume_rebate_pool_kiranamorningdrop",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "BasmatiPaddy_BulkB2bTierSlab",
            78,
            1,
            1.9,
            97.0,
            "BulkB2bTierSlab_KiranaMorningDrop_volume_rebate_pool_Lot030"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_031",
            "horeca_crate_tier_directharvestbox",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "ExoticBerries_BulkB2bTierSlab",
            106,
            2,
            2.05,
            94.2,
            "BulkB2bTierSlab_DirectHarvestBox_horeca_crate_tier_Lot031"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_032",
            "kirana_daily_moq_exportphytolane",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "TableGrapes_BulkB2bTierSlab",
            149,
            3,
            1.0,
            90.4,
            "BulkB2bTierSlab_ExportPhytoLane_kirana_daily_moq_Lot032"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_033",
            "contract_lock_price_foodbankrecovery",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "HighOilGroundnut_BulkB2bTierSlab",
            202,
            4,
            1.15,
            85.9,
            "BulkB2bTierSlab_FoodBankRecovery_contract_lock_price_Lot033"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_034",
            "volatility_collar_fpoaggregation",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "LeafyGreens_BulkB2bTierSlab",
            265,
            5,
            1.3,
            81.4,
            "BulkB2bTierSlab_FpoAggregation_volatility_collar_Lot034"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_035",
            "volume_rebate_pool_packhouseline",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "BasmatiPaddy_BulkB2bTierSlab",
            78,
            1,
            1.45,
            93.2,
            "BulkB2bTierSlab_PackhouseLine_volume_rebate_pool_Lot035"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_036",
            "horeca_crate_tier_reefertrunkline",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "ExoticBerries_BulkB2bTierSlab",
            96,
            2,
            1.6,
            97.0,
            "BulkB2bTierSlab_ReeferTrunkLine_horeca_crate_tier_Lot036"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_037",
            "kirana_daily_moq_hyperlocaldarkstore",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "TableGrapes_BulkB2bTierSlab",
            124,
            3,
            1.75,
            94.2,
            "BulkB2bTierSlab_HyperlocalDarkStore_kirana_daily_moq_Lot037"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_038",
            "contract_lock_price_horecakitchensupply",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "HighOilGroundnut_BulkB2bTierSlab",
            110,
            4,
            1.9,
            90.4,
            "BulkB2bTierSlab_HorecaKitchenSupply_contract_lock_price_Lot038"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_039",
            "volatility_collar_mandispotauction",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "LeafyGreens_BulkB2bTierSlab",
            163,
            5,
            2.05,
            85.9,
            "BulkB2bTierSlab_MandiSpotAuction_volatility_collar_Lot039"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_040",
            "volume_rebate_pool_pulpprocessingdiv",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "BasmatiPaddy_BulkB2bTierSlab",
            226,
            1,
            1.0,
            81.4,
            "BulkB2bTierSlab_PulpProcessingDiv_volume_rebate_pool_Lot040"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_041",
            "horeca_crate_tier_villagecollection",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "ExoticBerries_BulkB2bTierSlab",
            39,
            2,
            1.15,
            93.2,
            "BulkB2bTierSlab_VillageCollection_horeca_crate_tier_Lot041"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_042",
            "kirana_daily_moq_hydrocoolingbay",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "TableGrapes_BulkB2bTierSlab",
            57,
            3,
            1.3,
            97.0,
            "BulkB2bTierSlab_HydroCoolingBay_kirana_daily_moq_Lot042"
        ));
        return rows;
    }

    private static List<BulkB2bTierSlabControlSpec> loadColdTransitStageSpecs() {
        List<BulkB2bTierSlabControlSpec> rows = new ArrayList<>(22);
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_043",
            "contract_lock_price_pulpprocessingdiv",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            125,
            4,
            1.45,
            91.6,
            "BulkB2bTierSlab_PulpProcessingDiv_contract_lock_price_Lot043"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_044",
            "volatility_collar_villagecollection",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            178,
            5,
            1.6,
            87.1,
            "BulkB2bTierSlab_VillageCollection_volatility_collar_Lot044"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_045",
            "volume_rebate_pool_hydrocoolingbay",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            241,
            1,
            1.75,
            82.6,
            "BulkB2bTierSlab_HydroCoolingBay_volume_rebate_pool_Lot045"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_046",
            "horeca_crate_tier_controlledatmos",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            54,
            2,
            1.9,
            94.4,
            "BulkB2bTierSlab_ControlledAtmos_horeca_crate_tier_Lot046"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_047",
            "kirana_daily_moq_citycrossdock",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            72,
            3,
            2.05,
            91.6,
            "BulkB2bTierSlab_CityCrossDock_kirana_daily_moq_Lot047"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_048",
            "contract_lock_price_kiranamorningdrop",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            100,
            4,
            1.0,
            95.4,
            "BulkB2bTierSlab_KiranaMorningDrop_contract_lock_price_Lot048"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_049",
            "volatility_collar_directharvestbox",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            143,
            5,
            1.15,
            91.6,
            "BulkB2bTierSlab_DirectHarvestBox_volatility_collar_Lot049"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_050",
            "volume_rebate_pool_exportphytolane",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            196,
            1,
            1.3,
            87.1,
            "BulkB2bTierSlab_ExportPhytoLane_volume_rebate_pool_Lot050"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_051",
            "horeca_crate_tier_foodbankrecovery",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            259,
            2,
            1.45,
            82.6,
            "BulkB2bTierSlab_FoodBankRecovery_horeca_crate_tier_Lot051"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_052",
            "kirana_daily_moq_fpoaggregation",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            72,
            3,
            1.6,
            94.4,
            "BulkB2bTierSlab_FpoAggregation_kirana_daily_moq_Lot052"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_053",
            "contract_lock_price_packhouseline",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            90,
            4,
            1.75,
            91.6,
            "BulkB2bTierSlab_PackhouseLine_contract_lock_price_Lot053"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_054",
            "volatility_collar_reefertrunkline",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            118,
            5,
            1.9,
            95.4,
            "BulkB2bTierSlab_ReeferTrunkLine_volatility_collar_Lot054"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_055",
            "volume_rebate_pool_hyperlocaldarkstore",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            161,
            1,
            2.05,
            91.6,
            "BulkB2bTierSlab_HyperlocalDarkStore_volume_rebate_pool_Lot055"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_056",
            "horeca_crate_tier_horecakitchensupply",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            214,
            2,
            1.0,
            87.1,
            "BulkB2bTierSlab_HorecaKitchenSupply_horeca_crate_tier_Lot056"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_057",
            "kirana_daily_moq_mandispotauction",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            220,
            3,
            1.15,
            82.6,
            "BulkB2bTierSlab_MandiSpotAuction_kirana_daily_moq_Lot057"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_058",
            "contract_lock_price_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            33,
            4,
            1.3,
            94.4,
            "BulkB2bTierSlab_PulpProcessingDiv_contract_lock_price_Lot058"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_059",
            "volatility_collar_villagecollection",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            51,
            5,
            1.45,
            91.6,
            "BulkB2bTierSlab_VillageCollection_volatility_collar_Lot059"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_060",
            "volume_rebate_pool_hydrocoolingbay",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            79,
            1,
            1.6,
            95.4,
            "BulkB2bTierSlab_HydroCoolingBay_volume_rebate_pool_Lot060"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_061",
            "horeca_crate_tier_controlledatmos",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            122,
            2,
            1.75,
            91.6,
            "BulkB2bTierSlab_ControlledAtmos_horeca_crate_tier_Lot061"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_062",
            "kirana_daily_moq_citycrossdock",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            175,
            3,
            1.9,
            87.1,
            "BulkB2bTierSlab_CityCrossDock_kirana_daily_moq_Lot062"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_063",
            "contract_lock_price_kiranamorningdrop",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            238,
            4,
            2.05,
            82.6,
            "BulkB2bTierSlab_KiranaMorningDrop_contract_lock_price_Lot063"
        ));
        return rows;
    }

    private static List<BulkB2bTierSlabControlSpec> loadDarkStoreStageSpecs() {
        List<BulkB2bTierSlabControlSpec> rows = new ArrayList<>(22);
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_064",
            "volatility_collar_controlledatmos",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "BasmatiPaddy_BulkB2bTierSlab",
            66,
            5,
            1.0,
            92.8,
            "BulkB2bTierSlab_ControlledAtmos_volatility_collar_Lot064"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_065",
            "volume_rebate_pool_citycrossdock",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "ExoticBerries_BulkB2bTierSlab",
            94,
            1,
            1.15,
            89.4,
            "BulkB2bTierSlab_CityCrossDock_volume_rebate_pool_Lot065"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_066",
            "horeca_crate_tier_kiranamorningdrop",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "TableGrapes_BulkB2bTierSlab",
            137,
            2,
            1.3,
            92.8,
            "BulkB2bTierSlab_KiranaMorningDrop_horeca_crate_tier_Lot066"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_067",
            "kirana_daily_moq_directharvestbox",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "HighOilGroundnut_BulkB2bTierSlab",
            190,
            3,
            1.45,
            88.3,
            "BulkB2bTierSlab_DirectHarvestBox_kirana_daily_moq_Lot067"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_068",
            "contract_lock_price_exportphytolane",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "LeafyGreens_BulkB2bTierSlab",
            253,
            4,
            1.6,
            83.8,
            "BulkB2bTierSlab_ExportPhytoLane_contract_lock_price_Lot068"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_069",
            "volatility_collar_foodbankrecovery",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "BasmatiPaddy_BulkB2bTierSlab",
            66,
            5,
            1.75,
            95.6,
            "BulkB2bTierSlab_FoodBankRecovery_volatility_collar_Lot069"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_070",
            "volume_rebate_pool_fpoaggregation",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "ExoticBerries_BulkB2bTierSlab",
            84,
            1,
            1.9,
            92.8,
            "BulkB2bTierSlab_FpoAggregation_volume_rebate_pool_Lot070"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_071",
            "horeca_crate_tier_packhouseline",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "TableGrapes_BulkB2bTierSlab",
            112,
            2,
            2.05,
            89.4,
            "BulkB2bTierSlab_PackhouseLine_horeca_crate_tier_Lot071"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_072",
            "kirana_daily_moq_reefertrunkline",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "HighOilGroundnut_BulkB2bTierSlab",
            155,
            3,
            1.0,
            92.8,
            "BulkB2bTierSlab_ReeferTrunkLine_kirana_daily_moq_Lot072"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_073",
            "contract_lock_price_hyperlocaldarkstore",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "LeafyGreens_BulkB2bTierSlab",
            208,
            4,
            1.15,
            88.3,
            "BulkB2bTierSlab_HyperlocalDarkStore_contract_lock_price_Lot073"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_074",
            "volatility_collar_horecakitchensupply",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "BasmatiPaddy_BulkB2bTierSlab",
            271,
            5,
            1.3,
            83.8,
            "BulkB2bTierSlab_HorecaKitchenSupply_volatility_collar_Lot074"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_075",
            "volume_rebate_pool_mandispotauction",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "ExoticBerries_BulkB2bTierSlab",
            84,
            1,
            1.45,
            95.6,
            "BulkB2bTierSlab_MandiSpotAuction_volume_rebate_pool_Lot075"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_076",
            "horeca_crate_tier_pulpprocessingdiv",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "TableGrapes_BulkB2bTierSlab",
            45,
            2,
            1.6,
            92.8,
            "BulkB2bTierSlab_PulpProcessingDiv_horeca_crate_tier_Lot076"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_077",
            "kirana_daily_moq_villagecollection",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "HighOilGroundnut_BulkB2bTierSlab",
            73,
            3,
            1.75,
            89.4,
            "BulkB2bTierSlab_VillageCollection_kirana_daily_moq_Lot077"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_078",
            "contract_lock_price_hydrocoolingbay",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "LeafyGreens_BulkB2bTierSlab",
            116,
            4,
            1.9,
            92.8,
            "BulkB2bTierSlab_HydroCoolingBay_contract_lock_price_Lot078"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_079",
            "volatility_collar_controlledatmos",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "BasmatiPaddy_BulkB2bTierSlab",
            169,
            5,
            2.05,
            88.3,
            "BulkB2bTierSlab_ControlledAtmos_volatility_collar_Lot079"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_080",
            "volume_rebate_pool_citycrossdock",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "ExoticBerries_BulkB2bTierSlab",
            232,
            1,
            1.0,
            83.8,
            "BulkB2bTierSlab_CityCrossDock_volume_rebate_pool_Lot080"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_081",
            "horeca_crate_tier_kiranamorningdrop",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "TableGrapes_BulkB2bTierSlab",
            45,
            2,
            1.15,
            95.6,
            "BulkB2bTierSlab_KiranaMorningDrop_horeca_crate_tier_Lot081"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_082",
            "kirana_daily_moq_directharvestbox",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "HighOilGroundnut_BulkB2bTierSlab",
            63,
            3,
            1.3,
            92.8,
            "BulkB2bTierSlab_DirectHarvestBox_kirana_daily_moq_Lot082"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_083",
            "contract_lock_price_exportphytolane",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "LeafyGreens_BulkB2bTierSlab",
            91,
            4,
            1.45,
            89.4,
            "BulkB2bTierSlab_ExportPhytoLane_contract_lock_price_Lot083"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_084",
            "volatility_collar_foodbankrecovery",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "BasmatiPaddy_BulkB2bTierSlab",
            134,
            5,
            1.6,
            92.8,
            "BulkB2bTierSlab_FoodBankRecovery_volatility_collar_Lot084"
        ));
        return rows;
    }

    private static List<BulkB2bTierSlabControlSpec> loadSettlementStageSpecs() {
        List<BulkB2bTierSlabControlSpec> rows = new ArrayList<>(22);
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_085",
            "volume_rebate_pool_directharvestbox",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            247,
            1,
            1.75,
            85.0,
            "BulkB2bTierSlab_DirectHarvestBox_volume_rebate_pool_Lot085"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_086",
            "horeca_crate_tier_exportphytolane",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            60,
            2,
            1.9,
            96.8,
            "BulkB2bTierSlab_ExportPhytoLane_horeca_crate_tier_Lot086"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_087",
            "kirana_daily_moq_foodbankrecovery",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            78,
            3,
            2.05,
            94.0,
            "BulkB2bTierSlab_FoodBankRecovery_kirana_daily_moq_Lot087"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_088",
            "contract_lock_price_fpoaggregation",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            106,
            4,
            1.0,
            90.6,
            "BulkB2bTierSlab_FpoAggregation_contract_lock_price_Lot088"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_089",
            "volatility_collar_packhouseline",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            149,
            5,
            1.15,
            86.8,
            "BulkB2bTierSlab_PackhouseLine_volatility_collar_Lot089"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_090",
            "volume_rebate_pool_reefertrunkline",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            202,
            1,
            1.3,
            89.5,
            "BulkB2bTierSlab_ReeferTrunkLine_volume_rebate_pool_Lot090"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_091",
            "horeca_crate_tier_hyperlocaldarkstore",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            265,
            2,
            1.45,
            85.0,
            "BulkB2bTierSlab_HyperlocalDarkStore_horeca_crate_tier_Lot091"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_092",
            "kirana_daily_moq_horecakitchensupply",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            78,
            3,
            1.6,
            96.8,
            "BulkB2bTierSlab_HorecaKitchenSupply_kirana_daily_moq_Lot092"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_093",
            "contract_lock_price_mandispotauction",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            96,
            4,
            1.75,
            94.0,
            "BulkB2bTierSlab_MandiSpotAuction_contract_lock_price_Lot093"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_094",
            "volatility_collar_pulpprocessingdiv",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            124,
            5,
            1.9,
            90.6,
            "BulkB2bTierSlab_PulpProcessingDiv_volatility_collar_Lot094"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_095",
            "volume_rebate_pool_villagecollection",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            110,
            1,
            2.05,
            86.8,
            "BulkB2bTierSlab_VillageCollection_volume_rebate_pool_Lot095"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_096",
            "horeca_crate_tier_hydrocoolingbay",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            163,
            2,
            1.0,
            89.5,
            "BulkB2bTierSlab_HydroCoolingBay_horeca_crate_tier_Lot096"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_097",
            "kirana_daily_moq_controlledatmos",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            226,
            3,
            1.15,
            85.0,
            "BulkB2bTierSlab_ControlledAtmos_kirana_daily_moq_Lot097"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_098",
            "contract_lock_price_citycrossdock",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            39,
            4,
            1.3,
            96.8,
            "BulkB2bTierSlab_CityCrossDock_contract_lock_price_Lot098"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_099",
            "volatility_collar_kiranamorningdrop",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            57,
            5,
            1.45,
            94.0,
            "BulkB2bTierSlab_KiranaMorningDrop_volatility_collar_Lot099"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_100",
            "volume_rebate_pool_directharvestbox",
            "UPI_T1_SETTLE_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            85,
            1,
            1.6,
            90.6,
            "BulkB2bTierSlab_DirectHarvestBox_volume_rebate_pool_Lot100"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_horeca_crate_tier_101",
            "horeca_crate_tier_exportphytolane",
            "IOT_LORA_POLL_BULKB2BTIERSLAB",
            "SpiceCardamom_BulkB2bTierSlab",
            128,
            2,
            1.75,
            86.8,
            "BulkB2bTierSlab_ExportPhytoLane_horeca_crate_tier_Lot101"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_kirana_daily_moq_102",
            "kirana_daily_moq_foodbankrecovery",
            "VRP_MILK_RUN_BULKB2BTIERSLAB",
            "CitrusOrchards_BulkB2bTierSlab",
            181,
            3,
            1.9,
            89.5,
            "BulkB2bTierSlab_FoodBankRecovery_kirana_daily_moq_Lot102"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_contract_lock_price_103",
            "contract_lock_price_fpoaggregation",
            "COA_MRL_ASSAY_BULKB2BTIERSLAB",
            "A2DairyColdChain_BulkB2bTierSlab",
            244,
            4,
            2.05,
            85.0,
            "BulkB2bTierSlab_FpoAggregation_contract_lock_price_Lot103"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volatility_collar_104",
            "volatility_collar_packhouseline",
            "COLD_CHAIN_2_4C_BULKB2BTIERSLAB",
            "SolanaceousVeg_BulkB2bTierSlab",
            57,
            5,
            1.0,
            96.8,
            "BulkB2bTierSlab_PackhouseLine_volatility_collar_Lot104"
        ));
        rows.add(new BulkB2bTierSlabControlSpec(
            "ac_bulk_b2b_tier_slab_volume_rebate_pool_105",
            "volume_rebate_pool_reefertrunkline",
            "FEFO_LOT_LOCK_BULKB2BTIERSLAB",
            "DurumWheat_BulkB2bTierSlab",
            75,
            1,
            1.15,
            94.0,
            "BulkB2bTierSlab_ReeferTrunkLine_volume_rebate_pool_Lot105"
        ));
        return rows;
    }

    public double computeBulkB2bTierSlabHorecaCrateTierYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for BulkB2bTierSlab.horeca_crate_tier");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeBulkB2bTierSlabKiranaDailyMoqYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for BulkB2bTierSlab.kirana_daily_moq");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeBulkB2bTierSlabContractLockPriceYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for BulkB2bTierSlab.contract_lock_price");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeBulkB2bTierSlabVolatilityCollarYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for BulkB2bTierSlab.volatility_collar");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeBulkB2bTierSlabVolumeRebatePoolYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for BulkB2bTierSlab.volume_rebate_pool");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
