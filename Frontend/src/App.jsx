import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth, homeFor } from './context/AuthContext'
import Layout from './components/Layout'
import { Login, Register } from './pages/Auth'
import CustomerDashboard from './pages/CustomerDashboard'
import SubmitComplaint from './pages/SubmitComplaint'
import MyComplaints from './pages/MyComplaints'
import ComplaintDetail from './pages/ComplaintDetail'
import Worklist from './pages/Worklist'
import AdminDashboard from './pages/AdminDashboard'
import Settings from './pages/Settings'
import Analytics from './pages/Analytics'

// Role guard (server still enforces roles – SRS NFR-16)
function Guard({ roles }) {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  if (!roles.includes(user.role)) return <Navigate to={homeFor(user.role)} replace />
  return <Layout />
}

export default function App() {
  const { user } = useAuth()
  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to={homeFor(user.role)} /> : <Login />} />
      <Route path="/register" element={<Register />} />
      <Route element={<Guard roles={['CUSTOMER']} />}>
        <Route path="/dashboard" element={<CustomerDashboard />} />
        <Route path="/submit" element={<SubmitComplaint />} />
        <Route path="/complaints" element={<MyComplaints />} />
      </Route>
      <Route element={<Guard roles={['CUSTOMER','ADMIN']} />}>
        <Route path="/complaints/:id" element={<ComplaintDetail />} />
      </Route>
      <Route element={<Guard roles={['ADMIN']} />}><Route path="/worklist" element={<Worklist />} /></Route>
      <Route element={<Guard roles={['ADMIN']} />}>
        <Route path="/admin" element={<AdminDashboard />} />
        <Route path="/analytics" element={<Analytics />} />
        <Route path="/settings" element={<Settings />} />
      </Route>
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  )
}
