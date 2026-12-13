# EX-23: eventos, decisiones y consecuencias (diseño corto)

Fecha: 12 de diciembre de 2026. Gerzon pidió avanzar; las decisiones de la tabla son de implementación y revisables.

| Tema | Elegido | Alternativa y por qué no |
| --- | --- | --- |
| Escenario | Archivo JSON versionado, cargado al iniciar | En la base de datos: exige un editor o migraciones por cada cambio de texto |
| Marcas | Se calculan desde las decisiones y no se muestran (la pantalla es compartida) | Guardarlas: podrían contradecir las decisiones |
| "Cambia el estado" | Avanza el evento, varía según las marcas y al final pasa a `PLAN` | Indicadores de negocio: el escenario no los define |
| Consecuencia | La API la entrega solo después de guardar la decisión | Enviar todo el escenario al navegador: la revela antes (amenaza A9) |
| Corregir una decisión | No se puede | Permitirlo: cambiaría eventos ya jugados |

## Fuera de alcance
Retomar tras recargar (EX-28), guion en pantalla (EX-26) y plan (EX-24, EX-25).
