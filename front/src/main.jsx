import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
import 'bootstrap/dist/css/bootstrap.min.css'
import './App.css'
import './index.css'
import App from './App'
import { MessageProvider } from './common/ConfirmDialog'

createRoot(document.getElementById('root')).render(
  <BrowserRouter>
    <MessageProvider><App /></MessageProvider>
  </BrowserRouter>,
)
