# Matriz de compatibilidad inicial

Estado preliminary basado en 52 respuestas. No sustituye detección real en la app.

## Familias prioritarias

| Familia | Ejemplos | RAM común | Android común | Prioridad |
|---|---|---:|---|---|
| Samsung A baja/media | A03, A05, A06, A07, A12, A15, A16, A17, A20, A25, A26 | 2-8 GB | 10-15 | Alta |
| Infinix baja/media | Hot 12, Hot 50i, Hot 50 5G, Hot 60i 5G, Hot 60 Pro, Note 30 Pro, GT 30 Pro | 3-8 GB | 13-15 | Alta |
| Tecno | Spark Go 2024, Spark 40C, Pard 7 | 2-8 GB | 8-14 | Alta |
| Redmi/Poco | Redmi A5, Redmi 13C, Note 11/14/15, Poco C75, Poco X7 Pro | 3-8 GB | 13-15 | Alta |
| Honor | X7c, X7d, X8b, Magic 5 Lite | 4-8 GB | 13-15 | Media |
| Motorola/Oppo/Realme/ZTE/Vivo | Edge 40 Neo, A78 5G, C35, Blade A55, Y22s | 4-8 GB | 10-15 | Media |

## Capacidades a detectar

- RAM total y disponible aproximada.
- API level y versión Android.
- Marca/modelo (`Build.MANUFACTURER`, `Build.MODEL`, `Build.DEVICE`).
- Refresh rate soportados (`DisplayManager.getSupportedRefreshRates`).
- Estado de Shizuku.
- Paquetes instalados:
  - Free Fire: `com.dts.freefireth`
  - Free Fire Max: `com.dts.freefiremax`
- Estado térmico/batería si el dispositivo lo expone.

## Reglas

- Si el dispositivo es gama baja (RAM <= 4 GB): perfil Rendimiento por defecto.
- Si el dispositivo no expone refresh rates múltiples: ocultar opción de Hz.
- Si Shizuku no está activo: permitir solo funciones básicas y explicar cómo activarlo.
- Si Free Fire/FF Max no está instalado: ocultar perfiles de juego o marcar no disponible.
- Si el modelo no está en la matriz: usar detección por capacidades, no bloquear.
