package com.sielza.optimizer.android.domain

/**
 * Catálogo permitido de operaciones. No existe campo de texto libre.
 * En esta beta todas las operaciones son de lectura y se ejecutan con APIs públicas;
 * las de escritura quedan explícitamente bloqueadas.
 */
data class AllowedOperation(
    val id: String,
    val title: String,
    val purpose: String,
    val compatibility: String,
    val risk: Risk,
    val permissions: String,
    val validation: String,
    val beforeState: String,
    val afterState: String,
    val restore: String,
    val status: BetaStatus,
    val readOnly: Boolean = true,
    val executor: String = "API pública de Android; sin texto libre ni shell arbitrario",
)

data class BlockedOperation(val id: String, val title: String, val reason: String)

object SafeCommandCatalog {

    val freeTextAllowed: Boolean = false

    val allowed: List<AllowedOperation> = listOf(
        AllowedOperation(
            id = "S01",
            title = "Leer modos de pantalla",
            purpose = "Mostrar modos y Hz informados por Android.",
            compatibility = "API 23+ cuando Display.getSupportedModes() está disponible.",
            risk = Risk.BAJO,
            permissions = "Ninguna especial.",
            validation = "Comparar modo activo con los modos devueltos.",
            beforeState = "No aplica: solo lectura.",
            afterState = "No aplica: solo lectura.",
            restore = "No aplica.",
            status = BetaStatus.IMPLEMENTADA_PROBADA,
        ),
        AllowedOperation(
            id = "S02",
            title = "Leer estado térmico y RAM",
            purpose = "Mostrar calentamiento y memoria disponible antes/después de una medición.",
            compatibility = "Según PowerManager/ActivityManager del dispositivo.",
            risk = Risk.BAJO,
            permissions = "Ninguna sensible.",
            validation = "Dos lecturas separadas por el usuario.",
            beforeState = "Lectura inicial registrada en memoria.",
            afterState = "Lectura final comparada con tolerancias.",
            restore = "No aplica.",
            status = BetaStatus.IMPLEMENTADA_PROBADA,
        ),
        AllowedOperation(
            id = "S03",
            title = "Leer inventario visible de apps",
            purpose = "Clasificar apps para dar recomendaciones; nunca como lista universal de desactivación.",
            compatibility = "Android 11+ limita la visibilidad de paquetes; se muestra como parcial.",
            risk = Risk.BAJO,
            permissions = "Sin QUERY_ALL_PACKAGES; consultas declaradas en el manifiesto.",
            validation = "Contrastar con Ajustes > Apps del dispositivo.",
            beforeState = "No aplica: solo lectura.",
            afterState = "No aplica: solo lectura.",
            restore = "No aplica.",
            status = BetaStatus.IMPLEMENTADA_PARCIAL,
        ),
        AllowedOperation(
            id = "S04",
            title = "Leer gobernador de CPU si es visible",
            purpose = "Mostrar información del kernel; no modificarla.",
            compatibility = "Depende de permisos de Android sobre sysfs.",
            risk = Risk.BAJO,
            permissions = "Ninguna; si falla se muestra 'No disponible'.",
            validation = "Comprobar que el valor leído no esté vacío.",
            beforeState = "No aplica: solo lectura.",
            afterState = "No aplica: solo lectura.",
            restore = "No aplica.",
            status = BetaStatus.IMPLEMENTADA_PARCIAL,
        ),
    )

    /**
     * Operaciones deliberadamente ausentes. Se documentan para que no se añadan
     * como texto libre en el futuro. No se copia ningún comando interno de Brevent.
     */
    val blocked: List<BlockedOperation> = listOf(
        BlockedOperation("X01", "Cambiar resolución/densidad", "Sin ejecutor verificado ni rollback independiente."),
        BlockedOperation("X02", "Cambiar frecuencia de pantalla", "Solo se ofrece guía de ajustes oficiales."),
        BlockedOperation("X03", "Desactivar paquetes", "Sin listas verificadas por modelo/firmware ni restauración garantizada."),
        BlockedOperation("X04", "Limpiar datos de apps (pm clear)", "Irreversible para el usuario; prohibido por política."),
        BlockedOperation("X05", "Forzar cierre de apps o procesos", "Puede romper llamadas, alarmas, notificaciones y accesibilidad."),
        BlockedOperation("X06", "Escribir gobernadores/frecuencias/voltajes", "Sin root ni escrituras en sysfs."),
        BlockedOperation("X07", "Suplantar modelo o spoofing", "Prohibido; la compatibilidad se decide por capacidades detectadas."),
        BlockedOperation("X08", "Comandos internos de terceros", "No se copia ni ejecuta documentación privada de Brevent."),
    )

    fun describesDangerousText(text: String): Boolean {
        val lower = text.lowercase()
        return listOf("pm clear", "force-stop", "app_process", "classpath", "wm size", "wm density", "setprop")
            .any { lower.contains(it) }
    }
}
