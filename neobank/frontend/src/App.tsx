import { useState } from 'react'
import Login from './pages/Login'

export default function App() {
  const [token, setToken] = useState<string | null>(null)

  if (!token) {
    return <Login onLoggedIn={setToken} />
  }
  return <h1>Zalogowano!</h1>
}