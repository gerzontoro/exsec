import type { Role } from './exercise'

export const MAX_TASKS = 5

export type Suggestion = { id: string; action: string; responsible: Role; due: string }

export type PlanTask = { action: string; responsible: Role | null; due: string | null; anciBasic: string | null }

export type Plan = { suggestions: Suggestion[]; tasks: PlanTask[] }

/** Una tarea en el formulario. responsible vacío significa NO DEFINIDO. */
export type Draft = { key: string; suggestionId: string | null; action: string; responsible: Role | ''; due: string }
