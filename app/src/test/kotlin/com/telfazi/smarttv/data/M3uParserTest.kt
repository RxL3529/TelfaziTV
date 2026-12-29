package com.telfazi.smarttv.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class M3uParserTest {
  @Test
  fun parsesArabicM3uWithMetadataAndSkipsInvalidOrDuplicates() {
    val playlist = """
      #EXTM3U
      #EXTINF:-1 tvg-id="news1" tvg-logo="https://example.com/logo.png" group-title="أخبار",الأخبار المباشرة
      #EXTVLCOPT:http-user-agent=CustomAgent
      https://streams.example.com/news/live.m3u8

      #EXTINF:-1 group-title="وثائقي",عالم الطبيعة HD
      https://streams.example.com/nature/playlist.mpd

      #EXTINF:-1 group-title="أخبار",مكررة
      https://streams.example.com/news/live.m3u8

      #EXTINF:-1 group-title="غير صالح",رابط سيئ
      rtsp://unsupported.example.com/stream

      https://streams.example.com/movies/sample_clip.mp4
    """.trimIndent()

    val result = M3uParser.parse("\uFEFF$playlist", startingNumber = 5)

    assertEquals(3, result.channels.size)
    assertEquals(2, result.skippedCount)

    val first = result.channels[0]
    assertEquals(5, first.number)
    assertEquals("الأخبار المباشرة", first.name)
    assertEquals("أخبار", first.group)
    assertEquals("https://example.com/logo.png", first.logoUrl)
    assertEquals(ChannelSourceType.HLS, first.sourceType)

    val second = result.channels[1]
    assertEquals(6, second.number)
    assertEquals("عالم الطبيعة HD", second.name)
    assertEquals("وثائقي", second.group)
    assertEquals(ChannelSourceType.DASH, second.sourceType)

    val third = result.channels[2]
    assertEquals(7, third.number)
    assertEquals("sample clip", third.name)
    assertEquals("عام", third.group)
    assertEquals(ChannelSourceType.STREAM, third.sourceType)
  }

  @Test
  fun rejectsAlreadyExistingUrls() {
    val existing = setOf("https://streams.example.com/existing.m3u8")
    val playlist = """
      #EXTM3U
      #EXTINF:-1,موجودة
      HTTPS://STREAMS.EXAMPLE.COM/EXISTING.M3U8
      #EXTINF:-1,جديدة
      https://streams.example.com/new.m3u8
    """.trimIndent()

    val result = M3uParser.parse(playlist, startingNumber = 1, existingUrls = existing)
    assertEquals(1, result.channels.size)
    assertEquals(1, result.skippedCount)
    assertEquals("جديدة", result.channels.first().name)
  }

  @Test
  fun validatesUserEnteredUrls() {
    assertTrue(M3uParser.isValidUserUrl("https://example.com/live.m3u8"))
    assertTrue(M3uParser.isValidUserUrl("http://192.168.1.5:8080/ch1.m3u8"))
    assertTrue(M3uParser.isValidUserUrl("content://com.android.providers.media/video/1"))
    assertFalse(M3uParser.isValidUserUrl("javascript:alert(1)"))
    assertFalse(M3uParser.isValidUserUrl("ftp://example.com/file.mp4"))
    assertFalse(M3uParser.isValidUserUrl("https://bad url with spaces.m3u8"))
  }

  @Test
  fun detectsSourceTypesCorrectly() {
    assertEquals(ChannelSourceType.TEST_CARD, M3uParser.detectSourceType("telfazi://test-card"))
    assertEquals(ChannelSourceType.LOCAL_VIDEO, M3uParser.detectSourceType("content://media/external/video/42"))
    assertEquals(ChannelSourceType.HLS, M3uParser.detectSourceType("https://cdn.example.com/master.m3u8?token=abc"))
    assertEquals(ChannelSourceType.DASH, M3uParser.detectSourceType("https://cdn.example.com/manifest.mpd"))
    assertEquals(ChannelSourceType.STREAM, M3uParser.detectSourceType("https://cdn.example.com/movie.mp4"))
  }
}
