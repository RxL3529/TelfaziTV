package com.telfazi.smarttv.data

import java.util.UUID

/**
 * Parses standard M3U / M3U8 playlists (including IPTV metadata attributes such as
 * group-title, tvg-logo, and tvg-name) into [TvChannel] records.
 */
object M3uParser {
  private val attributeRegex = Regex("""([a-zA-Z0-9_-]+)\s*=\s*"([^"]*)"""")
  private val allowedSchemes = listOf("http://", "https://", "content://", "file://")

  data class ParseResult(
    val channels: List<TvChannel>,
    val skippedCount: Int,
  )

  fun parse(
    rawText: String,
    startingNumber: Int = 1,
    existingUrls: Set<String> = emptySet(),
  ): ParseResult {
    val cleanText = rawText.removePrefix("\uFEFF")
    val lines = cleanText.lineSequence().map { it.trim() }.toList()
    val seenUrls = existingUrls.map { it.lowercase() }.toMutableSet()
    val parsed = mutableListOf<TvChannel>()

    var pendingName: String? = null
    var pendingGroup: String? = null
    var pendingLogo: String? = null
    var skipped = 0
    var nextNumber = startingNumber

    for (line in lines) {
      if (line.isEmpty()) continue

      if (line.startsWith("#EXTINF", ignoreCase = true)) {
        val attrs = parseAttributes(line)
        val displayAfterComma = line.substringAfterLast(',', missingDelimiterValue = "").trim()
        pendingName = displayAfterComma.ifEmpty {
          attrs["tvg-name"]?.trim().orEmpty().ifEmpty { "قناة $nextNumber" }
        }
        pendingGroup = attrs["group-title"]?.trim().orEmpty().ifEmpty { "عام" }
        pendingLogo = attrs["tvg-logo"]?.trim()?.ifEmpty { null }
        continue
      }

      if (line.startsWith("#")) {
        // Ignore #EXTM3U, #EXTVLCOPT, comments, and other directives safely.
        continue
      }

      val isValidScheme = allowedSchemes.any { line.startsWith(it, ignoreCase = true) }
      val normalizedUrl = line.lowercase()
      if (!isValidScheme || normalizedUrl in seenUrls) {
        skipped++
        pendingName = null
        pendingGroup = null
        pendingLogo = null
        continue
      }

      seenUrls += normalizedUrl
      val name = pendingName?.ifBlank { null } ?: inferNameFromUrl(line, nextNumber)
      val group = pendingGroup?.ifBlank { null } ?: "عام"
      val sourceType = detectSourceType(line)
      parsed += TvChannel(
        id = stableId(line),
        number = nextNumber++,
        name = name,
        url = line,
        group = group,
        sourceType = sourceType,
        logoUrl = pendingLogo,
        isFavorite = false,
        isBuiltIn = false,
        description = "مضافة من قائمة M3U",
      )
      pendingName = null
      pendingGroup = null
      pendingLogo = null
    }

    return ParseResult(channels = parsed, skippedCount = skipped)
  }

  fun detectSourceType(url: String): ChannelSourceType {
    val lower = url.lowercase()
    return when {
      lower.startsWith("telfazi://test-card") -> ChannelSourceType.TEST_CARD
      lower.startsWith("content://") || lower.startsWith("file://") -> ChannelSourceType.LOCAL_VIDEO
      lower.contains(".m3u8") || lower.contains("format=hls") -> ChannelSourceType.HLS
      lower.contains(".mpd") || lower.contains("format=dash") -> ChannelSourceType.DASH
      else -> ChannelSourceType.STREAM
    }
  }

  fun isValidUserUrl(url: String): Boolean {
    val trimmed = url.trim()
    return allowedSchemes.any { trimmed.startsWith(it, ignoreCase = true) } &&
      trimmed.length > 8 &&
      !trimmed.contains(' ')
  }

  private fun parseAttributes(extInfLine: String): Map<String, String> {
    val header = extInfLine.substringBeforeLast(',', missingDelimiterValue = extInfLine)
    val result = mutableMapOf<String, String>()
    for (match in attributeRegex.findAll(header)) {
      result[match.groupValues[1].lowercase()] = match.groupValues[2]
    }
    return result
  }

  private fun inferNameFromUrl(url: String, fallbackNumber: Int): String {
    val pathSegment = url.substringBefore('?').substringAfterLast('/').substringBeforeLast('.')
    return pathSegment
      .replace('_', ' ')
      .replace('-', ' ')
      .trim()
      .ifEmpty { "قناة $fallbackNumber" }
  }

  private fun stableId(url: String): String {
    return UUID.nameUUIDFromBytes(url.toByteArray(Charsets.UTF_8)).toString()
  }
}
