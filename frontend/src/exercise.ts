export type Role = 'OWNER' | 'OPERATIONS' | 'IT'

export type Exercise = { id: number; status: string; currentStep: string; roles: Role[] }
