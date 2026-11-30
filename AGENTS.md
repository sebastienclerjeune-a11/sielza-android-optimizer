# Reglas para agentes e IA

Estas reglas aplican a Claude, Codex, Gemini, Goose, LM Studio, OpenCode y cualquier otra IA que trabaje en este proyecto.

## Objetivo

Construir una app Android de optimización real y segura para gama baja/media, con foco en Free Fire y Free Fire Max.

## Prohibido

- No prometer "aumentar FPS" de forma universal.
- No prometer 120/144 FPS si el dispositivo y el juego no lo soportan.
- No usar root temporal universal, exploits o métodos inseguros.
- No modificar el juego ni usar métodos que puedan dar ventaja competitiva o violar sus términos.
- No agregar mira/retículaoverlay sin revisión legal/política explícita.
- No borrar archivos del usuario sin confirmación.
- No desactivar paquetes críticos del sistema.
- No inventar permisos o capacidades de Android.
- No comitear correos, Discord, teléfonos ni datos personales debeta.

## Obligatorio para toda función

Cada optimización debe documentar:

- Nombre claro.
- Qué cambia exactamente.
- Por qué ayuda.
- Permisos necesarios.
- Compatibilidad: Android, marca/modelo, RAM, Shizuku/ADB.
- Riesgo: bajo/medio/alto.
- Cómo medir antes/después.
- Cómo revertir.
- Estado: `segura`, `avanzada`, `experimental`, `descartada`.

## Estilo de trabajo

- Tareas pequeñas, una tanda por IA.
- No editar archivos fuera de la tanda asignada.
- Si una IA hace cambios, debe dejar resumen: archivos tocados, decisiones, pruebas, pendientes.
- Antes de implementar, actualizar `docs/TAREAS_POR_TANDA.md`.
- Después de implementar, actualizar `ROADMAP.md`.

## Fuente de verdad

- Producto y alcance: `../docs/PROPUESTA_ANDROID_OPTIMIZER.md`
- Datos de comunidad: `../docs/ANALISIS_RESPUESTAS_COMUNIDAD.md`
- Reglas: este archivo.
- Backlog: `ROADMAP.md`
- Tandas: `docs/TAREAS_POR_TANDA.md`

## Stack previsto

- Kotlin
- Jetpack Compose
- Android API 24+ como objetivo base, MVP enfocado en Android 13-15
- Shizuku API para acciones avanzadas
- Módulos: detección, perfiles, Shizuku, monitor, rollback, UI
