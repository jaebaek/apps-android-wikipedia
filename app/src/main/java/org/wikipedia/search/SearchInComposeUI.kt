package org.wikipedia.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.wikipedia.R
import org.wikipedia.compose.ComposeColors
import org.wikipedia.compose.theme.BaseTheme
import org.wikipedia.compose.theme.WikipediaTheme
import org.wikipedia.page.PageTitle
import android.location.Location
import android.view.View

@Composable
fun SearchInComposeUI(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onUpClick: () -> Unit,
    onLanguageClick: () -> Unit,
    languageCode: String,
    languageCodes: List<String>,
    onLanguageTabSelected: (String) -> Unit,
    recentSearches: List<String>,
    onRecentSearchClick: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    namespaces: List<String>,
    onNamespaceClick: (String) -> Unit,
    showEmptyView: Boolean,
    resultsViewModel: SearchResultsViewModel,
    onNavigateToTitle: (PageTitle, Boolean, Int, Location?) -> Unit,
    onItemLongClick: (View, SearchResult, Int) -> Unit
) {
    BaseTheme {
        SearchContainer(
            searchQuery = searchQuery,
            onQueryChange = onQueryChange,
            onSearchSubmit = onSearchSubmit,
            onUpClick = onUpClick,
            onLanguageClick = onLanguageClick,
            languageCode = languageCode,
            languageCodes = languageCodes,
            onLanguageTabSelected = onLanguageTabSelected,
            recentSearches = recentSearches,
            onRecentSearchClick = onRecentSearchClick,
            onClearRecentSearches = onClearRecentSearches,
            namespaces = namespaces,
            onNamespaceClick = onNamespaceClick,
            showEmptyView = showEmptyView,
            resultsViewModel = resultsViewModel,
            onNavigateToTitle = onNavigateToTitle,
            onItemLongClick = onItemLongClick
        )
    }
}

@Composable
fun SearchContainer(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onUpClick: () -> Unit,
    onLanguageClick: () -> Unit,
    languageCode: String,
    languageCodes: List<String>,
    onLanguageTabSelected: (String) -> Unit,
    recentSearches: List<String>,
    onRecentSearchClick: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    namespaces: List<String>,
    onNamespaceClick: (String) -> Unit,
    showEmptyView: Boolean,
    resultsViewModel: SearchResultsViewModel,
    onNavigateToTitle: (PageTitle, Boolean, Int, Location?) -> Unit,
    onItemLongClick: (View, SearchResult, Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        color = WikipediaTheme.colors.paperColor
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SearchToolbarContainer(
                searchQuery = searchQuery,
                onQueryChange = onQueryChange,
                onSearchSubmit = onSearchSubmit,
                onUpClick = onUpClick,
                onLanguageClick = onLanguageClick,
                languageCode = languageCode,
                showLangButton = languageCodes.size <= 1
            )
            if (languageCodes.size > 1) {
                SearchLanguageScrollViewContainer(
                    languageCodes = languageCodes,
                    selectedLanguageCode = languageCode,
                    onLanguageTabSelected = onLanguageTabSelected,
                    onMoreLanguagesClick = onLanguageClick
                )
            }
            SearchContentContainer(
                searchQuery = searchQuery,
                recentSearches = recentSearches,
                onRecentSearchClick = onRecentSearchClick,
                onClearRecentSearches = onClearRecentSearches,
                namespaces = namespaces,
                onNamespaceClick = onNamespaceClick,
                showEmptyView = showEmptyView,
                onAddLanguageClick = onLanguageClick,
                resultsViewModel = resultsViewModel,
                onNavigateToTitle = onNavigateToTitle,
                onItemLongClick = onItemLongClick
            )
        }
    }
}

