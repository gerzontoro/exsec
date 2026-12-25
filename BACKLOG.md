# Backlog de ExSec

Versión 1: del 30 de noviembre al 26 de diciembre de 2026. Primer escenario: distribuidora pequeña.

Las horas son estimaciones y suman 110. Si se trabaja el 8 y el 25 de diciembre, quedan 10 horas de margen (120 en total).

## Reglas

**Tablero:** Backlog → This week → In progress → Under review → Done. Máximo 2 tareas en curso.

**Terminado significa:** cumple su criterio, está revisado y documentado. Si es código, además tiene pruebas, pasa la integración continua (desde EX-18) y se puede desplegar (desde EX-19).

**Si falta tiempo:** se simplifica el diseño. No se quita la ficha, el guion ni el plan.

**Comentarios de revisión automática (Graphify, Devin):** desde el 13 de diciembre solo se corrigen los P1 y P2 que sean fallos reales; antes se comprueban contra el código y, si no lo son, se responde por qué. El resto se anota en "Observaciones de revisión".

**Idea nueva:** va a "Después de la versión 1". Solo entra si sale otra tarea de tamaño similar.

## Semana 1: diseñar y preparar (30 nov a 5 dic, 30 h)

Estado: terminada el 5 de diciembre.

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

Estado: terminada. EX-17 a EX-24 están fusionadas (la última, el 13 de diciembre). Un ejercicio se completa de principio a fin.

El martes 8 queda como margen. Si una tarea ocupa dos días, la columna Día indica las horas de cada uno.

| ID | Día | Tarea | Horas | Se termina cuando |
| --- | --- | --- | --- | --- |
| EX-17 | Lun 7 | Configurar PostgreSQL y Flyway | 3 | Las migraciones crean la base desde cero |
| EX-18 | Lun 7 | Configurar integración continua, CodeQL y Dependabot | 2 | Cada pull request ejecuta las revisiones |
| EX-20 | Mié 9 | Proteger el acceso del facilitador | 4 | Sin iniciar sesión no se accede a los ejercicios, y hay una prueba que lo comprueba |
| EX-19 | Mié 9 (1 h) y Jue 10 (2 h) | Desplegar con Docker en Render | 3 | La demo responde en una URL pública y mantiene el acceso protegido |
| EX-21 | Jue 10 | Iniciar ejercicio y asignar roles | 2 | No comienza si falta un rol |
| EX-22 | Jue 10 (1 h) y Vie 11 (3 h) | Programar la ficha de emergencia | 4 | Guarda datos y marca los campos pendientes |
| EX-23 | Vie 11 (2 h) y Sáb 12 (3 h) | Programar eventos, decisiones y consecuencias | 5 | Carga los 7 eventos desde un archivo versionado, guarda opción, responsable y hora, y cambia el estado |
| EX-24 | Sáb 12 | Generar un plan básico | 2 | Un ejercicio se completa de principio a fin |

**Control del miércoles 9:** revisar el avance en React y TypeScript. Si no alcanza, simplificar pantallas.

## Semana 3: plan y calidad (14 a 19 dic, 30 h)

Las tareas suman las 30 horas disponibles: **no hay margen**. Si una tarea ocupa dos días, la columna Día indica las horas de cada uno.

