package com.hopkins.isbnscanner.network
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
@Serializable
data class EbayListing(
    val ok: Boolean,
    val query: String,
    val page: Int,
    val ms: Long,

    @SerialName("no_results")
    val noResults: Boolean,

    val count: Int,

    @SerialName("next_page")
    val nextPage: Boolean,

    val days: Int,
    val size: Int,
    val source: String,

    val cached: Boolean,

    @SerialName("cached_age_s")
    val cachedAgeSeconds: Long,

    val site: String? = null,
    val hint: EbayHint? = null,

    @SerialName("count_before_filters")
    val countBeforeFilters: Int? = null,

    val items: List<EbaySoldItem> = emptyList()
)

@Serializable
data class EbaySoldItem(
    @SerialName("item_id")
    val itemId: String,

    val title: String,

    @SerialName("last_sold")
    val lastSold: String? = null,

    val price: Double,

    @SerialName("units_sold")
    val unitsSold: Int? = null,

    @SerialName("units_sold_lifetime")
    val unitsSoldLifetime: Int? = null,

    @SerialName("total_sales")
    val totalSales: Double? = null,

    val format: String? = null,
    val bids: Int? = null,

    @SerialName("ended_at")
    val endedAt: String? = null,

    @SerialName("shipping_cost")
    val shippingCost: Double? = null,

    @SerialName("free_shipping_pct")
    val freeShippingPct: Double? = null,

    val url: String? = null,
    val image: String? = null,

    @SerialName("us_sale")
    val usSale: Boolean,

    @SerialName("best_offer")
    val bestOffer: Boolean? = null,

    val condition: String? = null,
    val completed: Boolean? = null,

    @SerialName("best_offer_confidence")
    val bestOfferConfidence: String? = null,

    @SerialName("asking_price")
    val askingPrice: Double? = null,

    @SerialName("asking_gap_pct")
    val askingGapPct: Double? = null,

    @SerialName("price_was")
    val priceWas: Double? = null,

    @SerialName("native_price")
    val nativePrice: Double? = null,

    @SerialName("native_currency")
    val nativeCurrency: String? = null,

    @SerialName("native_price_estimated")
    val nativePriceEstimated: Boolean? = null,

    @SerialName("native_reason")
    val nativeReason: String? = null
)

@Serializable
data class EbayHint(
    val reason: String? = null,
    val detail: String? = null
)