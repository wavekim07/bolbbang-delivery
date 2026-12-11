import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router'
import Squirrel from '../components/Squirrel.jsx'
import { api } from '../api/client.js'
import { useAuth } from '../auth/AuthContext.jsx'
import { iconOf } from '../components/kinds.js'

// 필터 칩. 상태는 서버가 날짜로 계산해 줌 (group: WAITING·ONGOING·PAST, state: 예정·확인 필요…)
const FILTERS = [
  { key: 'all', label: '전체', test: (i) => i.group !== 'PAST' },
  { key: 'ongoing', label: '진행 중', test: (i) => i.group === 'ONGOING' },
  { key: 'check', label: '확인 필요', test: (i) => i.state === '확인 필요' },
  { key: 'waiting', label: '대기', test: (i) => i.group === 'WAITING' },
  { key: 'past', label: '지난 것', test: (i) => i.group === 'PAST' },
]

// 한 줄 설명: 누가 쏘는지 + 날짜/상태
function lineOf(i) {
  const who = i.iGive ? `${i.other}에게 쏠게` : `${i.other}님이 쏠게`
  return who
}
function subOf(i) {
  if (i.state === '날짜 미정') return `날짜 미정 · ${i.days === 0 ? '오늘 받음' : `${i.days}일째`}`
  if (i.state === '삼켜버렸어요') return `볼 속에 ${i.days}일째 · 날짜 잡고 퉤! 꺼내 보세요`
  if (i.state === '확인 필요') return `${i.dueLabel} 지남 · 지켰나요?`
  if (i.state === '예정') return `${i.dueLabel} · 예정${i.placeNote ? ` · ${i.placeNote}` : ''}`
  return i.state
}

// S2 홈 · 영수증함 (F8)
export default function HomePage() {
  const { user, logout } = useAuth()
  const [items, setItems] = useState(null)
  const [error, setError] = useState('')
  const [filter, setFilter] = useState('all')

  useEffect(() => {
    api('/promises').then(setItems).catch((e) => setError(e.message))
  }, [])

  const counts = useMemo(() => Object.fromEntries(FILTERS.map((f) => [f.key, items ? items.filter(f.test).length : 0])), [items])
  const shown = items ? items.filter(FILTERS.find((f) => f.key === filter).test) : []
  const inCheeks = counts.all

  return (
    <section className="page">
      <div className="home-head">
        <Squirrel pose={inCheeks > 0 ? 'gulp' : 'idle'} size={64} />
        <h1>볼 속 영수증 {items && <span className="count">{inCheeks}장</span>}</h1>
        <button type="button" className="link-btn" onClick={logout}>로그아웃</button>
      </div>

      <div className="chips" role="tablist">
        {FILTERS.map((f) => (
          <button type="button" key={f.key} role="tab" aria-selected={filter === f.key}
            className={filter === f.key ? 'chip on' : 'chip'} onClick={() => setFilter(f.key)}>
            {f.label} {items && counts[f.key]}
          </button>
        ))}
      </div>

      {error && <p className="warn">{error}</p>}
      {!items && !error && <p className="muted">볼 속을 뒤지는 중…</p>}
      {items && shown.length === 0 && (
        <div className="empty">
          <Squirrel pose="idle" size={110} />
          <p className="muted">
            {filter === 'all' ? `${user.nickname}님의 볼은 아직 비어 있어요.` : '여기엔 영수증이 없어요.'}
          </p>
          {filter === 'all' && <Link className="btn primary" to="/issue">첫 영수증 맡기기</Link>}
        </div>
      )}
      <div className="list">
        {shown.map((i) => (
          <Link key={i.id} to={`/promises/${i.id}`} className={`item s-${i.state.replace(/\s/g, '')}`}>
            <span className="emoji">{i.state === '삼켜버렸어요' ? '🫢' : iconOf(i.templateKind)}</span>
            <span className="body">
              <b>{i.state === '삼켜버렸어요' ? `삼켜버렸어요 · ${i.content}` : i.content}</b>
              <span>{lineOf(i)}</span>
              <span className="sub">{subOf(i)}</span>
            </span>
            {i.state === '확인 필요' && <span className="badge">!</span>}
          </Link>
        ))}
      </div>
    </section>
  )
}
