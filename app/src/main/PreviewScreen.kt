package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.CropFree
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompetitorVideo
import com.example.model.DefaultCompetitorVideos
import com.example.model.FeedViewMode
import com.example.model.SlotId
import com.example.model.ThumbCheckUiState
import com.example.model.ThumbnailSlot
import com.example.model.TitleLimits
import com.example.ui.components.ChannelAvatarView
import com.example.ui.components.DrawableAsyncImage
import com.example.ui.components.ThumbnailAsyncImage
import com.example.ui.components.ThumbnailOverlayBox
import com.example.ui.components.buildChannelInitials
import com.example.ui.components.formatTitleForWidth
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioAmber
import com.example.ui.theme.StudioAmberSoft
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCoral
import com.example.ui.theme.StudioCoralSoft
import com.example.ui.theme.StudioMint
import com.example.ui.theme.StudioMintSoft
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YtDarkBg
import com.example.ui.theme.YtDarkChipBg
import com.example.ui.theme.YtDarkDivider
import com.example.ui.theme.YtDarkTextPrimary
import com.example.ui.theme.YtDarkTextSecondary
import com.example.ui.theme.YtLightBg
import com.example.ui.theme.YtLightChipBg
import com.example.ui.theme.YtLightDivider
import com.example.ui.theme.YtLightTextPrimary
import com.example.ui.theme.YtLightTextSecondary

private sealed class FeedEntry {
    data object UserVideo : FeedEntry()
    data class Competitor(val video: CompetitorVideo) : FeedEntry()
}

@Composable
fun PreviewScreen(
    state: ThumbCheckUiState,
    onSelectSlot: (SlotId) -> Unit,
    onSetFeedMode: (FeedViewMode) -> Unit,
    onToggleFeedDarkMode: () -> Unit,
    onToggleSafeZone: () -> Unit,
    onShufflePosition: () -> Unit,
    onSetWinnerSlot: (SlotId) -> Unit,
    onPickThumbnail: (SlotId) -> Unit,
    onLoadDemoPack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Control Dock above the YouTube Feed canvas
        PreviewControlDock(
            state = state,
            onSelectSlot = onSelectSlot,
            onSetFeedMode = onSetFeedMode,
            onToggleFeedDarkMode = onToggleFeedDarkMode,
            onToggleSafeZone = onToggleSafeZone,
            onShufflePosition = onShufflePosition,
        )

        // Live Feed Mockup Area
        AnimatedContent(
            targetState = state.feedMode,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "feed_mode_transition",
            modifier = Modifier.weight(1f),
        ) { mode ->
            when (mode) {
                FeedViewMode.MOBILE -> MobileFeedPreview(
                    state = state,
                    onPickThumbnail = onPickThumbnail,
                    onLoadDemoPack = onLoadDemoPack,
                )

                FeedViewMode.DESKTOP -> DesktopGridPreview(
                    state = state,
                    onPickThumbnail = onPickThumbnail,
                    onLoadDemoPack = onLoadDemoPack,
                )

                FeedViewMode.COMPARE -> CompareAbcPreview(
                    state = state,
                    onSelectSlot = onSelectSlot,
                    onSetWinnerSlot = onSetWinnerSlot,
                    onPickThumbnail = onPickThumbnail,
                    onLoadDemoPack = onLoadDemoPack,
                )
            }
        }
    }
}

