# ADR 0004: acceso del facilitador con sesión, cookie y Spring Security

Fecha: 9 de diciembre de 2026. Estado: aceptada.

## Contexto
Solo el facilitador usa la aplicación, desde un navegador, y hay una sola cuenta. La interfaz y la API salen del mismo origen (un solo contenedor). La amenaza principal es que alguien llegue a los ejercicios sin permiso (A1, A2, A3 y A13 de [modelo-amenazas.md](../modelo-amenazas.md)).

## Decisión
- **Spring Security** con sesión en el servidor y cookie `__Host-JSESSIONID` (`HttpOnly`, `Secure`, `SameSite=Strict`, sin `Domain`). La sesión expira a los 60 minutos sin uso; la interfaz también vuelve al ingreso tras 60 minutos sin actividad.
- **Todo se deniega por defecto.** `/api/**` exige sesión (responde 401, no redirige) y solo se permiten el login, el token CSRF y `/error`.
- **Protección CSRF** con cookie `__Host-XSRF-TOKEN` (EX-30; antes `XSRF-TOKEN`) que la interfaz devuelve en el encabezado `X-XSRF-TOKEN`.
- **Una cuenta,** creada al iniciar desde las variables `EXSEC_FACILITATOR_USERNAME` y `EXSEC_FACILITATOR_PASSWORD` (12 a 72 bytes). Se guarda con hash bcrypt en la tabla `facilitator`. Sin las variables nadie puede entrar. **Desde EX-30** el facilitador cambia su contraseña desde la aplicación (`PUT /api/auth/password`; mínimo 12 caracteres, fuera de las 5.000 más comunes). La variable de entorno solo se vuelve a aplicar cuando su valor cambia (columna `env_password_hash`): un cambio hecho en la aplicación sobrevive a los reinicios, y cambiar la variable sirve para recuperar la cuenta.
- **Login propio** (`POST /api/auth/login`, JSON) en vez del formulario de Spring: la interfaz es una SPA. Cambia el id de sesión al entrar, responde igual si falla el usuario o la clave, y bloquea 15 minutos tras 5 fallos desde la misma dirección (429).

## Alternativas
- **JWT en el navegador:** no se pueden revocar fácilmente y guardarlos donde JavaScript los lee los expone a XSS. Con un solo servidor, la sesión es más simple y segura.
- **HTTP Basic:** no permite cerrar sesión y deja la clave en cada solicitud.
- **Proveedor externo (Auth0, Keycloak, OAuth):** más piezas y cuentas externas para un solo usuario.
- **Formulario de login de Spring:** es para páginas generadas en el servidor; con React obliga a redirecciones y a una página de login aparte.

## Consecuencias
- Pocas piezas y sin servicios externos; la sesión se puede cerrar desde el servidor.
- La sesión vive en memoria: se pierde al reiniciar el contenedor (en el plan gratuito de Render, tras suspenderse). El facilitador solo tendría que volver a ingresar; los datos del ejercicio están en la base.
- El límite de intentos también está en memoria y es por dirección: no frena un ataque repartido entre muchas direcciones.
- **Para EX-19 (despliegue):** (1) detrás del proxy de Render hay que activar `server.forward-headers-strategy=native`; si no, todas las solicitudes parecen venir de la misma dirección y compartirían el límite de intentos; (2) hay que abrir los archivos de la interfaz, porque hoy toda ruta fuera de `/api/**` se deniega; (3) comprobar en la URL pública que la cookie de sesión sale con `Secure` y `SameSite`.

## Revisar si
Hay más de un facilitador o varias empresas (hoy fuera del alcance), o si se despliega con más de una instancia (la sesión y el límite tendrían que moverse a la base).

## Fuentes
[Spring Security: protección CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html) y [Spring Security: persistencia de la autenticación](https://docs.spring.io/spring-security/reference/servlet/authentication/persistence.html), consultadas el 9 de diciembre de 2026.
