// Display-only helpers. No business logic here.
export const formatDate = (iso) =>
  new Date(iso).toLocaleString(undefined, { day: 'numeric', month: 'short', year: 'numeric', hour: 'numeric', minute: '2-digit' })

export const formatNumber = (n) => (Number.isInteger(n) ? n : n.toFixed(1))

/** Maps a score band to a CSS class. The band meaning (level text) comes from the backend. */
export const scoreTone = (score) => (score >= 80 ? 'good' : score >= 60 ? 'ok' : score >= 40 ? 'warn' : 'low')
