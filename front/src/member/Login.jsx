import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router'
import Alert from '../common/Alert'
import { loginMember } from '../api/memberApi'
import PasswordField from './PasswordField'
import { useMemberValidation } from '../utils/memberValidation'

export default function Login({ setUser }) {
  const [error, setError] = useState('')
  const [pending, setPending] = useState(false)
  const [params] = useSearchParams()

  const go = useNavigate()
  const { errors, validate, formProps } = useMemberValidation('login', setError)

  async function enter(e) {
    e.preventDefault()

    const data = validate(e.currentTarget)
    if (!data) return
    setPending(true)

    try {
      const member = await loginMember(
          data.loginId,
          data.password,
      )

      setUser(member)
      const next = params.get('next')

      if (
          next &&
          /^\/[a-z]/.test(next) &&
          !next.includes('\\') &&
          !/^\/(login|signup)([/?#]|$)/.test(next)
      ) {
        go(next, { replace: true })
      } else {
        go('/member', { replace: true })
      }
    } catch (error) {
      setError(
          error.response?.status === 401
              ? '아이디와 비밀번호를 확인해 주세요.'
              : '로그인에 실패했습니다. 다시 시도해 주세요.',
      )
    } finally {
      setPending(false)
    }
  }

  return (
      <div className="sl-auth-page sl-auth-login">
        <Link
            to="/"
            className="sl-brand sl-auth-brand"
            aria-label="StageLink 홈"
        >
          <img
              src="/react/stagelink-mark.svg"
              alt=""
          />

          <span>
          stage<span>LINK.</span>
        </span>
        </Link>

        <h1>로그인</h1>

        <form className="sl-auth-form" {...formProps} onSubmit={enter}>
          {params.get('registered') === '1' && (
              <Alert success>
                회원가입이 완료되었습니다. 로그인해 주세요.
              </Alert>
          )}

          <div className="sl-auth-fields">
            <label>
              아이디

              <input
                  type="text"
                  name="loginId"
                  aria-invalid={!!errors.loginId}
                  aria-describedby={errors.loginId ? 'loginId-error' : undefined}
                  placeholder="아이디 입력"
                  autoComplete="username"
                  maxLength={50}
                  required
              />
              {errors.loginId && <small id="loginId-error" className="sl-field-error" role="alert">{errors.loginId}</small>}
            </label>

            <PasswordField
                label="비밀번호"
                name="password"
                error={errors.password}
                placeholder="비밀번호 입력"
                autoComplete="current-password"
            />
          </div>

          <Alert>{error}</Alert>

          <button
              type="submit"
              className="sl-auth-submit"
              disabled={pending}
          >
            {pending ? '로그인 중...' : '로그인'}
          </button>
        </form>

        <div className="sl-auth-switch">
          <span>아직 회원이 아니신가요?</span>
          <Link to="/signup">회원가입</Link>
        </div>
      </div>
  )
}
