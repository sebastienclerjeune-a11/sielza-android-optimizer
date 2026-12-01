# Detección dinámica de dispositivo

**Proyecto:** Sielza Android Optimizer  
**Tanda:** 19  
**Estado:** implementado. La detección se repite al abrir/reanudar la app y con el botón **Volver a detectar**.

## Principio

Sielza **no tiene resoluciones universales**. Cada dato se lee del dispositivo donde se ejecuta. Si Android no expone un dato, se muestra **“No disponible”**. Los valores concretos que aparecen en tests son fixtures; nunca son defaults de producción.

Se eliminaron de código de producción las guardias por modelo y las resoluciones fijas del teléfono de pruebas. El flag `protectedTestDevice` existe solo como compuerta genérica de laboratorio y no se activa por modelo ni por resolución.

## Tipos de resolución que se distinguen

| Dato | Fuente Android | Significado | No confundir con |
|---|---|---|---|
| A. Modo activo | `Display.getMode()` (API 23+) | Píxeles del modo de pantalla activo informado por Android. | Ventana de la app, panel físico nativo. |
| B. Ventana de la app | `WindowManager.getCurrentWindowMetrics()` (API 30+) o `Resources.displayMetrics` (API 24+) | Tamaño lógico, en píxeles, de la ventana de Sielza. | Resolución de la pantalla. |
| C. Área de contenido | `WindowMetrics.getWindowInsets()` restando barras del sistema (API 30+) | Área útil actual después de barras visibles. | Ventana completa, masa libre. |
| D. Panel nativo | No expuesto de forma fiable por una app normal | Se muestra solo si puede verificarse; hoy queda **No disponible**. | `wm size` overrides, modo activo. |
| Densidad lógica | `Resources.displayMetrics.densityDpi` | Escala de UI en dpi. | Píxeles o PPI físico real. |
| Hz activos | `Display.getRefreshRate()` | Frecuencia de refresco de pantalla. | FPS del juego. |
| Modos compatibles | `Display.getSupportedModes()` | Modos que Android informa para el display. | Resoluciones “aplicables” por Sielza. |

## Flujo implementado

1. `DeviceDetector.detect()` consulta fabricante, modelo, Android, memoria, almacenamiento, paquetes y hechos de pantalla.
2. Cada hecho de pantalla se lee de forma independiente: falla una API, queda `null` ese dato, no se inventa nada.
3. `DeviceDisplayFacts` separa modo activo, ventana, contenido, densidad, Hz y modos.
4. `DisplayFactsMapper` elige la base del Resolution Lab:
   - Preferencia: **modo activo detectado**.
   - Si no está: **ventana lógica de la app**, etiquetada como tal.
   - Si no hay ninguno: base inválida y el Lab muestra **No disponible** sin opciones.
5. `ResolutionCalculator` genera opciones reducidas con el **mismo factor** para ancho y alto, y opciones estiradas marcadas explícitamente como **cambio de relación de aspecto** y bloqueadas.
6. Al volver a detectar se actualizan `DeviceSnapshot`, capacidades, plan, tier, perfiles, recomendaciones de juego y opciones del Lab; la selección anterior se descarta.

## Limites reales por API

| API / Android | Qué se puede leer | Qué queda No disponible |
|---|---|---|
| 24–25 / 7.0–7.1 | Build, `displayMetrics`, Hz de `Display`, modo activo y modos soportados vía `Display.Mode` (API 23+). | Área de contenido, panel nativo. |
| 26–29 / 8.0–10 | Lo anterior, con modos de pantalla más comunes en equipos nuevos. | Área de contenido (`WindowMetrics` es API 30+), panel nativo. |
| 30+ / 11+ | Todo lo anterior + ventana actual y area después de barras mediante `WindowMetrics`/`WindowInsets`. | Panel nativo verificable. |

Notas:

- `WindowMetrics.getMaximumWindowMetrics()` no se usa como “resolución física”: es el tamaño máximo de ventana, no el panel.
- `getRealMetrics()`/`getRealSize()` están deprecated y pueden reflejar overrides; no se presentan como panel nativo.
- Un `wm size` o `wm density` externo cambia lo que Android informa; Sielza lo muestra como estado detectado, no como valor de fábrica.
- Los Hz disponibles no garantizan FPS: el juego puede limitarlos o no generar tantos cuadros.

## Seguridad

- No se aplica `wm size`, `wm density` ni cambio real de resolución.
- `shizukuPackageInstalled` solo detecta el paquete; **no** equivale a Shizuku enlazado o permiso concedido.
- `shizukuReady=false` y `rollbackVerifiedOnLab=false` mantienen la aplicación bloqueada.
- No se modifica la configuración del dispositivo físico de pruebas ni de ningún otro dispositivo.
- No hay root, exploits, spoofing de modelo, modificación del juego ni bypass antitrampas.

## Tests asociados

- `DisplayFactsMapperTest`: prioridad del modo activo, fallback a ventana lógica, ausencia de datos, píxeles vs dp, re-detección con otra base, Hz deduplicados, panel nativo no inventado.
- `ResolutionCalculatorTest`: opciones derivadas de bases distintas, mismo factor en reducidas, estirada como cambio de aspecto y bloqueada, base inválida sin opciones.

Ejecutados en Tanda 19: **74 tests JVM, 0 fallos**.
