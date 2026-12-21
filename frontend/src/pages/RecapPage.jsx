import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import Scene from '../components/Scene.jsx'
import { api } from '../api/client.js'
import { useAuth } from '../auth/AuthContext.jsx'
import { iconOf } from '../components/kinds.js'

// S9 Recap (F14): 나만 보는 약속 기록. 점수·순위 없이 "있었던 일"만 모아 보여 줌
const RANGES = [
  { key: 'month', label: '이번 달' },
  { key: 'year', label: '올해' },
  { key: 'all', label: '전체' },
]
const KIND_NAME = { MEAL: '밥', DRINK: '커피·술', DO: '내가 할게', GIFT: '선물', PLAY: '놀기', RIDE: '태워 주기', ETC: '직접 쓴 약속' }

export default function RecapPage() {
  const { user } = useAuth()
  const [range, setRange] = useState('year')
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    let alive = true
    api(`/records?range=${range}`)
      .then((d) => { if (alive) { setData(d); setError('') } })
      .catch((e) => { if (alive) setError(e.message) })
    return () => { alive = false }
  }, [range])

  const d = data && data.range === range ? data : null
  const label = RANGES.find((r) => r.key === range).label
  const total = d ? d.sent + d.got : 0
  const maxMonth = d ? Math.max(1, ...d.months) : 1
  const thisMonth = d ? d.thisMonth - 1 : -1 // 서버(한국 시간) 기준 이번 달

  return (
    <section className="page recap">
      <Scene scene="office" pose={d && total > 0 ? 'yay' : 'idle'} size={92} height={190} sign={d ? `${d.year} Recap` : 'Recap'}
        bubble={d ? (total > 0 ? <>{label} 영수증 <em>{total}장</em>!</> : '아직 기록이 없어요') : '기록 모으는 중…'} />
      <h1 className="recap-title">{user.nickname}님의 약속 기록</h1>
      <p className="muted small">나만 볼 수 있어요. 점수는 없고, 있었던 일만 모았어요.</p>

      <div className="chips" role="tablist">
        {RANGES.map((r) => (
          <button type="button" key={r.key} role="tab" aria-selected={range === r.key}
            className={range === r.key ? 'chip on' : 'chip'} onClick={() => setRange(r.key)}>{r.label}</button>
        ))}
      </div>

      {error && <p className="warn">{error}</p>}
      {!d && !error && <p className="muted">기록 모으는 중…</p>}
      {d && (
        <>
          <div className="recap-grid">
            <div className="rc sketch rc-a"><span className="n">{d.sent}</span><span className="l">보낸 영수증</span></div>
            <div className="rc sketch rc-b"><span className="n">{d.got}</span><span className="l">받은 영수증</span></div>
            <div className="rc sketch rc-c"><span className="n">{d.kept}</span><span className="l">지킨 약속</span></div>
            <div className="rc sketch rc-d"><span className="n">{d.spit}</span><span className="l">퉤! 다시 꺼낸 영수증</span></div>
          </div>

          {total === 0 ? (
            <div className="empty">
              <p className="muted">{label}엔 아직 주고받은 영수증이 없어요.</p>
              <Link className="btn primary" to="/issue">영수증 맡기기</Link>
            </div>
          ) : (
            <div className="recap-notes">
              {d.topKind && (
                <div className="note sketch">
                  <span className="big" aria-hidden="true">{iconOf(d.topKind)}</span>
                  <p>{label} 가장 많이 한 약속은 <b>{KIND_NAME[d.topKind] ?? '직접 쓴 약속'}</b>이에요. <small>{d.topKindCount}번</small></p>
                </div>
              )}
              {d.topPerson && (
                <div className="note sketch">
                  <span className="big" aria-hidden="true">🤝</span>
                  <p>약속을 제일 많이 한 사람은 <b>{d.topPerson}</b>님. <small>{d.topPersonCount}번</small></p>
                </div>
              )}
              <div className="note sketch">
                <span className="big" aria-hidden="true">⚖️</span>
                <p>내가 쏜다고 한 약속 <b>{d.give}</b>개, 받기로 한 약속 <b>{d.take}</b>개{d.greeting > 0 && <>, 인사로만 남은 말 <b>{d.greeting}</b>개</>}.</p>
              </div>
              {d.longest ? (
                <Link to={`/promises/${d.longest.id}`} className="note sketch gulp">
                  <span className="big" aria-hidden="true">🫢</span>
                  <p>가장 오래 볼 속에 있는 약속: <b>“{d.longest.content}”</b> <small>{d.longest.other}님 · {d.longest.days}일째</small><br /><u>날짜 잡고 퉤! 꺼내기</u></p>
                </Link>
              ) : d.ongoing > 0 && (
                <div className="note sketch">
                  <span className="big" aria-hidden="true">✨</span>
                  <p>삼켜진 약속이 하나도 없어요. 진행 중인 약속 <b>{d.ongoing}</b>개도 잘 챙겨요!</p>
                </div>
              )}
            </div>
          )}

          <div className="months sketch">
            <h2>{d.year}년 달마다 주고받은 영수증</h2>
            <div className="mbars" role="img" aria-label={`월별 영수증 수: ${d.months.map((v, k) => `${k + 1}월 ${v}장`).join(', ')}`}>
              {d.months.map((v, k) => (
                <div key={k} className={`mb ${k === thisMonth ? 'now' : ''}`} title={`${k + 1}월: ${v}장`}>
                  <b>{v > 0 ? v : ''}</b>
                  <span style={{ height: `${(v / maxMonth) * 100}%` }} />
                  <small>{k + 1}</small>
                </div>
              ))}
            </div>
          </div>
        </>
      )}
    </section>
  )
}
