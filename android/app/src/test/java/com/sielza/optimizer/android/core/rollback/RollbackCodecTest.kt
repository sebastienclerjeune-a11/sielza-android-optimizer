package com.sielza.optimizer.android.core.rollback

import org.junit.Assert.assertEquals
import org.junit.Test

class RollbackCodecTest {

    private val record = ChangeRecord(
        id = "id-1",
        profileId = "ff-rendimiento",
        title = "Free Fire - Rendimiento",
        timestamp = "2026-11-30 17:11:50",
        appliedActions = listOf("Registrar estado inicial", "Preparar ajustes"),
        reversible = true,
        status = "REGISTRADO - SIN CAMBIOS REALES AÚN",
    )

    @Test
    fun encodeDecode_conservaTodosLosCampos() {
        val decoded = RollbackCodec.decode(RollbackCodec.encode(record))

        assertEquals(listOf(record), decoded)
    }

    @Test
    fun encodeAll_conservaElOrden() {
        val second = record.copy(id = "id-2", title = "Free Fire - Batería")

        val decoded = RollbackCodec.decode(RollbackCodec.encodeAll(listOf(record, second)))

        assertEquals(listOf("id-1", "id-2"), decoded.map { it.id })
    }

    @Test
    fun decode_ignoraBasuraIncompleta() {
        val raw = RollbackCodec.encode(record) + "linea-suelta\n"

        assertEquals(listOf(record), RollbackCodec.decode(raw))
    }

    @Test
    fun upsert_reemplazaElMismoIdSinDuplicar() {
        val second = record.copy(id = "id-2", title = "Free Fire - Batería")
        val updated = record.copy(status = "PENDIENTE DE RESTAURACIÓN MANUAL")

        val result = RollbackHistory.upsert(listOf(record, second), updated)

        assertEquals(listOf("id-1", "id-2"), result.map { it.id })
        assertEquals("PENDIENTE DE RESTAURACIÓN MANUAL", result.first().status)
        assertEquals(2, result.size)
    }

    @Test
    fun upsert_agregaUnIdNuevoAlFrente() {
        val third = record.copy(id = "id-3")

        val result = RollbackHistory.upsert(listOf(record), third)

        assertEquals(listOf("id-3", "id-1"), result.map { it.id })
    }
}
