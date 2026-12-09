import { useEffect, useState } from 'react'
import Squirrel from '../components/Squirrel.jsx'
import { api } from '../api/client.js'

// S2 홈. 지금은 서버·DB 연결 확인만 보여 줌 (배포 확인용)
export default function HomePage() {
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
      </div>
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
