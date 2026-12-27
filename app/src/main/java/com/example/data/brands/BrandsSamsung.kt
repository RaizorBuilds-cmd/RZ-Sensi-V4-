package com.example.data.brands

import com.example.model.DeviceProfile
import com.example.model.FormFactor

internal object BrandsSamsung {
    private const val ONE_UI_LOG = "256K–1M (One UI)"
    private const val ONE_UI_NOTE = "One UI limits persist.logd.size edits without ADB/root."

    val entries: List<DeviceProfile> = listOf(
        // === Galaxy Tab A Series ===
        dpEntry("sam_tab_a9p_5g", "Samsung", "Galaxy Tab A9+ 5G", FormFactor.TABLET, "Snapdragon 695 5G", listOf(60, 90), listOf(4, 8), 742, 640, 860, ONE_UI_LOG, "4 GB RAM units stay smoothest at 1M–4M buffer; One UI blocks non-ADB logd edits.", dpiVerified = true, dpiNote = "Verified landscape baseline: 742 dp. Always double-check Developer Options > Minimum width on your exact build.", aliases = listOf("sm-x216b", "sm-x216n", "sm-x218u", "sm-x216", "sm-x210", "tab a9+")),
        dpEntry("sam_tab_a9", "Samsung", "Galaxy Tab A9 (8.7\")", FormFactor.TABLET, "Helio G99", listOf(60), listOf(4, 8), 600, 533, 720, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-x110", "sm-x115")),
        dpEntry("sam_tab_a8", "Samsung", "Galaxy Tab A8 10.5\"", FormFactor.TABLET, "Unisoc T618", listOf(60), listOf(3, 4), 685, 590, 790, "256K (One UI)", "Budget RAM tier: keep log buffer 256K–1M.", aliases = listOf("sm-x200", "sm-x205")),
        dpEntry("sam_tab_a7_lite", "Samsung", "Galaxy Tab A7 Lite", FormFactor.TABLET, "Helio P22T", listOf(60), listOf(3, 4), 600, 530, 690, "256K (One UI)", "Keep at 256K to avoid low-memory stutters.", aliases = listOf("sm-t220", "sm-t225")),
        dpEntry("sam_tab_a7_104", "Samsung", "Galaxy Tab A7 10.4\"", FormFactor.TABLET, "Snapdragon 662", listOf(60), listOf(3, 4), 685, 590, 780, "256K (One UI)", ONE_UI_NOTE, aliases = listOf("sm-t500", "sm-t505")),
        dpEntry("sam_tab_active5", "Samsung", "Galaxy Tab Active5 5G", FormFactor.TABLET, "Exynos 1380", listOf(60, 120), listOf(6, 8), 600, 533, 720, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-x306")),

        // === Galaxy Tab S Series ===
        dpEntry("sam_tab_s10_ultra", "Samsung", "Galaxy Tab S10 Ultra", FormFactor.TABLET, "Dimensity 9300+", listOf(60, 120), listOf(12, 16), 823, 720, 960, "256K–4M (One UI)", "12 GB+ handles 4M–8M buffer cleanly.", aliases = listOf("sm-x920", "sm-x926")),
        dpEntry("sam_tab_s10_plus", "Samsung", "Galaxy Tab S10+", FormFactor.TABLET, "Dimensity 9300+", listOf(60, 120), listOf(12), 780, 690, 910, "256K–4M (One UI)", ONE_UI_NOTE, aliases = listOf("sm-x820", "sm-x826")),
        dpEntry("sam_tab_s9_ultra", "Samsung", "Galaxy Tab S9 Ultra", FormFactor.TABLET, "Snapdragon 8 Gen 2 for Galaxy", listOf(60, 120), listOf(12, 16), 823, 720, 960, "256K–4M (One UI)", ONE_UI_NOTE, aliases = listOf("sm-x910", "sm-x916b")),
        dpEntry("sam_tab_s9_plus", "Samsung", "Galaxy Tab S9+", FormFactor.TABLET, "Snapdragon 8 Gen 2 for Galaxy", listOf(60, 120), listOf(12), 780, 690, 900, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-x810", "sm-x816b")),
        dpEntry("sam_tab_s9", "Samsung", "Galaxy Tab S9", FormFactor.TABLET, "Snapdragon 8 Gen 2 for Galaxy", listOf(60, 120), listOf(8, 12), 753, 660, 880, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-x710", "sm-x716b")),
        dpEntry("sam_tab_s9_fe_plus", "Samsung", "Galaxy Tab S9 FE+", FormFactor.TABLET, "Exynos 1380", listOf(60, 90), listOf(8, 12), 780, 690, 900, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-x610", "sm-x616b")),
        dpEntry("sam_tab_s9_fe", "Samsung", "Galaxy Tab S9 FE", FormFactor.TABLET, "Exynos 1380", listOf(60, 90), listOf(6, 8), 753, 660, 870, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-x510", "sm-x516b")),
        dpEntry("sam_tab_s8_ultra", "Samsung", "Galaxy Tab S8 Ultra", FormFactor.TABLET, "Snapdragon 8 Gen 1", listOf(60, 120), listOf(8, 12, 16), 823, 720, 960, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-x900", "sm-x906")),
        dpEntry("sam_tab_s8_plus", "Samsung", "Galaxy Tab S8+", FormFactor.TABLET, "Snapdragon 8 Gen 1", listOf(60, 120), listOf(8, 12), 780, 690, 900, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-x800", "sm-x806")),
        dpEntry("sam_tab_s8", "Samsung", "Galaxy Tab S8", FormFactor.TABLET, "Snapdragon 8 Gen 1", listOf(60, 120), listOf(8, 12), 753, 660, 880, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-x700", "sm-x706")),
        dpEntry("sam_tab_s7_fe", "Samsung", "Galaxy Tab S7 FE", FormFactor.TABLET, "Snapdragon 750G", listOf(60), listOf(4, 6, 8), 760, 660, 870, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-t733", "sm-t736")),
        dpEntry("sam_tab_s6_lite_2022", "Samsung", "Galaxy Tab S6 Lite (2022)", FormFactor.TABLET, "Snapdragon 720G", listOf(60), listOf(4), 685, 590, 790, "256K (One UI)", "4 GB tier: prefer 256K–1M buffer.", aliases = listOf("sm-p613")),
        dpEntry("sam_tab_s6_lite_2024", "Samsung", "Galaxy Tab S6 Lite (2024)", FormFactor.TABLET, "Exynos 1280", listOf(60), listOf(4), 685, 590, 790, "256K (One UI)", "4 GB tier: prefer 256K–1M buffer.", aliases = listOf("sm-p620")),

        // === Galaxy S Series ===
        dpEntry("sam_s25_ultra", "Samsung", "Galaxy S25 Ultra", FormFactor.PHONE, "Snapdragon 8 Elite for Galaxy", listOf(1, 60, 120), listOf(12, 16), 411, 384, 560, ONE_UI_LOG, ONE_UI_NOTE, touchHz = 240, aliases = listOf("sm-s938")),
        dpEntry("sam_s25_plus", "Samsung", "Galaxy S25+", FormFactor.PHONE, "Snapdragon 8 Elite for Galaxy", listOf(1, 60, 120), listOf(12), 411, 384, 550, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-s936")),
        dpEntry("sam_s25", "Samsung", "Galaxy S25", FormFactor.PHONE, "Snapdragon 8 Elite for Galaxy", listOf(1, 60, 120), listOf(12), 384, 360, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-s931")),
        dpEntry("sam_s24_ultra", "Samsung", "Galaxy S24 Ultra", FormFactor.PHONE, "Snapdragon 8 Gen 3 for Galaxy", listOf(1, 60, 120), listOf(12), 411, 384, 560, ONE_UI_LOG, ONE_UI_NOTE, touchHz = 240, aliases = listOf("sm-s928")),
        dpEntry("sam_s24_plus", "Samsung", "Galaxy S24+", FormFactor.PHONE, "Exynos 2400", listOf(1, 60, 120), listOf(12), 411, 384, 540, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-s926")),
        dpEntry("sam_s24", "Samsung", "Galaxy S24", FormFactor.PHONE, "Exynos 2400", listOf(1, 60, 120), listOf(8, 12), 384, 360, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-s921")),
        dpEntry("sam_s24_fe", "Samsung", "Galaxy S24 FE", FormFactor.PHONE, "Exynos 2400e", listOf(60, 120), listOf(8), 411, 384, 540, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-s721")),
        dpEntry("sam_s23_ultra", "Samsung", "Galaxy S23 Ultra", FormFactor.PHONE, "Snapdragon 8 Gen 2 for Galaxy", listOf(1, 60, 120), listOf(8, 12), 411, 384, 550, ONE_UI_LOG, ONE_UI_NOTE, touchHz = 240, aliases = listOf("sm-s918")),
        dpEntry("sam_s23_plus", "Samsung", "Galaxy S23+", FormFactor.PHONE, "Snapdragon 8 Gen 2 for Galaxy", listOf(48, 60, 120), listOf(8), 411, 384, 540, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-s916")),
        dpEntry("sam_s23", "Samsung", "Galaxy S23", FormFactor.PHONE, "Snapdragon 8 Gen 2 for Galaxy", listOf(48, 60, 120), listOf(8), 384, 360, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-s911")),
        dpEntry("sam_s23_fe", "Samsung", "Galaxy S23 FE", FormFactor.PHONE, "Exynos 2200", listOf(60, 120), listOf(8), 384, 360, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-s711")),
        dpEntry("sam_s22_ultra", "Samsung", "Galaxy S22 Ultra", FormFactor.PHONE, "Snapdragon 8 Gen 1", listOf(1, 60, 120), listOf(8, 12), 411, 384, 550, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-s908")),
        dpEntry("sam_s22_plus", "Samsung", "Galaxy S22+", FormFactor.PHONE, "Snapdragon 8 Gen 1", listOf(48, 60, 120), listOf(8), 411, 384, 535, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-s906")),
        dpEntry("sam_s22", "Samsung", "Galaxy S22", FormFactor.PHONE, "Snapdragon 8 Gen 1", listOf(48, 60, 120), listOf(8), 384, 360, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-s901")),
        dpEntry("sam_s21_ultra", "Samsung", "Galaxy S21 Ultra", FormFactor.PHONE, "Snapdragon 888", listOf(10, 60, 120), listOf(12, 16), 411, 384, 540, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-g998")),
        dpEntry("sam_s21_fe", "Samsung", "Galaxy S21 FE 5G", FormFactor.PHONE, "Snapdragon 888", listOf(60, 120), listOf(6, 8), 384, 360, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-g990")),
        dpEntry("sam_s20_ultra", "Samsung", "Galaxy S20 Ultra", FormFactor.PHONE, "Exynos 990", listOf(60, 120), listOf(12, 16), 411, 360, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-g988")),
        dpEntry("sam_s20_fe", "Samsung", "Galaxy S20 FE 5G", FormFactor.PHONE, "Snapdragon 865", listOf(60, 120), listOf(6, 8), 411, 360, 525, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-g780", "sm-g781")),
        dpEntry("sam_s10_plus", "Samsung", "Galaxy S10+", FormFactor.PHONE, "Exynos 9820", listOf(60), listOf(8, 12), 411, 360, 500, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-g975")),
        dpEntry("sam_s10", "Samsung", "Galaxy S10", FormFactor.PHONE, "Exynos 9820", listOf(60), listOf(8), 411, 360, 495, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-g973")),

        // === Galaxy Z Fold & Flip Series ===
        dpEntry("sam_zfold6", "Samsung", "Galaxy Z Fold 6", FormFactor.FOLDABLE, "Snapdragon 8 Gen 3 for Galaxy", listOf(1, 60, 120), listOf(12), 690, 600, 800, ONE_UI_LOG, "DPI changes affect both inner and cover screens.", aliases = listOf("sm-f956")),
        dpEntry("sam_zfold5", "Samsung", "Galaxy Z Fold 5", FormFactor.FOLDABLE, "Snapdragon 8 Gen 2 for Galaxy", listOf(1, 60, 120), listOf(12), 690, 600, 790, ONE_UI_LOG, "Verify active screen (cover vs inner) before editing.", aliases = listOf("sm-f946")),
        dpEntry("sam_zfold4", "Samsung", "Galaxy Z Fold 4", FormFactor.FOLDABLE, "Snapdragon 8+ Gen 1", listOf(1, 60, 120), listOf(12), 690, 600, 790, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-f936")),
        dpEntry("sam_zfold3", "Samsung", "Galaxy Z Fold 3", FormFactor.FOLDABLE, "Snapdragon 888", listOf(10, 60, 120), listOf(12), 684, 590, 780, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-f926")),
        dpEntry("sam_zflip6", "Samsung", "Galaxy Z Flip 6", FormFactor.FOLDABLE, "Snapdragon 8 Gen 3 for Galaxy", listOf(1, 60, 120), listOf(12), 411, 384, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-f741")),
        dpEntry("sam_zflip5", "Samsung", "Galaxy Z Flip 5", FormFactor.FOLDABLE, "Snapdragon 8 Gen 2 for Galaxy", listOf(1, 60, 120), listOf(8), 411, 384, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-f731")),
        dpEntry("sam_zflip4", "Samsung", "Galaxy Z Flip 4", FormFactor.FOLDABLE, "Snapdragon 8+ Gen 1", listOf(1, 60, 120), listOf(8), 411, 384, 510, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-f721")),

        // === Galaxy A Series ===
        dpEntry("sam_a73", "Samsung", "Galaxy A73 5G", FormFactor.PHONE, "Snapdragon 778G", listOf(60, 120), listOf(6, 8), 411, 384, 540, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-a736")),
        dpEntry("sam_a55", "Samsung", "Galaxy A55 5G", FormFactor.PHONE, "Exynos 1480", listOf(60, 120), listOf(8, 12), 411, 384, 540, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-a556")),
        dpEntry("sam_a54", "Samsung", "Galaxy A54 5G", FormFactor.PHONE, "Exynos 1380", listOf(60, 120), listOf(6, 8), 384, 360, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-a546")),
        dpEntry("sam_a53", "Samsung", "Galaxy A53 5G", FormFactor.PHONE, "Exynos 1280", listOf(60, 120), listOf(6, 8), 411, 384, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-a536")),
        dpEntry("sam_a52s", "Samsung", "Galaxy A52s 5G", FormFactor.PHONE, "Snapdragon 778G", listOf(60, 120), listOf(6, 8), 411, 384, 530, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-a528")),
        dpEntry("sam_a35", "Samsung", "Galaxy A35 5G", FormFactor.PHONE, "Exynos 1380", listOf(60, 120), listOf(6, 8), 411, 384, 530, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-a356")),
        dpEntry("sam_a34", "Samsung", "Galaxy A34 5G", FormFactor.PHONE, "Dimensity 1080", listOf(60, 120), listOf(6, 8), 411, 384, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-a346")),
        dpEntry("sam_a25", "Samsung", "Galaxy A25 5G", FormFactor.PHONE, "Exynos 1280", listOf(60, 120), listOf(6, 8), 384, 360, 510, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-a256")),
        dpEntry("sam_a24", "Samsung", "Galaxy A24 4G", FormFactor.PHONE, "Helio G99", listOf(60, 90), listOf(4, 6, 8), 384, 360, 490, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-a245")),
        dpEntry("sam_a16_5g", "Samsung", "Galaxy A16 5G", FormFactor.PHONE, "Exynos 1330", listOf(60, 90), listOf(4, 6, 8), 384, 360, 500, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-a166")),
        dpEntry("sam_a15_4g", "Samsung", "Galaxy A15 4G", FormFactor.PHONE, "Helio G99", listOf(60, 90), listOf(4, 6, 8), 384, 360, 490, ONE_UI_LOG, "Budget RAM: keep buffer at 256K–1M.", aliases = listOf("sm-a155")),
        dpEntry("sam_a15_5g", "Samsung", "Galaxy A15 5G", FormFactor.PHONE, "Dimensity 6100+", listOf(60, 90), listOf(4, 6, 8), 384, 360, 490, ONE_UI_LOG, "Budget RAM: keep buffer at 256K–1M.", aliases = listOf("sm-a156")),
        dpEntry("sam_a14_4g", "Samsung", "Galaxy A14 4G", FormFactor.PHONE, "Helio G80", listOf(60), listOf(4, 6), 384, 360, 480, "256K (One UI)", ONE_UI_NOTE, aliases = listOf("sm-a145")),
        dpEntry("sam_a14_5g", "Samsung", "Galaxy A14 5G", FormFactor.PHONE, "Dimensity 700", listOf(60, 90), listOf(4, 6), 384, 360, 485, "256K (One UI)", ONE_UI_NOTE, aliases = listOf("sm-a146")),
        dpEntry("sam_a05s", "Samsung", "Galaxy A05s", FormFactor.PHONE, "Snapdragon 680", listOf(60, 90), listOf(4, 6), 360, 340, 470, "256K (One UI)", ONE_UI_NOTE, aliases = listOf("sm-a057")),
        dpEntry("sam_a06", "Samsung", "Galaxy A06", FormFactor.PHONE, "Helio G85", listOf(60), listOf(4, 6), 360, 340, 465, "256K (One UI)", ONE_UI_NOTE, aliases = listOf("sm-a065")),

        // === Galaxy M, F & XCover Series ===
        dpEntry("sam_m55", "Samsung", "Galaxy M55 5G", FormFactor.PHONE, "Snapdragon 7 Gen 1", listOf(60, 120), listOf(8, 12), 411, 384, 540, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-m556")),
        dpEntry("sam_m35", "Samsung", "Galaxy M35 5G", FormFactor.PHONE, "Exynos 1380", listOf(60, 120), listOf(6, 8), 411, 384, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-m356")),
        dpEntry("sam_m34", "Samsung", "Galaxy M34 5G", FormFactor.PHONE, "Exynos 1280", listOf(60, 120), listOf(6, 8), 411, 360, 520, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-m346")),
        dpEntry("sam_m15", "Samsung", "Galaxy M15 5G", FormFactor.PHONE, "Dimensity 6100+", listOf(60, 90), listOf(4, 6, 8), 384, 360, 490, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-m156")),
        dpEntry("sam_m14", "Samsung", "Galaxy M14 5G", FormFactor.PHONE, "Exynos 1330", listOf(60, 90), listOf(4, 6), 384, 360, 485, "256K (One UI)", ONE_UI_NOTE, aliases = listOf("sm-m146")),
        dpEntry("sam_f55", "Samsung", "Galaxy F55 5G", FormFactor.PHONE, "Snapdragon 7 Gen 1", listOf(60, 120), listOf(8, 12), 411, 384, 540, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-e556")),
        dpEntry("sam_f54", "Samsung", "Galaxy F54 5G", FormFactor.PHONE, "Exynos 1380", listOf(60, 120), listOf(8), 411, 384, 525, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-e546")),
        dpEntry("sam_f15", "Samsung", "Galaxy F15 5G", FormFactor.PHONE, "Dimensity 6100+", listOf(60, 90), listOf(4, 6, 8), 384, 360, 490, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-e156")),
        dpEntry("sam_f14", "Samsung", "Galaxy F14 5G", FormFactor.PHONE, "Exynos 1330", listOf(60, 90), listOf(4, 6), 384, 360, 485, "256K (One UI)", ONE_UI_NOTE, aliases = listOf("sm-e146")),
        dpEntry("sam_xcover7", "Samsung", "Galaxy XCover 7", FormFactor.PHONE, "Dimensity 6100+", listOf(60), listOf(6), 384, 360, 480, ONE_UI_LOG, "Rugged glove-touch mode may change drag feel.", aliases = listOf("sm-g556")),
        dpEntry("sam_xcover6_pro", "Samsung", "Galaxy XCover 6 Pro", FormFactor.PHONE, "Snapdragon 778G", listOf(60, 120), listOf(6), 411, 384, 510, ONE_UI_LOG, ONE_UI_NOTE, aliases = listOf("sm-g736")),
        dpEntry("sam_xcover5", "Samsung", "Galaxy XCover 5", FormFactor.PHONE, "Exynos 850", listOf(60), listOf(4), 360, 340, 450, "256K (One UI)", ONE_UI_NOTE, aliases = listOf("sm-g525")),
    )
}
