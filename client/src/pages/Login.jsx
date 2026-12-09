import { useState } from 'react'
import { api, API } from '../api'
import { entornoLabel } from '../utils'

export default function Login({ onLogin }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setCargando(true)

    try {
      const response = await api.login(username, password)
      onLogin(response.data)
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="brand login-brand">
          <span className="brand-mark">CV</span>
          <div>
            <strong>CotizaViaje</strong>
            <small>Asesoría de viajes</small>
          </div>
        </div>

        <h1>Bienvenido a CotizaViaje</h1>
        <p className="muted">Inicia sesión para cotizar y dar seguimiento a tus viajes.</p>

        <form onSubmit={submit}>
          <label className="field">
            <span>Usuario</span>
            <input
              value={username}
              onChange={(event) => setUsername(event.target.value)}
              autoComplete="username"
              required
            />
          </label>

          <label className="field">
            <span>Contraseña</span>
            <input
              type="password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              autoComplete="current-password"
              required
            />
          </label>

          {error ? <p className="alert">{error}</p> : null}

          <button className="btn btn-accent btn-block" type="submit" disabled={cargando}>
            {cargando ? 'Entrando…' : 'Entrar'}
          </button>
        </form>

        <p className="login-hint">Ambiente: {entornoLabel(API)} · Credenciales proporcionadas por el administrador.</p>
      </div>
    </div>
  )
}
