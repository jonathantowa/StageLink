if (window.self !== window.top) document.body.classList.add('embedded')
const messages = document.querySelector('#messages')
if (messages) startConversation()

// 부모 화면과는 준비 상태와 닫기 요청만 주고받는다.
if (messages && window.parent !== window) {
  window.addEventListener('message', event => {
    if (event.source !== window.parent || event.data !== 'stagelink:check' || event.origin === 'null') return
    window.parent.postMessage('stagelink:ready', event.origin)
    document.onkeydown = e => {
      if (e.key === 'Escape') window.parent.postMessage('stagelink:close', event.origin)
    }
  })
}

function startConversation() {
  const form = document.querySelector('.agent form')
  const input = form.querySelector('textarea')
  const send = form.querySelector('button')
  // 자주 묻는 질문은 모델을 기다리지 않고 바로 안내한다.
  const topics = {
    '예매·취소': {
      '공연은 어떻게 예매하나요?': '‘예매’에서 공연을 찾고 날짜와 회차를 선택하세요. 좌석을 선택한 뒤 결제금액과 취소 기한을 확인하고 예매를 진행해 주세요.',
      '여러 장 중 한 장만 취소할 수 있나요?': '‘내 예매’에서 해당 예매를 열고 취소할 좌석만 선택하세요. 취소할 좌석 번호와 환불 예정액을 확인한 후 확정해 주세요.',
      '취소할 수 없는 티켓으로 표시돼요': '예매 상세에서 취소 마감과 티켓 상태를 확인해 주세요. 양도 등록 중이라면 먼저 철회 가능 여부를 확인하세요. 이미 양도가 완료된 티켓은 이전 소유자가 취소할 수 없어요.',
      '예매한 공연은 어디서 확인하나요?': '상단의 ‘내 예매’에서 예매 내역을 열고 공연을 선택해 주세요.',
      '취소하면 얼마를 돌려받나요?': '‘내 예매’에서 해당 공연을 선택하고 취소할 티켓을 지정해 주세요. 취소를 확정하기 전에 예상 환불액과 수수료를 확인할 수 있어요.'
    },
    '좌석 선점·결제': {
      '선택한 좌석을 바꾸고 싶어요': '예매 주문 화면에서 ‘좌석 선점 취소’를 선택한 뒤 다시 좌석을 선택하세요. 해제한 좌석은 다른 회원이 예매할 수 있어요.',
      '선점 시간이 지났어요': '‘내 예매’에서 예매 상태를 확인하세요. 선점이 만료됐다면 공연과 회차를 다시 열어 남아 있는 좌석을 선택해 주세요.',
      '결제했는데 화면이 멈췄어요': '중복 결제를 피하려면 먼저 ‘내 예매’를 확인하세요. 양도 구매라면 ‘양도 → 거래 내역’에서 주문 상태를 확인하세요. 결제 내역과 다르면 다시 결제하지 말고 주문 번호로 문의해 주세요.',
      '양도 결제는 언제까지 해야 하나요?': '구매 신청 후 최대 10분입니다. 양도 마감이 더 빠르면 그때 종료돼요. 양도 주문 상세의 남은 시간을 확인해 주세요.'
    },
    '양도 등록·철회': {
      '등록을 취소하고 싶어요': '‘양도 → 거래 내역’에서 판매 중인 티켓의 상세를 열고 ‘양도 철회’를 선택하세요. 거래 중이라면 현재 주문 상태를 먼저 확인해 주세요.',
      '마감까지 팔리지 않으면 자동 환불되나요?': '자동으로 환불되지 않아요. ‘내 예매’에서 취소 가능 기간과 예상 환불액을 확인해 주세요. 기다리는 동안 취소 수수료가 달라질 수 있어요.',
      '팔고 나서 기존 QR로 입장할 수 있나요?': '양도가 완료되면 티켓 소유권과 입장 권리가 구매자에게 넘어가요. 판매자의 기존 QR은 사용할 수 없어요.',
      '티켓을 양도하고 싶어요': '‘양도 → 양도 등록’에서 보유 티켓을 선택해 주세요. 특정 회원에게 보내려면 ‘지정 양도’를 이용하세요.',
      '받은 티켓을 다시 양도할 수 있나요?': '양도받은 티켓은 다시 양도할 수 없어요. 다른 보유 티켓의 양도 가능 여부는 ‘양도 등록’에서 확인해 주세요.',
    },
    '양도 구매·지정 양도': {
      '양도 티켓은 어디서 구매하나요?': '‘양도 → 양도 티켓 찾기’에서 공연과 좌석을 고르세요. 상세에서 수수료를 포함한 총액과 필수 안내를 확인하고 구매를 신청해 주세요.',
      '무료 양도도 결제가 필요한가요?': '총액이 0원인 무료 양도는 별도 결제 없이 신청 또는 수락 시 바로 이전돼요. 완료 후 ‘티켓’에서 확인하세요.',
      '지정 양도 요청은 어디서 받나요?': '‘양도 → 지정 양도’의 ‘받은 요청’에서 공연과 좌석을 확인하고 수락하거나 거절할 수 있어요.',
      '상대방이 거절하면 다시 등록할 수 있나요?': '거절로 거래가 종료되면 소유권은 그대로 유지돼요. 티켓 상태가 복구되고 양도 기한이 남았다면 다시 등록할 수 있어요.',
      '양도받은 티켓을 취소하고 싶어요': '단순 변심으로 취소하거나 다시 양도할 수 없어요. 주최 측 사정으로 공연이 취소된 경우에는 공연별 환불 안내를 확인해 주세요.'
    },
    '정산·거래 내역': {
      '판매 대금을 받을 계좌는 어디서 등록하나요?': '‘양도 → 계좌 관리’에서 정산 계좌를 등록해 주세요. 이 대화창에는 계좌번호를 입력하지 마세요.',
      '판매 대금이 아직 들어오지 않았어요': '‘양도 → 정산 내역’에서 해당 거래의 정산 상태와 금액을 확인하세요. 양도 완료와 지급 완료는 별도로 처리됩니다.',
      '취소한 거래가 사라졌어요': '‘양도 → 거래 내역 → 취소·만료’에서 이전 거래를 확인하세요. 같은 좌석을 다시 등록했다면 등록 번호로 구분할 수 있어요.'
    },
    '모바일 티켓·입장': {
      'QR이 만료됐어요': '저장한 이미지 대신 ‘티켓’에서 모바일 티켓을 다시 열고 새로 표시된 QR을 사용하세요. 이미 입장한 티켓은 다시 사용할 수 없어요.',
      '양도받은 티켓이 안 보여요': '‘양도 → 거래 내역’에서 양도 완료 여부를 확인하세요. 결제 대기 중이라면 아직 이전되지 않았어요. 완료된 경우 구매한 계정으로 ‘티켓’을 다시 열어 주세요.',
      '입장 QR은 어디에 있나요?': '상단의 ‘티켓’에서 관람할 공연의 모바일 티켓을 열어 주세요. 입장할 때는 화면에 표시되는 최신 QR을 보여 주세요.',
      '양도 등록 중에도 입장할 수 있나요?': '양도 등록 중에는 입장할 수 없어요. ‘양도 → 거래 내역’에서 등록 상태와 철회 가능 여부를 먼저 확인해 주세요.'
    }
  }
  let choices
  let topic = ''
  let previous = ''

  function bubble(text, mine = false) {
    const row = document.createElement('div')
    row.className = mine ? 'mine' : 'reply'
    const body = document.createElement('p')
    body.textContent = text
    row.append(body)
    messages.append(row)
    messages.scrollTop = messages.scrollHeight
    return row
  }

  function show(text, options) {
    form.hidden = false
    const row = bubble(text)
    choices = document.createElement('div')
    choices.className = topic ? 'options' : 'options topics'
    for (const [label, action] of Object.entries(options)) {
      const button = document.createElement('button')
      button.type = 'button'
      button.textContent = label
      button.onclick = () => {
        choices.remove()
        bubble(label, true)
        action()
        if (form.hidden) choices.querySelector('button')?.focus({ preventScroll: true })
      }
      choices.append(button)
    }
    row.append(choices)
    row.scrollIntoView({ block: 'start' })
  }

  function menu() {
    topic = previous = ''
    show('안녕하세요! 어떤 도움이 필요하세요?', {
      ...Object.fromEntries(Object.keys(topics).map(name => [name, () => select(name)])),
      '기타 · AI에게 직접 질문': direct
    })
  }

  function direct() {
    show('궁금한 내용을 입력해 주세요. AI가 답변하는 데 시간이 걸릴 수 있어요.', {
      '질문 목록으로': () => topic ? select(topic) : menu()
    })
    form.hidden = false
    input.focus()
    messages.scrollTop = messages.scrollHeight
  }

  function select(name) {
    topic = name
    previous = ''
    const options = {}
    for (const [question, answer] of Object.entries(topics[name])) {
      options[question] = () => {
        previous = question
        show(answer, followUp())
      }
    }
    show(name + '에 대해 무엇이 궁금하세요?', {
      ...options, '기타 · AI에게 직접 질문': direct, '처음으로': menu
    })
  }

  function followUp() {
    const related = Object.keys(topics[topic] || {}).filter(q => q !== previous).slice(0, 2)
    return {
      '해결됐어요': () => show('도움이 되어 기뻐요. 즐거운 관람 되세요!', { '새 질문하기': menu }),
      ...Object.fromEntries(related.map(q => [q, () => {
        previous = q
        show(topics[topic][q], followUp())
      }])),
      ...(topic ? { '같은 주제의 다른 질문': () => select(topic) } : {}),
      '기타 · AI에게 직접 질문': direct,
      '처음으로': menu
    }
  }

  function resizeInput() {
    input.style.height = 'auto'
    input.style.height = Math.min(input.scrollHeight, 96) + 'px'
  }
  input.oninput = resizeInput
  input.onkeydown = event => {
    if (event.key === 'Enter' && !event.shiftKey && !event.isComposing) {
      event.preventDefault()
      form.requestSubmit()
    }
  }
  form.onsubmit = async event => {
    event.preventDefault()
    const question = input.value.trim()
    if (!question || send.disabled || form.hidden) return
    if (location.protocol === 'file:') {
      bubble('직접 질문은 FastAPI에서 이용할 수 있어요. 아래 링크로 이동해 주세요.')
      const link = document.createElement('a')
      link.href = 'http://127.0.0.1:8000/ai-agent'
      link.textContent = 'AI 에이전트 열기'
      messages.append(link)
      messages.scrollTop = messages.scrollHeight
      return
    }
    choices.remove()
    bubble(question, true)
    input.value = ''
    resizeInput()
    form.hidden = false
    send.disabled = true
    const pending = bubble('답변을 준비하고 있어요…')
    const context = [topic, previous.slice(0, 100)].filter(Boolean).join(' / ')
    try {
      const response = await fetch('/api/ai-agent', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ question, context })
      })
      const data = await response.json()
      if (!response.ok || !data.answer) throw new Error(typeof data.detail === 'string' ? data.detail : '')
      previous = question
      show(data.answer, followUp())
      for (const item of data.shows || []) {
        const group = document.createElement('div')
        group.className = 'show-links'
        const title = document.createElement('b')
        title.textContent = item.title
        group.append(title)
        const id = encodeURIComponent(item.id)
        const add = (label, path) => {
          const link = document.createElement('a')
          link.textContent = label
          link.href = new URL(path, data.base)
          link.target = '_top'
          group.append(link)
        }
        add('상세보기', '/performances/' + id)
        if (item.session) add('예매하기', '/seats/' + id + '?session=' + encodeURIComponent(item.session))
        choices.before(group)
      }
    } catch (error) {
      show(error.message && /[가-힣]/.test(error.message) ? error.message : 'AI 서버에 연결할 수 없어요. 질문 목록을 이용해 주세요.', {
        '다시 입력하기': () => { direct(); input.value = question },
        '처음으로': menu
      })
    } finally {
      pending.remove()
      send.disabled = false
    }
  }
  menu()
}
