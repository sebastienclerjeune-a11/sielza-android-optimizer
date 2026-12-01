package com.sielza.optimizer.android.domain.resolution

/** Lógica pura de la transacción de resolución. Independiente de Compose y de Android. */
object ResolutionTransactionLogic {

    const val DEFAULT_CONFIRMATION_WINDOW_MS: Long = 15_000L

    fun createPending(
        id: String,
        nowMillis: Long,
        original: DisplayState,
        target: DisplayState,
        mode: ResolutionMode,
        confirmationWindowMs: Long = DEFAULT_CONFIRMATION_WINDOW_MS,
    ): ResolutionTransaction {
        require(confirmationWindowMs > 0) { "confirmationWindowMs debe ser > 0" }
        return ResolutionTransaction(
            id = id,
            createdAtMillis = nowMillis,
            confirmationDeadlineMillis = nowMillis + confirmationWindowMs,
            original = original,
            target = target,
            mode = mode,
            status = ResolutionTransactionStatus.PENDING_CONFIRMATION,
            reason = "Cambio aplicado a la espera de confirmación del usuario.",
        )
    }

    /** Evalúa si la transacción venció sin confirmación. */
    fun evaluateOnResume(
        tx: ResolutionTransaction?,
        nowMillis: Long,
    ): ResolutionTransaction? {
        tx ?: return null
        if (tx.status != ResolutionTransactionStatus.PENDING_CONFIRMATION) return tx
        return if (nowMillis > tx.confirmationDeadlineMillis) {
            tx.copy(
                status = ResolutionTransactionStatus.ROLLBACK_REQUIRED,
                reason = "El usuario no confirmó a tiempo. Se requiere restauración automática/comprobada.",
            )
        } else {
            tx
        }
    }

    fun confirm(tx: ResolutionTransaction): ResolutionTransaction {
        if (tx.status != ResolutionTransactionStatus.PENDING_CONFIRMATION) return tx
        return tx.copy(status = ResolutionTransactionStatus.CONFIRMED, reason = "Usuario confirmó que la pantalla funciona.")
    }

    fun markRestored(tx: ResolutionTransaction, reason: String = "Valores originales restaurados."): ResolutionTransaction =
        tx.copy(status = ResolutionTransactionStatus.RESTORED, reason = reason)

    fun markFailed(tx: ResolutionTransaction, reason: String): ResolutionTransaction =
        tx.copy(status = ResolutionTransactionStatus.FAILED, reason = reason)

    /** Solo se permite iniciar otra transacción si no hay una pendiente peligrosa. */
    fun canStartNewTransaction(tx: ResolutionTransaction?): Boolean {
        tx ?: return true
        return when (tx.status) {
            ResolutionTransactionStatus.CONFIRMED,
            ResolutionTransactionStatus.RESTORED,
            ResolutionTransactionStatus.FAILED -> true
            ResolutionTransactionStatus.PENDING_CONFIRMATION,
            ResolutionTransactionStatus.ROLLBACK_REQUIRED -> false
        }
    }
}
