import { BrowserRouter, Routes, Route } from 'react-router'
import TabLayout from './components/TabLayout.jsx'
import { AuthProvider } from './auth/AuthContext.jsx'
import RequireAuth from './auth/RequireAuth.jsx'
import LoginPage from './pages/LoginPage.jsx'
import HomePage from './pages/HomePage.jsx'
import IssuePage from './pages/IssuePage.jsx'
import IssueWritePage from './pages/IssueWritePage.jsx'
import IssueDonePage from './pages/IssueDonePage.jsx'
import PromisePage from './pages/PromisePage.jsx'
import Placeholder from './pages/Placeholder.jsx'
import BalancePage from './pages/BalancePage.jsx'
import RecapPage from './pages/RecapPage.jsx'
import SketchDefs from './components/SketchDefs.jsx'

export default function App() {
  return (
    <BrowserRouter>
      <SketchDefs />
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route element={<RequireAuth />}>
            <Route element={<TabLayout />}>
              <Route index element={<HomePage />} />
              <Route path="issue" element={<IssuePage />} />
              <Route path="issue/write" element={<IssueWritePage />} />
              <Route path="issue/done/:id" element={<IssueDonePage />} />
              <Route path="balance" element={<BalancePage />} />
              <Route path="recap" element={<RecapPage />} />
              <Route path="promises/:id" element={<PromisePage />} />
            </Route>
          </Route>
          <Route path="*" element={<div className="phone"><Placeholder code="404" title="여긴 아무것도 없어요" pose="worry" /></div>} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}
