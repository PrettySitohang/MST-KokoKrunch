package com.example.mst_kokokrunch.data.api

import com.example.mst_kokokrunch.data.model.CartModel
import com.example.mst_kokokrunch.data.model.ReviewModel
import com.example.mst_kokokrunch.data.model.UserModel
import retrofit2.Response
import retrofit2.http.*

interface SupabaseApiService {

    // ================= 1. TABEL USERS (REGISTER) =================
    @Headers("Accept-Profile: BPM_cococrunch")
    @GET("users")
    suspend fun getUsers(): List<UserModel>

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
}