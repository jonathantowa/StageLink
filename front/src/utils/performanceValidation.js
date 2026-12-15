export function showError(d, shows, id) {
  if (!d.title || !d.slug || !d.organizer || !d.venueId)
    return '공연명, 식별 주소, 주최자와 공연장을 확인해 주세요.'
  if (shows.some((s) => s.id !== id && (s.slug || s.id) === d.slug))
    return '다른 공연에서 사용하는 식별 주소입니다.'
  if (+d.intermission > +d.minutes)
    return '인터미션은 공연 시간보다 길 수 없습니다.'
  if (d.poster && !/^https?:\/\//i.test(d.poster))
    return '포스터는 http 또는 https 주소를 사용해 주세요.'
  return ''
}
export function sessionError(d, sessions, id) {
  if (
    !(
      d.open < d.close &&
      d.close <= d.start &&
      d.open <= d.cancel &&
      d.cancel <= d.start &&
      d.start < d.end
    )
  )
    return '예매 시작·마감, 취소 마감과 공연 시작·종료 순서를 확인해 주세요.'
  if (sessions.some((t) => t.id !== id && t.start === d.start))
    return '이미 등록된 회차입니다.'
  if (!d.grade || !d.premium || d.grade === d.premium)
    return '두 등급의 이름을 다르게 입력해 주세요.'
  return ''
}
