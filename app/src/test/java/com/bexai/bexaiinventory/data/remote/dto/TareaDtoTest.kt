package com.bexai.bexaiinventory.data.remote.dto

import com.google.gson.Gson
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class TareaDtoTest {

    private val gson = Gson()

    @Test
    fun `TareaDto se parsea con todos los campos que envia el backend`() {
        val json = """
            {"id":5,"operadorCodigo":"OP-1001","titulo":"Conteo Diario Pasillo 04",
             "detalle":"12 SKUs pendientes de validación física","accion":"CONTINUAR",
             "tipo":"CONTEO","sucursalId":1,"pasillo":"B-04","completada":true}
        """.trimIndent()

        val dto = gson.fromJson(json, TareaDto::class.java)

        dto.id shouldBe 5L
        dto.operadorCodigo shouldBe "OP-1001"
        dto.titulo shouldBe "Conteo Diario Pasillo 04"
        dto.detalle shouldBe "12 SKUs pendientes de validación física"
        dto.accion shouldBe "CONTINUAR"
        dto.tipo shouldBe "CONTEO"
        dto.sucursalId shouldBe 1L
        dto.pasillo shouldBe "B-04"
        dto.completada shouldBe true
    }

    @Test
    fun `TareaDto tolera campos ausentes y completada queda en false`() {
        val dto = gson.fromJson("""{"id":7}""", TareaDto::class.java)

        dto.id shouldBe 7L
        dto.titulo shouldBe null
        dto.accion shouldBe null
        dto.tipo shouldBe null
        dto.pasillo shouldBe null
        dto.completada shouldBe false
    }

    @Test
    fun `TareaDto acepta pasillo null explicito como las recepciones`() {
        val dto = gson.fromJson(
            """{"id":9,"titulo":"Recepción Camión","tipo":"RECEPCION","pasillo":null,"completada":false}""",
            TareaDto::class.java
        )

        dto.tipo shouldBe "RECEPCION"
        dto.pasillo shouldBe null
    }

    @Test
    fun `una lista JSON del backend se parsea como lista de TareaDto`() {
        val json = """[{"id":1,"titulo":"A","completada":false},{"id":2,"titulo":"B","completada":true}]"""

        val lista = gson.fromJson(json, Array<TareaDto>::class.java).toList()

        lista.map { it.id } shouldBe listOf(1L, 2L)
        lista.map { it.completada } shouldBe listOf(false, true)
    }

    @Test
    fun `MetricasJornadaDto se parsea con las 5 metricas`() {
        val dto = gson.fromJson(
            """{"contados":2,"revision":2,"incongruencia":2,"pasillosOk":0,"pasillosTotal":2}""",
            MetricasJornadaDto::class.java
        )

        dto.contados shouldBe 2
        dto.revision shouldBe 2
        dto.incongruencia shouldBe 2
        dto.pasillosOk shouldBe 0
        dto.pasillosTotal shouldBe 2
    }

    @Test
    fun `MetricasJornadaDto deja en null las metricas ausentes`() {
        val dto = gson.fromJson("""{"contados":4}""", MetricasJornadaDto::class.java)

        dto.contados shouldBe 4
        dto.revision shouldBe null
        dto.incongruencia shouldBe null
        dto.pasillosOk shouldBe null
        dto.pasillosTotal shouldBe null
    }
}