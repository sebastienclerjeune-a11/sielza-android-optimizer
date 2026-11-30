Actúa como diseñador de producto y especialista en Jetpack Compose para una app Android llamada "Sielza Android Optimizer".

CONTEXTO DEL PROYECTO (no lo contradigas):
- App real, medible y reversible para teléfonos de gama baja/media, orientada a Free Fire / Free Fire Max.
- PROHIBIDO: root, exploits, modificar el juego, DLLs, texturas, APKs modificadas, macros, keymap, retícula, prometer 120/144 FPS, placebos.
- Sin permiso INTERNET, sin analytics, sin cuentas. Solo local.
- minSdk 24, compile/targetSdk 35. Kotlin + Jetpack Compose + Material3.
- La app detecta gama LOW/MID/HIGH y un MotionLevel (REDUCED/NORMAL/FULL). En gama baja debe reducir sus propios efectos.
- Paleta actual: bg #05070F, surface #0B1020, surfaceHigh #121A30, primary #00E5FF, secondary #7C4DFF, success #B6FF3B, warning #FFB020, danger #FF4D6D, text #E6F1FF, textMuted #8FA3BF.
- Pantalla principal actual: header con dispositivo/Android, chips de capacidades (Disponible/Experimental/Bloqueado), métricas RAM/batería/temperatura, plan de acciones incluidas/omitidas, historial de rollback.

TU TAREA (solo diseño, no escribas archivos):
Entrega un documento markdown en ESPAÑOL con:
1. Sistema de diseño HUD futurista cian/violeta: jerarquía visual, espaciado, radios, elevación, uso de rejilla de fondo y glow (sin blur pesado).
2. Especificación de 5 componentes Compose concretos: HudHeader, StatusChip, MetricGauge (arco en Canvas), ActionCard, PlanTimeline. Para cada uno: propósito, estados, parámetros sugeridos como firma Kotlin, y cómo cambia con MotionLevel.
3. Reglas de animación: duraciones, easing, qué animar y qué NO, cómo respetar la escala de animación del sistema y el modo REDUCED.
4. Reglas de accesibilidad: contraste, tamaños táctiles, texto, daltonismo, TalkBack.
5. Qué evitar explícitamente para que no parezca "app de hackeo" ni copia de GG Game Space.

Sé concreto y breve (máximo ~900 palabras). No inventes funciones que la app no tiene. No prometas FPS. Devuelve SOLO el markdown, sin preámbulo.
