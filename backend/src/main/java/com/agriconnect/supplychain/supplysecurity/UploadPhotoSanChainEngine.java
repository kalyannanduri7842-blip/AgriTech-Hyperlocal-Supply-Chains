package com.agriconnect.supplychain.supplysecurity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class UploadPhotoSanChainEngine {

    public record UploadPhotoSanControlSpec(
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

    public record UploadPhotoSanComplianceVerdict(
        int checkpointsEvaluated,
        double compositeQualityScore,
        boolean dispatchCleared,
        List<UploadPhotoSanControlSpec> exceptionsFound
    ) {}

    private final Map<String, UploadPhotoSanControlSpec> specLedger = new LinkedHashMap<>();

    public UploadPhotoSanChainEngine() {
        for (var s : loadHarvestStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSortingStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadColdTransitStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadDarkStoreStageSpecs()) { specLedger.put(s.controlCode(), s); }
        for (var s : loadSettlementStageSpecs()) { specLedger.put(s.controlCode(), s); }
    }

    public List<UploadPhotoSanControlSpec> listControlSpecs() {
        return Collections.unmodifiableList(new ArrayList<>(specLedger.values()));
    }

    public UploadPhotoSanComplianceVerdict evaluateLotCompliance(Map<String, Double> measuredSignals) {
        double weightedSum = 0.0;
        double weightDenom = 0.0;
        List<UploadPhotoSanControlSpec> failed = new ArrayList<>();
        for (var spec : specLedger.values()) {
            double observed = measuredSignals.getOrDefault(spec.controlCode(), 0.0);
            weightedSum += observed * spec.weightFactor();
            weightDenom += spec.weightFactor();
            if (observed < spec.complianceMinPct()) {
                failed.add(spec);
            }
        }
        double score = weightDenom <= 0.0 ? 0.0 : Math.round((weightedSum / weightDenom) * 100.0) / 100.0;
        return new UploadPhotoSanComplianceVerdict(specLedger.size(), score, failed.isEmpty() && score >= 82.0, failed);
    }

    private static List<UploadPhotoSanControlSpec> loadHarvestStageSpecs() {
        List<UploadPhotoSanControlSpec> rows = new ArrayList<>(22);
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_001",
            "exif_gps_verify_fpoaggregation",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            48,
            2,
            1.15,
            96.4,
            "UploadPhotoSan_FpoAggregation_exif_gps_verify_Lot001"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_002",
            "magic_jpeg_png_packhouseline",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            76,
            3,
            1.3,
            93.0,
            "UploadPhotoSan_PackhouseLine_magic_jpeg_png_Lot002"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_003",
            "max_size_4mb_reefertrunkline",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            119,
            4,
            1.45,
            89.2,
            "UploadPhotoSan_ReeferTrunkLine_max_size_4mb_Lot003"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_004",
            "virus_av_hook_hyperlocaldarkstore",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            172,
            5,
            1.6,
            84.7,
            "UploadPhotoSan_HyperlocalDarkStore_virus_av_hook_Lot004"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_005",
            "uuid_key_store_horecakitchensupply",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            235,
            1,
            1.75,
            80.2,
            "UploadPhotoSan_HorecaKitchenSupply_uuid_key_store_Lot005"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_006",
            "exif_gps_verify_mandispotauction",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            48,
            2,
            1.9,
            97.0,
            "UploadPhotoSan_MandiSpotAuction_exif_gps_verify_Lot006"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_007",
            "magic_jpeg_png_pulpprocessingdiv",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            66,
            3,
            2.05,
            96.4,
            "UploadPhotoSan_PulpProcessingDiv_magic_jpeg_png_Lot007"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_008",
            "max_size_4mb_villagecollection",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            94,
            4,
            1.0,
            93.0,
            "UploadPhotoSan_VillageCollection_max_size_4mb_Lot008"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_009",
            "virus_av_hook_hydrocoolingbay",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            137,
            5,
            1.15,
            89.2,
            "UploadPhotoSan_HydroCoolingBay_virus_av_hook_Lot009"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_010",
            "uuid_key_store_controlledatmos",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            190,
            1,
            1.3,
            84.7,
            "UploadPhotoSan_ControlledAtmos_uuid_key_store_Lot010"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_011",
            "exif_gps_verify_citycrossdock",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            253,
            2,
            1.45,
            80.2,
            "UploadPhotoSan_CityCrossDock_exif_gps_verify_Lot011"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_012",
            "magic_jpeg_png_kiranamorningdrop",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            66,
            3,
            1.6,
            97.0,
            "UploadPhotoSan_KiranaMorningDrop_magic_jpeg_png_Lot012"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_013",
            "max_size_4mb_directharvestbox",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            84,
            4,
            1.75,
            96.4,
            "UploadPhotoSan_DirectHarvestBox_max_size_4mb_Lot013"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_014",
            "virus_av_hook_exportphytolane",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            112,
            5,
            1.9,
            93.0,
            "UploadPhotoSan_ExportPhytoLane_virus_av_hook_Lot014"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_015",
            "uuid_key_store_foodbankrecovery",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            155,
            1,
            2.05,
            89.2,
            "UploadPhotoSan_FoodBankRecovery_uuid_key_store_Lot015"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_016",
            "exif_gps_verify_fpoaggregation",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            208,
            2,
            1.0,
            84.7,
            "UploadPhotoSan_FpoAggregation_exif_gps_verify_Lot016"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_017",
            "magic_jpeg_png_packhouseline",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            271,
            3,
            1.15,
            80.2,
            "UploadPhotoSan_PackhouseLine_magic_jpeg_png_Lot017"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_018",
            "max_size_4mb_reefertrunkline",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            84,
            4,
            1.3,
            97.0,
            "UploadPhotoSan_ReeferTrunkLine_max_size_4mb_Lot018"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_019",
            "virus_av_hook_hyperlocaldarkstore",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            45,
            5,
            1.45,
            96.4,
            "UploadPhotoSan_HyperlocalDarkStore_virus_av_hook_Lot019"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_020",
            "uuid_key_store_horecakitchensupply",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            73,
            1,
            1.6,
            93.0,
            "UploadPhotoSan_HorecaKitchenSupply_uuid_key_store_Lot020"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_021",
            "exif_gps_verify_mandispotauction",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            116,
            2,
            1.75,
            89.2,
            "UploadPhotoSan_MandiSpotAuction_exif_gps_verify_Lot021"
        ));
        return rows;
    }

    private static List<UploadPhotoSanControlSpec> loadSortingStageSpecs() {
        List<UploadPhotoSanControlSpec> rows = new ArrayList<>(22);
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_022",
            "magic_jpeg_png_hyperlocaldarkstore",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "TableGrapes_UploadPhotoSan",
            229,
            3,
            1.9,
            81.4,
            "UploadPhotoSan_HyperlocalDarkStore_magic_jpeg_png_Lot022"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_023",
            "max_size_4mb_horecakitchensupply",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "HighOilGroundnut_UploadPhotoSan",
            42,
            4,
            2.05,
            93.2,
            "UploadPhotoSan_HorecaKitchenSupply_max_size_4mb_Lot023"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_024",
            "virus_av_hook_mandispotauction",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "LeafyGreens_UploadPhotoSan",
            60,
            5,
            1.0,
            97.0,
            "UploadPhotoSan_MandiSpotAuction_virus_av_hook_Lot024"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_025",
            "uuid_key_store_pulpprocessingdiv",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "BasmatiPaddy_UploadPhotoSan",
            88,
            1,
            1.15,
            94.2,
            "UploadPhotoSan_PulpProcessingDiv_uuid_key_store_Lot025"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_026",
            "exif_gps_verify_villagecollection",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "ExoticBerries_UploadPhotoSan",
            131,
            2,
            1.3,
            90.4,
            "UploadPhotoSan_VillageCollection_exif_gps_verify_Lot026"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_027",
            "magic_jpeg_png_hydrocoolingbay",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "TableGrapes_UploadPhotoSan",
            184,
            3,
            1.45,
            85.9,
            "UploadPhotoSan_HydroCoolingBay_magic_jpeg_png_Lot027"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_028",
            "max_size_4mb_controlledatmos",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "HighOilGroundnut_UploadPhotoSan",
            247,
            4,
            1.6,
            81.4,
            "UploadPhotoSan_ControlledAtmos_max_size_4mb_Lot028"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_029",
            "virus_av_hook_citycrossdock",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "LeafyGreens_UploadPhotoSan",
            60,
            5,
            1.75,
            93.2,
            "UploadPhotoSan_CityCrossDock_virus_av_hook_Lot029"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_030",
            "uuid_key_store_kiranamorningdrop",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "BasmatiPaddy_UploadPhotoSan",
            78,
            1,
            1.9,
            97.0,
            "UploadPhotoSan_KiranaMorningDrop_uuid_key_store_Lot030"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_031",
            "exif_gps_verify_directharvestbox",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "ExoticBerries_UploadPhotoSan",
            106,
            2,
            2.05,
            94.2,
            "UploadPhotoSan_DirectHarvestBox_exif_gps_verify_Lot031"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_032",
            "magic_jpeg_png_exportphytolane",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "TableGrapes_UploadPhotoSan",
            149,
            3,
            1.0,
            90.4,
            "UploadPhotoSan_ExportPhytoLane_magic_jpeg_png_Lot032"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_033",
            "max_size_4mb_foodbankrecovery",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "HighOilGroundnut_UploadPhotoSan",
            202,
            4,
            1.15,
            85.9,
            "UploadPhotoSan_FoodBankRecovery_max_size_4mb_Lot033"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_034",
            "virus_av_hook_fpoaggregation",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "LeafyGreens_UploadPhotoSan",
            265,
            5,
            1.3,
            81.4,
            "UploadPhotoSan_FpoAggregation_virus_av_hook_Lot034"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_035",
            "uuid_key_store_packhouseline",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "BasmatiPaddy_UploadPhotoSan",
            78,
            1,
            1.45,
            93.2,
            "UploadPhotoSan_PackhouseLine_uuid_key_store_Lot035"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_036",
            "exif_gps_verify_reefertrunkline",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "ExoticBerries_UploadPhotoSan",
            96,
            2,
            1.6,
            97.0,
            "UploadPhotoSan_ReeferTrunkLine_exif_gps_verify_Lot036"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_037",
            "magic_jpeg_png_hyperlocaldarkstore",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "TableGrapes_UploadPhotoSan",
            124,
            3,
            1.75,
            94.2,
            "UploadPhotoSan_HyperlocalDarkStore_magic_jpeg_png_Lot037"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_038",
            "max_size_4mb_horecakitchensupply",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "HighOilGroundnut_UploadPhotoSan",
            110,
            4,
            1.9,
            90.4,
            "UploadPhotoSan_HorecaKitchenSupply_max_size_4mb_Lot038"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_039",
            "virus_av_hook_mandispotauction",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "LeafyGreens_UploadPhotoSan",
            163,
            5,
            2.05,
            85.9,
            "UploadPhotoSan_MandiSpotAuction_virus_av_hook_Lot039"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_040",
            "uuid_key_store_pulpprocessingdiv",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "BasmatiPaddy_UploadPhotoSan",
            226,
            1,
            1.0,
            81.4,
            "UploadPhotoSan_PulpProcessingDiv_uuid_key_store_Lot040"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_041",
            "exif_gps_verify_villagecollection",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "ExoticBerries_UploadPhotoSan",
            39,
            2,
            1.15,
            93.2,
            "UploadPhotoSan_VillageCollection_exif_gps_verify_Lot041"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_042",
            "magic_jpeg_png_hydrocoolingbay",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "TableGrapes_UploadPhotoSan",
            57,
            3,
            1.3,
            97.0,
            "UploadPhotoSan_HydroCoolingBay_magic_jpeg_png_Lot042"
        ));
        return rows;
    }

    private static List<UploadPhotoSanControlSpec> loadColdTransitStageSpecs() {
        List<UploadPhotoSanControlSpec> rows = new ArrayList<>(22);
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_043",
            "max_size_4mb_pulpprocessingdiv",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            125,
            4,
            1.45,
            91.6,
            "UploadPhotoSan_PulpProcessingDiv_max_size_4mb_Lot043"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_044",
            "virus_av_hook_villagecollection",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            178,
            5,
            1.6,
            87.1,
            "UploadPhotoSan_VillageCollection_virus_av_hook_Lot044"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_045",
            "uuid_key_store_hydrocoolingbay",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            241,
            1,
            1.75,
            82.6,
            "UploadPhotoSan_HydroCoolingBay_uuid_key_store_Lot045"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_046",
            "exif_gps_verify_controlledatmos",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            54,
            2,
            1.9,
            94.4,
            "UploadPhotoSan_ControlledAtmos_exif_gps_verify_Lot046"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_047",
            "magic_jpeg_png_citycrossdock",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            72,
            3,
            2.05,
            91.6,
            "UploadPhotoSan_CityCrossDock_magic_jpeg_png_Lot047"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_048",
            "max_size_4mb_kiranamorningdrop",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            100,
            4,
            1.0,
            95.4,
            "UploadPhotoSan_KiranaMorningDrop_max_size_4mb_Lot048"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_049",
            "virus_av_hook_directharvestbox",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            143,
            5,
            1.15,
            91.6,
            "UploadPhotoSan_DirectHarvestBox_virus_av_hook_Lot049"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_050",
            "uuid_key_store_exportphytolane",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            196,
            1,
            1.3,
            87.1,
            "UploadPhotoSan_ExportPhytoLane_uuid_key_store_Lot050"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_051",
            "exif_gps_verify_foodbankrecovery",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            259,
            2,
            1.45,
            82.6,
            "UploadPhotoSan_FoodBankRecovery_exif_gps_verify_Lot051"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_052",
            "magic_jpeg_png_fpoaggregation",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            72,
            3,
            1.6,
            94.4,
            "UploadPhotoSan_FpoAggregation_magic_jpeg_png_Lot052"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_053",
            "max_size_4mb_packhouseline",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            90,
            4,
            1.75,
            91.6,
            "UploadPhotoSan_PackhouseLine_max_size_4mb_Lot053"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_054",
            "virus_av_hook_reefertrunkline",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            118,
            5,
            1.9,
            95.4,
            "UploadPhotoSan_ReeferTrunkLine_virus_av_hook_Lot054"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_055",
            "uuid_key_store_hyperlocaldarkstore",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            161,
            1,
            2.05,
            91.6,
            "UploadPhotoSan_HyperlocalDarkStore_uuid_key_store_Lot055"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_056",
            "exif_gps_verify_horecakitchensupply",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            214,
            2,
            1.0,
            87.1,
            "UploadPhotoSan_HorecaKitchenSupply_exif_gps_verify_Lot056"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_057",
            "magic_jpeg_png_mandispotauction",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            220,
            3,
            1.15,
            82.6,
            "UploadPhotoSan_MandiSpotAuction_magic_jpeg_png_Lot057"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_058",
            "max_size_4mb_pulpprocessingdiv",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            33,
            4,
            1.3,
            94.4,
            "UploadPhotoSan_PulpProcessingDiv_max_size_4mb_Lot058"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_059",
            "virus_av_hook_villagecollection",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            51,
            5,
            1.45,
            91.6,
            "UploadPhotoSan_VillageCollection_virus_av_hook_Lot059"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_060",
            "uuid_key_store_hydrocoolingbay",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            79,
            1,
            1.6,
            95.4,
            "UploadPhotoSan_HydroCoolingBay_uuid_key_store_Lot060"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_061",
            "exif_gps_verify_controlledatmos",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            122,
            2,
            1.75,
            91.6,
            "UploadPhotoSan_ControlledAtmos_exif_gps_verify_Lot061"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_062",
            "magic_jpeg_png_citycrossdock",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            175,
            3,
            1.9,
            87.1,
            "UploadPhotoSan_CityCrossDock_magic_jpeg_png_Lot062"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_063",
            "max_size_4mb_kiranamorningdrop",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            238,
            4,
            2.05,
            82.6,
            "UploadPhotoSan_KiranaMorningDrop_max_size_4mb_Lot063"
        ));
        return rows;
    }

    private static List<UploadPhotoSanControlSpec> loadDarkStoreStageSpecs() {
        List<UploadPhotoSanControlSpec> rows = new ArrayList<>(22);
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_064",
            "virus_av_hook_controlledatmos",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "BasmatiPaddy_UploadPhotoSan",
            66,
            5,
            1.0,
            92.8,
            "UploadPhotoSan_ControlledAtmos_virus_av_hook_Lot064"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_065",
            "uuid_key_store_citycrossdock",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "ExoticBerries_UploadPhotoSan",
            94,
            1,
            1.15,
            89.4,
            "UploadPhotoSan_CityCrossDock_uuid_key_store_Lot065"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_066",
            "exif_gps_verify_kiranamorningdrop",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "TableGrapes_UploadPhotoSan",
            137,
            2,
            1.3,
            92.8,
            "UploadPhotoSan_KiranaMorningDrop_exif_gps_verify_Lot066"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_067",
            "magic_jpeg_png_directharvestbox",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "HighOilGroundnut_UploadPhotoSan",
            190,
            3,
            1.45,
            88.3,
            "UploadPhotoSan_DirectHarvestBox_magic_jpeg_png_Lot067"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_068",
            "max_size_4mb_exportphytolane",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "LeafyGreens_UploadPhotoSan",
            253,
            4,
            1.6,
            83.8,
            "UploadPhotoSan_ExportPhytoLane_max_size_4mb_Lot068"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_069",
            "virus_av_hook_foodbankrecovery",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "BasmatiPaddy_UploadPhotoSan",
            66,
            5,
            1.75,
            95.6,
            "UploadPhotoSan_FoodBankRecovery_virus_av_hook_Lot069"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_070",
            "uuid_key_store_fpoaggregation",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "ExoticBerries_UploadPhotoSan",
            84,
            1,
            1.9,
            92.8,
            "UploadPhotoSan_FpoAggregation_uuid_key_store_Lot070"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_071",
            "exif_gps_verify_packhouseline",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "TableGrapes_UploadPhotoSan",
            112,
            2,
            2.05,
            89.4,
            "UploadPhotoSan_PackhouseLine_exif_gps_verify_Lot071"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_072",
            "magic_jpeg_png_reefertrunkline",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "HighOilGroundnut_UploadPhotoSan",
            155,
            3,
            1.0,
            92.8,
            "UploadPhotoSan_ReeferTrunkLine_magic_jpeg_png_Lot072"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_073",
            "max_size_4mb_hyperlocaldarkstore",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "LeafyGreens_UploadPhotoSan",
            208,
            4,
            1.15,
            88.3,
            "UploadPhotoSan_HyperlocalDarkStore_max_size_4mb_Lot073"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_074",
            "virus_av_hook_horecakitchensupply",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "BasmatiPaddy_UploadPhotoSan",
            271,
            5,
            1.3,
            83.8,
            "UploadPhotoSan_HorecaKitchenSupply_virus_av_hook_Lot074"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_075",
            "uuid_key_store_mandispotauction",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "ExoticBerries_UploadPhotoSan",
            84,
            1,
            1.45,
            95.6,
            "UploadPhotoSan_MandiSpotAuction_uuid_key_store_Lot075"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_076",
            "exif_gps_verify_pulpprocessingdiv",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "TableGrapes_UploadPhotoSan",
            45,
            2,
            1.6,
            92.8,
            "UploadPhotoSan_PulpProcessingDiv_exif_gps_verify_Lot076"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_077",
            "magic_jpeg_png_villagecollection",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "HighOilGroundnut_UploadPhotoSan",
            73,
            3,
            1.75,
            89.4,
            "UploadPhotoSan_VillageCollection_magic_jpeg_png_Lot077"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_078",
            "max_size_4mb_hydrocoolingbay",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "LeafyGreens_UploadPhotoSan",
            116,
            4,
            1.9,
            92.8,
            "UploadPhotoSan_HydroCoolingBay_max_size_4mb_Lot078"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_079",
            "virus_av_hook_controlledatmos",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "BasmatiPaddy_UploadPhotoSan",
            169,
            5,
            2.05,
            88.3,
            "UploadPhotoSan_ControlledAtmos_virus_av_hook_Lot079"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_080",
            "uuid_key_store_citycrossdock",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "ExoticBerries_UploadPhotoSan",
            232,
            1,
            1.0,
            83.8,
            "UploadPhotoSan_CityCrossDock_uuid_key_store_Lot080"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_081",
            "exif_gps_verify_kiranamorningdrop",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "TableGrapes_UploadPhotoSan",
            45,
            2,
            1.15,
            95.6,
            "UploadPhotoSan_KiranaMorningDrop_exif_gps_verify_Lot081"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_082",
            "magic_jpeg_png_directharvestbox",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "HighOilGroundnut_UploadPhotoSan",
            63,
            3,
            1.3,
            92.8,
            "UploadPhotoSan_DirectHarvestBox_magic_jpeg_png_Lot082"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_083",
            "max_size_4mb_exportphytolane",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "LeafyGreens_UploadPhotoSan",
            91,
            4,
            1.45,
            89.4,
            "UploadPhotoSan_ExportPhytoLane_max_size_4mb_Lot083"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_084",
            "virus_av_hook_foodbankrecovery",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "BasmatiPaddy_UploadPhotoSan",
            134,
            5,
            1.6,
            92.8,
            "UploadPhotoSan_FoodBankRecovery_virus_av_hook_Lot084"
        ));
        return rows;
    }

    private static List<UploadPhotoSanControlSpec> loadSettlementStageSpecs() {
        List<UploadPhotoSanControlSpec> rows = new ArrayList<>(22);
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_085",
            "uuid_key_store_directharvestbox",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            247,
            1,
            1.75,
            85.0,
            "UploadPhotoSan_DirectHarvestBox_uuid_key_store_Lot085"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_086",
            "exif_gps_verify_exportphytolane",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            60,
            2,
            1.9,
            96.8,
            "UploadPhotoSan_ExportPhytoLane_exif_gps_verify_Lot086"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_087",
            "magic_jpeg_png_foodbankrecovery",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            78,
            3,
            2.05,
            94.0,
            "UploadPhotoSan_FoodBankRecovery_magic_jpeg_png_Lot087"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_088",
            "max_size_4mb_fpoaggregation",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            106,
            4,
            1.0,
            90.6,
            "UploadPhotoSan_FpoAggregation_max_size_4mb_Lot088"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_089",
            "virus_av_hook_packhouseline",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            149,
            5,
            1.15,
            86.8,
            "UploadPhotoSan_PackhouseLine_virus_av_hook_Lot089"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_090",
            "uuid_key_store_reefertrunkline",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            202,
            1,
            1.3,
            89.5,
            "UploadPhotoSan_ReeferTrunkLine_uuid_key_store_Lot090"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_091",
            "exif_gps_verify_hyperlocaldarkstore",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            265,
            2,
            1.45,
            85.0,
            "UploadPhotoSan_HyperlocalDarkStore_exif_gps_verify_Lot091"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_092",
            "magic_jpeg_png_horecakitchensupply",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            78,
            3,
            1.6,
            96.8,
            "UploadPhotoSan_HorecaKitchenSupply_magic_jpeg_png_Lot092"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_093",
            "max_size_4mb_mandispotauction",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            96,
            4,
            1.75,
            94.0,
            "UploadPhotoSan_MandiSpotAuction_max_size_4mb_Lot093"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_094",
            "virus_av_hook_pulpprocessingdiv",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            124,
            5,
            1.9,
            90.6,
            "UploadPhotoSan_PulpProcessingDiv_virus_av_hook_Lot094"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_095",
            "uuid_key_store_villagecollection",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            110,
            1,
            2.05,
            86.8,
            "UploadPhotoSan_VillageCollection_uuid_key_store_Lot095"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_096",
            "exif_gps_verify_hydrocoolingbay",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            163,
            2,
            1.0,
            89.5,
            "UploadPhotoSan_HydroCoolingBay_exif_gps_verify_Lot096"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_097",
            "magic_jpeg_png_controlledatmos",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            226,
            3,
            1.15,
            85.0,
            "UploadPhotoSan_ControlledAtmos_magic_jpeg_png_Lot097"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_098",
            "max_size_4mb_citycrossdock",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            39,
            4,
            1.3,
            96.8,
            "UploadPhotoSan_CityCrossDock_max_size_4mb_Lot098"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_099",
            "virus_av_hook_kiranamorningdrop",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            57,
            5,
            1.45,
            94.0,
            "UploadPhotoSan_KiranaMorningDrop_virus_av_hook_Lot099"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_100",
            "uuid_key_store_directharvestbox",
            "UPI_T1_SETTLE_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            85,
            1,
            1.6,
            90.6,
            "UploadPhotoSan_DirectHarvestBox_uuid_key_store_Lot100"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_exif_gps_verify_101",
            "exif_gps_verify_exportphytolane",
            "IOT_LORA_POLL_UPLOADPHOTOSAN",
            "SpiceCardamom_UploadPhotoSan",
            128,
            2,
            1.75,
            86.8,
            "UploadPhotoSan_ExportPhytoLane_exif_gps_verify_Lot101"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_magic_jpeg_png_102",
            "magic_jpeg_png_foodbankrecovery",
            "VRP_MILK_RUN_UPLOADPHOTOSAN",
            "CitrusOrchards_UploadPhotoSan",
            181,
            3,
            1.9,
            89.5,
            "UploadPhotoSan_FoodBankRecovery_magic_jpeg_png_Lot102"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_max_size_4mb_103",
            "max_size_4mb_fpoaggregation",
            "COA_MRL_ASSAY_UPLOADPHOTOSAN",
            "A2DairyColdChain_UploadPhotoSan",
            244,
            4,
            2.05,
            85.0,
            "UploadPhotoSan_FpoAggregation_max_size_4mb_Lot103"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_virus_av_hook_104",
            "virus_av_hook_packhouseline",
            "COLD_CHAIN_2_4C_UPLOADPHOTOSAN",
            "SolanaceousVeg_UploadPhotoSan",
            57,
            5,
            1.0,
            96.8,
            "UploadPhotoSan_PackhouseLine_virus_av_hook_Lot104"
        ));
        rows.add(new UploadPhotoSanControlSpec(
            "ac_upload_photo_san_uuid_key_store_105",
            "uuid_key_store_reefertrunkline",
            "FEFO_LOT_LOCK_UPLOADPHOTOSAN",
            "DurumWheat_UploadPhotoSan",
            75,
            1,
            1.15,
            94.0,
            "UploadPhotoSan_ReeferTrunkLine_uuid_key_store_Lot105"
        ));
        return rows;
    }

    public double computeUploadPhotoSanExifGpsVerifyYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for UploadPhotoSan.exif_gps_verify");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.2);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 75) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeUploadPhotoSanMagicJpegPngYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for UploadPhotoSan.magic_jpeg_png");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.3);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 95) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeUploadPhotoSanMaxSize4mbYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for UploadPhotoSan.max_size_4mb");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.4);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 115) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeUploadPhotoSanVirusAvHookYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for UploadPhotoSan.virus_av_hook");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.5);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 135) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

    public double computeUploadPhotoSanUuidKeyStoreYieldIndex(double qualityPct, int transitHops, long dwellMinutes) {
        if (transitHops <= 0 || qualityPct < 0.0 || qualityPct > 100.0) {
            throw new IllegalArgumentException("Invalid supply telemetry for UploadPhotoSan.uuid_key_store");
        }
        double hopRetention = Math.max(0.72, 1.0 - (transitHops - 1) * 0.6);
        double thermalDrag = Math.min(16.0, Math.max(0.0, (dwellMinutes - 155) / 25.0));
        return Math.round(Math.max(0.0, qualityPct * hopRetention - thermalDrag) * 100.0) / 100.0;
    }

}
