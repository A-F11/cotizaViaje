import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import { estadoClase, estadoLabel, fecha, money } from '../utils'

export default function Dashboard() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/dashboard')
      .then((response) => setData(response.data))
      .catch((err) => setError(err.message))
  }, [])

  if (error) return <div className="page"><p className="alert">{error}</p></div>
  if (!data) return <div className="page"><p className="muted">Cargando panel…</p></div>

  const { stats, recientes, seguimientos } = data

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <h1>Panel</h1>
          <p className="muted">Resumen de tu pipeline y seguimientos pendientes.</p>
        </div>
        <Link className="btn btn-accent" to="/cotizaciones/nueva">Nueva cotización</Link>
      </header>

      <section className="stats">
        <article className="stat">
          <span>Pipeline enviado</span>
          <strong>{money(stats.pipeline)}</strong>
          <small>{stats.enviadas} cotizaciones activas</small>
        </article>
        <article className="stat">
          <span>Ganado este mes</span>
          <strong>{money(stats.ganadoMes)}</strong>
          <small>{stats.ganadas} ganadas en total</small>
        </article>
        <article className="stat">
          <span>Conversión</span>
          <strong>{Number(stats.conversion).toFixed(1)}%</strong>
          <small>{stats.ganadas} ganadas · {stats.perdidas} perdidas</small>
        </article>
        <article className="stat">
          <span>Borradores</span>
          <strong>{stats.borradores}</strong>
          <small>Listos para enviar</small>
        </article>
      </section>

      <section className="panel">
        <div className="panel-head">
          <h2>Seguimientos de hoy</h2>
          <Link to="/cotizaciones" className="link">Ver todas</Link>
        </div>

        {seguimientos.length === 0 ? (
          <p className="muted">No hay seguimientos pendientes. Vas al día.</p>
        ) : (
          <ul className="followups">
            {seguimientos.map((cot) => (
              <li key={cot.id}>
                <div>
                  <strong>{cot.clienteNombre}</strong>
                  <span className="muted"> · {cot.destino} · {cot.folio}</span>
                </div>
                <div className="followup-right">
                  <span className="badge warn">{fecha(cot.proximoSeguimiento)}</span>
                  <Link className="btn btn-ghost btn-small" to={`/cotizaciones/${cot.id}`}>Abrir</Link>
                </div>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="panel">
        <div className="panel-head">
          <h2>Cotizaciones recientes</h2>
          <Link to="/cotizaciones" className="link">Ver todas</Link>
        </div>

        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Folio</th>
                <th>Cliente</th>
                <th>Destino</th>
                <th>Total</th>
                <th>Estado</th>
              </tr>
            </thead>
            <tbody>
              {recientes.map((cot) => (
                <tr key={cot.id}>
                  <td><Link className="link" to={`/cotizaciones/${cot.id}`}>{cot.folio}</Link></td>
                  <td>{cot.clienteNombre}</td>
                  <td>{cot.destino}</td>
                  <td>{money(cot.total)}</td>
                  <td>
                    <span className={`badge ${estadoClase(cot)}`}>
                      {estadoLabel(cot.estado)}{cot.vencida ? ' · vencida' : ''}
                    </span>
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
