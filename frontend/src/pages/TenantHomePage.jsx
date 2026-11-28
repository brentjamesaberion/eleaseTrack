import { useEffect, useState } from 'react'
import { Link } from 'react-router'

import PageHeader from '../components/PageHeader'
import StatusPill from '../components/StatusPill'
import { getData } from '../lib/api'
import { monthLabel, peso, shortDate } from '../lib/format'

/** /me — the tenant's home. tenantId comes from App (who logged in). */
export default function TenantHomePage({ tenantId, onLogout }) {
  const [tenant, setTenant] = useState(null)
  const [payments, setPayments] = useState(null)
  const [utilities, setUtilities] = useState(null)

  async function loadEverything() {
    try {
      const tenantData = await getData('/api/tenants/' + tenantId)
      const paymentList = await getData('/api/payments?tenantId=' + tenantId)
      const utilityList = await getData('/api/utilities?tenantId=' + tenantId)
      setTenant(tenantData)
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

  const signOut = (
    <button type="button" className="link-btn hide-lg" onClick={onLogout}>
      Sign out
    </button>
  )

  if (tenant === null || payments === null || utilities === null) {
    return (
      <div className="page">
        <PageHeader title="Hi" action={signOut} />
        <p>Loading…</p>
      </div>
    )
  }

  const rent = tenant.rent // worked out by the backend: { status, balance, dueDate }
  const firstName = tenant.fullName.split(' ')[0]
  const pendingCount = payments.filter((p) => p.status === 'PENDING').length
  const utilitiesToConfirm = utilities.filter((u) => u.status === 'UNCONFIRMED').length

  return (
    <div className="page">
      <PageHeader
        eyebrow={'Property ' + tenant.contract.propertyCode + ' · Cebu City'}
        title={'Hi, ' + firstName}
        action={signOut}
      />

      <div className="split">
        <div className="split__col">
          <section className="hero">
            {rent.status === 'PAID' && (
              <div>
                <div className="hero__label">You&rsquo;re paid up</div>
                <div className="hero__amount">{peso(tenant.contract.monthlyRent)}</div>
                <div className="hero__sub">Next rent due {shortDate(rent.dueDate)}</div>
              </div>
            )}

            {rent.status !== 'PAID' && (
              <div>
                <div className="hero__label">
                  {rent.status === 'OVERDUE' ? 'Overdue since' : 'Rent due'} {shortDate(rent.dueDate)}
                </div>
                <div className="hero__amount">{peso(rent.balance)}</div>
                {pendingCount > 0 && <div className="hero__sub">Your proof is waiting for approval.</div>}
              </div>
            )}

            <Link to="/me/pay" className="btn btn--on-teal btn--block" style={{ marginTop: 14 }}>
              Upload GCash proof
            </Link>
          </section>

          {utilitiesToConfirm > 0 && (
            <Link to="/me/bills" className="notice notice--info" style={{ display: 'block' }}>
              Water/electric bills to confirm: {utilitiesToConfirm}. Tap to open.
            </Link>
          )}
        </div>

        <div className="split__col">
          <section className="card">
            <h2 className="card__title">Payment history</h2>
            {payments.length === 0 && <p className="row__sub">No payments yet.</p>}
            <dl className="kv">
              {payments.map((p) => (
                <div key={p.id} className="kv__row" style={{ alignItems: 'center' }}>
                  <dt style={{ color: 'var(--text)' }}>
                    {monthLabel(p.period)}
                    <div className="row__sub">{peso(p.amount)}</div>
                  </dt>
                  <dd>
                    {/* An approved payment shows the green "Paid" pill */}
                    <StatusPill status={p.status === 'APPROVED' ? 'PAID' : p.status} />
                  </dd>
                </div>
              ))}
            </dl>
          </section>
        </div>
      </div>
    </div>
  )
}
