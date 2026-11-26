import { Link } from 'react-router-dom'

const features = [
  { title: 'Skill gap detection', text: 'Paste a job description and see which required skills your resume already shows and which it does not.' },
  { title: 'A score you can explain', text: 'Your readiness score uses a fixed formula: weighted skill match, proof in your resume, and resume structure.' },
  { title: 'Next steps for each gap', text: 'Every missing skill comes with a concrete project or practice task, not generic advice.' },
  { title: 'Progress you can track', text: 'Each analysis is saved. Compare roles and see how your score changes as you improve.' },
]

const steps = [
  { title: 'Paste your resume', text: 'Add your resume text and your name.' },
  { title: 'Paste a job description', text: 'Use the role you want to apply for.' },
  { title: 'Read your results', text: 'Get your score, skill gaps and a learning plan.' },
]

export default function Landing() {
  return (
    <div className="landing">
      <header className="landing-nav">
        <span className="brand"><span className="brand-mark" aria-hidden="true">P</span>PlacementIQ</span>
        <Link to="/dashboard" className="btn btn-light">Open dashboard</Link>
      </header>

      <section className="hero">
        <h1>Find out how ready your resume is for the job you want.</h1>
        <p>
          PlacementIQ compares your resume with a real job description, scores your readiness out of 100,
          and tells you exactly which skills to build next.
        </p>
        <Link to="/analyze" className="btn btn-primary btn-large">Get started</Link>
      </section>

      <section className="section">
        <h2>What you get</h2>
        <div className="grid-4">
          {features.map((f) => (
            <div key={f.title} className="card feature">
              <h3>{f.title}</h3>
              <p className="muted">{f.text}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="section">
        <h2>How it works</h2>
        <ol className="steps">
          {steps.map((s, i) => (
            <li key={s.title} className="card step">
              <span className="step-num">{i + 1}</span>
              <div><h3>{s.title}</h3><p className="muted">{s.text}</p></div>
            </li>
          ))}
        </ol>
      </section>

      <footer className="landing-foot">PlacementIQ is a college software engineering project.</footer>
    </div>
  )
}
