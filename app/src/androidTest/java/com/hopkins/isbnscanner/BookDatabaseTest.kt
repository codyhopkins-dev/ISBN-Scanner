package com.hopkins.isbnscanner

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hopkins.isbnscanner.data.room.BookDatabase
import com.hopkins.isbnscanner.data.room.dao.BookDao
import com.hopkins.isbnscanner.data.room.entity.AuthorEntity
import com.hopkins.isbnscanner.data.room.entity.BookEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertEquals

@RunWith(AndroidJUnit4::class)
class BookDatabaseTest {
    private lateinit var bookDao: BookDao
    private lateinit var db: BookDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder<BookDatabase>(context)
            .setDriver(BundledSQLiteDriver())
            .build()
        bookDao = db.bookDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun `Insert and delete book alongside a list of authors`() = runTest {
        // Given user scans and receives info from a book
        val book = BookEntity(
            bookIsbn = "1234567891234",
            title = "Harry Potter",
            bookImageUrl = "https://google.com"
        )
        val author = listOf(AuthorEntity(authorId = 1, name = "Cody"), AuthorEntity(authorId = 2, name = "Someone else"))

        // When the user adds the book to their library
        bookDao.insertBookWithAuthors(book, author)

        // Then
        val books = bookDao.getBooksWithAuthors().first()
        assertEquals(1, books.size)
        val returnedBook = books.first()
        assertEquals(book, returnedBook.book)
        assertEquals(author.first(), returnedBook.authors.first())
        assertEquals(author[1], returnedBook.authors[1])

        // "remove" book from user's library
        bookDao.deleteBookWithAuthors(book)
        // Verify that the book was deleted from the database
        assertEquals(0, bookDao.getBooksWithAuthors().first().size)
    }
}