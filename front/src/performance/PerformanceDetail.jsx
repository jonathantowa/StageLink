import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { Poster } from '../common/PerformanceCard'
import { money } from '../utils/format'
import { inPeriod } from '../utils/commonValidation'
import { samplePolicy as policy } from '../api/cancellationApi'
import Loading from '../common/Loading'
import { previewSession, selectPerformance, formatPerformanceTime, isBookingOpen, isBookingUpcoming } from '../api/performanceApi'

export default function PerformanceDetail() {
  const go = useNavigate()
  const { id } = useParams()
  const [show, setShow] = useState(null)
  const [error, setError] = useState('')
  const [selected, select] = useState('')

  useEffect(() => {
    let active = true
    selectPerformance(id)
        .then((data) => { if (active) setShow(data) })
        .catch((error) => {
          if (active) setError(error.response?.status === 404
              ? '존재하지 않거나 공개되지 않은 공연입니다.'
              : '공연 정보를 불러오지 못했습니다. 다시 시도해 주세요.')
        })
    return () => { active = false }
  }, [id])

  if (error) return (
      <div className="page panel">
        <p role="alert">{error}</p>
        <Link to="/performances">공연 목록</Link>
      </div>
  )
  if (!show) return <Loading>공연 정보를 불러오고 있습니다.</Loading>

  const s = show
  const sessions = s.sessions
  const t = sessions.find((x) => x.id === selected) || sessions.find(isBookingOpen) || sessions[0]
  const preview = t && previewSession(s, t)
  const statusText = (row) => isBookingOpen(row) ? '예매 기간 진행 중' :
      isBookingUpcoming(row) ? '예매 오픈 예정' :
          ({ OPEN: '예매 마감', PAUSED: '판매 일시 중지', CLOSED: '예매 종료',
            CANCELLED: '공연 취소', COMPLETED: '관람 완료' }[row.status] || row.status)

  return (
      <div className="page duo">
        <Poster show={s} />
        <section>
          <p>{s.category} · {s.region}</p>
          <h1>{s.title}</h1>
          {s.subtitle && <p>{s.subtitle}</p>}
          <h2>{s.venue}</h2>
          <p>{s.duration} · {s.age}</p>
          <p>{s.description}</p>
          {s.cast && <p>출연 {s.cast}</p>}
          <div className="panel">
            <h2>관람일과 회차</h2>
            {t ? (
                <>
                  <select aria-label="관람일과 회차" value={t.id} onChange={(e) => select(e.target.value)}>
                    {sessions.map((x) => (
                        <option key={x.id} value={x.id}>
                          {formatPerformanceTime(x.start)} · {statusText(x)}
                        </option>
                    ))}
                  </select>
                  <p className="mt-3">회차 상태: {statusText(t)}</p>
                  <p>관람 시간: {formatPerformanceTime(t.start)} ~ {formatPerformanceTime(t.end)}</p>
                  <p>예매 시작: {formatPerformanceTime(t.open)}</p>
                  <p>예매 마감: {formatPerformanceTime(t.close)}</p>
                  <p>취소 마감: {formatPerformanceTime(t.cancel)} · 최대 {t.limit}석</p>
                  <p className="mt-3">
                    {preview.premium} {money(preview.topPrice)} · {preview.grade} {money(preview.price)}
                  </p>
                  <p className="small text-secondary">좌석과 가격은 시연용이며 실제 예매되지 않습니다.</p>
                  <button
                    className="primary"
                    disabled={!isBookingOpen(t)}
                    onClick={() => go('/seats/' + id + '?session=' + encodeURIComponent(preview.id))}
                  >
                    좌석 선택
                  </button>
                </>
            ) : <p>공개된 공연 회차가 없습니다.</p>}
          </div>
          <details>
            <summary>공연장 정보</summary>
            <p>{s.venueInfo.venueName}</p>
            {s.venueInfo.address && <p>주소: {s.venueInfo.address}</p>}
            {s.venueInfo.contactPhone && <p>연락처: {s.venueInfo.contactPhone}</p>}
            {s.venueInfo.description && <p>{s.venueInfo.description}</p>}
          </details>
          <details>
            <summary>할인·취소·양도 조건</summary>
            <p className="small text-secondary">시연용 정책입니다.</p>
            <p>
              할인{' '}
              {policy.discounts
                .filter((d) => inPeriod(d.start, d.end))
                .map((d) => d.name)
                .join(', ') || '없음'}
            </p>
            {policy.rules.map((r) => (
              <p key={r.days}>
                공연 {r.days}일 전 이상 · 취소 수수료{' '}
                {r.type === 'RATE' ? r.value + '%' : money(r.value)}
              </p>
            ))}
            <p>
              양도{' '}
              {policy.count && (policy.free || policy.paid)
                ? '최대 ' + policy.count + '회'
                : '불가'}{' '}
              · 판매 수수료 {money(policy.sellerFee)}
            </p>
          </details>
          <p><Link to="/performances">공연 목록</Link></p>
        </section>
      </div>
  )
}
