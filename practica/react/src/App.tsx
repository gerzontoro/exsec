import { useState } from 'react'
import { TaskCard } from './TaskCard'

type Responsible = 'Dueño' | 'Operaciones' | 'TI' | 'NO DEFINIDO'
type Task = { id: number; action: string; responsible: Responsible }


export default function App() {
  const [tasks, setTasks] = useState<Task[]>([])
    const [action, setAction] = useState('')
  const [responsible, setResponsible] = useState<Responsible>('NO DEFINIDO')

    const maxTasksReached = tasks.length >= 5

  function addTask() {
    if (action.trim() === '' || maxTasksReached) return
    setTasks([...tasks, { id: Date.now(), action, responsible }])
    setAction('')
  }

  return (
    <main>
      <h1>Plan de práctica</h1>
            <label>
        Nueva tarea{' '}
        <input value={action} onChange={(e) => setAction(e.target.value)} />
      </label>
      <label>
        Responsable{' '}
        <select
          value={responsible}
          onChange={(e) => setResponsible(e.target.value as Responsible)}
        >
          <option value="Dueño">Dueño</option>
          <option value="Operaciones">Operaciones</option>
          <option value="TI">TI</option>
          <option value="NO DEFINIDO">NO DEFINIDO</option>
        </select>
      </label>
      <button onClick={addTask} disabled={maxTasksReached}>Agregar</button>
      <p>{tasks.length} tareas</p>
      {maxTasksReached && <p>Has alcanzado el máximo de 5 tareas.</p>}
      <ul>
                {tasks.map((t) => (
          <TaskCard
            key={t.id}
            action={t.action}
            responsible={t.responsible}
            onDelete={() => setTasks(tasks.filter((task) => task.id !== t.id))}
          />
        ))}
      </ul>
    </main>
  )
}