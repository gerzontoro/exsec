type TaskCardProps = {
  action: string
  responsible: string
  onDelete: () => void
}

export function TaskCard({ action, responsible, onDelete }: TaskCardProps) {
  return (
    <li>
      <strong>{action}</strong> — {responsible}{' '}
      <button onClick={onDelete}>Borrar</button>
    </li>
  )
}