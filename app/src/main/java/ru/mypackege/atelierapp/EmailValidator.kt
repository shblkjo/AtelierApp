package ru.mypackege.atelierapp

/**
 * Проверяет правильность формата адреса электронной почты.
 */
object EmailValidator {

    fun isValid(email: String): Boolean {
        val pattern = Regex(
            """^(?=.{2,254}$)[A-Za-z0-9_%+-]+(?:\.[A-Za-z0-9_%+-]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\.)+[A-Za-z]{2,63}$"""
        )

        return pattern.matches(email.trim())
    }
}