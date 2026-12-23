package robi.saputra.newsapi.feature.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeUiStateTest {

    @Test
    fun blankSearchQuery_filtersBySelectedTopicCaseInsensitively() {
        val state = HomeSampleData.defaultState().copy(selectedTopic = "World", searchQuery = "")
        assertTrue(state.filteredFeedArticles.isNotEmpty())
        assertTrue(
            state.filteredFeedArticles.all { it.category.equals("World", ignoreCase = true) },
        )
    }

    @Test
    fun searchQuery_searchesAcrossAllTopicsEvenWhenWorldIsSelected() {
        val state = HomeSampleData.defaultState()
            .copy(selectedTopic = "World", searchQuery = "  sPoRtS  ")
        assertTrue(state.filteredFeedArticles.isNotEmpty())
        assertTrue(
            state.filteredFeedArticles.any { it.category.equals("Sports", ignoreCase = true) },
        )
    }

    @Test
    fun whitespaceOnlyQuery_behavesLikeBlankQuery() {
        val base = HomeSampleData.defaultState().copy(selectedTopic = "Business", searchQuery = "")
        val padded = base.copy(searchQuery = "   ")
        assertEquals(base.filteredFeedArticles, padded.filteredFeedArticles)
    }

    @Test
    fun unmatchedSearchQuery_returnsEmptyList() {
        val state = HomeSampleData.defaultState().copy(searchQuery = "zzzz-no-article-match")
        assertTrue(state.filteredFeedArticles.isEmpty())
    }

    @Test
    fun toggleBookmark_addsAndRemovesId() {
        val initial = HomeSampleData.defaultState()
        val added = initial.toggleBookmark("1")
        assertTrue("1" in added.bookmarkedIds)
        val removed = added.toggleBookmark("1")
        assertFalse("1" in removed.bookmarkedIds)
    }
}
