import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router'
import { availableSeats, createListing, seatPrice } from '../api/transferApi'
import { samplePolicy } from '../api/cancellationApi'
import { transferError, listingError } from '../utils/transferValidation'
import { money } from '../utils/format'
import Alert from '../common/Alert'
import ConfirmDialog from '../common/ConfirmDialog'
export default function TransferInsert({
  user,
  members,
  shows,
  bookings,
  listings,
  setListings,
}) {
  const [params] = useSearchParams(),
    go = useNavigate()
  const choices = bookings.flatMap((b) =>
    availableSeats(b, listings).map((seat) => ({ b, seat })),
  )
  const [selected, choose] = useState(null)
  const requested = params.has('booking') || params.has('seat')
  const choice = selected
    ? choices.find((x) => x.b.ticketId === selected)
    : requested
      ? choices.find((x) =>
          x.b.id === params.get('booking') &&
          (!params.has('seat') || x.seat === params.get('seat')),
        )
      : choices[0]
  const [amount, setAmount] = useState(''),
    [direct, setDirect] = useState(false),
    [pending, ask] = useState(null),
    [msg, set] = useState('')
  const { b, seat } = choice || {}
  if (!b)
    return (
      <div className="page">
        <h1>양도 등록</h1>선택한 티켓을 양도할 수 없습니다.{' '}
        <Link to="/tickets">보유 티켓 확인</Link>
      </div>
    )
  const policy = shows.find((s) => s.id === b.showId)?.policy || samplePolicy
  const cap = policy.paid ? seatPrice(b, seat) : 0,
    price = amount === '' ? cap : Number(amount)
  const reason = transferError(b, policy, user)
  function submit(e) {
    e.preventDefault()
    const email = direct ? e.target.email.value.trim().toLowerCase() : ''
    const error = listingError(price, cap, email, user, policy, members)
    if (error) return set(error)
    const recipient = direct
      ? members.find((m) => m.email?.toLowerCase() === email)
      : null
    if (direct && !recipient) return set('받는 회원을 확인해 주세요.')
    ask(createListing(b, seat, price, recipient, policy))
  }
  function save() {
    if (pending.ticketId !== b.ticketId || transferError(b, policy, user)) {
      ask(null)
      return
    }
    setListings([pending, ...listings])
    go('/transfer/history')
  }
  return (
    <div className="page">
      <h1>양도 등록</h1>
      <label>
        보유 티켓　
        <select
          value={b.ticketId}
          onChange={(e) => {
            choose(e.target.value)
            setDirect(false)
            setAmount('')
            set('')
          }}
        >
          {choices.map((c) => (
            <option key={c.b.ticketId} value={c.b.ticketId}>
              {shows.find((s) => s.id === c.b.showId)?.title} · {c.b.date} ·{' '}
              {c.seat}
            </option>
          ))}
        </select>
      </label>
      <Alert>{reason}</Alert>
      {!reason && (
        <form key={b.ticketId} className="panel sl-form" onSubmit={submit}>
          <label>
            양도 방식
            <select
              value={direct ? '지정' : '공개'}
              onChange={(e) => setDirect(e.target.value === '지정')}
            >
              <option>공개</option>
              {policy.designated && <option>지정</option>}
            </select>
          </label>
          {direct && (
            <label>
              받는 회원 이메일
              <input
                type="email"
                required
                name="email"
                placeholder="link@example.com"
              />
            </label>
          )}
          <label>
            등록 금액 · 상한 {money(cap)}
            <input
              required
              type="number"
              min="0"
              max={cap}
              value={amount === '' ? cap : amount}
              onChange={(e) => setAmount(e.target.value)}
            />
          </label>
          <p>
            판매자 수수료 {money(policy.sellerFee)} · 구매자 수수료{' '}
            {money(policy.buyerFee)} · 재발급비 {money(policy.reissue)}
          </p>
          <h2>
            거래 성사 시 수령액 {money(Math.max(0, price - policy.sellerFee))}
          </h2>
          <p>
            마감 {policy.end?.replace('T', ' ') || b.date + ' ' + b.time} · 판매
            중인 티켓은 입장과 예매 취소가 제한됩니다.
          </p>
          <label>
            <input required type="checkbox" />
            양도 조건과 수수료를 확인했습니다.
          </label>
          <Alert>{msg}</Alert>
          <div className="row-actions">
            <button className="primary">등록 정보 확인</button>
            {!b.transferred && <Link to={'/ai?' + new URLSearchParams({ booking: b.id, seat })}>AI 비교</Link>}
          </div>
        </form>
      )}
      {pending && (
        <ConfirmDialog
          label="양도 등록"
          onClose={() => ask(null)}
          onConfirm={save}
        >
          {seat} · {pending.designatedEmail || '공개'} · {money(price)}에
          등록하시겠습니까?
        </ConfirmDialog>
      )}
    </div>
  )
}
