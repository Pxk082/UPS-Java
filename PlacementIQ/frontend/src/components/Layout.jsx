import { NavLink, Outlet, Link } from 'react-router-dom'

const links = [
  { to: '/dashboard', label: 'Dashboard' },
  { to: '/analyze', label: 'Analyze resume' },
  { to: '/history', label: 'History' },
]

export default function Layout() {
  return (
    <div className="shell">
      <aside className="sidebar">
        <Link to="/" className="brand">
          <span className="brand-mark" aria-hidden="true">P</span>
          PlacementIQ
        </Link>
        <nav className="nav" aria-label="Main">
          {links.map((l) => (
            <NavLink key={l.to} to={l.to} className={({ isActive }) => 'nav-link' + (isActive ? ' active' : '')}>
              {l.label}
            </NavLink>
          ))}
        </nav>
        <p className="sidebar-note">Scores come from the skills in your resume and the job description.</p>
      </aside>
      <main className="content">
        <Outlet />
      </main>
    </div>
  )
}
