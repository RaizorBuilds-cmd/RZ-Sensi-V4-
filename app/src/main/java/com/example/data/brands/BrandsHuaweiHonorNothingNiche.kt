package com.example.data.brands

import com.example.model.DeviceProfile
import com.example.model.FormFactor

internal object BrandsHuaweiHonorNothingNiche {
    val entries: List<DeviceProfile> = listOf(
        // === HUAWEI ===
        dpEntry("hw_pura70_ultra", "Huawei", "Pura 70 Ultra", FormFactor.PHONE, "Kirin 9010", listOf(1, 60, 120), listOf(16), 408, 370, 535, "256K–1M (EMUI/HarmonyOS)", "OEM locks persist.logd edits.", touchHz = 300, touchVerified = true, aliases = listOf("hbp-lx9")),
        dpEntry("hw_pura70_pro", "Huawei", "Pura 70 Pro", FormFactor.PHONE, "Kirin 9010", listOf(1, 60, 120), listOf(12), 408, 370, 530, "256K–1M (EMUI/HarmonyOS)", "OEM locks persist.logd edits.", touchHz = 300, touchVerified = true),
        dpEntry("hw_pura70", "Huawei", "Pura 70", FormFactor.PHONE, "Kirin 9000S1", listOf(1, 60, 120), listOf(12), 408, 370, 525, "256K–1M (EMUI/HarmonyOS)", "OEM locks persist.logd edits."),
        dpEntry("hw_p60_pro", "Huawei", "P60 Pro", FormFactor.PHONE, "Snapdragon 8+ Gen 1 4G", listOf(1, 60, 120), listOf(8, 12), 408, 370, 525, "256K–1M (EMUI)", "Verify exact baseline dp."),
        dpEntry("hw_p50_pro", "Huawei", "P50 Pro", FormFactor.PHONE, "Snapdragon 888 4G", listOf(60, 120), listOf(8), 408, 365, 520, "256K–1M (EMUI)", "Verify exact baseline dp."),
        dpEntry("hw_p40_pro", "Huawei", "P40 Pro", FormFactor.PHONE, "Kirin 990 5G", listOf(60, 90), listOf(8), 408, 360, 510, "256K–1M (EMUI)", "Verify exact baseline dp."),
        dpEntry("hw_p30_pro", "Huawei", "P30 Pro", FormFactor.PHONE, "Kirin 980", listOf(60), listOf(8), 392, 360, 495, "256K–1M (EMUI)", "Legacy 60 Hz panel."),
        dpEntry("hw_mate70_pro", "Huawei", "Mate 70 Pro", FormFactor.PHONE, "Kirin 9020", listOf(1, 60, 120), listOf(12, 16), 408, 370, 535, "256K–1M (HarmonyOS)", "ADB limited on HarmonyOS."),
        dpEntry("hw_mate60_pp", "Huawei", "Mate 60 Pro+", FormFactor.PHONE, "Kirin 9000S", listOf(1, 60, 120), listOf(16), 408, 370, 530, "256K–1M (HarmonyOS)", "ADB limited on HarmonyOS."),
        dpEntry("hw_mate60_pro", "Huawei", "Mate 60 Pro", FormFactor.PHONE, "Kirin 9000S", listOf(1, 60, 120), listOf(12), 408, 370, 530, "256K–1M (HarmonyOS)", "ADB limited on HarmonyOS.", aliases = listOf("aln-al00")),
        dpEntry("hw_mate_x5", "Huawei", "Mate X5", FormFactor.FOLDABLE, "Kirin 9000S", listOf(1, 60, 120), listOf(12, 16), 690, 600, 800, "256K–1M (HarmonyOS)", "Dual-screen foldable."),
        dpEntry("hw_nova13_pro", "Huawei", "Nova 13 Pro", FormFactor.PHONE, "Kirin 8000", listOf(1, 60, 120), listOf(12), 392, 360, 515, "256K–1M (EMUI)", "1M–4M balanced."),
        dpEntry("hw_nova12s", "Huawei", "Nova 12s", FormFactor.PHONE, "Snapdragon 778G 4G", listOf(60, 120), listOf(8), 392, 360, 510, "256K–1M (EMUI)", "1M–4M balanced."),
        dpEntry("hw_nova11", "Huawei", "Nova 11", FormFactor.PHONE, "Snapdragon 778G 4G", listOf(60, 120), listOf(8), 392, 360, 510, "256K–1M (EMUI)", "1M–4M balanced."),
        dpEntry("hw_nova_y91", "Huawei", "Nova Y91", FormFactor.PHONE, "Snapdragon 680", listOf(60, 90), listOf(8), 384, 350, 485, "256K (EMUI)", "Keep 256K–1M."),
        dpEntry("hw_nova_y72", "Huawei", "Nova Y72", FormFactor.PHONE, "Kirin 710A", listOf(60), listOf(8), 360, 340, 465, "256K (EMUI)", "Keep 256K–1M."),
        dpEntry("hw_enjoy70", "Huawei", "Enjoy 70", FormFactor.PHONE, "Kirin 710A", listOf(60), listOf(8), 360, 340, 465, "256K (HarmonyOS)", "Keep 256K–1M."),
        dpEntry("hw_y9_prime", "Huawei", "Y9 Prime 2019", FormFactor.PHONE, "Kirin 710F", listOf(60), listOf(4), 360, 335, 455, "256K (EMUI)", "Legacy budget tier."),
        dpEntry("hw_matepad_p132", "Huawei", "MatePad Pro 13.2\"", FormFactor.TABLET, "Kirin 9000S", listOf(60, 120, 144), listOf(12, 16), 780, 680, 910, "256K–1M (HarmonyOS)", "Large canvas; confirm dp.", aliases = listOf("pce-w29")),
        dpEntry("hw_matepad_p11", "Huawei", "MatePad Pro 11\"", FormFactor.TABLET, "Snapdragon 870", listOf(60, 120), listOf(8, 12), 740, 650, 875, "256K–1M (HarmonyOS)", "Confirm exact baseline dp."),
        dpEntry("hw_matepad_115s", "Huawei", "MatePad 11.5\"S", FormFactor.TABLET, "Kirin 9000WL", listOf(60, 120, 144), listOf(8), 740, 650, 870, "256K–1M (HarmonyOS)", "Verify exact baseline dp.", aliases = listOf("tgr-w09")),
        dpEntry("hw_matepad_air", "Huawei", "MatePad Air", FormFactor.TABLET, "Snapdragon 888", listOf(60, 120, 144), listOf(8, 12), 740, 650, 870, "256K–1M (HarmonyOS)", "Verify exact baseline dp."),
        dpEntry("hw_matepad_11", "Huawei", "MatePad 11", FormFactor.TABLET, "Snapdragon 865", listOf(60, 120), listOf(6, 8), 720, 630, 845, "256K–1M (HarmonyOS)", "Verify exact baseline dp."),
        dpEntry("hw_matepad_se11", "Huawei", "MatePad SE 11\"", FormFactor.TABLET, "Kirin 710A", listOf(60), listOf(4, 6, 8), 660, 580, 770, "256K (HarmonyOS)", "Budget RAM tier."),
        dpEntry("hw_matepad_t10s", "Huawei", "MatePad T10s", FormFactor.TABLET, "Kirin 710A", listOf(60), listOf(3, 4), 640, 560, 740, "256K (EMUI)", "Legacy budget tablet."),

        // === HONOR (zero duplicate "Honor " prefix, zero slashes) ===
        dpEntry("hon_magic7_pro", "Honor", "Magic 7 Pro", FormFactor.PHONE, "Snapdragon 8 Elite", listOf(1, 60, 120), listOf(12, 16), 411, 384, 555, "256K–1M (MagicOS)", "4M recommended."),
        dpEntry("hon_magic6_pro", "Honor", "Magic 6 Pro", FormFactor.PHONE, "Snapdragon 8 Gen 3", listOf(1, 60, 120), listOf(12, 16), 411, 384, 550, "256K–1M (MagicOS)", "4M recommended.", aliases = listOf("bvl-n49")),
        dpEntry("hon_magic_v3", "Honor", "Magic V3", FormFactor.FOLDABLE, "Snapdragon 8 Gen 3", listOf(1, 60, 120), listOf(12, 16), 690, 600, 800, "256K–1M (MagicOS)", "Verify active display dp."),
        dpEntry("hon_200_pro", "Honor", "200 Pro", FormFactor.PHONE, "Snapdragon 8s Gen 3", listOf(60, 120), listOf(12, 16), 411, 384, 545, "256K–1M (MagicOS)", "ADB needed for logd.", aliases = listOf("elp-nx9", "honor 200 pro")),
        dpEntry("hon_200", "Honor", "200", FormFactor.PHONE, "Snapdragon 7 Gen 3", listOf(60, 120), listOf(8, 12), 411, 384, 535, "256K–1M (MagicOS)", "ADB needed for logd.", aliases = listOf("eli-nx9")),
        dpEntry("hon_100_pro", "Honor", "100 Pro", FormFactor.PHONE, "Snapdragon 8 Gen 2", listOf(60, 120), listOf(12, 16), 411, 384, 540, "256K–1M (MagicOS)", "ADB needed for logd."),
        dpEntry("hon_90", "Honor", "90", FormFactor.PHONE, "Snapdragon 7 Gen 1 Accelerated", listOf(60, 120), listOf(8, 12), 411, 384, 525, "256K–1M (MagicOS)", "1M–4M balanced."),
        dpEntry("hon_70", "Honor", "70", FormFactor.PHONE, "Snapdragon 778G+", listOf(60, 120), listOf(8, 12), 411, 384, 520, "256K–1M (MagicOS)", "1M–4M balanced."),
        dpEntry("hon_x9c", "Honor", "X9c", FormFactor.PHONE, "Snapdragon 6 Gen 1", listOf(60, 120), listOf(8, 12), 392, 360, 515, "256K–1M (MagicOS)", "1M–4M balanced."),
        dpEntry("hon_x9b", "Honor", "X9b", FormFactor.PHONE, "Snapdragon 6 Gen 1", listOf(60, 120), listOf(8, 12), 392, 360, 515, "256K–1M (MagicOS)", "1M–4M balanced."),
        dpEntry("hon_x8b", "Honor", "X8b", FormFactor.PHONE, "Snapdragon 680", listOf(60, 90), listOf(8), 392, 360, 495, "256K–1M (MagicOS)", "1M balanced."),
        dpEntry("hon_x7c", "Honor", "X7c", FormFactor.PHONE, "Snapdragon 685", listOf(60, 120), listOf(6, 8), 360, 340, 480, "256K (MagicOS)", "Budget MagicOS scaling."),
        dpEntry("hon_x6b", "Honor", "X6b", FormFactor.PHONE, "Helio G85", listOf(60, 90), listOf(4, 6), 360, 340, 470, "256K (MagicOS)", "Budget MagicOS scaling."),
        dpEntry("hon_x5b", "Honor", "X5b", FormFactor.PHONE, "Helio G36", listOf(60, 90), listOf(4), 360, 330, 460, "256K (MagicOS)", "4 GB budget tier: keep buffer at 256K–1M.", aliases = listOf("gfy-lx2", "x5b", "honor x5b")),
        dpEntry("hon_x5b_plus", "Honor", "X5b Plus", FormFactor.PHONE, "Helio G36", listOf(60, 90), listOf(4), 360, 330, 460, "256K (MagicOS)", "4 GB budget tier: keep buffer at 256K–1M."),
        dpEntry("hon_play60_plus", "Honor", "Play 60 Plus", FormFactor.PHONE, "Snapdragon 4 Gen 2", listOf(60, 120), listOf(12), 360, 340, 490, "256K (MagicOS)", "Keep 1M buffer."),
        dpEntry("hon_play40", "Honor", "Play 40", FormFactor.PHONE, "Snapdragon 480+", listOf(60, 90), listOf(6, 8), 360, 340, 480, "256K (MagicOS)", "Keep 1M buffer."),
        dpEntry("hon_magicpad2", "Honor", "MagicPad 2 (12.3\")", FormFactor.TABLET, "Snapdragon 8s Gen 3", listOf(60, 120, 144), listOf(8, 12, 16), 740, 640, 880, "256K–1M (MagicOS)", "144 Hz OLED tablet.", aliases = listOf("rod2-w09")),
        dpEntry("hon_pad9", "Honor", "Pad 9", FormFactor.TABLET, "Snapdragon 6 Gen 1", listOf(60, 120), listOf(8), 720, 625, 850, "256K–1M (MagicOS)", "12.1\" 120 Hz canvas.", aliases = listOf("hey2-w09")),
        dpEntry("hon_pad_x9", "Honor", "Pad X9", FormFactor.TABLET, "Snapdragon 685", listOf(60, 120), listOf(4, 6), 720, 620, 840, "256K–1M (MagicOS)", "Scale down to 1M on 4 GB variant.", aliases = listOf("eln-w09")),
        dpEntry("hon_pad_x8a", "Honor", "Pad X8a", FormFactor.TABLET, "Snapdragon 680", listOf(60, 90), listOf(4), 680, 595, 795, "256K (MagicOS)", "Budget 4 GB tablet."),
        dpEntry("hon_pad8", "Honor", "Pad 8", FormFactor.TABLET, "Snapdragon 680", listOf(60), listOf(4, 6), 720, 620, 835, "256K (MagicOS)", "60 Hz 12\" panel."),

        // === NOTHING & CMF (no duplicate "Nothing " prefix) ===
        dpEntry("nth_3a_pro", "Nothing", "Phone (3a) Pro", FormFactor.PHONE, "Snapdragon 7s Gen 3", listOf(60, 120), listOf(8, 12), 411, 384, 540, "256K–1M (Nothing OS)", "Clean near-stock logd."),
        dpEntry("nth_3a", "Nothing", "Phone (3a)", FormFactor.PHONE, "Snapdragon 7s Gen 3", listOf(60, 120), listOf(8, 12), 411, 384, 535, "256K–1M (Nothing OS)", "Clean near-stock logd."),
        dpEntry("nth_2a_plus", "Nothing", "Phone (2a) Plus", FormFactor.PHONE, "Dimensity 7350 Pro", listOf(60, 120), listOf(8, 12), 411, 384, 535, "256K–1M (Nothing OS)", "Balanced 4M buffer.", touchHz = 240, touchVerified = true, aliases = listOf("a142p")),
        dpEntry("nth_2a", "Nothing", "Phone (2a)", FormFactor.PHONE, "Dimensity 7200 Pro", listOf(60, 120), listOf(8, 12), 411, 384, 530, "256K–1M (Nothing OS)", "Balanced 4M buffer.", touchHz = 240, touchVerified = true, aliases = listOf("a142")),
        dpEntry("nth_2", "Nothing", "Phone (2)", FormFactor.PHONE, "Snapdragon 8+ Gen 1", listOf(1, 60, 120), listOf(8, 12), 411, 384, 545, "256K–1M (Nothing OS)", "Near-stock Android.", touchHz = 240, touchVerified = true, aliases = listOf("a065")),
        dpEntry("nth_1", "Nothing", "Phone (1)", FormFactor.PHONE, "Snapdragon 778G+", listOf(60, 120), listOf(8, 12), 411, 384, 525, "256K–1M (Nothing OS)", "Near-stock Android.", touchHz = 240, touchVerified = true, aliases = listOf("a063")),
        dpEntry("nth_cmf1", "Nothing", "CMF Phone 1", FormFactor.PHONE, "Dimensity 7300", listOf(60, 120), listOf(6, 8), 411, 384, 530, "256K–1M (Nothing OS)", "1M–4M buffer.", touchHz = 240, touchVerified = true, aliases = listOf("a015")),

        // === MEIZU ===
        dpEntry("mz_21_pro", "Meizu", "21 Pro", FormFactor.PHONE, "Snapdragon 8 Gen 3", listOf(1, 60, 120), listOf(12, 16), 411, 380, 545, "256K–1M (FlymeOS)", "FlymeOS limits logd writes.", aliases = listOf("m481q")),
        dpEntry("mz_21", "Meizu", "21", FormFactor.PHONE, "Snapdragon 8 Gen 3", listOf(60, 120), listOf(8, 12), 411, 380, 540, "256K–1M (FlymeOS)", "FlymeOS limits logd writes.", aliases = listOf("m468q")),
        dpEntry("mz_21_note", "Meizu", "21 Note", FormFactor.PHONE, "Snapdragon 8 Gen 2", listOf(1, 60, 120, 144), listOf(16), 411, 380, 540, "256K–1M (FlymeOS)", "FlymeOS limits logd writes."),
        dpEntry("mz_20_pro", "Meizu", "20 Pro", FormFactor.PHONE, "Snapdragon 8 Gen 2", listOf(1, 60, 120), listOf(12), 411, 380, 535, "256K–1M (FlymeOS)", "4M recommended."),
        dpEntry("mz_20", "Meizu", "20", FormFactor.PHONE, "Snapdragon 8 Gen 2", listOf(60, 144), listOf(12), 411, 380, 535, "256K–1M (FlymeOS)", "4M recommended."),
        dpEntry("mz_18s", "Meizu", "18s", FormFactor.PHONE, "Snapdragon 888+", listOf(60, 120), listOf(8, 12), 411, 380, 520, "256K–1M (FlymeOS)", "Legacy flagship."),

        // === LAVA ===
        dpEntry("lava_agni3", "Lava", "Agni 3 5G", FormFactor.PHONE, "Dimensity 7300X", listOf(60, 120), listOf(8), 392, 360, 515, "256K–1M (AOSP)", "Near-stock Android.", aliases = listOf("lxx513")),
        dpEntry("lava_agni2", "Lava", "Agni 2 5G", FormFactor.PHONE, "Dimensity 7050", listOf(60, 120), listOf(8), 392, 360, 510, "256K–1M (AOSP)", "Near-stock Android."),
        dpEntry("lava_blaze_curve", "Lava", "Blaze Curve 5G", FormFactor.PHONE, "Dimensity 7050", listOf(60, 120), listOf(8), 392, 360, 505, "256K (AOSP)", "Keep 1M buffer."),
        dpEntry("lava_blaze_x", "Lava", "Blaze X 5G", FormFactor.PHONE, "Dimensity 6300", listOf(60, 120), listOf(4, 6, 8), 392, 350, 495, "256K (AOSP)", "Keep 1M buffer."),
        dpEntry("lava_storm_5g", "Lava", "Storm 5G", FormFactor.PHONE, "Dimensity 6080", listOf(60, 120), listOf(8), 392, 350, 490, "256K (AOSP)", "Keep 1M buffer."),
        dpEntry("lava_yuva3", "Lava", "Yuva 3", FormFactor.PHONE, "Unisoc T606", listOf(60, 90), listOf(4), 360, 335, 455, "256K (AOSP)", "Keep 256K."),

        // === MICROMAX ===
        dpEntry("mmx_in_note2", "Micromax", "IN Note 2", FormFactor.PHONE, "Helio G95", listOf(60), listOf(4), 392, 360, 490, "256K (AOSP)", "Legacy 60 Hz model.", aliases = listOf("e7446")),
        dpEntry("mmx_in_note1", "Micromax", "IN Note 1", FormFactor.PHONE, "Helio G85", listOf(60), listOf(4), 392, 360, 480, "256K (AOSP)", "Legacy 60 Hz model."),
        dpEntry("mmx_in2b", "Micromax", "IN 2b", FormFactor.PHONE, "Unisoc T610", listOf(60), listOf(4, 6), 360, 335, 455, "256K (AOSP)", "Budget RAM tier."),
        dpEntry("mmx_in2c", "Micromax", "IN 2c", FormFactor.PHONE, "Unisoc T610", listOf(60), listOf(3), 360, 330, 450, "256K (AOSP)", "Budget RAM tier."),

        // === HMD ===
        dpEntry("hmd_skyline", "HMD", "Skyline", FormFactor.PHONE, "Snapdragon 7s Gen 2", listOf(60, 120, 144), listOf(8, 12), 411, 380, 530, "256K (AOSP)", "Near-stock Android.", aliases = listOf("ta-1688")),
        dpEntry("hmd_fusion", "HMD", "Fusion", FormFactor.PHONE, "Snapdragon 4 Gen 2", listOf(60, 90), listOf(6, 8), 392, 360, 495, "256K (AOSP)", "Near-stock Android."),
        dpEntry("hmd_crest_max", "HMD", "Crest Max 5G", FormFactor.PHONE, "Unisoc T760", listOf(60, 120), listOf(8), 392, 360, 495, "256K (AOSP)", "1M balanced."),
        dpEntry("hmd_pulse_pro", "HMD", "Pulse Pro", FormFactor.PHONE, "Unisoc T606", listOf(60, 90), listOf(4, 6), 360, 340, 465, "256K (AOSP)", "1M balanced."),
        dpEntry("hmd_pulse", "HMD", "Pulse", FormFactor.PHONE, "Unisoc T606", listOf(60, 90), listOf(4), 360, 335, 460, "256K (AOSP)", "Keep 256K–1M."),

        // === NOKIA ===
        dpEntry("nok_xr21", "Nokia", "XR21", FormFactor.PHONE, "Snapdragon 695", listOf(60, 120), listOf(6), 392, 360, 500, "256K (AOSP)", "Standard Android logd.", aliases = listOf("ta-1486")),
        dpEntry("nok_x30", "Nokia", "X30 5G", FormFactor.PHONE, "Snapdragon 695", listOf(60, 90), listOf(6, 8), 392, 360, 495, "256K (AOSP)", "Standard Android logd."),
        dpEntry("nok_83_5g", "Nokia", "8.3 5G", FormFactor.PHONE, "Snapdragon 765G", listOf(60), listOf(6, 8), 392, 360, 490, "256K (AOSP)", "Legacy 60 Hz panel."),
        dpEntry("nok_g42", "Nokia", "G42 5G", FormFactor.PHONE, "Snapdragon 480+", listOf(60, 90), listOf(4, 6), 360, 340, 475, "256K (AOSP)", "Keep 256K–1M.", aliases = listOf("ta-1581")),
        dpEntry("nok_g22", "Nokia", "G22", FormFactor.PHONE, "Unisoc T606", listOf(60, 90), listOf(4), 360, 335, 460, "256K (AOSP)", "Keep 256K."),
        dpEntry("nok_c32", "Nokia", "C32", FormFactor.PHONE, "Unisoc SC9863A", listOf(60), listOf(3, 4), 360, 330, 445, "256K (AOSP)", "Keep 256K."),

        // === SHARP ===
        dpEntry("shp_r9_pro", "Sharp", "AQUOS R9 Pro", FormFactor.PHONE, "Snapdragon 8s Gen 3", listOf(1, 60, 120, 240), listOf(12), 411, 380, 540, "256K–1M (Sharp)", "IGZO Pro OLED panel.", aliases = listOf("sh-51e")),
        dpEntry("shp_r9", "Sharp", "AQUOS R9", FormFactor.PHONE, "Snapdragon 7+ Gen 3", listOf(1, 60, 120, 240), listOf(12), 411, 380, 535, "256K–1M (Sharp)", "IGZO Pro OLED panel."),
        dpEntry("shp_r8_pro", "Sharp", "AQUOS R8 Pro", FormFactor.PHONE, "Snapdragon 8 Gen 2", listOf(1, 60, 120, 240), listOf(12), 411, 380, 535, "256K–1M (Sharp)", "IGZO Pro OLED panel."),
        dpEntry("shp_sense9", "Sharp", "AQUOS sense9", FormFactor.PHONE, "Snapdragon 7s Gen 2", listOf(1, 60, 120, 240), listOf(6, 8), 392, 360, 510, "256K (Sharp)", "1M–4M balanced.", aliases = listOf("sh-54d")),
        dpEntry("shp_sense8", "Sharp", "AQUOS sense8", FormFactor.PHONE, "Snapdragon 6 Gen 1", listOf(60, 90, 180), listOf(6), 392, 360, 500, "256K (Sharp)", "1M–4M balanced."),
        dpEntry("shp_wish4", "Sharp", "AQUOS wish4", FormFactor.PHONE, "Dimensity 700", listOf(60, 90), listOf(4), 360, 340, 465, "256K (Sharp)", "Keep 256K–1M."),

        // === TCL ===
        dpEntry("tcl_50p_nxt", "TCL", "50 Pro NXTPAPER 5G", FormFactor.PHONE, "Dimensity 6300", listOf(60, 120), listOf(8), 392, 360, 505, "256K–1M (TCL UI)", "Matte film feel.", aliases = listOf("t803d")),
        dpEntry("tcl_50_xl", "TCL", "50 XL 5G", FormFactor.PHONE, "Dimensity 6100+", listOf(60, 120), listOf(6), 392, 360, 495, "256K–1M (TCL UI)", "1M balanced."),
        dpEntry("tcl_40_nxt", "TCL", "40 NXTPAPER", FormFactor.PHONE, "Helio G88", listOf(60, 90), listOf(8), 360, 345, 480, "256K (TCL UI)", "Confirm exact baseline dp."),
        dpEntry("tcl_30_5g", "TCL", "30 5G", FormFactor.PHONE, "Dimensity 700", listOf(60), listOf(4), 360, 340, 470, "256K (TCL UI)", "Legacy 60 Hz model."),
        dpEntry("tcl_tab11", "TCL", "Tab 11", FormFactor.TABLET, "Helio P60T", listOf(60), listOf(4), 640, 560, 740, "256K (TCL UI)", "Confirm exact baseline dp.", aliases = listOf("9466x")),
        dpEntry("tcl_tab10_g2", "TCL", "Tab 10 Gen 2", FormFactor.TABLET, "Helio P22", listOf(60), listOf(4), 620, 540, 710, "256K (TCL UI)", "Confirm exact baseline dp."),

        // === COOLPAD ===
        dpEntry("cp_cool30", "Coolpad", "Cool 30", FormFactor.PHONE, "Helio G37", listOf(60), listOf(4), 360, 330, 455, "256K (OEM)", "Keep 256K."),
        dpEntry("cp_cool_x10", "Coolpad", "Cool X10", FormFactor.PHONE, "Snapdragon 778G", listOf(60, 120), listOf(6, 8), 392, 360, 500, "256K (OEM)", "1M balanced."),
        dpEntry("cp_cool20_pro", "Coolpad", "Cool 20 Pro", FormFactor.PHONE, "Dimensity 900", listOf(60, 120), listOf(6, 8), 392, 360, 495, "256K (OEM)", "1M balanced."),
        dpEntry("cp_legacy", "Coolpad", "Legacy", FormFactor.PHONE, "Snapdragon 450", listOf(60), listOf(3), 360, 330, 445, "256K (OEM)", "Legacy budget unit."),

        // === GIONEE ===
        dpEntry("gn_m15", "Gionee", "M15", FormFactor.PHONE, "Helio G90", listOf(60), listOf(6, 8), 360, 335, 470, "256K (OEM)", "Legacy budget unit."),
        dpEntry("gn_m12_pro", "Gionee", "M12 Pro", FormFactor.PHONE, "Helio P60", listOf(60), listOf(6), 360, 335, 455, "256K (OEM)", "Legacy budget unit."),
        dpEntry("gn_max_pro", "Gionee", "Max Pro", FormFactor.PHONE, "Unisoc SC9863A", listOf(60), listOf(3), 360, 330, 440, "256K (OEM)", "Legacy budget unit."),
        dpEntry("gn_s12", "Gionee", "S12", FormFactor.PHONE, "Helio A25", listOf(60), listOf(4), 360, 330, 445, "256K (OEM)", "Legacy budget unit."),

        // === SMARTISAN ===
        dpEntry("sm_r2", "Smartisan", "R2", FormFactor.PHONE, "Snapdragon 865", listOf(60, 90), listOf(8, 12), 392, 360, 510, "256K–1M (Smartisan OS)", "1M–4M balanced.", aliases = listOf("de106")),
        dpEntry("sm_nut_pro3", "Smartisan", "Nut Pro 3", FormFactor.PHONE, "Snapdragon 855+", listOf(60), listOf(8), 392, 360, 495, "256K–1M (Smartisan OS)", "Legacy 60 Hz flagship."),
        dpEntry("sm_nut_r1", "Smartisan", "Nut R1", FormFactor.PHONE, "Snapdragon 845", listOf(60), listOf(6, 8), 392, 360, 490, "256K–1M (Smartisan OS)", "Legacy 60 Hz flagship."),

        // === BLU ===
        dpEntry("blu_bold_n3", "BLU", "Bold N3", FormFactor.PHONE, "Dimensity 7050", listOf(60, 120), listOf(8), 392, 360, 505, "256K (AOSP)", "Near-stock Android.", aliases = listOf("b160v")),
        dpEntry("blu_g91_max", "BLU", "G91 Max", FormFactor.PHONE, "Helio G95", listOf(60), listOf(8), 392, 355, 485, "256K (AOSP)", "Near-stock Android."),
        dpEntry("blu_g73", "BLU", "G73", FormFactor.PHONE, "Unisoc T606", listOf(60, 90), listOf(4), 360, 335, 460, "256K (AOSP)", "Near-stock Android."),
        dpEntry("blu_g64", "BLU", "G64", FormFactor.PHONE, "Unisoc T606", listOf(60, 90), listOf(4), 360, 335, 460, "256K (AOSP)", "Near-stock Android."),

        // === UMiDIGI ===
        dpEntry("umi_a15_pro", "UMiDIGI", "A15 Pro 5G", FormFactor.PHONE, "Dimensity 900", listOf(60, 120), listOf(12), 392, 360, 500, "256K (AOSP)", "1M balanced."),
        dpEntry("umi_a15", "UMiDIGI", "A15", FormFactor.PHONE, "Unisoc T616", listOf(60), listOf(8), 360, 340, 470, "256K (AOSP)", "1M balanced."),
        dpEntry("umi_bison_gt2p", "UMiDIGI", "Bison GT2 Pro 5G", FormFactor.PHONE, "Dimensity 900", listOf(60, 90), listOf(8), 392, 360, 495, "256K (AOSP)", "Rugged chassis."),
        dpEntry("umi_x10", "UMiDIGI", "X10", FormFactor.PHONE, "Unisoc T610", listOf(60), listOf(4), 360, 335, 455, "256K (AOSP)", "Keep 256K."),
        dpEntry("umi_f3", "UMiDIGI", "F3", FormFactor.PHONE, "Helio P70", listOf(60), listOf(8), 360, 340, 465, "256K (AOSP)", "Keep 256K–1M."),

        // === ELEPHONE ===
        dpEntry("ele_u5", "Elephone", "U5", FormFactor.PHONE, "Helio P60", listOf(60), listOf(4), 360, 330, 450, "256K (AOSP)", "Legacy SoC tier."),
        dpEntry("ele_u3h", "Elephone", "U3H", FormFactor.PHONE, "Helio P70", listOf(60), listOf(6), 360, 335, 455, "256K (AOSP)", "Legacy SoC tier."),
        dpEntry("ele_e10", "Elephone", "E10", FormFactor.PHONE, "Helio P22", listOf(60), listOf(4), 360, 330, 445, "256K (AOSP)", "Legacy SoC tier."),
        dpEntry("ele_a6_max", "Elephone", "A6 Max", FormFactor.PHONE, "Helio P22", listOf(60), listOf(4), 360, 330, 445, "256K (AOSP)", "Legacy SoC tier."),

        // === LeEco ===
        dpEntry("le_pro3", "LeEco", "Le Pro 3", FormFactor.PHONE, "Snapdragon 821", listOf(60), listOf(4, 6), 411, 360, 490, "256K (EUI)", "Legacy hardware; check active ROM dp.", aliases = listOf("lex720")),
        dpEntry("le_max2", "LeEco", "Le Max 2", FormFactor.PHONE, "Snapdragon 820", listOf(60), listOf(4, 6), 411, 360, 490, "256K (EUI)", "Legacy hardware; check active ROM dp.", aliases = listOf("lex820")),
        dpEntry("le_2", "LeEco", "Le 2", FormFactor.PHONE, "Snapdragon 652", listOf(60), listOf(3), 392, 355, 470, "256K (EUI)", "Legacy hardware."),
        dpEntry("le_s3", "LeEco", "Le S3", FormFactor.PHONE, "Snapdragon 652", listOf(60), listOf(3), 392, 355, 470, "256K (EUI)", "Legacy hardware."),

        // === CAT (no duplicate "CAT " prefix) ===
        dpEntry("cat_s75", "CAT", "S75", FormFactor.PHONE, "Dimensity 930", listOf(60, 120), listOf(6), 392, 355, 495, "256K (AOSP)", "Rugged glove-touch screen.", aliases = listOf("bm-s75")),
        dpEntry("cat_s62_pro", "CAT", "S62 Pro", FormFactor.PHONE, "Snapdragon 660", listOf(60), listOf(6), 392, 350, 480, "256K (AOSP)", "Rugged thermal phone."),
        dpEntry("cat_s53", "CAT", "S53", FormFactor.PHONE, "Snapdragon 480", listOf(60), listOf(6), 360, 340, 465, "256K (AOSP)", "Rugged display."),
        dpEntry("cat_s42_hp", "CAT", "S42 H+", FormFactor.PHONE, "Helio A20", listOf(60), listOf(3), 360, 330, 445, "256K (AOSP)", "Legacy rugged unit."),

        // === SONIM ===
        dpEntry("son_xp10", "Sonim", "XP10", FormFactor.PHONE, "Snapdragon 480 5G", listOf(60), listOf(6), 360, 340, 460, "256K (AOSP)", "Rugged utility display.", aliases = listOf("xp9900")),
        dpEntry("son_xp8", "Sonim", "XP8", FormFactor.PHONE, "Snapdragon 630", listOf(60), listOf(4), 360, 340, 450, "256K (AOSP)", "Rugged utility display.", aliases = listOf("xp8800")),
        dpEntry("son_xp5_plus", "Sonim", "XP5 Plus", FormFactor.PHONE, "Snapdragon 662", listOf(60), listOf(4), 360, 330, 430, "256K (AOSP)", "Compact rugged display."),

        // === KYOCERA ===
        dpEntry("kyo_df_pro3", "Kyocera", "DuraForce Pro 3", FormFactor.PHONE, "Snapdragon 7 Gen 1", listOf(60), listOf(6), 392, 360, 490, "256K (OEM)", "Rugged display.", aliases = listOf("e7200")),
        dpEntry("kyo_torque_g06", "Kyocera", "Torque G06", FormFactor.PHONE, "Snapdragon 7 Gen 1", listOf(60), listOf(6), 392, 360, 485, "256K (OEM)", "Rugged display.", aliases = listOf("kyg03")),
        dpEntry("kyo_durasport", "Kyocera", "DuraSport 5G", FormFactor.PHONE, "Snapdragon 480", listOf(60), listOf(4), 360, 340, 465, "256K (OEM)", "Rugged display."),

        // === VESTEL ===
        dpEntry("ves_z40", "Vestel", "Venus Z40", FormFactor.PHONE, "Helio P70", listOf(60), listOf(4), 360, 335, 455, "256K (OEM)", "Legacy entry tier."),
        dpEntry("ves_z30", "Vestel", "Venus Z30", FormFactor.PHONE, "Helio P23", listOf(60), listOf(4), 360, 330, 450, "256K (OEM)", "Legacy entry tier."),
        dpEntry("ves_e5", "Vestel", "Venus E5", FormFactor.PHONE, "Helio P22", listOf(60), listOf(3), 360, 330, 445, "256K (OEM)", "Legacy entry tier."),
        dpEntry("ves_v7", "Vestel", "Venus V7", FormFactor.PHONE, "Helio P22", listOf(60), listOf(3), 360, 330, 445, "256K (OEM)", "Legacy entry tier."),

        // === OUKITEL ===
        dpEntry("ouk_wp35", "Oukitel", "WP35", FormFactor.PHONE, "Dimensity 6100+", listOf(60), listOf(8), 392, 360, 495, "256K (AOSP)", "1M balanced on 8 GB+.", aliases = listOf("wp35")),
        dpEntry("ouk_wp33_pro", "Oukitel", "WP33 Pro", FormFactor.PHONE, "Dimensity 6100+", listOf(60, 120), listOf(8), 392, 360, 500, "256K (AOSP)", "1M balanced on 8 GB+."),
        dpEntry("ouk_wp28", "Oukitel", "WP28", FormFactor.PHONE, "Unisoc T606", listOf(60), listOf(8), 360, 340, 465, "256K (AOSP)", "Keep 256K–1M."),
        dpEntry("ouk_c36", "Oukitel", "C36", FormFactor.PHONE, "Unisoc T606", listOf(60), listOf(4), 360, 335, 455, "256K (AOSP)", "Keep 256K.", aliases = listOf("c36")),
        dpEntry("ouk_c35", "Oukitel", "C35", FormFactor.PHONE, "Unisoc T616", listOf(60), listOf(12), 360, 340, 470, "256K (AOSP)", "Keep 256K–1M."),
        dpEntry("ouk_rt7", "Oukitel", "RT7 Titan 5G", FormFactor.TABLET, "Dimensity 720", listOf(60), listOf(12), 680, 590, 790, "256K–1M (AOSP)", "Rugged gaming/field tablet.", aliases = listOf("rt7 titan")),
        dpEntry("ouk_rt8", "Oukitel", "RT8", FormFactor.TABLET, "Helio G99", listOf(60, 90), listOf(6, 8), 680, 590, 790, "256K–1M (AOSP)", "Rugged gaming/field tablet.", aliases = listOf("rt8")),
    )
}
