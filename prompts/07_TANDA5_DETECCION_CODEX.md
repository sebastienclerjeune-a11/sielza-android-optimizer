# Prompt para Codex — Tanda 5: módulo de detección

Este prompt queda listo para Codex, pero OpenCode puede ejecutar la misma tanda directamente.

```text
Tanda 5: módulo de detección real.

Lee AGENTS.md, docs/investigacion/GEMINI_APIS.md y docs/INTEGRACION_TANDA0_A4.md.

Trabaja solo en:
android/app/src/main/java/com/sielza/optimizer/android/core/detection/
android/app/src/main/java/com/sielza/optimizer/android/ui/
MainActivity.kt

Tarea:
1. Crear data class DeviceSnapshot con:
   - manufacturer, brand, model, device, product
   - androidRelease, apiLevel
   - totalMemoryMb, availableMemoryMb, memoryThresholdMb, lowMemory
   - refreshRatesHz
   - isShizukuProbablyAvailable (solo detectar paquete, no enlazar todavía)
   - freeFireInstalled, freeFireMaxInstalled
2. Crear DeviceDetector usando APIs públicas:
   - Build / Build.VERSION
   - ActivityManager.getMemoryInfo
   - DisplayManager/Display.getSupportedModes
   - PackageManager.getPackageInfo para paquetes
   - PackageManager para detectar Shizuku
3. Crear pantalla Compose de diagnóstico que muestre los datos del dispositivo y estado de compatibilidad.
4. No implementar Shizuku real, no modificar ajustes, no solicitar permisos peligrosos.
5. Mantener texto honesto: "detectado", "aproximado", "no disponible".
6. Compilar con Gradle.

Restricciones:
- No prometer FPS.
- No pedir SYSTEM_ALERT_WINDOW.
- No incluir datos personales.
- No romper la build.

Entrega: archivos tocados, resultado de compilación y pendientes.
```
