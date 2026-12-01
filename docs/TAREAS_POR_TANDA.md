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

**Estado:** completada; revisión de Claude integrada.  
APK debug compilado después de la detección. Pendiente: prueba en dispositivo real (gate G2, ver `docs/DISPOSITIVOS_PRUEBA.md`).

## Tanda 7 - Dominio y capacidades (OpenCode) ✅

**Estado:** completada.

**Archivos tocados:**
- `android/app/src/main/java/com/sielza/optimizer/android/domain/DomainModels.kt`
- `android/app/src/main/java/com/sielza/optimizer/android/domain/CapabilityEvaluator.kt`
- `android/app/src/main/java/com/sielza/optimizer/android/domain/ActionCatalog.kt`
- `android/app/src/main/java/com/sielza/optimizer/android/domain/ProfilePlanner.kt`
- `android/app/src/test/java/com/sielza/optimizer/android/domain/CapabilityEvaluatorTest.kt`
- `android/app/src/test/java/com/sielza/optimizer/android/domain/ProfilePlannerTest.kt`
- `android/app/build.gradle.kts` (JUnit 4 para tests JVM)
- `ROADMAP.md`, este archivo.

**Decisiones:**
- Dominio 100 % Kotlin puro: sin Android, Shizuku, Compose ni `core`.
- Decisions por capacidades detectadas; el evaluador no recibe marca/modelo.
- Umbrales de RAM detectada con tolerancia: 3072 MB / 5120 MB.
- Recomendación de perfil explícita: nunca aplicación automática.
- FPS de juego queda NO disponible hasta spike validado, aunque Shizuku esté activo.
- `ActionCatalog` refleja `docs/ACCIONES.md`; A06 queda fuera del MVP.

**Pruebas:** 11 tests JVM pasados (`testDebugUnitTest`) y `assembleDebug` correcto.

**Pendiente:** conectar este dominio a la UI; pruebas en dispositivo real (gate G2).

## Tanda 8 - Monitor de salud nivel 1 (OpenCode) ✅

**Estado:** completada.

**Archivos tocados:**
- `core/metrics/HealthSnapshot.kt`, `core/metrics/HealthMonitor.kt`.
- `core/detection/CapabilityMapper.kt`.
- `domain/HealthComparison.kt`, `domain/HealthComparisonTest.kt`.
- `MainActivity.kt` (secciones de salud, capacidades, sugerencia y vista previa del plan).
- `AndroidManifest.xml`: `<queries>` limitado a FF, FF Max y Shizuku (necesario para que la detección funcione en Android 11+; no se usa `QUERY_ALL_PACKAGES`).
- `ROADMAP.md`, este archivo.

**Decisiones:**
- Monitor nivel 1 solo lectura: RAM, batería, temperatura, estado térmico y margen térmico cuando la API los expone.
- Sin Shizuku, sin INTERNET, sin servicio en segundo plano, sin FPS del juego.
- Comparativa antes/después con tolerancias: 5 % RAM, 2 puntos batería, 1 °C, 1 nivel térmico.
- Shizuku se reporta como no listo hasta que exista enlace real; detectar el paquete no basta.
- FPS del juego sigue bloqueado hasta spike técnico validado.

**Pruebas:** 16 tests JVM pasados y `assembleDebug` correcto.

**Pendiente:** probar en dispositivo real (gate G2) y verificar las APIs térmicas por fabricante.

## Tanda 9 - Rollback robusto y resolución experimental (OpenCode)

**Estado:** en progreso (solo catálogo, detección y bloqueo; **no se ejecutan cambios**).

**Hecho:**
- Detección de resolución y densidad de pantalla.
- Capacidad `RESOLUCION_PANTALLA` que exige Shizuku y resolución conocida.
- Acción A07 en `docs/ACCIONES.md` y `ActionCatalog`.
- Tests de que A07 no está disponible sin Shizuku.
- El modo “estirado” queda bloqueado hasta revisión de políticas.

**Pendiente antes de ejecutar `wm size` / `wm density`:**
- Diario persistente con valor previo y valor aplicado.
- Verificación posterior leyendo el valor real.
- Auto-reversión con cuenta atrás y botón de emergencia.
- Integración real de Shizuku y prueba en dispositivo físico.
- Revisión de términos del juego para el modo estirado.

