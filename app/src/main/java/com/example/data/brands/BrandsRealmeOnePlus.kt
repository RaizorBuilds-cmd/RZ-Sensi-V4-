package com.example.data.brands

import com.example.model.DeviceProfile
import com.example.model.FormFactor

internal object BrandsRealmeOnePlus {
    private const val RUI_LOG = "256K–1M (Realme UI)"
    private const val RUI_NOTE = "Realme UI / ColorOS restricts persist.logd.size edits without ADB."
    private const val OOS_LOG = "256K–1M (OxygenOS)"
    private const val OOS_NOTE = "OxygenOS requires ADB or Developer Options for log buffer changes."

    val entries: List<DeviceProfile> = listOf(
        // === REALME ===
        dpEntry("rm_gt7_pro", "Realme", "GT 7 Pro", FormFactor.GAMING_PHONE, "Snapdragon 8 Elite", listOf(1, 60, 120), listOf(12, 16), 360, 360, 550, RUI_LOG, RUI_NOTE, touchHz = 360, touchVerified = true, aliases = listOf("rmx5011")),
        dpEntry("rm_gt6", "Realme", "GT 6", FormFactor.GAMING_PHONE, "Snapdragon 8s Gen 3", listOf(1, 60, 120), listOf(8, 12, 16), 360, 360, 540, RUI_LOG, RUI_NOTE, touchHz = 360, touchVerified = true, aliases = listOf("rmx3851")),
        dpEntry("rm_gt6t", "Realme", "GT 6T", FormFactor.PHONE, "Snapdragon 7+ Gen 3", listOf(1, 60, 120), listOf(8, 12), 360, 360, 540, RUI_LOG, RUI_NOTE, touchHz = 360, touchVerified = true),
        dpEntry("rm_gt_neo6", "Realme", "GT Neo 6", FormFactor.GAMING_PHONE, "Snapdragon 8s Gen 3", listOf(1, 60, 120), listOf(12, 16), 360, 360, 540, RUI_LOG, RUI_NOTE, touchHz = 360),
        dpEntry("rm_gt_neo6_se", "Realme", "GT Neo 6 SE", FormFactor.GAMING_PHONE, "Snapdragon 7+ Gen 3", listOf(1, 60, 120), listOf(8, 12, 16), 360, 360, 535, RUI_LOG, RUI_NOTE, touchHz = 360),
        dpEntry("rm_gt5_pro", "Realme", "GT 5 Pro", FormFactor.PHONE, "Snapdragon 8 Gen 3", listOf(1, 60, 120, 144), listOf(12, 16), 360, 360, 545, RUI_LOG, RUI_NOTE, touchHz = 360),
        dpEntry("rm_gt3", "Realme", "GT 3", FormFactor.GAMING_PHONE, "Snapdragon 8+ Gen 1", listOf(60, 120, 144), listOf(8, 12, 16), 360, 360, 540, RUI_LOG, RUI_NOTE, touchHz = 360),
        dpEntry("rm_gt2_pro", "Realme", "GT 2 Pro", FormFactor.PHONE, "Snapdragon 8 Gen 1", listOf(1, 60, 120), listOf(8, 12), 411, 360, 540, RUI_LOG, RUI_NOTE, touchHz = 360),
        dpEntry("rm_gt_neo3", "Realme", "GT Neo 3", FormFactor.PHONE, "Dimensity 8100", listOf(60, 120), listOf(8, 12), 360, 360, 520, RUI_LOG, RUI_NOTE, touchHz = 360, touchVerified = true),
        dpEntry("rm_gt_master", "Realme", "GT Master Edition", FormFactor.PHONE, "Snapdragon 778G", listOf(60, 120), listOf(6, 8), 360, 360, 515, RUI_LOG, RUI_NOTE, touchHz = 360, touchVerified = true),
        dpEntry("rm_14_pp", "Realme", "14 Pro+ 5G", FormFactor.PHONE, "Snapdragon 7s Gen 3", listOf(60, 120), listOf(8, 12), 360, 360, 530, RUI_LOG, RUI_NOTE, touchHz = 240),
        dpEntry("rm_13_pp", "Realme", "13 Pro+ 5G", FormFactor.PHONE, "Snapdragon 7s Gen 2", listOf(60, 120), listOf(8, 12), 360, 360, 520, RUI_LOG, RUI_NOTE, touchHz = 240, touchVerified = true, aliases = listOf("rmx3921")),
        dpEntry("rm_13_pro", "Realme", "13 Pro 5G", FormFactor.PHONE, "Snapdragon 7s Gen 2", listOf(60, 120), listOf(8, 12), 360, 360, 520, RUI_LOG, RUI_NOTE),
        dpEntry("rm_12_pp", "Realme", "12 Pro+ 5G", FormFactor.PHONE, "Snapdragon 7s Gen 2", listOf(60, 120), listOf(8, 12), 360, 360, 520, RUI_LOG, RUI_NOTE),
        dpEntry("rm_12x", "Realme", "12x 5G", FormFactor.PHONE, "Dimensity 6100+", listOf(60, 90, 120), listOf(4, 6, 8), 360, 350, 495, RUI_LOG, RUI_NOTE),
        dpEntry("rm_11_pp", "Realme", "11 Pro+ 5G", FormFactor.PHONE, "Dimensity 7050", listOf(60, 120), listOf(8, 12), 360, 360, 520, RUI_LOG, RUI_NOTE),
        dpEntry("rm_10_pro", "Realme", "10 Pro 5G", FormFactor.PHONE, "Snapdragon 695", listOf(60, 120), listOf(6, 8), 360, 360, 510, RUI_LOG, RUI_NOTE),
        dpEntry("rm_10_pp", "Realme", "10 Pro+ 5G", FormFactor.PHONE, "Dimensity 1080", listOf(60, 120), listOf(8, 12), 360, 360, 515, RUI_LOG, RUI_NOTE),
        dpEntry("rm_9_pp", "Realme", "9 Pro+ 5G", FormFactor.PHONE, "Dimensity 920", listOf(60, 90), listOf(6, 8), 360, 360, 505, RUI_LOG, RUI_NOTE),
        dpEntry("rm_8_pro", "Realme", "8 Pro", FormFactor.PHONE, "Snapdragon 720G", listOf(60), listOf(6, 8), 360, 360, 495, RUI_LOG, RUI_NOTE),
        dpEntry("rm_narzo_70_turbo", "Realme", "Narzo 70 Turbo 5G", FormFactor.GAMING_PHONE, "Dimensity 7300 Energy", listOf(60, 120), listOf(6, 8, 12), 360, 360, 525, RUI_LOG, RUI_NOTE),
        dpEntry("rm_narzo_70_pro", "Realme", "Narzo 70 Pro 5G", FormFactor.PHONE, "Dimensity 7050", listOf(60, 120), listOf(8), 360, 360, 515, RUI_LOG, RUI_NOTE),
        dpEntry("rm_narzo_60_pro", "Realme", "Narzo 60 Pro 5G", FormFactor.PHONE, "Dimensity 7050", listOf(60, 120), listOf(8, 12), 360, 360, 515, RUI_LOG, RUI_NOTE),
        dpEntry("rm_narzo_50_pro", "Realme", "Narzo 50 Pro 5G", FormFactor.PHONE, "Dimensity 920", listOf(60, 90), listOf(6, 8), 360, 360, 505, RUI_LOG, RUI_NOTE),
        dpEntry("rm_narzo_n65", "Realme", "Narzo N65 5G", FormFactor.PHONE, "Dimensity 6300", listOf(60, 90, 120), listOf(4, 6), 360, 340, 480, "256K (Realme UI)", RUI_NOTE),
        dpEntry("rm_narzo_n55", "Realme", "Narzo N55", FormFactor.PHONE, "Helio G88", listOf(60, 90), listOf(4, 6), 360, 340, 475, "256K (Realme UI)", RUI_NOTE),
        dpEntry("rm_c75", "Realme", "C75", FormFactor.PHONE, "Helio G92 Max", listOf(60, 90), listOf(8), 360, 350, 485, "256K (Realme UI)", RUI_NOTE),
        dpEntry("rm_c67_4g", "Realme", "C67 4G", FormFactor.PHONE, "Snapdragon 685", listOf(60, 90), listOf(6, 8), 360, 340, 485, "256K (Realme UI)", RUI_NOTE, aliases = listOf("rmx3890")),
        dpEntry("rm_c67_5g", "Realme", "C67 5G", FormFactor.PHONE, "Dimensity 6100+", listOf(60, 90, 120), listOf(4, 6), 360, 340, 490, "256K (Realme UI)", RUI_NOTE, aliases = listOf("rmx3782")),
        dpEntry("rm_c65", "Realme", "C65", FormFactor.PHONE, "Helio G85", listOf(60, 90), listOf(6, 8), 360, 340, 470, "256K (Realme UI)", RUI_NOTE),
        dpEntry("rm_c63", "Realme", "C63", FormFactor.PHONE, "Unisoc T612", listOf(60, 90), listOf(4, 6, 8), 360, 340, 465, "256K (Realme UI)", RUI_NOTE),
        dpEntry("rm_c55", "Realme", "C55", FormFactor.PHONE, "Helio G88", listOf(60, 90), listOf(4, 6, 8), 360, 340, 480, "256K (Realme UI)", RUI_NOTE),
        dpEntry("rm_c53", "Realme", "C53", FormFactor.PHONE, "Unisoc T612", listOf(60, 90), listOf(4, 6), 360, 330, 460, "256K (Realme UI R)", RUI_NOTE),
        dpEntry("rm_c35", "Realme", "C35", FormFactor.PHONE, "Unisoc T616", listOf(60), listOf(4, 6), 360, 330, 460, "256K (Realme UI R)", RUI_NOTE),
        dpEntry("rm_c30", "Realme", "C30", FormFactor.PHONE, "Unisoc T612", listOf(60), listOf(2, 3), 360, 330, 450, "256K (Realme UI Go)", RUI_NOTE),
        dpEntry("rm_pad_2", "Realme", "Pad 2", FormFactor.TABLET, "Helio G99", listOf(60, 120), listOf(6, 8), 686, 600, 810, RUI_LOG, RUI_NOTE, aliases = listOf("rmp2204")),
        dpEntry("rm_pad_x", "Realme", "Pad X", FormFactor.TABLET, "Snapdragon 695", listOf(60), listOf(4, 6), 680, 590, 790, RUI_LOG, RUI_NOTE),
        dpEntry("rm_pad_mini", "Realme", "Pad Mini", FormFactor.TABLET, "Unisoc T616", listOf(60), listOf(3, 4), 560, 500, 660, "256K (Realme UI)", RUI_NOTE),
        dpEntry("rm_pad", "Realme", "Pad (10.4\")", FormFactor.TABLET, "Helio G80", listOf(60), listOf(3, 4, 6), 660, 580, 760, "256K (Realme UI)", RUI_NOTE),

        // === ONEPLUS ===
        dpEntry("op_13", "OnePlus", "13", FormFactor.PHONE, "Snapdragon 8 Elite", listOf(1, 60, 120), listOf(12, 16, 24), 411, 384, 560, OOS_LOG, OOS_NOTE, touchHz = 240, aliases = listOf("cph2653", "pjz110")),
        dpEntry("op_13r", "OnePlus", "13R", FormFactor.PHONE, "Snapdragon 8 Gen 3", listOf(1, 60, 120), listOf(12, 16), 411, 384, 550, OOS_LOG, OOS_NOTE),
        dpEntry("op_12", "OnePlus", "12", FormFactor.PHONE, "Snapdragon 8 Gen 3", listOf(1, 60, 120), listOf(12, 16), 411, 384, 550, OOS_LOG, OOS_NOTE, aliases = listOf("cph2581")),
        dpEntry("op_12r", "OnePlus", "12R", FormFactor.PHONE, "Snapdragon 8 Gen 2", listOf(1, 60, 120), listOf(8, 16), 411, 384, 550, OOS_LOG, OOS_NOTE, aliases = listOf("cph2609")),
        dpEntry("op_11", "OnePlus", "11", FormFactor.PHONE, "Snapdragon 8 Gen 2", listOf(1, 60, 120), listOf(8, 16), 411, 384, 545, OOS_LOG, OOS_NOTE),
        dpEntry("op_11r", "OnePlus", "11R", FormFactor.PHONE, "Snapdragon 8+ Gen 1", listOf(60, 120), listOf(8, 16), 411, 384, 540, OOS_LOG, OOS_NOTE),
        dpEntry("op_10_pro", "OnePlus", "10 Pro", FormFactor.PHONE, "Snapdragon 8 Gen 1", listOf(1, 60, 120), listOf(8, 12), 411, 384, 540, OOS_LOG, OOS_NOTE),
        dpEntry("op_10t", "OnePlus", "10T", FormFactor.PHONE, "Snapdragon 8+ Gen 1", listOf(60, 120), listOf(8, 12, 16), 411, 384, 540, OOS_LOG, OOS_NOTE),
        dpEntry("op_10r", "OnePlus", "10R", FormFactor.PHONE, "Dimensity 8100-Max", listOf(60, 120), listOf(8, 12), 411, 384, 535, OOS_LOG, OOS_NOTE),
        dpEntry("op_9_pro", "OnePlus", "9 Pro", FormFactor.PHONE, "Snapdragon 888", listOf(1, 60, 120), listOf(8, 12), 411, 384, 535, OOS_LOG, OOS_NOTE),
        dpEntry("op_9rt", "OnePlus", "9RT", FormFactor.PHONE, "Snapdragon 888", listOf(60, 120), listOf(8, 12), 411, 384, 535, OOS_LOG, OOS_NOTE),
        dpEntry("op_9", "OnePlus", "9", FormFactor.PHONE, "Snapdragon 888", listOf(60, 120), listOf(8, 12), 411, 384, 530, OOS_LOG, OOS_NOTE),
        dpEntry("op_8t", "OnePlus", "8T", FormFactor.PHONE, "Snapdragon 865", listOf(60, 120), listOf(8, 12), 411, 380, 525, OOS_LOG, OOS_NOTE),
        dpEntry("op_8_pro", "OnePlus", "8 Pro", FormFactor.PHONE, "Snapdragon 865", listOf(60, 120), listOf(8, 12), 411, 380, 525, OOS_LOG, OOS_NOTE),
        dpEntry("op_7t", "OnePlus", "7T", FormFactor.PHONE, "Snapdragon 855+", listOf(60, 90), listOf(8), 411, 380, 515, OOS_LOG, OOS_NOTE),
        dpEntry("op_nord4", "OnePlus", "Nord 4", FormFactor.PHONE, "Snapdragon 7+ Gen 3", listOf(60, 120), listOf(8, 12, 16), 411, 384, 540, OOS_LOG, OOS_NOTE, aliases = listOf("cph2663")),
        dpEntry("op_nord_ce4", "OnePlus", "Nord CE4", FormFactor.PHONE, "Snapdragon 7 Gen 3", listOf(60, 120), listOf(8), 411, 384, 530, OOS_LOG, OOS_NOTE),
        dpEntry("op_nord_ce4_lite", "OnePlus", "Nord CE4 Lite", FormFactor.PHONE, "Snapdragon 695", listOf(60, 120), listOf(8), 392, 360, 510, OOS_LOG, OOS_NOTE),
        dpEntry("op_nord3", "OnePlus", "Nord 3 5G", FormFactor.PHONE, "Dimensity 9000", listOf(60, 120), listOf(8, 16), 411, 384, 540, OOS_LOG, OOS_NOTE),
        dpEntry("op_nord_ce3_lite", "OnePlus", "Nord CE3 Lite", FormFactor.PHONE, "Snapdragon 695", listOf(60, 120), listOf(8), 392, 360, 510, OOS_LOG, OOS_NOTE),
        dpEntry("op_nord_n30", "OnePlus", "Nord N30 5G", FormFactor.PHONE, "Snapdragon 695", listOf(60, 120), listOf(8), 392, 360, 510, OOS_LOG, OOS_NOTE),
        dpEntry("op_nord_2t", "OnePlus", "Nord 2T", FormFactor.PHONE, "Dimensity 1300", listOf(60, 90), listOf(8, 12), 411, 380, 520, OOS_LOG, OOS_NOTE),
        dpEntry("op_open", "OnePlus", "Open", FormFactor.FOLDABLE, "Snapdragon 8 Gen 2", listOf(1, 60, 120), listOf(16), 690, 600, 810, OOS_LOG, "Inner vs cover dp differ on foldables."),
        dpEntry("op_pad_2", "OnePlus", "Pad 2", FormFactor.TABLET, "Snapdragon 8 Gen 3", listOf(60, 90, 120, 144), listOf(8, 12), 738, 640, 880, OOS_LOG, OOS_NOTE, aliases = listOf("opd2403")),
        dpEntry("op_pad", "OnePlus", "Pad", FormFactor.TABLET, "Dimensity 9000", listOf(60, 120, 144), listOf(8, 12), 720, 630, 850, OOS_LOG, OOS_NOTE),
        dpEntry("op_pad_go", "OnePlus", "Pad Go", FormFactor.TABLET, "Helio G99", listOf(60, 90), listOf(8), 680, 590, 800, OOS_LOG, OOS_NOTE, aliases = listOf("opd2305")),
    )
}
