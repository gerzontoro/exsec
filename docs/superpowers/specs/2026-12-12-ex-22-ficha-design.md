# EX-22: ficha de emergencia (diseño corto)

Fecha: 12 de diciembre de 2026. Gerzon aprobó la versión mínima; los detalles de la tabla son decisiones de implementación, revisables.

## Intención
Antes del primer evento, el equipo completa la ficha. Se guarda y los datos sin definir quedan marcados como pendientes, para usarlos en el plan (EX-25).

## Decisiones
| Tema | Elegido | Alternativa y por qué no |
| --- | --- | --- |
| Campos | 19 textos, uno por fila de la ficha | Nombre y teléfono separados o listas Sí/No: más campos y validaciones sin un uso todavía |
| Guardado | Un botón que reemplaza la ficha completa | Guardado automático por campo: más solicitudes y estados. Riesgo aceptado: si se recarga antes de guardar, se pierde lo escrito |
| Pendiente | Vacío o "NO DEFINIDO", guardado como `null` | Guardar el texto "NO DEFINIDO": obligaría a comparar textos después |

## Fuera de alcance
Volver a cargar la ficha tras recargar la página (EX-28) y mostrar los pendientes en el plan (EX-25).
