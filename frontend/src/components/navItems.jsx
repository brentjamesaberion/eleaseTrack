// The menu items. Used by both the Sidebar (big screens) and the BottomNav (phones).
// Each item: the URL it opens, the text, and a small picture (an icon image).
// The icon images are .svg files in frontend/public/icons/ (from the free Lucide icon set).
// Files in "public" are served as-is, so public/icons/home.svg opens at "/icons/home.svg".

// alt="" because the text label next to the icon already says what it is.
function icon(file) {
  return <img className="nav-icon" src={'/icons/' + file} width="22" height="22" alt="" />
}

export const ADMIN_NAV = [
  { to: '/admin/tenants', label: 'Tenants', icon: icon('tenants.svg') },
  { to: '/admin/payments', label: 'Payments', icon: icon('payments.svg') },
  { to: '/admin/utilities', label: 'Utilities', icon: icon('utilities.svg') },
  { to: '/admin/properties', label: 'Properties', icon: icon('properties.svg') },
]

// "end: true" = only highlight Home when the URL is exactly /me (not /me/pay).
export const TENANT_NAV = [
  { to: '/me', label: 'Home', end: true, icon: icon('home.svg') },
  { to: '/me/pay', label: 'Pay rent', icon: icon('pay.svg') },
  { to: '/me/bills', label: 'Utilities', icon: icon('utilities.svg') },
]
