# Revisión Tanda 1 — Arquitectura, seguridad y políticas

- **Proyecto:** Sielza Android Optimizer
- **Revisor:** Claude
- **Fecha:** 2026-11-30
- **Estado:** propuesta para aprobación del usuario. No se ha modificado código Android.

## 0. Alcance y convenciones

**Documentos revisados (pegados íntegros por el usuario):** `prompts/00_REGLA_GLOBAL.md`, `AGENTS.md`, `README.md`, `ROADMAP.md`, `docs/COMPATIBILIDAD.md`, `docs/TAREAS_POR_TANDA.md`, `../docs/ANALISIS_RESPUESTAS_COMUNIDAD.md`.

**No revisado:** el código Android existente (Tandas 2 y 5), la salida de la Tanda 3 (Gemini) y la Tanda 4 (Goose, no ejecutada). Todo lo que digo sobre el código es inferido de los documentos.

**Etiquetas de certeza:**

- **[DOC]**: afirmación que sale de los documentos del proyecto.
- **[VERIFICAR]**: comportamiento de Android, Shizuku u OEM que conozco de forma general pero que no he podido comprobar en esta revisión. Debe confirmarse con la documentación oficial o en dispositivo real antes de implementarse. Ninguna decisión de este documento debe apoyarse en un `[VERIFICAR]` sin esa comprobación.

---

## 1. Resumen ejecutivo

El proyecto tiene una base sana: principios claros (real, medible, reversible), reglas de agentes estrictas y una validación de comunidad útil. La detección de hardware ya está hecha y todo lo que **cambia** el dispositivo sigue pendiente. Este es el mejor momento para corregir el diseño, porque todavía no hay nada que deshacer.

Conclusiones principales:

1. **Los "perfiles" no están definidos.** Rendimiento/Equilibrado/Batería es la función más pedida (82,7 %) [DOC], pero ningún documento dice qué acciones concretas contiene cada perfil. Sin eso, el riesgo de caer en placebo, que el proyecto prohíbe, es máximo. Hay que definir un catálogo de acciones antes de definir perfiles.
2. **Hay dos productos en uno:** lo que se puede hacer sin privilegios (detección, RAM, temperatura, batería, estado térmico, DND) y lo que exige Shizuku (ajustes seguros, FPS/frame time de otra app, límites de segundo plano). El MVP recomendado por la análisis de comunidad mezcla ambos. La arquitectura debe separarlos explícitamente y ofrecer valor útil **sin** Shizuku.
3. **El rollback debe construirse antes que cualquier acción**, no después de los perfiles como sugiere el orden actual del ROADMAP (1.3 perfil → 1.4 rollback). Con 46,2 % que da máxima importancia a revertir [DOC], un perfil que cambia ajustes sin diario de restauración probado no debe llegar a un usuario.
4. **Medir FPS de otra aplicación es la parte más frágil técnicamente** [VERIFICAR]. Hay que tratarla como experimental, con un spike técnico previo en dispositivos reales, y no como una promesa del MVP.
5. **Las políticas** (Google Play, términos de Free Fire, privacidad de beta) no tienen un responsable ni un documento. Hoy son solo líneas de prohibición. Hace falta un checklist con dueño antes de distribuir nada.
6. **Pruebas en dispositivo real:** la Tanda 6 está pendiente de ellas [DOC] y la Tanda 4 no se ejecutó. Hay que cerrar ambas antes de escribir lógica que dependa de capacidades del hardware.

**Veredicto:** continuar con el rumbo actual. No lanzar la tanda de perfiles ni la de Shizuku hasta cumplir los cuatro "gates" de la sección 5.

---

## 2. Riesgos altos

Severidad: **Alta** = bloquea o puede dañar al usuario/proyecto; **Media** = degrada calidad o credibilidad.

### R1 — Perfiles sin contenido definido (placebo) — Alta

