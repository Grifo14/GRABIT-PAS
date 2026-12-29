package com.example.grabt.view.client

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.grabt.network.ClientDto
import com.example.grabt.network.CreateOrderItemRequest
import com.example.grabt.network.CreateOrderRequest
import com.example.grabt.network.RetrofitClient
import com.example.grabt.viewmodel.CartItem
import com.example.grabt.viewmodel.CartViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CartScreen(
    navController: NavController,
    cartViewModel: CartViewModel,
    clientId: Int
) {
    val context = LocalContext.current
    val cartItems by cartViewModel.cartItems.collectAsState()
    val subtotal = cartViewModel.getSubtotal()
    var client by remember { mutableStateOf<ClientDto?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    // Fetch current client balance from Laravel Web API
    LaunchedEffect(clientId) {
        if (clientId > 0) {
            try {
                val response = RetrofitClient.api.getClientById(clientId)
                if (response.isSuccessful && response.body() != null) {
                    client = response.body()
                }
            } catch (_: Exception) { }
        }
    }

    CartScreenContent(
        cartItems = cartItems,
        subtotal = subtotal,
        availableBalance = client?.balance ?: 0.0,
        isSubmitting = isSubmitting,
        onBackClick = { navController.popBackStack() },
        onRemoveItem = { id -> cartViewModel.removeItem(id) },
        onCheckout = {
            if (cartItems.isEmpty()) {
                Toast.makeText(context, "O teu carrinho está vazio!", Toast.LENGTH_SHORT).show()
                return@CartScreenContent
            }

            if ((client?.balance ?: 0.0) < subtotal) {
                Toast.makeText(context, "Saldo insuficiente! Vai ao Perfil carregar a tua carteira.", Toast.LENGTH_LONG).show()
                return@CartScreenContent
            }

            isSubmitting = true
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    val request = CreateOrderRequest(
                        clientId = clientId,
                        restaurantId = cartItems.first().restauranteId,
                        items = cartItems.map { item ->
                            CreateOrderItemRequest(productId = item.id, quantity = item.quantidade)
                        }
                    )

                    // Send order to Laravel API (deducts stock and wallet balance in MySQL)
                    val response = RetrofitClient.api.createOrder(request)
                    withContext(Dispatchers.Main) {
                        isSubmitting = false
                        if (response.isSuccessful) {
                            cartViewModel.clearCart()
                            Toast.makeText(context, "Pagamento aprovado! O restaurante já recebeu o pedido.", Toast.LENGTH_LONG).show()
                            navController.navigate("client_home") { popUpTo(0) }
                        } else {
                            Toast.makeText(context, "Erro ao finalizar pedido (verifica saldo/stock).", Toast.LENGTH_LONG).show()
                        }
                    }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) {
                        isSubmitting = false
                        Toast.makeText(context, "Erro ao ligar ao servidor Laravel.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    )
}

@Composable
fun CartScreenContent(
    cartItems: List<CartItem>,
    subtotal: Double,
    availableBalance: Double,
    isSubmitting: Boolean = false,
    onBackClick: () -> Unit,
    onRemoveItem: (Int) -> Unit,
    onCheckout: () -> Unit
) {
    val backgroundColor = Color(0xFFEBE4CF)
    val darkColor = Color(0xFF262630)
    val cardColor = Color(0xFFDBCB9E)
    val actionRed = Color(0xFFD32F2F)

    Scaffold(
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(backgroundColor)
                    .border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .padding(24.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtotal", fontWeight = FontWeight.Bold, color = darkColor, fontSize = 16.sp)
                    Text(String.format("%.2f €", subtotal), fontWeight = FontWeight.Bold, color = darkColor, fontSize = 16.sp)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = darkColor, thickness = 2.dp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total a Pagar", fontWeight = FontWeight.ExtraBold, color = darkColor, fontSize = 20.sp)
                    Text(String.format("%.2f €", subtotal), fontWeight = FontWeight.ExtraBold, color = actionRed, fontSize = 20.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Saldo na Carteira: ${String.format("%.2f €", availableBalance)}",
                    fontWeight = FontWeight.Medium,
                    color = darkColor.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    modifier = Modifier.align(Alignment.End)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    enabled = !isSubmitting,
                    onClick = onCheckout,
                    colors = ButtonDefaults.buttonColors(containerColor = actionRed),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(60.dp).border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(16.dp))
                ) {
                    Text(if (isSubmitting) "A ENVIAR..." else "FINALIZAR PEDIDO", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().background(backgroundColor).padding(innerPadding).padding(horizontal = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(40.dp).background(cardColor, shape = RoundedCornerShape(12.dp)).border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(12.dp))
                ) {
                    Text("<", fontWeight = FontWeight.Bold, color = darkColor, fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = "O Teu Pedido", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = darkColor)
            }

            if (cartItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("O teu carrinho está vazio...", fontWeight = FontWeight.Bold, color = darkColor.copy(alpha = 0.6f))
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(cartItems) { item ->
                        CartItemCard(
                            item = item,
                            cardColor = cardColor,
                            darkColor = darkColor,
                            onRemove = { onRemoveItem(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemCard(item: CartItem, cardColor: Color, darkColor: Color, onRemove: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(cardColor, shape = RoundedCornerShape(20.dp)).border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(20.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(Color(0xFFEBE4CF), shape = RoundedCornerShape(10.dp)).border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "${item.quantidade}x", fontWeight = FontWeight.ExtraBold, color = darkColor, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.nome, fontWeight = FontWeight.ExtraBold, color = darkColor, fontSize = 16.sp)
            Text(text = String.format("%.2f €", item.precoUnitario * item.quantidade), fontWeight = FontWeight.Bold, color = darkColor.copy(alpha = 0.7f), fontSize = 14.sp)
        }

        IconButton(onClick = onRemove) {
            Text("X", fontWeight = FontWeight.ExtraBold, color = Color(0xFFD32F2F), fontSize = 20.sp)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CartScreenPreview() {
    val mockItems = listOf(
        CartItem(id = 1, restauranteId = 1, nome = "Menu Big Mac", precoUnitario = 7.50, quantidade = 2),
        CartItem(id = 2, restauranteId = 1, nome = "Batatas Fritas", precoUnitario = 2.80, quantidade = 1)
    )
    CartScreenContent(
        cartItems = mockItems,
        subtotal = 17.80,
        availableBalance = 25.00,
        onBackClick = {},
        onRemoveItem = {},
        onCheckout = {}
    )
}
