import { Link, useNavigate } from 'react-router'
import { useState } from 'react'
import { MemberFields } from './MemberInsert'
import { useMemberValidation } from '../utils/memberValidation'
import { updateMember } from '../api/memberApi'
import Alert from '../common/Alert'
export default function MemberUpdate({ user, setUser }) {
  const go = useNavigate()
  const [error, setError] = useState('')
  const [pending, setPending] = useState(false)
  const { errors, validate, formProps, checks, verify, checking } =
    useMemberValidation('edit', setError, user.email)

  async function save(e) {
    e.preventDefault()
    const data = validate(e.currentTarget)
    if (!data) return
    setPending(true)
    try {
      setUser(await updateMember(data))
      go('/member', { replace: true })
    } catch {
      setError('회원정보 수정에 실패했습니다. 입력 정보를 확인해 주세요.')
    } finally {
      setPending(false)
    }
  }
  return (
    <div className="page sl-member-edit">
      <h1>회원정보 수정</h1>
      <form className="panel sl-form" {...formProps} onSubmit={save}>
        <MemberFields member={user} errors={errors} checks={checks} verify={verify} />
        <Alert>{error}</Alert>
        <div className="row-actions">
          <Link to="/member">취소</Link>
          <button className="primary" disabled={pending || checking}>변경사항 저장</button>
        </div>
      </form>
      <Link className="sl-withdraw" to="/member/delete">회원탈퇴 안내</Link>
    </div>
  )
}
