package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.model.AppTab
import com.example.model.FeedViewMode
import com.example.model.SlotId
import com.example.model.ThumbCheckUiState
import com.example.model.ThumbnailSource
import com.example.model.TitleLimits
import com.example.util.ImageMetadataAnalyzer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ThumbCheckViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ThumbCheckUiState())
    val uiState: StateFlow<ThumbCheckUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectSlot(slotId: SlotId) {
        _uiState.update { it.copy(activeSlotId = slotId) }
    }

    fun setFeedMode(mode: FeedViewMode) {
        _uiState.update { it.copy(feedMode = mode) }
    }

    fun toggleFeedDarkMode() {
        _uiState.update { it.copy(isFeedDarkMode = !it.isFeedDarkMode) }
    }

    fun setFeedDarkMode(isDark: Boolean) {
        _uiState.update { it.copy(isFeedDarkMode = isDark) }
    }

    fun toggleSafeZoneOverlay() {
        _uiState.update { it.copy(showSafeZoneOverlay = !it.showSafeZoneOverlay) }
    }

    fun setWinnerSlot(slotId: SlotId?) {
        _uiState.update {
            it.copy(winnerSlotId = if (it.winnerSlotId == slotId) null else slotId)
        }
    }

    fun updateVideoTitle(title: String) {
        if (title.length <= TitleLimits.YOUTUBE_MAX) {
            _uiState.update { it.copy(videoTitle = title) }
        }
    }

    fun updateChannelName(name: String) {
        if (name.length <= 50) {
            _uiState.update { it.copy(channelName = name) }
        }
    }

    fun updateDurationLabel(duration: String) {
        if (duration.length <= 8) {
            _uiState.update { it.copy(durationLabel = duration) }
        }
    }

    fun setChannelAvatar(uri: Uri?) {
        _uiState.update { it.copy(channelAvatarUri = uri) }
    }

    fun shuffleUserPosition() {
        _uiState.update {
            val next = (it.userCardIndexInGrid + 1) % 5
            it.copy(userCardIndexInGrid = next)
        }
    }

    fun toggleChecklistItem(itemId: String) {
        _uiState.update { state ->
            state.copy(
                checklist = state.checklist.map { item ->
                    if (item.id == itemId) item.copy(isChecked = !item.isChecked) else item
                },
            )
        }
    }

    fun resetChecklist() {
        _uiState.update { state ->
            state.copy(checklist = state.checklist.map { it.copy(isChecked = false) })
        }
    }

    fun assignPickedImage(slotId: SlotId, uri: Uri) {
        val context = getApplication<Application>()
        _uiState.update { state ->
            state.copy(
                activeSlotId = slotId,
                isDemoPackLoaded = false,
                slots = state.slots.map { slot ->
                    if (slot.id == slotId) {
                        slot.copy(
                            source = ThumbnailSource.PickedUri(uri),
                            label = "Uploaded ${slotId.label}",
                            metrics = null,
                        )
                    } else slot
                },
            )
        }
        viewModelScope.launch {
            val metrics = ImageMetadataAnalyzer.analyzeUri(context, uri)
            _uiState.update { state ->
                state.copy(
                    slots = state.slots.map { slot ->
                        if (slot.id == slotId && slot.source is ThumbnailSource.PickedUri && slot.source.uri == uri) {
                            slot.copy(metrics = metrics)
                        } else slot
                    },
                )
            }
        }
    }

    fun removeSlotImage(slotId: SlotId) {
        _uiState.update { state ->
            val updatedSlots = state.slots.map { slot ->
                if (slot.id == slotId) {
                    slot.copy(source = null, label = "", metrics = null)
                } else slot
            }
            val newWinner = if (state.winnerSlotId == slotId) null else state.winnerSlotId
            state.copy(
                slots = updatedSlots,
                winnerSlotId = newWinner,
                isDemoPackLoaded = updatedSlots.any { it.source is ThumbnailSource.SampleDrawable },
            )
        }
    }

    fun loadDemoPack() {
        val context = getApplication<Application>()
        val samples = listOf(
            Triple(SlotId.A, R.drawable.img_feed_studio, "Studio Rig"),
            Triple(SlotId.B, R.drawable.img_feed_tech, "Desk Key Light"),
            Triple(SlotId.C, R.drawable.img_feed_travel, "Sunrise Wide"),
        )
        _uiState.update { state ->
            state.copy(
                isDemoPackLoaded = true,
                activeSlotId = SlotId.A,
                slots = samples.map { (id, resId, label) ->
                    state.slots.first { it.id == id }.copy(
                        source = ThumbnailSource.SampleDrawable(resId, label),
                        label = label,
                        metrics = null,
                    )
                },
            )
        }
        viewModelScope.launch {
            samples.forEach { (id, resId, _) ->
                val metrics = ImageMetadataAnalyzer.analyzeDrawable(context, resId)
                _uiState.update { state ->
                    state.copy(
                        slots = state.slots.map { slot ->
                            if (slot.id == id && slot.source is ThumbnailSource.SampleDrawable && slot.source.resId == resId) {
                                slot.copy(metrics = metrics)
                            } else slot
                        },
                    )
                }
            }
        }
    }
}
