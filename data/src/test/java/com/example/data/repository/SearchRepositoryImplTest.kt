package com.example.data.repository

import com.example.data.remote.ComfortMapApi
import com.example.data.remote.dto.ParseRequest
import com.example.data.remote.dto.ParseResponse
import com.example.data.remote.httpException
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.PointAttribute
import com.example.domain.model.PointType
import com.example.domain.model.SearchText
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SearchRepositoryImplTest {
    private val api = mockk<ComfortMapApi>()
    private val repository = SearchRepositoryImpl(api)

    private fun parseResponse(llmLimited: Boolean? = false) =
        ParseResponse(
            intent = "FIND_POINT",
            type = "TOILET",
            attributes = listOf("HAS_PAPER"),
            radiusM = 1000,
            profile = "DEFAULT",
            source = "rules",
            fallback = false,
            llmLimited = llmLimited,
        )

    @Test
    fun `success maps response to domain and sends text to server`() {
        runBlocking {
            coEvery { api.parse(any()) } returns parseResponse()

            val result = repository.parse(SearchText("туалет")) as DomainResult.Success

            assertEquals(PointType.TOILET, result.data.type)
            assertEquals(setOf(PointAttribute.HAS_PAPER), result.data.attributes)
            assertEquals(1000, result.data.radius.meters)
            coVerify(exactly = 1) { api.parse(ParseRequest(text = "туалет")) }
        }
    }

    @Test
    fun `llm limited flag from server is passed to domain`() {
        runBlocking {
            coEvery { api.parse(any()) } returns parseResponse(llmLimited = true)

            val result = repository.parse(SearchText("туалет")) as DomainResult.Success

            assertTrue(result.data.isLlmLimited)
        }
    }

    @Test
    fun `network error returns NoNetwork failure`() {
        runBlocking {
            coEvery { api.parse(any()) } throws IOException()

            val result = repository.parse(SearchText("туалет"))

            assertEquals(DomainResult.Failure(DomainError.NoNetwork), result)
        }
    }

    @Test
    fun `server error returns Server failure`() {
        runBlocking {
            coEvery { api.parse(any()) } throws httpException(500)

            val result = repository.parse(SearchText("туалет"))

            assertEquals(DomainResult.Failure(DomainError.Server(500, null)), result)
        }
    }
}
