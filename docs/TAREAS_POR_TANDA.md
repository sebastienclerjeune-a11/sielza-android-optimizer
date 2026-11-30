# Tandas de trabajo

Regla: una IA trabaja una tanda. Termina, deja resumen, y luego se integra.

## Tanda 0 - Base (OpenCode) ✅

- Crear `README.md`, `AGENTS.md`, `ROADMAP.md`, prompts y matriz inicial.
- Estado: completada.

## Tanda 1 - Revisión de arquitectura (Claude)

**Estado:** propuesta entregada e integrada; pendiente de aprobación del usuario.  
Claude no tuvo acceso directo al filesystem; revisó el contenido pegado y entregó `CLAUDE_TANDA1.md`, guardado en `docs/revisiones/CLAUDE_TANDA1.md`.  
**Resultado clave:** rollback debe ir antes de acciones reales; perfiles requieren catálogo de acciones; Shizuku opcional; FPS de otra app y refresh rate experimentales; privacidad local y sin INTERNET recomendadas.

## Tanda 2 - Esqueleto Android (Codex) ✅

**Estado:** completada e integrada.  
Codex creó el esqueleto en su carpeta; OpenCode lo copió a `android/`, agregó Gradle wrapper, configuró SDK y corrigió JVM target.  
APK debug compilado correctamente.

## Tanda 3 - Investigación de APIs (Gemini) ✅

**Estado:** completada e integrada.  
Entrega guardada en `docs/investigacion/GEMINI_APIS.md`.

## Tanda 4 - Automatización/validación (Goose)

**Estado:** pendiente de ejecución real.  
Goose explicó el plan pero no creó scripts en el repo. Prompt de reintento incluido en `prompts/04_GOOSE.md`.

## Tanda 5 - Módulo de detección (OpenCode)

**Estado:** completada.  
Se crearon `DeviceSnapshot.kt` y `DeviceDetector.kt`, y se actualizó `MainActivity.kt` con pantalla de diagnóstico.  
Se compila correctamente.

## Tanda 6 - Integración y compilación (OpenCode)

**Estado:** completada parcialmente.  
APK debug compilado después de la detección. Pendiente: prueba en dispositivo real y revisión posterior de Claude.
