import { BrowserRouter, Routes, Route } from 'react-router'
import { SquirrelSprite } from './components/Squirrel.jsx'
import TabLayout from './components/TabLayout.jsx'
import HomePage from './pages/HomePage.jsx'
import Placeholder from './pages/Placeholder.jsx'

export default function App() {
  return (
    <BrowserRouter>
      <SquirrelSprite />
      <Routes>
        <Route path="/login" element={<div className="phone"><Placeholder code="S1" title="볼빵빵 배달부" /></div>} />
        <Route element={<TabLayout />}>
          <Route index element={<HomePage />} />
          <Route path="issue" element={<Placeholder code="S3·S4·S5" title="어떤 약속인가요?" pose="run" />} />
          <Route path="balance" element={<Placeholder code="S8" title="잔고" />} />
          <Route path="recap" element={<Placeholder code="S9" title="2026 Recap" pose="yay" />} />
          <Route path="promises/:id" element={<Placeholder code="S6" title="영수증 상세" />} />
        </Route>
        <Route path="*" element={<div className="phone"><Placeholder code="404" title="여긴 아무것도 없어요" pose="worry" /></div>} />
      </Routes>
    </BrowserRouter>
  )
}