**Límite:** la app solo muestra A07 como omitida; no modifica la pantalla.

## Tanda 10 - UI futurista y modo adaptativo (OpenCode)

**Estado:** completada parcialmente.

**Hecho:**
- Tema oscuro cian/violeta (`ui/theme/Theme.kt`).
- Clasificación LOW/MID/HIGH y nivel de movimiento por RAM/API.
- Recomendaciones de ajustes dentro del juego según la gama.
- Documento `docs/GUIA_AJUSTES_JUEGO.md` con el rechazo explícito a DLLs, texturas modificadas y APKs modificadas.
- Tests de clasificación y recomendaciones.

**Pendiente:**
- Aplicar el nivel de movimiento a las animaciones reales de Compose.
- Mockup visual antes de rediseñar todas las pantallas.
- Música opcional de menú con licencia documentada.
- Overlay: bloqueado hasta revisión de políticas.

**Límite:** no se modifica el juego, no se inyectan archivos y no se cambia la resolución.

## Tanda 11 - HUD con gauges y chips + pipeline real de IAs (OpenCode)

**Estado:** completada.

**Hecho:**
- `domain/HealthGauge.kt`: cálculo puro de RAM, batería y temperatura con tonos OK/WARN/DANGER/NEUTRAL y recorte 0..1.
- `ui/components/MetricGauge.kt` y `StatusChip.kt`: componentes propuestos por Codex, adaptados con tonos, accesibilidad y sin animación en `MotionLevel.REDUCED`.
- `MainActivity`: fila de 3 gauges reales y chips de estado en capacidades y plan.
- Tests de `HealthGaugeCalculator` (9 casos).
- Pipeline de IAs documentado en `docs/revisiones/REGISTRO_IA.md`.
- Codex integrado; Gemma 4 y Goose ejecutados en local; Claude pendiente de login.

**Pendiente:**
- Ver el HUD en dispositivo real (gate G2).
- Extender el movimiento reducido a más animaciones.
- Mockup visual y música opcional de menú.

**Límite:** los gauges son solo lectura; no aplican cambios al sistema ni al juego.

## Tanda 12 - Revisión real de Antigravity y compactación del HUD (OpenCode)

**Estado:** completada (UI); pendiente verla en dispositivo real.

**Herramientas usadas de verdad:**
- **Antigravity CLI 1.5.20** (`agy`), cuenta personal de Google verificada. Respondió `OK` a una prueba previa y luego revisó el HUD real.
- Entrada: `docs/revisiones/_prompt_antigravity_hud.md` (leído por stdin, modo plan).
- Salida: `docs/revisiones/ANTIGRAVITY_HUD.md`.
- OpenCode aplicó e integró los cambios, ejecutó tests y build.

**Cambios adoptados de Antigravity:**
- Los gauges suben encima del pliegue, dentro de una tarjeta `HudMetricsPanel` con título y chip “Solo lectura”.
- Padding principal 24 dp → 16 dp para que quepan 3 gauges sin apretarse.
- `RESOLUCION_PANTALLA` y `FPS_JUEGO` ahora se muestran como **Experimental**, no como **Bloqueado**, porque la app las tiene catalogadas pero deshabilitadas.
- En `MotionLevel.REDUCED` ya no se instancia `animateFloatAsState`: se dibuja el valor directo.
- La guía de ajustes del juego se resume en un chip “Guía manual · No cambia el juego” y una línea corta.

**Pruebas:**
- `gradlew testDebugUnitTest assembleDebug` → BUILD SUCCESSFUL.
- 31 tests JVM pasando.

**Pendiente:**
- Captura real del HUD en teléfono (gate G2).
- Claude CLI sigue sin sesión. Console pide crédito/pago, así que queda fuera mientras la cuenta no tenga plan Pro/Max o crédito de API.

**Límite:** no se ejecutó `wm size`, `wm density` ni ningún cambio del sistema.

## Tanda 13 - Revisión real de Copilot CLI y aclaraciones de estado (OpenCode)

**Estado:** completada (código y docs); pendiente dispositivo real.

**Login que funcionó:**
- `gh auth login --web` falló con timeout TLS contra GitHub.
- `copilot login --device-code` sí funcionó; cuenta `sebastienclerjeune-a11`.
- `copilot -p "Responde solo: OK"` → `OK`.

