// Service worker de CotizaViaje. Se registra con scope = BASE_URL (/cotiza-test/ o /cotiza/) y recibe la ruta
// de la API en la query (?api=/cotiza-test-api). El dominio es compartido con otras apps y ambientes, así que
// los nombres de caché llevan el scope y solo se borran las cachés propias.
const VERSION = 'v3'
const SCOPE = self.registration.scope // p. ej. https://dominio/cotiza-test/
const PREFIJO = `cotiza::${SCOPE}::`
const CACHE_APP = `${PREFIJO}app-${VERSION}`
const CACHE_API = `${PREFIJO}api-${VERSION}`

const apiParam = new URL(self.location.href).searchParams.get('api') || new URL('api', SCOPE).pathname
const API = new URL(apiParam.replace(/\/+$/, '') + '/', self.location.origin).href
const INDEX = new URL('index.html', SCOPE).href
const RECURSOS = ['./', 'index.html', 'manifest.webmanifest', 'icon-192.png', 'icon-512.png']
  .map((ruta) => new URL(ruta, SCOPE).href)

const sinConexion = (message) => new Response(
  JSON.stringify({ message, data: null, error: true }),
  { status: 503, headers: { 'Content-Type': 'application/json;charset=UTF-8' } }
)

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_APP)
      .then((cache) => cache.addAll(RECURSOS))
      .then(() => self.skipWaiting())
  )
})

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys()
      .then((claves) => Promise.all(claves
        .filter((clave) => clave.startsWith(PREFIJO) && clave !== CACHE_APP && clave !== CACHE_API)
        .map((clave) => caches.delete(clave))))
      .then(() => self.clients.claim())
  )
})

self.addEventListener('fetch', (event) => {
  const { request } = event
  const url = request.url
  const esApi = url.startsWith(API)

  // Solo gestiona la API de este ambiente y los recursos bajo su scope.
  if (!esApi && !url.startsWith(SCOPE)) return

  if (request.method !== 'GET') {
    if (!esApi) return
    event.respondWith(
      fetch(request)
        .then((response) => {
          // Al cerrar sesión se descartan los datos guardados del usuario.
          if (response.ok && url.startsWith(`${API}auth/logout`)) caches.delete(CACHE_API)
          return response
        })
        .catch(() => sinConexion('Sin conexión: esta acción necesita internet. Inténtalo de nuevo cuando vuelva la red.'))
    )
    return
  }

  if (esApi) {
    // API: primero red; sin red, la última respuesta guardada.
    event.respondWith(
      fetch(request)
        .then((response) => {
          if (response.ok) {
            const copia = response.clone()
            caches.open(CACHE_API).then((cache) => cache.put(request, copia))
          }
          return response
        })
        .catch(() => caches.open(CACHE_API)
          .then((cache) => cache.match(request))
          .then((cached) => cached || sinConexion('Sin conexión y sin datos guardados para esta vista.')))
    )
    return
  }

  // App: primero red; sin red, caché y como último recurso el index (rutas del router).
  event.respondWith(
    fetch(request)
      .then((response) => {
        if (response.ok) {
          const copia = response.clone()
          caches.open(CACHE_APP).then((cache) => cache.put(request, copia))
        }
        return response
      })
      .catch(() => caches.open(CACHE_APP)
        .then((cache) => cache.match(request).then((cached) => cached || (request.mode === 'navigate' ? cache.match(INDEX) : undefined)))
        .then((cached) => cached || Response.error()))
  )
})
