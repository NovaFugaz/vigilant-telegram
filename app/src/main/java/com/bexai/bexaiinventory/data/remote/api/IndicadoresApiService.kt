package com.bexai.bexaiinventory.data.remote.api

import com.bexai.bexaiinventory.data.remote.dto.IndicadorFinancieroDto
import retrofit2.Response
import retrofit2.http.GET

interface IndicadoresApiService {

    @GET("api/dolar")
    suspend fun getDolar(): Response<IndicadorFinancieroDto>

    @GET("api/uf")
    suspend fun getUf(): Response<IndicadorFinancieroDto>
}
