package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameLauncherRepository
import com.example.model.GameProfileEntry
import com.example.ui.MainUiState
import com.example.ui.components.RzMetallicCard
import com.example.ui.components.rzPressFeedback
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SafeMint
import com.example.ui.theme.SafeMintContainer
import com.example.ui.theme.SteelSurfaceHigh
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Minimal Game Launcher section:
 * Shows only Free Fire & Free Fire MAX Launch cards
 * and the Floating Crosshair ON/OFF switch.
 * No pre-launch checklist and no device details shown.
 */
@Composable
fun GameLauncherScreen(
    state: MainUiState,
    onToggleCrosshairEnabled: (Boolean) -> Unit,
    onLaunchGame: (GameProfileEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val builtInGames = state.gameEntries.filter {
        it.packageName == GameLauncherRepository.PKG_FREE_FIRE ||
            it.packageName == GameLauncherRepository.PKG_FREE_FIRE_MAX
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = "GAME LAUNCHER",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
            )
        }

        // Crosshair ON / OFF Control
        item {
            RzMetallicCard(
                highlightAccent = state.crosshair.enabled,
                pulseKey = state.crosshair.enabled,
                pulseColor = SafeMint,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Surface(
                            color = if (state.crosshair.enabled) SafeMintContainer else SteelSurfaceHigh,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.size(46.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CenterFocusWeak,
                                contentDescription = "Crosshair toggle",
                                tint = if (state.crosshair.enabled) SafeMint else TextSecondary,
                                modifier = Modifier.padding(11.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Floating Crosshair",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                            )
                            Text(
                                text = if (state.crosshair.enabled) "ON" else "OFF",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (state.crosshair.enabled) SafeMint else TextSecondary,
                            )
                        }
                    }
                    val context = LocalContext.current
                    Switch(
                        checked = state.crosshair.enabled,
                        onCheckedChange = { enable ->
                            if (enable && !state.hasOverlayPermission) {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}"),
                                )
                                context.startActivity(intent)
                            } else {
                                onToggleCrosshairEnabled(enable)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianVoid,
                            checkedTrackColor = SafeMint,
                        ),
                        modifier = Modifier.testTag("launcher_crosshair_switch"),
                    )
                }
            }
        }

        // Free Fire & Free Fire MAX Launch cards (no images)
        items(builtInGames, key = { it.packageName }) { game ->
            val launchInteraction = remember { MutableInteractionSource() }
            RzMetallicCard(highlightAccent = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = game.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = { onLaunchGame(game) },
                        interactionSource = launchInteraction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CryoCyan,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .rzPressFeedback(launchInteraction, flashColor = SafeMint, shape = MaterialTheme.shapes.large)
                            .testTag("launch_game_${game.packageName}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Launch", maxLines = 1)
                    }
                }
            }
        }
    }
}
