# Plan de pruebas — Beta funcional Gaming Booster (Tanda 20)

**Propósito:** entregar una beta honesta a la comunidad. Este documento separa lo que ya existe en código de lo que todavía requiere prueba real por modelo. **Ningún modelo de la comunidad está marcado como compatible** hasta que se ejecute el protocolo y se registre evidencia.

**Build bajo prueba:** `android/app/build/outputs/apk/debug/app-debug.apk` (APK de depuración, firma de debug, no apto para distribución amplia).

**Auditoría de esta entrega:** 95 tests JVM / 0 fallos; `clean testDebugUnitTest assembleDebug` en verde. SHA-256 de la APK: `58B3D8FDAA7AAC27F45A8BEB18F7A0163477759FB9F180DC3D421A32F3E21468`. El manifiesto fusionado no declara `INTERNET` ni `QUERY_ALL_PACKAGES`; AndroidX añade automáticamente `com.sielza.optimizer.android.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, de nivel `signature`, sin acceso a datos del usuario. No hay `signingConfig` de publicación en `build.gradle.kts`, por lo que no se genera APK firmada para distribución.

## 1. Clasificación real de funciones

La clasificación vive en `domain/BetaCatalog.kt` y se muestra en la pestaña **Historial** de la app.

| ID | Función | Estado | Qué se puede comprobar hoy |
|---|---|---|---|
| B01 | Detección inteligente | Implementada parcialmente | Marca/modelo/Android/RAM/CPU/ABI/pantalla/DPI/Hz/térmico/almacenamiento; "No disponible" cuando Android no expone datos; botón *Volver a detectar*. |
| B02 | Resolution Lab | Implementada parcialmente | Opciones calculadas desde el dispositivo, base detectada elegible, reducidas proporcionales, estirada bloqueada. Sin aplicación real. |
| B03 | Display Booster | Implementada parcialmente | Hz activo y modos reales, resoluciones asociadas, ahorro de energía y guía de ajustes oficiales. Sin cambio de Hz desde Sielza. |
| B04 | Kernel Lab | Implementada parcialmente | Kernel/ABI/núcleos/térmico/memoria y gobernador solo si es legible. Cero escrituras. |
| B05 | Bloatware Manager | Implementada parcialmente | Inventario visible y clasificación A/B/C/D; protección de críticos. Desactivación bloqueada sin lista verificada por modelo/firmware. |
| B06 | Launcher y modo ligero | Implementada parcialmente | Launcher predeterminado, recomendación por RAM y acceso a ajustes. Sin matar procesos ni cambiar launcher. |
| B07 | Brevent Manager | Implementada parcialmente | Detección de paquete, explicación y guía oficial `https://brevent.sh/`. Sin comandos internos. |
| B08 | Free Fire Performance Mode | Implementada parcialmente | Detección de FF/FF Max, checklist de preparación, DND autorizado por el usuario y registro local. Sin medición de FPS validada. |
| B09 | Shizuku / ADB | Bloqueada | Catálogo permitido documentado, sin texto libre. Sin enlace real ni ejecución de escrituras. |
| B10 | Optimización general | Implementada parcialmente | Análisis, almacenamiento, térmico, notificaciones, batería y perfiles por RAM. Sin borrado de datos. |
| B11 | Diseño Gaming Premium | Implementada parcialmente | HUD oscuro cyan/violeta, tarjetas, microbarras y chips. Sin copiar cifras de la imagen de referencia. |
| B12 | Historial y rollback local | Implementada y probada | Codificación/decodificación y expiración de transacciones probadas en JVM. No ejecuta cambios reales. |
| B13 | Monitor de salud | Implementada y probada | Lectura de RAM/batería/temperatura y comparación antes/después probadas en JVM. |
| B14 | Distribución beta amplia | Pendiente | Requiere firma válida, pruebas por modelo y verificación de reversión en laboratorio. |
| B15 | Limpieza de temporales permitidos | Pendiente | Solo recomendaciones de almacenamiento; no se borran cachés ni datos sin lista explícita y confirmación. |

## 2. Protocolo por dispositivo (idéntico para todos)

