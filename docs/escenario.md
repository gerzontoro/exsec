# Escenario: Distribuidora El Ejemplo (EX-06, corregido en EX-09)

Estado: versión 3, **sin probar**. La versión 2 se probó una vez el 2 de diciembre de 2026. Empresa, personas y hechos ficticios. No compartir con los participantes antes de la prueba.

La aplicación usa una copia en [distribuidora-v3.json](../backend/src/main/resources/scenario/distribuidora-v3.json). Si cambia un texto aquí, hay que cambiarlo allí.

## Situación inicial

Distribuidora El Ejemplo recibe pedidos por correo, factura desde un sistema propio instalado en un servidor (el computador central) y despacha cada día a las 11:00. Hoy es lunes.

## Cómo funciona

Los eventos ocurren siempre en el mismo orden. En cada uno el equipo discute, elige **una** opción y nombra un responsable de ejecutarla. Si no hay acuerdo en 2 minutos de conversación, **decide el dueño o gerente** y el facilitador anota el desacuerdo o la alternativa propuesta. El facilitador lee la consecuencia. Algunas decisiones cambian lo que ocurre más adelante.

**Desconectar de la red** significa sacar el cable de red y apagar el Wi-Fi del equipo, **sin apagarlo**. Así deja de comunicarse con los demás.

| Marca | Se activa cuando | Afecta a |
| --- | --- | --- |
| **Equipo desconectado** | Evento 1, opción C | Evento 2 |
| **Pruebas perdidas** | Evento 2, opción A o C | Evento 6 |
| **Clientes avisados** | Evento 5, opción C | Evento 7 |

Las marcas las ve solo el facilitador.

## Evento 1 (08:30): el adjunto

Operaciones cuenta que el viernes abrió un archivo adjunto a un correo, llamado "orden de compra urgente". Hoy su computador está lento y algunos archivos tienen nombres extraños.

**¿Qué hacen primero?**

| Opción | Consecuencia |
| --- | --- |
| A. Reiniciar el computador y observar | Siguen tomando pedidos, pero el problema continúa |
| B. Pedir a TI que lo revise a distancia, con el computador conectado | TI responde en una hora; mientras tanto el computador puede afectar a otros |
| C. Desconectarlo de la red (sacar el cable y apagar el Wi-Fi, sin apagarlo) y avisar a TI | Los pedidos de ese computador quedan detenidos hasta revisarlo. Se activa **Equipo desconectado** |

## Evento 2 (09:15): archivos bloqueados

Aparece un mensaje que exige un pago. El sistema de facturación no abre.

- **Con Equipo desconectado:** están afectados ese computador y el servidor.
- **Sin Equipo desconectado:** además, otros 3 computadores muestran el mensaje.

**¿Cómo frenan el avance?**

| Opción | Consecuencia |
| --- | --- |
| A. Apagar todos los equipos de la oficina | El avance se frena, pero se pierden pistas que solo existen mientras el equipo está encendido y se detiene incluso lo no afectado. Se activa **Pruebas perdidas** |
| B. Desconectar de la red los equipos afectados, sin apagarlos | El avance se frena y se conservan las pistas para investigar. Nadie puede usar esos equipos |
| C. Borrar los equipos afectados y volver a instalar los programas | Quedan limpios, pero se borran pistas y datos. Se activa **Pruebas perdidas** |

## Evento 3 (09:45): quién se hace cargo

El equipo hace preguntas distintas a distintas personas. Nadie sabe quién está dirigiendo.

**¿Cómo organizan la respuesta?**

| Opción | Consecuencia |
| --- | --- |
| A. El gerente dirige y reparte tareas | Hay un responsable y un registro de lo que ocurre. El gerente no conoce lo técnico y depende de lo que le informe TI |
| B. El encargado de TI dirige y decide todo | Se actúa rápido en lo técnico, pero nadie atiende a los clientes y se decide sin mirar costos |
| C. Pedir ayuda externa antes de organizar al equipo | Llega apoyo especializado, pero cuesta dinero y, mientras tanto, nadie dentro del equipo sabe qué hacer |

## Evento 4 (10:30): los despachos

Los camiones salen a las 11:00 y los pedidos del día están en el sistema bloqueado.

**¿Cómo mantienen la operación?**

| Opción | Consecuencia |
| --- | --- |
| A. Suspender los despachos de hoy | Se evitan errores, pero se pierden ventas y hay reclamos |
| B. Confirmar pedidos por teléfono y anotarlos a mano | Sale una parte, con atraso y posibles errores |
| C. Entrar al correo de la empresa desde un computador personal y descargar los pedidos | Se recuperan pedidos, pero la cuenta queda expuesta en un computador que nadie revisó |

## Evento 5 (11:30): el mensaje a un cliente

Un cliente llama: recibió un correo desde la cuenta de la empresa que pide pagar en otra cuenta bancaria.

**¿Qué comunican?**

| Opción | Consecuencia |
| --- | --- |
| A. Avisar solo al cliente que llamó | Se evita alarma, pero los demás clientes no saben del riesgo |
| B. Esperar a tener más información | No se comunica algo que luego haya que corregir, pero el riesgo sigue y otros clientes pueden pagar a la cuenta falsa |
| C. Avisar hoy a todos los clientes por teléfono | Toma horas y genera preguntas, pero los clientes quedan alertados. Se activa **Clientes avisados** |

## Evento 6 (14:00): los respaldos

