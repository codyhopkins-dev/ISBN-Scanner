package com.hopkins.isbnscanner.data.room

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.hopkins.isbnscanner.data.room.dao.BookDao
import com.hopkins.isbnscanner.data.room.entity.AuthorEntity
import com.hopkins.isbnscanner.data.room.entity.BookAuthorEntity
import com.hopkins.isbnscanner.data.room.entity.BookEntity

@Database(entities = [AuthorEntity::class, BookAuthorEntity::class, BookEntity::class], version = 1)
abstract class BookDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}