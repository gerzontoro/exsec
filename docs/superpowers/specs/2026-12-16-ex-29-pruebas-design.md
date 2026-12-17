# EX-29: completar las pruebas

## Para qué

Que un empleador pueda comprobar en el CI cuánto está probada la lógica del ejercicio y que un ejercicio completo funciona en la aplicación real.

**Se termina cuando:** la lógica tiene al menos 70 % de cobertura y hay un recorrido completo; el informe de cobertura y la prueba de Playwright corren en el CI.

## Opciones consideradas

| Tema | Elegida | Descartadas |
| --- | --- | --- |
| Qué se mide | JaCoCo sobre `com.gerzontoro.backend.exercise`, líneas y ramas | Todo el backend (mezcla configuración y seguridad con la lógica); sumar Vitest en la interfaz (no cabe en las horas) |
| Contra qué corre Playwright | La imagen Docker con PostgreSQL | API simulada (no detecta fallos entre interfaz y backend) |

Elegidas por Gerzon el 16 de diciembre.

## Diseño

### 1. Cobertura
- `jacoco-maven-plugin` 0.8.16 en `backend/pom.xml` (Java 25 se admite desde 0.8.14).
- `mvnw.cmd verify` genera `backend/target/site/jacoco/index.html` y **falla** si el paquete `exercise` baja de 70 % en líneas o en ramas.
- El CI publica ese informe como artefacto descargable. Incluye el resto del backend, sin umbral.
- Si no se llega al 70 %, se agregan pruebas de la API para los casos sin cubrir. No se escriben pruebas solo para subir la cifra ni se excluyen clases.

### 2. Recorrido con Playwright
- `@playwright/test` 1.66.0, solo Chromium, en `frontend/e2e/`. `npm run e2e` usa la dirección de `E2E_BASE_URL` (por defecto `http://localhost:8080`) y la cuenta de `EXSEC_FACILITATOR_USERNAME` y `EXSEC_FACILITATOR_PASSWORD`.
- Corre en el trabajo «Contenedor» del CI, sobre la imagen que ya se construye y antes de la comprobación con `curl`, que se mantiene.
- Una sola prueba: ingresar, repartir roles, guardar la ficha con datos pendientes, preguntas iniciales, 7 eventos, reflexión, preguntas finales, guardar el plan y verlo.
- Recarga en tres puntos: tras la primera decisión (la consecuencia se puede recuperar), en un evento y en el plan.
- Si falla, el CI guarda la traza de Playwright.
- Los selectores usan los textos y etiquetas que ve el facilitador, no clases CSS.

### 3. Documentación
README: cifra medida, cómo ver el informe y cómo correr el recorrido.

## Cómo se comprueba
- El umbral frena: con el mínimo puesto temporalmente en 100 %, `verify` falla.
- El recorrido detecta fallos: se ejecuta una vez en el CI con una comprobación alterada a propósito y debe fallar.
- Ambos pasan en el CI del pull request.

## Fuera de alcance
Pruebas unitarias de la interfaz, otros navegadores, recorridos de error y pruebas de carga. Lo que falte pasa a EX-34.

## Dependencia
#105 se fusiona antes: el recorrido comprueba la consecuencia recuperada.

## Límite
La sesión en la nube no alcanza Maven Central ni Docker Hub y solo tiene Java 21: las pruebas del backend y el recorrido se verifican en el CI.
