package com.example.model

import android.net.Uri
import androidx.annotation.DrawableRes
import com.example.R

enum class SlotId(val label: String, val badgeName: String) {
    A("A", "Variant A"),
    B("B", "Variant B"),
    C("C", "Variant C"),
}

enum class FeedViewMode(val label: String) {
    MOBILE("Mobile"),
    DESKTOP("Desktop"),
    COMPARE("Compare"),
}

enum class AppTab(val label: String) {
    PREVIEW("Preview"),
    SETUP("Setup"),
    AUDIT("Audit"),
}

enum class MetricSeverity {
    PASS,
    WARN,
    FAIL,
}

data class ImageMetrics(
    val widthPx: Int,
    val heightPx: Int,
    val fileSizeBytes: Long?,
    val aspectRatio: Float,
    val isSixteenByNine: Boolean,
    val isHdOrBetter: Boolean,
    val averageLuminance: Float, // 0f..1f
    val contrastSpread: Float,   // 0f..1f RMS contrast estimate
    val cornerBusyness: Float,   // 0f..1f luminance gradient in bottom-right safe zone
) {
    val ratioLabel: String
        get() {
            if (heightPx == 0) return "—"
            val diff169 = kotlin.math.abs(aspectRatio - (16f / 9f))
            if (diff169 <= 0.03f) return "16:9"
            val diff43 = kotlin.math.abs(aspectRatio - (4f / 3f))
            if (diff43 <= 0.03f) return "4:3"
            val diff11 = kotlin.math.abs(aspectRatio - 1f)
            if (diff11 <= 0.03f) return "1:1"
            val diff916 = kotlin.math.abs(aspectRatio - (9f / 16f))
            if (diff916 <= 0.03f) return "9:16"
            return String.format(java.util.Locale.US, "%.2f:1", aspectRatio)
        }

    val resolutionLabel: String
        get() = "${widthPx}×${heightPx}"

    val formattedFileSize: String
        get() {
            val bytes = fileSizeBytes ?: return "Local"
            return when {
                bytes >= 1_048_576L -> String.format(java.util.Locale.US, "%.2f MB", bytes / 1_048_576f)
                bytes >= 1_024L -> String.format(java.util.Locale.US, "%d KB", (bytes / 1_024f).toInt())
                else -> "$bytes B"
            }
        }

    val isFileOver2Mb: Boolean
        get() = (fileSizeBytes ?: 0L) > 2L * 1024L * 1024L

    val overallSeverity: MetricSeverity
        get() = when {
            !isSixteenByNine && !isHdOrBetter -> MetricSeverity.FAIL
            !isSixteenByNine || !isHdOrBetter || isFileOver2Mb -> MetricSeverity.WARN
            else -> MetricSeverity.PASS
        }
}

sealed class ThumbnailSource {
    data class PickedUri(val uri: Uri) : ThumbnailSource()
    data class SampleDrawable(@DrawableRes val resId: Int, val label: String) : ThumbnailSource()
}

data class ThumbnailSlot(
    val id: SlotId,
    val source: ThumbnailSource? = null,
    val label: String = "",
    val metrics: ImageMetrics? = null,
) {
    val hasImage: Boolean get() = source != null
}

data class ChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val isChecked: Boolean = false,
)

data class CompetitorVideo(
    val id: String,
    @DrawableRes val thumbnailRes: Int,
    val title: String,
    val channelName: String,
    val channelInitials: String,
    val avatarColorHex: Long,
    val viewsAndTime: String,
    val duration: String,
    val isVerified: Boolean = false,
)

object TitleLimits {
    const val MOBILE_TRUNCATE = 45
    const val DESKTOP_TRUNCATE = 60
    const val YOUTUBE_MAX = 100
}

