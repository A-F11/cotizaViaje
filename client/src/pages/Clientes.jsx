import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { api } from '../api'

const vacio = { nombre: '', empresa: '', email: '', telefono: '', notas: '' }

export default function Clientes() {
  const { user } = useOutletContext()
  const puedeEditar = user?.rol !== 'OPERADOR'
  const [clientes, setClientes] = useState([])
  const [form, setForm] = useState(vacio)
  const [editId, setEditId] = useState(null)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')

  const cargar = async () => {
    try {
      const response = await api.get('/clientes')
      setClientes(response.data ?? [])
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
        await api.put(`/clientes/${editId}`, form)
        setMensaje('Cliente actualizado')
      } else {
        await api.post('/clientes', form)
        setMensaje('Cliente registrado')
      }
      setForm(vacio)
      setEditId(null)
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  const editar = (cliente) => {
    setForm({
      nombre: cliente.nombre ?? '',
      empresa: cliente.empresa ?? '',
      email: cliente.email ?? '',
      telefono: cliente.telefono ?? '',
      notas: cliente.notas ?? ''
    })
    setEditId(cliente.id)
    setMensaje('')
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const eliminar = async (cliente) => {
    if (!window.confirm(`¿Eliminar a ${cliente.nombre}?`)) return

    try {
      await api.del(`/clientes/${cliente.id}`)
      setMensaje('Cliente eliminado')
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <h1>Clientes</h1>
          <p className="muted">Datos de contacto para tus cotizaciones.</p>
        </div>
      </header>

      {error ? <p className="alert">{error}</p> : null}
      {mensaje ? <p className="ok">{mensaje}</p> : null}

      {puedeEditar ? (
      <section className="panel">
        <h2>{editId ? 'Editar cliente' : 'Nuevo cliente'}</h2>
        <form onSubmit={guardar}>
          <div className="form-grid">
            <label className="field">
              <span>Nombre *</span>
              <input name="nombre" value={form.nombre} onChange={cambiar} required maxLength="120" />
            </label>
            <label className="field">
              <span>Empresa</span>
              <input name="empresa" value={form.empresa} onChange={cambiar} maxLength="120" />
            </label>
            <label className="field">
              <span>Email</span>
              <input name="email" type="email" value={form.email} onChange={cambiar} maxLength="120" />
            </label>
            <label className="field">
              <span>Teléfono</span>
              <input name="telefono" value={form.telefono} onChange={cambiar} maxLength="40" />
            </label>
            <label className="field field-wide">
              <span>Notas</span>
              <input name="notas" value={form.notas} onChange={cambiar} maxLength="500"
                placeholder="Preferencias, temporadas, etc." />
            </label>
          </div>

          <div className="form-actions">
            <button className="btn btn-accent" type="submit">{editId ? 'Guardar cambios' : 'Registrar cliente'}</button>
            {editId ? (
              <button type="button" className="btn btn-ghost" onClick={() => { setEditId(null); setForm(vacio) }}>
                Cancelar
              </button>
            ) : null}
          </div>
        </form>
      </section>
      ) : null}

      <section className="panel">
        <div className="panel-head">
          <h2>Directorio</h2>
          <span className="muted">{clientes.length} clientes</span>
        </div>

        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Empresa</th>
                <th>Contacto</th>
                <th>Notas</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {clientes.length === 0 ? (
                <tr><td colSpan="5" className="muted">Todavía no hay clientes.</td></tr>
              ) : clientes.map((cliente) => (
                <tr key={cliente.id}>
                  <td><strong>{cliente.nombre}</strong></td>
                  <td>{cliente.empresa || '—'}</td>
                  <td>
                    <div>{cliente.email || '—'}</div>
                    <div className="muted">{cliente.telefono || ''}</div>
                  </td>
                  <td className="muted">{cliente.notas || '—'}</td>
                  <td className="actions">
                    {puedeEditar ? (
                      <>
                        <button className="btn btn-ghost btn-small" onClick={() => editar(cliente)}>Editar</button>
                        <button className="btn btn-danger btn-small" onClick={() => eliminar(cliente)}>Eliminar</button>
                      </>
                    ) : <span className="muted">Solo lectura</span>}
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
