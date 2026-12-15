import { Link } from 'react-router'
import { entryHistory } from './entryHistory'

export default function EntryList(props) {
  const entries = entryHistory(props)
  return (
    <div className="page">
      <h1>입장 내역</h1>
      <Link className="secondary" to="/entry">입장 확인</Link>
      {!entries.length && <p className="panel">아직 입장 처리한 티켓이 없습니다.</p>}
      {entries.map((entry) => (
        <section className="panel" key={entry.entryId}>
          <h2>{entry.title}</h2>
          <p>{entry.date} {entry.time} · {entry.seat}</p>
          <p>입장 완료 · {entry.localTime}</p>
          <Link className="secondary" to={'/entry/history/' + entry.entryId}>
            상세 보기
          </Link>
        </section>
      ))}
    </div>
  )
}
