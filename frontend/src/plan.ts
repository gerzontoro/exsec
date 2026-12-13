import type { Role } from './exercise'

export const MAX_TASKS = 5

export type Suggestion = { id: string; action: string; responsible: Role; due: string; anciBasic: string | null }

export type PlanTask = { action: string; responsible: Role | null; due: string | null; anciBasic: string | null }

export type Plan = { suggestions: Suggestion[]; tasks: PlanTask[] }

/** Una tarea en el formulario. responsible vacío significa NO DEFINIDO. */
export type Draft = { key: string; suggestionId: string | null; action: string; responsible: Role | ''; due: string }

/**
 * Reconstruye el formulario desde un plan guardado. La API no devuelve el id de la sugerencia: se reconoce
 * solo si coinciden el texto y la relación ANCI, para no atribuir una a una tarea propia con el mismo texto.
 */
export function draftsFrom({ suggestions, tasks }: Plan): Draft[] {
  const used = new Set<string>()
  return tasks.map((task, index) => {
    const match = suggestions.find(
      (item) => !used.has(item.id) && item.action === task.action && item.anciBasic === task.anciBasic,
    )
    if (match) used.add(match.id)
    return {
      key: match?.id ?? `guardada-${index}`,
      suggestionId: match?.id ?? null,
      action: task.action,
      responsible: task.responsible ?? '',
      due: task.due ?? '',
    }
  })
}
