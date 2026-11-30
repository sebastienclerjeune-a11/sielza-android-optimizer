# Catálogo de acciones

Este documento será la fuente de verdad de todas las acciones que puede aplicar la app.  
Estado inicial: borrador basado en la revisión de Claude Tanda 1. Ninguna acción real se implementa hasta pasar los gates.

## Formato obligatorio

Toda acción debe tener:

- Nombre claro.
- Qué cambia exactamente.
- Por qué ayuda.
- Permisos necesarios.
- Compatibilidad: Android, modelo/RAM, Shizuku/ADB.
- Riesgo: bajo/medio/alto.
- Medición antes/después.
- Cómo revertir.
- Estado: segura, avanzada, experimental, descartada.

---

## A01 - DND reversible durante sesión de juego

- **Estado:** segura, pendiente de implementación.
- **Qué cambia:** filtro de interrupciones del sistema mientras dure la sesión.
- **Por qué ayuda:** reduce notificaciones que interrumpen el juego.
- **Permisos:** acceso a política de notificaciones concedido por el usuario en Ajustes.
- **Compatibilidad:** Android 13-15 como soporte MVP; requiere permiso especial.
- **Riesgo:** medio si no se restaura correctamente; bajo con diario y restauración.
- **Medición:** número de interrupciones bloqueadas, duración de sesión, confirmación de restauración.
- **Reversión:** guardar filtro anterior y restaurarlo al terminar.
- **Rollback:** obligatorio antes de aplicar.

## A02 - Monitor de salud sin Shizuku

- **Estado:** segura, pendiente de implementación completa.
- **Qué cambia:** no cambia ajustes; solo mide.
- **Por qué ayuda:** permite mostrar calentamiento, RAM baja y estado del dispositivo.
- **Permisos:** ninguno sensible para RAM/batería; APIs térmicas según Android.
- **Compatibilidad:** según API disponible.
- **Riesgo:** bajo; el muestreo consume recursos.
- **Medición:** RAM disponible, temperatura de batería, estado térmico, batería.
- **Reversión:** no aplica.
- **Rollback:** no aplica.

## A03 - Escala de animaciones del sistema

- **Estado:** avanzada, pendiente de spike.
- **Qué cambia:** escalas de animación de ventana/transición.
- **Por qué ayuda:** mejora fluidez percibida en gama baja; no aumenta FPS del juego.
- **Permisos:** Shizuku/ADB o permiso de ajustes seguros.
- **Compatibilidad:** a verificar por modelo/Android.
- **Riesgo:** bajo-medio.
- **Medición:** fluidez percibida y latencia de UI, no FPS del juego.
- **Reversión:** guardar valores previos y restaurar.
- **Rollback:** obligatorio.

## A04 - Cambio de tasa de refresco

- **Estado:** experimental, bloqueado hasta spike.
- **Qué cambia:** modo de pantalla entre los soportados.
- **Por qué ayuda:** puede mejorar fluidez si el dispositivo lo respeta.
- **Permisos:** Shizuku/ADB para cambio a nivel sistema; APIs de ventana para solicitudes limitadas.
- **Compatibilidad:** solo modos de `Display.getSupportedModes()`.
- **Riesgo:** medio; aumenta consumo/calor.
- **Medición:** modo real activo reportado por el sistema, temperatura y batería.
- **Reversión:** volver al modo anterior.
- **Rollback:** obligatorio. Nunca prometer 120/144 FPS.

## A05 - FPS/frame time de otro juego

- **Estado:** experimental, requiere spike técnico.
- **Qué cambia:** no cambia ajustes; intenta medir rendimiento del juego.
- **Por qué ayuda:** valida optimizaciones reales.
- **Permisos:** Shizuku/shell, según la vía disponible.
- **Compatibilidad:** depende de Android y OEM.
- **Riesgo:** medio por consumo del monitor y fiabilidad dudosa.
- **Medición:** frame time mediana/p95; siempre etiquetado estimado.
- **Reversión:** no aplica.
- **Rollback:** no aplica.

## A06 - Limpiar caché segura

- **Estado:** experimental, fuera del MVP.
- **Qué cambia:** caché, nunca datos del usuario.
- **Por qué ayuda:** puede liberar espacio.
- **Permisos:** elevados para apps de terceros.
- **Compatibilidad:** limitada.
- **Riesgo:** medio; efecto temporal y puede empeorar cargas posteriores.
- **Medición:** espacio liberado y efecto en carga.
- **Reversión:** imposible recuperar caché borrada; por eso no entra al MVP.
- **Rollback:** no apto sin confirmación explícita.

## A07 - Cambio de resolución/densidad (experimental)

- **Estado:** experimental; **bloqueado** hasta tener rollback probado y revisión de políticas.
- **Qué cambia:** el tamaño lógico de pantalla y/o la densidad mediante `wm size` / `wm density` con Shizuku/ADB. No cambia la resolución física del panel.
- **Por qué ayuda:** una resolución menor puede reducir carga gráfica y calor. **No garantiza más FPS** y puede empeorar la legibilidad.
- **Permisos:** Shizuku/ADB, confirmación explícita del usuario y mecanismo de recuperación.
- **Compatibilidad:** solo presets dentro de límites seguros; depende del fabricante y de la versión de Android.
- **Riesgo:** alto. Una resolución o densidad incorrecta puede dejar la interfaz ilegible o inutilizable.
- **Medición:** resolución activa reportada por el sistema, legibilidad, temperatura, batería y frame time si está disponible.
- **Reversión:** `wm size reset` y `wm density reset`; botón de emergencia y comando ADB documentado.
- **Rollback:** obligatorio. Debe existir cuenta atrás con auto-reversión antes de habilitarlo.
- **Modo “estirado”:** aspect ratio distinto del nativo. Puede deformar o dejar barras, depende del OEM/juego, y puede considerarse ventaja competitiva. **Bloqueado** hasta revisión de términos del juego.

---

## Funciones descartadas

- Root temporal universal, exploits.
- Modificar juego o archivos internos.
- Retícula/mira superpuesta.
- Aumentar FPS universal.
- Limpiadores de RAM que matan procesos.
- Bloatware sin lista blanca.
- build.prop/kernel/gobernadores.
