# ADR 0001: monolito en un contenedor

Fecha: 3 de diciembre de 2026. Estado: aceptada.

## Contexto
Una persona desarrolla la versión 1 en cuatro semanas. Hay un facilitador, una pantalla y un escenario; no hay tiempo real.

## Decisión
Un solo servicio Spring Boot (Java 25) entrega la API y los archivos compilados de React. Se despliega como un contenedor Docker en Render.

## Alternativas
- **Interfaz y API desplegadas por separado:** dos despliegues y configuración de CORS, sin beneficio para este alcance.
- **Microservicios:** más infraestructura y puntos de fallo; no hay necesidad de escalar partes por separado.

## Consecuencias
- Un despliegue, un origen y un recorrido de pruebas.
- Cualquier cambio redespliega todo.
- Hay que separar el código por funciones para que no se mezcle.
- En el plan gratuito de Render el servicio se suspende tras 15 minutos sin tráfico y tarda cerca de un minuto en volver. Se abre antes de cada demo.

## Revisar si
Se necesita escalar o desplegar una parte de forma independiente.

## Fuentes
[Render: plan gratuito](https://render.com/docs/free), consultada el 3 de diciembre de 2026.
