import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { Poster } from '../common/PerformanceCard'
import { money } from '../utils/format'
import { inPeriod } from '../utils/commonValidation'
import { samplePolicy } from '../api/cancellationApi'
export default function PerformanceDetail({ shows }) {
  const go = useNavigate(),
    { id } = useParams(),
    s = shows.find((x) => x.id === id)
  const [selected, select] = useState('')
  if (!s) return <Link to="/performances">공연 목록</Link>
  const sessions = s.sessions.filter(
    (t) => t.status === '판매중' && inPeriod(t.open, t.close),
  )
  const t = sessions.find((x) => x.id === selected) || sessions[0],
    policy = s.policy || samplePolicy
  return (
    <div className="page duo">
      <Poster show={s} />
      <section>
        <p>
          {s.category} · {s.region}
        </p>
        <h1>{s.title}</h1>
        <h2>{s.venue}</h2>
        <p>
          {s.duration} · {s.age}
        </p>
        <p>{s.description}</p>
        {s.cast && <p>출연 {s.cast}</p>}
        <div className="panel">
          <h2>관람일과 회차</h2>
          {t ? (
            <>
              <select
                aria-label="관람일과 회차"
                value={t.id}
                onChange={(e) => select(e.target.value)}
              >
                {sessions.map((x) => (
                  <option key={x.id} value={x.id}>
                    {x.start.replace('T', ' ')}
                  </option>
                ))}
              </select>
              <p className="mt-3">
                {t.premium} {money(t.topPrice)} · {t.grade} {money(t.price)}
              </p>
              <p>
                취소 마감 {t.cancel.replace('T', ' ')} · 최대 {t.limit}석
              </p>
              <button
                className="primary"
                onClick={() =>
                  go('/seats/' + id + '?session=' + encodeURIComponent(t.id))
                }
              >
                좌석 선택
              </button>
            </>
          ) : (
            <p>현재 예매 가능한 회차가 없습니다.</p>
          )}
        </div>
        <details>
          <summary>할인·취소·양도 조건</summary>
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
      </section>
    </div>
  )
}
