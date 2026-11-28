import { useEffect, useState } from 'react'
import { Link } from 'react-router'

import ListRow from '../components/ListRow'
import PageHeader from '../components/PageHeader'
import StatCard from '../components/StatCard'
import StatusPill from '../components/StatusPill'
import { getData } from '../lib/api'
import { monthLabel, peso, shortDate, thisMonth } from '../lib/format'

/** /admin — the landlord's home page. Everything here is counted from 4 lists. */
export default function DashboardPage({ onLogout }) {
  const [properties, setProperties] = useState(null) // null = not loaded yet
  const [tenants, setTenants] = useState(null)
  const [payments, setPayments] = useState(null)
  const [utilities, setUtilities] = useState(null)

  // Ask the backend for the 4 lists and put them in state -> the page redraws with the data.
  async function loadEverything() {
    try {
      const propertyList = await getData('/api/properties')
      const tenantList = await getData('/api/tenants')
      const paymentList = await getData('/api/payments')
      const utilityList = await getData('/api/utilities')
      setProperties(propertyList)
      setTenants(tenantList)
      setPayments(paymentList)
      setUtilities(utilityList)
    } catch (err) {
      alert(err.message)
    }
  }

  // useEffect with [] runs ONCE, right after the page first appears.
  useEffect(() => {
    loadEverything()
  }, [])

  const header = (
    <PageHeader
      eyebrow={'Cebu City · ' + monthLabel(thisMonth())}
      title="Dashboard"
      action={
        <button type="button" className="link-btn hide-lg" onClick={onLogout}>
          Sign out
        </button>
      }
    />
  )

  if (properties === null || tenants === null || payments === null || utilities === null) {
    return (
      <div className="page">
        {header}
        <p>Loading…</p>
      </div>
    )
  }

  // ---- Count everything ----
  // The backend already worked out each tenant's rent status (tenant.rent), so we only count.
  const active = tenants.filter((t) => t.status === 'ACTIVE')

  let collected = 0 // approved rent payments for this month's bills
  for (const p of payments) {
    if (p.period === thisMonth() && p.status === 'APPROVED') {
      collected = collected + Number(p.amount)
    }
  }

  let expected = 0 // everyone's monthly rent added up
  for (const t of active) {
    expected = expected + Number(t.contract.monthlyRent)
  }

  const occupied = properties.filter((p) => p.status === 'OCCUPIED').length
  const pending = payments.filter((p) => p.status === 'PENDING').length
  // Utility bills past their due date that nobody has confirmed yet
  const lateUtilities = utilities.filter((u) => u.daysPastDue > 0).length

  // Tenants who still owe something: overdue ones first, then due soon.
  const overdueTenants = active.filter((t) => t.rent.status === 'OVERDUE')
  const dueSoonTenants = active.filter((t) => t.rent.status === 'DUE_SOON')
  const unpaid = overdueTenants.concat(dueSoonTenants) // concat = join two lists into one

  return (
    <div className="page">
      {header}

      <div className="dash-top">
        <section className="hero">
          <div className="hero__label">Rent collected this month</div>
          <div className="hero__amount">{peso(collected)}</div>
          <div className="hero__sub">of {peso(expected)} expected</div>
        </section>

        <div className="stats">
          <StatCard label="Occupied" value={occupied + ' / ' + properties.length} />
          <StatCard label="Rent overdue" value={overdueTenants.length} danger={overdueTenants.length > 0} />
          <StatCard label="To review" value={pending} />
          <StatCard label="Utilities late" value={lateUtilities} danger={lateUtilities > 0} />
        </div>
      </div>

      {lateUtilities > 0 && (
        <div className="notice notice--error" style={{ marginBottom: 16 }}>
          Utility bills past due and not confirmed: {lateUtilities}.{' '}
          <Link to="/admin/utilities" style={{ color: 'inherit', fontWeight: 700 }}>
            Send reminders
          </Link>
        </div>
      )}

      <h2 className="section-title">Rent still owed</h2>

      {unpaid.length === 0 && <div className="card empty">Everyone is paid up.</div>}

      <ul className="list list--grid">
        {unpaid.map((tenant) => (
          <li key={tenant.id}>
            <ListRow
              to={'/admin/tenants/' + tenant.id}
              badge={tenant.contract.propertyCode}
              title={tenant.fullName}
              subtitle={peso(tenant.rent.balance) + ' · due ' + shortDate(tenant.rent.dueDate)}
              right={<StatusPill status={tenant.rent.status} />}
            />
          </li>
        ))}
      </ul>
    </div>
  )
}
