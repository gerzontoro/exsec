# Arquitectura (modelo C4)

Actualizado el 25 de diciembre de 2026. Describe lo que hay en `main`. El porqué de cada decisión está en los [ADR](adr/).

[C4](https://c4model.com/) describe un sistema por niveles de detalle. Aquí van los dos primeros: contexto (quién lo usa y con qué se relaciona) y contenedores (las partes que se ejecutan o guardan datos). En C4, «contenedor» no significa contenedor Docker.

## Nivel 1: contexto

```mermaid
flowchart TB
    F["<b>Facilitador</b><br>[Persona]<br>Guía la sesión y registra las respuestas"]
    E["<b>Equipo de la pyme</b><br>[Personas]<br>Dueño o gerente, operaciones y encargado de TI"]
    S["<b>ExSec</b><br>[Sistema]<br>Ensayo de un ataque de ransomware<br>y plan de emergencia de una página"]

    F -->|"Usa desde un navegador"| S
    E -->|"Discute y decide; mira la pantalla compartida"| F
```

ExSec no se conecta con los sistemas de la pyme ni con servicios externos. El equipo no tiene cuentas: todo lo registra el facilitador. El «CSIRT Nacional» aparece en la ficha como dato de contacto, no como integración.

## Nivel 2: contenedores

```mermaid
flowchart TB
    F["<b>Facilitador</b><br>[Persona]"]

    subgraph ExSec
        W["<b>Interfaz web</b><br>[React y TypeScript]<br>Pantallas, guion y plan imprimible.<br>Se ejecuta en el navegador"]
        A["<b>Aplicación</b><br>[Java 25 y Spring Boot]<br>Acceso, reglas del ejercicio y API JSON.<br>Entrega también los archivos de la interfaz"]
        D[("<b>Base de datos</b><br>[PostgreSQL en Neon]<br>Cuenta, ejercicios, respuestas y plan")]
    end

    F -->|"HTTPS"| W
    A -.->|"Entrega HTML, JS y CSS"| W
    W -->|"JSON sobre HTTPS, con cookie de sesión y token CSRF"| A
    A -->|"JDBC sobre conexión cifrada"| D
```

| Contenedor | Responsabilidad | Código | Dónde se ejecuta |
| --- | --- | --- | --- |
| Interfaz web | Mostrar cada paso y enviar lo que registra el facilitador | [`frontend/src`](../frontend/src) | Navegador |
| Aplicación | Validar, decidir qué sigue y guardar | [`backend/src/main/java`](../backend/src/main/java) | Un contenedor Docker en Render |
| Base de datos | Conservar el ejercicio para poder retomarlo | [Migraciones](../backend/src/main/resources/db/migration) y [modelo de datos](modelo-datos.md) | Neon |

La interfaz y la aplicación se compilan en una sola imagen ([ADR 0001](adr/0001-monolito.md)). El escenario no está en la base: es un archivo dentro de la aplicación ([ADR 0006](adr/0006-escenario-en-archivo.md)).

Dentro de la aplicación hay dos paquetes: `security` (acceso del facilitador) y `exercise` (ficha, eventos, decisiones, preguntas y plan).

## Entrega

```mermaid
flowchart LR
    PR["Pull request"] --> CI["GitHub Actions<br>pruebas, lint, build,<br>imagen y recorrido"]
    PR --> QL["CodeQL"]
    CI --> M["Fusión en main"]
    QL --> M
    M --> R["Render construye<br>la imagen y despliega"]
```

La fusión es manual. Este diagrama no es parte de C4: muestra cómo llega un cambio a la demo ([ADR 0005](adr/0005-despliegue.md)).
