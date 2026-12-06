package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.repository.ProductoRepository
import com.bexai.bexaiinventory.domain.repository.HomeOperadorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InventarioViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val db = AppDataBase.getDatabase(application)
    private val repository = ProductoRepository(db.productoDao())
    private val tareasRepo = HomeOperadorRepository(db.metricasJornadaDao(), db.tareaDao())

    // argumentos que manda la tarea (si se abre desde "Conteo y Rectificación" vienen vacíos)
    private val tareaId: Int = savedStateHandle["tareaId"] ?: -1
    private val pasilloTarea: String? =
        savedStateHandle.get<String>("pasillo")?.takeUnless { it.isBlank() }
    val esReconteo: Boolean = savedStateHandle.get<String>("modo") == "RECONTEO"
    val vinculadoATarea: Boolean = tareaId != -1

    private val _uiState = MutableStateFlow(
        InventarioUiState(pasillo = pasilloTarea ?: "Todos")
    )
    val uiState: StateFlow<InventarioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedProductos(getApplication())
            repository.obtenerProductos(sucursalId = 1).collect { lista ->
                _uiState.update { it.copy(productos = lista, cargando = false) }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query, seleccionadoSku = null) }
    }

    fun onPasilloChange(pasillo: String) {
        _uiState.update { it.copy(pasillo = pasillo, conteoConfirmado = false) }
    }

    fun onSeleccionar(sku: String) {
        _uiState.update { it.copy(seleccionadoSku = sku) }
    }

    fun rectificar(sku: String, nuevoStock: Int) {
        viewModelScope.launch {
            val result = repository.actualizarStock(
                sku = sku,
                nuevoStock = nuevoStock,
                sucursalId = 1,
                context = getApplication()
            )

            result.onSuccess {
                _uiState.update {
                    it.copy(
                        contados = it.contados + sku,
                        seleccionadoSku = null,
                        conteoConfirmado = false
                    )
                }
            }.onFailure { error ->
                // no se para guardar un mensaje
            }
        }
    }

    fun confirmarConteo() {
        _uiState.update { it.copy(conteoConfirmado = true) }
        // si venía de una tarea, se completa y desaparece del Home
        if (vinculadoATarea) {
            viewModelScope.launch { tareasRepo.completar(tareaId, getApplication()) }
        }
    }
}