// Campos de docs/ficha-emergencia.md. Las claves deben coincidir con SheetService.FIELDS.

export type SheetAnswers = Record<string, string>

export type SheetField = {
  key: string
  label: string
  /** Sin respuesta no se avanza (igual que SheetService.REQUIRED). */
  required?: boolean
  /** Respuesta única: Sí, No o NO DEFINIDO. 'choice-when' pregunta además cuándo. */
  kind?: 'choice' | 'choice-when'
  /** A quién pertenece el dato, en los contactos. */
  contact?: string
}

export const MAX_VALUE_LENGTH = 500

export const NOT_DEFINED = 'NO DEFINIDO'

export const CONTACTS = [
  { id: 'contact_owner', name: 'Dueño o gerente' },
  { id: 'contact_it', name: 'Soporte de TI', required: true },
  { id: 'contact_billing', name: 'Proveedor del sistema de facturación' },
  { id: 'contact_internet', name: 'Proveedor de internet y correo' },
  { id: 'contact_bank', name: 'Banco (pagos o transferencias sospechosas)' },
]

export const SHEET_SECTIONS: { title: string; fields: SheetField[] }[] = [
  {
    title: 'Quién decide',
    fields: [
      { key: 'who_leads', label: '¿Quién declara la emergencia y dirige la respuesta?', required: true },
      { key: 'who_substitutes', label: 'Si esa persona no está, ¿quién la reemplaza?' },
      { key: 'who_disconnects', label: '¿Quién puede ordenar desconectar un computador de la red?' },
      { key: 'who_approves_spend', label: '¿Quién puede autorizar un gasto urgente, por ejemplo pagar ayuda técnica?' },
    ],
  },
  {
    title: 'A quién llamar',
    fields: CONTACTS.flatMap(({ id, name, required }) => [
      { key: `${id}_name`, label: 'Nombre', contact: name, required },
      { key: `${id}_phone`, label: 'Teléfono', contact: name, required },
    ]),
  },
  {
    title: 'Respaldos',
    fields: [
      { key: 'backup_what', label: '¿Qué información se respalda?' },
      { key: 'backup_location', label: '¿Dónde están las copias?', required: true },
      { key: 'backup_offline', label: '¿Hay una copia desconectada de la red?', kind: 'choice' },
      { key: 'backup_frequency', label: '¿Cada cuánto se respalda?' },
      { key: 'backup_last_check', label: 'Fecha del último respaldo comprobado' },
      { key: 'backup_restore_tested', label: '¿Se ha probado recuperar información desde la copia?', kind: 'choice-when' },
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

export const SHEET_FIELDS = SHEET_SECTIONS.flatMap((section) => section.fields)

/** Separa "Sí, en marzo" en la opción y el detalle. Un texto que no es ninguna opción queda sin elegir. */
export function parseChoice(value: string | undefined): { choice: string; when: string } {
  const text = (value ?? '').trim()
  if (text.toUpperCase() === NOT_DEFINED) return { choice: NOT_DEFINED, when: '' }
  const found = /^(sí|si|no)(?:\s*,\s*(.*))?$/is.exec(text)
  if (!found) return { choice: '', when: '' }
  if (found[1].toLowerCase() === 'no') return { choice: 'No', when: '' }
  return { choice: 'Sí', when: found[2] ?? '' }
}

/**
 * La respuesta única tal como la acepta el servidor: solo 'choice-when' conserva el detalle, y un detalle
 * en blanco no se envía.
 */
export function choiceValue(field: SheetField, value: string | undefined): string {
  const { choice, when } = parseChoice(value)
  const detail = when.trim()
  return field.kind === 'choice-when' && detail ? `${choice}, ${detail}` : choice
}

/** Nombre del dato cuando se lee fuera de la ficha, como en el aviso de obligatorios. */
export function fieldName(field: SheetField): string {
  return field.contact ? `${field.contact}: ${field.label.toLowerCase()}` : field.label
}

/** Misma regla que el servidor: vacío o "NO DEFINIDO" es un dato pendiente. */
export function isPending(value: string | undefined): boolean {
  const text = (value ?? '').trim()
  return text === '' || text.toUpperCase() === 'NO DEFINIDO'
}

/** Cuántos datos de la ficha siguen pendientes. */
export function countPending(answers: SheetAnswers): number {
  return SHEET_FIELDS.filter((field) => isPending(answers[field.key])).length
}

export function pendingLabel(count: number): string {
  if (count === 0) return 'No quedan datos pendientes'
  return count === 1 ? 'Queda 1 dato pendiente' : `Quedan ${count} datos pendientes`
}

/**
 * Agrupa los datos pendientes como en la ficha, sin secciones vacías. Cada contacto ocupa una sola línea,
 * para que el plan siga cabiendo en una página.
 */
export function pendingBySection(keys: string[]): { title: string; items: { key: string; text: string }[] }[] {
  return SHEET_SECTIONS.map(({ title, fields }) => {
    const items: { key: string; text: string }[] = []
    const pending = fields.filter((field) => keys.includes(field.key))
    for (const field of pending) {
      if (!field.contact) {
        items.push({ key: field.key, text: field.label })
        continue
      }
      if (items.some((item) => item.key === field.contact)) continue
      const missing = pending.filter((other) => other.contact === field.contact).map((other) => other.label.toLowerCase())
      items.push({ key: field.contact, text: `${field.contact}: ${missing.join(' y ')}` })
    }
    return { title, items }
  }).filter((section) => section.items.length > 0)
}
