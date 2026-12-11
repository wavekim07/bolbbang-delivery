import { NavLink, Outlet } from 'react-router'
import TabIcon from './TabIcon.jsx'

const TABS = [
  { to: '/', label: '홈', icon: 'home', end: true },
  { to: '/issue', label: '발행', icon: 'issue' },
  { to: '/balance', label: '잔고', icon: 'balance' },
  { to: '/recap', label: 'Recap', icon: 'recap' },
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
            {/* 우표 모양 탭: 톱니 테두리 + 안쪽 그림 */}
            <span className="tab-stamp"><span className="tab-in"><TabIcon name={t.icon} /><span>{t.label}</span></span></span>
          </NavLink>
        ))}
      </nav>
    </div>
  )
}
