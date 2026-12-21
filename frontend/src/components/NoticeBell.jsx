import { useEffect, useState } from 'react'
import { createPortal } from 'react-dom'
import { Link } from 'react-router'
import { api } from '../api/client.js'

// 앱 안 알림함 (12-21): 내 영수증에 상대가 한 일. 열면 읽음 처리. 폰 푸시는 아님
export default function NoticeBell() {
  const [data, setData] = useState(null)
  const [open, setOpen] = useState(false)

  useEffect(() => {
    api('/notices').then(setData).catch(() => setData({ unread: 0, items: [] }))
  }, [])

  async function toggle() {
    const next = !open
    setOpen(next)
    if (next && data?.unread > 0) {
      await api('/notices/seen', { method: 'POST' }).catch(() => {})
      // 패널 안에서는 이번에 새로 온 것을 계속 강조하고, 종 숫자만 0으로
      setData((d) => ({ ...d, unread: 0, seenNow: true }))
    }
  }

  const unread = data?.unread ?? 0
  return (
    <>
      <button type="button" className={`bell ${unread > 0 ? 'ring' : ''}`} onClick={toggle} aria-expanded={open}
        aria-label={unread > 0 ? `알림 ${unread}개 안 읽음` : '알림'}>
        <span aria-hidden="true">🔔</span>
        {unread > 0 && <b>{unread > 9 ? '9+' : unread}</b>}
      </button>
      {open && createPortal(
        <>
        <div className="np-dim" onClick={() => setOpen(false)} aria-hidden="true" />
        <div className="notice-panel sketch" role="dialog" aria-label="알림">
          <div className="np-head">
            <b>다람쥐 우체통</b>
            <button type="button" className="np-close" onClick={() => setOpen(false)} aria-label="닫기">✕</button>
          </div>
          {!data && <p className="muted small">우체통 여는 중…</p>}
          {data && data.items.length === 0 && <p className="muted small">최근 30일 동안 온 소식이 없어요.</p>}
          <ul>
            {data?.items.map((n, k) => (
              <li key={k} className={n.unread ? 'new' : ''}>
                <Link to={`/promises/${n.promiseId}`}>
                  <span className="np-text"><b>{n.who}</b>님이 {n.text}</span>
                  <span className="np-sub">“{n.content}”{n.memo ? ` · ${n.memo}` : ''}</span>
                  <span className="np-at">{n.at}</span>
                </Link>
              </li>
            ))}
          </ul>
          <p className="muted small np-foot">앱을 열었을 때만 보여요(휴대폰 알림은 보내지 않아요).</p>
        </div>
        </>, document.body
      )}
    </>
  )
}
