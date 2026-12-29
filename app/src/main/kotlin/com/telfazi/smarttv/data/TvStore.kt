package com.telfazi.smarttv.data

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object DefaultChannels {
  val initialList: List<TvChannel> = listOf(
    TvChannel(
      id = "builtin-test-card",
      number = 1,
      name = "شاشة اختبار تلفازي",
      url = "telfazi://test-card",
      group = "محاكي",
      sourceType = ChannelSourceType.TEST_CARD,
      isFavorite = true,
      isBuiltIn = true,
      description = "إشارة اختبار كلاسيكية مدمجة تعمل بدون إنترنت",
    ),
    TvChannel(
      id = "builtin-mux-hls",
      number = 2,
      name = "قناة البث التجريبي HD",
      url = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
      group = "تجريبي",
      sourceType = ChannelSourceType.HLS,
      isBuiltIn = true,
      description = "بث HLS تجريبي مفتوح (Big Buck Bunny)",
    ),
    TvChannel(
      id = "builtin-bipbop-hls",
      number = 3,
      name = "بث المعايرة المتقدم",
      url = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
      group = "تجريبي",
      sourceType = ChannelSourceType.HLS,
      isBuiltIn = true,
      description = "بث HLS تجريبي عام متعدد الجودات لاختبار التوافق",
    ),
    TvChannel(
      id = "builtin-sintel-mp4",
      number = 4,
      name = "سينما مفتوحة المصدر",
      url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
      group = "أفلام تجريبية",
      sourceType = ChannelSourceType.STREAM,
      isBuiltIn = true,
      description = "فيلم تجريبي قصير مفتوح المصدر (Sintel)",
    ),
  )
}

class TvStore(private val context: Context) {
  private val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    prettyPrint = false
  }

  private val stateFile: File
    get() = File(context.filesDir, "telfazi_state.json")

  suspend fun load(): PersistedTvState = withContext(Dispatchers.IO) {
    val file = stateFile
    if (!file.exists()) {
      return@withContext PersistedTvState(
        channels = DefaultChannels.initialList,
        activeChannelId = DefaultChannels.initialList.first().id,
      )
    }

    runCatching {
      val content = file.readText(Charsets.UTF_8)
      val decoded = json.decodeFromString<PersistedTvState>(content)
      if (decoded.channels.isEmpty()) {
        decoded.copy(
          channels = DefaultChannels.initialList,
          activeChannelId = DefaultChannels.initialList.first().id,
        )
      } else {
        decoded
      }
    }.getOrElse {
      PersistedTvState(
        channels = DefaultChannels.initialList,
        activeChannelId = DefaultChannels.initialList.first().id,
      )
    }
  }

  suspend fun save(state: PersistedTvState) = withContext(Dispatchers.IO) {
    runCatching {
      val tmp = File(context.filesDir, "telfazi_state.json.tmp")
      tmp.writeText(json.encodeToString(state), Charsets.UTF_8)
      tmp.renameTo(stateFile)
    }
  }
}
