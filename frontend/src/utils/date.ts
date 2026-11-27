// "2026-11-01" → 내 컴퓨터 시간 기준 그날 0시
export function parseDate(value: string) {
  const [y, m, d] = value.split('-').map(Number)
  return new Date(y, m - 1, d)   // 월은 0부터 시작 (1월 = 0)
}

// "2026-11-01" → "2026.11.01"
export function formatDate(value: string) {
  return value.replaceAll('-', '.')
}

// 오늘부터 그날까지 남은 일수 (지났으면 음수)
export function daysUntil(value: string) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return Math.round((parseDate(value).getTime() - today.getTime()) / 86_400_000)
}

// 34 → "D-34", 0 → "D-Day", -3 → "3일 지남"
export function dDayLabel(days: number) {
  if (days > 0) return `D-${days}`
  if (days === 0) return 'D-Day'
  return `${-days}일 지남`
}