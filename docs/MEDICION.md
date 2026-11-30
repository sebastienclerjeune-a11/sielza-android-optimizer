# Protocolo de medición

Fuente de verdad para comparar antes/después. Debe aplicarse a toda acción que afirme mejorar algo.

## Principios

- Una acción sin métrica asociada no entra en un perfil.
- El resultado "no se detectó mejora" es válido y debe mostrarse.
- Nunca se promete FPS universales ni 120/144 FPS.
- La medición cambia lo medido: el muestreo consume CPU/batería. Registrar su costo.

## Nivel 1 — Salud del dispositivo (sin Shizuku, disponible en el MVP)

Métricas:

- RAM disponible (MB) y estado de baja memoria.
- Temperatura de batería (°C) cuando la API la expone.
- Estado térmico del sistema y margen térmico cuando la API lo expone.
- Nivel de batería (%) y estado de carga.

Estas métricas son observables y no implican ganancia de FPS. Sirven para detectar calor y memoria baja, los dos problemas más reportados por la comunidad.

## Nivel 2 — Rendimiento del juego (experimental, requiere spike)

Solo si el spike técnico demuestra que la vía es fiable en ese dispositivo:

- Frame time: mediana y percentil 95 (p95).
- "1 % low": el peor 1 % de los frames.
- Etiqueta obligatoria: "estimado".

Si la vía no es fiable, no se muestra ningún número de FPS.

## Procedimiento antes/después

1. **Preparación:** cerrar apps innecesarias, dejar el dispositivo 10 minutos en reposo, registrar temperatura y batería de partida.
2. **Línea base:** 3 sesiones sin aplicar cambios.
3. **Cambio:** aplicar una sola acción por sesión (nunca varias a la vez).
4. **Repetición:** 3 sesiones con el mismo mapa, modo de juego, duración y ajustes gráficos.
5. **Registro para cada sesión:** hora, dispositivo, Android/API, métricas de salud, métricas de juego si aplica, acciones aplicadas, temperatura inicial/final, batería inicial/final.
6. **Descartar outliers:** sesiones donde cambió la red, entró una llamada o el dispositivo se calentó de forma anómala.
7. **Resultado:** comparar medianas. Solo se afirma mejora si el cambio supera la variabilidad observada en la línea base.

## Cómo informar variabilidad

- Mostrar mediana y rango (mínimo–máximo) de las 3 sesiones, no solo el mejor número.
- Si las líneas base ya varían más que la diferencia observada, el resultado es "sin cambio detectable".
- Si la temperatura sube más de lo que baja el frame time, indicarlo explícitamente.

## Rechazo de cambios

- Si el valor aplicado no se confirma al leerlo de nuevo: revertir y marcar "no soportado en este modelo".
- Si Shizuku deja de estar disponible durante la sesión: abortar y restaurar.
- Si el usuario cambia el ajuste durante la sesión: avisar, no sobrescribir.

## Pendiente

- Definir duración concreta de sesión y número de pasadas con datos reales de dispositivos.
- Validar el nivel 2 en al menos 3 dispositivos antes de habilitarlo.
