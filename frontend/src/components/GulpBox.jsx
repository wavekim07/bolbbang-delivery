import { useState } from 'react'
import { useNavigate } from 'react-router'
import { api } from '../api/client.js'

function todayKst() {
  return new Intl.DateTimeFormat('sv-SE', { timeZone: 'Asia/Seoul' }).format(new Date())
}

// S7 삼켜버린 영수증 (F11): 날짜 없이 기준일이 지난 약속을 다시 꺼내거나, 인사로 남기거나, 내 화면에서만 닫음
// - 퉤! 꺼내기 = 날짜 바꾸기 제안 (상대가 수락하면 다시 진행)
// - 인사로 남기기 = 끝내기 제안 (상대가 수락하면 끝, 기록은 남음)
// - 조용히 닫기 = 내 영수증함에서만 숨김 (상대 화면·이력은 그대로)
export default function GulpBox({ p, onChange, onSpit }) {
  const navigate = useNavigate()
  const [mode, setMode] = useState(null) // 'date' | 'close'
  const [date, setDate] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function run(fn, after) {
    setBusy(true)
    setError('')
    try {
      await fn()
      after()
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  function spit(e) {
    e.preventDefault()
    run(() => api(`/promises/${p.id}/proposals`, { body: { type: 'EXTEND', newDueDate: date, memo: '퉤! 다시 꺼냈어요' } }), () => {
      onSpit()
      setTimeout(onChange, 1300)
    })
  }

  return (
    <div className="box gulp-box">
      <b>날짜를 잡으면 다시 꺼낼 수 있어요</b>
      <p className="muted small">아래 버튼은 모두 상대에게 묻는 "제안"이에요. 조용히 닫기만 내 화면에서 바로 닫혀요.</p>

      {mode !== 'date' && (
        <button type="button" className="btn primary" disabled={busy} onClick={() => { setMode('date'); setError('') }}>
          날짜 잡고 퉤! 꺼내기
        </button>
      )}
      {mode === 'date' && (
        <form className="form gap-top" onSubmit={spit}>
          <label>언제 할까요?<input type="date" value={date} min={todayKst()} onChange={(e) => setDate(e.target.value)} required /></label>
          <div className="grid2">
            <button type="button" className="btn" onClick={() => setMode(null)}>그만두기</button>
            <button className="btn primary" disabled={busy || !date}>{busy ? '꺼내는 중…' : '퉤! 제안 보내기'}</button>
          </div>
        </form>
      )}

      <div className="grid2 gap-top">
        <button type="button" className="btn" disabled={busy}
          onClick={() => run(() => api(`/promises/${p.id}/proposals`, { body: { type: 'CLOSE', memo: '인사로 남길게요' } }), onChange)}>
          인사로 남기기
        </button>
        <button type="button" className={`btn ${mode === 'close' ? 'danger' : ''}`} disabled={busy}
          onClick={() => (mode === 'close'
            ? run(() => api(`/promises/${p.id}/hide`, { method: 'POST' }), () => navigate('/', { replace: true }))
            : setMode('close'))}>
          {mode === 'close' ? '정말 닫을까요?' : '조용히 닫기'}
        </button>
      </div>
      {mode === 'close' && <p className="muted small">내 영수증함에서만 사라지고 상대 화면에는 그대로 남아요. 상대에게 알리지 않고, 되돌릴 수 없어요.</p>}
      {error && <p className="warn small">{error}</p>}
    </div>
  )
}
