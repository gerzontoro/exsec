# Guion de facilitación (EX-07)

**Versión:** 1.0 — borrador para prueba en papel  
**Duración objetivo:** 45 minutos de sesión  
**Participantes:** 3 personas (dueño o gerente, encargado de operaciones y encargado de TI)  
**Facilitador:** autor del proyecto  
**Escenario:** Distribuidora El Ejemplo (ver [escenario.md](./escenario.md))

> **Importante:** esta pauta es para el facilitador. No se entrega a los participantes antes de la prueba: contiene consecuencias y marcas internas del escenario. La empresa, las personas y los hechos son ficticios.

## 1. Propósito y resultado esperado

Al terminar, el grupo debería poder:
1. Identificar quién dirige la respuesta y a quién llamar.
2. Acordar primeras acciones para contener el incidente y mantener la operación.
3. Reconocer el estado de los respaldos y definir tareas pendientes para recuperar información.

El resultado será un plan de emergencia de una página con **hasta cinco tareas**, cada una con responsable y plazo.

## 2. Roles

| Persona | Rol | Aporte esperado |
| --- | --- | --- |
| Facilitador (autor) | Conduce, lee, pregunta, controla el tiempo y registra. No decide por el grupo ni entrega respuestas técnicas. | Neutralidad y registro |
| Participante 1 | Dueño o gerente | Prioridades del negocio, autoridad, costos, clientes y coordinación |
| Participante 2 | Encargado de operaciones | Pedidos, despachos, continuidad y comunicación interna |
| Participante 3 | Encargado de TI | Equipos, red, sistemas, respaldos, evidencia y recuperación |

No se espera que una persona conozca todas las respuestas. Si no saben algo, deben decirlo: se registra como brecha, no como error del participante.

## 3. Preparación antes de la sesión

**No cuenta dentro de los 45 minutos.** La ficha EX-05 se completa antes del inicio y toma aproximadamente 10 minutos.

- [ ] Tener este guion y el [escenario](./escenario.md) disponibles para el facilitador.
- [ ] Imprimir o abrir una copia de la [ficha de emergencia](./ficha-emergencia.md).
- [ ] Preparar una hoja para decisiones, responsables, horas, dudas y observaciones.
- [ ] Tener un cronómetro y asignar los tres roles.
- [ ] Usar únicamente datos ficticios. Nunca pedir ni registrar contraseñas.
- [ ] Confirmar que los participantes no hayan leído el escenario.

**Indicación para completar la ficha (leer):**

> Antes del simulacro vamos a completar una ficha de emergencia. Anotaremos qué información tendría disponible la empresa ante un incidente. Si no conocen un dato, escriban “NO DEFINIDO”; eso también es un hallazgo. Usaremos solo datos ficticios y no anotaremos contraseñas.

**Qué preguntar al terminar:** ¿Hubo alguna pregunta difícil de responder o que no se entendiera? ¿Qué dato importante no pudieron definir?

**Qué registrar:** tiempo utilizado, campos con “NO DEFINIDO”, dudas y quién aportó cada dato.

## 4. Agenda de la sesión (45 minutos)

La ficha EX-05 se completa antes de iniciar el cronómetro.

| Minutos | Etapa | Duración |
| --- | --- | ---: |
| 00:00–03:00 | Bienvenida y explicación | 3 min |
| 03:00–07:00 | Preguntas iniciales | 4 min |
| 07:00–09:00 | Reglas del ejercicio | 2 min |
| 09:00–30:00 | Siete eventos | 21 min |
| 30:00–34:00 | Reflexión y síntesis | 4 min |
| 34:00–38:00 | Preguntas finales | 4 min |
| 38:00–43:00 | Plan de acción | 5 min |
| 43:00–45:00 | Cierre y evaluación | 2 min |

Reserva aproximadamente 3 minutos por evento. Si una conversación se extiende, pide una decisión provisional y registra el tema para el plan. No elimines eventos ni cambies su orden.

## 5. Desarrollo paso a paso

### Paso 1. Bienvenida y explicación (00:00–03:00)

**Leer en voz alta:**

