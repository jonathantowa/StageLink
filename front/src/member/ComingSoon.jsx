import { Link } from 'react-router'

export const pendingMenus = [
  { group: '나의 활동', path: '/member/favorites', title: '찜한 공연', description: '찜한 공연을 한곳에서 확인할 수 있습니다.' },
  { group: '나의 활동', path: '/member/reviews', title: '작성한 후기', description: '관람한 공연에 남긴 후기를 모아 볼 수 있습니다.' },
  { group: '나의 활동', path: '/member/inquiries', title: '문의 내역', description: '접수한 문의와 답변을 확인할 수 있습니다.' },
  { group: '알림 관리', path: '/member/notifications/reservations', title: '예매 알림', description: '예매 확정과 취소 소식을 확인할 수 있습니다.' },
  { group: '알림 관리', path: '/member/notifications/transfers', title: '양도 알림', description: '양도 신청과 거래 결과를 확인할 수 있습니다.' },
  { group: '고객센터', path: '/member/notices', title: '공지사항', description: '서비스 변경 사항과 주요 소식을 확인할 수 있습니다.' },
  { group: '고객센터', path: '/member/faq', title: '자주 묻는 질문', description: '예매와 양도에 관한 질문과 답변을 확인할 수 있습니다.' },
  { group: '고객센터', path: '/member/contact', title: '1:1 문의', description: '이용 중 궁금한 사항을 문의할 수 있습니다.' },
]

export default function ComingSoon({ title, description }) {
  return (
    <div className="page sl-my">
      <h1>{title}</h1>
      <section className="panel">
        <h2>서비스 준비 중입니다</h2>
        <p>서비스가 시작되면 {description}</p>
        <Link className="secondary" to="/member">마이페이지로 돌아가기</Link>
      </section>
    </div>
  )
}
