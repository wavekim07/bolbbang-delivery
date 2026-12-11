import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { api } from '../api/client.js'
import Squirrel from '../components/Squirrel.jsx'
import Receipt from '../components/Receipt.jsx'

// 이력 action → 화면 문구
const ACTION = {
  ISSUE: '발행', CANCEL: '보내기 취소', ACCEPT: '수령 (약속으로)', GREET: '수령 (인사로만)', DECLINE: '받지 않음',
}

const POSE = { '확인 필요': 'worry', '삼켜버렸어요': 'gulp', 반송: 'worry', '보내기 취소': 'worry', 지켰어요: 'yay', '수령 대기': 'run' }

// S6 영수증 상세 (F9). 제안(지켰어요·날짜 바꾸기·끝내기)은 F10에서 연결
export default function PromisePage() {
  const { id } = useParams()
  const [p, setP] = useState(null)
  const [error, setError] = useState('')
  const [copied, setCopied] = useState(false)

  useEffect(() => {
    api(`/promises/${id}`).then(setP).catch((e) => setError(e.message))
  }, [id])

  if (error) return <section className="page center"><Squirrel pose="worry" size={120} /><p className="warn">{error}</p><Link to="/">홈으로</Link></section>
  if (!p) return <section className="page center"><p className="muted">영수증을 꺼내는 중…</p></section>

  const link = p.code ? `${window.location.origin}/r/${p.code}` : null
  async function copy() {
    await navigator.clipboard.writeText(link).catch(() => {})
    setCopied(true)
  }

  return (
    <section className="page">
      <Link to="/" className="back">← 영수증함</Link>
      <div className="detail-head">
        <Squirrel pose={POSE[p.state] ?? 'idle'} size={72} />
        <div>
          <h1>{p.content}</h1>
          <p className="muted">{p.iGive ? `내가 ${p.other}에게 쏠게` : `${p.other}님이 나에게 쏠게`} · {p.state}</p>
        </div>
      </div>

      <Receipt p={p} />

      {p.status === 'PENDING' && link && !p.returned && (
        <div className="box">
          <b>아직 받지 않았어요</b>
          <p className="muted small">링크를 다시 보내 보세요. 반송 기한이 지나면 받을 수 없어요.</p>
          <button type="button" className="btn primary" onClick={copy}>{copied ? '✓ 복사됐어요' : '링크 다시 복사'}</button>
        </div>
      )}

      {p.status === 'ACTIVE' && (
        <div className="box">
          <b>약속을 바꾸려면</b>
          <p className="muted small">모든 버튼은 "제안"이고 상대가 수락해야 바뀌어요.</p>
          <div className="grid3">
            <button type="button" className="btn" disabled>지켰어요</button>
            <button type="button" className="btn" disabled>날짜 바꾸기</button>
            <button type="button" className="btn" disabled>끝내기</button>
          </div>
          <p className="muted small">제안 기능은 곧 열려요</p>
        </div>
      )}

      <h2 className="h2">이력</h2>
      <ol className="timeline">
        {p.events.map((e, i) => (
          <li key={i}>
            <span className="at">{e.at}</span>
            <span><b>{e.actor}</b> {ACTION[e.action] ?? e.action}</span>
          </li>
        ))}
      </ol>
    </section>
  )
}
