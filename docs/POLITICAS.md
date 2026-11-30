# Políticas y cumplimiento

Estado: checklist inicial basado en revisión de Claude Tanda 1. Pendiente de aprobación del usuario.

## Distribución

Decisión recomendada para MVP: **APK directo / beta cerrada**, no Google Play todavía.

Razón:
- Evita fricción inicial con permisos sensibles.
- Permite validar funciones avanzadas antes de publicar.
- Mantiene claridad sobre qué se prueba.

## Google Play

Si se publica en Play Store, revisar antes:

- `SYSTEM_ALERT_WINDOW` para overlays.
- `QUERY_ALL_PACKAGES`: evitar; usar `<queries>` concreto.
- Permisos de notificación y servicios en primer plano.
- Declaración de permisos sensibles.
- Afirmaciones de rendimiento: prohibido prometer FPS universales.
- Data Safety section.

## Términos de Free Fire / Free Fire Max

Estado: no verificados. Bloqueos preventivos:

- No modificar juego.
- No inyectar archivos/configuración.
- No overlay de mira/retícula.
- No generador automático de sensibilidad dentro del juego.
- No prometer ventaja competitiva.

## Funciones por estado político

| Función | Estado |
|---|---|
| Diagnóstico local | Permitido |
| Monitor de salud local | Permitido |
| DND reversible con permiso usuario | Permitido con revisión |
| Shizuku acciones cerradas | APK directo; revisar antes de Play |
| Overlay FPS | Bloqueado hasta revisión |
| Resolución menor manteniendo proporción | Experimental con rollback |
| Resolución estirada para ventaja en Free Fire | Bloqueada |
| Retícula | Bloqueada |
| Sensibilidad | Bloqueada hasta revisión |
| Root/exploits | Descartado |

## Responsable

Pendiente: definir quién aprueba políticas y con qué fuente oficial.

## Pendiente

- Revisar términos oficiales del juego.
- Revisar políticas de Play si se decide publicar.
- Registrar decisiones por versión del proyecto.
