package ru.mypackege.atelierapp

import org.junit.Test
import org.junit.Assert.*

class PriceUtilsTest {

    @Test
    fun parsePrice_withInteger_returnsCorrectValue() {
        assertEquals(1500.0, parsePrice("1500")!!, 0.001)
    }

    @Test
    fun parsePrice_withDecimal_returnsCorrectValue() {
        assertEquals(1500.50, parsePrice("1500.50")!!, 0.001)
    }

    @Test
    fun parsePrice_withComma_returnsCorrectValue() {
        assertEquals(1500.50, parsePrice("1500,50")!!, 0.001)
    }

    @Test
    fun parsePrice_withEmptyString_returnsZero() {
        assertEquals(0.0, parsePrice("")!!, 0.001)
    }

    @Test
    fun parsePrice_withSpaces_returnsZero() {
        assertEquals(0.0, parsePrice("   ")!!, 0.001)
    }

    @Test
    fun parsePrice_withInvalidValue_returnsNull() {
        assertNull(parsePrice("abc"))
    }

    @Test
    fun parsePrice_withTextAndNumbers_returnsNull() {
        assertNull(parsePrice("1500 руб."))
    }

    @Test
    fun parsePrice_withNegativeValue_returnsNegativeNumber() {
        assertEquals(-100.0, parsePrice("-100")!!, 0.001)
    }
}
