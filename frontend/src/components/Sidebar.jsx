import { NavLink } from 'react-router'

/** The menu on the left on laptop screens. */
export default function Sidebar({ items, user, onLogout }) {
  return (
    <aside className="sidebar">
      <div className="sidebar__brand">
        <span className="sidebar__mark">
          <img src="/icons/logo.svg" width="20" height="20" alt="" />
        </span>
        <span>
          <span className="sidebar__name">eLeaseTrack</span>
          <span className="sidebar__property">Cebu City</span>
        </span>
      </div>

      <nav className="sidebar__nav">
        {items.map((item) => (
          <NavLink key={item.to} to={item.to} end={item.end}>
            {item.icon}
            {item.label}
          </NavLink>
        ))}
      </nav>

      <div className="sidebar__footer">
        <span className="sidebar__role">{user.name}</span>
        <button type="button" className="link-btn" onClick={onLogout}>
          Sign out
        </button>
      </div>
    </aside>
  )
}
