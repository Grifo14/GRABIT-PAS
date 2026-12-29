package com.example.grabt.view.client

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.grabt.R
import com.example.grabt.UserSession
import com.example.grabt.auth.AuthManager
import com.example.grabt.network.ClientDto
import com.example.grabt.network.RetrofitClient
import com.example.grabt.network.TopUpRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProfileScreen(navController: NavController, clientId: Int) {
    val backgroundColor = Color(0xFFEBE4CF)
    val darkColor = Color(0xFF262630)
    val cardColor = Color(0xFFDBCB9E)

    val selectedTab = 4
    var client by remember { mutableStateOf<ClientDto?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Load client profile and wallet balance from Laravel Web API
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

    // Add money to virtual wallet via Laravel API
    fun addBalance(amount: Double) {
        coroutineScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.api.topUpClient(clientId, TopUpRequest(amount))
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        client = response.body()
                        Toast.makeText(context, "+${amount.toInt()}€ adicionados à carteira!", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Erro ao ligar ao servidor.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = cardColor,
                modifier = Modifier.border(BorderStroke(2.dp, darkColor))
            ) {
                NavigationBarItem(
                    icon = { Icon(painter = painterResource(id = R.drawable.ic_home), contentDescription = "Início", tint = darkColor, modifier = Modifier.size(24.dp)) },
                    label = { Text("Início", color = darkColor, fontWeight = FontWeight.Bold) },
                    selected = selectedTab == 0,
                    onClick = { navController.navigate("client_home") },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor)
                )
                NavigationBarItem(
                    icon = { Icon(painter = painterResource(id = R.drawable.ic_food), contentDescription = "Restaurantes", tint = darkColor, modifier = Modifier.size(24.dp)) },
                    label = { Text("Locais", color = darkColor, fontWeight = FontWeight.Bold) },
                    selected = selectedTab == 1,
                    onClick = { navController.navigate("restaurant_list") },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor)
                )
                NavigationBarItem(
                    icon = { Icon(painter = painterResource(id = R.drawable.ic_promo), contentDescription = "Promoções", tint = darkColor, modifier = Modifier.size(24.dp)) },
                    label = { Text("Promo", color = darkColor, fontWeight = FontWeight.Bold) },
                    selected = selectedTab == 2,
                    onClick = { navController.navigate("promo_screen") },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor)
                )
                NavigationBarItem(
                    icon = { Icon(painter = painterResource(id = R.drawable.ic_delivery), contentDescription = "Pedidos", tint = darkColor, modifier = Modifier.size(24.dp)) },
                    label = { Text("Pedidos", color = darkColor, fontWeight = FontWeight.Bold) },
                    selected = selectedTab == 3,
                    onClick = { navController.navigate("orders_screen") },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor)
                )
                NavigationBarItem(
                    icon = { Icon(painter = painterResource(id = R.drawable.ic_profile), contentDescription = "Perfil", tint = darkColor, modifier = Modifier.size(24.dp)) },
                    label = { Text("Perfil", color = darkColor, fontWeight = FontWeight.Bold) },
                    selected = selectedTab == 4,
                    onClick = { },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "O Teu Perfil",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = darkColor,
                modifier = Modifier.padding(top = 32.dp, bottom = 24.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardColor, shape = RoundedCornerShape(20.dp))
                    .border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .background(backgroundColor, shape = CircleShape)
                        .border(BorderStroke(2.dp, darkColor), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_profile),
                        contentDescription = "Avatar",
                        tint = darkColor,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = client?.name ?: "A carregar...", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = darkColor)
                    Text(text = client?.login?.email ?: "...", fontSize = 14.sp, color = darkColor.copy(alpha = 0.8f), fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Carteira GRAB!T",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = darkColor,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardColor, shape = RoundedCornerShape(20.dp))
                    .border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(20.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Saldo Disponível", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = darkColor.copy(alpha = 0.8f))
                Text(
                    text = String.format("%.2f €", client?.balance ?: 0.0),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = darkColor,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AddBalanceBtn("+ 5€", darkColor, backgroundColor) { addBalance(5.0) }
                    AddBalanceBtn("+ 10€", darkColor, backgroundColor) { addBalance(10.0) }
                    AddBalanceBtn("+ 20€", darkColor, backgroundColor) { addBalance(20.0) }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            ProfileOptionRow(
                iconRes = R.drawable.ic_delivery,
                title = "Histórico de Pedidos",
                darkColor = darkColor,
                cardColor = cardColor,
                onClick = { navController.navigate("orders_screen") }
            )
            ProfileOptionRow(
                iconRes = R.drawable.ic_food,
                title = "Explorar Restaurantes",
                darkColor = darkColor,
                cardColor = cardColor,
                onClick = { navController.navigate("restaurant_list") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    // Sign out from Firebase Auth and clear local session
                    AuthManager.signOut()
                    UserSession.clear()
                    navController.navigate("initial_screen") { popUpTo(0) }
                },
                colors = ButtonDefaults.buttonColors(containerColor = darkColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(16.dp))
            ) {
                Text("TERMINAR SESSÃO", color = backgroundColor, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun AddBalanceBtn(text: String, darkColor: Color, textColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(darkColor, shape = RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = textColor, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
    }
}

@Composable
fun ProfileOptionRow(
    iconRes: Int,
    title: String,
    darkColor: Color,
    cardColor: Color,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .background(cardColor, shape = RoundedCornerShape(16.dp))
            .border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painter = painterResource(id = iconRes), contentDescription = null, tint = darkColor, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = darkColor, modifier = Modifier.weight(1f))
        Text("➔", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = darkColor)
    }
}
