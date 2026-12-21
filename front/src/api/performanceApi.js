
import api from './axiosInstance'

export async function selectVenueSeats(performanceId, signal) {
  const { data } = await api.get('/performances/' + performanceId + '/venue/seats', { signal })
  if (!Array.isArray(data)) throw new Error('좌석도 응답 오류')
  return data
}

// 기준일 2026-11-05. source가 없는 항목은 수업용 창작 공연입니다.
// 가격·회차·좌석·잔여 수량은 시연용이며 실제 판매 정보가 아닙니다.
export const categories = [
  {
    name: '뮤지컬',
    icon: 'musical-notes-outline',
  },
  {
    name: '콘서트',
    icon: 'mic-outline',
  },
  {
    name: '연극',
    icon: 'people-outline',
  },
  {
    name: '클래식·무용',
    icon: 'musical-note-outline',
  },
  {
    name: '아동·가족',
    icon: 'happy-outline',
  },
  {
    name: '전시',
    icon: 'color-palette-outline',
  },
  {
    name: '축제·레저',
    icon: 'sparkles-outline',
  },
  {
    name: '공연장',
    icon: 'business-outline',
  },
]

const catalog = [
  {
    slug: 'long-take',
    title: '2026 공유 팬미팅',
    subtitle: 'THE LONG TAKE · IN SEOUL',
    category: '콘서트',
    region: '서울',
    venue: '연세대학교 대강당',
    dates: ['2026-11-28'],
    period: '2026.11.28',
    price: 99000,
    duration: '120분',
    age: '8세 이상',
    colors: ['#233B37', '#101F1B'],
    artwork: 'TAKE',
    tag: '이번 달의 만남',
    source: 'https://www.ticketlink.co.kr/help/notice/66295',
    description:
        '배우와 관객이 한 공간에서 이야기를 나누는 팬미팅. 늦가을, 연세대학교 대강당에서 특별한 하루를 만나보세요.',
  },
  {
    slug: 'midnight',
    title: '미드나잇 인 서울',
    subtitle: 'A MUSICAL LETTER TO THE NIGHT',
    category: '뮤지컬',
    region: '서울',
    venue: '스테이지링크 아트홀',
    dates: ['2026-11-14', '2026-11-15', '2026-11-21', '2026-11-22'],
    period: '2026.11.14 – 12.27',
    price: 85000,
    duration: '140분 · 인터미션 20분',
    age: '8세 이상',
    colors: ['#233C72', '#111A3A'],
    artwork: 'MIDNIGHT',
    tag: '에디터 추천',
    description:
        '마지막 지하철이 떠난 뒤 시작되는 세 사람의 이야기. 재즈 선율과 함께 서울의 밤을 여행하는 창작 뮤지컬입니다.',
  },
  {
    slug: 'chusa',
    title: '추사 김정희와 그의 동반자',
    subtitle: 'THE ART OF A LIFETIME',
    category: '전시',
    region: '서울',
    venue: '국립중앙박물관 서화실',
    dates: ['2026-11-07', '2026-11-08', '2026-11-14', '2026-11-21'],
    period: '2026.08.11 – 11.22',
    price: 0,
    duration: '자유 관람',
    age: '전체 관람',
    colors: ['#AA8E66', '#54432D'],
    artwork: '秋史',
    tag: '가을의 전시',
    source:
        'https://www.museum.go.kr/MUSEUM/contents/M0202010000.do?menuId=current&schM=list',
    description:
        '추사 김정희와 동반자들의 예술 세계를 만나는 테마전입니다. 전시명·기간·장소는 박물관 공개 목록을 참고했습니다.',
  },
  {
    slug: 'winter',
    title: '윈터 심포니',
    subtitle: 'AN EVENING WITH THE ORCHESTRA',
    category: '클래식·무용',
    region: '서울',
    venue: '스테이지링크 콘서트홀',
    dates: ['2026-11-20', '2026-11-21'],
    period: '2026.11.20 – 11.21',
    price: 65000,
    duration: '110분',
    age: '8세 이상',
    colors: ['#563C5D', '#241B36'],
    artwork: 'WINTER',
    tag: '깊어지는 선율',
    description:
        '차이코프스키와 브람스의 선율로 여는 겨울. 현악의 따뜻한 울림과 오케스트라의 풍성한 사운드를 즐겨보세요.',
  },
  {
    slug: 'letter',
    title: '너에게 남긴 편지',
    subtitle: 'A SMALL STORY, A LONG MEMORY',
    category: '연극',
    region: '서울',
    venue: '대학로 작은무대',
    dates: ['2026-11-07', '2026-11-14', '2026-11-21'],
    period: '2026.11.07 – 12.20',
    price: 45000,
    duration: '90분',
    age: '14세 이상',
    colors: ['#BD614B', '#6D302D'],
    artwork: 'LETTER',
    tag: '대학로 산책',
    description:
        '오래된 우편함에서 발견한 한 장의 편지. 서로 다른 시간을 살아온 이웃들이 무대 위에서 다시 만납니다.',
  },
  {
    slug: 'forest',
    title: '반짝이는 숲의 우체국',
    subtitle: 'A LITTLE ADVENTURE FOR EVERYONE',
    category: '아동·가족',
    region: '경기',
    venue: '별빛 어린이극장',
    dates: ['2026-11-08', '2026-11-15', '2026-11-22'],
    period: '2026.11.08 – 12.06',
    price: 30000,
    duration: '60분',
    age: '36개월 이상',
    colors: ['#4F8B76', '#254D45'],
    artwork: 'FOREST',
    tag: '함께 보는 공연',
    description:
        '길을 잃은 별에게 편지를 배달하는 작은 토끼의 모험. 노래와 참여로 함께 완성하는 가족 공연입니다.',
  },
  {
    slug: 'picnic',
    title: '어텀 가든 페스티벌',
    subtitle: 'SLOW DAYS, GOOD MUSIC',
    category: '축제·레저',
    region: '부산',
    venue: '가든 파크 야외무대',
    dates: ['2026-11-14', '2026-11-15'],
    period: '2026.11.14 – 11.15',
    price: 55000,
    duration: '13:00 – 20:00',
    age: '전체 관람',
    colors: ['#B2753C', '#684124'],
    artwork: 'GARDEN',
    tag: '주말의 발견',
    description:
        '가을 정원에서 만나는 어쿠스틱 라이브와 로컬 푸드. 돗자리 위에서 여유로운 주말을 보내세요.',
  },
  {
    slug: 'dunhuang',
    title: '천년의 봉인을 열다',
    subtitle: 'DUNHUANG · A THOUSAND YEARS',
    category: '전시',
    region: '서울',
    venue: '국립중앙박물관 중앙아시아실',
    dates: ['2026-11-07', '2026-11-14', '2026-11-21'],
    period: '2026.10.23 – 2027.01.24',
    price: 0,
    duration: '자유 관람',
    age: '전체 관람',
    colors: ['#925A40', '#382D2B'],
    artwork: '千年',
    tag: '시간을 만나다',
    source:
        'https://www.museum.go.kr/MUSEUM/contents/M0202010000.do?menuId=current&schM=list',
    description:
        '돈황 불교 사경 소장품 특별공개. 오랜 시간을 건너온 기록을 가까이에서 만나는 전시입니다.',
  },
]

