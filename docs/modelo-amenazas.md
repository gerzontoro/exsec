# Modelo de amenazas STRIDE (EX-16)

Fecha: 5 de diciembre de 2026. Alcance: diseño de la versión 1.

**Estado actual:** existe una API de solo lectura (`GET /api/events/{number}`) sin autenticación y una pantalla que la consume. No hay base de datos, inicio de sesión ni despliegue. Salvo que se indique, las respuestas de este documento están **planificadas, no implementadas ni probadas**.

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

## Condición antes de publicar

No desplegar datos de ejercicios en una URL pública sin el acceso protegido. EX-19 (despliegue) está antes que EX-20 (acceso): hasta terminar EX-20, la demo publica solo el evento ficticio de lectura.

## Revisión

Revisar al terminar EX-20 y en EX-30 (ASVS nivel 1): marcar cada respuesta como verificada o pendiente.