- **Qué pasa:** los docs describen los perfiles por nombre, no por acciones [DOC].
- **Por qué importa:** un perfil "Rendimiento" que no cambia nada medible viola la regla "no placebo". Además, el juego no se puede tocar (ni archivos ni configuración interna), por lo que el margen real de un perfil es pequeño: DND, animaciones, tasa de refresco, límites de segundo plano y recomendaciones al usuario.
- **Mitigación:** catálogo de acciones (`docs/ACCIONES.md`) y perfiles definidos como listas de acciones con la métrica que debe moverse. Una acción sin métrica asociada no entra en un perfil. Aceptar el resultado "no se detectó mejora" como válido y mostrarlo.

### R2 — Rollback incompleto o inseguro — Alta

Escenarios que el diseño debe cubrir:

- La app se cierra o el sistema mata el proceso a mitad de aplicar un perfil.
- El teléfono se reinicia (algunos ajustes persisten, otros no).
- Shizuku deja de funcionar a mitad de una operación o antes de restaurar.
- Entre aplicar y restaurar, el usuario o el OEM cambia el mismo ajuste. Restaurar a ciegas pisaría ese cambio.
- El valor "anterior" no existía (ajuste ausente) y hay que borrarlo, no escribir un valor.

**Mitigación:** diario persistente de cambios (valor previo, valor aplicado, momento, método) escrito **antes** de aplicar; restauración idempotente; detección de conflicto (si el valor actual ≠ valor aplicado, avisar en lugar de sobrescribir); verificación posterior a cada cambio (leer y confirmar); recuperación automática al abrir la app tras un cierre inesperado.

### R3 — Medición de FPS/frame time de otra app — Alta

- Una app normal no puede leer los fotogramas de otra app. Las vías conocidas pasan por shell/privilegios (por ejemplo `dumpsys gfxinfo <paquete> framestats`) y su disponibilidad, formato y exactitud varían por versión de Android y OEM [VERIFICAR].
- El monitor FPS/frame time está en el MVP recomendado [DOC] y a la vez "visor FPS" aparece en Fase 2 [DOC]. Hay una contradicción de alcance.
- Medir cambia lo medido: un monitor que corre mientras se juega consume CPU y puede aumentar calor, el segundo problema de la comunidad (36,5 %) [DOC].

**Mitigación:** dividir el monitor en dos niveles (sección 4.4). Spike técnico en al menos 3 dispositivos antes de comprometer el FPS en el MVP. Si no es fiable, el MVP muestra solo salud del dispositivo (RAM, temperatura, estado térmico, batería) y el panel antes/después usa esas métricas más frame time solo donde funcione.

### R4 — Dependencia de Shizuku y fricción de uso — Alta

- 78,8 % acepta Shizuku "con instrucciones claras" [DOC]. Es intención declarada, no comportamiento. Gran parte del uso real depende de que el onboarding funcione en gama baja.
- Shizuku sin PC suele requerir depuración inalámbrica (Android 11+) y volver a activarse tras reiniciar; en Android 10 o inferior suele requerir ADB desde un PC [VERIFICAR]. Algunos OEM (Xiaomi/Redmi/Poco, Oppo/Realme, Vivo, Samsung) añaden permisos extra o matan servicios en segundo plano [VERIFICAR].
- Shizuku es una dependencia de terceros: cambios o interrupciones del proyecto nos afectan.

**Mitigación:** definir la app como **útil sin Shizuku** (ya lo dice COMPATIBILIDAD.md: "solo funciones básicas") y hacer del onboarding de Shizuku una pantalla con estados claros (no instalado / instalado sin servicio / servicio activo sin permiso / listo). Probar el flujo en las familias prioritarias.

### R5 — Cambio de tasa de refresco — Alta

- Una app puede **pedir** un modo de pantalla para su propia ventana, pero eso no cambia el comportamiento del juego. Cambiarlo a nivel de sistema implica escribir ajustes que dependen del fabricante [VERIFICAR].
- Muchos OEM tienen modos adaptativos o reglas por app que anulan lo que se escriba.
- **Contradicción de producto:** subir Hz suele aumentar consumo y calor. La comunidad pide más fluidez (36,5 %) y a la vez sufre calentamiento (36,5 %) [DOC].
- El ROADMAP lo coloca en Fase 1b como función rutinaria [DOC]. No lo es.

