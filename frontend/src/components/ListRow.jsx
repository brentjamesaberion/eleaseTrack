import { Link } from 'react-router'

/**
 * One card in a list: a circle on the left (badge), a title + subtitle, something on the right.
 * Clicking the row opens the page at "to".
 */
export default function ListRow({ badge, title, subtitle, right, to }) {
  return (
    <Link to={to} className="card row">
      <span className="avatar">{badge}</span>
      <span className="row__body">
        <span className="row__title" style={{ display: 'block' }}>{title}</span>
        <span className="row__sub" style={{ display: 'block' }}>{subtitle}</span>
      </span>
      {right}
    </Link>
  )
}
