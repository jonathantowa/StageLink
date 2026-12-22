import { useEffect, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { ScanLine, Clock } from 'lucide-react'
import api from '../api/axiosInstance'
import { formatPerformanceTime as time } from '../api/performanceApi'

export function canEnter(row, now) {
  return ['OPEN','CLOSED'].includes(row.status) && now >= Date.parse(row.start)-3600000 && now < Date.parse(row.end)
}

export function isToday(row, now) {
  return time(row.start).slice(0,10) === time(now).slice(0,10)
}

export default function EntryGate({shows,sessions,reload,now,Cover}) {
  const [params] = useSearchParams()
  const [session, select] = useState(params.get('session') || '')
  const [active, lock] = useState(false)
  const byId = new Map(shows.filter(s=>s.status==='PUBLISHED').map(s=>[s.id,s]))
  const available = sessions.filter(s=>byId.has(s.showId) && ['OPEN','CLOSED'].includes(s.status)
    && Date.parse(s.end)>now && isToday(s,now))
    .sort((a,b)=>Date.parse(a.start)-Date.parse(b.start))
  const selected = available.find(s=>s.id===session)
  const allowed = selected && canEnter(selected, now)
  const title = byId.get(selected?.showId)?.title
  return <section className={'panel ops-gate'+(!active && available.length>1?' gate-multiple':'')}>
    <h2>현장 입장 확인</h2>
    {active && allowed ? <>
      <h3>{title} · {time(selected.start)}</h3>
      <p>{byId.get(selected.showId)?.venueName} · 입장 {selected.used}명 / 판매 {selected.sold}매</p>
      <Scanner key={session} id={session} reload={reload} exit={()=>lock(false)}/>
    </> : <>
      {active && <p role="alert">선택한 회차의 입장 처리가 중단되었습니다. 회차와 운영 시간을 확인해 주세요.</p>}
      <p>{time(now).slice(0,10)} · 오늘 남은 담당 회차 {available.length}건</p>
      {available.length ? <>
        <p>공연 시작 1시간 전부터 종료 전까지 입장할 수 있습니다.</p>
        <div className="gate-list">
          {available.map(row=>{
            const performance = byId.get(row.showId)
            const ready = canEnter(row,now)
            return <button type="button" key={row.id} disabled={!ready}
              className={session===row.id ? 'gate-highlight' : ''}
              onClick={()=>{select(row.id);lock(true)}}>
              <Cover show={performance}/>
              <span className="gate-info">
                <strong>{time(row.start)} – {time(row.end).slice(11)}</strong>
                <b>{performance.title}</b>
                <small>{performance.venueName}</small>
                <small>입장 {row.used}명 / 판매 {row.sold}매</small>
              </span>
              <span className="gate-action">{ready
                ? <><ScanLine size={18}/> QR 입장 시작</>
                : <><Clock size={16}/> {time(Date.parse(row.start)-3600000).slice(11)} 입장 시작</>}
              </span>
            </button>
          })}
        </div>
      </> : <p className="gate-empty">오늘 남은 담당 회차가 없습니다.</p>}
      <Link to="/organizer">운영 현황으로 돌아가기</Link>
    </>}
  </section>
}

function Scanner({id,reload,exit}) {
  const input = useRef(null)
  const video = useRef(null)
  const pending = useRef(false)
  const [busy,setBusy] = useState(false)
  const [result,set] = useState(null)
  const [camera,toggle] = useState(false)

  useEffect(()=>{
    if (!camera) return
    let stream, timer, stopped = false
    async function start() {
      try {
        const detector = new window.BarcodeDetector({formats:['qr_code']})
        stream = await navigator.mediaDevices.getUserMedia({video:{facingMode:{ideal:'environment'}}})
        if (stopped) return stream.getTracks().forEach(track=>track.stop())
        video.current.srcObject = stream
        await video.current.play()
        while (!stopped) {
          const codes = await detector.detect(video.current)
          if (stopped) return
          if (codes.length===1 && !pending.current) {
            input.current.value = codes[0].rawValue
            toggle(false)
            input.current.form.requestSubmit()
            return
          }
          await new Promise(resolve=>{timer=setTimeout(resolve,300)})
        }
      } catch {
        if (!stopped) {
          toggle(false)
          set({text:'카메라 권한과 QR 지원 여부를 확인하거나 외부 리더기를 이용해 주세요.'})
        }
      }
    }
    start()
    return ()=>{stopped=true;clearTimeout(timer);stream?.getTracks().forEach(track=>track.stop())}
  },[camera])

  async function submit(e) {
    e.preventDefault()
    const token = input.current.value.trim()
    input.current.value=''
    if (!token || pending.current) return
    pending.current=true
    setBusy(true)
    set(null)
    try {
      const {data} = await api.post('/entry-validations',{sessionId:id,token})
      if (data.result!=='ACCEPTED') throw Error()
      set({ok:true,text:'입장 완료 · 티켓 #'+data.ticketId})
      reload()
    } catch (err) {
      const status = err.response?.status
      set({text:status===409 ? '입장 거부 · '+(err.response.data?.detail || err.response.data?.message || '회차와 QR을 확인해 주세요.')
        : status===400 ? 'QR 형식을 확인해 주세요.' : [401,403].includes(status) ? '로그인과 담당 권한을 확인해 주세요.'
        : '입장 결과를 확인하지 못했습니다. 입장 현황을 확인해 주세요.'})
    } finally {
      pending.current=false
      setBusy(false)
      input.current?.focus()
    }
  }

  return <form onSubmit={submit}>
    <strong className={'ops-result '+(result ? result.ok?'passed':'failed':'')} aria-live="assertive">
      {busy?'확인 중입니다':result?.text || 'QR을 스캔해 주세요'}
    </strong>
    {camera && <video muted playsInline ref={video} aria-label="입장 QR 스캔"/>}
    <input autoFocus ref={input} readOnly={busy || camera} type="password" autoComplete="off" aria-label="입장 QR" placeholder="리더기로 스캔 후 Enter" onInput={()=>set(null)}/>
    <button className="primary" disabled={busy || camera}>입장 처리</button>
    {window.BarcodeDetector && navigator.mediaDevices?.getUserMedia &&
      <button type="button" className="secondary" disabled={busy} onClick={()=>{input.current.value='';set(null);toggle(!camera)}}>
        {camera?'카메라 끄기':'카메라로 스캔 즉시 입장 처리'}
      </button>}
    <button type="button" className="secondary" disabled={busy} onClick={exit}>회차 변경</button>
  </form>
}
