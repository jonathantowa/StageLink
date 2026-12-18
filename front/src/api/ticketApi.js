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
