import { validPhone } from './commonValidation'
export function memberError(data, members, id) {
  if (!data.name || !data.loginId || !data.email)
    return '이름, 아이디와 이메일을 입력해 주세요.'
  const others = members.filter((m) => m.id !== id && !m.withdrawn)
  if (
    others.some((m) => m.loginId.toLowerCase() === data.loginId.toLowerCase())
  )
    return '이미 사용 중인 아이디입니다.'
  if (others.some((m) => m.email.toLowerCase() === data.email.toLowerCase()))
    return '이미 등록된 이메일입니다.'
  if (!validPhone(data.phone)) return '연락처는 숫자 9~11자리로 입력해 주세요.'
  if (data.password !== data.passwordCheck)
    return '비밀번호 확인이 일치하지 않습니다.'
  if (
    data.businessNumber &&
    (!data.organization || !validPhone(data.contactPhone))
  )
    return '주최자명과 담당 연락처를 확인해 주세요.'
  return ''
}
