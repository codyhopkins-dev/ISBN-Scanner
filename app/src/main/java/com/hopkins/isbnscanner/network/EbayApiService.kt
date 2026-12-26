package com.hopkins.isbnscanner.network

import com.hopkins.isbnscanner.BuildConfig
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface EbayApiService {
    @GET("v1/sold")
    suspend fun getPriceOfBookByIsbn(
        @Query("q") isbn: String,
        @Query("days") days: Int = 1025,
        @Query("best_offer") bestOffer: Int = 1,
        @Header("Authorization") header: String = "Bearer ${BuildConfig.ebayKey}"
    ): EbayListing
}