package com.hopkins.isbnscanner.data.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.hopkins.isbnscanner.data.room.BookDatabase
import com.hopkins.isbnscanner.data.room.dao.BookDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class RoomModule {
    @Provides
    @Singleton
    fun provideRoomDatabase(
        @ApplicationContext context: Context,
    ): BookDatabase = Room.databaseBuilder<BookDatabase>(context, "book-db")
        .setDriver(AndroidSQLiteDriver())
        .build()

    @Provides
    @Singleton
    fun provideBookDao(
        database: BookDatabase,
    ): BookDao = database.bookDao()
}