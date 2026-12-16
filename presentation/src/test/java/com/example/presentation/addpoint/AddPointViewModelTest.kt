package com.example.presentation.addpoint

import app.cash.turbine.test
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.presentation.fake.FakeLocationProvider
import com.example.presentation.fake.testLocation
import com.example.presentation.testutil.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AddPointViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun `location is emitted when provider returns it`() =
        runTest {
            val viewModel = AddPointViewModel(FakeLocationProvider(DomainResult.Success(testLocation)))

            viewModel.location.test {
                assertEquals(testLocation, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `location stays null when unavailable`() =
        runTest {
            val provider = FakeLocationProvider(DomainResult.Failure(DomainError.LocationUnavailable))
            val viewModel = AddPointViewModel(provider)

            assertNull(viewModel.location.value)
            assertEquals(1, provider.calls)
        }
}
