import { useEffect, useRef, useState } from 'react'
import { Poster } from '../common/PerformanceCard'
import ConfirmDialog from '../common/ConfirmDialog'
import { useNavigate, useSearchParams } from 'react-router'
import api from '../api/axiosInstance'
import { money } from '../utils/format'
import { formatPerformanceTime } from '../api/performanceApi'
import { Page, Consent, terms, requiredItems, useData, errorText } from './TransferUI'

function deadline(value) {
  return new Date(Date.parse(value) + 9 * 3600000).toISOString().slice(0, 16)
}

function ListingForm({ ticketId, preview, direct, ticket }) {
  const navigate = useNavigate()
  const policy = preview.transferPolicy
  const [mode, setMode] = useState(direct ? 'DESIGNATED' : 'PUBLIC')
  const designated = mode === 'DESIGNATED'
  const [recipient, setRecipient] = useState('')
  const [publicPrice, setPrice] = useState(policy?.allowPaid === 'Y' ? preview.priceCapAmount : 0)
  const price = designated ? preview.acquisitionAmount : publicPrice
  const [until, setUntil] = useState(() => preview.transferable ? deadline(preview.recommendedExpiresAt || preview.latestExpiresAt) : '')
  const [checks, agree] = useState([])
  const agreed = requiredItems.every(item => checks.includes(item))
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  if (direct && policy?.allowDesignated !== 'Y') return <p role="alert">지정 양도가 허용되지 않는 티켓입니다.</p>
  if (!preview.transferable) return <p className="panel" role="alert">{preview.unavailableReason || '현재 양도할 수 없는 티켓입니다.'}</p>
  async function submit(e) {
    e.preventDefault()
    if (busy || !agreed) return
    setBusy(true)
    try {
      await api.post('/transfers', { ticketId, matchingType: mode, designatedLoginId: mode === 'DESIGNATED' ? recipient.trim() : null,
        askingPrice: Number(price), expiresAt: new Date(until + ':00+09:00').toISOString(), agreed, agreedItems: checks, termsVersion: terms })
      navigate('/transfer/history', {replace: true})
    } catch (e) { setError(errorText(e)); setBusy(false) }
  }
  return <form className="panel tx-form" onSubmit={submit}>
    <div><h2>{ticket.performanceTitle}</h2><p>{ticket.gradeName} · {ticket.seatLabel}</p></div>
    {!direct && <div className="tx-modes" role="group" aria-label="양도 방식">
      {['PUBLIC','DESIGNATED'].map(key => key === 'DESIGNATED' && policy.allowDesignated !== 'Y' ? null :
        <button key={key} type="button" aria-pressed={mode === key}
          onClick={() => { setMode(key); agree([]) }}>{key === 'PUBLIC' ? '일반 양도' : '지정 양도'}</button>)}
    </div>}
    {mode === 'DESIGNATED' && <label>받는 회원 아이디<input value={recipient} required onChange={e => {setRecipient(e.target.value); agree([])}} /></label>}
    <label>{designated ? "지정 양도 금액 · 실구매가 (원)" : "양도 금액 (원)"}<input readOnly={designated} type="number" inputMode="numeric" min={policy.allowFree === 'Y' ? 0 : 1}
      max={policy.allowPaid === 'Y' ? preview.priceCapAmount : 0} value={price} required
      onChange={e => {setPrice(e.target.value); agree([])}} /></label>
    {designated ? <p>지정 양도는 구매 수수료를 제외한 실구매가로만 가능합니다.</p> : <p>상한 {money(preview.priceCapAmount)} · 판매자 수수료 0원{policy.allowFree === 'Y' && ' · 0원 입력 시 무료 양도'}</p>}
    <label>양도 마감 (한국 시간)<input type="datetime-local" value={until} max={deadline(preview.latestExpiresAt)}
      required onChange={e => {setUntil(e.target.value); agree([])}} /></label>
    <small>최종 마감 {formatPerformanceTime(preview.latestExpiresAt)} · 마감 후 자동 환불되지 않습니다.</small>
    {preview.cancellable && <div className="tx-terms">
      <b>지금 취소하면 {money(preview.currentRefundAmount)} 환불</b>
      <p>취소 수수료 {money(preview.currentCancelFeeAmount)} · 취소 마감 {formatPerformanceTime(preview.cancelClosesAt)}</p>
      {preview.nextFeeStartsAt && <p>{formatPerformanceTime(preview.nextFeeStartsAt)}부터 예상 환불액 {money(preview.nextRefundAmount)}</p>}
      {price !== '' && <strong>{Number(price) === preview.currentRefundAmount
        ? '양도 수령액과 현재 환불액이 같습니다.'
        : <>양도 완료 시 현재 환불액보다 {money(Math.abs(Number(price) - preview.currentRefundAmount))}
          {Number(price) > preview.currentRefundAmount ? ' 더 받습니다.' : ' 덜 받습니다.'}</>}</strong>}
    </div>}
    <div className="tx-actions"><b>판매자 수령액 {money(Number(price))}</b><span>구매자 총액 {money(Number(price) + Math.floor(Number(price) / 10))}</span></div>
    <Consent seller checks={checks} onChange={agree} />
    {error && <p role="alert">{error}</p>}
    <button disabled={!agreed || busy} className="primary">{busy ? '등록 중…' : '양도 등록하기'}</button>
  </form>
}

