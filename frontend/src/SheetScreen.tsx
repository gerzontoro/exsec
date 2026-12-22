import { useState } from 'react'
import type { FormEvent } from 'react'
import { putJson } from './api'
import { useFocusOnShow } from './useFocusOnShow'
import { Guide } from './Guide'
import { SHEET_GUIDE } from './guideTexts'
import { choiceValue, CONTACTS, isPending, NOT_DEFINED, pendingLabel, SHEET_FIELDS, SHEET_SECTIONS } from './sheet'
import type { SheetAnswers, SheetField } from './sheet'
import { SheetDialog } from './SheetDialog'
import { SheetFieldInput } from './SheetFieldInput'

type SheetScreenProps = {
  exerciseId: number
  initialAnswers: SheetAnswers
  /** La ficha ya se guardó antes: se está corrigiendo. */
  alreadySaved: boolean
  onSaved: (answers: SheetAnswers, pending: string[]) => void
  onSessionExpired: () => void
}

/**
 * El servidor no guarda "NO DEFINIDO" (lo trata como pendiente). Al corregir una ficha ya guardada, los
 * obligatorios vacíos se muestran así para no volver a bloquear.
 */
function initialDraft(answers: SheetAnswers, alreadySaved: boolean): SheetAnswers {
  const draft = { ...answers }
  for (const field of SHEET_FIELDS) {
    if (alreadySaved && field.required && !draft[field.key]?.trim()) draft[field.key] = NOT_DEFINED
    if (field.kind && draft[field.key]) {
      // Un texto escrito antes de que hubiera opciones se ajusta a una, o queda sin responder.
      draft[field.key] = choiceValue(field, draft[field.key])
    }
  }
  return draft
}

export function SheetScreen({ exerciseId, initialAnswers, alreadySaved, onSaved, onSessionExpired }: SheetScreenProps) {
  const heading = useFocusOnShow()
  const [answers, setAnswers] = useState<SheetAnswers>(() => initialDraft(initialAnswers, alreadySaved))
  /** «Pendiente» y el contador aparecen solo después de intentar continuar. */
  const [attempted, setAttempted] = useState(false)
  const [warning, setWarning] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const pendingCount = SHEET_FIELDS.filter((field) => isPending(answers[field.key])).length
  const missing = SHEET_FIELDS.filter((field) => field.required && !answers[field.key]?.trim())

  function handleSubmit(submitted: FormEvent<HTMLFormElement>) {
    submitted.preventDefault()
    setAttempted(true)
    setError(null)
    if (pendingCount > 0) setWarning(true)
    else void save()
  }

  function complete() {
    setWarning(false)
    const first = missing[0] ?? SHEET_FIELDS.find((field) => isPending(answers[field.key]))
    // Después de cerrar la ventana, que devuelve el foco al botón.
    window.setTimeout(() => first && document.getElementById(first.key)?.focus())
  }

  async function save() {
    setWarning(false)
    setBusy(true)
    setError(null)
    try {
      const sent = { ...answers }
      for (const field of SHEET_FIELDS) {
        if (field.kind && sent[field.key]) sent[field.key] = choiceValue(field, sent[field.key])
      }
      const response = await putJson(`/api/exercises/${exerciseId}/sheet`, { answers: sent })
      if (response.ok) {
        const { pending } = (await response.json()) as { pending: string[] }
        onSaved(sent, pending)
      } else if (response.status === 401) {
        onSessionExpired()
      } else {
        setError('No se pudo guardar la ficha. Intenta de nuevo.')
      }
    } catch {
      setError('No se pudo conectar con el servidor. Lo escrito sigue en pantalla.')
    } finally {
      setBusy(false)
    }
  }

  function notice(field: SheetField): string | null {
    if (!attempted || !isPending(answers[field.key])) return null
    return field.required && !answers[field.key]?.trim() ? 'Obligatorio: escriban el dato o NO DEFINIDO' : 'Pendiente'
  }

  function input(field: SheetField) {
    return (
      <SheetFieldInput
        key={field.key}
        field={field}
        value={answers[field.key] ?? ''}
        notice={notice(field)}
        onChange={(value) => setAnswers((current) => ({ ...current, [field.key]: value }))}
      />
    )
  }

  return (
    <main>
      <h1 ref={heading} tabIndex={-1}>
        Ficha de emergencia
      </h1>
      <Guide {...SHEET_GUIDE} />
      <form onSubmit={handleSubmit}>
        {SHEET_SECTIONS.map((section) => (
          <fieldset key={section.title}>
            <legend>{section.title}</legend>
            {section.fields.filter((field) => !field.contact).map(input)}
            {section.fields.some((field) => field.contact) && (
              <>
                {CONTACTS.map((contact) => (
                  <div key={contact.id} className="contact" role="group" aria-labelledby={`${contact.id}-title`}>
                    <h2 id={`${contact.id}-title`}>{contact.name}</h2>
                    {section.fields.filter((field) => field.contact === contact.name).map(input)}
                  </div>
                ))}
                <div className="contact">
                  <h2>CSIRT Nacional (reporte de incidentes)</h2>
                  <p>csirt.gob.cl/reportar, teléfono 1510 o +56 2 2486 3850.</p>
                </div>
              </>
            )}
          </fieldset>
        ))}
        {attempted && <p role="status">{pendingLabel(pendingCount)}.</p>}
        {error && <p role="alert">{error}</p>}
        <button type="submit" disabled={busy}>
          {busy ? 'Guardando…' : 'Guardar y continuar'}
        </button>
      </form>
      {warning && (
        <SheetDialog missing={missing} pendingCount={pendingCount} onComplete={complete} onContinue={() => void save()} />
      )}
    </main>
  )
}
