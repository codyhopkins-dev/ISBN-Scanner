package com.hopkins.isbnscanner.data.di

import com.hopkins.isbnscanner.data.repository.AuthRepository
import com.hopkins.isbnscanner.data.repository.BookRepository
import com.hopkins.isbnscanner.data.repository.impl.AuthRepositoryImpl
import com.hopkins.isbnscanner.data.repository.impl.BookRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {
    @Singleton
    @Binds
    fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Singleton
    @Binds
    fun bindBookRepository(impl: BookRepositoryImpl): BookRepository
}