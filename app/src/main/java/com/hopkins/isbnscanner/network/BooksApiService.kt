package com.hopkins.isbnscanner.network

import retrofit2.http.GET
import retrofit2.http.Query

interface BooksApiService {
    @GET("api/books")
    suspend fun getBook(
        @Query("bibkeys") bibkeys: String,
        @Query("format") format: String = "json",
        @Query("jscmd") jscmd: String = "data"): Map<String, OpenLibraryBook>
}