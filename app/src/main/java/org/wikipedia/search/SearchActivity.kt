package org.wikipedia.search

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.wikipedia.Constants
import org.wikipedia.Constants.InvokeSource
import org.wikipedia.activity.BaseActivity
import org.wikipedia.history.HistoryEntry
import org.wikipedia.page.PageActivity
import org.wikipedia.settings.languages.WikipediaLanguagesActivity
import org.wikipedia.util.log.L

class SearchActivity : BaseActivity() {
    private val viewModel: SearchViewModel by viewModels()
    private val resultsViewModel: SearchResultsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        var source = intent.getSerializableExtra(Constants.INTENT_EXTRA_INVOKE_SOURCE) as InvokeSource?
        if (source == null) {
            when {
                Intent.ACTION_SEND == intent.action -> { source = InvokeSource.INTENT_SHARE }
                Intent.ACTION_PROCESS_TEXT == intent.action -> { source = InvokeSource.INTENT_PROCESS_TEXT }
                Intent.ACTION_MAIN == intent.action -> { source = InvokeSource.INTENT_UNKNOWN }
                else -> {
                    source = InvokeSource.INTENT_UNKNOWN
                    if (intent.action != null) {
                        L.logRemoteErrorIfProd(RuntimeException("Unknown intent when launching SearchActivity: " + intent.action.orEmpty()))
                    }
                }
            }
        }
        
        resultsViewModel.invokeSource = source ?: InvokeSource.INTENT_UNKNOWN
        val initialQuery = intent.getStringExtra(QUERY_EXTRA)
        if (!initialQuery.isNullOrEmpty()) {
            viewModel.updateQuery(initialQuery)
            resultsViewModel.updateSearchTerm(initialQuery)
        }
        resultsViewModel.updateLanguageCode(viewModel.languageCode.value)

        setContent {
            val searchQuery by viewModel.searchQuery.collectAsState()
            val languageCode by viewModel.languageCode.collectAsState()
            val languageCodes by viewModel.languageCodes.collectAsState()
            val recentSearches by viewModel.recentSearches.collectAsState()
            val namespaces by viewModel.namespaces.collectAsState()

            SearchInComposeUI(
                searchQuery = searchQuery,
                onQueryChange = {
                    viewModel.updateQuery(it)
                    resultsViewModel.updateSearchTerm(it)
                },
                onSearchSubmit = { viewModel.addRecentSearch(it) },
                onUpClick = { finish() },
                onLanguageClick = { 
                    startActivity(WikipediaLanguagesActivity.newIntent(this, InvokeSource.SEARCH))
                },
                languageCode = languageCode,
                languageCodes = languageCodes,
                onLanguageTabSelected = {
                    viewModel.updateLanguageCode(it)
                    resultsViewModel.updateLanguageCode(it)
                },
                recentSearches = recentSearches,
                onRecentSearchClick = {
                    viewModel.updateQuery(it)
                    resultsViewModel.updateSearchTerm(it)
                },
                onClearRecentSearches = { viewModel.clearRecentSearches() },
                namespaces = namespaces,
                onNamespaceClick = {
                    viewModel.updateQuery(it)
                    resultsViewModel.updateSearchTerm(it)
                },
                showEmptyView = recentSearches.isEmpty() && searchQuery.isEmpty(),
                resultsViewModel = resultsViewModel,
                onNavigateToTitle = { title, inNewTab, _, _ ->
                    viewModel.addRecentSearch(searchQuery)
                    val historyEntry = HistoryEntry(title, HistoryEntry.SOURCE_SEARCH)
                    startActivity(if (inNewTab) PageActivity.newIntentForNewTab(this, historyEntry, historyEntry.title)
                    else PageActivity.newIntentForCurrentTab(this, historyEntry, historyEntry.title, false))
                    finish()
                },
                onItemLongClick = { _, _, _ -> /* Handle long click */ }
            )
        }
    }

    companion object {
        const val QUERY_EXTRA = "query"
        const val EXTRA_RETURN_LINK = "returnLink"
        const val EXTRA_RETURN_LINK_TITLE = "returnLinkTitle"
        const val RESULT_LINK_SUCCESS = 97

        fun newIntent(context: Context, source: InvokeSource, query: String?, returnLink: Boolean = false): Intent {
            return Intent(context, SearchActivity::class.java)
                    .putExtra(Constants.INTENT_EXTRA_INVOKE_SOURCE, source)
                    .putExtra(QUERY_EXTRA, query)
                    .putExtra(EXTRA_RETURN_LINK, returnLink)
        }
    }
}
