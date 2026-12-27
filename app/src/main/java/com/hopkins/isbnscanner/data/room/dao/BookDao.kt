package com.hopkins.isbnscanner.data.room.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.hopkins.isbnscanner.data.room.entity.AuthorEntity
import com.hopkins.isbnscanner.data.room.entity.BookAuthorEntity
import com.hopkins.isbnscanner.data.room.entity.BookEntity
import com.hopkins.isbnscanner.data.room.entity.BookWithAuthors
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBook(book: BookEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAuthor(author: AuthorEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBookAuthor(bookAuthor: BookAuthorEntity)

    @Query("SELECT author_id FROM author WHERE name = :name")
    suspend fun getAuthorIdByName(name: String): Int

    @Query("DELETE FROM book_author WHERE book_isbn = :bookIsbn")
    suspend fun deleteBookAuthors(bookIsbn: String)
    @Query("SELECT * FROM book WHERE book_isbn = :bookIsbn")
    fun getBookByIsbn(bookIsbn: String): Flow<BookEntity?>

    @Delete
    suspend fun deleteBook(book: BookEntity)

    @Transaction
    suspend fun deleteBookWithAuthors(book: BookEntity) {
        deleteBook(book)
        deleteBookAuthors(book.bookIsbn)
    }

    @Transaction
    suspend fun insertBookWithAuthors(
        book: BookEntity,
        authors: List<AuthorEntity>
    ) {
        insertBook(book)

        authors.forEach { author ->
            val rowId = insertAuthor(author)
            val authorId = if (rowId == -1L) {
                getAuthorIdByName(author.name)
            } else {
                rowId.toInt()
            }

            insertBookAuthor(
                BookAuthorEntity(
                    bookIsbn = book.bookIsbn,
                    authorId = authorId
                )
            )
        }
    }

    @Transaction
    @Query("select * from book")
    fun getBooksWithAuthors(): Flow<List<BookWithAuthors>>
}