package com.hopkins.isbnscanner.network.di

import com.hopkins.isbnscanner.network.BooksApiService
import com.hopkins.isbnscanner.network.EbayApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class RetrofitModule {
    @Provides
    @Named("OpenLibraryBaseUrl")
    fun provideBaseUrl(): String = "https://openlibrary.org/"

    @Provides
    @Named("EbayBaseUrl")
    fun provideEbayBaseUrl(): String = "https://api.compsapi.com"

    @Provides
    @Singleton
    @Named("EbayRetrofitClient")
    fun provideEbayRetrofitClient(
        @Named("EbayBaseUrl") baseUrl: String,
    ): Retrofit {
        val json = Json {
            ignoreUnknownKeys = true
        }

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }
    @Provides
    @Singleton
    @Named("OpenLibraryRetrofitClient")
    fun provideOpenLibraryRetrofitClient(
        @Named("OpenLibraryBaseUrl") baseUrl: String
    ): Retrofit {
        val json = Json {
            ignoreUnknownKeys = true
        }

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideBooksApiService(
       @Named("OpenLibraryRetrofitClient") retrofit: Retrofit
    ): BooksApiService {
        return retrofit.create(BooksApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideEbayApiService(
        @Named("EbayRetrofitClient") retrofit: Retrofit,
    ): EbayApiService {
        return retrofit.create(EbayApiService::class.java)
    }
}