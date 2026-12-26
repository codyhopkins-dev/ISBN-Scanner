package com.hopkins.isbnscanner.data.room.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "author",
    indices = [Index(value = ["name"], unique = true)]
)
data class AuthorEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo("author_id")
    val authorId: Int = 0,

    val name: String,
)
