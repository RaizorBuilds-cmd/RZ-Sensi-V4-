package com.example.data

import com.example.data.brands.BrandsGamingOems
import com.example.data.brands.BrandsHuaweiHonorNothingNiche
import com.example.data.brands.BrandsRealmeOnePlus
import com.example.data.brands.BrandsSamsung
import com.example.data.brands.BrandsTranssionAppleGoogleSony
import com.example.data.brands.BrandsVivoIqooOppoMoto
import com.example.data.brands.BrandsXiaomiPoco
import com.example.model.DeviceProfile
import com.example.model.FormFactor
import com.example.model.ScannedDeviceInfo

class DeviceRepository {
    val allDevices: List<DeviceProfile> = (
        BrandsSamsung.entries +
            BrandsXiaomiPoco.entries +
            BrandsRealmeOnePlus.entries +
            BrandsGamingOems.entries +
            BrandsVivoIqooOppoMoto.entries +
            BrandsTranssionAppleGoogleSony.entries +
            BrandsHuaweiHonorNothingNiche.entries
        ).sortedWith(compareBy({ it.brand.lowercase() }, { it.model.lowercase() }))

    val allBrands: List<String> = allDevices.map { it.brand }.distinct().sorted()

    val brandCounts: Map<String, Int> = allDevices.groupingBy { it.brand }.eachCount()

    val integrityIssues: List<String> = DeviceDatabaseIntegrity.validate(allDevices)

    /**
     * High-accuracy scored matcher with strict variant-modifier verification
     * so base models never falsely collide with Pro / Ultra / Plus / Max / Lite entries.
     */
    fun findMatch(scan: ScannedDeviceInfo): DeviceProfile? {
        val modelNorm = normalize(scan.model)
        val deviceNorm = normalize(scan.deviceCode)
        val productNorm = normalize(scan.productCode)
        val brandNorm = normalize(scan.brand)
        val mfrNorm = normalize(scan.manufacturer)
        val scanTokens = tokenize(modelNorm)
        val scanModifiers = scanTokens.intersect(VARIANT_MODIFIERS)

        var bestProfile: DeviceProfile? = null
        var bestScore = 0

        for (profile in allDevices) {
            val score = scoreProfile(
                profile = profile,
                modelNorm = modelNorm,
                deviceNorm = deviceNorm,
                productNorm = productNorm,
                brandNorm = brandNorm,
                mfrNorm = mfrNorm,
                scanTokens = scanTokens,
                scanModifiers = scanModifiers,
                scanFormFactor = scan.inferredFormFactor,
            )
            if (score > bestScore) {
                bestScore = score
                bestProfile = profile
            }
        }

        // Strict confidence threshold: avoid wrong model guesses; fall back to live physics if uncertain.
        return if (bestScore >= MIN_MATCH_SCORE) bestProfile else null
    }

    private fun scoreProfile(
        profile: DeviceProfile,
        modelNorm: String,
        deviceNorm: String,
        productNorm: String,
        brandNorm: String,
        mfrNorm: String,
        scanTokens: Set<String>,
        scanModifiers: Set<String>,
        scanFormFactor: FormFactor,
    ): Int {
        val pBrand = normalize(profile.brand)
        val pModel = normalize(profile.model)
        val pTokens = tokenize(pModel)
        val pModifiers = pTokens.intersect(VARIANT_MODIFIERS)
        val brandMatches = matchesBrand(pBrand, brandNorm, mfrNorm)

        var score = 0

        // 1. Exact alias match (model code / device codename / product code)
        for (rawAlias in profile.aliases) {
            val alias = normalize(rawAlias)
            if (alias.length < 3) continue
            when {
                modelNorm == alias || deviceNorm == alias || (productNorm.isNotEmpty() && productNorm == alias) ->
                    score = maxOf(score, 1000)
                alias.length >= 5 && (containsWord(modelNorm, alias) || containsWord(deviceNorm, alias)) ->
                    score = maxOf(score, if (brandMatches) 860 else 720)
                alias.length >= 6 && (modelNorm.contains(alias) || deviceNorm.contains(alias)) ->
                    score = maxOf(score, if (brandMatches) 780 else 640)
            }
        }

        // 2. Exact normalized model name match
        if (modelNorm.isNotEmpty() && modelNorm == pModel) {
            score = maxOf(score, if (brandMatches) 960 else 760)
        } else if (brandMatches && pModel.isNotEmpty() && containsWord(modelNorm, pModel)) {
            score = maxOf(score, 740 + pModel.length.coerceAtMost(40))
        }

        // 3. Token-overlap match scoped to matching brand (handles "SM-..." or spacing differences)
        if (brandMatches && scanTokens.isNotEmpty() && pTokens.isNotEmpty()) {
            val shared = scanTokens.intersect(pTokens)
            if (shared.isNotEmpty()) {
                val recall = shared.size.toFloat() / pTokens.size.toFloat()
                val precision = shared.size.toFloat() / scanTokens.size.toFloat()
                if (recall >= 0.75f && shared.any { it.any(Char::isDigit) }) {
                    val tokenScore = (320 + (recall * 240f) + (precision * 160f)).toInt()
                    score = maxOf(score, tokenScore)
                }
            }
        }

        if (score == 0) return 0

        // Penalize mismatched variant modifiers (e.g., base model vs Pro / Ultra / Plus / Max / Lite)
        val extraProfileMods = pModifiers - scanModifiers
        val missingProfileMods = scanModifiers - pModifiers
        if (score < 950) {
            score -= extraProfileMods.size * 180
            score -= missingProfileMods.size * 140
        }

        // Reward consistent form factor (e.g., tablets match tablet entries)
        if (profile.formFactor == scanFormFactor ||
            (profile.formFactor == FormFactor.GAMING_PHONE && scanFormFactor == FormFactor.PHONE)
        ) {
            score += 20
        } else if (profile.formFactor == FormFactor.TABLET && scanFormFactor == FormFactor.PHONE) {
            score -= 120
        }

        return score
    }

