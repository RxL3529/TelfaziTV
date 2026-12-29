package com.telfazi.smarttv.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.telfazi.smarttv.data.AspectMode
import com.telfazi.smarttv.data.ChannelSourceType
import com.telfazi.smarttv.data.DefaultChannels
import com.telfazi.smarttv.data.M3uParser
import com.telfazi.smarttv.data.PersistedTvState
import com.telfazi.smarttv.data.PlaylistFetcher
import com.telfazi.smarttv.data.TvChannel
import com.telfazi.smarttv.data.TvStore
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val CATEGORY_ALL = "الكل"
const val CATEGORY_FAVORITES = "المفضلة"
const val CATEGORY_LOCAL = "فيديو محلي"

data class TvUiState(
  val isLoading: Boolean = true,
  val isImporting: Boolean = false,
  val channels: List<TvChannel> = emptyList(),
  val activeChannelId: String? = null,
  val selectedCategory: String = CATEGORY_ALL,
  val searchQuery: String = "",
  val isPoweredOn: Boolean = true,
  val isMuted: Boolean = false,
  val volume: Float = 0.85f,
  val brightness: Float = 0.85f,
  val aspectMode: AspectMode = AspectMode.FIT,
  val statusMessage: String? = null,
  val errorMessage: String? = null,
  val showAddSheet: Boolean = false,
  val showChannelDrawer: Boolean = false,
  val channelZapToken: Int = 0,
) {
  val activeChannel: TvChannel?
    get() = channels.firstOrNull { it.id == activeChannelId } ?: channels.firstOrNull()

  val categories: List<String>
    get() {
      val dynamicGroups = channels.map { it.group.trim() }.filter { it.isNotEmpty() }.distinct()
      return buildList {
        add(CATEGORY_ALL)
        add(CATEGORY_FAVORITES)
        dynamicGroups.forEach { if (it !in this) add(it) }
      }
    }

  val filteredChannels: List<TvChannel>
    get() {
      val q = searchQuery.trim().lowercase()
      return channels.filter { ch ->
        val matchesCategory = when (selectedCategory) {
          CATEGORY_ALL -> true
          CATEGORY_FAVORITES -> ch.isFavorite
          else -> ch.group.equals(selectedCategory, ignoreCase = true)
        }
        val matchesSearch = q.isEmpty() ||
          ch.name.lowercase().contains(q) ||
          ch.group.lowercase().contains(q) ||
          ch.number.toString() == q
        matchesCategory && matchesSearch
      }
    }
}

class TvViewModel(application: Application) : AndroidViewModel(application) {
  private val store = TvStore(application.applicationContext)
  private val _state = MutableStateFlow(TvUiState())
  val state: StateFlow<TvUiState> = _state

  init {
    viewModelScope.launch {
      val persisted = store.load()
      _state.update {
        it.copy(
          isLoading = false,
          channels = persisted.channels,
          activeChannelId = persisted.activeChannelId ?: persisted.channels.firstOrNull()?.id,
          aspectMode = persisted.aspectMode,
          isMuted = persisted.isMuted,
          volume = persisted.volume.coerceIn(0f, 1f),
          brightness = persisted.brightness.coerceIn(0.15f, 1f),
        )
      }
    }
  }

  fun selectChannel(channelId: String) {
    _state.update { current ->
      if (current.channels.none { it.id == channelId }) return@update current
      current.copy(
        activeChannelId = channelId,
        isPoweredOn = true,
        showChannelDrawer = false,
        channelZapToken = current.channelZapToken + 1,
      )
    }
    persist()
  }

  fun nextChannel() {
    val list = _state.value.channels
    if (list.isEmpty()) return
    val idx = list.indexOfFirst { it.id == _state.value.activeChannel?.id }.takeIf { it >= 0 } ?: 0
    val next = list[(idx + 1) % list.size]
    selectChannel(next.id)
  }

  fun previousChannel() {
    val list = _state.value.channels
    if (list.isEmpty()) return
    val idx = list.indexOfFirst { it.id == _state.value.activeChannel?.id }.takeIf { it >= 0 } ?: 0
    val prev = list[(idx - 1 + list.size) % list.size]
    selectChannel(prev.id)
  }

  fun togglePower() {
    _state.update { it.copy(isPoweredOn = !it.isPoweredOn) }
  }

  fun toggleMute() {
    _state.update { it.copy(isMuted = !it.isMuted) }
    persist()
  }

