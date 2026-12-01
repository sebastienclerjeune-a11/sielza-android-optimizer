# Roadmap Sielza Android Optimizer

## Fase 0 - Base ✅

- [x] Crear carpeta del proyecto.
- [x] Crear README.
- [x] Crear reglas para IA (`AGENTS.md`).
- [x] Crear prompts por herramienta.
- [x] Crear matriz de compatibilidad inicial.
- [x] Crear tandas de trabajo.

## Fase 1 - Android MVP

### 1.1 Estructura Android
- [ ] Crear proyecto Android Kotlin + Compose.
- [ ] Configurar `applicationId: com.sielza.optimizer.android`.
- [ ] Configurar minSdk/base y targetSdk.
- [ ] Crear módulos/carpetas: `core/detection`, `core/profiles`, `core/shizuku`, `core/metrics`, `core/rollback`, `ui`.

### 1.1b Dominio y capacidades (Tanda 7)
- [x] Modelos puros de riesgo, estado, capacidad, disponibilidad, acción y plan.
- [x] Evaluador de capacidades con reglas de compatibilidad.
- [x] Catálogo de acciones coherente con `docs/ACCIONES.md`.
- [x] Plan que muestra acciones incluidas y omitidas con motivo.
- [x] 11 tests JVM; sin cambios al dispositivo.

### 1.2 Detección
- [x] Marca/modelo.
- [x] Versión Android / API level.
- [x] RAM aproximada.
- [x] CPU/ABI y núcleos disponibles cuando Android los expone (Tanda 20); GPU no se inventa.
- [x] Refresh rates soportados.
- [x] Paquete Shizuku detectado (solo paquete, aún no enlace real).
- [x] Paquetes Free Fire / Free Fire Max instalados.
- [x] Pantalla de diagnóstico en Compose.

### 1.3 Perfil FF / FF Max
- [x] Perfil Rendimiento.
- [x] Perfil Equilibrado.
- [x] Perfil Batería.
- [x] Confirmación antes de aplicar (base: botón “Registrar perfil” con explicación previa).
- [x] Registro de cambios aplicados (base: historial local; aún sin cambios reales del sistema).

### 1.3b UI y modo adaptativo (Tanda 10)
- [x] Tema oscuro cian/violeta.
- [x] Detección de gama LOW/MID/HIGH y nivel de movimiento.
- [x] Recomendaciones de ajustes dentro del juego.
- [x] HUD con gauges de RAM/batería/temperatura y chips de estado (Tanda 11).
- [x] Movimiento reducido aplicado al gauge del HUD.
- [x] Revisión real de HUD con Antigravity CLI y compactación a tarjeta `HudMetricsPanel` (Tanda 12).
- [x] Revisión de código real con GitHub Copilot CLI y aclaraciones de estado (Tanda 13).
- [x] Primera prueba real en dispositivo físico: I16 Pro Max, Android 12 (Tanda 14; 1/3 del gate G2).
- [x] Extender el movimiento reducido al fondo HUD y al anillo principal (Tanda 16).
- [x] Rediseño completo: navegación por pestañas, anillo grande y tarjetas (Tanda 16).
- [ ] Mockup por IA de imágenes (bloqueado: el generador devuelve “Invalid credential”).
- [ ] Música opcional de menú (licencia documentada).

### 1.3c Herramientas de la beta funcional (Tanda 20)
- [x] Detección con re-detección manual y selección informativa de la base detectada.
- [x] Display Booster: Hz activo, modos y resoluciones reales, ahorro de energía y guía de ajustes.
- [x] Kernel Lab: solo lectura de kernel/ABI/núcleos/térmico/memoria/gobernador si Android lo expone.
- [x] Bloatware Manager: inventario parcial, clasificación y protección de paquetes críticos.
- [x] Launcher y modo ligero: launcher detectado, recomendaciones por RAM y acceso a ajustes.
- [x] Brevent Manager: detección, explicación y guía oficial; sin comandos privados.
- [x] Free Fire Performance Mode: preparación externa y registro local de la revisión.
- [x] Matriz honesta de estados en Historial y `docs/BETA_TEST_PLAN.md`.
- [ ] Pruebas por cada modelo de la comunidad; ver `docs/BETA_TEST_PLAN.md`.

