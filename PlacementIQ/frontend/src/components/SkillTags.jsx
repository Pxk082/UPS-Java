export default function SkillTags({ skills, tone, emptyText }) {
  if (!skills || skills.length === 0) return <p className="muted">{emptyText}</p>
  return (
    <div className="tags">
      {skills.map((s) => <span key={s} className={`tag tag-${tone}`}>{s}</span>)}
    </div>
  )
}
