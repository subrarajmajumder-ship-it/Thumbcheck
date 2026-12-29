package com.example.ui.components

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.ThumbnailSource
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SafeZoneFill
import com.example.ui.theme.SafeZoneHatch
import com.example.ui.theme.StudioCoral
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.YtTimestampBg

@Composable
fun ThumbnailAsyncImage(
    source: ThumbnailSource,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    when (source) {
        is ThumbnailSource.PickedUri -> {
            AsyncImage(
                model = source.uri,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier,
            )
        }

        is ThumbnailSource.SampleDrawable -> {
            DrawableAsyncImage(
                resId = source.resId,
                contentDescription = contentDescription,
                modifier = modifier,
            )
        }
    }
}

@Composable
fun DrawableAsyncImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

@Composable
fun ChannelAvatarView(
    avatarUri: Uri?,
    initials: String,
    backgroundColor: Color,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        if (avatarUri != null) {
            AsyncImage(
                model = avatarUri,
                contentDescription = "Channel avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            val fontSize = (size.value * 0.36f).coerceIn(8f, 20f).sp
            Text(
                text = initials.take(2).uppercase(),
                color = Color.White,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
            )
        }
    }
}

/**
 * Overlays the realistic YouTube duration badge and optional translucent
 * hatched Safe Zone guide in the bottom-right corner of a 16:9 thumbnail.
 */
@Composable
fun ThumbnailOverlayBox(
    duration: String,
    showSafeZone: Boolean,
    compactBadge: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    BoxWithConstraints(
        modifier = modifier.aspectRatio(16f / 9f),
    ) {
        val boxWidth = maxWidth
        val boxHeight = maxHeight

        content()

        // Optional Timestamp Safe Zone Overlay (covers bottom-right ~24% x ~26%)
        if (showSafeZone) {
            val zoneWidth = boxWidth * 0.25f
            val zoneHeight = boxHeight * 0.27f
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(width = zoneWidth, height = zoneHeight)
                    .padding(end = if (compactBadge) 2.dp else 4.dp, bottom = if (compactBadge) 2.dp else 4.dp)
                    .clip(RoundedCornerShape(if (compactBadge) 4.dp else 6.dp))
                    .background(SafeZoneFill)
                    .border(
                        width = 1.dp,
                        color = StudioCoral.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(if (compactBadge) 4.dp else 6.dp),
                    ),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 10.dp.toPx()
                    var start = -size.height
                    while (start < size.width + size.height) {
                        drawLine(
                            color = SafeZoneHatch,
                            start = Offset(start, size.height),
                            end = Offset(start + size.height, 0f),
                            strokeWidth = 1.2.dp.toPx(),
                        )
                        start += step
                    }
                    // Dashed guide rule extending softly upward
                    drawLine(
                        color = StudioCoral.copy(alpha = 0.7f),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                    )
                }

                if (!compactBadge) {
                    Text(
                        text = "SAFE ZONE",
                        color = TextPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(StudioCoral.copy(alpha = 0.9f))
                            .padding(horizontal = 3.dp, vertical = 1.dp),
                    )
                }
            }
        }

        // Authentic YouTube duration pill
        if (duration.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = if (compactBadge) 4.dp else 8.dp,
                        bottom = if (compactBadge) 4.dp else 8.dp,
                    )
                    .clip(RoundedCornerShape(if (compactBadge) 3.dp else 5.dp))
                    .background(YtTimestampBg)
                    .padding(
                        horizontal = if (compactBadge) 4.dp else 6.dp,
                        vertical = if (compactBadge) 1.dp else 2.dp,
                    ),
            ) {
                Text(
                    text = duration,
                    color = Color.White,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compactBadge) 8.sp else 11.sp,
                    lineHeight = if (compactBadge) 10.sp else 14.sp,
                )
            }
        }
    }
}

fun buildChannelInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "TC"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

fun formatTitleForWidth(title: String, maxChars: Int): String {
    val clean = title.trim()
    if (clean.length <= maxChars) return clean
    return clean.take(maxChars - 1).trimEnd() + "…"
}
