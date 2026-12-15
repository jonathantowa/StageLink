import { useState } from 'react'
import { useSearchParams, Link } from 'react-router'
import { fields } from '../utils/commonValidation'
import { samplePolicy } from '../api/cancellationApi'
import Alert from '../common/Alert'
export default function AdminPolicy({ shows, setShows }) {
  const [p, change] = useSearchParams(),
    s = shows.find((x) => x.id === p.get('show')) || shows[0]
  if (p.has('show') && p.get('show') !== s?.id)
    return <Link to="/admin">관리 가능한 공연 선택</Link>
  if (!s) return <Link to="/admin/new">공연 등록</Link>
  return (
    <section className="panel">
      <h2>공연별 정책</h2>
      <select
        aria-label="공연 선택"
        value={s.id}
        onChange={(e) => change({ show: e.target.value })}
      >
        {shows.map((x) => (
          <option key={x.id} value={x.id}>
            {x.title}
          </option>
        ))}
      </select>
      <PolicyForm
        key={s.id}
        show={s}
        save={(policy) =>
          setShows(shows.map((x) => (x === s ? { ...s, policy } : x)))
        }
      />
    </section>
  )
}
function PolicyForm({ show, save }) {
  const policy = show.policy || samplePolicy
  const [rules, setRules] = useState(policy.rules),
    [discounts, setDiscounts] = useState(policy.discounts),
    [msg, set] = useState('')
  function update(e) {
    e.preventDefault()
    const d = fields(e.target)
    if (d.start && d.end && d.start >= d.end)
      return set('양도 종료는 시작 이후여야 합니다.')
    if (
      rules.some((r) => r.type === 'RATE' && +r.value > 100) ||
      discounts.some((r) => r.type === 'RATE' && +r.value > 100)
    )
      return set('비율은 100%를 넘길 수 없습니다.')
    if (
      discounts.some(
        (r) => !r.name.trim() || (r.start && r.end && r.start >= r.end),
      )
    )
      return set('할인 이름과 적용 기간을 확인하세요.')
    const sorted = rules
      .map((r) => ({ ...r, days: +r.days, value: +r.value }))
      .sort((a, b) => b.days - a.days)
    if (
      !sorted.some((r) => r.days === 0) ||
      new Set(sorted.map((r) => r.days)).size !== sorted.length
    )
      return set('0일 기준을 포함하고 각 기준일을 다르게 입력해 주세요.')
    save({
      rules: sorted,
      discounts: discounts.map((r) => ({ ...r, value: +r.value })),
      sameDay: !!d.sameDay,
      free: !!d.free,
      paid: !!d.paid,
      designated: !!d.designated,
      start: d.start,
      end: d.end,
      sellerFee: +d.sellerFee,
      buyerFee: +d.buyerFee,
      reissue: +d.reissue,
      count: +d.count,
    })
    set('저장했습니다.')
  }
  function rows(list, change, discount) {
    return list.map((r, i) => {
      function bind(k) {
        return {
          value: r[k] ?? '',
          onChange: (e) =>
            change(
              list.map((x, j) => (j === i ? { ...x, [k]: e.target.value } : x)),
            ),
        }
      }
      return (
        <fieldset className="sl-fields" key={i}>
          {discount ? (
            <>
              <label>
                할인명
                <input required {...bind('name')} />
              </label>
              <label>
                시작
                <input type="datetime-local" {...bind('start')} />
              </label>
              <label>
                종료
                <input type="datetime-local" {...bind('end')} />
              </label>
            </>
          ) : (
            <label>
              공연까지 남은 최소 일수
              <input required type="number" min="0" {...bind('days')} />
            </label>
          )}
          <label>
            계산 방식
            <select {...bind('type')}>
              <option value="RATE">비율 (%)</option>
              <option value="FIXED">정액 (원)</option>
            </select>
          </label>
          <label>
            적용값
            <input
              required
              type="number"
              min="0"
              step={r.type === 'RATE' ? 0.01 : 1}
              {...bind('value')}
            />
          </label>
          <div>
            <button
              type="button"
              className="secondary"
              onClick={() => change(list.filter((_, j) => j !== i))}
            >
              항목 삭제
            </button>
          </div>
        </fieldset>
      )
    })
  }
  return (
    <form className="sl-form mt-3" onSubmit={update} onChange={() => set('')}>
      <p>
        시연 정책 · 취소 조건은 새 예매부터, 양도 수수료는 새 매물부터
        적용됩니다. 기간을 비우면 별도 기간 제한이 없습니다.
      </p>
      <h3>가격 할인</h3>
      {rows(discounts, setDiscounts, true)}
      <button
        type="button"
        className="secondary"
        onClick={() =>
          setDiscounts([...discounts, { name: '', type: 'RATE', value: 0 }])
        }
      >
        할인 추가
      </button>
      <hr />
      <h3>취소 수수료</h3>
      <p>남은 일수 이하의 기준 중 가장 큰 일수를 적용합니다.</p>
      <label>
        <input type="checkbox" name="sameDay" defaultChecked={policy.sameDay} />{' '}
        예매 당일 수수료 면제
      </label>
      {rows(rules, setRules, false)}
      <button
        type="button"
        className="secondary"
        onClick={() =>
          setRules([...rules, { days: '', type: 'RATE', value: 0 }])
        }
      >
        구간 추가
      </button>
      <hr />
      <h3>티켓 양도</h3>
      <div className="row-actions">
        {Object.entries({
          free: '무료 허용',
          paid: '유료 허용',
          designated: '지정 허용',
        }).map(([k, v]) => (
          <label key={k}>
            <input name={k} type="checkbox" defaultChecked={policy[k]} />
            {v}
          </label>
        ))}
      </div>
      <div className="sl-fields">
        <label>
          양도 시작
          <input
            name="start"
            type="datetime-local"
            defaultValue={policy.start}
          />
        </label>
        <label>
          양도 마감
          <input name="end" type="datetime-local" defaultValue={policy.end} />
        </label>
        {Object.entries({
          sellerFee: '판매자 수수료 (원)',
          buyerFee: '구매자 수수료 (원)',
          reissue: '재발급비 (원)',
          count: '최대 양도 횟수',
        }).map(([k, v]) => (
          <label key={k}>
            {v}
            <input
              type="number"
              name={k}
              min="0"
              required
              defaultValue={policy[k]}
            />
          </label>
        ))}
      </div>
      <Alert success={msg === '저장했습니다.'}>{msg}</Alert>
      <button className="primary">정책 저장</button>
    </form>
  )
}
