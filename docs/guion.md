# Guion de facilitación (EX-07, actualizado tras EX-09)

**Versión:** 2.0, **sin probar** (la 1.0 se probó el 2 de diciembre de 2026)
**Duración objetivo:** 45 minutos de sesión. La ficha se completa antes.
**Participantes:** 3 personas (dueño o gerente, operaciones y encargado de TI)
**Facilitador:** autor del proyecto
**Escenario:** Distribuidora El Ejemplo, versión 3 ([escenario.md](./escenario.md))

> La aplicación muestra lo que se lee y se pregunta en cada paso; la copia está en [guideTexts.ts](../frontend/src/guideTexts.ts). Si cambia un texto aquí, hay que cambiarlo allí.

> Esta pauta es para el facilitador. No se entrega a los participantes: contiene marcas internas del escenario. La empresa, las personas y los hechos son ficticios.

## 1. Resultado esperado

El grupo debería poder:
1. Identificar quién dirige la respuesta y a quién llamar.
2. Acordar primeras acciones para contener el incidente y mantener la operación.
3. Reconocer el estado de los respaldos y definir tareas pendientes.

Resultado: un plan de una página con **hasta cinco tareas**, cada una con acción, responsable y plazo.

## 2. Roles

| Persona | Aporte esperado |
| --- | --- |
| Facilitador | Lee, pregunta, controla el tiempo y registra. No decide ni da respuestas técnicas |
| Dueño o gerente | Prioridades, costos y clientes. Decide si no hay acuerdo y reparte responsabilidades |
| Operaciones | Pedidos, despachos y comunicación interna |
| Encargado de TI | Equipos, red, respaldos y recuperación |

No saber algo se registra como brecha, no como error.

## 3. Antes de la sesión (fuera de los 45 minutos)

- [ ] **Completar la ficha de emergencia** ([ficha-emergencia.md](./ficha-emergencia.md)), cerca de 10 minutos. Es requisito para empezar.
- [ ] Tener a mano este guion y el escenario.
- [ ] Preparar una hoja de registro y un cronómetro.
- [ ] Asignar los tres roles.
- [ ] Usar solo datos ficticios. Nunca pedir ni registrar contraseñas.
- [ ] Confirmar que nadie haya leído el escenario.

**Leer antes de la ficha:**

> Vamos a completar una ficha de emergencia. Si no conocen un dato, escriban "NO DEFINIDO"; eso también es un hallazgo. Usaremos solo datos ficticios y no anotaremos contraseñas.

**Preguntar al terminar:** ¿Qué pregunta fue difícil o no se entendió? ¿Qué dato no pudieron definir?

**Registrar:** tiempo usado, respuestas, filas con NO DEFINIDO y quién respondió cada una.

## 4. Agenda (45 minutos, estimada)

| Minutos | Paso | Duración |
| --- | --- | ---: |
| 00–02 | 1. Bienvenida | 2 |
| 02–05 | 2. Preguntas iniciales | 3 |
| 05–07 | 3. Reglas | 2 |
| 07–28 | 4. Siete eventos | 21 |
| 28–32 | 5. Reflexión | 4 |
| 32–36 | 6. Preguntas finales | 4 |
| 36–43 | 7. Plan de acción | 7 |
| 43–45 | 8. Cierre | 2 |

Anotar la hora real al comenzar cada paso y cada evento.

## 5. Paso a paso

### Paso 1. Bienvenida

**Leer:**

> Gracias por participar. Haremos un ejercicio ficticio para practicar cómo respondería una empresa pequeña ante un incidente de ciberseguridad. No es una prueba de conocimientos. Participarán como gerencia, operaciones y TI. No necesitan saberlo todo. Yo presentaré las situaciones y registraré las decisiones; no decidiré por ustedes.

**Preguntar:** ¿Está claro el propósito y el rol de cada persona?

### Paso 2. Preguntas iniciales

**Leer:**

> Respondan sin conversar, de 1 (no tengo confianza) a 5 (confianza total).

| Código | Afirmación |
| --- | --- |
| P1 | Sé quién debería dirigir la respuesta ante un incidente. |
| P2 | Sé a quién contactar ante un incidente. |
| P3 | Podríamos tomar las primeras medidas para frenar un ataque. |
| P4 | Podríamos seguir operando durante un ataque. |
| P5 | Podríamos comprobar si una copia de respaldo sirve. |
| P6 | Sabríamos qué hacer si la copia de respaldo no sirve. |

**Registrar:** puntaje de cada persona. Estas afirmaciones no son comparables con las de la prueba 1.

### Paso 3. Reglas

**Leer:**

> La empresa se llama Distribuidora El Ejemplo y es ficticia. Hoy es lunes: recibe pedidos por correo, factura desde un sistema propio instalado en un servidor, que es el computador central, y despacha cada día a las 11:00.
>
> En cada evento conversarán, elegirán una sola opción y nombrarán un responsable de ejecutarla. Tienen 2 minutos. Si no hay acuerdo, decide el dueño o gerente, y yo anoto la otra propuesta. Después leeré la consecuencia.
>
> "Desconectar de la red" significa sacar el cable de red y apagar el Wi-Fi del equipo, sin apagarlo. Así deja de comunicarse con los demás.

**Preguntar:** ¿Se entiende cómo se decide? ¿Hay alguna palabra que no esté clara?

### Paso 4. Eventos