export default function TransferInsert() {
  const navigate = useNavigate()
  const [params, setParams] = useSearchParams()
  const id = params.get('ticket')
  const direct = params.get('mode') === 'designated'
  const form = useRef(null)
  function moveToForm() {
    form.current?.scrollIntoView({behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'instant' : 'smooth', block:'start'})
  }
  const account = useData('/settlements/account')
  const tickets = useData(account.data?.verified ? '/tickets' : null)
  const rows = tickets.data?.filter(t => t.status === 'ACTIVE')
  const selected = rows?.find(t => t.ticketId === id)
  const preview = useData(selected ? '/transfers/preview/' + id : null)
  useEffect(() => {
    if (preview.data || preview.error) moveToForm()
  }, [preview.data, preview.error, direct])
  return <Page title={direct ? '지정 양도 등록' : '티켓 양도 등록'} query={account}>
    {!account.data?.verified ? (
      <ConfirmDialog onClose={() => navigate('/transfer', {replace:true})}
        onConfirm={() => navigate('/settlements/account?from=listing' + (direct ? '&mode=designated' : '') + (id ? '&ticket=' + encodeURIComponent(id) : ''), {replace:true})}>
        판매 등록을 하려면 먼저 본인 명의의 정산 계좌를 등록해 주세요. 확인을 누르면 계좌 등록 화면으로 이동합니다.
      </ConfirmDialog>
    ) : tickets.error ? <p role="alert">{tickets.error}</p>
      : !rows ? <p role="status">보유 티켓을 확인하고 있습니다.</p>
      : !rows.length ? <p className="panel">현재 양도할 수 있는 보유 티켓이 없습니다.</p>
      : <>
        <h2>보유 티켓 {rows.length}매</h2>
        <p>판매할 티켓을 선택해 주세요.</p>
        <div className="tx-tickets">{rows.map(t =>
          <button type="button" key={t.ticketId} className="panel tx-choice" aria-pressed={id === t.ticketId}
            onClick={() => id === t.ticketId ? moveToForm() : setParams({...Object.fromEntries(params),ticket:t.ticketId}, {replace:true})}>
            <div className="tx-poster"><Poster show={{poster:t.posterUrl, title:t.performanceTitle,
              artwork:'STAGE', colors:['#354a74','#161d39']}} /></div>
            <div><strong>{t.performanceTitle}</strong>
              <span>{formatPerformanceTime(t.startsAt.replace(/Z?$/, 'Z'))} · {t.venueName}</span>
              <b>{t.gradeName} · {t.seatLabel}</b>
              <span>{id === t.ticketId ? '✓ 선택 완료' : '티켓 선택 ›'}</span></div>
          </button>)}</div>
        <div className="tx-destination" ref={form}>
          {preview.error && <p role="alert">{preview.error}</p>}
          {selected && preview.data && <ListingForm key={id + direct} ticketId={id} ticket={selected}
            direct={direct} preview={preview.data} />}
        </div>
      </>}
  </Page>
}
