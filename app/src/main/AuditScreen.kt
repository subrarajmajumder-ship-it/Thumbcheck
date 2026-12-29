package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.CropFree
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChecklistItem
import com.example.model.ImageMetrics
import com.example.model.MetricSeverity
import com.example.model.SlotId
import com.example.model.ThumbCheckUiState
import com.example.ui.components.ThumbnailAsyncImage
import com.example.ui.components.ThumbnailOverlayBox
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
import com.example.ui.theme.YtLightBg

@Composable
fun AuditScreen(
    state: ThumbCheckUiState,
    onToggleChecklist: (String) -> Unit,
    onResetChecklist: () -> Unit,
    onToggleSafeZone: () -> Unit,
    onPickThumbnail: (SlotId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeSlot = state.activeSlot

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Readiness Score Hero Card
        item {
            ReadinessHeroCard(
                score = state.readinessScore,
                checkedCount = state.checkedCount,
                totalChecks = state.checklist.size,
                activeSlotLabel = activeSlot.id.label,
                hasImage = activeSlot.hasImage,
                metrics = activeSlot.metrics,
            )
        }

        // Interactive Pre-Upload Checklist
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pre-Upload Checklist",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                            Text(
                                text = "${state.checkedCount} of ${state.checklist.size} verified",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        if (state.checkedCount > 0) {
                            TextButton(
                                onClick = onResetChecklist,
                                modifier = Modifier.testTag("reset_checklist_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Reset", color = TextSecondary)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    state.checklist.forEachIndexed { idx, item ->
                        ChecklistRow(
                            item = item,
                            onToggle = { onToggleChecklist(item.id) },
                        )
                        if (idx < state.checklist.lastIndex) {
                            HorizontalDivider(
                                color = StudioBorder.copy(alpha = 0.6f),
                                modifier = Modifier.padding(vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }

        // Dark vs Light Contrast & Squint Test Card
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Contrast,
                                contentDescription = null,
                                tint = StudioCoral,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Contrast & Squint Test",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (state.showSafeZoneOverlay) StudioCoralSoft else StudioSurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (state.showSafeZoneOverlay) StudioCoral else StudioBorder,
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onToggleSafeZone)
                                .testTag("audit_toggle_safe_zone"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CropFree,
                                    contentDescription = "Toggle safe zone",
                                    tint = if (state.showSafeZoneOverlay) StudioCoral else TextSecondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Safe Zone",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontSize = 11.sp,
                                    color = if (state.showSafeZoneOverlay) StudioCoral else TextSecondary,
                                )
                            }
                        }
                    }

                    if (activeSlot.hasImage && activeSlot.source != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            // Dark background box
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(YtDarkBg)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ThumbnailOverlayBox(
                                    duration = state.durationLabel,
                                    showSafeZone = state.showSafeZoneOverlay,
                                    compactBadge = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp)),
                                ) {
                                    ThumbnailAsyncImage(
                                        source = activeSlot.source,
                                        contentDescription = "Dark feed contrast test",
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Text(
                                    text = "DARK #0F0F0F",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    color = TextSecondary,
                                )
                            }

                            // Light background box
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(YtLightBg)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ThumbnailOverlayBox(
                                    duration = state.durationLabel,
                                    showSafeZone = state.showSafeZoneOverlay,
                                    compactBadge = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp)),
                                ) {
                                    ThumbnailAsyncImage(
                                        source = activeSlot.source,
                                        contentDescription = "Light feed contrast test",
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Text(
                                    text = "LIGHT #FFFFFF",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    color = Color(0xFF555555),
                                )
                            }
                        }

                        // Real on-device image contrast & corner busyness readout
                        activeSlot.metrics?.let { m ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MiniMetricChip(
                                    label = "Luminance",
                                    value = "${(m.averageLuminance * 100).toInt()}%",
                                    severity = if (m.averageLuminance in 0.15f..0.85f) MetricSeverity.PASS else MetricSeverity.WARN,
                                    modifier = Modifier.weight(1f),
                                )
                                MiniMetricChip(
                                    label = "Contrast",
                                    value = when {
                                        m.contrastSpread >= 0.45f -> "Strong"
                                        m.contrastSpread >= 0.28f -> "Fair"
                                        else -> "Flat"
                                    },
                                    severity = when {
                                        m.contrastSpread >= 0.45f -> MetricSeverity.PASS
                                        m.contrastSpread >= 0.28f -> MetricSeverity.WARN
                                        else -> MetricSeverity.FAIL
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                MiniMetricChip(
                                    label = "BR Corner",
                                    value = if (m.cornerBusyness > 0.55f) "Busy" else "Clear",
                                    severity = if (m.cornerBusyness > 0.55f) MetricSeverity.WARN else MetricSeverity.PASS,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    } else {
                        EmptyAuditPrompt(
                            onPick = { onPickThumbnail(state.activeSlotId) },
                        )
                    }
                }
            }
        }

        // Per-Slot Resolution & Aspect Ratio Check
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Resolution & Aspect Ratio",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                state.slots.forEach { slot ->
                    SlotDiagnosticsCard(
                        slotId = slot.id,
                        hasImage = slot.hasImage,
                        metrics = slot.metrics,
                        onPick = { onPickThumbnail(slot.id) },
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ReadinessHeroCard(
    score: Int,
    checkedCount: Int,
    totalChecks: Int,
    activeSlotLabel: String,
    hasImage: Boolean,
    metrics: ImageMetrics?,
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (score / 100f) * 360f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 200f),
        label = "readiness_sweep",
    )
    val ringColor = when {
        score >= 80 -> StudioMint
        score >= 50 -> StudioAmber
        else -> StudioCoral
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(
                modifier = Modifier.size(86.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = StudioSurfaceElevated,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke,
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        style = stroke,
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TextPrimary,
                    )
                    Text(
                        text = "READY",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.sp,
                        color = TextSecondary,
                        letterSpacing = 0.6.sp,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = when {
                        !hasImage -> "Upload a thumbnail"
                        score >= 85 -> "Ready to publish!"
                        score >= 55 -> "Looking good"
                        else -> "Needs review"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "Variant $activeSlotLabel • $checkedCount/$totalChecks checklist items passed",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                metrics?.let {
                    Text(
                        text = "${it.resolutionLabel} • ${it.ratioLabel} • ${it.formattedFileSize}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = ringColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChecklistRow(
    item: ChecklistItem,
    onToggle: () -> Unit,
) {
    val bgTint by animateColorAsState(
        targetValue = if (item.isChecked) StudioMintSoft.copy(alpha = 0.45f) else Color.Transparent,
        label = "check_bg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bgTint)
            .clickable(onClick = onToggle)
            .padding(horizontal = 6.dp, vertical = 12.dp)
            .testTag("checklist_item_${item.id}"),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = if (item.isChecked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
            contentDescription = if (item.isChecked) "Checked" else "Unchecked",
            tint = if (item.isChecked) StudioMint else TextSecondary,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(22.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (item.isChecked) StudioMint else TextPrimary,
            )
            Text(
                text = item.detail,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }
}

@Composable
private fun SlotDiagnosticsCard(
    slotId: SlotId,
    hasImage: Boolean,
    metrics: ImageMetrics?,
    onPick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (!hasImage) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onPick)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Variant ${slotId.label} — Empty",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
                Text(
                    text = "Add",
                    style = MaterialTheme.typography.labelLarge,
                    color = StudioCoral,
                )
            }
        } else {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Variant ${slotId.label}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    metrics?.let { m ->
                        val (bg, fg, label) = when (m.overallSeverity) {
                            MetricSeverity.PASS -> Triple(StudioMintSoft, StudioMint, "Optimal")
                            MetricSeverity.WARN -> Triple(StudioAmberSoft, StudioAmber, "Warning")
                            MetricSeverity.FAIL -> Triple(StudioCoralSoft, StudioCoral, "Fix Needed")
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = bg) {
                            Text(
                                text = label,
                                color = fg,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                if (metrics != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DiagnosticRowBadge(
                            icon = Icons.Outlined.HighQuality,
                            label = "Resolution",
                            value = metrics.resolutionLabel,
                            pass = metrics.isHdOrBetter,
                            modifier = Modifier.weight(1f),
                        )
                        DiagnosticRowBadge(
                            icon = Icons.Outlined.AspectRatio,
                            label = "Ratio",
                            value = metrics.ratioLabel,
                            pass = metrics.isSixteenByNine,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Warnings if needed
                    if (!metrics.isSixteenByNine) {
                        WarningBanner("Aspect ratio is ${metrics.ratioLabel} — YouTube requires 16:9 or it will crop edges.")
                    }
                    if (!metrics.isHdOrBetter) {
                        WarningBanner("Image is under 1280×720 (${metrics.resolutionLabel}). Export at HD+ for crisp rendering.")
                    }
                    if (metrics.isFileOver2Mb) {
                        WarningBanner("File size (${metrics.formattedFileSize}) exceeds YouTube's 2 MB upload limit.")
                    }
                } else {
                    Text(
                        text = "Reading image metadata…",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosticRowBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    pass: Boolean,
    modifier: Modifier = Modifier,
) {
    val fg = if (pass) StudioMint else StudioAmber
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = StudioObsidian,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp),
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontSize = 10.sp,
                )
                Text(
                    text = value,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = fg,
                )
            }
        }
    }
}

@Composable
private fun MiniMetricChip(
    label: String,
    value: String,
    severity: MetricSeverity,
    modifier: Modifier = Modifier,
) {
    val color = when (severity) {
        MetricSeverity.PASS -> StudioMint
        MetricSeverity.WARN -> StudioAmber
        MetricSeverity.FAIL -> StudioCoral
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = StudioObsidian,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                fontSize = 9.sp,
                color = TextSecondary,
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = color,
            )
        }
    }
}

@Composable
private fun WarningBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = StudioAmberSoft,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = StudioAmber,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = StudioAmber,
            )
        }
    }
}

@Composable
private fun EmptyAuditPrompt(onPick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2.6f)
            .clip(RoundedCornerShape(10.dp))
            .background(StudioObsidian)
            .clickable(onClick = onPick),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.AddPhotoAlternate,
                contentDescription = "Add thumbnail to inspect",
                tint = StudioCoral,
                modifier = Modifier.size(24.dp),
            )
            Text(
                text = "Tap to load a thumbnail for contrast & corner checks",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }
}
