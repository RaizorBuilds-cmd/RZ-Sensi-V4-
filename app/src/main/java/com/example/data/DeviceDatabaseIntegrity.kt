package com.example.data

import com.example.model.DeviceProfile

object DeviceDatabaseIntegrity {

    /**
     * Validates that every catalog entry is strictly a standalone 1-device record
     * with no slash-grouped titles, no duplicate brand prefixes, no duplicate IDs,
     * and valid hardware spec bounds.
     */
    fun validate(devices: List<DeviceProfile>): List<String> {
        val issues = mutableListOf<String>()
        val seenIds = mutableSetOf<String>()
        val seenBrandModels = mutableSetOf<String>()

        devices.forEach { d ->
            val brandTrim = d.brand.trim()
            val modelTrim = d.model.trim()

            if (d.id.isBlank()) {
                issues.add("Blank id for ${d.brand} ${d.model}")
            } else if (!seenIds.add(d.id)) {
                issues.add("Duplicate id '${d.id}' on ${d.displayName}")
            }

            if (brandTrim.isEmpty() || modelTrim.isEmpty()) {
                issues.add("Empty brand or model for id '${d.id}'")
            }

            if (modelTrim.contains('/')) {
                issues.add("Slash-grouped model name '${d.model}' (id=${d.id}, brand=${d.brand})")
            }

            val bLow = brandTrim.lowercase()
            val mLow = modelTrim.lowercase()
            if (mLow == bLow || mLow.startsWith("$bLow ")) {
                issues.add("Duplicate brand prefix in model '${d.model}' for brand '${d.brand}' (id=${d.id})")
            }

            val brandModelKey = "$bLow::$mLow"
            if (!seenBrandModels.add(brandModelKey)) {
                issues.add("Duplicate brand/model '${d.brand} ${d.model}' (id=${d.id})")
            }

            if (d.safeDpiMin > d.safeDpiMax) {
                issues.add("Invalid safe DPI range ${d.safeDpiMin}..${d.safeDpiMax} for ${d.displayName}")
            }

            if (d.refreshRatesHz.isEmpty()) {
                issues.add("Empty refreshRatesHz for ${d.displayName}")
            }

            if (d.ramTiersGb.isEmpty()) {
                issues.add("Empty ramTiersGb for ${d.displayName}")
            }
        }

        return issues
    }
}
