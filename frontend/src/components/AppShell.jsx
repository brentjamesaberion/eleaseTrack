import BottomNav from './BottomNav'
import Sidebar from './Sidebar'

/**
 * The frame around every page after login.
 * The CSS decides which menu is visible:
 *   phones / tablets (< 1024px wide) -> bottom nav
 *   laptops (>= 1024px)              -> sidebar on the left
 *
 * "children" is whatever you put between <AppShell> and </AppShell> (the page).
 */
export default function AppShell({ nav, user, onLogout, showBottomNav, children }) {
  let className = 'app app--signed-in'
  if (showBottomNav) className += ' app--bottom-nav'

  return (
    <div className={className}>
      <Sidebar items={nav} user={user} onLogout={onLogout} />
      <main className="app__main">{children}</main>
      {showBottomNav && <BottomNav items={nav} />}
    </div>
  )
}
