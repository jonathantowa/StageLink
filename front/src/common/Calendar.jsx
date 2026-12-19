import { useEffect, useRef, useState } from 'react'
import { createPortal } from 'react-dom'
import { CalendarDays, ChevronLeft, ChevronRight, X } from 'lucide-react'
import './Calendar.css'

export const weekdays = '일월화수목금토'

export function Calendar({ month, date, choose, available, previous, next }) {
  const [year, number] = month.split('-').map(Number)
  const offset = new Date(Date.UTC(year, number - 1, 1)).getUTCDay()
  const count = new Date(Date.UTC(year, number, 0)).getUTCDate()
  return (
    <div className="pd-calendar">
      <div className="pd-month">
        <button type="button" aria-label="이전 달" disabled={!previous} onClick={() => previous()}><ChevronLeft size={18}/></button>
        <strong>{year}년 {number}월</strong>
        <button type="button" aria-label="다음 달" disabled={!next} onClick={() => next()}><ChevronRight size={18}/></button>
      </div>
      <div className="pd-days">
        {[...weekdays].map(w => <span key={w}>{w}</span>)}
        {Array.from({ length: count }, (_, i) => {
          const day = month + '-' + String(i + 1).padStart(2, '0')
          return <button type="button" key={day} style={i ? undefined : { gridColumnStart: offset + 1 }}
            aria-label={day} disabled={!available(day)} aria-pressed={day === date}
            onClick={() => choose(day)}>{i + 1}</button>
        })}
      </div>
    </div>
  )
}

const pad = n => String(n).padStart(2, '0')
const today = () => new Date(Date.now() + 9 * 3600000).toISOString().slice(0, 10)

function shift(month, step) {
  const [year, number] = month.split('-').map(Number)
  return new Date(Date.UTC(year, number - 1 + step, 1)).toISOString().slice(0, 7)
}

function TimePart({ label, count, value, change }) {
  return <select aria-label={label} value={value} onChange={e => change(e.target.value)}>
    {Array.from({length:count}, (_, i) => <option key={i} value={pad(i)}>{pad(i)}{label}</option>)}
  </select>
}

export default function DateField({ name, value, defaultValue = '', onChange, required, readOnly, max, min, dateOnly, seconds }) {
  const dialog = useRef(null)
  const field = useRef(null)
  const [local, setLocal] = useState(defaultValue)
  const current = value ?? local
  const [month, setMonth] = useState('')
  const [day, setDay] = useState('')
  const [time, setTime] = useState([])
  const result = dateOnly ? day : day + 'T' + time.join(':')
  const valid = (!max || result <= max) && (!min || result >= min)
  const available = d => (!min || d >= min.slice(0,10)) && (!max || d <= max.slice(0,10))

  useEffect(() => {
    const form = field.current.form
    const reset = () => setLocal(defaultValue)
    form?.addEventListener('reset', reset)
    return () => form?.removeEventListener('reset', reset)
  }, [defaultValue])

  function open() {
    const date = current.slice(0,10) || today()
    setMonth(date.slice(0,7))
    setDay(date)
    setTime([current.slice(11,13) || '00', current.slice(14,16) || '00',
      ...(seconds ? [current.slice(17,19) || '00'] : [])])
    dialog.current.showModal()
  }

  function apply(next) {
    dialog.current.close()
    setLocal(next)
    onChange?.({target:{name, value:next}})
  }

  return <>
    <button type="button" className="sl-date-field" disabled={readOnly} aria-haspopup="dialog" onClick={open}>
      {current ? current.replace('T',' ') : dateOnly ? '날짜 선택' : '날짜와 시간 선택'}
      <CalendarDays size={17} aria-hidden/>
    </button>
    <input ref={field} type="text" className="sl-date-value" tabIndex={-1} aria-hidden="true" name={name} value={current} required={required}
      readOnly={readOnly} onChange={() => {}} onInvalid={e => {e.preventDefault(); if (!document.querySelector('.sl-date-dialog[open]')) open()}}/>
    {createPortal(<dialog ref={dialog} className="sl-date-dialog" aria-label={dateOnly ? '날짜 선택' : '날짜와 시간 선택'}>
      <header><strong>{day.replaceAll('-', '. ')}</strong>
        <button type="button" aria-label="닫기" onClick={() => dialog.current.close()}><X size={18}/></button>
      </header>
      {month && <Calendar month={month} date={day} choose={setDay} available={available}
        previous={(!min || month > min.slice(0,7)) && (() => setMonth(shift(month,-1)))}
        next={(!max || month < max.slice(0,7)) && (() => setMonth(shift(month,1)))}/>}
      {!dateOnly && <div className="sl-date-time"><span>한국 시간</span>
        {time.map((v,i) => <TimePart key={i} label={['시','분','초'][i]} count={i ? 60 : 24} value={v}
          change={n => setTime(time.map((part,j) => j === i ? n : part))}/>)}
      </div>}
      {!valid && <p role="alert">선택 가능한 기간은 {min?.replace('T',' ')} ~ {max?.replace('T',' ')}입니다.</p>}
      <footer>
        {!required && <button type="button" className="secondary sl-date-clear" onClick={() => apply('')}>초기화</button>}
        <button type="button" className="secondary" onClick={() => dialog.current.close()}>취소</button>
        <button type="button" className="primary" disabled={!valid} onClick={() => apply(result)}>적용</button>
      </footer>
    </dialog>, document.body)}
  </>
}