  fun setVolume(value: Float) {
    val clamped = value.coerceIn(0f, 1f)
    _state.update { it.copy(volume = clamped, isMuted = clamped == 0f) }
    persist()
  }

  fun setBrightness(value: Float) {
    _state.update { it.copy(brightness = value.coerceIn(0.15f, 1f)) }
    persist()
  }

  fun cycleAspectMode() {
    val modes = AspectMode.entries
    _state.update { current ->
      val next = modes[(modes.indexOf(current.aspectMode) + 1) % modes.size]
      current.copy(aspectMode = next, statusMessage = "وضع العرض: ${next.labelAr}")
    }
    persist()
  }

  fun setCategory(category: String) {
    _state.update { it.copy(selectedCategory = category) }
  }

  fun setSearchQuery(query: String) {
    _state.update { it.copy(searchQuery = query) }
  }

  fun toggleFavorite(channelId: String) {
    _state.update { current ->
      current.copy(
        channels = current.channels.map {
          if (it.id == channelId) it.copy(isFavorite = !it.isFavorite) else it
        },
      )
    }
    persist()
  }

  fun deleteChannel(channelId: String) {
    _state.update { current ->
      val remaining = current.channels.filterNot { it.id == channelId && !it.isBuiltIn }
      val renumbered = remaining.mapIndexed { index, ch -> ch.copy(number = index + 1) }
      val nextActive = if (current.activeChannelId == channelId) {
        renumbered.firstOrNull()?.id
      } else {
        current.activeChannelId
      }
      current.copy(
        channels = renumbered,
        activeChannelId = nextActive,
        statusMessage = "تم حذف القناة",
      )
    }
    persist()
  }

  fun openAddSheet() {
    _state.update { it.copy(showAddSheet = true, errorMessage = null) }
  }

  fun closeAddSheet() {
    _state.update { it.copy(showAddSheet = false) }
  }

  fun setChannelDrawerOpen(open: Boolean) {
    _state.update { it.copy(showChannelDrawer = open) }
  }

  fun clearStatusMessage() {
    _state.update { it.copy(statusMessage = null) }
  }

  fun clearErrorMessage() {
    _state.update { it.copy(errorMessage = null) }
  }

  fun addManualChannel(name: String, url: String, group: String): Boolean {
    val cleanName = name.trim()
    val cleanUrl = url.trim()
    val cleanGroup = group.trim().ifEmpty { "عام" }

    if (cleanName.isEmpty()) {
      _state.update { it.copy(errorMessage = "أدخل اسم القناة أولاً") }
      return false
    }
    if (!M3uParser.isValidUserUrl(cleanUrl)) {
      _state.update { it.copy(errorMessage = "الرابط غير صالح. استخدم http:// أو https://") }
      return false
    }

    val current = _state.value.channels
    if (current.any { it.url.equals(cleanUrl, ignoreCase = true) }) {
      _state.update { it.copy(errorMessage = "هذه القناة مضافة بالفعل") }
      return false
    }

    val newChannel = TvChannel(
      id = UUID.randomUUID().toString(),
      number = current.size + 1,
      name = cleanName,
      url = cleanUrl,
      group = cleanGroup,
      sourceType = M3uParser.detectSourceType(cleanUrl),
      isBuiltIn = false,
      description = "قناة مضافة يدوياً",
    )

    _state.update {
      it.copy(
        channels = current + newChannel,
        activeChannelId = newChannel.id,
        isPoweredOn = true,
        showAddSheet = false,
        statusMessage = "تمت إضافة: $cleanName",
        errorMessage = null,
        channelZapToken = it.channelZapToken + 1,
      )
    }
    persist()
    return true
  }

  fun importPlaylistFromText(rawText: String, sourceLabel: String) {
    val current = _state.value.channels
    val existingUrls = current.map { it.url }.toSet()
    val result = M3uParser.parse(
      rawText = rawText,
      startingNumber = current.size + 1,
      existingUrls = existingUrls,
    )

    if (result.channels.isEmpty()) {
      _state.update {
        it.copy(
          isImporting = false,
          errorMessage = "لم يتم العثور على قنوات صالحة جديدة في $sourceLabel",
        )
      }
      return
    }

    _state.update {
      it.copy(
        isImporting = false,
        channels = current + result.channels,
        activeChannelId = result.channels.first().id,
        isPoweredOn = true,
        showAddSheet = false,
        statusMessage = "تم استيراد ${result.channels.size} قناة من $sourceLabel",
        errorMessage = null,
        channelZapToken = it.channelZapToken + 1,
      )
    }
    persist()
  }