> Gracias por participar. Hoy haremos un ejercicio ficticio para practicar cómo respondería una empresa pequeña ante un incidente de ciberseguridad. No es una prueba de conocimientos ni estamos evaluando a ninguna persona. Nos interesa conversar, tomar decisiones y descubrir qué convendría preparar.
>
> Participarán desde sus roles: gerencia, operaciones y TI. No necesitan saberlo todo. Si algo no está definido o no saben qué hacer, díganlo con confianza. Yo presentaré las situaciones, haré preguntas y registraré las decisiones; no decidiré por ustedes.
>
> Tendremos siete eventos. En cada uno conversarán, elegirán una alternativa y nombrarán a una persona responsable.

**Preguntar:** ¿Está claro el propósito y el rol de cada persona? ¿Hay alguna duda antes de comenzar?

**Registrar:** dudas iniciales y hora real de inicio.

### Paso 2. Preguntas iniciales (03:00–07:00)

**Leer en voz alta:**

> Antes de ver el escenario, quiero conocer cuánta confianza tiene cada uno para enfrentar algunas situaciones. Respondan individualmente, sin conversar. No hay respuestas buenas o malas. Usen una escala de 1 a 5.

- **1:** No tengo confianza.
- **2:** Tengo poca confianza.
- **3:** Tengo confianza intermedia.
- **4:** Tengo bastante confianza.
- **5:** Tengo confianza total.

| Código | Afirmación |
| --- | --- |
| P1 | Sé quién debería dirigir la respuesta ante un incidente de ciberseguridad y a quién contactar. |
| P2 | Tengo confianza en que podríamos tomar las primeras medidas para contener un ataque y mantener la operación. |
| P3 | Tengo confianza en que podríamos determinar si una copia de respaldo sirve para recuperar información y qué hacer si no sirve. |

**Preguntar:** ¿Alguien quiere explicar brevemente algún puntaje? (Voluntario; no debatir ni corregir).

**Registrar:** puntaje individual de cada participante para P1, P2 y P3. Se repetirán exactamente estas afirmaciones al final.

### Paso 3. Reglas del ejercicio (07:00–09:00)

**Leer en voz alta:**

> La empresa se llama Distribuidora El Ejemplo. Es ficticia. Imaginen que hoy es lunes: la empresa recibe pedidos por correo, factura con un sistema propio y despacha todos los días a las 11:00.
>
> En cada evento leeré una situación y sus alternativas. Conversen desde sus roles, acuerden una sola opción y nombren a una persona responsable. Después les contaré qué ocurre y seguiremos. No hay una solución perfecta: cada alternativa tiene consecuencias.
>
> Si necesitan información que no aparece, pueden preguntar. Les diré si está disponible o si no está definida.

**Preguntar:** ¿Se entiende cómo se tomarán y registrarán las decisiones?

**Instrucción privada:** abrir [escenario.md](./escenario.md). Leer solo la situación y las alternativas. No adelantar consecuencias ni mostrar las marcas internas.

### Paso 4. Eventos del escenario (09:00–30:00)

**Procedimiento común (máximo 3 minutos por evento):**
1. Leer título, hora, situación y alternativas del evento en [escenario.md](./escenario.md).
2. Hacer la pregunta principal indicada abajo y, si hace falta, las preguntas de apoyo.
3. Dar hasta 2 minutos para conversar.
4. Pedir una sola opción (A, B o C) y el nombre de la persona responsable.
5. Registrar opción, responsable, hora y motivo breve.
6. Leer la consecuencia correspondiente en el escenario.
7. Actualizar en privado las marcas del facilitador, si corresponde.

No recomiendes una alternativa ni señales cuál sería correcta. Si no hay acuerdo, registra el desacuerdo y pide una opción provisional para continuar.

#### Evento 1 — 08:30: el adjunto

**Leer:** situación y alternativas del Evento 1.

**Pregunta principal:** ¿Qué hacen primero frente a este computador que presenta señales extrañas?

**Preguntas de apoyo:**
- **Gerencia:** ¿Quién puede autorizar o pedir que se detenga el trabajo de ese equipo?
- **Operaciones:** ¿Qué trabajo se interrumpiría si el equipo deja de usarse?
- **TI:** ¿Qué harías primero para reducir el riesgo sin perder información que ayude a entender lo ocurrido?

