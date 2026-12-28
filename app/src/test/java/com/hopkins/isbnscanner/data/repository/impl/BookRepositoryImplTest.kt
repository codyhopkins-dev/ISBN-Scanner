package com.hopkins.isbnscanner.data.repository.impl

import com.hopkins.isbnscanner.data.room.dao.BookDao
import com.hopkins.isbnscanner.data.room.entity.AuthorEntity
import com.hopkins.isbnscanner.data.room.entity.BookAuthorEntity
import com.hopkins.isbnscanner.data.room.entity.BookEntity
import com.hopkins.isbnscanner.data.room.entity.BookWithAuthors
import com.hopkins.isbnscanner.domain.BookInfo
import com.hopkins.isbnscanner.network.BooksApiService
import com.hopkins.isbnscanner.network.EbayApiService
import com.hopkins.isbnscanner.network.EbayListing
import com.hopkins.isbnscanner.network.EbaySoldItem
import com.hopkins.isbnscanner.network.OpenLibraryAuthor
import com.hopkins.isbnscanner.network.OpenLibraryBook
import com.hopkins.isbnscanner.network.OpenLibraryCover
import com.hopkins.isbnscanner.network.OpenLibraryIdentifiers
import com.hopkins.isbnscanner.ui.bookinfo.BookInfoUiState
import com.hopkins.isbnscanner.ui.bookinfo.EbayUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class BookRepositoryImplTest {

    private lateinit var fakeBookApi: FakeBooksApiService
    private lateinit var fakeEbayApi: FakeEbayApiService
    private lateinit var fakeBookDao: TestBookDao
    private lateinit var repository: BookRepositoryImpl

    @Before
    fun setUp() {
        fakeBookApi = FakeBooksApiService()
        fakeEbayApi = FakeEbayApiService()
        fakeBookDao = TestBookDao()
        repository = BookRepositoryImpl(
            bookApi = fakeBookApi,
            ebayApi = fakeEbayApi,
            bookDao = fakeBookDao
        )
    }

    // --- getBooksFromLibrary tests ---

    @Test
    fun getBooksFromLibrary_returnsMappedBookInfoList() = runBlocking {
        val bookEntity = BookEntity(
            bookIsbn = "9780134685991",
            title = "Effective Java",
            bookImageUrl = "https://example.com/cover.jpg"
        )
        val authors = listOf(AuthorEntity(authorId = 1, name = "Joshua Bloch"))
        val bookWithAuthors = BookWithAuthors(book = bookEntity, authors = authors)
        fakeBookDao.booksWithAuthorsFlow.value = listOf(bookWithAuthors)

        val result = repository.getBooksFromLibrary.first()

        assertEquals(1, result.size)
        val bookInfo = result.first()
        assertEquals("Effective Java", bookInfo.title)
        assertEquals("9780134685991", bookInfo.isbn13)
        assertEquals(listOf("Joshua Bloch"), bookInfo.authors)
        assertEquals("https://example.com/cover.jpg", bookInfo.bookImageUrl)
    }

    @Test
    fun getBooksFromLibrary_emptyLibrary_returnsEmptyList() = runBlocking {
        fakeBookDao.booksWithAuthorsFlow.value = emptyList()

        val result = repository.getBooksFromLibrary.first()

        assertTrue(result.isEmpty())
    }

    // --- getBookInfoByIsbn tests ---

    @Test
    fun getBookInfoByIsbn_success_returnsSuccessState() = runBlocking {
        val isbn = "9780134685991"
        val apiBook = OpenLibraryBook(
            title = "Effective Java",
            authors = listOf(OpenLibraryAuthor(name = "Joshua Bloch")),
            identifiers = OpenLibraryIdentifiers(
                isbn10 = listOf("0134685997"),
                isbn13 = listOf(isbn)
            ),
            cover = OpenLibraryCover(large = "https://example.com/large.jpg")
        )
        fakeBookApi.booksToReturn["ISBN:$isbn"] = apiBook

        val state = repository.getBookInfoByIsbn(isbn)

        assertTrue(state is BookInfoUiState.Success)
        val successState = state as BookInfoUiState.Success
        assertEquals("Effective Java", successState.book.title)
        assertEquals(isbn, successState.book.isbn13)
        assertEquals("0134685997", successState.book.isbn10)
        assertEquals(listOf("Joshua Bloch"), successState.book.authors)
        assertEquals("https://example.com/large.jpg", successState.book.bookImageUrl)
    }

    @Test
    fun getBookInfoByIsbn_notFound_returnsErrorStateWithNoSuchElementException() = runBlocking {
        val isbn = "0000000000000"

        val state = repository.getBookInfoByIsbn(isbn)

        assertTrue(state is BookInfoUiState.Error)
        val errorState = state as BookInfoUiState.Error
        assertTrue(errorState.e is NoSuchElementException)
        assertEquals("Book not found for ISBN: $isbn", errorState.e.message)
    }

    @Test
    fun getBookInfoByIsbn_apiThrowsException_returnsErrorState() = runBlocking {
        fakeBookApi.shouldThrowException = IOException("Network timeout")

        val state = repository.getBookInfoByIsbn("9780134685991")

        assertTrue(state is BookInfoUiState.Error)
        val errorState = state as BookInfoUiState.Error
        assertEquals("Network timeout", errorState.e.message)
    }

    // --- getPriceOfByIsbn tests ---

    @Test
    fun getPriceOfByIsbn_oddNumberOfItems_calculatesMedianAndReturnsSuccessState() = runBlocking {
        val items = listOf(
            createEbaySoldItem(price = 10.0),
            createEbaySoldItem(price = 30.0),
            createEbaySoldItem(price = 20.0)
        )
        fakeEbayApi.ebayListingToReturn = createEbayListing(items)

        val state = repository.getPriceOfByIsbn("9780134685991")

        assertTrue(state is EbayUiState.Success)
        val successState = state as EbayUiState.Success
        assertEquals("20.00", successState.price)
    }

    @Test
    fun getPriceOfByIsbn_evenNumberOfItems_calculatesAverageOfMiddlePricesAndReturnsSuccessState() = runBlocking {
        val items = listOf(
            createEbaySoldItem(price = 40.0),
            createEbaySoldItem(price = 10.0),
            createEbaySoldItem(price = 30.0),
            createEbaySoldItem(price = 20.0)
        )
        fakeEbayApi.ebayListingToReturn = createEbayListing(items)

        val state = repository.getPriceOfByIsbn("9780134685991")

        assertTrue(state is EbayUiState.Success)
        val successState = state as EbayUiState.Success
        assertEquals("25.00", successState.price)
    }

    @Test
    fun getPriceOfByIsbn_singleItem_returnsItsPrice() = runBlocking {
        val items = listOf(createEbaySoldItem(price = 15.5))
        fakeEbayApi.ebayListingToReturn = createEbayListing(items)

        val state = repository.getPriceOfByIsbn("9780134685991")

        assertTrue(state is EbayUiState.Success)
        val successState = state as EbayUiState.Success
        assertEquals("15.50", successState.price)
    }

    @Test
    fun getPriceOfByIsbn_noItems_returnsZeroPrice() = runBlocking {
        fakeEbayApi.ebayListingToReturn = createEbayListing(emptyList())

        val state = repository.getPriceOfByIsbn("9780134685991")

        assertTrue(state is EbayUiState.Success)
        val successState = state as EbayUiState.Success
        assertEquals("0.00", successState.price)
    }

    @Test
    fun getPriceOfByIsbn_apiThrowsException_returnsErrorState() = runBlocking {
        fakeEbayApi.shouldThrowException = IOException("Ebay API unavailable")

        val state = repository.getPriceOfByIsbn("9780134685991")

        assertTrue(state is EbayUiState.Error)
        val errorState = state as EbayUiState.Error
        assertEquals("Ebay API unavailable", errorState.e.message)
    }

    // --- saveBookToLibrary tests ---

    @Test
    fun saveBookToLibrary_withAuthors_callsDaoInsertBookWithAuthors() = runBlocking {
        val bookInfo = BookInfo(
            title = "Clean Code",
            isbn13 = "9780132350884",
            authors = listOf("Robert C. Martin"),
            bookImageUrl = "https://example.com/cleancode.jpg"
        )

        repository.saveBookToLibrary(bookInfo)

        assertEquals(1, fakeBookDao.insertedBooksWithAuthors.size)
        val (savedBook, savedAuthors) = fakeBookDao.insertedBooksWithAuthors.first()
        assertEquals("9780132350884", savedBook.bookIsbn)
        assertEquals("Clean Code", savedBook.title)
        assertEquals("https://example.com/cleancode.jpg", savedBook.bookImageUrl)
        assertEquals(1, savedAuthors.size)
        assertEquals("Robert C. Martin", savedAuthors.first().name)
    }

    @Test
    fun saveBookToLibrary_nullAuthors_callsDaoWithEmptyAuthorsList() = runBlocking {
        val bookInfo = BookInfo(
            title = "Anonymous Book",
            isbn13 = "9781234567890",
            authors = null,
            bookImageUrl = "https://example.com/anon.jpg"
        )

        repository.saveBookToLibrary(bookInfo)

        assertEquals(1, fakeBookDao.insertedBooksWithAuthors.size)
        val (_, savedAuthors) = fakeBookDao.insertedBooksWithAuthors.first()
        assertTrue(savedAuthors.isEmpty())
    }

    @Test
    fun saveBookToLibrary_daoThrowsException_handlesExceptionGracefully() = runBlocking {
        fakeBookDao.shouldThrowExceptionOnInsert = true
        val bookInfo = BookInfo(
            title = "Failing Book",
            isbn13 = "9781111111111",
            authors = listOf("Author"),
            bookImageUrl = "https://example.com/fail.jpg"
        )

        // Should not throw exception
        repository.saveBookToLibrary(bookInfo)
    }

    // --- removeBookFromLibrary tests ---

    @Test
    fun removeBookFromLibrary_success_callsDaoDeleteBookWithAuthors() = runBlocking {
        val bookEntity = BookEntity(
            bookIsbn = "9780132350884",
            title = "Clean Code",
            bookImageUrl = "https://example.com/cleancode.jpg"
        )

        repository.removeBookFromLibrary(bookEntity)

        assertEquals(1, fakeBookDao.deletedBooksWithAuthors.size)
        assertEquals(bookEntity, fakeBookDao.deletedBooksWithAuthors.first())
    }

    @Test
    fun removeBookFromLibrary_daoThrowsException_handlesExceptionGracefully() = runBlocking {
        fakeBookDao.shouldThrowExceptionOnDelete = true
        val bookEntity = BookEntity(
            bookIsbn = "9780132350884",
            title = "Clean Code",
            bookImageUrl = "https://example.com/cleancode.jpg"
        )

        // Should not throw exception
        repository.removeBookFromLibrary(bookEntity)
    }

    // --- getBookByIsbn tests ---

    @Test
    fun getBookByIsbn_returnsFlowFromDao() = runBlocking {
        val expectedBook = BookEntity(
            bookIsbn = "9780134685991",
            title = "Effective Java",
            bookImageUrl = "https://example.com/cover.jpg"
        )
        fakeBookDao.singleBookFlow.value = expectedBook

        val result = repository.getBookByIsbn("9780134685991").first()

        assertEquals(expectedBook, result)
    }

    // --- Helper creation functions ---

    private fun createEbaySoldItem(price: Double): EbaySoldItem {
        return EbaySoldItem(
            itemId = "12345",
            title = "Test Book",
            price = price,
            usSale = true
        )
    }

    private fun createEbayListing(items: List<EbaySoldItem>): EbayListing {
        return EbayListing(
            ok = true,
            query = "9780134685991",
            page = 1,
            ms = 100L,
            noResults = items.isEmpty(),
            count = items.size,
            nextPage = false,
            days = 90,
            size = 50,
            source = "test",
            cached = false,
            cachedAgeSeconds = 0L,
            items = items
        )
    }
}