**Revisión real:**
- Copilot leyó en solo lectura `MainActivity.kt`, `MetricGauge.kt`, `StatusChip.kt`, `HealthGauge.kt` y `PerformanceTier.kt`.
- Salida guardada en `docs/revisiones/COPILOT_HUD.md`.
- Confirmó que `REDUCED` no crea animación y que los `Canvas` son baratos.

**Cambios adoptados:**
- “MÉTRICAS EN VIVO” → “ÚLTIMA LECTURA” (solo se refresca al pulsar Actualizar).
- Chip de capacidad “Disponible” → “Soportado”.
- Plan “Incluida” → “Preparada”.
- Perfil: “Reversión: manual prevista/no prevista”, botón “Registrar previsto” y aviso “Solo registra la intención; no aplica cambios.”
- `HealthGauge.temperature` rechaza `NaN` e infinitos; nuevo test `temperature_noFinita_noRompeElGauge`.

**Pruebas:**
- `gradlew testDebugUnitTest assembleDebug` → BUILD SUCCESSFUL.
- 32 tests JVM pasando.

**Pendiente:**
- Verificar en teléfono si la fila de 3 gauges aguanta fuente ampliada.
- Claude sigue sin sesión; no se le atribuye trabajo.

## Tanda 14 - Primera prueba real en dispositivo físico (OpenCode)

**Estado:** completada la prueba #1; gate G2 en **1 de 3** dispositivos.

**Dispositivo:**
- I16 Pro Max (fabricante “Welcome”), Android 12 / API 31.
- RAM total 3.845 MB; pantalla física 720x1560 / 320 dpi.
- Override preexistente: 360x780 / 160 dpi. La app **no** lo cambió.
- Sin Free Fire, sin FF Max y sin Shizuku.
- Instalación por ADB inalámbrico; versión 0.1.0.

**Verificado en el teléfono:**
- El HUD mostró RAM ~52 % libre, batería 52–54 % (cargando) y temperatura 29–33 °C, coherentes con `/proc/meminfo` y `dumpsys battery`.
- “Última lectura” ya no promete actualización continua.
- Flujo “Iniciar medición → Cerrar medición” funcionó.
- Comparativa real: “sin cambio detectable” en RAM, batería y temperatura; no se inventaron mejoras.
- Sin `FATAL EXCEPTION` ni ANR de la app.
- El estado térmico mostraba “0,0 nivel”; se corrigió a “Sin estrés → Sin estrés” con `HealthComparison.thermalLabel` y test.

**Evidencia:**
- `docs/evidencia/sielza_home_I16ProMax.png`
- `docs/evidencia/sielza_medicion_v2_I16ProMax.png`
- `docs/evidencia/sielza_ui3_I16ProMax.xml`
- `docs/evidencia/sielza_v3_result.xml`

**Pendiente:**
- Probar en 2 dispositivos más de familias distintas.
- Probar con Free Fire instalado.
- Revisar la fila de gauges con fuente ampliada.
- No se habilitan Shizuku, resolución ni cambios reales todavía.

## Tanda 15 - Prueba en emulador con Free Fire y fix de historial duplicado (OpenCode)

**Estado:** completada. El emulador **no cuenta** para el gate G2.

**Dispositivo:**
- BlueStacks MSI emulando SM-G998B, Android 9 / API 28, 7.965 MB RAM.
- Pantalla 1920x1080, 240 dpi.
- Free Fire instalado; sin Shizuku ni Google Play.
- Conexión: `adb connect 127.0.0.1:5556`.

**Verificado:**
- La app arranca y se ve bien en Android 9.
- Detecta Free Fire y muestra los perfiles Rendimiento, Equilibrado y Batería.
- “Registrar previsto” guarda el registro sin cambios reales.
- “Marcar último cambio para restaurar” cambia el estado a PENDIENTE.
- La fila de 3 gauges aguanta una pantalla de 1920 px.
- Sin crashes ni ANR.

**Bug real encontrado:**
- Marcar restauración **duplicaba** el registro en el historial: quedaba uno “REGISTRADO” y otro “PENDIENTE”.
- Causa: `RollbackStore.save` siempre prependía, incluso con el mismo id.

**Corrección:**
- `RollbackCodec`: serialización pura y testeable.
- `RollbackHistory.upsert`: reemplaza por id y conserva el orden.
- `RollbackStore` usa ambos.
- 5 tests nuevos de codec/upsert.
- Verificado en el emulador: queda **un solo registro** con estado PENDIENTE.

