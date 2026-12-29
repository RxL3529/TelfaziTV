package com.telfazi.smarttv.data

import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PlaylistFetcher {
  private const val MAX_BYTES = 2 * 1024 * 1024 // 2 MB cap for safety
  private const val CONNECT_TIMEOUT_MS = 10_000
  private const val READ_TIMEOUT_MS = 12_000

  suspend fun fetchText(playlistUrl: String): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
      val trimmed = playlistUrl.trim()
      require(trimmed.startsWith("https://", ignoreCase = true) || trimmed.startsWith("http://", ignoreCase = true)) {
        "الرابط يجب أن يبدأ بـ https:// أو http://"
      }

      val connection = (URL(trimmed).openConnection() as HttpURLConnection).apply {
        instanceFollowRedirects = true
        connectTimeout = CONNECT_TIMEOUT_MS
        readTimeout = READ_TIMEOUT_MS
        requestMethod = "GET"
        setRequestProperty("User-Agent", "TelfaziSmartTV/1.0")
      }

      try {
        val code = connection.responseCode
        if (code !in 200..299) {
          error("تعذّر تحميل القائمة (HTTP $code)")
        }

        val buffer = ByteArray(8192)
        val output = ByteArrayOutputStream()
        BufferedInputStream(connection.inputStream).use { input ->
          while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            if (output.size() + read > MAX_BYTES) {
              error("حجم ملف القائمة يتجاوز الحد المسموح (2 ميجابايت)")
            }
            output.write(buffer, 0, read)
          }
        }
        output.toString(Charsets.UTF_8.name())
      } finally {
        connection.disconnect()
      }
    }
  }
}
