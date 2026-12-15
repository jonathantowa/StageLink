import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router'
import Alert from '../common/Alert'
import { restricted } from '../api/memberApi'
export default function Login({ members, setUser }) {
  const [error, setError] = useState(''),
    [params] = useSearchParams(),
    go = useNavigate()
  function enter(id) {
    const m = members.find((x) => !x.withdrawn && x.loginId === id)
    if (!m) return setError('등록된 시연 아이디를 확인해 주세요.')
    if (restricted(m, '로그인')) return setError('로그인이 제한된 회원입니다.')
    setUser(m)
    const next = params.get('next')
    go(/^\/[a-z]/.test(next) ? next : '/member', { replace: true })
  }
  return (
    <div className="page sl-narrow">
      <h1>로그인</h1>
      <form
        className="panel sl-form"
        onSubmit={(e) => {
          e.preventDefault()
          enter(e.target.loginId.value.trim())
        }}
      >
        <p>
          시연용 화면입니다. 비밀번호는 검증하거나 저장하지 않습니다. 실제
          비밀번호를 입력하지 마세요.
        </p>
        <label>
          아이디
          <input
            name="loginId"
            required
            maxLength={50}
            autoComplete="username"
            placeholder="stage 또는 link"
          />
        </label>
        <label>
          비밀번호
          <input
            type="password"
            required
            autoComplete="off"
            placeholder="시연용 임의 값"
          />
        </label>
        <Alert>{error}</Alert>
        <button className="primary">로그인</button>
        <div className="row-actions">
          <Link to="/signup">회원가입</Link>
          {members
            .filter((m) => !m.withdrawn && ['1', '2', '3', '4'].includes(m.id))
            .map((m) => (
              <button
                className="secondary"
                type="button"
                key={m.id}
                onClick={() => enter(m.loginId)}
              >
                {m.role === '주최자' ? '주최자' : m.name} 체험
              </button>
            ))}
        </div>
      </form>
    </div>
  )
}
