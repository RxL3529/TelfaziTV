package com.telfazi.smarttv.data

import kotlinx.serialization.Serializable

@Serializable
enum class ChannelSourceType(val labelAr: String) {
  TEST_CARD("شاشة اختبار"),
  HLS("HLS"),
  DASH("DASH"),
  STREAM("بث مباشر"),
  LOCAL_VIDEO("فيديو محلي"),
}

@Serializable
enum class AspectMode(val labelAr: String) {
  FIT("ملاءمة"),
  FILL("تمدد"),
  ZOOM("تكبير"),
}

@Serializable
data class TvChannel(
  val id: String,
  val number: Int,
  val name: String,
  val url: String,
  val group: String = "عام",
  val sourceType: ChannelSourceType = ChannelSourceType.STREAM,
  val logoUrl: String? = null,
  val isFavorite: Boolean = false,
  val isBuiltIn: Boolean = false,
  val description: String = "",
)

@Serializable
data class PersistedTvState(
  val channels: List<TvChannel> = emptyList(),
  val activeChannelId: String? = null,
  val aspectMode: AspectMode = AspectMode.FIT,
  val isMuted: Boolean = false,
  val volume: Float = 0.85f,
  val brightness: Float = 0.8f,
)
