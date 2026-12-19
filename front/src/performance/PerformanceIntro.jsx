export default function PerformanceIntro({ text = '' }) {
  return (text || '').split(/\r?\n/).map((line, index) => {
    const url = line.trim()
    if (!/^https:\/\/[^\s]+[.](?:png|jpe?g|webp|gif)(?:\?[^\s]*)?$/i.test(url)) {
      return line && <p key={index}>{line}</p>
    }
    return <img key={url + index} src={url} loading="lazy" referrerPolicy="no-referrer"
      alt="공연 상세 안내 이미지" style={{display:'block', maxWidth:'100%', height:'auto', margin:'0 auto'}} />
  })
}
