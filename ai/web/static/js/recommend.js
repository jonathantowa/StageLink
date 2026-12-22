const form = document.querySelector('#preferences')
const results = document.querySelector('#results')
const select = form.querySelector('select')
const input = form.querySelector('input')
const submit = form.querySelector('button')
const local = location.protocol === 'file:'

if (window.self !== window.top) {
  document.body.classList.add('embedded')
  window.addEventListener('message',event=>{
    if (event.source===parent && event.origin!=='null' && event.data==='stagelink:check')
      {
        parent.postMessage('ready',event.origin)
        new ResizeObserver(()=>parent.postMessage({height:document.querySelector('main').offsetHeight},event.origin))
          .observe(document.querySelector('main'))
      }
  })
}

function offline() {
  const link = document.createElement('a')
  link.href = 'http://127.0.0.1:8000/recommend'
  link.textContent = '공연 추천 페이지 열기 →'
  results.textContent = '실시간 공연 추천은 FastAPI와 StageLink 서버가 실행 중일 때 이용할 수 있습니다.'
  results.append(link)
}

form.onsubmit = async event=>{
  event.preventDefault()
  if (local) return offline()
  if (submit.disabled) return
  submit.disabled = true
  const genre = select.value
  results.textContent = '예매 가능한 공연을 찾고 있어요…'
  try {
    const response = await fetch('/api/recommend',{
      method:'POST',headers:{'Content-Type':'application/json'},
      body:JSON.stringify({genre,query:input.value.trim()})
    })
    const rows = await response.json()
    if (!response.ok) {
      results.textContent = response.status===503 ? rows.detail : '검색 조건을 확인해 주세요.'
      return
    }
    select.length = 1
    for (const name of rows.genres) select.add(new Option(name,name,false,name===genre))
    const suggestions = document.querySelector('.suggestions')
    suggestions.replaceChildren()
    if (rows.suggestions.length) suggestions.append('추천 검색어')
    for (const option of rows.suggestions) {
      const button = document.createElement('button')
      button.textContent = option.label
      button.setAttribute('aria-pressed',String(input.value.trim() === option.label))
      button.onclick = () => {
        if (submit.disabled) return
        select.value = ''
        input.value = option.label
        form.requestSubmit()
      }
      suggestions.append(button)
    }
    const status = document.createElement('small')
    results.replaceChildren(status)
    status.textContent = rows.source+' · '+(rows.items.length ? '공연을 선택해 예매하세요.' : '조건에 맞는 공연이 없습니다.')
    for (const item of rows.items) {
      const link = document.createElement('a')
      link.href = new URL('/performances/'+encodeURIComponent(item.id),rows.base)
      link.target = '_top'
      const title = document.createElement('b')
      title.textContent = item.title
      const venue = document.createElement('small')
      venue.textContent = item.category+' · '+item.venue
      const poster = document.createElement('img')
      poster.alt = ''
      if (item.poster) poster.src = new URL(item.poster,rows.base)
      poster.onerror = () => poster.removeAttribute('src')
      const badge = document.createElement('span')
      badge.textContent = '예매 중'
      const price = document.createElement('span')
      price.textContent = item.price == null ? '가격 확인' : item.price.toLocaleString('ko-KR')+'원부터'
      const period = document.createElement('small')
      period.textContent = item.period
      link.append(poster,badge,title,venue,price,period)
      results.append(link)
    }
  } catch {
    results.textContent = '공연 정보를 가져오지 못했습니다. 다시 시도해 주세요.'
  } finally {
    submit.disabled = false
  }
}
form.requestSubmit()
