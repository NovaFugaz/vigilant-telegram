package com.bexai.bexaiinventory

import android.content.Context
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import dagger.hilt.android.EntryPointAccessors
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic

object HiltTestSupport {
    private var activo = false

    fun sinEntryPoint() {
        mockkStatic(EntryPointAccessors::class)
        activo = true
        every {
            EntryPointAccessors.fromApplication(any<Context>(), RepositoryEntryPoint::class.java)
        } throws IllegalStateException("Hilt no disponible en tests")
    }

    fun conEntryPoint(): RepositoryEntryPoint {
        val entryPoint = mockk<RepositoryEntryPoint>()
        mockkStatic(EntryPointAccessors::class)
        activo = true
        every {
            EntryPointAccessors.fromApplication(any<Context>(), RepositoryEntryPoint::class.java)
        } returns entryPoint
        return entryPoint
    }

    fun liberar() {
        if (activo) {
            unmockkStatic(EntryPointAccessors::class)
            activo = false
        }
    }
}