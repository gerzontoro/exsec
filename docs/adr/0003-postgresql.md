# ADR 0003: PostgreSQL en Neon, con migraciones Flyway

Fecha: 3 de diciembre de 2026. Estado: aceptada.

## Contexto
Los datos son relacionales (ejercicio, roles, decisiones, tareas; ver el modelo de datos) y deben conservarse para retomar un ejercicio.

## Decisión
PostgreSQL alojado en Neon, esquema versionado con Flyway y pruebas con Testcontainers.

## Alternativas
- **Base gratuita de Render:** expira a los 30 días de creada.
- **H2 o SQLite en el contenedor:** en Render gratuito los archivos locales se pierden al suspenderse el servicio.
- **Base documental:** las reglas de unicidad y las relaciones se expresan de forma más directa en SQL.

## Consecuencias
- Restricciones en la base y entorno de pruebas con el mismo motor.
- Dos proveedores y una cadena de conexión secreta, que va en variables de entorno y nunca en el repositorio.
- Plan gratuito de Neon: 1 GB por proyecto, 100 horas de cómputo (CU) al mes y suspensión tras 5 minutos de inactividad, por lo que la primera consulta puede tardar más.

## Revisar si
Se superan los límites del plan gratuito.

## Fuentes
[Neon: límites del plan gratuito](https://neon.com/faqs/free-plan-limits-and-quotas) y [Render: plan gratuito](https://render.com/docs/free), consultadas el 3 de diciembre de 2026.
