package com.bexai.bexaiinventory.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bexai.bexaiinventory.data.local.AppDataBase
import com.bexai.bexaiinventory.domain.model.MetricasJornada
import com.bexai.bexaiinventory.domain.model.SyncInfo
import com.bexai.bexaiinventory.domain.model.Tarea
import com.bexai.bexaiinventory.domain.repository.HomeOperadorRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class HomeOperadorUiState(
    val metricas: MetricasJornada = MetricasJornada(),
    val tareas: List<Tarea> = emptyList(),
    val syncInfo: SyncInfo = SyncInfo(mensajeEstado = ""),
    val mostrarAvisoEncargado: Boolean = false,
    val cargando: Boolean = true
)

class HomeOperadorViewModel(
    application: Application,
    private val codigo: String
) : AndroidViewModel(application) {

    private val db = AppDataBase.getDatabase(application)
    private val repository = HomeOperadorRepository(db.metricasJornadaDao(), db.tareaDao())

    private val _syncInfo = MutableStateFlow(SyncInfo(mensajeEstado = ""))
    private val _mostrarAviso = MutableStateFlow(false)
    private val _cargando = MutableStateFlow(true)
    private var contadorActualizar = 0

    val uiState: StateFlow<HomeOperadorUiState> = combine(
        repository.metricas(codigo),
        repository.tareas(codigo),
        _syncInfo,
        _mostrarAviso,
        _cargando
    ) { metricas, tareas, sync, aviso, cargando ->
        HomeOperadorUiState(
            metricas = metricas,
            tareas = tareas,
            syncInfo = sync,
            mostrarAvisoEncargado = aviso,
            cargando = cargando
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeOperadorUiState())

    init {
        // backend primero; MockData solo si no hay red y no hay nada guardado
        viewModelScope.launch {
            try {
                repository.datosP(codigo, getApplication<Application>())
            } finally {
                _cargando.value = false
            }
        }
    }

    fun iniciarTarea(id: Int) {
        viewModelScope.launch { repository.inicar(id) }
    }

    @OptIn(ExperimentalTime::class)
    fun refrescarTareas() {
        if (_syncInfo.value.isSincronizando) return

        contadorActualizar++
        if (contadorActualizar >= 5) {
            contadorActualizar = 0
            _mostrarAviso.value = true
        }

        viewModelScope.launch {
            _syncInfo.update { it.copy(isSincronizando = true, mensajeEstado = "") }
            delay(1000)

            val nuevas = repository.refrescar(codigo, getApplication<Application>())
            val ahora = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

            _syncInfo.value = SyncInfo(
                ultimaSincronizacion = ahora,
                isSincronizando = false,
                mensajeEstado = if (nuevas > 0) "Llegaron $nuevas tareas nuevas" else "Sin novedades"
            )
        }
    }

    fun cerrarAviso() {
        _mostrarAviso.value = false
    }

    companion object {
        fun factory(codigo: String) = viewModelFactory {
            initializer {
                HomeOperadorViewModel(this[APPLICATION_KEY] as Application, codigo)
            }
        }
    }
}