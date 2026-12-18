import {Routes, Route, Navigate} from "react-router-dom"
import Login from './pages/Login'
import Register from "./pages/Register.tsx";
import ProtectedRoute from "./auth/ProtectedRoute.tsx";
import Accounts from "./pages/Accounts.tsx";
import Transfer from "./pages/Transfer.tsx";
import Notifications from "./pages/Notifications.tsx";
import Exchange from "./pages/Exchange.tsx";
import History from "./pages/History.tsx";
import Layout from "./components/Layout.tsx"

export default function App() {

  return (
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route element={<ProtectedRoute />}>
          <Route element={<Layout />}>
            <Route path="/accounts" element={<Accounts />} />
            <Route path="/transfer" element={<Transfer />} />
            <Route path="/history" element={<History />} />
            <Route path="/notifications" element={<Notifications />} />
            <Route path="/exchange" element={<Exchange />} />
          </Route>
        </Route>

        <Route path="*" element={<Navigate to="/accounts" replace />} />
      </Routes>
  )
}