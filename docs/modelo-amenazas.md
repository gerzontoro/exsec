# Modelo de amenazas STRIDE (EX-16)

Fecha: 5 de diciembre de 2026. Alcance: diseño de la versión 1.

**Estado actual (12 de diciembre de 2026):** hay una API de solo lectura (`GET /api/events/{number}`), una base PostgreSQL con migraciones (EX-17), integración continua y análisis CodeQL (EX-18), el acceso del facilitador con sesión (EX-20) y un despliegue en Render con Neon (EX-19). Salvo donde la sección "Estado tras EX-20" indique otra cosa, las respuestas de este documento están **planificadas, no implementadas ni probadas**.

## Qué se protege

- La cuenta del facilitador.
- Las respuestas de la ficha, las decisiones y el plan.
- Las consecuencias y marcas del escenario antes de revelarlas.
- La cadena de conexión y otros secretos.
- La disponibilidad de la demo.

## Flujo de datos y límites de confianza

```mermaid
flowchart LR
    subgraph U["Equipo del facilitador (no confiable para el servidor)"]
        B[Navegador]
    end
    subgraph R["Render"]
        A[Spring Boot + React]
    end
    subgraph N["Neon"]
        D[(PostgreSQL)]
    end
    subgraph G["GitHub (repositorio público)"]
        C[Código y automatización]
    end
    B -- HTTPS --> A
    A -- conexión cifrada --> D
    C -- despliegue --> A
```

## Amenazas y respuestas

La prioridad es una estimación según daño y probabilidad.

| ID | STRIDE | Amenaza | Prioridad | Respuesta | Tarea |
| --- | --- | --- | --- | --- | --- |
| A1 | Suplantación | Adivinar la contraseña del facilitador | Alta | Mitigar: Spring Security, contraseña guardada con hash adaptativo, límite de intentos, mensaje de error genérico | EX-20 |
| A2 | Suplantación | Robo o reutilización de la sesión | Alta | Mitigar: cookie `HttpOnly`, `Secure` y `SameSite`; renovar la sesión al entrar; expiración y cierre de sesión | EX-20 |
| A3 | Manipulación | Otro sitio envía acciones con la sesión abierta (CSRF) | Alta | Mitigar: protección CSRF activada | EX-20 |
| A4 | Manipulación | Datos inválidos: opción inexistente, evento fuera de orden, sexta tarea | Media | Mitigar: validar en el servidor y usar restricciones en la base | EX-17, EX-23, EX-24 |
| A5 | Manipulación | Texto malicioso en la ficha (inyección SQL o XSS) | Media | Mitigar: consultas parametrizadas, escape de React, sin `dangerouslySetInnerHTML`, límite de largo | EX-22 |
| A6 | Manipulación | Dependencia o acción de CI vulnerable o alterada | Media | Mitigar: Dependabot, CodeQL, archivo de bloqueo de npm y permisos mínimos en GitHub Actions | EX-18 |
| A7 | Repudio | No poder saber qué se decidió o cuándo | Baja | Mitigar en parte: hora puesta por el servidor. Aceptar: con una sola cuenta no se prueba quién escribió | EX-23 |
| A8 | Divulgación | Secretos subidos al repositorio público | Alta | Mitigar: variables de entorno, `.env` ignorado, revisar la detección de secretos de GitHub; si se filtra uno, cambiarlo | EX-17, EX-18 |
| A9 | Divulgación | Ver consecuencias o marcas antes de decidir | Media | Mitigar: la API entrega la consecuencia solo después de guardar la decisión. Aceptar: el escenario es visible en el repositorio público | EX-23 |
| A10 | Divulgación | Datos reales o personales escritos en la ficha | Media | Mitigar: aviso en pantalla y solo datos ficticios. No se puede impedir por completo | EX-22 |
| A11 | Divulgación | Errores o registros con detalles internos | Baja | Mitigar: errores genéricos y no registrar contraseñas ni contenido de la ficha | EX-20, EX-30 |
| A12 | Denegación de servicio | Muchas solicitudes agotan el plan gratuito, o la demo está suspendida | Media | Mitigar en parte: límites de tamaño y abrir la demo antes de usarla. Aceptar el resto para la versión 1 | EX-19, EX-20 |
| A13 | Elevación de privilegios | Usar la API sin iniciar sesión | Alta | Mitigar: denegar por defecto y probarlo automáticamente | EX-20, EX-29 |
| A14 | Elevación de privilegios | Un fallo da control amplio sobre el contenedor o la base | Media | Mitigar: contenedor sin usuario root y usuario de base con permisos mínimos | EX-17, EX-19 |

