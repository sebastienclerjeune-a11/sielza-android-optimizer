package com.sielza.optimizer.android.domain

/** Recomendación de launcher/modo ligero. Nunca se aplica automáticamente. */
data class LightAdvice(val title: String, val detail: String)

object LauncherAdvisor {
    fun build(
        launcherLabel: String,
        totalMemoryMb: Long,
        availableMemoryMb: Long,
    ): List<LightAdvice> {
        val lowRam = totalMemoryMb <= CapabilityEvaluator.LOW_RAM_DETECTED_MB
        val tight = availableMemoryMb > 0L && availableMemoryMb < totalMemoryMb / 5L
        return buildList {
            add(
                LightAdvice(
                    "Launcher detectado",
                    "Launcher predeterminado: $launcherLabel. Sielza no lo cambia ni lo detiene.",
                ),
            )
            add(
                LightAdvice(
                    "Ajustes de apps predeterminadas",
                    "Si quieres otro launcher, cámbialo tú desde Ajustes > Aplicaciones > Predeterminadas.",
                ),
            )
            if (lowRam || tight) {
                add(
                    LightAdvice(
                        "Equipo con poca RAM disponible",
                        "Revisa widgets y apps que se inician solas desde los ajustes de cada app. " +
                            "No uses limpiadores de RAM: matar procesos puede romper notificaciones y alarmas.",
                    ),
                )
            } else {
                add(
                    LightAdvice(
                        "Revisión de segundo plano",
                        "Puedes revisar apps en segundo plano desde Ajustes > Aplicaciones. " +
                            "Sielza no cierra procesos por su cuenta.",
                    ),
                )
            }
            add(
                LightAdvice(
                    "Modo ligero",
                    "Usa las opciones de ahorro del propio sistema y reduce animations/widgets desde Ajustes. " +
                        "Cualquier cambio lo haces tú y es reversible.",
                ),
            )
        }
    }
}

/** Paso de preparación previa al juego. Solo acciones externas y autorizadas. */
data class PrepStep(
    val id: String,
    val title: String,
    val detail: String,
    val requiresUserAction: Boolean,
)

object FreeFirePrepAdvisor {

    fun build(
        gameDetected: Boolean,
        thermalLabel: String,
        availableMemoryMb: Long,
        totalMemoryMb: Long,
        powerSave: Boolean,
        notificationPolicyAccess: Boolean,
        activeHzKnown: Boolean,
    ): List<PrepStep> = buildList {
        add(
            PrepStep(
                "P01",
                "Juego detectado",
                if (gameDetected) {
                    "Free Fire o Free Fire Max visible. La compatibilidad real se confirma en el plan de pruebas por modelo."
                } else {
                    "No detectado en este dispositivo. Instálalo desde la tienda oficial si quieres usar este perfil."
                },
                requiresUserAction = !gameDetected,
            ),
        )
        add(
            PrepStep(
                "P02",
                "Estado térmico",
                "Térmico: $thermalLabel. Si aparece Moderado o superior, espera a que baje antes de una sesión larga.",
                requiresUserAction = true,
            ),
        )
        add(
            PrepStep(
                "P03",
                "Memoria disponible",
                if (totalMemoryMb > 0L) {
                    "RAM libre al detectar: $availableMemoryMb MB de $totalMemoryMb MB. Cierra tus apps manualmente si está muy baja."
                } else {
                    "RAM no disponible: Android no expuso el dato."
                },
                requiresUserAction = true,
            ),
        )
        add(
            PrepStep(
                "P04",
                "Ahorro de energía y Hz",
                if (powerSave) {
                    "Ahorro activo: puede limitar rendimiento y Hz. Desactívalo desde Ajustes solo si lo consideras seguro."
                } else {
                    "Ahorro desactivado. Hz activo: ${if (activeHzKnown) "detectado en Monitor" else "No disponible"}."
                },
                requiresUserAction = powerSave,
            ),
        )
        add(
            PrepStep(
                "P05",
                "Notificaciones (DND)",
                if (notificationPolicyAccess) {
                    "Permiso concedido. Puedes activar No Molestar manualmente desde Ajustes antes de jugar."
                } else {
                    "Sin permiso. Si quieres silenciar notificaciones, concede acceso desde Ajustes > Notificaciones."
                },
                requiresUserAction = !notificationPolicyAccess,
            ),
        )
        add(
            PrepStep(
                "P06",
                "Apps en segundo plano",
                "Revisa desde Ajustes las apps que sincronizan. No detengas llamadas, alarmas, accesibilidad ni seguridad.",
                requiresUserAction = true,
            ),
        )
        add(
            PrepStep(
                "P07",
                "Registro local",
                "Sielza guarda solo qué pasos revisaste, sin datos personales. No modifica archivos ni APK del juego.",
                requiresUserAction = false,
            ),
        )
    }
}