**Mitigación:** estado **experimental**. Solo modos devueltos por `Display.getSupportedModes()`; verificación posterior para comprobar que el sistema lo respetó; revertir y marcar "no soportado en este modelo" si no; aviso explícito de consumo/calor. Nunca prometer 120/144 [DOC].

### R6 — Políticas de distribución y términos del juego — Alta

- **Distribución no decidida.** Fuera de Play (APK directo) el problema es menor; en Play hay políticas sobre permisos sensibles, visibilidad de paquetes (`QUERY_ALL_PACKAGES`), superposiciones, servicios en primer plano y afirmaciones de rendimiento no demostrables [VERIFICAR].
- **Términos de Free Fire.** No sé qué dicen sus términos sobre herramientas externas. AGENTS.md ya exige revisión legal para retícula; el mismo criterio debería aplicarse a overlays de FPS y al generador de sensibilidad.
- **Frontera de "ventaja competitiva"** no está definida. Un monitor pasivo no da ventaja; una mira o un auto-ajuste de sensibilidad dentro del juego sí podrían.

**Mitigación:** `docs/POLITICAS.md` con checklist (Play, términos del juego, privacidad), dueño humano de la decisión y estado por función. Hasta que exista, retícula = bloqueada.

### R7 — Acciones destructivas o intrusivas de la Fase 1b — Alta

- **Limpieza de caché:** borrar datos de usuario es destructivo; solo la caché es segura y en apps de terceros requiere privilegios [VERIFICAR]. Limpiar caché a menudo empeora el rendimiento a corto plazo (las apps la reconstruyen).
- **Limitar apps en segundo plano:** puede romper notificaciones, alarmas, mensajería o apps bancarias. El efecto en FPS es incierto porque Android vuelve a lanzar procesos.
- **Bloatware:** deshabilitar paquetes puede dejar el sistema inestable o romper funciones del OEM. Una lista negra es peligrosa; la lista blanca de AGENTS ("no desactivar críticos") es la dirección correcta pero requiere un catálogo por marca/versión que hoy no existe.

**Mitigación:** quedan fuera del MVP (sección 7). Cuando se aborden: lista blanca, confirmación por paquete, vista previa, rollback verificado y métrica antes/después obligatoria.

### R8 — Privacidad y datos — Alta

- Detectar que Free Fire está instalado y guardar historial de métricas por modelo es información personal. Los datos de beta ya tienen una regla (no commitear correos, Discord, teléfonos) [DOC], pero falta una política de datos de la **app**.
- `PACKAGE_USAGE_STATS`, si se usa, es un permiso sensible.
- Si se añade INTERNET o analítica sin decidirlo, el proyecto pierde un argumento de confianza (75 % confía si se muestra qué cambia) [DOC].

**Mitigación:** decisión por defecto propuesta: todo local, sin analítica y **sin permiso INTERNET** en el MVP; exportación manual de informes por el usuario; `docs/PRIVACIDAD.md`.

### R9 — Heurísticas basadas en RAM — Media

- La regla "RAM <= 4 GB → perfil Rendimiento por defecto" [DOC] choca con que `ActivityManager.MemoryInfo.totalMem` informa menos que la RAM comercial (un teléfono de 4 GB puede reportar bastante menos) [VERIFICAR]. Hace falta tolerancia.
- Aplicar un perfil "por defecto" automáticamente contradice la transparencia total.

**Mitigación:** la detección **recomienda**, no aplica. Usar rangos de RAM detectada con margen. Mostrar siempre "por qué te recomendamos esto".

### R10 — Monitor en segundo plano durante el juego — Media

- Para medir mientras el usuario juega hace falta un servicio en primer plano con notificación. Desde Android 13 el permiso de notificaciones es en tiempo de ejecución, y en Android 14 los servicios en primer plano deben declarar un tipo y tener justificación [VERIFICAR].
- La sobrecarga del monitor afecta la propia medición.

**Mitigación:** muestreo a baja frecuencia, medir su propio costo, y documentar el tipo de servicio y permisos antes de implementar.

### R11 — Calidad de evidencia y estado del proyecto — Media

