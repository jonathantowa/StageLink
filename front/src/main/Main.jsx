import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import {
  ArrowLeft,
  ArrowRight,
  CalendarDays,
  ChevronRight,
  Crown,
  Drama,
  FerrisWheel,
  Image as GalleryImage,
  Landmark,
  MapPin,
  MicVocal,
  Music,
  Piano,
  Ticket,
  TrendingUp,
  UsersRound,
} from 'lucide-react'
import { categories } from '../api/performanceApi'

import PerformanceCard from '../common/PerformanceCard'
import { useData } from '../transfer/TransferUI'
import { Play, Pause, Sparkles, Repeat2 } from 'lucide-react'
const showUrl = (s) => '/performances/' + s.id
const genrePictograms = {
  뮤지컬: [Music, 'gold'],
  콘서트: [MicVocal, 'burgundy'],
  연극: [Drama, 'burgundy', true],
  '클래식·무용': [Piano, 'gold', true],
  '아동·가족': [UsersRound, 'teal'],
  전시: [GalleryImage, 'teal'],
  '축제·레저': [FerrisWheel, 'gold', true],
  공연장: [Landmark, 'teal'],
}

function GenrePictogram({ name }) {
  const [Pictogram, tone, hasSeparateFill] =
    genrePictograms[name] ?? genrePictograms.뮤지컬
  return (
    <span className={`sl-genre-icon sl-genre-icon--${tone}`} aria-hidden="true">
      {hasSeparateFill && <Pictogram className="sl-genre-fill" />}
      <Pictogram />
    </span>
  )
}

function BannerArtwork({ show }) {
  const [failed, setFailed] = useState('')
  if (show.bannerImage && failed !== show.bannerImage) return (
    <div className="sl-hero-art" aria-hidden="true">
      <img className="sl-ad-image" src={show.bannerImage} alt="" onError={()=>setFailed(show.bannerImage)}/>
    </div>
  )
  return (
    <div className="sl-hero-art" aria-hidden="true">
      <span className="sl-hero-orbit" />
      <strong>{show.artwork}</strong>
      <small>{show.subtitle}</small>
    </div>
  )
}

const campaign = show => show.bannerImage?.match(/\/banner\/(concert|musical|exhibition)\.png$/)?.[1]

function BannerPreview({ show, previous = false, onClick }) {
  const Arrow = previous ? ArrowLeft : ArrowRight
  return (
    <button
      className={`sl-hero-preview sl-hero-preview--${previous ? 'previous' : 'next'}`}
      type="button"
      aria-label={`${previous ? '이전' : '다음'} 배너 · ${show.title}`}
      style={{ '--show-light': show.colors[0], '--show-dark': show.colors[1] }}
      onClick={onClick}
    >
      {campaign(show) ? <img className="sl-campaign-preview" src={show.bannerImage} alt=""/> : <BannerArtwork show={show} />}
      <Arrow size={17} aria-hidden="true" />
      <span className="sl-hero-preview-title">{show.title}</span>
    </button>
  )
}

function SlideContent({show}) {
  const [failed,setFailed] = useState('')
  if (show.bannerImage?.includes('/banner/') && failed !== show.bannerImage) {
    const theme = campaign(show)
    if (theme) return <div className={'sl-campaign sl-campaign--' + theme}>
      <img src={show.bannerImage} alt="" onError={()=>setFailed(show.bannerImage)}/>
      <div>
        <span>{show.category}</span>
        <h2>{show.title}</h2>
        <p>{show.dates[0]} · {show.venue}</p>
        <strong>예매하기 →</strong>
      </div>
    </div>
    return <img className="sl-wide-banner" src={show.bannerImage} alt={show.title+' 예매하기'}
      onError={()=>setFailed(show.bannerImage)}/>
  }
  return <>
    <div className="sl-hero-story">
      <p>{show.category}</p>
      <h2>{show.title}</h2>
      <span className="sl-hero-date">{show.period} · {show.venue}</span>
      <span className="sl-hero-cta">공연 예매하기</span>
    </div>
    <BannerArtwork show={show}/>
  </>
}

