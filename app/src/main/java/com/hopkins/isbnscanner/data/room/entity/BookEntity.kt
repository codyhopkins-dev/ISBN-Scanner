package com.hopkins.isbnscanner.data.room.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "book")
data class BookEntity(
    @PrimaryKey
    @ColumnInfo(name = "book_isbn")
    val bookIsbn: String,

    val title: String,

    @ColumnInfo(name = "book_image_url")
    val bookImageUrl: String
)
