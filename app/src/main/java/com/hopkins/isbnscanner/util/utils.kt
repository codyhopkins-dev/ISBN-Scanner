package com.hopkins.isbnscanner.util

fun String.normalizeIsbn(): String =
    replace("-", "")
        .filterNot { it.isWhitespace() }
        .uppercase()