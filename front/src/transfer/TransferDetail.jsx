import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import api from '../api/axiosInstance'
import { money } from '../utils/format'
import { requestKey, Consent, Expired, errorText, Listing, Page, terms, requiredItems, useData } from './TransferUI'

export default function TransferDetail({ user }) {
  const { id } = useParams()
  return <Purchase key={id} user={user} />
}

function Purchase({ user }) {
  const { id } = useParams()
  const navigate = useNavigate()
  const query = useData('/transfers/' + id)
  const row = query.data
  const [stale, setStale] = useState(false)
  const [busy, setBusy] = useState(false)
  const [key] = useState(() => requestKey())
  const [error, setError] = useState('')
  const [checks, agree] = useState([])
  const agreed = requiredItems.every(item => checks.includes(item))
  const mine = user && row?.sellerId === String(user.id)
  const designated = row?.matchingType === 'DESIGNATED'
  async function act(action) {
    if (busy || (action === "ACCEPT" && !agreed) || (['cancel','DECLINE'].includes(action) && !window.confirm(action === 'cancel' ? '등록한 양도를 철회하시겠습니까?' : '지정 양도를 거절하시겠습니까?'))) return
    setBusy(true)
    try {
      const consent = { agreed, agreedItems: checks, termsVersion: terms }
      if (action === 'cancel') {
        await api.post('/transfers/' + id + '/cancel')
        navigate('/transfer/history', {replace: true})
        return
      }
      const {data} = designated
        ? await api.post('/transfers/orders/' + row.transferOrderId + '/decision', {decision: action, ...consent})
        : await api.post('/transfers/orders', {listingId: id, idempotencyKey: key, ...consent})
      navigate('/transfer/orders/' + data.transferOrderId, {replace: true})
    } catch (e) {
      if (action === 'ACCEPT' && [404,409].includes(e.response?.status)) setStale(true)
      else setError(errorText(e))
      query.reload()
      setBusy(false)
    }
  }
  if (stale) return <Page title="양도 상세"><Expired /></Page>
  return <Page title="양도 상세" query={query}>
    {row && <><Listing row={row} mine={mine}>
      <Link className="secondary" to={'/performances/' + row.performanceId}>공연 상세 보기</Link></Listing>
      <section className="panel tx-form">
        <div className="tx-actions"><span>티켓 정가</span><b>{money(row.faceAmount)}</b></div>
        {!mine && <div className="tx-actions"><span>양도 금액</span><b>{money(row.askingPrice)}</b></div>}
        {mine ? <div className="tx-actions"><span>판매자 수령액 · 수수료 0원</span><b>{money(row.askingPrice)}</b></div> : <>
        <div className="tx-actions"><span>구매자 서비스 수수료 (부가세 포함)</span><b>{money(row.buyerFeeAmount)}</b></div>
        <div className="tx-actions tx-total"><b>총 결제금액</b><b>{money(row.totalAmount)}</b></div></> }
        {!mine && ['EXPIRED','CANCELLED'].includes(row.status) ? <Expired />
          : row.status !== 'OPEN' ? <Link className="secondary" to="/transfer/history">거래 내역 보기</Link>
          : mine ? <button disabled={busy} className="secondary" onClick={() => act('cancel')}>양도 철회</button>
          : !user ? <Link className="primary" to={'/login?next=/transfer/' + id}>로그인 후 구매</Link>
          : <>{row.totalAmount > 0 && <small>신청 후 10분 이내에 결제해 주세요. 양도 마감이 더 빠르면 그때 선점이 종료됩니다.</small>}<Consent checks={checks} onChange={agree} />
            <button className="primary" disabled={busy || !agreed} onClick={() => act('ACCEPT')}>
              {designated ? '지정 양도 수락' : '구매 신청'}{row.totalAmount === 0 && ' · 즉시 수령'}</button>
            {designated && <button className="secondary" disabled={busy} onClick={() => act('DECLINE')}>거절</button>}</>}
        {error && <p role="alert">{error}</p>}
      </section></>}
  </Page>
}
