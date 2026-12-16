package com.example.mymap

import androidx.compose.ui.test.junit4.createComposeRule
import com.example.presentation.splash.SplashScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SplashUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun splash_callsOnFinishedAfterAnimation() {
        var finished = false
        composeRule.setContent {
            SplashScreen(onFinished = { finished = true })
        }

        composeRule.waitUntil(timeoutMillis = 5_000) { finished }

        assertTrue(finished)
    }
}
