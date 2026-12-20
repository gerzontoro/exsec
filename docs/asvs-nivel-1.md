# Revisión de seguridad con ASVS 5.0.0, nivel 1 (EX-30)

Fecha: 19 de diciembre de 2026. Estándar: [OWASP ASVS 5.0.0](https://github.com/OWASP/ASVS/tree/v5.0.0), nivel 1 (70 requisitos). Usar el estándar no implica certificación.

## Resultado

| Estado | Requisitos |
| --- | --- |
| Cumple | 46 |
| Parcial | 3 |
| No aplica | 21 |

Los 3 parciales son V4.1.1, V7.4.2 y V15.2.1 (detalle en la tabla y en «Límites»). Ninguno queda sin motivo.

**Qué cambió en esta tarea:** cambio de contraseña con lista de contraseñas comunes (V6.2.x); cookies con prefijo `__Host-` (V3.3.1); `Clear-Site-Data` al cerrar sesión y cierre de la interfaz tras 60 minutos de inactividad (V14.3.1); este documento (V2.1.1, V6.1.1, V8.1.1, V15.1.1).

**Cómo se verificó:** pruebas automáticas del backend (135, con PostgreSQL real en Testcontainers), un recorrido de Playwright en Chromium contra la imagen del contenedor (`e2e/acceso.spec.ts` y `e2e/ejercicio.spec.ts`) y revisión del código. Las pruebas corren en el CI de GitHub, no en el computador de desarrollo. La demo publicada se comprobó a mano con `curl` y SSL Labs (18-dic-2026), antes de cambiar las cookies; las cookies nuevas se comprueban en el CI, no en la demo.

## Reglas de validación (V2.1.1)

La validación se hace en el servidor; la interfaz solo ayuda al usuario.

| Dato | Regla |
| --- | --- |
| Texto libre (ficha, notas) | Hasta 500 caracteres sin espacios en los extremos; sin carácter nulo |
| Rol | `OWNER`, `OPERATIONS` o `IT` |
| Opción de una decisión | `A`, `B` o `C`, y debe existir en el evento |
| Evento | Se decide una vez y en orden |
| Preguntas de la encuesta | Momento `BEFORE` o `AFTER`; puntaje entero de 1 a 5 |
| Plan | De 1 a 5 tareas; acción hasta 200 caracteres; plazo hasta 40 |
| Usuario | Hasta 128 caracteres |
| Contraseña | De 12 a 72 bytes; sin reglas de composición; no figura entre las 5.000 comunes; distinta de la actual |

Lo que no cumple una regla recibe 400 (o 409 si el orden no es el esperado). La base repite las reglas esenciales con restricciones `CHECK`.

## Anti-automatización (V6.1.1)

- Ingreso: 5 intentos fallidos seguidos bloquean 15 minutos la combinación de usuario e IP (429 con `Retry-After`). Un ingreso correcto borra los fallos.
- Cambio de contraseña: el mismo límite, por cuenta. Verificar la contraseña actual cuenta como intento.
- Respuesta idéntica para usuario inexistente y contraseña incorrecta.
- Límite: el contador vive en memoria de una instancia y se reinicia con cada despliegue. Con una sola instancia es suficiente para la versión 1.

## Autorización (V8.1.1)

- Hay un solo rol: el facilitador. No hay permisos distintos entre usuarios.
- Función: todo `/api/**` exige sesión, salvo `/api/auth/login` y `/api/auth/csrf`. Los archivos públicos de la interfaz se listan uno a uno; todo lo demás se deniega.
- Datos: cada ejercicio pertenece al facilitador que lo creó; pedir el de otro cuenta como inexistente (404). Las consecuencias de un evento se entregan solo después de guardar la decisión.
- Toda solicitud que cambia datos exige el token CSRF.

## Dependencias (V15.1.1)

Dependabot propone actualizaciones cada semana (Maven, npm y GitHub Actions) y CodeQL analiza cada pull request. Plazos propuestos para corregir un componente con vulnerabilidad conocida, contados desde que se detecta:

| Gravedad | Plazo |
| --- | --- |
| Crítica o alta | 7 días |
| Media | 30 días |
| Baja | En la siguiente actualización semanal |

Una actualización de versión sin vulnerabilidad se revisa dentro de 30 días. Estos plazos son una decisión del proyecto, no un requisito legal.

## Los 70 requisitos

### V1 Codificación y saneamiento

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V1.2.1** Codificar la salida según el contexto (HTML, atributos, CSS, encabezados) | Cumple | La API responde JSON y React escapa el texto al pintarlo. No hay `dangerouslySetInnerHTML` ni `innerHTML` en `frontend/src` (búsqueda en el código). |
| **V1.2.2** Codificar los datos no confiables al armar URLs; solo protocolos seguros | Cumple | Las únicas URLs que arma la interfaz son `/api/exercises/{id}/…` con el id que entregó el servidor; ningún texto escrito por el usuario entra en una URL. |
| **V1.2.3** Escapar al armar JavaScript o JSON dinámico | Cumple | El JSON lo genera Jackson; no hay JSON ni JavaScript armado con texto. |
| **V1.2.4** Consultas a la base parametrizadas o protegidas contra inyección | Cumple | Todo el acceso a datos usa `JdbcTemplate` con parámetros (`?`); no hay SQL armado con texto del usuario. CodeQL (Java) corre en cada PR. |
| **V1.2.5** Protección contra inyección de comandos del sistema operativo | No aplica | La aplicación no ejecuta comandos del sistema operativo (no hay `Runtime.exec` ni `ProcessBuilder`). |
| **V1.3.1** Sanear el HTML no confiable de editores de texto enriquecido | No aplica | No hay editores de texto enriquecido ni HTML escrito por el usuario; todo se muestra como texto. |
| **V1.3.2** Evitar `eval()` y ejecución dinámica de código (por ejemplo SpEL) | Cumple | No hay `eval`, `new Function` ni expresiones SpEL con datos del usuario (búsqueda en backend y frontend). |
| **V1.5.1** Analizadores XML restrictivos (sin entidades externas) | No aplica | La aplicación no recibe ni procesa XML. |

### V2 Validación y lógica de negocio

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V2.1.1** La documentación define las reglas de validación de datos | Cumple | Reglas definidas en la sección «Reglas de validación» de este documento. |
| **V2.2.1** Validar la entrada contra lo que el negocio espera (lista permitida) | Cumple | Lista permitida: opciones A/B/C del escenario, tres roles, momentos ANTES/DESPUÉS, puntajes 1 a 5, hasta 5 tareas, largos máximos. Pruebas: `DecisionApiTest.invalidDecisionsAreRejected`, `PlanApiTest.invalidPlansAreRejected`, `SurveyApiTest`. |
| **V2.2.2** Validar en una capa de servicio de confianza, no solo en el cliente | Cumple | La validación está en los servicios del backend y en restricciones `CHECK` de la base (migración V1). La interfaz valida solo por comodidad. |
| **V2.3.1** Los flujos de negocio siguen el orden esperado, sin saltar pasos | Cumple | Un evento se decide una vez y en orden; la ficha va antes de los eventos; no hay plan antes de la última decisión. Pruebas: `DecisionApiTest.eventsAreDecidedOnceAndInOrder`, `theSheetComesBeforeTheEvents`, `PlanApiTest.thereIsNoPlanBeforeTheLastDecision`. |

### V3 Seguridad del frontend web

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V3.2.1** Evitar que el navegador muestre las respuestas en un contexto equivocado | Cumple | La API responde `application/json` con `X-Content-Type-Options: nosniff`; la demo envía ese encabezado (curl del 18-dic-2026 sobre `exsec.onrender.com`). |
| **V3.2.2** El texto se muestra con funciones seguras, no como HTML | Cumple | React inserta el contenido como texto; no se usa HTML crudo (ver V1.2.1). |
| **V3.3.1** Las cookies llevan `Secure` y el prefijo `__Host-` o `__Secure-` | Cumple | Las dos cookies llevan `Secure` y el prefijo `__Host-`: `BrowserProtectionTest.cookiesHaveTheHostPrefixAndTheirAttributes` y el recorrido `e2e/acceso.spec.ts` en un Chromium real. |
| **V3.4.1** Encabezado HSTS en todas las respuestas, con al menos 1 año | Cumple | `Strict-Transport-Security: max-age=31536000 ; includeSubDomains` en la demo (curl del 18-dic-2026; Spring Security lo agrega en las respuestas HTTPS). Prueba: `BrowserProtectionTest`. |
| **V3.4.2** `Access-Control-Allow-Origin` fijo o validado contra una lista | Cumple | No hay configuración CORS: la interfaz y la API comparten origen y el servidor no envía `Access-Control-Allow-Origin`. Revisión de código; no hay prueba propia. |
| **V3.5.1** Solicitudes de origen cruzado a funciones sensibles se validan (por ejemplo, token CSRF) | Cumple | Toda solicitud que cambia datos exige el token CSRF. Pruebas: `AuthSecurityTest.changingDataWithASessionButWithoutCsrfTokenIsForbidden`, `loginWithoutCsrfTokenIsForbidden`, `PasswordChangeTest` (requiere sesión y CSRF). |
| **V3.5.2** Si se usa el preflight de CORS, no se puede eludir | No aplica | La aplicación no se apoya en el preflight de CORS: se protege con token CSRF y cookie `SameSite=Strict` (ver V3.5.1). |
| **V3.5.3** Las funciones sensibles usan POST, PUT, PATCH o DELETE, no métodos «seguros» | Cumple | Las rutas que cambian datos usan POST o PUT; los GET solo leen (revisión de los 15 endpoints). |

### V4 API y servicios web

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V4.1.1** Toda respuesta con cuerpo trae `Content-Type` correcto y con charset | Parcial | Spring pone `Content-Type` en las respuestas con cuerpo, pero ninguna prueba lo comprueba en todas ellas. Va a «Observaciones de revisión». |
| **V4.4.1** WebSocket solo sobre TLS | No aplica | No hay WebSockets. |

### V5 Manejo de archivos

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V5.2.1** Aceptar solo archivos de un tamaño procesable | No aplica | La aplicación no recibe archivos. |
| **V5.2.2** Comprobar extensión y contenido de los archivos recibidos | No aplica | La aplicación no recibe archivos. |
| **V5.3.1** Los archivos subidos no se ejecutan como código del servidor | No aplica | La aplicación no guarda archivos subidos. |
| **V5.3.2** Las rutas de archivo no salen de nombres enviados por el usuario | No aplica | La aplicación no crea rutas de archivo con datos del usuario. |

### V6 Autenticación

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V6.1.1** La documentación define cómo se defiende de fuerza bruta y relleno de credenciales | Cumple | Descrito en la sección «Anti-automatización» de este documento. |
| **V6.2.1** Contraseñas de al menos 8 caracteres (se recomiendan 15) | Cumple | Mínimo 12 caracteres (el nivel 1 exige 8; ASVS recomienda 15). Prueba: `PasswordChangeTest` (motivo `LENGTH`). |
| **V6.2.2** El usuario puede cambiar su contraseña | Cumple | Pantalla «Cambiar contraseña» y `PUT /api/auth/password`. Recorrido `e2e/acceso.spec.ts`. |
| **V6.2.3** Cambiar la contraseña exige la actual y la nueva | Cumple | Pide la actual y la nueva. Prueba: `PasswordChangeTest.theCurrentPasswordIsRequired`. |
| **V6.2.4** Contraseñas contra al menos las 3.000 más comunes | Cumple | Lista de 5.000 contraseñas comunes de 12 o más caracteres (SecLists, MIT), sin distinguir mayúsculas. Prueba: motivo `COMMON` en `PasswordChangeTest`. |
| **V6.2.5** Se aceptan contraseñas de cualquier composición | Cumple | Sin reglas de composición. Prueba: una frase con ñ, emoji y espacios en los extremos se acepta. |
| **V6.2.6** Los campos de contraseña usan `type=password` | Cumple | Los tres campos de contraseña usan `type="password"` (`LoginScreen.tsx`, `PasswordScreen.tsx`). |
| **V6.2.7** Se permite pegar y usar gestores de contraseñas | Cumple | No se bloquea pegar y los campos declaran `autocomplete` (`current-password`, `new-password`), para los gestores de contraseñas. |
| **V6.2.8** La contraseña se verifica tal como llega, sin recortes | Cumple | La contraseña se compara tal como llega, sin recorte ni cambio de mayúsculas. Prueba de la frase con espacios en los extremos. |
| **V6.3.1** Controles contra relleno de credenciales y fuerza bruta | Cumple | 5 fallos seguidos bloquean 15 minutos (429 con `Retry-After`), por usuario e IP en el ingreso y por cuenta en el cambio de contraseña. Pruebas: `LoginAttemptLimiterTest`, `AuthSecurityTest.fiveFailuresBlockEvenTheRightPassword`, `PasswordChangeTest`. |
| **V6.3.2** No hay cuentas por defecto (root, admin, sa) | Cumple | No existe cuenta por defecto: la cuenta se crea solo si el operador define las variables de entorno. Prueba: `AuthSecurityTest.bootstrapDoesNothingWithoutConfiguration`. |
| **V6.4.1** Contraseñas iniciales generadas de forma segura y de corta vida | No aplica | El sistema no genera contraseñas iniciales: la fija el operador en una variable de entorno y debe cumplir la misma política (12 a 72 bytes). |
| **V6.4.2** No hay pistas ni preguntas secretas | Cumple | No hay pistas ni preguntas secretas. |

### V7 Gestión de sesiones

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V7.2.1** La verificación de la sesión la hace un servicio de confianza | Cumple | Sesión en el servidor; la cookie solo guarda un identificador. |
| **V7.2.2** Tokens de sesión generados dinámicamente, no claves estáticas | Cumple | El identificador se genera al iniciar sesión; no hay claves de API estáticas. |
| **V7.2.3** Identificadores de sesión aleatorios y de al menos 128 bits | Cumple | Lo genera Tomcat con un generador criptográfico; el valor por defecto es de 16 bytes (128 bits), según su documentación. No se verificó con una prueba propia. |
| **V7.2.4** Nuevo token de sesión al autenticarse | Cumple | Se renueva el identificador al ingresar y al cambiar la contraseña. Pruebas: `AuthSecurityTest.sessionIdChangesWhenLoggingIn`, `PasswordChangeTest`. |
| **V7.4.1** Al terminar la sesión no se puede volver a usar | Cumple | Al cerrar sesión se invalida en el servidor (`AuthSecurityTest.logoutEndsTheSession`). La expiración (60 minutos sin uso) es configuración de Tomcat, sin prueba propia. |
| **V7.4.2** Se cierran todas las sesiones al deshabilitar o borrar una cuenta | Parcial | No existe función para deshabilitar o borrar cuentas (hay una sola). Cambiar la contraseña no cierra las otras sesiones abiertas, y las sesiones viven en memoria: se pierden al reiniciar. Límite aceptado para la versión 1. |

### V8 Autorización

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V8.1.1** La documentación define las reglas de autorización | Cumple | Reglas definidas en la sección «Autorización» de este documento. |
| **V8.2.1** Acceso a funciones solo con permisos explícitos | Cumple | Todo `/api/**` exige sesión y lo demás se deniega. Pruebas: `AuthSecurityTest.anonymousCannotReachAnyApiPath`, `everythingOutsideTheApiIsDeniedByDefault`. |
| **V8.2.2** Acceso a datos solo con permisos sobre cada dato (sin IDOR) | Cumple | Cada ejercicio pertenece a un facilitador; pedir el de otro da 404. Pruebas: `anExerciseOfAnotherFacilitatorIsNotFound` en `DecisionApiTest` y `PlanApiTest`. |
| **V8.3.1** La autorización se aplica en el servidor | Cumple | La autorización se aplica en el servidor (`SecurityConfig` y los servicios), no en la interfaz. |

### V9 Tokens autocontenidos

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V9.1.1** Validar la firma de los tokens autocontenidos | No aplica | No se usan tokens autocontenidos (JWT u otros). |
| **V9.1.2** Lista permitida de algoritmos para tokens autocontenidos | No aplica | No se usan tokens autocontenidos. |
| **V9.1.3** Claves de validación de tokens desde fuentes de confianza | No aplica | No se usan tokens autocontenidos. |
| **V9.2.1** Respetar el plazo de validez de los tokens | No aplica | No se usan tokens autocontenidos. |

### V10 OAuth y OIDC

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V10.4.1** Validar URIs de redirección contra una lista (servidor OAuth) | No aplica | La aplicación no es un servidor de autorización OAuth ni OIDC. |
| **V10.4.2** Código de autorización de un solo uso (servidor OAuth) | No aplica | No es un servidor de autorización. |
| **V10.4.3** Código de autorización de corta vida (servidor OAuth) | No aplica | No es un servidor de autorización. |
| **V10.4.4** Solo los flujos que cada cliente necesita (servidor OAuth) | No aplica | No es un servidor de autorización. |
| **V10.4.5** Mitigar el reenvío de tokens de refresco (servidor OAuth) | No aplica | No es un servidor de autorización. |

### V11 Criptografía

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V11.3.1** Sin modos de bloque ni rellenos inseguros (ECB, PKCS#1 v1.5) | No aplica | El código de la aplicación no cifra datos. El cifrado de conexiones lo hacen Render y Neon. |
| **V11.3.2** Solo cifrados y modos aprobados (por ejemplo AES-GCM) | No aplica | El código de la aplicación no cifra datos (ver V11.3.1). |
| **V11.4.1** Solo funciones hash aprobadas (sin MD5) | Cumple | Las contraseñas usan bcrypt (`AuthSecurityTest.passwordIsStoredWithAnAdaptiveHash`). No hay MD5, SHA-1 ni `MessageDigest` en el código. |

### V12 Comunicación segura

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V12.1.1** Solo las versiones recientes de TLS (1.2 y 1.3) | Cumple | SSL Labs sobre `exsec.onrender.com` (resultado del 18-dic-2026): TLS 1.3 y 1.2 activos; TLS 1.1, 1.0, SSL 3 y SSL 2 desactivados. Lo controla Render, no el código. |
| **V12.2.1** TLS en toda conexión con servicios HTTP externos, sin volver a texto plano | Cumple | Render «redirige automáticamente todas las solicitudes HTTP a HTTPS» ([documentación de Render](https://render.com/docs/tls)) y la aplicación agrega HSTS. No se probó la redirección desde este entorno. |
| **V12.2.2** Certificados TLS de confianza pública | Cumple | Render emite los certificados con Let's Encrypt y Google Trust Services (misma documentación). El curl del 18-dic-2026 completó la conexión HTTPS con la verificación de certificado que curl hace por defecto. |

### V13 Configuración

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V13.4.1** Sin metadatos de control de versiones (`.git`) accesibles | Cumple | `.dockerignore` excluye `.git`, y el `Dockerfile` copia solo `backend` y `frontend`. Además, cualquier ruta fuera de la lista permitida se deniega (`StaticFilesSecurityTest.aStaticFileOutsideTheAllowListStaysDenied`). |

### V14 Protección de datos

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V14.2.1** Datos sensibles solo en el cuerpo o encabezados, nunca en la URL | Cumple | Contraseñas y datos viajan en el cuerpo de las solicitudes; la sesión y el token CSRF, en cookies. Ninguno va en la URL. |
| **V14.3.1** Borrar los datos autenticados del cliente al terminar la sesión | Cumple | Al cerrar sesión el servidor envía `Clear-Site-Data: "cache", "storage"` (`BrowserProtectionTest`). Si la sesión vence por inactividad, la interfaz vuelve al ingreso sin datos en pantalla (60 minutos sin solicitudes de ninguna pestaña, medidos en el navegador; `e2e/acceso.spec.ts`). |

### V15 Código seguro y arquitectura

| Requisito | Estado | Evidencia o motivo |
| --- | --- | --- |
| **V15.1.1** La documentación define plazos para corregir componentes vulnerables | Cumple | Plazos definidos en la sección «Dependencias» de este documento. |
| **V15.2.1** Ningún componente vence los plazos documentados | Parcial | Hay 6 propuestas abiertas de Dependabot, de hace 2 días (versiones menores o de parche, dentro del plazo). Pero las alertas de seguridad de Dependabot están desactivadas en el repositorio (la API responde «disabled»), así que no se puede comprobar si alguna dependencia tiene una vulnerabilidad conocida. Pendiente de Gerzon: activarlas. |
| **V15.3.1** Devolver solo el subconjunto de campos necesario | Cumple | Las respuestas son registros pequeños (`record`) con solo los campos que usa la interfaz; no se devuelve la fila completa de la base. |

## Límites y riesgos aceptados

- **TLS depende de Render.** Versiones, certificado y redirección a HTTPS no están en nuestro código; se verificaron con SSL Labs y su documentación.
- **Sesiones y limitador en memoria.** Se pierden al reiniciar la API y no se comparten entre instancias (V7.4.2, V6.3.1). Cambiar la contraseña no cierra otras sesiones abiertas.
- **Cuenta única, sin segundo factor ni recuperación por correo.** Si se olvida la contraseña, se cambia la variable `EXSEC_FACILITATOR_PASSWORD` y se reinicia la API (solo se aplica si cambió).
- **Contraseña mínima de 12 caracteres**, bajo los 15 que ASVS recomienda; cumple el mínimo de 8 del nivel 1.
- **Sin prueba propia:** CORS ausente (V3.4.2), `Content-Type` en todas las respuestas (V4.1.1), largo del identificador de sesión (V7.2.3) y expiración a los 60 minutos en el servidor (V7.4.1).
- **Dependabot:** las alertas de seguridad están desactivadas en el repositorio; hay que activarlas en *Settings → Code security* para que V15.2.1 pase a «Cumple».
- Fuera de alcance: niveles 2 y 3 de ASVS, pruebas de penetración y certificación.

## Fuentes

- OWASP ASVS 5.0.0, [archivo CSV de requisitos](https://github.com/OWASP/ASVS/blob/v5.0.0/5.0/docs_en/OWASP_Application_Security_Verification_Standard_5.0.0_en.csv).
- Render, [Fully Managed TLS Certificates](https://render.com/docs/tls).
- Lista de contraseñas comunes: [SecLists](https://github.com/danielmiessler/SecLists) (licencia MIT; ver `backend/src/main/resources/security/contrasenas-comunes.LICENCIA.txt`).
