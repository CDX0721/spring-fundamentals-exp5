export function formatMoney(value?: number | null): string {
  if (value === undefined || value === null) return '—'
  return new Intl.NumberFormat('zh-CN', {
    style: 'currency',
    currency: 'CNY',
    minimumFractionDigits: 2,
  }).format(value / 100)
}

export function formatDate(value?: string): string {
  if (!value) return '—'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return new Intl.DateTimeFormat('zh-CN', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(date)
}

export function catalogTone(id: number): { background: string; accent: string } {
  const tones = [
    { background: '#d9f36a', accent: '#10231d' },
    { background: '#ffb39d', accent: '#7b1f0a' },
    { background: '#b8c7ff', accent: '#17348f' },
    { background: '#f7d36b', accent: '#633f00' },
    { background: '#bce8dc', accent: '#0d5648' },
  ]
  return tones[Math.abs(id) % tones.length]!
}