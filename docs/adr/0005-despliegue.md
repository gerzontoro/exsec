# ADR 0005: despliegue en Render (Docker) con Neon

Fecha: 12 de diciembre de 2026. Estado: aceptada.

## Contexto
La versión 1 necesita una demo pública que un empleador pueda abrir, sin costo, y que mantenga el acceso del facilitador protegido ([ADR 0004](0004-autenticacion.md)). Es un solo contenedor (monolito, [ADR 0001](0001-monolito.md)) con la base en PostgreSQL ([ADR 0003](0003-postgresql.md)).

## Decisión
- **Una sola imagen Docker multietapa** (`Dockerfile` en la raíz): compila el frontend con Node 24, lo copia dentro del jar de Spring Boot y ejecuta el jar con un JRE 25 como usuario sin root (uid 10001). Interfaz y API salen del mismo origen, así que no hay CORS ni cookies entre sitios.
- **Render, servicio web gratuito**, región Ohio, construido desde el `Dockerfile` del repositorio. Render termina el HTTPS y reenvía por HTTP; la aplicación escucha en `PORT` (Render usa 10000).
- **Neon, plan gratuito**, PostgreSQL 18, región AWS US East 2 (Ohio), junto al servicio de Render para reducir la latencia. La aplicación se conecta con la conexión **directa** (host sin `-pooler`) y `sslmode=require`.
- **Cookies con prefijo `__Host-` (EX-30):** exigen `Secure`, `Path=/` y ningún `Domain`, lo que encaja con un único origen. Los navegadores las aceptan también en `http://localhost`; Safari no, y queda fuera de la prueba.
- **Secretos solo en variables de entorno de Render:** `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `EXSEC_FACILITATOR_USERNAME` y `EXSEC_FACILITATOR_PASSWORD`. Ninguna está en el repositorio.
- **`server.forward-headers-strategy=native`:** Spring ve la IP real del cliente y que la conexión original fue HTTPS. Tomcat solo confía en esos encabezados cuando vienen de un proxy de red privada.
- **Solo una lista blanca de archivos de la interfaz es pública** (`/`, `/index.html`, `/favicon.svg`, `/icons.svg`, `/assets/**`, solo GET). Todo lo demás sigue denegado.
- **Memoria ajustada** al plan gratuito: heap al 60 % de la memoria, recolector serial, compilación por niveles limitada y pila de hilos pequeña (`JAVA_OPTS` en el `Dockerfile`). Pool de 5 conexiones.
- **El CI construye la imagen y la prueba** contra un PostgreSQL real: la interfaz responde 200 sin sesión, la API 401, otras rutas 401 y el proceso no corre como root.

## Alternativas
- **PostgreSQL gratuito de Render:** según la [documentación de Render](https://render.com/docs/free), expira a los 30 días de crearse y no tiene respaldos. Inadecuado para una demo que debe seguir viva en el portafolio.
- **Frontend como sitio estático y backend aparte:** dos orígenes, CORS, y cookies `SameSite=Strict` que no viajarían entre ambos. Más piezas para un solo usuario.
- **Conexión con pooler de Neon:** el pooler funciona en modo transacción y Flyway usa bloqueos de sesión; la conexión directa evita ese riesgo. Con un pool propio de 5 conexiones no hace falta otro pooler.
- **Otras plataformas (Fly.io, Railway y similares):** no se evaluaron.

## Consecuencias
- **Arranque en frío.** El servicio gratuito se suspende tras 15 minutos sin tráfico y despierta con la siguiente solicitud en cerca de un minuto, según la [documentación de Render](https://render.com/docs/free). Hay que abrir la demo antes de una presentación. Medido en los registros de Render: la aplicación arranca en 24 a 27 segundos con 0,1 CPU.
- **Memoria.** En reposo usa unos 140 MB de los 512 MB del plan (métricas de Render). No se midió bajo carga.
- **Horas y cuotas.** 750 horas de instancia gratuita al mes por espacio de trabajo (Render). En Neon, 100 horas de cómputo al mes por proyecto, 1 GB por proyecto y suspensión del cómputo tras 5 minutos sin uso ([documentación de Neon](https://neon.com/docs/introduction/free-plan)). No se midió cuánto tarda la primera consulta tras la suspensión de Neon.
- **La sesión y el límite de intentos viven en memoria** y se pierden cuando el servicio se suspende o reinicia (ya anotado en el ADR 0004). El facilitador vuelve a ingresar.
- **La cuenta de base de datos de la aplicación es la propietaria de la base** (`exsec_app`), porque Flyway necesita crear tablas. No tiene permisos mínimos en tiempo de ejecución; separar un rol de migraciones y otro de lectura y escritura queda como mejora posterior.
- **Despliegue automático.** Render despliega cada commit de la rama configurada. Tras fusionar EX-19, la rama del servicio debe cambiarse a `main`.
- **Cuidado al editar variables.** Guardar la lista de variables desde el panel de Render con una pantalla desactualizada puede reemplazar las variables que se cambiaron por otro medio. Se vio dos veces el 12 de diciembre. Recargar la página antes de editar.

## Verificación
- **Comprobado en el CI:** respuestas de interfaz, API y rutas denegadas; proceso sin root; migración V1 sobre PostgreSQL 18.
- **Comprobado en Render y Neon (12 de diciembre):** la migración V1 se aplicó en Neon (PostgreSQL 18.7); la cuenta del facilitador se crea al iniciar; con clave incorrecta no se ingresa, y con la correcta se ve el evento y "Cerrar sesión"; tras 5 intentos fallidos desde un celular con datos móviles, el ingreso correcto desde otro equipo y otra red funcionó (sin captura de la respuesta del servidor).
- **Comprobado a mano en la URL pública (12 de diciembre), con las herramientas del navegador:** la cookie de sesión `JSESSIONID` sale con `HttpOnly`, `Secure` y `SameSite=Strict`. Sin captura adjunta.
- **No confirmado:** que el celular recibiera el bloqueo (429) tras el quinto fallo. Render no devolvió registros de solicitudes ni métricas HTTP para comprobarlo. La evidencia es indirecta: el ingreso correcto desde otra red funcionó, así que el límite no comparte una sola dirección entre clientes.
- **No medido:** cuánto tarda la primera solicitud tras la suspensión de Neon (cómputo suspendido a los 5 minutos sin uso) y el comportamiento bajo carga.

## Revisar si
Se necesita más de una instancia, datos que deban conservarse con garantías, o más tráfico que el plan gratuito: habría que pasar a un plan de pago y mover la sesión y el límite a la base.
