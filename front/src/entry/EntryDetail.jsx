import { Link, useParams } from 'react-router'
import { entryHistory } from './entryHistory'

export default function EntryDetail(props) {
  const { id } = useParams()
  const entry = entryHistory(props).find((row) => row.entryId === id)
  return (
    <div className="page sl-narrow">
      <h1>입장 상세</h1>
      {entry ? (
        <section className="panel">
          <h2>{entry.title}</h2>
          <p>공연 회차 · {entry.date} {entry.time}</p>
          <p>좌석 · {entry.seat}</p>
          <p>티켓 번호 · {entry.ticketId}</p>
          <p>입장 완료 · {entry.localTime} (한국 시간)</p>
        </section>
      ) : (
        <p className="panel">조회할 수 없는 입장 내역입니다.</p>
      )}
      <Link className="secondary" to="/entry/history">입장 내역</Link>
    </div>
  )
}
