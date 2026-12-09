// URL de la API. En la EC2 la fija el build (VITE_API_URL, p. ej. /cotiza-test-api); edge-proxy la reescribe a /api.
// En desarrollo queda en <BASE_URL>api y Vite la redirige al backend local.
export const API = (import.meta.env.VITE_API_URL || `${import.meta.env.BASE_URL}api`).replace(/\/+$/, '')

async function request(path, { method = 'GET', body } = {}) {
  const options = { method, credentials: 'include' }

  if (body !== undefined) {
    options.headers = { 'Content-Type': 'application/json' }
    options.body = JSON.stringify(body)
  }

  const response = await fetch(API + path, options)
  const data = await response.json().catch(() => ({}))

  if (!response.ok) {
    const error = new Error(data.message || `Error ${response.status}`)
    error.status = response.status
    throw error
  }

  return data
}

export const api = {
  get: (path) => request(path),
  post: (path, body) => request(path, { method: 'POST', body }),
  put: (path, body) => request(path, { method: 'PUT', body }),
  patch: (path) => request(path, { method: 'PATCH' }),
  del: (path) => request(path, { method: 'DELETE' }),
  login: (username, password) => request('/auth/login', { method: 'POST', body: { username, password } }),
  logout: () => request('/auth/logout', { method: 'POST' })
}
