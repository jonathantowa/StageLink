import { useState } from 'react'
import {
  Link,
  useNavigate,
  useParams,
  useSearchParams,
  useLocation,
} from 'react-router'
import { money } from '../utils/format'
import { Sparkles } from 'lucide-react'
import { answer } from '../api/aiApi'

export default function AiChatbot({
  shows,
  setShows,
  user,
  setUser,
  bookings,
  setBookings,
  listings,
  setListings,
}) {
  const go = useNavigate(),
    { id } = useParams(),
    [params] = useSearchParams()
  const [open, toggle] = useState(false),
    [text, set] = useState(
      '예매, 취소, 양도, 입장 중 궁금한 내용을 선택하세요.',
    )
  return (
    <aside className="help">
      {open && (
        <form
          className="panel chat"
          onSubmit={(e) => {
            e.preventDefault()
            set(answer(e.target.q.value))
            e.target.reset()
          }}
        >
          <h2>이용 안내 · 시연</h2>
          <p>{text}</p>
          {['예매', '취소', '양도', '입장'].map((q) => (
            <button
              type="button"
              className="secondary"
              key={q}
              onClick={() => set(answer(q))}
            >
              {q}
            </button>
          ))}
          <input name="q" placeholder="질문을 입력하세요" />
          <button className="primary">질문하기</button>
          <Link to="/ai" onClick={() => toggle(false)}>
            취소·양도 비교
          </Link>
        </form>
      )}
      <button onClick={() => toggle(!open)}>
        <Sparkles size={18} /> {open ? '닫기' : 'AI 이용 안내'}
      </button>
    </aside>
  )
}