| ID | Día | Tarea | Horas | Se termina cuando | Cómo se comprueba |
| --- | --- | --- | --- | --- | --- |
| EX-25 | Lun 14 (5 h) y Mar 15 (1 h) | Completar el plan de una página | 6 | Muestra pendientes y hasta 5 tareas, y se imprime a PDF | Con campos vacíos en la ficha y 5 tareas largas, la vista de impresión cabe en una página |
| EX-26 | Mar 15 | Mostrar el guion en pantalla | 3 | Acompaña cada paso | Cada pantalla muestra qué leer y qué preguntar, sin revelar marcas |
| EX-27 | Mar 15 (1 h) y Mié 16 (2 h) | Agregar preguntas antes y después | 3 | Se pueden comparar las respuestas | P1 a P6 por rol se ven antes y después, junto a "¿quién decide y a quién llamarían primero?" |
| EX-28 | Mié 16 | Retomar un ejercicio interrumpido | 3 | Continúa en el mismo paso sin perder datos | Recargar en la ficha, en un evento y en el plan vuelve al mismo lugar con lo guardado |
| EX-29 | Jue 17 | Completar pruebas | 5 | Cubren 70 % de la lógica y un recorrido completo | Un informe de cobertura y una prueba de Playwright corren en la integración continua |
| EX-30 | Vie 18 | Revisar seguridad con ASVS nivel 1 | 3 | Los controles aplicables están verificados o registrados como pendientes | Existe la lista de controles con su evidencia o su pendiente ([docs/asvs-nivel-1.md](docs/asvs-nivel-1.md)). Alcance acordado el 18 dic: incluye la pantalla de cambio de contraseña (parte del acceso protegido, requisitos V6.2.x); se financió con las 5 h que liberó EX-29 y no deja margen |
| EX-31 | Vie 18 | Revisar accesibilidad | 2 | Se usa con teclado y el contraste es suficiente | Recorrido completo sin ratón y contraste medido, con lo encontrado anotado ([docs/accesibilidad.md](docs/accesibilidad.md)) |
| EX-32 | Lun 21 (movido a la semana 4) | Hacer el primer piloto | 5 | Hay resultados y correcciones priorizadas | Documento con duración, dudas, filas NO DEFINIDO y correcciones en orden |

**Orden y dependencias.** EX-25 a EX-28 cambian pantallas y van antes de las pruebas (EX-29) y de la revisión de accesibilidad (EX-31). El piloto necesita EX-25 a EX-28.

**Control del miércoles 16, al terminar el día:** EX-25 a EX-28 deben estar fusionadas. Si no, recortar en este orden:

1. EX-31: revisar solo el recorrido principal y anotar el resto.
2. EX-29: medir la cobertura y dejar un solo recorrido de Playwright; lo que falte pasa a EX-34.
3. EX-27: comparar las respuestas en una sola tabla, sin más diseño.

No se quita la ficha, el guion ni el plan. Si aun así no cabe, el piloto pasa al lunes 21 y se ajusta la semana 4.

**Antes del piloto**

- [ ] Lun 14: invitar a 3 personas (pueden ser conocidos, y se declara en los resultados)
- [ ] Buscar un facilitador que no haya escrito el guion; si no lo hay, registrar ese límite
- [ ] Lun 21 (antes Sáb 19): abrir la demo unos minutos antes (se suspende sin uso), usar solo datos ficticios y elegir C en los eventos 1 y 5 para probar las marcas, como pide el guion

**Riesgos de la semana**

| Riesgo | Respuesta |
| --- | --- |
| Sin margen de horas | Control del miércoles y orden de recorte |
| La pantalla es compartida y el guion tiene marcas solo para el facilitador | En EX-26, mostrar solo lo que se lee y se pregunta |
| Medir cobertura y ejecutar Playwright todavía no está configurado | Empezar EX-29 por esa configuración |
| El escenario no ha sido revisado por alguien con experiencia en TI | Pedir la revisión antes del piloto, fuera de las horas de programación |

## Semana 4: mejoras, piloto y publicación (21 a 26 dic, 30 h)

El 20 de diciembre se movió aquí el primer piloto (EX-32), que no se pudo hacer el sábado 19. El 21 de diciembre Gerzon pidió mejoras a partir de sus propias observaciones (EX-39 a EX-42, 15 h estimadas) y se acordó hacerles espacio: los pilotos 2 y 3 (EX-33) pasan a después de la versión 1 y se recortan EX-34, EX-35, EX-36 y EX-38. Suman 30 horas: **no hay margen**.

**25 de diciembre:** Gerzon confirmó que no podrá hacer pilotos en la versión 1. EX-32 pasa a «Después de la versión 1». No hay evidencia de uso y debe decirse así.

EX-39 a EX-42 están fusionadas (22 de diciembre).

