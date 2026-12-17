// 좌석 식별·판매 상태는 API 기준이다. 도면상 좌표와 통로만 화면에서 계산한다.
const order = new Intl.Collator('ko', { numeric: true })
const wing = name => name.startsWith('좌측') ? -Number(name.slice(2))
  : name.startsWith('우측') ? Number(name.slice(2)) : 0

function position(venue, floor, zone, row, i, length, number) {
  let x = i - (length - 1) / 2
  let y = Number(row) || row.charCodeAt(0) - 64
  let accessible = false
  let segment = 0
  if (venue.startsWith('부산문화회관')) {
    const grand = venue.endsWith('대극장')
    const side = zone.charCodeAt(0) - 66
    accessible = zone === 'W'
    if (venue.endsWith('사랑채극장')) {
      if (accessible) {
        x += 14
        y = 9
      } else if (side) {
        x = side * (6 + y + (side < 0 ? length - i - 1 : i))
      }
      y = y * 1.6 - .014 * x * x
    } else if (venue.endsWith('챔버홀')) {
      if (zone === 'D' || zone === 'E') {
        x += (zone === 'D' ? -1 : 1) * 6.5
        y += 12
      } else x += accessible ? 12 : side * 12
      y *= 1.25
    } else {
      if (floor === '2') {
        x += (side - 1) * (grand ? 11 : 14)
        if (grand && y > 10) y++
      } else if (accessible) {
        x += Math.sign(x) * (grand ? 6 : 13)
        y = grand ? 20 : 11
      } else if (side) {
        x = side * (11 + (side < 0 ? length - i - 1 : i))
      }
      y = 1.3 * y - .006 * x * x
    }
  }
  if (venue === '경기아트센터 소극장') {
    if (zone === 'W') {
      accessible = true
      x += Math.sign(x) * 7
      y = 10
    } else if (zone !== 'B') {
      x += (zone === 'A' ? -1 : 1) * (floor === '1' ? 11 + y * .65 : 14)
      if (y === 10) {
        segment = i < 4 ? 1 : 2
        x = (zone === 'A' ? -17 : 17) + i % 4 - 1.5
        y += segment - 1
      }
    }
    y = y * 1.6 - x * x * .008
  }
  if (venue === '광주예술의전당 소극장') {
    if (zone === '가') {
      segment = i < y + 5 ? -1 : i >= length - y - 5 ? 1 : 0
      x += segment * 2
    } else if (zone === 'W') {
      accessible = true
      x += Math.sign(x) * 5
      y = 12
    } else {
      const side = '나다'.includes(zone) ? -1 : 1
      const edge = '나마'.includes(zone) ? 12 + y : 2
      x = side * (edge + (side < 0 ? length - i - 1 : i))
      y += 4
    }
    y = y * 1.55 - x * x * .009
  }
  if (venue === '대전예술의전당 아트홀') {
    if (y % 2 === 0) x = -x
    if (floor === '1' && zone === 'O') {
      const edge = y + 4
      segment = i < edge ? -1 : i >= length - edge ? 1 : 0
      x += segment * 2
    } else if (floor === '1' && 'ABC'.includes(zone)) {
      x += (zone.charCodeAt(0) - 66) * 18
      y += 7
    } else {
      const side = zone.charCodeAt(0) - (floor === '1' ? 70 : 67)
      x += side === 0 ? 0 : Math.sign(side) * (Math.abs(side) === 2 ? 24 : 14)
      if (floor === '1') {
        accessible = (zone === 'E' && number >= 125) || (zone === 'G' && number >= 121 && number <= 123)
        y += 16
      } else if (Math.abs(side) === 2) y -= 2
    }
    y = 1.25 * y - .005 * x * x
  }
  if (venue === '대전예술의전당 앙상블홀') {
    if (zone === 'O') {
      if (y % 2 === 0) x = -x
      segment = Math.sign(x)
      x += segment
    } else if (floor === '2') {
      const angle = (zone.charCodeAt(0) - 68.5) * .5 + x * .042 * (y === 1 ? 1 : -1)
      x = Math.sin(angle) * (23 + y * 1.5)
      y = Math.cos(angle) * (23 + y * 1.5)
    } else {
      const side = zone.charCodeAt(0) - 67
      if (y % 2 === 0) x = -x
      if (Math.abs(side) === 2) {
        const depth = y
        y = 5 + x * -Math.sign(side)
        x = Math.sign(side) * (20 + depth * 1.5)
      } else {
        if (zone === 'C' && y === 9) x += Math.sign(x) * 6
        x += side * 15
        y += 10
        y = y * 1.25 - x * x * .012
      }
    }
  }
  if (venue.startsWith('인천문화예술회관')) {
    const small = venue.endsWith('소공연장')
    x = number - (small ? 25 : floor === '1' ? 23.5 : 25.5)
    if (zone !== '중앙') x += Math.sign(x) * (zone.includes('중앙') ? 1 : 2)
    if (small) {
      if (zone === '중앙' && y <= 11) x += length % 2 ? 0 : .5
      if (row === 'L') accessible = number >= 34 && number <= 38
      if (y > 11) y += 1
    } else if (floor === '1') {
      accessible = (row === 'L' && zone === '중앙') || (row === 'U' && number >= 14 && number <= 33)
      if (row === 'L' && zone === '중앙') x = (i - 4.5) * 1.6
      if (y > 12) y += 1
    } else if (y > 4) y += 1
    y = 1.35 * y - x * x * (small ? .009 : .005)
  }
  if (venue === '세종체임버홀') {
    if (floor === '1' && row === '1') {
      accessible = number <= 5
      x = accessible ? (number - 3) * 1.55 - 8 : number - 13.5 + 4
    }
    if (row === 'C') {
      x = number <= 26 ? number - 13.5 : number <= 32 ? number - 39.5 : number - 25.5
      y = number <= 26 ? 29 : 30
    }
    if (row === 'L' || row === 'R') {
      x = row === 'L' ? -15 : 15
      y = number + [14,18,22,26].filter(n => number > n).length * .6 - 3
    }
  }
  if (venue === '세종M씨어터') {
    if (floor === '1') {
      if (zone === 'A') x = i - length - 10
      if (zone === 'C') x = i + 11
      if (zone === 'B' && y <= 8) y += .42
      accessible = row === '9' && zone !== 'B'
      if (y > 8.5) y += 1.5
    } else if (row === 'L' || row === 'R') {
      x = (row === 'L' ? -1 : 1) * (number > 10 ? 17 : 16)
      y = number > 10 ? number - 5 : number
    } else y += 11
  }
  if (venue === '세종대극장') {
    const zoneIndex = zone.charCodeAt(0) - 65
    if (floor === '1') {
      x += (zoneIndex - 2) * 14
      if (zone === 'A') x += (13 - length) / 2
      if (zone === 'E') x -= (13 - length) / 2
      if (zone === 'B' && y === 18) x = [0,2,4,5,6,7,8,9,10,11][i] - 19.5
      if (zone === 'B' && y === 19) x = [4,6,8,10,11][i] - 19.5
      if (zone === 'D' && y === 19) x = 8.5 + i * 2
      if (zone === 'E' && y === 19) x = 22 + i * 2
      accessible = (zone === 'B' && [205,206,215,216,217,218].includes(number)) ||
        (zone === 'D' && number >= 217) || (zone === 'E' && number >= 199)
    } else if (floor === '2') {
      const side = Math.sign(zoneIndex - 3)
      if (side) {
        const edge = [0,12,22,32][Math.abs(zoneIndex - 3)]
        x = side * (edge + (side < 0 ? length - i - 1 : i))
        if (y < 3 && Math.abs(zoneIndex - 3) === 1) x -= side * 5
        if (y === 19) {
          accessible = true
          x = side * (32 + 2 * (side < 0 ? length - i - 1 : i))
        }
      } else if (y === 6 || (y >= 8 && y !== 12)) {
        x += Math.sign(x) * (10 - length / 2)
      }
      y += (y > 2 ? 1 : 0) + (y > 7 ? 1 : 0)
    } else {
      const side = Math.sign(zoneIndex - 3.5)
      const edge = [1,13,22,31][Math.abs(zoneIndex - 3.5) - .5]
      x = side * (edge + (side < 0 ? length - i - 1 : i))
      y += (y > 7 ? 1 : 0) + (y > 14 ? 1 : 0)
    }
  }
  return { x, y, accessible, segment }
}

