import { useEffect, useState } from 'react'
import { Link } from 'react-router'

import FilterChips from '../components/FilterChips'
import ListRow from '../components/ListRow'
import PageHeader from '../components/PageHeader'
import StatusPill from '../components/StatusPill'
import { getData } from '../lib/api'
import { peso } from '../lib/format'

const FILTERS = [
  { value: 'ALL', label: 'All' },
  { value: 'PAID', label: 'Paid' },
  { value: 'DUE_SOON', label: 'Due soon' },
  { value: 'OVERDUE', label: 'Overdue' },
  { value: 'MOVED_OUT', label: 'Moved out' },
]

/** The pill for one tenant: their rent status, or "Moved out". */
function tenantStatus(tenant) {
  if (tenant.status === 'MOVED_OUT') return 'MOVED_OUT'
  return tenant.rent.status
}

/** /admin/tenants — the landlord's first page after login. Search + filter happen right here in the browser, no extra requests. */
export default function TenantsPage({ onLogout }) {
  const [tenants, setTenants] = useState(null)
  const [search, setSearch] = useState('')
  const [filter, setFilter] = useState('ALL')

  async function loadTenants() {
    try {
      const list = await getData('/api/tenants')
      setTenants(list)
    } catch (err) {
      alert(err.message)
    }
  }

  // useEffect with [] runs ONCE, right after the page first appears.
  useEffect(() => {
    loadTenants()
  }, [])

  const header = (
    <PageHeader
      title="Tenants"
      action={
        <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
          {/* Phones have no sidebar, so the landlord signs out here (hidden on big screens) */}
          <button type="button" className="link-btn hide-lg" onClick={onLogout}>
            Sign out
          </button>
          <Link to="/admin/tenants/new" className="btn btn--primary btn--small">
            Add tenant
          </Link>
        </div>
      }
    />
  )

  if (tenants === null) {
    return (
      <div className="page">
        {header}
        <p>Loading…</p>
      </div>
    )
  }

  // Build the list to show. This runs again every time state changes (typing, clicking a chip).
  // Step 1: the chip.
  let rows
  if (filter === 'ALL') {
    rows = tenants.filter((t) => t.status === 'ACTIVE') // "All" = everyone still renting
  } else {
    rows = tenants.filter((t) => tenantStatus(t) === filter)
  }

  // Step 2: the search box. Keep tenants whose name or property code contains the text.
  const text = search.trim().toLowerCase()
  if (text !== '') {
    rows = rows.filter((t) => {
      const name = t.fullName.toLowerCase()
      const code = t.contract.propertyCode.toLowerCase()
      return name.includes(text) || code.includes(text)
    })
  }

  return (
    <div className="page">
      {header}

      <div className="toolbar">
        <div className="search">
          <img src="/icons/search.svg" width="18" height="18" alt="" />
          <input
            type="search"
            className="input"
            placeholder="Search name or property"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
        <FilterChips options={FILTERS} value={filter} onChange={setFilter} />
      </div>

      {rows.length === 0 && <div className="card empty">No tenants match.</div>}

      <ul className="list list--grid">
        {rows.map((tenant) => (
          <li key={tenant.id}>
            <ListRow
              to={'/admin/tenants/' + tenant.id}
              badge={tenant.contract.propertyCode}
              title={tenant.fullName}
              subtitle={peso(tenant.contract.monthlyRent) + ' / month'}
              right={<StatusPill status={tenantStatus(tenant)} />}
            />
          </li>
        ))}
      </ul>
    </div>
  )
}
