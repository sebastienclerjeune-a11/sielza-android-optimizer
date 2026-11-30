# Formulario 2 - Sensibilidad, táctil y fluidez (borrador)

Objetivo: recoger datos agregados para decidir qué se puede implementar sin prometer cosas falsas.
No publicar correos, Discord, teléfonos ni datos personales. Respuestas agregadas únicamente.

## Límites que el formulario debe dejar claros

- La app **no puede** subir los FPS del juego por sí sola; dependen del teléfono, del juego y del modo gráfico.
- La app **no puede** cambiar la sensibilidad dentro del juego.
- La app **no puede** aumentar la tasa de muestreo táctil por API pública; es hardware/driver.
- Android **no tiene “regedit”**; eso es de Windows. En Android se usan ajustes del sistema, ADB o Shizuku.
- “Sin delay” no se puede garantizar. Se puede medir, reducir interrupciones y recomendar ajustes del fabricante.
- Cualquier función de sensibilidad/overlay queda bloqueada hasta revisión de políticas del juego.

## Preguntas propuestas

1. **Marca y modelo del teléfono** (texto corto).
2. **Versión de Android** (13 / 14 / 15 / 16 / no lo sé).
3. **RAM** (2 / 3 / 4 / 6 / 8 GB o más / no lo sé).
4. **Juego** (Free Fire / Free Fire Max / ambos / ninguno).
5. **¿Sientes retraso al tocar la pantalla?** (sí / no / a veces).
6. **¿Dónde lo notas?** (solo en el juego / también en menús / al escribir / no aplica).
7. **¿Usas protector de pantalla?** (ninguno / film / vidrio / no lo sé).
8. **¿Qué tasa de refresco tienes seleccionada?** (60 / 90 / 120 / automática / no lo sé).
9. **¿Tu teléfono tiene “modo juego” del fabricante?** (sí / no / no lo sé).
10. **¿Usas sensibilidad personalizada en el juego?** (sí / no / a veces).
11. **¿Qué esperas de “táctil sin delay”?** (respuesta abierta, sin promesas).
12. **¿Aceptarías Shizuku con instrucciones claras?** (sí / con instrucciones / no).
13. **¿Estarías dispuesto a probar una medición guiada?** (sí / tal vez / no).
14. **¿Qué app o función te gustó y por qué?** (texto corto, para inspiración de UI; no copiar contenido protegido).

## Qué haría la app con estos datos

- Detectar el dispositivo y mostrar sus capacidades reales.
- Medir RAM, temperatura, batería y estado térmico.
- Recomendar un perfil, nunca aplicarlo solo.
- Guiar al modo juego del fabricante cuando exista.
- Medir antes/después y decir “sin cambio detectable” si no hay mejora.
- Nunca prometer 120 FPS ni ventaja competitiva.

## Pendiente

- Revisar el formulario con el usuario antes de publicarlo.
- Confirmar que no se piden datos personales.
- Decidir si la pregunta 14 se mantiene (puede sesgar hacia copiar una app).
