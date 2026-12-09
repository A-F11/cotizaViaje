import { describe, expect, it } from 'vitest'
import {
  entornoLabel,
  money,
  fecha,
  hoyISO,
  sumarDias,
  noches,
  estadoLabel,
  estadoClase,
  tipoLabel,
  unidadLabel
} from './utils'

describe('utilidades de cotizacion', () => {
  it('identifica el ambiente segun la ruta de la API', () => {
    expect(entornoLabel('/cotiza-test-api')).toBe('pruebas')
    expect(entornoLabel('/cotiza-api')).toBe('producción')
  })

  it('formatea montos en pesos mexicanos', () => {
    expect(money(1234.5)).toContain('1,234.50')
    expect(money(null)).toContain('0.00')
  })

  it('muestra fecha legible o guion cuando no hay fecha', () => {
    expect(fecha('2026-01-15')).toContain('2026')
    expect(fecha(null)).toBe('—')
  })

  it('calcula noches entre dos fechas', () => {
    expect(noches('2026-01-01', '2026-01-05')).toBe(4)
    expect(noches('2026-01-05', '2026-01-01')).toBe(0)
    expect(noches(null, '2026-01-01')).toBe(0)
  })

  it('genera fechas ISO con ceros a la izquierda', () => {
    expect(hoyISO()).toMatch(/^\d{4}-\d{2}-\d{2}$/)
    expect(sumarDias(1)).toMatch(/^\d{4}-\d{2}-\d{2}$/)
  })

  it('traduce estados, tipos y unidades', () => {
    expect(estadoLabel('GANADA')).toBe('Ganada')
    expect(tipoLabel('HOTEL')).toBe('Hotel')
    expect(unidadLabel('NOCHE')).toBe('Por noche')
  })

  it('clasifica el estado visual de una cotizacion', () => {
    expect(estadoClase({ estado: 'GANADA' })).toBe('ok')
    expect(estadoClase({ estado: 'ENVIADA', vencida: true })).toBe('warn')
    expect(estadoClase(null)).toBe('neutral')
  })
})
