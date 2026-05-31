package com.example.joao_moreira_proyectopmdm.network

import com.example.joao_moreira_proyectopmdm.model.Movie
import com.example.joao_moreira_proyectopmdm.model.AuthRequest
import com.example.joao_moreira_proyectopmdm.model.AuthResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface ApiService {

    // Ahora recibe un AuthRequest y devuelve un AuthResponse (con el token)
    @POST("login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    // Recibe un AuthRequest para registrar al usuario
    @POST("register")
    suspend fun register(@Body request: AuthRequest): Response<ResponseBody>

    @GET("movies")
    suspend fun getMovies(@Header("Authorization") token: String): Response<List<Movie>>

    @POST("movies")
    suspend fun addMovie(@Header("Authorization") token: String, @Body movie: Movie): Response<Movie>

    @PUT("movies/{id}")
    suspend fun updateMovie(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body movie: Movie
    ): Response<Movie>

    @DELETE("movies/{id}")
    suspend fun deleteMovie(@Header("Authorization") token: String, @Path("id") id: Int): Response<ResponseBody>

    companion object {
        private const val BASE_URL = "https://91466b44-e82f-4edb-895a-b99e896464c0.mock.pstmn.io" // Cambia esto por tu URL de Postman

        fun create(): ApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}