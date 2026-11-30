# Integración Tanda 6 - Perfiles base y rollback local

Estado: completada y compilada.

## Cambios

- `core/profiles/PerformanceProfile.kt`
  - Catálogo de perfiles Rendimiento, Equilibrado y Batería.
  - Solo se muestran si se detectan Free Fire o Free Fire Max.
  - Incluye resumen, riesgo, Shizuku requerido y reversibilidad.
- `core/rollback/ChangeRecord.kt`
  - Modelo de registro de cambios.
- `core/rollback/RollbackStore.kt`
  - Guarda historial local con SharedPreferences.
- `MainActivity.kt`
  - Muestra perfiles detectados.
  - Botón “Registrar perfil”.
  - Historial local.
  - Botón base “Marcar último cambio para restaurar”.
- `app/build.gradle.kts`
  - Agregada dependencia `androidx.core:core-ktx`.

## Límite importante

Esta tanda **no aplica cambios reales del sistema**. Registra perfiles e historial para construir la base de rollback. El objetivo es evitar promesas falsas: la UI dice explícitamente “Todavía no aplica cambios reales al sistema”.

## Compilación

```powershell
cd android
.\gradlew.bat assembleDebug
```

Resultado:

```text
BUILD SUCCESSFUL in 12s
```

## APK

`android/app/build/outputs/apk/debug/app-debug.apk`

## Pendiente

- Temperatura/batería en monitor.
- Comparativa antes/después.
- Shizuku real.
- Restauración real de cambios.
- Revisión de Claude.
