// Small helpers that turn data into nice text for the screen.

/** 3500 -> "P 3,500"   3500.5 -> "P 3,500.50" */
export function peso(amount) {
  if (amount === null || amount === undefined) return '—'
  const n = Number(amount)
  let decimals = 2
  if (Number.isInteger(n)) decimals = 0 // whole pesos: no ".00"
  return 'P ' + n.toLocaleString('en-PH', { minimumFractionDigits: decimals, maximumFractionDigits: 2 })
}

/** "2026-11-20" -> a Date object */
function toDate(isoText) {
  const year = Number(isoText.slice(0, 4))
  const month = Number(isoText.slice(5, 7))
  const day = Number(isoText.slice(8, 10))
  return new Date(year, month - 1, day) // JS months start at 0 (January = 0)
}

/** "2026-11-20" -> "Nov 20, 2026" */
export function longDate(isoText) {
  if (!isoText) return '—'
  return toDate(isoText).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' })
}

/** "2026-11-20" -> "Nov 20" */
export function shortDate(isoText) {
  if (!isoText) return '—'
  return toDate(isoText).toLocaleDateString('en-US', { month: 'short', day: 'numeric' })
}

/** "2026-11" -> "November 2026" */
export function monthLabel(yearMonth) {
  if (!yearMonth) return '—'
  return toDate(yearMonth + '-01').toLocaleDateString('en-US', { month: 'long', year: 'numeric' })
}

/** 5 -> "05" */
function twoDigits(n) {
  if (n < 10) return '0' + n
  return String(n)
}

/** Today as "2026-11-16" */
export function todayText() {
  const d = new Date()
  return d.getFullYear() + '-' + twoDigits(d.getMonth() + 1) + '-' + twoDigits(d.getDate())
}

/** This month as "2026-11" */
export function thisMonth() {
  return todayText().slice(0, 7)
}

/** "Juan Dela Cruz" -> "JC" */
export function initials(name) {
  const words = name.trim().split(' ')
  const first = words[0][0]
  let last = ''
  if (words.length > 1) last = words[words.length - 1][0]
  return (first + last).toUpperCase()
}

// Turn the codes the backend uses into words for the screen. Example: METHOD_LABEL['GCASH'] -> 'GCash'
export const METHOD_LABEL = { GCASH: 'GCash', CASH: 'Cash', BANK: 'Bank transfer' }
export const PROPERTY_TYPE_LABEL = { COMMERCIAL: 'Commercial', APARTMENT: 'Apartment' }
export const UTILITY_LABEL = { WATER: 'Water', ELECTRIC: 'Electricity' }
