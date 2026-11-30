# Tandas de trabajo

Regla: una IA trabaja una tanda. Termina, deja resumen, y luego se integra.

## Tanda 0 - Base (OpenCode) ✅

- Crear `README.md`, `AGENTS.md`, `ROADMAP.md`, prompts y matriz inicial.
- Estado: completada.

## Tanda 1 - Revisión de arquitectura (Claude)

**Estado:** pendiente.  
**Archivos permitidos:** solo lectura; puede proponer cambios en `docs/revisiones/CLAUDE_TANDA1.md`.  
**Tarea:** revisar `README.md`, `AGENTS.md`, `ROADMAP.md`, `COMPATIBILIDAD.md` y `ANALISIS_RESPUESTAS_COMUNIDAD.md`. Identificar riesgos de arquitectura, permisos, compatibilidad y seguridad. Proponer módulos Android y orden de implementación.

## Tanda 2 - Esqueleto Android (Codex)

**Estado:** pendiente.  
**Archivos permitidos:** `android/` y `settings.gradle.kts`, `build.gradle.kts` dentro del proyecto Android.  
**Tarea:** crear app Android Kotlin + Compose con paquete `com.sielza.optimizer.android`. Crear estructura de módulos/carpetas y pantalla inicial vacía. No implementarShizuku todavía.

## Tanda 3 - Investigación de APIs (Gemini)

**Estado:** pendiente.  
**Archivos permitidos:** `docs/investigacion/GEMINI_APIS.md`.  
**Tarea:** investigar APIs/Android para detección de RAM, modelos, refresh rate, temperatura, DND/notificaciones y Shizuku. Incluir límites reales y alternativas. No escribir código Android todavía.

## Tanda 4 - Automatización/validación (Goose)

**Estado:** pendiente.  
**Archivos permitidos:** `scripts/`.  
**Tarea:** crear scripts para verificar que no se prometan funciones prohibidas en docs/código, buscar datos personales y revisar que cada optimize tenga rollback. No tocar código Android.

## Tanda 5 - Integración (OpenCode)

**Estado:** pendiente.  
**Tarea:** integrar resultados, corregir conflictos, actualizar roadmap y preparar siguiente tanda.
