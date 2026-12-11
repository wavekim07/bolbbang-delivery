import { useEffect, useState } from 'react'
import Squirrel from '../components/Squirrel.jsx'
import { api } from '../api/client.js'
import { useAuth } from '../auth/AuthContext.jsx'

// S2 홈. 영수증함은 F8에서 채움. 지금은 인사·로그아웃·서버 연결 확인
export default function HomePage() {
  const { user, logout } = useAuth()
  const [health, setHealth] = useState({ state: 'loading' })

  useEffect(() => {
    api('/health')
      .then((data) => setHealth({ state: 'ok', data }))
      .catch((e) => setHealth({ state: 'error', message: e.message }))
  }, [])

  return (
    <section className="page">
      <div className="home-head">
        <Squirrel pose="idle" size={64} />
        <h1>볼 속 영수증</h1>
        <button type="button" className="link-btn" onClick={logout}>로그아웃</button>
      </div>
      <p className="muted">{user.nickname}님의 볼은 아직 비어 있어요. 발행 탭에서 첫 영수증을 맡겨 보세요.</p>
      <div className="box">
        <b>서버 연결 확인</b>
        {health.state === 'loading' && <p className="muted">확인 중…</p>}
        {health.state === 'ok' && (
          <p>
            서버 ✓ · DB {health.data.db ? '✓' : '✗'} · 한국 시간 {health.data.now}
          </p>
        )}
        {health.state === 'error' && <p className="warn">서버에 닿지 않아요: {health.message}</p>}
      </div>
    </section>
  )
}
