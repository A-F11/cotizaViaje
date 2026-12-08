import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { api } from '../api'
import QuoteDocument from '../components/QuoteDocument'

export default function Publica() {
  const { token } = useParams()
  const [cotizacion, setCotizacion] = useState(null)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [enviando, setEnviando] = useState(false)

  useEffect(() => {
    api.get(`/publico/${token}`)
      .then((response) => setCotizacion(response.data))
      .catch((err) => setError(err.message))
  }, [token])

  const responder = async (aceptada) => {
    setError('')
    setMensaje('')
    setEnviando(true)

    try {
      const response = await api.post(`/publico/${token}/respuesta`, { aceptada })
      setCotizacion(response.data)
      setMensaje(response.message)
    } catch (err) {
      setError(err.message)
    } finally {
      setEnviando(false)
    }
  }

  if (error && !cotizacion) {
    return (
      <div className="public-page">
        <div className="panel public-panel">
          <h1>Cotización no disponible</h1>
          <p className="muted">{error}</p>
        </div>
      </div>
    )
  }

  if (!cotizacion) {
    return <div className="public-page"><p className="muted">Cargando cotización…</p></div>
  }

  const puedeResponder = cotizacion.estado === 'ENVIADA' && !cotizacion.vencida

  return (
    <div className="public-page">
      <div className="public-toolbar no-print">
        <div className="doc-brand">CotizaViaje</div>
        <button className="btn btn-ghost" onClick={() => window.print()}>Imprimir / Guardar PDF</button>
      </div>

      <QuoteDocument cotizacion={cotizacion} />

      <div className="public-actions no-print">
        {mensaje ? <p className="ok">{mensaje}</p> : null}
        {error ? <p className="alert">{error}</p> : null}

        {puedeResponder ? (
          <>
            <p className="muted">¿Te parece bien esta propuesta?</p>
            <div className="public-buttons">
              <button className="btn btn-accent" disabled={enviando} onClick={() => responder(true)}>
                Aceptar cotización
              </button>
              <button className="btn btn-danger" disabled={enviando} onClick={() => responder(false)}>
                Rechazar
              </button>
            </div>
          </>
        ) : (
          <p className="muted">
            {cotizacion.vencida
              ? 'Esta cotización venció. Contacta a tu asesor para actualizarla.'
              : cotizacion.estado === 'GANADA'
                ? '¡Gracias! Esta cotización ya fue aceptada.'
                : cotizacion.estado === 'PERDIDA'
                  ? 'Esta cotización fue rechazada.'
                  : 'Esta cotización aún no está disponible.'}
          </p>
        )}
      </div>
    </div>
  )
}
