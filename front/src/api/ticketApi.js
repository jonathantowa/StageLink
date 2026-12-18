import api from './axiosInstance'

export async function selectTickets(signal) {
  const { data } = await api.get('/tickets', { signal })
  if (!Array.isArray(data)) throw new Error('티켓 목록 응답 오류')
  return data
}

export async function selectTicket(id, signal) {
  const { data } = await api.get('/tickets/' + id, { signal })
  if (data?.ticketId !== id) throw new Error('티켓 상세 응답 오류')
  return data
}

// 서버의 고정 시간 구간을 사용한다. LocalDateTime 응답은 UTC다.
export async function selectAccessCode(id, signal) {
  const { data } = await api.get('/tickets/' + id + '/access-code', { signal, timeout: 10000 })
  const utc = value => Date.parse(value + 'Z')
  const remaining = utc(data?.qrExpiresAt) - utc(data?.serverTime)
  if (data?.ticketId !== id || data.status !== 'ACTIVE' ||
      typeof data.qrToken !== 'string' || !data.qrToken.trim() ||
      !(utc(data.qrValidFrom) <= utc(data.serverTime) && remaining > 0 &&
        remaining <= data.qrRefreshIntervalSeconds * 1000)) {
    throw new Error('입장 QR 응답 오류')
  }
  return { token: data.qrToken, remaining }
}
