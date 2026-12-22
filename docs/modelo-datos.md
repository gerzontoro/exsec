# Modelo de datos (EX-11)

Estado: el esquema existe como migración Flyway (`backend/src/main/resources/db/migration/V1__esquema_inicial.sql`, EX-17) y las reglas de abajo tienen pruebas en `MigrationsTest`. La aplicación escribe `exercise` y `participant` al iniciar un ejercicio (EX-21) y `sheet_answer` al guardar la ficha (EX-22), `decision` al registrar cada evento (EX-23) y `plan_task` al guardar el plan (EX-24); `survey_answer` y `exercise.who_decides_answer` al guardar las preguntas antes y después (EX-27).

Valores definidos en EX-21 (la base solo exige que tengan un valor; los controla la aplicación):

| Campo | Valores actuales | Significado |
| --- | --- | --- |
| `status` | `IN_PROGRESS` | Ejercicio iniciado con los tres roles |
| `current_step` | `SHEET` | Lo que sigue es la ficha de emergencia |
| `current_step` | `EVENTS` | La ficha está guardada; se están decidiendo los eventos |
| `current_step` | `PLAN` | Los siete eventos están decididos; sigue el plan |
| `current_step` | `DONE` | El plan está guardado; se puede corregir |
| `status` | `FINISHED` | Ejercicio terminado; `finished_at` guarda la primera vez |

En `plan_task`, `responsible` guarda el rol (`OWNER`, `OPERATIONS`, `IT`) o `null`, y `anci_basic` lo pone el servidor según la tarea sugerida. `action` admite 200 caracteres y `due` 40, para que el plan quepa en una página (EX-25); el límite lo aplica la API, no la base. Los pendientes que muestra el plan no se guardan: se calculan desde `sheet_answer`.

Preguntas (EX-27): hay 18 filas por momento (3 roles por 6 preguntas). Guardar de nuevo reemplaza las 18. Las iniciales (`BEFORE`) solo se aceptan en `EVENTS` antes de decidir el primer evento; las finales (`AFTER`) solo en `PLAN`. La respuesta a "¿quién decide y a quién llamarían primero?" va en `exercise.who_decides_answer`; vacía es `null`.

`sheet_answer` guarda los 24 datos de [ficha-emergencia.md](./ficha-emergencia.md), una por clave (`SheetService.FIELDS`). Cada contacto son dos datos, nombre y teléfono (EX-39). Cuatro son obligatorios (`SheetService.REQUIRED`). Un valor `null` es un dato pendiente.



```mermaid
erDiagram
    FACILITATOR ||--o{ EXERCISE : crea
    EXERCISE ||--o{ PARTICIPANT : tiene
    EXERCISE ||--o{ SHEET_ANSWER : "ficha"
    EXERCISE ||--o{ DECISION : registra
    EXERCISE ||--o{ PLAN_TASK : "plan (máx. 5)"
    PARTICIPANT ||--o{ SURVEY_ANSWER : responde
    PARTICIPANT ||--o{ DECISION : "es responsable"

    FACILITATOR {
        bigint id PK
        string username UK
        string password_hash
        string env_password_hash "EX-30: hash de la última variable de entorno aplicada"
    }
    EXERCISE {
        bigint id PK
        bigint facilitator_id FK
        string scenario_key
        string scenario_version
        string status
        string current_step
        string who_decides_answer "nullable"
        timestamp created_at
        timestamp started_at "nullable"
        timestamp finished_at "nullable"
    }
    PARTICIPANT {
        bigint id PK
        bigint exercise_id FK
        string role "OWNER, OPERATIONS, IT"
    }
    SHEET_ANSWER {
        bigint id PK
        bigint exercise_id FK
        string field_key
        string value "null = NO DEFINIDO"
    }
    DECISION {
        bigint id PK
        bigint exercise_id FK
        int event_number
        string option_code "A, B, C"
        bigint responsible_id FK
        string reason "nullable"
        string disagreement "nullable"
        timestamp decided_at
    }
    SURVEY_ANSWER {
        bigint id PK
        bigint participant_id FK
        string moment "BEFORE, AFTER"
        string question_code "P1 a P6"
        int score "1 a 5"
    }
    PLAN_TASK {
        bigint id PK
        bigint exercise_id FK
        int position "1 a 5"
        string action
        string responsible "null = NO DEFINIDO"
        string due "null = NO DEFINIDO"
        string anci_basic "nullable"
    }
```

## Reglas

| Regla | Dónde se asegura |
| --- | --- |
| Un participante por rol en cada ejercicio | Único (`exercise_id`, `role`) |
| No se comienza si falta un rol | Lógica de la aplicación |
| Una decisión por evento | Único (`exercise_id`, `event_number`) |
| El responsable pertenece al mismo ejercicio | Clave foránea compuesta |
| Una respuesta por campo de la ficha | Único (`exercise_id`, `field_key`) |
| Una respuesta por pregunta y momento | Único (`participant_id`, `moment`, `question_code`) |
| Hasta 5 tareas | Único (`exercise_id`, `position`) y `position` entre 1 y 5 |
| Puntaje válido | `score` entre 1 y 5 |

## Decisiones de diseño

- **El escenario no está en la base.** Eventos, opciones y consecuencias van en un archivo versionado junto al código. En la versión 1 hay un solo escenario y no hay editor.
- **Las marcas no se guardan.** Se calculan desde las decisiones, así no pueden quedar contradictorias.
- **No se guardan nombres de participantes,** solo el rol. La ficha admite texto libre: en pilotos se usan solo datos ficticios.
- **Retomar un ejercicio** usa `current_step` y los datos ya guardados.
