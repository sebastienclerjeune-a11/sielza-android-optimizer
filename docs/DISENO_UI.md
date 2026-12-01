# Diseño de interfaz — futurista, legible y ligero

Objetivo: que Sielza se vea futurista y cuidado sin sacrificar rendimiento en gama baja. Nada de prometer 120 FPS: la UI se anima a la tasa que soporte el dispositivo.

## Dirección visual

- **Estilo:** HUD futurista, oscuro, con acentos neón y números tipo instrumento.
- **Sensación:** tecnología de diagnóstico, no videojuego de combate.
- **Regla:** el brillo y las animaciones no deben tapar la información.

## Paleta propuesta

| Token | Color | Uso |
|---|---|---|
| `bg` | `#05070F` | Fondo principal |
| `surface` | `#0B1020` | Tarjetas |
| `surfaceHigh` | `#121A30` | Tarjetas elevadas |
| `primary` | `#00E5FF` | Acento principal, gauges |
| `secondary` | `#7C4DFF` | Acento secundario |
| `success` | `#B6FF3B` | Estado disponible |
| `warning` | `#FFB020` | Experimental |
| `danger` | `#FF4D6D` | Alto riesgo |
| `text` | `#E6F1FF` | Texto principal |
| `textMuted` | `#8FA3BF` | Texto secundario |

## Tipografía

- Sistema sans para textos (sin fuente extra en el MVP).
- **Monoespaciada** para métricas: RAM, temperatura, Hz, resolución.
- Números grandes y alineados; evitar fuentes decorativas que reduzcan legibilidad.

## Componentes

1. **Header HUD:** nombre del dispositivo, Android/API y estado general.
2. **Chips de estado:** Disponible / Experimental / Bloqueado / Sin Shizuku.
3. **Gauges:** RAM y temperatura con arco simple dibujado en Canvas.
4. **Tarjetas de acción:** nombre, qué cambia, riesgo, medición y reversión.
5. **Panel de plan:** incluidas y omitidas con motivo.
6. **Historial:** línea de tiempo con restaurar.
7. **Fondo:** gradiente oscuro + rejilla sutil estática. Sin blur pesado.

## Movimiento

- Duraciones de 150–250 ms.
- Una sola animación de acento a la vez.
- `AnimatedVisibility` y `animateFloatAsState` antes que animaciones infinitas.
- Respetar la escala de animación del sistema.
- En gama baja: priorizar estático y transiciones cortas.
- No prometer 120 FPS; medir el rendimiento real.

## Overlay (futuro, no MVP)

- Requiere `SYSTEM_ALERT_WINDOW` y revisión de políticas.
- Debe ser compacto: temperatura, RAM, batería y botón de restaurar.
- Sin retícula, sin keymap y sin macros.
- Si el dispositivo no lo permite, la app sigue funcionando sin overlay.

## Música (opcional)

- Solo en menús, nunca durante el juego por defecto.
- Pista incluida en el APK, libre de regalías y con licencia documentada.
- Apagada por defecto; el usuario la activa.
- Se detiene al salir de la app.
- Sin streaming ni `INTERNET` en el MVP.
- No usar música de Free Fire ni de GG Game Space.

## Qué evitar

- Copiar nombre, iconos, capturas o diseño de GG Game Space.
- Contadores de FPS falsos o “boosters” sin medición.
- Neón excesivo, blur global o sombras grandes en gama baja.
- Autoplay de música.
- Overlay que tape controles del juego.

## Flujo de IAs recomendado

1. **Gemini / generador de imágenes:** moodboard y referencias visuales.
2. **Claude:** sistema de diseño, tokens y especificación de componentes Compose.
3. **Codex o Claude:** implementación de pantallas y animaciones.
4. **OpenCode:** integración, build, tests y revisión de reglas.
5. **Goose:** validación de términos prohibidos y checklist.
6. **LM Studio:** apoyo offline para dudas de Compose/Kotlin.

## Pendiente

- Elegir paleta definitiva con el usuario.
- Definir si la música será solo menú o también perfil.
- Crear mockup antes de tocar la UI real.
- Probar animaciones en un dispositivo de 4 GB o menos.

## Resolution Lab (Tanda 18)

- **Ubicación:** pestaña `Lab` en la barra inferior (5 pestañas).
- **Estética:** misma identidad Gaming Premium (HudCard, cyan/violeta, chips de estado, tipografía clara).
- **Bloques:** estado actual, relación de aspecto, densidad, refresco; selector de modo (Original/Reducida/Estirada/DPI); opciones con compatibilidad; preview; gate de seguridad; Hz vs FPS; guía BlueStacks.
- **Seguridad visible:** dispositivo de pruebas protegido, Shizuku requerido, rollback verificado requerido, sin aplicación real hasta cumplir gates.
- **Estirada:** solo estudio experimental, bloqueada, con advertencia de deformación/corte y sin promesa de ventaja competitiva.
- **BlueStacks:** guía informativa manual; Sielza no controla Windows/BlueStacks.