### 1.4 Monitor y rollback
- [x] RAM usada (monitor nivel 1).
- [x] Temperatura de batería y estado térmico cuando la API los expone.
- [x] Batería (nivel y estado de carga).
- [x] Comparativa antes/después con tolerancias (nivel 1).
- [ ] FPS/frame time en juego o overlay seguro (experimental, requiere spike).
- [x] Botón Restaurar (base: marca último cambio como pendiente; restauración real pendiente).
- [x] Historial de rollback actualiza por id en vez de duplicar registros (Tanda 15).

### 1.5 Shizuku
- [x] Detectar si el paquete Shizuku está instalado; enlace/permiso real pendiente (Tanda 20).
- [x] Explicación clara al usuario y catálogo permitido sin texto libre (Tanda 20).
- [x] Acciones seguras restringidas a lectura; escrituras bloqueadas (Tanda 20).
- [x] Fallback sin permisos avanzados: la app funciona igual sin Shizuku.

## Fase 1b - Funciones secundarias

- [ ] Limpieza de caché segura.
- [ ] Limitar apps en segundo plano.
- [x] Inventario visible y clasificación A/B/C/D sin listas universales (Tanda 20).
- [ ] Desactivar bloatware: bloqueado hasta lista verificada por modelo/firmware y restauración probada.
- [ ] Cambiar refresh rate: solo se informa y se abre guía oficial; cambio desde Sielza bloqueado.
- [x] Resolution Lab (arquitectura/UI/tests): modos Original, Reducida (misma relación), Estirada (experimental, bloqueada), DPI; preview, compatibilidad, advertencias, gate de seguridad, transacción de rollback persistente.
- [ ] Aplicar cambio real de resolución/densidad (bloqueado: requiere Shizuku activo + rollback verificado en laboratorio; sin valores fijos de dispositivo).
- [ ] Ajustes de animación UI.

## Fase 2 - Evaluar con cuidado

- [ ] Generador de sensibilidad como calculadora/recomendación.
- [ ] Visor FPS en tiempo real.
- [ ] Retícula: solo si pasa revisión de políticas del juego.
- [ ] Perfiles por modelo real.

## Fase 3 - iOS

- [ ] App de guía/monitoreo/recomendaciones dentro de lo permitido por Apple.
- [ ] No prometer optimización profunda del sistema.

## Estado actual

Fase 0 completada. Android base, detección, catálogo de perfiles e historial local implementados y compilados.

Claude Tanda 1 fue integrada en `docs/revisiones/CLAUDE_TANDA1.md`. Antes de acciones reales que cambien el dispositivo, aplicar los gates de Claude: aprobación de decisiones, prueba en dispositivo real, catálogo de acciones y documentos de privacidad/políticas.

Dominio/capacidades (Tanda 7) y monitor de salud nivel 1 (Tanda 8) completados, sin cambios al dispositivo. Siguiente fase recomendada: rollback robusto con diario, verificación y recuperación antes de Shizuku o perfiles reales.

Tanda 12: el HUD fue revisado por Antigravity CLI (cuenta personal verificada) y compactado; los gauges quedaron sobre el pliegue, con estados experimentales correctos y sin instanciar animación en gama baja. Build y 31 tests JVM en verde. Sigue pendiente la captura en teléfono real y el login de Copilot/Claude CLI.

Tanda 13: Copilot CLI quedó autenticado con `copilot login --device-code` y revisó el código en solo lectura. Se adoptaron sus avisos de claridad (“Última lectura”, “Soportado”, “Preparada”, “Registrar previsto”) y una guardia `isFinite()` en temperatura con test nuevo. Claude CLI sigue fuera: Console pide crédito y no se le atribuye trabajo.

Tanda 14: primera prueba en teléfono real (I16 Pro Max, Android 12, 3.845 MB RAM). El HUD coincidió con las métricas del sistema, la medición antes/después funcionó y no hubo crashes. Se corrigió el texto térmico (“Sin estrés” en vez de “0,0 nivel”). Gate G2 sigue en 1 de 3 dispositivos; sin Free Fire ni Shizuku en este equipo, no se habilitan acciones reales.

Tanda 15: prueba extra en BlueStacks MSI (Android 9, Free Fire instalado). Se validaron perfiles y registro, y se corrigió un bug real: marcar restauración duplicaba el historial. Ahora `RollbackCodec` + `RollbackHistory.upsert` actualizan por id. El emulador no cuenta para el gate G2.