**Pendiente:**
- Repetir la prueba en teléfonos físicos.
- Implementar la restauración real cuando exista algo que restaurar.

## Tanda 16 - Rediseño completo del HUD (OpenCode)

**Estado:** implementado y probado en el teléfono real. Emulador con captura parcial.

**Origen:** el usuario probó la app y dijo que “se ve como una mierda”. Tenía razón: `MainActivity.kt` era una `Column` con scroll de `InfoRow` (marca, device, producto…), es decir, una pantalla de depuración, no una app de producto. La documentación de `DISENO_UI.md` prometía un HUD futurista que nunca se había implementado.

**Referencias del usuario:**
- Game Turbo (lanzador/booster con Shizuku).
- Booster con modo “SPACE”.
- GG Space (optimizador para Blood Strike).
- Video de 15 apps Shizuku (sin diseño único; descartado como referencia visual).

Del género se copió **solo el lenguaje visual** (oscuro, neón, anillo, tarjetas, tabs). No se copiaron nombre, iconos ni funciones de riesgo (crosshair, macros, keymap, “FPS garantizado”).

**Cambios:**
- `ui/theme/Theme.kt`: tokens públicos (`SielzaBg`, `SielzaSurface`, `SielzaPrimary`, etc.).
- `ui/components/HudComponents.kt` (nuevo): `HudBackground`, `HudCard`, `GradientButton`, `OutlineHudButton`, `SectionHeader`, `HeroRing`, `MiniMetric`, `SummaryTile`, `HudInfoLine`, `HudBottomBar` y `TabIcon` dibujado con Canvas (sin dependencias extra).
- `MainActivity.kt`: reescrito con navegación por pestañas **Inicio · Monitor · Juegos · Historial**.
  - Inicio: tarjeta de dispositivo, anillo grande de RAM, batería/temperatura/RAM libre, acciones y tarjetas-resumen.
  - Monitor: métricas completas, medición y capacidades/plan.
  - Juegos: guía manual + tarjetas de perfil.
  - Historial: tarjetas de registro y restauración.
- `enableEdgeToEdge()` + `systemBarsPadding()` para barras del sistema.
- El movimiento reducido aplica al fondo (brillos) y al anillo, no solo a los gauges pequeños.

**Verificado en el teléfono I16 Pro Max (Android 12):**
- Las 4 pestañas abren y muestran el contenido correcto (texto leído por `uiautomator`).
- Anillo al 59 % de RAM libre, coherente con el sistema.
- Mediciones: “Iniciar medición → Cerrar medición” y comparativa “sin cambio detectable”.
- Sin `FATAL EXCEPTION` ni ANR.

**Verificado en BlueStacks (Android 9):**
- Instala y arranca; captura de pantalla correcta.
- `uiautomator dump` se cae (“error: closed”) en ese emulador, así que la pestaña Juegos no se pudo verificar por texto allí; sí en el teléfono.

**Bloqueo:**
- El generador de imágenes del entorno devuelve **“Invalid credential”**, así que no hubo maqueta previa. Se implementó directo.

**Limitaciones:**
- La UI sigue mostrando datos reales pero **no aplica** cambios al sistema.
- No se probó con Free Fire en teléfono físico (sí en emulador, tanda 15).
- Gate G2 sigue en 1 de 3 teléfonos físicos.

## Tanda 17 - Look "game booster" real + revisión de 3 IAs (OpenCode)

**Estado:** implementado, compilado y probado en el teléfono real (I16 Pro Max, Android 12).

**Ideas del usuario:**
- "Ese sí" al rediseño de la Tanda 16.
- Quiere que se sienta como los game booster de los videos (GG Space / Game Turbo).
- "Es mi proyecto, quiero que trabaje con las AI": usar de verdad las IAs instaladas y dejarlo demostrable.

**Reglas que no se rompen aunque el look lo pida:**
- Nada de botón "BOOST" ni animación de limpieza: sería placebo y destruye la promesa del proyecto.
- El botón grande será **"Analizar ahora"**, que sí ejecuta algo real: toma de lectura del sistema.
- Sin overlay, macros, keymap, crosshair, FPS inventados ni temperatura de CPU/GPU sin fuente fiable.