1. Instalar el APK de depuración con `adb install -r app-debug.apk`. Registrar modelo, Android/API y RAM del propio equipo.
2. Abrir la app y comprobar que el header muestra **los datos del equipo**, nunca `306x581`, `360x684`, `360x780`, `720x1560` ni otros valores fijos.
3. **Inicio:** pulsar *ANALIZAR AHORA*, esperar, volver a pulsar para comparar. Verificar que la conclusión no promete FPS.
4. **Monitor:** comprobar que RAM, batería, temperatura y térmico son coherentes con los ajustes del sistema; si un dato falta, debe decir "No disponible".
5. **Juegos:** verificar detección de Free Fire/FF Max (o su ausencia), recomendaciones manuales y los 7 pasos de preparación. Pulsar *Registrar revisión de preparación* y confirmar que aparece en Historial. No conceder DND salvo decisión explícita del tester.
6. **Lab → Resolución:** pulsar *Volver a detectar*; elegir cada base detectada y confirmar que cambian las opciones calculadas. Confirmar que ningún botón aplica cambios reales y que estirada dice "Bloqueado".
7. **Lab → Display:** confirmar Hz activo frente a modos soportados; verificar que no aparece promesa de 120/144 FPS y que el botón abre ajustes oficiales si el fabricante los expone.
8. **Lab → Kernel:** confirmar que gobernador aparece solo si es legible; verificar que no hay controles de escritura.
9. **Lab → Apps:** comprobar que el inventario es parcial y que las apps críticas están en clase D. No debe existir ningún botón de desactivación funcional.
10. **Lab → Ligero:** confirmar launcher detectado y que *Abrir apps predeterminadas* abre Ajustes; verificar que la app no cierra procesos.
11. **Lab → Brevent:** confirmar detección correcta (instalado/no detectado) y que no se muestran comandos internos.
12. **Lab → Shizuku:** confirmar que todas las operaciones son de solo lectura y que no hay campo de texto libre.
13. **Historial:** revisar la matriz de estados; confirmar que *Bloqueada/Pendiente* no se presentan como terminadas.
14. Repetir pasos 3–13 sin Shizuku instalado o sin permiso: la app debe seguir siendo útil.
15. Registrar crashes, textos engañosos, datos inventados y si el fabricante limitó alguna pantalla de ajustes.

**Regla de éxito:** no crash, datos coherentes, estados honestos, cero cambios reales de resolución/DPI/Hz/paquetes y cero accessos a internet.

## 3. Matriz de modelos de la comunidad

Estado inicial de todos: **No probado**. No se marca "compatible" sin evidencia adjunta en `docs/evidencia/`.

| Fabricante | Modelo | Estado | Evidencia |
|---|---|---|---|
| Samsung | Galaxy A05 | No probado | — |
| Samsung | Galaxy A06 | No probado | — |
| Samsung | Galaxy A07 | No probado | — |
| Samsung | Galaxy A12 | No probado | — |
| Samsung | Galaxy A15 | No probado | — |
| Samsung | Galaxy A16 | No probado | — |
| Samsung | Galaxy A17 | No probado | — |
| Samsung | Galaxy A25 | No probado | — |
| Redmi | Redmi A5 | No probado | — |
| Redmi | Redmi 13C | No probado | — |
| Redmi | Redmi Note 11 | No probado | — |
| Redmi | Redmi Note 14 | No probado | — |
| Redmi | Redmi Note 15 | No probado | — |
| POCO | POCO C75 | No probado | — |
| POCO | POCO X7 Pro | No probado | — |
| Infinix | Hot 12 | No probado | — |
| Infinix | Hot 50 | No probado | — |
| Infinix | Hot 50i | No probado | — |
| Infinix | Hot 60i | No probado | — |
| Infinix | GT 30 Pro | No probado | — |
| Infinix | Note 30 Pro | No probado | — |
| Tecno | Spark Go 2024 | No probado | — |
| Tecno | Spark Go 2 | No probado | — |
| Tecno | Spark 40C | No probado | — |
| Honor | X7C | No probado | — |
| Honor | X7D | No probado | — |
| Honor | X8B | No probado | — |
| Honor | Magic 5 Lite | No probado | — |
| Motorola | Edge 40 Neo | No probado | — |
| Otros | Modelos aportados por la comunidad | No probado | — |

## 4. Plantilla de evidencia por modelo

```text
Modelo real detectado:
Android / API:
RAM total detectada:
Resultado de detección (paso 2): OK / fallo -> detalle
Bases detectadas en Lab (sin copiar a otros equipos):
Hz activo vs modos soportados:
Gobernador visible: sí / no -> "No disponible"
Inventario visible (parcial): paquetes clasificados A/B/C/D
Shizuku: instalado / no; enlace: no
Brevent: instalado / no
Cambios reales aplicados por Sielza: NINGUNO
Crashes / textos engañosos:
Capturas o log:
Tester y fecha:
Conclusión: compatible con la beta de solo lectura / incompatible / necesita revisión
```

## 5. Puertas que siguen cerradas

- **Resolución/DPI real:** requiere Shizuku enlazado, decisión por capacidades detectadas y rollback independiente verificado en laboratorio.
- **Cambio de Hz real:** no se implementa sin API pública y respaldo del fabricante; se ofrece guía de ajustes.
- **Desactivar apps:** requiere lista verificada por modelo y firmware, dependencias y restauración probada. Hoy las listas están vacías.
- **FPS del juego:** requiere spike técnico y validación; no se muestra una cifra inventada.
- **Distribución amplia:** requiere firma de publicación. Esta beta usa APK de depuración.
