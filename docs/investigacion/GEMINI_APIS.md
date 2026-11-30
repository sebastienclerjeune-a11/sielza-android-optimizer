# Investigación de APIs y límites reales de Android

Fuente: respuesta de Gemini adaptada al repo.  
Estado: investigación técnica para el MVP. No incluye código Android.

## 1. Detección de marca, modelo y Android API level

### APIs oficiales

- `android.os.Build`:
  - `MANUFACTURER`: fabricante.
  - `BRAND`: marca visible/comercial.
  - `MODEL`: modelo técnico.
  - `DEVICE`: nombre de diseño/variante.
  - `PRODUCT`: nombre del producto.
- `Build.VERSION`:
  - `SDK_INT`: API level real del sistema.
  - `RELEASE`: versión visible, por ejemplo `15`.
  - `CODENAME` / `PREVIEW_SDK_INT`: detecta builds preliminares.
- NDK: `android_get_device_api_level()` equivale a `Build.VERSION.SDK_INT`.

### Matices

- `BRAND` y `MANUFACTURER` no siempre coinciden.
- `MODEL` puede ser código técnico, no nombre comercial.
- La app debe mostrar ambos cuando sea útil.

## 2. RAM total/disponible

### APIs

- `ActivityManager.getMemoryInfo(MemoryInfo)`:
  - `totalMem`: memoria total vista por el kernel.
  - `availMem`: memoria disponible estimada.
  - `threshold`: umbral de baja memoria.
  - `lowMemory`: estado de memoria baja.
- `ActivityManager.getMemoryClass()` / `getLargeMemoryClass()`: límite de heap por proceso, **no RAM física**.

### Limitaciones

- `totalMem` suele ser menor que la RAM comercial.
- `availMem` es una estimación instantánea.
- No leer `/proc/meminfo` de otros procesos; usar APIs públicas.
- No presentar RAM como promesa de rendimiento.

## 3. Refresh rate soportado

### APIs

- `Display.getSupportedModes()`.
- `Display.getMode()`.
- `DisplayManager.DisplayListener`.
- `WindowManager.LayoutParams.preferredDisplayModeId`.
- APIs de frame rate en versiones recientes: `Surface.setFrameRate(...)`, `preferredRefreshRate`.

### Limitaciones

- Cambiar modo es una solicitud, no garantía.
- Puede fallar por ahorro de batería, temperatura, overlays, multiventana o政策 del OEM.
- Solo usar modos devueltos por `getSupportedModes()`.
- Restaurar modo anterior al salir.

## 4. Temperatura y batería

### APIs

- `ACTION_BATTERY_CHANGED` sticky intent.
- `BatteryManager.EXTRA_TEMPERATURE`: décimas de grado Celsius (`345` = 34.5 °C).
- `EXTRA_LEVEL` / `EXTRA_SCALE`: porcentaje de batería.
- `BatteryManager.getIntProperty(...)`: capacidad, corriente, según hardware.

### Limitaciones

- Mide temperatura de batería, no SoC/GPU.
- Puede estar suavizada o actualizada con baja frecuencia.
- No acceder a sysfs arbitrario sin privilegios.
- Mostrar como “temperatura de batería”, no “temperatura del chip”.

## 5. DND / modo juego no invasivo

### APIs

- `NotificationManager.isNotificationPolicyAccessGranted()`.
- `Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS`.
- `NotificationManager.setInterruptionFilter(...)`.
- Game Mode/Game Dashboard del sistema/OEM cuando exista.

### Reglas

- Pedir consentimiento explícito.
- Respetar alarmas y emergencias.
- Guardar filtro anterior y restaurarlo al terminar.
- No suplantar Game Dashboard del sistema.

## 6. Shizuku

### Mecanismo

- No es root.
- Requiere servicio iniciado por ADB/depuración inalámbrica o root del usuario.
- Cliente se conecta por Binder con la librería oficial.
- Corre habitualmente como `shell` (`uid 2000`), sujeto a SELinux.

### Requisitos

- Opciones de desarrollador y depuración.
- Android 11+: depuración inalámbrica para iniciar sin PC.
- Permiso de acceso de Shizuku dentro de la app.
- Reiniciar servicio tras reinicio del teléfono.

### Límites

- No saltar SELinux.
- No prometer root.
- No ejecutar acciones peligrosas sin confirmación.

## 7. Clasificación de acciones

### Seguras

- Leer `Build`, memoria, modos de pantalla, batería/temperatura.
- Mostrar métricas y sugerencias dentro de la app.
- Restaurar preferencias propias.

### Requieren confirmación

- DND durante sesión de juego con restauración.
- `SYSTEM_ALERT_WINDOW` si el usuario activa HUD visible.
- Vincular Shizuku para acciones shell.

### Descartar

- Cambiar frecuencias/voltajes/governors del kernel.
- Matar procesos arbitrarios por heurística.
- Root/exploits.
- Pedir permisos sensibles sin justificación.
- Ocultar/bloquear diálogos del sistema o controles ajenos.

## 8. Riesgos de Play Store y políticas

- `SYSTEM_ALERT_WINDOW` tiene escrutinio estricto.
- Evitar overlays sobre permisos, compras o autenticación.
- Declarar permisos sensibles y uso real.
- Evitar promesas engañosas de FPS/RAM.
- Alinear privacidad y Data Safety.
- Evitar manipulación de juegos u overlays intrusivos.

## Decisión para el MVP

- Implementar detección y métricas con APIs públicas.
- Shizuku solo para acciones avanzadas confirmadas y reversibles.
- Overlay/HUD como opción explícita, no activado por defecto.
- DND con consentimiento y restauración.
- No modificar juegos ni kernel.