**Revisión de IAs (en paralelo, sobre el código real):**
- Antigravity (`agy --mode plan`): 8 mejoras de jerarquía + métricas reales + riesgos.
- Codex (`codex exec --sandbox read-only`): 8 mejoras + métricas reales + qué no hacer.
- Copilot (`copilot -p`): primer intento falló por timeout del catálogo de modelos; se reintenta.
- Salidas guardadas en `docs/revisiones/ai_tanda17_*.md`.
- Prompts en `docs/revisiones/prompt_tanda17.md` (reproducible).

**Coincidencias que se adoptan:**
1. Quitar duplicación `HudTopBar` vs tarjeta "DISPOSITIVO".
2. `HeroRing` con gradiente cyan→violeta, marcas en el riel y subvalor real (GB usados / totales).
3. `MiniMetric` con microbarra de nivel.
4. `SummaryTile` con gradiente y badge en vez de "›".
5. `HudBottomBar` con píldora activa y barra luminosa superior.
6. Monitor en rejilla 2x2 de `MiniMetric`.
7. Métricas reales nuevas: almacenamiento (`StatFs`), refresco activo, núcleos de CPU, ABI, modo ahorro de energía, uptime y umbral de RAM.
8. Menos repetición de "solo lectura": una sola línea de honestidad, no en cada tarjeta.

**Se rechaza de las IAs:**
- No animar pulsos/radar continuos (gasta GPU en gama baja).
- No mostrar % de CPU ni FPS en vivo sin fuente fiable.
- No monospace en textos largos (solo cifras y unidades).

**Añadido propio (pedido del usuario):**
- Pantalla "Acerca de" (tocando el emblema SZ) con los créditos de las IAs que trabajaron en el proyecto y enlace a `docs/revisiones/`. Es verificable, no marketing.

**Cierre (30/11/2026):**
- Build `assembleDebug` en verde y **42 tests JVM, 0 fallos** (4 nuevos de almacenamiento).
- Instalado en el I16 Pro Max. Verificado por texto real (uiautomator):
  - Cabecera sin duplicar: "I16 Pro Max · gama media · Android 12".
  - Anillo: 2,2 GB libres, "61% de 3,8 GB"; almacenamiento 40,7 GB.
  - Monitor > Equipo: refresco activo 60 Hz, modos 60 Hz, 4 núcleos, arm64-v8a, 360x684@160 dpi, ahorro desactivado, uptime.
  - Flujo real: ANALIZAR AHORA > CERRAR Y COMPARAR generó comparativa (RAM 2305>2302 MB, batería 45>45 %, temp 33,7>33,7 °C, térmico "Sin estrés>Sin estrés") y concluyó "Sin cambio detectable", sin inventar mejoras.
  - "Acerca de" abre tocando SZ y lista Claude, Antigravity, Codex, Copilot y OpenCode.
- El icono de refrescar se dibuja con Canvas (el glifo "↻" salía como "?").
- Capturas y dumps en `docs/evidencia/t17*.png|xml`.

**Limitaciones de esta tanda:**
- La pestaña Juegos se validó con Free Fire **simulado en un build de prueba** (3 modos, píldoras, riesgos y cambios renderizan sin crash); después se reinstaló el APK real y quedó en estado vacío. Falta la prueba con el juego realmente instalado: BlueStacks (Pie64) quedó con 0 servicios binder tras reiniciar y no acepta `pm`/`wm`/`input`.
- La app sigue **sin aplicar cambios** al sistema: solo mide y registra.
- Gate G2 sigue en 1 de 3 teléfonos físicos.

## Tanda 18 - Resolution Lab + BlueStacks + investigación root temporal (OpenCode)

**Estado:** implementado (arquitectura + UI + tests + docs). **Aplicación real de resolución/densidad deshabilitada por seguridad** hasta verificar rollback en laboratorio y tener Shizuku real.

**Objetivo:**
- Añadir una sección real **Resolution Lab** con arquitectura de resolución/densidad, compatibilidad, preview y rollback.
- Añadir sección informativa **BlueStacks / PC** (guía manual, sin control remoto).
- Añadir distinción clara **Resolución / DPI / Hz / FPS real**.
- Documentar investigación de **root temporal** sin integrar exploits.

