# EX-21: iniciar ejercicio y asignar roles (diseño corto)

Fecha: 12 de diciembre de 2026. Estado: aprobado por Gerzon.

## Intención
El facilitador inicia un ejercicio. No puede comenzar si falta uno de los tres roles (dueño o gerente, operaciones, encargado de TI). Es la primera escritura de la aplicación en las tablas `exercise` y `participant`.

## Alcance
- Incluye: pantalla "Nuevo ejercicio" con los tres roles, ruta que valida y crea el ejercicio, pruebas y documentación.
- No incluye: nombres de participantes (el modelo de datos guarda solo el rol), ficha (EX-22), eventos con decisiones (EX-23), retomar un ejercicio (EX-28).

## Opciones
| Opción | Cómo funciona | A cambio |
| --- | --- | --- |
| **A (elegida)** | Una solicitud valida los tres roles y crea ejercicio y participantes en una transacción | Si se recarga antes de comenzar, se marcan de nuevo las casillas |
| B | Borrador, asignación de roles y luego inicio | Más rutas, estados y pruebas, sin beneficio en una sola pantalla |

Se eligió A porque la regla se valida en el servidor y nunca queda un ejercicio a medias.

## Diseño
- `POST /api/exercises` con `{"roles":["OWNER","OPERATIONS","IT"]}`. Exige sesión y token CSRF.
- 201 con `id`, `status`, `currentStep` y `roles`. 400 con `missingRoles` si falta alguno.
- Estado inicial `IN_PROGRESS`, paso `SHEET`. Escenario `distribuidora`, versión `3`. Sin migración nueva.
- Al comenzar se muestra el evento 1, como hoy, hasta que EX-22 agregue la ficha.
