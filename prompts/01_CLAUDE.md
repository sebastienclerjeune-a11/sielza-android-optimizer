# Prompt para Claude

Claude ya está abierto en tu PC. Pega esto:

```text
Tu rol: revisión de arquitectura, seguridad y políticas del proyecto Sielza Android Optimizer.

Antes de responder, lee el prompt global en prompts/00_REGLA_GLOBAL.md y las reglas en AGENTS.md.

Tanda actual: Tanda 1 - Revisión de arquitectura.

Tarea concreta:
1. Revisa README.md, ROADMAP.md, AGENTS.md, docs/COMPATIBILIDAD.md, docs/TAREAS_POR_TANDA.md y ../docs/ANALISIS_RESPUESTAS_COMUNIDAD.md.
2. Identifica riesgos de seguridad, permisos, compatibilidad y diseño.
3. Propón la arquitectura Android por módulos: detección, perfiles, Shizuku, métricas, rollback, UI.
4. Propón el orden correcto para implementar el MVP.
5. Marca qué funciones deben quedarse fuera o evaluarse con cuidado.

Entrega:
Crea o propón el contenido de docs/revisiones/CLAUDE_TANDA1.md con:
- Resumen ejecutivo
- Riesgos altos
- Cambios recomendados
- Arquitectura propuesta
- Orden de implementación
- Funciones descartadas/evaluar
- Preguntas para el usuario

No modifiques código Android todavía.
```
