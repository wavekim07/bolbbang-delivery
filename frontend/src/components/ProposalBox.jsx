import { useState } from 'react'
import { api } from '../api/client.js'
import { proposalText } from './proposalText.js'

// 지켰어요는 누르면 바로 끝나는 게 아니라 상대에게 알리는 단계라서 버튼은 "지켰다고 알리기" (12-11 파도김 결정, 완료 상태 이름은 "지켰어요" 유지)
const LABEL = { DONE: '지켰다고 알리기', EXTEND: '날짜 바꾸기', CLOSE: '끝내기' }
const SEND = { DONE: '상대에게 지켰다고 알리기', EXTEND: '"날짜 바꾸기" 제안 보내기', CLOSE: '"끝내기" 제안 보내기' }
const HINT = {
  DONE: '약속을 지켰다고 상대에게 확인받아요.',
  EXTEND: '새 날짜를 골라 상대에게 물어봐요.',
  CLOSE: '이번 약속은 없던 걸로 하자고 물어봐요. 기록은 남아요.',
}
const MEMO = ['미안, 다음엔 꼭!', '맛있었어 고마워', '그 주는 바빠서…']

function todayKst() {
  return new Intl.DateTimeFormat('sv-SE', { timeZone: 'Asia/Seoul' }).format(new Date())
}

// S6 제안 영역 (F10): 기다리는 제안 카드 또는 새 제안 만들기. 모든 변경은 상대 수락이 있어야 반영
export default function ProposalBox({ p, onChange }) {
  const [type, setType] = useState(null)
  const [newDueDate, setNewDueDate] = useState('')
  const [memo, setMemo] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function run(fn) {
    setBusy(true)
    setError('')
    try {
      await fn()
      setType(null)
      setMemo('')
      setNewDueDate('')
      onChange()
    } catch (e) {
      // 다른 화면에서 먼저 처리된 경우: 최신 상태를 다시 불러오고 알려 줌 (12-11 GPT 검토)
      if (e.status === 409) {
        onChange()
        setError(`${e.message} · 최신 상태를 불러왔어요`)
      } else {
        setError(e.message)
      }
    } finally {
      setBusy(false)
    }
  }

  const w = p.waiting
  if (w) {
    // 퉁치기 제안은 짝 영수증에 걸려 있을 수 있어서 제안이 걸린 영수증 번호(promiseId)로 답함
    const base = `/promises/${w.promiseId ?? p.id}/proposals/${w.id}`
    return (
      <div className="box waiting">
        <b>⏳ {w.mine ? '내 제안' : `${w.proposerName}님의 제안`}: "{proposalText(w)}"</b>
        {w.memo && <p className="quote">“{w.memo}”</p>}
        {w.type === 'SETTLE' && <p className="muted small">수락하면 두 영수증이 모두 “퉁침”으로 끝나요.</p>}
        {w.mine ? (
          <>
            <p className="muted small">{p.other}님의 답을 기다려요. 받는 사람은 앱이나 받은 링크에서 답할 수 있어요.</p>
            <button type="button" className="btn ghost" disabled={busy} onClick={() => run(() => api(`${base}/withdraw`, { method: 'POST' }))}>제안 철회</button>
          </>
        ) : (
          <div className="grid2 gap-top">
            <button type="button" className="btn primary" disabled={busy} onClick={() => run(() => api(`${base}/approve`, { method: 'POST' }))}>수락</button>
            <button type="button" className="btn" disabled={busy} onClick={() => run(() => api(`${base}/reject`, { method: 'POST' }))}>거절</button>
          </div>
        )}
        {error && <p className="warn">{error}</p>}
      </div>
    )
  }

  if (!p.canPropose) return null

  return (
    <div className="box">
      <b>약속을 바꾸려면</b>
      <p className="muted small">모든 버튼은 "제안"이고 상대가 수락해야 바뀌어요.</p>
      <div className="grid3">
        {Object.keys(LABEL).map((t) => (
          <button type="button" key={t} className={`btn ${type === t ? 'primary' : ''}`} onClick={() => { setType(type === t ? null : t); setError('') }}>
            {LABEL[t]}
          </button>
        ))}
      </div>
      {type && (
        <form className="form gap-top" onSubmit={(e) => {
          e.preventDefault()
          run(() => api(`/promises/${p.id}/proposals`, { body: { type, newDueDate, memo: memo.trim() } }))
        }}>
          <p className="muted small">{HINT[type]}</p>
          {type === 'EXTEND' && (
            <label>새 날짜<input type="date" value={newDueDate} min={todayKst()} onChange={(e) => setNewDueDate(e.target.value)} required /></label>
          )}
          <label>한마디 (선택)
            <input value={memo} maxLength={50} onChange={(e) => setMemo(e.target.value)} placeholder="예: 미안, 다음엔 꼭!" />
          </label>
          <div className="chips">
            {MEMO.map((m) => <button type="button" key={m} className="chip" onClick={() => setMemo(m)}>{m}</button>)}
          </div>
          {error && <p className="warn">{error}</p>}
          <button className="btn primary" disabled={busy}>{busy ? '보내는 중…' : SEND[type]}</button>
        </form>
      )}
    </div>
  )
}
