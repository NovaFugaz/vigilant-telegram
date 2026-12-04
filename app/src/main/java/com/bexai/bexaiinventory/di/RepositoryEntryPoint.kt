package com.bexai.bexaiinventory.di

import com.bexai.bexaiinventory.data.local.TokenManager
import com.bexai.bexaiinventory.data.remote.api.AuthApiService
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface RepositoryEntryPoint {
    fun inventoryApiService(): InventoryApiService
    fun authApiService(): AuthApiService
    fun reporteApiService(): com.bexai.bexaiinventory.data.remote.api.ReporteApiService
    fun tokenManager(): TokenManager
}
