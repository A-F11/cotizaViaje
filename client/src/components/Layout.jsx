import { NavLink, Outlet } from 'react-router-dom'

const links = [
  { to: '/', label: 'Panel', end: true },
  { to: '/clientes', label: 'Clientes' },
  { to: '/servicios', label: 'Catálogo' },
  { to: '/cotizaciones', label: 'Cotizaciones' }
]

export default function Layout({ user, onLogout }) {
  const esSuperAdmin = user?.rol === 'SUPERADMIN'
  const linksVisibles = esSuperAdmin
    ? [...links, { to: '/usuarios', label: 'Usuarios' }]
    : links

  return (
    <div className="shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark">CV</span>
          <div>
            <strong>CotizaViaje</strong>
            <small>Asesoría de viajes</small>
          </div>
        </div>

        <NavLink to="/cotizaciones/nueva" className="btn btn-accent sidebar-cta">
          + Nueva cotización
        </NavLink>

        <nav className="nav">
          {linksVisibles.map((link) => (
            <NavLink
              key={link.to}
              to={link.to}
              end={link.end}
              className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
            >
              {link.label}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-user">
          <div>
            <strong>{user?.nombre || user?.username}</strong>
            <small>{user?.username} · {user?.rol === 'SUPERADMIN' ? 'SuperAdmin' : user?.rol === 'ADMIN' ? 'Admin' : 'Operador'}</small>
          </div>
          <button type="button" className="btn btn-ghost btn-small" onClick={onLogout}>
            Salir
          </button>
        </div>
      </aside>

      <main className="main">
        <Outlet context={{ user }} />
      </main>
    </div>
  )
}
