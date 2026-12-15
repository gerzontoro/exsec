# EX-27: preguntas antes y después (diseño corto)

Fecha: 15 de diciembre de 2026. El esquema ya existía (`survey_answer`, `exercise.who_decides_answer`): no hay migración.

| Tema | Elegido | Alternativa y por qué no |
| --- | --- | --- |
| Dónde van | Iniciales entre bienvenida y reglas; finales entre reflexión y plan (pasos 2 y 6 del guion) | Todo junto al cierre: las finales ya no mostrarían el efecto del ejercicio |
| Quién responde | El facilitador registra una grilla de 3 roles por 6 preguntas | Una pantalla por rol: más pasos para el mismo dato |
| Obligatoriedad | Las 18 respuestas de cada momento; la respuesta a "¿quién decide?" es opcional | Permitir huecos: la comparación quedaría incompleta |
| Cuándo se puede guardar | Iniciales: antes de decidir el evento 1. Finales: con los 7 eventos decididos | Sin límites: se podría "mejorar" las iniciales viendo el resultado |
| Guardado | Repetir el guardado reemplaza las 18 filas | Rechazar repetidos: un reintento por red lento daría error |
| Comparación | En el cierre, con la ficha que ya tiene la pantalla | Calcularla en el servidor: no hace falta hasta EX-28 |
| Respuesta "¿quién decide?" | Se guarda en `exercise.who_decides_answer`; texto recortado y vacío = NO DEFINIDO | Tabla aparte: es un dato por ejercicio |

## API
- `PUT /api/exercises/{id}/survey/{before|after}` con `{"scores":{"OWNER":{"P1":3,...},...},"whoDecides":"..."}` (`whoDecides` solo en `after`). 204.
- `GET /api/exercises/{id}/survey` devuelve `{before, after, whoDecides}` (null si falta).

## Fuera de alcance
Gráficos, promedios y exportar. Un puntaje mayor solo refleja confianza declarada (guion, paso 6).
