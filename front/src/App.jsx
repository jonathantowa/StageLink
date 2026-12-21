import NoticeBoard from './community/NoticeBoard'
import { useState, useEffect, useMemo } from 'react'
import { Routes, Route, Navigate, useLocation } from 'react-router'
import Header from './common/Header'
import Navigation from './common/Navigation'
import AiChatbot from './ai/AiChatbot'
import { initialShows as catalog, initialVenues, selectPerformanceList, selectCategoryList, seatPreview } from './api/performanceApi'
import { demoMembers, restoreMember } from './api/memberApi'
import { lazy, Suspense } from 'react'
import Footer from './common/Footer'
import Loading from './common/Loading'
import MemberUpdate from './member/MemberUpdate'
import MemberDelete from './member/MemberDelete'
import './member/MemberAuth.css'
import { expireHolds } from './api/reservationApi'
import { ticketIdFor } from './api/demoTickets'
import { isOpen } from './api/transferApi'
import Main from './main/Main'
import PerformanceList from './performance/PerformanceList'
import PerformanceDetail from './performance/PerformanceDetail'
import ReservationInsert from './reservation/ReservationInsert'
import ReservationPayment from './payment/ReservationPayment'
import PaymentResult from './payment/PaymentResult'
import ReservationList from './reservation/ReservationList'
import ReservationDetail from './reservation/ReservationDetail'
import TicketList from './ticket/TicketList'
import TicketDetail from './ticket/TicketDetail'
import TicketPopup from './ticket/TicketPopup'
import EntryInsert from './entry/EntryInsert'
import EntryList from './entry/EntryList'
import EntryDetail from './entry/EntryDetail'
import TransferOrderDetail from './transfer/TransferOrderDetail'
import MemberDetail from './member/MemberDetail'
import NotificationList from './notification/NotificationList'
import { memberMenus } from './member/ComingSoon'
import MemberActivity from './community/MemberActivity'
import './member/Account.css'
import Login from './member/Login'
import MemberInsert from './member/MemberInsert'
import TransferList from './transfer/TransferList'
import TransferDetail from './transfer/TransferDetail'
import TransferInsert from './transfer/TransferInsert'
import TransferPayment from './payment/TransferPayment'
import SettlementAccount from './payment/SettlementAccount'
import SettlementList from './payment/SettlementList'
import TransferHistory from './transfer/TransferHistory'
import CancellationInsert from './cancellation/CancellationInsert'
import CancellationList from './cancellation/CancellationList'
import CancellationDetail from './cancellation/CancellationDetail'
const AiAnalysis = lazy(() => import('./ai/AiAnalysis'))
const AdminDashboard = lazy(() => import("./backoffice/admin/AdminDashboard"))
const OrganizerDashboard = lazy(() => import("./backoffice/organizer/OrganizerDashboard"))

// 판매 시연 매물도 원예매와 발급된 티켓을 참조한다.
const samples = [catalog[1], catalog[3], catalog[4], catalog[1], catalog[5]].map(
    (show, i) => {
      const session = show.sessions[1]
      const [date, time] = session.start.split('T')
      const seat = 'C열 ' + (i + 1) + '번'
      return {
        id: String(101 + i),
        memberId: i < 2 ? 'demo-1' : 'demo-99',
        showId: show.id,
        sessionId: session.id,
        date, time, seat,
        seats: [seat],
        amount: session.price,
        cancelAt: session.cancel,
        status: '예약완료',
      }
    },
)
const publicListings = samples.slice(2).map((b) => ({
  id: b.id,
  ticketId: ticketIdFor(b, b.seat),
  bookingId: b.id,
  showId: b.showId,
  date: b.date,
  time: b.time,
  seat: b.seat,
  matchingType: 'PUBLIC',
  status: '판매중',
  price: b.amount - 5000,
  total: b.amount - 5000,
  sellerId: b.memberId,
  sellerFee: 0,
  count: 0,
}))

