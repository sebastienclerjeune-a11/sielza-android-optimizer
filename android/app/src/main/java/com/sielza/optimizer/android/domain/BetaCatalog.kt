package com.sielza.optimizer.android.domain

/**
 * Clasificación honesta exigida para la beta de la comunidad.
 * "Implementada y probada" significa probada en JVM dentro de este repositorio;
 * no implica prueba en todos los modelos de la comunidad.
 */
enum class BetaStatus(val label: String) {
    IMPLEMENTADA_PROBADA("Implementada y probada"),
    IMPLEMENTADA_PARCIAL("Implementada parcialmente"),
    EXPERIMENTAL("Experimental"),
    BLOQUEADA("Bloqueada"),
    PENDIENTE("Pendiente"),
}

data class BetaFeature(
    val id: String,
    val name: String,
    val status: BetaStatus,
    val detail: String,
)

/** Espejo en código del plan de pruebas. Si cambia aquí, se actualiza BETA_TEST_PLAN.md. */
object BetaCatalog {

    val features: List<BetaFeature> = listOf(
        BetaFeature(
            "B01",
            "Detección inteligente del dispositivo",
            BetaStatus.IMPLEMENTADA_PARCIAL,
            "Marca, modelo, Android, RAM, CPU/ABI, pantalla, DPI, Hz, térmico y almacenamiento se leen con APIs públicas. " +
                "El panel físico nativo y algunos modos quedan 'No disponible' cuando Android no los expone.",
        ),
        BetaFeature(
            "B02",
            "Resolution Lab",
            BetaStatus.IMPLEMENTADA_PARCIAL,
            "Calcula opciones desde la base detectada, conserva proporción en reducidas y separa estirada como experimental. " +
                "La aplicación real sigue bloqueada: sin Shizuku enlazado ni rollback verificado.",
        ),
        BetaFeature(
            "B03",
            "Display Booster",
            BetaStatus.IMPLEMENTADA_PARCIAL,
            "Muestra Hz activo, modos y resoluciones soportadas, ahorro de energía y guía de ajustes oficiales. " +
                "No cambia Hz desde Sielza.",
        ),
        BetaFeature(
            "B04",
            "Kernel Lab",
            BetaStatus.IMPLEMENTADA_PARCIAL,
            "Solo lectura de kernel, ABI, núcleos, térmico, memoria y gobernador si Android lo expone. Sin escrituras en sysfs.",
        ),
        BetaFeature(
            "B05",
            "Bloatware Manager",
            BetaStatus.IMPLEMENTADA_PARCIAL,
            "Inventario visible y clasificación A/B/C/D con protección de paquetes críticos. " +
                "No hay listas verificadas por firmware: desactivar paquetes está bloqueado.",
        ),
        BetaFeature(
            "B06",
            "Launcher y modo ligero",
            BetaStatus.IMPLEMENTADA_PARCIAL,
            "Identifica el launcher predeterminado, recomienda según RAM y abre ajustes de apps predeterminadas. " +
                "No cambia ni detiene launchers ni mata procesos.",
        ),
        BetaFeature(
            "B07",
            "Brevent Manager",
            BetaStatus.IMPLEMENTADA_PARCIAL,
            "Detecta la app, explica App Standby/Force Stop, requisitos de depuración y guía oficial. " +
                "Sin comandos privados ni integración automática.",
        ),
        BetaFeature(
            "B08",
            "Free Fire Performance Mode",
            BetaStatus.IMPLEMENTADA_PARCIAL,
            "Preparación externa: compatibilidad detectada, gráficos recomendados, pantalla/Hz/thermal, DND autorizado y registro local. " +
                "Sin tocar APK, partidas, sensibilidad, macros ni anti-cheat.",
        ),
        BetaFeature(
            "B09",
            "Shizuku / ADB",
            BetaStatus.BLOQUEADA,
            "Catálogo limitado y documentado, sin texto libre. No hay enlace Shizuku real ni ejecutor verificado; " +
                "ninguna operación de escritura se ejecuta en esta beta.",
        ),
        BetaFeature(
            "B10",
            "Optimización general",
            BetaStatus.IMPLEMENTADA_PARCIAL,
            "Análisis, almacenamiento, térmico, notificaciones, batería y perfiles adaptados a RAM. " +
                "Sin limpiezas indiscriminadas ni borrado de datos personales.",
        ),
        BetaFeature(
            "B11",
            "Diseño Gaming Premium",
            BetaStatus.IMPLEMENTADA_PARCIAL,
            "HUD oscuro cyan/violeta, tarjetas, gradientes suaves, microbarras y navegación inferior. " +
                "Sin copiar cifras de la imagen de referencia; pendiente de smoke en dispositivos reales.",
        ),
        BetaFeature(
            "B12",
            "Historial y rollback local",
            BetaStatus.IMPLEMENTADA_PROBADA,
            "Registro local de intenciones y transacciones con codificación/decodificación y expiración probadas en JVM. " +
                "No ejecuta cambios reales.",
        ),
        BetaFeature(
            "B13",
            "Monitor de salud sin Shizuku",
            BetaStatus.IMPLEMENTADA_PROBADA,
            "Lectura de RAM, batería, temperatura y estado térmico con comparación antes/después probada en JVM.",
        ),
        BetaFeature(
            "B14",
            "Distribución beta amplia",
            BetaStatus.PENDIENTE,
            "Requiere firma de publicación válida, pruebas por modelo y verificación de reversión en laboratorio. " +
                "Esta entrega genera APK de depuración para pruebas internas.",
        ),
        BetaFeature(
            "B15",
            "Limpieza de archivos temporales permitidos",
            BetaStatus.PENDIENTE,
            "Solo se ofrecen recomendaciones de almacenamiento. Borrar cachés o directorios puede eliminar datos " +
                "del usuario o romper apps; se implementaría solo con rutas permitidas, lista explícita y confirmación.",
        ),
    )

    fun byId(id: String): BetaFeature? = features.firstOrNull { it.id == id }

    fun blocked(): List<BetaFeature> = features.filter { it.status == BetaStatus.BLOQUEADA }
}
