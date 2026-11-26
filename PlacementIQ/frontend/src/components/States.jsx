import { Link } from 'react-router-dom'

export function Loader({ text = 'Loading...' }) {
  return (
    <div className="loader" role="status">
      <span className="spinner" aria-hidden="true" />
      <span>{text}</span>
    </div>
  )
}

export function ErrorBanner({ message, onRetry }) {
  return (
    <div className="banner banner-error" role="alert">
      <span>{message}</span>
      {onRetry && <button className="btn btn-small btn-light" onClick={onRetry}>Try again</button>}
    </div>
  )
}

export function EmptyState({ title, text, actionTo, actionLabel }) {
  return (
    <div className="card empty">
      <h3>{title}</h3>
      <p className="muted">{text}</p>
      {actionTo && <Link to={actionTo} className="btn btn-primary">{actionLabel}</Link>}
    </div>
  )
}
