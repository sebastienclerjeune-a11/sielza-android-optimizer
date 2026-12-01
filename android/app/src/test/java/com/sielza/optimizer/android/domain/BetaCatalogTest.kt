package com.sielza.optimizer.android.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BetaCatalogTest {

    @Test
    fun todasLasAreasTienenClasificacion() {
        assertEquals(15, BetaCatalog.features.size)
        BetaCatalog.features.forEach { feature ->
            assertTrue(feature.name.isNotBlank())
            assertTrue(feature.status.label.isNotBlank())
            assertTrue(feature.detail.isNotBlank())
        }
    }

    @Test
    fun operacionesPeligrosasNoSePresentanComoTerminadas() {
        val shizuku = BetaCatalog.byId("B09")!!
        assertEquals(BetaStatus.BLOQUEADA, shizuku.status)

        listOf("B02", "B03", "B04", "B05", "B06", "B07", "B08").forEach { id ->
            val status = BetaCatalog.byId(id)!!.status
            assertTrue(status != BetaStatus.IMPLEMENTADA_PROBADA)
        }
    }

    @Test
    fun distribucionAmpliaQuedaPendiente() {
        assertEquals(BetaStatus.PENDIENTE, BetaCatalog.byId("B14")!!.status)
        assertEquals(BetaStatus.PENDIENTE, BetaCatalog.byId("B15")!!.status)
    }
}