export const shows = catalog.map((show, i) => {
  const dates = [14, 21, 28].map((n) =>
      new Date(Date.now() + (n + i) * 86400000).toISOString().slice(0, 10),
  )

  return {
    ...show,
    id: String(i + 1),
    dates,
    period: dates[0] + ' – ' + dates[2],
  }
})

export const initialVenues = shows.map((s) => ({
  id: s.id,
  name: s.venue,
  region: s.region,
  rows: 6,
  cols: 10,
  blocked: [],
}))

export function withSessions(show, rows) {
  const sessions = [...rows].sort((a, b) => a.start.localeCompare(b.start))
  const dates = [...new Set(sessions.map((t) => t.start.slice(0, 10)))]

  return {
    ...show,
    sessions,
    dates,
    period: dates.length
        ? dates[0] + (dates.length > 1 ? ' – ' + dates.at(-1) : '')
        : '회차 준비 중',
    price: sessions.length ? Math.min(...sessions.map((t) => t.price)) : 0,
  }
}

export const initialShows = shows.map((s) =>
    withSessions(
        { ...s, id: 'demo-' + s.id, organizer: '3', venueId: s.id, status: '공개' },
        s.dates.flatMap((date, day) =>
            ['14:00', '19:30'].map((time, slot) => ({
              id: String(Number(s.id) * 100 + day * 2 + slot + 1),
              start: date + 'T' + time,
              end: date + 'T' + (time === '14:00' ? '17:00' : '22:30'),
              open: '2020-01-01T00:00',
              close: date + 'T' + time,
              cancel: date + 'T' + time,
              status: '판매중',
              limit: 2,
              grade: '일반',
              premium: 'VIP',
              topRows: 2,
              price: s.price,
              topPrice: s.price ? s.price + 10000 : 0,
              blocked: [
                'A열 2번',
                'A열 3번',
                'B열 7번',
                'C열 5번',
                'D열 4번',
                'F열 9번',
              ],
            })),
        ),
    ),
)

// ==================================================
// 14회차 실제 공연 조회 API
// 기존 시연용 데이터는 후속 업무 전환까지 유지한다.
// ==================================================

// 카테고리 전체 조회
export async function selectCategoryList() {
  const { data } = await api.get('/performances/categories')

  return data.map((c) => ({
    ...c,
    name: c.categoryName,
  }))
}

// 공개 공연 전체 조회
export async function selectPerformanceList() {
  const { data } = await api.get('/performances')

  const rank = (s) => s.sessions.some(isBookingOpen) ? 0 : s.sessions.some(isBookingUpcoming) ? 1 : 2
  return data.map(toPerformance).sort((a, b) =>
    rank(a) - rank(b) ||
    Number(Boolean(b.poster)) - Number(Boolean(a.poster)) ||
    (a.dates[0] || '9999').localeCompare(b.dates[0] || '9999') ||
    a.title.localeCompare(b.title, 'ko'),
  )
}

