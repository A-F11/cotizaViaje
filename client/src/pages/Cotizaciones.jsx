import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api'
import { estadoClase, estadoLabel, fecha, money } from '../utils'

export default function Cotizaciones() {
  const [lista, setLista] = useState([])
  const [estado, setEstado] = useState('TODAS')
  const [q, setQ] = useState('')
  const [busqueda, setBusqueda] = useState('')
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const navigate = useNavigate()

  const cargar = async (filtro = estado, texto = busqueda) => {
    try {
      const params = new URLSearchParams()
      if (filtro && filtro !== 'TODAS') params.set('estado', filtro)
      if (texto) params.set('q', texto)
      const query = params.toString()
      const response = await api.get(`/cotizaciones${query ? `?${query}` : ''}`)
      setLista(response.data ?? [])
      setError('')
    } catch (err) {
      setError(err.message)
    }
  }

  useEffect(() => {
    cargar(estado, busqueda)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [estado])

  const buscar = (event) => {
    event.preventDefault()
    setBusqueda(q)
    cargar(estado, q)
  }

  const cambiarEstado = async (cotizacion, nuevo) => {
    setError('')
    setMensaje('')
    try {
      await api.patch(`/cotizaciones/${cotizacion.id}/estado?estado=${nuevo}`)
      setMensaje(`Cotización ${cotizacion.folio} marcada como ${estadoLabel(nuevo).toLowerCase()}`)
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  const duplicar = async (cotizacion) => {
    try {
      const response = await api.post(`/cotizaciones/${cotizacion.id}/duplicar`)
      navigate(`/cotizaciones/${response.data.id}`)
    } catch (err) {
      setError(err.message)
    }
  }

  const eliminar = async (cotizacion) => {
    if (!window.confirm(`¿Eliminar la cotización ${cotizacion.folio}?`)) return
    try {
      await api.del(`/cotizaciones/${cotizacion.id}`)
      setMensaje('Cotización eliminada')
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  const copiarLink = async (cotizacion) => {
    const url = `${window.location.origin}${import.meta.env.BASE_URL}p/${cotizacion.token}`
    try {
      await navigator.clipboard.writeText(url)
      setMensaje('Enlace del cliente copiado')
    } catch {
      window.prompt('Copia el enlace para el cliente:', url)
    }
  }

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <h1>Cotizaciones</h1>
          <p className="muted">Crea, envía y da seguimiento a cada propuesta.</p>
        </div>
        <Link className="btn btn-accent" to="/cotizaciones/nueva">Nueva cotización</Link>
      </header>

      {error ? <p className="alert">{error}</p> : null}
      {mensaje ? <p className="ok">{mensaje}</p> : null}

      <section className="panel">
        <div className="toolbar">
          <form className="toolbar-form" onSubmit={buscar}>
            <input
              placeholder="Buscar por folio, cliente o destino"
              value={q}
              onChange={(event) => setQ(event.target.value)}
            />
            <button className="btn btn-ghost" type="submit">Buscar</button>
          </form>

          <select value={estado} onChange={(event) => setEstado(event.target.value)}>
            <option value="TODAS">Todas</option>
            <option value="BORRADOR">Borradores</option>
            <option value="ENVIADA">Enviadas</option>
            <option value="GANADA">Ganadas</option>
            <option value="PERDIDA">Perdidas</option>
          </select>
        </div>

        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Folio</th>
                <th>Cliente</th>
                <th>Destino</th>
                <th>Fechas</th>
                <th className="right">Total</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {lista.length === 0 ? (
                <tr><td colSpan="7" className="muted">No hay cotizaciones con ese filtro.</td></tr>
              ) : lista.map((cot) => (
                <tr key={cot.id}>
                  <td><strong>{cot.folio}</strong></td>
                  <td>{cot.clienteNombre}</td>
                  <td>{cot.destino}</td>
                  <td className="muted">{fecha(cot.fechaInicio)} → {fecha(cot.fechaFin)}</td>
                  <td className="right">{money(cot.total)}</td>
                  <td>
                    <span className={`badge ${estadoClase(cot)}`}>
                      {estadoLabel(cot.estado)}{cot.vencida ? ' · vencida' : ''}
                    </span>
                  </td>
                  <td className="actions">
                    {cot.estado === 'BORRADOR' || cot.estado === 'ENVIADA' ? (
                      <Link className="btn btn-ghost btn-small" to={`/cotizaciones/${cot.id}`}>Editar</Link>
                    ) : null}
                    {cot.estado === 'BORRADOR' ? (
                      <button className="btn btn-ghost btn-small" onClick={() => cambiarEstado(cot, 'ENVIADA')}>
                        Enviar
                      </button>
                    ) : null}
                    {cot.estado === 'ENVIADA' ? (
                      <>
                        <button className="btn btn-ghost btn-small" onClick={() => cambiarEstado(cot, 'GANADA')}>Ganada</button>
                        <button className="btn btn-ghost btn-small" onClick={() => cambiarEstado(cot, 'PERDIDA')}>Perdida</button>
                      </>
                    ) : null}
                    {cot.estado === 'GANADA' || cot.estado === 'PERDIDA' ? (
                      <button className="btn btn-ghost btn-small" onClick={() => cambiarEstado(cot, 'ENVIADA')}>Reabrir</button>
                    ) : null}
                    <button className="btn btn-ghost btn-small" onClick={() => duplicar(cot)}>Duplicar</button>
                    {cot.estado !== 'BORRADOR' ? (
                      <>
                        <Link className="btn btn-ghost btn-small" to={`/cotizaciones/${cot.id}/imprimir`}>Imprimir</Link>
                        <button className="btn btn-ghost btn-small" onClick={() => copiarLink(cot)}>Link</button>
                      </>
                    ) : null}
                    {cot.estado === 'BORRADOR' ? (
                      <button className="btn btn-danger btn-small" onClick={() => eliminar(cot)}>Eliminar</button>
                    ) : null}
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
