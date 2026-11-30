package com.sielza.optimizer.android.core.rollback

import android.content.Context
import androidx.core.content.edit

class RollbackStore(context: Context) {

    private val prefs = context.getSharedPreferences("sielza_rollback", Context.MODE_PRIVATE)

    fun save(record: ChangeRecord) {
        val updated = RollbackHistory.upsert(history(), record)
        prefs.edit {
            putString(KEY_HISTORY, RollbackCodec.encodeAll(updated))
        }
    }

    fun history(): List<ChangeRecord> = RollbackCodec.decode(loadRaw())

    private fun loadRaw(): String = prefs.getString(KEY_HISTORY, "") ?: ""

    private companion object {
        const val KEY_HISTORY = "history"
    }
}
