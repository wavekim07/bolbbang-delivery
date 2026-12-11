import { useState } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router'
import { useAuth } from '../auth/AuthContext.jsx'
import Scene from '../components/Scene.jsx'

// S1 로그인 · 회원가입 (F1). 한 화면에서 두 모드를 바꿔 씀
export default function LoginPage() {
  const { user, login, signup } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const from = location.state?.from ?? '/'
  // 관리자 화면(JSP)에서 온 경우 ?next=/admin/... → 로그인 뒤 그 페이지로 (React 밖이라 주소 이동). /admin 으로 시작할 때만 허용
  const next = new URLSearchParams(location.search).get('next')
  const toAdmin = next && /^\/admin\/(reports|stats|settings)$/.test(next) ? next : null
  const [mode, setMode] = useState('login')
  const [form, setForm] = useState({ loginId: '', password: '', nickname: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  if (user && toAdmin) {
    window.location.replace(toAdmin)
    return null
  }
  if (user) return <Navigate to={from} replace />

  const isSignup = mode === 'signup'
  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function submit(e) {
    e.preventDefault()
    setError('')
    setBusy(true)
    try {
      if (isSignup) await signup(form.loginId.trim(), form.password, form.nickname.trim())
      else await login(form.loginId.trim(), form.password)
      if (toAdmin) window.location.replace(toAdmin)
      else navigate(from, { replace: true })
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  function switchMode() {
    setMode(isSignup ? 'login' : 'signup')
    setError('')
  }

  return (
    <div className="phone">
      <section className="page login">
        <Scene scene="office" pose={isSignup ? 'yay' : 'idle'} size={110} height={230} sign="볼빵빵 우체국"
          bubble={isSignup ? '어서 와요!' : '영수증 맡기러 왔나요?'} />
        <h1 className="brand">볼빵빵 배달부</h1>
        <p className="muted tagline">
          "밥 한번 먹자"도 영수증으로 챙겨 드려요
        </p>

        <form className="form" onSubmit={submit}>
          <label>
            아이디
            <input name="loginId" value={form.loginId} onChange={change} autoComplete="username"
              autoCapitalize="none" placeholder={isSignup ? '영문 소문자·숫자 4~20자' : ''} required />
          </label>
          <label>
            비밀번호
            <input name="password" type="password" value={form.password} onChange={change}
              autoComplete={isSignup ? 'new-password' : 'current-password'}
              placeholder={isSignup ? '8자 이상' : ''} required />
          </label>
          {isSignup && (
            <label>
              닉네임
              <input name="nickname" value={form.nickname} onChange={change} maxLength={10}
                placeholder="영수증에 찍힐 이름 (10자까지)" required />
            </label>
          )}
          {error && <p className="warn" role="alert">{error}</p>}
          <button className="btn primary" disabled={busy}>
            {busy ? '잠깐만요…' : isSignup ? '가입하고 시작하기' : '로그인'}
          </button>
        </form>

        <button type="button" className="btn ghost" onClick={switchMode}>
          {isSignup ? '이미 계정이 있어요' : '회원가입'}
        </button>
      </section>
    </div>
  )
}
