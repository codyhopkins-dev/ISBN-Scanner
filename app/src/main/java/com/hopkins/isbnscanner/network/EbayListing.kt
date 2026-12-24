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

    @SerialName("total_sales")
    val totalSales: Double? = null,

    val format: String? = null,
    val bids: Int? = null,

    @SerialName("ended_at")
    val endedAt: String? = null,

    @SerialName("shipping_cost")
    val shippingCost: Double? = null,

    @SerialName("free_shipping_pct")
    val freeShippingPct: Double,

    val url: String? = null,
    val image: String? = null,

    @SerialName("us_sale")
    val usSale: Boolean,

    @SerialName("best_offer")
    val bestOffer: Boolean
)