class FakeBooksApiService : BooksApiService {
    val booksToReturn = mutableMapOf<String, OpenLibraryBook>()
    var shouldThrowException: Exception? = null

    override suspend fun getBook(
        bibkeys: String,
        format: String,
        jscmd: String
    ): Map<String, OpenLibraryBook> {
        shouldThrowException?.let { throw it }
        return booksToReturn
    }
}

class FakeEbayApiService : EbayApiService {
    var ebayListingToReturn: EbayListing? = null
    var shouldThrowException: Exception? = null

    override suspend fun getPriceOfBookByIsbn(
        isbn: String,
        days: Int,
        bestOffer: Int,
        header: String
    ): EbayListing {
        shouldThrowException?.let { throw it }
        return ebayListingToReturn ?: EbayListing(
            ok = true,
            query = isbn,
            page = 1,
            ms = 0L,
            noResults = true,
            count = 0,
            nextPage = false,
            days = 90,
            size = 50,
            source = "test",
            cached = false,
            cachedAgeSeconds = 0L,
            items = emptyList()
        )
    }
}

class TestBookDao : BookDao {
    val booksWithAuthorsFlow = MutableStateFlow<List<BookWithAuthors>>(emptyList())
    val singleBookFlow = MutableStateFlow<BookEntity?>(null)

