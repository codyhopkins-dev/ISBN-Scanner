package com.hopkins.isbnscanner.ui.nav

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Home : NavKey

@Serializable
data class BookInfo(val isbn: String) : NavKey