import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router'
import Squirrel from '../components/Squirrel.jsx'
import Scene from '../components/Scene.jsx'
import NoticeBell from '../components/NoticeBell.jsx'
import { api } from '../api/client.js'
import { useAuth } from '../auth/AuthContext.jsx'
import { iconOf } from '../components/kinds.js'

// 필터 칩. 상태는 서버가 날짜로 계산해 줌 (group: WAITING·ONGOING·PAST, state: 예정·확인 필요…)
const FILTERS = [
  { key: 'all', label: '전체', test: (i) => i.group !== 'PAST' },
  { key: 'answer', label: '답할 제안', test: (i) => i.toAnswer },
  { key: 'ongoing', label: '진행 중', test: (i) => i.group === 'ONGOING' },
  { key: 'check', label: '확인 필요', test: (i) => i.state === '확인 필요' },
  { key: 'waiting', label: '대기', test: (i) => i.group === 'WAITING' },
  { key: 'past', label: '지난 것', test: (i) => i.group === 'PAST' },
]

// 봉투 받는 사람 줄: 내가 쏘면 "To. 상대", 상대가 쏘면 "From. 상대"
function lineOf(i) {
  return i.iGive ? `To. ${i.other} · 내가 쏠게` : `From. ${i.other} · ${i.other}님이 쏠게`
}
// 상태 꼬리표 색
const TONE = { '예정': 'ok', '날짜 미정': 'plain', '확인 필요': 'warn', '수령 대기': 'wait', '삼켜버렸어요': 'gulp' }
const STAMP_TONES = ['c1', 'c2', 'c3', 'c4']
function subOf(i) {
  // 봉투 아래 작은 줄: 날짜·장소·지난 날 (상태 이름은 꼬리표에 따로)
  const place = i.placeNote ? ` · ${i.placeNote}` : ''
  if (i.state === '삼켜버렸어요') return `볼 속에 ${i.days}일째 · 날짜 잡고 퉤! 꺼내 보세요`
  if (i.state === '확인 필요') return `${i.dueLabel} 지남 · 지켰나요?${place}`
  if (i.dueDate) return `${i.dueLabel}${place}`
  if (i.state === '날짜 미정') return `날짜 미정 · ${i.days === 0 ? '오늘 받음' : `${i.days}일째`}${place}`
  return `날짜 미정${place}`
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
  // 답할 제안이 온 봉투를 맨 위로 (나머지 순서는 서버 정렬 그대로)
  const shown = items ? items.filter(FILTERS.find((f) => f.key === filter).test).sort((a, b) => Number(b.toAnswer) - Number(a.toAnswer)) : []
  const inCheeks = counts.all

  return (
    <section className="page">
      <Scene scene="office" pose={inCheeks > 0 ? 'gulp' : 'idle'} size={96} height={210} sign="볼빵빵 우체국"
        bubble={items ? (counts.answer > 0 ? <>제안이 <em>{counts.answer}개</em> 왔어요!</> : inCheeks > 0 ? <>볼 속에 <em>{inCheeks}장</em> 있어요!</> : '볼이 텅 비었어요') : '볼 속을 뒤지는 중…'}>
        <NoticeBell />
        <button type="button" className="logout" onClick={logout}>로그아웃</button>
      </Scene>
      <h1 className="sr-only">볼 속 영수증 {inCheeks}장</h1>

      <div className="chips" role="tablist">
        {FILTERS.filter((f) => f.key !== 'answer' || counts.answer > 0).map((f) => (
          <button type="button" key={f.key} role="tab" aria-selected={filter === f.key}
            className={filter === f.key ? 'chip on' : 'chip'} onClick={() => setFilter(f.key)}>
            {f.label} {items && <i>{counts[f.key]}</i>}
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
        {shown.map((i, n) => {
          const gulped = i.state === '삼켜버렸어요'
          const stamped = i.group === 'ONGOING' || i.group === 'PAST'
          return (
            <Link key={i.id} to={`/promises/${i.id}`} className={`item envelope sketch s-${i.state.replace(/\s/g, '')}`}>
              <svg className="flap" viewBox="0 0 100 40" preserveAspectRatio="none" aria-hidden="true">
                <path d="M0 0 L50 34 L100 0" />
              </svg>
              <span className={`post-stamp ${STAMP_TONES[n % 4]}`} aria-hidden="true">
                <span className="ps-in">{gulped ? '🫢' : iconOf(i.templateKind)}</span>
              </span>
              {stamped && !gulped && <span className="postmark" aria-hidden="true">{i.stampWord}<br />{i.stampDate?.slice(5)}</span>}
              <span className="body">
                <span className="to">{lineOf(i)}</span>
                <b>{gulped ? `${i.content}` : i.content}</b>
                <span className="meta">{subOf(i)}</span>
                <span className="tags">
                  <span className={`state-tag ${TONE[i.state] ?? 'plain'}`}>{i.state === '예정' ? '약속 됐어요' : i.state}</span>
                  {i.toAnswer && <span className="state-tag answer">✉️ 제안이 왔어요</span>}
                </span>
              </span>
              {(i.state === '확인 필요' || i.toAnswer) && <span className="badge">!</span>}
            </Link>
          )
        })}
      </div>
    </section>
  )
}
