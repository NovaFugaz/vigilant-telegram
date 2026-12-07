package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.data.repository.ProductoRepository
import com.bexai.bexaiinventory.domain.model.Producto
import com.bexai.bexaiinventory.domain.repository.HomeOperadorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScannerUiState(
    val codigoEscaneado: String? = null,
    val productoEncontrado: Producto? = null,
    val mostrarDialogoNuevo: Boolean = false,
    val mostrarDialogoRectificar: Boolean = false,
    val mensajeExito: String? = null
)

class ScannerViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle) : AndroidViewModel(application) {

    private val tareaId: Int = savedStateHandle["tareaId"] ?: -1
    val esRecepcion: Boolean = tareaId != -1

    private val tareasRepo = AppDataBase.getDatabase(application).let {
        HomeOperadorRepository(it.metricasJornadaDao(), it.tareaDao())
    }

    fun finalizarRecepcion(onListo: () -> Unit) {
        viewModelScope.launch {
            tareasRepo.completar(tareaId, getApplication())
            onListo()
        }
    }
    private val repository = ProductoRepository(
        AppDataBase.getDatabase(application).productoDao()
    )

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    fun onCodigoEscaneado(codigo: String, sucursalId: Int = 1) {
        // Evitamos procesar dos veces el mismo código si ya lo estamos mostrando
        if (_uiState.value.codigoEscaneado == codigo) return

        viewModelScope.launch {
            val producto = repository.buscarPorCodigo(codigo, sucursalId, context = getApplication())

            if (producto != null) {
                // Producto EXISTENTE en Room
                _uiState.update {
                    it.copy(
                        codigoEscaneado = codigo,
                        productoEncontrado = producto,
                        mostrarDialogoNuevo = false
                    )
                }
            } else {
                // Producto NUEVO no registrado en Room -> Abrir Formulario
                _uiState.update {
                    it.copy(
                        codigoEscaneado = codigo,
                        productoEncontrado = null,
                        mostrarDialogoNuevo = true
                    )
                }
            }
        }
    }

    fun cerrarDialogo() {
        _uiState.update { it.copy(mostrarDialogoNuevo = false) }
    }

    fun abrirDialogoRectificar() {
        _uiState.update { it.copy(mostrarDialogoRectificar = true) }
    }

    fun cerrarDialogoRectificar() {
        _uiState.update { it.copy(mostrarDialogoRectificar = false) }
    }

    fun rectificarStockProducto(sku: String, nuevoStock: Int) {
        viewModelScope.launch {
            repository.actualizarStock(
                sku = sku,
                nuevoStock = nuevoStock,
                sucursalId = 1,
                context = getApplication()
            )

            // Refrescamos el producto en pantalla
            val codigo = _uiState.value.codigoEscaneado ?: sku
            val productoActualizado = repository.buscarPorCodigo(codigo, sucursalId = 1, context = getApplication())

            _uiState.update {
                it.copy(
                    productoEncontrado = productoActualizado,
                    mostrarDialogoRectificar = false
                )
            }
        }
    }

    fun guardarNuevoProducto(
        nombre: String,
        descripcion: String,
        stockInicial: Int,
        pasillo: String,
        sucursalId: Int = 1
    ) {
        val codigo = _uiState.value.codigoEscaneado ?: return

        viewModelScope.launch {
            val nuevoEntity = ProductoEntity(
                sku = codigo,
                ean13 = codigo,
                nombre = nombre,
                descripcion = descripcion,
                stockTienda = stockInicial,
                stockMinimo = 5,
                unidadMedida = "UN",
                valor = 0,
                pasillo = pasillo,
                estante = "1",
                nivel = "1",
                zona = "Principal",
                sucursalId = sucursalId
            )

            // Guardamos en Room y sincronizamos con el servidor
            repository.guardarProducto(nuevoEntity, context = getApplication())

            // Buscamos el producto recién guardado para actualizar la UI
            val productoGuardado = repository.buscarPorCodigo(codigo, sucursalId, context = getApplication())

            // Actualizamos la UI: cerramos el diálogo y mostramos el producto registrado
            _uiState.update {
                it.copy(
                    productoEncontrado = productoGuardado,
                    mostrarDialogoNuevo = false,
                    mensajeExito = "Producto guardado exitosamente"
                )
            }
        }
    }
}