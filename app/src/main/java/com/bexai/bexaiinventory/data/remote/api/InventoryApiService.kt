package com.bexai.bexaiinventory.data.remote.api

import com.bexai.bexaiinventory.data.remote.dto.AlertaRequestDto
import com.bexai.bexaiinventory.data.remote.dto.AlertaResponseDto
import com.bexai.bexaiinventory.data.remote.dto.PageResponseDto
import com.bexai.bexaiinventory.data.remote.dto.ProductoDto
import com.bexai.bexaiinventory.data.remote.dto.SolicitudRequestDto
import com.bexai.bexaiinventory.data.remote.dto.SolicitudResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface InventoryApiService {

    @GET("api/inventory/productos")
    suspend fun listarProductos(
        @Query("q") query: String = "",
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50
    ): Response<PageResponseDto<ProductoDto>>

    @GET("api/inventory/productos/{sku}")
    suspend fun obtenerProductoPorSku(
        @Path("sku") sku: String
    ): Response<ProductoDto>

    @GET("api/inventory/productos/codigo/{codigo}")
    suspend fun obtenerProductoPorCodigo(
        @Path("codigo") codigo: String
    ): Response<ProductoDto>

    // Alertas
    @GET("api/inventory/alertas")
    suspend fun listarAlertas(
        @Query("atendida") atendida: Boolean? = null
    ): Response<List<AlertaResponseDto>>

    @POST("api/inventory/alertas")
    suspend fun emitirAlerta(
        @Body request: AlertaRequestDto
    ): Response<AlertaResponseDto>

    @PATCH("api/inventory/alertas/{id}/atender")
    suspend fun atenderAlerta(
        @Path("id") id: String
    ): Response<AlertaResponseDto>

    // Solicitudes
    @GET("api/inventory/solicitudes")
    suspend fun listarSolicitudes(
        @Query("sucursalId") sucursalId: Long = 1L
    ): Response<List<SolicitudResponseDto>>

    @POST("api/inventory/solicitudes")
    suspend fun emitirSolicitud(
        @Body request: SolicitudRequestDto
    ): Response<SolicitudResponseDto>
}
