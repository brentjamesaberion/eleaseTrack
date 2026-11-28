import { useEffect, useState } from 'react'

import FilterChips from '../components/FilterChips'
import ListRow from '../components/ListRow'
import PageHeader from '../components/PageHeader'
import StatusPill from '../components/StatusPill'
import { getData } from '../lib/api'
import { METHOD_LABEL, monthLabel, peso, shortDate, thisMonth } from '../lib/format'

const FILTERS = [
  { value: 'ALL', label: 'All' },
  { value: 'PENDING', label: 'Pending' },
  { value: 'APPROVED', label: 'Approved' },
  { value: 'REJECTED', label: 'Rejected' },
]

/** /admin/payments — every payment, newest first. */
export default function PaymentsPage() {
  const [payments, setPayments] = useState(null)
  const [tenants, setTenants] = useState(null)
  const [filter, setFilter] = useState('ALL')

  async function loadPayments() {
    try {
      const paymentList = await getData('/api/payments')
      const tenantList = await getData('/api/tenants')
      setPayments(paymentList)
      setTenants(tenantList)
    } catch (err) {
      alert(err.message)
    }
  }

  // useEffect with [] runs ONCE, right after the page first appears.
  useEffect(() => {
    loadPayments()
  }, [])

  if (payments === null || tenants === null) {
    return (
      <div className="page">
        <PageHeader eyebrow={monthLabel(thisMonth())} title="Payments" />
        <p>Loading…</p>
      </div>
    )
  }

  // Collected = approved payments for this month's bills.
  let collected = 0
  for (const p of payments) {
    if (p.period === thisMonth() && p.status === 'APPROVED') {
      collected = collected + Number(p.amount)
    }
  }

  // Unpaid = what every current tenant still owes (all months). The backend worked out tenant.rent.
  let unpaid = 0
  for (const t of tenants) {
    if (t.status === 'ACTIVE') {
      unpaid = unpaid + Number(t.rent.balance)
    }
  }

  // The payments to show, depending on the chip that is selected.
  let shown = payments
  if (filter !== 'ALL') {
    shown = payments.filter((p) => p.status === filter)
  }

  return (
    <div className="page">
      <PageHeader eyebrow={monthLabel(thisMonth())} title="Payments" />

      <section className="hero">
        <div className="hero__label">Collected</div>
        <div className="hero__amount">{peso(collected)}</div>
        <div className="hero__sub">{peso(unpaid)} still unpaid</div>
      </section>

      <FilterChips options={FILTERS} value={filter} onChange={setFilter} />

      {shown.length === 0 && <div className="card empty">No payments here.</div>}

      <ul className="list list--grid">
        {shown.map((p) => (
          <li key={p.id}>
            <ListRow
              to={'/admin/payments/' + p.id}
              badge={p.propertyCode}
              title={p.tenantName}
              subtitle={shortDate(p.submittedAt) + ' · ' + METHOD_LABEL[p.method] + ' · ' + peso(p.amount)}
              right={<StatusPill status={p.status} />}
            />
          </li>
        ))}
      </ul>
    </div>
  )
}
