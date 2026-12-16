import { timeOfDay } from './event'
import type { Decided } from './event'
import { roleName } from './exercise'

export function DecisionHistory({ decisions }: { decisions: Decided[] }) {
  return (
    <details>
      <summary>Decisiones registradas ({decisions.length})</summary>
      <ol>
        {decisions.map((decision) => (
          <li key={decision.eventNumber}>
            <strong>{decision.title}:</strong> {decision.optionCode}. {decision.optionText}. Responsable:{' '}
            {roleName(decision.responsible)}, {timeOfDay(decision.decidedAt)}.
            <br />
            Consecuencia: {decision.consequence}
          </li>
        ))}
      </ol>
    </details>
  )
}
