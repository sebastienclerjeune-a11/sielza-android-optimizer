Actúa como revisor de código Android/Kotlin para "Sielza Android Optimizer".

Lee estos archivos reales del repo:
- android/app/src/main/java/com/sielza/optimizer/android/MainActivity.kt
- android/app/src/main/java/com/sielza/optimizer/android/ui/components/MetricGauge.kt
- android/app/src/main/java/com/sielza/optimizer/android/ui/components/StatusChip.kt
- android/app/src/main/java/com/sielza/optimizer/android/domain/HealthGauge.kt
- android/app/src/main/java/com/sielza/optimizer/android/domain/PerformanceTier.kt

Contexto:
- App para gama baja/media enfocada en Free Fire.
- Sin INTERNET, sin analytics, sin cuentas.
- No modifica el juego, no usa macros/keymap/retícula.
- En MotionLevel.REDUCED la app debe evitar animaciones.
- Todo lo mostrado debe ser real y medible; nada de placeholders que parezcan funciones activas.

Revisa SOLO lectura, no edites archivos. Entrega en ESPAÑOL, markdown, máximo 500 palabras:
1. Errores reales o riesgos de crash/compilación.
2. Problemas de rendimiento en gama baja (recomposición, animaciones, Canvas).
3. Problemas de accesibilidad o de claridad para el usuario.
4. Cualquier texto o estado que pueda confundir y hacer parecer que la app aplica cambios cuando no lo hace.
5. Tres correcciones concretas priorizadas, con archivo y línea aproximada.

Si algo está bien, dilo en una línea; no rellenes.
