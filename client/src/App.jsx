import { useEffect, useState } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import { api } from './api'
import Layout from './components/Layout'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Clientes from './pages/Clientes'
import Servicios from './pages/Servicios'
import Cotizaciones from './pages/Cotizaciones'
import CotizacionEditor from './pages/CotizacionEditor'
import CotizacionPrint from './pages/CotizacionPrint'
import Publica from './pages/Publica'
import Usuarios from './pages/Usuarios'

export default function App() {
  const [user, setUser] = useState(undefined)
  const [ready, setReady] = useState(false)

  useEffect(() => {
    let alive = true

    api.get('/auth/me')
      .then((response) => {
        if (alive) {
          setUser(response.data)
          setReady(true)
        }
      })
      .catch(() => {
        if (alive) {
          setUser(null)
          setReady(true)
        }
      })

    return () => {
      alive = false
    }
  }, [])

  if (!ready) {
    return <div className="splash">Cargando CotizaViaje…</div>
  }

  if (!user) {
    return (
      <Routes>
        <Route path="/p/:token" element={<Publica />} />
        <Route path="*" element={<Login onLogin={setUser} />} />
      </Routes>
    )
  }

  const logout = async () => {
    try {
      await api.logout()
    } catch {
      // la sesión pudo expirar
    }
    setUser(null)
  }

  return (
    <Routes>
      <Route path="/p/:token" element={<Publica />} />
      <Route path="/cotizaciones/:id/imprimir" element={<CotizacionPrint />} />
      <Route element={<Layout user={user} onLogout={logout} />}>
        <Route path="/" element={<Dashboard />} />
        <Route path="/clientes" element={<Clientes />} />
        <Route path="/servicios" element={<Servicios />} />
        <Route path="/usuarios" element={user?.rol === 'SUPERADMIN' ? <Usuarios /> : <Navigate to="/" replace />} />
        <Route path="/cotizaciones" element={<Cotizaciones />} />
        <Route path="/cotizaciones/nueva" element={<CotizacionEditor />} />
        <Route path="/cotizaciones/:id" element={<CotizacionEditor />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  )
}
