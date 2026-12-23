package robi.saputra.newsapi.app.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TopLevelDestinationTest {

    @Test
    fun destinations_matchExpectedOrderRoutesAndLabels() {
        assertEquals(
            listOf("Home", "History", "Bookmark", "Setting"),
            TopLevelDestination.entries.map { it.label },
        )
        assertEquals(
            listOf("home", "history", "bookmark", "setting"),
            TopLevelDestination.entries.map { it.route },
        )
        assertEquals(TopLevelDestination.BOOKMARK, TopLevelDestination.fromRoute("bookmark"))
        assertNull(TopLevelDestination.fromRoute("unknown"))
        assertNull(TopLevelDestination.fromRoute(null))
    }
}
