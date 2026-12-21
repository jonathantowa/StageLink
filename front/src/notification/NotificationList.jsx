import { useState } from 'react'
import { Link } from 'react-router'
import api from '../api/axiosInstance'
import { Page, useData } from '../transfer/TransferUI'

const date = new Intl.DateTimeFormat('ko-KR', {
  timeZone: 'Asia/Seoul', dateStyle: 'medium', timeStyle: 'short'
})

export default function NotificationList({transfer = false}) {
  const query = useData('/notifications')
  const rows = query.data?.filter(row => transfer ? row.notificationType === 'TRANSFER' :
    ['BOOKING','TICKET','PAYMENT','CANCELLATION','REFUND'].includes(row.notificationType))
  const [busy, setBusy] = useState(false)
  const [failed, setFailed] = useState(null)

  async function markRead(id) {
    setBusy(true)
    setFailed(null)
    try {
      await api.patch('/notifications/' + id + '/read')
      query.reload()
    } catch {
      setFailed(id)
    } finally {
      setBusy(false)
    }
  }

  if (!transfer) return <section className="page sl-account sl-activity">
    <h1>예매 알림</h1>
    <p>최근 알림 50건 중 예매·결제·티켓·취소 소식을 표시합니다.</p>
    {query.error ? <p role="alert">알림을 불러오지 못했습니다. <button className="secondary" onClick={query.reload}>다시 조회</button></p>
      : !rows ? <p>알림을 불러오고 있습니다.</p>
      : !rows.length ? <p className="panel">최근 예매 알림이 없습니다.</p>
      : rows.map(row=><article className="panel" key={row.notificationId}>
          <small>{date.format(new Date(row.createdAt))}</small>
          <h2>{row.title}</h2><p>{row.content}</p>
          {failed === row.notificationId && <p role="alert">읽음 처리에 실패했습니다. 다시 시도해 주세요.</p>}
          {!row.readAt && <button className="secondary" disabled={busy} onClick={()=>markRead(row.notificationId)}>읽음 처리</button>}
        </article>)}
  </section>

  return <Page title="양도 알림" query={query}>
    <section className="panel sl-transfer-alerts">
      <header>
        <span>최근 알림 50건 중 양도 소식만 표시합니다.</span>
        <Link className="secondary" to="/transfer/history?mode=designated">지정 양도 보기</Link>
      </header>
      {rows?.length === 0 && <p className="tx-request-empty">최근 양도 알림이 없습니다.</p>}
      {rows?.map(row => <article key={row.notificationId}>
        <div>
          <h2>{!row.readAt && <span>안 읽음</span>}{row.title}</h2>
          <p>{row.content}</p>
          <time dateTime={row.createdAt}>{date.format(new Date(row.createdAt))}</time>
          {failed === row.notificationId && <p role="alert">읽음 처리에 실패했습니다. 다시 시도해 주세요.</p>}
        </div>
        {!row.readAt && <button className="secondary" disabled={busy}
          onClick={() => markRead(row.notificationId)}>읽음 처리</button>}
      </article>)}
    </section>
  </Page>
}
