package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CrosshairConfig
import com.example.model.CrosshairPreset
import com.example.model.GameProfileEntry
import com.example.model.SavedProfile
import com.example.model.SensitivityValues
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.rzDataStore: DataStore<Preferences> by preferencesDataStore(name = "rz_sensi_v4_prefs")

class PreferencesStore(private val context: Context) {

    private object Keys {
        val CONFIRMED_BASELINES_JSON = stringPreferencesKey("confirmed_baselines_json")
        val SAVED_PROFILES_JSON = stringPreferencesKey("saved_profiles_json")
        val CROSSHAIR_CONFIG_JSON = stringPreferencesKey("crosshair_config_json")
        val GAME_PROFILES_JSON = stringPreferencesKey("game_profiles_json")
    }

    val confirmedBaselines: Flow<Map<String, Int>> = context.rzDataStore.data.map { prefs ->
        decodeBaselineMap(prefs[Keys.CONFIRMED_BASELINES_JSON])
    }

    val savedProfiles: Flow<List<SavedProfile>> = context.rzDataStore.data.map { prefs ->
        decodeProfiles(prefs[Keys.SAVED_PROFILES_JSON])
    }

    val crosshairConfig: Flow<CrosshairConfig> = context.rzDataStore.data.map { prefs ->
        decodeCrosshair(prefs[Keys.CROSSHAIR_CONFIG_JSON])
    }

    val gameProfiles: Flow<List<GameProfileEntry>?> = context.rzDataStore.data.map { prefs ->
        val raw = prefs[Keys.GAME_PROFILES_JSON] ?: return@map null
        decodeGameProfiles(raw)
    }

    suspend fun setConfirmedBaseline(deviceKey: String, dpiDp: Int?) {
        context.rzDataStore.edit { prefs ->
            val current = decodeBaselineMap(prefs[Keys.CONFIRMED_BASELINES_JSON]).toMutableMap()
            if (dpiDp == null || dpiDp <= 0) current.remove(deviceKey) else current[deviceKey] = dpiDp
            val obj = JSONObject()
            current.forEach { (k, v) -> obj.put(k, v) }
            prefs[Keys.CONFIRMED_BASELINES_JSON] = obj.toString()
        }
    }

    suspend fun saveProfile(profile: SavedProfile) {
        context.rzDataStore.edit { prefs ->
            val list = decodeProfiles(prefs[Keys.SAVED_PROFILES_JSON]).toMutableList()
            list.removeAll { it.id == profile.id }
            list.add(0, profile)
            prefs[Keys.SAVED_PROFILES_JSON] = encodeProfiles(list.take(30))
        }
    }

    suspend fun deleteProfile(profileId: String) {
        context.rzDataStore.edit { prefs ->
            val list = decodeProfiles(prefs[Keys.SAVED_PROFILES_JSON]).filterNot { it.id == profileId }
            prefs[Keys.SAVED_PROFILES_JSON] = encodeProfiles(list)
        }
    }

    suspend fun saveCrosshairConfig(config: CrosshairConfig) {
        context.rzDataStore.edit { prefs ->
            val o = JSONObject().apply {
                put("enabled", config.enabled)
                put("hidden", config.hidden)
                put("locked", config.locked)
                put("preset", config.preset.name)
                put("sizeDp", config.sizeDp.toDouble())
                put("strokeWidthDp", config.strokeWidthDp.toDouble())
                put("colorArgb", config.colorArgb)
                put("opacity", config.opacity.toDouble())
                put("offsetXDp", config.offsetXDp.toDouble())
                put("offsetYDp", config.offsetYDp.toDouble())
            }
            prefs[Keys.CROSSHAIR_CONFIG_JSON] = o.toString()
        }
    }

    suspend fun saveGameProfiles(games: List<GameProfileEntry>) {
        context.rzDataStore.edit { prefs ->
            val arr = JSONArray()
            games.forEach { g ->
                val o = JSONObject().apply {
                    put("pkg", g.packageName)
                    put("name", g.displayName)
                    put("builtIn", g.isBuiltIn)
                    if (g.boundPresetId != null) put("presetId", g.boundPresetId)
                    put("presetName", g.boundPresetName)
                    put("dpi", g.boundTargetDpi)
                    put("buf", g.boundBuffer)
                    put("xhair", g.boundCrosshairPreset.name)
                    put("autoXhair", g.autoShowCrosshair)
                    put("landscape", g.landscapeChecked)
                    put("lastPlayed", g.lastPlayedEpochMs)
                    val s = JSONObject().apply {
                        put("g", g.boundSensitivities.general)
                        put("r", g.boundSensitivities.redDot)
                        put("x2", g.boundSensitivities.scope2x)
                        put("x4", g.boundSensitivities.scope4x)
                        put("sn", g.boundSensitivities.sniper)
                        put("fl", g.boundSensitivities.freeLook)
                    }
                    put("sensi", s)
                }
                arr.put(o)
            }
            prefs[Keys.GAME_PROFILES_JSON] = arr.toString()
        }
    }

