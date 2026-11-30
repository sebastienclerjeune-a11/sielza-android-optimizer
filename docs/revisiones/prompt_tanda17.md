# Prompt para revisión IA — Tanda 17 (Sielza Android Optimizer)

Eres revisor de producto y de UI para una app Android nativa en Kotlin + Jetpack Compose.

## Proyecto
**Sielza Android Optimizer** (`com.sielza.optimizer.android`), optimizador para Android de gama baja/media con foco en Free Fire y Free Fire Max. minSdk 24, target 35. Versión actual: solo lectura, no aplica cambios reales al sistema.

## Reglas duras (no negociables)
- Nada de placebos ni métricas inventadas.
- No prometer FPS ni 120/144 Hz.
- Sin root, sin exploits, sin modificar el juego, sin DLLs/texturas/mod APKs.
- Sin overlay todavía, sin macros, sin keymap, sin crosshair.
- Todo cambio del sistema debe ser reversible; hoy la app NO aplica cambios.
- La app no tiene permiso `INTERNET` y no usa analytics.

## Estética buscada por el usuario
"Game booster" neón tipo **GG Space / Game Turbo**: fondo casi negro, cyan y violeta, anillo grande con número, tarjetas de vidrio oscuro, botón grande brillante, pestañas abajo. Pero con identidad propia de Sielza (no clonar nombre, iconos ni capturas).

## Código actual (léelo tú si puedes)
- `android/app/src/main/java/com/sielza/optimizer/android/MainActivity.kt` — navegación por pestañas Inicio/Monitor/Juegos/Historial; pantallas Home, Monitor, Juegos, Historial.
- `android/app/src/main/java/com/sielza/optimizer/android/ui/components/HudComponents.kt` — HudBackground, HudCard, GradientButton, OutlineHudButton, SectionHeader, HeroRing, MiniMetric, SummaryTile, HudInfoLine, HudBottomBar, TabIcon.
- `android/app/src/main/java/com/sielza/optimizer/android/ui/theme/Theme.kt` — tokens de color.
- `android/app/src/main/java/com/sielza/optimizer/android/core/detection/DeviceDetector.kt` y `DeviceSnapshot.kt`.
- `android/app/src/main/java/com/sielza/optimizer/android/domain/HealthGauge.kt`.

## Qué quiero de ti
Responde en **español**, en bullets, **máximo 450 palabras**:

1. **8 mejoras concretas de layout y jerarquía visual** para que se sienta un producto gamer y no una pantalla de depuración. Nada genérico: di qué composable cambia y cómo.
2. **Métricas REALES de solo lectura** que se puedan añadir sin root ni Shizuku (almacenamiento, tasa de refresco actual, núcleos de CPU, uptime, etc.) y **cómo leerlas** en API 24+ de forma segura.
3. **3 riesgos** de que la UI se vea falsa, sobrecargada o "de mentira".
4. **Qué NO harías** aunque quede bonito.

No propongas funciones de ventaja competitiva. No propongas overlay. Sé específico y breve.