**Reglas de seguridad aplicadas:**
- No se modificó resolución/densidad del dispositivo físico de pruebas (I16 Pro Max 360x780@160). El input marca `protectedTestDevice=true` en ese caso y el gate bloquea.
- No root, no exploits, no CVE, no suplantación de modelo, no modificación del juego.
- Aplicación real bloqueada: `shizukuReady=false`, `rollbackVerifiedOnLab=false`. El botón de aplicar es no-op y la UI muestra el motivo.
- Rollback modelado como transacción persistente (`ResolutionTransactionStore`, SharedPreferences) independiente de Compose; evaluación al iniciar vía `ResolutionTransactionLogic.evaluateOnResume`.

**Implementado:**
- Dominio puro: `domain/resolution/ResolutionModels.kt`, `ResolutionCalculator.kt`, `ResolutionTransactionLogic.kt`.
- Persistencia: `core/resolution/ResolutionTransactionCodec.kt`, `ResolutionTransactionStore.kt`.
- UI: nueva pestaña **Lab** en `HudComponents` + `ResolutionLabScreen` en `MainActivity`.
- Modos: Original, Reducida (misma relación), Estirada (experimental, bloqueada, con advertencias), DPI.
- Secciones: estado actual, relación de aspecto, densidad, refresco, preview, gate de seguridad, Hz vs FPS, guía BlueStacks.
- Investigación: `docs/ROOT_TEMPORAL_RESEARCH.md` con clasificación VERIFICADO / NO VERIFICADO / INCOMPATIBLE / RIESGOSO / NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES.

**Tests (JVM, ejecutados):**
- `ResolutionCalculatorTest`: 12 tests.
- `ResolutionTransactionTest`: 8 tests (incluye codec round-trip y rollback requerido por timeout).
- Suite total: **62 tests, 0 fallos** (`./gradlew testDebugUnitTest`).

**Build:**
- `:app:compileDebugKotlin` y `assembleDebug` en verde.

**Limitaciones / pendientes:**
- No se probó aplicación real de `wm size`/`wm density`: no hay Shizuku real ni rollback verificado en laboratorio. Por regla, la función queda deshabilitada.
- No se probó en emulador desechable en esta sesión (BlueStacks con servicios binder caídos; no se tocó el dispositivo físico).
- La "resolución original física" no se expone sin shell; se muestra estado lógico observado y se etiqueta honestamente.
- Gate G2 sigue pendiente (1/3 teléfonos físicos).

## Tanda 19 - Detección dinámica por dispositivo (OpenCode)

**Estado:** implementada y verificada (plan registrado antes de tocar código).

**Problema corregido:**
- Resolution Lab derivaba su base de una instancia única de `DeviceSnapshot` capturada al iniciar y tenía una guardia con modelo/resolución del teléfono de pruebas escritos en código.
- El usuario exige que cada dispositivo detecte sus propios datos al abrir la app y al pulsar "volver a detectar", sin valores universales ni resoluciones fijas de otro teléfono.

**Cambios previstos:**
1. `DeviceSnapshot` con hechos de pantalla separados: modo activo (físico), ventana lógica de la app, área de contenido, DPI lógico, Hz activo, modos soportados, fabricante/modelo/Android.
2. `DeviceDetector` lee cada dato cuando Android lo expone (API 24+, WindowMetrics si existe, `Display.Mode` para modo activo); si no hay dato fiable marca "No disponible", nunca inventa.
3. Quitar de producción cualquier modelo/resolución fija; los valores del teléfono de pruebas quedan solo en fixtures de tests.
4. Resolution Lab regenera opciones desde el snapshot actual; botón "Volver a detectar" actualiza snapshot, capacidades y opciones; se descarta la selección anterior.
5. Tests JVM: bases distintas por dispositivo, mismo factor de escala en reducidas, estirada cambia aspecto, ausencia de datos, píxeles distintos de dp, re-detección.
6. Docs: `docs/DETECCION_DISPOSITIVO.md` con limitaciones reales de Android por API.

**Restricciones que no cambian:**
- No aplicar cambios de resolución/densidad sin Shizuku + rollback verificado en laboratorio.
- No tocar el teléfono físico de pruebas.
- Sin root/exploits/spoofing.

