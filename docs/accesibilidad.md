# Revisión de accesibilidad (EX-31)

Fecha: 20 de diciembre de 2026. Referencia: [WCAG 2.2](https://www.w3.org/TR/WCAG22/), niveles A y AA. Usarla como guía no implica conformidad certificada: una evaluación completa de WCAG necesita más pruebas manuales que las que caben en la versión 1.

## Resultado

La interfaz se puede usar completa con teclado, el foco siempre se ve y las reglas automáticas de axe no encuentran violaciones en las 26 pantallas del recorrido, a 1280 y a 320 px de ancho. Se encontraron y corrigieron 6 problemas. Quedan límites sin comprobar, listados al final.

## Cómo se midió

| Qué | Cómo | Dónde |
| --- | --- | --- |
| Reglas automáticas | axe-core 4.14.1 con las etiquetas `wcag2a`, `wcag2aa`, `wcag21a`, `wcag21aa` y `wcag22aa`, sobre cada pantalla a 1280 y 320 px | `frontend/e2e/accesibilidad.spec.ts`, primer test |
| Reflujo a 320 px | La página no debe desplazarse a lo ancho (WCAG 1.4.10) | mismo test |
| Idioma y título | Comprobaciones explícitas: axe no detecta una página en español marcada como inglés ni un título poco descriptivo | mismo test |
| Uso solo con teclado | El ejercicio completo, del ingreso al plan, con Tab, Espacio, Enter y flechas; sin ratón | segundo test |
| Foco visible | En cada control alcanzado con Tab, el foco debe tener contorno (`:focus-visible`) | segundo test |
| Foco al cambiar de pantalla | Al llegar a una pantalla nueva el foco no debe quedar en `<body>` | segundo test |
| Contraste | Fórmula de WCAG sobre los colores del CSS (tabla de abajo) | cálculo manual |

Ambos tests corren en el CI contra la imagen Docker, en Chromium. Para repetirlos: `npm run e2e` en `frontend` con la API en marcha.

Se comprobó que las pruebas pueden fallar: primero fallaron por los problemas de abajo, y con un `outline: none` temporal en el CSS la prueba del teclado marcó el foco invisible en todos los controles (el freno se quitó después).

## Problemas encontrados y corregidos

| # | Problema | Criterio | Corrección |
| --- | --- | --- | --- |
| 1 | La página declaraba `lang="en"` siendo español | 3.1.1 (A) | `lang="es"` en `index.html` |
| 2 | El título de la pestaña era `frontend` | 2.4.2 (A) | «ExSec: simulador de ransomware para pymes» |
| 3 | El foco se perdía al llegar a 11 pantallas (nuevo ejercicio, ficha, los 7 eventos, plan de acción y plan de emergencia) | 2.4.3 (A) | El gancho `useFocusOnShow` lleva el foco al título de cada pantalla |
| 4 | Las tablas de preguntas desplazaban toda la página 141 px a 320 px | 1.4.10 (AA) | La tabla se desplaza dentro de su propia región, que se alcanza con el teclado |
| 5 | En el evento 2 el botón «Registrar decisión» quedaba a menos de 24 px de «Decisiones registradas» | 2.5.8 (AA) | Margen de 1 rem sobre ese bloque |
| 6 | El borde de la tabla tenía 2,56:1 de contraste | 1.4.11 (AA) | Se oscureció a `#767676` (4,54:1) |

El problema 6 se corrigió por prudencia: el borde no es un control, así que quizá el criterio no lo exigía.

## Contraste medido

| Par | Contraste | Mínimo | Resultado |
| --- | --- | --- | --- |
| Texto `#1a1a1a` sobre `#ffffff` | 17,40:1 | 4,5 | Cumple |
| «Datos pendientes» `#8a4b00` sobre `#ffffff` | 6,80:1 | 4,5 | Cumple |
| Texto `#1a1a1a` sobre el guion `#eef2ff` | 15,56:1 | 4,5 | Cumple |
| Borde de campos y grupos `#767676` sobre `#ffffff` | 4,54:1 | 3 | Cumple |
| Línea azul del guion `#1d4ed8` sobre `#eef2ff` | 5,99:1 | 3 | Cumple |
| Borde de tabla, antes `#94a3b8` sobre `#ffffff` | 2,56:1 | 3 | Corregido |

Los botones, campos y casillas usan los colores del navegador y no se midieron por separado; axe no encontró violaciones de contraste en ellos.

## Límites: lo que no se comprobó

- **Lector de pantalla.** No se probó con NVDA, JAWS ni VoiceOver. Las etiquetas, los títulos, los avisos (`role="alert"` y `role="status"`) y el orden se revisaron por código y con axe, no escuchando.
- **Zoom al 200 % y espaciado de texto** (1.4.4 y 1.4.12): no se probaron. A 320 px de ancho, que equivale a un zoom de 400 %, no hay desplazamiento horizontal de la página.
- **Otros navegadores y dispositivos.** Solo Chromium. No hay pruebas en Firefox, Safari ni con pantalla táctil.
- **Modo de alto contraste, tema oscuro y reducción de movimiento:** no se probaron. La interfaz no usa animaciones.
- **PDF del plan.** El plan se imprime con el navegador. No se verificó si el PDF resultante queda etiquetado para lectores de pantalla.
- **axe cubre solo una parte de WCAG.** Lo que exige juicio (textos de enlaces y botones claros, instrucciones comprensibles, lenguaje sencillo) se revisó al leer las pantallas, sin lista formal.
- **Piloto con personas:** el primer piloto (EX-32) no se hizo todavía. Nadie con una necesidad de accesibilidad usó la herramienta; no se puede afirmar nada sobre su experiencia.
