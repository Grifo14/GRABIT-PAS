package com.example.grabt.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.example.grabt.UserSession
import com.example.grabt.auth.AuthManager
import com.example.grabt.network.LoginRequest
import com.example.grabt.network.RetrofitClient

@Composable
fun LoginScreen(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val backgroundColor = Color(0xFFEBE4CF)
    val titleColor = Color(0xFF262630)
    val buttonColor = Color(0xFFDBCB9E)
    val buttonBorderColor = Color.Black

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Iniciar Sessão",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = titleColor,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = titleColor,
                unfocusedBorderColor = titleColor,
                focusedTextColor = titleColor,
                unfocusedTextColor = titleColor
            )
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = titleColor,
                unfocusedBorderColor = titleColor,
                focusedTextColor = titleColor,
                unfocusedTextColor = titleColor
            )
        )

        Button(
            enabled = !isLoading,
            onClick = {
                val cleanEmail = email.trim()
                if (cleanEmail.isBlank() || password.isBlank()) {
                    errorMessage = "Preenche o email e a password."
                    return@Button
                }

                errorMessage = ""
                isLoading = true

                // Step 1: Validate credentials in Firebase Auth
                AuthManager.signIn(
                    email = cleanEmail,
                    password = password,
                    onSuccess = { uid ->
                        // Step 2: Fetch user role and profile ID from Laravel Web API
                        coroutineScope.launch(Dispatchers.IO) {
                            try {
                                val response = RetrofitClient.api.login(
                                    LoginRequest(firebaseUid = uid, email = cleanEmail)
                                )
                                withContext(Dispatchers.Main) {
                                    isLoading = false
                                    if (response.isSuccessful && response.body() != null) {
                                        val authData = response.body()!!
                                        val profileId = authData.profileId ?: -1

                                        UserSession.clear()
                                        UserSession.firebaseUid = uid
                                        UserSession.userRole = authData.role

                                        when (authData.role) {
                                            "Cl" -> {
                                                UserSession.currentClientId = profileId
                                                navController.navigate("client_home") {
                                                    popUpTo("initial_screen") { inclusive = false }
                                                }
                                            }
                                            "Emp" -> {
                                                UserSession.currentRestaurantId = profileId
                                                navController.navigate("restaurant_home") {
                                                    popUpTo("initial_screen") { inclusive = false }
                                                }
                                            }
                                            "Est" -> {
                                                UserSession.currentDeliveryId = profileId
                                                navController.navigate("delivery_home") {
                                                    popUpTo("initial_screen") { inclusive = false }
                                                }
                                            }
                                            else -> errorMessage = "Tipo de conta não suportado na app."
                                        }
                                    } else {
                                        errorMessage = "Conta não encontrada na base de dados."
                                    }
                                }
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) {
                                    isLoading = false
                                    errorMessage = "Erro ao ligar ao servidor Laravel."
                                }
                            }
                        }
                    },
                    onError = { message ->
                        isLoading = false
                        errorMessage = message
                    }
                )
            },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
            border = BorderStroke(2.dp, buttonBorderColor)
        ) {
            Text(
                text = if (isLoading) "A entrar..." else "Entrar",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color(0xFFD32F2F),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
            TextButton(onClick = { navController.popBackStack() }) {
                Text(text = "<-- Voltar", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = titleColor)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(navController = rememberNavController())
}
