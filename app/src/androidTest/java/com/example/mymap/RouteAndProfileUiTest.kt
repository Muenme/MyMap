package com.example.mymap

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.presentation.profile.ProfileScreen
import com.example.presentation.route.RouteScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RouteAndProfileUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun route_withoutDestination_showsEmptyState_andSelectButtonCallsCallback() {
        var selectClicks = 0
        composeRule.setContent {
            RouteScreen(
                destination = null,
                onSelectPointClick = { selectClicks++ },
                onStartNavigationClick = {},
            )
        }

        composeRule.onNodeWithText("Точка не выбрана").assertIsDisplayed()
        composeRule.onNodeWithText("Выбрать точку").performScrollTo().performClick()

        assertEquals(1, selectClicks)
    }

    @Test
    fun route_withDestination_showsName_andStartNavigationCallsCallback() {
        var navigationClicks = 0
        composeRule.setContent {
            RouteScreen(
                destination = "Туалет в ТЦ",
                onSelectPointClick = {},
                onStartNavigationClick = { navigationClicks++ },
            )
        }

        composeRule.onNodeWithText("Маршрут до выбранной точки: Туалет в ТЦ").assertIsDisplayed()
        composeRule.onNodeWithText("Начать навигацию").performScrollTo().performClick()

        assertEquals(1, navigationClicks)
    }

    @Test
    fun route_modeDropdown_changesSelectedMode() {
        composeRule.setContent {
            RouteScreen(onSelectPointClick = {}, onStartNavigationClick = {})
        }

        composeRule.onNodeWithText("С коляской ▼").performScrollTo().performClick()
        composeRule.onNodeWithText("Без коляски").performClick()

        composeRule.onNodeWithText("Без коляски ▼").assertIsDisplayed()
    }

    @Test
    fun profile_showsHeaderCardStatsAndPoints() {
        composeRule.setContent { ProfileScreen() }

        composeRule.onNodeWithText("Профиль").assertIsDisplayed()
        composeRule.onNodeWithText("Пользователь").assertIsDisplayed()
        composeRule.onNodeWithText("Хранитель района").assertIsDisplayed()
        composeRule.onNodeWithText("Добавлено: 12").assertIsDisplayed()
        composeRule.onNodeWithText("Подтверждено: 48").assertIsDisplayed()
        composeRule.onNodeWithText("Туалет в ТЦ «Галерея»").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Выйти").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun profile_modeDropdown_changesSelectedMode() {
        composeRule.setContent { ProfileScreen() }

        composeRule.onNodeWithText("С коляской ▼").performScrollTo().performClick()
        composeRule.onNodeWithText("Без коляски").performClick()

        composeRule.onNodeWithText("Без коляски ▼").assertIsDisplayed()
    }
}
