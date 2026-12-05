package com.bexai.bexaiinventory.domain.repository

import com.bexai.bexaiinventory.data.local.TokenManager
import com.bexai.bexaiinventory.data.local.dao.OperadorDao
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.AuthApiService
import com.bexai.bexaiinventory.data.remote.dto.AuthResponseDto
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.domain.model.Turno
import com.bexai.bexaiinventory.httpError
import com.bexai.bexaiinventory.operador
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import retrofit2.Response

class OperadorRepositoryTest {

    private val dao = mockk<OperadorDao>(relaxed = true)
    private val api = mockk<AuthApiService>()
    private val tokens = mockk<TokenManager>(relaxed = true)
    private val repo = OperadorRepository(dao, api, tokens)

    private fun auth(
        nombre: String? = "Ana Pérez", pNombre: String? = null, apPaterno: String? = null,
        rol: String? = "bodega", turno: String? = "tarde", sucursalId: Long? = 2L, token: String? = "jwt"
    ) = AuthResponseDto(
        token = token, codigo = "OP-1", nombre = nombre, pNombre = pNombre, apPaterno = apPaterno,
        rol = rol, sucursalId = sucursalId, turno = turno
    )

    @Test
    fun `login exitoso guarda token y operador con rol y turno del servidor`() = runTest {
        coEvery { api.login(any()) } returns Response.success(auth())

        val result = repo.login("OP-1", "123456")

        result.isSuccess shouldBe true
        verify { tokens.saveToken("jwt") }
        coVerify {
            dao.agregarOperador(match { it.rol == Rol.BODEGA && it.turno == Turno.TARDE && it.sucursalId == 2 })
        }
    }

    @Test
    fun `login arma el nombre desde nombre y apellido cuando falta nombre completo`() = runTest {
        coEvery { api.login(any()) } returns Response.success(auth(nombre = null, pNombre = "Ana", apPaterno = "Soto"))

        repo.login("OP-1", "123456").getOrNull()?.nombre shouldBe "Ana Soto"
    }

    @Test
    fun `login usa valores por defecto con datos incompletos o invalidos`() = runTest {
        coEvery { api.login(any()) } returns
                Response.success(auth(nombre = null, rol = "inexistente", turno = null, sucursalId = null, token = null))

        val op = repo.login("OP-1", "123456").getOrNull()!!

        op.nombre shouldBe "Operador"
        op.rol shouldBe Rol.TERRENO
        op.turno shouldBe Turno.MANANA
        op.sucursalId shouldBe 1
        verify(exactly = 0) { tokens.saveToken(any()) }
    }

    @Test
    fun `login con respuesta HTTP de error cae al operador local`() = runTest {
        coEvery { api.login(any()) } returns httpError(401)
        coEvery { dao.findByCode("OP-1") } returns operador("OP-1", pin = "123456")

        repo.login("OP-1", "123456").isSuccess shouldBe true
    }

    @Test
    fun `login local falla con PIN incorrecto`() = runTest {
        coEvery { api.login(any()) } throws RuntimeException("sin red")
        coEvery { dao.findByCode("OP-1") } returns operador("OP-1", pin = "123456")

        repo.login("OP-1", "000000").exceptionOrNull()?.message shouldBe "PIN incorrecto"
    }

    @Test
    fun `login local falla si el operador no existe`() = runTest {
        coEvery { api.login(any()) } returns httpError(500)
        coEvery { dao.findByCode("NOPE") } returns null

        repo.login("NOPE", "123456").exceptionOrNull()?.message shouldBe "Operador no encontrado"
    }

    @Test
    fun `datitos siembra operadores solo cuando la tabla esta vacia`() = runTest {
        coEvery { dao.contar() } returns 0
        repo.datitos()
        coVerify(exactly = MockData.operadoresIniciales.size) { dao.agregarOperador(any()) }
    }

    @Test
    fun `datitos no siembra si ya hay operadores`() = runTest {
        coEvery { dao.contar() } returns 3
        repo.datitos()
        coVerify(exactly = 0) { dao.agregarOperador(any()) }
    }

    @Test
    fun `find delega en el DAO`() = runTest {
        coEvery { dao.findByCode("OP-1") } returns operador("OP-1")
        repo.find("OP-1")?.codigo shouldBe "OP-1"
    }
}