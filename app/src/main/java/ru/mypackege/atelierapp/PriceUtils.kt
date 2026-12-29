package ru.mypackege.atelierapp

/**
 * Преобразует введённую строку в числовое значение цены.
 *
 * Пустая строка считается нулевой стоимостью.
 * Запятая заменяется точкой для преобразования числа.
 * При некорректном вводе возвращается null.
 */
fun parsePrice(value: String): Double? {
    if (value.isBlank()) return 0.0
    return value.replace(",", ".").toDoubleOrNull()
}