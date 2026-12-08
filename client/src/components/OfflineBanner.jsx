import { useEffect, useState } from 'react'

export default function OfflineBanner() {
  const [offline, setOffline] = useState(typeof navigator !== 'undefined' && !navigator.onLine)

  useEffect(() => {
    const conectado = () => setOffline(false)
    const desconectado = () => setOffline(true)

    window.addEventListener('online', conectado)
    window.addEventListener('offline', desconectado)

    return () => {
      window.removeEventListener('online', conectado)
      window.removeEventListener('offline', desconectado)
    }
  }, [])

  if (!offline) return null

  return (
    <div className="offline-banner" role="status">
      Sin conexión: estás viendo la última información guardada en este dispositivo.
    </div>
  )
}
