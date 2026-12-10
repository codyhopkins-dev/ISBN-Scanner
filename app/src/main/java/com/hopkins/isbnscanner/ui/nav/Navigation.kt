package com.hopkins.isbnscanner.ui.nav

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.hopkins.isbnscanner.ui.home.HomeScreen
import timber.log.Timber

@Composable
fun Navigation() {
    val backStack = rememberNavBackStack(Home)
    var scannerEnabled by remember { mutableStateOf(true) }

    NavDisplay(
        backStack = backStack,
        onBack = {
            backStack.removeLastOrNull()
            scannerEnabled = backStack.lastOrNull() == Home
        },
        entryProvider = entryProvider {
            entry<Home> {
                HomeScreen(
                    scannerEnabled = scannerEnabled,
                    onIsbnScanned = { isbn ->
                        scannerEnabled = false
                        backStack.add(BookInfo(isbn))
                    }
                )
            }
            entry<BookInfo> { key ->
                Text("isbn: ${key.isbn}")
            }
        }
    )
}