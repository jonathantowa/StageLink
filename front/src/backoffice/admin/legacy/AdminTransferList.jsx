import { Link } from 'react-router'
import { useState } from 'react'
import { money } from '../../../utils/format'
export default function AdminTransferList({
  listings,
  setListings,
  shows,
  members,
}) {
  const [q, set] = useState(''),
    [status, filter] = useState('')
  const rows = listings
    .map((l) => ({
      ...l,
      state: l.status === '판매중' && l.orderStatus === 'PENDING_PAYMENT'
        ? '결제대기'
        : l.status === '판매중' && l.orderStatus === 'PENDING_ACCEPTANCE'
          ? '수락대기'
          : l.status,
      title: shows.find((s) => s.id === l.showId)?.title,
      seller: members.find((m) => m.id === l.sellerId)?.name || '시연 판매자',
      buyer: members.find((m) => m.id === l.buyerId)?.name,
    }))
    .filter(
      (l) =>
        (!status || l.state === status) &&
        [l.title, l.seller, l.buyer, l.id].join(' ').includes(q),
    )
  return (
    <section className="panel">
      <h2>양도 거래 및 정산</h2>
      <div className="sl-fields">
        <input
          placeholder="공연명, 거래번호, 회원명"
          aria-label="거래 검색"
          onChange={(e) => set(e.target.value)}
        />
        <select aria-label="거래 상태" onChange={(e) => filter(e.target.value)}>
          <option value="">전체 상태</option>
          {['판매중', '수락대기', '결제대기', '거래완료', '철회', '거절', '만료'].map((x) => (
            <option key={x}>{x}</option>
          ))}
        </select>
      </div>
      <p>{rows.length}건</p>
      {rows.map((l) => (
        <details key={l.id}>
          <summary>
            {l.title} · {l.state} · {money(l.price)}
          </summary>
          <p>
            {l.id} · {l.date} {l.time} · {l.seat}
          </p>
          <p>
            {l.designatedEmail ? '지정' : '공개'} · 판매자 {l.seller} · 구매자{' '}
            {l.buyer || '미정'}
          </p>
          {l.transferOrderId && <Link className="secondary" to={'/transfer/orders/' + l.transferOrderId}>주문 상세</Link>}
          {l.status === '거래완료' && (
            <>
              <p>
                결제 {money(l.total)} · 판매자 수수료 {money(l.sellerFee || 0)}{' '}
                · 정산 {money(l.price - (l.sellerFee || 0))}
              </p>
              {l.settled ? (
                '정산 완료'
              ) : !setListings ? (
                '정산 대기'
              ) : (
                <button
                  className="secondary"
                  onClick={() =>
                    setListings(
                      listings.map((x) =>
                        x.id === l.id ? { ...x, settled: true } : x,
                      ),
                    )
                  }
                >
                  모의 정산 처리
                </button>
              )}
            </>
          )}
        </details>
      ))}
    </section>
  )
}
