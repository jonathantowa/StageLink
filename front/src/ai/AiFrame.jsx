import { useEffect, useRef, useState } from 'react'

const url = new URL('/recommend', import.meta.env.VITE_AI_BASE_URL || 'http://127.0.0.1:8000')

export default function AiFrame() {
  const [height,setHeight] = useState(650)
  const frame = useRef(null)
  const [state,setState] = useState('loading')
  useEffect(()=>{
    if (state === 'error') return
    function ready(event) {
      if (event.origin !== url.origin || event.source !== frame.current?.contentWindow) return
      if (event.data === 'ready') setState('ready')
      if (Number.isFinite(event.data?.height)) setHeight(Math.min(10000,Math.max(320,event.data.height)))
    }
    window.addEventListener('message',ready)
    const timer = setTimeout(()=>{if (state==='loading') setState('error')},7000)
    return ()=>{
      window.removeEventListener('message',ready)
      clearTimeout(timer)
    }
  },[state])
  return state==='error' ? <p role="alert">추천 서버에 연결되지 않았습니다. <button className="secondary" onClick={()=>setState('loading')}>다시 연결</button></p> :
    <iframe ref={frame} title="AI 공연 추천" src={url.href}
      onLoad={()=>frame.current?.contentWindow.postMessage('stagelink:check',url.origin)}
      style={{width:'100%',border:0,borderRadius:14,height}}/>
}
