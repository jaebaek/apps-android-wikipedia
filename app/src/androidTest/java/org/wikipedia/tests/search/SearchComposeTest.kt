package org.wikipedia.tests.search

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.wikipedia.search.SearchActivity
import org.wikipedia.WikipediaApp
import org.wikipedia.R

class SearchComposeTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<SearchActivity>()

    @Test
    fun testLayoutVisibility() {
        // Verify SearchToolbarContainer components
        composeTestRule.onNodeWithContentDescription("Navigate up").assertIsDisplayed()
        
        // Verify SearchSrcText (TextField)
        composeTestRule.onNodeWithTag("search_src_text").assertIsDisplayed()
    }

    @Test
    fun testTypingAndCallbacks() {
        val testQuery = "Kotlin"
        
        // Find search input and type
        composeTestRule.onNodeWithTag("search_src_text").performTextInput(testQuery)
        
        // Verify text is updated (this checks onQueryChange logic indirectly)
        composeTestRule.onNodeWithText(testQuery).assertIsDisplayed()
    }

    @Test
    fun testRecentSearchesHeader() {
        // By default if empty it shows empty view.
        // If empty, verify empty view message (from strings.xml)
        val emptyMessage = composeTestRule.activity.getString(R.string.search_empty_message_multilingual_upgrade)
        composeTestRule.onNodeWithText(emptyMessage, substring = true).assertExists()
    }
    
    @Test
    fun testDeleteRecentSearches() {
        // Type something and submit to create a recent search
        val testQuery = "Android"
        val searchInput = composeTestRule.onNodeWithTag("search_src_text")
        searchInput.performTextInput(testQuery)
        searchInput.performImeAction()
        
        // Clear text to see recent searches panel
        searchInput.performTextReplacement("")
        
        // Verify delete button exists
        val clearHistoryDesc = composeTestRule.activity.getString(R.string.menu_clear_all_history)
        composeTestRule.onNodeWithContentDescription(clearHistoryDesc, substring = true).assertExists()
        
        // Click delete
        composeTestRule.onNodeWithContentDescription(clearHistoryDesc, substring = true).performClick()
    }

    @Test
    fun testRecentSearchItemClick() {
        // Add a recent search first
        val testQuery = "Recent"
        val searchInput = composeTestRule.onNodeWithTag("search_src_text")
        searchInput.performTextInput(testQuery)
        searchInput.performImeAction()
        
        // Clear query to see recent search list
        searchInput.performTextReplacement("")
        
        // Click the item in recent searches (it should show the text of the search)
        composeTestRule.onNodeWithText(testQuery).performClick()
        
        // Verify query updated back to the clicked search term
        composeTestRule.onNodeWithText(testQuery).assertIsDisplayed()
    }

    @Test
    fun testLanguageButtonClick() {
        // Language button is shown when only one language is available
        if (WikipediaApp.instance.languageState.appLanguageCodes.size <= 1) {
            val langCode = WikipediaApp.instance.languageState.appLanguageCode.uppercase()
            composeTestRule.onNodeWithText(langCode).performClick()
        }
    }

    @Test
    fun testSearchSubmit() {
        val testQuery = "Compose"
        val searchInput = composeTestRule.onNodeWithTag("search_src_text")
        searchInput.performTextInput(testQuery)
        searchInput.performImeAction()
        
        // Verification: It should be added to recent searches
        searchInput.performTextReplacement("")
        composeTestRule.onNodeWithText(testQuery).assertIsDisplayed()
    }

    @Test
    fun testNamespaceClick() {
        // Namespaces are usually visible when search query is empty and at least one recent search exists
        val testQuery = "NamespaceTest"
        val searchInput = composeTestRule.onNodeWithTag("search_src_text")
        searchInput.performTextInput(testQuery)
        searchInput.performImeAction()
        searchInput.performTextReplacement("")

        // Find a namespace (e.g. "User:")
        composeTestRule.onNodeWithText("User:", substring = true).performClick()
        // Verify query updated
        composeTestRule.onNodeWithText("User:", substring = true).assertIsDisplayed()
    }

    @Test
    fun testNavigateUp() {
        composeTestRule.onNodeWithContentDescription("Navigate up").performClick()
    }
    
    @Test
    fun testMultiLanguageTabs() {
        // If there are multiple languages, verify tabs and "More" button
        if (WikipediaApp.instance.languageState.appLanguageCodes.size > 1) {
            val moreLanguagesText = composeTestRule.activity.getString(R.string.more_language_options)
            composeTestRule.onNodeWithText(moreLanguagesText).assertIsDisplayed()
            
            // Verify tabs for each language exist
            WikipediaApp.instance.languageState.appLanguageCodes.forEach { code ->
                composeTestRule.onNodeWithText(code.uppercase()).assertExists()
            }
            
            // Test tab click
            val secondLang = WikipediaApp.instance.languageState.appLanguageCodes[1].uppercase()
            composeTestRule.onNodeWithText(secondLang).performClick()
            
            // Test "More" click
            composeTestRule.onNodeWithText(moreLanguagesText).performClick()
        }
    }
}
