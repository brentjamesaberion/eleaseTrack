import { useEffect, useState } from 'react'
import { useParams } from 'react-router'

import PageHeader from '../components/PageHeader'
import StatusPill from '../components/StatusPill'
import { getData, sendData } from '../lib/api'
import { initials, longDate, monthLabel, peso } from '../lib/format'

/** The text for one month's bill, e.g. "P 4,500 left of P 15,000" */
function billText(bill) {
  if (bill.coveredByAdvance) return 'Paid by advance'
  if (Number(bill.balance) === 0) return 'Paid'
  if (Number(bill.paidAmount) > 0) return peso(bill.balance) + ' left of ' + peso(bill.amountDue)
  return peso(bill.amountDue) + ' unpaid'
}

/** /admin/tenants/:id */
export default function TenantDetailPage() {
  const { id } = useParams() // reads ":id" from the URL:  /admin/tenants/3  ->  id = "3"
  const [tenant, setTenant] = useState(null)
  const [bills, setBills] = useState(null)
  const [payments, setPayments] = useState(null)

  async function loadTenant() {
    try {
      const tenantData = await getData('/api/tenants/' + id)
      const billList = await getData('/api/billings?tenantId=' + id)
      const paymentList = await getData('/api/payments?tenantId=' + id)
      setTenant(tenantData)
      setBills(billList)
      setPayments(paymentList)
    } catch (err) {
      alert(err.message)
    }
  }

  // useEffect with [] runs ONCE, right after the page first appears.
  useEffect(() => {
    loadTenant()
  }, [])

  // The tenant leaves: the backend archives them and frees the property.
  async function moveOut() {
    // confirm() shows an OK / Cancel box and gives back true (OK) or false (Cancel)
    const sure = confirm('Move ' + tenant.fullName + ' out? Their property becomes vacant. Their payment history is kept.')
    if (!sure) return

    try {
      await sendData('PUT', '/api/tenants/' + id + '/move-out')
      loadTenant() // ask the backend again so the page shows "Moved out"
    } catch (err) {
      alert(err.message)
    }
  }

  if (tenant === null || bills === null || payments === null) {
    return (
      <div className="page">
        <PageHeader title="Tenant details" backTo="/admin/tenants" />
        <p>Loading…</p>
      </div>
    )
  }

  const contract = tenant.contract
  const movedOut = tenant.status === 'MOVED_OUT'

  let pillStatus = 'MOVED_OUT'
  if (!movedOut) pillStatus = tenant.rent.status

  // The backend sends bills oldest first. slice() makes a copy, reverse() flips it: newest first.
  const newestBillsFirst = bills.slice().reverse()

  return (
    <div className="page">
      <PageHeader title="Tenant details" backTo="/admin/tenants" />

      <div className="split">
        <div className="split__col">
          <section className="card row" style={{ cursor: 'default', gap: 14 }}>
            <span className="avatar avatar--lg">{initials(tenant.fullName)}</span>
            <div className="row__body">
              <h2 style={{ margin: 0, fontSize: 18, fontWeight: 700 }}>{tenant.fullName}</h2>
              <div className="row__sub">
                Property {contract.propertyCode} · {tenant.phone}
              </div>
            </div>
            <StatusPill status={pillStatus} />
          </section>

          <section className="card">
            <dl className="kv">
              <div className="kv__row">
                <dt>Monthly rent</dt>
                <dd>{peso(contract.monthlyRent)}</dd>
              </div>

              {!movedOut && (
                <div className="kv__row">
                  <dt>Balance</dt>
                  <dd className={tenant.rent.balance > 0 ? 'text-danger' : ''}>{peso(tenant.rent.balance)}</dd>
                </div>
              )}

              {!movedOut && (
                <div className="kv__row">
                  <dt>{tenant.rent.status === 'PAID' ? 'Next due' : 'Owed since'}</dt>
                  <dd>{longDate(tenant.rent.dueDate)}</dd>
                </div>
              )}

              <div className="kv__row">
                <dt>Due every month on day</dt>
                <dd>{contract.dueDay}</dd>
              </div>
              <div className="kv__row">
                <dt>Move-in</dt>
                <dd>{longDate(contract.startDate)}</dd>
              </div>
              {movedOut && (
                <div className="kv__row">
                  <dt>Moved out</dt>
                  <dd>{longDate(contract.endDate)}</dd>
                </div>
              )}
              <div className="kv__row">
                <dt>Deposit / advance</dt>
                <dd>
                  {peso(contract.depositAmount)} / {peso(contract.advanceAmount)}
                </dd>
              </div>
              <div className="kv__row">
                <dt>Login</dt>
                <dd>{tenant.username || 'No login'}</dd>
              </div>
            </dl>
          </section>

          {!movedOut && (
            <button type="button" className="btn btn--danger btn--block" onClick={moveOut}>
              Move out
            </button>
          )}
        </div>

        <div className="split__col">
          <section className="card">
            <h2 className="card__title">Monthly bills</h2>
            {bills.length === 0 && <p className="row__sub">No bills.</p>}
            <dl className="kv">
              {newestBillsFirst.map((bill) => (
                <div key={bill.id} className="kv__row">
                  <dt>{monthLabel(bill.period)}</dt>
                  <dd className={Number(bill.balance) > 0 ? 'text-danger' : ''}>{billText(bill)}</dd>
                </div>
              ))}
            </dl>
          </section>

          <section className="card">
            <h2 className="card__title">Payments sent</h2>
            {payments.length === 0 && <p className="row__sub">No payments yet.</p>}
            <dl className="kv">
              {payments.map((p) => (
                <div key={p.id} className="kv__row" style={{ alignItems: 'center' }}>
                  <dt>
                    {monthLabel(p.period)}
                    <div className="row__sub">sent {longDate(p.submittedAt)}</div>
                  </dt>
                  <dd style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
                    {peso(p.amount)} <StatusPill status={p.status} />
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
