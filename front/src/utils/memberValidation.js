import { useRef, useState } from 'react'
import { fields, validPhone } from './commonValidation'
import { checkAvailability } from '../api/memberApi'

function memberErrors(data, mode, form) {
  const errors = {}
  if (mode !== 'edit' && !data.loginId) errors.loginId = '아이디를 입력해 주세요.'
  if (mode === 'login') {
    if (!data.password) errors.password = '비밀번호를 입력해 주세요.'
    return errors
  }

  if (mode !== 'edit' || data.password || data.passwordCheck) {
    if (!data.password.trim()) errors.password = '비밀번호를 입력해 주세요.'
    else if (data.password.length < 8 || data.password.length > 24)
      errors.password = '비밀번호는 8~24자로 입력해 주세요.'
    if (!data.passwordCheck) errors.passwordCheck = '비밀번호를 다시 입력해 주세요.'
    else if (data.password !== data.passwordCheck)
      errors.passwordCheck = '비밀번호가 일치하지 않습니다.'
  }
  if (!data.name) errors.name = '이름을 입력해 주세요.'
  if (!data.email) errors.email = '이메일을 입력해 주세요.'
  else if (form.elements.namedItem('email').validity.typeMismatch)
    errors.email = '올바른 이메일 주소를 입력해 주세요.'
  if (!validPhone(data.phone)) errors.phone = '연락처는 숫자 9~11자리로 입력해 주세요.'
  return errors
}

export function useMemberValidation(mode, setError, originalEmail) {
  const [errors, setErrors] = useState({})
  const touched = useRef(new Set())
  const [checks, setChecks] = useState({})
  const requests = useRef({})
  const editing = mode === 'edit'
  const requiredChecks = mode === 'login' ? [] : editing ? ['email'] : ['loginId', 'email']

  async function verify(input) {
    const { form, name } = input
    const data = fields(form)
    const value = data[name]
    const error = memberErrors(data, mode, form)[name]
    touched.current.add(name)
    setErrors(prev => ({ ...prev, [name]: error }))
    setError('')
    if (error) return input.focus()
    if (editing && value === originalEmail) return

    // 같은 값으로 되돌리더라도 이전 요청의 결과를 재사용하지 않는다.
    const request = Symbol()
    requests.current[name] = request
    setChecks(prev => ({ ...prev, [name]: { value, status: 'pending' } }))
    let status
    try {
      status = await checkAvailability(name, value, editing) ? 'available' : 'taken'
    } catch {
      status = 'failed'
    }
    if (requests.current[name] !== request) return
    if (input.value.trim() !== value) status = 'idle'
    setChecks(prev => ({ ...prev, [name]: { value, status } }))
  }

  function check(e) {
    if (e.target.tagName !== 'INPUT') return
    const form = e.currentTarget
    const { name, value } = e.target
    touched.current.add(name)
    if (e.type === 'change' && requiredChecks.includes(name)) {
      requests.current[name] = null
      const current = editing && value.trim() === originalEmail
      setChecks(prev => ({ ...prev, [name]: { status: current ? 'current' : 'idle' } }))
    }
    const next = memberErrors(fields(form), mode, form)
    for (const key of Object.keys(next)) {
      if (!touched.current.has(key)) delete next[key]
    }
    // 다른 필드를 편집해도 제출 시 표시한 중복확인 안내는 유지한다.
    for (const key of requiredChecks) {
      if (errors[key] && (key !== name || e.type === 'blur')) next[key] = errors[key]
    }
    setErrors(next)
    if (e.type === 'change') setError('')
  }

  function validate(form) {
    const data = fields(form)
    const next = memberErrors(data, mode, form)
    // 기존 이메일을 유지하면 확인을 생략하고, 변경한 값은 중복확인에 성공한 값과 일치해야 제출한다.
    for (const name of requiredChecks) {
      if (next[name] || (editing && data.email === originalEmail)) continue
      const result = checks[name]
      if (result?.value === data[name] && result.status === 'available') continue
      const label = name === 'loginId' ? '아이디' : '이메일'
      next[name] = result?.value === data[name] && result.status === 'taken'
        ? `이미 사용 중인 ${label}입니다.` : `${label} 중복확인을 진행해 주세요.`
    }
    touched.current = new Set(Object.keys(data))
    setErrors(next)
    setError('')
    const first = Array.from(form.elements).find(input => next[input.name])
    if (first) {
      first.focus()
      return null
    }
    return data
  }

  const checking = Object.values(checks).some(result => result.status === 'pending')
  return { errors, validate, checks, verify, checking, formProps: { noValidate: true, onChange: check, onBlur: check } }
}
