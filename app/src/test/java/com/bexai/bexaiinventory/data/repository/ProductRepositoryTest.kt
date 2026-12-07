package com.bexai.bexaiinventory.data.repository

import com.bexai.bexaiinventory.data.local.dao.ProductoDao
import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.data.local.seed.MockData
import com.bexai.bexaiinventory.data.remote.api.InventoryApiService
import com.bexai.bexaiinventory.data.remote.dto.ActualizarStockRequestDto
import com.bexai.bexaiinventory.data.remote.dto.PageResponseDto
import com.bexai.bexaiinventory.data.remote.dto.ProductoDto
import com.bexai.bexaiinventory.domain.model.UnidadMedida
import com.bexai.bexaiinventory.httpError
import com.bexai.bexaiinventory.productoEntity
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import retrofit2.Response

class ProductoRepositoryTest {

    private val dao = mockk<ProductoDao>(relaxed = true)
    private val api = mockk<InventoryApiService>()

    private fun pagina(vararg dtos: ProductoDto) = Response.success(PageResponseDto(content = dtos.toList()))

    @Test
    fun `sync inserta productos mapeados con la sucursal indicada`() = runTest {
        coEvery { api.listarProductos(any(), any(), any()) } returns
                pagina(ProductoDto(sku = "S1", nombre = "Leche", valor = 990.0))

        val result = ProductoRepository(dao, api).syncProductosDesdeApi(sucursalId = 3)

        result.isSuccess shouldBe true
        val slot = slot<List<ProductoEntity>>()
        coVerify { dao.insertarProductos(capture(slot)) }
        with(slot.captured.single()) {
            sku shouldBe "S1"
            sucursalId shouldBe 3
            unidadMedida shouldBe "UN"
            valor shouldBe 990L
        }
    }

    @Test
    fun `sync con pagina vacia no inserta`() = runTest {
        coEvery { api.listarProductos(any(), any(), any()) } returns pagina()

        ProductoRepository(dao, api).syncProductosDesdeApi().isSuccess shouldBe true
        coVerify(exactly = 0) { dao.insertarProductos(any()) }
    }

    @Test
    fun `sync con error HTTP o sin api falla`() = runTest {
        coEvery { api.listarProductos(any(), any(), any()) } returns httpError(503)

        ProductoRepository(dao, api).syncProductosDesdeApi().isFailure shouldBe true
        ProductoRepository(dao, null).syncProductosDesdeApi().isFailure shouldBe true
    }

    @Test
    fun `sync con excepcion falla`() = runTest {
        coEvery { api.listarProductos(any(), any(), any()) } throws RuntimeException("timeout")

        ProductoRepository(dao, api).syncProductosDesdeApi().isFailure shouldBe true
    }

    @Test
    fun `seed carga mock solo si falla la api y Room esta vacio`() = runTest {
        coEvery { dao.contarProductos() } returns 0
        ProductoRepository(dao, null).seedProductos()
        coVerify { dao.insertarProductos(MockData.productosIniciales) }
    }

    @Test
    fun `seed no carga mock si ya hay productos`() = runTest {
        coEvery { dao.contarProductos() } returns 12
        ProductoRepository(dao, null).seedProductos()
        coVerify(exactly = 0) { dao.insertarProductos(any()) }
    }

    @Test
    fun `buscarPorCodigo devuelve el producto local sin llamar a la api`() = runTest {
        coEvery { dao.buscarPorCodigo("S1", 1) } returns productoEntity("S1")

        val result = ProductoRepository(dao, api).buscarPorCodigo("S1", 1)

        result?.sku shouldBe "S1"
        coVerify(exactly = 0) { api.obtenerProductoPorCodigo(any()) }
    }

    @Test
    fun `buscarPorCodigo consulta la api y cachea cuando no existe local`() = runTest {
        coEvery { dao.buscarPorCodigo("S9", 2) } returns null
        coEvery { api.obtenerProductoPorCodigo("S9") } returns
                Response.success(ProductoDto(sku = "S9", nombre = "Remoto"))

        val result = ProductoRepository(dao, api).buscarPorCodigo("S9", 2)

        result?.nombre shouldBe "Remoto"
        coVerify { dao.insertarProductos(match { it.single().sucursalId == 2 }) }
    }

    @Test
    fun `buscarPorCodigo devuelve null si api falla, lanza o no existe`() = runTest {
        coEvery { dao.buscarPorCodigo(any(), any()) } returns null

        coEvery { api.obtenerProductoPorCodigo(any()) } returns httpError(404)
        ProductoRepository(dao, api).buscarPorCodigo("X", 1) shouldBe null

        coEvery { api.obtenerProductoPorCodigo(any()) } throws RuntimeException("red")
        ProductoRepository(dao, api).buscarPorCodigo("X", 1) shouldBe null

        ProductoRepository(dao, null).buscarPorCodigo("X", 1) shouldBe null
    }

    @Test
    fun `obtenerProductos mapea entidades a dominio`() = runTest {
        every { dao.obtenerProductosPorSucursal(1) } returns flowOf(listOf(productoEntity("S1", stock = 3)))

        val producto = ProductoRepository(dao).obtenerProductos(1).first().single()

        producto.stockTienda shouldBe 3
        producto.unidadMedida shouldBe UnidadMedida.Unidades
        producto.Ubicacion.zona shouldBe "Z-01"
    }

    @Test
    fun `guardarProducto delega al DAO y sincroniza con el servidor`() = runTest {
        val entity = productoEntity("S1")
        coEvery { api.crearProducto(any()) } returns Response.success(ProductoDto(sku = "S1", nombre = entity.nombre))

        ProductoRepository(dao, api).guardarProducto(entity)

        coVerify { dao.insertarProductos(listOf(entity)) }
        coVerify { api.crearProducto(match { it.sku == "S1" && it.stockTienda == entity.stockTienda }) }
    }

    @Test
    fun `actualizarStock envia DTO a la api y actualiza Room si tiene exito`() = runTest {
        val requestEsperado = ActualizarStockRequestDto(sucursalId = 2, nuevoStock = 7)
        coEvery { api.actualizarStock("S1", requestEsperado) } returns
                Response.success(ProductoDto(sku = "S1", nombre = "Leche"))

        val result = ProductoRepository(dao, api).actualizarStock(
            sku = "S1",
            nuevoStock = 7,
            sucursalId = 2
        )

        result.isSuccess shouldBe true
        coVerify { api.actualizarStock("S1", requestEsperado) }
        coVerify { dao.actualizarStock("S1", 7) }
    }

    @Test
    fun `actualizarStock devuelve failure y no actualiza Room si la api falla`() = runTest {
        coEvery { api.actualizarStock(any(), any()) } returns httpError(500)

        val result = ProductoRepository(dao, api).actualizarStock(
            sku = "S1",
            nuevoStock = 7,
            sucursalId = 1
        )

        result.isFailure shouldBe true
        coVerify(exactly = 0) { dao.actualizarStock(any(), any()) }
    }

    @Test
    fun `actualizarStock sin api disponible actualiza solo Room`() = runTest {
        val result = ProductoRepository(dao, null).actualizarStock(
            sku = "S1",
            nuevoStock = 7,
            sucursalId = 1
        )

        result.isSuccess shouldBe true
        coVerify { dao.actualizarStock("S1", 7) }
    }
}