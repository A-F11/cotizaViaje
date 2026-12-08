import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../api'
import QuoteDocument from '../components/QuoteDocument'

export default function CotizacionPrint() {
  const { id } = useParams()
  const [cotizacion, setCotizacion] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get(`/cotizaciones/${id}`)
      .then((response) => setCotizacion(response.data))
      .catch((err) => setError(err.message))
  }, [id])

  if (error) return <div className="print-page"><p className="alert">{error}</p></div>
  if (!cotizacion) return <div className="print-page"><p className="muted">Cargando documento…</p></div>

  return (
    <div className="print-page">
      <div className="print-actions">
        <Link className="btn btn-ghost" to="/cotizaciones">Volver</Link>
        <button className="btn btn-accent" onClick={() => window.print()}>Imprimir / Guardar PDF</button>
      </div>

      <QuoteDocument cotizacion={cotizacion} />
    </div>
  )
}
