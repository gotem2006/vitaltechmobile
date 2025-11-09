package com.gotem2006.vitaltech.core.api

import android.content.Context
import com.gotem2006.vitaltech.core.net.PersistentCookieJar
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.Query

private const val BASE_URL = "http://api.vitalmeuble.online/"

/* -------- catalog -------- */

@Serializable
data class CatalogResponseDto(
    @SerialName("Products") val products: List<ProductDto> = emptyList()
)

@Serializable
data class ProductDto(
    @SerialName("ID") val id: Long,
    @SerialName("Title") val title: String,
    @SerialName("Price") val price: String,
    @SerialName("Amount") val amount: Int,
    @SerialName("Images") val images: List<ProductImageDto> = emptyList()
)

@Serializable
data class ProductImageDto(
    @SerialName("ID") val id: Long,
    @SerialName("ImageURL") val imageUrl: String
)

/* -------- cart -------- */

@Serializable
data class ProductIdBody(@SerialName("product_id") val productId: Long)

@Serializable
data class CartResponseDto(
    @SerialName("Cart") val cart: CartDto,
    @SerialName("TotalCost") val totalCost: String
)

@Serializable
data class CartDto(
    @SerialName("Items") val items: List<CartItemDto> = emptyList()
)

@Serializable
data class CartItemDto(
    @SerialName("EntityID") val entityId: Long,
    @SerialName("Title") val title: String,
    @SerialName("ImageUrl") val imageUrl: String? = null,
    @SerialName("Quantity") val quantity: Int,
    @SerialName("CostPerItem") val costPerItem: String,
    @SerialName("TotalCost") val totalCost: String,
    @SerialName("Status") val status: Int? = null,
    @SerialName("AvalivableQuantity") val availableQuantity: Int? = null, // да, с опечаткой как на бэке
    @SerialName("IsSelected") val isSelected: Boolean = false
)

/* -------- Retrofit -------- */

interface VitalService {
    // catalog
    @GET("client/v1/catalog")
    suspend fun getCatalog(
        @Query("category_id") categoryId: Int,
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): CatalogResponseDto

    // cart
    @GET("client/v1/cart")
    suspend fun getCart(): CartResponseDto

    @POST("client/v1/cart/item/add")
    suspend fun addToCart(@Body body: ProductIdBody)

    @PATCH("client/v1/cart/item/decrease")
    suspend fun decreaseFromCart(@Body body: ProductIdBody)

    @HTTP(method = "DELETE", path = "client/v1/cart/item/delete", hasBody = true)
    suspend fun deleteFromCart(@Body body: ProductIdBody)

    // NEW: toggle selection
    @PATCH("client/v1/cart/item/selection")
    suspend fun toggleSelection(@Body body: ProductIdBody)
}

object VitalApi {
    fun init(context: Context) {
        if (initialized) return

        val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
        val cookieJar = PersistentCookieJar(context)

        val client = OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .build()

        service = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(VitalService::class.java)

        initialized = true
    }

    lateinit var service: VitalService
        private set

    private var initialized = false
}
