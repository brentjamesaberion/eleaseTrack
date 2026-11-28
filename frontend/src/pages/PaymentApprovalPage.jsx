import { useEffect, useState } from 'react'
import { useParams } from 'react-router'

import PageHeader from '../components/PageHeader'
import StatusPill from '../components/StatusPill'
import { getData, sendData } from '../lib/api'
import { METHOD_LABEL, longDate, monthLabel, peso } from '../lib/format'

/** /admin/payments/:id — look at the screenshot, then Approve or Reject. */
export default function PaymentApprovalPage() {
  const { id } = useParams() // reads ":id" from the URL:  /admin/payments/7  ->  id = "7"
  const [payment, setPayment] = useState(null)

  async function loadPayment() {
    try {
      const data = await getData('/api/payments/' + id)
      setPayment(data)
    } catch (err) {
      alert(err.message)
    }
  }

  // useEffect with [] runs ONCE, right after the page first appears.
  useEffect(() => {
    loadPayment()
  }, [])

  // action is 'approve' or 'reject'. The backend sends back the changed payment,
  // we put it in state, and the page redraws with the new status.
  async function decide(action) {
    try {
      const updated = await sendData('PUT', '/api/payments/' + id + '/' + action)
      setPayment(updated)
    } catch (err) {
      alert(err.message) // e.g. "This payment was already approved" (409)
    }
  }

  if (payment === null) {
    return (
      <div className="page">
        <PageHeader title="Payment" backTo="/admin/payments" />
        <p>Loading…</p>
      </div>
    )
  }

  // The backend sends the picture itself from this URL, so a normal <img> can show it.
  const proofUrl = '/api/payments/' + id + '/proof'

  return (
    <div className="page">
      <PageHeader eyebrow={'Property ' + payment.propertyCode} title={payment.tenantName} backTo="/admin/payments" />

      <div className="split">
        <div className="split__col">
          {payment.status === 'APPROVED' && (
            <div className="notice notice--success">
              Approved. {peso(payment.amount)} is counted toward {monthLabel(payment.period)}.
            </div>
          )}
          {payment.status === 'REJECTED' && (
            <div className="notice notice--error">Rejected. It does not count toward {monthLabel(payment.period)}.</div>
          )}

          <section className="card">
            <dl className="kv">
              <div className="kv__row">
                <dt>Amount</dt>
                <dd style={{ fontWeight: 700 }}>{peso(payment.amount)}</dd>
              </div>
              <div className="kv__row">
                <dt>For the month of</dt>
                <dd>{monthLabel(payment.period)}</dd>
              </div>
              <div className="kv__row">
                <dt>Method</dt>
                <dd>{METHOD_LABEL[payment.method]}</dd>
              </div>
              <div className="kv__row">
                <dt>Reference no.</dt>
                <dd>{payment.referenceNumber || '—'}</dd>
              </div>
              <div className="kv__row">
                <dt>Sent</dt>
                <dd>{longDate(payment.submittedAt)}</dd>
              </div>
              <div className="kv__row" style={{ alignItems: 'center' }}>
                <dt>Status</dt>
                <dd>
                  <StatusPill status={payment.status} />
                </dd>
              </div>
            </dl>
          </section>
        </div>

        <div className="split__col">
          <section className="card">
            <h2 className="card__title">Payment proof</h2>
            {payment.hasProof && (
              <a className="proof" href={proofUrl} target="_blank" rel="noreferrer">
                <img src={proofUrl} alt="Payment screenshot" />
              </a>
            )}
            {!payment.hasProof && <div className="proof">No screenshot attached</div>}
          </section>

          {/* The buttons only show while the payment is still waiting. */}
          {payment.status === 'PENDING' && (
            <div className="btn-row">
              <button type="button" className="btn btn--danger" onClick={() => decide('reject')}>
                Reject
              </button>
              <button type="button" className="btn btn--primary" onClick={() => decide('approve')}>
                Approve
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
