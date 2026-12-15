import { inPeriod, timestamp } from './commonValidation'
import { samplePolicy } from '../api/cancellationApi'
import { restricted } from '../api/memberApi'
export function transferError(b, policy = samplePolicy, user) {
  if (!b || b.status !== '예약완료') return '사용할 수 있는 티켓이 아닙니다.'
  if (!user || b.memberId !== user.id) return '본인이 보유한 티켓만 양도할 수 있습니다.'
  if (restricted(user, '양도')) return '양도가 제한된 회원입니다.'
  if ((b.count || 0) >= policy.count || (!policy.free && !policy.paid))
    return '양도 정책 또는 횟수 제한에 해당합니다.'
  if (
    !inPeriod(policy.start, policy.end) ||
    timestamp(b.date + 'T' + b.time) <= Date.now()
  )
    return '양도 가능 기간이 아닙니다.'
  return ''
}
export function listingError(price, cap, email, user, policy, members) {
  if (!Number.isSafeInteger(price) || price < 0 || price > cap)
    return '등록 금액을 확인해 주세요.'
  if (price === 0 ? !policy.free : !policy.paid)
    return '허용되지 않는 양도 금액입니다.'
  if (price < policy.sellerFee) return '판매자 수수료보다 낮은 금액입니다.'
  if (email && !policy.designated) return '지정 양도를 허용하지 않습니다.'
  if (email === user.email.toLowerCase()) return '본인을 지정할 수 없습니다.'
  if (email && !members.some((m) => m.email?.toLowerCase() === email))
    return '가입된 회원 이메일을 확인해 주세요.'
  return ''
}