@Composable
private fun PreviewControlDock(
    state: ThumbCheckUiState,
    onSelectSlot: (SlotId) -> Unit,
    onSetFeedMode: (FeedViewMode) -> Unit,
    onToggleFeedDarkMode: () -> Unit,
    onToggleSafeZone: () -> Unit,
    onShufflePosition: () -> Unit,
) {
    Surface(
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Row 1: Feed Mode Switcher (Mobile | Desktop | Compare)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FeedViewMode.entries.forEach { mode ->
                    val selected = state.feedMode == mode
                    val icon = when (mode) {
                        FeedViewMode.MOBILE -> Icons.Outlined.Smartphone
                        FeedViewMode.DESKTOP -> Icons.Outlined.Computer
                        FeedViewMode.COMPARE -> Icons.Outlined.Compare
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) StudioCoral else StudioSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (selected) StudioCoral else StudioBorder,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable { onSetFeedMode(mode) }
                            .testTag("feed_mode_${mode.name.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else TextSecondary,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else TextSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Row 2: A/B/C Switcher + Dark/Light + Safe Zone + Shuffle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Variant A/B/C pill group
                if (state.feedMode != FeedViewMode.COMPARE) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StudioObsidian,
                        border = BorderStroke(1.dp, StudioBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            state.slots.forEach { slot ->
                                val selected = slot.id == state.activeSlotId
                                val isWinner = slot.id == state.winnerSlotId
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = if (selected) StudioSurfaceElevated else Color.Transparent,
                                    border = if (selected) BorderStroke(1.dp, StudioCoral.copy(alpha = 0.8f)) else null,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onSelectSlot(slot.id) }
                                        .testTag("variant_pill_${slot.id.label.lowercase()}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isWinner -> StudioAmber
                                                        slot.hasImage -> StudioMint
                                                        else -> StudioBorder
                                                    },
                                                ),
                                        )
                                        Text(
                                            text = slot.id.label,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (selected) TextPrimary else TextSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Feed Light / Dark Mode Toggle
                TogglePillChip(
                    label = if (state.isFeedDarkMode) "Dark" else "Light",
                    icon = if (state.isFeedDarkMode) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                    isActive = !state.isFeedDarkMode,
                    activeColor = StudioAmber,
                    onClick = onToggleFeedDarkMode,
                    testTag = "toggle_feed_theme",
                )

                // Safe Zone Overlay Toggle
                TogglePillChip(
                    label = "Safe Zone",
                    icon = Icons.Outlined.CropFree,
                    isActive = state.showSafeZoneOverlay,
                    activeColor = StudioCoral,
                    onClick = onToggleSafeZone,
                    testTag = "toggle_safe_zone",
                )

                // Shuffle Position in Feed
                if (state.feedMode != FeedViewMode.COMPARE) {
                    TogglePillChip(
                        label = "Shuffle",
                        icon = Icons.Outlined.Shuffle,
                        isActive = false,
                        activeColor = StudioMint,
                        onClick = onShufflePosition,
                        testTag = "shuffle_feed_position",
                    )
                }
            }
        }
    }
}