  fun importPlaylistFromUrl(url: String) {
    val trimmed = url.trim()
    if (!M3uParser.isValidUserUrl(trimmed)) {
      _state.update { it.copy(errorMessage = "رابط القائمة غير صالح") }
      return
    }

    _state.update { it.copy(isImporting = true, errorMessage = null) }
    viewModelScope.launch {
      val fetched = PlaylistFetcher.fetchText(trimmed)
      fetched
        .onSuccess { text -> importPlaylistFromText(text, "الرابط") }
        .onFailure { err ->
          _state.update {
            it.copy(
              isImporting = false,
              errorMessage = err.message ?: "تعذّر تحميل قائمة M3U من الرابط",
            )
          }
        }
    }
  }

  fun importPlaylistFromUri(uri: Uri) {
    _state.update { it.copy(isImporting = true, errorMessage = null) }
    viewModelScope.launch {
      val result = withContext(Dispatchers.IO) {
        runCatching {
          val resolver = getApplication<Application>().contentResolver
          resolver.openInputStream(uri)?.use { stream ->
            stream.bufferedReader(Charsets.UTF_8).readText()
          } ?: error("تعذّر قراءة الملف المحدد")
        }
      }
      result
        .onSuccess { text -> importPlaylistFromText(text, "ملف M3U") }
        .onFailure { err ->
          _state.update {
            it.copy(
              isImporting = false,
              errorMessage = err.message ?: "تعذّر فتح ملف القائمة",
            )
          }
        }
    }
  }

  fun addLocalVideo(uri: Uri) {
    val context = getApplication<Application>()
    runCatching {
      context.contentResolver.takePersistableUriPermission(
        uri,
        Intent.FLAG_GRANT_READ_URI_PERMISSION,
      )
    }

    val displayName = resolveDisplayName(uri) ?: "فيديو محلي ${_state.value.channels.size + 1}"
    val urlString = uri.toString()
    val current = _state.value.channels
    val existing = current.firstOrNull { it.url == urlString }
    if (existing != null) {
      selectChannel(existing.id)
      _state.update { it.copy(showAddSheet = false, statusMessage = "تشغيل: ${existing.name}") }
      return
    }

    val localChannel = TvChannel(
      id = UUID.randomUUID().toString(),
      number = current.size + 1,
      name = displayName.substringBeforeLast('.'),
      url = urlString,
      group = CATEGORY_LOCAL,
      sourceType = ChannelSourceType.LOCAL_VIDEO,
      isBuiltIn = false,
      description = "ملف فيديو من جهازك",
    )

    _state.update {
      it.copy(
        channels = current + localChannel,
        activeChannelId = localChannel.id,
        selectedCategory = CATEGORY_ALL,
        isPoweredOn = true,
        showAddSheet = false,
        statusMessage = "تم تشغيل الفيديو المحلي: ${localChannel.name}",
        channelZapToken = it.channelZapToken + 1,
      )
    }
    persist()
  }

  fun resetBuiltInChannels() {
    val custom = _state.value.channels.filterNot { it.isBuiltIn }
    val merged = (DefaultChannels.initialList + custom).mapIndexed { index, ch ->
      ch.copy(number = index + 1)
    }
    _state.update {
      it.copy(
        channels = merged,
        activeChannelId = it.activeChannelId ?: merged.firstOrNull()?.id,
        statusMessage = "تمت استعادة القنوات التجريبية",
      )
    }
    persist()
  }

  private fun resolveDisplayName(uri: Uri): String? {
    return runCatching {
      getApplication<Application>().contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null,
      )?.use { cursor ->
        if (cursor.moveToFirst()) {
          val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
          if (idx >= 0) cursor.getString(idx) else null
        } else {
          null
        }
      }
    }.getOrNull()
  }

  private fun persist() {
    val snapshot = _state.value
    viewModelScope.launch {
      store.save(
        PersistedTvState(
          channels = snapshot.channels,
          activeChannelId = snapshot.activeChannelId,
          aspectMode = snapshot.aspectMode,
          isMuted = snapshot.isMuted,
          volume = snapshot.volume,
          brightness = snapshot.brightness,
        ),
      )
    }
  }
}
