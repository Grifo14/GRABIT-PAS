package com.example.grabt.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.example.grabt.auth.AuthManager
import com.example.grabt.network.RegisterRequest
import com.example.grabt.network.RetrofitClient

@Composable
fun ClientSignInScreen(onNavigateBack: () -> Unit) {
    var currentStep by remember { mutableStateOf(1) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var postalCode by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val backgroundColor = Color(0xFFEBE4CF)
    val titleColor = Color(0xFF262630)
    val buttonColor = Color(0xFFDBCB9E)
    val buttonBorderColor = Color.Black

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = titleColor, unfocusedBorderColor = titleColor.copy(alpha = 0.5f),
        focusedTextColor = titleColor, unfocusedTextColor = titleColor, cursorColor = titleColor,
        focusedLabelColor = titleColor, unfocusedLabelColor = titleColor.copy(alpha = 0.7f)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Criar Conta de Cliente", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = titleColor, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
        Text(text = if (currentStep == 1) "Passo 1 de 2: Dados Pessoais" else "Passo 2 de 2: Morada", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = titleColor.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 32.dp))

        if (currentStep == 1) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome Completo") }, singleLine = true, colors = textFieldColors, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), colors = textFieldColors, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password (mín. 6 caracteres)") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), colors = textFieldColors, modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp))

            Button(
                onClick = {
                    val cleanEmail = email.trim()
                    if (name.isBlank() || cleanEmail.isBlank() || password.isBlank()) {
                        errorMessage = "Falta preencher alguns campos!"
                    } else if (password.length < 6) {
                        errorMessage = "A password deve ter pelo menos 6 caracteres."
                    } else {
                        errorMessage = ""
                        currentStep = 2
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp), shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor), border = BorderStroke(2.dp, buttonBorderColor)
            ) { Text("Seguinte", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = titleColor) }
        }

        if (currentStep == 2) {
            OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("Rua") }, singleLine = true, colors = textFieldColors, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            OutlinedTextField(value = postalCode, onValueChange = { postalCode = it }, label = { Text("Código Postal") }, singleLine = true, colors = textFieldColors, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Concelho") }, singleLine = true, colors = textFieldColors, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("Distrito") }, singleLine = true, colors = textFieldColors, modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp))

            Button(
                enabled = !isLoading,
                onClick = {
                    if (street.isBlank() || postalCode.isBlank() || city.isBlank() || district.isBlank()) {
                        errorMessage = "Falta preencher a morada toda!"
                        return@Button
                    }

                    errorMessage = ""
                    isLoading = true
                    val cleanEmail = email.trim()

                    // Step 1: Create account in Firebase Auth
                    AuthManager.signUp(
                        email = cleanEmail,
                        password = password,
                        onSuccess = { uid ->
                            // Step 2: Save client profile and address in MySQL via Laravel API
                            coroutineScope.launch(Dispatchers.IO) {
                                try {
                                    val response = RetrofitClient.api.register(
                                        RegisterRequest(
                                            role = "Cl",
                                            name = name.trim(),
                                            email = cleanEmail,
                                            password = password,
                                            firebaseUid = uid,
                                            district = district.trim(),
                                            city = city.trim(),
                                            street = street.trim(),
                                            postalCode = postalCode.trim()
                                        )
                                    )
                                    withContext(Dispatchers.Main) {
                                        isLoading = false
                                        if (response.isSuccessful) {
                                            Toast.makeText(context, "Cliente registado com sucesso!", Toast.LENGTH_LONG).show()
                                            onNavigateBack()
                                        } else {
                                            errorMessage = "Erro ao registar cliente na API (${response.code()})."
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
                modifier = Modifier.fillMaxWidth().height(60.dp), shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor), border = BorderStroke(2.dp, buttonBorderColor)
            ) { Text(if (isLoading) "A registar..." else "Finalizar Registo", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = titleColor) }
        }

        if (errorMessage.isNotEmpty()) {
            Text(text = errorMessage, color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
        }

        Spacer(modifier = Modifier.height(48.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
            TextButton(onClick = {
                if (currentStep == 2) { currentStep = 1; errorMessage = "" } else { onNavigateBack() }
            }) { Text(text = "<-- Voltar", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = titleColor) }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ClientSignInScreenPreview() {
    ClientSignInScreen(onNavigateBack = {})
}
