"""Crea las issues de ExSec desde BACKLOG.md y las agrega al tablero (EX-02).

Requiere GitHub CLI autenticado con el permiso "project".
Ejecutar desde la raíz del repositorio:

    python scripts/crear_issues.py --proyecto 1             # solo muestra
    python scripts/crear_issues.py --proyecto 1 --aplicar   # crea en GitHub
"""

import argparse
import json
import re
import subprocess
from pathlib import Path


def leer_tareas(texto):
    """Devuelve una lista de tareas a partir de las tablas del backlog."""
    tareas = []
    semana = None
    columnas = []
    for linea in texto.splitlines():
        encabezado = re.match(r"## Semana (\d+)", linea)
        if encabezado:
            semana = encabezado.group(1)
            continue
        if not linea.startswith("|"):
            continue
        celdas = [celda.strip() for celda in linea.strip("|").split("|")]
        if celdas[0] == "ID":
            columnas = celdas
        elif re.fullmatch(r"EX-\d+", celdas[0]):
            tarea = dict(zip(columnas, celdas))
            tarea["Semana"] = semana
            tareas.append(tarea)
    return tareas


def cuerpo(tarea):
    """Texto de la issue: semana, día, horas y criterio de término."""
    lineas = [f"Semana: {tarea['Semana']}"]
    if "Día" in tarea:
        lineas.append(f"Día: {tarea['Día']}")
    lineas.append(f"Horas estimadas: {tarea['Horas']}")
    lineas.append("")
    lineas.append("Se termina cuando:")
    lineas.append(f"- [ ] {tarea['Se termina cuando']}")
    return "\n".join(lineas)


def gh(*argumentos, ignorar=None):
    """Ejecuta GitHub CLI y se detiene si el comando falla.

    Si el error contiene el texto de "ignorar", continúa.
    """
    resultado = subprocess.run(
        ["gh", *argumentos],
        capture_output=True,
        text=True,
        encoding="utf-8",
        check=False,
    )
    if resultado.returncode != 0:
        if ignorar and ignorar in resultado.stderr:
            return ""
        raise SystemExit(f"Falló 'gh {argumentos[0]}': {resultado.stderr.strip()}")
    return resultado.stdout.strip()


def issues_existentes():
    """Mapa de ID (EX-01) a URL, para no duplicar issues."""
    salida = gh("issue", "list", "--state", "all", "--limit", "200",
                "--json", "title,url")
    existentes = {}
    for issue in json.loads(salida):
        coincidencia = re.match(r"EX-\d+", issue["title"])
        if coincidencia:
            existentes[coincidencia.group()] = issue["url"]
    return existentes


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--proyecto", required=True,
                        help="número del tablero (aparece en su URL)")
    parser.add_argument("--aplicar", action="store_true",
                        help="crea las issues; sin esto solo las muestra")
    args = parser.parse_args()

    tareas = leer_tareas(Path("BACKLOG.md").read_text(encoding="utf-8"))
    if not tareas:
        raise SystemExit("No se encontraron tareas en BACKLOG.md")

    if not args.aplicar:
        for tarea in tareas:
            print(f"semana-{tarea['Semana']}  {tarea['ID']} {tarea['Tarea']}")
        print(f"\n{len(tareas)} tareas. Agrega --aplicar para crearlas.")
        return

    for semana in sorted({tarea["Semana"] for tarea in tareas}):
        gh("label", "create", f"semana-{semana}", "--force")

    existentes = issues_existentes()
    for tarea in tareas:
        url = existentes.get(tarea["ID"])
        if url is None:
            url = gh("issue", "create",
                     "--title", f"{tarea['ID']} {tarea['Tarea']}",
                     "--body", cuerpo(tarea),
                     "--label", f"semana-{tarea['Semana']}")
        # El tablero puede haberla agregado solo (flujo automático).
        gh("project", "item-add", args.proyecto, "--owner", "@me", "--url", url,
           ignorar="Content already exists in this project")
        print(f"{tarea['ID']} listo: {url}")


if __name__ == "__main__":
    main()
