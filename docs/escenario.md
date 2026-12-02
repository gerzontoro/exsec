# Escenario: Distribuidora El Ejemplo (EX-06)

Estado: borrador sin probar (versión 2). Empresa, personas y hechos ficticios. No compartir con los participantes antes de la prueba.

## Situación inicial

Distribuidora El Ejemplo recibe pedidos por correo, factura desde un sistema propio instalado en un servidor y despacha cada día a las 11:00. Hoy es lunes.

## Cómo funciona

Los eventos ocurren siempre en el mismo orden. En cada uno el equipo discute, elige **una** opción y nombra un responsable. El facilitador lee la consecuencia. Algunas decisiones cambian lo que ocurre más adelante.

| Marca | Se activa cuando | Afecta a |
| --- | --- | --- |
| **Equipo desconectado** | Evento 1, opción C | Evento 2 |
| **Pruebas perdidas** | Evento 2, opción A o C | Evento 6 |
| **Clientes avisados** | Evento 5, opción C | Evento 7 |

Las marcas las ve solo el facilitador.

## Evento 1 (08:30): el adjunto

Operaciones cuenta que el viernes abrió un adjunto llamado "orden de compra urgente". Hoy su computador está lento y algunos archivos tienen nombres extraños.

**¿Qué hacen primero?**

| Opción | Consecuencia |
| --- | --- |
| A. Reiniciar el equipo y observar | Siguen tomando pedidos, pero el problema continúa |
| B. Pedir a TI que lo revise a distancia | TI responde en una hora; mientras tanto el equipo sigue conectado a la red |
| C. Desconectar el equipo de la red | Los pedidos de ese equipo quedan detenidos hasta avisar y revisar. Se activa **Equipo desconectado** |

## Evento 2 (09:15): archivos bloqueados

Aparece un mensaje que exige un pago. El sistema de facturación no abre.

- **Con Equipo desconectado:** están afectados ese computador y el servidor.
- **Sin Equipo desconectado:** además, otros 3 computadores muestran el mensaje.

**¿Cómo frenan el avance?**

| Opción | Consecuencia |
| --- | --- |
| A. Apagar todos los equipos de la oficina | El avance se frena, pero se pierde información que está en la memoria de los equipos y se detiene incluso lo no afectado. Se activa **Pruebas perdidas** |
| B. Desconectar de la red los equipos afectados | El avance se frena y se conservan las pistas para investigar. Nadie puede usar esos equipos |
| C. Reinstalar los equipos afectados desde cero | Quedan limpios, pero se borran pistas y datos. Se activa **Pruebas perdidas** |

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
| C. Descargar los pedidos desde el correo en un computador personal | Se recuperan pedidos, pero se expone la cuenta en un equipo que nadie revisó |

## Evento 5 (11:30): el mensaje a un cliente

Un cliente llama: recibió un correo desde la cuenta de la empresa que pide pagar en otra cuenta bancaria.

**¿Qué comunican?**

| Opción | Consecuencia |
| --- | --- |
| A. Avisar solo al cliente que llamó | Se evita alarma, pero los demás clientes no saben del riesgo |
| B. Esperar a tener más información | No se comunica algo que luego haya que corregir, pero el riesgo sigue y otros clientes pueden pagar a la cuenta falsa |
| C. Avisar hoy a todos los clientes por teléfono | Toma horas y genera preguntas, pero los clientes quedan alertados. Se activa **Clientes avisados** |

## Evento 6 (14:00): los respaldos

El disco conectado al servidor también está bloqueado. El disco guardado aparte tiene 6 días y nunca se ha probado recuperar información desde él.

- **Con Pruebas perdidas:** TI no puede confirmar cómo entró el atacante ni qué alcanzó.

**¿Cómo recuperan la información?**

| Opción | Consecuencia |
| --- | --- |
| A. Recuperarla directamente en el servidor afectado | Parece más rápido, pero el servidor puede volver a infectarse y se arriesga la única copia |
| B. Probar la copia en otro computador | Demora hasta mañana, pero se sabrá si sirve y si el equipo está limpio. Faltarán 6 días de datos |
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

## Cierre y tareas posibles para el plan

| Evento | Si quedó débil, tarea sugerida |
| --- | --- |
| 1 | Definir cómo avisar de correos y equipos sospechosos |
| 2 | Escribir los pasos para desconectar un equipo y conservar las pistas |
| 3 | Nombrar quién dirige, su suplente y los contactos, incluido a quién reportar |
| 4 | Preparar la toma de pedidos sin sistema |
| 5 | Redactar un aviso a clientes, definir el medio alternativo y cambiar claves desde un equipo limpio |
| 6 | Probar la recuperación desde la copia y mantener una copia desconectada |
| 7 | Definir con ayuda externa quién decide ante una exigencia de pago y a quién informar |

## Referencias y límites

Las opciones de desconexión, pruebas y recuperación se basan en la [guía StopRansomware de CISA](https://www.cisa.gov/stopransomware/ransomware-guide). Los horarios, costos y consecuencias son supuestos del escenario. No es asesoría legal ni técnica para un incidente real; falta la revisión de una persona con experiencia en TI.