**Pedir:** ¿A, B o C? ¿Quién queda responsable?

**Registrar:** opción, responsable, hora, motivo y dudas.

**Solo facilitador:** si eligen C, activar **Equipo desconectado**. No mencionar la marca.

#### Evento 2 — 09:15: archivos bloqueados

**Leer:** situación del Evento 2 y aplicar la variante según **Equipo desconectado**.

**Pregunta principal:** El sistema de facturación no abre y aparece un mensaje que exige un pago. ¿Qué hacen para frenar el avance?

**Preguntas de apoyo:**
- **Gerencia:** ¿Quién autoriza detener equipos o actividades?
- **Operaciones:** ¿Qué equipos o tareas deben detenerse y cómo afecta al trabajo?
- **TI:** ¿Cómo aislarías los equipos afectados y qué información conviene conservar?

**Pedir:** ¿A, B o C? ¿Quién queda responsable?

**Registrar:** opción, responsable, hora, motivo y dudas.

**Solo facilitador:** si eligen A o C, activar **Pruebas perdidas**. No mencionar la marca.

#### Evento 3 — 09:45: quién se hace cargo

**Leer:** situación y alternativas del Evento 3.

**Pregunta principal:** Hay preguntas distintas dirigidas a distintas personas y nadie sabe quién coordina. ¿Cómo organizan la respuesta?

**Preguntas de apoyo:**
- **Gerencia:** ¿Quién debe dirigir y cómo se repartirán las decisiones?
- **Operaciones:** ¿A quién informarás los cambios y quién coordinará las prioridades?
- **TI:** ¿Qué decisiones técnicas necesitas comunicar y qué apoyo externo podría ser necesario?

**Pedir:** ¿A, B o C? ¿Quién queda responsable?

**Registrar:** opción, responsable, hora, motivo y dudas.

#### Evento 4 — 10:30: los despachos

**Leer:** situación y alternativas del Evento 4.

**Pregunta principal:** Los camiones salen a las 11:00, pero los pedidos están en el sistema bloqueado. ¿Cómo mantienen la operación?

**Preguntas de apoyo:**
- **Gerencia:** ¿Qué servicio o compromiso con clientes es prioritario?
- **Operaciones:** ¿Cómo registrarías y verificarías pedidos si el sistema no está disponible?
- **TI:** ¿Qué alternativas evitarían usar equipos o cuentas que no han sido revisados?

**Pedir:** ¿A, B o C? ¿Quién queda responsable?

**Registrar:** opción, responsable, hora, motivo y dudas.

#### Evento 5 — 11:30: el mensaje a un cliente

**Leer:** situación y alternativas del Evento 5.

**Pregunta principal:** Un cliente recibió un correo desde la cuenta de la empresa que le pide transferir dinero a otra cuenta. ¿Qué comunican y a quién?

**Preguntas de apoyo:**
- **Gerencia:** ¿Quién autoriza el mensaje y qué información se puede confirmar?
- **Operaciones:** ¿Cómo avisarías al equipo para que no siga instrucciones sospechosas?
- **TI:** ¿Qué medidas tomarías sobre la cuenta de correo y desde qué equipo o canal comunicarías?

**Pedir:** ¿A, B o C? ¿Quién queda responsable?

**Registrar:** opción, responsable, hora, destinatarios y dudas.

**Solo facilitador:** si eligen C, activar **Clientes avisados**. No mencionar la marca.

#### Evento 6 — 14:00: los respaldos

**Leer:** situación del Evento 6 y aplicar la variante según **Pruebas perdidas**.

**Pregunta principal:** El disco conectado al servidor está bloqueado. La copia guardada aparte tiene seis días y nunca se ha probado recuperar información desde ella. ¿Cómo deciden recuperar la información?

**Preguntas de apoyo:**
- **Gerencia:** ¿Qué pérdida de información y cuánto tiempo sin operar puede aceptar el negocio?
- **Operaciones:** ¿Qué pedidos o registros de los últimos días habría que reconstruir?
- **TI:** ¿Cómo comprobarías la copia sin arriesgarla ni usar un equipo comprometido?

