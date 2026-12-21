import FilterMenu from '../common/FilterMenu'
import { useState } from 'react'
import { Link, useSearchParams, useNavigate } from 'react-router'
import api from '../api/axiosInstance'
import { errorText, Page, useData } from '../transfer/TransferUI'

const banks = {'004':'KB국민은행','088':'신한은행','020':'우리은행','081':'하나은행','090':'카카오뱅크','092':'토스뱅크'}

export default function SettlementAccount() {
  const query = useData('/settlements/account')
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const [bank, setBank] = useState('004')
  const [number, setNumber] = useState('')
  const [verified, setVerified] = useState(null)
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const account = query.data
  const mock = account?.mode === "TEST"
  async function submit(event) {
    event.preventDefault()
    if (busy) return
    setBusy(true)
    setMessage('')
    try {
      const {data} = await api.post('/settlements/account?preview=' + !verified, {
        bankCode: bank, accountNumber: number, accountHolder: account.holder
      })
      if (!verified) setVerified(data)
      else {
        if (data.verified && params.get('from') === 'listing') {
          const ticket = params.get('ticket')
          const next = new URLSearchParams()
          if (params.get('mode') === 'designated') next.set('mode','designated')
          if (ticket) next.set('ticket',ticket)
          navigate('/transfer/new?' + next, {replace:true})
          return
        }
        setMessage('정산 계좌가 등록되었습니다.')
        setVerified(null)
        setNumber('')
        query.reload()
      }
    } catch (e) { setMessage(errorText(e)) }
    finally { setBusy(false) }
  }
  return <Page title="정산 계좌 관리" query={query}>
    {account?.verified && <section className="panel tx-actions"><div><span className="tx-tag">등록 완료</span>
      <h2>{banks[account.bankCode]} · {account.holder}</h2>{account.lastFour && <p>계좌 끝자리 {account.lastFour}</p>}</div>
      <Link className="primary" to={'/transfer/new' + (params.get('ticket') ? '?ticket=' + encodeURIComponent(params.get('ticket')) : '')}>양도 등록으로</Link></section>}
    {account?.mode === "UNAVAILABLE" ? <p>계좌 인증 서비스 연결 대기 중입니다.</p> : account && <section className="panel tx-checkout"><div><span className="tx-tag">{verified ? "2단계 · 등록" : "1단계 · 예금주 확인"}</span><h2>판매대금 수령 계좌</h2><p>본인 명의 계좌를 확인한 뒤 등록하면 티켓을 양도할 수 있습니다.</p></div><form className="tx-form" onSubmit={submit} onChange={() => { setVerified(null); setMessage('') }}>
      <h2>{account?.verified ? '계좌 변경' : '본인 명의 계좌 등록'}</h2>
      {mock && <p className="tx-note">모의 인증입니다. 실제 계좌번호를 입력하지 마세요.<br/>테스트용 계좌 900000000001 · 실패 확인용 900000000002</p>}
      <div>은행<FilterMenu name="bank" label="은행" disabled={busy} value={bank} options={Object.entries(banks)}
        onSelect={(_,code) => {setBank(code); setVerified(null); setMessage('')}} /></div>
      <label>{mock ? "테스트 계좌번호" : "계좌번호"}<input disabled={busy} inputMode="numeric" autoComplete="off" required pattern={mock ? "90000000000[12]" : "[0-9]{8,16}"}
        maxLength={mock ? 12 : 16} value={number} onChange={e => setNumber(e.target.value)} /></label>
      {verified && <b>예금주 {verified.holder} · {banks[bank]} · 끝자리 {verified.lastFour}</b>}
      <button className="primary" disabled={busy}>{verified ? '이 계좌로 등록' : '예금주 확인'}</button>
      {message && <p role="status">{message}</p>}
    </form></section>}
  </Page>
}
