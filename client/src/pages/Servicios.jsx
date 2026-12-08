import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { api } from '../api'
import { money, tipoLabel, unidadLabel } from '../utils'

const vacio = {
  tipo: 'HOTEL',
  proveedor: '',
  descripcion: '',
  costo: '',
  unidad: 'PERSONA',
  activo: true
}

export default function Servicios() {
  const { user } = useOutletContext()
  const puedeEditar = user?.rol !== 'OPERADOR'
  const [servicios, setServicios] = useState([])
  const [form, setForm] = useState(vacio)
  const [editId, setEditId] = useState(null)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')

  const cargar = async () => {
    try {
      const response = await api.get('/servicios')
      setServicios(response.data ?? [])
    } catch (err) {
      setError(err.message)
    }
  }

  useEffect(() => {
    cargar()
  }, [])

  const cambiar = (event) => {
    const { name, value, type, checked } = event.target
    setForm({ ...form, [name]: type === 'checkbox' ? checked : value })
  }

  const guardar = async (event) => {
    event.preventDefault()
    setError('')
    setMensaje('')

    const payload = {
      tipo: form.tipo,
      proveedor: form.proveedor,
      descripcion: form.descripcion,
      costo: Number(form.costo),
      unidad: form.unidad,
      activo: form.activo
    }

    try {
      if (editId) {
        await api.put(`/servicios/${editId}`, payload)
        setMensaje('Servicio actualizado')
      } else {
        await api.post('/servicios', payload)
        setMensaje('Servicio registrado')
      }
      setForm(vacio)
      setEditId(null)
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  const editar = (servicio) => {
    setForm({
      tipo: servicio.tipo,
      proveedor: servicio.proveedor ?? '',
      descripcion: servicio.descripcion ?? '',
      costo: String(servicio.costo ?? ''),
      unidad: servicio.unidad,
      activo: servicio.activo
    })
    setEditId(servicio.id)
    setMensaje('')
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const alternar = async (servicio) => {
    try {
      await api.del(`/servicios/${servicio.id}`)
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <h1>Catálogo de servicios</h1>
          <p className="muted">Hoteles, tours, traslados y vuelos con su costo base.</p>
        </div>
      </header>

      {error ? <p className="alert">{error}</p> : null}
      {mensaje ? <p className="ok">{mensaje}</p> : null}

      {puedeEditar ? (
      <section className="panel">
        <h2>{editId ? 'Editar servicio' : 'Nuevo servicio'}</h2>
        <form onSubmit={guardar}>
          <div className="form-grid">
            <label className="field">
              <span>Tipo *</span>
              <select name="tipo" value={form.tipo} onChange={cambiar}>
                <option value="HOTEL">Hotel</option>
                <option value="TOUR">Tour</option>
                <option value="TRASLADO">Traslado</option>
                <option value="VUELO">Vuelo</option>
              </select>
            </label>
            <label className="field">
              <span>Proveedor</span>
              <input name="proveedor" value={form.proveedor} onChange={cambiar} maxLength="120" />
            </label>
            <label className="field field-wide">
              <span>Descripción *</span>
              <input name="descripcion" value={form.descripcion} onChange={cambiar} required maxLength="200" />
            </label>
            <label className="field">
              <span>Costo *</span>
              <input name="costo" type="number" min="0" step="0.01" value={form.costo} onChange={cambiar} required />
            </label>
            <label className="field">
              <span>Unidad *</span>
              <select name="unidad" value={form.unidad} onChange={cambiar}>
                <option value="PERSONA">Por persona</option>
                <option value="NOCHE">Por noche</option>
                <option value="GRUPO">Por grupo</option>
              </select>
            </label>
            <label className="field field-inline">
              <input name="activo" type="checkbox" checked={form.activo} onChange={cambiar} />
              <span>Activo</span>
            </label>
          </div>

          <div className="form-actions">
            <button className="btn btn-accent" type="submit">{editId ? 'Guardar cambios' : 'Registrar servicio'}</button>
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
          <h2>Servicios</h2>
          <span className="muted">{servicios.length} registros</span>
        </div>

        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Descripción</th>
                <th>Tipo</th>
                <th>Proveedor</th>
                <th className="right">Costo</th>
                <th>Unidad</th>
                <th>Estado</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {servicios.length === 0 ? (
                <tr><td colSpan="7" className="muted">Todavía no hay servicios.</td></tr>
              ) : servicios.map((servicio) => (
                <tr key={servicio.id}>
                  <td><strong>{servicio.descripcion}</strong></td>
                  <td>{tipoLabel(servicio.tipo)}</td>
                  <td>{servicio.proveedor || '—'}</td>
                  <td className="right">{money(servicio.costo)}</td>
                  <td>{unidadLabel(servicio.unidad)}</td>
                  <td>
                    <span className={`badge ${servicio.activo ? 'ok' : 'neutral'}`}>
                      {servicio.activo ? 'Activo' : 'Inactivo'}
                    </span>
                  </td>
                  <td className="actions">
                    {puedeEditar ? (
                      <>
                        <button className="btn btn-ghost btn-small" onClick={() => editar(servicio)}>Editar</button>
                        <button className="btn btn-ghost btn-small" onClick={() => alternar(servicio)}>
                          {servicio.activo ? 'Desactivar' : 'Activar'}
                        </button>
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
