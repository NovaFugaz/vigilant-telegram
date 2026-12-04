package com.bexai.bexaiinventory.data.remote.api

import com.bexai.bexaiinventory.data.remote.dto.AuthResponseDto
import com.bexai.bexaiinventory.data.remote.dto.LoginRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): Response<AuthResponseDto>

    @GET("api/auth/me")
    suspend fun getPerfil(): Response<AuthResponseDto>

    @POST("api/auth/validar-token")
    suspend fun validarToken(): Response<Map<String, Any>>
}
