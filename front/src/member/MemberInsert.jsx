import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { useMemberValidation } from '../utils/memberValidation'
import { insertMember } from '../api/memberApi'
import Alert from '../common/Alert'
import PasswordField from './PasswordField'

export function MemberFields({ member: m = {}, errors, checks, verify }) {
  const editing = !!m.id

  function checkedField(name, label, placeholder, maxLength) {
    const id = name === 'loginId'
    const readOnly = editing && id
    const status = checks[name]?.status ?? (editing && !id ? 'current' : 'idle')
    const invalid = !!errors[name] || status === 'taken' || status === 'failed'
    const message = errors[name] || (readOnly ? '아이디는 변경할 수 없습니다.' : {
      current: '현재 사용 중인 이메일입니다.',
      available: `사용 가능한 ${label}입니다.`,
      taken: `이미 사용 중인 ${label}입니다.`,
      failed: '중복확인을 완료하지 못했습니다. 다시 시도해 주세요.',
    }[status])

    return (
      <div className="sl-check-field">
        <label htmlFor={name}>{label}</label>
        <div className="sl-check-line">
          <input
            id={name} name={name} type={id ? 'text' : 'email'}
            autoComplete={id ? 'username' : 'email'}
            defaultValue={m[name]} placeholder={placeholder} maxLength={maxLength}
            readOnly={readOnly} required={!readOnly}
            aria-invalid={invalid} aria-describedby={name + '-hint'}
          />
          {!readOnly && (
            <button type="button" disabled={status === 'pending' || status === 'current'}
              aria-label={label + ' 중복확인'}
              onClick={e => verify(e.currentTarget.form.elements.namedItem(name))}>
              {status === 'pending' ? '확인 중' : '중복확인'}
            </button>
          )}
        </div>
        <small id={name + '-hint'} aria-live="polite"
          className={invalid ? 'sl-field-error' : status === 'available' ? 'sl-check-ok' : ''}>
          {message}
        </small>
      </div>
    )
  }

  function fieldError(name) {
    return errors[name] && (
      <small className="sl-field-error" id={name + '-error'} role="alert">
        {errors[name]}
      </small>
    )
  }

  return (
      <div className={editing ? 'sl-fields' : 'sl-auth-fields'}>
        {checkedField('loginId', '아이디', '아이디 입력', 50)}

        {!editing && (
            <>
              <PasswordField
                  label="비밀번호"
                  name="password"
                  error={errors.password}
                  placeholder="8~24자 입력"
                  autoComplete="new-password"
                  minLength={8}
                  maxLength={24}
              />

              <PasswordField
                  label="비밀번호 확인"
                  name="passwordCheck"
                  error={errors.passwordCheck}
                  placeholder="비밀번호 다시 입력"
                  autoComplete="new-password"
                  minLength={8}
                  maxLength={24}
              />

              <hr className="sl-auth-divider" />
            </>
        )}

        <label>
          이름

          <input
              type="text"
              name="name"
              placeholder="이름 입력"
              autoComplete="name"
              maxLength={50}
              defaultValue={m.name}
              required
              aria-invalid={!!errors.name}
              aria-describedby={errors.name ? 'name-error' : undefined}
          />
          {fieldError('name')}
        </label>

        {checkedField('email', '이메일', 'example@email.com', 254)}

        <label>
          휴대전화

          <input
              type="tel"
              name="phone"
              placeholder="010-0000-0000"
              autoComplete="tel"
              maxLength={20}
              defaultValue={m.phone}
              required
              aria-invalid={!!errors.phone}
              aria-describedby={errors.phone ? 'phone-error' : undefined}
          />
          {fieldError('phone')}
        </label>

        {editing && (
            <>
              <label>
                새 비밀번호 (선택)

                <input
                    type="password"
                    name="password"
                    minLength={8}
                    maxLength={24}
                    autoComplete="new-password"
                    aria-invalid={!!errors.password}
                    aria-describedby={errors.password ? 'password-error' : undefined}
                />
                {fieldError('password')}
              </label>

              <label>
                비밀번호 확인

                <input
                    type="password"
                    name="passwordCheck"
                    minLength={8}
                    maxLength={24}
                    autoComplete="new-password"
                    aria-invalid={!!errors.passwordCheck}
                    aria-describedby={errors.passwordCheck ? 'passwordCheck-error' : undefined}
                />
                {fieldError('passwordCheck')}
              </label>
            </>
        )}
      </div>
  )
}

export default function MemberInsert({ returnTo }) {
  const go = useNavigate()
  const [error, setError] = useState('')
  const [pending, setPending] = useState(false)

  const { errors, validate, formProps, checks, verify, checking } = useMemberValidation('signup', setError)

  async function join(e) {
    e.preventDefault()

    const data = validate(e.currentTarget)
    if (!data) return
    setPending(true)

    try {
      await insertMember(data)

      go('/', { replace: true })
    } catch {
      setError(
          '회원가입을 완료하지 못했습니다. 입력 정보를 확인하고 다시 시도해 주세요.',
      )
    } finally {
      setPending(false)
    }
  }

  return (
      <div className="sl-auth-page sl-auth-signup">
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

        <h1>회원가입</h1>

        <form className="sl-auth-form" {...formProps} onSubmit={join}>
          <MemberFields errors={errors} checks={checks} verify={verify} />

          <Alert>{error}</Alert>

          <button
              type="submit"
              className="sl-auth-submit"
              disabled={pending || checking}
          >
            {pending ? '가입 중...' : '회원가입'}
          </button>
        </form>

        <div className="sl-auth-switch">
          <span>이미 회원이신가요?</span>
          <Link to={'/login?next=' + encodeURIComponent(returnTo)}>로그인</Link>
        </div>
      </div>
  )
}
