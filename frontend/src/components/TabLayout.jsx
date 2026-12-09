import { NavLink, Outlet } from 'react-router'

const TABS = [
  { to: '/', label: '홈', end: true },
  { to: '/issue', label: '발행' },
  { to: '/balance', label: '잔고' },
  { to: '/recap', label: 'Recap' },
]

// 하단 탭이 있는 화면들의 틀 (S2·S3·S8·S9)
export default function TabLayout() {
  return (
    <div className="phone">
      <main className="content">
        <Outlet />
      </main>
      <nav className="tabs">
        {TABS.map((t) => (
          <NavLink key={t.to} to={t.to} end={t.end} className={({ isActive }) => (isActive ? 'on' : '')}>
            {t.label}
          </NavLink>
        ))}
      </nav>
    </div>
  )
}
