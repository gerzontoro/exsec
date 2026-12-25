# ADR 0006: el escenario es un archivo versionado, no datos en la base

Fecha: 25 de diciembre de 2026 (registra una decisión tomada en EX-11 y aplicada en EX-23). Estado: aceptada.

## Contexto
La versión 1 tiene un solo escenario y no incluye un editor. Las opciones, consecuencias y marcas cambian al probar el ejercicio y conviene revisarlas como se revisa el código.

## Decisión
El escenario vive en `backend/src/main/resources/scenario/distribuidora-v3.json`, con su texto legible en [docs/escenario.md](../escenario.md). La aplicación lo carga al iniciar y no arranca si no puede leerlo o los eventos no van numerados desde 1. Cada ejercicio guarda la clave y la versión del escenario.

## Alternativas
- **Tablas en PostgreSQL:** permitirían editar sin desplegar, pero piden migraciones de datos y un editor que está fuera del alcance.
- **Texto escrito en el código:** mezcla el contenido con la lógica y complica corregir una redacción.

## Consecuencias
- Cada cambio queda en el historial de Git y pasa por un pull request.
- Cambiar un texto exige volver a desplegar.
- Hay dos copias (documento y JSON) que se mantienen a mano; ninguna prueba compara una con otra.
- El repositorio es público: quien vaya a participar puede leer las consecuencias antes.
- La aplicación carga una sola versión. Si el escenario cambia, un ejercicio antiguo conserva su número de versión, pero no su texto.

## Revisar si
Se agrega un segundo escenario o alguien sin acceso al código necesita editarlo.
