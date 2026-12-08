import { estadoClase, estadoLabel, fecha, money, noches } from '../utils'

export default function QuoteDocument({ cotizacion }) {
  if (!cotizacion) return null

  const totalNoches = noches(cotizacion.fechaInicio, cotizacion.fechaFin)
  const pax = (cotizacion.adultos || 0) + (cotizacion.menores || 0)

  return (
    <div className="doc">
      <header className="doc-head">
        <div>
          <div className="doc-brand">CotizaViaje</div>
          <p className="doc-sub">Asesoría de viajes a la medida</p>
        </div>
        <div className="doc-meta">
          <span className={`badge ${estadoClase(cotizacion)}`}>
            {estadoLabel(cotizacion.estado)}{cotizacion.vencida ? ' · vencida' : ''}
          </span>
          <p><strong>Folio</strong> {cotizacion.folio}</p>
          <p><strong>Emitida</strong> {fecha(cotizacion.creadoEn)}</p>
        </div>
      </header>

      <section className="doc-grid">
        <div>
          <h4>Cliente</h4>
          <p>{cotizacion.clienteNombre}</p>
          {cotizacion.clienteEmpresa ? <p className="muted">{cotizacion.clienteEmpresa}</p> : null}
        </div>
        <div>
          <h4>Destino</h4>
          <p>{cotizacion.destino}</p>
        </div>
        <div>
          <h4>Fechas</h4>
          <p>{fecha(cotizacion.fechaInicio)} → {fecha(cotizacion.fechaFin)}</p>
          <p className="muted">{totalNoches} {totalNoches === 1 ? 'noche' : 'noches'}</p>
        </div>
        <div>
          <h4>Viajeros</h4>
          <p>{cotizacion.adultos} {cotizacion.adultos === 1 ? 'adulto' : 'adultos'}</p>
          {cotizacion.menores > 0 ? <p className="muted">{cotizacion.menores} {cotizacion.menores === 1 ? 'menor' : 'menores'}</p> : null}
        </div>
      </section>

      <table className="doc-table">
        <thead>
          <tr>
            <th>Descripción</th>
            <th className="right">Cantidad</th>
            <th className="right">Costo unitario</th>
            <th className="right">Importe</th>
          </tr>
        </thead>
        <tbody>
          {cotizacion.items.length === 0 ? (
            <tr>
              <td colSpan="4" className="muted">Sin servicios agregados.</td>
            </tr>
          ) : cotizacion.items.map((item) => (
            <tr key={item.id}>
              <td>{item.descripcion}</td>
              <td className="right">{item.cantidad}</td>
              <td className="right">{money(item.costoUnitario)}</td>
              <td className="right">{money(item.total)}</td>
            </tr>
          ))}
        </tbody>
      </table>

      <div className="doc-bottom">
        <div className="doc-notes">
          {cotizacion.notas ? (
            <>
              <h4>Notas</h4>
              <p>{cotizacion.notas}</p>
            </>
          ) : null}
          <h4>Condiciones</h4>
          <p>Precios en pesos mexicanos (MXN). Cotización válida hasta {fecha(cotizacion.fechaValidez)}.</p>
        </div>

        <div className="doc-totals">
          <div><span>Subtotal</span><strong>{money(cotizacion.subtotal)}</strong></div>
          <div><span>Margen ({cotizacion.margenPct}%)</span><strong>{money(cotizacion.margen)}</strong></div>
          <div><span>IVA ({cotizacion.ivaPct}%)</span><strong>{money(cotizacion.iva)}</strong></div>
          <div className="doc-total"><span>Total</span><strong>{money(cotizacion.total)}</strong></div>
          <div><span>Por persona ({pax || 1})</span><strong>{money(cotizacion.precioPersona)}</strong></div>
        </div>
      </div>

      <footer className="doc-footer">
        Gracias por confiar en CotizaViaje · Documento generado automáticamente
      </footer>
    </div>
  )
}
