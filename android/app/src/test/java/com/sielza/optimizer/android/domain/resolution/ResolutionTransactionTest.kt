package com.sielza.optimizer.android.domain.resolution

import com.sielza.optimizer.android.core.resolution.ResolutionTransactionCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResolutionTransactionTest {

    private val original = DisplayState(1080, 2400, 480)
    private val target = DisplayState(900, 2000, 480)

    @Test
    fun createPending_creaVentanaDeConfirmacion() {
        val tx = ResolutionTransactionLogic.createPending(
            id = "tx1",
            nowMillis = 1_000L,
            original = original,
            target = target,
            mode = ResolutionMode.REDUCED,
            confirmationWindowMs = 15_000L,
        )

        assertEquals(ResolutionTransactionStatus.PENDING_CONFIRMATION, tx.status)
        assertEquals(16_000L, tx.confirmationDeadlineMillis)
    }

    @Test
    fun evaluateOnResume_marcaRollbackRequeridoSiVencioSinConfirmar() {
        val tx = ResolutionTransactionLogic.createPending("tx1", 1_000L, original, target, ResolutionMode.REDUCED, 10_000L)

        val evaluated = ResolutionTransactionLogic.evaluateOnResume(tx, 12_000L)

        assertNotNull(evaluated)
        assertEquals(ResolutionTransactionStatus.ROLLBACK_REQUIRED, evaluated!!.status)
    }

    @Test
    fun evaluateOnResume_noCambiaAntesDelVencimiento() {
        val tx = ResolutionTransactionLogic.createPending("tx1", 1_000L, original, target, ResolutionMode.REDUCED, 10_000L)

        val evaluated = ResolutionTransactionLogic.evaluateOnResume(tx, 9_000L)

        assertEquals(ResolutionTransactionStatus.PENDING_CONFIRMATION, evaluated!!.status)
    }

    @Test
    fun confirm_cambiaEstadoAConfirmado() {
        val tx = ResolutionTransactionLogic.createPending("tx1", 1_000L, original, target, ResolutionMode.REDUCED)

        val confirmed = ResolutionTransactionLogic.confirm(tx)

        assertEquals(ResolutionTransactionStatus.CONFIRMED, confirmed.status)
    }

    @Test
    fun markRestored_yMarkFailed_registranEstadosFinales() {
        val tx = ResolutionTransactionLogic.createPending("tx1", 1_000L, original, target, ResolutionMode.REDUCED)

        val restored = ResolutionTransactionLogic.markRestored(tx)
        val failed = ResolutionTransactionLogic.markFailed(tx, "wm size falló")

        assertEquals(ResolutionTransactionStatus.RESTORED, restored.status)
        assertEquals(ResolutionTransactionStatus.FAILED, failed.status)
        assertTrue(failed.reason.contains("wm size"))
    }

    @Test
    fun canStartNewTransaction_bloqueaPendienteOPeligrosa() {
        val pending = ResolutionTransactionLogic.createPending("tx1", 1_000L, original, target, ResolutionMode.REDUCED)
        val required = pending.copy(status = ResolutionTransactionStatus.ROLLBACK_REQUIRED)
        val confirmed = pending.copy(status = ResolutionTransactionStatus.CONFIRMED)

        assertFalse(ResolutionTransactionLogic.canStartNewTransaction(pending))
        assertFalse(ResolutionTransactionLogic.canStartNewTransaction(required))
        assertTrue(ResolutionTransactionLogic.canStartNewTransaction(confirmed))
        assertTrue(ResolutionTransactionLogic.canStartNewTransaction(null))
    }

    @Test
    fun codec_roundTrip_persisteTransaccion() {
        val tx = ResolutionTransactionLogic.createPending("tx1", 1_000L, original, target, ResolutionMode.DPI, 15_000L)
            .copy(reason = "Prueba con\nsalto")

        val encoded = ResolutionTransactionCodec.encode(tx)
        val decoded = ResolutionTransactionCodec.decode(encoded)

        assertNotNull(decoded)
        assertEquals(tx.id, decoded!!.id)
        assertEquals(tx.status, decoded.status)
        assertEquals(tx.original.widthPx, decoded.original.widthPx)
        assertEquals(tx.target.densityDpi, decoded.target.densityDpi)
        assertEquals("Prueba con salto", decoded.reason)
    }

    @Test
    fun codec_decodeInvalidoDevuelveNull() {
        assertNull(ResolutionTransactionCodec.decode(""))
        assertNull(ResolutionTransactionCodec.decode("solo\nuna\nlinea"))
    }
}