- 52 respuestas de una comunidad autoseleccionada de Free Fire [DOC]. Útil para priorizar, pero no extrapolable a "los usuarios de Android". No presentarlo como estadística general.
- Tanda 6 sin prueba en dispositivo real; CPU/GPU sin detectar [DOC]. El riesgo es construir lógica sobre una detección no verificada en hardware real.
- Riesgo de deriva entre docs y código (carpetas por módulo creadas, pero sin límites de dependencia aplicados).

**Mitigación:** gate de prueba en dispositivo; tests de unidad con "fixtures" de `DeviceSnapshot`; reglas de dependencia entre paquetes (sección 4).

---

## 3. Cambios recomendados

### 3.1 Documentación nueva

| Archivo | Contenido |
|---|---|
| `docs/ACCIONES.md` | Catálogo de acciones con los campos obligatorios de AGENTS.md (nombre, qué cambia, por qué ayuda, permisos, compatibilidad, riesgo, medición, reversión, estado). Fuente de verdad que el código refleja. |
| `docs/MEDICION.md` | Protocolo antes/después: calentamiento previo, mismo mapa/modo, número de pasadas, métricas (mediana y percentil 95 de frame time, "1 % low"), temperatura de partida, batería, cómo se informa la variabilidad, qué cuenta como "sin cambio detectable". |
| `docs/PRIVACIDAD.md` | Qué se guarda, dónde, cuánto tiempo, qué se exporta y que no hay envío por defecto. |
| `docs/POLITICAS.md` | Checklist Play + términos de Free Fire + privacidad, con responsable y estado por función. |
| `docs/DISPOSITIVOS_PRUEBA.md` | Matriz de dispositivos físicos y resultados de las pruebas de capacidades. |

### 3.2 Cambios en documentos existentes

- **AGENTS.md**
  - Corregir erratas ("retículaoverlay", "comitear").
  - Añadir: *"Ninguna acción se fusiona sin rollback probado."*
  - Añadir: *"Los comandos privilegiados salen de una lista cerrada (allowlist) con parámetros validados; nunca se construyen concatenando texto externo."*
  - Añadir: *"Toda acción privilegiada muestra al usuario qué comando/ajuste exacto va a ejecutar antes de confirmarlo."*
  - Añadir: *"Se verifica el resultado leyendo el valor después de aplicarlo; si no coincide, se revierte."*
  - Añadir: *"Para detectar paquetes se usa `<queries>` con los paquetes concretos, no `QUERY_ALL_PACKAGES`."* [VERIFICAR]
- **ROADMAP.md**
  - Reordenar Fase 1: 1.2 Detección → **1.3 Rollback e infraestructura de acciones** → 1.4 Monitor → 1.5 Shizuku → 1.6 Perfiles.
  - Mover "cambiar refresh rate soportado" de Fase 1b a "Evaluar/experimental".
  - Aclarar la diferencia entre "monitor de salud" (MVP) y "visor FPS en pantalla" (Fase 2).
  - Añadir un gate de prueba en dispositivo real a cada subfase.
- **docs/COMPATIBILIDAD.md**
  - Dividir la matriz en dos columnas: "sin Shizuku" y "con Shizuku".
  - Añadir regla: *"Si una acción falla la verificación posterior en un modelo, se revierte y se marca no soportada en ese modelo."*
  - Cambiar "RAM <= 4 GB" por un criterio con tolerancia sobre la RAM detectada, y que **recomiende**.
  - Añadir columnas: nivel de Android mínimo por capacidad (API térmica, SoC, etc.) [VERIFICAR].
- **docs/TAREAS_POR_TANDA.md**
  - Tanda 1: marcar "propuesta entregada, pendiente de aprobación" (sustituye al prompt puente).
  - Tanda 4: ejecutar de verdad o cancelar y anotar el motivo.
  - Tanda 6: el gate es "prueba en al menos 3 dispositivos reales" y no solo "APK compila".
  - Añadir tandas nuevas (sección 5).
- **Decisión de API level.** Hoy se dice "API 24+ como base" y "MVP enfocado en Android 13–15" [DOC]. Propongo: la app **instala** en el minSdk actual pero cada capacidad se habilita solo si el dispositivo la soporta; el **soporte oficial del MVP** es Android 13–15. Confirmar con el usuario (pregunta 3).

