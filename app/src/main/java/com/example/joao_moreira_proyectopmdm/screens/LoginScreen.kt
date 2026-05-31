package com.example.joao_moreira_proyectopmdm.screens

import android.content.Context
import androidx.activity.compose.LocalActivity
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
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    // Herramientas para la API directamente en la vista
    val coroutineScope = rememberCoroutineScope()
    val apiService = remember { ApiService.create() }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var exit by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("user", Context.MODE_PRIVATE)
        email = prefs.getString("email", "") ?: ""
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("Mis películas App", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, color = Color.Blue)
        Text("Login", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation())
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp), // Ajusta el padding según tu diseño
            horizontalArrangement = Arrangement.spacedBy(8.dp), // Espacio entre los botones
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        error = "Rellena todos los campos necesarios"
                    } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        error = "Email no válido: _@_"
                    } else {
                        coroutineScope.launch {
                            try {
                                val loginData = com.example.joao_moreira_proyectopmdm.model.AuthRequest(email, password)
                                val response = apiService.login(loginData)

                                if (response.isSuccessful && response.body() != null) {
                                    val token = response.body()!!.token

                                    val prefs = context.getSharedPreferences("user", Context.MODE_PRIVATE)
                                    prefs.edit()
                                        .putString("email", email)
                                        .putString("token", "Bearer $token")
                                        .apply()

                                    navController.navigate("movieList") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                } else {
                                    error = "Error: Credenciales incorrectas (${response.code()})"
                                }
                            } catch (e: Exception) {
                                error = "Fallo de red: ${e.localizedMessage}"
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Entrar")
            }

            TextButton(
                onClick = { navController.navigate("register") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Ir al registro")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { exit = true }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)) { Text("Salir") }

        if (error.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error, color = MaterialTheme.colorScheme.error)
        }
    }

    if (exit) {
        AlertDialog(
            onDismissRequest = { exit = false },
            title = { Text("Cierre de app") },
            text = { Text("Vas a salir de la aplicación. ¿Estás seguro?") },
            confirmButton = { TextButton(onClick = { activity?.finishAffinity() }) { Text("Salir") } },
            dismissButton = { TextButton(onClick = { exit = false }) { Text("Cancelar") } }
        )
    }
}