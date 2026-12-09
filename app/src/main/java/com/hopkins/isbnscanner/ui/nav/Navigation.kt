package com.hopkins.isbnscanner.ui.nav

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.hopkins.isbnscanner.ui.home.HomeScreen
import timber.log.Timber

@Composable
fun Navigation() {
    val backStack = rememberNavBackStack(Home)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Home> {
                HomeScreen(
                    onIsbnScanned = {
                        Timber.i("Navigating to Book Info route")
                        backStack.add(BookInfo(it))
                    }
                )
            }
            entry<BookInfo> { key ->
                Text("isbn: ${key.isbn}")
            }
        }
    )
}