Tanda 16: rediseño completo del HUD tras el feedback del usuario ("se ve como una mierda"). La pantalla dejó de ser un volcado de depuración y pasó a una app con navegación por pestañas (Inicio · Monitor · Juegos · Historial), fondo HUD, anillo grande de RAM, tarjetas y botones con gradiente, inspirada en el género GG Space / Game Turbo pero sin copiar nombre, iconos ni funciones de riesgo. Probado en el teléfono I16 Pro Max: las 4 pestañas abren, la medición antes/después sigue funcionando y no hay crashes. El generador de imágenes falló por credencial inválida, así que se implementó directo sin maqueta.

Tanda 17: segunda pasada "game booster" con revisión real de tres IAs en paralelo (Antigravity, Codex y Copilot; salidas en `docs/revisiones/ai_tanda17_*.md`). Se quitó la duplicación de cabecera, el anillo pasó a gradiente cyan→violeta con marcas y subvalor real, las métricas ganaron microbarra, la barra inferior píldora activa y las tarjetas resumen badge. Se añadieron métricas reales de solo lectura: almacenamiento (`StatFs`), refresco activo, núcleos, ABI, ahorro de energía, uptime y umbral de RAM. El botón grande sigue siendo "Analizar ahora" (mide de verdad, no simula un boost) y la comparativa concluye "sin cambio detectable" cuando corresponde. "Acerca de" (tocando SZ) acredita a las IAs y apunta a `docs/revisiones/`. Build y 42 tests JVM en verde; flujo de medición verificado en el I16 Pro Max. Pendiente: probar la pestaña Juegos con Free Fire en un dispositivo sano (BlueStacks quedó con servicios binder caídos) y completar el gate G2.

Tanda 18: se implementó **Resolution Lab** (pestaña Lab) con arquitectura real de dominio/persistencia/UI: modos Original, Reducida (misma relación), Estirada (experimental, bloqueada) y DPI; preview, relación de aspecto, compatibilidad, advertencias, gate de seguridad y transacción de rollback persistente independiente de Compose. Se añadió guía informativa BlueStacks (manual, sin control de PC) y sección que distingue Resolución/DPI/Hz/FPS reales. Se documentó `docs/ROOT_TEMPORAL_RESEARCH.md` clasificando KernelSU/KernelSU LKM/DFRoot/DirtyFrag/CVE-2026-43284/módulos FPS como VERIFICADO/NO VERIFICADO/RIESGOSO/NO IMPLEMENTABLE según corresponda; **no se integró ningún exploit ni root**. Aplicación real de wm size/density queda **deshabilitada** por seguridad: sin Shizuku real y sin rollback verificado en laboratorio. 62 tests JVM, 0 fallos; assembleDebug en verde.

Tanda 19: corrección de detección dinámica por dispositivo. Se eliminaron de producción el modelo/resolución fijos y la guardia del teléfono de pruebas: esos valores solo viven en fixtures de test. `DeviceDisplayFacts` separa modo activo, ventana de la app, área de contenido, densidad lógica, Hz activos, modos soportados y panel nativo (No disponible si Android no lo verifica). `DeviceDetector` lee cada dato por API; `DisplayFactsMapper` elige la base del Lab desde el equipo actual (modo activo → ventana lógica → No disponible). La detección se repite al abrir, al reanudar y con **Volver a detectar**, refrescando capacidades, plan, tier, perfiles, recomendaciones y opciones; se descarta la selección vieja. Reducidas usan el mismo factor para ancho y alto; estirada se marca como cambio de relación de aspecto y bloqueada. Se creó `docs/DETECCION_DISPOSITIVO.md`. 74 tests JVM, 0 fallos; compileDebugKotlin y assembleDebug en verde. Sin cambios reales de resolución/densidad.

Tanda 20: beta funcional y honesta sin rehacer la app. La barra inferior conserva 5 pestañas; el Lab pasa a un hub con selector horizontal de Resolución, Display, Kernel, Apps, Ligero, Brevent y Shizuku. Se añadió selección manual de la base detectada (solo cálculos), preparación previa de Free Fire con registro local, matriz de estados en Historial, catálogo Shizuku sin texto libre y detección de Brevent. Kernel Lab y Bloatware Manager son solo lectura: gobernadores "No disponible" si Android no los expone; listas verificadas vacías y desactivación bloqueada. Sin root, APIs ocultas, INTERNET ni cambios reales de resolución/DPI/Hz/paquetes. 95 tests JVM, 0 fallos; compileDebugKotlin y assembleDebug en verde. Queda APK de depuración para pruebas internas; la distribución amplia sigue pendiente de firma y pruebas por modelo (`docs/BETA_TEST_PLAN.md`).