## Estado tras EX-20

Cada fila indica qué está probado y qué no. "Probado" significa que lo comprueba una prueba automática que pasa en la integración continua (`AuthSecurityTest` y `LoginAttemptLimiterTest`).

| ID | Estado | Evidencia y pendiente |
| --- | --- | --- |
| A1 | Mitigada, con un límite conocido | Probado: clave guardada con hash bcrypt, mensaje y respuesta idénticos si falla el usuario o la clave, bloqueo (429) tras 5 fallos desde una dirección, rechazo de credenciales demasiado largas. Límite: no frena un ataque repartido entre muchas direcciones. Pendiente en EX-19: detrás de Render hay que activar `server.forward-headers-strategy=native` para distinguir direcciones. |
| A2 | Parcial | Probado: el id de sesión cambia al entrar y cerrar sesión la invalida. Configurado pero **no probado**: cookie `HttpOnly`, `Secure`, `SameSite=Strict` y expiración de 60 minutos (`application.properties`); las pruebas no pasan por el contenedor web. Verificar en la URL pública (EX-19) y en EX-30. |
| A3 | Mitigada | Probado: sin token CSRF responde 403, con cookie y encabezado iguales funciona, con encabezado distinto responde 403. |
| A11 | Parcial | Probado: el login no revela si existe el usuario. Pendiente: revisar que los registros no incluyan claves ni contenido de la ficha (EX-30). |
| A12 | Parcial | Solo el límite de intentos del login. Sin límite de tamaño ni de frecuencia en el resto de la API. |
| A13 | Mitigada | Probado: sin sesión, `/api/**` responde 401 (incluidas rutas que no existen) y cualquier otra ruta se deniega por defecto. |

## Estado tras EX-19 (12 de diciembre de 2026)

| ID | Estado | Evidencia y pendiente |
| --- | --- | --- |
| A1 | Mitigada, con un límite conocido | Configurado `server.forward-headers-strategy=native`. Comprobado a mano por Gerzon en la URL pública: tras 5 intentos fallidos desde un celular, el ingreso correcto desde otra red funcionó, lo que indica que el límite no comparte una sola dirección. **No confirmado** que el celular recibiera el bloqueo (429): Render no entregó registros de solicitudes. |
| A2 | Parcial | Comprobado a mano por Gerzon en la URL pública (herramientas del navegador): la cookie `JSESSIONID` tiene `HttpOnly`, `Secure` y `SameSite=Strict`. Sin captura ni prueba automática; la expiración de 60 minutos sigue sin probarse. Revisar en EX-30. |
| A12 | Parcial | Aceptado para la versión 1: el servicio gratuito se suspende tras 15 minutos sin tráfico y tiene 750 horas al mes (ver ADR 0005). Sin límite de tamaño ni de frecuencia en el resto de la API. |
| A13 | Mitigada | Probado en el CI contra el contenedor: la interfaz responde 200 sin sesión y solo la lista blanca de archivos es pública; `/api/**` y otras rutas responden 401. |
| A14 | Parcial | Probado en el CI: el proceso corre como usuario 10001, no root. **No cumplido:** la aplicación usa el rol propietario de la base (necesario para que Flyway cree tablas), no uno de permisos mínimos. |

## Estado tras EX-21 (12 de diciembre de 2026)

Primera ruta que guarda datos: `POST /api/exercises`. La comprueban `ExerciseApiTest` y el trabajo del contenedor en el CI.

| ID | Estado | Evidencia y pendiente |
| --- | --- | --- |
| A4 | Parcial | Probado: el servidor rechaza roles faltantes o desconocidos y, si falla el guardado, no queda un ejercicio a medias. Pendiente: validar eventos, decisiones y tareas (EX-23, EX-24). |
| A12 | Parcial | Sigue sin límite: con sesión se pueden crear ejercicios sin tope. Aceptado en la versión 1 porque hay una sola cuenta. |

## Estado tras EX-22 (12 de diciembre de 2026)

| ID | Estado | Evidencia y pendiente |
| --- | --- | --- |
| A5 | Parcial | Probado (`SheetApiTest`): campos desconocidos, carácter nulo y textos de más de 500 caracteres se rechazan. Las consultas son parametrizadas y React escapa el texto, sin `dangerouslySetInnerHTML`; no hay una prueba específica de XSS. |
| A10 | Mitigada en parte | La pantalla pide usar solo datos ficticios y no anotar contraseñas. No se puede impedir que alguien escriba datos reales. |
| A13 | Mitigada | Probado: un facilitador no puede escribir la ficha de un ejercicio de otro (404). |