**Pedir:** ¿A, B o C? ¿Quién queda responsable?

**Registrar:** opción, responsable, hora, antigüedad de la copia, si se ha probado y dudas.

#### Evento 7 — 16:00: la amenaza

**Leer:** situación del Evento 7 y aplicar la variante según **Clientes avisados**.

**Pregunta principal:** Los atacantes dan 24 horas para pagar o publicarán datos de clientes. ¿Qué deciden hacer y quién debe participar en esa decisión?

**Preguntas de apoyo:**
- **Gerencia:** ¿Quién tiene autoridad para decidir y qué apoyo externo necesita?
- **Operaciones:** ¿Cómo se mantendrá informados a los clientes y al equipo?
- **TI:** ¿Qué se puede recuperar realmente y qué riesgos siguen existiendo aunque se pague?

**Pedir:** ¿A, B o C? ¿Quién queda responsable?

**Registrar:** opción, responsable, hora, personas de apoyo y dudas.

### Paso 5. Reflexión y síntesis (30:00–34:00)

**Leer en voz alta:**

> Ya terminamos los siete eventos. Revisemos cómo funcionó la respuesta del equipo. No buscamos justificar las decisiones: queremos identificar qué ayudó, qué faltó y qué convendría preparar antes de una situación real.

**Preguntar:**
1. ¿Qué decisión fue la más difícil y por qué?
2. ¿En qué momento faltó información, autoridad o coordinación?
3. ¿Qué cosa concreta habría ayudado a responder mejor?

**Preguntar a cada rol:**
- **Gerencia:** ¿Tuviste claridad sobre quién decidía y qué debías autorizar?
- **Operaciones:** ¿Pudiste identificar cómo mantener el trabajo y comunicar interrupciones?
- **TI:** ¿Tuviste claridad sobre cómo contener el problema y comprobar la recuperación?

**Registrar:** dificultades, información ausente, desacuerdos y mejoras. Las tareas se priorizan en el paso 7.

### Paso 6. Preguntas finales (34:00–38:00)

**Leer en voz alta:**

> Respondan nuevamente las mismas afirmaciones del inicio, individualmente y usando la misma escala de 1 a 5. Así podremos comparar cómo cambió su confianza. No es una nota ni una evaluación personal.

Repetir exactamente la escala y las afirmaciones P1, P2 y P3 del Paso 2.

**Preguntar:** ¿Qué aprendiste o qué cambió en tu forma de ver la preparación ante un incidente? ¿Hay alguna respuesta que quieras explicar?

**Registrar:** puntajes finales individuales y comentarios. Un puntaje mayor no demuestra que el equipo ya esté preparado; solo refleja confianza declarada.

### Paso 7. Plan de acción (38:00–43:00)

**Leer en voz alta:**

> Vamos a convertir lo que descubrimos en acciones concretas. No intentaremos resolver todo hoy. Elegiremos hasta cinco tareas prioritarias. Cada una debe tener una persona responsable y un plazo.

**Preguntar:**
1. ¿Qué es lo más urgente que deberíamos dejar definido antes de un incidente?
2. ¿Qué tarea mejoraría la capacidad de contener el ataque?
3. ¿Qué debemos preparar para mantener la operación?
4. ¿Qué falta comprobar sobre los respaldos y la recuperación?
5. ¿Qué otra tarea es prioritaria?

**Instrucción privada:** usar como referencia las tareas sugeridas al final de [escenario.md](./escenario.md), pero no copiarlas automáticamente. Priorizar con el grupo hasta cinco tareas que respondan a sus brechas.

| Prioridad | Tarea concreta | Responsable | Plazo |
| --- | --- | --- | --- |
| 1 | | | |
| 2 | | | |
| 3 | | | |
| 4 | | | |
| 5 | | | |

**Comprobar:** que cada tarea indique una acción concreta, una persona responsable y un plazo comprensible. Si no pueden asignarlos, escribir **NO DEFINIDO**; no inventar una asignación.

### Paso 8. Cierre y evaluación de la sesión (43:00–45:00)

**Leer en voz alta:**

