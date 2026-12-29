package com.example.grabt.view.client

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.grabt.R
import com.example.grabt.network.PromotionDto
import com.example.grabt.network.RetrofitClient

@Composable
fun PromoScreen(navController: NavController) {
    val backgroundColor = Color(0xFFEBE4CF)
    val darkColor = Color(0xFF262630)
    val cardColor = Color(0xFFDBCB9E)
    val actionRed = Color(0xFFD32F2F)

    val selectedTab = 2
    var promotions by remember { mutableStateOf<List<PromotionDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Load active promotions from Laravel Web API
    LaunchedEffect(Unit) {
        try {
            val response = RetrofitClient.api.getPromotions()
            if (response.isSuccessful && response.body() != null) {
                promotions = response.body()!!
            }
        } catch (_: Exception) {
            // Keep empty list if server is unreachable
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = cardColor, modifier = Modifier.border(BorderStroke(2.dp, darkColor))) {
                NavigationBarItem(icon = { Icon(painter = painterResource(id = R.drawable.ic_home), contentDescription = "Início", tint = darkColor, modifier = Modifier.size(24.dp)) }, label = { Text("Início", color = darkColor, fontWeight = FontWeight.Bold) }, selected = selectedTab == 0, onClick = { navController.navigate("client_home") }, colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor))
                NavigationBarItem(icon = { Icon(painter = painterResource(id = R.drawable.ic_food), contentDescription = "Locais", tint = darkColor, modifier = Modifier.size(24.dp)) }, label = { Text("Locais", color = darkColor, fontWeight = FontWeight.Bold) }, selected = selectedTab == 1, onClick = { navController.navigate("restaurant_list") }, colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor))
                NavigationBarItem(icon = { Icon(painter = painterResource(id = R.drawable.ic_promo), contentDescription = "Promo", tint = darkColor, modifier = Modifier.size(24.dp)) }, label = { Text("Promo", color = darkColor, fontWeight = FontWeight.Bold) }, selected = selectedTab == 2, onClick = { }, colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor))
                NavigationBarItem(icon = { Icon(painter = painterResource(id = R.drawable.ic_delivery), contentDescription = "Pedidos", tint = darkColor, modifier = Modifier.size(24.dp)) }, label = { Text("Pedidos", color = darkColor, fontWeight = FontWeight.Bold) }, selected = selectedTab == 3, onClick = { navController.navigate("orders_screen") }, colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor))
                NavigationBarItem(icon = { Icon(painter = painterResource(id = R.drawable.ic_profile), contentDescription = "Perfil", tint = darkColor, modifier = Modifier.size(24.dp)) }, label = { Text("Perfil", color = darkColor, fontWeight = FontWeight.Bold) }, selected = selectedTab == 4, onClick = { navController.navigate("profile_screen") }, colors = NavigationBarItemDefaults.colors(indicatorColor = backgroundColor))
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
                text = "Ofertas Exclusivas",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = darkColor,
                modifier = Modifier.padding(top = 32.dp, bottom = 8.dp)
            )
            Text(
                text = "Os melhores descontos da GRAB!T",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = darkColor.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = darkColor)
                }
            } else if (promotions.isEmpty()) {
                Text("Sem promoções ativas de momento.", fontWeight = FontWeight.Bold, color = darkColor.copy(alpha = 0.6f))
            } else {
                promotions.forEach { promo ->
                    val brandName = promo.restaurant?.name ?: "GRAB!T"
                    val rating = promo.restaurant?.rating?.toString() ?: "4.5"

                    val imageRes = when (brandName.lowercase()) {
                        "mcdonald's", "mcdonalds" -> R.drawable.img_mcd
                        "kfc" -> R.drawable.img_kfc
                        "burger king" -> R.drawable.img_bk
                        "pizza hut" -> R.drawable.img_pizzahut
                        else -> R.drawable.promo_food
                    }
                    val logoRes = when (brandName.lowercase()) {
                        "mcdonald's", "mcdonalds" -> R.drawable.logo_mcd
                        "kfc" -> R.drawable.logo_kfc
                        "burger king" -> R.drawable.logo_bk
                        "pizza hut" -> R.drawable.logo_pizzahut
                        else -> R.drawable.logo_grabit
                    }

                    PromoVerticalCard(
                        brandName = brandName,
                        promoText = promo.title,
                        rating = rating,
                        imageRes = imageRes,
                        logoRes = logoRes,
                        cardColor = cardColor,
                        darkColor = darkColor,
                        actionRed = actionRed
                    ) {
                        navController.navigate("restaurant_menu/${promo.restaurantId}")
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun PromoVerticalCard(brandName: String, promoText: String, rating: String, imageRes: Int, logoRes: Int, cardColor: Color, darkColor: Color, actionRed: Color, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(cardColor, shape = RoundedCornerShape(24.dp))
            .border(BorderStroke(2.dp, darkColor), shape = RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            Image(painter = painterResource(id = imageRes), contentDescription = brandName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(modifier = Modifier.padding(12.dp).background(actionRed, shape = RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text(text = promoText, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(id = logoRes), contentDescription = "Logo $brandName", modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = brandName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = darkColor)
                Text(text = "⭐ $rating • Oferta ativa!", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = darkColor.copy(alpha = 0.8f))
            }
            Text("➔", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = darkColor)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PromoScreenPreview() { PromoScreen(rememberNavController()) }
