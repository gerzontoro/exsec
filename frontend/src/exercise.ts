export type Role = 'OWNER' | 'OPERATIONS' | 'IT'

export type Exercise = { id: number; status: string; currentStep: string; roles: Role[] }

/** Lo que devuelve GET /api/exercises/current (EX-28) para retomar el ejercicio. */
export type ResumedExercise = Exercise & {
  answers: Record<string, string>
  beforeAnswered: boolean
  afterAnswered: boolean
}

export const ROLES: { value: Role; name: string; contribution: string }[] = [
  { value: 'OWNER', name: 'Dueño o gerente', contribution: 'prioridades, costos y clientes' },
  { value: 'OPERATIONS', name: 'Operaciones', contribution: 'pedidos, despachos y comunicación interna' },
  { value: 'IT', name: 'Encargado de TI', contribution: 'equipos, red, respaldos y recuperación' },
]

export function roleName(role: Role): string {
  return ROLES.find((item) => item.value === role)?.name ?? role
}
