import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../api'
import { money, noches, sumarDias } from '../utils'

const formInicial = {
  clienteId: '',
  destino: '',
  fechaInicio: sumarDias(7),
  fechaFin: sumarDias(12),
  adultos: 2,
  menores: 0,
  margenPct: 15,
  ivaPct: 16,
  validezDias: 15,
  notas: '',
  proximoSeguimiento: ''
}

export default function CotizacionEditor() {
  const { id } = useParams()
  const esNueva = !id || id === 'nueva'
  const navigate = useNavigate()

  const [clientes, setClientes] = useState([])
  const [servicios, setServicios] = useState([])
  const [form, setForm] = useState(formInicial)
  const [items, setItems] = useState([])
  const [seleccion, setSeleccion] = useState('')
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(!esNueva)
  const [guardando, setGuardando] = useState(false)

  useEffect(() => {
    api.get('/clientes')
      .then((response) => {
        const lista = response.data ?? []
        setClientes(lista)
        if (esNueva && lista.length > 0) {
          setForm((actual) => ({ ...actual, clienteId: String(lista[0].id) }))
        }
      })
      .catch((err) => setError(err.message))

    api.get('/servicios')
      .then((response) => setServicios(response.data ?? []))
      .catch((err) => setError(err.message))

    if (!esNueva) {
      api.get(`/cotizaciones/${id}`)
        .then((response) => {
          const cot = response.data
          setForm({
            clienteId: String(cot.clienteId),
            destino: cot.destino,
            fechaInicio: cot.fechaInicio,
            fechaFin: cot.fechaFin,
            adultos: cot.adultos,
            menores: cot.menores,
            margenPct: Number(cot.margenPct),
            ivaPct: Number(cot.ivaPct),
            validezDias: 15,
            notas: cot.notas ?? '',
            proximoSeguimiento: cot.proximoSeguimiento ?? ''
          })
          setItems(cot.items.map((item) => ({
            servicioId: item.servicioId,
            descripcion: item.descripcion,
            cantidad: item.cantidad,
            costoUnitario: Number(item.costoUnitario)
          })))
        })
        .catch((err) => setError(err.message))
        .finally(() => setCargando(false))
    }
  }, [id, esNueva])

  const cambiar = (event) => {
    const { name, value } = event.target
    setForm({ ...form, [name]: value })
  }

  const agregarServicio = (event) => {
    const valor = event.target.value
    setSeleccion(valor)
    if (!valor) return

    const servicio = servicios.find((item) => String(item.id) === valor)
    if (!servicio) return

    let cantidad = 1
    if (servicio.unidad === 'PERSONA') {
      cantidad = Math.max(1, Number(form.adultos) || 1)
    }
    if (servicio.unidad === 'NOCHE') {
      cantidad = Math.max(1, noches(form.fechaInicio, form.fechaFin) || 1)
    }

    setItems([
      ...items,
      {
        servicioId: servicio.id,
        descripcion: servicio.descripcion,
        cantidad,
        costoUnitario: Number(servicio.costo)
      }
    ])
    setSeleccion('')
  }

  const cambiarItem = (index, campo, valor) => {
    setItems(items.map((item, posicion) => {
      if (posicion !== index) return item
      if (campo === 'cantidad' || campo === 'costoUnitario') {
        return { ...item, [campo]: valor === '' ? '' : Number(valor) }
      }
      return { ...item, [campo]: valor }
    }))
  }

  const quitarItem = (index) => {
    setItems(items.filter((_, posicion) => posicion !== index))
  }

  const subtotal = items.reduce(
    (total, item) => total + (Number(item.cantidad) || 0) * (Number(item.costoUnitario) || 0),
    0
  )
  const margen = subtotal * (Number(form.margenPct) || 0) / 100
  const base = subtotal + margen
  const iva = base * (Number(form.ivaPct) || 0) / 100
  const total = base + iva
  const pax = (Number(form.adultos) || 0) + (Number(form.menores) || 0)
  const porPersona = total / Math.max(pax, 1)

  const guardar = async (event) => {
    event.preventDefault()
    setError('')

    if (!form.clienteId) {
      setError('Selecciona un cliente')
      return
    }
    if (!form.destino.trim()) {
      setError('Escribe el destino')
      return
    }
    if (!form.fechaInicio || !form.fechaFin || form.fechaFin < form.fechaInicio) {
      setError('Revisa las fechas del viaje')
      return
    }
    if (items.length === 0) {
      setError('Agrega al menos un servicio a la cotización')
      return
    }

    const payload = {
      clienteId: Number(form.clienteId),
      destino: form.destino,
      fechaInicio: form.fechaInicio,
      fechaFin: form.fechaFin,
      adultos: Number(form.adultos),
      menores: Number(form.menores) || 0,
      margenPct: Number(form.margenPct),
      ivaPct: Number(form.ivaPct),
      validezDias: Number(form.validezDias) || 15,
      notas: form.notas,
      proximoSeguimiento: form.proximoSeguimiento || null,
      items: items.map((item) => ({
        servicioId: item.servicioId,
        descripcion: item.descripcion,
        cantidad: Number(item.cantidad),
        costoUnitario: Number(item.costoUnitario)
      }))
    }

    setGuardando(true)
    try {
      if (esNueva) {
        await api.post('/cotizaciones', payload)
      } else {
        await api.put(`/cotizaciones/${id}`, payload)
      }
      navigate('/cotizaciones')
    } catch (err) {
      setError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  if (cargando) return <div className="page"><p className="muted">Cargando cotización…</p></div>

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <h1>{esNueva ? 'Nueva cotización' : 'Editar cotización'}</h1>
          <p className="muted">Arma el viaje y el sistema calcula margen, IVA y precio por persona.</p>
        </div>
        <Link className="btn btn-ghost" to="/cotizaciones">Volver</Link>
      </header>

      {error ? <p className="alert">{error}</p> : null}

      <form onSubmit={guardar}>
        <section className="panel">
          <h2>Datos del viaje</h2>
          <div className="form-grid">
            <label className="field">
              <span>Cliente *</span>
              <select name="clienteId" value={form.clienteId} onChange={cambiar} required>
                <option value="">Selecciona un cliente</option>
                {clientes.map((cliente) => (
                  <option key={cliente.id} value={cliente.id}>
                    {cliente.nombre}{cliente.empresa ? ` · ${cliente.empresa}` : ''}
                  </option>
                ))}
              </select>
            </label>

            <label className="field">
              <span>Destino *</span>
              <input name="destino" value={form.destino} onChange={cambiar}
                placeholder="Ej. Cancún, Quintana Roo" required maxLength="120" />
            </label>

            <label className="field">
              <span>Salida *</span>
              <input name="fechaInicio" type="date" value={form.fechaInicio} onChange={cambiar} required />
            </label>

            <label className="field">
              <span>Regreso *</span>
              <input name="fechaFin" type="date" value={form.fechaFin} onChange={cambiar} required />
            </label>

            <label className="field">
              <span>Adultos *</span>
              <input name="adultos" type="number" min="1" value={form.adultos} onChange={cambiar} required />
            </label>

            <label className="field">
              <span>Menores</span>
              <input name="menores" type="number" min="0" value={form.menores} onChange={cambiar} />
            </label>

            <label className="field">
              <span>Margen %</span>
              <input name="margenPct" type="number" min="0" max="100" step="0.01"
                value={form.margenPct} onChange={cambiar} />
            </label>

            <label className="field">
              <span>IVA %</span>
              <input name="ivaPct" type="number" min="0" max="100" step="0.01"
                value={form.ivaPct} onChange={cambiar} />
            </label>

            <label className="field">
              <span>Validez (días)</span>
              <input name="validezDias" type="number" min="1" value={form.validezDias} onChange={cambiar} />
            </label>

            <label className="field">
              <span>Próximo seguimiento</span>
              <input name="proximoSeguimiento" type="date" value={form.proximoSeguimiento} onChange={cambiar} />
            </label>

            <label className="field field-wide">
              <span>Notas para el cliente</span>
              <input name="notas" value={form.notas} onChange={cambiar} maxLength="500"
                placeholder="Qué incluye, condiciones, extras…" />
            </label>
          </div>
        </section>

        <section className="panel">
          <div className="panel-head">
            <h2>Servicios incluidos</h2>
            <select value={seleccion} onChange={agregarServicio} aria-label="Agregar servicio">
              <option value="">+ Agregar servicio del catálogo</option>
              {servicios.filter((servicio) => servicio.activo).map((servicio) => (
                <option key={servicio.id} value={servicio.id}>
                  {servicio.descripcion} · {money(servicio.costo)}
                </option>
              ))}
            </select>
          </div>

          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Descripción</th>
                  <th className="right">Cantidad</th>
                  <th className="right">Costo unitario</th>
                  <th className="right">Importe</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {items.length === 0 ? (
                  <tr><td colSpan="5" className="muted">Agrega servicios del catálogo.</td></tr>
                ) : items.map((item, index) => (
                  <tr key={`${item.servicioId}-${index}`}>
                    <td>
                      <input
                        className="inline-input"
                        value={item.descripcion}
                        onChange={(event) => cambiarItem(index, 'descripcion', event.target.value)}
                        required
                      />
                    </td>
                    <td className="right">
                      <input
                        className="inline-input right"
                        type="number"
                        min="1"
                        value={item.cantidad}
                        onChange={(event) => cambiarItem(index, 'cantidad', event.target.value)}
                        required
                      />
                    </td>
                    <td className="right">
                      <input
                        className="inline-input right"
                        type="number"
                        min="0"
                        step="0.01"
                        value={item.costoUnitario}
                        onChange={(event) => cambiarItem(index, 'costoUnitario', event.target.value)}
                        required
                      />
                    </td>
                    <td className="right">
                      {money((Number(item.cantidad) || 0) * (Number(item.costoUnitario) || 0))}
                    </td>
                    <td className="actions">
                      <button type="button" className="btn btn-danger btn-small" onClick={() => quitarItem(index)}>
                        Quitar
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="totales">
            <div><span>Subtotal</span><strong>{money(subtotal)}</strong></div>
            <div><span>Margen ({form.margenPct || 0}%)</span><strong>{money(margen)}</strong></div>
            <div><span>IVA ({form.ivaPct || 0}%)</span><strong>{money(iva)}</strong></div>
            <div className="total"><span>Total</span><strong>{money(total)}</strong></div>
            <div><span>Por persona ({Math.max(pax, 1)})</span><strong>{money(porPersona)}</strong></div>
          </div>
        </section>

        <div className="form-actions">
          <button className="btn btn-accent" type="submit" disabled={guardando}>
            {guardando ? 'Guardando…' : 'Guardar cotización'}
          </button>
          <Link className="btn btn-ghost" to="/cotizaciones">Cancelar</Link>
        </div>
      </form>
    </div>
  )
}
