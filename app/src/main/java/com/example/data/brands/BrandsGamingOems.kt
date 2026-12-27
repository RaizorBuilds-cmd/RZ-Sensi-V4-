package com.example.data.brands

import com.example.model.DeviceProfile
import com.example.model.FormFactor

internal object BrandsGamingOems {
    val entries: List<DeviceProfile> = listOf(
        // === ASUS & ROG PHONE ===
        dpEntry("rog_9_pro", "Asus", "ROG Phone 9 Pro", FormFactor.GAMING_PHONE, "Snapdragon 8 Elite", listOf(60, 120, 165, 185), listOf(16, 24), 392, 360, 560, "256K–1M (ROG UI)", "X-Mode tunes touch scheduling; ADB needed for logd.", touchHz = 720, touchVerified = true, aliases = listOf("ai2501")),
        dpEntry("rog_9", "Asus", "ROG Phone 9", FormFactor.GAMING_PHONE, "Snapdragon 8 Elite", listOf(60, 120, 165, 185), listOf(12, 16), 392, 360, 560, "256K–1M (ROG UI)", "High 720 Hz touch sampling.", touchHz = 720, touchVerified = true),
        dpEntry("rog_8_pro", "Asus", "ROG Phone 8 Pro", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 3", listOf(1, 60, 120, 165), listOf(16, 24), 392, 360, 560, "256K–1M (ROG UI)", "4M–8M buffer safe on 16 GB+.", touchHz = 720, touchVerified = true, aliases = listOf("ai2401")),
        dpEntry("rog_8", "Asus", "ROG Phone 8", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 3", listOf(1, 60, 120, 165), listOf(12, 16), 392, 360, 555, "256K–1M (ROG UI)", "ADB required for persist.logd edits.", touchHz = 720, touchVerified = true),
        dpEntry("rog_7_ult", "Asus", "ROG Phone 7 Ultimate", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 2", listOf(60, 120, 144, 165), listOf(16), 392, 360, 550, "256K–1M (ROG UI)", "Stable high-rate gaming platform.", touchHz = 720, touchVerified = true, aliases = listOf("ai2205")),
        dpEntry("rog_7", "Asus", "ROG Phone 7", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 2", listOf(60, 120, 144, 165), listOf(12, 16), 392, 360, 550, "256K–1M (ROG UI)", "4M balanced buffer.", touchHz = 720, touchVerified = true),
        dpEntry("rog_6d_ult", "Asus", "ROG Phone 6D Ultimate", FormFactor.GAMING_PHONE, "Dimensity 9000+", listOf(60, 120, 144, 165), listOf(16), 392, 360, 550, "256K–1M (ROG UI)", "Verify baseline in Developer Options.", touchHz = 720, touchVerified = true),
        dpEntry("rog_6_pro", "Asus", "ROG Phone 6 Pro", FormFactor.GAMING_PHONE, "Snapdragon 8+ Gen 1", listOf(60, 120, 144, 165), listOf(18), 392, 360, 550, "256K–1M (ROG UI)", "4M recommended.", touchHz = 720, touchVerified = true),
        dpEntry("rog_6", "Asus", "ROG Phone 6", FormFactor.GAMING_PHONE, "Snapdragon 8+ Gen 1", listOf(60, 120, 144, 165), listOf(12, 16), 392, 360, 550, "256K–1M (ROG UI)", "4M recommended.", touchHz = 720, touchVerified = true, aliases = listOf("ai2201")),
        dpEntry("rog_5s_pro", "Asus", "ROG Phone 5s Pro", FormFactor.GAMING_PHONE, "Snapdragon 888+", listOf(60, 120, 144), listOf(18), 392, 360, 540, "256K–1M (ROG UI)", "Modest buffer keeps thermals steady.", touchHz = 360, touchVerified = true),
        dpEntry("rog_5s", "Asus", "ROG Phone 5s", FormFactor.GAMING_PHONE, "Snapdragon 888+", listOf(60, 120, 144), listOf(8, 12, 16), 392, 360, 540, "256K–1M (ROG UI)", "Modest buffer keeps thermals steady.", touchHz = 360, touchVerified = true),
        dpEntry("rog_5", "Asus", "ROG Phone 5", FormFactor.GAMING_PHONE, "Snapdragon 888", listOf(60, 120, 144), listOf(8, 12, 16), 392, 360, 540, "256K–1M (ROG UI)", "ADB required for logd changes.", touchHz = 300, touchVerified = true),
        dpEntry("asus_zf11u", "Asus", "Zenfone 11 Ultra", FormFactor.PHONE, "Snapdragon 8 Gen 3", listOf(1, 60, 120, 144), listOf(12, 16), 392, 360, 540, "256K–1M (ZenUI)", "Standard Android logger limits.", aliases = listOf("ai2401_h")),
        dpEntry("asus_zf10", "Asus", "Zenfone 10", FormFactor.PHONE, "Snapdragon 8 Gen 2", listOf(60, 120, 144), listOf(8, 16), 392, 360, 520, "256K–1M (ZenUI)", "Compact 5.9\" display."),
        dpEntry("asus_zf9", "Asus", "Zenfone 9", FormFactor.PHONE, "Snapdragon 8+ Gen 1", listOf(60, 90, 120), listOf(8, 16), 392, 360, 515, "256K–1M (ZenUI)", "Compact flagship."),
        dpEntry("asus_zf8", "Asus", "Zenfone 8", FormFactor.PHONE, "Snapdragon 888", listOf(60, 90, 120), listOf(6, 8, 16), 392, 360, 510, "256K–1M (ZenUI)", "Keep 1M–4M buffer."),

        // === RED MAGIC ===
        dpEntry("redmagic_10_pp", "Red Magic", "10 Pro+", FormFactor.GAMING_PHONE, "Snapdragon 8 Elite", listOf(60, 90, 120, 144), listOf(16, 24), 392, 360, 560, "256K–1M (RedMagic OS)", "960 Hz touch polling makes small DPI shifts feel strong.", touchHz = 960, touchVerified = true, aliases = listOf("nx789j")),
        dpEntry("redmagic_10_pro", "Red Magic", "10 Pro", FormFactor.GAMING_PHONE, "Snapdragon 8 Elite", listOf(60, 90, 120, 144), listOf(12, 16), 392, 360, 555, "256K–1M (RedMagic OS)", "Game Space manages touch latency.", touchHz = 960, touchVerified = true),
        dpEntry("redmagic_9s_pp", "Red Magic", "9S Pro+", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 3 Leading", listOf(60, 90, 120), listOf(16, 24), 392, 360, 555, "256K–1M (RedMagic OS)", "ADB required for logd writes.", touchHz = 960, touchVerified = true),
        dpEntry("redmagic_9s_pro", "Red Magic", "9S Pro", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 3 Leading", listOf(60, 90, 120), listOf(12, 16), 392, 360, 550, "256K–1M (RedMagic OS)", "ADB required for logd writes.", touchHz = 960, touchVerified = true, aliases = listOf("nx769j")),
        dpEntry("redmagic_9_pro", "Red Magic", "9 Pro", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 3", listOf(60, 90, 120), listOf(12, 16), 392, 360, 550, "256K–1M (RedMagic OS)", "4M recommended.", touchHz = 960, touchVerified = true),
        dpEntry("redmagic_8s_pro", "Red Magic", "8S Pro", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 2 Leading", listOf(60, 90, 120), listOf(12, 16), 392, 360, 550, "256K–1M (RedMagic OS)", "4M balanced.", touchHz = 960, touchVerified = true),
        dpEntry("redmagic_8_pro", "Red Magic", "8 Pro", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 2", listOf(60, 90, 120), listOf(12, 16), 392, 360, 550, "256K–1M (RedMagic OS)", "4M balanced.", touchHz = 960, touchVerified = true, aliases = listOf("nx729j")),
        dpEntry("redmagic_7s_pro", "Red Magic", "7S Pro", FormFactor.GAMING_PHONE, "Snapdragon 8+ Gen 1", listOf(60, 90, 120), listOf(12, 16, 18), 392, 360, 540, "256K–1M (RedMagic OS)", "Strong multi-finger touch.", touchHz = 960, touchVerified = true),
        dpEntry("redmagic_7_pro", "Red Magic", "7 Pro", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 1", listOf(60, 90, 120), listOf(12, 16), 392, 360, 540, "256K–1M (RedMagic OS)", "Strong multi-finger touch.", touchHz = 960, touchVerified = true),
        dpEntry("redmagic_6s_pro", "Red Magic", "6s Pro", FormFactor.GAMING_PHONE, "Snapdragon 888+", listOf(60, 120, 165), listOf(12, 16), 392, 360, 540, "256K–1M (RedMagic OS)", "165 Hz display.", touchHz = 720, touchVerified = true),
        dpEntry("redmagic_6", "Red Magic", "6", FormFactor.GAMING_PHONE, "Snapdragon 888", listOf(60, 120, 165), listOf(8, 12), 392, 360, 535, "256K–1M (RedMagic OS)", "165 Hz display.", touchHz = 500, touchVerified = true),
        dpEntry("redmagic_5g", "Red Magic", "5G", FormFactor.GAMING_PHONE, "Snapdragon 865", listOf(60, 90, 144), listOf(8, 12), 392, 360, 520, "256K–1M (RedMagic OS)", "Legacy esports phone.", touchHz = 240, touchVerified = true),
        dpEntry("redmagic_5s", "Red Magic", "5S", FormFactor.GAMING_PHONE, "Snapdragon 865", listOf(60, 90, 144), listOf(8, 12), 392, 360, 520, "256K–1M (RedMagic OS)", "Legacy esports phone.", touchHz = 240, touchVerified = true),
        dpEntry("redmagic_nova_tab", "Red Magic", "Nova Gaming Tablet", FormFactor.TABLET, "Snapdragon 8 Gen 3 Leading", listOf(60, 120, 144), listOf(12, 16, 24), 712, 620, 840, "256K–1M (RedMagic OS)", "10.9\" 2.8K gaming tablet with 840 Hz touch.", touchHz = 840, touchVerified = true, aliases = listOf("np03j")),

        // === NUBIA & ZTE ===
        dpEntry("nubia_z70_ultra", "Nubia", "Z70 Ultra", FormFactor.PHONE, "Snapdragon 8 Elite", listOf(60, 90, 120, 144), listOf(12, 16, 24), 392, 360, 550, "256K–1M (Nebula AIOS)", "Check Developer Options baseline."),
        dpEntry("nubia_z60_ultra", "Nubia", "Z60 Ultra", FormFactor.PHONE, "Snapdragon 8 Gen 3", listOf(60, 120), listOf(8, 12, 16), 392, 360, 540, "256K–1M (MyOS)", "4M recommended on 12 GB+.", aliases = listOf("nx721j")),
        dpEntry("nubia_z50s_pro", "Nubia", "Z50S Pro", FormFactor.PHONE, "Snapdragon 8 Gen 2 Leading", listOf(60, 120), listOf(12, 16), 392, 360, 540, "256K–1M (MyOS)", "Balanced 4M log buffer."),
        dpEntry("nubia_neo2", "Nubia", "Neo 2 5G", FormFactor.GAMING_PHONE, "Unisoc T820", listOf(60, 120), listOf(8), 360, 350, 495, "256K (MyOS)", "Budget gaming phone with shoulder triggers."),
        dpEntry("nubia_neo", "Nubia", "Neo 5G", FormFactor.GAMING_PHONE, "Unisoc T820", listOf(60, 120), listOf(8), 360, 350, 490, "256K (MyOS)", "Keep 1M buffer."),
        dpEntry("nubia_focus_pro", "Nubia", "Focus Pro 5G", FormFactor.PHONE, "Unisoc T760", listOf(60, 120), listOf(8), 360, 350, 490, "256K (MyOS)", "Verify exact baseline dp."),
        dpEntry("zte_axon40_ultra", "ZTE", "Axon 40 Ultra", FormFactor.PHONE, "Snapdragon 8 Gen 1", listOf(60, 120), listOf(8, 12, 16), 392, 360, 530, "256K–1M (MyOS)", "Standard MyOS logd behavior.", aliases = listOf("a2023p")),
        dpEntry("zte_axon30_ultra", "ZTE", "Axon 30 Ultra", FormFactor.PHONE, "Snapdragon 888", listOf(60, 120, 144), listOf(8, 12), 392, 360, 525, "256K–1M (MyOS)", "144 Hz AMOLED."),
        dpEntry("zte_blade_v50", "ZTE", "Blade V50 Design", FormFactor.PHONE, "Unisoc T606", listOf(60, 90), listOf(4, 8), 360, 340, 475, "256K (MyOS)", "Keep 256K–1M buffer.", aliases = listOf("zte 8050")),
        dpEntry("zte_blade_a75", "ZTE", "Blade A75", FormFactor.PHONE, "Unisoc T760", listOf(60, 120), listOf(4), 360, 340, 465, "256K (MyOS)", "Budget RAM tier."),
        dpEntry("zte_blade_a54", "ZTE", "Blade A54", FormFactor.PHONE, "Unisoc SC9863A", listOf(60), listOf(4), 360, 330, 450, "256K (MyOS)", "Keep 256K buffer."),

        // === BLACK SHARK ===
        dpEntry("bs_5_pro", "Black Shark", "5 Pro", FormFactor.GAMING_PHONE, "Snapdragon 8 Gen 1", listOf(60, 90, 120, 144), listOf(8, 12, 16), 392, 360, 550, "256K–1M (JoyUI)", "Magnetic pop-up triggers + 720 Hz touch.", touchHz = 720, touchVerified = true, aliases = listOf("ktus-a0")),
        dpEntry("bs_5_rs", "Black Shark", "5 RS", FormFactor.GAMING_PHONE, "Snapdragon 888+", listOf(60, 90, 120, 144), listOf(8, 12), 392, 360, 540, "256K–1M (JoyUI)", "Keep thermals cool during 144 Hz matches.", touchHz = 720, touchVerified = true),
        dpEntry("bs_5", "Black Shark", "5", FormFactor.GAMING_PHONE, "Snapdragon 870", listOf(60, 90, 120, 144), listOf(8, 12), 392, 360, 540, "256K–1M (JoyUI)", "4M recommended.", touchHz = 720, touchVerified = true),
        dpEntry("bs_4s_pro", "Black Shark", "4S Pro", FormFactor.GAMING_PHONE, "Snapdragon 888+", listOf(60, 90, 120, 144), listOf(12, 16), 392, 360, 540, "256K–1M (JoyUI)", "Modest buffer avoids stutter.", touchHz = 720, touchVerified = true),
        dpEntry("bs_4_pro", "Black Shark", "4 Pro", FormFactor.GAMING_PHONE, "Snapdragon 888", listOf(60, 90, 120, 144), listOf(8, 12, 16), 392, 360, 540, "256K–1M (JoyUI)", "Modest buffer avoids stutter.", touchHz = 720, touchVerified = true, aliases = listOf("ksr-a0")),
        dpEntry("bs_4", "Black Shark", "4", FormFactor.GAMING_PHONE, "Snapdragon 870", listOf(60, 90, 120, 144), listOf(6, 8, 12), 392, 360, 535, "256K–1M (JoyUI)", "Balanced 1M–4M buffer.", touchHz = 720, touchVerified = true),
        dpEntry("bs_3_pro", "Black Shark", "3 Pro", FormFactor.GAMING_PHONE, "Snapdragon 865", listOf(60, 90), listOf(8, 12), 392, 360, 520, "256K–1M (JoyUI)", "270 Hz touch sampling.", touchHz = 270, touchVerified = true),
        dpEntry("bs_3s", "Black Shark", "3S", FormFactor.GAMING_PHONE, "Snapdragon 865", listOf(60, 120), listOf(12), 392, 360, 525, "256K–1M (JoyUI)", "270 Hz touch sampling.", touchHz = 270, touchVerified = true),
        dpEntry("bs_3", "Black Shark", "3", FormFactor.GAMING_PHONE, "Snapdragon 865", listOf(60, 90), listOf(8, 12), 392, 360, 520, "256K–1M (JoyUI)", "270 Hz touch sampling.", touchHz = 270, touchVerified = true),
        dpEntry("bs_2_pro", "Black Shark", "2 Pro", FormFactor.GAMING_PHONE, "Snapdragon 855+", listOf(60), listOf(12), 392, 360, 505, "256K–1M (JoyUI)", "Legacy 60 Hz gaming phone.", touchHz = 240, touchVerified = true),
        dpEntry("bs_2", "Black Shark", "2", FormFactor.GAMING_PHONE, "Snapdragon 855", listOf(60), listOf(6, 8, 12), 392, 360, 500, "256K–1M (JoyUI)", "Legacy 60 Hz gaming phone.", touchHz = 240, touchVerified = true),
        dpEntry("bs_1", "Black Shark", "1", FormFactor.GAMING_PHONE, "Snapdragon 845", listOf(60), listOf(6, 8), 392, 360, 495, "256K (JoyUI)", "Keep 256K–1M."),
        dpEntry("bs_helo", "Black Shark", "Helo", FormFactor.GAMING_PHONE, "Snapdragon 845", listOf(60), listOf(6, 8, 10), 392, 360, 495, "256K (JoyUI)", "Keep 256K–1M."),

        // === LENOVO & LEGION ===
        dpEntry("len_y700_2025", "Lenovo", "Legion Tab Y700 (Gen 3)", FormFactor.TABLET, "Snapdragon 8 Gen 3", listOf(60, 120, 144, 165), listOf(12, 16), 640, 560, 780, "256K–1M (ZUI)", "8.8\" 165 Hz gaming tablet.", touchHz = 288, aliases = listOf("tb321fu")),
        dpEntry("len_y700_2023", "Lenovo", "Legion Y700 (2023)", FormFactor.TABLET, "Snapdragon 8+ Gen 1", listOf(60, 120, 144), listOf(12, 16), 640, 560, 780, "256K–1M (ZUI)", "4M recommended.", touchHz = 240, aliases = listOf("tb320fc")),
        dpEntry("len_y700_2022", "Lenovo", "Legion Y700 (2022)", FormFactor.TABLET, "Snapdragon 870", listOf(60, 120), listOf(8, 12), 640, 560, 770, "256K–1M (ZUI)", "4M safe on 12 GB.", touchHz = 240),
        dpEntry("len_y900", "Lenovo", "Legion Y900 (14.5\")", FormFactor.TABLET, "Dimensity 9000", listOf(60, 120), listOf(12), 820, 710, 950, "256K–1M (ZUI)", "Large OLED canvas."),
        dpEntry("len_y70", "Lenovo", "Legion Y70", FormFactor.GAMING_PHONE, "Snapdragon 8+ Gen 1", listOf(60, 120, 144), listOf(8, 12, 16), 392, 360, 540, "256K–1M (ZUI)", "Verify baseline dp."),
        dpEntry("len_duel2", "Lenovo", "Legion Phone Duel 2", FormFactor.GAMING_PHONE, "Snapdragon 888", listOf(60, 120, 144), listOf(12, 16, 18), 392, 360, 540, "256K–1M (ZUI)", "720 Hz multi-touch.", touchHz = 720, touchVerified = true),
        dpEntry("len_duel1", "Lenovo", "Legion Phone Duel", FormFactor.GAMING_PHONE, "Snapdragon 865+", listOf(60, 120, 144), listOf(8, 12, 16), 392, 360, 530, "256K–1M (ZUI)", "240 Hz touch.", touchHz = 240),
        dpEntry("len_tab_p12", "Lenovo", "Tab P12", FormFactor.TABLET, "Dimensity 7050", listOf(60), listOf(8), 720, 620, 840, "256K–1M (ZUI)", "Verify exact smallestWidth dp.", aliases = listOf("tb370fu")),
        dpEntry("len_tab_p11_p", "Lenovo", "Tab P11 Plus", FormFactor.TABLET, "Helio G90T", listOf(60), listOf(4, 6), 680, 590, 790, "256K (ZUI)", "Keep 1M buffer."),
        dpEntry("len_tab_m11", "Lenovo", "Tab M11", FormFactor.TABLET, "Helio G88", listOf(60, 90), listOf(4, 8), 660, 580, 770, "256K (ZUI)", "4 GB tier: keep buffer 256K–1M.", aliases = listOf("tb330fu")),
        dpEntry("len_tab_m10p", "Lenovo", "Tab M10 Plus Gen 3", FormFactor.TABLET, "Snapdragon 680", listOf(60), listOf(4, 6), 640, 550, 750, "256K (ZUI)", "Keep buffer low on 4 GB RAM."),
        dpEntry("len_tab_m9", "Lenovo", "Tab M9", FormFactor.TABLET, "Helio G80", listOf(60), listOf(3, 4), 560, 500, 660, "256K (ZUI)", "Keep 256K buffer."),
    )
}