| Orden | ID | Tarea | Horas | Se termina cuando |
| --- | --- | --- | --- | --- |
| 1 | EX-42 | Base visual: colores, tipografía, botones y campos (solo tema claro) | 5 | Todas las pantallas usan el estilo nuevo, axe no encuentra violaciones a 1280 y 320 px y el plan impreso cabe en una página |
| 2 | EX-39 | Mejorar la ficha: nombre y teléfono separados, opciones en Respaldos, CSIRT en «A quién llamar», obligatorios y aviso antes de continuar | 5 | No se avanza sin los obligatorios (lo valida también el servidor), «Pendiente» aparece solo al intentar continuar y se avisa si la ficha queda incompleta |
| 3 | EX-40 | Evento y consecuencia en dos columnas: guion a la izquierda, decisión a la derecha | 2 | En pantalla ancha se ven lado a lado y en angosta se apilan |
| 4 | EX-41 | Plan en dos columnas: tareas a la izquierda, edición a la derecha | 3 | En pantalla ancha se ven lado a lado y en angosta se apilan |
| | EX-34 | Corregir fallos | 3 | No quedan fallos que impidan completar la sesión |
| | EX-35 | Medir criterios de éxito | 1 | Cada meta indica si se cumplió, con su evidencia, o que no se midió |
| | EX-36 | Completar documentación | 3 | README, diagramas C4 (contexto y contenedores) y decisiones están al día |
| | EX-37 | Grabar el video | 2 | Dura cerca de 2 minutos y muestra el flujo |
| | EX-38 | Hacer la retrospectiva | 1 | Registra aprendizajes y próximos pasos |

**Control del miércoles 23:** si EX-42 y EX-39 no están fusionadas, el rediseño se queda en la base y no se pule más.

## Observaciones de revisión (no P1 ni P2)

Comentarios menores de las revisiones automáticas. Se revisan en EX-34 si queda tiempo.

| Fecha | PR | Observación |
| --- | --- | --- |
| 14 dic | #94 | Graphify (P3): el plan usa `??` para el plazo y `||` sería más robusto. Hoy no ocurre: la API convierte un plazo vacío en `null` (`PlanService.due`) |
| 14 dic | #97 | Graphify (P3): al recargar antes de guardar el plan, la reflexión se vuelve a mostrar al recargar (EX-28 lo comprobó). Es intencional: los pasos que solo se leen no se guardan |
| 16 dic | #104 | Devin (menor): el aviso de «Nuevo ejercicio» no advierte que se pierde lo escrito sin guardar. Lo guardado se conserva |
| 19 dic | EX-30 | ASVS V4.1.1 (parcial): ninguna prueba comprueba que toda respuesta con cuerpo traiga `Content-Type`. Spring lo agrega por defecto |
| 19 dic | EX-30 | ASVS V15.2.1 (parcial): activar las alertas de Dependabot en el repositorio (hoy desactivadas) |
| 19 dic | EX-30 | ASVS V7.4.2 (parcial): cambiar la contraseña no cierra otras sesiones; sesiones y límite de intentos en memoria |
| 19 dic | #107 | Devin (rojo): la hora de última actividad era de cada pestaña y cerraba una pestaña quieta aunque otra renovara la sesión. Corregido con una hora compartida por `localStorage` y una prueba de Playwright con dos pestañas (primero falló) |
| 19 dic | #107 | Devin (P2 discutible): cambiar la contraseña no cierra otras sesiones abiertas. Es el límite ya documentado en V7.4.2 de `docs/asvs-nivel-1.md`; la parte de ASVS 5.0 que lo pide (V7.4.3) es de nivel 2. Se evalúa en EX-34 si queda tiempo |
| 19 dic | #107 | Devin (P3): el mínimo de 12 se mide en unidades UTF-16, así que un emoji cuenta como 2. Mejora: contar puntos de código (`codePointCount`) |
| 19 dic | #107 | Devin (P3): la comprobación de sesión de una pestaña sin sesión también cuenta como actividad compartida y puede retrasar el cierre de otra pestaña. El servidor ya no acepta esa sesión, así que solo se retrasa el cambio de pantalla |

## Después de la versión 1

- Primer piloto (era EX-32, 5 h): documento con duración, dudas, filas NO DEFINIDO y correcciones en orden
- Pilotos 2 y 3, con respuestas en un formulario externo (era EX-33, 6 h)
- Entrevistar a 2 o 3 pymes y repetir los pilotos con ellas
- Comparar resultados entre ejecuciones
- Agregar un segundo escenario
- Integrar la encuesta de satisfacción
