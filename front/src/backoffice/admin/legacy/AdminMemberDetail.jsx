import DateField from '../../../common/Calendar'
import { nextId } from '../../../utils/demoId'
import { useState } from 'react'
import { Link, useParams } from 'react-router'
import { fields } from '../../../utils/commonValidation'
import Alert from '../../../common/Alert'
import ConfirmDialog from '../../../common/ConfirmDialog'
export default function AdminMemberDetail({
  members,
  setMembers,
  user,
  setUser,
}) {
  const { id } = useParams(),
    m = members.find((x) => x.id === id)
  const [error, set] = useState(''),
    [pending, ask] = useState(null)
  if (!m || m.withdrawn) return <Link to="/admin/members">회원 목록</Link>
  const rows = m.restrictions || []
  function save(restrictions) {
    setMembers(members.map((x) => (x.id === id ? { ...m, restrictions } : x)))
    if (user?.id === id) setUser(null)
    ask(null)
    set('')
  }
  function add(e) {
    e.preventDefault()
    const d = fields(e.target)
    if (!d.reason || (d.end && d.end <= d.start))
      return set('제재 사유와 시작·종료 시간을 확인해 주세요.')
    ask({
      label: '제재 등록',
      run: () => {
        save([{ ...d, id: nextId() }, ...rows])
        e.target.reset()
      },
    })
  }
  return (
    <section className="panel">
      <Link to="/admin/members">← 회원 목록</Link>
      <h2 className="mt-3">
        {m.name} · {m.role}
      </h2>
      <p>
        {m.loginId} · {m.email} · {m.phone}
      </p>
      {m.organization && (
        <p>
          {m.organization} · {m.businessNumber} · {m.contactEmail}
        </p>
      )}
      <form className="sl-form" onSubmit={add}>
        <div className="sl-fields">
          <label>
            제한 업무
            <select name="type">
              {['전체', '로그인', '예매', '양도'].map((x) => (
                <option key={x}>{x}</option>
              ))}
            </select>
          </label>
          <label>
            사유
            <input required name="reason" maxLength={300} />
          </label>
          <label>
            시작
            <DateField required name="start" />
          </label>
          <label>
            종료 (무기한은 비워두기)
            <DateField name="end" />
          </label>
        </div>
        <Alert>{error}</Alert>
        <button className="primary">제재 등록</button>
      </form>
      {rows.map((r) => (
        <div className="sl-line" key={r.id}>
          <div>
            {r.type} · {r.reason}
            <small>
              {r.start} ~ {r.end || '무기한'}
            </small>
          </div>
          {r.released ? (
            '해제됨'
          ) : (
            <button
              className="secondary"
              onClick={() =>
                ask({
                  label: '제재 해제',
                  run: () =>
                    save(
                      rows.map((x) => (x === r ? { ...x, released: true } : x)),
                    ),
                })
              }
            >
              해제
            </button>
          )}
        </div>
      ))}
      {pending && (
        <ConfirmDialog
          label={pending.label}
          onClose={() => ask(null)}
          onConfirm={pending.run}
        >
          {m.name} 회원에게 적용하시겠습니까?
        </ConfirmDialog>
      )}
    </section>
  )
}
