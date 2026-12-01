package com.sielza.optimizer.android.core.resolution

import android.content.Context
import androidx.core.content.edit
import com.sielza.optimizer.android.domain.resolution.ResolutionTransaction

/**
 * Persistencia independiente de la UI. Sobrevive al cierre de Compose/proceso
 * porque usa SharedPreferences; la decisión de rollback se evalúa al iniciar.
 */
class ResolutionTransactionStore(context: Context) {

    private val prefs = context.getSharedPreferences("sielza_resolution_tx", Context.MODE_PRIVATE)

    fun save(tx: ResolutionTransaction) {
        prefs.edit { putString(KEY_TX, ResolutionTransactionCodec.encode(tx)) }
    }

    fun load(): ResolutionTransaction? = ResolutionTransactionCodec.decode(prefs.getString(KEY_TX, "") ?: "")

    fun clear() {
        prefs.edit { remove(KEY_TX) }
    }

    private companion object {
        const val KEY_TX = "pending_tx"
    }
}
