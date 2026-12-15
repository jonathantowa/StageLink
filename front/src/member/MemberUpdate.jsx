import { useState } from 'react'
import { useNavigate, Link } from 'react-router'
import { MemberFields } from './MemberInsert'
import { fields } from '../utils/commonValidation'
import { memberError } from '../utils/memberValidation'
import { profile } from '../api/memberApi'
import Alert from '../common/Alert'
export default function MemberUpdate({ user, members, setMembers, setUser }) {
  const go = useNavigate(),
    [error, setError] = useState('')
  function save(e) {
    e.preventDefault()
    const data = fields(e.target),
      msg = memberError(data, members, user.id)
    if (msg) return setError(msg)
    const next = profile(data, user)
    setMembers(members.map((m) => (m.id === user.id ? next : m)))
    setUser(next)
    go('/member')
  }
  return (
    <div className="page">
      <h1>회원정보 수정</h1>
      <form className="panel sl-form" onSubmit={save}>
        <MemberFields member={user} />
        <Alert>{error}</Alert>
        <div className="row-actions">
          <button className="primary">수정 저장</button>
          <Link to="/member">돌아가기</Link>
        </div>
      </form>
    </div>
  )
}
