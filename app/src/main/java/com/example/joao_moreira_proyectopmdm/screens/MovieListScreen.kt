package com.example.joao_moreira_proyectopmdm.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.joao_moreira_proyectopmdm.model.Movie
import com.example.joao_moreira_proyectopmdm.network.ApiService
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieListScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val apiService = remember { ApiService.create() }

    // Conseguimos el Token guardado del Login
    val prefs = remember { context.getSharedPreferences("user", Context.MODE_PRIVATE) }
    val token = remember { prefs.getString("token", "") ?: "" }

    // Empezamos con una lista vacía que llenaremos desde la API
    val peliculas = remember { mutableStateListOf<Movie>() }

    var mostrarForm by remember { mutableStateOf(false) }
    var filmEditing by remember { mutableStateOf<Movie?>(null) }
    var filmDeleting by remember { mutableStateOf<Movie?>(null) }
    var mostrarLogout by remember { mutableStateOf(false) }

    // Función rápida para renovar/controlar errores de token caducado (Error 4XX)
    fun comprobarToken(codigoError: Int) {
        if (codigoError in 400..403) {
            prefs.edit().remove("token").apply() // Limpiamos el token viejo
            navController.navigate("login") {
                popUpTo("movieList") { inclusive = true }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (peliculas.isEmpty()) {
            try {
                val response = apiService.getMovies(token)
                if (response.isSuccessful && response.body() != null) {
                    peliculas.clear()
                    peliculas.addAll(response.body()!!)
                } else {
                    comprobarToken(response.code())
                }
            } catch (e: Exception) {
                peliculas.clear()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis películas") },
                actions = {
                    IconButton(onClick = { mostrarLogout = true }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Salir")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                filmEditing = null
                mostrarForm = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir peli")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(peliculas) { film ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(film.title, style = MaterialTheme.typography.titleLarge)
                        Text("Año: ${film.year}")
                        Text("Director: ${film.director}")
                        Text("Nota: ${film.rating}", fontWeight = FontWeight.Bold, color = Color.Blue)

                        Row {
                            TextButton(onClick = {
                                filmEditing = film
                                mostrarForm = true
                            }) {
                                Text("Editar")
                            }

                            TextButton(onClick = {
                                filmDeleting = film
                            }) {
                                Text("Borrar")
                            }
                        }
                    }
                }
            }
        }
    }

    // AÑADIR (POST) Y MODIFICAR (PUT)
    if (mostrarForm) {
        MovieFormScreen(
            movie = filmEditing,
            onSave = { newFilm ->
                coroutineScope.launch {
                    try {
                        if (filmEditing == null) {
                            // Nueva película -> POST
                            val response = apiService.addMovie(token, newFilm)
                            if (response.isSuccessful && response.body() != null) {
                                peliculas.add(response.body()!!)
                            } else {
                                comprobarToken(response.code())
                            }
                        } else {
                            // Modificar existente -> PUT
                            val response = apiService.updateMovie(token, filmEditing!!.id, newFilm)
                            if (response.isSuccessful && response.body() != null) {
                                val index = peliculas.indexOf(filmEditing)
                                if (index != -1) {
                                    peliculas[index] = response.body()!!
                                }
                            } else {
                                comprobarToken(response.code())
                            }
                        }
                    } catch (e: Exception) { /* Error de red */ }
                }
                mostrarForm = false
                filmEditing = null
            },
            onCancel = {
                mostrarForm = false
                filmEditing = null
            }
        )
    }

    // ELIMINACIÓN (DELETE)
    if (filmDeleting != null) {
        AlertDialog(
            onDismissRequest = { filmDeleting = null },
            title = { Text("Borrar película") },
            text = { Text("¿Quieres borrar esta película de la base de datos?") },
            confirmButton = {
                TextButton(onClick = {
                    coroutineScope.launch {
                        try {
                            val response = apiService.deleteMovie(token, filmDeleting!!.id)
                            if (response.isSuccessful) {
                                peliculas.remove(filmDeleting)
                            } else {
                                comprobarToken(response.code())
                            }
                        } catch (e: Exception) { /* Error de red */ }
                        filmDeleting = null
                    }
                }) {
                    Text("Sí")
                }
            },
            dismissButton = {
                TextButton(onClick = { filmDeleting = null }) {
                    Text("No")
                }
            }
        )
    }

    // DIÁLOGO CERRAR SESIÓN
    if (mostrarLogout) {
        AlertDialog(
            onDismissRequest = { mostrarLogout = false },
            title = { Text("Cerrar sesión") },
            text = { Text("Vas a salir a la pantalla de login. ¿Estás seguro?") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarLogout = false
                    prefs.edit().remove("token").apply() // Limpiamos el token al salir voluntariamente
                    navController.navigate("login") {
                        popUpTo("movieList") { inclusive = true }
                    }
                }) {
                    Text("Salir")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarLogout = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}