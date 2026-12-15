// Campos de docs/ficha-emergencia.md. Las claves deben coincidir con SheetService.FIELDS.

export type SheetAnswers = Record<string, string>

export type SheetField = { key: string; label: string }

export const MAX_VALUE_LENGTH = 500

export const SHEET_SECTIONS: { title: string; fields: SheetField[] }[] = [
  {
    title: 'Quién decide',
    fields: [
      { key: 'who_leads', label: '¿Quién declara la emergencia y dirige la respuesta?' },
      { key: 'who_substitutes', label: 'Si esa persona no está, ¿quién la reemplaza?' },
      { key: 'who_disconnects', label: '¿Quién puede ordenar desconectar un computador de la red?' },
      { key: 'who_approves_spend', label: '¿Quién puede autorizar un gasto urgente, por ejemplo pagar ayuda técnica?' },
    ],
  },
  {
    title: 'A quién llamar (nombre y teléfono)',
    fields: [
      { key: 'contact_owner', label: 'Dueño o gerente' },
      { key: 'contact_it', label: 'Soporte de TI' },
      { key: 'contact_billing', label: 'Proveedor del sistema de facturación' },
      { key: 'contact_internet', label: 'Proveedor de internet y correo' },
      { key: 'contact_bank', label: 'Banco (pagos o transferencias sospechosas)' },
    ],
  },
  {
    title: 'Respaldos',
    fields: [
      { key: 'backup_what', label: '¿Qué información se respalda?' },
      { key: 'backup_location', label: '¿Dónde están las copias?' },
      { key: 'backup_offline', label: '¿Hay una copia desconectada de la red? (Sí o No)' },
      { key: 'backup_frequency', label: '¿Cada cuánto se respalda?' },
      { key: 'backup_last_check', label: 'Fecha del último respaldo comprobado' },
      { key: 'backup_restore_tested', label: '¿Se ha probado recuperar información desde la copia? (Sí o No, y cuándo)' },
      { key: 'backup_who_restores', label: '¿Quién sabe recuperar información desde la copia?' },
    ],
  },
  {
    title: 'Cómo seguir trabajando',
    fields: [
      { key: 'continuity_critical', label: '¿Qué no puede detenerse más de un día?' },
      { key: 'continuity_manual', label: '¿Cómo se toman pedidos y despachan sin sistema?' },
      { key: 'continuity_channel', label: '¿Por qué medio se comunica el equipo si no hay correo?' },
    ],
  },
]

/** Misma regla que el servidor: vacío o "NO DEFINIDO" es un dato pendiente. */
export function isPending(value: string | undefined): boolean {
  const text = (value ?? '').trim()
  return text === '' || text.toUpperCase() === 'NO DEFINIDO'
}

/** Cuántos de los 19 datos de la ficha siguen pendientes, según lo guardado. */
export function countPending(answers: SheetAnswers): number {
  return SHEET_SECTIONS.flatMap((section) => section.fields).filter((field) => isPending(answers[field.key])).length
}

export function pendingLabel(count: number): string {
  if (count === 0) return 'No quedan datos pendientes'
  return count === 1 ? 'Queda 1 dato pendiente' : `Quedan ${count} datos pendientes`
}

/** Agrupa los datos pendientes como en la ficha, sin secciones vacías. */
export function pendingBySection(keys: string[]): { title: string; fields: SheetField[] }[] {
  return SHEET_SECTIONS.map(({ title, fields }) => ({
    title,
    fields: fields.filter((field) => keys.includes(field.key)),
  })).filter((section) => section.fields.length > 0)
}