@Composable
private fun TogglePillChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isActive) activeColor.copy(alpha = 0.16f) else StudioSurfaceElevated,
        border = BorderStroke(1.dp, if (isActive) activeColor else StudioBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) activeColor else TextSecondary,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 12.sp,
                color = if (isActive) activeColor else TextSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MobileFeedPreview(
    state: ThumbCheckUiState,
    onPickThumbnail: (SlotId) -> Unit,
    onLoadDemoPack: () -> Unit,
) {
    val bg = if (state.isFeedDarkMode) YtDarkBg else YtLightBg
    val textPrimary = if (state.isFeedDarkMode) YtDarkTextPrimary else YtLightTextPrimary
    val textSecondary = if (state.isFeedDarkMode) YtDarkTextSecondary else YtLightTextSecondary
    val chipBg = if (state.isFeedDarkMode) YtDarkChipBg else YtLightChipBg
    val divider = if (state.isFeedDarkMode) YtDarkDivider else YtLightDivider

    val entries = remember(state.userCardIndexInGrid) {
        buildFeedOrder(state.userCardIndexInGrid)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg),
    ) {
        // Authentic YouTube mobile top bar mockup
        YouTubeMockHeader(
            isDark = state.isFeedDarkMode,
            textPrimary = textPrimary,
            chipBg = chipBg,
            divider = divider,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            entries.forEach { entry ->
                item(
                    key = when (entry) {
                        FeedEntry.UserVideo -> "user_mobile"
                        is FeedEntry.Competitor -> "comp_${entry.video.id}"
                    },
                ) {
                    when (entry) {
                        FeedEntry.UserVideo -> {
                            UserFeedCard(
                                slot = state.activeSlot,
                                title = formatTitleForWidth(state.videoTitle, TitleLimits.MOBILE_TRUNCATE),
                                rawTitleLength = state.videoTitle.length,
                                channelName = state.channelName.ifBlank { "Your Studio" },
                                duration = state.durationLabel,
                                avatarUri = state.channelAvatarUri,
                                showSafeZone = state.showSafeZoneOverlay,
                                isDark = state.isFeedDarkMode,
                                isDesktopCompact = false,
                                isTruncated = state.videoTitle.length > TitleLimits.MOBILE_TRUNCATE,
                                onPick = { onPickThumbnail(state.activeSlotId) },
                                onLoadDemoPack = onLoadDemoPack,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        is FeedEntry.Competitor -> {
                            CompetitorFeedCard(
                                video = entry.video,
                                isDark = state.isFeedDarkMode,
                                isDesktopCompact = false,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun DesktopGridPreview(
    state: ThumbCheckUiState,
    onPickThumbnail: (SlotId) -> Unit,
    onLoadDemoPack: () -> Unit,
) {
    val bg = if (state.isFeedDarkMode) YtDarkBg else YtLightBg
    val textPrimary = if (state.isFeedDarkMode) YtDarkTextPrimary else YtLightTextPrimary
    val chipBg = if (state.isFeedDarkMode) YtDarkChipBg else YtLightChipBg
    val divider = if (state.isFeedDarkMode) YtDarkDivider else YtLightDivider

    val entries = remember(state.userCardIndexInGrid) {
        buildFeedOrder(state.userCardIndexInGrid)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioObsidian)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        // Browser Window Mock Frame
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = bg,
            border = BorderStroke(1.dp, StudioBorder),
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Mini browser chrome dots + URL pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (state.isFeedDarkMode) Color(0xFF181818) else Color(0xFFEDEDED))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFFF5F57)))
                        Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFFEBC2E)))
                        Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF28C840)))
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (state.isFeedDarkMode) Color(0xFF0E0E0E) else Color.White,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "youtube.com  •  Desktop Home Feed",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = if (state.isFeedDarkMode) YtDarkTextSecondary else YtLightTextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            maxLines = 1,
                        )
                    }
                }

                YouTubeMockHeader(
                    isDark = state.isFeedDarkMode,
                    textPrimary = textPrimary,
                    chipBg = chipBg,
                    divider = divider,
                    isCompactDesktop = true,
                )

                // Adaptive 2-column desktop feed grid
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val rows = entries.chunked(2)
                    items(rows.size) { rowIndex ->
                        val rowItems = rows[rowIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowItems.forEach { entry ->
                                Box(modifier = Modifier.weight(1f)) {
                                    when (entry) {
                                        FeedEntry.UserVideo -> {
                                            UserFeedCard(
                                                slot = state.activeSlot,
                                                title = formatTitleForWidth(state.videoTitle, TitleLimits.DESKTOP_TRUNCATE),
                                                rawTitleLength = state.videoTitle.length,
                                                channelName = state.channelName.ifBlank { "Your Studio" },
                                                duration = state.durationLabel,
                                                avatarUri = state.channelAvatarUri,
                                                showSafeZone = state.showSafeZoneOverlay,
                                                isDark = state.isFeedDarkMode,
                                                isDesktopCompact = true,
                                                isTruncated = state.videoTitle.length > TitleLimits.DESKTOP_TRUNCATE,
                                                onPick = { onPickThumbnail(state.activeSlotId) },
                                                onLoadDemoPack = onLoadDemoPack,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }

                                        is FeedEntry.Competitor -> {
                                            CompetitorFeedCard(
                                                video = entry.video,
                                                isDark = state.isFeedDarkMode,
                                                isDesktopCompact = true,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareAbcPreview(
    state: ThumbCheckUiState,
    onSelectSlot: (SlotId) -> Unit,
    onSetWinnerSlot: (SlotId) -> Unit,
    onPickThumbnail: (SlotId) -> Unit,
    onLoadDemoPack: () -> Unit,
) {
    val bg = if (state.isFeedDarkMode) YtDarkBg else YtLightBg
    val textPrimary = if (state.isFeedDarkMode) YtDarkTextPrimary else YtLightTextPrimary
    val textSecondary = if (state.isFeedDarkMode) YtDarkTextSecondary else YtLightTextSecondary

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(bg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "A / B / C Side-by-Side",
                        style = MaterialTheme.typography.titleLarge,
                        color = textPrimary,
                    )
                    Text(
                        text = "Tap the star to pick your winning variant",
                        style = MaterialTheme.typography.bodySmall,
                        color = textSecondary,
                    )
                }
                if (state.uploadedCount == 0) {
                    OutlinedButton(
                        onClick = onLoadDemoPack,
                        border = BorderStroke(1.dp, StudioCoral),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text("Load Demo", color = StudioCoral, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Side-by-side mini grid of all 3 variants
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.slots.forEach { slot ->
                    val isWinner = slot.id == state.winnerSlotId
                    val isSelected = slot.id == state.activeSlotId
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = if (isWinner || isSelected) 1.5.dp else 1.dp,
                                color = when {
                                    isWinner -> StudioAmber
                                    isSelected -> StudioCoral
                                    state.isFeedDarkMode -> YtDarkDivider
                                    else -> YtLightDivider
                                },
                                shape = RoundedCornerShape(10.dp),
                            )
                            .clickable {
                                if (slot.hasImage) onSelectSlot(slot.id) else onPickThumbnail(slot.id)
                            }
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (slot.hasImage && slot.source != null) {
                            ThumbnailOverlayBox(
                                duration = state.durationLabel,
                                showSafeZone = state.showSafeZoneOverlay,
                                compactBadge = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp)),
                            ) {
                                ThumbnailAsyncImage(
                                    source = slot.source,
                                    contentDescription = "Variant ${slot.id.label}",
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (state.isFeedDarkMode) YtDarkChipBg else YtLightChipBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = "Add ${slot.id.label}",
                                    tint = textSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = slot.id.label,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isWinner) StudioAmber else textPrimary,
                            )
                            if (isWinner) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Winner",
                                    tint = StudioAmber,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Detailed Stacked Comparison Cards (larger view + winner toggle)
        state.slots.forEach { slot ->
            item(key = "compare_card_${slot.id.label}") {
                val isWinner = slot.id == state.winnerSlotId
                val cardBg = if (state.isFeedDarkMode) Color(0xFF171717) else Color(0xFFF6F6F6)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = cardBg,
                    border = BorderStroke(
                        if (isWinner) 1.5.dp else 1.dp,
                        if (isWinner) StudioAmber else if (state.isFeedDarkMode) YtDarkDivider else YtLightDivider,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isWinner) StudioAmber else StudioCoral)
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = if (isWinner) "WINNER ${slot.id.label}" else "VARIANT ${slot.id.label}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = if (isWinner) StudioObsidian else Color.White,
                                    )
                                }
                                slot.metrics?.let { m ->
                                    Text(
                                        text = "${m.resolutionLabel} • ${m.ratioLabel}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = textSecondary,
                                    )
                                }
                            }

                            if (slot.hasImage) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isWinner) StudioAmberSoft else Color.Transparent,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isWinner) StudioAmber else if (state.isFeedDarkMode) YtDarkDivider else YtLightDivider,
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onSetWinnerSlot(slot.id) }
                                        .testTag("pick_winner_${slot.id.label.lowercase()}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isWinner) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                                            contentDescription = "Mark winner",
                                            tint = if (isWinner) StudioAmber else textSecondary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = if (isWinner) "Winner" else "Pick",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontSize = 11.sp,
                                            color = if (isWinner) StudioAmber else textPrimary,
                                        )
                                    }
                                }
                            }
                        }

                        if (slot.hasImage && slot.source != null) {
                            ThumbnailOverlayBox(
                                duration = state.durationLabel,
                                showSafeZone = state.showSafeZoneOverlay,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp)),
                            ) {
                                ThumbnailAsyncImage(
                                    source = slot.source,
                                    contentDescription = "Compare thumbnail ${slot.id.label}",
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ChannelAvatarView(
                                    avatarUri = state.channelAvatarUri,
                                    initials = buildChannelInitials(state.channelName),
                                    backgroundColor = StudioCoral,
                                    size = 32.dp,
                                )
                                Column {
                                    Text(
                                        text = formatTitleForWidth(state.videoTitle, TitleLimits.MOBILE_TRUNCATE),
                                        color = textPrimary,
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        lineHeight = 17.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${state.channelName.ifBlank { "Your Studio" }} • 142K views • 2 hours ago",
                                        color = textSecondary,
                                        fontFamily = InterFontFamily,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onPickThumbnail(slot.id) },
                                border = BorderStroke(1.dp, if (state.isFeedDarkMode) YtDarkDivider else YtLightDivider),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = textSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Upload Variant ${slot.id.label}",
                                    color = textPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YouTubeMockHeader(
    isDark: Boolean,
    textPrimary: Color,
    chipBg: Color,
    divider: Color,
    isCompactDesktop: Boolean = false,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (isCompactDesktop) 6.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 24.dp, height = 17.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFF0000)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                }
                Text(
                    text = "FeedView",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompactDesktop) 13.sp else 15.sp,
                    color = textPrimary,
                    letterSpacing = (-0.4).sp,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = textPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(StudioCoral),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Y", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Category pills
        val chips = listOf("All", "Filmmaking", "Tech", "Travel", "Cooking", "Recently uploaded")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            chips.forEachIndexed { idx, chip ->
                val active = idx == 0
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (active) textPrimary else chipBg)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = chip,
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (active) (if (isDark) YtDarkBg else YtLightBg) else textPrimary,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(divider),
        )
    }
}