---

## 4. Arquitectura propuesta

### 4.1 Principios

1. **Capacidades, no modelos.** Se decide qué ofrecer a partir de lo detectado, nunca de listas de modelos (ya está en COMPATIBILIDAD.md).
2. **Cada acción es un dato con comportamiento.** Los campos obligatorios de AGENTS.md se codifican en la propia acción, así la UI muestra "transparencia total" sin texto escrito a mano en cada pantalla.
3. **Nada se aplica sin Plan, Confirmación, Diario y Verificación.**
4. **Todo lo privilegiado detrás de una interfaz**, con una implementación falsa para tests.
5. **El dominio no conoce Android ni Compose.** Facilita pruebas y evita fugas.

### 4.2 Capas y dependencias

```
ui (Compose, ViewModels)
  │  depende de ↓
domain (Kotlin puro: Action, Profile, Plan, Capability, Risk, Status, reglas)
  ▲  implementado por ↑
core/detection    core/metrics    core/shizuku    core/rollback    core/profiles
```

Reglas de dependencia (aplicables como revisión de PR o con una verificación en el build):

- `domain` no importa nada de Android, de Shizuku ni de `ui`.
- `ui` solo habla con `domain` y con casos de uso; nunca ejecuta comandos.
- `core/shizuku` es el **único** punto que ejecuta comandos privilegiados.
- `core/profiles` no conoce Shizuku: pide acciones, no comandos.
- `core/rollback` no conoce perfiles: solo conoce cambios (valor previo → valor aplicado).

Para el MVP basta un único módulo Gradle `:app` con estos paquetes. Dividir en módulos Gradle solo si el tiempo de compilación o el aislamiento lo justifican.

### 4.3 Módulos

| Módulo | Responsabilidad | Entradas → Salidas | Permisos / notas |
|---|---|---|---|
| **core/detection** (existe) | Construir `DeviceSnapshot` y evaluar `Capability`. | Sistema → `DeviceSnapshot`, `CapabilitySet` con motivo de cada "no disponible". | Sin permisos sensibles. Visibilidad de FF/FF Max con `<queries>` por paquete [VERIFICAR]. Pendiente: CPU/GPU/SoC (p. ej. `Build.SOC_MODEL` desde Android 12 [VERIFICAR]). |
| **domain** (nuevo) | Modelos y reglas puras: `Action`, `Plan`, `Profile`, `Risk`, `Status`, `Capability`. | — | Sin dependencias. 100 % testeable en JVM. |
| **core/profiles** | Componer perfiles (Rendimiento/Equilibrado/Batería) como listas de acciones, filtrar por capacidades y generar un `Plan` con vista previa. | `CapabilitySet` + perfil → `Plan` (diff). | Ninguno. Recomienda perfil, no lo aplica solo. |
| **core/rollback** | Diario persistente, aplicar/restaurar, verificación, detección de conflicto, recuperación tras cierre inesperado. | `Plan` + `ActionExecutor` → `ChangeRecord`s; restauración por registro o por sesión. | Almacenamiento local (Room o DataStore). Sin red. |
| **core/shizuku** | Detectar estado (no instalado / sin servicio / sin permiso / listo), pedir permiso, ejecutar lista cerrada de operaciones, reconectar si el servicio muere. | `PrivilegedRequest` → `PrivilegedResult`. | Permiso de Shizuku. Paquete del gestor `moe.shizuku.privileged.api` [VERIFICAR]. Hoy solo detecta paquete, sin enlace real [DOC]. |
| **core/metrics** | Muestreo y registro de sesiones. Dos niveles (4.4). | Fuentes → `MetricSample`, `MeasurementSession`. | Nivel 1 sin privilegios. Nivel 2 vía Shizuku. Servicio en primer plano solo durante sesión activa. |
| **ui** | Compose: diagnóstico (existe), onboarding Shizuku, detalle de acción, vista previa de perfil, sesión de medición, panel antes/después, historial y Restaurar. | Estado de ViewModels. | Notificaciones (Android 13+) para el servicio de monitor [VERIFICAR]. |

### 4.4 Monitor en dos niveles