**Implementado:**
- `core/detection/DeviceDisplayFacts.kt`: modelo puro con modo activo, ventana de app, área de contenido, densidad lógica, Hz, modos soportados y panel nativo (null si no es verificable).
- `core/detection/DeviceDetector.kt`: lectura independiente por API; `Display.Mode` para modo/modos activos, `WindowMetrics` + insets desde API 30 para ventana/contenido; datos faltantes quedan `null`.
- `core/detection/DisplayFactsMapper.kt`: base del Lab elegida en tiempo de ejecución (modo activo → ventana lógica → No disponible), sin valores fijos.
- `DeviceSnapshot`: sustituye los campos únicos `displayWidthPx/displayHeightPx/displayDensityDpi` por `display: DeviceDisplayFacts`.
- `MainActivity`: `snapshot` mutable; detección al abrir, al reanudar (`onResume`) y con botón **Volver a detectar**; se recalculan capacidades, plan, tier, perfiles, recomendaciones y opciones del Lab, y se descarta la selección anterior.
- `ResolutionLabScreen`: muestra A/B/C/D por separado, origen de la base, fabricante/modelo/Android, píxeles vs dpi, estirada como cambio de aspecto bloqueada, factor de escala y bloqueo sin Shizuku/rollback.
- Eliminadas guardias y textos con modelo/resolución del teléfono de pruebas en código de producción. Los valores concretos solo existen en fixtures de test.
- `docs/DETECCION_DISPOSITIVO.md`: límites por API y definiciones.

**Tests (JVM, ejecutados):**
- `DisplayFactsMapperTest`: 7 tests.
- `ResolutionCalculatorTest`: 17 tests.
- Suite total: **74 tests, 0 fallos** (`./gradlew testDebugUnitTest`).

**Build:** `:app:compileDebugKotlin` y `assembleDebug` en verde.

**Pendientes / sin cambios:**
- La aplicación real de resolución/densidad sigue deshabilitada: sin Shizuku enlazado y sin rollback verificado en laboratorio.
- No se modificó la pantalla del dispositivo físico de pruebas.
- La referencia visual adjunta no pudo inspeccionarse en esta sesión; se mantuvo la identidad HUD existente.
- Smoke de UI no ejecutado en el cierre: el teléfono físico no quedó conectado por ADB y el único dispositivo visible (BlueStacks, Android 9) sigue con `pm`/`wm`/`input` en `error: closed`. No se tocó ninguna configuración de pantalla.

## Tanda 20 - Beta funcional Gaming Booster (OpenCode)

**Estado:** completada e integrada. Plan registrado antes de implementar (regla `AGENTS.md`); resumen de cierre al final de esta entrada.

**Objetivo:**
- Consolidar una beta honesta para la comunidad sin rehacer la app ni destruir arquitectura/historial/rollback/identidad Sielza.
- Implementar lo que sea técnicamente viable y seguro; dejar bloqueado y explicado lo que requiera privilegios, root, APIs ocultas o verificación de laboratorio.
- Clasificar cada función como: Implementada y probada / Implementada parcialmente / Experimental / Bloqueada / Pendiente.

**Funciones previstas en esta tanda:**
1. Completar detección actual: fabricante/modelo/Android/RAM/CPU/ABI/pantalla/DPI/Hz/termal/almacenamiento con re-detección manual y selección de configuración informativa.
2. Resolution Lab dinámico existente: pulir estados, selección y restauración segura; sin resoluciones universales ni cambios reales sin rollback verificado.
3. Display Booster: sección de Hz con modos reales, resoluciones asociadas, ahorro de energía, guía oficial de fabricante y bloqueo de cambios directos no soportados.
4. Kernel Lab: solo lectura de kernel/ABI/núcleos/térmico/memoria/gobernadores **si Android los expone**; sin escritura en sysfs ni optimizaciones inventadas.
5. Bloatware Manager: inventario real de paquetes del sistema/usuario con clasificación por riesgo, listas por firmware verificadas (vacías hasta probar modelo), dependencias, confirmación y restauración **bloqueada sin Shizuku/rollback verificado**.
6. Launcher y modo ligero: identificar launcher predeterminado, recomendaciones por RAM, acceso a ajustes de apps predeterminadas, revisión de segundo plano sin matar procesos.
7. Brevent Manager: documentación e instalación detectada, guía oficial de `brevent.sh`, catálogo de operaciones seguras y documentadas; sin comandos privados ni cierres indiscriminados.
8. Free Fire Performance Mode: preparación externa y reversible (DND autorizado, revisión térmica, perfil por RAM/Hz), sin tocar APK/juego/sensibilidad/antitrampas.
9. Shizuku/ADB: catálogo permitido, sin texto libre, sin ejecución real hasta enlace y rollback verificados.
10. Optimización general: análisis, almacenamiento, térmico, notificaciones, batería y perfiles por RAM; sin limpiezas irreversibles.
11. UI Gaming Premium consistente con la identidad existente; no copiar valores de la imagen de referencia (además, el modelo no puede inspeccionar esa imagen en esta sesión).
12. Beta: plan de pruebas por modelos de la comunidad, APK de depuración, manifiesto/permisos/navegación/detección/rollback/sin Shizuku.

