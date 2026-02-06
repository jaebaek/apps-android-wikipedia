package org.wikipedia.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.wikipedia.WikipediaApp
import org.wikipedia.R
import org.wikipedia.database.AppDatabase
import org.wikipedia.search.db.RecentSearch
import org.wikipedia.dataclient.ServiceFactory
import org.wikipedia.dataclient.WikiSite
import org.wikipedia.page.Namespace
import org.wikipedia.util.log.L

class SearchViewModel : ViewModel() {
    private val app = WikipediaApp.instance
    private val namespaceHints = listOf(Namespace.USER, Namespace.PORTAL, Namespace.HELP, Namespace.PROJECT, Namespace.TEMPLATE)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _languageCode = MutableStateFlow(app.languageState.appLanguageCode)
    val languageCode = _languageCode.asStateFlow()

    private val _languageCodes = MutableStateFlow(app.languageState.appLanguageCodes)
    val languageCodes = _languageCodes.asStateFlow()

    private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
    val recentSearches = _recentSearches.asStateFlow()

    private val _namespaces = MutableStateFlow<List<String>>(emptyList())
    val namespaces = _namespaces.asStateFlow()

    init {
        loadRecentSearches()
        loadNamespaces()
    }

    fun updateQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateLanguageCode(code: String) {
        _languageCode.value = code
        loadRecentSearches()
        loadNamespaces()
    }

    private fun loadRecentSearches() {
        viewModelScope.launch {
            try {
                val searches = AppDatabase.instance.recentSearchDao().getRecentSearches()
                _recentSearches.value = searches.map { it.text }
            } catch (e: Exception) {
                L.e(e)
            }
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            try {
                AppDatabase.instance.recentSearchDao().deleteAll()
                _recentSearches.value = emptyList()
            } catch (e: Exception) {
                L.e(e)
            }
        }
    }

    fun addRecentSearch(query: String) {
        if (query.isNotBlank()) {
            viewModelScope.launch {
                try {
                    AppDatabase.instance.recentSearchDao().insertRecentSearch(RecentSearch(text = query))
                    loadRecentSearches()
                } catch (e: Exception) {
                    L.e(e)
                }
            }
        }
    }

    private fun loadNamespaces() {
        viewModelScope.launch {
            try {
                val langCode = _languageCode.value
                val response = ServiceFactory.get(WikiSite.forLanguageCode(langCode)).getPageNamespaceWithSiteInfo(null)
                val nsMap = response.query?.namespaces.orEmpty()
                val names = mutableListOf<String>()
                names.add(app.getString(R.string.search_namespaces))
                namespaceHints.forEach {
                    val name = nsMap[it.code().toString()]?.name
                    if (!name.isNullOrEmpty()) {
                        names.add("$name:")
                    }
                }
                _namespaces.value = names
            } catch (e: Exception) {
                L.e(e)
            }
        }
    }
}
