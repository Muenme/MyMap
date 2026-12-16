package com.example.mymap

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.presentation.addpoint.AddPointScreen
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import com.example.mymap.testdi.TestHiltActivity

@HiltAndroidTest
class AddPointUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestHiltActivity>()

    private var finishCalls = 0

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun addPoint_withType_savesAndFinishes() {
        composeRule.setContent {
            AddPointScreen(onFinish = { finishCalls++ })
        }

        composeRule.onNodeWithText("Туалет").performClick()
        composeRule.onNodeWithText("Сохранить точку").performClick()

        assertEquals(1, finishCalls)
    }

    @Test
    fun addPoint_withoutType_staysOnScreen() {
        composeRule.setContent {
            AddPointScreen(onFinish = { finishCalls++ })
        }

        composeRule.onNodeWithText("Сохранить точку").performClick()

        assertEquals(0, finishCalls)
        composeRule.onNodeWithText("Сохранить точку").assertIsDisplayed()
    }
}
