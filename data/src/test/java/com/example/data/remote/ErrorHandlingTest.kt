package com.example.data.remote

import com.example.data.auth.UnauthorizedException
import com.example.domain.model.DomainError
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import org.junit.Assert.assertEquals

class ErrorHandlingTest {

    @Test
    fun `socket timeout maps to Timeout`() {
        assertEquals(DomainError.Timeout, SocketTimeoutException().toDomainError())
    }

    @Test
    fun `generic io failure maps to NoNetwork`() {
        assertEquals(DomainError.NoNetwork, IOException().toDomainError())
    }

    @Test
    fun `unauthorized exception maps to Unauthorized`() {
        assertEquals(DomainError.Unauthorized, UnauthorizedException().toDomainError())
    }

    @Test
    fun `unexpected exception maps to Unknown`() {
        assertEquals(DomainError.Unknown, IllegalStateException().toDomainError())
    }
}