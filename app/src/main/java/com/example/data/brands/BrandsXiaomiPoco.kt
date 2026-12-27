package com.example.data.brands

import com.example.model.DeviceProfile
import com.example.model.FormFactor

internal object BrandsXiaomiPoco {
    private const val HOS_LOG = "256K–1M (HyperOS)"
    private const val HOS_NOTE = "HyperOS restricts persist.logd.size edits without ADB/root and may reset tweaks on reboot."

    val entries: List<DeviceProfile> = listOf(
        // === Xiaomi Flagship & Fold (no duplicate brand prefix!) ===
        dpEntry("mi_15_ultra", "Xiaomi", "15 Ultra", FormFactor.PHONE, "Snapdragon 8 Elite", listOf(1, 60, 120), listOf(12, 16), 392, 360, 550, HOS_LOG, HOS_NOTE, touchHz = 300, aliases = listOf("25010pn30g")),
        dpEntry("mi_15_pro", "Xiaomi", "15 Pro", FormFactor.PHONE, "Snapdragon 8 Elite", listOf(1, 60, 120), listOf(12, 16), 392, 360, 545, HOS_LOG, HOS_NOTE, touchHz = 300),
        dpEntry("mi_15", "Xiaomi", "15", FormFactor.PHONE, "Snapdragon 8 Elite", listOf(1, 60, 120), listOf(12, 16), 392, 360, 520, HOS_LOG, HOS_NOTE, touchHz = 300, aliases = listOf("24129pn74g")),
        dpEntry("mi_14_ultra", "Xiaomi", "14 Ultra", FormFactor.PHONE, "Snapdragon 8 Gen 3", listOf(1, 60, 120), listOf(12, 16), 392, 360, 540, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true, aliases = listOf("24030pn60g")),
        dpEntry("mi_14_pro", "Xiaomi", "14 Pro", FormFactor.PHONE, "Snapdragon 8 Gen 3", listOf(1, 60, 120), listOf(12, 16), 392, 360, 540, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("mi_14", "Xiaomi", "14", FormFactor.PHONE, "Snapdragon 8 Gen 3", listOf(1, 60, 120), listOf(8, 12, 16), 392, 360, 520, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true, aliases = listOf("23127pn0cg")),
        dpEntry("mi_14t_pro", "Xiaomi", "14T Pro", FormFactor.PHONE, "Dimensity 9300+", listOf(60, 90, 120, 144), listOf(12, 16), 407, 384, 550, HOS_LOG, HOS_NOTE, touchHz = 480, touchVerified = true, aliases = listOf("2407fpn8eg")),
        dpEntry("mi_14t", "Xiaomi", "14T", FormFactor.PHONE, "Dimensity 8300-Ultra", listOf(60, 90, 120, 144), listOf(12), 407, 384, 540, HOS_LOG, HOS_NOTE, touchHz = 480, touchVerified = true),
        dpEntry("mi_13_ultra", "Xiaomi", "13 Ultra", FormFactor.PHONE, "Snapdragon 8 Gen 2", listOf(1, 60, 120), listOf(12, 16), 392, 360, 540, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("mi_13_pro", "Xiaomi", "13 Pro", FormFactor.PHONE, "Snapdragon 8 Gen 2", listOf(1, 60, 120), listOf(8, 12), 392, 360, 540, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("mi_13", "Xiaomi", "13", FormFactor.PHONE, "Snapdragon 8 Gen 2", listOf(60, 120), listOf(8, 12), 392, 360, 520, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("mi_13t_pro", "Xiaomi", "13T Pro", FormFactor.PHONE, "Dimensity 9200+", listOf(60, 120, 144), listOf(12, 16), 407, 384, 550, HOS_LOG, HOS_NOTE, touchHz = 480, touchVerified = true, aliases = listOf("23078pnd5g")),
        dpEntry("mi_12_pro", "Xiaomi", "12 Pro", FormFactor.PHONE, "Snapdragon 8 Gen 1", listOf(1, 60, 120), listOf(8, 12), 392, 360, 530, HOS_LOG, HOS_NOTE, touchHz = 480, touchVerified = true),
        dpEntry("mi_12t_pro", "Xiaomi", "12T Pro", FormFactor.PHONE, "Snapdragon 8+ Gen 1", listOf(60, 120), listOf(8, 12), 392, 360, 535, HOS_LOG, HOS_NOTE, touchHz = 480, touchVerified = true),
        dpEntry("mi_11_ultra", "Xiaomi", "Mi 11 Ultra", FormFactor.PHONE, "Snapdragon 888", listOf(60, 120), listOf(8, 12), 392, 360, 530, "256K–1M (MIUI/HyperOS)", HOS_NOTE, touchHz = 480, touchVerified = true),
        dpEntry("mi_10t_pro", "Xiaomi", "Mi 10T Pro", FormFactor.PHONE, "Snapdragon 865", listOf(60, 90, 120, 144), listOf(8), 392, 360, 520, "256K–1M (MIUI)", HOS_NOTE),
        dpEntry("mi_mix_fold4", "Xiaomi", "Mix Fold 4", FormFactor.FOLDABLE, "Snapdragon 8 Gen 3", listOf(1, 60, 120), listOf(12, 16), 690, 600, 810, HOS_LOG, HOS_NOTE),
        dpEntry("mi_mix_flip", "Xiaomi", "Mix Flip", FormFactor.FOLDABLE, "Snapdragon 8 Gen 3", listOf(1, 60, 120), listOf(12, 16), 407, 380, 520, HOS_LOG, HOS_NOTE),

        // === Redmi Note Series ===
        dpEntry("redmi_n14_pp", "Xiaomi", "Redmi Note 14 Pro+ 5G", FormFactor.PHONE, "Snapdragon 7s Gen 3", listOf(60, 120), listOf(8, 12, 16), 392, 360, 540, HOS_LOG, HOS_NOTE, touchHz = 240, aliases = listOf("24115ra8eg")),
        dpEntry("redmi_n14_p", "Xiaomi", "Redmi Note 14 Pro 5G", FormFactor.PHONE, "Dimensity 7300-Ultra", listOf(60, 120), listOf(8, 12), 392, 360, 530, HOS_LOG, HOS_NOTE),
        dpEntry("redmi_n14", "Xiaomi", "Redmi Note 14 5G", FormFactor.PHONE, "Dimensity 7025-Ultra", listOf(60, 120), listOf(6, 8, 12), 392, 360, 515, HOS_LOG, HOS_NOTE),
        dpEntry("redmi_n13_pp", "Xiaomi", "Redmi Note 13 Pro+ 5G", FormFactor.PHONE, "Dimensity 7200-Ultra", listOf(60, 120), listOf(8, 12, 16), 392, 360, 530, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true, aliases = listOf("23090ra98g")),
        dpEntry("redmi_n13_p", "Xiaomi", "Redmi Note 13 Pro 5G", FormFactor.PHONE, "Snapdragon 7s Gen 2", listOf(60, 120), listOf(8, 12), 392, 360, 530, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("redmi_n13_5g", "Xiaomi", "Redmi Note 13 5G", FormFactor.PHONE, "Dimensity 6080", listOf(60, 120), listOf(6, 8, 12), 392, 360, 510, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true, aliases = listOf("2312draabg")),
        dpEntry("redmi_n13_4g", "Xiaomi", "Redmi Note 13 4G", FormFactor.PHONE, "Snapdragon 685", listOf(60, 120), listOf(6, 8), 392, 360, 500, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("redmi_n12_pp", "Xiaomi", "Redmi Note 12 Pro+ 5G", FormFactor.PHONE, "Dimensity 1080", listOf(60, 120), listOf(8, 12), 392, 360, 520, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("redmi_n12_p", "Xiaomi", "Redmi Note 12 Pro 5G", FormFactor.PHONE, "Dimensity 1080", listOf(60, 120), listOf(6, 8), 392, 360, 520, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("redmi_n12_4g", "Xiaomi", "Redmi Note 12 4G", FormFactor.PHONE, "Snapdragon 685", listOf(60, 120), listOf(4, 6, 8), 392, 360, 500, "256K–1M (MIUI/HyperOS)", HOS_NOTE, touchHz = 240, touchVerified = true, aliases = listOf("23021raaeg")),
        dpEntry("redmi_n11_pp", "Xiaomi", "Redmi Note 11 Pro+ 5G", FormFactor.PHONE, "Dimensity 920", listOf(60, 120), listOf(6, 8), 392, 360, 515, "256K–1M (MIUI)", HOS_NOTE, touchHz = 360, touchVerified = true),
        dpEntry("redmi_n11", "Xiaomi", "Redmi Note 11", FormFactor.PHONE, "Snapdragon 680", listOf(60, 90), listOf(4, 6), 392, 360, 495, "256K (MIUI)", HOS_NOTE, touchHz = 180, touchVerified = true),
        dpEntry("redmi_n10_pro", "Xiaomi", "Redmi Note 10 Pro", FormFactor.PHONE, "Snapdragon 732G", listOf(60, 120), listOf(6, 8), 392, 360, 520, "256K (MIUI)", HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("redmi_n10", "Xiaomi", "Redmi Note 10", FormFactor.PHONE, "Snapdragon 678", listOf(60), listOf(4, 6), 392, 360, 495, "256K (MIUI)", HOS_NOTE),
        dpEntry("redmi_n9_pro", "Xiaomi", "Redmi Note 9 Pro", FormFactor.PHONE, "Snapdragon 720G", listOf(60), listOf(4, 6), 392, 360, 495, "256K (MIUI)", HOS_NOTE),
        dpEntry("redmi_n8_pro", "Xiaomi", "Redmi Note 8 Pro", FormFactor.PHONE, "Helio G90T", listOf(60), listOf(6, 8), 392, 360, 490, "256K (MIUI)", HOS_NOTE),

        // === Redmi Number / A / C Series ===
        dpEntry("redmi_14c", "Xiaomi", "Redmi 14C", FormFactor.PHONE, "Helio G81-Ultra", listOf(60, 120), listOf(4, 6, 8), 360, 340, 470, "256K (HyperOS)", HOS_NOTE),
        dpEntry("redmi_13c_4g", "Xiaomi", "Redmi 13C 4G", FormFactor.PHONE, "Helio G85", listOf(60, 90), listOf(4, 6, 8), 360, 340, 470, "256K (HyperOS)", HOS_NOTE, touchHz = 180, aliases = listOf("23100rn82l")),
        dpEntry("redmi_13c_5g", "Xiaomi", "Redmi 13C 5G", FormFactor.PHONE, "Dimensity 6100+", listOf(60, 90), listOf(4, 6, 8), 360, 340, 475, "256K (HyperOS)", HOS_NOTE, touchHz = 180),
        dpEntry("redmi_13", "Xiaomi", "Redmi 13 4G", FormFactor.PHONE, "Helio G91-Ultra", listOf(60, 90), listOf(6, 8), 392, 360, 495, HOS_LOG, HOS_NOTE),
        dpEntry("redmi_12_4g", "Xiaomi", "Redmi 12 4G", FormFactor.PHONE, "Helio G88", listOf(60, 90), listOf(4, 8), 392, 360, 490, HOS_LOG, HOS_NOTE),
        dpEntry("redmi_12_5g", "Xiaomi", "Redmi 12 5G", FormFactor.PHONE, "Snapdragon 4 Gen 2", listOf(60, 90), listOf(4, 6, 8), 392, 360, 500, HOS_LOG, HOS_NOTE),
        dpEntry("redmi_12c", "Xiaomi", "Redmi 12C", FormFactor.PHONE, "Helio G85", listOf(60), listOf(3, 4, 6), 360, 340, 460, "256K (MIUI)", HOS_NOTE),
        dpEntry("redmi_10c", "Xiaomi", "Redmi 10C", FormFactor.PHONE, "Snapdragon 680", listOf(60), listOf(3, 4), 360, 340, 460, "256K (MIUI)", HOS_NOTE),
        dpEntry("redmi_9t", "Xiaomi", "Redmi 9T", FormFactor.PHONE, "Snapdragon 662", listOf(60), listOf(4, 6), 392, 360, 480, "256K (MIUI)", HOS_NOTE),
        dpEntry("redmi_a3", "Xiaomi", "Redmi A3", FormFactor.PHONE, "Helio G36", listOf(60, 90), listOf(3, 4), 360, 330, 450, "256K (Android Go)", "Entry RAM: keep buffer 256K."),
        dpEntry("redmi_a3x", "Xiaomi", "Redmi A3x", FormFactor.PHONE, "Unisoc T603", listOf(60, 90), listOf(3, 4), 360, 330, 450, "256K (Android Go)", "Entry RAM: keep buffer 256K."),

        // === Xiaomi Pad & Redmi Pad Series ===
        dpEntry("mi_pad_7_pro", "Xiaomi", "Pad 7 Pro", FormFactor.TABLET, "Snapdragon 8s Gen 3", listOf(60, 90, 120, 144), listOf(8, 12), 712, 620, 840, HOS_LOG, HOS_NOTE, touchHz = 360, touchVerified = true, aliases = listOf("24091rpadd")),
        dpEntry("mi_pad_7", "Xiaomi", "Pad 7", FormFactor.TABLET, "Snapdragon 7+ Gen 3", listOf(60, 90, 120, 144), listOf(8, 12), 712, 620, 840, HOS_LOG, HOS_NOTE, touchHz = 360, touchVerified = true),
        dpEntry("mi_pad_6s_pro", "Xiaomi", "Pad 6S Pro 12.4\"", FormFactor.TABLET, "Snapdragon 8 Gen 2", listOf(60, 120, 144), listOf(8, 12, 16), 748, 650, 880, HOS_LOG, HOS_NOTE, touchHz = 360, touchVerified = true),
        dpEntry("mi_pad_6", "Xiaomi", "Pad 6", FormFactor.TABLET, "Snapdragon 870", listOf(60, 90, 120, 144), listOf(6, 8), 720, 620, 840, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true, aliases = listOf("23043rp34g")),
        dpEntry("mi_pad_5", "Xiaomi", "Pad 5", FormFactor.TABLET, "Snapdragon 860", listOf(60, 120), listOf(6), 712, 620, 830, "256K–1M (MIUI/HyperOS)", HOS_NOTE),
        dpEntry("redmi_pad_pro", "Xiaomi", "Redmi Pad Pro 5G", FormFactor.TABLET, "Snapdragon 7s Gen 2", listOf(60, 90, 120), listOf(6, 8), 728, 630, 860, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true, aliases = listOf("2405crpfdg")),
        dpEntry("redmi_pad_se_11", "Xiaomi", "Redmi Pad SE 11\"", FormFactor.TABLET, "Snapdragon 680", listOf(60, 90), listOf(4, 6, 8), 640, 560, 760, HOS_LOG, HOS_NOTE, aliases = listOf("23073rpbfg")),
        dpEntry("redmi_pad_se_87", "Xiaomi", "Redmi Pad SE 8.7\"", FormFactor.TABLET, "Helio G85", listOf(60, 90), listOf(4, 6), 580, 520, 680, "256K (HyperOS)", HOS_NOTE),
        dpEntry("redmi_pad", "Xiaomi", "Redmi Pad (2022)", FormFactor.TABLET, "Helio G99", listOf(60, 90), listOf(3, 4, 6), 640, 560, 750, "256K (HyperOS)", HOS_NOTE),

        // === POCO (standalone model names without duplicate "Poco" prefix!) ===
        dpEntry("poco_f6_pro", "Poco", "F6 Pro", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 2", listOf(60, 120), listOf(12, 16), 392, 360, 550, HOS_LOG, HOS_NOTE, touchHz = 480, touchVerified = true, aliases = listOf("23113rkc6g")),
        dpEntry("poco_f6", "Poco", "F6", FormFactor.GAMING_PHONE, "Snapdragon 8s Gen 3", listOf(60, 120), listOf(8, 12), 392, 360, 550, HOS_LOG, HOS_NOTE, touchHz = 480, touchVerified = true, aliases = listOf("24069pc21g")),
        dpEntry("poco_f5_pro", "Poco", "F5 Pro", FormFactor.GAMING_PHONE, "Snapdragon 8+ Gen 1", listOf(60, 120), listOf(8, 12), 392, 360, 540, HOS_LOG, HOS_NOTE, touchHz = 480, touchVerified = true),
        dpEntry("poco_f5", "Poco", "F5", FormFactor.PHONE, "Snapdragon 7+ Gen 2", listOf(60, 120), listOf(8, 12), 392, 360, 540, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("poco_f4_gt", "Poco", "F4 GT", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 1", listOf(60, 120), listOf(8, 12), 392, 360, 540, HOS_LOG, HOS_NOTE, touchHz = 480, touchVerified = true),
        dpEntry("poco_f4", "Poco", "F4", FormFactor.PHONE, "Snapdragon 870", listOf(60, 120), listOf(6, 8, 12), 392, 360, 530, HOS_LOG, HOS_NOTE, touchHz = 360, touchVerified = true),
        dpEntry("poco_f3", "Poco", "F3", FormFactor.PHONE, "Snapdragon 870", listOf(60, 120), listOf(6, 8), 392, 360, 530, "256K–1M (MIUI/HyperOS)", HOS_NOTE, touchHz = 360, touchVerified = true),
        dpEntry("poco_x7_pro", "Poco", "X7 Pro", FormFactor.GAMING_PHONE, "Dimensity 8400-Ultra", listOf(60, 120), listOf(8, 12), 392, 360, 550, HOS_LOG, HOS_NOTE, touchHz = 480, touchVerified = true),
        dpEntry("poco_x7", "Poco", "X7", FormFactor.PHONE, "Dimensity 7300-Ultra", listOf(60, 120), listOf(8, 12), 392, 360, 530, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("poco_x6_pro", "Poco", "X6 Pro 5G", FormFactor.GAMING_PHONE, "Dimensity 8300-Ultra", listOf(60, 120), listOf(8, 12), 392, 360, 550, HOS_LOG, HOS_NOTE, touchHz = 480, touchVerified = true, aliases = listOf("2311drk48g")),
        dpEntry("poco_x6", "Poco", "X6 5G", FormFactor.PHONE, "Snapdragon 7s Gen 2", listOf(60, 120), listOf(8, 12), 392, 360, 530, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true, aliases = listOf("23122pcd1g")),
        dpEntry("poco_x5_pro", "Poco", "X5 Pro 5G", FormFactor.PHONE, "Snapdragon 778G", listOf(60, 120), listOf(6, 8), 392, 360, 525, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("poco_x4_pro", "Poco", "X4 Pro 5G", FormFactor.PHONE, "Snapdragon 695", listOf(60, 120), listOf(6, 8), 392, 360, 515, "256K–1M (MIUI)", HOS_NOTE, touchHz = 360, touchVerified = true),
        dpEntry("poco_x3_pro", "Poco", "X3 Pro", FormFactor.GAMING_PHONE, "Snapdragon 860", listOf(60, 120), listOf(6, 8), 392, 360, 525, "256K–1M (MIUI)", HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("poco_x3_nfc", "Poco", "X3 NFC", FormFactor.PHONE, "Snapdragon 732G", listOf(60, 120), listOf(6, 8), 392, 360, 515, "256K (MIUI)", HOS_NOTE, touchHz = 240, touchVerified = true),
        dpEntry("poco_m6_pro_4g", "Poco", "M6 Pro 4G", FormFactor.PHONE, "Helio G99-Ultra", listOf(60, 120), listOf(8, 12), 392, 360, 505, HOS_LOG, HOS_NOTE, touchHz = 240, aliases = listOf("2312fpca6g")),
        dpEntry("poco_m6_pro_5g", "Poco", "M6 Pro 5G", FormFactor.PHONE, "Snapdragon 4 Gen 2", listOf(60, 90), listOf(4, 6), 392, 360, 500, HOS_LOG, HOS_NOTE),
        dpEntry("poco_m5", "Poco", "M5", FormFactor.PHONE, "Helio G99", listOf(60, 90), listOf(4, 6), 392, 360, 490, "256K (MIUI)", HOS_NOTE),
        dpEntry("poco_m5s", "Poco", "M5s", FormFactor.PHONE, "Helio G95", listOf(60), listOf(4, 6), 392, 360, 485, "256K (MIUI)", HOS_NOTE),
        dpEntry("poco_m4_pro_4g", "Poco", "M4 Pro 4G", FormFactor.PHONE, "Helio G96", listOf(60, 90), listOf(6, 8), 392, 360, 495, "256K (MIUI)", HOS_NOTE),
        dpEntry("poco_m4_pro_5g", "Poco", "M4 Pro 5G", FormFactor.PHONE, "Dimensity 810", listOf(60, 90), listOf(4, 6, 8), 392, 360, 495, "256K (MIUI)", HOS_NOTE),
        dpEntry("poco_c75", "Poco", "C75", FormFactor.PHONE, "Helio G81-Ultra", listOf(60, 120), listOf(6, 8), 360, 340, 470, "256K (HyperOS)", HOS_NOTE),
        dpEntry("poco_c65", "Poco", "C65", FormFactor.PHONE, "Helio G85", listOf(60, 90), listOf(6, 8), 360, 340, 470, "256K (HyperOS)", HOS_NOTE, touchHz = 180, aliases = listOf("2310fpca4g")),
        dpEntry("poco_c55", "Poco", "C55", FormFactor.PHONE, "Helio G85", listOf(60), listOf(4, 6), 360, 340, 465, "256K (MIUI)", HOS_NOTE),
        dpEntry("poco_pad", "Poco", "Pad 12.1\"", FormFactor.TABLET, "Snapdragon 7s Gen 2", listOf(60, 90, 120), listOf(8), 728, 630, 860, HOS_LOG, HOS_NOTE, touchHz = 240, touchVerified = true, aliases = listOf("2405cpcfbg")),
    )
}
