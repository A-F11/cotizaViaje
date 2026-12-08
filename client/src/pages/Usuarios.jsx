import { useEffect, useState } from 'react'
import { api } from '../api'

const vacio = { username: '', password: '', nombre: '', rol: 'OPERADOR' }
const roles = ['SUPERADMIN', 'ADMIN', 'OPERADOR']

const rolLabel = {
  SUPERADMIN: 'SuperAdmin',
  ADMIN: 'Administrador',
  OPERADOR: 'Operador'
}

const rolClase = {
  SUPERADMIN: 'ok',
  ADMIN: 'info',
  OPERADOR: 'neutral'
}

export default function Usuarios() {
  const [usuarios, setUsuarios] = useState([])
  const [form, setForm] = useState(vacio)
  const [editId, setEditId] = useState(null)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')

  const cargar = async () => {
    try {
      const response = await api.get('/usuarios')
      setUsuarios(response.data ?? [])
    } catch (err) {
      setError(err.message)
    }
  }

  useEffect(() => {
    cargar()
  }, [])

  const cambiar = (event) => {
    setForm({ ...form, [event.target.name]: event.target.value })
  }

  const guardar = async (event) => {
    event.preventDefault()
    setError('')
    setMensaje('')

    try {
      if (editId) {
        await api.put(`/usuarios/${editId}`, form)
        setMensaje('Usuario actualizado')
      } else {
        await api.post('/usuarios', form)
        setMensaje('Usuario registrado')
      }
      setForm(vacio)
      setEditId(null)
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  const editar = (usuario) => {
    setForm({
      username: usuario.username ?? '',
      password: '',
      nombre: usuario.nombre ?? '',
      rol: usuario.rol ?? 'OPERADOR'
    })
    setEditId(usuario.id)
    setMensaje('')
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const eliminar = async (usuario) => {
    if (!window.confirm(`¿Eliminar al usuario ${usuario.username}?`)) return

    try {
      await api.del(`/usuarios/${usuario.id}`)
      setMensaje('Usuario eliminado')
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <h1>Usuarios</h1>
          <p className="muted">Solo SuperAdmin: alta, edición, roles y baja de cuentas.</p>
        </div>
      </header>

      {error ? <p className="alert">{error}</p> : null}
      {mensaje ? <p className="ok">{mensaje}</p> : null}

      <section className="panel">
        <h2>{editId ? 'Editar usuario' : 'Nuevo usuario'}</h2>
        <form onSubmit={guardar}>
          <div className="form-grid">
            <label className="field">
              <span>Usuario *</span>
              <input name="username" value={form.username} onChange={cambiar} required maxLength="60" />
            </label>
            <label className="field">
              <span>Nombre *</span>
              <input name="nombre" value={form.nombre} onChange={cambiar} required maxLength="120" />
            </label>
            <label className="field">
              <span>{editId ? 'Contraseña (dejar vacía para conservar)' : 'Contraseña *'}</span>
              <input name="password" type="password" value={form.password} onChange={cambiar}
                     required={!editId} autoComplete="new-password" />
            </label>
            <label className="field">
              <span>Rol *</span>
              <select name="rol" value={form.rol} onChange={cambiar}>
                {roles.map((rol) => <option key={rol} value={rol}>{rolLabel[rol]}</option>)}
              </select>
            </label>
          </div>

          <div className="form-actions">
            <button className="btn btn-accent" type="submit">{editId ? 'Guardar cambios' : 'Registrar usuario'}</button>
            {editId ? (
              <button type="button" className="btn btn-ghost" onClick={() => { setEditId(null); setForm(vacio) }}>
                Cancelar
              </button>
            ) : null}
          </div>
        </form>
      </section>

      <section className="panel">
        <div className="panel-head">
          <h2>Cuentas</h2>
          <span className="muted">{usuarios.length} usuarios</span>
        </div>

        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Usuario</th>
                <th>Nombre</th>
                <th>Rol</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {usuarios.length === 0 ? (
                <tr><td colSpan="4" className="muted">Todavía no hay usuarios.</td></tr>
              ) : usuarios.map((usuario) => (
                <tr key={usuario.id}>
                  <td><strong>{usuario.username}</strong></td>
                  <td>{usuario.nombre}</td>
                  <td><span className={`badge ${rolClase[usuario.rol] || 'neutral'}`}>{rolLabel[usuario.rol] || usuario.rol}</span></td>
                  <td className="actions">
                    <button className="btn btn-ghost btn-small" onClick={() => editar(usuario)}>Editar</button>
                    <button className="btn btn-danger btn-small" onClick={() => eliminar(usuario)}>Eliminar</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  )
}
