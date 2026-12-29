package com.example.grabt.view.delivery

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.grabt.R
import com.example.grabt.network.AcceptDeliveryRequest
import com.example.grabt.network.OrderDto
import com.example.grabt.network.RestaurantDto
import com.example.grabt.network.RetrofitClient
import com.example.grabt.network.UpdateOrderStatusRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DeliveryHomeScreen(navController: NavController, deliveryId: Int) {
    var currentOrder by remember { mutableStateOf<OrderDto?>(null) }
    var availableOrders by remember { mutableStateOf<List<OrderDto>>(emptyList()) }
    var refreshTrigger by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    // Fetch courier's active delivery and available orders from Laravel Web API
    LaunchedEffect(deliveryId, refreshTrigger) {
        if (deliveryId > 0) {
            try {
                val currentRes = RetrofitClient.api.getCurrentDeliveryOrder(deliveryId)
                if (currentRes.isSuccessful) {
                    currentOrder = currentRes.body()
                }
                val availableRes = RetrofitClient.api.getAvailableDeliveryOrders()
                if (availableRes.isSuccessful && availableRes.body() != null) {
                    availableOrders = availableRes.body()!!
                }
            } catch (_: Exception) { }
        }
    }

    DeliveryHomeContent(
        currentOrder = currentOrder,
        availableOrders = availableOrders,
        onNavigateProfile = { navController.navigate("delivery_profile") },
        onAcceptOrder = { orderId ->
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    val response = RetrofitClient.api.acceptDelivery(orderId, AcceptDeliveryRequest(deliveryId))
                    if (response.isSuccessful) {
                        withContext(Dispatchers.Main) { refreshTrigger++ }
                    }
                } catch (_: Exception) { }
            }
        },
        onCompleteOrder = { orderId ->
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    val response = RetrofitClient.api.updateOrderStatus(orderId, UpdateOrderStatusRequest("Entregue"))
                    if (response.isSuccessful) {
                        withContext(Dispatchers.Main) { refreshTrigger++ }
                    }
                } catch (_: Exception) { }
            }
        }
    )
}

@Composable
fun DeliveryHomeContent(
    currentOrder: OrderDto?,
    availableOrders: List<OrderDto>,
    onNavigateProfile: () -> Unit,
    onAcceptOrder: (Int) -> Unit,
    onCompleteOrder: (Int) -> Unit
) {
    val backgroundColor = Color(0xFFEBE4CF)
    val darkColor = Color(0xFF262630)
    val cardColor = Color(0xFFDBCB9E)
    val actionRed = Color(0xFFD32F2F)
    val successGreen = Color(0xFF388E3C)

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = cardColor, modifier = Modifier.border(BorderStroke(2.dp, darkColor))) {
                NavigationBarItem(icon = { Icon(painter = painterResource(id = R.drawable.ic_delivery), contentDescription = "Painel", tint = darkColor, modifier = Modifier.size(24.dp)) }, label = { Text("Entregas", color = darkColor, fontWeight = FontWeight.Bold) }, selected = true, onClick = { }, colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor))
                NavigationBarItem(icon = { Icon(painter = painterResource(id = R.drawable.ic_profile), contentDescription = "Perfil", tint = darkColor, modifier = Modifier.size(24.dp)) }, label = { Text("Perfil", color = darkColor, fontWeight = FontWeight.Bold) }, selected = false, onClick = { onNavigateProfile() }, colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor))
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(backgroundColor).padding(innerPadding).padding(horizontal = 24.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Central Estafetas", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = darkColor)
                    Image(painter = painterResource(id = R.drawable.logo_grabit), contentDescription = "Logo", modifier = Modifier.size(48.dp))
                }
            }

            if (currentOrder != null) {
                item { Text("Entrega em Curso", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = actionRed, modifier = Modifier.padding(bottom = 16.dp)) }
                item {
                    val restName = currentOrder.restaurant?.name ?: "Restaurante #${currentOrder.restaurantId}"
                    val clientName = currentOrder.client?.name ?: "Cliente #${currentOrder.clientId}"
                    val clientAddress = currentOrder.client?.location?.let { "${it.street}, ${it.city}" } ?: ""

                    Column(modifier = Modifier.fillMaxWidth().background(cardColor, shape = RoundedCornerShape(20.dp)).border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(20.dp)).padding(24.dp)) {
                        Text(text = "Pedido #${currentOrder.id}", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = darkColor, modifier = Modifier.padding(bottom = 8.dp))
                        Text(text = "Recolha: $restName", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = darkColor.copy(alpha = 0.8f), modifier = Modifier.padding(bottom = 4.dp))
                        Text(text = "Cliente: $clientName", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = darkColor.copy(alpha = 0.8f), modifier = Modifier.padding(bottom = 4.dp))
                        if (clientAddress.isNotEmpty()) {
                            Text(text = "Morada: $clientAddress", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = darkColor.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 20.dp))
                        } else {
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        Button(onClick = { onCompleteOrder(currentOrder.id) }, colors = ButtonDefaults.buttonColors(containerColor = successGreen), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(60.dp).border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(16.dp))) {
                            Text("ENTREGA CONCLUÍDA", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                    }
                }
            } else {
                item { Text("A Aguardar Estafeta (${availableOrders.size})", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = darkColor, modifier = Modifier.padding(bottom = 16.dp)) }
                if (availableOrders.isEmpty()) {
                    item { Text("Não há entregas disponíveis de momento.", color = darkColor.copy(alpha = 0.6f), fontWeight = FontWeight.Bold) }
                } else {
                    items(availableOrders) { order ->
                        val restName = order.restaurant?.name ?: "Restaurante #${order.restaurantId}"
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).background(cardColor, shape = RoundedCornerShape(16.dp)).border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(16.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Pedido #${order.id}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = darkColor)
                                Text(text = restName, fontSize = 14.sp, color = darkColor.copy(alpha = 0.8f))
                            }
                            Button(onClick = { onAcceptOrder(order.id) }, colors = ButtonDefaults.buttonColors(containerColor = darkColor), shape = RoundedCornerShape(12.dp)) {
                                Text("ACEITAR", color = backgroundColor, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DeliveryHomeScreenWaitingPreview() {
    DeliveryHomeContent(
        currentOrder = null,
        availableOrders = listOf(
            OrderDto(id = 1, totalPrice = 14.50, status = "A Aguardar Estafeta", restaurant = RestaurantDto(name = "McDonald's"))
        ),
        onNavigateProfile = {},
        onAcceptOrder = {},
        onCompleteOrder = {}
    )
}
