# Plan de implementación: EX-21

> **For agentic workers:** REQUIRED SUB-SKILL: superpowers:executing-plans (ejecución en la misma sesión).

**Goal:** iniciar un ejercicio solo cuando los tres roles están asignados.
**Architecture:** controlador y servicio en `com.gerzontoro.backend.exercise`, con `JdbcTemplate` y `@Transactional`; la pantalla envía las casillas marcadas y muestra lo que el servidor rechaza.
**Tech Stack:** Java 25, Spring Boot 4.2, JUnit, Testcontainers, React y TypeScript.
**Spec:** `docs/superpowers/specs/2026-12-12-ex-21-inicio-roles-design.md`

## Global Constraints
Interfaz en español, usable con teclado; sin datos personales; sin migración nueva; CSRF y sesión obligatorios.

## Review Focus
- `roles` ausente, `null` o con un elemento `null`: 400 con los roles faltantes, nunca 500.
- Rol desconocido (`CEO`): 400 y no se crea nada.
- Rol repetido: no reemplaza a otro; si están los tres, se crea uno por rol.
- Fallo al guardar un participante: no queda un ejercicio a medias.
- Sesión vencida al comenzar: la pantalla vuelve al ingreso.

### Task 1 (EX-21a): API
**Files:** Create `backend/src/main/java/com/gerzontoro/backend/exercise/{Role,ExerciseService,ExerciseController}.java`; Test `backend/src/test/java/com/gerzontoro/backend/exercise/ExerciseApiTest.java`.
**Interfaces:** `enum Role {OWNER, OPERATIONS, IT}`; `long ExerciseService.start(String username)`; `POST /api/exercises`.
- [ ] Escribir las pruebas y verlas fallar (`./mvnw test -Dtest=ExerciseApiTest`).
- [ ] Implementar y verlas pasar; correr `./mvnw verify`.
- [ ] Commit.

### Task 2 (EX-21b): pantalla
**Files:** Create `frontend/src/StartExerciseScreen.tsx`; Modify `frontend/src/App.tsx`, `frontend/src/index.css`.
**Interfaces:** `StartExerciseScreen({ onStarted(exercise), onSessionExpired() })`.
- [ ] Implementar; `npm run lint && npm run build`.
- [ ] Recorrido en navegador con la API real (falta un rol, tres roles, teclado).
- [ ] Commit.

### Task 3 (EX-21c): documentación
**Files:** Modify `README.md`, `docs/modelo-datos.md`, `docs/modelo-amenazas.md`.
- [ ] Registrar valores de `status` y `current_step` y lo que quedó probado. Commit.
