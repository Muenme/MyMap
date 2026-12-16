package com.example.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValueClassesTest {
    @Test
    fun `radius accepts bounds`() {
        assertEquals(100, SearchRadius(100).meters)
        assertEquals(5000, SearchRadius(5000).meters)
    }

    @Test
    fun `radius constants match spec`() {
        assertEquals(100, SearchRadius.MIN)
        assertEquals(5000, SearchRadius.MAX)
        assertEquals(500, SearchRadius.DEFAULT)
    }

    @Test
    fun `default radius is valid`() {
        assertEquals(500, SearchRadius(SearchRadius.DEFAULT).meters)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `radius rejects value below minimum`() {
        SearchRadius(99)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `radius rejects value above maximum`() {
        SearchRadius(5001)
    }

    @Test
    fun `text rejects empty and blank input`() {
        assertNull(SearchText.from(""))
        assertNull(SearchText.from("   "))
    }

    @Test
    fun `text accepts short input`() {
        assertNotNull(SearchText.from("туалет"))
    }

    @Test
    fun `text accepts 500 characters and rejects 501`() {
        assertNotNull(SearchText.from("а".repeat(500)))
        assertNull(SearchText.from("а".repeat(501)))
    }

    @Test
    fun `text is trimmed on both sides`() {
        assertEquals("туалет", SearchText.from("  туалет \n")?.value)
    }

    @Test
    fun `500 characters with spaces around are accepted after trim`() {
        assertEquals("а".repeat(500), SearchText.from(" ${"а".repeat(500)} ")?.value)
    }

    @Test
    fun `501 characters after trim are rejected`() {
        assertNull(SearchText.from(" ${"а".repeat(501)} "))
    }
}
