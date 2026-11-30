# Ajustes dentro del juego y archivos modificados

## Regla principal

Sielza **no** acepta ni usa:

- DLLs inyectadas en emuladores.
- APKs modificadas de Free Fire.
- Packs de texturas, “cartoon”, “smooth” o similares.
- Archivos que reemplacen recursos del juego.
- Macros, keymaps o automatización.
- Cualquier método que modifique el juego o dé ventaja competitiva.

Aunque en PC exista un DLL que se mete en un emulador, eso es modificación del juego a nivel de Windows/emulador. En Android no aplica y no se va a integrar.

## Por qué no

- Viola los términos del juego y puede provocar ban.
- Puede contener malware; una DLL o APK modificada no es confiable.
- Rompe la regla del proyecto: real, medible y reversible.
- No es reversible de forma segura.
- No se puede medir con honestidad.

**No me pases el archivo.** No lo voy a usar ni a integrar. Si es una captura del efecto visual, se puede mirar solo como referencia, pero no se copia ni se implementa.

## Qué sí puede hacer Sielza

1. Detectar si el teléfono es gama baja, media o alta.
2. Reducir sus **propios** efectos en gama baja.
3. Mostrar recomendaciones para que tú cambies los ajustes **dentro de Free Fire**.
4. Medir RAM, temperatura, batería y estado térmico.
5. Activar/restaurar DND con tu permiso.
6. Guiar al modo juego del fabricante si existe.
7. Decir “sin cambio detectable” cuando no haya mejora real.

## Recomendaciones por gama

### Gama baja

- Calidad gráfica: la más baja o “Suave”.
- FPS del juego: estándar; subir solo si se mantiene estable.
- Brillo: medio.
- Cerrar apps en segundo plano.
- Activar modo juego del fabricante si existe.

### Gama media

- Calidad gráfica: estándar o equilibrada.
- FPS: alto solo si la temperatura se mantiene estable.
- Brillo: medio.

### Gama alta

- Calidad gráfica: alta o ultra, vigilando temperatura.
- FPS: el máximo estable que permita el juego.
- No se promete 120/144; depende del juego y del panel.

## Lo que la app no puede hacer

- Cambiar texturas del juego.
- Inyectar archivos.
- Modificar la sensibilidad dentro del juego.
- Aumentar la tasa de muestreo táctil por API pública.
- Garantizar más FPS.
- Garantizar “cero delay”.

## Medición honesta

Cada recomendación debe probarse con `docs/MEDICION.md`: misma sesión, misma temperatura inicial, mismas condiciones. Si no supera la variabilidad, se informa “sin cambio detectable”.
