# EX-28: retomar un ejercicio interrumpido (diseño corto)

Fecha: 15 de diciembre de 2026. Sin migración: todo se deduce de lo que ya se guarda.

| Tema | Elegido | Alternativa y por qué no | Quién decidió |
| --- | --- | --- | --- |
| Qué se retoma | El ejercicio más reciente del facilitador, también si ya terminó (se ve el plan) | Solo los que están en curso: un plan guardado se perdería al recargar | Gerzon |
| Empezar otro | Botón "Nuevo ejercicio" con confirmación | Sin botón: no habría cómo empezar uno al retomar siempre el último | Gerzon |
| Pasos que solo se leen | No se guardan; se deducen: con las preguntas iniciales guardadas se sigue en las reglas, con las finales guardadas se sigue en el plan | Guardar el paso en la base: una migración y más estados | Claude |
| Ficha | `GET /api/exercises/current` entrega las respuestas guardadas | Una ruta aparte para la ficha: dos llamadas para lo mismo | Claude |

## API
`GET /api/exercises/current`: 204 si no hay ejercicios; si hay, `{id, status, currentStep, roles, answers, beforeAnswered, afterAnswered}`. `answers` solo trae los campos definidos. Nunca devuelve ejercicios de otro facilitador.

## Límite conocido
Si se recarga con el evento 1 pendiente y sin preguntas iniciales guardadas, se vuelve a la bienvenida (es un paso que solo se lee).
