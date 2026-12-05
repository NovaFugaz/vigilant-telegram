package com.bexai.bexaiinventory


import com.bexai.bexaiinventory.data.local.dao.DiferenciaStockInfo
import com.bexai.bexaiinventory.data.local.entity.AlertaEntity
import com.bexai.bexaiinventory.data.local.entity.Operador
import com.bexai.bexaiinventory.data.local.entity.ProductoEntity
import com.bexai.bexaiinventory.domain.model.Rol
import com.bexai.bexaiinventory.domain.model.Turno
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import androidx.lifecycle.SavedStateHandle
import io.mockk.every
import io.mockk.mockk

fun productoEntity(
    sku: String = "SKU-1",
    nombre: String = "Producto $sku",
    stock: Int = 10,
    minimo: Int = 5,
    sucursalId: Int = 1,
    pasillo: String = "P-01"
) = ProductoEntity(
    sku = sku, ean13 = "EAN-$sku", nombre = nombre, descripcion = "desc",
    stockTienda = stock, stockMinimo = minimo, unidadMedida = "UN", valor = 1000,
    pasillo = pasillo, estante = "E-01", nivel = "N-01", zona = "Z-01", sucursalId = sucursalId
)

fun alertaEntity(id: String = "A-1", severidad: String = "QUIEBRE_CRITICO", atendida: Boolean = false) =
    AlertaEntity(
        id = id, tituloAlerta = "titulo", sku = "SKU-1", ean13 = "", nombreProducto = "Prod",
        stockActual = 0, stockRequerido = 5, ubicacionNombre = "Pasillo 1",
        severidadAlerta = severidad, fechaIso = "2026-12-04", horaIso = "10:30:00", atendida = atendida
    )

fun operador(codigo: String, rol: Rol = Rol.TERRENO, pin: String = "123456") =
    Operador(codigo, "Operador $codigo", pin, rol, 1, Turno.MANANA)

fun diferencia(
    id: Int = 1, sku: String = "SKU-1", teorico: Int = 10, fisico: Int = 8, motivo: String = "Merma / Daño"
) = DiferenciaStockInfo(
    id, sku, "Producto $sku", "desc", teorico, fisico, fisico - teorico,
    motivo, "2026-12-04", "P-01", "E-01", "N-01", "Z-01"
)

fun <T> httpError(code: Int = 500): Response<T> = Response.error(code, "".toResponseBody(null))

fun savedState(vararg valores: Pair<String, Any?>): SavedStateHandle {
    val handle = mockk<SavedStateHandle>()
    valores.forEach { (clave, valor) -> every { handle.get<Any?>(clave) } returns valor }
    return handle
}