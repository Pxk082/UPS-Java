import { Link } from 'react-router-dom'
import { fetchHistory } from '../services/api.js'
import useAsync from '../services/useAsync.js'
import { formatDate, scoreTone } from '../services/format.js'
import { EmptyState, ErrorBanner, Loader } from '../components/States.jsx'

export default function History() {
  const { data, loading, error, reload } = useAsync(fetchHistory)

  return (
    <>
      <div className="page-head">
        <div>
          <h1>History</h1>
          <p className="muted">Every analysis you have run, newest first.</p>
        </div>
        <Link to="/analyze" className="btn btn-primary">Analyze a resume</Link>
      </div>

      {loading && <Loader text="Loading history..." />}
      {error && <ErrorBanner message={error} onRetry={reload} />}
      {data && data.length === 0 && (
        <EmptyState title="Nothing here yet" text="Your saved analyses will show up in this list."
                    actionTo="/analyze" actionLabel="Run your first analysis" />
      )}
      {data && data.length > 0 && (
        <div className="card table-wrap">
          <table className="table">
            <thead>
              <tr><th>Job role</th><th>Student</th><th>Readiness</th><th>Date</th><th><span className="sr-only">Actions</span></th></tr>
            </thead>
            <tbody>
              {data.map((a) => (
                <tr key={a.id}>
                  <td><strong>{a.jobRole}</strong></td>
                  <td>{a.studentName}</td>
                  <td><span className={`score-pill tone-${scoreTone(a.readinessScore)}`}>{a.readinessScore}</span></td>
                  <td className="muted">{formatDate(a.createdAt)}</td>
                  <td><Link to={`/results/${a.id}`} className="link">View results</Link></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}
