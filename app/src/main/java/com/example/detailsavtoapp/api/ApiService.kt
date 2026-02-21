package com.example.detailsavtoapp.api

import com.example.detailsavtoapp.api.model.auth.AuthResponse
import com.example.detailsavtoapp.api.model.auth.LoginRequest
import com.example.detailsavtoapp.api.model.auth.RegisterRequest
import com.example.detailsavtoapp.api.model.order.Order
import com.example.detailsavtoapp.api.model.order.OrderCreateRequest
import com.example.detailsavtoapp.api.model.order.OrderStatusUpdateRequest
import com.example.detailsavtoapp.api.model.product.Product
import com.example.detailsavtoapp.api.model.product.ProductCreateRequest
import com.example.detailsavtoapp.api.model.product.ProductUpdateRequest
import com.example.detailsavtoapp.api.model.shop.Shop
import com.example.detailsavtoapp.api.model.shop.ShopUpdateRequest
import com.example.detailsavtoapp.api.model.user.User
import com.example.detailsavtoapp.api.model.user.UserUpdateRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ============ Auth ============

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    // ============ Me (Profile) ============

    @GET("me")
    suspend fun getMe(): Response<User>

    @PUT("me")
    suspend fun updateMe(@Body request: UserUpdateRequest): Response<User>

    // ============ Shop ============

    @GET("shops/me")
    suspend fun getMyShop(): Response<Shop>

    @PUT("shops/me")
    suspend fun updateMyShop(@Body request: ShopUpdateRequest): Response<Shop>

    // ============ Products ============

    @GET("products")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("brand") brand: String? = null,
        @Query("model") model: String? = null,
        @Query("category") category: String? = null
    ): Response<List<Product>>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Long): Response<Product>

    @POST("products")
    suspend fun createProduct(@Body request: ProductCreateRequest): Response<Product>

    @PUT("products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Long,
        @Body request: ProductUpdateRequest
    ): Response<Product>

    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") id: Long): Response<Unit>

    // ============ Orders ============

    @GET("orders")
    suspend fun getOrders(): Response<List<Order>>

    @POST("orders")
    suspend fun createOrder(@Body request: OrderCreateRequest): Response<Order>

    @PUT("orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") id: Long,
        @Body request: OrderStatusUpdateRequest
    ): Response<Order>

    @GET("shops/me/orders")
    suspend fun getMyShopOrders(): Response<List<Order>>
}
