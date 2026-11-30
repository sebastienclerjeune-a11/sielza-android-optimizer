package com.sielza.optimizer.android.domain

/**
 * Espejo en código de docs/ACCIONES.md. Si se cambia una acción aquí, se actualiza ese documento.
 * A06 (limpiar caché) queda documentada pero fuera del MVP: su reversión no es fiable.
 */
object ActionCatalog {

    val all: List<ActionDefinition> = listOf(
        ActionDefinition(
            id = "A01",
            name = "DND reversible durante sesión de juego",
            whatChanges = "Filtro de interrupciones del sistema mientras dure la sesión.",
            whyItHelps = "Reduce notificaciones que interrumpen el juego.",
            permissions = listOf("Acceso a la política de notificaciones (concedido por el usuario)"),
            compatibility = "Android 13-15 como soporte MVP; requiere permiso especial.",
            risk = Risk.MEDIO,
            metricToWatch = "Interrupciones bloqueadas, duración de sesión y restauración confirmada.",
            revert = "Guardar filtro anterior y restaurarlo al terminar.",
            status = ActionStatus.SEGURA,
            capability = Capability.DND,
        ),
        ActionDefinition(
            id = "A02",
            name = "Monitor de salud sin Shizuku",
            whatChanges = "No cambia ajustes; solo mide.",
            whyItHelps = "Muestra calentamiento, RAM baja y estado del dispositivo.",
            permissions = listOf("Ninguno sensible; APIs térmicas según Android"),
            compatibility = "Según API disponible.",
            risk = Risk.BAJO,
            metricToWatch = "RAM disponible, temperatura de batería, estado térmico y batería.",
            revert = "No aplica.",
            status = ActionStatus.SEGURA,
            capability = Capability.MONITOR_SALUD,
        ),
        ActionDefinition(
            id = "A03",
            name = "Escala de animaciones del sistema",
            whatChanges = "Escalas de animación de ventana/transición.",
            whyItHelps = "Mejora la fluidez percibida en gama baja; no aumenta los FPS del juego.",
            permissions = listOf("Shizuku/ADB"),
            compatibility = "A verificar por modelo y versión de Android.",
            risk = Risk.MEDIO,
            metricToWatch = "Fluidez percibida y latencia de UI, no FPS del juego.",
            revert = "Guardar valores previos y restaurar.",
            status = ActionStatus.AVANZADA,
            capability = Capability.ANIMACIONES_SISTEMA,
        ),
        ActionDefinition(
            id = "A04",
            name = "Cambio de tasa de refresco",
            whatChanges = "Modo de pantalla entre los soportados por el dispositivo.",
            whyItHelps = "Puede mejorar fluidez si el dispositivo respeta el modo.",
            permissions = listOf("Shizuku/ADB para cambio a nivel de sistema"),
            compatibility = "Solo modos devueltos por el sistema; requiere verificación posterior.",
            risk = Risk.MEDIO,
            metricToWatch = "Modo real activo, temperatura y batería.",
            revert = "Volver al modo anterior. Nunca prometer 120/144 FPS.",
            status = ActionStatus.EXPERIMENTAL,
            capability = Capability.REFRESH_RATE,
        ),
        ActionDefinition(
            id = "A07",
            name = "Cambio de resolución/densidad (experimental)",
            whatChanges = "Modifica el tamaño lógico de pantalla y/o la densidad mediante Shizuku/ADB.",
            whyItHelps = "Puede reducir carga gráfica y calor; no garantiza más FPS.",
            permissions = listOf(
                "Shizuku/ADB",
                "Confirmación explícita del usuario",
                "Rollback automático y comando de recuperación",
            ),
            compatibility = "Solo dentro de límites seguros; el modo estirado queda bloqueado hasta revisión de políticas.",
            risk = Risk.ALTO,
            metricToWatch = "Resolución activa, legibilidad, temperatura y frame time si está disponible.",
            revert = "Restaurar tamaño y densidad originales; botón de emergencia y comando ADB documentado.",
            status = ActionStatus.EXPERIMENTAL,
            capability = Capability.RESOLUCION_PANTALLA,
        ),
        ActionDefinition(
            id = "A05",
            name = "FPS/frame time del juego (estimado)",
            whatChanges = "No cambia ajustes; intenta medir rendimiento del juego.",
            whyItHelps = "Permite validar optimizaciones reales si la vía es fiable.",
            permissions = listOf("Shizuku/shell, según la vía disponible"),
            compatibility = "Depende de Android y del fabricante; requiere spike técnico.",
            risk = Risk.MEDIO,
            metricToWatch = "Frame time mediana y p95; siempre etiquetado como estimado.",
            revert = "No aplica.",
            status = ActionStatus.EXPERIMENTAL,
            capability = Capability.FPS_JUEGO,
        ),
    )

    val mvpCandidates: List<ActionDefinition> =
        all.filter { it.status != ActionStatus.DESCARTADA }

    fun byId(id: String): ActionDefinition? = all.firstOrNull { it.id == id }
}
