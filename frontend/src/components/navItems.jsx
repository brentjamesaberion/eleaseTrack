// The menu items. Used by both the Sidebar (big screens) and the BottomNav (phones).
// Each item: the URL it opens, the text, and a small picture (an SVG drawing).
// The line color and thickness of these icons are set in global.css (.nav-icon).

const homeIcon = (
  <svg className="nav-icon" width="22" height="22" viewBox="0 0 24 24">
    <path d="M3 10.5 12 4l9 6.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z" />
  </svg>
)

const tenantsIcon = (
  <svg className="nav-icon" width="22" height="22" viewBox="0 0 24 24">
    <circle cx="9" cy="8" r="3.5" />
    <path d="M2.5 20a6.5 6.5 0 0 1 13 0" />
    <path d="M16 4.5a3.5 3.5 0 0 1 0 7M18 14a6.5 6.5 0 0 1 3.5 6" />
  </svg>
)

const paymentsIcon = (
  <svg className="nav-icon" width="22" height="22" viewBox="0 0 24 24">
    <rect x="2.5" y="5" width="19" height="14" rx="2" />
    <path d="M2.5 10h19M6.5 15h4" />
  </svg>
)

const propertiesIcon = (
  <svg className="nav-icon" width="22" height="22" viewBox="0 0 24 24">
    <rect x="3" y="3" width="7.5" height="7.5" rx="1.5" />
    <rect x="13.5" y="3" width="7.5" height="7.5" rx="1.5" />
    <rect x="3" y="13.5" width="7.5" height="7.5" rx="1.5" />
    <rect x="13.5" y="13.5" width="7.5" height="7.5" rx="1.5" />
  </svg>
)

const payIcon = (
  <svg className="nav-icon" width="22" height="22" viewBox="0 0 24 24">
    <path d="M12 19V5M5 12l7-7 7 7" />
  </svg>
)

// A lightning bolt for water/electric bills
const utilityIcon = (
  <svg className="nav-icon" width="22" height="22" viewBox="0 0 24 24">
    <path d="M13 2 4 14h7l-1 8 9-12h-7z" />
  </svg>
)

// "end: true" = only highlight Home when the URL is exactly /admin (not /admin/tenants).
export const ADMIN_NAV = [
  { to: '/admin', label: 'Home', end: true, icon: homeIcon },
  { to: '/admin/tenants', label: 'Tenants', icon: tenantsIcon },
  { to: '/admin/payments', label: 'Payments', icon: paymentsIcon },
  { to: '/admin/utilities', label: 'Utilities', icon: utilityIcon },
  { to: '/admin/properties', label: 'Properties', icon: propertiesIcon },
]

export const TENANT_NAV = [
  { to: '/me', label: 'Home', end: true, icon: homeIcon },
  { to: '/me/pay', label: 'Pay rent', icon: payIcon },
  { to: '/me/bills', label: 'Utilities', icon: utilityIcon },
]
