package com.bexai.bexaiinventory.domain.repository

import android.content.Context
import com.bexai.bexaiinventory.data.local.TokenManager
import com.bexai.bexaiinventory.data.local.dao.OperadorDao
import com.bexai.bexaiinventory.data.local.entity.Operador
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.AuthApiService
import com.bexai.bexaiinventory.data.remote.dto.LoginRequestDto
import com.bexai.bexaiinventory.di.RepositoryEntryPoint
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.domain.model.Turno
import dagger.hilt.android.EntryPointAccessors
import javax.inject.Inject

class OperadorRepository @Inject constructor(
    private val dao: OperadorDao,
    private var authApiService: AuthApiService? = null,
    private var tokenManager: TokenManager? = null
) {

    suspend fun datitos() {
        if (dao.contar() == 0) {
            MockData.operadoresIniciales.forEach { dao.agregarOperador(it) }
        }
    }

    suspend fun find(codigo: String): Operador? = dao.findByCode(codigo)

    suspend fun login(codigo: String, pin: String, context: Context? = null): Result<Operador> {
        val api = authApiService ?: context?.let {
            try {
                EntryPointAccessors.fromApplication(it.applicationContext, RepositoryEntryPoint::class.java).authApiService()
            } catch (_: Exception) { null }
        }
        val tm = tokenManager ?: context?.let {
            try {
                EntryPointAccessors.fromApplication(it.applicationContext, RepositoryEntryPoint::class.java).tokenManager()
            } catch (_: Exception) { null }
        }

        if (api != null) {
            try {
                val response = api.login(LoginRequestDto(codigo, pin))
                if (response.isSuccessful && response.body() != null) {
                    val dto = response.body()!!
                    val token = dto.token
                    if (!token.isNullOrBlank() && tm != null) {
                        tm.saveToken(token)
                    }
                    val rolParsed = parseRol(dto.rol)
                    val turnoParsed = parseTurno(dto.turno)
                    val nombreCompleto = dto.nombre
                        ?: listOfNotNull(dto.pNombre, dto.apPaterno).joinToString(" ").ifBlank { "Operador" }

                    val operador = Operador(
                        codigo = dto.codigo ?: codigo,
                        nombre = nombreCompleto,
                        pin = pin,
                        rol = rolParsed,
                        sucursalId = (dto.sucursalId ?: 1L).toInt(),
                        turno = turnoParsed
                    )
                    dao.agregarOperador(operador)
                    return Result.success(operador)
                }
            } catch (_: Exception) {
                // Fallback local
            }
        }

        // Fallback local DB
        val localOperador = dao.findByCode(codigo)
        return when {
            localOperador == null -> Result.failure(Exception("Operador no encontrado"))
            localOperador.pin != pin -> Result.failure(Exception("PIN incorrecto"))
            else -> Result.success(localOperador)
        }
    }

    private fun parseRol(rolStr: String?): Rol {
        if (rolStr.isNullOrBlank()) return Rol.TERRENO
        return try {
            Rol.valueOf(rolStr.uppercase())
        } catch (_: Exception) {
            Rol.TERRENO
        }
    }

    private fun parseTurno(turnoStr: String?): Turno {
        if (turnoStr.isNullOrBlank()) return Turno.MANANA
        return try {
            Turno.valueOf(turnoStr.uppercase())
        } catch (_: Exception) {
            Turno.MANANA
        }
    }
}
