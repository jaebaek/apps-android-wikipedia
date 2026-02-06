package org.wikipedia.search

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.wikipedia.test.MockRetrofitTest

class SearchComposeDataFlowTest : MockRetrofitTest() {
    private lateinit var viewModel: SearchViewModel

    @Before
    override fun setUp() {
        super.setUp()
        viewModel = SearchViewModel()
    }

    @Test
    fun testUpdateQuery() = runBlocking {
        val testQuery = "Kotlin"
        viewModel.updateQuery(testQuery)
        assertEquals(testQuery, viewModel.searchQuery.first())
    }

    @Test
    fun testUpdateLanguageCode() = runBlocking {
        val testLang = "es"
        viewModel.updateLanguageCode(testLang)
        assertEquals(testLang, viewModel.languageCode.first())
    }
}
