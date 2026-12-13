package com.example.ui

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.NumberblockSpec
import com.example.tts.NumberblocksTtsManager
import com.example.ui.theme.NbOneRed

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlaygroundScreen(
    viewModel: PlaygroundViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val ttsManager = remember {
        NumberblocksTtsManager(context) { blockId, isSpeaking ->
            viewModel.onSpeakStateChanged(blockId, isSpeaking)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            ttsManager.shutdown()
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.commands.collect { command ->
            when (command) {
                is PlaygroundCommand.Speak -> {
                    ttsManager.speak(command.text, command.pitch, command.blockId)
                }
                PlaygroundCommand.StopSpeech -> {
                    ttsManager.stop()
                }
                is PlaygroundCommand.SetMute -> {
                    ttsManager.isMuted = command.muted
                }
                is PlaygroundCommand.EvaluateJs -> {
                    webViewRef?.evaluateJavascript(command.script, null)
                }
                PlaygroundCommand.ReloadWebView -> {
                    webViewRef?.reload()
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed Cannon.js + Three.js 3D Playground WebView
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .testTag("cannon_playground_webview"),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(AndroidColor.TRANSPARENT)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    overScrollMode = WebView.OVER_SCROLL_NEVER
                    webViewClient = WebViewClient()
                    addJavascriptInterface(NumberblocksBridge(viewModel), "AndroidBridge")
                    loadUrl("file:///android_asset/playground.html")
                    webViewRef = this
                }
            }
        )

        // Top Floating HUD + Speech Banner
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopHudBar(
                blockCount = uiState.blockCount,
                totalSum = uiState.totalSum,
                isVoiceEnabled = uiState.isVoiceEnabled,
                autoMergeOnBump = uiState.autoMergeOnBump,
                onToggleVoice = viewModel::toggleVoice,
                onToggleAutoMerge = viewModel::toggleAutoMerge,
                onResetCamera = viewModel::resetCamera,
                onClearAll = viewModel::clearAll,
                modifier = Modifier.widthIn(max = 720.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedVisibility(
                visible = uiState.speechBanner != null,
                enter = fadeIn() + scaleIn(
                    initialScale = 0.88f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                ) + slideInVertically { -it / 3 },
                exit = fadeOut() + scaleOut(targetScale = 0.92f) + slideOutVertically { -it / 3 }
            ) {
                uiState.speechBanner?.let { banner ->
                    SpeechToastPill(banner = banner)
                }
            }
        }

        // Loading / Offline State Overlay
        if (!uiState.isEngineReady) {
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .widthIn(max = 360.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.loadError == null) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(36.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.loading_playground),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.offline_error),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(
                            onClick = viewModel::retryLoad,
                            modifier = Modifier.testTag("retry_load_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = stringResource(R.string.retry_button))
                        }
                    }
                }
            }
        }

        // Bottom Numberblocks 1–10 Spawner Dock
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(visible = uiState.isEngineReady && uiState.blockCount <= 4 && uiState.speechBanner == null) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.hint_drag_merge),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            SpawnerDock(
                onSpawn = viewModel::spawnBlock,
                modifier = Modifier.widthIn(max = 760.dp)
            )
        }
    }
}

@Composable
private fun TopHudBar(
    blockCount: Int,
    totalSum: Int,
    isVoiceEnabled: Boolean,
    autoMergeOnBump: Boolean,
    onToggleVoice: () -> Unit,
    onToggleAutoMerge: () -> Unit,
    onResetCamera: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 4.dp,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Title + Live Total Counter
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.total_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                        )
                        Text(
                            text = totalSum.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("total_sum_text")
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.blocks_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = blockCount.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("block_count_text")
                        )
                    }
                }
            }

            // Action Buttons (all >= 48dp touch targets)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (autoMergeOnBump) {
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    border = BorderStroke(
                        1.dp,
                        if (autoMergeOnBump) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            role = Role.Switch,
                            onClick = onToggleAutoMerge
                        )
                        .testTag("auto_merge_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = stringResource(R.string.auto_merge_desc),
                            tint = if (autoMergeOnBump) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (autoMergeOnBump) "Merge" else "Manual",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (autoMergeOnBump) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                IconButton(
                    onClick = onToggleVoice,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("voice_toggle_button"),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = if (isVoiceEnabled) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
                    Icon(
                        imageVector = if (isVoiceEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = stringResource(
                            if (isVoiceEnabled) R.string.voice_on_desc else R.string.voice_off_desc
                        ),
                        tint = if (isVoiceEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                IconButton(
                    onClick = onResetCamera,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("reset_camera_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CenterFocusStrong,
                        contentDescription = stringResource(R.string.reset_camera_desc),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onClearAll,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("clear_all_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = stringResource(R.string.clear_all_desc),
                        tint = NbOneRed
                    )
                }
            }
        }
    }
}

@Composable
private fun SpeechToastPill(banner: SpeechBannerState) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, if (banner.hasRedOutline) NbOneRed else banner.badgeColor),
        shadowElevation = 6.dp,
        modifier = Modifier.testTag("speech_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(banner.badgeColor)
                    .then(
                        if (banner.hasRedOutline) {
                            Modifier.border(2.dp, NbOneRed, CircleShape)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = banner.badgeValue.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = banner.badgeTextColor
                )
            }

            Column {
                if (banner.equation != null) {
                    Text(
                        text = banner.equation,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (banner.hasRedOutline) NbOneRed else banner.badgeColor
                    )
                }
                Text(
                    text = banner.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SpawnerDock(
    onSpawn: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 6.dp,
        shadowElevation = 10.dp
    ) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(NumberblockSpec.ALL, key = { it.value }) { spec ->
                NumberblockSpawnTile(
                    spec = spec,
                    onClick = { onSpawn(spec.value) }
                )
            }
        }
    }
}

@Composable
private fun NumberblockSpawnTile(
    spec: NumberblockSpec,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(
            width = if (spec.hasRedOutline) 2.dp else 1.dp,
            color = if (spec.hasRedOutline) NbOneRed else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .size(width = 62.dp, height = 78.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.spawn_block_desc, spec.value),
                onClick = onClick
            )
            .testTag("spawn_block_${spec.value}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                MiniNumberblockShape(spec = spec)
            }

            Text(
                text = spec.value.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge,
                color = if (spec.hasRedOutline) NbOneRed else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MiniNumberblockShape(spec: NumberblockSpec) {
    val cubeSize = when {
        spec.rows >= 7 -> 5.5.dp
        spec.rows >= 5 -> 7.dp
        spec.rows >= 4 -> 8.5.dp
        spec.rows == 3 -> 10.dp
        else -> 12.dp
    }
    val gap = 1.dp

    Column(
        verticalArrangement = Arrangement.spacedBy(gap),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (rowIdxFromTop in (spec.rows - 1) downTo 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (col in 0 until spec.cols) {
                    val fill = spec.cubeColorAt(col, rowIdxFromTop)
                    Box(
                        modifier = Modifier
                            .size(cubeSize)
                            .clip(RoundedCornerShape(2.dp))
                            .background(fill)
                            .border(
                                width = if (spec.hasRedOutline) 1.dp else 0.5.dp,
                                color = if (spec.hasRedOutline) NbOneRed else Color.Black.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }
            }
        }
    }
}
