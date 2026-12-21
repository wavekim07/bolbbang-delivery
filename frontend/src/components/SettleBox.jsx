import { useState } from 'react'
import { api } from '../api/client.js'
import { iconOf } from './kinds.js'

// F18 퉁치기: 같은 사람과의 "내가 쏠 것" 하나 + "받을 것" 하나를 골라 맞바꾸자고 제안. 상대가 수락하면 둘 다 퉁침
export default function SettleBox({ row, onDone }) {
  // 이미 다른 제안이 기다리는 약속은 퉁치기 후보에서 뺌 (한 약속에 제안은 하나만)
  const mine = row.items.filter((i) => i.iGive && !i.busy)
  const theirs = row.items.filter((i) => !i.iGive && !i.busy)
  const [give, setGive] = useState(mine[0]?.id ?? null)
  const [take, setTake] = useState(theirs[0]?.id ?? null)
  const [busy, setBusy] = useState(false)
  const [msg, setMsg] = useState('')
  const [error, setError] = useState('')

  async function send() {
    setBusy(true)
    setError('')
    try {
      await api(`/promises/${give}/proposals`, { body: { type: 'SETTLE', partnerId: take, memo: '이번 건 서로 퉁치자!' } })
      setMsg(`보냈어요! ${row.name}님이 수락하면 두 영수증이 모두 “퉁침”으로 끝나요.`)
      onDone?.()
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  if (msg) return <p className="settle-done">🤝 {msg}</p>
  if (mine.length === 0 || theirs.length === 0) {
    return <p className="muted small settle-note">지금은 다른 제안을 기다리는 약속이 있어서 퉁칠 짝이 없어요. 그 제안에 답한 뒤 해 보세요.</p>
  }

  const pick = (list, value, set, name) => (
    <div className="settle-col">
      {list.map((i) => (
        <label key={i.id} className={value === i.id ? 'on' : ''}>
          <input type="radio" name={name} checked={value === i.id} onChange={() => set(i.id)} />
          <span aria-hidden="true">{iconOf(i.templateKind)}</span> {i.content}
        </label>
      ))}
    </div>
  )

  return (
    <div className="settle">
      <b>🤝 서로 쏠 거, 하나씩 퉁칠까요?</b>
      <div className="settle-grid">
        <div><small>내가 쏠 것</small>{pick(mine, give, setGive, `g${row.key}`)}</div>
        <div className="swap" aria-hidden="true">⇄</div>
        <div><small>{row.name}님이 쏠 것</small>{pick(theirs, take, setTake, `t${row.key}`)}</div>
      </div>
      {error && <p className="warn">{error}</p>}
      <button type="button" className="btn primary" disabled={busy || !give || !take} onClick={send}>
        {busy ? '보내는 중…' : `${row.name}님에게 퉁치기 제안`}
      </button>
      <p className="muted small">상대가 수락해야 끝나요. 수락 전에는 두 영수증 모두 그대로예요.</p>
    </div>
  )
}
