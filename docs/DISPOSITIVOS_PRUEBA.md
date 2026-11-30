# Dispositivos de prueba

Gate de Claude G2: la detección y cualquier acción real deben probarse en **al menos 3 dispositivos físicos** antes de habilitarse. "Compila" no equivale a "funciona".

## Matriz mínima requerida

| # | Familia | RAM | Android | Estado |
|---|---|---|---|---|
| 1 | Samsung Galaxy A (gama baja/media) | preferentemente 4 GB | 13, 14 o 15 | Pendiente de confirmar |
| 2 | Infinix / Tecno (gama baja) | 4 GB o menos | 13, 14 o 15 | Pendiente de confirmar |
| 3 | Redmi / Poco | 4–6 GB | 13, 14 o 15 | Pendiente de confirmar |
| 4 | Otra marca (Honor, Motorola, Oppo/Realme, ZTE, Vivo) | cualquiera | cualquier versión soportada | Opcional, recomendado |

No inventar modelos. Completar con los dispositivos reales disponibles antes de la primera acción que cambie el sistema.

## Qué registrar por dispositivo

- Marca, modelo, device/product, Android y API (salida de la pantalla de diagnóstico).
- RAM total detectada y umbral de baja memoria.
- Refresh rates devueltos por el sistema.
- ¿Coincide la RAM detectada con la RAM comercial? (Claude R9: `totalMem` suele ser menor).
- ¿Shizuku instalado? ¿Servicio activo? ¿Permiso concedido?
- ¿Free Fire / Free Fire Max instalados? ¿Versión regional?
- API térmica disponible: temperatura de batería, estado térmico, margen térmico.
- Resultado del protocolo de `docs/MEDICION.md`.

## Gate por capacidad

| Capacidad | Condición para habilitarla |
|---|---|
| Detección | Verificada en ≥3 dispositivos, con CPU/GPU/SoC pendiente de cerrar. |
| Monitor nivel 1 | Verificado en ≥3 dispositivos; registrar si la API térmica existe. |
| DND reversible | Restauración verificada en ≥3 dispositivos. |
| Animaciones / Shizuku | Spike previo y lista cerrada de operaciones validada. |
| Refresh rate | Spike previo; solo modos soportados y verificación posterior. |
| FPS/frame time de FF | Spike previo en ≥3 dispositivos; si falla, no se habilita. |

## Resultados

### Dispositivo real #1 — I16 Pro Max (2026-11-30)

| Campo | Valor real |
|---|---|
| Marca / fabricante | Welcome |
| Modelo | I16 Pro Max |
| device / product | I16_Pro_Max |
| Android / API | 12 / 31 |
| RAM total | 3.938.212 kB (~3.845 MB mostrados) |
| RAM disponible en prueba | ~2.000–2.244 MB |
| Pantalla física | 720 x 1560 px, 320 dpi |
| Override activo | 360 x 780 px, 160 dpi (**preexistente; la app no lo cambió**) |
| Batería | 52–54 %, cargando |
| Temperatura batería | 29,1–33,1 °C |
| Estado térmico | 0 = Sin estrés |
| Margen térmico | 0,50–0,57 |
| Shizuku | No detectado |
| Free Fire / FF Max | No instalados |
| Conexión | ADB inalámbrico |
| Versión instalada | 0.1.0 (versionCode 1, minSdk 24, targetSdk 35) |

**Qué se verificó:**
- El HUD mostró RAM, batería y temperatura coherentes con `dumpsys battery` y `/proc/meminfo`.
- “Última lectura” quedó claro: solo cambia al pulsar **Actualizar**.
- Flujo **Iniciar medición → Cerrar medición** funcionó.
- La comparativa real dio “sin cambio detectable” en RAM, batería y temperatura; no inventó mejoras.
- Se corrigió el texto térmico: antes “0,0 nivel”, ahora “Sin estrés → Sin estrés”.
- Sin `FATAL EXCEPTION` ni ANR de la app en `logcat`.
- Perfiles vacío porque Free Fire no está instalado; la app lo dice explícitamente.

**Evidencia:**
- `docs/evidencia/sielza_home_I16ProMax.png`
- `docs/evidencia/sielza_medicion_v2_I16ProMax.png`
- `docs/evidencia/sielza_ui_I16ProMax.xml`
- `docs/evidencia/sielza_ui3_I16ProMax.xml`
- `docs/evidencia/sielza_v3_result.xml`

**Limitaciones de esta prueba:**
- Es **1 de 3** dispositivos requeridos por el gate G2.
- No hay Free Fire ni Shizuku, así que no se probaron perfiles ni acciones avanzadas.
- La resolución/densidad ya venía con override; la app solo la detectó, no la modificó.

### Emulador extra — BlueStacks MSI (2026-11-30)

**No cuenta para el gate G2**, que exige teléfonos físicos. Se usó para probar perfiles y compatibilidad con Android antiguo.

| Campo | Valor real |
|---|---|
| Modelo emulado | SM-G998B (device `p3s`) |
| Android / API | 9 / 28 |
| RAM total | 7.965 MB |
| Pantalla / densidad | 1920 x 1080 px, 240 dpi |
| Batería | 100 %, sin carga |
| Temperatura | 25,0 °C |
| Free Fire | **Instalado** (`com.dts.freefireth`) |
| Shizuku / Google Play | No |
| Conexión | `adb connect 127.0.0.1:5556` |
| Versión instalada | 0.1.0 |

**Qué se verificó:**
- La app funciona en Android 9 (API 28), por debajo del foco 13–15 del MVP.
- Detectó Free Fire y mostró los perfiles **Rendimiento**, **Equilibrado** y **Batería**.
- “Registrar previsto” guardó el registro sin aplicar cambios reales.
- “Marcar último cambio para restaurar” actualizó el estado a **PENDIENTE DE RESTAURACIÓN MANUAL**.
- La fila de 3 gauges se adapta a una pantalla ancha de 1920 px sin romperse.
- Sin `FATAL EXCEPTION` ni ANR.

**Bug encontrado y corregido:**
- Antes, marcar restauración **duplicaba** el registro en el historial.
- Ahora `RollbackHistory.upsert` reemplaza el registro con el mismo id.
- Se separó la serialización pura en `RollbackCodec` y se añadieron 5 tests JVM.
- Evidencia antes/después: `sielza_emu_restore.xml` y `sielza_emu_final.xml`.

**Limitaciones:**
- Es un emulador; no representa térmica, batería ni rendimiento de un teléfono real.
- No se probaron acciones de Shizuku ni cambios de resolución.

### Pendiente de pruebas reales

- Completar al menos 3 dispositivos de familias distintas.
- Probar en un equipo con Free Fire instalado.
- Probar Shizuku solo cuando exista rollback verificado.
