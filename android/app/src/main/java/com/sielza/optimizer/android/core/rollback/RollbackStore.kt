package com.sielza.optimizer.android.core.rollback

import android.content.Context
import androidx.core.content.edit

class RollbackStore(context: Context) {

    private val prefs = context.getSharedPreferences("sielza_rollback", Context.MODE_PRIVATE)

    fun save(record: ChangeRecord) {
        val current = loadRaw()
        val updated = buildString {
            append(record.id).append('\n')
            append(record.profileId).append('\n')
            append(record.title).append('\n')
            append(record.timestamp).append('\n')
            append(record.appliedActions.joinToString("|")).append('\n')
            append(record.reversible).append('\n')
            append(record.status).append('\n')
        }
        prefs.edit {
            putString(KEY_HISTORY, updated + current)
        }
    }

    fun history(): List<ChangeRecord> {
        val raw = loadRaw()
        if (raw.isBlank()) return emptyList()

        return raw.lineSequence()
            .chunked(7)
            .mapNotNull { lines ->
                if (lines.size < 7) return@mapNotNull null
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

    private fun loadRaw(): String = prefs.getString(KEY_HISTORY, "") ?: ""

    private companion object {
        const val KEY_HISTORY = "history"
    }
}