- **Nivel 1 — Salud del dispositivo (sin Shizuku):** RAM disponible, temperatura de batería, estado térmico del sistema (`PowerManager.getCurrentThermalStatus`, Android 10+) y margen térmico (`getThermalHeadroom`, Android 11+) [VERIFICAR], nivel y estado de carga.
- **Nivel 2 — Rendimiento del juego (con Shizuku, experimental):** frame time/FPS de Free Fire en primer plano, si el spike técnico demuestra que es fiable en ese dispositivo. Siempre etiquetado "estimado".

### 4.5 Contrato de acción (boceto, no es código del proyecto)

```kotlin
// Boceto ilustrativo para discusión. No implementar sin aprobación.
interface Action {
    val id: String
    val name: String
    val whatChanges: String
    val whyItHelps: String
    val requiredPermissions: Set<Permission>
    val risk: Risk
    val status: Status
    val metricToWatch: Metric
    fun isAvailable(c: CapabilitySet): Availability
    fun plan(current: DeviceState): PlannedChange
    fun revert(record: ChangeRecord): Revert
}
```

### 4.6 Flujo de aplicación

1. `profiles` genera un **Plan** con las acciones disponibles y el motivo de las que no lo están.
2. La UI muestra una vista previa (qué cambia, riesgo, permisos, cómo revertir, comando/ajuste exacto cuando es privilegiado).
3. El usuario confirma.
4. `rollback` lee y **registra** el valor previo en el diario antes de tocar nada.
5. Se ejecuta la acción (directa o vía Shizuku).
6. Se **verifica** leyendo el valor. Si falla, se revierte esa acción y se marca no soportada.
7. Se registra el resultado. El monitor puede abrir una sesión de medición.
8. "Restaurar" deshace por registro, con detección de conflicto.

### 4.7 Permisos por capacidad (a confirmar)

| Capacidad | Permiso/requisito | Nota |
|---|---|---|
| Detección | Ninguno sensible; `<queries>` | [VERIFICAR] |
| Monitor nivel 1 | Ninguno | API térmica depende del nivel de Android |
| Servicio de monitor | Notificaciones + tipo de servicio en primer plano | [VERIFICAR] |
| DND | Acceso a la política de notificaciones (lo concede el usuario en Ajustes) | Sin Shizuku |
| Ajustes del sistema / FPS de otra app | Shizuku | Lista cerrada de operaciones |
| Overlay (visor FPS, retícula) | `SYSTEM_ALERT_WINDOW` | Fuera del MVP |

### 4.8 Estrategia de pruebas

- **Unitarias (JVM):** capacidades y reglas de COMPATIBILIDAD con fixtures de `DeviceSnapshot` (4 GB sin Hz múltiple, 6 GB con 90 Hz, sin Shizuku, sin FF, modelo desconocido).
- **Rollback:** con `FakeExecutor` que simula fallos, cierres a mitad de aplicación, cambios concurrentes y valor previo ausente.
- **Dispositivo real:** matriz mínima de 3–4 equipos (Samsung A, Infinix/Tecno, Redmi/Poco, y uno con 4 GB o menos) cubriendo Android 13, 14 y 15 cuando sea posible.

---

## 5. Orden de implementación (MVP)

Cada paso termina con "hecho" = pruebas pasadas + docs actualizados.

**Gates previos (antes de cualquier función que cambie el dispositivo):**

- **G1.** Aprobar este documento y responder las preguntas bloqueantes (sección 8).
- **G2.** Probar la detección actual (Tanda 6) en ≥3 dispositivos reales y corregir. Cerrar CPU/GPU.
- **G3.** Crear `docs/ACCIONES.md` con el catálogo y el estado de cada acción candidata.
- **G4.** Crear `docs/POLITICAS.md` y `docs/PRIVACIDAD.md` con decisiones mínimas (distribución, sin INTERNET/analítica).

**Implementación:**

