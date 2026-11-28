import { NavLink } from 'react-router'

/** The bar at the bottom on phones. NavLink is a link that knows if it's the current page. */
export default function BottomNav({ items }) {
  return (
    <nav className="bottom-nav">
      {items.map((item) => (
        <NavLink key={item.to} to={item.to} end={item.end}>
          {item.icon}
          {item.label}
        </NavLink>
      ))}
    </nav>
  )
}
