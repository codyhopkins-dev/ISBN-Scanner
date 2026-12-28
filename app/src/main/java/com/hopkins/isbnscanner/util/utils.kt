package com.hopkins.isbnscanner.util

fun String.normalizeIsbn(): String =
    replace("-", "")
        .filterNot { it.isWhitespace() }
        .uppercase()

fun String.toIsbn13(): String {
    val isbn10 = filterNot { it == '-' || it.isWhitespace() }
        .uppercase()

    require(isbn10.matches(Regex("[0-9]{9}[0-9X]"))) {
        "Invalid ISBN-10 format: $this"
    }

    val isbn10Sum = isbn10.mapIndexed { index, char ->
        val digit = if (char == 'X') 10 else char.digitToInt()
        digit * (10 - index)
    }.sum()

    require(isbn10Sum % 11 == 0) {
        "Invalid ISBN-10 checksum: $this"
    }

    val prefix = "978${isbn10.dropLast(1)}"

    val sum = prefix.mapIndexed { index, char ->
        char.digitToInt() * if (index % 2 == 0) 1 else 3
    }.sum()

    val checkDigit = (10 - sum % 10) % 10

    return "$prefix$checkDigit"
}