import { Link, useParams } from 'react-router-dom'
import { fetchAnalysis } from '../services/api.js'
import useAsync from '../services/useAsync.js'
import { formatDate, formatNumber } from '../services/format.js'
import ScoreRing from '../components/ScoreRing.jsx'
import SkillTags from '../components/SkillTags.jsx'
import { ErrorBanner, Loader } from '../components/States.jsx'

function ListCard({ title, items }) {
  return (
    <section className="card">
      <h2>{title}</h2>
      <ul className="bullets">{items.map((t) => <li key={t}>{t}</li>)}</ul>
    </section>
  )
}

export default function Results() {
  const { id } = useParams()
  const { data, loading, error, reload } = useAsync(() => fetchAnalysis(id), [id])

  if (loading) return <Loader text="Loading results..." />
  if (error) return <ErrorBanner message={error} onRetry={reload} />

  return (
    <>
      <div className="page-head">
        <div>
          <h1>{data.jobRole}</h1>
          <p className="muted">Analysis for {data.studentName} · {formatDate(data.createdAt)}</p>
        </div>
        <div className="actions">
          <Link to="/analyze" className="btn btn-primary">Analyze another</Link>
          <Link to="/history" className="btn btn-light">View history</Link>
        </div>
      </div>

      <section className="card summary">
        <ScoreRing score={data.readinessScore} size={170} />
        <div className="summary-text">
          <h2>{data.readinessLevel}</h2>
          <p className="muted">
            You match {formatNumber(data.skillMatchPercentage)}% of the skills this job asks for.
          </p>
          <div className="meter" aria-hidden="true"><span style={{ width: `${data.skillMatchPercentage}%` }} /></div>
          <span className="small muted">Skill match {formatNumber(data.skillMatchPercentage)}%</span>
        </div>
      </section>

      <div className="grid-two">
        <section className="card">
          <h2>Matched skills ({data.matchedSkills.length})</h2>
          <SkillTags skills={data.matchedSkills} tone="match" emptyText="None of the required skills were found in your resume." />
        </section>
        <section className="card">
          <h2>Missing skills ({data.missingSkills.length})</h2>
          <SkillTags skills={data.missingSkills} tone="miss" emptyText="You cover every required skill." />
        </section>
      </div>

      <div className="grid-two">
        <ListCard title="Strengths" items={data.strengths} />
        <ListCard title="Areas for improvement" items={data.improvements} />
      </div>
      <ListCard title="Your learning plan" items={data.recommendations} />
    </>
  )
}
