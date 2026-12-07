package com.bexai.bexaiinventory.data.remote.api

import com.bexai.bexaiinventory.data.remote.dto.ActualizarStockRequestDto
import com.bexai.bexaiinventory.data.remote.dto.AlertaRequestDto
import com.bexai.bexaiinventory.data.remote.dto.AlertaResponseDto
import com.bexai.bexaiinventory.data.remote.dto.ConteoFisicoRequestDto
import com.bexai.bexaiinventory.data.remote.dto.ConteoFisicoResponseDto
import com.bexai.bexaiinventory.data.remote.dto.EstadoRequestDto
import com.bexai.bexaiinventory.data.remote.dto.JornadaRequestDto
import com.bexai.bexaiinventory.data.remote.dto.JornadaResponseDto
import com.bexai.bexaiinventory.data.remote.dto.MetricasJornadaDto
import com.bexai.bexaiinventory.data.remote.dto.PageResponseDto
import com.bexai.bexaiinventory.data.remote.dto.ProductoDto
import com.bexai.bexaiinventory.data.remote.dto.SolicitudRequestDto
import com.bexai.bexaiinventory.data.remote.dto.SolicitudResponseDto
import com.bexai.bexaiinventory.data.remote.dto.TareaDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface InventoryApiService {

    // productos
    @POST("api/inventory/productos")
    suspend fun crearProducto(@Body request: ProductoDto): Response<ProductoDto>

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

    @PUT("api/inventory/productos/{sku}")
    suspend fun actualizarProducto(
        @Path("sku") sku: String,
        @Body request: ProductoDto
    ): Response<ProductoDto>

    @PATCH("api/inventory/productos/{sku}/stock")
    suspend fun actualizarStock(
        @Path("sku") sku: String,
        @Body request: ActualizarStockRequestDto
    ): Response<ProductoDto>

    @DELETE("api/inventory/productos/{sku}")
    suspend fun eliminarProducto(@Path("sku") sku: String): Response<Unit>

    @GET("api/inventory/productos/codigo/{codigo}")
    suspend fun obtenerProductoPorCodigo(
        @Path("codigo") codigo: String
    ): Response<ProductoDto>

    // Tareas y métricas del operador
    @GET("api/inventory/tareas")
    suspend fun listarTareas(
        @Query("operadorCodigo") operadorCodigo: String
    ): Response<List<TareaDto>>

    @PATCH("api/inventory/tareas/{id}/completar")
    suspend fun completarTarea(
        @Path("id") id: Long
    ): Response<TareaDto>

    @GET("api/inventory/metricas/jornada/{codigo}")
    suspend fun obtenerMetricasJornada(
        @Path("codigo") codigo: String
    ): Response<MetricasJornadaDto>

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

    @PATCH("api/inventory/solicitudes/{id}/estado")
    suspend fun cambiarEstadoSolicitud(
        @Path("id") id: Long,
        @Body request: EstadoRequestDto
    ): Response<SolicitudResponseDto>

    @DELETE("api/inventory/solicitudes/{id}")
    suspend fun eliminarSolicitud(@Path("id") id: Long): Response<Unit>

    // Conteos y descalces de bodega
    @GET("api/inventory/conteos")
    suspend fun listarConteos(
        @Query("sucursalId") sucursalId: Long = 1L
    ): Response<List<ConteoFisicoResponseDto>>

    @POST("api/inventory/conteos")
    suspend fun registrarConteo(
        @Body request: ConteoFisicoRequestDto
    ): Response<ConteoFisicoResponseDto>

    @PATCH("api/inventory/conteos/{id}/aprobar")
    suspend fun aprobarConteo(
        @Path("id") id: Long
    ): Response<ConteoFisicoResponseDto>

    @PATCH("api/inventory/conteos/{id}/rechazar")
    suspend fun rechazarConteo(
        @Path("id") id: Long
    ): Response<ConteoFisicoResponseDto>

    // Alertas
    @DELETE("api/inventory/alertas/{id}")
    suspend fun eliminarAlerta(@Path("id") id: String): Response<Unit>

    // Jornadas
    @POST("api/inventory/jornadas/iniciar")
    suspend fun iniciarJornada(
        @Body request: JornadaRequestDto
    ): Response<JornadaResponseDto>

    @POST("api/inventory/jornadas/terminar")
    suspend fun terminarJornada(
        @Query("operadorCodigo") operadorCodigo: String? = null
    ): Response<JornadaResponseDto>
}