El disco de respaldo conectado al servidor también está bloqueado. Hay otra copia en un disco guardado aparte: tiene 6 días y nunca se ha probado recuperar información desde ella.

- **Con Pruebas perdidas:** TI no puede confirmar cómo entró el atacante ni qué alcanzó.

**¿Cómo recuperan la información?**

| Opción | Consecuencia |
| --- | --- |
| A. Conectar el disco guardado al servidor afectado y recuperar ahí | Parece más rápido, pero el servidor puede volver a infectar y se arriesga la única copia |
| B. Probar la copia en otro computador, revisado y sin conexión a la red afectada | Demora hasta mañana, pero se sabrá si la copia sirve. Faltarán 6 días de datos |
| C. Instalar todo de nuevo y digitar los datos a mano | No depende de la copia, pero toma varios días |

## Evento 7 (16:00): la amenaza

Los atacantes dan 24 horas para pagar o publicarán datos de clientes.

- **Sin Clientes avisados:** además, un cliente informa que transfirió dinero a la cuenta falsa.

**¿Qué deciden?**

| Opción | Consecuencia |
| --- | --- |
| A. No pagar y seguir con la recuperación | El plazo vence y los datos podrían publicarse. Habrá que informar a los afectados con ayuda externa, lo que tiene costo |
| B. Responder a los atacantes para ganar tiempo | Puede aparecer más presión; no hay garantía de ganar tiempo |
| C. Pagar para recuperar los archivos y evitar la publicación | Se pierde el dinero sin garantía de recuperar archivos ni de evitar la publicación |

## Tareas posibles para el plan

Cada tarea elegida se anota con **acción, responsable y plazo**. Si falta un dato, se escribe NO DEFINIDO. El responsable y el plazo de esta tabla son sugerencias; decide el grupo.

| Evento | Tarea sugerida | Responsable sugerido | Plazo sugerido | Básico ANCI relacionado |
| --- | --- | --- | --- | --- |
| 1 | Enseñar al equipo a reconocer correos sospechosos y a quién avisar | Dueño | 2 semanas | Capacitar periódicamente |
| 2 | Escribir en una hoja los pasos para desconectar un computador sin apagarlo | TI | 1 semana | Respaldar periódicamente la información (menciona planes de respuesta a incidentes) |
| 3 | Nombrar quién dirige y su suplente, y completar los contactos de la ficha, incluido a quién reportar | Dueño | 1 semana | Respaldar periódicamente la información (menciona planes de respuesta a incidentes) |
| 4 | Crear una planilla impresa para tomar pedidos sin sistema | Operaciones | 2 semanas | Sin relación directa |
| 5 | Activar un segundo paso de verificación en el correo de la empresa | TI | 1 semana | Usar múltiples factores de autenticación (MFA) |
| 5 | Redactar un aviso a clientes, definir un medio alternativo y cambiar claves desde un computador revisado | Operaciones | 2 semanas | Sin relación directa |
| 6 | Probar la recuperación desde la copia y dejar una copia desconectada | TI | 2 semanas | Respaldar periódicamente la información |
| 7 | Definir con ayuda externa quién decide ante una exigencia de pago y a quién se informa | Dueño | 1 mes | Respaldar periódicamente la información (menciona planes de respuesta a incidentes) |

## Dudas de la prueba 1 (EX-09)

| Duda o hallazgo | Estado |
| --- | --- |
| "Desconectar de la red" no se entendió | Resuelto en el texto; falta probarlo |
| El grupo no llegó a acuerdo y gerencia sintió no tener voz | Regla escrita en "Cómo funciona"; falta probarla |
| El plan quedó sin responsables ni plazos | Tabla de tareas con acción, responsable y plazo; falta probarla |
| Faltaron alternativas | Registrado: no se agrega una opción abierta aún, porque no tendría consecuencia preparada. La alternativa propuesta se anota |
| Las consecuencias podrían ser varias | Registrado para después de la versión 1 |
| "Delegar" resultó confuso | Aclarado: a quien tuvo el rol de dueño le fue difícil delegar. Se agregan preguntas de apoyo en el guion 2.0; falta probarlas |
| La sesión duró 55 minutos con la ficha (meta: 45) | Decidido: la ficha se completa antes; la meta de 45 minutos es solo de la sesión. Falta probarlo |
| Objetivo 1 sin verificar; P1 y P3 juntan dos ideas | Resuelto en el guion 2.0 (también se separó P2); falta probarlo |
| La ruta con marcas activas no se probó | Pendiente: elegir C en los eventos 1 y 5 en el próximo piloto |
| No se registraron las respuestas de la ficha | Pendiente para la próxima sesión |

## Referencias y límites

- Las opciones de desconexión, pruebas y recuperación se basan en la [guía StopRansomware de CISA](https://www.cisa.gov/stopransomware/ransomware-guide).
- La relación con los básicos se contrastó con la *Guía 9 básicos de la ciberseguridad 2025* de la ANCI (disponible desde la [página de los 9 básicos](https://anci.gob.cl/noticias/los-9-basicos-de-la-ciberseguridad/)). Es una interpretación propia. En 2026 la ANCI abrió una [consulta pública](https://anci.gob.cl/noticias/consulta-publica-normativa-estandares-basicos-2026/) para hacer obligatorios seis de los nueve a los sujetos obligados por la Ley 21.663; no verifiqué una norma final. Este ejercicio no acredita cumplimiento.
- Los horarios, plazos, costos y consecuencias son supuestos. No es asesoría legal ni técnica para un incidente real. Falta la revisión de una persona con experiencia en TI.
