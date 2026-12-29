
package ru.mypackege.atelierapp

import org.junit.Test
import org.junit.Assert.*

class OrderStatusTest {

    @Test
    fun getStatusName_new_returnsRussianName() {
        assertEquals("Новый", getStatusName("NEW"))
    }

    @Test
    fun getStatusName_inProgress_returnsRussianName() {
        assertEquals("В работе", getStatusName("IN_PROGRESS"))
    }

    @Test
    fun getStatusName_fitting_returnsRussianName() {
        assertEquals("Примерка", getStatusName("FITTING"))
    }

    @Test
    fun getStatusName_ready_returnsRussianName() {
        assertEquals("Готов", getStatusName("READY"))
    }

    @Test
    fun getStatusName_issued_returnsRussianName() {
        assertEquals("Выдан", getStatusName("ISSUED"))
    }

    @Test
    fun getStatusName_cancelled_returnsRussianName() {
        assertEquals("Отменён", getStatusName("CANCELLED"))
    }

    @Test
    fun getStatusName_unknownStatus_returnsOriginalValue() {
        assertEquals("UNKNOWN", getStatusName("UNKNOWN"))
    }
}
