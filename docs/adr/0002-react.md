# ADR 0002: interfaz con React, TypeScript y Vite

Fecha: 3 de diciembre de 2026. Estado: aceptada.

## Contexto
La interfaz tiene formularios, pasos con estado y un plan imprimible. El autor maneja Java y recién aprende React y TypeScript.

## Decisión
React con TypeScript, compilado con Vite y servido por Spring Boot.

## Alternativas
- **Thymeleaf (HTML generado en el servidor):** más rápido de construir para el autor y suficiente para este alcance. Se descarta porque uno de los objetivos del proyecto es aprender y mostrar React.
- **Angular:** no se evaluó en detalle; se prefiere seguir con la herramienta que ya se está aprendiendo.

## Consecuencias
- Componentes reutilizables y tipos que detectan errores antes de ejecutar.
- Curva de aprendizaje: es un riesgo para el plazo.
- Dos herramientas de construcción (Java y Node).

## Revisar si
El 9 de diciembre el avance en la interfaz no alcanza. Respuesta: reducir pantallas o componentes propios antes de quitar la ficha, el guion o el plan.
