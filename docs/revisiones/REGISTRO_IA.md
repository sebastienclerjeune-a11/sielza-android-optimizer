# Registro de colaboración con IAs — 2026-11-30

Este registro documenta qué IA hizo qué, con qué comando y dónde está su salida.
No se atribuye trabajo a una IA que no respondió.

## Resumen

| IA | Versión / modelo | Tarea asignada | Salida | Estado |
|---|---|---|---|---|
| Codex CLI | 0.171.0-alpha.13.2 · gpt-6-luna (ChatGPT) | Propuesta de `MetricGauge` y `StatusChip` | `docs/revisiones/CODEX_HUD_FINAL.md` | ✅ usada e integrada |
| LM Studio (Gemma) | `google/gemma-4-e4b` local | Revisión de políticas y UX | `docs/revisiones/GEMMA_REVISION.md` | ✅ usada como revisión |
| Goose | 1.59.0 · Qwen2.5-3B-Instruct Q8 local | Checklist de publicación | `docs/revisiones/GOOSE_CHECKLIST.md` | ⚠️ parcial (modelo 3B, contexto 4.7k) |
| Claude Code | 2.1.312 | Sistema de diseño HUD | — | ❌ sin sesión iniciada |
| OpenCode | — | Integración, tests, build y documentación | este archivo | ✅ |

## Codex CLI

Comando usado:

```powershell
Get-Content -Raw docs\revisiones\_prompt_codex_hud.md |
  codex exec --sandbox read-only -
```

- Leyó `MainActivity.kt`, `ui/theme/Theme.kt` y `domain/PerformanceTier.kt` del repo real.
- Propuso los paquetes `ui/components/`, el arco en `Canvas`, la animación de 200 ms y el corte con `MotionLevel.REDUCED`.
- Aportó 3 riesgos de rendimiento en gama baja.

Integración hecha por OpenCode:

- `ui/components/MetricGauge.kt`: se añadieron `GaugeTone`, valor de texto propio, `contentDescription` y dibujo directo sin animación en `REDUCED`.
- `ui/components/StatusChip.kt`: se añadió punto de color y token de advertencia.
- `domain/HealthGauge.kt`: cálculo puro y recortado 0..1, con tests.
- `MainActivity.kt`: fila de 3 gauges reales (RAM, batería, temperatura) y chips de estado.

## LM Studio — Gemma 4

- Modelo local cargado en el puerto 1234, sin nube.
- Entregó 5 riesgos, 5 frases prohibidas, 3 mejoras de UX y una checklist de 6 puntos.
- Se adopta su recomendación de dejar visible que la app **solo recomienda** y de usar lenguaje neutro.
- No se adopta el gráfico de tendencia todavía: requiere historial de sesiones que aún no existe.

## Goose — Qwen2.5-3B local

- Se descargó el modelo configurado (3.4 GB) para poder ejecutarlo sin nube.
- Primer intento con el prompt largo: se quedó sin contexto (4.7k) y dio veredictos incorrectos, por ejemplo bloquear DND “por aprobación de Free Fire”. **No se usaron esos veredictos.**
- Segundo intento con prompt corto: entregó una checklist de 6 puntos. Se usa como recordatorio, no como asesoría legal.
- Limitación real: el modelo local de 3B no es fiable para políticas; para eso hace falta un modelo mayor o revisión humana.

## Claude Code

`claude -p` devolvió:

```text
Not logged in · Please run /login
```

No se inventó su aporte. Para activarlo, abrir una terminal y ejecutar:

```text
claude
/login
```

Después se puede repetir la tarea de diseño con:

```powershell
Get-Content -Raw docs\revisiones\_prompt_claude_hud.md | claude -p --output-format text
```

## Reproducir el pipeline

```powershell
# Codex
Get-Content -Raw docs\revisiones\_prompt_codex_hud.md |
  codex exec --sandbox read-only -

# Gemma 4 en LM Studio
powershell -NoProfile -ExecutionPolicy Bypass -File docs\revisiones\_gemma.ps1

# Goose
Get-Content -Raw docs\revisiones\_prompt_goose_politicas.md | goose run -i -
```
