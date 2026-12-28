package com.hopkins.isbnscanner.data.repository

import com.hopkins.isbnscanner.data.room.entity.BookEntity
import com.hopkins.isbnscanner.domain.BookInfo
import com.hopkins.isbnscanner.ui.bookinfo.BookInfoUiState
import com.hopkins.isbnscanner.ui.bookinfo.EbayUiState
import kotlinx.coroutines.flow.Flow
import kotlin.Result

interface BookRepository {
    /**
     * Retrieves detailed information for a book identified by its International Standard Book Number (ISBN).
     *
     * @param isbn The ISBN string used to look up the book's metadata.
     * @return A [Result<BookInfo>] representing the current state of the request and the retrieved book details.
     */
    suspend fun getBookInfoByIsbn(isbn: String): Result<BookInfo>
    /**
     * Fetches the median price for a book from eBay using its [isbn].
     *
     * @param isbn The International Standard Book Number of the book to look up.
     * @return An [EbayUiState] representing the result of the price fetch, including loading, success, or error states.
     */
    suspend fun getPriceOfByIsbn(isbn: String): EbayUiState
    /**
     * Saves the provided [BookInfo] to the local library database.
     *
     * @param book The [BookInfo] object containing the details of the book to persist.
     */
    suspend fun saveBookToLibrary(book: BookInfo): Result<Unit>

    /**
     * Removes a book from the local library database.
     *
     * @param book The [BookEntity] representing the book to be removed.
     */
    suspend fun removeBookFromLibrary(book: BookEntity): Result<Unit>

    /**
     * Retrieves a book from the local library database as a [Flow] based on its [isbn].
     *
     * @param isbn The International Standard Book Number of the book to retrieve.
     * @return A [Flow] emitting the [BookEntity] if it exists in the library, or null otherwise.
     */
    fun getBookByIsbn(isbn: String): Flow<BookEntity?>
    /**
     * A [Flow] that emits the complete list of [BookInfo] objects currently stored in the local library.
     *
     * This stream will automatically emit an updated list whenever books are added
     * to or removed from the database.
     */
    val getBooksFromLibrary: Flow<List<BookInfo>>
}