import PerformanceIntro from '../performance/PerformanceIntro'
import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { Poster } from '../common/PerformanceCard'
import { money } from '../utils/format'
import { inPeriod } from '../utils/commonValidation'
import { samplePolicy as policy } from '../api/cancellationApi'
import Loading from '../common/Loading'
import { previewSession, selectPerformance, formatPerformanceTime, isBookingOpen, isBookingUpcoming } from '../api/performanceApi'

import { ChevronLeft, ChevronRight } from 'lucide-react'
import './PerformanceDetail.css'
import VenueMap from './VenueMap'
import api from '../api/axiosInstance'

function Prices({ id, session }) {
  const [prices, setPrices] = useState(null)
  useEffect(() => {
    const controller = new AbortController()
    api.get('/performances/' + id + '/sessions/' + session + '/prices', {signal: controller.signal})
      .then(({data}) => setPrices(data))
      .catch(() => { if (!controller.signal.aborted) setPrices(false) })
    return () => controller.abort()
  }, [id, session])
  if (prices === null) return <p>가격을 확인하고 있습니다.</p>
  if (!prices) return <p>가격을 불러오지 못했습니다.</p>
  return prices.length ? <dl>{prices.flatMap(p => [
    <dt key={'g' + p.gradeId}>{p.gradeName}</dt>, <dd key={'p' + p.gradeId}>{money(p.baseAmount)}</dd>
  ])}</dl> : <p>등록된 가격이 없습니다.</p>
}

const weekdays = '일월화수목금토'
const dayOf = (row) => formatPerformanceTime(row.start).slice(0, 10)
const preferred = (rows) => rows.find(isBookingOpen) || rows.find(isBookingUpcoming) || rows[0]

function Schedule({ dates, date, choose }) {
  const month = date.slice(0, 7)
  const months = [...new Set(dates.map(d => d.slice(0, 7)))]
  const index = months.indexOf(month)
  const [year, number] = month.split('-').map(Number)
  const offset = new Date(Date.UTC(year, number - 1, 1)).getUTCDay()
  const count = new Date(Date.UTC(year, number, 0)).getUTCDate()
  const move = (step) => choose(dates.find(d => d.startsWith(months[index + step])))

  return <>
    <div className="pd-calendar">
      <div className="pd-month">
        <button aria-label="이전 공연 월" disabled={!index} onClick={() => move(-1)}><ChevronLeft size={18}/></button>
        <strong>{year}년 {number}월</strong>
        <button aria-label="다음 공연 월" disabled={index === months.length - 1} onClick={() => move(1)}><ChevronRight size={18}/></button>
      </div>
      <div className="pd-days">
        {[...weekdays].map(w => <span key={w}>{w}</span>)}
        {Array.from({ length: count }, (_, i) => {
          const day = month + '-' + String(i + 1).padStart(2, '0')
          return <button key={day} style={i ? undefined : { gridColumnStart: offset + 1 }}
            aria-label={day} disabled={!dates.includes(day)} aria-pressed={day === date}
            onClick={() => choose(day)}>{i + 1}</button>
        })}
      </div>
    </div>
    <div className="pd-options pd-dates">
      {dates.map(d => <button key={d} aria-label={d} aria-pressed={d === date} onClick={() => choose(d)}>
        {d.slice(5).replace('-', '.')} ({weekdays[new Date(d).getUTCDay()]})
      </button>)}
    </div>
  </>
}

