import PerformanceIntro from '../../../performance/PerformanceIntro'
import { nextId } from '../../../utils/demoId'
import { useState } from 'react'
import { useNavigate, useParams, Link } from 'react-router'
import { fields } from '../../../utils/commonValidation'
import { showError } from '../../../utils/performanceValidation'
import { categories } from '../../../api/performanceApi'
import Alert from '../../../common/Alert'
export default function AdminPerformanceForm({
  shows,
  allShows,
  user,
  setShows,
  venues,
  members,
}) {
  const { id } = useParams(),
    go = useNavigate(),
    [error, set] = useState('')
  const s = shows.find((x) => x.id === id) || {}
  const organizer = user.role === '주최자'
  const [intro, setIntro] = useState(s.description || '')
  const [poster, setPoster] = useState(s.poster || '')
  if (id && !s.id) return <Link to={organizer ? '/organizer' : '/admin'}>공연 목록</Link>
  function save(e) {
    e.preventDefault()
    const d = fields(e.target)
    if (organizer) {
      d.organizer = user.id
      d.status = '승인 대기'
    }
    const msg = showError(d, allShows, id)
    if (msg) return set(msg)
    const venue = venues.find((v) => v.id === d.venueId)
    const next = {
      colors: ['#233C72', '#111A3A'],
      artwork: 'STAGE',
      sessions: [],
      dates: [],
      period: '회차 준비 중',
      tag: '신규 공연',
      price: 0,
      ...s,
      ...d,
      id: id || nextId(),
      region: venue.region,
      venue: venue.name,
      duration: d.minutes + '분 · 인터미션 ' + d.intermission + '분',
      age: +d.months ? d.months + '개월 이상' : '전체 관람',
    }
    setShows(id ? shows.map((x) => (x.id === id ? next : x)) : [next, ...shows])
    go(organizer ? '/organizer' : id ? '/admin' : '/admin/sessions?show=' + next.id)
  }
  return (
    <form className="panel sl-form" onSubmit={save}>
      <h2>공연 {id ? '수정' : '등록'}</h2>
      <div className="sl-fields">
        <label>
          공연명
          <input name="title" required maxLength={200} defaultValue={s.title} />
        </label>
        <label>
          식별 주소
          <input
            name="slug"
            required
            pattern="[a-z0-9\-]+"
            maxLength={100}
            placeholder="musical-seoul"
            defaultValue={s.slug || id}
          />
        </label>
        <label>
          부제
          <input name="subtitle" maxLength={200} defaultValue={s.subtitle} />
        </label>
        <label>
          장르
          <select name="category" defaultValue={s.category}>
            {categories
              .filter((c) => c.name !== '공연장')
              .map((c) => (
                <option key={c.name}>{c.name}</option>
              ))}
          </select>
        </label>
        <label>
          주최자
          <select
            required
            name="organizer"
            disabled={user.role === '주최자'}
            defaultValue={user.role === '주최자' ? user.id : s.organizer}
          >
            {organizer && <option value={user.id}>{user.name}</option>}
            {!organizer && s.organizer && !members.some(m => m.id === s.organizer) &&
              <option value={s.organizer}>신청 주최자 #{s.organizer}</option>}
            {!organizer && members
              .filter((m) => m.role === '주최자' && (user.role === '관리자' || m.id === user.id))
              .map((m) => (
                <option key={m.id} value={m.id}>
                  {m.organization}
                </option>
              ))}
          </select>
        </label>
        <label>
          공연장
          <select
            required
            name="venueId"
            defaultValue={s.venueId}
            disabled={!!s.sessions?.length}
          >
            {venues.map((v) => (
              <option value={v.id} key={v.id}>
                {v.name}
              </option>
            ))}
          </select>
          {!!s.sessions?.length && (
            <>
              <input type="hidden" name="venueId" value={s.venueId} />
              <small>등록된 회차가 있어 공연장이 고정됩니다.</small>
            </>
          )}
        </label>
        <label>
          공연 시간 (분)
          <input
            type="number"
            name="minutes"
            min="0"
            max="99999"
            required
            defaultValue={s.minutes ?? (parseInt(s.duration) || 0)}
          />
        </label>
        <label>
          인터미션 (분)
          <input
            type="number"
            name="intermission"
            min="0"
            required
            defaultValue={
              s.intermission ?? (s.duration?.includes('인터미션') ? 20 : 0)
            }
          />
        </label>
        <label>
          최소 연령 (개월)
          <input
            type="number"
            required
            name="months"
            min="0"
            max="9999"
            defaultValue={
              s.months ??
              (parseInt(s.age) || 0) * (s.age?.includes('개월') ? 1 : 12)
            }
          />
        </label>
        <label>
          공개 상태
          <select name="status" disabled={organizer} defaultValue={organizer ? "승인 대기" : s.status || '준비중'}>
            {(organizer || s.status === "승인 대기") && <option>승인 대기</option>}
            <option>준비중</option>
            <option>공개</option>
            <option>비공개</option>
          </select>
        </label>
      </div>
      <label>
        포스터 URL
        <input
          name="poster"
          type="url"
          maxLength={1000}
          value={poster} onChange={e => setPoster(e.target.value)}
        />
      </label>
      <label>
        출연진
        <textarea name="cast" defaultValue={s.cast} />
      </label>
      <label>
        공연 소개
        <textarea name="description" required value={intro} onChange={e => setIntro(e.target.value)} />
        <small>본문에 HTTPS 이미지 주소를 한 줄에 하나씩 입력하세요. JPG, PNG, WEBP, GIF를 지원합니다.</small>
      </label>
      <details>
        <summary>포스터와 공연 소개 미리보기</summary>
        {/^https:\/\//i.test(poster) && <img width="160" referrerPolicy="no-referrer" src={poster} alt="포스터" />}
        <PerformanceIntro text={intro} />
      </details>
      <Alert>{error}</Alert>
      <div className="row-actions">
        <button className="primary">
          {organizer ? '관리자 승인 요청' : id ? '수정 저장' : '등록 후 회차 설정'}
        </button>
        <Link to={organizer ? '/organizer' : '/admin'}>목록</Link>
      </div>
    </form>
  )
}
