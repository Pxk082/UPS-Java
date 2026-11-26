import { Link } from 'react-router-dom'
import { fetchDashboard } from '../services/api.js'
import useAsync from '../services/useAsync.js'
import { formatDate, formatNumber } from '../services/format.js'
import ScoreRing from '../components/ScoreRing.jsx'
import StatCard from '../components/StatCard.jsx'
import SkillChart from '../components/SkillChart.jsx'
import { EmptyState, ErrorBanner, Loader } from '../components/States.jsx'

export default function Dashboard() {
  const { data, loading, error, reload } = useAsync(fetchDashboard)

  if (loading) return <Loader text="Loading your dashboard..." />
  if (error) return <ErrorBanner message={error} onRetry={reload} />

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Welcome back</h1>
          <p className="muted">Here is where your placement readiness stands.</p>
        </div>
        <div className="actions">
          <Link to="/analyze" className="btn btn-primary">Analyze a resume</Link>
          <Link to="/history" className="btn btn-light">View history</Link>
        </div>
      </div>

      {data.totalAnalyses === 0 ? (
        <EmptyState title="No analyses yet" text="Analyze your first resume to see your readiness score, skill gaps and charts here."
                    actionTo="/analyze" actionLabel="Analyze your first resume" />
      ) : (
        <>
          <div className="grid-stats">
            <div className="card stat stat-ring">
              <span className="stat-label">Overall readiness</span>
              <ScoreRing score={Math.round(data.averageReadiness)} size={120} label="average" />
            </div>
            <StatCard label="Resumes analyzed" value={data.totalAnalyses} />
            <StatCard label="Matched skills" value={`${formatNumber(data.averageMatchPercentage)}%`} hint="average across analyses" />
            <StatCard label="Missing skills" value={formatNumber(data.averageMissingSkills)} hint="average per analysis" />
          </div>

          <div className="grid-two">
            <section className="card">
              <h2>Skill distribution</h2>
              <p className="muted">How often each skill was matched or missing.</p>
              <SkillChart data={data.skillDistribution} />
            </section>
            <section className="card">
              <h2>Recent analyses</h2>
              <ul className="recent">
                {data.recentAnalyses.map((a) => (
                  <li key={a.id}>
                    <div>
                      <strong>{a.jobRole}</strong>
                      <span className="muted small">{a.studentName} · {formatDate(a.createdAt)}</span>
                    </div>
                    <div className="recent-right">
                      <span className="score-pill">{a.readinessScore}</span>
                      <Link to={`/results/${a.id}`} className="link">View</Link>
                    </div>
                  </li>
                ))}
              </ul>
            </section>
          </div>
        </>
      )}
    </>
  )
}
