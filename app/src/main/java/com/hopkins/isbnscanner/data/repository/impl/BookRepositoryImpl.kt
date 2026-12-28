package com.hopkins.isbnscanner.data.repository.impl

import com.hopkins.isbnscanner.data.repository.BookRepository
import com.hopkins.isbnscanner.data.room.dao.BookDao
import com.hopkins.isbnscanner.data.room.entity.AuthorEntity
import com.hopkins.isbnscanner.data.room.entity.BookEntity
import com.hopkins.isbnscanner.domain.BookInfo
import com.hopkins.isbnscanner.domain.toBookInfo
import com.hopkins.isbnscanner.network.BooksApiService
import com.hopkins.isbnscanner.network.EbayApiService
import com.hopkins.isbnscanner.ui.bookinfo.BookInfoUiState
import com.hopkins.isbnscanner.ui.bookinfo.EbayUiState
import com.hopkins.isbnscanner.util.normalizeIsbn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

class BookRepositoryImpl @Inject constructor(
    private val bookApi: BooksApiService,
    private val ebayApi: EbayApiService,
    private val bookDao: BookDao,
): BookRepository {
    override val getBooksFromLibrary: Flow<List<BookInfo>> = bookDao.getBooksWithAuthors()
        .map { list -> list.map { it.toBookInfo() } }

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

    override suspend fun saveBookToLibrary(book: BookInfo) {
        withContext(Dispatchers.IO) {
            try {

                val bookEntity = BookEntity(
                    bookIsbn = book.isbn13!!.normalizeIsbn(),
                    title = book.title,
                    bookImageUrl = book.bookImageUrl.toString()
                )
                val authors: List<AuthorEntity> = book.authors?.map { AuthorEntity(name = it) }
                    ?: emptyList()

                bookDao.insertBookWithAuthors(
                    book = bookEntity,
                    authors = authors
                )
                Timber.i("Saved ${book.title} to library")
            } catch (e: Exception) {
                Timber.e("Error saving book: ${e.message}")
            }
        }
    }

    override suspend fun removeBookFromLibrary(book: BookEntity) {
        withContext(Dispatchers.IO) {
            try {
                bookDao.deleteBookWithAuthors(book)
            } catch (e: Exception) {
                Timber.e("Error removing book from library: ${e.message}")
            }
        }
    }

    override fun getBookByIsbn(isbn: String): Flow<BookEntity?> = bookDao.getBookByIsbn(isbn)
}

class BookRepositoryFake(override val getBooksFromLibrary: Flow<List<BookInfo>>,
) : BookRepository {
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

    override suspend fun saveBookToLibrary(book: BookInfo) {

    }

    override suspend fun removeBookFromLibrary(book: BookEntity) {
        TODO("Not yet implemented")
    }

    override fun getBookByIsbn(isbn: String): Flow<BookEntity?> {
        TODO("Not yet implemented")
    }

}