@Composable
fun SearchToolbarContainer(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onUpClick: () -> Unit,
    onLanguageClick: () -> Unit,
    languageCode: String,
    showLangButton: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(elevation = 6.dp),
        color = WikipediaTheme.colors.paperColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onUpClick) {
                Image(
                    painter = painterResource(id = R.drawable.ic_arrow_back_black_24dp),
                    contentDescription = "Navigate up",
                    colorFilter = ColorFilter.tint(WikipediaTheme.colors.primaryColor)
                )
            }

            SearchLangButtonContainer(
                modifier = Modifier.weight(1f),
                searchQuery = searchQuery,
                onQueryChange = onQueryChange,
                onSearchSubmit = onSearchSubmit,
                onLanguageClick = onLanguageClick,
                languageCode = languageCode,
                showLangButton = showLangButton
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RowScope.SearchLangButtonContainer(
    modifier: Modifier = Modifier,
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onLanguageClick: () -> Unit,
    languageCode: String,
    showLangButton: Boolean
) {
    Row(
        modifier = modifier
            .height(36.dp)
            .padding(end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchCabView(
            modifier = Modifier.weight(1f),
            searchQuery = searchQuery,
            onQueryChange = onQueryChange,
            onSearchSubmit = onSearchSubmit
        )
        if (showLangButton) {
            SearchLangButton(
                onClick = onLanguageClick,
                languageCode = languageCode
            )
        }
    }
}

@Composable
fun RowScope.SearchCabView(
    modifier: Modifier = Modifier,
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit
) {
    Box(
        modifier = modifier
            .padding(end = 2.dp)
    ) {
        SearchBar(
            searchQuery = searchQuery,
            onQueryChange = onQueryChange,
            onSearchSubmit = onSearchSubmit
        )
    }
}

@Composable
fun SearchBar(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit
) {
    SearchEditFrame(
        searchQuery = searchQuery,
        onQueryChange = onQueryChange,
        onSearchSubmit = onSearchSubmit
    )
}

@Composable
fun SearchEditFrame(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit
) {
    SearchPlate(
        searchQuery = searchQuery,
        onQueryChange = onQueryChange,
        onSearchSubmit = onSearchSubmit
    )
}

@Composable
fun SearchPlate(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit
) {
    SearchSrcText(
        searchQuery = searchQuery,
        onQueryChange = onQueryChange,
        onSearchSubmit = onSearchSubmit
    )
}

@Composable
fun SearchSrcText(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit
) {
    TextField(
        value = searchQuery,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().testTag("search_src_text"),
        placeholder = { Text(stringResource(id = R.string.search_hint)) },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(searchQuery) })
    )
}

@Composable
fun SearchLangButton(
    onClick: () -> Unit,
    languageCode: String
) {
    Surface(
        modifier = Modifier
            .padding(end = 4.dp)
            .size(48.dp)
            .clickable { onClick() },
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            LangCodeText(languageCode = languageCode)
        }
    }
}

