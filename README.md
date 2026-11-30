# ExSec

**Execute + Security.** Simulador de incidentes para que una pyme sin experto ensaye un ataque de ransomware y termine con un plan de emergencia de una página.

> **Estado:** en diseño. Las funciones descritas abajo son el alcance planificado de la versión 1 y todavía no están disponibles.

## El problema

Cuando ocurre un ciberataque, muchas pymes tendrían que improvisar: no está claro quién decide, a quién llamar ni cómo recuperarse. En Chile, [el 46 % de las pymes encuestadas por Mastercard no tiene plan de ciberseguridad](https://www.trendtic.cl/2026/09/reciente-estudio-revela-que-el-46-de-las-pymes-encuestadas-en-chile-aun-no-cuenta-con-un-plan-de-ciberseguridad/).

## La propuesta

Una sesión de 30 a 45 minutos, en español claro, con una sola pantalla compartida. Cualquier integrante puede facilitarla siguiendo un guion.

1. Preparación: roles, reglas y preguntas iniciales
2. Ficha de emergencia: quién decide, a quién llamar y dónde están los respaldos
3. Evento del escenario
4. Discusión y decisión
5. Consecuencia y siguiente evento (se repiten los pasos 3 a 5)
6. Cierre: qué faltó en la ficha y preguntas finales
7. Plan de una página

Ya existen herramientas de ejercicios de mesa. ExSec explora un caso concreto: pymes chilenas sin experto que necesitan guiar la sesión por sí mismas. Es una hipótesis que aún se debe validar.

## Primer escenario: distribuidora pequeña

**Distribuidora El Ejemplo** es una empresa ficticia. Recibe pedidos por correo, factura desde un sistema propio y coordina despachos cada día. Un correo fraudulento abre la puerta a un ransomware que detiene la operación.

| Rol | Responsabilidad |
| --- | --- |
| Facilitador | Sigue el guion, presenta los eventos y registra las decisiones |
| Dueño o gerente | Decide prioridades, gastos y comunicación |
| Operaciones | Mantiene el negocio funcionando y avisa a clientes |
| Encargado de TI | Contiene el ataque y recupera sistemas y respaldos |

## Alcance de la versión 1

**Incluye**

- Ficha de emergencia editable
- Un escenario de 6 a 8 eventos, con decisiones y consecuencias
- Guion para un facilitador sin experiencia
- Registro de cada decisión, responsable y hora
- Preguntas antes y después de la sesión
- Plan de una página, imprimible a PDF, con hasta 5 tareas con responsable y plazo
- Acceso protegido para el facilitador

**No incluye**

- Ataques, malware o pruebas sobre sistemas reales
- Multijugador en tiempo real
- Escenarios generados con IA
- Segundo escenario o editor de escenarios
- Comparación entre ejecuciones, encuesta de satisfacción integrada o cronómetro en pantalla
- Aplicación móvil, pagos o varias empresas en una misma instalación
- Integraciones con herramientas de monitoreo
- Certificación o asesoría legal

## Tecnologías previstas

| Capa | Herramienta |
| --- | --- |
| Backend | Java 25 y Spring Boot 4 |
| Interfaz | React, TypeScript y Vite |
| Datos | PostgreSQL (Neon) y Flyway |
| Pruebas | JUnit, Testcontainers y Playwright |
| Integración y seguridad | GitHub Actions, CodeQL y Dependabot |
| Despliegue | Docker en Render |

La versión 1 es un monolito: un servicio entrega la API y la interfaz web, y se conecta a una base de datos.

## Cómo ejecutarlo

Las instrucciones se agregarán junto con el primer código.

## Calidad y seguridad

- Controles aplicables del nivel 1 de [OWASP ASVS 5.0.0](https://github.com/OWASP/ASVS)
- Modelo de amenazas con STRIDE
- Pruebas automáticas sobre al menos el 70 % de la lógica del ejercicio
- Interfaz usable con teclado y con buen contraste
- En los pilotos se usan solo datos ficticios. No subas datos personales ni información confidencial a este repositorio

## Forma de trabajo

Sprints de una semana, un tablero en GitHub Projects, una rama y un pull request por tarea, y registro de decisiones de arquitectura. El detalle está en [BACKLOG.md](BACKLOG.md).

## Referencias

- [NIST SP 800-61 Rev. 3](https://csrc.nist.gov/projects/incident-response)
- [NIST SP 800-84](https://csrc.nist.gov/pubs/sp/800/84/final)
- [CISA: manual del planificador de ejercicios](https://www.cisa.gov/sites/default/files/2023-01/2_-_ctep_exercise_planner_handbook_2021_final_508.pdf)
- [ANCI: consulta sobre los 9 básicos de ciberseguridad](https://anci.gob.cl/noticias/consulta-publica-normativa-estandares-basicos-2026/)

Usar estas referencias no implica certificación ni respaldo de sus autores.

## Autor

Gerzon

## Licencia

Por definir.
