export function formatEnergy(value: number | undefined | null): string {
  if (value === undefined || value === null || !Number.isFinite(value)) {
    return '0%'
  }
  return `${Math.round(value)}%`
}

export function roundEnergy(value: number | undefined | null): number {
  if (value === undefined || value === null || !Number.isFinite(value)) {
    return 0
  }
  return Math.round(value * 10) / 10
}

export function formatSignedEffect(value: number | undefined | null): string {
  if (value === undefined || value === null || !Number.isFinite(value)) {
    return '0.0'
  }
  const rounded = Math.round(value * 10) / 10
  return rounded > 0 ? `+${rounded.toFixed(1)}` : rounded.toFixed(1)
}

export function formatDateTime(iso: string | null | undefined): string {
  if (!iso) return '—'
  const date = new Date(iso)
  if (Number.isNaN(date.getTime())) return iso
  return new Intl.DateTimeFormat('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: 'numeric',
    minute: '2-digit',
  }).format(date)
}

export function formatShortDate(iso: string | null | undefined): string {
  if (!iso) return '—'
  const date = new Date(iso)
  if (Number.isNaN(date.getTime())) return iso
  return new Intl.DateTimeFormat('en-US', {
    month: 'short',
    day: 'numeric',
  }).format(date)
}

export function capitalizeWords(value: string | null | undefined): string {
  if (!value) return ''
  return value
    .trim()
    .split(/\s+/)
    .map((word) => word.charAt(0).toUpperCase() + word.slice(1).toLowerCase())
    .join(' ')
}

export function computeOverallBattery(
  social: number,
  mental: number,
  emotional: number
): number {
  const avg = (social + mental + emotional) / 3
  return Math.max(0, Math.min(100, Math.round(avg)))
}
