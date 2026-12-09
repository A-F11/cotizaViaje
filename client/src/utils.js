const pad = (value) => String(value).padStart(2, '0')

export const money = (value) =>
  new Intl.NumberFormat('es-MX', {
    style: 'currency',
    currency: 'MXN',
    minimumFractionDigits: 2
  }).format(Number(value ?? 0))

export const fecha = (value) => {
  if (!value) return '—'
  const iso = String(value).length > 10 ? String(value).slice(0, 10) : String(value)
  const date = new Date(`${iso}T00:00:00`)
  return date.toLocaleDateString('es-MX', { day: '2-digit', month: 'short', year: 'numeric' })
}

export const hoyISO = () => {
  const now = new Date()
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`
}

export const sumarDias = (dias) => {
  const date = new Date()
  date.setDate(date.getDate() + dias)
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

export const noches = (inicio, fin) => {
  if (!inicio || !fin) return 0
  const a = new Date(`${inicio}T00:00:00`)
  const b = new Date(`${fin}T00:00:00`)
  return Math.max(0, Math.round((b - a) / 86400000))
}

export const entornoLabel = (apiBase) =>
  String(apiBase ?? '').includes('test') ? 'pruebas' : 'producción'

export const estadoLabel = (estado) =>
  ({ BORRADOR: 'Borrador', ENVIADA: 'Enviada', GANADA: 'Ganada', PERDIDA: 'Perdida' }[estado] || estado)

export const estadoClase = (cotizacion) => {
  if (!cotizacion) return 'neutral'
  if (cotizacion.vencida) return 'warn'
  return ({ BORRADOR: 'neutral', ENVIADA: 'info', GANADA: 'ok', PERDIDA: 'danger' }[cotizacion.estado] || 'neutral')
}

export const tipoLabel = (tipo) =>
  ({ HOTEL: 'Hotel', TOUR: 'Tour', TRASLADO: 'Traslado', VUELO: 'Vuelo' }[tipo] || tipo)

export const unidadLabel = (unidad) =>
  ({ PERSONA: 'Por persona', NOCHE: 'Por noche', GRUPO: 'Por grupo' }[unidad] || unidad)
