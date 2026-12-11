import { Navigate, Outlet, useLocation } from 'react-router'
import { useAuth } from './AuthContext.jsx'
import Squirrel from '../components/Squirrel.jsx'

// 로그인해야 들어가는 화면을 감쌈. 안 했으면 로그인 화면으로 보내고, 로그인 뒤 원래 화면으로 돌아옴
export default function RequireAuth() {
  const { user } = useAuth()
  const location = useLocation()

  if (user === undefined) {
    return (
      <div className="phone">
        <section className="page center">
          <Squirrel pose="idle" size={120} label="확인 중" />
          <p className="muted">볼 속을 확인하는 중…</p>
        </section>
      </div>
    )
  }
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />
  return <Outlet />
}
