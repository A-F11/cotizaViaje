const CACHE = 'cotizaviaje-v3'
const RECURSOS = ['/', '/index.html', '/manifest.webmanifest', '/icon-192.png', '/icon-512.png']

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE)
      .then((cache) => cache.addAll(RECURSOS))
      .then(() => self.skipWaiting())
  )
})

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys()
      .then((claves) => Promise.all(claves.filter((clave) => clave !== CACHE).map((clave) => caches.delete(clave))))
      .then(() => self.clients.claim())
  )
})

self.addEventListener('fetch', (event) => {
  const esApi = new URL(event.request.url).pathname.includes('/api/')

  if (event.request.method !== 'GET') {
    if (!esApi) return
    event.respondWith(
      fetch(event.request).catch(() => new Response(
        JSON.stringify({ message: 'Sin conexión', data: null, error: true }),
        { status: 503, headers: { 'Content-Type': 'application/json;charset=UTF-8' } }
      ))
    )
    return
  }

  if (esApi) return

  event.respondWith(
    fetch(event.request)
      .then((response) => {
        if (response.ok) {
          const copia = response.clone()
          caches.open(CACHE).then((cache) => cache.put(event.request, copia))
        }
        return response
      })
      .catch(() => caches.match(event.request).then((cached) => cached || caches.match('/index.html')))
  )
})
