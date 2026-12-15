import { money } from '../utils/format'
import { seatPrice } from '../api/reservationApi'

export default function ReservationSeat({
  grid, cols, session, taken, blocked, picked, limit, onPick,
}) {
  return (
    <div className="sl-map">
      <div
        className="seatmap"
        style={{ gridTemplateColumns: 'repeat(' + cols + ',minmax(30px,1fr))' }}
      >
        {grid.map((seat) => (
          <button
            key={seat}
            aria-pressed={picked.includes(seat)}
            disabled={
              taken.has(seat) || blocked(seat) ||
              (!picked.includes(seat) && picked.length >= limit)
            }
            title={taken.get(seat) || (blocked(seat) ? '선택 불가' : money(seatPrice(session, seat)))}
            className={picked.includes(seat) ? 'active' : ''}
            onClick={() => {
              onPick(picked.includes(seat)
                ? picked.filter((x) => x !== seat)
                : [...picked, seat])
            }}
          >
            {seat.replace('열 ', '').replace('번', '')}
          </button>
        ))}
      </div>
    </div>
  )
}
