import { BrowserRouter, Routes, Route } from 'react-router'
import { SquirrelSprite } from './components/Squirrel.jsx'
import TabLayout from './components/TabLayout.jsx'
import { AuthProvider } from './auth/AuthContext.jsx'
import RequireAuth from './auth/RequireAuth.jsx'
import LoginPage from './pages/LoginPage.jsx'
import HomePage from './pages/HomePage.jsx'
import IssuePage from './pages/IssuePage.jsx'
import IssueWritePage from './pages/IssueWritePage.jsx'
import IssueDonePage from './pages/IssueDonePage.jsx'
import Placeholder from './pages/Placeholder.jsx'

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <SquirrelSprite />
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route element={<RequireAuth />}>
            <Route element={<TabLayout />}>
              <Route index element={<HomePage />} />
              <Route path="issue" element={<IssuePage />} />
              <Route path="issue/write" element={<IssueWritePage />} />
              <Route path="issue/done/:id" element={<IssueDonePage />} />
              <Route path="balance" element={<Placeholder code="S8" title="잔고" />} />
              <Route path="recap" element={<Placeholder code="S9" title="2026 Recap" pose="yay" />} />
              <Route path="promises/:id" element={<Placeholder code="S6" title="영수증 상세" />} />
            </Route>
          </Route>
          <Route path="*" element={<div className="phone"><Placeholder code="404" title="여긴 아무것도 없어요" pose="worry" /></div>} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}
