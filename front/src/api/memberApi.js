import api, { refreshCsrf } from './axiosInstance'
import { inPeriod } from '../utils/commonValidation'
// 미구현 운영·양도 화면에만 사용하는 기존 시연 데이터
export const demoMembers = [
  {
    id: 'demo-1',
    loginId: 'stage',
    name: '김하늘',
    email: 'stage@example.com',
    phone: '010-0000-0001',
    role: '회원',
  },
  {
    id: 'demo-2',
    loginId: 'link',
    name: '박지우',
    email: 'link@example.com',
    phone: '010-0000-0002',
    role: '회원',
  },
  {
    id: 'demo-3',
    loginId: 'theater',
    name: '이서연',
    email: 'theater@example.com',
    phone: '010-0000-0003',
    role: '주최자',
    organization: '스테이지링크 기획',
    businessNumber: '0000000000',
    contactPhone: '02-000-0000',
    contactEmail: 'theater@example.com',
  },
  {
    id: 'demo-4',
    loginId: 'admin',
    name: '운영 관리자',
    email: 'admin@example.com',
    phone: '010-0000-0004',
    role: '관리자',
  },
]
export function restricted(member, action) {
  return member?.restrictions?.some(
    (r) =>
      !r.released &&
      (r.type === '전체' || r.type === action) &&
      inPeriod(r.start, r.end),
  )
}
// 서버 DTO를 기존 JSX의 표시 형식으로 변환한다.
function toMember(data) {
  return {
    ...data,
    id: data.memberId,
    name: data.memberName,
    role: { USER: '회원', ORGANIZER: '주최자', ADMIN: '관리자' }[data.role],
  }
}

function toRequest(data) {
  return {
    loginId: data.loginId,
    memberName: data.name,
    email: data.email,
    phone: data.phone,
    password: data.password || undefined,
  }
}

// 입력 형식은 React에서 검사하고, DB 등록 여부는 중복확인 API로 확인한다.
export async function checkAvailability(name, value, editing) {
  const path = name === 'loginId' ? '/members/check-login-id'
    : editing ? '/members/me/check-email' : '/members/check-email'
  const { data } = await api.get(path, { params: { [name]: value } })
  if (typeof data !== 'boolean') throw new Error('Invalid availability response')
  return data
}

export async function insertMember(data) {
  const response = await api.post('/members', toRequest(data))
  return toMember(response.data)
}

// 비회원은 공개 세션 조회만 하고 인증이 필요한 회원정보 조회를 생략한다.
export async function restoreMember() {
  const { data } = await api.get('/members/session')
  return data.authenticated === true ? selectMember() : null
}

export async function selectMember() {
  const response = await api.get('/members/me')
  return toMember(response.data)
}

export async function updateMember(data) {
  const response = await api.put('/members/me', toRequest(data))
  return toMember(response.data)
}

export async function loginMember(loginId, password) {
  await api.post('/members/login', new URLSearchParams({ loginId, password }), {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  })
  // 인증 성공으로 기존 토큰이 폐기된다. 실패해도 다음 변경 요청에서 재조회한다.
  await refreshCsrf().catch(() => null)
  return selectMember()
}

export async function logoutMember() {
  await api.post('/members/logout')
  await refreshCsrf().catch(() => null)
}
