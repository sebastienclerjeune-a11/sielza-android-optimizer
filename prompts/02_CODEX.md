# Prompt para ChatGPT Codex

Codex ya está abierto. Pega esto cuando llegue la Tanda 2:

```text
Tu rol: implementar la Tanda 2 - Esqueleto Android.

Lee prompts/00_REGLA_GLOBAL.md, AGENTS.md, ROADMAP.md y docs/TAREAS_POR_TANDA.md antes de empezar.

Tarea:
1. Crear un proyecto Android Kotlin + Jetpack Compose dentro de esta carpeta, preferiblemente en android/.
2. applicationId: com.sielza.optimizer.android
3. Nombre app: Sielza Android Optimizer
4. Crear estructura inicial:
   - app/
   - core/detection/
   - core/profiles/
   - core/shizuku/
   - core/metrics/
   - core/rollback/
   - ui/
5. Crear una pantalla inicial simple con:
   - Título del proyecto
   - Estado: MVP en construcción
   - Texto: “Android primero. Optimización real, medible y reversible.”
6. No implementes Shizuku, perfiles reales ni acciones del sistema todavía.
7. No agregues dependencias innecesarias.

Entrega:
- Lista de archivos creados.
- Comandos para compilar/probar.
- Problemas o decisiones tomadas.
```

Si usas Codex CLI en terminal, abre PowerShell dentro de:

`C:\Users\Sebastian\Documents\Default Project\sielza-android-optimizer`

y ejecuta:

```powershell
codex
```
