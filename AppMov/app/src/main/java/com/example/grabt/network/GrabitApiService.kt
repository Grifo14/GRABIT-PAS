package com.example.grabt.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Retrofit interface mapping all 19 routes of our Laravel Web API
interface GrabitApiService {

    // Authentication
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    // Restaurants
    @GET("restaurants")
    suspend fun getRestaurants(): Response<List<RestaurantDto>>

    @GET("restaurants/{id}")
    suspend fun getRestaurantById(@Path("id") id: Int): Response<RestaurantDetailResponse>

    @GET("restaurants/{id}/products")
    suspend fun getRestaurantProducts(@Path("id") id: Int): Response<List<ProductDto>>

    // Products
    @POST("products")
    suspend fun createProduct(@Body request: CreateProductRequest): Response<ProductDto>

    @PUT("products/{id}/stock")
    suspend fun updateProductStock(
        @Path("id") id: Int,
        @Body request: UpdateStockRequest
    ): Response<ProductDto>

    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") id: Int): Response<MessageResponse>

    // Profiles & Promotions
    @GET("clients/{id}")
    suspend fun getClientById(@Path("id") id: Int): Response<ClientDto>

    @POST("clients/{id}/topup")
    suspend fun topUpClient(
        @Path("id") id: Int,
        @Body request: TopUpRequest
    ): Response<ClientDto>

    @GET("deliveries/{id}")
    suspend fun getDeliveryById(@Path("id") id: Int): Response<DeliveryDetailResponse>

    @GET("promotions")
    suspend fun getPromotions(): Response<List<PromotionDto>>

    // Orders
    @POST("orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<OrderDto>

    @GET("clients/{id}/orders")
    suspend fun getClientOrders(@Path("id") clientId: Int): Response<List<OrderDto>>

    @GET("restaurants/{id}/orders")
    suspend fun getRestaurantOrders(
        @Path("id") restaurantId: Int,
        @Query("status") status: String? = null
    ): Response<List<OrderDto>>

    @GET("deliveries/available-orders")
    suspend fun getAvailableDeliveryOrders(): Response<List<OrderDto>>

    @GET("deliveries/{id}/current-order")
    suspend fun getCurrentDeliveryOrder(@Path("id") deliveryId: Int): Response<OrderDto?>

    @PUT("orders/{id}/accept-delivery")
    suspend fun acceptDelivery(
        @Path("id") orderId: Int,
        @Body request: AcceptDeliveryRequest
    ): Response<OrderDto>

    @PUT("orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") orderId: Int,
        @Body request: UpdateOrderStatusRequest
    ): Response<OrderDto>
}