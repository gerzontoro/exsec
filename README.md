# ExSec

**Execute + Security.** Simulador de incidentes para que una pyme sin experto ensaye un ataque de ransomware y termine con un plan de emergencia de una página.

> **Estado (25 de diciembre de 2026):** la versión 1 permite recorrer el ejercicio completo en la [demo](https://exsec.onrender.com). **Todavía no se ha hecho ningún piloto con la aplicación**, así que no hay evidencia de que un equipo pueda usarla sin ayuda; los pilotos quedaron para después de la versión 1 ([ver avance](#avance)).
>
> **Demo gratuita:** si lleva 15 minutos sin uso se suspende y la primera visita tarda cerca de un minuto en responder. Necesita una cuenta de facilitador, que no es pública.

## Qué hace hoy

1. El facilitador inicia sesión y escribe quién ocupa los tres roles.
2. El grupo completa la ficha de emergencia. Cuatro datos son obligatorios (se acepta «NO DEFINIDO»); antes de continuar se avisa si falta alguno o si la ficha queda incompleta. Lo que quede vacío se cuenta como pendiente y la ficha se puede editar después.
3. Recorre siete eventos de un ataque de ransomware. En cada uno registra la decisión y el responsable; se guarda la hora y recién entonces se muestra la consecuencia.
4. Elige o escribe hasta cinco tareas, con responsable y plazo. Al guardarlas, el ejercicio termina y se ve un plan de una página con las tareas y los datos pendientes de la ficha, que se puede imprimir o guardar como PDF.

Antes de los eventos y antes del plan se registran seis preguntas de confianza por rol (P1 a P6, del 1 al 5), y el cierre las compara y las contrasta con la ficha.

Cada pantalla muestra al facilitador qué leer en voz alta y qué preguntar, incluidas las de bienvenida, reglas, reflexión y cierre.

**Al recargar la página** se retoma el ejercicio más reciente del facilitador en el mismo paso, con lo guardado. Los pasos que solo se leen (bienvenida y reflexión) no se guardan y pueden volver a mostrarse. Un ejercicio terminado se retoma mostrando su plan, y el botón «Nuevo ejercicio» (con confirmación) empieza otro; el anterior queda guardado pero ya no se muestra.

## El problema

Cuando ocurre un ciberataque, muchas pymes tendrían que improvisar: no está claro quién decide, a quién llamar ni cómo recuperarse. En Chile, [el 46 % de las pymes encuestadas no tiene un plan de ciberseguridad](https://www.itsitio.com/ch/seguridad/el-46-de-las-pymes-chilenas-aun-no-tiene-un-plan-de-ciberseguridad-segun-un-estudio-de-mastercard/), según una encuesta de Mastercard y PCMI de 2026 (2.400 participantes en 12 países; la nota no informa cuántos eran de Chile).

## La propuesta

Una sesión de hasta 45 minutos (meta, sin contar la ficha, que se completa antes), en español claro, con una sola pantalla compartida. El objetivo es que cualquier integrante pueda facilitarla siguiendo un guion.

**Antes de la sesión:** ficha de emergencia (quién decide, a quién llamar y dónde están los respaldos).

**Durante la sesión:**

1. Preparación: roles, reglas y preguntas iniciales
2. Evento del escenario
3. Discusión y decisión
4. Consecuencia y siguiente evento (se repiten los pasos 2 a 4)
5. Cierre: qué faltó en la ficha y preguntas finales
6. Plan de una página

Ya existen herramientas de ejercicios de mesa. ExSec explora un caso concreto: pymes chilenas sin experto que necesitan guiar la sesión por sí mismas. Es una hipótesis que aún se debe validar.

## Primer escenario: distribuidora pequeña

**Distribuidora El Ejemplo** es una empresa ficticia. Recibe pedidos por correo, factura desde un sistema propio y coordina despachos cada día. Un correo fraudulento abre la puerta a un ransomware que detiene la operación.

| Rol | Responsabilidad |
| --- | --- |
| Facilitador | Sigue el guion, presenta los eventos y registra las decisiones |
| Dueño o gerente | Decide prioridades, gastos y comunicación |
| Operaciones | Mantiene el negocio funcionando y avisa a clientes |
| Encargado de TI | Contiene el ataque y recupera sistemas y respaldos |

## Alcance de la versión 1

**Incluye**

- Ficha de emergencia editable
- Un escenario de 6 a 8 eventos, con decisiones y consecuencias
- Guion para un facilitador sin experiencia
- Registro de cada decisión, responsable y hora
- Preguntas antes y después de la sesión
- Plan de una página, imprimible a PDF, con hasta 5 tareas con responsable y plazo
- Acceso protegido para el facilitador

**No incluye**

- Ataques, malware o pruebas sobre sistemas reales
- Multijugador en tiempo real
- Escenarios generados con IA
- Segundo escenario o editor de escenarios
- Comparación entre ejecuciones, encuesta de satisfacción integrada o cronómetro en pantalla
- Aplicación móvil, pagos o varias empresas en una misma instalación
- Integraciones con herramientas de monitoreo
- Certificación o asesoría legal

## Avance

| Elemento | Estado |
| --- | --- |
| Acceso del facilitador | Implementado: inicio y cierre de sesión, cambio de contraseña, protección CSRF y bloqueo por intentos |
| Roles, ficha, siete eventos, preguntas, guion y plan | Implementados |
| Retomar un ejercicio interrumpido | Implementado |
| Diseño visual, ficha con datos obligatorios y pantallas en dos columnas | Implementado (EX-39 a EX-42) |
| [Revisión ASVS nivel 1](docs/asvs-nivel-1.md), 19 de diciembre | 46 requisitos cumplidos, 3 parciales y 21 que no aplican. Es una revisión propia, no una certificación |
| [Revisión de accesibilidad](docs/accesibilidad.md), 20 de diciembre | Teclado y axe en Chromium. Sin probar con lector de pantalla |
| Pilotos con la aplicación | **No realizados.** Quedan para después de la versión 1 |
| Criterios de éxito con personas (duración, facilitador sin experiencia, utilidad) | **No medidos**, porque dependen de los pilotos |
| Video de demostración | Pendiente (EX-37) |

Antes de programar se hizo [una prueba del ejercicio](docs/resultados-prueba-1.md) con tres conocidos y versiones anteriores del escenario y del guion, sin esta aplicación. Duró 55 minutos, más que la meta de 45. Después se cambió el guion y la ficha pasó a completarse antes de la sesión; ese cambio no se ha probado.

El plan semana a semana está en [BACKLOG.md](BACKLOG.md).

## Documentación

- [Escenario](docs/escenario.md), [guion](docs/guion.md) y [diseños de cada tarea](docs/superpowers/specs/) (contienen consecuencias: no leer si vas a participar)
- [Ficha de emergencia](docs/ficha-emergencia.md)
- [Objetivos](docs/objetivos.md) y [resultados de la prueba en papel](docs/resultados-prueba-1.md)
- [Comparación con Exercise in a Box](docs/comparacion-exercise-in-a-box.md)
- [Bocetos en Figma](https://www.figma.com/design/6nJHzYhS7jyFQo4QJ7jvr8)
- [Arquitectura: diagramas C4](docs/arquitectura.md)
- [Modelo de datos](docs/modelo-datos.md)
- [Decisiones de arquitectura](docs/adr/)
- [Modelo de amenazas STRIDE](docs/modelo-amenazas.md)
- [Revisión de seguridad con ASVS nivel 1](docs/asvs-nivel-1.md)
- [Revisión de accesibilidad con WCAG 2.2](docs/accesibilidad.md)

## Tecnologías

| Capa | Herramienta | Uso actual |
| --- | --- | --- |
| Backend | Java 25, Spring Boot 4.2 y Spring Security | API y sesión del facilitador |
| Interfaz | React, TypeScript y Vite | Pantallas del ejercicio |
| Datos | PostgreSQL y Flyway | Migraciones aplicadas; en producción, Neon (plan gratuito) |
| Pruebas | JUnit, Testcontainers, JaCoCo y Playwright | 151 pruebas del backend sobre PostgreSQL real y 5 pruebas de Playwright en Chromium contra la imagen Docker (24 de diciembre). La interfaz no tiene pruebas unitarias |
| Integración y seguridad | GitHub Actions, CodeQL y Dependabot | En cada pull request y cada semana |
| Despliegue | Docker en Render | Se despliega al fusionar en `main` (plan gratuito) |

Es un monolito: un solo contenedor entrega la API y la interfaz web, conectado a la base de datos ([ADR 0001](docs/adr/0001-monolito.md), [diagramas](docs/arquitectura.md)).

## Cómo ejecutarlo

Requisitos: Java 25, Node.js 20.19+ o 22.12+ (el CI y la imagen usan Node 24) y Docker Desktop (para la base local y las pruebas). Comandos para Windows (CMD).

API, en una terminal:

```bat
cd backend
docker compose up -d
mvnw.cmd spring-boot:run
```

`docker compose up -d` levanta un PostgreSQL local vacío. Al iniciar, Flyway aplica las migraciones de `backend/src/main/resources/db/migration` y crea las tablas. Para usar Neon, define `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` (ver `backend/.env.example`); las claves nunca se suben al repositorio.

**Cuenta del facilitador.** Antes de iniciar la API define estas variables (la clave debe tener entre 12 y 72 bytes; inventa una para uso local). Sin ellas la API arranca, pero nadie puede ingresar:

```bat
set EXSEC_FACILITATOR_USERNAME=facilitador
set EXSEC_FACILITATOR_PASSWORD=una-clave-larga-de-prueba
mvnw.cmd spring-boot:run
```

En PowerShell: `$env:EXSEC_FACILITATOR_USERNAME="facilitador"` y `$env:EXSEC_FACILITATOR_PASSWORD="una-clave-larga-de-prueba"`. Si cambias la variable y reinicias, la clave se actualiza; si no la cambias, se conserva la que el facilitador puso desde la pantalla «Cambiar contraseña». Las cookies llevan el prefijo `__Host-` (solo funcionan por HTTPS o en `http://localhost`; Safari no las acepta en localhost). La decisión está en [ADR 0004](docs/adr/0004-autenticacion.md).

**Imagen Docker (la misma que se despliega).** Desde la raíz del repositorio, con Docker Desktop abierto:

```bat
docker build -t exsec .
docker run --rm -p 8080:8080 -e DB_URL=jdbc:postgresql://host.docker.internal:5432/exsec -e DB_USERNAME=exsec -e DB_PASSWORD=exsec exsec
```

Con `docker compose up -d` activo en `backend/`, la interfaz queda en `http://localhost:8080`. En producción las variables las define Render; el procedimiento y sus límites están en el [ADR 0005](docs/adr/0005-despliegue.md).

Pruebas (necesitan Docker; levantan su propia base vacía):

```bat
cd backend
mvnw.cmd verify
```

El informe de cobertura queda en `backend\target\site\jacoco\index.html`.

Recorrido completo en el navegador. Con la API (y su cuenta) y `npm run dev` encendidos, en otra terminal:

```bat
cd frontend
npx playwright install chromium
set E2E_BASE_URL=http://localhost:5173
set EXSEC_FACILITATOR_USERNAME=facilitador
set EXSEC_FACILITATOR_PASSWORD=una-clave-larga-de-prueba
npm run e2e
```

Crea un ejercicio ficticio en la base: úsalo en local, no contra la demo. Sin `E2E_BASE_URL` apunta a `http://localhost:8080` (la imagen Docker, que es lo que usa el CI).

Interfaz, en otra terminal:

```bat
cd frontend
npm install
npm run dev
```

Abre la dirección que muestra Vite. Ingresa con la cuenta de arriba. La API (`/api/exercises`) solo responde con sesión. La carpeta `practica/` contiene ejercicios de aprendizaje y no es parte de la aplicación.

## Calidad y seguridad

**En uso hoy**

- Cada pull request ejecuta las pruebas del backend, el lint y el build del frontend, y un análisis CodeQL (Java y TypeScript)
- El CI construye la imagen Docker y recorre un ejercicio completo contra ella, con Playwright en el navegador (con recargas) y con solicitudes a la API
- El CI falla si la lógica del ejercicio (paquete `exercise`) baja de 70 % de cobertura en líneas o ramas. El 24 de diciembre tenía 99,7 % y 95,1 %; la cifra vigente está en el resumen de cada ejecución del CI, con el informe descargable `cobertura`
- Dependabot propone actualizaciones cada semana (configuración en `.github/`)
- [Modelo de amenazas](docs/modelo-amenazas.md) con STRIDE

**Límites conocidos**

- La sesión y el límite de intentos viven en memoria: se pierden al suspenderse el servicio
- Cambiar la contraseña no cierra las otras sesiones abiertas
- La aplicación usa la cuenta propietaria de la base, no una de permisos mínimos ([ADR 0005](docs/adr/0005-despliegue.md))
- Las revisiones de [seguridad](docs/asvs-nivel-1.md) y [accesibilidad](docs/accesibilidad.md) son propias y anteriores al rediseño (EX-39 a EX-42); las pruebas automáticas sí corren sobre la versión actual

En los pilotos se usan solo datos ficticios. No subas datos personales ni información confidencial a este repositorio.

## Forma de trabajo

Sprints de una semana, un tablero en GitHub Projects, una rama y un pull request por tarea, y registro de decisiones de arquitectura. El detalle está en [BACKLOG.md](BACKLOG.md).

## Referencias

- [NIST SP 800-61 Rev. 3](https://csrc.nist.gov/projects/incident-response)
- [NIST SP 800-84](https://csrc.nist.gov/pubs/sp/800/84/final)
- [CISA: manual del planificador de ejercicios](https://www.cisa.gov/sites/default/files/2023-01/2_-_ctep_exercise_planner_handbook_2021_final_508.pdf)
- [ANCI: consulta sobre los 9 básicos de ciberseguridad](https://anci.gob.cl/noticias/consulta-publica-normativa-estandares-basicos-2026/)

Usar estas referencias no implica certificación ni respaldo de sus autores.

## Autor

Gerzon Toro

## Licencia

[Apache License 2.0](LICENSE). Las guías y documentos de terceros enlazados conservan sus propias condiciones.
