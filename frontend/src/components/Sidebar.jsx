import { NavLink } from 'react-router'

/** The menu on the left on laptop screens. */
export default function Sidebar({ items, user, onLogout }) {
  return (
    <aside className="sidebar">
      <div className="sidebar__brand">
        <span className="sidebar__mark">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" strokeWidth="2.2">
            <path d="M3 10.5L12 4l9 6.5V20a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1z" />
            <path d="M9 21v-6h6v6" />
          </svg>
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
