/*
 * Nish Client
 * Based on Zalith Launcher 2 (GPL-3.0)
 */

package com.movtery.zalithlauncher.ui.screens.content

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.components.LiquidGlassCard
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage

private val NishAccent = Color(0xFF8B9CFF)
private val NishAccentDark = Color(0xFF3B4A8C)
private val NishChipBg = Color(0x33FFFFFF)

/**
 * Nish Client home — fixed three-column liquid-glass layout.
 */
@Composable
fun NishHomeScreen(
    modifier: Modifier = Modifier,
    onLaunchGame: (Version?) -> Unit,
    onQuickJoinServer: (Version?, String) -> Unit,
    onOpenAccountManager: () -> Unit,
    onOpenVersionsManager: () -> Unit,
    serverAddress: String = "play.example.net",
) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // LEFT: Player + versions + Launch
        Column(
            modifier = Modifier
                .weight(0.28f)
                .fillMaxHeight()
        ) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenAccountManager)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (account != null) {
                        PlayerFace(
                            account = account!!,
                            avatarSize = 40.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFC4B5FD))
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = account?.username ?: "Player",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = account?.let { getAccountTypeName(it) } ?: "Offline account",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            LiquidGlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                if (versions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = onOpenVersionsManager)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.versions_manage_no_versions),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(versions, key = { it.versionName }) { ver ->
                            VersionRow(
                                version = ver,
                                selected = ver == currentVersion,
                                onClick = { VersionsManager.saveVersion(ver) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = { onLaunchGame(currentVersion) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NishAccent)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_play_arrow_filled),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.main_launch_game),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // CENTER: Welcome + ice cube
        LiquidGlassCard(
            modifier = Modifier
                .weight(0.44f)
                .fillMaxHeight(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Welcome back",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = currentVersion?.let { "Last played ${it.versionName}" }
                        ?: "No version selected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )

                Spacer(Modifier.height(28.dp))
                IceCubeIcon(size = 120.dp)
                Spacer(Modifier.height(28.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoChip(text = "Renderer: Holy-GL4ES")
                    InfoChip(text = "75% resolution")
                }
            }
        }

        // RIGHT: Quick launch + Server
        Column(
            modifier = Modifier
                .weight(0.28f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LiquidGlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Text(
                        text = currentVersion?.versionName ?: "—",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Quick launch",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = { onLaunchGame(currentVersion) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(23.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NishAccent)
                    ) {
                        Text("Play", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            LiquidGlassCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Server",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = serverAddress,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = { onQuickJoinServer(currentVersion, serverAddress) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(23.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NishAccentDark)
                    ) {
                        Text("Quick join", fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun VersionRow(
    version: Version,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) NishAccent.copy(alpha = 0.25f) else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VersionIconImage(
            version = version,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = version.versionName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = version.loaderInfo?.name ?: "Vanilla",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
            )
        }
    }
}

@Composable
private fun InfoChip(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(NishChipBg)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

/** Simple ice-cube visual */
@Composable
fun IceCubeIcon(size: androidx.compose.ui.unit.Dp) {
    val ice = Color(0xFF7FDBFF)
    val iceDark = Color(0xFF4AA8C8)
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.72f)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(
                        listOf(ice.copy(alpha = 0.85f), iceDark.copy(alpha = 0.55f))
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = size * 0.08f)
                .size(width = size * 0.55f, height = size * 0.18f)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White.copy(alpha = 0.35f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = size * 0.18f, bottom = size * 0.05f)
                .size(size * 0.12f)
                .clip(CircleShape)
                .background(ice.copy(alpha = 0.7f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = size * 0.32f, bottom = size * 0.02f)
                .size(size * 0.08f)
                .clip(CircleShape)
                .background(ice.copy(alpha = 0.55f))
        )
    }
}

/**
 * Overlay while the game is starting.
 */
@Composable
fun GameRunningOverlay(
    versionName: String = "1.21.4",
    gameInfo: String = "Vanilla 1.21.4",
    renderer: String = "Holy-GL4ES",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .padding(24.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = NishAccent,
                    strokeWidth = 3.dp
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = "The game is running. Waiting for the game screen to appear…",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Game Version: $versionName",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Game Info: $gameInfo",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Renderer: $renderer",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
