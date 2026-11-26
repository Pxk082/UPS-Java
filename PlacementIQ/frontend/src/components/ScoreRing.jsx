import { scoreTone } from '../services/format.js'

export default function ScoreRing({ score, label, size = 150 }) {
  const stroke = 12
  const r = (size - stroke) / 2
  const circ = 2 * Math.PI * r
  const offset = circ * (1 - Math.max(0, Math.min(100, score)) / 100)
  return (
    <div className={`ring tone-${scoreTone(score)}`} style={{ width: size, height: size }}
         role="img" aria-label={`Readiness score ${score} out of 100`}>
      <svg width={size} height={size}>
        <circle cx={size / 2} cy={size / 2} r={r} className="ring-track" strokeWidth={stroke} fill="none" />
        <circle cx={size / 2} cy={size / 2} r={r} className="ring-value" strokeWidth={stroke} fill="none"
                strokeDasharray={circ} strokeDashoffset={offset} strokeLinecap="round"
                transform={`rotate(-90 ${size / 2} ${size / 2})`} />
      </svg>
      <div className="ring-text">
        <strong>{score}</strong>
        <span>{label || 'out of 100'}</span>
      </div>
    </div>
  )
}
