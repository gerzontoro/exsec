import type { Role } from './exercise'

export const MAX_TASKS = 5

export type Suggestion = { id: string; action: string; responsible: Role; due: string }

export type PlanTask = { action: string; responsible: Role | null; due: string | null; anciBasic: string | null }

export type Plan = { suggestions: Suggestion[]; tasks: PlanTask[] }

/** Una tarea en el formulario. responsible vacío significa NO DEFINIDO. */
export type Draft = { key: string; suggestionId: string | null; action: string; responsible: Role | ''; due: string }

/** Reconstruye el formulario desde un plan guardado, para no perderlo al corregirlo. */
export function draftsFrom({ suggestions, tasks }: Plan): Draft[] {
  return tasks.map((task, index) => {
    // La API no devuelve el id: la sugerencia se reconoce por su texto exacto.
    const suggestion = suggestions.find((item) => item.action === task.action)
    const repeated = tasks.findIndex((other) => other.action === task.action) !== index
    const suggestionId = suggestion && !repeated ? suggestion.id : null
    return {
      key: suggestionId ?? `guardada-${index}`,
      suggestionId,
      action: task.action,
      responsible: task.responsible ?? '',
      due: task.due ?? '',
    }
  })
}
