# Investigación: Root temporal / módulos de alto refresco / FPS

**Proyecto:** Sielza Android Optimizer  
**Fecha:** 2026-11-30  
**Estado:** Investigación documental. **No autoriza integración en Sielza.**  
**Regla:** Esta tarea es exclusivamente de investigación y documentación. No se integran exploits, no se ejecuta DirtyFrag, no se implementa CVE, no se obtiene root no autorizado, no se instalan módulos de terceros automáticamente, no se suplanta el modelo del dispositivo y no se evaden restricciones/antitrampas de juegos.

## Resumen ejecutivo

| Hallazgo | Clasificación | Nota |
|---|---|---|
| KernelSU (GKI, modo integrado) | VERIFICADO (existencia) / NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES | Requiere soporte de kernel/GKI, boot image o integración del fabricante; no es “temporal” seguro para usuarios finales de Sielza. |
| KernelSU LKM | VERIFICADO (existencia) / RIESGOSO / NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES | Depende de GKI/KMI compatible; puede requerir desbloqueo/entorno compatible; no apto para flujo automático en Sielza. |
| DFRoot / DirtyFrag / CVE-2026-43284 | NO VERIFICADO por pruebas propias / RIESGOSO / NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES | Reportado públicamente como exploit de kernel para obtener privilegios/root temporal. Alto riesgo de inestabilidad, seguridad, bloqueo, pérdida de soporte y violación de reglas del proyecto. |
| Módulos “120/144 FPS” | NO VERIFICADO / RIESGOSO / NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES | Su efecto real depende de dispositivo, pantalla, juego, política del juego y método usado. Muchos confunden Hz con FPS o usan métodos incompatibles con las reglas de Sielza. |
| Modificación de propiedades/modelo del dispositivo | RIESGOSO / NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES | Puede violar términos del juego, romper compatibilidad, afectar OTA/seguridad y no garantiza FPS reales. |
| Detectar Hz de pantalla disponibles (solo lectura) | VERIFICADO | Android expone modos de refresco soportados; Sielza ya lo lee. |
| Prometer 120/144 FPS por cambiar Hz o propiedades | NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES | Falso/incomprobable en general. |

## 1. Diferencias conceptuales

### KernelSU
- **Qué es:** solución de root basada en kernel para Android, principalmente orientada a dispositivos GKI.
- **Modelo:** componente en kernel/boot + app de gestión. No es un simple toggle temporal dentro de una app normal.
- **Requisitos típicos:** compatibilidad con kernel/GKI, método de instalación acorde al dispositivo (boot/init_boot/LKM según caso), y normalmente un entorno de modificación de arranque que puede implicar desbloqueo o soporte específico.
- **Reversibilidad:** depende del método de instalación. Puede ser reversible si se restaura imagen original, pero no es una garantía universal para todos los dispositivos/usuarios.
- **Riesgo:** medio/alto según dispositivo y método (bootloop, incompatibilidad, pérdida de integridad, problemas OTA, soporte).
- **Clasificación:** VERIFICADO (existencia y propósito general) / NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES.

### KernelSU LKM
- **Qué es:** modalidad de carga como módulo de kernel (Loadable Kernel Module) en escenarios compatibles.
- **Requisitos típicos:** dispositivo/kernel compatible (comúnmente GKI 2.0/KMI compatible), artefactos correctos para la versión de kernel, y entorno que permita la carga.
- **Reversibilidad:** potencialmente mejor que parche permanente en algunos escenarios, pero **no equivale a “seguro y reversible siempre”**. Depende del kernel, SELinux, firma/integridad, y del estado del dispositivo.
- **Riesgo:** alto si se automatiza o se usa en dispositivos no verificados; puede causar inestabilidad o fallos de arranque.
- **Clasificación:** VERIFICADO (existencia) / RIESGOSO / NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES.

### DFRoot / DirtyFrag / CVE-2026-43284
- **Qué es (según reportes públicos):** familia de herramientas/exploit que afirman usar una primitiva de escritura en page cache del kernel Linux/Android para escalar privilegios/cargar componentes con privilegios elevados.
- **Estado de verificación en Sielza:** **NO VERIFICADO** por pruebas propias. No se ejecutó, no se probó, no se auditó código, no se validó compatibilidad.
- **Requisitos reportados:** varían por herramienta/dispositivo/kernel/parche de seguridad. No se documentan aquí pasos operativos.
- **Riesgos:**
  - Inestabilidad del kernel, cuelgues, reinicios, bootloop.
  - Exposición de seguridad grave al ejecutar código no auditado con privilegios altos.
  - Pérdida de garantías/soporte, problemas con integridad del dispositivo.
  - Posible incompatibilidad con parches de seguridad.
  - Riesgo legal/política si se usa para evadir restricciones de apps/juegos.
- **Reversibilidad real:** incierta. “Temporal” no significa limpio ni seguro; puede dejar efectos secundarios, inestabilidad o requerir reinicio/reflasheo.
- **Clasificación:** NO VERIFICADO / RIESGOSO / NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES.

