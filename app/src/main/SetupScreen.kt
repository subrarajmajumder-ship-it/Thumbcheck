package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MetricSeverity
import com.example.model.SlotId
import com.example.model.ThumbCheckUiState
import com.example.model.ThumbnailSlot
import com.example.model.TitleLimits
import com.example.ui.components.ChannelAvatarView
import com.example.ui.components.ThumbnailAsyncImage
import com.example.ui.components.buildChannelInitials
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
import com.example.ui.theme.TextTertiary

@Composable
fun SetupScreen(
    state: ThumbCheckUiState,
    onPickThumbnail: (SlotId) -> Unit,
    onRemoveThumbnail: (SlotId) -> Unit,
    onSelectSlot: (SlotId) -> Unit,
    onLoadDemoPack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onChannelNameChange: (String) -> Unit,
    onDurationChange: (String) -> Unit,
    onPickAvatar: () -> Unit,
    onClearAvatar: () -> Unit,
    onJumpToPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Section 1: Thumbnail Slots (A / B / C)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Thumbnails (A/B/C)",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = "${state.uploadedCount} of 3 loaded • Local on-device",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                TextButton(
                    onClick = onLoadDemoPack,
                    modifier = Modifier.testTag("load_demo_pack_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = StudioCoral,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Sample Pack",
                        color = StudioCoral,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.slots.forEach { slot ->
                    ThumbnailUploadCard(
                        slot = slot,
                        isActive = slot.id == state.activeSlotId,
                        isWinner = slot.id == state.winnerSlotId,
                        onSelect = { onSelectSlot(slot.id) },
                        onPick = { onPickThumbnail(slot.id) },
                        onRemove = { onRemoveThumbnail(slot.id) },
                    )
                }
            }
        }

        // Section 2: Video Title & Truncation Counter
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Video Title",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        TitleLengthBadge(length = state.videoTitle.length)
                    }

                    OutlinedTextField(
                        value = state.videoTitle,
                        onValueChange = onTitleChange,
                        placeholder = {
                            Text(
                                text = "Write a clickable video title…",
                                color = TextTertiary,
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StudioCoral,
                            unfocusedBorderColor = StudioBorder,
                            focusedContainerColor = StudioSurfaceElevated,
                            unfocusedContainerColor = StudioSurfaceElevated,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = StudioCoral,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("video_title_input"),
                    )

                    // Visual Mobile vs Desktop Truncation Ruler
                    TruncationRuler(title = state.videoTitle)
                }
            }
        }

        // Section 3: Channel Info & Optional Avatar
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Channel Profile",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )

                    // Avatar Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ChannelAvatarView(
                            avatarUri = state.channelAvatarUri,
                            initials = buildChannelInitials(state.channelName),
                            backgroundColor = StudioCoral,
                            size = 52.dp,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.channelAvatarUri != null) "Custom Avatar Active" else "Channel Avatar (Optional)",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Shown next to titles in feeds",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        OutlinedButton(
                            onClick = onPickAvatar,
                            border = BorderStroke(1.dp, StudioBorder),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("pick_avatar_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PersonOutline,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (state.channelAvatarUri != null) "Change" else "Upload",
                                color = TextPrimary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        if (state.channelAvatarUri != null) {
                            IconButton(
                                onClick = onClearAvatar,
                                modifier = Modifier.testTag("clear_avatar_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove avatar",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = StudioBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = state.channelName,
                            onValueChange = onChannelNameChange,
                            label = { Text("Channel Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = StudioCoral,
                                unfocusedBorderColor = StudioBorder,
                                focusedContainerColor = StudioSurfaceElevated,
                                unfocusedContainerColor = StudioSurfaceElevated,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = StudioCoral,
                                unfocusedLabelColor = TextSecondary,
                            ),
                            modifier = Modifier
                                .weight(1.7f)
                                .testTag("channel_name_input"),
                        )

                        OutlinedTextField(
                            value = state.durationLabel,
                            onValueChange = onDurationChange,
                            label = { Text("Length") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = StudioCoral,
                                unfocusedBorderColor = StudioBorder,
                                focusedContainerColor = StudioSurfaceElevated,
                                unfocusedContainerColor = StudioSurfaceElevated,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = StudioCoral,
                                unfocusedLabelColor = TextSecondary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("duration_input"),
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = onJumpToPreview,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioCoral,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("open_preview_cta"),
            ) {
                Text(
                    text = "Open Live Feed Preview",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ThumbnailUploadCard(
    slot: ThumbnailSlot,
    isActive: Boolean,
    isWinner: Boolean,
    onSelect: () -> Unit,
    onPick: () -> Unit,
    onRemove: () -> Unit,
) {
    val borderColor = when {
        isActive && slot.hasImage -> StudioCoral
        isActive -> StudioCoral.copy(alpha = 0.65f)
        else -> StudioBorder
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = StudioSurface,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = if (slot.hasImage) onSelect else onPick)
            .testTag("slot_card_${slot.id.label.lowercase()}"),
    ) {
        if (!slot.hasImage) {
            val dashColor = if (isActive) StudioCoral.copy(alpha = 0.5f) else StudioBorder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .drawBehind {
                        drawRoundRect(
                            color = dashColor,
                            cornerRadius = CornerRadius(12.dp.toPx()),
                            style = Stroke(
                                width = 1.4.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                            ),
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (isActive) StudioCoralSoft else StudioSurfaceElevated),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = "Add thumbnail ${slot.id.label}",
                            tint = if (isActive) StudioCoral else TextSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Add Thumbnail ${slot.id.label}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Recommended: 1280×720 (16:9)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = StudioSurfaceElevated,
                    ) {
                        Text(
                            text = "Pick",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(126.dp)
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioObsidian),
                ) {
                    slot.source?.let {
                        ThumbnailAsyncImage(
                            source = it,
                            contentDescription = "Thumbnail ${slot.id.label}",
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    // Slot Pill
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (isActive) StudioCoral else Color.Black.copy(alpha = 0.78f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = if (isWinner) "★ ${slot.id.label}" else slot.id.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = slot.label.ifBlank { slot.id.badgeName },
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    val metrics = slot.metrics
                    if (metrics != null) {
                        val (chipBg, chipFg, icon) = when (metrics.overallSeverity) {
                            MetricSeverity.PASS -> Triple(StudioMintSoft, StudioMint, Icons.Rounded.CheckCircle)
                            MetricSeverity.WARN -> Triple(StudioAmberSoft, StudioAmber, Icons.Rounded.WarningAmber)
                            MetricSeverity.FAIL -> Triple(StudioCoralSoft, StudioCoral, Icons.Rounded.ErrorOutline)
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = chipBg,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = chipFg,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "${metrics.resolutionLabel} • ${metrics.ratioLabel}",
                                    color = chipFg,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        Text(
                            text = buildString {
                                append(metrics.formattedFileSize)
                                if (!metrics.isHdOrBetter) append(" • Low res")
                                else if (!metrics.isSixteenByNine) append(" • Crop risk")
                                else append(" • Upload ready")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    } else {
                        Text(
                            text = "Analyzing dimensions…",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    IconButton(
                        onClick = onPick,
                        modifier = Modifier.testTag("replace_slot_${slot.id.label.lowercase()}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapHoriz,
                            contentDescription = "Replace thumbnail ${slot.id.label}",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("remove_slot_${slot.id.label.lowercase()}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove thumbnail ${slot.id.label}",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TitleLengthBadge(length: Int) {
    val (bg, fg) = when {
        length <= TitleLimits.MOBILE_TRUNCATE -> StudioMintSoft to StudioMint
        length <= TitleLimits.DESKTOP_TRUNCATE -> StudioAmberSoft to StudioAmber
        else -> StudioCoralSoft to StudioCoral
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
    ) {
        Text(
            text = "$length / ${TitleLimits.YOUTUBE_MAX}",
            color = fg,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun TruncationRuler(title: String) {
    val length = title.length
    val mobileProgress = (length.toFloat() / TitleLimits.YOUTUBE_MAX.toFloat()).coerceIn(0f, 1f)
    val barColor = when {
        length <= TitleLimits.MOBILE_TRUNCATE -> StudioMint
        length <= TitleLimits.DESKTOP_TRUNCATE -> StudioAmber
        else -> StudioCoral
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Track with Mobile (45%) and Desktop (60%) tick marks
        BoxWithTrack(
            progress = mobileProgress,
            barColor = barColor,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (length > TitleLimits.MOBILE_TRUNCATE) {
                    "Mobile cuts at 45 (-${length - TitleLimits.MOBILE_TRUNCATE})"
                } else {
                    "Fits mobile (${TitleLimits.MOBILE_TRUNCATE} max)"
                },
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = if (length > TitleLimits.MOBILE_TRUNCATE) StudioAmber else StudioMint,
            )
            Text(
                text = if (length > TitleLimits.DESKTOP_TRUNCATE) {
                    "Desktop cuts at 60"
                } else {
                    "Desktop OK (${TitleLimits.DESKTOP_TRUNCATE})"
                },
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = if (length > TitleLimits.DESKTOP_TRUNCATE) StudioCoral else TextSecondary,
            )
        }

        // Visual inline truncation preview
        if (title.isNotBlank()) {
            val annotated = buildAnnotatedString {
                val safeEnd = length.coerceAtMost(TitleLimits.MOBILE_TRUNCATE)
                val desktopEnd = length.coerceAtMost(TitleLimits.DESKTOP_TRUNCATE)

                withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.Medium)) {
                    append(title.substring(0, safeEnd))
                }
                if (length > TitleLimits.MOBILE_TRUNCATE) {
                    withStyle(SpanStyle(color = StudioAmber, background = StudioAmberSoft)) {
                        append(title.substring(safeEnd, desktopEnd))
                    }
                }
                if (length > TitleLimits.DESKTOP_TRUNCATE) {
                    withStyle(SpanStyle(color = StudioCoral, background = StudioCoralSoft)) {
                        append(title.substring(desktopEnd, length))
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = StudioObsidian,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = annotated,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BoxWithTrack(
    progress: Float,
    barColor: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape)
            .background(StudioObsidian)
            .drawBehind {
                // Active progress bar
                drawRoundRect(
                    color = barColor,
                    size = size.copy(width = size.width * progress),
                    cornerRadius = CornerRadius(size.height / 2f),
                )
                // Mobile marker at 45%
                val mX = size.width * (TitleLimits.MOBILE_TRUNCATE / 100f)
                drawLine(
                    color = StudioAmber,
                    start = androidx.compose.ui.geometry.Offset(mX, 0f),
                    end = androidx.compose.ui.geometry.Offset(mX, size.height),
                    strokeWidth = 2.dp.toPx(),
                )
                // Desktop marker at 60%
                val dX = size.width * (TitleLimits.DESKTOP_TRUNCATE / 100f)
                drawLine(
                    color = StudioCoral,
                    start = androidx.compose.ui.geometry.Offset(dX, 0f),
                    end = androidx.compose.ui.geometry.Offset(dX, size.height),
                    strokeWidth = 2.dp.toPx(),
                )
            },
    )
}
