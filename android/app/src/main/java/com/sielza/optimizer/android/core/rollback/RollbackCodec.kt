package com.sielza.optimizer.android.core.rollback

/**
 * Serialización pura del historial de rollback. Sin Android y sin prefs,
 * para poder probarla en JVM.
 *
 * Formato: 7 líneas por registro, en orden (el más reciente primero).
 */
object RollbackCodec {

    private const val LINES_PER_RECORD = 7

    fun encode(record: ChangeRecord): String = buildString {
        append(record.id).append('\n')
        append(record.profileId).append('\n')
        append(record.title).append('\n')
        append(record.timestamp).append('\n')
        append(record.appliedActions.joinToString("|")).append('\n')
        append(record.reversible).append('\n')
        append(record.status).append('\n')
    }

    fun encodeAll(records: List<ChangeRecord>): String =
        records.joinToString(separator = "") { encode(it) }

    fun decode(raw: String): List<ChangeRecord> {
        if (raw.isBlank()) return emptyList()

        return raw.lineSequence()
            .chunked(LINES_PER_RECORD)
            .mapNotNull { lines ->
                if (lines.size < LINES_PER_RECORD) return@mapNotNull null
                ChangeRecord(
                    id = lines[0],
                    profileId = lines[1],
                    title = lines[2],
                    timestamp = lines[3],
                    appliedActions = if (lines[4].isBlank()) emptyList() else lines[4].split("|"),
                    reversible = lines[5].toBooleanStrictOrNull() ?: false,
                    status = lines[6],
                )
            }
            .toList()
    }
}

/** Reglas puras del historial: un id actualizado reemplaza al anterior, no lo duplica. */
object RollbackHistory {

    fun upsert(existing: List<ChangeRecord>, record: ChangeRecord): List<ChangeRecord> =
        listOf(record) + existing.filterNot { it.id == record.id }
}
