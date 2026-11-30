# Revisión de código — GitHub Copilot CLI

- Fecha: 2026-11-30
- Herramienta: GitHub Copilot CLI 1.0.117 (cuenta `sebastienclerjeune-a11`)
- Comando: `copilot -p (Get-Content -Raw docs/revisiones/_prompt_copilot_hud.md)`
- Alcance: `MainActivity.kt`, `MetricGauge.kt`, `StatusChip.kt`, `HealthGauge.kt`, `PerformanceTier.kt`
- Modo: solo lectura; no editó archivos.

## Hallazgos

**1. Errores reales o riesgos de crash/compilación**
- No encontró un fallo claro de compilación o crash inmediato en los cinco archivos.
- Los cálculos manejan valores nulos y rangos; `fraction` y el porcentaje quedan recortados.
- Caso extremo: valores térmicos `NaN` o infinitos podrían llegar a `drawArc`, porque `coerceIn` no garantiza un resultado finito. Recomendó validar `isFinite()` en `HealthGauge.kt`.

**2. Rendimiento gama baja**
- Está bien: `REDUCED` devuelve directamente el objetivo y evita crear `animateFloatAsState`; no hay animaciones en ese nivel.
- Los tres `Canvas` son pequeños y simples, sin operaciones costosas.
- El panel entero puede recomponerse al actualizar salud; el coste es moderado.
- La fila fija de tres gauges puede desbordarse en pantallas estrechas o con fuente ampliada.

**3. Accesibilidad y claridad**
- `MetricGauge` ofrece una descripción accesible real.
- Los `StatusChip` muestran su estado con texto, no solo con color.
- Recomendó confirmar que el `Canvas` no duplica la descripción visible.
- “Gama alta” reduce animaciones, pero el texto no explica por qué la clasificación podría variar.

**4. Texto confuso sobre cambios aplicados**
- **Prioritario:** “MÉTRICAS EN VIVO” implicaba actualización continua, pero solo se refresca al abrir la pantalla o pulsar “Actualizar”.
- “Disponible” podía parecer una función activa; conviene “Detectado”/“Soportado”.
- “Incluida” podía interpretarse como aplicada; “Preparada” es menos ambiguo.
- “Reversible: sí” podía sugerir que la app restaura el perfil, aunque solo registra el estado.

## Correcciones priorizadas por Copilot

1. Cambiar “MÉTRICAS EN VIVO” por “Última lectura”.
2. Sustituir “Disponible”/“Incluida” por estados que no parezcan cambios activos.
3. Cambiar “Registrar perfil” por “Registrar previsto” y aclarar que no aplica cambios.

## Adoptado por OpenCode

- `MainActivity.kt`: “MÉTRICAS EN VIVO” → “ÚLTIMA LECTURA”.
- Chips de capacidad: “Disponible” → “Soportado”.
- Plan: “Incluida” → “Preparada”.
- Perfil: “Reversible” → “Reversión: manual prevista/no prevista”; botón “Registrar previsto”; línea “Solo registra la intención; no aplica cambios.”
- `HealthGauge.temperature`: rechaza `NaN` e infinitos y devuelve “N/D” neutral.
- Test añadido: `temperature_noFinita_noRompeElGauge`.
- `gradlew testDebugUnitTest assembleDebug` → BUILD SUCCESSFUL.

## No adoptado

- Cambiar la fila de gauges por un layout con scroll horizontal: con 84 dp por gauge cabe en 320 dp; se revisará en dispositivo real con fuente ampliada.
