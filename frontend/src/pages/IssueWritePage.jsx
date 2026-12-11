import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router'
import { api } from '../api/client.js'
import Squirrel from '../components/Squirrel.jsx'

// 한국 날짜 yyyy-mm-dd (날짜 고르기 최솟값)
function todayKst() {
  return new Intl.DateTimeFormat('sv-SE', { timeZone: 'Asia/Seoul' }).format(new Date())
}

// S4 발행 ② 내용 쓰기 (F3). 장소 검색(F4)은 네이버 키를 넣은 뒤 연결
export default function IssueWritePage() {
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const direction = params.get('dir') === 'TAKE' ? 'TAKE' : 'GIVE'
  const templateId = params.get('template') ? Number(params.get('template')) : null
  const [form, setForm] = useState({ receiverName: '', content: '', dueDate: '', placeNote: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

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
            <input name="placeNote" value={form.placeNote} onChange={change} maxLength={100} placeholder="예: 학교 앞 삼겹살" />
            <button type="button" className="mini" disabled title="네이버 지역 검색은 곧 연결돼요">검색</button>
          </div>
          <span className="hint">장소 검색은 곧 열려요. 지금은 메모로 적어 주세요</span>
        </label>
        {error && <p className="warn" role="alert">{error}</p>}
        <button className="btn primary" disabled={busy}>{busy ? '볼에 넣는 중…' : '다람쥐한테 맡기기'}</button>
      </form>
    </section>
  )
}
