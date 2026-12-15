import { useState } from 'react'
import { useNavigate } from 'react-router'
import { fields } from '../utils/commonValidation'
import { memberError } from '../utils/memberValidation'
import { profile } from '../api/memberApi'
import Alert from '../common/Alert'
export function MemberFields({ member: m = {} }) {
  return (
    <>
      <div className="sl-fields">
        <label>
          아이디
          <input
            required
            readOnly={!!m.id}
            name="loginId"
            maxLength={50}
            defaultValue={m.loginId}
          />
        </label>
        <label>
          이름
          <input required name="name" maxLength={50} defaultValue={m.name} />
        </label>
        <label>
          이메일
          <input
            required
            name="email"
            type="email"
            maxLength={254}
            defaultValue={m.email}
          />
        </label>
        <label>
          휴대전화
          <input
            required
            name="phone"
            type="tel"
            maxLength={20}
            placeholder="010-0000-0000"
            defaultValue={m.phone}
          />
        </label>
        <label>
          {m.id ? '새 비밀번호 (선택)' : '비밀번호'}
          <input
            required={!m.id}
            type="password"
            minLength={8}
            maxLength={64}
            autoComplete="new-password"
            name="password"
          />
        </label>
        <label>
          비밀번호 확인
          <input
            required={!m.id}
            type="password"
            name="passwordCheck"
            minLength={8}
            maxLength={64}
            autoComplete="new-password"
          />
        </label>
        {m.role === '주최자' && (
          <>
            <label>
              주최자명
              <input
                required
                name="organization"
                defaultValue={m.organization}
              />
            </label>
            <label>
              사업자등록번호
              <input
                required
                pattern="[0-9]{10}"
                name="businessNumber"
                defaultValue={m.businessNumber}
              />
            </label>
            <label>
              담당 연락처
              <input
                required
                name="contactPhone"
                defaultValue={m.contactPhone}
              />
            </label>
            <label>
              담당 이메일
              <input
                required
                type="email"
                name="contactEmail"
                defaultValue={m.contactEmail}
              />
            </label>
          </>
        )}
      </div>
      <p>
        입력한 정보는 새로고침하면 초기화됩니다. 실제 개인정보나 비밀번호는
        입력하지 마세요.
      </p>
    </>
  )
}
export default function MemberInsert({ members, setMembers, setUser }) {
  const go = useNavigate(),
    [error, setError] = useState('')
  function join(e) {
    e.preventDefault()
    const data = fields(e.target),
      msg = memberError(data, members)
    if (msg) return setError(msg)
    const member = profile(data)
    setMembers([...members, member])
    setUser(member)
    go('/member')
  }
  return (
    <div className="page">
      <h1>회원가입</h1>
      <form className="panel sl-form" onSubmit={join}>
        <MemberFields />
        <Alert>{error}</Alert>
        <button className="primary">회원가입</button>
      </form>
    </div>
  )
}
