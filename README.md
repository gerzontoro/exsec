# ExSec

**Execute + Security.** Simulador de incidentes para que una pyme sin experto ensaye un ataque de ransomware y termine con un plan de emergencia de una página.

> **Estado:** en desarrollo (semana 2 de 4 en curso). Hoy hay una demo desplegada en [exsec.onrender.com](https://exsec.onrender.com) con acceso protegido: se asignan los tres roles, se inicia el ejercicio, se guarda la ficha de emergencia se recorren los siete eventos registrando decisión, responsable y hora, y se guarda un plan básico de hasta cinco tareas. Todavía no se imprime a PDF. Lo demás de este documento es el alcance planificado de la versión 1.
>
> **Demo gratuita:** si lleva 15 minutos sin uso se suspende y la primera visita tarda cerca de un minuto en responder. Necesita una cuenta de facilitador, que no es pública.

## El problema

Cuando ocurre un ciberataque, muchas pymes tendrían que improvisar: no está claro quién decide, a quién llamar ni cómo recuperarse. En Chile, [el 46 % de las pymes según en una encuesta de Mastercard no tiene plan de ciberseguridad](https://www.trendtic.cl/2026/09/reciente-estudio-revela-que-el-46-de-las-pymes-encuestadas-en-chile-aun-no-cuenta-con-un-plan-de-ciberseguridad/).

## La propuesta

Una sesión de 30 a 45 minutos, en español claro, con una sola pantalla compartida. El objetivo es que cualquier integrante pueda facilitarla siguiendo un guion.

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
| Ficha, escenario y guion | Escritos. Se hizo una prueba en papel con tres conocidos; las versiones actuales del escenario y guion no se han probado |
| Bocetos, modelo de datos, decisiones y amenazas | Diseñados |
| API y pantalla del primer evento | Implementadas, con datos fijos |
| Base de datos | Esquema inicial creado por migraciones y probado (aún sin uso desde la aplicación) |
| Acceso del facilitador | Inicio de sesión, cierre, protección CSRF y bloqueo por intentos, con pruebas automáticas. Las banderas de la cookie de sesión (`HttpOnly`, `Secure`, `SameSite=Strict`) se comprobaron a mano en la URL pública |
| Despliegue | Imagen Docker construida y probada en el CI; servicio en Render conectado a Neon, con migraciones aplicadas ([ADR 0005](docs/adr/0005-despliegue.md)). Verificado a mano en la URL pública: arranca, rechaza clave incorrecta, deja entrar con la correcta y la cookie de sesión sale con las banderas esperadas |
| Ejercicio completo y plan | Pendientes |

## Documentación

- [Escenario](docs/escenario.md) y [guion](docs/guion.md) (contienen consecuencias: no leer si vas a participar)
- [Ficha de emergencia](docs/ficha-emergencia.md)
- [Objetivos](docs/objetivos.md) y [resultados de la prueba en papel](docs/resultados-prueba-1.md)
- [Comparación con Exercise in a Box](docs/comparacion-exercise-in-a-box.md)
- [Bocetos en Figma](https://www.figma.com/design/6nJHzYhS7jyFQo4QJ7jvr8)
- [Modelo de datos](docs/modelo-datos.md)
- [Decisiones de arquitectura](docs/adr/)
- [Modelo de amenazas STRIDE](docs/modelo-amenazas.md)

## Tecnologías

| Capa | Herramienta | Estado |
| --- | --- | --- |
| Backend | Java 25 y Spring Boot 4.2 | En uso |
| Interfaz | React, TypeScript y Vite | En uso |
| Datos | PostgreSQL y Flyway | En uso: esquema inicial con migraciones, aplicado en Neon (plan gratuito) |
| Pruebas | JUnit, Testcontainers y Playwright | JUnit y Testcontainers en uso (arranque y migraciones). Playwright, previsto |
| Integración y seguridad | GitHub Actions, CodeQL y Dependabot | En uso (EX-18) |
| Despliegue | Docker en Render | En uso (EX-19, plan gratuito) |

La versión 1 será un monolito: un servicio entregará la API y la interfaz web, conectado a una base de datos.

## Cómo ejecutarlo

Requisitos: Java 25, Node.js 20.19+ o 22.12+ y Docker Desktop (para la base local y las pruebas). Comandos para Windows (CMD).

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

En PowerShell: `$env:EXSEC_FACILITATOR_USERNAME="facilitador"` y `$env:EXSEC_FACILITATOR_PASSWORD="una-clave-larga-de-prueba"`. Si cambias la clave y reinicias, se actualiza. La decisión está en [ADR 0004](docs/adr/0004-autenticacion.md).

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

Interfaz, en otra terminal:

```bat
cd frontend
npm install
npm run dev
```

Abre la dirección que muestra Vite. Ingresa con la cuenta de arriba. La API (`/api/exercises`) solo responde con sesión. La carpeta `practica/` contiene ejercicios de aprendizaje y no es parte de la aplicación.

## Calidad y seguridad

- Controles aplicables del nivel 1 de [OWASP ASVS 5.0.0](https://github.com/OWASP/ASVS)
- Modelo de amenazas con STRIDE
- Pruebas automáticas sobre al menos el 70 % de la lógica del ejercicio
- Interfaz usable con teclado y con buen contraste
- Cada pull request ejecuta las pruebas del backend, el lint y el build del frontend, y un análisis CodeQL (Java y TypeScript); Dependabot propone actualizaciones cada semana (configuración en `.github/`)
- En los pilotos se usan solo datos ficticios. No subas datos personales ni información confidencial a este repositorio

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
