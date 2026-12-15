export function fields(form) {
  return Object.fromEntries(
    [...new FormData(form)].map(([k, v]) => [
      k,
      k.startsWith('password') ? v : v.trim(),
    ]),
  )
}
export const validPhone = (v) => /^\d{9,11}$/.test(v.replaceAll('-', ''))
export function today() {
  return new Intl.DateTimeFormat('sv-SE', { timeZone: 'Asia/Seoul' }).format(
    new Date(),
  )
}
export const timestamp = (v) => Date.parse(v + ':00+09:00')
export function inPeriod(start, end) {
  return (
    (!start || timestamp(start) <= Date.now()) &&
    (!end || Date.now() < timestamp(end))
  )
}
