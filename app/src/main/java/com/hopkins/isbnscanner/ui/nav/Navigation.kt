package com.hopkins.isbnscanner.ui.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.hopkins.isbnscanner.ui.home.HomeScreen
import timber.log.Timber

@Composable
fun Navigation() {
    val backStack = rememberNavBackStack(Home)
    var selectedItem by remember { mutableIntStateOf(0) }
    val currentItem = backStack.lastOrNull()

    Scaffold(
        bottomBar = {
            if (currentItem in bottomBarItems.map { it.key }) {
                NavigationBar {
                    bottomBarItems.forEachIndexed { index, item ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    painter = painterResource(
                                        if (selectedItem == index) item.selectedIcon else item.unselectedIcon
                                    ),
                                    contentDescription = item.key.toString()
                                )
                            },
                            selected = selectedItem == index,
                            onClick = {
                                selectedItem = index
                                backStack.clear()
                                if (item.key != Home) {
                                    backStack.add(Home)
                                }
                                backStack.add(item.key)
                            },
                            label = { Text(item.key.toString()) },
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavDisplay(
            modifier = Modifier.padding(paddingValues),
            backStack = backStack,
            onBack = {
                backStack.removeLastOrNull()
                selectedItem = 0
            },
            entryProvider = entryProvider {
                entry<Home> {
                    HomeScreen(
                        scannerEnabled = backStack.lastOrNull() == Home,
                        onIsbnScanned = { isbn ->
                            backStack.add(BookInfo(isbn))
                        }
                    )
                }
                entry<BookInfo> { key ->
                    Text("isbn: ${key.isbn}")
                }
                entry<Account> {
                    Text("Account")
                }
                entry<Library> {
                    Text("Library")
                }
            }
        )
    }
}