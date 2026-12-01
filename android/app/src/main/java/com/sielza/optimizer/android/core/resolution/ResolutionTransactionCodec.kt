package com.sielza.optimizer.android.core.resolution

import com.sielza.optimizer.android.domain.resolution.DisplayState
import com.sielza.optimizer.android.domain.resolution.ResolutionMode
import com.sielza.optimizer.android.domain.resolution.ResolutionTransaction
import com.sielza.optimizer.android.domain.resolution.ResolutionTransactionStatus

/** Serialización pura para persistir la transacción de resolución. */
object ResolutionTransactionCodec {

    // 14 líneas: id, createdAt, deadline, origW, origH, origDpi, tgtW, tgtH, tgtDpi, mode, status, reason, origRefresh, tgtRefresh
    private const val LINES = 14

    fun encode(tx: ResolutionTransaction): String = buildString {
        append(tx.id).append('\n')
        append(tx.createdAtMillis).append('\n')
        append(tx.confirmationDeadlineMillis).append('\n')
        append(tx.original.widthPx).append('\n')
        append(tx.original.heightPx).append('\n')
        append(tx.original.densityDpi).append('\n')
        append(tx.target.widthPx).append('\n')
        append(tx.target.heightPx).append('\n')
        append(tx.target.densityDpi).append('\n')
        append(tx.mode.name).append('\n')
        append(tx.status.name).append('\n')
        append(sanitize(tx.reason)).append('\n')
        append(tx.original.refreshRateHz).append('\n')
        append(tx.target.refreshRateHz).append('\n')
    }

    fun decode(raw: String): ResolutionTransaction? {
        if (raw.isBlank()) return null
        val lines = raw.lineSequence().toList()
        if (lines.size < LINES) return null
        return try {
            val mode = runCatching { ResolutionMode.valueOf(lines[9]) }.getOrElse { ResolutionMode.REDUCED }
            val status = runCatching { ResolutionTransactionStatus.valueOf(lines[10]) }
                .getOrElse { ResolutionTransactionStatus.FAILED }
            ResolutionTransaction(
                id = lines[0],
                createdAtMillis = lines[1].toLong(),
                confirmationDeadlineMillis = lines[2].toLong(),
                original = DisplayState(
                    widthPx = lines[3].toInt(),
                    heightPx = lines[4].toInt(),
                    densityDpi = lines[5].toInt(),
                    refreshRateHz = lines[12].toFloatOrNull() ?: 0f,
                ),
                target = DisplayState(
                    widthPx = lines[6].toInt(),
                    heightPx = lines[7].toInt(),
                    densityDpi = lines[8].toInt(),
                    refreshRateHz = lines[13].toFloatOrNull() ?: 0f,
                ),
                mode = mode,
                status = status,
                reason = lines[11],
            )
        } catch (_: Throwable) {
            null
        }
    }

    private fun sanitize(value: String): String = value.replace('\n', ' ').replace('\r', ' ')
}