| # | Paso | Resultado esperado | Notas |
|---|---|---|---|
| 1 | **Dominio y evaluador de capacidades** | `Action`, `Capability`, reglas de COMPATIBILIDAD en código puro, con tests. | Sin tocar el dispositivo. |
| 2 | **Monitor nivel 1** | Sesión de medición con RAM, temperatura, estado térmico y batería. | Valor inmediato sin Shizuku. Valida el problema #2 (calentamiento). |
| 3 | **Rollback e infraestructura de acciones** | Diario, verificación, restauración, recuperación tras cierre, probado con `FakeExecutor`. | Debe estar listo **antes** de la primera acción real. |
| 4 | **Primera acción real sin privilegios: DND reversible** | Aplicar/restaurar DND con permiso concedido por el usuario. | Valida el ciclo completo. |
| 5 | **Spike técnico (investigación, sin merge a producción)** | Informe de qué vías de frame time funcionan en cada dispositivo de prueba y cuáles de ajustes del sistema se pueden escribir. | Entregable de documentación; encaja con Gemini/Goose. Decide el alcance del paso 7. |
| 6 | **Integración Shizuku** | Estados de onboarding, permiso, ejecutor con lista cerrada, reconexión. | Con el `FakeExecutor` ya probado, solo se sustituye el ejecutor. |
| 7 | **Acciones avanzadas de bajo riesgo** | Escala de animaciones (y tasa de refresco solo si el spike la valida, como experimental). | Cada una con medición antes/después. Etiquetar honestamente: mejora la fluidez percibida, no los FPS del juego. |
| 8 | **Perfiles Rendimiento/Equilibrado/Batería** | Composición de acciones validadas, vista previa, recomendación basada en capacidades. | Solo incluye acciones que ya tienen métrica y rollback. |
| 9 | **Panel antes/después + historial + Restaurar** | Informe con variabilidad e indicación de "sin cambio detectable". | Basado en `docs/MEDICION.md`. |
| 10 | **Beta cerrada** | Prueba con candidatos de la comunidad en dispositivos variados. | Sin publicar datos personales [DOC]. |

**Tandas sugeridas (para `TAREAS_POR_TANDA.md`):** T7 dominio/capacidades · T8 monitor nivel 1 · T9 rollback · T10 DND · T11 spike (investigación) · T12 Shizuku · T13 acciones avanzadas · T14 perfiles · T15 panel e historial.

---

## 6. Funciones descartadas / evaluar

Estados según AGENTS.md: segura, avanzada, experimental, descartada.

### 6.1 Incluir en el MVP

| Función | Estado propuesto | Condición |
|---|---|---|
| Detección automática de hardware/Android | Segura | Probar en dispositivo real; cerrar CPU/GPU. |
| Monitor de salud (RAM, temperatura, estado térmico, batería) | Segura | Medir su propio costo. |
| Modo juego DND reversible | Segura | Requiere permiso especial de política de notificaciones; restaurar siempre. |
| Perfiles FF/FF Max como listas de acciones | Avanzada | Solo con acciones que cumplan los gates. |
| Panel antes/después + historial + Restaurar | Segura | Protocolo de `MEDICION.md`. |
| Escala de animaciones del sistema | Avanzada (Shizuku) | Riesgo bajo; comunicar que es fluidez percibida. |

### 6.2 Evaluar con cuidado (no comprometer en MVP)

| Función | Estado propuesto | Por qué / qué falta |
|---|---|---|
| FPS/frame time de Free Fire | Experimental | Depende de vías privilegiadas y del OEM (R3). Requiere el spike. |
| Cambio de tasa de refresco | Experimental | R5. Solo modos soportados, con verificación y aviso de consumo. |
| Game Mode del sistema (Android 12+) | Experimental | Puede existir control vía API/shell; efecto y disponibilidad por verificar [VERIFICAR]. |
| Limpieza de caché | Experimental | Solo caché, nunca datos; efecto dudoso; requiere privilegios para apps de terceros. |
| Limitar apps en segundo plano | Experimental (riesgo alto) | Puede romper notificaciones/alarmas; usar lista blanca, confirmación por app y medición. |
| Bloatware | Experimental → posponer | Requiere catálogo por marca/versión y lista blanca; riesgo de inestabilidad. |
| Visor FPS superpuesto | Experimental | Requiere overlay; revisión de políticas/términos. |
| Generador de sensibilidad | Experimental | Revisión de términos del juego y de "ventaja competitiva". |
| Perfiles por modelo | Experimental | Solo con datos medidos por dispositivo, no supuestos. |
| Soporte iOS (Fase 3) | Fuera del alcance Android | Separar en otro repositorio/hoja de ruta. |

