import { Link } from 'react-router'

/**
 * The title at the top of each page.
 *   title   = big text
 *   eyebrow = small grey text above the title (optional)
 *   backTo  = if given, shows a back arrow that goes to this URL (optional)
 *   action  = something on the right, e.g. an "Add" button (optional)
 */
export default function PageHeader({ title, eyebrow, backTo, action }) {
  let className = 'page-header'
  if (backTo) className = 'page-header page-header--sub'

  return (
    <header className={className}>
      {backTo && (
        <Link to={backTo} className="back-btn" aria-label="Go back">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
            <path d="M15 18l-6-6 6-6" />
          </svg>
        </Link>
      )}
      <div className="page-header__text">
        {eyebrow && <div className="page-header__eyebrow">{eyebrow}</div>}
        <h1 className="page-header__title">{title}</h1>
      </div>
      {action && <div style={{ marginLeft: 'auto' }}>{action}</div>}
    </header>
  )
}
