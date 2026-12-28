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
import java.util.Locale
import javax.inject.Inject

class BookRepositoryImpl @Inject constructor(
    private val bookApi: BooksApiService,
    private val ebayApi: EbayApiService,
    private val bookDao: BookDao,
) : BookRepository {
    override val getBooksFromLibrary: Flow<List<BookInfo>> = bookDao.getBooksWithAuthors()
        .map { list -> list.map { it.toBookInfo() } }

    override suspend fun getBookInfoByIsbn(isbn: String): Result<BookInfo> = runCatching {
        val result = bookApi.getBook("ISBN:$isbn")
        val book: BookInfo = result["ISBN:$isbn"]?.toBookInfo()
            ?: throw NoSuchElementException("Book not found for ISBN: $isbn")
        book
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
                EbayUiState.Success(String.format(Locale.US, "%.2f", medianPrice))
            } catch (e: Exception) {
                EbayUiState.Error(e)
            }
        }
    }

    override suspend fun saveBookToLibrary(book: BookInfo) = runCatching {
        val rawIsbn = book.isbn13 ?: throw IllegalArgumentException("Book ISBN-13 is required")
        val bookEntity = BookEntity(
            bookIsbn = rawIsbn.normalizeIsbn(),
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
    }


    override suspend fun removeBookFromLibrary(bookIsbn: String) = runCatching {
        bookDao.deleteBookWithAuthors(bookIsbn)
        Timber.i("Removed with with isbn ${bookIsbn} from library")
    }

    override fun getBookByIsbn(isbn: String): Flow<BookEntity?> = bookDao.getBookByIsbn(isbn)
}

class BookRepositoryFake(
    override val getBooksFromLibrary: Flow<List<BookInfo>>,
) : BookRepository {
    override suspend fun getBookInfoByIsbn(isbn: String): Result<BookInfo> {
        return Result.success(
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

    override suspend fun saveBookToLibrary(book: BookInfo) = runCatching {

    }

    override suspend fun removeBookFromLibrary(bookIsbn: String) = runCatching {
        TODO("Not yet implemented")
    }

    override fun getBookByIsbn(isbn: String): Flow<BookEntity?> {
        TODO("Not yet implemented")
    }

}