export default function PerformanceDetail({ user }) {
  const loginDialog = useRef(null)
  const go = useNavigate()
  const { id } = useParams()
  const [show, setShow] = useState(null)
  const [error, setError] = useState('')
  const [selected, select] = useState('')

  const [tab, setTab] = useState('공연 정보')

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
  const t = sessions.find((x) => x.id === selected) || preferred(sessions)
  const preview = t && previewSession(s, t)
  const seatPath = preview && '/seats/' + id + '?session=' + encodeURIComponent(preview.id)
  const statusText = (row) => isBookingOpen(row) ? '예매 기간 진행 중' :
      isBookingUpcoming(row) ? '예매 오픈 예정' :
          ({ OPEN: '예매 마감', PAUSED: '판매 일시 중지', CLOSED: '예매 종료',
            CANCELLED: '공연 취소', COMPLETED: '관람 완료' }[row.status] || row.status)

  const date = t && dayOf(t)
  const onDay = (day) => sessions.filter(row => dayOf(row) === day)
  const venue = s.venueInfo
  const time = formatPerformanceTime

  return (
    <div className="pd-detail">
      <section className="pd-summary">
        <div className="pd-hero">
          {s.poster && <div className="pd-blur" style={{backgroundImage: 'url("' + s.poster + '")'}} />}
          <Poster show={s} />
        </div>
        <div className="pd-genre">{s.category} · {s.region}</div>
        <h1>{s.title}</h1>
        <dl>
          <dt>장소</dt><dd>{s.venue}</dd>
          <dt>기간</dt><dd>{s.period || '미정'}</dd>
          <dt>관람 시간</dt><dd>{s.duration}</dd>
          <dt>관람 등급</dt><dd>{s.age}</dd>
        </dl>
      </section>

      <aside className="pd-book" aria-label="관람일과 회차 선택">
        <h2>관람일 선택</h2>
        {t ? <>
          <Schedule dates={s.dates} date={date} choose={day => select(preferred(onDay(day)).id)} />
          <div className="pd-row"><strong>회차 선택</strong><span>{date.replaceAll('-', '.')}</span></div>
          <div className="pd-options">
            {onDay(date).map(row => <button key={row.id} aria-pressed={row.id === t.id}
              onClick={() => select(row.id)}>
              {time(row.start).slice(11)}
              {!isBookingOpen(row) && <small>{statusText(row)}</small>}
            </button>)}
          </div>
          <div className="pd-row" aria-live="polite">
            <span>{statusText(t)}</span><span>최대 {t.limit}석</span>
          </div>
          <button className="pd-seat" disabled={!isBookingOpen(t)}
            onClick={() => isBookingOpen(t) && (user ? go(seatPath) : loginDialog.current.showModal())}>
            {isBookingOpen(t) ? '좌석 선택' : statusText(t)}
          </button>
          <small>로그인과 보안문자 인증 후 좌석을 선점할 수 있습니다. 결제는 진행되지 않습니다.</small>
        </> : <p>공개된 공연 회차가 없습니다.</p>}
        <Link className="secondary" style={{display:'block', textAlign:'center', marginTop:12}}
          to={'/transfer?performance=' + encodeURIComponent(id)}>공식 양도 티켓 보기</Link>
      </aside>

      {!user && seatPath && <dialog ref={loginDialog} className="pd-login"
        aria-labelledby="pd-login-title" aria-describedby="pd-login-info">
        <h2 id="pd-login-title">로그인이 필요합니다</h2>
        <p id="pd-login-info">로그인 후 선택하신 회차에서 좌석 선택을 이어갈 수 있습니다.</p>
        <div>
          <button type="button" onClick={() => loginDialog.current.close()}>취소</button>
          <button type="button" onClick={() => go('/login?next=' + encodeURIComponent(seatPath))}>로그인하기</button>
        </div>
      </dialog>}

      <section className="pd-info">
        <div className="pd-tabs" role="group" aria-label="상세 안내">
          {['공연 정보', '가격·할인', '공연장', '취소·양도'].map(label =>
            <button key={label} aria-pressed={tab === label} onClick={() => setTab(label)}>{label}</button>)}
        </div>
        {tab === '공연 정보' && <>
          <h2>공연 안내</h2>
          {s.subtitle && <p>{s.subtitle}</p>}
          {s.cast && <p>출연 {s.cast}</p>}
          <PerformanceIntro text={s.description} />
          {t && <dl>
            <dt>선택 회차</dt><dd>{time(t.start)} – {time(t.end).startsWith(date) ? time(t.end).slice(11) : time(t.end)}</dd>
            <dt>예매 시작</dt><dd>{time(t.open)}</dd>
            <dt>예매 마감</dt><dd>{time(t.close)}</dd>
            <dt>취소 마감</dt><dd>{time(t.cancel)}</dd>
          </dl>}
        </>}
        {tab === '가격·할인' && <>
          <h2>좌석별 가격 및 할인 (시연용)</h2>
          {t ? <Prices key={t.id} id={id} session={t.id}/> : <p>회차가 없어 가격을 확인할 수 없습니다.</p>}
          <p>적용 할인 · {policy.discounts.filter(d => inPeriod(d.start, d.end)).map(d => d.name).join(', ') || '없음'}</p>
        </>}
        {tab === '공연장' && <>
          <h2>{venue.venueName}</h2>
          {venue.address && <p>{venue.address}</p>}
          {venue.contactPhone && <p>문의 {venue.contactPhone}</p>}
          {venue.description && <p>{venue.description}</p>}
          <VenueMap key={id} id={id} name={venue.venueName}/>
        </>}
        {tab === '취소·양도' && <>
          <h2>취소 및 양도 조건 (시연용)</h2>
          {t && <p>선택 회차 취소 마감 · {time(t.cancel)}</p>}
          {policy.rules.map(r => <div className="pd-row" key={r.days}>
            <span>공연 {r.days}일 전 이상</span>
            <span>취소 수수료 {r.type === 'RATE' ? r.value + '%' : money(r.value)}</span>
          </div>)}
          <p>양도 {policy.count && (policy.free || policy.paid) ? '최대 ' + policy.count + '회' : '불가'} · 판매 수수료 {money(policy.sellerFee)}</p>
        </>}
        <Link to="/performances"><ChevronLeft size={16}/> 공연 목록</Link>
      </section>
    </div>
  )
}
