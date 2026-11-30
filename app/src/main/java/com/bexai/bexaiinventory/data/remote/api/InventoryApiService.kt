package com.bexai.bexaiinventory.data.remote.api

import com.bexai.bexaiinventory.data.remote.dto.PageResponseDto
import com.bexai.bexaiinventory.data.remote.dto.ProductoDto
import retrofit2.Response
import retrofit2.http.GET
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
}
