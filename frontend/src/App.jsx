import { useState } from 'react'
import { Navigate, Route, Routes, useNavigate } from 'react-router'

import AppShell from './components/AppShell'
import { ADMIN_NAV, TENANT_NAV } from './components/navItems'
import AddTenantPage from './pages/AddTenantPage'
import LoginPage from './pages/LoginPage'
import MyBillsPage from './pages/MyBillsPage'
import PaymentApprovalPage from './pages/PaymentApprovalPage'
import PaymentsPage from './pages/PaymentsPage'
import PropertiesPage from './pages/PropertiesPage'
import SendPaymentPage from './pages/SendPaymentPage'
import TenantDetailPage from './pages/TenantDetailPage'
import TenantHomePage from './pages/TenantHomePage'
import TenantsPage from './pages/TenantsPage'
import UtilityBoardPage from './pages/UtilityBoardPage'

// Remember who is logged in even after a page refresh.
// localStorage is a small storage box in the browser that keeps text.
function loadSavedUser() {
  const saved = localStorage.getItem('user')
  if (saved === null) return null
  return JSON.parse(saved) // text -> object
}

/**
 * The top of the app. It holds ONE piece of state: who is logged in.
 *   user = null                                      -> show the Login page
 *   user = { role: 'ADMIN', name: 'Landlord' }        -> show the landlord pages
 *   user = { role: 'TENANT', name, tenantId: 3 }     -> show the tenant pages
 */
export default function App() {
  const [user, setUser] = useState(loadSavedUser())
  const navigate = useNavigate()

  function handleLogin(loggedInUser) {
    setUser(loggedInUser)
    localStorage.setItem('user', JSON.stringify(loggedInUser)) // object -> text
  }

  function handleLogout() {
    setUser(null)
    localStorage.removeItem('user')
    navigate('/') // also change the address bar, so it doesn't still say /me/pay
  }

  // 1. Nobody logged in
  if (user === null) {
    return <LoginPage onLogin={handleLogin} />
  }

  // Puts a page inside the frame (sidebar + bottom nav).
  // showBottomNav is false for sub-pages like "Add tenant": they have a back arrow instead.
  function inFrame(page, nav, showBottomNav) {
    return (
      <AppShell nav={nav} user={user} onLogout={handleLogout} showBottomNav={showBottomNav}>
        {page}
      </AppShell>
    )
  }

  // 2. The landlord.
  // <Routes> looks at the URL in the browser and shows the ONE <Route> whose path matches.
  // ":id" means "any value here"; the page reads it with useParams().
  if (user.role === 'ADMIN') {
    return (
      <Routes>
        <Route path="/admin/tenants" element={inFrame(<TenantsPage onLogout={handleLogout} />, ADMIN_NAV, true)} />
        <Route path="/admin/tenants/new" element={inFrame(<AddTenantPage />, ADMIN_NAV, false)} />
        <Route path="/admin/tenants/:id" element={inFrame(<TenantDetailPage />, ADMIN_NAV, false)} />
        <Route path="/admin/payments" element={inFrame(<PaymentsPage />, ADMIN_NAV, true)} />
        <Route path="/admin/payments/:id" element={inFrame(<PaymentApprovalPage />, ADMIN_NAV, false)} />
        <Route path="/admin/utilities" element={inFrame(<UtilityBoardPage />, ADMIN_NAV, true)} />
        <Route path="/admin/properties" element={inFrame(<PropertiesPage />, ADMIN_NAV, true)} />
        {/* path="*" = any other URL. <Navigate> sends the browser to the Tenants page instead. */}
        <Route path="*" element={<Navigate to="/admin/tenants" replace />} />
      </Routes>
    )
  }

  // 3. A tenant. We pass their tenantId down as a prop so pages load only THEIR data.
  const tenantId = user.tenantId
  return (
    <Routes>
      <Route path="/me" element={inFrame(<TenantHomePage tenantId={tenantId} onLogout={handleLogout} />, TENANT_NAV, true)} />
      <Route path="/me/pay" element={inFrame(<SendPaymentPage tenantId={tenantId} />, TENANT_NAV, false)} />
      <Route path="/me/bills" element={inFrame(<MyBillsPage tenantId={tenantId} />, TENANT_NAV, true)} />
      <Route path="*" element={<Navigate to="/me" replace />} />
    </Routes>
  )
}
