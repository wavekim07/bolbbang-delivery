import { useEffect, useState } from 'react'
import { Link, useLocation, useParams } from 'react-router'
import { api } from '../api/client.js'
import Squirrel from '../components/Squirrel.jsx'
import Scene from '../components/Scene.jsx'
import Receipt from '../components/Receipt.jsx'
import FlyEnvelope from '../components/FlyEnvelope.jsx'
import { reducedMotion } from '../motion.js'

// S5 발행 완료 (F5): 다람쥐 출발 + 링크 복사·다시 공유·수령 전 보내기 취소
export default function IssueDonePage() {
  const { id } = useParams()
  const [p, setP] = useState(null)
  const [error, setError] = useState('')
  const [copied, setCopied] = useState(false)
  const [confirmCancel, setConfirmCancel] = useState(false)
  // 방금 발행했을 때만: 출력(print) → 볼에 쏙(gulp) → 출발(go). 다시 들어오면 바로 go
  const fresh = useLocation().state?.fresh === true && !reducedMotion()
  const [phase, setPhase] = useState(fresh ? 'print' : 'go')
  const [flyKey, setFlyKey] = useState(0)

  useEffect(() => {
    api(`/promises/${id}`).then(setP).catch((e) => setError(e.message))
  }, [id])

  useEffect(() => {
    if (!p || phase === 'go') return
    const t1 = setTimeout(() => setPhase('gulp'), 1000)
    const t2 = setTimeout(() => setPhase('go'), 1900)
    return () => { clearTimeout(t1); clearTimeout(t2) }
  }, [p]) // eslint-disable-line react-hooks/exhaustive-deps

  if (error) return <section className="page center"><Squirrel pose="worry" size={120} /><p className="warn">{error}</p></section>
  if (!p) return <section className="page center"><p className="muted">영수증을 꺼내는 중…</p></section>

  const link = `${window.location.origin}/r/${p.code}`
  const shareText = `[볼빵빵 배달부] ${p.issuerName}님의 영수증을 쏙 넣어 왔어요`

  async function copy() {
    try {
      await navigator.clipboard.writeText(link)
    } catch {
      // 클립보드 권한이 없으면 입력칸을 선택해 직접 복사하게 함
      document.getElementById('share-link')?.select()
    }
    setCopied(true)
    setFlyKey((k) => k + 1)
  }

  async function share() {
    if (navigator.share) {
      setFlyKey((k) => k + 1)
      await navigator.share({ title: '볼빵빵 배달부', text: shareText, url: link }).catch(() => {})
    } else {
      copy()
    }
  }

  async function cancel() {
    if (!confirmCancel) {
      setConfirmCancel(true)
      return
    }
    try {
      await api(`/promises/${id}/cancel`, { method: 'POST' })
      setP({ ...p, status: 'CANCELED' })
    } catch (e) {
      setError(e.message)
    }
  }

  const canceled = p.status === 'CANCELED'
  return (
    <section className="page center-top">
      <Scene scene={phase === 'go' || canceled ? 'road' : 'office'} side="center" size={120} height={210}
        className={`ph-${phase}`}
        pose={canceled ? 'worry' : phase === 'go' ? 'run' : phase === 'gulp' ? 'gulp' : 'idle'}
        bubble={phase === 'gulp' ? '쏙!' : null}>
        {phase === 'gulp' && <span className="mini-paper" aria-hidden="true" />}
      </Scene>
      <h1 key={phase === 'go' ? 'go' : 'wait'} className={phase === 'go' ? 'pop-in' : ''}>
        {canceled ? '보내기를 취소했어요' : phase === 'go' ? '배달 출발!' : phase === 'gulp' ? '볼에 쏙 넣는 중…' : '영수증 출력 중…'}
      </h1>
      <div className={fresh ? 'print-out' : ''}><Receipt p={p} /></div>

      {!canceled && p.status === 'PENDING' && phase === 'go' && (
        <div className={fresh ? 'fade-up' : ''}>
          <input id="share-link" className="share-link" value={link} readOnly onFocus={(e) => e.target.select()} />
          <button type="button" className="btn primary fly-host" onClick={copy}>
            {copied ? '✓ 복사됐어요' : '링크 복사'}
            <FlyEnvelope key={flyKey} show={flyKey > 0} />
          </button>
          <p className="muted small">카톡에 붙여 넣으면 "{shareText}"로 보여요</p>
          <p className="link-warn">이 링크를 가진 사람은 이 약속에 답할 수 있어요. {p.receiverName}님에게만 보내 주세요. 잘못 보냈다면 받기 전에 "보내기 취소"를 누르면 돼요.</p>
          <div className="grid2 gap-top">
            <button type="button" className="btn fly-host" onClick={share}>다시 공유</button>
            <button type="button" className={`btn ${confirmCancel ? 'danger' : ''}`} onClick={cancel}>
              {confirmCancel ? '정말 취소할까요?' : '보내기 취소'}
            </button>
          </div>
        </div>
      )}
      <Link className="btn ghost" to="/">홈으로</Link>
    </section>
  )
}
