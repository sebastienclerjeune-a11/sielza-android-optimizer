### 1. Crítica concreta del HUD actual

**Lo que funciona bien:**
* **Base cromática legible:** [Theme.kt](file:///C:/Users/Sebastian/Documents/Default%20Project/sielza-android-optimizer/android/app/src/main/java/com/sielza/optimizer/android/ui/theme/Theme.kt) define un fondo oscuro profundo (`background` `#05070F`), superficies diferenciadas (`surface` `#0B1020`, `surfaceVariant` `#121A30`) y buen contraste con el cian `primary` (`#00E5FF`).
* **Componentes sobrios y conscientes del hardware:** [MetricGauge.kt](file:///C:/Users/Sebastian/Documents/Default%20Project/sielza-android-optimizer/android/app/src/main/java/com/sielza/optimizer/android/ui/components/MetricGauge.kt) incluye `semantics` accesible y desactiva la transición `tween` de 200 ms cuando `MotionLevel.REDUCED` está activo en [PerformanceTier.kt](file:///C:/Users/Sebastian/Documents/Default%20Project/sielza-android-optimizer/android/app/src/main/java/com/sielza/optimizer/android/domain/PerformanceTier.kt). [StatusChip.kt](file:///C:/Users/Sebastian/Documents/Default%20Project/sielza-android-optimizer/android/app/src/main/java/com/sielza/optimizer/android/ui/components/StatusChip.kt) comunica estados sin simular acciones.

**Lo que falla hoy:**
* **Muro de texto sin jerarquía:** En [MainActivity.kt](file:///C:/Users/Sebastian/Documents/Default%20Project/sielza-android-optimizer/android/app/src/main/java/com/sielza/optimizer/android/MainActivity.kt), `SielzaHomeScreen` apila 7 secciones en un único `Column` con `padding(24.dp)`, obligando a pasar 17 `InfoRow` têcnicos antes de ver los `MetricGauge` o las acciones.
* **Contenedores planos:** Ni las secciones ni `ProfileCard` usan `Surface`, bordes ni fondos diferenciados; todo flota sobre el mismo lienzo oscuro.
* **Tokens desaprovechados e inconsistentes:** `secondary` (violeta `#7C4DFF`) y `StatusState.EXPERIMENTAL` no se usan en la pantalla. Además, `RESOLUCION_PANTALLA` y `FPS_JUEGO` muestran `StatusState.BLOCKED` en rojo aunque su etiqueta dice "(experimental)".
* **Información duplicada:** RAM disponible, estado de memoria y datos têrmicos se repiten entre diagnóstico, lista textual de salud y los tres `MetricGauge`.

---

### 2. Seis mejoras visuales concretas (bajo costo para gama baja)

1. **Tarjetas planas sin elevación (`surface` + borde):** Envolver cada módulo y `ProfileCard` en `Surface` con `color = surface`, borde `1.dp` en `surfaceVariant`, `RoundedCornerShape(12.dp)` y `0.dp` de sombra/elevación (cero *overdraw* y cero `blur`).
2. **Jerarquía cian/violeta (`primary` vs `secondary`):** Reservar `primary` (`#00E5FF`) únicamente para el flujo de medición ("Iniciar medición" / "Cerrar medición") y aplicar `secondary` (`#7C4DFF` al `0.18f` de fondo o contorno) al badge de gama (`PerformanceTier`) y acciones de `ProfileCard`.
3. **Primer pantallazo accionable ("Above the fold"):** Mover la fila de 3 `MetricGauge` y el estado de `DeviceTierEvaluator` arriba del todo; colapsar los 17 `InfoRow` de diagnóstico en un bloque desplegable cerrado por defecto ("Detalles de hardware").
4. **Cifras tabulares (`tnum`) en mêtricas:** Definir una escala tipográfica compacta en `SielzaTheme` con `fontFeatureSettings = "tnum"` para `displayValue` en `MetricGauge`, valores de `InfoRow` y deltas de `HealthComparison`, evitando saltos visuales al actualizar MB o °C.
5. **Estado experimental correcto en `StatusChip`:** Mapear `RESOLUCION_PANTALLA` y `FPS_JUEGO` a `StatusState.EXPERIMENTAL` (`SielzaWarning` `#FFB020`) cuando no estên soportados por hardware/permiso, reservando `StatusState.BLOCKED` (`error`) para bloqueos estrictos del sistema.
6. **Cero animación instanciada en `MotionLevel.REDUCED` y margen compacto:** En `MetricGauge`, omitir la creación de `animateFloatAsState` si `motionLevel == MotionLevel.REDUCED` (no solo ignorar su salida) y reducir el margen lateral de `SielzaHomeScreen` de `24.dp` a `16.dp` para dar respiro a los tres arcos (`84.dp`) en pantallas de 320G��360 dp.

---

### 3. Tres errores a evitar (ni "hack" ni clon de GG Game Space)

1. **Estêtica de "cheat/booster":** Nada de brillos neón (*glow*), radares giratorios, retículas ni textos como "Turbo 120 FPS" o "Limpiar RAM al 100%".
2. **Falsas barras de progreso:** Nunca mostrar animaciones cosmêticas que finjan optimizar mientras no aplican cambios; cada mêtrica debe venir de `HealthMonitor` y su delta real en `HealthComparison`.
3. **Clon de launcher gamer:** Evitar carruseles horizontales de portadas, botones flotantes superpuestos o permisos invasivos; mantener apariencia de herramienta de diagnóstico têcnico limpia y auditable.

---

### 4. Cómo mostrar "solo recomendaciones" sin llenar la pantalla

* Encabezar la tarjeta con `StatusChip("Guía manual » No cambia el juego", StatusState.UNKNOWN)` y eliminar párrafos introductorios largos.
* Renderizar `gameRecommendations` como **tabla de 2 columnas en una línea** (`setting` en `onSurfaceVariant` a la izquierda; `value` en píldora compacta `surfaceVariant` con texto `primary` a la derecha).
* Ocultar `recommendation.why` por defecto y mostrarlo solo al tocar la fila (expansión individual en `AnimatedVisibility` desactivada si `MotionLevel.REDUCED`), manteniendo toda la lista legible en menos de un tercio de pantalla.
