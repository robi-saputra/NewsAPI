package robi.saputra.newsapi.app.navigation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationHelperTest {

    @Test
    fun shouldNavigateToTopLevel_skipsCurrentRouteAndAllowsDifferentRoute() {
        assertFalse(shouldNavigateToTopLevel("home", TopLevelDestination.HOME))
        assertTrue(shouldNavigateToTopLevel("home", TopLevelDestination.HISTORY))
        assertTrue(shouldNavigateToTopLevel(null, TopLevelDestination.HOME))
    }
}
