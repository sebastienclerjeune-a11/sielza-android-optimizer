# Sielza Android Optimizer

Beta Android-first de optimización local para dispositivos gama baja/media, con foco en **Free Fire** y **Free Fire Max**. Detecta el dispositivo en tiempo real, muestra métricas honestas y explica cada acción con riesgo, permisos, compatibilidad y reversión.

## Descargar APK (beta)

- [Descargar desde la última Release](https://github.com/sebastienclerjeune-a11/sielza-android-optimizer/releases/latest)
- [Descarga directa del APK `v0.1.0-beta`](https://github.com/sebastienclerjeune-a11/sielza-android-optimizer/releases/download/v0.1.0-beta/app-debug.apk)

**Aviso importante:** el archivo publicado es un **APK de depuración** (`app-debug.apk`), firmado con la clave de debug de Android. No existe aún una firma de publicación. Está pensado para **pruebas controladas de la comunidad**, no para distribución amplia. Android puede mostrar avisos de instalación y la app puede solicitar instalar fuentes desconocidas.

- Tamaño: 9.764.002 bytes
- SHA-256: `58B3D8FDAA7AAC27F45A8BEB18F7A0163477759FB9F180DC3D421A32F3E21468`
- Requisitos: Android 7.0 (API 24) o superior; compilado con compile/target SDK 35.

Si tu teléfono no permite instalarlo, no modifiques la configuración del sistema: usa un dispositivo de prueba o espera una futura compilación firmada.

## Principios

- Real, medible y reversible.
- No prometer mejoras universales ni falsas de FPS.
- No usar root temporal como función general.
- Solo cambiar tasa de refresco entre modos soportados por el dispositivo.
- Cada acción muestra qué hace, riesgo, permisos, compatibilidad y cómo revertirla.
- Los datos se quedan en el dispositivo: **sin permiso `INTERNET`**, sin analytics, cuentas, nube ni recopilación de datos personales.
- Sin root, exploits, APIs ocultas, reflexión, archivos del juego, macros, keymaps, mira/retícula ni burla de anti-cheat.
- Ningún valor de pantalla fijo se usa como valor por defecto de producción; todo se deriva del dispositivo o se marca como no disponible.

## Estado actual

- Beta funcional construida con Kotlin + Jetpack Compose; 95 pruebas JVM en verde.
- Navegación: `INICIO`, `MONITOR`, `JUEGOS`, `LAB`, `HISTORIAL`.
- Laboratorio con selector: `Resolución`, `Display`, `Kernel`, `Apps`, `Ligero`, `Brevent`, `Shizuku`.
- Los cambios reales de resolución, DPI, Hz y desactivación de paquetes siguen **bloqueados** hasta contar con Shizuku enlazado, rollback verificado y listas validadas por firmware. No se ejecutan escrituras del sistema.
- Clasificación honesta de las 15 funciones en `docs/BETA_TEST_PLAN.md` y `ROADMAP.md`: `Implementada y probada`, `Implementada parcialmente`, `Experimental`, `Bloqueada`, `Pendiente`.
- **Ningún modelo de la comunidad ha sido probado todavía.** La matriz de compatibilidad está en `docs/BETA_TEST_PLAN.md` y todos los modelos figuran como `No probado`.
- Validación previa de comunidad: 52 respuestas. Ver `../docs/ANALISIS_RESPUESTAS_COMUNIDAD.md`.

## Cómo probar sin romper nada

1. Instala el APK en un dispositivo de prueba.
2. Pulsa `ANALIZAR AHORA`: se realiza una medición real, no un boost simulado.
3. Revisa `MONITOR` para ver resolución lógica, modo físico, ventana de la app, DPI, Hz activos, modos soportados, térmico, CPU, RAM y almacenamiento. Si Android no expone un dato, verás `No disponible`.
4. Usa `LAB` solo para explorar recomendaciones y Cable la base detectada manualmente si hace falta; eso solo cambia cálculos, no modifica el teléfono.
5.Registra tu modelo, Android, marca, resultados y capturas siguiendo `docs/BETA_TEST_PLAN.md`.
6. Para restaurar cualquier cambio, reinstala la app de prueba; esta beta no aplica cambios del sistema.

## Compilar desde el código

```powershell
cd android
.\gradlew.bat clean testDebugUnitTest assembleDebug
```

El APK queda en `android/app/build/outputs/apk/debug/app-debug.apk`.

## Estructura

```text
sielza-android-optimizer/
  README.md
  AGENTS.md
  ROADMAP.md
  docs/
    COMPATIBILIDAD.md
    TAREAS_POR_TANDA.md
    DISENO_UI.md
    ACCIONES.md
    BETA_TEST_PLAN.md
  prompts/
    00_REGLA_GLOBAL.md
    01_CL AUDE.md
    02_CODEX.md
    03_GEMINI.md
    04_GOOSE.md
    05_LM_STUDIO.md
    06_VS_CODE_ANDROID_STUDIO.md
  android/
    app/src/main/java/com/sielza/optimizer/android/
```

## Flujo de trabajo

1. OpenCode crea/ordena la base y revisa integración.
2. Claude revisa arquitectura, seguridad y políticas.
3. Codex implementa una tanda pequeña de código.
4. Gemini investiga APIs y compatibilidad.
5. Goose ejecuta validaciones y tareas repetitivas.
6. LM Studio genera borradores offline si se necesita privacidad.
7. VS Code / Android Studio editan y compilan.

## Comandos base

```powershell
git status
git add .
git commit -m "docs: publicar beta con APK de depuracion"
```
