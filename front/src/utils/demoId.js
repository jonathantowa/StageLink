// 탭 안에서만 사용하는 시연 ID. 연동 시 응답의 십진 문자열을 그대로 사용합니다.
let current = 10000
export const nextId = () => String(++current)