## Estado tras EX-23 (12 de diciembre de 2026)

| ID | Estado | Evidencia y pendiente |
| --- | --- | --- |
| A4 | Parcial | Probado (`DecisionApiTest`): opción o responsable inválidos, evento fuera de orden o repetido y decisiones antes de la ficha se rechazan. Pendiente: tareas del plan (EX-24). |
| A7 | Mitigada en parte | La hora de cada decisión la pone la base de datos. Con una sola cuenta no se prueba quién escribió. |
| A9 | Mitigada, con el límite ya aceptado | Probado: el estado no incluye consecuencias ni marcas del evento pendiente. El escenario sigue visible en el repositorio público. |

## Estado tras EX-24 (12 de diciembre de 2026)

| ID | Estado | Evidencia y pendiente |
| --- | --- | --- |
| A4 | Mitigada | Probado (`PlanApiTest`): sexta tarea, acción vacía, sugerencia o responsable desconocidos y plan antes de terminar los eventos se rechazan. |
| A9 | Mitigada, con el límite ya aceptado | Probado: las tareas sugeridas no se entregan antes de la última decisión. |

## Estado tras EX-25 (14 de diciembre de 2026)

| ID | Estado | Evidencia y pendiente |
| --- | --- | --- |
| A5 | Parcial | Probado (`PlanApiTest`): acciones de más de 200 caracteres y plazos de más de 40 se rechazan. La impresión usa el texto escapado por React. |
| A13 | Mitigada | Los pendientes de la ficha llegan junto al plan, que solo entrega el ejercicio propio (404 para otro facilitador). |

## Estado tras EX-27 (15 de diciembre de 2026)

| ID | Estado | Evidencia y pendiente |
| --- | --- | --- |
| A4 | Mitigada | Probado (`SurveyApiTest`): puntajes fuera de 1 a 5, de texto o nulos, preguntas o roles faltantes o desconocidos, momento desconocido, y guardar fuera de orden (iniciales tras el primer evento, finales antes del último) se rechazan sin guardar nada. |
| A5 | Parcial | Probado: la respuesta a "¿quién decide?" rechaza más de 500 caracteres y se muestra con el escape de React. |
| A13 | Mitigada | Probado: otro facilitador recibe 404 al leer o escribir las preguntas de un ejercicio ajeno. |

## Estado tras EX-28 (15 de diciembre de 2026)

| ID | Estado | Evidencia y pendiente |
| --- | --- | --- |
| A13 | Mitigada | Probado (`CurrentExerciseApiTest`): `GET /api/exercises/current` solo busca entre los ejercicios del facilitador con sesión; otro facilitador recibe 204 y nunca datos ajenos. |
| A5 | Parcial | La ficha se devuelve ya guardada y se muestra con el escape de React; no se agregó ninguna entrada nueva. |

## Condición antes de publicar

No desplegar datos de ejercicios en una URL pública sin el acceso protegido. En el backlog, EX-20 (acceso) va antes que EX-19 (despliegue), así que la primera demo pública ya nace con el acceso protegido. Lo pendiente de A1 y A2 se comprobó a mano en la URL pública el 12 de diciembre (ver la tabla anterior para lo que sigue sin confirmar).

## Revisión

Revisar al terminar EX-20 y en EX-30 (ASVS nivel 1): marcar cada respuesta como verificada o pendiente.

## Estado tras EX-30 (19 de diciembre de 2026)

Revisión con ASVS 5.0.0 nivel 1: ver [docs/asvs-nivel-1.md](asvs-nivel-1.md). Probado significa una prueba automática que pasa en el CI.

| ID | Estado | Evidencia y pendiente |
| --- | --- | --- |
| A1 | Mitigada, con un límite conocido | Probado: cambio de contraseña con la actual, mínimo de 12 caracteres, lista de 5.000 contraseñas comunes y límite de 5 fallos también en ese cambio (`PasswordChangeTest`). Límite: el contador está en memoria. |
| A2 | Mitigada, con un límite conocido | Probado en un Chromium real (`e2e/acceso.spec.ts`): la cookie `__Host-JSESSIONID` es `Secure`, `HttpOnly`, `SameSite=Strict` y `Path=/`. Cerrar sesión envía `Clear-Site-Data`. Sin prueba propia: la expiración de 60 minutos en el servidor. Límite: cambiar la contraseña no cierra las otras sesiones. |
| A11 | Parcial | Probado: respuestas de error genéricas en login y cambio de contraseña. Sigue sin revisarse de forma sistemática qué escriben los registros del servidor. |
