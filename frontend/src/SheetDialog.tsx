import { useEffect, useRef } from 'react'
import { fieldName, pendingLabel } from './sheet'
import type { SheetField } from './sheet'

type SheetDialogProps = {
  /** Obligatorios sin respuesta. Si no hay, el aviso es por datos opcionales pendientes. */
  missing: SheetField[]
  pendingCount: number
  onComplete: () => void
  onContinue: () => void
}

/** Ventana emergente antes de pasar al ejercicio (EX-39). Un <dialog> modal retiene el foco y cierra con Escape. */
export function SheetDialog({ missing, pendingCount, onComplete, onContinue }: SheetDialogProps) {
  const dialog = useRef<HTMLDialogElement>(null)
  const blocked = missing.length > 0

  useEffect(() => {
    const element = dialog.current
    element?.showModal()
    return () => element?.close()
  }, [])

  return (
    <dialog
      ref={dialog}
      className="dialog no-print"
      aria-labelledby="sheet-dialog-title"
      onCancel={(cancelled) => {
        cancelled.preventDefault()
        onComplete()
      }}
    >
      <h2 id="sheet-dialog-title">{blocked ? 'Faltan datos obligatorios' : 'La ficha está incompleta'}</h2>
      {blocked ? (
        <>
          <p>Para comenzar el ejercicio, completen:</p>
          <ul>
            {missing.map((field) => (
              <li key={field.key}>{fieldName(field)}</li>
            ))}
          </ul>
          <p>Si no conocen un dato, escriban "NO DEFINIDO".</p>
        </>
      ) : (
        <p>
          {pendingLabel(pendingCount)}. Pueden continuar, pero con la ficha completa tomarán mejores decisiones durante
          el ejercicio.
        </p>
      )}
      <div className="actions">
        <button type="button" className="primary" onClick={onComplete} autoFocus>
          Completar la ficha
        </button>
        {!blocked && (
          <button type="button" onClick={onContinue}>
            Continuar así
          </button>
        )}
      </div>
    </dialog>
  )
}
