package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import android.content.Context
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import dagger.hilt.android.EntryPointAccessors
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach

@OptIn(ExperimentalCoroutinesApi::class)
abstract class DbViewModelTest {

    protected val db = mockk<AppDataBase>()
    protected val app = mockk<Application>(relaxed = true)

    @BeforeEach
    fun baseSetUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkObject(AppDataBase.Companion)
        every { AppDataBase.getDatabase(any()) } returns db
    }

    @AfterEach
    fun baseTearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    protected fun conApiInventario(api: InventoryApiService) {
        val entryPoint = mockk<RepositoryEntryPoint>()
        every { entryPoint.inventoryApiService() } returns api
        mockkStatic(EntryPointAccessors::class)
        every {
            EntryPointAccessors.fromApplication(any<Context>(), RepositoryEntryPoint::class.java)
        } returns entryPoint
    }
}