export function layoutSeats(inventory, venue) {
  const groups = new Map()
  for (const a of inventory.values()) {
    const key = [a.floorLabel, a.sectionName, a.rowLabel].join('/')
    if (!groups.has(key)) groups.set(key, [])
    groups.get(key).push(a)
  }
  const floors = new Map()
  for (const row of groups.values()) {
    row.sort((a,b) => order.compare(a.seatNumber,b.seatNumber))
    const { floorLabel: floor, sectionName: zone, rowLabel } = row[0]
    if (!floors.has(floor)) floors.set(floor, [])
    row.forEach((a,i) => {
      const pos = position(venue, floor, zone, rowLabel, i, row.length, Number(a.seatNumber))
      if (wing(zone)) pos.x += wing(zone) * 20
      floors.get(floor).push({ ...a, ...pos, group: row })
    })
  }
  return [...floors].sort(([a],[b]) => order.compare(a,b))
}

// 나머지 연산으로 특정 후보가 더 자주 뽑히지 않도록 초과 구간은 다시 추첨한다.
function randomIndex(size) {
  const value = new Uint32Array(1)
  const bound = Math.floor(2 ** 32 / size) * size
  do { crypto.getRandomValues(value) } while (value[0] >= bound)
  return value[0] % size
}

export function recommend(floors, count, available, gradeId, standing) {
  const candidates = []
  const eligible = a => a && a.gradeId === gradeId && !a.accessible && available(a)
  for (const [, seats] of floors) {
    for (let i = 0; i < seats.length; i++) {
      const a = seats[i]
      if (!eligible(a)) continue
      if (standing || count === 1) {
        candidates.push(a)
        continue
      }
      const b = seats[i + 1]
      if (!eligible(b) || b.group !== a.group || a.segment !== b.segment ||
          Number(b.seatNumber) !== Number(a.seatNumber) + 1 ||
          Math.hypot(a.x - b.x, a.y - b.y) > 1.3) continue
      // 같은 좌석이 두 연석 후보에 포함되지 않도록 짝을 지은 뒤 건너뛴다.
      candidates.push([a, b])
      i++
    }
  }
  if (!candidates.length || (standing && candidates.length < count)) return []
  const first = candidates.splice(randomIndex(candidates.length), 1)[0]
  if (count === 1) return [first]
  return standing ? [first, candidates[randomIndex(candidates.length)]] : first
}