### 6.3 Descartar

| Función | Motivo |
|---|---|
| Root temporal universal, exploits o métodos inseguros | Prohibido por AGENTS y REGLA_GLOBAL. |
| Modificar el juego, sus archivos o su configuración interna | Viola términos y la regla de no ventaja competitiva. |
| Retícula/mira superpuesta | **Bloqueada** hasta revisión legal/política explícita (AGENTS). Se trata como descartada para el MVP. |
| "Aumentar FPS" universal / garantizar 120–144 FPS | Prohibido; depende de hardware y del juego. |
| "Limpiadores de RAM" que matan procesos para mostrar un número | Placebo: Android relanza procesos; empeora la experiencia. |
| Prometer que la app "enfría" el teléfono | No se puede garantizar. Solo se informa y se reduce carga cuando hay evidencia. |
| Borrar datos/archivos del usuario sin confirmación | Prohibido por AGENTS. |
| Desactivar paquetes críticos del sistema | Prohibido por AGENTS. |
| Editar `build.prop`, kernel/gobernadores, reemplazar drivers GPU | Requiere root; fuera de principios. |
| "Boosters" de ping/DNS/VPN | No demostrables como mejora; añaden riesgo de privacidad. |

---

## 7. Preguntas para el usuario

**Bloqueantes (necesarias antes del Gate G1):**

1. **Distribución:** ¿APK directo/beta cerrada, Google Play o ambas? Cambia qué permisos son viables (`QUERY_ALL_PACKAGES`, overlay, servicios en primer plano).
2. **Dispositivos de prueba:** ¿qué teléfonos físicos tienes o tendrás (marca, modelo, RAM, Android)? ¿Cuántos de los 45 candidatos de beta podrían prestar datos o pruebas?
3. **Nivel de Android:** ¿confirmas "instala en minSdk actual, soporte oficial del MVP en Android 13–15, capacidades habilitadas por detección"?
4. **¿Shizuku obligatorio u opcional en el MVP?** Mi recomendación: opcional, con valor propio sin él (monitor, DND).
5. **Privacidad:** ¿aceptas "todo local, sin analítica y sin permiso INTERNET" para el MVP?
6. **Responsable de políticas:** ¿quién decide sobre retícula, overlay y sensibilidad (revisión legal o criterio propio) y con qué fuente (términos del juego)?

**Importantes (antes de la tanda correspondiente):**

7. **¿Cuál es la definición de éxito de un perfil?** Propongo que la app solo muestre mejora si supera la variabilidad medida.
8. **¿Variantes regionales de Free Fire/FF Max?** Verificar identificadores en dispositivo.
9. **¿Idioma?** ¿Solo español en MVP o internacionalización desde inicio?
10. **Tanda 4 Goose:** ¿se ejecuta o se cancela?
11. **Recomendación de perfil por RAM:** ¿sugerir Rendimiento en 4 GB o menos con tolerancia o preguntar siempre?
12. **Licencia y publicación del repositorio:** ¿público? Confirmar que no haya datos personales en Git.

---

## 8. Reporte de entrega

- **Archivos tocados:** solo este documento. Sin cambios de código Android.
- **Decisiones propuestas:** catálogo de acciones como fuente de verdad; rollback antes de perfiles; monitor en dos niveles; app útil sin Shizuku; FPS de otra app y tasa de refresco como experimentales; Fase 1b fuera del MVP; retícula bloqueada.
- **Riesgos principales:** R1 perfiles sin definir, R2 rollback, R3 medición de FPS, R4 Shizuku/OEM, R5 refresco, R6 políticas, R7 acciones intrusivas, R8 privacidad.
- **Pruebas realizadas:** ninguna. Es una revisión documental. Todo lo marcado `[VERIFICAR]` queda pendiente de confirmación.
- **Pendientes:** respuestas a la sección 7; revisar código existente y salida Tanda 3; actualizar TAREAS/ROADMAP; crear documentos nuevos.
