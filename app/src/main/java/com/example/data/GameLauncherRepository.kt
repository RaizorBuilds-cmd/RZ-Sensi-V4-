package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import com.example.model.CrosshairPreset
import com.example.model.GameProfileEntry

data class DiscoverableApp(
    val packageName: String,
    val label: String,
)

class GameLauncherRepository(private val context: Context) {

    fun defaultBuiltInGames(): List<GameProfileEntry> = listOf(
        GameProfileEntry(
            packageName = PKG_FREE_FIRE,
            displayName = "Free Fire",
            isBuiltIn = true,
            boundPresetName = "Balanced Drag",
            boundCrosshairPreset = CrosshairPreset.CIRCLE_DOT,
        ),
        GameProfileEntry(
            packageName = PKG_FREE_FIRE_MAX,
            displayName = "Free Fire MAX",
            isBuiltIn = true,
            boundPresetName = "Precision MAX",
            boundCrosshairPreset = CrosshairPreset.CROSS,
        ),
    )

    fun isInstalled(packageName: String): Boolean {
        return try {
            context.packageManager.getLaunchIntentForPackage(packageName) != null
        } catch (_: Throwable) {
            false
        }
    }

    fun launchGame(packageName: String): Boolean {
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                true
            } else {
                false
            }
        } catch (_: Throwable) {
            false
        }
    }

    fun openStoreListing(packageName: String) {
        try {
            val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(market)
        } catch (_: Throwable) {
            try {
                val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(web)
            } catch (_: Throwable) {
            }
        }
    }

    fun discoverLaunchableApps(excludePackages: Set<String>): List<DiscoverableApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val matches = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        } catch (_: Throwable) {
            emptyList()
        }

        val myPkg = context.packageName
        return matches.mapNotNull { info ->
            val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == myPkg || pkg in excludePackages) return@mapNotNull null
            val label = info.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
            DiscoverableApp(packageName = pkg, label = label)
        }.distinctBy { it.packageName }
            .sortedWith(
                compareByDescending<DiscoverableApp> { isLikelyShooter(it) }
                    .thenBy { it.label.lowercase() }
            )
    }

    private fun isLikelyShooter(app: DiscoverableApp): Boolean {
        val text = "${app.packageName} ${app.label}".lowercase()
        val keywords = listOf("fire", "pubg", "bgmi", "cod", "duty", "standoff", "blood", "strike", "shooter", "apex", "critical", "valorant", "fortnite", "arena", "sniper")
        return keywords.any { text.contains(it) }
    }

    companion object {
        const val PKG_FREE_FIRE = "com.dts.freefireth"
        const val PKG_FREE_FIRE_MAX = "com.dts.freefiremax"
    }
}