// 공개 공연 상세 조회
export async function selectPerformance(performanceId) {
  const { data } = await api.get(
      '/performances/' + encodeURIComponent(performanceId),
  )

  return toPerformance(data)
}

// 서버의 UTC 일시는 유지하고 화면에서 한국 시간으로 표시한다.
const seoulTime = new Intl.DateTimeFormat('sv-SE', {
    timeZone: 'Asia/Seoul',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hourCycle: 'h23',
})

export function formatPerformanceTime(value) {
  return seoulTime.format(new Date(value))
}

// 예매 기간 진행 여부
export function isBookingOpen(session) {
  const now = Date.now()

  return (
      session.status === 'OPEN' &&
      Date.parse(session.open) <= now &&
      now < Date.parse(session.close)
  )
}

// 예매 오픈 예정 여부
export function isBookingUpcoming(session) {
  return (
      session.status === 'OPEN' &&
      Date.now() < Date.parse(session.open)
  )
}

// 지역 코드 표시명
export const regionNames = {
  SEOUL: '서울',
  GYEONGGI: '경기',
  INCHEON: '인천',
  BUSAN: '부산',
  DAEGU: '대구',
  DAEJEON: '대전',
  GWANGJU: '광주',
  ULSAN: '울산',
  SEJONG: '세종',
  GANGWON: '강원',
  CHUNGNAM: '충남',
  JEONNAM: '전남',
  JEONBUK: '전북',
  JEJU: '제주',
}

// 서버 PerformanceDTO를 기존 React 화면의 표시 형식으로 변환한다.
function toPerformance(data) {
  const sessions = data.sessions.map((t) => ({
    id: t.sessionId,
    start: t.startsAt,
    end: t.endsAt,
    open: t.bookingOpensAt,
    close: t.bookingClosesAt,
    cancel: t.cancelClosesAt,
    limit: t.maxTicketsPerMember,
    minBaseAmount: t.minBaseAmount,
    status: t.status,
  }))

  const dates = [
    ...new Set(
        sessions.map((t) =>
            formatPerformanceTime(t.start).slice(0, 10),
        ),
    ),
  ].sort()

  const age = data.minAgeMonths
  const design = catalog.find((s) => s.slug === data.slug)
  const theme = design || catalog.find((s) => s.category === data.categoryName)

  const duration =
      data.runningMinutes == null
          ? '관람시간 미정'
          : data.runningMinutes +
          '분' +
          (data.intermissionMinutes
              ? ' · 인터미션 ' + data.intermissionMinutes + '분'
              : '')

  return {
    ...data,
    id: data.performanceId,
    category: data.categoryName,
    venue: data.venue.venueName,
    sameDayFree: data.sameDayFree,
    cancellationFees: data.cancellationFees,
    transferLimit: data.transferLimit,
    venueInfo: data.venue,
    venueId: data.venue.venueId,
    region:
        regionNames[data.venue.regionCode] ||
        data.venue.regionCode,
    sessions,
    dates,
    period: dates.length
        ? dates[0] + (dates.length > 1 ? ' – ' + dates.at(-1) : '')
        : '회차 준비 중',
    duration,
    age:
        age == null
            ? '관람 연령 미정'
            : age === 0
                ? '전체 관람'
                : age % 12 === 0
                    ? age / 12 + '세 이상'
                    : age + '개월 이상',
    cast: data.castDescription,

    // 초기 데이터의 개발용 포스터 대신 기존 CSS 포스터를 사용한다.
    poster: data.posterPath?.startsWith('/dev-assets/')
        ? null
        : data.posterPath,

    colors: theme?.colors || ['#233C72', '#111A3A'],
    artwork: design?.artwork || data.subtitle?.split(' ')[0] || data.categoryName,
    demoPrice: theme?.price ?? 45000,

    tag: sessions.some(isBookingOpen)
        ? '예매 기간 진행 중'
        : sessions.some(isBookingUpcoming)
            ? '예매 오픈 예정'
            : sessions.length &&
            sessions.every((t) => t.status === 'COMPLETED')
                ? '공연 종료'
                : '공연 정보',
  }
}

// 좌석 API 연동 전까지 기존 시연 화면에서만 사용하는 로컬 사본이다.
export function previewSession(show, t) {
  const local = (value) => formatPerformanceTime(value).replace(' ', 'T')
  return {
    id: 'preview-' + t.id,
    start: local(t.start),
    end: local(t.end),
    open: local(t.open),
    close: local(t.close),
    cancel: local(t.cancel),
    limit: t.limit,
    status: t.status === 'OPEN' ? '판매중' : '마감',
    grade: '일반',
    premium: 'VIP',
    topRows: 2,
    price: show.demoPrice,
    topPrice: show.demoPrice ? show.demoPrice + 10000 : 0,
    blocked: [],
  }
}

export function seatPreview(show) {
  return withSessions(
    { ...show, venueId: 'preview-' + show.venueId, status: '공개' },
    show.sessions.map((t) => previewSession(show, t)),
  )
}
