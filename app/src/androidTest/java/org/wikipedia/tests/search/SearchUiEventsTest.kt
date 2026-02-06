package org.wikipedia.tests.search

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.wikipedia.search.SearchActivity
import org.wikipedia.R
import org.wikipedia.WikipediaApp

class SearchUiEventsTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<SearchActivity>()

    @Test
    fun testToolbarAndSearchHint() {
        // Verify SearchSrcText (TextField) is visible and has 'Search Wikipedia' hint
        // The hint text "Search Wikipedia" is present in the search field and potentially in the empty view message.
        // We use the test tag to specifically check the search field.
        composeTestRule.onNodeWithTag("search_src_text").assertIsDisplayed().assertTextContains(composeTestRule.activity.getString(R.string.search_hint), substring = true)
    }

    @Test
    fun testLanguageVisibilityLogic() {
        val app = WikipediaApp.instance
        if (app.languageState.appLanguageCodes.size > 1) {
            // Verify SearchLanguageScrollViewContainer is visible when multiple languages are available.
            val moreLanguagesText = composeTestRule.activity.getString(R.string.more_language_options)
            composeTestRule.onNodeWithText(moreLanguagesText).assertIsDisplayed()
            
            // Verify SearchLanguageScrollViewContainer does not overlap with the toolbar
            val toolbar = composeTestRule.onNodeWithContentDescription("Navigate up")
            val langScroll = composeTestRule.onNodeWithText(moreLanguagesText)
            
            val toolbarBounds = toolbar.getUnclippedBoundsInRoot()
            val langScrollBounds = langScroll.getUnclippedBoundsInRoot()
            
            assert(langScrollBounds.top >= toolbarBounds.bottom) {
                "Language scroll should be below the toolbar"
            }
        } else {
            // Verify SearchLangButton is visible when only one language is available.
            val langCode = app.languageState.appLanguageCode.uppercase()
            composeTestRule.onNodeWithText(langCode).assertIsDisplayed()
        }
    }

    @Test
    fun testSafeAreaInsets() {
        // Verify Safe Area insets: The top of SearchToolbarContainer is not covered by the status bar.
        val toolbar = composeTestRule.onNodeWithContentDescription("Navigate up")
        val bounds = toolbar.getUnclippedBoundsInRoot()
        assert(bounds.top > 0.dp) {
            "Toolbar should have top padding for the status bar. Top bound: ${bounds.top}"
        }
    }

    @Test
    fun testRecentSearchesHeaderLayout() {
        val testQuery = "LayoutTest"
        val searchInput = composeTestRule.onNodeWithTag("search_src_text")
        searchInput.performTextInput(testQuery)
        searchInput.performImeAction()
        
        // Clear text to see recent searches panel
        searchInput.performTextReplacement("")

        // Verify RecentSearchesHeaderContainer has 'Recent searches:' text
        val recentTitle = composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.search_recent_header))
        recentTitle.assertIsDisplayed()
        
        // Verify RecentSearchesDeleteButton is clickable and aligned to the end.
        val deleteButton = composeTestRule.onNodeWithContentDescription(composeTestRule.activity.getString(R.string.menu_clear_all_history))
        deleteButton.assertIsDisplayed().assertHasClickAction()
        
        val titleBounds = recentTitle.getUnclippedBoundsInRoot()
        val deleteBounds = deleteButton.getUnclippedBoundsInRoot()
        
        assert(deleteBounds.left > titleBounds.right) {
            "Delete button should be to the right of the title. Title right: ${titleBounds.right}, Delete left: ${deleteBounds.left}"
        }
    }

    @Test
    fun testNamespacesContainerLocation() {
        val testQuery = "NamespaceTest"
        val searchInput = composeTestRule.onNodeWithTag("search_src_text")
        searchInput.performTextInput(testQuery)
        searchInput.performImeAction()
        
        // Clear query to see recent search list and namespaces
        searchInput.performTextReplacement("")

        val namespacesHeader = composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.search_namespaces))
        namespacesHeader.assertIsDisplayed()
        
        val rootBounds = composeTestRule.onRoot().getUnclippedBoundsInRoot()
        val screenHeight = rootBounds.bottom - rootBounds.top
        val namespacesBounds = namespacesHeader.getUnclippedBoundsInRoot()
        
        // It should be near the bottom (at least in the lower 30% of the screen)
        assert(namespacesBounds.bottom > screenHeight * 0.7f) {
            "Namespaces container should be near the bottom of the screen. Bottom: ${namespacesBounds.bottom}, Screen height: $screenHeight"
        }
    }
}
