package com.hopkins.isbnscanner.ui.nav

import androidx.annotation.DrawableRes
import androidx.navigation3.runtime.NavKey
import com.hopkins.isbnscanner.R
import kotlinx.serialization.Serializable

@Serializable
data object Home : NavKey

@Serializable
data class BookInfo(val isbn: String) : NavKey

@Serializable
data object Library : NavKey

@Serializable
data object Account : NavKey

data class BottomItem(
    @DrawableRes val selectedIcon: Int,
    @DrawableRes val unselectedIcon: Int,
    val key: NavKey,
)

val bottomBarItems = listOf(
    BottomItem(
        selectedIcon = R.drawable.home_filled,
        unselectedIcon = R.drawable.home_24dp_666666_fill0_wght400_grad0_opsz24,
        key = Home,
    ),
    BottomItem(
        selectedIcon = R.drawable.book_filled,
        unselectedIcon = R.drawable.book_gray,
        key = Library,
    ),
    BottomItem(
        selectedIcon = R.drawable.account_filled,
        unselectedIcon = R.drawable.account_gray,
        key = Account,
    ),
)