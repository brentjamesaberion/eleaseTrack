import { useEffect, useState } from 'react'
import { Link } from 'react-router'

import { SelectField, TextField } from '../components/Field'
import PageHeader from '../components/PageHeader'
import { getData, sendData } from '../lib/api'
import { METHOD_LABEL, monthLabel, peso } from '../lib/format'

/** /me/pay — the tenant sends proof of payment for one of their monthly bills. */
export default function SendPaymentPage({ tenantId }) {
  const [bills, setBills] = useState(null) // only the bills that still have something to pay
  const [sent, setSent] = useState(false) // true after the payment was sent

  // The form
  const [billingId, setBillingId] = useState('')
  const [method, setMethod] = useState('GCASH')
  const [amount, setAmount] = useState('')
  const [referenceNumber, setReferenceNumber] = useState('')
  const [picture, setPicture] = useState('') // the screenshot as text ("data:image/png;base64,...")
  const [error, setError] = useState('')

  async function loadBills() {
    try {
      const list = await getData('/api/billings?tenantId=' + tenantId)
      const unpaid = list.filter((b) => Number(b.balance) > 0)
      setBills(unpaid)

      // Start the form on the oldest unpaid month, with what is left to pay on it.
      if (unpaid.length > 0) {
        setBillingId(String(unpaid[0].id))
        setAmount(String(unpaid[0].balance))
      }
    } catch (err) {
      alert(err.message)
    }
  }

  // useEffect with [] runs ONCE, right after the page first appears.
  useEffect(() => {
    loadBills()
  }, [])

  // Choosing another month fills in what is left to pay on it.
  function chooseBill(id) {
    setBillingId(id)
    const bill = bills.find((b) => String(b.id) === id)
    setAmount(String(bill.balance))
  }

  // When a file is picked, turn it into text so it can travel inside our JSON.
  // FileReader reads the file; when it is done, it calls the "onload" function.
  function choosePicture(file) {
    if (!file) return
    if (file.size > 2 * 1024 * 1024) {
      setError('The picture must be smaller than 2 MB.')
      return
    }
    setError('') // a good picture: clear the old "too big" message
    const reader = new FileReader()
    reader.onload = () => setPicture(reader.result)
    reader.readAsDataURL(file)
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('') // clear the message from the last try

    // The backend checks the rule "GCash and bank need a reference number and a screenshot".
    // If something is missing, its message (e.g. "Enter the reference number") shows below.
    try {
      await sendData('POST', '/api/payments', {
        tenantId: tenantId,
        billingId: Number(billingId),
        method: method,
        amount: Number(amount),
        referenceNumber: referenceNumber,
        proofImage: picture,
      })
      setSent(true)
    } catch (err) {
      setError(err.message)
    }
  }

  // ---- What to show ----

  if (bills === null) {
    return (
      <div className="page page--narrow">
        <PageHeader title="Send payment" backTo="/me" />
        <p>Loading…</p>
      </div>
    )
  }

  if (sent) {
    return (
      <div className="page page--narrow">
        <PageHeader title="Send payment" backTo="/me" />
        <div className="card sent-card">
          <h2>Sent to the landlord</h2>
          <p className="row__sub">It shows as Pending until he approves it.</p>
        </div>
        <Link to="/me" className="btn btn--primary btn--block">
          Back to home
        </Link>
      </div>
    )
  }

  if (bills.length === 0) {
    return (
      <div className="page page--narrow">
        <PageHeader title="Send payment" backTo="/me" />
        <div className="card empty">You have nothing to pay right now.</div>
      </div>
    )
  }

  const bill = bills.find((b) => String(b.id) === billingId) // the month picked in the form

  let proofHint = ''
  if (method === 'CASH') proofHint = 'optional'

  return (
    <div className="page page--narrow">
      <PageHeader title="Send payment" backTo="/me" />

      <form className="form" onSubmit={handleSubmit}>
        <section className="hero">
          <div className="hero__label">Left to pay for {monthLabel(bill.period)}</div>
          <div className="hero__amount">{peso(bill.balance)}</div>
          <div className="hero__sub">of {peso(bill.amountDue)}. You can pay part of it now and the rest later.</div>
        </section>

        <div className="card form">
          <SelectField label="For the month of" value={billingId} onChange={chooseBill}>
            {bills.map((b) => (
              <option key={b.id} value={b.id}>
                {monthLabel(b.period)} · {peso(b.balance)} left
              </option>
            ))}
          </SelectField>
          <SelectField label="Payment method" value={method} onChange={setMethod}>
            <option value="GCASH">GCash</option>
            <option value="CASH">Cash</option>
            <option value="BANK">Bank transfer</option>
          </SelectField>
          <TextField label="Amount sent" type="number" value={amount} onChange={setAmount} />
          <TextField
            label="Reference number"
            hint={proofHint}
            placeholder={'Enter ' + METHOD_LABEL[method] + ' ref no.'}
            value={referenceNumber}
            onChange={setReferenceNumber}
          />
        </div>

        <div className="card">
          <div className="card__title">
            Screenshot of payment {proofHint && <span className="field__hint">({proofHint})</span>}
          </div>
          <label className="upload">
            {/* The real file input is hidden; tapping anywhere on the label opens it. */}
            <input type="file" accept="image/*" className="visually-hidden" onChange={(e) => choosePicture(e.target.files[0])} />
            {picture && <img src={picture} alt="Selected screenshot" />}
            {!picture && 'Tap to upload photo'}
          </label>
        </div>

        {error && <div className="notice notice--error">{error}</div>}

        <button type="submit" className="btn btn--primary btn--block">
          Send to landlord
        </button>
      </form>
    </div>
  )
}
