# Referencia analizada: GG Game Space (`com.zjx.gamebox`)

Fuente: ficha de Google Play, sitio oficial `gggame.space` y estadísticas de terceros. Fecha de análisis: 2026-11-30.

## Qué es

App Android de herramientas durante el juego. Se lanza el juego desde la app y aparece un panel superpuesto con utilidades. La ficha declara 100+ herramientas, Android 11 o superior, sin root y con compras dentro de la app. Algunas funciones dependen de depuración inalámbrica.

## Clasificación de funciones

| Función de la referencia | Decisión Sielza | Motivo |
|---|---|---|
| Lista de juegos agregados / lanzar juego | **Adoptar** | Útil y de bajo riesgo. |
| Monitor de información del dispositivo | **Adoptar** | Ya existe el monitor nivel 1. |
| Panel superpuesto durante el juego | **Evaluar** | Requiere `SYSTEM_ALERT_WINDOW` y revisión de políticas; no entra al MVP actual. |
| Volumen y brillo rápidos | **Evaluar** | Legítimo, pero necesita overlay y permisos; después del rollback. |
| Gestión de resolución | **Experimental** | Depende de Shizuku/ADB y del fabricante; exige verificación y rollback. |
| “FPS booster” | **Rechazar la promesa** | Ninguna app externa garantiza FPS. Solo acciones reales y medidas. |
| Keymap | **Bloqueado** | Automatización/ventaja competitiva; puede violar términos del juego. |
| Macro | **Descartado** | Automatización; puede considerarse trampa y romper términos. |
| Mira/retícula virtual | **Bloqueado** | AGENTS.md exige revisión legal/política explícita; no entra al MVP. |
| Comunidad/presets compartidos | **Fuera del MVP** | Añade red, moderación y privacidad; no es necesario para optimizar. |
| Root/exploits | **Descartado** | Prohibido por las reglas del proyecto. |

## Qué sí podemos aprender

- El valor está en tener herramientas a mano **sin salir del juego**.
- Una lista de juegos y un panel claro reducen fricción.
- Mostrar métricas reales (RAM, temperatura, batería) es más honesto que prometer FPS.

## Qué no vamos a copiar

- Nombre, iconos, capturas, textos, temas o diseño exacto.
- Keymap, macros, retícula o cualquier función de ventaja competitiva.
- Dependencia de depuración inalámbrica para funciones básicas.
- Afirmaciones de “boost” sin medición.

## Diferencias de seguridad y confianza

- Sielza será local: sin `INTERNET` en el MVP, sin analítica y sin cuentas.
- Shizuku será opcional, con estados claros, y solo para una lista cerrada de operaciones.
- Nada se aplica sin vista previa, diario previo, verificación y restauración.
- Se dirá “sin cambio detectable” cuando la medición no demuestre mejora.

## Panel Sielza seguro (propuesta futura, no MVP)

Solo después de rollback robusto y revisión de políticas:

1. Monitor de salud: RAM, temperatura, batería, estado térmico.
2. Temporizador de sesión.
3. Activar/restaurar DND con permiso del usuario.
4. Volumen y brillo rápidos (si se aprueba overlay).
5. Botón “Restaurar cambios”.

Sin keymap, sin macros y sin retícula.

## Preguntas para el usuario

- ¿Qué te gustó exactamente: el panel, el aspecto, la lista de juegos o alguna función concreta?
- ¿Lo quieres como inspiración visual o quieres una función específica?
- ¿Aceptas que keymap/macro/retícula queden fuera por riesgo de términos y de seguridad?
