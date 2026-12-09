-- EX-17: esquema inicial según docs/modelo-datos.md (EX-11).
-- Una migración aplicada no se edita: los cambios van en una nueva (V2, V3...).

CREATE TABLE facilitator (
    id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      text NOT NULL UNIQUE,
    password_hash text NOT NULL
);

CREATE TABLE exercise (
    id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    facilitator_id     bigint NOT NULL REFERENCES facilitator (id),
    scenario_key       text NOT NULL,
    scenario_version   text NOT NULL,
    -- Los valores de status y current_step se definen al programar el flujo (EX-21).
    status             text NOT NULL,
    current_step       text NOT NULL,
    who_decides_answer text,
    created_at         timestamptz NOT NULL DEFAULT now(),
    started_at         timestamptz,
    finished_at        timestamptz
);

CREATE TABLE participant (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    exercise_id bigint NOT NULL REFERENCES exercise (id) ON DELETE CASCADE,
    role        text NOT NULL CHECK (role IN ('OWNER', 'OPERATIONS', 'IT')),
    -- Un participante por rol en cada ejercicio.
    UNIQUE (exercise_id, role),
    -- Permite que decision verifique que el responsable es del mismo ejercicio.
    UNIQUE (id, exercise_id)
);

CREATE TABLE sheet_answer (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    exercise_id bigint NOT NULL REFERENCES exercise (id) ON DELETE CASCADE,
    field_key   text NOT NULL,
    value       text, -- null = NO DEFINIDO
    UNIQUE (exercise_id, field_key)
);

CREATE TABLE decision (
    id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    exercise_id    bigint NOT NULL REFERENCES exercise (id) ON DELETE CASCADE,
    event_number   integer NOT NULL CHECK (event_number > 0),
    option_code    text NOT NULL CHECK (option_code IN ('A', 'B', 'C')),
    responsible_id bigint NOT NULL,
    reason         text,
    disagreement   text,
    decided_at     timestamptz NOT NULL DEFAULT now(),
    -- Una decisión por evento.
    UNIQUE (exercise_id, event_number),
    -- El responsable pertenece al mismo ejercicio (clave foránea compuesta).
    FOREIGN KEY (responsible_id, exercise_id) REFERENCES participant (id, exercise_id)
);

CREATE TABLE survey_answer (
    id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    participant_id bigint NOT NULL REFERENCES participant (id) ON DELETE CASCADE,
    moment         text NOT NULL CHECK (moment IN ('BEFORE', 'AFTER')),
    question_code  text NOT NULL CHECK (question_code IN ('P1', 'P2', 'P3', 'P4', 'P5', 'P6')),
    score          integer NOT NULL CHECK (score BETWEEN 1 AND 5),
    UNIQUE (participant_id, moment, question_code)
);

CREATE TABLE plan_task (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    exercise_id bigint NOT NULL REFERENCES exercise (id) ON DELETE CASCADE,
    position    integer NOT NULL CHECK (position BETWEEN 1 AND 5),
    action      text NOT NULL,
    responsible text, -- null = NO DEFINIDO
    due         text, -- null = NO DEFINIDO
    anci_basic  text,
    -- Hasta 5 tareas.
    UNIQUE (exercise_id, position)
);

-- PostgreSQL no indexa solas las claves foráneas; estas consultas son las habituales.
CREATE INDEX idx_exercise_facilitator ON exercise (facilitator_id);
CREATE INDEX idx_decision_responsible ON decision (responsible_id, exercise_id);
