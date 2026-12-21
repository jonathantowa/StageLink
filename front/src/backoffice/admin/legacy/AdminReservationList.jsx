import { useState } from 'react'
import { money } from '../../../utils/format'
export default function AdminReservationList({ bookings, shows, members }) {
  const [q, set] = useState(''),
    [status, filter] = useState('')
  const rows = bookings
    .map((b) => ({
      ...b,
      title: shows.find((s) => s.id === b.showId)?.title,
      name: members.find((m) => m.id === b.memberId)?.name,
    }))
    .filter(
      (b) =>
        (!status || b.status === status) &&
        [b.id, b.title, b.name].join(' ').includes(q),
    )
  return (
    <section className="panel">
      <h2>예매·결제·환불</h2>
      <div className="sl-fields">
        <input
          aria-label="예매 검색"
          placeholder="예매번호, 공연명, 회원명"
          onChange={(e) => set(e.target.value)}
        />
        <select aria-label="예매 상태" onChange={(e) => filter(e.target.value)}>
          <option value="">전체 상태</option>
          <option>예약완료</option>
          <option>취소완료</option>
          <option>결제대기</option>
          <option>선점만료</option>
        </select>
      </div>
      <p>{rows.length}건</p>
      {rows.map((b) => (
        <details key={b.id}>
          <summary>
            {b.title} · {b.name} · {b.status} · {money(b.amount)}
          </summary>
          <p>
            {b.id} · {b.date} {b.time} · {b.seat}
          </p>
          <p>
            {b.method || (b.status === '결제대기' || b.status === '선점만료' ? '미결제' : '모의 결제')} · 할인 {b.discount || '없음'} · 환불{' '}
            {money(b.refund || 0)}
          </p>
          {b.reason && (
            <p>
              취소 사유 {b.reason} · 수수료 {money(b.amount - b.refund)}
            </p>
          )}
        </details>
      ))}
    </section>
  )
}