### Módulos de configuración de FPS (120/144)
- **Qué afirman:** desbloquear o forzar modos de FPS altos en ciertos juegos/dispositivos.
- **Qué hay que comprobar:**
  - Fuente y mantenimiento (repositorio original, autor, commits, issues).
  - Compatibilidad exacta con dispositivo, versión Android, kernel, ROM y versión del juego.
  - Qué cambia realmente: ¿Hz de pantalla, configuración del juego, propiedades del sistema, spoofing de dispositivo, hooks/inyección?
  - Si requiere root/Magisk/KernelSU/exploit.
  - Si viola ToS del juego o mecanismos antitrampas.
  - Si el efecto es FPS real medido o solo etiqueta/opción visible.
- **Conclusión para Sielza:** no presentar como funcional por tutoriales. Sin auditoría y medición reproducible, queda NO VERIFICADO.
- **Clasificación:** NO VERIFICADO / RIESGOSO / NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES.

### Modificación de propiedades del dispositivo / suplantación de modelo
- **Ejemplos de riesgo:** cambiar propiedades para aparentar otro dispositivo.
- **Por qué no:** puede violar políticas del juego, romper servicios, afectar actualizaciones, crear expectativas falsas y no producir FPS reales. Además contradice las reglas del proyecto.
- **Clasificación:** RIESGOSO / NO IMPLEMENTABLE BAJO LAS REGLAS ACTUALES.

## 2. Compatibilidad, kernel, Android y parches

| Factor | Por qué importa | Estado para Sielza |
|---|---|---|
| Versión Android | APIs, particiones boot/init_boot, comportamiento de display/shell. | VERIFICADO: Sielza detecta API y capacidades. |
| GKI / versión de kernel | Determina viabilidad de LKM/módulos de kernel. | NO VERIFICADO por dispositivo en campo; no se usa para root. |
| Parche de seguridad | Puede cerrar vulnerabilidades; también cambia compatibilidad de exploits. | RIESGOSO confiar en exploits; no se evalúan. |
| Bootloader/desbloqueo | Muchos métodos de root/modificación lo requieren. | NO IMPLEMENTABLE: fuera del alcance seguro de Sielza. |
| Integridad/SELinux/verified boot | Puede bloquear o hacer inestable la carga de módulos. | RIESGOSO. |
| Fabricante/ROM | Comportamiento distinto en wm/display/thermal/refresh. | VERIFICADO como riesgo general; Sielza decide por capacidades. |

## 3. Hz de pantalla vs FPS reales

- **Hz de pantalla:** cuántas veces por segundo la pantalla puede refrescar la imagen. Es una capacidad/modo de pantalla.
- **FPS del juego:** cuántos cuadros genera el motor del juego. Depende de GPU/CPU, carga, temperatura, throttling, escena, versión del juego y límites internos.
- **Relación:** 120 Hz solo permite *mostrar* hasta 120 cuadros si el juego los produce y la cadena de presentación lo permite. No los crea.
- **Regla Sielza:** mostrar Hz disponibles detectados es válido. Prometer 120/144 FPS es inválido.

## 4. Criterios de aceptación para cualquier investigación futura

Una técnica solo podría pasar a “evaluación controlada” si cumple **todo**:

1. Fuente oficial/auditable y legal.
2. Sin exploit, sin CVE weaponizado, sin bypass antitrampas, sin spoofing.
3. Reversible de forma comprobada en dispositivo de laboratorio.
4. Compatible con la versión Android/kernel/parche del dispositivo.
5. Medición antes/después con metodología clara.
6. Sin modificar archivos del juego.
7. Aprobación de políticas/legales del proyecto.

Hoy, las opciones de root temporal/exploit investigadas **no cumplen** estos criterios para Sielza.

## 5. Recomendación para Sielza

- Mantener Sielza en modo **sin root**.
- Ofrecer solo lectura de capacidades (Hz, resolución lógica, densidad, RAM, térmico).
- Cualquier cambio de sistema real: solo vía mecanismo soportado (ej. Shizuku/ADB), con confirmación, transacción, rollback verificado y dispositivo de laboratorio.
- No integrar ni automatizar módulos/root temporal/exploits.
- No suplantar modelo de dispositivo ni tocar propiedades para desbloquear FPS.

## 6. Fuentes consultadas (alto nivel)

- KernelSU - documentación oficial: https://kernelsu.org/  
- KernelSU - guía de instalación: https://kernelsu.org/guide/installation.html  
- KernelSU - repositorio: https://github.com/tiann/KernelSU  
- KernelSU-Next - repositorio: https://github.com/KernelSU-Next/KernelSU-Next  
- Reportes públicos de DFRoot/DirtyFrag/CVE-2026-43284 (consultados solo para clasificación de riesgo; no se reprodujeron instrucciones):  
  - https://github.com/diabl0w/DFRoot  
  - https://github.com/polygraphene/DFReroot  
  - Discusiones públicas en foros de seguridad/Linux/Android (no verificadas por pruebas propias).

> Nota: La presencia de un repositorio público no implica seguridad, legalidad, compatibilidad ni idoneidad para Sielza. No se probó ningún exploit ni herramienta de root durante esta investigación.
