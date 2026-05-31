package com.example.joao_moreira_proyectopmdm.model

data class AuthRequest(
    val email: String,
    val password: String // O String convencional
)

data class AuthResponse(
    val token: String
)