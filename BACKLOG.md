# Backlog de ExSec

Versión 1: del 30 de noviembre al 26 de diciembre de 2026. Primer escenario: distribuidora pequeña.

Las horas son estimaciones y suman 110. Si trabajas el 8 y el 25 de diciembre, quedan 10 horas de margen (120 en total).

## Reglas

**Tablero:** Backlog → Esta semana → En curso → En revisión → Terminado. Máximo 2 tareas en curso.

**Terminado significa:** cumple su criterio, está revisado y documentado. Si es código, además tiene pruebas, pasa la integración continua (desde EX-18) y se puede desplegar (desde EX-19).

**Si falta tiempo:** simplifica el diseño. No quites la ficha, el guion ni el plan.

**Idea nueva:** va a "Después de la versión 1". Solo entra si sale otra tarea de tamaño similar.

## Semana 1: diseñar y preparar (30 nov a 5 dic, 30 h)

| ID | Día | Tarea | Horas | Se termina cuando |
| --- | --- | --- | --- | --- |
| EX-01 | Lun 30 | Crear repositorio público, README y tablero | 2 | El repositorio `exsec` tiene README y tablero |
| EX-02 | Lun 30 | Cargar el backlog como issues | 1 | Las tareas de la semana 1 están en el tablero |
| EX-03 | Lun 30 | Probar Exercise in a Box | 1 | Hay 3 diferencias anotadas, o consta que no permitió el registro |
| EX-04 | Lun 30 | Definir objetivos e invitar participantes | 1 | Hay 3 objetivos y 3 personas invitadas |
| EX-05 | Mar 1 | Escribir la ficha de emergencia | 1,5 | Cubre quién decide, contactos y respaldos |
| EX-06 | Mar 1 | Escribir el escenario | 3,5 | Tiene 6 a 8 eventos con opciones y consecuencias, e incluye la restauración de respaldos |
| EX-07 | Mié 2 | Escribir guion y preguntas antes y después | 3 | Cada paso dice qué leer y qué preguntar |
| EX-08 | Mié 2 | Probar en papel | 2 | Se midió la duración y se anotaron las dudas |
| EX-09 | Jue 3 | Corregir el escenario y relacionar tareas con los 9 básicos | 1,5 | Las dudas están resueltas o registradas |
| EX-10 | Jue 3 | Bocetar pantallas en Figma | 1,5 | Están ficha, evento y plan |
| EX-11 | Jue 3 | Modelar los datos | 1 | Hay un diagrama de entidades |
| EX-12 | Jue 3 | Registrar decisiones de arquitectura | 1 | Están justificados monolito, React y PostgreSQL |
| EX-13 | Vie 4 | Practicar React y TypeScript | 3 | Entiendes componentes, propiedades y estado con un ejemplo propio |
| EX-14 | Vie 4 | Crear la pantalla de un evento | 2 | Muestra un evento y sus opciones con datos fijos |
| EX-15 | Sáb 5 | Crear la API y conectarla | 3,5 | La pantalla obtiene el evento desde Spring Boot |
| EX-16 | Sáb 5 | Modelar amenazas con STRIDE | 1,5 | Las amenazas principales tienen una respuesta |

## Semana 2: primera versión completa (7 a 12 dic, 25 h)

| ID | Tarea | Horas | Se termina cuando |
| --- | --- | --- | --- |
| EX-17 | Configurar PostgreSQL y Flyway | 3 | Las migraciones crean la base desde cero |
| EX-18 | Configurar integración continua, CodeQL y Dependabot | 2 | Cada pull request ejecuta las revisiones |
| EX-19 | Desplegar con Docker en Render | 3 | La demo responde en una URL pública |
| EX-20 | Proteger el acceso del facilitador | 4 | Sin iniciar sesión no se accede a los ejercicios |
| EX-21 | Iniciar ejercicio y asignar roles | 2 | No comienza si falta un rol |
| EX-22 | Programar la ficha de emergencia | 4 | Guarda datos y marca los campos pendientes |
| EX-23 | Programar eventos, decisiones y consecuencias | 5 | Guarda opción, responsable y hora, y cambia el estado |
| EX-24 | Generar un plan básico | 2 | Un ejercicio se completa de principio a fin |

## Semana 3: plan y calidad (14 a 19 dic, 30 h)

| ID | Tarea | Horas | Se termina cuando |
| --- | --- | --- | --- |
| EX-25 | Completar el plan de una página | 6 | Muestra pendientes y hasta 5 tareas, y se imprime a PDF |
| EX-26 | Mostrar el guion en pantalla | 3 | Acompaña cada paso |
| EX-27 | Agregar preguntas antes y después | 3 | Se pueden comparar las respuestas |
| EX-28 | Retomar un ejercicio interrumpido | 3 | Continúa en el mismo paso sin perder datos |
| EX-29 | Completar pruebas | 5 | Cubren 70 % de la lógica y un recorrido completo |
| EX-30 | Revisar seguridad con ASVS nivel 1 | 3 | Los controles aplicables están verificados o registrados como pendientes |
| EX-31 | Revisar accesibilidad | 2 | Se usa con teclado y el contraste es suficiente |
| EX-32 | Hacer el primer piloto | 5 | Hay resultados y correcciones priorizadas |

## Semana 4: pilotos y publicación (21 a 26 dic, 25 h)

| ID | Tarea | Horas | Se termina cuando |
| --- | --- | --- | --- |
| EX-33 | Hacer los pilotos 2 y 3 | 6 | Hay resultados y respuestas en un formulario externo |
| EX-34 | Corregir fallos | 8 | No quedan fallos que impidan completar la sesión |
| EX-35 | Medir criterios de éxito | 2 | Cada meta indica si se cumplió, con su evidencia |
| EX-36 | Completar documentación | 5 | README, diagramas C4 y decisiones están al día |
| EX-37 | Grabar el video | 2 | Dura cerca de 2 minutos y muestra el flujo |
| EX-38 | Hacer la retrospectiva | 2 | Registra aprendizajes y próximos pasos |

## Después de la versión 1

- Entrevistar a 2 o 3 pymes y repetir los pilotos con ellas
- Comparar resultados entre ejecuciones
- Agregar un segundo escenario
- Integrar la encuesta de satisfacción
