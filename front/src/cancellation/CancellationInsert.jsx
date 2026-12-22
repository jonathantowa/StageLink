import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import api from '../api/axiosInstance'
import { useMessage } from '../common/ConfirmDialog'
import { requestKey, useData } from '../transfer/TransferUI'
import { money } from '../utils/format'
import { seatName } from '../ticket/TicketList'

export default function CancellationInsert() {
  const { id } = useParams()
  return <Selection key={id} id={id} />
}

function Selection({ id }) {
  const tickets = useData('/tickets')
  const path = '/reservations/' + id + '/cancellations'
  const back = '/?view=reservations&reservation=' + id
  const rows = tickets.data?.filter(t => t.reservationId === id && !t.transferred && t.status === 'ACTIVE')
  const [selected, select] = useState([])
  const [quote, setQuote] = useState(null)
  const [busy, lock] = useState(false)
  const [error, setError] = useState('')
  const confirm = useMessage()
  const navigate = useNavigate()

  function change(ids) {
    select(ids)
    setQuote(null)
    setError('')
  }

  async function submit() {
    if (busy || !selected.length) return
    if (quote && !await confirm('환불 처리된 티켓은 사용할 수 없으며 예매를 복구할 수 없습니다.',
        '선택한 티켓 취소 및 환불', selected.length + '매의 예매를 취소하고 ' + money(quote.amount) + '을 환불받으시겠어요?')) return
    lock(true)
    setError('')
    try {
      if (!quote) {
        const { data } = await api.post(path + '/preview', selected)
        setQuote({ rows: data, amount: data.reduce((sum, q) => sum + q.refundAmount, 0), key: requestKey() })
      } else {
        const { data } = await api.post(path, {
          reservationItemIds: selected, reasonCode: 'USER_REQUEST',
          expectedRefundAmount: quote.amount, idempotencyKey: quote.key
        })
        navigate('/cancellations/' + data.cancellationId, { replace: true })
      }
    } catch (e) {
      if (e.response?.status === 409) setQuote(null)
      setError(quote && (!e.response || e.response.status >= 500)
        ? '처리 결과를 확인하지 못했습니다. 취소 내역을 확인하거나 같은 요청을 다시 보내 주세요.'
        : '취소 가능 시간, 티켓 상태 또는 환불 금액을 확인해 주세요.')
    } finally { lock(false) }
  }

  return <main className="page sl-account">
    <h1>예매 취소</h1>
    <section className="panel">
      <h2>{rows?.[0]?.performanceTitle || '취소할 티켓 선택'}</h2>
      <p>직접 예매하고 보유 중인 티켓만 표시됩니다. 환불은 모의 처리됩니다.</p>
      {tickets.error ? <p role="alert">{tickets.error}</p> : !rows ? <p>티켓을 조회하고 있습니다.</p> :
        !rows.length ? <p>이 예매에서 취소할 수 있는 티켓이 없습니다.</p> : <>
          {rows.length > 1 && <label className="sl-choice"><input type="checkbox" disabled={busy}
            checked={selected.length === rows.length} onChange={e => change(e.target.checked ? rows.map(t => t.reservationItemId) : [])} />전체 선택</label>}
          {rows.map(t => {
            const key = t.reservationItemId
            const q = quote?.rows.find(q => q.reservationItemId === key)
            return <label key={key} className="sl-choice">
              <input type="checkbox" checked={selected.includes(key)} disabled={busy}
                onChange={e => change(e.target.checked ? [...selected,key] : selected.filter(n => n !== key))}/>
              <span>{t.gradeName} · {seatName(t.seatLabel)}<small>티켓 {t.ticketNo}</small></span>
              {q && <span>환불 {money(q.refundAmount)}<small>취소 수수료 {money(q.fee)}</small></span>}
            </label>
          })}
          {quote && <div className="sl-amount" role="status">예상 환불액 <b>{money(quote.amount)}</b></div>}
          {error && <p role="alert">{error} <Link to="/cancellations">취소 내역 확인</Link></p>}
          <button className="primary" disabled={busy || !selected.length} onClick={submit}>
            {busy ? '확인 중' : quote ? '선택한 티켓 취소' : '예상 환불액 확인'}</button>
        </>}
    </section>
    <Link className="secondary" to={back}>예매 상세로 돌아가기</Link>
  </main>
}
