import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import App from './App.jsx'
import { API } from './api'
import OfflineBanner from './components/OfflineBanner.jsx'
import './styles.css'

const BASE = import.meta.env.BASE_URL

if ('serviceWorker' in navigator && import.meta.env.PROD) {
  window.addEventListener('load', () => {
    // Scope = ruta pública de la app (/cotiza-test/ o /cotiza/); el SW recibe la ruta de la API por query.
    const url = `${BASE}sw.js?api=${encodeURIComponent(API)}`
    navigator.serviceWorker.register(url, { scope: BASE }).catch(() => {})
  })
}

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <OfflineBanner />
    <BrowserRouter basename={BASE}>
      <App />
    </BrowserRouter>
  </StrictMode>
)
