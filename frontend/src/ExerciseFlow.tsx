import { useState } from 'react'
import { EventsStage } from './EventsStage'
import type { Exercise } from './exercise'
import { pendingLabel } from './sheet'
import type { SheetAnswers } from './sheet'
import { SheetScreen } from './SheetScreen'
import { StartExerciseScreen } from './StartExerciseScreen'

type ExerciseFlowProps = { onSessionExpired: () => void }

/** Orden del ejercicio: roles (EX-21), ficha de emergencia (EX-22) y eventos (EX-23). */
export function ExerciseFlow({ onSessionExpired }: ExerciseFlowProps) {
  const [exercise, setExercise] = useState<Exercise | null>(null)
  const [answers, setAnswers] = useState<SheetAnswers>({})
  const [pendingCount, setPendingCount] = useState<number | null>(null)
  const [editingSheet, setEditingSheet] = useState(true)
  const [sheetVersion, setSheetVersion] = useState(0)

  if (!exercise) return <StartExerciseScreen onStarted={setExercise} onSessionExpired={onSessionExpired} />

  // Al editar la ficha, el evento solo se oculta para no perder lo marcado.
  return (
    <>
      {editingSheet && (
        <SheetScreen
          exerciseId={exercise.id}
          initialAnswers={answers}
          onSaved={(saved, pending) => {
            setAnswers(saved)
            setPendingCount(pending.length)
            setEditingSheet(false)
            setSheetVersion((version) => version + 1)
          }}
          onSessionExpired={onSessionExpired}
        />
      )}
      {pendingCount !== null && (
        <div hidden={editingSheet}>
          <p role="status" className="no-print">
            Ejercicio {exercise.id}: ficha guardada. {pendingLabel(pendingCount)}.{' '}
            <button type="button" onClick={() => setEditingSheet(true)}>
              Editar la ficha
            </button>
          </p>
          <EventsStage
            exerciseId={exercise.id}
            sheetVersion={sheetVersion}
            sheetAnswers={answers}
            onSessionExpired={onSessionExpired}
          />
        </div>
      )}
    </>
  )
}