    val insertedBooksWithAuthors = mutableListOf<Pair<BookEntity, List<AuthorEntity>>>()
    val deletedBooksWithAuthors = mutableListOf<BookEntity>()

    var shouldThrowExceptionOnInsert = false
    var shouldThrowExceptionOnDelete = false

    override suspend fun insertBook(book: BookEntity) {}
    override suspend fun insertAuthor(author: AuthorEntity): Long = 1L
    override suspend fun insertBookAuthor(bookAuthor: BookAuthorEntity) {}
    override suspend fun getAuthorIdByName(name: String): Int = 1
    override suspend fun deleteBookAuthors(bookIsbn: String) {}

    override fun getBookByIsbn(bookIsbn: String): Flow<BookEntity?> = singleBookFlow

    override suspend fun deleteBook(book: BookEntity) {}

    override suspend fun deleteBookWithAuthors(book: BookEntity) {
        if (shouldThrowExceptionOnDelete) {
            throw RuntimeException("Database error during delete")
        }
        deletedBooksWithAuthors.add(book)
    }

    override suspend fun insertBookWithAuthors(book: BookEntity, authors: List<AuthorEntity>) {
        if (shouldThrowExceptionOnInsert) {
            throw RuntimeException("Database error during insert")
        }
        insertedBooksWithAuthors.add(book to authors)
    }

    override fun getBooksWithAuthors(): Flow<List<BookWithAuthors>> = booksWithAuthorsFlow
}
