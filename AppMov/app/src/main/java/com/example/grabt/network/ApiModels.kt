package com.example.grabt.network

import com.google.gson.annotations.SerializedName

// ============================================================================
// Response Models (JSON received from Laravel Web API)
// ============================================================================

data class LocationDto(
    @SerializedName("Cod_Localidade") val id: Int = 0,
    @SerializedName("Distrito") val district: String = "",
    @SerializedName("Concelho") val city: String = "",
    @SerializedName("Rua") val street: String = "",
    @SerializedName("Cod_Postal") val postalCode: String = ""
)

data class LoginDto(
    @SerializedName("Cod_Login") val id: Int = 0,
    @SerializedName("Firebase_UID") val firebaseUid: String? = null,
    @SerializedName("Username") val email: String = "",
    @SerializedName("FLG_User") val role: String = ""
)

data class ClientDto(
    @SerializedName("Cod_Cliente") val id: Int = 0,
    @SerializedName("Nome") val name: String = "",
    @SerializedName("Saldo") val balance: Double = 0.0,
    @SerializedName("Cod_Localidade") val locationId: Int = 0,
    @SerializedName("Cod_Login") val loginId: Int = 0,
    @SerializedName("location") val location: LocationDto? = null,
    @SerializedName("login") val login: LoginDto? = null
)

data class RestaurantDto(
    @SerializedName("Cod_Empresa") val id: Int = 0,
    @SerializedName("Nome") val name: String = "",
    @SerializedName("Saldo") val balance: Double = 0.0,
    @SerializedName("Rating") val rating: Double = 4.5,
    @SerializedName("Ativo") val isActive: Int = 1,
    @SerializedName("location") val location: LocationDto? = null,
    @SerializedName("login") val login: LoginDto? = null
)

data class RestaurantDetailResponse(
    @SerializedName("restaurant") val restaurant: RestaurantDto,
    @SerializedName("earnings") val earnings: Double = 0.0
)

data class DeliveryDto(
    @SerializedName("Cod_Estafeta") val id: Int = 0,
    @SerializedName("Nome") val name: String = "",
    @SerializedName("Saldo") val balance: Double = 0.0,
    @SerializedName("Veiculo") val vehicle: String = "",
    @SerializedName("Telefone") val phone: String = "",
    @SerializedName("Ativo") val isActive: Int = 1,
    @SerializedName("login") val login: LoginDto? = null
)

data class DeliveryDetailResponse(
    @SerializedName("delivery") val delivery: DeliveryDto,
    @SerializedName("delivered_count") val deliveredCount: Int = 0,
    @SerializedName("earnings") val earnings: Double = 0.0
)

data class ProductDto(
    @SerializedName("Cod_Produto") val id: Int = 0,
    @SerializedName("Cod_Empresa") val restaurantId: Int = 0,
    @SerializedName("Nome") val name: String = "",
    @SerializedName("Descricao") val description: String? = "",
    @SerializedName("Stock") val stock: Int = 0,
    @SerializedName("Preco_Unitario") val price: Double = 0.0,
    @SerializedName("Ativo") val isActive: Int = 1
)

data class OrderItemDto(
    @SerializedName("Cod_Detalhe") val id: Int = 0,
    @SerializedName("Cod_Pedido") val orderId: Int = 0,
    @SerializedName("Cod_Produto") val productId: Int? = null,
    @SerializedName("Nome_Produto") val productName: String = "",
    @SerializedName("Quantidade") val quantity: Int = 0,
    @SerializedName("Preco_Na_Hora") val unitPrice: Double = 0.0
)

data class OrderDto(
    @SerializedName("Cod_Pedido") val id: Int = 0,
    @SerializedName("Data_Hora") val orderedAt: String? = null,
    @SerializedName("Valor_Total") val totalPrice: Double = 0.0,
    @SerializedName("Estado") val status: String = "Pendente",
    @SerializedName("Cod_Cliente") val clientId: Int = 0,
    @SerializedName("Cod_Empresa") val restaurantId: Int = 0,
    @SerializedName("Cod_Estafeta") val deliveryId: Int? = null,
    @SerializedName("restaurant") val restaurant: RestaurantDto? = null,
    @SerializedName("client") val client: ClientDto? = null,
    @SerializedName("items") val items: List<OrderItemDto> = emptyList()
)

data class PromotionDto(
    @SerializedName("Cod_Promocao") val id: Int = 0,
    @SerializedName("Cod_Empresa") val restaurantId: Int = 0,
    @SerializedName("Titulo") val title: String = "",
    @SerializedName("Desconto_Percentagem") val discountPercent: Int = 0,
    @SerializedName("Ativa") val isActive: Int = 1,
    @SerializedName("restaurant") val restaurant: RestaurantDto? = null
)

data class AuthResponse(
    @SerializedName("Cod_Login") val loginId: Int = 0,
    @SerializedName("FLG_User") val role: String = "",
    @SerializedName("Username") val email: String = "",
    @SerializedName("Firebase_UID") val firebaseUid: String? = null,
    @SerializedName("profile_id") val profileId: Int? = null
)

data class MessageResponse(
    @SerializedName("message") val message: String = ""
)

// ============================================================================
// Request Models (JSON sent from Android to Laravel Web API)
// ============================================================================

data class LoginRequest(
    @SerializedName("Firebase_UID") val firebaseUid: String? = null,
    @SerializedName("Username") val email: String? = null,
    @SerializedName("PassUser") val password: String? = null
)

data class RegisterRequest(
    @SerializedName("FLG_User") val role: String,
    @SerializedName("Nome") val name: String,
    @SerializedName("Username") val email: String,
    @SerializedName("PassUser") val password: String,
    @SerializedName("Firebase_UID") val firebaseUid: String,
    @SerializedName("Distrito") val district: String? = null,
    @SerializedName("Concelho") val city: String? = null,
    @SerializedName("Rua") val street: String? = null,
    @SerializedName("Cod_Postal") val postalCode: String? = null,
    @SerializedName("Veiculo") val vehicle: String? = null,
    @SerializedName("Telefone") val phone: String? = null
)

data class CreateProductRequest(
    @SerializedName("Cod_Empresa") val restaurantId: Int,
    @SerializedName("Nome") val name: String,
    @SerializedName("Descricao") val description: String,
    @SerializedName("Preco_Unitario") val price: Double,
    @SerializedName("Stock") val stock: Int
)

data class UpdateStockRequest(
    @SerializedName("Stock") val stock: Int
)

data class TopUpRequest(
    @SerializedName("amount") val amount: Double
)

data class CreateOrderItemRequest(
    @SerializedName("Cod_Produto") val productId: Int,
    @SerializedName("Quantidade") val quantity: Int
)

data class CreateOrderRequest(
    @SerializedName("Cod_Cliente") val clientId: Int,
    @SerializedName("Cod_Empresa") val restaurantId: Int,
    @SerializedName("items") val items: List<CreateOrderItemRequest>
)

data class AcceptDeliveryRequest(
    @SerializedName("Cod_Estafeta") val deliveryId: Int
)

data class UpdateOrderStatusRequest(
    @SerializedName("Estado") val status: String
)