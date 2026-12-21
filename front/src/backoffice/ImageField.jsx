import { useEffect, useState } from 'react'

export function imageRequest(body, file) {
  const form = new FormData()
  form.append('data', new Blob([JSON.stringify(body)], {type:'application/json'}))
  if (file?.size) form.append('file',file)
  return form
}

export default function ImageField({current, banner=false}) {
  const [preview,setPreview] = useState('')
  const [error,setError] = useState('')
  useEffect(()=>()=>{if (preview) URL.revokeObjectURL(preview)},[preview])

  function change(e) {
    const input = e.target
    const file = input.files[0]
    const invalid = file && (!['image/jpeg','image/png'].includes(file.type) || !file.size || file.size>5*1024*1024)
    const message = invalid ? '5MB 이하의 JPG 또는 PNG 파일을 선택해 주세요.' : ''
    input.setCustomValidity(message)
    setError(message)
    setPreview(file && !invalid ? URL.createObjectURL(file) : '')
  }

  const src = preview || current
  const wide = banner && (preview || current?.startsWith('/uploads/banner/'))
  return <div className="ops-image-field">
    <label>{banner?'전용 배너 이미지 (선택)':'공연 포스터'}
      <input name="file" type="file" accept="image/jpeg,image/png" required={!banner && !current} onChange={change}/>
    </label>
    <small>JPG·PNG · 최대 5MB · 1,600만 화소 이하 · {banner?'1600 × 600':'900 × 1200'} 권장</small>
    {error && <p role="alert">{error}</p>}
    {src && <img key={src} className={wide?'ops-wide-preview':'ops-poster-preview'} src={src} alt="이미지 미리보기"/>}
  </div>
}
