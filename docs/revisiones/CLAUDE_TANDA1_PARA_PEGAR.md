# Claude Tanda 1 — texto completo para pegar

Copia todo el contenido de este archivo desde la línea `INICIO DEL TEXTO PARA CLAUDE` hasta `FIN DEL TEXTO PARA CLAUDE` y pégalo en Claude.

INICIO DEL TEXTO PARA CLAUDE

Estás haciendo la Tanda 1 del proyecto Sielza Android Optimizer. No tienes acceso a mi disco ni a archivos adjuntos, así que te pegó el contenido íntegro de los documentos. No inventes contenido externo.

Tu tarea es redactar el contenido completo de `docs/revisiones/CLAUDE_TANDA1.md`, con esta estructura:

- Resumen ejecutivo
- Riesgos altos
- Cambios recomendados
- Arquitectura propuesta
- Orden de implementación
- Funciones descartadas/evaluar
- Preguntas para el usuario

No modifiques código Android. Devuelve el contenido como Markdown.

=====================================================================
ARCHIVO: prompts/00_REGLA_GLOBAL.md
=====================================================================

# Prompt global para cualquier IA

Objetivo: construir una app Android de optimización real y segura para gama baja/media, con foco en Free Fire y Free Fire Max, detección de hardware, integración Shizuku/ADB cuando aplique, monitor de rendimiento y rollback.

Reglas:
- Real, medible, reversible.
- No placebo.
- No root temporal universal.
- No prometer 120/144 FPS si hardware/juego no lo soporta.
- No modificar juegos ni dar ventaja competitiva.
- No publicar datos personales de beta.
- Cada función debe indicar permisos, riesgo, compatibilidad, medición y rollback.
- Trabaja solo la tanda asignada.
- Si no puedes editar archivos, escribe tu entrega en la ruta indicada.
- Al terminar, reporta: archivos tocados, decisiones, riesgos, pruebas y pendientes.

=====================================================================
ARCHIVO: AGENTS.md
=====================================================================

# Reglas para agentes e IA

Objetivo: Construir una app Android de optimización real y segura para gama baja/media, con foco en Free Fire y Free Fire Max.

Prohibido:
- No prometer "aumentar FPS" de forma universal.
- No prometer 120/144 FPS si el dispositivo y el juego no lo soportan.
- No usar root temporal universal, exploits o métodos inseguros.
- No modificar el juego ni usar métodos que puedan dar ventaja competitiva o violar sus términos.
- No agregar mira/retículaoverlay sin revisión legal/política explícita.
- No borrar archivos del usuario sin confirmación.
- No desactivar paquetes críticos del sistema.
- No inventar permisos o capacidades de Android.
- No comitear correos, Discord, teléfonos ni datos personales de beta.

Obligatorio para toda función:
- Nombre claro.
- Qué cambia exactamente.
- Por qué ayuda.
- Permisos necesarios.
- Compatibilidad: Android, marca/modelo, RAM, Shizuku/ADB.
- Riesgo: bajo/medio/alto.
- Cómo medir antes/después.
- Cómo revertir.
- Estado: segura, avanzada, experimental, descartada.

Estilo:
- Tareas pequeñas, una tanda por IA.
- No editar archivos fuera de la tanda asignada.
- Si una IA hace cambios, deja resumen: archivos tocados, decisiones, pruebas, pendientes.
- Antes de implementar, actualizar docs/TAREAS_POR_TANDA.md.
- Después de implementar, actualizar ROADMAP.md.

Stack previsto:
- Kotlin, Jetpack Compose.
- Android API 24+ como objetivo base, MVP enfocado en Android 13-15.
- Shizuku API para acciones avanzadas.
- Módulos: detección, perfiles, Shizuku, monitor, rollback, UI.

=====================================================================
ARCHIVO: README.md
=====================================================================

# Sielza Android Optimizer

Proyecto Android-first para optimización real de dispositivos gama baja/media, con perfiles para Free Fire y Free Fire Max, detección de hardware, integración con Shizuku/ADB cuando aplique, monitor de rendimiento y rollback.

Principios:
- Real, medible y reversible.
- No prometer mejoras universales ni falsas.
- No usar root temporal como función general.
- Solo cambiar tasa de refresco entre modos soportados por el dispositivo.
- Cada acción debe mostrar: qué hace, riesgo, permisos, compatibilidad y cómo revertirla.
- Las decisiones y prompts viven en este repo, no solo en chats de IA.

Estado actual:
- Fase 0: base de proyecto, reglas y prompts creados.
- Validación de comunidad: 52 respuestas.
- Código Android: Tanda 2 y Tanda 5 completadas; APK debug compilado; pantalla de diagnóstico implementada.

Flujo: Claude revisa arquitectura; Codex implementa tandas pequeñas; Gemini investiga APIs; Goose valida; LM Studio apoya offline; OpenCode integra.

=====================================================================
ARCHIVO: ROADMAP.md
=====================================================================

# Roadmap Sielza Android Optimizer

Fase 0 - Base completada.

Fase 1 - Android MVP:

1.1 Estructura Android:
- [x] Crear app Android Kotlin + Compose.
- [x] Configurar applicationId: com.sielza.optimizer.android.
- [x] Configurar minSdk/base y targetSdk.
- [x] Crear estructura de módulos/carpetas: core/detection, core/profiles, core/shizuku, core/metrics, core/rollback, ui.

1.2 Detección:
- [x] Marca/modelo.
- [x] Versión Android / API level.
- [x] RAM aproximada.
- [ ] CPU/GPU info disponible.
- [x] Refresh rates soportados.
- [x] Paquete Shizuku detectado, aún sin enlace real.
- [x] Paquetes Free Fire / Free Fire Max instalados.
- [x] Pantalla de diagnóstico en Compose.

1.3 Perfil FF / FF Max: pendiente.
1.4 Monitor y rollback: pendiente.
1.5 Shizuku: pendiente.

Fase 1b: limpieza caché segura, limitar apps en segundo plano, bloatware con lista blanca, cambiar refresh rate soportado, ajustes de animación UI.

Fase 2: generador sensibilidad, visor FPS, retícula solo si pasa revisión, perfiles por modelo.

Fase 3 iOS: guía/monitoreo dentro de lo permitido por Apple.

=====================================================================
ARCHIVO: docs/COMPATIBILIDAD.md
=====================================================================

# Matriz de compatibilidad inicial

Familias prioritarias: Samsung A baja/media, Infinix baja/media, Tecno, Redmi/Poco, Honor, Motorola/Oppo/Realme/ZTE/Vivo.

Capacidades a detectar:
- RAM total y disponible aproximada.
- API level y versión Android.
- Marca/modelo (Build).
- Refresh rates soportados.
- Estado de Shizuku.
- Paquetes Free Fire y Free Fire Max.

Reglas:
- Si RAM <= 4 GB: perfil Rendimiento por defecto.
- Si no hay refresh rates múltiples: ocultar opción de Hz.
- Si Shizuku no está activo: permitir solo funciones básicas y explicar cómo activarlo.
- Si FF/FF Max no está instalado: ocultar perfiles o marcar no disponible.
- Si modelo no está en matriz: usar detección por capacidades, no bloquear.

=====================================================================
ARCHIVO: docs/TAREAS_POR_TANDA.md
=====================================================================

# Tandas de trabajo

Tanda 0 Base: completada.
Tanda 1 Revisión Claude: pendiente de revisión real; Claude no pudo leer archivos locales; se creó prompt puente.
Tanda 2 Esqueleto Android Codex: completada e integrada; APK debug compilado.
Tanda 3 Investigación Gemini: completada e integrada.
Tanda 4 Goose: pendiente de ejecución real; no creó scripts.
Tanda 5 Detección: completada por OpenCode; DeviceSnapshot y DeviceDetector; MainActivity con diagnóstico; build correcto.
Tanda 6 Integración y compilación: completada parcialmente; APK compilado tras detección; pendiente prueba en dispositivo real y revisión Claude.

=====================================================================
ARCHIVO: ../docs/ANALISIS_RESPUESTAS_COMUNIDAD.md
=====================================================================

# Análisis de respuestas de la comunidad

52 respuestas principales; 39 ideas libres; 50 en beta. Validado contra exportación individual.

Hallazgos:
- 4 GB o menos RAM: 19/52 (36,5 %).
- Android 13-15: 37/52 (71,2 %).
- No saben versión Android: 10/52 (19,2 %).
- Lag/FPS: 37/52 (71,2 %), problema #1.
- Calentamiento: 19/52 (36,5 %), problema #2.
- Poca fluidez/Hz: 19/52 (36,5 %).
- Free Fire: 39/52 (75 %); Free Fire Max: 17/52 (32,7 %).
- Perfil FF/FF Max: 43/52 (82,7 %), función más pedida.
- Monitor FPS/RAM/temperatura: 18/52 (34,6 %).
- Aceptan Shizuku con instrucciones claras: 41/52 (78,8 %); condicional total 46/52 (88,5 %).
- Importancia máxima de revertir cambios: 24/52 (46,2 %).
- Confían si se muestra qué cambia exactamente: 39/52 (75 %).
- Beta: 32 Sí + 13 Tal vez = 45 candidatos. No publicar correos.

Segmentos:
- 4 GB o menos + lag: priorizar Rendimiento.
- Calor + FPS: monitor térmico obligatorio.
- No saben RAM/Android: detección automática.
- Peticiones 120/144 FPS: solo si soporte real.
- Sensibilidad/mira: evaluar políticas del juego.

MVP recomendado:
- Perfil FF/FF Max Rendimiento/Equilibrado/Batería.
- Detección automática.
- Modo juego DND reversible.
- Monitor FPS/frame time/RAM/temperatura/batería.
- Panel antes/después.
- Historial + Restaurar.
- Transparencia total.

No incluir root universal, promesas 120/144 garantizadas, retícula sin revisión, modificación del juego.

FIN DEL TEXTO PARA CLAUDE
