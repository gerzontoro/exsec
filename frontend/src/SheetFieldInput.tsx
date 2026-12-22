import type { KeyboardEvent } from 'react'
import { MAX_VALUE_LENGTH, NOT_DEFINED, parseChoice } from './sheet'
import type { SheetField } from './sheet'

type SheetFieldInputProps = {
  field: SheetField
  value: string
  /** Texto de aviso; solo llega después de intentar continuar. */
  notice: string | null
  onChange: (value: string) => void
}

const CHOICES = ['Sí', 'No', NOT_DEFINED]
/** Deja espacio para el "Sí, " que se guarda delante. */
const MAX_WHEN_LENGTH = MAX_VALUE_LENGTH - 4

// Enter en un campo no debe guardar y saltar de pantalla a mitad de la ficha.
function ignoreEnter(pressed: KeyboardEvent<HTMLInputElement>) {
  if (pressed.key === 'Enter') pressed.preventDefault()
}

/** Un dato de la ficha: texto libre, o una sola opción con casillas (EX-39). */
export function SheetFieldInput({ field, value, notice, onChange }: SheetFieldInputProps) {
  const noticeId = `${field.key}-pending`
  const required = field.required && <span className="required"> (obligatorio)</span>
  const warning = notice && (
    <span id={noticeId} className="pending">
      {notice}
    </span>
  )

  if (field.kind) {
    const { choice, when } = parseChoice(value)
    return (
      <div className="field" role="radiogroup" aria-labelledby={`${field.key}-label`} aria-describedby={notice ? noticeId : undefined}>
        <span id={`${field.key}-label`}>{field.label}</span>
        <div className="choices">
          {CHOICES.map((option, index) => (
            <label key={option} className="option">
              <input
                type="radio"
                id={index === 0 ? field.key : undefined}
                name={field.key}
                checked={choice === option}
                onChange={() => onChange(option)}
                onKeyDown={ignoreEnter}
              />
              {option}
            </label>
          ))}
        </div>
        {field.kind === 'choice-when' && choice === 'Sí' && (
          <div className="field">
            <label htmlFor={`${field.key}-when`}>¿Cuándo?</label>
            <input
              id={`${field.key}-when`}
              type="text"
              autoComplete="off"
              maxLength={MAX_WHEN_LENGTH}
              // Lo escrito tras la coma se guarda tal cual, también un espacio a medio escribir.
              value={value.startsWith('Sí, ') ? value.slice(4) : when}
              onChange={(changed) => onChange(changed.target.value ? `Sí, ${changed.target.value}` : 'Sí')}
              onKeyDown={ignoreEnter}
            />
          </div>
        )}
        {warning}
      </div>
    )
  }

  return (
    <div className="field">
      <label htmlFor={field.key}>
        {field.label}
        {required}
      </label>
      <input
        id={field.key}
        type="text"
        autoComplete="off"
        maxLength={MAX_VALUE_LENGTH}
        aria-required={field.required}
        value={value}
        onChange={(changed) => onChange(changed.target.value)}
        onKeyDown={ignoreEnter}
        aria-describedby={notice ? noticeId : undefined}
      />
      {warning}
    </div>
  )
}
