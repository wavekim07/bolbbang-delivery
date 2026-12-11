import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router'
import { api } from '../api/client.js'
import Squirrel from '../components/Squirrel.jsx'

// 한국 날짜 yyyy-mm-dd (날짜 고르기 최솟값)
function todayKst() {
  return new Intl.DateTimeFormat('sv-SE', { timeZone: 'Asia/Seoul' }).format(new Date())
}

// S4 발행 ② 내용 쓰기 (F3) + 장소 검색 (F4, 서버가 네이버 지역 검색을 대신 호출)
export default function IssueWritePage() {
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const direction = params.get('dir') === 'TAKE' ? 'TAKE' : 'GIVE'
  const templateId = params.get('template') ? Number(params.get('template')) : null
  const [form, setForm] = useState({ receiverName: '', content: '', dueDate: '', placeNote: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  // 장소 검색: idle → loading → done(결과) / error. 결과는 저장하지 않고 화면에만 보여 줌
  const [search, setSearch] = useState({ state: 'idle', places: [], message: '' })

  async function findPlace() {
    const q = form.placeNote.trim()
    if (!q) {
      setSearch({ state: 'error', places: [], message: '찾을 장소 이름을 먼저 적어 주세요' })
      return
    }
    setSearch({ state: 'loading', places: [], message: '' })
    try {
      const data = await api(`/places?q=${encodeURIComponent(q)}`)
      setSearch({ state: 'done', places: data.places, message: data.places.length ? '' : '검색 결과가 없어요. 메모로 적어도 돼요' })
    } catch (err) {
      setSearch({ state: 'error', places: [], message: err.message })
    }
  }

  function pickPlace(place) {
    setForm((f) => ({ ...f, placeNote: place.name.slice(0, 100) }))
    setSearch({ state: 'idle', places: [], message: '' })
  }

  // 템플릿을 골랐고 "내가 쏠게"면 기본 문장을 미리 채움 (받을게는 문장이 달라 비워 둠)
  useEffect(() => {
    if (!templateId || direction !== 'GIVE') return
    api('/templates')
      .then((list) => {
        const t = list.find((x) => x.id === templateId)
        if (t?.defaultText) setForm((f) => (f.content ? f : { ...f, content: t.defaultText }))
      })
      .catch(() => {})
  }, [templateId, direction])

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function submit(e) {
    e.preventDefault()
    setError('')
    setBusy(true)
    try {
      const p = await api('/promises', {
        body: { direction, templateId, ...form, receiverName: form.receiverName.trim(), content: form.content.trim(), placeNote: form.placeNote.trim() },
      })
      navigate(`/issue/done/${p.id}`, { replace: true })
    } catch (err) {
      setError(err.message)
      setBusy(false)
    }
  }

  return (
    <section className="page">
      <div className="home-head">
        <Squirrel pose="idle" size={64} />
        <h1>어떤 약속인가요?</h1>
      </div>
      <p className="muted">{direction === 'GIVE' ? '내가 쏠게' : '받을게'} · 다람쥐가 볼에 넣어 배달해요</p>

      <form className="form" onSubmit={submit}>
        <label>
          상대 이름
          <input name="receiverName" value={form.receiverName} onChange={change} maxLength={10} placeholder="예: 민수" required />
        </label>
        <label>
          한 줄 내용
          <input name="content" value={form.content} onChange={change} maxLength={100}
            placeholder={direction === 'GIVE' ? '예: 삼겹살 1회 쏜다' : '예: 커피 1잔 얻어먹기'} required />
          <span className="hint">{form.content.length}/100</span>
        </label>
        <label>
          📅 날짜 (선택)
          <input name="dueDate" type="date" value={form.dueDate} onChange={change} min={todayKst()} />
          <span className="hint">지금 안 정해도 돼요</span>
        </label>
        <label>
          📍 장소 (선택)
          <div className="row-input">
            <input name="placeNote" value={form.placeNote} onChange={change} maxLength={100} placeholder="예: 학교 앞 삼겹살"
              onKeyDown={(e) => { if (e.key === 'Enter') { e.preventDefault(); findPlace() } }} />
            <button type="button" className="mini" onClick={findPlace} disabled={search.state === 'loading'}>
              {search.state === 'loading' ? '찾는 중' : '검색'}
            </button>
          </div>
          {search.message && <span className={search.state === 'error' ? 'hint warn' : 'hint'}>{search.message}</span>}
          {search.places.length > 0 && (
            <div className="places">
              {search.places.map((pl, i) => (
                <button type="button" key={i} className="place" onClick={() => pickPlace(pl)}>
                  <b>{pl.name}</b>
                  <span>{pl.category}</span>
                  <span>{pl.roadAddress || pl.address}</span>
                </button>
              ))}
              <span className="hint">출처: 네이버 검색 · 고른 장소 이름만 메모로 저장해요 (고친 뒤 써도 돼요)</span>
            </div>
          )}
          {search.state === 'idle' && <span className="hint">이름을 적고 검색하면 네이버에서 찾아 드려요. 메모로만 적어도 돼요</span>}
        </label>
        {error && <p className="warn" role="alert">{error}</p>}
        <button className="btn primary" disabled={busy}>{busy ? '볼에 넣는 중…' : '다람쥐한테 맡기기'}</button>
      </form>
    </section>
  )
}
