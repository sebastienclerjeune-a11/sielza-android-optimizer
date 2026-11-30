# Dispositivos de prueba

Gate de Claude G2: la detección y cualquier acción real deben probarse en **al menos 3 dispositivos físicos** antes de habilitarse. "Compila" no equivale a "funciona".

## Matriz mínima requerida

| # | Familia | RAM | Android | Estado |
|---|---|---|---|---|
| 1 | Samsung Galaxy A (gama baja/media) | preferentemente 4 GB | 13, 14 o 15 | Pendiente de confirmar |
| 2 | Infinix / Tecno (gama baja) | 4 GB o menos | 13, 14 o 15 | Pendiente de confirmar |
| 3 | Redmi / Poco | 4–6 GB | 13, 14 o 15 | Pendiente de confirmar |
| 4 | Otra marca (Honor, Motorola, Oppo/Realme, ZTE, Vivo) | cualquiera | cualquier versión soportada | Opcional, recomendado |

No inventar modelos. Completar con los dispositivos reales disponibles antes de la primera acción que cambie el sistema.

## Qué registrar por dispositivo

- Marca, modelo, device/product, Android y API (salida de la pantalla de diagnóstico).
- RAM total detectada y umbral de baja memoria.
- Refresh rates devueltos por el sistema.
- ¿Coincide la RAM detectada con la RAM comercial? (Claude R9: `totalMem` suele ser menor).
- ¿Shizuku instalado? ¿Servicio activo? ¿Permiso concedido?
- ¿Free Fire / Free Fire Max instalados? ¿Versión regional?
- API térmica disponible: temperatura de batería, estado térmico, margen térmico.
- Resultado del protocolo de `docs/MEDICION.md`.

## Gate por capacidad

| Capacidad | Condición para habilitarla |
|---|---|
| Detección | Verificada en ≥3 dispositivos, con CPU/GPU/SoC pendiente de cerrar. |
| Monitor nivel 1 | Verificado en ≥3 dispositivos; registrar si la API térmica existe. |
| DND reversible | Restauración verificada en ≥3 dispositivos. |
| Animaciones / Shizuku | Spike previo y lista cerrada de operaciones validada. |
| Refresh rate | Spike previo; solo modos soportados y verificación posterior. |
| FPS/frame time de FF | Spike previo en ≥3 dispositivos; si falla, no se habilita. |

## Resultados

Pendiente. No hay dispositivos físicos conectados todavía.

Nota: el AVD local `Medium_Phone_API_37.0` no arrancó porque falta el driver de aceleración por hardware (hypervisor) en el PC. Para probar de verdad hace falta un teléfono físico por USB con depuración activada, o instalar la aceleración del emulador con permisos de administrador.

## Pendiente

- Confirmar qué teléfonos físicos tiene o puede prestar el usuario.
- Conectar por ADB y ejecutar la pantalla de diagnóstico en cada uno.
- Volcar resultados agregados aquí, sin datos personales de beta.
