import { useState } from 'react'
import { Link } from 'react-router'
import { money } from '../utils/format'
import { isOpen, listingStatus } from '../api/transferApi'
import ConfirmDialog from '../common/ConfirmDialog'
export default function TransferHistory({
  user,
  listings,
  setListings,
  shows,
}) {
  const [tab, select] = useState('전체'),
    [pending, ask] = useState(null)
  const rows = listings
    .filter((l) => l.mine || l.buyerId === user.id || l.recipientId === user.id)
    .filter(
      (l) =>
        tab === '전체' ||
        (tab === '보낸 티켓'
          ? l.mine
          : tab === '받은 티켓'
            ? !l.mine
            : l.mine && l.status === '거래완료'),
    )
  function update() {
    setListings(
      listings.map((x) =>
        x.id === pending.id && isOpen(x) && !x.buyerId &&
        (x.mine || x.recipientId === user.id)
          ? {
              ...x,
              status: x.mine ? '철회' : '거절',
              orderStatus: x.mine
                ? (x.transferOrderId ? 'CANCELLED' : null)
                : 'DECLINED',
            }
          : x,
      ),
    )
    ask(null)
  }
  return (
    <div className="page">
      <h1>내 양도 내역</h1>
      <div className="bk-chips">
        {['전체', '보낸 티켓', '받은 티켓', '정산'].map((t) => (
          <button aria-pressed={tab === t} key={t} onClick={() => select(t)}>
            {t}
          </button>
        ))}
      </div>
      {!rows.length && <p className="panel">해당 내역이 없습니다.</p>}
      {rows.map((l) => (
        <div key={l.id} className="panel">
          <h2>{shows.find((s) => s.id === l.showId)?.title}</h2>
          <p>
            {l.mine ? '보낸 티켓' : '받은 티켓'} · {l.date} {l.time} · {l.seat}{' '}
            · {money(l.price)} · {listingStatus(l)}
          </p>
          {l.transferOrderId && (
            <p>양도 주문 번호 {l.transferOrderId} · 인수 총액 {money(l.total)}</p>
          )}
          {l.mine && l.status === '거래완료' && (
            <p>
              {l.settled ? '정산 완료' : '정산 대기'} ·{' '}
              {money(l.price - l.sellerFee)}
            </p>
          )}
          <div className="row-actions">
            {l.transferOrderId ? (
              <Link className="secondary" to={'/transfer/orders/' + l.transferOrderId}>
                주문 상세
              </Link>
            ) : (
              <Link className="secondary" to={'/transfer/' + l.id}>
                매물 상세
              </Link>
            )}
            {isOpen(l) && l.buyerId === user.id && (
              <Link className="primary" to={'/transfer/' + l.id + '/payment'}>
                결제 계속하기
              </Link>
            )}
            {isOpen(l) && !l.buyerId && (
              <>
                {!l.mine && (
                  <Link className="primary" to={'/transfer/' + l.id}>
                    수락하기
                  </Link>
                )}
                <button className="secondary" onClick={() => ask(l)}>
                  {l.mine ? '등록 철회' : '거절'}
                </button>
              </>
            )}
          </div>
        </div>
      ))}
      <Link className="primary" to="/transfer">
        양도 목록
      </Link>
      {pending && (
        <ConfirmDialog
          label={pending.mine ? '등록 철회' : '양도 거절'}
          onClose={() => ask(null)}
          onConfirm={update}
        >
          이 거래를 종료하시겠습니까?
        </ConfirmDialog>
      )}
    </div>
  )
}
