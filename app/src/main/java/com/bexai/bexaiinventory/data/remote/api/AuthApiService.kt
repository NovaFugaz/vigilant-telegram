package com.bexai.bexaiinventory.data.remote.api

import com.bexai.bexaiinventory.data.remote.dto.AuthResponseDto
import com.bexai.bexaiinventory.data.remote.dto.LoginRequestDto
import com.bexai.bexaiinventory.data.remote.dto.OperadorCreateRequestDto
import com.bexai.bexaiinventory.data.remote.dto.OperadorResponseDto
import com.bexai.bexaiinventory.data.remote.dto.PerfilUpdateRequestDto
import com.bexai.bexaiinventory.data.remote.dto.PinResetRequestDto
import com.bexai.bexaiinventory.data.remote.dto.SolicitudRecuperacionRequestDto
import com.bexai.bexaiinventory.data.remote.dto.SolicitudRecuperacionResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AuthApiService {

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): Response<AuthResponseDto>

    @GET("api/auth/me")
    suspend fun getPerfil(): Response<AuthResponseDto>

    @PUT("api/auth/me")
    suspend fun actualizarPerfil(
        @Body request: PerfilUpdateRequestDto
    ): Response<OperadorResponseDto>

    @POST("api/auth/validar-token")
    suspend fun validarToken(): Response<Map<String, Any>>

    @GET("api/auth/operadores")
    suspend fun listarOperadores(): Response<List<OperadorResponseDto>>

    @POST("api/auth/operadores")
    suspend fun crearOperador(
        @Body request: OperadorCreateRequestDto
    ): Response<OperadorResponseDto>

    @POST("api/auth/recuperaciones")
    suspend fun solicitarRecuperacion(
        @Body request: SolicitudRecuperacionRequestDto
    ): Response<SolicitudRecuperacionResponseDto>

    @GET("api/auth/recuperaciones")
    suspend fun listarRecuperaciones(
        @Query("atendida") atendida: Boolean = false
    ): Response<List<SolicitudRecuperacionResponseDto>>

    @PATCH("api/auth/recuperaciones/{id}/resolver")
    suspend fun resolverRecuperacion(
        @Path("id") id: Long,
        @Body request: PinResetRequestDto
    ): Response<SolicitudRecuperacionResponseDto>
}
