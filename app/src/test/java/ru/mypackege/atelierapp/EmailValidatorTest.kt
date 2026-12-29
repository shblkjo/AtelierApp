package ru.mypackege.atelierapp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailValidatorTest {

    @Test
    fun validEmail_returnsTrue() {
        assertTrue(EmailValidator.isValid("user@example.com"))
        assertTrue(EmailValidator.isValid("student@mail.ru"))
        assertTrue(EmailValidator.isValid("user.name@gmail.com"))
        assertTrue(EmailValidator.isValid("user123@example.org"))
    }

    @Test
    fun emailWithoutAt_returnsFalse() {
        assertFalse(EmailValidator.isValid("userexample.com"))
    }

    @Test
    fun emailWithoutDomain_returnsFalse() {
        assertFalse(EmailValidator.isValid("user@"))
    }

    @Test
    fun emailWithoutDomainExtension_returnsFalse() {
        assertFalse(EmailValidator.isValid("user@mail"))
    }

    @Test
    fun emailWithSpaces_returnsFalse() {
        assertFalse(EmailValidator.isValid("user name@example.com"))
    }

    @Test
    fun emptyEmail_returnsFalse() {
        assertFalse(EmailValidator.isValid(""))
    }
}