@Composable
fun LangCodeText(languageCode: String) {
    Text(
        text = languageCode.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = WikipediaTheme.colors.placeholderColor
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchLanguageScrollViewContainer(
    languageCodes: List<String>,
    selectedLanguageCode: String,
    onLanguageTabSelected: (String) -> Unit,
    onMoreLanguagesClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(WikipediaTheme.colors.paperColor)
            .shadow(elevation = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SecondaryScrollableTabRow(
            selectedTabIndex = languageCodes.indexOf(selectedLanguageCode).coerceAtLeast(0),
            modifier = Modifier.weight(1f),
            containerColor = Color.Transparent,
            contentColor = WikipediaTheme.colors.progressiveColor,
            edgePadding = 8.dp,
            divider = {}
        ) {
            languageCodes.forEach { code ->
                Tab(
                    selected = code == selectedLanguageCode,
                    onClick = { onLanguageTabSelected(code) },
                    text = {
                        Text(
                            text = code.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (code == selectedLanguageCode) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }
        TextButton(onClick = onMoreLanguagesClick) {
            Text(stringResource(id = R.string.more_language_options))
        }
    }
}

@Composable
fun ColumnScope.SearchContentContainer(
    searchQuery: String,
    recentSearches: List<String>,
    onRecentSearchClick: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    namespaces: List<String>,
    onNamespaceClick: (String) -> Unit,
    showEmptyView: Boolean,
    onAddLanguageClick: () -> Unit,
    resultsViewModel: SearchResultsViewModel,
    onNavigateToTitle: (PageTitle, Boolean, Int, Location?) -> Unit,
    onItemLongClick: (View, SearchResult, Int) -> Unit
) {
    Box(modifier = Modifier.weight(1f)) {
        if (searchQuery.isNotEmpty()) {
            SearchResultsScreen(
                viewModel = resultsViewModel,
                modifier = Modifier.fillMaxSize(),
                onNavigateToTitle = onNavigateToTitle,
                onItemLongClick = onItemLongClick,
                onLanguageClick = { /* TODO */ },
                onCloseSearch = { /* TODO */ },
                onRetrySearch = { resultsViewModel.refreshSearchResults() },
                onLoading = { /* TODO */ }
            )
        } else {
            SearchPanelRecent(
                recentSearches = recentSearches,
                onRecentSearchClick = onRecentSearchClick,
                onClearRecentSearches = onClearRecentSearches,
                namespaces = namespaces,
                onNamespaceClick = onNamespaceClick,
                showEmptyView = showEmptyView,
                onAddLanguageClick = onAddLanguageClick
            )
        }
    }
}

@Composable
fun SearchPanelRecent(
    recentSearches: List<String>,
    onRecentSearchClick: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    namespaces: List<String>,
    onNamespaceClick: (String) -> Unit,
    showEmptyView: Boolean,
    onAddLanguageClick: () -> Unit
) {
    RecentSearchesContainer(
        recentSearches = recentSearches,
        onRecentSearchClick = onRecentSearchClick,
        onClearRecentSearches = onClearRecentSearches,
        namespaces = namespaces,
        onNamespaceClick = onNamespaceClick,
        showEmptyView = showEmptyView,
        onAddLanguageClick = onAddLanguageClick
    )
}

@Composable
fun RecentSearchesContainer(
    recentSearches: List<String>,
    onRecentSearchClick: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    namespaces: List<String>,
    onNamespaceClick: (String) -> Unit,
    showEmptyView: Boolean,
    onAddLanguageClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (showEmptyView) {
            SearchEmptyContainer(onAddLanguageClick = onAddLanguageClick)
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                RecentSearches(
                    modifier = Modifier.weight(1f),
                    recentSearches = recentSearches,
                    onRecentSearchClick = onRecentSearchClick,
                    onClearRecentSearches = onClearRecentSearches
                )
                NamespacesContainer(
                    namespaces = namespaces,
                    onNamespaceClick = onNamespaceClick
                )
            }
        }
    }
}

@Composable
fun SearchEmptyContainer(onAddLanguageClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_search_splash),
            contentDescription = null,
            modifier = Modifier.size(96.dp)
        )
        Text(
            text = stringResource(id = R.string.search_empty_message_multilingual_upgrade),
            modifier = Modifier.padding(top = 16.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
        Button(
            onClick = onAddLanguageClick,
            modifier = Modifier.padding(top = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = WikipediaTheme.colors.progressiveColor)
        ) {
            Text(stringResource(id = R.string.add_wikipedia_languages_text))
        }
    }
}

@Composable
fun ColumnScope.RecentSearches(
    modifier: Modifier = Modifier,
    recentSearches: List<String>,
    onRecentSearchClick: (String) -> Unit,
    onClearRecentSearches: () -> Unit
) {
    Column(
        modifier = modifier
            .padding(top = 8.dp)
    ) {
        RecentSearchesHeaderContainer(onClearRecentSearches = onClearRecentSearches)
        RecentSearchesRecycler(
            modifier = Modifier.weight(1f),
            recentSearches = recentSearches,
            onRecentSearchClick = onRecentSearchClick
        )
    }
}

@Composable
fun RecentSearchesHeaderContainer(onClearRecentSearches: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ListTitle()
        RecentSearchesDeleteButton(onClick = onClearRecentSearches)
    }
}

@Composable
fun ListTitle() {
    Text(
        text = stringResource(id = R.string.search_recent_header),
        modifier = Modifier.padding(start = 16.dp, end = 16.dp),
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = WikipediaTheme.colors.primaryColor
    )
}

@Composable
fun RecentSearchesDeleteButton(onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .padding(12.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_delete_white_24dp),
            contentDescription = stringResource(id = R.string.menu_clear_all_history),
            colorFilter = ColorFilter.tint(ComposeColors.Gray500)
        )
    }
}

@Composable
fun ColumnScope.RecentSearchesRecycler(
    modifier: Modifier = Modifier,
    recentSearches: List<String>,
    onRecentSearchClick: (String) -> Unit
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        items(recentSearches) { item ->
            ListItem(
                headlineContent = { Text(item) },
                modifier = Modifier.clickable { onRecentSearchClick(item) }
            )
        }
    }
}

@Composable
fun NamespacesContainer(
    namespaces: List<String>,
    onNamespaceClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.background(WikipediaTheme.colors.paperColor)
    ) {
        HorizontalDivider(
            thickness = 0.5.dp,
            color = WikipediaTheme.colors.borderColor
        )
        NamespacesRecycler(
            namespaces = namespaces,
            onNamespaceClick = onNamespaceClick
        )
    }
}

@Composable
fun NamespacesRecycler(
    namespaces: List<String>,
    onNamespaceClick: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(namespaces) { namespace ->
            NamespaceText(
                text = namespace,
                onClick = { onNamespaceClick(namespace) }
            )
        }
    }
}

@Composable
fun NamespaceText(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = WikipediaTheme.colors.secondaryColor,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(8.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
