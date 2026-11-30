Eres un ingeniero Android experto en Jetpack Compose. Trabajas en el repo de "Sielza Android Optimizer" (cwd actual).

REGLAS DEL PROYECTO (obligatorias):
- Kotlin + Compose + Material3, minSdk 24, compileSdk 35.
- Prohibido: root, modificar Free Fire, DLLs, texturas, macros, keymap, retícula, prometer 120/144 FPS, placebos, permiso INTERNET.
- La app tiene gama LOW/MID/HIGH y MotionLevel (REDUCED/NORMAL/FULL) en `domain/PerformanceTier.kt`. En gama baja se reducen efectos propios.

TAREA (no modifiques archivos; solo propón):
1. Lee `android/app/src/main/java/com/sielza/optimizer/android/MainActivity.kt`, `ui/theme/Theme.kt` y `domain/PerformanceTier.kt`.
2. Propón el código Kotlin/Compose real y compilable de DOS componentes reutilizables:
   a) `MetricGauge`: arco dibujado en Canvas, muestra un valor 0..1, etiqueta y valor numérico, color según estado. Si `motionLevel == REDUCED`, sin animación (valor directo); si no, animación corta con `animateFloatAsState` (150-250 ms).
   b) `StatusChip`: chip con texto y estado (AVAILABLE / EXPERIMENTAL / BLOCKED / UNKNOWN) con colores del tema.
3. Indica exactamente qué imports necesitan y en qué paquete deberían vivir (sugerencia: `ui/components/`).
4. Señala 3 riesgos concretos de rendimiento en gama baja y cómo los evitas.

Devuelve SOLO markdown en ESPAÑOL con los bloques de código completos. Máximo ~700 palabras de texto además del código.
