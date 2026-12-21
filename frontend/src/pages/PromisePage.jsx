import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { api } from '../api/client.js'
import Squirrel from '../components/Squirrel.jsx'
import Receipt from '../components/Receipt.jsx'
import ProposalBox from '../components/ProposalBox.jsx'
import GulpBox from '../components/GulpBox.jsx'
import Scene from '../components/Scene.jsx'

// 이력 action → 화면 문구
const ACTION = {
  ISSUE: '발행', CANCEL: '보내기 취소', ACCEPT: '수령 (약속으로)', GREET: '수령 (인사로만)', DECLINE: '받지 않음',
  PROPOSE_DONE: '지켰다고 알림', PROPOSE_EXTEND: '날짜 바꾸기 제안', PROPOSE_CLOSE: '끝내기 제안',
  PROPOSE_SETTLE: '퉁치기 제안', SETTLE: '퉁침',
  APPROVE: '수락', REJECT: '거절', WITHDRAW: '제안 철회',
}

// 받침에 따라 을/를 (한글이 아니면 "을(를)")
function eulReul(word) {
  const c = word.charCodeAt(word.length - 1)
  if (c < 0xac00 || c > 0xd7a3) return '을(를)'
  return (c - 0xac00) % 28 ? '을' : '를'
}
const POSE = { '확인 필요': 'worry', '삼켜버렸어요': 'gulp', 반송: 'worry', '보내기 취소': 'worry', 지켰어요: 'yay', '수령 대기': 'run' }

// S6 영수증 상세 (F9) + 제안 (F10)
export default function PromisePage() {
  const { id } = useParams()
  const [p, setP] = useState(null)
  const [error, setError] = useState('')
  const [copied, setCopied] = useState(false)
  const [spat, setSpat] = useState(false)

  const load = useCallback(() => {
    api(`/promises/${id}`).then(setP).catch((e) => setError(e.message))
  }, [id])
  useEffect(load, [load])

  if (error) return <section className="page center"><Squirrel pose="worry" size={120} /><p className="warn">{error}</p><Link to="/">홈으로</Link></section>
  if (!p) return <section className="page center"><p className="muted">영수증을 꺼내는 중…</p></section>

  const gulped = p.state === '삼켜버렸어요'
  const link = p.code ? `${window.location.origin}/r/${p.code}` : null
  async function copy() {
    await navigator.clipboard.writeText(link).catch(() => {})
    setCopied(true)
  }

  return (
    <section className="page">
      {gulped ? (
        <>
          {/* S7: 볼 속 장면. 퉤! 꺼내면 영수증이 튀어나옴 */}
          <Scene scene="cheek" side="center" pose={spat ? 'yay' : 'gulp'} size={118} height={210} className={spat ? 'spat' : ''}
            bubble={spat ? '퉤!' : '꿀꺽…'}>
            <Link to="/" className="back on-scene">← 영수증함</Link>
          </Scene>
          <h1 className="gulp-title">{p.days}일 동안 아무도 안 찾아서<br />"{p.content}"{eulReul(p.content)} 삼켜버렸어요</h1>
          <p className="muted center-text">{p.other} · {p.acceptedLabel} 수령 · 지워진 건 아니에요</p>
        </>
      ) : (<>
      <Link to="/" className="back">← 영수증함</Link>
      <div className="detail-head">
        <Squirrel pose={POSE[p.state] ?? 'idle'} size={72} />
        <div>
          <h1>{p.content}</h1>
          <p className="muted">{p.iGive ? `내가 ${p.other}에게 쏠게` : `${p.other}님이 나에게 쏠게`} · {p.state}</p>
        </div>
      </div>
      </>)}

      <div className={spat ? 'spit-out' : ''}><Receipt p={p} /></div>

      {p.status === 'PENDING' && link && !p.returned && (
        <div className="box">
          <b>아직 받지 않았어요</b>
          <p className="muted small">링크를 다시 보내 보세요. 반송 기한이 지나면 받을 수 없어요.</p>
          <button type="button" className="btn primary" onClick={copy}>{copied ? '✓ 복사됐어요' : '링크 다시 복사'}</button>
        </div>
      )}

      {gulped && !p.waiting
        ? <GulpBox p={p} onChange={load} onSpit={() => setSpat(true)} />
        : <ProposalBox p={p} onChange={load} />}

      <h2 className="h2">이력</h2>
      <ol className="timeline">
        {p.events.map((e, i) => (
          <li key={i}>
            <span className="at">{e.at}</span>
            <span><b>{e.actor}</b> {ACTION[e.action] ?? e.action}{e.memo ? ` · “${e.memo}”` : ''}</span>
          </li>
        ))}
      </ol>
    </section>
  )
}
