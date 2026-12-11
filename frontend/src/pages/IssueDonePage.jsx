import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { api } from '../api/client.js'
import Squirrel from '../components/Squirrel.jsx'
import Receipt from '../components/Receipt.jsx'

// S5 발행 완료 (F5): 다람쥐 출발 + 링크 복사·다시 공유·수령 전 보내기 취소
export default function IssueDonePage() {
  const { id } = useParams()
  const [p, setP] = useState(null)
  const [error, setError] = useState('')
  const [copied, setCopied] = useState(false)
  const [confirmCancel, setConfirmCancel] = useState(false)

  useEffect(() => {
    api(`/promises/${id}`).then(setP).catch((e) => setError(e.message))
  }, [id])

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
  }

  async function share() {
    if (navigator.share) {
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
      <Squirrel pose={canceled ? 'worry' : 'run'} size={140} label="배달 다람쥐" />
      <h1>{canceled ? '보내기를 취소했어요' : '배달 출발!'}</h1>
      <Receipt p={p} />

      {!canceled && p.status === 'PENDING' && (
        <>
          <input id="share-link" className="share-link" value={link} readOnly onFocus={(e) => e.target.select()} />
          <button type="button" className="btn primary" onClick={copy}>{copied ? '✓ 복사됐어요' : '링크 복사'}</button>
          <p className="muted small">카톡에 붙여 넣으면 "{shareText}"로 보여요</p>
          <div className="grid2 gap-top">
            <button type="button" className="btn" onClick={share}>다시 공유</button>
            <button type="button" className={`btn ${confirmCancel ? 'danger' : ''}`} onClick={cancel}>
              {confirmCancel ? '정말 취소할까요?' : '보내기 취소'}
            </button>
          </div>
        </>
      )}
      <Link className="btn ghost" to="/">홈으로</Link>
    </section>
  )
}
