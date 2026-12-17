package com.example.mymap

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.NearbyPoints
import com.example.domain.model.ParsedSearch
import com.example.domain.model.Point
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius
import com.example.mymap.testdi.TestHiltActivity
import com.example.mymap.testdi.UiTestState
import com.example.mymap.testdi.uiPoint
import com.example.presentation.search.SearchScreen
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class SearchUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestHiltActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
        UiTestState.reset()
    }

    private fun nearbyOf(vararg points: Point): DomainResult<NearbyPoints> =
        DomainResult.Success(NearbyPoints(points.toList(), isFromCache = false))

    private fun toiletParsed(): DomainResult<ParsedSearch> =
        DomainResult.Success(
            ParsedSearch(
                type = PointType.TOILET,
                attributes = emptySet(),
                radius = SearchRadius(SearchRadius.DEFAULT),
                isFallback = false,
                isLlmLimited = false,
            ),
        )

    private fun setSearch(startInEmergency: Boolean = false) {
        composeRule.setContent {
            SearchScreen(startInEmergency = startInEmergency, onBuildRouteClick = {})
        }
    }

    @Test
    fun search_idle_showsHint() {
        setSearch()

        composeRule
            .onNodeWithText("Опишите, что ищете, например: туалет с пеленальным рядом с парком")
            .assertIsDisplayed()
    }

    @Test
    fun search_typeChip_showsOnlyMatchingCount() {
        UiTestState.nearbyResult =
            nearbyOf(
                uiPoint("a", PointType.TOILET, 100),
                uiPoint("b", PointType.TOILET, 200),
                uiPoint("c", PointType.BENCH, 50),
            )
        setSearch()

        composeRule.onNodeWithText("Туалет").performClick()

        composeRule.onNodeWithText("Найдено 2 объектов").assertIsDisplayed()
    }

    @Test
    fun search_serverError_showsMessage_andRetryShowsResults() {
        UiTestState.parseResult = DomainResult.Failure(DomainError.Server(500, null))
        UiTestState.nearbyResult = nearbyOf(uiPoint("a", PointType.TOILET, 100))
        setSearch()

        composeRule.onNodeWithText("Туалет").performClick()
        composeRule.onNodeWithText("Сервис временно недоступен").assertIsDisplayed()
        composeRule.onNodeWithText("Повторить").assertIsDisplayed()

        UiTestState.parseResult = toiletParsed()
        composeRule.onNodeWithText("Повторить").performClick()

        composeRule.onNodeWithText("Найдено 1 объектов").assertIsDisplayed()
    }

    @Test
    fun search_noMatches_showsEmptyState() {
        UiTestState.nearbyResult = nearbyOf(uiPoint("b", PointType.BENCH, 50))
        setSearch()

        composeRule.onNodeWithText("Туалет").performClick()

        composeRule.onNodeWithText("Рядом ничего не найдено").assertIsDisplayed()
    }

    @Test
    fun search_locationDenied_showsLocationError() {
        UiTestState.locationResult = DomainResult.Failure(DomainError.LocationUnavailable)
        setSearch()

        composeRule.onNodeWithText("Туалет").performClick()

        composeRule.onNodeWithText("Нужен доступ к геопозиции").assertIsDisplayed()
        composeRule.onNodeWithText("Повторить").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun search_emergency_showsNearbyToilets() {
        UiTestState.nearbyResult =
            nearbyOf(
                uiPoint("a", PointType.TOILET, 400),
                uiPoint("b", PointType.BENCH, 50),
                uiPoint("c", PointType.TOILET, 150),
            )
        setSearch(startInEmergency = true)

        // Запрос уходит из LaunchedEffect, поэтому ждем появления результата.
        composeRule.waitUntilExactlyOneExists(hasText("Найдено 2 объектов"), timeoutMillis = 5_000)
        composeRule.onNodeWithText("Найдено 2 объектов").assertIsDisplayed()
    }
}