    private fun decodeCrosshair(raw: String?): CrosshairConfig {
        if (raw.isNullOrBlank()) return CrosshairConfig()
        return try {
            val o = JSONObject(raw)
            val preset = runCatching {
                CrosshairPreset.valueOf(o.optString("preset", CrosshairPreset.CIRCLE_DOT.name))
            }.getOrDefault(CrosshairPreset.CIRCLE_DOT)
            CrosshairConfig(
                enabled = o.optBoolean("enabled", false),
                hidden = o.optBoolean("hidden", false),
                locked = o.optBoolean("locked", false),
                preset = preset,
                sizeDp = o.optDouble("sizeDp", 26.0).toFloat(),
                strokeWidthDp = o.optDouble("strokeWidthDp", 2.2).toFloat(),
                colorArgb = o.optLong("colorArgb", 0xFF63D2FFL),
                opacity = o.optDouble("opacity", 0.90).toFloat(),
                offsetXDp = o.optDouble("offsetXDp", 0.0).toFloat(),
                offsetYDp = o.optDouble("offsetYDp", 0.0).toFloat(),
            )
        } catch (_: Throwable) {
            CrosshairConfig()
        }
    }

    private fun decodeGameProfiles(raw: String): List<GameProfileEntry>? {
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val s = o.optJSONObject("sensi") ?: JSONObject()
                    val xhair = runCatching {
                        CrosshairPreset.valueOf(o.optString("xhair", CrosshairPreset.CIRCLE_DOT.name))
                    }.getOrDefault(CrosshairPreset.CIRCLE_DOT)
                    add(
                        GameProfileEntry(
                            packageName = o.optString("pkg"),
                            displayName = o.optString("name", "Game"),
                            isBuiltIn = o.optBoolean("builtIn", false),
                            boundPresetId = o.optString("presetId").takeIf { it.isNotBlank() },
                            boundPresetName = o.optString("presetName", "Current Calculator"),
                            boundTargetDpi = o.optInt("dpi", 411),
                            boundBuffer = o.optString("buf", "1M"),
                            boundCrosshairPreset = xhair,
                            autoShowCrosshair = o.optBoolean("autoXhair", false),
                            landscapeChecked = o.optBoolean("landscape", true),
                            lastPlayedEpochMs = o.optLong("lastPlayed", 0L),
                        boundSensitivities = SensitivityValues(
                            general = s.optInt("g", 148),
                            redDot = s.optInt("r", 132),
                            scope2x = s.optInt("x2", 116),
                            scope4x = s.optInt("x4", 98),
                            sniper = s.optInt("sn", 72),
                            freeLook = s.optInt("fl", 108),
                        ),
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun decodeBaselineMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = obj.optInt(key, -1)
                if (value > 0) result[key] = value
            }
            result
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    private fun decodeProfiles(raw: String?): List<SavedProfile> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val sensiObj = o.optJSONObject("sensi") ?: JSONObject()
                    add(
                        SavedProfile(
                            id = o.optString("id"),
                            name = o.optString("name", "Preset"),
                            deviceName = o.optString("deviceName", "Unknown"),
                            targetDpiDp = o.optInt("targetDpiDp", 411),
                            referenceDpiDp = if (o.has("referenceDpiDp") && !o.isNull("referenceDpiDp")) {
                                o.optInt("referenceDpiDp")
                            } else null,
                            recommendedBuffer = o.optString("recommendedBuffer", "1M"),
                            sensitivities = SensitivityValues(
                                general = sensiObj.optInt("g", 100),
                                redDot = sensiObj.optInt("r", 92),
                                scope2x = sensiObj.optInt("x2", 84),
                                scope4x = sensiObj.optInt("x4", 74),
                                sniper = sensiObj.optInt("sn", 52),
                                freeLook = sensiObj.optInt("fl", 68),
                            ),
                            modeName = o.optString("modeName", "DPI → Sensi"),
                            savedAtEpochMs = o.optLong("savedAt", 0L),
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun encodeProfiles(profiles: List<SavedProfile>): String {
        val arr = JSONArray()
        profiles.forEach { p ->
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name)
            o.put("deviceName", p.deviceName)
            o.put("targetDpiDp", p.targetDpiDp)
            if (p.referenceDpiDp != null) o.put("referenceDpiDp", p.referenceDpiDp)
            o.put("recommendedBuffer", p.recommendedBuffer)
            o.put("modeName", p.modeName)
            o.put("savedAt", p.savedAtEpochMs)
            val s = JSONObject()
            s.put("g", p.sensitivities.general)
            s.put("r", p.sensitivities.redDot)
            s.put("x2", p.sensitivities.scope2x)
            s.put("x4", p.sensitivities.scope4x)
            s.put("sn", p.sensitivities.sniper)
            s.put("fl", p.sensitivities.freeLook)
            o.put("sensi", s)
            arr.put(o)
        }
        return arr.toString()
    }
}
