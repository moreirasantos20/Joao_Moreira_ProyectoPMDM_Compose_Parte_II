package com.example.joao_moreira_proyectopmdm.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.joao_moreira_proyectopmdm.network.ApiService
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val apiService = remember { ApiService.create() }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("Mis películas App", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, color = Color.Blue)
        Text("Registro", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation())
        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN REGISTRARSE MODIFICADO CON LLAMADA A API
        Button(onClick = {
            if (email.isBlank() || password.isBlank()) {
                error = "Rellena los campos"
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                error = "Email incorrecto"
            } else {
                coroutineScope.launch {
                    try {
                        // Creamos el objeto AuthRequest para el registro
                        val registerData = com.example.joao_moreira_proyectopmdm.model.AuthRequest(email, password)
                        val response = apiService.register(registerData)

                        if (response.isSuccessful) {
                            val prefs = context.getSharedPreferences("user", Context.MODE_PRIVATE)
                            prefs.edit().putString("email", email).apply()

                            navController.navigate("login") {
                                popUpTo("register") { inclusive = true }
                            }
                        } else {
                            error = "El usuario ya existe o los datos son inválidos."
                        }
                    } catch (e: Exception) {
                        error = "Error de red al intentar registrarse"
                    }
                }
            }
        }) {
            Text("Registrarse")
        }

        TextButton(onClick = { navController.navigate("login") }) { Text("Volver") }

        if (error.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error, color = MaterialTheme.colorScheme.error)
        }
    }
}