    private fun matchesBrand(pBrand: String, brandNorm: String, mfrNorm: String): Boolean {
        if (brandNorm.contains(pBrand) || mfrNorm.contains(pBrand)) return true
        return when (pBrand) {
            "xiaomi" -> brandNorm.contains("redmi") || mfrNorm.contains("xiaomi") || brandNorm.contains("mi")
            "poco" -> brandNorm.contains("poco") || (mfrNorm.contains("xiaomi") && brandNorm.contains("poco"))
            "red magic" -> brandNorm.contains("redmagic") || mfrNorm.contains("nubia") || mfrNorm.contains("zte")
            "nubia" -> mfrNorm.contains("zte") || brandNorm.contains("nubia")
            "rog" -> mfrNorm.contains("asus")
            "legion" -> mfrNorm.contains("lenovo")
            "iqoo" -> mfrNorm.contains("vivo") && brandNorm.contains("iqoo")
            "oneplus" -> brandNorm.contains("oneplus") || mfrNorm.contains("oneplus")
            "realme" -> brandNorm.contains("realme") || mfrNorm.contains("realme")
            "black shark" -> mfrNorm.contains("blackshark") || brandNorm.contains("black shark")
            "honor" -> brandNorm.contains("honor") || mfrNorm.contains("honor")
            "infinix", "tecno", "itel" -> mfrNorm.contains("transsion") || brandNorm.contains(pBrand)
            else -> false
        }
    }

    private fun normalize(value: String): String =
        value.lowercase()
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()

    private fun tokenize(normalized: String): Set<String> =
        normalized.split(' ').filter { it.isNotEmpty() }.toSet()

    private fun containsWord(haystack: String, needle: String): Boolean {
        if (needle.isEmpty() || haystack.isEmpty()) return false
        return " $haystack ".contains(" $needle ")
    }

    fun search(
        query: String,
        brand: String? = null,
        formFactor: FormFactor? = null,
    ): List<DeviceProfile> {
        val q = query.trim().lowercase()
        return allDevices.filter { d ->
            val matchesBrand = brand == null || d.brand.equals(brand, ignoreCase = true)
            val matchesForm = formFactor == null || d.formFactor == formFactor
            val matchesQuery = q.isEmpty() ||
                d.brand.lowercase().contains(q) ||
                d.model.lowercase().contains(q) ||
                d.chipset.lowercase().contains(q) ||
                d.formFactor.label.lowercase().contains(q) ||
                d.aliases.any { it.lowercase().contains(q) }
            matchesBrand && matchesForm && matchesQuery
        }
    }

    companion object {
        private const val MIN_MATCH_SCORE = 400
        private val VARIANT_MODIFIERS = setOf(
            "pro", "ultra", "plus", "max", "lite", "mini", "se", "fe",
            "gt", "neo", "turbo", "gaming", "5g", "4g", "air", "fold", "flip",
        )
    }
}
