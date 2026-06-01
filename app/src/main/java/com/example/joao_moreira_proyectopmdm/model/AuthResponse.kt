package com.example.joao_moreira_proyectopmdm.model

data class AuthRequest(
    val email: String,
    val password: String 
)

data class AuthResponse(
    val token: String
)
