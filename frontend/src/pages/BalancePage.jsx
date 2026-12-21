import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router'
import Scene from '../components/Scene.jsx'
import Squirrel from '../components/Squirrel.jsx'
import { api } from '../api/client.js'
import { iconOf } from '../components/kinds.js'
import SettleBox from '../components/SettleBox.jsx'

// S8 잔고 (F13): 진행 중인 약속을 사람별로. 약속 하나 = 도토리 하나.
// 점수나 순위는 만들지 않고 "누가 몇 개 더" 만 보여 줌 (PRD: 신용 점수 표현 안 함)
const SORTS = [
  { key: 'most', label: '많은 순', cmp: (a, b) => b.give + b.take - (a.give + a.take) || a.name.localeCompare(b.name, 'ko') },
  { key: 'name', label: '이름순', cmp: (a, b) => a.name.localeCompare(b.name, 'ko') },
  { key: 'give', label: '내가 쏠 게 많은 순', cmp: (a, b) => b.give - a.give || b.take - a.take },
]

function Acorns({ n, mine }) {
  if (n === 0) return <span className="acorns-none">없음</span>
  const shown = Math.min(n, 8)
  return (
    <span className={`acorn-row ${mine ? 'mine' : ''}`} aria-label={`${n}개`}>
      {Array.from({ length: shown }, (_, k) => <i key={k} aria-hidden="true">🌰</i>)}
      {n > shown && <b>+{n - shown}</b>}
    </span>
  )
}

function verdict(r) {
  const d = r.give - r.take
  if (d === 0) return '딱 맞아요, 쌤쌤!'
  return d > 0 ? `내가 ${d}개 더 쏠 차례예요` : `${r.name}님이 ${-d}개 더 쏠 차례예요`
}

export default function BalancePage() {
  const [rows, setRows] = useState(null)
  const [error, setError] = useState('')
  const [sort, setSort] = useState('most')
  const [open, setOpen] = useState(null)

  useEffect(() => {
    api('/balance').then(setRows).catch((e) => setError(e.message))
  }, [])

  const sorted = useMemo(() => (rows ? [...rows].sort(SORTS.find((s) => s.key === sort).cmp) : []), [rows, sort])
  const total = rows ? rows.reduce((t, r) => ({ give: t.give + r.give, take: t.take + r.take }), { give: 0, take: 0 }) : null

  return (
    <section className="page">
      <Scene scene="office" pose="idle" size={92} height={190} sign="도토리 장부"
        bubble={total ? <>쏠 것 <em>{total.give}</em> · 받을 것 <em>{total.take}</em></> : '장부 넘기는 중…'} />
      <h1 className="sr-only">잔고</h1>
      <p className="muted small ledger-lead">진행 중인 약속만 세요. 약속 하나가 도토리 하나예요.</p>

      {rows && rows.length > 0 && (
        <div className="chips" role="tablist">
          {SORTS.map((s) => (
            <button type="button" key={s.key} role="tab" aria-selected={sort === s.key}
              className={sort === s.key ? 'chip on' : 'chip'} onClick={() => setSort(s.key)}>{s.label}</button>
          ))}
        </div>
      )}

      {error && <p className="warn">{error}</p>}
      {rows && rows.length === 0 && (
        <div className="empty">
          <Squirrel pose="idle" size={110} />
          <p className="muted">진행 중인 약속이 없어서 장부가 깨끗해요.</p>
          <Link className="btn primary" to="/issue">영수증 맡기기</Link>
        </div>
      )}

      <div className="ledger">
        {sorted.map((r) => {
          const isOpen = open === r.key
          return (
            <div key={r.key} className="ledger-row sketch">
              <button type="button" className="ledger-head" aria-expanded={isOpen} onClick={() => setOpen(isOpen ? null : r.key)}>
                <span className="who">
                  <b>{r.name}</b>
                  {!r.member && <span className="guest">링크로 받음</span>}
                  {r.gulped > 0 && <span className="gulp-tag">🫢 볼 속 {r.gulped}</span>}
                </span>
                <span className="side"><small>내가 쏠 것</small><Acorns n={r.give} mine /></span>
                <span className="side"><small>받을 것</small><Acorns n={r.take} /></span>
                <span className={`verdict ${r.give === r.take ? 'even' : ''}`}>{verdict(r)}</span>
                <span className="fold" aria-hidden="true">{isOpen ? '접기 ▲' : `약속 ${r.items.length}개 보기${r.member && r.give > 0 && r.take > 0 ? ' · 퉁치기' : ''} ▼`}</span>
              </button>
              {isOpen && (
                <ul className="ledger-items">
                  {r.items.map((it) => (
                    <li key={it.id}>
                      <Link to={`/promises/${it.id}`}>
                        <span aria-hidden="true">{iconOf(it.templateKind)}</span>
                        <span className="c">{it.content}</span>
                        <span className={`dir ${it.iGive ? 'mine' : ''}`}>{it.busy ? '⏳ 제안 대기' : it.iGive ? '내가 쏨' : '받음'}</span>
                        <span className="st">{it.state === '날짜 미정' || it.state === '삼켜버렸어요' ? it.state : it.dueLabel || it.state}</span>
                      </Link>
                    </li>
                  ))}
                </ul>
              )}
              {isOpen && r.member && r.give > 0 && r.take > 0 && <SettleBox row={r} />}
              {isOpen && !r.member && r.give > 0 && r.take > 0 && <p className="muted small settle-note">퉁치기는 둘 다 가입한 사이에서만 할 수 있어요.</p>}
            </div>
          )
        })}
      </div>
    </section>
  )
}