> Gracias por participar. El objetivo era practicar decisiones y encontrar cosas que la empresa debería preparar, no evaluar sus conocimientos. Las tareas acordadas son el resultado principal. También registraré qué partes del guion fueron claras, cuáles generaron dudas y cuánto duró la sesión, para mejorar el ejercicio.

**Preguntar:**
- ¿Qué parte fue confusa o difícil de seguir?
- ¿Hubo alguna palabra, instrucción o situación que no se entendiera?
- ¿Qué cambiarían para que otra empresa pequeña pueda realizar este ejercicio?

**Registrar:** hora de término, duración, dudas, términos confusos, pasos que excedieron el tiempo y sugerencias.

## 6. Registro consolidado del facilitador

### Decisiones

| Evento | Opción | Responsable | Hora | Motivo o comentario |
| --- | --- | --- | --- | --- |
| 1. El adjunto | | | | |
| 2. Archivos bloqueados | | | | |
| 3. Quién se hace cargo | | | | |
| 4. Los despachos | | | | |
| 5. Mensaje a un cliente | | | | |
| 6. Los respaldos | | | | |
| 7. La amenaza | | | | |

### Confianza antes y después

| Participante / rol | P1 antes | P1 después | P2 antes | P2 después | P3 antes | P3 después |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Dueño o gerente | | | | | | |
| Operaciones | | | | | | |
| TI | | | | | | |

### Observaciones

| Aspecto | Registro |
| --- | --- |
| Hora de inicio y término | |
| Duración total (meta: 45 min o menos) | |
| Tiempo para completar ficha EX-05 (previo) | |
| Pasos que generaron dudas | |
| Palabras o términos no comprendidos | |
| Preguntas que no ayudaron a conversar | |
| Eventos que necesitaron más tiempo | |
| Objetivos que el grupo pudo demostrar | |
| Mejoras propuestas | |

## 7. Reglas para el facilitador

- Mantener neutralidad. No enseñar ni corregir durante las decisiones.
- Leer situaciones y alternativas sin adelantar consecuencias.
- No mostrar las marcas **Equipo desconectado**, **Pruebas perdidas** ni **Clientes avisados**.
- Respetar el orden y las consecuencias de [escenario.md](./escenario.md).
- Dar espacio a los tres roles; invitar a participar a quien haya hablado menos.
- Si una pregunta no se entiende, repetirla o aclarar palabras sin sugerir una respuesta. Registrar la dificultad.
- Si el grupo no sabe qué hacer, preguntar qué información necesitaría o quién podría ayudar.
- No convertir el ejercicio en asesoría para un incidente real. Las consecuencias son supuestos ficticios.
- No pedir información real sensible, contraseñas ni detalles de sistemas reales.
- Si aparece un incidente real durante la sesión, detener la simulación y tratarlo fuera del ejercicio.

## 8. Criterios para evaluar esta prueba

| Criterio | Evidencia |
| --- | --- |
| Duración | Sesión en 45 minutos o menos; ficha completada previamente |
| Claridad | Se entienden instrucciones, eventos y alternativas sin explicaciones extensas |
| Participación | Los tres roles aportan en las decisiones |
| Decisión | Cada evento registra opción y responsable, o deja constancia del desacuerdo |
| Objetivo 1 | Respuestas finales identifican quién dirige y a quién contactar |
| Objetivo 2 | Decisiones y plan reflejan contención y continuidad |
| Objetivo 3 | Se reconoce el estado de respaldos y se definen tareas para comprobar o mejorar la recuperación |
| Resultado | Plan de hasta cinco tareas, responsables y plazos o brechas explícitas |
| Mejora | Se registran instrucciones, preguntas o términos que deben corregirse |

**Límite:** como el facilitador es el autor y conoce el material, esta prueba no demuestra que una persona externa o sin experiencia pueda guiar el ejercicio sin apoyo. Esa validación requiere otra prueba.

## 9. Material relacionado

- [Objetivos y prueba en papel (EX-04 y EX-08)](./objetivos.md)
- [Ficha de emergencia (EX-05)](./ficha-emergencia.md)
- [Escenario: Distribuidora El Ejemplo (EX-06)](./escenario.md)
- [Comparación con Exercise in a Box (EX-03)](./comparacion-exercise-in-a-box.md)
