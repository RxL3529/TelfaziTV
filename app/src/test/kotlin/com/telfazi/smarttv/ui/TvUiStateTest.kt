package com.telfazi.smarttv.ui

import com.telfazi.smarttv.data.ChannelSourceType
import com.telfazi.smarttv.data.TvChannel
import org.junit.Assert.assertEquals
import org.junit.Test

class TvUiStateTest {
  private val sampleChannels = listOf(
    TvChannel(id = "1", number = 1, name = "الأولى اختبار", url = "telfazi://test-card", group = "محاكي", sourceType = ChannelSourceType.TEST_CARD, isFavorite = true),
    TvChannel(id = "2", number = 2, name = "أخبار اليوم", url = "https://example.com/news.m3u8", group = "أخبار", sourceType = ChannelSourceType.HLS),
    TvChannel(id = "3", number = 3, name = "رحلة عائلية", url = "content://media/video/3", group = CATEGORY_LOCAL, sourceType = ChannelSourceType.LOCAL_VIDEO, isFavorite = true),
  )

  @Test
  fun filtersByFavoritesCategory() {
    val state = TvUiState(channels = sampleChannels, selectedCategory = CATEGORY_FAVORITES)
    assertEquals(listOf("1", "3"), state.filteredChannels.map { it.id })
  }

  @Test
  fun filtersByDynamicGroupAndSearchQuery() {
    val byGroup = TvUiState(channels = sampleChannels, selectedCategory = "أخبار")
    assertEquals(listOf("2"), byGroup.filteredChannels.map { it.id })

    val byNumber = TvUiState(channels = sampleChannels, searchQuery = "3")
    assertEquals(listOf("3"), byNumber.filteredChannels.map { it.id })

    val byName = TvUiState(channels = sampleChannels, searchQuery = "أخبار")
    assertEquals(listOf("2"), byName.filteredChannels.map { it.id })
  }

  @Test
  fun buildsCategoriesWithAllAndFavoritesFirst() {
    val state = TvUiState(channels = sampleChannels)
    assertEquals(listOf(CATEGORY_ALL, CATEGORY_FAVORITES, "محاكي", "أخبار", CATEGORY_LOCAL), state.categories)
  }
}
