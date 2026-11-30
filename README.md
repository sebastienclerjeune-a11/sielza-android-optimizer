# Sielza Android Optimizer

Proyecto Android-first para optimización real de dispositivos gama baja/media, con perfiles para **Free Fire** y **Free Fire Max**, detección de hardware, integración con Shizuku/ADB cuando aplique, monitor de rendimiento y rollback.

## Principios

- Real, medible y reversible.
- No prometer mejoras universales ni falsas.
- No usar root temporal como función general.
- Solo cambiar tasa de refresco entre modos soportados por el dispositivo.
- Cada acción debe mostrar: qué hace, riesgo, permisos, compatibilidad y cómo revertirla.
- Las decisiones y prompts viven en este repo, no solo en chats de IA.

## Estado actual

- Fase 0: base de proyecto, reglas y prompts creados.
- Validación de comunidad: 52 respuestas. Ver `../docs/ANALISIS_RESPUESTAS_COMUNIDAD.md`.
- Código Android: pendiente.

## Estructura

```text
sielza-android-optimizer/
  README.md
  AGENTS.md
  ROADMAP.md
  docs/
    COMPATIBILIDAD.md
    TAREAS_POR_TANDA.md
  prompts/
    00_REGLA_GLOBAL.md
    01_CL AUDE.md
    02_CODEX.md
    03_GEMINI.md
    04_GOOSE.md
    05_LM_STUDIO.md
    06_VS_CODE_ANDROID_STUDIO.md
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

Después de crear el módulo Android:

```powershell
git status
git add .
git commit -m "base: proyecto y prompts iniciales"
```

> Nota: GitHub se conectará después con `gh auth login`.