## Detección dinámica en Lab (Tanda 19)

- **Sin defaults ajenos:** ninguna resolución de otro dispositivo aparece como valor de producción; los números concretos solo están en tests.
- **Bloque “Pantalla detectada”:** muestra por separado A · modo activo, B · ventana de la app, C · área de contenido, D · panel nativo; densidad lógica, Hz activos y modos compatibles con “No disponible” cuando corresponda.
- **Origen visible:** la tarjeta indica si la base del Laboratorio viene del modo activo o de la ventana lógica, para no presentar una como la otra.
- **Volver a detectar:** botón en la cabecera del Lab; al pulsarse se refrescan snapshot, capacidades, plan, tier, perfiles, recomendaciones y opciones, y se descarta la selección anterior. También se detecta al reanudar la app.
- **Opciones dinámicas:** reducidas con el mismo factor para ancho y alto; estirada etiquetada como cambio de relación de aspecto y bloqueada, con advertencia de deformación/corte y sin promesa de ventaja.
- **Seguridad:** bloqueo “No disponible / bloqueado” mientras no haya Shizuku enlazado y rollback verificado; no se aplica ningún cambio real.

## Estado de implementación (Tanda 16)

La UI descrita aquí ya está implementada en Compose:

- Fondo HUD con gradiente y rejilla (`HudBackground`).
- Paleta cyan/violeta sobre fondo oscuro (`Theme.kt`).
- Navegación por pestañas: Inicio · Monitor · Juegos · Lab · Historial (Lab agregado en Tanda 18).
- Anillo grande de RAM y tarjetas de métricas.
- Tarjetas de acción, chips de estado e historial.
- Movimiento reducido aplicado al fondo y al anillo.

Referencias visuales del usuario: Game Turbo, un booster con modo “SPACE” y GG Space. Se copia el **género visual**, nunca nombre, iconos ni funciones de ventaja competitiva.

Pendiente real: maqueta por IA de imágenes (el generador falló con “Invalid credential”) y una nueva revisión con el usuario sobre el APK instalado.

## Hub de Laboratorio (Tanda 20)

- **Navegación:** se conservan las 5 pestañas inferiores (Inicio · Monitor · Juegos · Lab · Historial). Dentro de Lab, un selector horizontal de chips permite entrar a Resolución, Display, Kernel, Apps, Ligero, Brevent y Shizuku. Así se evitan 8 pestañas compactadas en pantallas de baja gama.
- **Selector de base:** en Resolución, chips con cada configuración detectada en el equipo. La etiqueta indica origen (modo activo, ventana lógica o modo compatible). Elegir una base cambia solo las opciones calculadas.
- **Display Booster:** tarjeta de Hz activo/compatibles, líneas de modo con su resolución, estado de ahorro de energía, nota del fabricante, guía de ajustes oficiales y bloqueo visible de cambios de Hz. Nunca muestra "120/144 FPS garantizados".
- **Kernel Lab:** panel de solo lectura con kernel, ABI, núcleos, térmico, memoria y gobernador; "No disponible" cuando Android no expone el dato. Sin controles de escritura.
- **Bloatware Manager:** resumen A/B/C/D, inventario parcial con nombre/paquete/versión/fabricante/riesgo/restauración. Tarjeta roja explicando que la desactivación está bloqueada mientras no haya listas verificadas por firmware.
- **Ligero:** launcher detectado y acceso a apps predeterminadas; recomendaciones por RAM. Ningún botón mata procesos.
- **Brevent:** detección, efecto en notificaciones/sincronización, depuración USB/inalámbrica y sitio oficial como texto. Sin comandos internos ni lista peligrosa.
- **Shizuku:** estado del paquete, catálogo permitido de solo lectura y bloqueos explícitos. Sin campo de texto libre.
- **Juegos:** tarjeta de preparación previa con 7 pasos, chips "Revisar"/"Informativo", registro local y acceso al permiso de notificaciones. No se toca el juego.
- **Historial:** matriz de 15 funciones con los estados `Implementada y probada`, `Implementada parcialmente`, `Experimental`, `Bloqueada` y `Pendiente`.
- **Estilo admitido:** inspiración de dashboard gaming oscuro cian/violeta, gradientes discretos, microbarras y chip de estado; no se copiaron valores de la imagen de referencia ni de otro dispositivo.
- **Rendimiento:** los chips usan `horizontalScroll` sin animaciones infinitas; `MotionLevel.REDUCED` sigue aplicando movimiento reducido en el fondo y el anillo.
