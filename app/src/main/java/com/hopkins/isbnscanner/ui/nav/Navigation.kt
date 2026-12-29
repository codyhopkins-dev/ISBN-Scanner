package com.hopkins.isbnscanner.ui.nav

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hopkins.isbnscanner.ui.account.AccountScreen
import com.hopkins.isbnscanner.ui.bookinfo.BookInfoScreen
import com.hopkins.isbnscanner.ui.components.BookCard
import com.hopkins.isbnscanner.ui.scan.HomeScreen
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import com.hopkins.isbnscanner.R
import com.hopkins.isbnscanner.ui.library.LibraryScreen

@Composable
fun Navigation() {
    val backStack = rememberNavBackStack(Scan)
    val currentItem = backStack.lastOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        text = "My Cool App"
                    )
                },
                navigationIcon = {
                    if (currentItem !in bottomBarItems.map { it.key })
                    IconButton(onClick = { backStack.removeLastOrNull() } ) {
                        Icon(
                            painter = painterResource(R.drawable.back),
                            contentDescription = "Go Back",
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (currentItem in bottomBarItems.map { it.key }) {
                NavigationBar {
                    bottomBarItems.forEach { item ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    painter = painterResource(
                                        if (currentItem == item.key) item.selectedIcon else item.unselectedIcon
                                    ),
                                    contentDescription = item.key.toString()
                                )
                            },
                            selected = currentItem == item.key,
                            onClick = {
                                backStack.clear()
                                if (item.key != Scan) {
                                    backStack.add(Scan)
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
            },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<Scan> {
                    HomeScreen(
                        scannerEnabled = currentItem == Scan,
                        onIsbnScanned = { isbn ->
                            backStack.add(BookInfo(isbn))
                        }
                    )
                }
                entry<BookInfo> { key ->
                    BookInfoScreen(key.isbn)
                }
                entry<Account> {
                    AccountScreen(
                        onForgotPasswordClick = {},
                        onSignUpClick = {}
                    )
                }
                entry<Library> {
                    LibraryScreen(
                        onCheckSellPrice = { isbn ->
                            backStack.add(BookInfo(isbn))
                        }
                    )
                }
            }
        )
    }
}