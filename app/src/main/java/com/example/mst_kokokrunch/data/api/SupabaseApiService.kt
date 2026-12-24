package com.example.mst_kokokrunch.data.api

import com.example.mst_kokokrunch.data.model.CartModel
import com.example.mst_kokokrunch.data.model.OrderModel
import com.example.mst_kokokrunch.data.model.ProductModel
import com.example.mst_kokokrunch.data.model.ReviewModel
import com.example.mst_kokokrunch.data.model.UserModel
import retrofit2.Response
import retrofit2.http.*
import com.example.mst_kokokrunch.data.model.VarietasModel

interface SupabaseApiService {

    // ================= 1. TABEL USERS (REGISTER & LOGIN) =================
    @Headers("Accept-Profile: BPM_cococrunch")
    @GET("users")
    suspend fun getUsers(): List<UserModel>

    @Headers("Accept-Profile: BPM_cococrunch")
    @GET("users")
    suspend fun getUsersByEmail(
        @Query("email") emailFilter: String
    ): List<UserModel>

    @Headers("Accept-Profile: BPM_cococrunch")
    @GET("users")
    suspend fun getUsersByUsername(
        @Query("username") usernameFilter: String
    ): List<UserModel>

    @Headers("Content-Profile: BPM_cococrunch", "Prefer: return=representation")
    @POST("users")
    suspend fun registerUser(@Body user: UserModel): Response<List<UserModel>>

    // ================= 2. TABEL CART (CRUD 1) =================
    @Headers("Accept-Profile: BPM_cococrunch")
    @GET("cart?order=id.asc")
    suspend fun getCartItems(): List<CartModel>

    @Headers("Content-Profile: BPM_cococrunch", "Prefer: return=representation")
    @POST("cart")
    suspend fun addToCart(@Body item: CartModel): Response<List<CartModel>>

    @Headers("Content-Profile: BPM_cococrunch")
    @PATCH("cart")
    suspend fun updateCartQuantity(
        @Query("id") idFilter: String,
        @Body body: Map<String, Int>
    ): Response<Unit>

    @Headers("Content-Profile: BPM_cococrunch")
    @DELETE("cart")
    suspend fun deleteCartItem(@Query("id") idFilter: String): Response<Unit>

    @Headers("Content-Profile: BPM_cococrunch")
    @DELETE("cart")
    suspend fun clearAllCart(@Query("id") idFilter: String = "gt.0"): Response<Unit>

    // ================= 3. TABEL REVIEWS (CRUD 2) =================
    @Headers("Accept-Profile: BPM_cococrunch")
    @GET("reviews?order=id.desc")
    suspend fun getReviews(): List<ReviewModel>

    @Headers("Content-Profile: BPM_cococrunch", "Prefer: return=representation")
    @POST("reviews")
    suspend fun addReview(@Body review: ReviewModel): Response<List<ReviewModel>>

    @Headers("Content-Profile: BPM_cococrunch")
    @PATCH("reviews")
    suspend fun updateReview(
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: BPM_cococrunch")
    @DELETE("reviews")
    suspend fun deleteReview(@Query("id") idFilter: String): Response<Unit>

    // ================= 4. TABEL PRODUCTS (KATALOG & STOK) =================
    @Headers("Accept-Profile: BPM_cococrunch")
    @GET("products?order=id.asc")
    suspend fun getProducts(): List<ProductModel>

    @Headers("Content-Profile: BPM_cococrunch")
    @PATCH("products")
    suspend fun updateProductStock(
        @Query("id") idFilter: String,
        @Body body: Map<String, Int>
    ): Response<Unit>

    // ================= 5. TABEL ORDERS (CHECKOUT & PESANAN) =================
    @Headers("Accept-Profile: BPM_cococrunch")
    @GET("orders?order=id.desc")
    suspend fun getOrdersByStatus(
        @Query("status") statusFilter: String
    ): List<OrderModel>

    @Headers("Content-Profile: BPM_cococrunch", "Prefer: return=representation")
    @POST("orders")
    suspend fun createOrder(@Body order: OrderModel): Response<List<OrderModel>>

    @Headers("Content-Profile: BPM_cococrunch")
    @PATCH("orders")
    suspend fun updateOrderStatus(
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    // ================== 6. TABEL VARIETAS ==================
    @Headers("Accept-Profile: BPM_cococrunch")
    @GET("varietas?select=id,nama_varietas,deskripsi&order=id.asc")
    suspend fun getVarietas(): List<VarietasModel>


}