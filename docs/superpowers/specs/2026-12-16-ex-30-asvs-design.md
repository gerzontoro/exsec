# EX-30: revisar la seguridad con ASVS nivel 1

## Para qué
Poder mostrar qué controles de ASVS 5.0.0 nivel 1 cumple ExSec, con evidencia, y corregir las brechas.

**Se termina cuando:** existe `docs/asvs-nivel-1.md` con los 70 requisitos, cada uno con su evidencia, su pendiente o el motivo por el que no aplica.

## Opciones consideradas

| Tema | Elegida | Descartadas |
| --- | --- | --- |
| Brechas | Corregirlas | Solo registrarlas; corregir únicamente cookies y documentos |
| Contraseña frente a la variable de entorno | La variable se aplica solo cuando cambia; un cambio hecho en la app se conserva | La variable solo crea la cuenta (obligaría a otro mecanismo de recuperación) |

Elegidas por Gerzon el 16 de diciembre. El cambio de contraseña se trata como parte del acceso protegido. Estimación: unas 8 horas en lugar de 3, con las horas que liberó EX-29.

## Diseño

### Cambio de contraseña (V6.2.1 a V6.2.8)
- `PUT /api/auth/password` con `currentPassword` y `newPassword`; exige sesión y CSRF.
- Respuestas: 204; 400 con `{"reason": "LENGTH" | "COMMON" | "SAME"}`; 403 si la actual es incorrecta; 429 tras 5 fallos (mismo límite que el ingreso).
- Mínimo 12 caracteres y máximo 72 bytes, sin reglas de composición y sin recortar ni alterar la clave.
- Se rechaza si está (sin distinguir mayúsculas) en una lista de 5.000 contraseñas comunes de 12 o más caracteres. El origen y la licencia van junto al archivo.
- Al cambiarla se renueva el id de la sesión actual.
- Pantalla «Cambiar contraseña» desde la barra de sesión; al volver, el ejercicio sigue donde estaba.

### Variable de entorno
- Migración V2: `facilitator.env_password_hash`, el hash de la última contraseña aplicada desde `EXSEC_FACILITATOR_PASSWORD`.
- Al arrancar: cuenta nueva, se crea; variable distinta de la última aplicada, se aplica; variable igual, no se toca nada.
- En el primer arranque tras la migración la columna está vacía y se aplica la variable, como hoy.

### Cookies (V3.3.1)
`__Host-JSESSIONID` y `__Host-XSRF-TOKEN`, ambas con `Secure` y `Path=/`. Se comprueba con Playwright en `http://localhost`.

### Sesión vencida (V14.3.1)
- La interfaz vuelve al ingreso cuando pasan 60 minutos desde su última solicitud. No consulta al servidor, para no alargar la sesión.
- El cierre de sesión responde con `Clear-Site-Data: "cache", "storage"`.

### Documentos (V2.1.1, V8.1.1, V15.1.1)
Reglas de validación, reglas de autorización y plazos para actualizar dependencias con vulnerabilidades.

## Pruebas
Las del backend se escriben primero y deben fallar en el CI. El recorrido de Playwright suma el cambio de contraseña (ida y vuelta) y el nombre de las cookies.

## Fuera de alcance
Requisitos de nivel 2 y 3, segundo factor, recuperación de contraseña por correo y varios usuarios. Las versiones de TLS dependen de Render: si no se pueden ajustar, quedan registradas.
