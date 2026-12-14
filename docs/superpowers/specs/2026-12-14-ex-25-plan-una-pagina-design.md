# EX-25: plan de una página (diseño corto)

Fecha: 14 de diciembre de 2026.

| Tema | Elegido | Alternativa y por qué no | Quién decidió |
| --- | --- | --- | --- |
| Contenido de la hoja | Tareas (con su básico ANCI) y datos pendientes de la ficha | Agregar contactos: es alcance nuevo y obliga a limitar campos de la ficha | Gerzon |
| Largo de las tareas | Acción hasta 200 caracteres y plazo hasta 40 | Mantener 500: para caber en una página la letra baja a 8 pt | Gerzon |
| PDF | Impresión del navegador ("Guardar como PDF") | Librería de PDF en el servidor: más código y una dependencia | Claude |
| Papel | La hoja debe caber en Carta y en A4 | Ajustar a un solo tamaño | Claude |
| Pendientes | Los entrega `GET /api/exercises/{id}/plan` | Calcularlos solo en la pantalla: se perderían al retomar (EX-28) | Claude |

La medida de la maqueta: con 5 tareas y 18 pendientes, 200 y 40 caracteres caben en una página con letra de 10 pt.

## Fuera de alcance
Contactos en la hoja impresa y fecha del ejercicio.
