import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { analyzeResume, toApiError } from '../services/api.js'
import { ErrorBanner } from '../components/States.jsx'

function Field({ label, error, children }) {
  return (
    <label className={'field' + (error ? ' has-error' : '')}>
      <span className="field-label">{label}</span>
      {children}
      {error && <span className="field-error" role="alert">{error}</span>}
    </label>
  )
}

export default function Analyzer() {
  const navigate = useNavigate()
  const [form, setForm] = useState({ studentName: '', resumeText: '', jobDescription: '' })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState({})

  const update = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }))

  async function submit(e) {
    e.preventDefault()
    setLoading(true)
    setError('')
    setFieldErrors({})
    try {
      // Validation and scoring happen in the backend. The UI only shows the outcome.
      const result = await analyzeResume(form)
      navigate(`/results/${result.id}`)
    } catch (err) {
      const apiError = toApiError(err)
      setError(apiError.message)
      setFieldErrors(apiError.fieldErrors)
    } finally {
      setLoading(false)
    }
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Analyze a resume</h1>
          <p className="muted">Paste your resume and the job description. We compare the skills in both.</p>
        </div>
      </div>

      <form className="card form" onSubmit={submit} noValidate>
        {error && <ErrorBanner message={error} />}
        <Field label="Your name" error={fieldErrors.studentName}>
          <input value={form.studentName} onChange={update('studentName')} placeholder="For example, Bhanu" maxLength={100} />
        </Field>
        <div className="grid-two tight">
          <Field label="Resume content" error={fieldErrors.resumeText}>
            <textarea value={form.resumeText} onChange={update('resumeText')} rows={14}
                      placeholder="Paste the text of your resume: education, skills, projects, experience." />
          </Field>
          <Field label="Job description" error={fieldErrors.jobDescription}>
            <textarea value={form.jobDescription} onChange={update('jobDescription')} rows={14}
                      placeholder="Paste the job description. Tip: start with a line like “Job Title: Data Analyst”." />
          </Field>
        </div>
        <div className="form-foot">
          <button className="btn btn-primary btn-large" type="submit" disabled={loading}>
            {loading ? <><span className="spinner spinner-light" aria-hidden="true" /> Analyzing...</> : 'Analyze resume'}
          </button>
        </div>
      </form>
    </>
  )
}