**Reglas que no cambian:** sin root, exploits, INTERNET, analytics, cuentas, datos personales, servicios cloud, cambios irreversibles, FPS prometidos ni modificaciones del juego/dispositivo de pruebas.

**Entregables previstos:** código real, tests JVM, docs (`TAREAS_POR_TANDA`, `ROADMAP`, `DISENO_UI`, `BETA_TEST_PLAN`), `assembleDebug` y ruta exacta del APK.

### Cierre de Tanda 20

**Commits de implementación:**
- `9becd1c feat(t20): add read-only tool domain and detectors`
- `6a45a79 feat(t20): wire safety tool screens and manual display base`

**Archivos tocados (resumen):**
- Dominio nuevo: `BetaCatalog.kt`, `AppClassification.kt`, `SafeCommandCatalog.kt`, `DisplayBoosterAdvisor.kt`, `ToolAdvisors.kt`.
- Detección nueva: `SystemInfoDetector.kt`, `AppInventoryDetector.kt`; `DeviceDetector` detecta también Brevent; `DisplayFactsMapper` ofrece bases detectadas y selección manual.
- UI: `ToolScreens.kt` con Display Booster, Kernel Lab, Bloatware Manager, Launcher/Ligero, Brevent y Shizuku; `HudComponents.kt` añade `LabSectionSelector`; `MainActivity.kt` integra Game Prep y el estado de la beta en Historial.
- Manifiesto: `<queries>` limitadas para launcher, apps lanzables y Brevent. Sin `INTERNET`, sin `QUERY_ALL_PACKAGES`.
- Docs: `TAREAS_POR_TANDA.md`, `ROADMAP.md`, `DISENO_UI.md` y `BETA_TEST_PLAN.md`.

**Decisiones:**
- La barra inferior conserva 5 pestañas (Inicio, Monitor, Juegos, Lab, Historial); las 7 áreas nuevas del Laboratorio se navegan con chips horizontales para no compactar iconos en pantallas de gama baja.
- "Implementada y probada" se reserva para lógica verificada en JVM; no se afirma compatibilidad universal ni prueba física por modelo.
- La selección manual de base en Resolution Lab solo cambia cálculos; jamás aplica resolución, DPI ni Hz.
- Kernel Lab es solo lectura; si el sistema no expone el gobernador se muestra "No disponible".
- Bloatware Manager tiene listas verificadas vacías: clasifica e informa, pero no desactiva paquetes.
- Brevent es informativo y opcional; no se copiaron ni ejecutan comandos internos de `brevent.sh`.
- Shizuku/ADB queda bloqueado: catálogo permitido sin texto libre y sin ejecutor enlazado.

**Pruebas ejecutadas:**
- `./gradlew.bat testDebugUnitTest`: **95 tests, 0 fallos, 0 errores**.
- `./gradlew.bat compileDebugKotlin` y `./gradlew.bat assembleDebug`: en verde.
- Verificación estática: el manifiesto no declara `INTERNET`; la UI de cambios reales sigue bloqueada; la app funciona sin Shizuku.

**Pendientes / límites honestos:**
- No hay firma de publicación: el APK entregado es de depuración para pruebas internas.
- No se ejecutó smoke de UI en los modelos de la comunidad; el teléfono físico de pruebas no quedó conectado por ADB y no se modificó su pantalla.
- Sin rollback verificado en laboratorio: resolución, densidad, Hz y desactivación de paquetes permanecen bloqueados.
- La clasificación por función y el plan de pruebas están en `docs/BETA_TEST_PLAN.md`; la compatibilidad no se afirma hasta probar cada modelo.

