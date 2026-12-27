package com.example.data.brands

import com.example.model.DeviceProfile
import com.example.model.FormFactor
import com.example.model.SpecVerification

internal fun dpEntry(
    id: String,
    brand: String,
    model: String,
    formFactor: FormFactor,
    chipset: String,
    hz: List<Int>,
    ram: List<Int>,
    refDpi: Int?,
    safeMin: Int,
    safeMax: Int,
    logBuf: String,
    logNote: String,
    touchHz: Int? = null,
    touchVerified: Boolean = false,
    dpiVerified: Boolean = false,
    dpiNote: String = "Estimated/Verify on device in Developer Options > Minimum width.",
    aliases: List<String> = emptyList(),
): DeviceProfile = DeviceProfile(
    id = id,
    brand = brand,
    model = model,
    aliases = aliases,
    formFactor = formFactor,
    chipset = chipset,
    refreshRatesHz = hz,
    touchSamplingHz = touchHz,
    touchSamplingVerified = touchVerified,
    referenceDpiDp = refDpi,
    safeDpiMin = safeMin,
    safeDpiMax = safeMax,
    dpiNote = dpiNote,
    dpiVerification = if (dpiVerified) SpecVerification.VERIFIED else SpecVerification.ESTIMATED,
    ramTiersGb = ram,
    defaultLogBuffer = logBuf,
    logBufferBehavior = logNote,
)
