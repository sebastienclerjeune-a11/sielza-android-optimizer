package com.sielza.optimizer.android.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeCommandCatalogTest {

    @Test
    fun noHayTextoLibre() {
        assertFalse(SafeCommandCatalog.freeTextAllowed)
    }

    @Test
    fun catalogoSoloContieneLecturas() {
        SafeCommandCatalog.allowed.forEach { operation ->
            assertTrue(operation.readOnly)
            assertTrue(operation.validation.isNotBlank())
            assertTrue(operation.beforeState.isNotBlank())
            assertTrue(operation.afterState.isNotBlank())
            assertTrue(operation.restore.isNotBlank())
        }
    }

    @Test
    fun noSeCopianComandosInternosDeTerceros() {
        val allText = (SafeCommandCatalog.allowed.map { it.purpose } +
            SafeCommandCatalog.allowed.map { it.executor } +
            SafeCommandCatalog.blocked.map { it.reason }).joinToString(" ")
        assertFalse(SafeCommandCatalog.describesDangerousText(allText))
        assertFalse(allText.lowercase().contains("bootstrap"))
    }

    @Test
    fun operacionesDeEscrituraEstanBloqueadas() {
        assertTrue(SafeCommandCatalog.blocked.size >= 8)
        assertTrue(SafeCommandCatalog.blocked.any { it.id == "X03" })
        assertTrue(SafeCommandCatalog.blocked.any { it.id == "X06" })
        assertTrue(SafeCommandCatalog.describesDangerousText("pm clear com.example"))
    }
}
