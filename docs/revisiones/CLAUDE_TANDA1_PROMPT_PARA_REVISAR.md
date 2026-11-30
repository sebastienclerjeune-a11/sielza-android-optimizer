# Revisión Claude Tanda 1

Claude no pudo ver archivos locales. Para que pueda revisar sin subir datos personales, pega este mensaje junto con el contenido de los archivos permitidos.

No pegues el formulario con correos/Discord; usa solo el análisis agregado `../docs/ANALISIS_RESPUESTAS_COMUNIDAD.md`.

## Mensaje para Claude

```text
Aquí tienes el contenido de los archivos del repo. No están disponibles como archivos adjuntos, así que los pego en texto.

Lee primero este bloque como si fuera prompts/00_REGLA_GLOBAL.md y AGENTS.md:

[PEGA AQUÍ EL CONTENIDO DE prompts/00_REGLA_GLOBAL.md]

[PEGA AQUÍ EL CONTENIDO DE AGENTS.md]

Luego revisa:

[PEGA AQUÍ README.md]

[PEGA AQUÍ ROADMAP.md]

[PEGA AQUÍ docs/COMPATIBILIDAD.md]

[PEGA AQUÍ docs/TAREAS_POR_TANDA.md]

[PEGA AQUÍ ../docs/ANALISIS_RESPUESTAS_COMUNIDAD.md]

Ahora haz la Tanda 1 y devuelve el contenido completo de docs/revisiones/CLAUDE_TANDA1.md con la estructura:
- Resumen ejecutivo
- Riesgos altos
- Cambios recomendados
- Arquitectura propuesta
- Orden de implementación
- Funciones descartadas/evaluar
- Preguntas para el usuario

No modifiques código Android.
```

## Archivos que debe revisar

1. `prompts/00_REGLA_GLOBAL.md`
2. `AGENTS.md`
3. `README.md`
4. `ROADMAP.md`
5. `docs/COMPATIBILIDAD.md`
6. `docs/TAREAS_POR_TANDA.md`
7. `../docs/ANALISIS_RESPUESTAS_COMUNIDAD.md`