val DefaultCompetitorVideos = listOf(
    CompetitorVideo(
        id = "c1",
        thumbnailRes = R.drawable.img_feed_tech,
        title = "My Honest 2026 Minimalist Studio Desk Setup (Every Gear Link)",
        channelName = "FrameCraft Lab",
        channelInitials = "FC",
        avatarColorHex = 0xFF3A7BD5L,
        viewsAndTime = "412K views • 2 days ago",
        duration = "16:24",
        isVerified = true,
    ),
    CompetitorVideo(
        id = "c2",
        thumbnailRes = R.drawable.img_feed_travel,
        title = "I Hiked Above the Clouds Alone at 4AM — Worth Every Step",
        channelName = "Northbound Atlas",
        channelInitials = "NA",
        avatarColorHex = 0xFFE67E22L,
        viewsAndTime = "1.2M views • 1 week ago",
        duration = "21:08",
        isVerified = true,
    ),
    CompetitorVideo(
        id = "c3",
        thumbnailRes = R.drawable.img_feed_cooking,
        title = "Rich 15-Minute Spicy Tonkotsu Ramen (Better Than Takeout)",
        channelName = "Wok & Ember",
        channelInitials = "WE",
        avatarColorHex = 0xFFD63031L,
        viewsAndTime = "286K views • 19 hours ago",
        duration = "11:47",
        isVerified = false,
    ),
    CompetitorVideo(
        id = "c4",
        thumbnailRes = R.drawable.img_feed_studio,
        title = "3-Point Cinema Lighting Under $150 That Actually Looks Pro",
        channelName = "Aperture Daily",
        channelInitials = "AD",
        avatarColorHex = 0xFF8E44ADL,
        viewsAndTime = "94K views • 4 days ago",
        duration = "13:15",
        isVerified = true,
    ),
)

val DefaultChecklist = listOf(
    ChecklistItem(
        id = "clear_subject",
        title = "Clear subject at small size?",
        detail = "Passes the squint test in mobile feeds and sidebar cards.",
    ),
    ChecklistItem(
        id = "word_count",
        title = "Under 3–4 words of text?",
        detail = "Avoids repeating the title and reads in under 1 second.",
    ),
    ChecklistItem(
        id = "contrast",
        title = "Strong contrast on Dark & Light feeds?",
        detail = "Edges and focal point pop against both #0F0F0F and #FFFFFF.",
    ),
    ChecklistItem(
        id = "safe_zone",
        title = "No key text in bottom-right corner?",
        detail = "Clears the YouTube timestamp pill overlay cleanly.",
    ),
)

data class ThumbCheckUiState(
    val activeTab: AppTab = AppTab.PREVIEW,
    val slots: List<ThumbnailSlot> = SlotId.entries.map { ThumbnailSlot(id = it) },
    val activeSlotId: SlotId = SlotId.A,
    val winnerSlotId: SlotId? = null,
    val feedMode: FeedViewMode = FeedViewMode.MOBILE,
    val isFeedDarkMode: Boolean = true,
    val showSafeZoneOverlay: Boolean = false,
    val videoTitle: String = "How I Built a $0 Lighting Setup That Beats a Pro Studio",
    val channelName: String = "Your Studio",
    val durationLabel: String = "12:48",
    val channelAvatarUri: Uri? = null,
    val userCardIndexInGrid: Int = 1,
    val checklist: List<ChecklistItem> = DefaultChecklist,
    val isDemoPackLoaded: Boolean = false,
) {
    val activeSlot: ThumbnailSlot
        get() = slots.firstOrNull { it.id == activeSlotId } ?: slots.first()

    val uploadedCount: Int
        get() = slots.count { it.hasImage }

    val checkedCount: Int
        get() = checklist.count { it.isChecked }

    val readinessScore: Int
        get() {
            val checklistPct = if (checklist.isNotEmpty()) {
                (checkedCount.toFloat() / checklist.size.toFloat()) * 60f
            } else 0f
            val metricsScore = activeSlot.metrics?.let { m ->
                var s = 0f
                if (m.isSixteenByNine) s += 15f
                if (m.isHdOrBetter) s += 15f
                if (!m.isFileOver2Mb) s += 10f
                s
            } ?: if (uploadedCount > 0) 20f else 0f
            return (checklistPct + metricsScore).toInt().coerceIn(0, 100)
        }
}
