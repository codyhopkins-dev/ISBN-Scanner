package com.hopkins.isbnscanner.data.room.entity

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.Junction
import androidx.room3.Relation

@Entity(
    tableName = "book_author",
    primaryKeys = ["book_isbn", "author_id"],
    indices = [Index(value = ["author_id"])]
)
data class BookAuthorEntity(
    @ColumnInfo(name = "book_isbn")
    val bookIsbn: String,

    @ColumnInfo(name = "author_id")
    val authorId: Int,
)

data class BookWithAuthors(
    @Embedded
    val book: BookEntity,

    @Relation(
        parentColumns = ["book_isbn"],
        entityColumns = ["author_id"],
        associateBy = Junction(BookAuthorEntity::class)
    )

    val authors: List<AuthorEntity>
)