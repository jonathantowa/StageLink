import { nextId } from '../utils/demoId'
import { inPeriod } from '../utils/commonValidation'
export const examples = [
  {
    id: '1',
    loginId: 'stage',
    name: '김하늘',
    email: 'stage@example.com',
    phone: '010-0000-0001',
    role: '회원',
  },
  {
    id: '2',
    loginId: 'link',
    name: '박지우',
    email: 'link@example.com',
    phone: '010-0000-0002',
    role: '회원',
  },
  {
    id: '3',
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
    id: '4',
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
// 시연 계정만 메모리에 유지하며, 비밀번호를 회원 정보에 포함하지 않습니다.
export function profile(data, original) {
  const { password, passwordCheck, ...info } = data
  return {
    ...original,
    ...info,
    id: original?.id ?? nextId(),
    role: original?.role ?? '회원',
  }
}
