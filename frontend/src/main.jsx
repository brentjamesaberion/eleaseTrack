// The very first file that runs. It puts <App /> inside <div id="root"> in index.html.
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'

import App from './App'
import './styles/global.css'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    {/* BrowserRouter lets us show different pages for different URLs (/admin, /me ...) */}
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>,
)
