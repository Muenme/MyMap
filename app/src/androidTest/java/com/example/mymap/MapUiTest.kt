package com.example.mymap

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.NearbyPoints
import com.example.domain.model.PointType
import com.example.mymap.testdi.TestHiltActivity
import com.example.mymap.testdi.UiTestState
import com.example.mymap.testdi.uiPoint
import com.example.presentation.map.MapScreen
import com.example.presentation.permission.LocationPermission
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class MapUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestHiltActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
        UiTestState.reset()
    }

    private fun withPoints(): DomainResult<NearbyPoints> =
        DomainResult.Success(NearbyPoints(listOf(uiPoint("a", PointType.TOILET, 120)), isFromCache = false))

    private fun setMap(
        permission: LocationPermission = LocationPermission(granted = true, request = {}, openSettings = {}),
        onAddPointClick: () -> Unit = {},
        onEmergencyClick: () -> Unit = {},
    ) {
        composeRule.setContent {
            MapScreen(
                locationPermission = permission,
                onEmergencyClick = onEmergencyClick,
                onAddPointClick = onAddPointClick,
                onBuildRouteClick = {},
            )
        }
    }

    @Test
    fun map_withPoints_showsControlsAndNoError() {
        UiTestState.nearbyResult = withPoints()
        setMap()

        composeRule.onNodeWithText("Карта").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Добавить точку").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Моя позиция").assertIsDisplayed()
        composeRule.onNodeWithText("Хочу в туалет").assertIsDisplayed()
        composeRule.onNodeWithText("Нет интернета. Проверьте соединение").assertDoesNotExist()
    }

    @Test
    fun map_addAndEmergencyButtons_callCallbacks() {
        UiTestState.nearbyResult = withPoints()
        var addCalls = 0
        var emergencyCalls = 0
        setMap(onAddPointClick = { addCalls++ }, onEmergencyClick = { emergencyCalls++ })

        composeRule.onNodeWithContentDescription("Добавить точку").performClick()
        composeRule.onNodeWithText("Хочу в туалет").performClick()

        assertEquals(1, addCalls)
        assertEquals(1, emergencyCalls)
    }

    @Test
    fun map_networkError_showsMessage_andRetryLoadsPoints() {
        UiTestState.nearbyResult = DomainResult.Failure(DomainError.NoNetwork)
        setMap()

        composeRule.onNodeWithText("Нет интернета. Проверьте соединение").assertIsDisplayed()

        UiTestState.nearbyResult = withPoints()
        composeRule.onNodeWithText("Повторить").performClick()

        composeRule.onNodeWithText("Нет интернета. Проверьте соединение").assertDoesNotExist()
    }

    @Test
    fun map_locationDenied_showsPermissionButtons_andCallsCallbacks() {
        UiTestState.locationResult = DomainResult.Failure(DomainError.LocationUnavailable)
        var requestCalls = 0
        var settingsCalls = 0
        setMap(
            permission =
                LocationPermission(
                    granted = false,
                    request = { requestCalls++ },
                    openSettings = { settingsCalls++ },
                ),
        )

        composeRule.onNodeWithText("Нужен доступ к геопозиции").assertIsDisplayed()
        composeRule.onNodeWithText("Разрешить доступ").performClick()
        composeRule.onNodeWithText("Открыть настройки").performClick()

        assertEquals(1, requestCalls)
        assertEquals(1, settingsCalls)
    }

    @Test
    fun map_locationErrorWithPermission_showsRetryOnly() {
        UiTestState.locationResult = DomainResult.Failure(DomainError.LocationUnavailable)
        setMap(permission = LocationPermission(granted = true, request = {}, openSettings = {}))

        composeRule.onNodeWithText("Нужен доступ к геопозиции").assertIsDisplayed()
        composeRule.onNodeWithText("Разрешить доступ").assertDoesNotExist()
        composeRule.onNodeWithText("Повторить").assertIsDisplayed()
    }
}