**En cada evento (cerca de 3 minutos):**
1. Leer la situación y las opciones desde el escenario, con la variante que corresponda.
2. Hacer la pregunta principal y, si hace falta, las de apoyo.
3. Dar 2 minutos. Si no hay acuerdo, **decide el dueño o gerente**.
4. Pedir la opción y el responsable. Si cuesta repartir, preguntar al dueño: "¿A quién se lo encargas?".
5. Registrar opción, responsable, hora, motivo (por qué esa opción) y desacuerdo o alternativa.
6. Leer la consecuencia.
7. Actualizar las marcas en privado.

| Evento | Pregunta principal | Apoyo: gerencia / operaciones / TI | Solo facilitador |
| --- | --- | --- | --- |
| 1. El adjunto (08:30) | ¿Qué hacen primero? | ¿Quién puede detener ese computador? / ¿Qué trabajo se interrumpe? / ¿Qué reduce el riesgo? | C activa **Equipo desconectado** |
| 2. Archivos bloqueados (09:15) | ¿Cómo frenan el avance? | ¿Quién autoriza detener equipos? / ¿Qué tareas se detienen? / ¿Qué conviene conservar para investigar? | Variante según **Equipo desconectado**. A o C activa **Pruebas perdidas** |
| 3. Quién se hace cargo (09:45) | ¿Cómo organizan la respuesta? | ¿Qué tareas vas a delegar y a quién? / ¿A quién informas los cambios? / ¿Qué apoyo externo se necesita? | Anotar si cuesta delegar y por qué |
| 4. Los despachos (10:30) | ¿Cómo mantienen la operación? | ¿Qué compromiso es prioritario? / ¿Cómo registrarías pedidos? / ¿Qué equipos o cuentas no están revisados? | |
| 5. El mensaje a un cliente (11:30) | ¿Qué comunican? | ¿Quién autoriza el mensaje? / ¿Cómo avisas al equipo? / ¿Qué harías con la cuenta de correo? | C activa **Clientes avisados** |
| 6. Los respaldos (14:00) | ¿Cómo recuperan la información? | ¿Cuánto se puede perder? / ¿Qué datos habría que reconstruir? / ¿Cómo probarías la copia sin arriesgarla? | Variante según **Pruebas perdidas** |
| 7. La amenaza (16:00) | ¿Qué deciden? | ¿Quién decide y con qué apoyo? / ¿Cómo informas a los clientes? / ¿Qué riesgos siguen si se paga? | Variante según **Clientes avisados** |

### Paso 5. Reflexión

**Preguntar:**
1. ¿Qué decisión fue la más difícil y por qué?
2. ¿Dónde faltó información, autoridad o coordinación?
3. ¿Fue difícil delegar? ¿Qué lo habría facilitado?

### Paso 6. Preguntas finales

Primero, **sin mirar la ficha**, preguntar: **"¿Quién decide y a quién llamarían primero?"** Anotar la respuesta textual y compararla después con la ficha.

Luego repetir P1 a P6 con la misma escala. Un puntaje mayor solo refleja confianza declarada.

### Paso 7. Plan de acción

**Leer:**

> Elegiremos hasta cinco tareas. Cada una lleva una acción concreta, una persona responsable y un plazo. Si no pueden definir un dato, escribiremos NO DEFINIDO.

Mostrar las tareas sugeridas del escenario, solo ahora. El grupo puede elegirlas, cambiarlas o proponer otras. Completar una tarea antes de pasar a la siguiente.

| Prioridad | Acción | Responsable | Plazo |
| --- | --- | --- | --- |
| 1 | | | |
| 2 | | | |
| 3 | | | |
| 4 | | | |
| 5 | | | |

### Paso 8. Cierre

**Preguntar:** ¿Qué fue confuso? ¿Qué palabra o instrucción no se entendió? ¿Qué cambiarían?

**Registrar:** hora de término, dudas y sugerencias.

## 6. Hoja de registro

| Evento | Inicio | Opción | Responsable | Motivo | Desacuerdo o alternativa |
| --- | --- | --- | --- | --- | --- |
| 1 | | | | | |
| 2 | | | | | |
| 3 | | | | | |
| 4 | | | | | |
| 5 | | | | | |
| 6 | | | | | |
| 7 | | | | | |

| Rol | P1 antes / después | P2 | P3 | P4 | P5 | P6 |
| --- | --- | --- | --- | --- | --- | --- |
| Dueño o gerente | | | | | | |
| Operaciones | | | | | | |
| TI | | | | | | |

Además: respuesta a "¿quién decide y a quién llamarían primero?", hora de inicio y término, y datos de la ficha.

## 7. Reglas del facilitador

- Mantener neutralidad y no adelantar consecuencias ni mostrar marcas.
- Dar espacio a los tres roles.
- Aclarar palabras sin sugerir respuestas y registrar la dificultad.
- No pedir datos reales sensibles. No es asesoría para un incidente real.
- Si aparece un incidente real, detener el ejercicio.

## 8. Criterios para la próxima prueba

| Criterio | Evidencia |
| --- | --- |
| Duración | 45 minutos o menos, con la ficha completada antes |
| Objetivo 1 | Responde sin mirar la ficha quién decide y a quién llamar |
| Objetivo 2 | Cada evento tiene opción y responsable |
| Objetivo 3 | Hay tareas sobre respaldos con responsable y plazo |
| Plan | Cada tarea tiene los tres datos o NO DEFINIDO |
| Rutas | Elegir a propósito C en los eventos 1 y 5 para probar las marcas (declararlo en los resultados) |

**Límite:** el facilitador es el autor, por lo que la prueba no demuestra que otra persona pueda guiar la sesión.