function FeaturedShows({ slides }) {
  const [active, setActive] = useState(0)
  const [paused, setPaused] = useState(
    () => window.matchMedia('(prefers-reduced-motion: reduce)').matches,
  )
  const track = useRef(null)
  const gentleMotion = useRef(paused)

  function scrollTo(index) {
    const container = track.current
    container?.scrollTo({
      left: container.clientWidth * index,
      behavior: gentleMotion.current ? 'instant' : 'smooth',
    })
  }

  useEffect(() => {
    const preference = window.matchMedia('(prefers-reduced-motion: reduce)')
    const mediaChanged = (event) => {
      gentleMotion.current = event.matches
      if (event.matches) setPaused(true)
    }
    const visibilityChanged = () => {
      if (document.hidden) setPaused(true)
    }
    preference.addEventListener('change', mediaChanged)
    document.addEventListener('visibilitychange', visibilityChanged)
    return () => {
      preference.removeEventListener('change', mediaChanged)
      document.removeEventListener('visibilitychange', visibilityChanged)
    }
  }, [])

  useEffect(() => {
    if (paused || slides.length < 2) return
    const timer = window.setTimeout(
      () => scrollTo((active + 1) % slides.length),
      5000,
    )
    return () => window.clearTimeout(timer)
  }, [active, paused, slides.length])

  useEffect(() => {
    const container = track.current
    const observer = new ResizeObserver(() => {
      if (container.clientWidth) {
        const current = Number(container.dataset.active)
        container.scrollTo({
          left: current * container.clientWidth,
          behavior: 'instant',
        })
      }
    })
    observer.observe(container)
    return () => observer.disconnect()
  }, [])

  const move = (index) => {
    setPaused(true)
    scrollTo((index + slides.length) % slides.length)
  }
  const previousShow = slides[(active + slides.length - 1) % slides.length]
  const nextShow = slides[(active + 1) % slides.length]

  return (
    <section className="container sl-hero" aria-label="추천 공연·전시">
      <div
        className={
          slides.length > 1
            ? 'sl-hero-carousel sl-hero-carousel--with-previews'
            : 'sl-hero-carousel'
        }
      >
        <div
          className="sl-hero-track"
          ref={track}
          data-active={active}
          onTouchStart={() => setPaused(true)}
          onFocusCapture={() => setPaused(true)}
          onScroll={(event) => {
            const { clientWidth, scrollLeft } = event.currentTarget
            if (clientWidth)
              setActive(
                Math.min(
                  slides.length - 1,
                  Math.round(scrollLeft / clientWidth),
                ),
              )
          }}
        >
          {slides.map((show, index) => (
            <Link
              className="sl-hero-slide"
              key={show.bannerId || show.id}
              to={showUrl(show)}
              tabIndex={index === active ? 0 : -1}
              style={{
                '--show-light': show.colors[0],
                '--show-dark': show.colors[1],
              }}
            >
              <SlideContent show={show}/>
            </Link>
          ))}
        </div>
        {slides.length > 1 && (
          <>
            <BannerPreview
              show={previousShow}
              previous
              onClick={() => move(active - 1)}
            />
            <BannerPreview show={nextShow} onClick={() => move(active + 1)} />
          </>
        )}
        {slides.length > 1 && (
          <div className="sl-hero-controls">
            <div className="sl-slide-dots">
              {slides.map((show, index) => (
                <button
                  type="button"
                  key={show.bannerId || show.id}
                  aria-label={`${show.title} 배너 보기`}
                  aria-current={active === index ? 'true' : undefined}
                  onClick={() => move(index)}
                >
                  <span />
                </button>
              ))}
            </div>
            <span aria-label={`전체 ${slides.length}개 중 ${active + 1}번째`}>
              {String(active + 1).padStart(2, '0')} /{' '}
              {String(slides.length).padStart(2, '0')}
            </span>
            <button
              type="button"
              className="sl-icon-button sl-hero-arrow"
              aria-label="이전 배너"
              onClick={() => move(active - 1)}
            >
              <ArrowLeft size={16} />
            </button>
            <button
              type="button"
              className="sl-icon-button sl-hero-arrow"
              aria-label="다음 배너"
              onClick={() => move(active + 1)}
            >
              <ArrowRight size={16} />
            </button>
            <button
              type="button"
              className="sl-icon-button"
              aria-label={paused ? '배너 자동 재생' : '배너 자동 재생 정지'}
              onClick={() => setPaused(!paused)}
            >
              {paused ? <Play size={15} /> : <Pause size={15} />}
            </button>
          </div>
        )}
      </div>
    </section>
  )
}

export default function Main({ shows }) {
  const featured = ['midnight', 'winter', 'picnic', 'forest']
    .map((slug) => shows.find((s) => s.slug === slug))
    .filter(Boolean)
  const ordered = [...featured, ...shows.filter((s) => !featured.includes(s))]
  const {data: banners} = useData('/banners')
  const advertised = (banners || []).flatMap(b => {
    const show = shows.find(s => showUrl(s) === b.linkPath?.replace(/^\/performance\//,'/performances/'))
    return show ? [{...show, bannerId:b.bannerId, title:b.title, bannerImage:b.imagePath}] : []
  })
  const slides = advertised
  const {data: notices} = useData('/notices')
  const latest = notices?.reduce((best, n) => !best || Date.parse(n.publishedAt || n.createdAt) > Date.parse(best.publishedAt || best.createdAt) ? n : best, null)
  return (
    <div className="sl-home">
      {slides.length > 0 && (
        <FeaturedShows
          key={slides.map((s) => s.bannerId ? "banner-"+s.bannerId : s.id).join(',')}
          slides={slides}
        />
      )}
      <div className="container">
        <Link className="sl-home-notice" to={latest ? "/?view=notices&notice="+latest.noticeId : "/?view=notices"}>
          <span className="sl-home-notice-label">공지사항</span>
          <span className="sl-home-notice-title">{latest?.title || 'StageLink 공지사항 전체 보기'}</span>
          <ChevronRight size={16} aria-hidden="true" />
        </Link>
        <div className="sl-home-discovery">
          <nav className="sl-home-genres">
            {categories.map(({ name }) => (
              <Link
                key={name}
                to={
                  name === '공연장'
                    ? '/performances'
                    : '/performances?category=' + name
                }
              >
                <GenrePictogram name={name} />
                <span>{name}</span>
              </Link>
            ))}
          </nav>
          <nav className="quick">
            <Link to="/performances">
              <MapPin />
              지역별 공연
            </Link>
            <Link to="/transfer">
              <Repeat2 />
              티켓 양도
            </Link>
            <Link to="/ai">
              <Sparkles />
              AI 공연 추천
              <ChevronRight />
            </Link>
          </nav>
        </div>
        {['추천 공연', '전시 · 문화생활'].map((label, i) => (
          <section className="sl-home-section" key={label}>
            <div className="sl-section-heading">
              <h2>{label}</h2>
              <Link to={i ? '/performances?category=전시' : '/performances'}>
                전체 보기 <ChevronRight size={15} />
              </Link>
            </div>
            <div className="sl-home-rail">
              {ordered
                .filter((s) => (s.category === '전시') === Boolean(i))
                .slice(0, 5)
                .map((show) => (
                  <PerformanceCard key={show.id} show={show} />
                ))}
            </div>
          </section>
        ))}
      </div>
    </div>
  )
}
