import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'
import { api } from '../api/client.js'
import Squirrel from '../components/Squirrel.jsx'

// 템플릿 종류별 그림 (DB엔 종류 코드만 있고, 그림은 화면에서 붙임)
const ICON = { MEAL: '🍖', DRINK: '☕', DO: '🙋' }

// S3 발행 ① 종류 고르기 (F2). 쏠게/받을게 + DB에서 불러온 템플릿 + 직접 쓰기
export default function IssuePage() {
  const navigate = useNavigate()
  const [direction, setDirection] = useState('GIVE') // 기본은 "내가 쏠게" (선물처럼 보이게)
  const [templates, setTemplates] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    api('/templates')
      .then(setTemplates)
      .catch((e) => setError(e.message))
  }, [])

  function pick(templateId) {
    const q = new URLSearchParams({ dir: direction })
    if (templateId) q.set('template', templateId)
    navigate(`/issue/write?${q}`)
  }

  return (
    <section className="page">
      <div className="home-head">
        <Squirrel pose="run" size={64} />
        <h1>어떤 약속인가요?</h1>
      </div>

      <div className="seg" role="group" aria-label="약속 방향">
        <button type="button" className={direction === 'GIVE' ? 'on' : ''} onClick={() => setDirection('GIVE')}>
          내가 쏠게
        </button>
        <button type="button" className={direction === 'TAKE' ? 'on' : ''} onClick={() => setDirection('TAKE')}>
          받을게
        </button>
      </div>

      {error && <p className="warn">{error}</p>}
      {!templates && !error && <p className="muted">종류를 불러오는 중…</p>}
      {templates && (
        <div className="grid2">
          {templates.map((t) => (
            <button type="button" key={t.id} className="card" onClick={() => pick(t.id)}>
              <span className="emoji">{ICON[t.kind] ?? '📄'}</span>
              {t.title}
            </button>
          ))}
          <button type="button" className="card" onClick={() => pick(null)}>
            <span className="emoji">✏️</span>
            직접 쓰기
          </button>
        </div>
      )}
    </section>
  )
}
