package com.example.joao_moreira_proyectopmdm.model

//Clase para guardar los datos de cada película almacenada
// Cinco elementos
data class Movie(
    val id: Int,
    val title: String,
    val year: String,
    val director: String,
    val rating: Float
)