@Composable
private fun UserFeedCard(
    slot: ThumbnailSlot,
    title: String,
    rawTitleLength: Int,
    channelName: String,
    duration: String,
    avatarUri: android.net.Uri?,
    showSafeZone: Boolean,
    isDark: Boolean,
    isDesktopCompact: Boolean,
    isTruncated: Boolean,
    onPick: () -> Unit,
    onLoadDemoPack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textPrimary = if (isDark) YtDarkTextPrimary else YtLightTextPrimary
    val textSecondary = if (isDark) YtDarkTextSecondary else YtLightTextSecondary
    val cornerRadius = if (isDesktopCompact) 8.dp else 0.dp

    Column(modifier = modifier) {
        if (slot.hasImage && slot.source != null) {
            ThumbnailOverlayBox(
                duration = duration,
                showSafeZone = showSafeZone,
                compactBadge = isDesktopCompact,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(cornerRadius))
                    .clickable(onClick = onPick),
            ) {
                ThumbnailAsyncImage(
                    source = slot.source,
                    contentDescription = "Your thumbnail ${slot.id.label}",
                    modifier = Modifier.fillMaxSize(),
                )
                // Subtle "YOUR CARD • A" indicator badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(if (isDesktopCompact) 5.dp else 8.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(StudioCoral)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "YOU • ${slot.id.label}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isDesktopCompact) 8.sp else 10.sp,
                        color = Color.White,
                    )
                }
            }
        } else {
            // Dashed drop-zone placeholder inside the real feed!
            val emptyBg = if (isDark) Color(0xFF171920) else Color(0xFFF3F4F8)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .padding(horizontal = if (isDesktopCompact) 0.dp else 12.dp, vertical = if (isDesktopCompact) 0.dp else 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(emptyBg)
                    .drawBehind {
                        drawRoundRect(
                            color = StudioCoral.copy(alpha = 0.7f),
                            cornerRadius = CornerRadius(10.dp.toPx()),
                            style = Stroke(
                                width = 1.6.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                            ),
                        )
                    }
                    .clickable(onClick = onPick),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isDesktopCompact) 4.dp else 8.dp),
                    modifier = Modifier.padding(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isDesktopCompact) 30.dp else 44.dp)
                            .clip(CircleShape)
                            .background(StudioCoralSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = "Upload thumbnail ${slot.id.label}",
                            tint = StudioCoral,
                            modifier = Modifier.size(if (isDesktopCompact) 16.dp else 22.dp),
                        )
                    }
                    Text(
                        text = "Drop Thumbnail ${slot.id.label}",
                        color = textPrimary,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (isDesktopCompact) 11.sp else 14.sp,
                    )
                    if (!isDesktopCompact) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onPick,
                                colors = ButtonDefaults.buttonColors(containerColor = StudioCoral),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("empty_feed_pick_button"),
                            ) {
                                Text("Choose Photo", fontSize = 12.sp, color = Color.White)
                            }
                            OutlinedButton(
                                onClick = onLoadDemoPack,
                                border = BorderStroke(1.dp, StudioCoral.copy(alpha = 0.6f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("empty_feed_demo_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = StudioCoral,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Demo Set", fontSize = 12.sp, color = StudioCoral)
                            }
                        }
                    }
                }
            }
        }

        // Metadata Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isDesktopCompact) 2.dp else 12.dp,
                    vertical = if (isDesktopCompact) 7.dp else 10.dp,
                ),
            horizontalArrangement = Arrangement.spacedBy(if (isDesktopCompact) 8.dp else 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            ChannelAvatarView(
                avatarUri = avatarUri,
                initials = buildChannelInitials(channelName),
                backgroundColor = StudioCoral,
                size = if (isDesktopCompact) 26.dp else 36.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title.ifBlank { "Untitled Video" },
                    color = textPrimary,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (isDesktopCompact) 11.5.sp else 14.5.sp,
                    lineHeight = if (isDesktopCompact) 15.sp else 19.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$channelName • 142K views • 2 hours ago",
                    color = textSecondary,
                    fontFamily = InterFontFamily,
                    fontSize = if (isDesktopCompact) 9.5.sp else 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isTruncated && !isDesktopCompact) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = StudioAmber,
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = "Truncated on mobile ($rawTitleLength chars)",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            color = StudioAmber,
                        )
                    }
                }
            }
            if (!isDesktopCompact) {
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = null,
                    tint = textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun CompetitorFeedCard(
    video: CompetitorVideo,
    isDark: Boolean,
    isDesktopCompact: Boolean,
    modifier: Modifier = Modifier,
) {
    val textPrimary = if (isDark) YtDarkTextPrimary else YtLightTextPrimary
    val textSecondary = if (isDark) YtDarkTextSecondary else YtLightTextSecondary
    val cornerRadius = if (isDesktopCompact) 8.dp else 0.dp

    Column(modifier = modifier) {
        ThumbnailOverlayBox(
            duration = video.duration,
            showSafeZone = false,
            compactBadge = isDesktopCompact,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(cornerRadius)),
        ) {
            DrawableAsyncImage(
                resId = video.thumbnailRes,
                contentDescription = video.title,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isDesktopCompact) 2.dp else 12.dp,
                    vertical = if (isDesktopCompact) 7.dp else 10.dp,
                ),
            horizontalArrangement = Arrangement.spacedBy(if (isDesktopCompact) 8.dp else 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            ChannelAvatarView(
                avatarUri = null,
                initials = video.channelInitials,
                backgroundColor = Color(video.avatarColorHex),
                size = if (isDesktopCompact) 26.dp else 36.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = video.title,
                    color = textPrimary,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (isDesktopCompact) 11.5.sp else 14.5.sp,
                    lineHeight = if (isDesktopCompact) 15.sp else 19.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "${video.channelName} • ${video.viewsAndTime}",
                        color = textSecondary,
                        fontFamily = InterFontFamily,
                        fontSize = if (isDesktopCompact) 9.5.sp else 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (video.isVerified && !isDesktopCompact) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Verified",
                            tint = textSecondary,
                            modifier = Modifier.size(11.dp),
                        )
                    }
                }
            }
            if (!isDesktopCompact) {
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = null,
                    tint = textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

private fun buildFeedOrder(userIndex: Int): List<FeedEntry> {
    val list = DefaultCompetitorVideos.map { FeedEntry.Competitor(it) }.toMutableList<FeedEntry>()
    val safeIndex = userIndex.coerceIn(0, list.size)
    list.add(safeIndex, FeedEntry.UserVideo)
    return list
}
