package com.hopkins.isbnscanner.data.repository.impl

import com.hopkins.isbnscanner.data.repository.BookRepository
import com.hopkins.isbnscanner.domain.BookInfo
import com.hopkins.isbnscanner.domain.toBookInfo
import com.hopkins.isbnscanner.network.BooksApiService
import com.hopkins.isbnscanner.network.EbayApiService
import com.hopkins.isbnscanner.ui.bookinfo.BookInfoUiState
import com.hopkins.isbnscanner.ui.bookinfo.EbayUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BookRepositoryImpl @Inject constructor(
    private val bookApi: BooksApiService,
    private val ebayApi: EbayApiService,
): BookRepository {
    override suspend fun getBookInfoByIsbn(isbn: String): BookInfoUiState {
        return withContext(Dispatchers.IO) {
            try {
                val result = bookApi.getBook("ISBN:$isbn")
                val book: BookInfo = result["ISBN:$isbn"]?.toBookInfo()
                    ?: return@withContext BookInfoUiState.Error(
                        NoSuchElementException("Book not found for ISBN: $isbn")
                    )
                BookInfoUiState.Success(book)
            } catch (e: Exception) {
                BookInfoUiState.Error(e)
            }
        }
    }

    override suspend fun getPriceOfByIsbn(isbn: String): EbayUiState {
        return withContext(Dispatchers.IO) {
            try {
                val result = ebayApi.getPriceOfBookByIsbn(isbn)
                val prices = result.items.map { it.price }.sorted()
                val size = prices.size
                val medianPrice = when {
                    size == 0 -> 0.0
                    size % 2 == 0 -> (prices[size / 2 - 1] + prices[size / 2]) / 2.0
                    else -> prices[size / 2]
                }
                EbayUiState.Success(String.format("%.2f", medianPrice))
            } catch (e: Exception) {
                EbayUiState.Error(e)
            }
        }
    }
}

class BookRepositoryFake : BookRepository {
    override suspend fun getBookInfoByIsbn(isbn: String): BookInfoUiState {
        return BookInfoUiState.Success(
            BookInfo(
                title = "Harry Potter",
                isbn13 = isbn,
                isbn10 = isbn,
                authors = listOf("Me", "You"),
            )
        )
    }

    override suspend fun getPriceOfByIsbn(isbn: String): EbayUiState {
        return EbayUiState.Success("5.55")
    }

}