export default function App() {
  const [members, setMembers] = useState(demoMembers)
  const [user, setUser] = useState(null)
  const [authReady, setAuthReady] = useState(false)
  const [authError, setAuthError] = useState('')

  // 새로고침 및 MVC 화면 진입 시 실제 서버 세션을 확인한다.
  useEffect(() => {
    let active = true
    function unauthorized() {
      if (active) setUser(null)
    }
    async function restoreSession() {
      try {
        const member = await restoreMember()
        if (active) setUser(member)
      } catch (error) {
        if (active && error.response?.status !== 401) {
          setAuthError('서버의 로그인 상태를 확인하지 못했습니다.')
        }
      } finally {
        if (active) setAuthReady(true)
      }
    }
    window.addEventListener('stagelink:unauthorized', unauthorized)
    restoreSession()
    return () => {
      active = false
      window.removeEventListener('stagelink:unauthorized', unauthorized)
    }
  }, [])
  const [venues, setVenues] = useState(initialVenues)
  const [shows, setShows] = useState(() => catalog.map((s) => ({ ...s, organizer: 'demo-' + s.organizer })))
  const [allBookings, saveBookings] = useState(samples)
  const [rawListings, saveListings] = useState(publicListings)

  const { pathname: p, search, hash } = useLocation()
  const operatorPage = /^\/(admin|organizer|entry)(\/|$)/i.test(p)
  // 운영 화면에서 승인하거나 판매 일정을 변경한 뒤 공개 목록을 다시 조회한다.
  const [performanceData, setPerformanceData] = useState({ shows: [], categories: [], loading: true, error: '' })
  useEffect(() => {
    if (operatorPage) return
    let active = true
    Promise.all([selectPerformanceList(), selectCategoryList().catch(() => [])])
        .then(([shows, categories]) => {
          if (active) setPerformanceData({ shows, categories, loading: false, error: '' })
        })
        .catch(() => {
          if (active) setPerformanceData({ shows: [], categories: [], loading: false, error: '공연 정보를 불러오지 못했습니다.' })
        })
    return () => { active = false }
  }, [operatorPage])
  useEffect(() => {
    function expire() {
      saveBookings(expireHolds)
      saveListings((rows) => {
        const due = (l) => l.status === '판매중' && !isOpen(l)
        return rows.some(due)
            ? rows.map((l) => due(l)
                ? { ...l, status: '만료', orderStatus: l.transferOrderId ? 'EXPIRED' : null }
                : l)
            : rows
      })
    }
    const timer = setInterval(expire, 1000)
    window.addEventListener('focus', expire)
    return () => {
      clearInterval(timer)
      window.removeEventListener('focus', expire)
    }
  }, [])
  const listings = rawListings.map((l) => ({
    ...l,
    mine: !!user && l.sellerId === user.id,
    purchased: !!user && l.buyerId === user.id,
  }))
  const bookings = allBookings.filter((b) => b.memberId === user?.id)
  function setBookings(rows) {
    saveBookings((previous) => [
      ...rows,
      ...previous.filter((b) => b.memberId !== user?.id),
    ])
  }
  function setListings(rows) {
    saveListings(rows.map(({ mine, purchased, ...item }) => item))
  }
  // API 공연 회차와 로컬 시연 회차를 구분한다.
  const previews = useMemo(() => performanceData.shows.map(seatPreview), [performanceData.shows])
  const props = {
    shows: [...shows, ...previews],
    setShows,
    user,
    setUser,
    bookings,
    setBookings,
    listings,
    setListings,
    members,
    setMembers,
    venues,
    setVenues,
    allBookings,
  }
  const published = props.shows.filter((s) => s.status === '공개')
  const [ticketsOpen, setTicketsOpen] = useState(false)
  useEffect(() => { setTicketsOpen(false) }, [p, search, hash, user?.id])
  // Spring에 등록된 공개 진입점으로 새로고침해도 주문 번호와 화면을 복원한다.
  const query = new URLSearchParams(search)
  const view = p === '/' ? query.get('view') : null
  const orderPage = ['reservations', 'payment'].includes(view)
  const paymentReturn = p === '/payment/success' || p === '/payment/fail'
  const orderId = query.get('reservation')
  const performanceListPage = view !== 'notices' && (p.startsWith('/seats/') || (p === '/' && !orderPage) || /^\/performances\/?$/.test(p))
  const demoPage = /^\/ai\/?$/i.test(p)
  const scrollKey = p === '/transfer/new' || p === '/transfer' ? p : p + search
  useEffect(() => {
    window.scrollTo(0, 0)
  }, [scrollKey])

  useEffect(() => {

    const titles = {
      '/': orderPage ? (view === 'payment' ? '결제 준비' : '내 예매') : '공연 예매와 티켓 양도',
      '/settlements': '정산 내역', '/settlements/account': '정산 계좌', '/transfer': '공식 티켓 양도',
      '/login': '로그인',
      '/payment/success': '결제 결과',
      '/payment/fail': '결제 결과',
      '/signup': '회원가입',
      '/member': '마이페이지',
      '/member/edit': '회원정보 수정',
      '/member/delete': '회원탈퇴',
      '/performances': '공연 조회 및 예매'
    }

    document.title = 'StageLink | ' + (
        titles[p] ?? (p.startsWith('/tickets/') ? '티켓 상세' : p === '/tickets' ? '보유 티켓' : null) ??
        (p.startsWith('/performances/')
            ? '공연 상세정보'
            : '공연 예매와 티켓 양도')
    )
  }, [p, search, orderPage, view])
  const operator = ['관리자', '주최자'].includes(user?.role)
  const admin = user?.role === '관리자'
  const authPage = p === '/login' || p === '/signup'
  // 로그인 성공 후 이동은 여기에서만 처리하고 외부 주소와 인증 화면은 제외한다.
  const next = authPage && new URLSearchParams(search).get('next')
  const returnTo = next && /^\/(?:[a-z]|[?#]|$)/i.test(next) &&
    !/[\\\u0000-\u001f]/.test(next) && !/^\/(login|signup)([/?#]|$)/i.test(next)
    ? next : '/'
  const adminPage = /^\/admin(\/|$)/i.test(p)
  const gated =
      !user &&
      (paymentReturn || orderPage || operatorPage || /^\/transfer\/[^/]+\/payment\/?$/i.test(p) || p.startsWith('/seats/') || /^\/(settlements|member|tickets|reservations|cancel|cancellations|transfer\/(new|history|orders))\b/i.test(
              p,
          ) ||
          /\/payment\/?$/i.test(p))
  return (
      <div
          className={authPage ? 'sl-site sl-auth-site' : 'sl-site'}
          data-view="auto"
      >
        {!authPage && <Header {...props} onTickets={() => setTicketsOpen(true)} />}
        {ticketsOpen && <TicketPopup user={user} onClose={() => setTicketsOpen(false)} />}

        <main
            className={
              authPage
                  ? 'sl-auth-main'
                  : operatorPage ? 'container sl-main backoffice-main' : 'container sl-main'
            }
        >
          {!authReady ? (
              <Loading>로그인 상태를 확인하고 있습니다.</Loading>
          ) : authError ? (
              <section className="panel">
                <p role="alert">{authError}</p>
                <button className="secondary" onClick={() => window.location.reload()}>다시 시도</button>
              </section>
          ) : user && authPage ? (
              <Navigate replace to={admin ? '/admin' : operator ? '/organizer' : returnTo} />
          ) : gated ? (
              <Navigate
                  replace
                  to={'/login?next=' + encodeURIComponent(p + search + hash)}
              />
          ) : (/^\/(organizer|entry)(\/|$)/i.test(p) && user?.role !== '주최자') || (adminPage && !admin) || (operatorPage && !operator) ? (
              <p className="panel">해당 화면에 접근할 권한이 없습니다.</p>
          ) : performanceListPage && performanceData.loading ? (
              <Loading>공연 정보를 불러오고 있습니다.</Loading>
          ) : performanceListPage && performanceData.error ? (
              <section className="panel">
                <p role="alert">{performanceData.error}</p>
                <button className="secondary" onClick={() => window.location.reload()}>다시 시도</button>
              </section>
          ) : (
              <Suspense fallback={<Loading />}>
                {demoPage && <p className="text-center small text-secondary">시연 화면 · 실제 예매, 결제 및 권리 이전은 이루어지지 않습니다.</p>}
                <Routes key={user?.id}>
                  <Route path="/organizer/*" element={<OrganizerDashboard key={user?.id} />} />
                  <Route path="/payment/success" element={<PaymentResult />} />
                  <Route path="/payment/fail" element={<PaymentResult />} />
                  <Route path="/" element={
                    view === 'notices' ? <NoticeBoard admin={admin}/> :
                    view === 'payment' ? <ReservationPayment key={orderId} id={orderId} shows={performanceData.shows} /> :
                    view === 'reservations' ? (orderId
                      ? <ReservationDetail key={orderId} id={orderId} shows={performanceData.shows} />
                      : <ReservationList shows={performanceData.shows} />)
                    : <Main shows={performanceData.shows} />
                  } />
                  <Route path="/performances" element={<PerformanceList shows={performanceData.shows} genres={performanceData.categories} />} />
                  <Route path="/performances/:id" element={<PerformanceDetail key={p} user={user} />} />
                  <Route
                      path="/seats/:id"
                      element={<ReservationInsert key={p + search} {...props} shows={published} />}
                  />
                  <Route
                      path="/payment"
                      element={<Navigate replace to={'/?view=payment&reservation=' + encodeURIComponent(orderId || '')} />}
                  />
                  <Route
                      path="/reservations"
                      element={<Navigate replace to="/?view=reservations" />}
                  />
                  <Route
                      path="/reservations/:id"
                      element={<Navigate replace to={'/?view=reservations&reservation=' + encodeURIComponent(p.split('/')[2])} />}
                  />
                  <Route path="/tickets" element={<TicketList key={user?.id} />} />
                  <Route
                      path="/tickets/:id"
                      element={<TicketDetail key={user?.id + p} paused={ticketsOpen} />}
                  />
                  <Route path="/entry/*" element={<OrganizerDashboard key={user?.id} entry />} />
                  <Route path="/login" element={<Login {...props} returnTo={returnTo} />} />
                  <Route path="/signup" element={<MemberInsert {...props} returnTo={returnTo} />} />
                  <Route path="/member" element={<MemberDetail user={user} />} />
                  <Route path="/member/notifications/reservations" element={<NotificationList key={p+user?.id} />} />
                  <Route path="/member/notifications/transfers" element={<NotificationList key={p+user?.id} transfer />} />
                  {memberMenus.filter(menu => !menu.ready).map(({ path, title }) => (
                      <Route key={path} path={path} element={path === '/member/notices' ? <Navigate replace to="/?view=notices"/> : <MemberActivity key={path+user?.id} path={path} title={title} catalog={performanceData} />} />
                  ))}
                  <Route path="/settlements" element={<SettlementList />} />
                  <Route path="/settlements/account" element={<SettlementAccount />} />
                  <Route path="/transfer" element={<TransferList {...props} />} />
                  <Route
                      path="/transfer/:id"
                      element={<TransferDetail key={p + user?.id} user={user} />}
                  />
                  <Route
                      path="/transfer/new"
                      element={<TransferInsert />}
                  />
                  <Route
                      path="/transfer/:id/payment"
                      element={<TransferPayment key={p} />}
                  />
                  <Route
                      path="/transfer/history"
                      element={<TransferHistory {...props} />}
                  />
                  <Route path="/transfer/orders/:id" element={<TransferOrderDetail {...props} />} />
                  <Route path="/cancel/:id" element={<CancellationInsert {...props} />} />
                  <Route path="/cancellations" element={<CancellationList {...props} />} />
                  <Route path="/cancellations/:id" element={<CancellationDetail {...props} />} />
                  <Route path="/ai" element={<AiAnalysis {...props} bookings={bookings.filter((b) => b.status === '예약완료')} />} />
                  <Route
                      path="/admin/*"
                      element={<AdminDashboard key={user?.id}/>}
                  />
                  <Route
                      path="/member/edit"
                      element={<MemberUpdate {...props} />}
                  />
                  <Route
                      path="/member/delete"
                      element={<MemberDelete {...props} />}
                  />
                  <Route path="*" element={<Navigate to="/" />} />
                </Routes>
              </Suspense>
          )}
        </main>

        {authPage ? (
            <footer className="sl-auth-footer">
              © StageLink
            </footer>
        ) : (
            <>
              <Footer operator={operator} admin={admin} />

              {!operatorPage && <Navigation />}

              {!p.includes('/seats') && !p.endsWith('/payment') && (
                  <AiChatbot />
              )}
            </>
        )}
      </div>
  )
}
