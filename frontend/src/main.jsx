import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import 'pretendard/dist/web/variable/pretendardvariable-dynamic-subset.css'
import '@fontsource/gaegu/korean-700.css'
import '@fontsource/gaegu/latin-700.css'
import '@fontsource/gowun-dodum/korean-400.css'
import '@fontsource/gowun-dodum/latin-400.css'
import './index.css'
import './styles/motion.css'
import App from './App.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
