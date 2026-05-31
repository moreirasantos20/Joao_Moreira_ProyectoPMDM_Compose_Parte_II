package com.example.joao_moreira_proyectopmdm.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.joao_moreira_proyectopmdm.model.Movie

@Composable
fun MovieFormScreen(
    movie: Movie?,
    onSave: (Movie) -> Unit,
    onCancel: () -> Unit
) {

    var titulo by remember { mutableStateOf(movie?.title ?: "") }
    var anio by remember { mutableStateOf(movie?.year ?: "") }
    var director by remember { mutableStateOf(movie?.director ?: "") }
    var nota by remember { mutableStateOf(movie?.rating?.toString() ?: "") }

    var error by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onCancel) {
        Card(modifier = Modifier.padding(16.dp)) {

            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    if (movie == null) "Nueva película" else "Editar película",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") }
                )

                OutlinedTextField(
                    value = anio,
                    onValueChange = { anio = it },
                    label = { Text("Año") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = director,
                    onValueChange = { director = it },
                    label = { Text("Director") }
                )

                OutlinedTextField(
                    value = nota,
                    onValueChange = { nota = it },
                    label = { Text("Nota (0-10)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                if (error.isNotEmpty()) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    TextButton(onClick = onCancel) {
                        Text("Cancelar")
                    }
                    //Validación de los datos
                    Button(onClick = {

                        val anioNum = anio.toIntOrNull()
                        val notaNum = nota.toFloatOrNull()

                        if (titulo.isBlank() || director.isBlank()) {
                            error = "Faltan datos"

                        } else if (anioNum == null || anioNum !in 1900..2026) {
                            error = "Año incorrecto (1900 - 2026)"

                        } else if (notaNum == null || notaNum !in 0f..10f) {
                            error = "Nota inválida (0 - 10)"

                        } else {
                            onSave(
                                Movie(
                                    movie?.id ?: 0,
                                    titulo,
                                    anio,
                                    director,
                                    notaNum
                                )
                            )
                        }

                    }) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}
