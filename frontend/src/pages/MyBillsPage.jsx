import { useEffect, useState } from 'react'

import { TextField } from '../components/Field'
import PageHeader from '../components/PageHeader'
import StatusPill from '../components/StatusPill'
import { getData, sendData } from '../lib/api'
import { UTILITY_LABEL, monthLabel, peso, shortDate } from '../lib/format'

/**
 * /me/bills — the tenant's water and electricity bills.
 * They pay the supplier themselves, then tap "Confirm paid" here so the landlord knows.
 */
export default function MyBillsPage({ tenantId }) {
  const [rows, setRows] = useState(null)
  const [openId, setOpenId] = useState(null) // which bill's confirm form is open (null = none)

  // The confirm form (only one is open at a time). Amount and photo are both optional.
  const [amount, setAmount] = useState('')
  const [picture, setPicture] = useState('')
  const [error, setError] = useState('')

  async function loadRows() {
    try {
      const list = await getData('/api/utilities?tenantId=' + tenantId)
      setRows(list)
    } catch (err) {
      alert(err.message)
    }
  }

  // useEffect with [] runs ONCE, right after the page first appears.
  useEffect(() => {
    loadRows()
  }, [])

  // Open the form under one bill, starting empty.
  function openForm(rowId) {
    setOpenId(rowId)
    setAmount('')
    setPicture('')
    setError('')
  }

  // Same as on the Send payment page: turn the picture into text so it fits in the JSON.
  function choosePicture(file) {
    if (!file) return
    if (file.size > 2 * 1024 * 1024) {
      setError('The picture must be smaller than 2 MB.')
      return
    }
    const reader = new FileReader()
    reader.onload = () => setPicture(reader.result)
    reader.readAsDataURL(file)
  }

  async function handleSubmit(event) {
    event.preventDefault()

    let amountPaid = null
    if (amount) amountPaid = Number(amount)

    try {
      await sendData('PUT', '/api/utilities/' + openId + '/confirm', {
        tenantId: tenantId,
        amount: amountPaid,
        proofImage: picture || null,
      })
      setOpenId(null) // close the form
      loadRows() // load again so the bill shows "Confirmed"
    } catch (err) {
      setError(err.message)
    }
  }

  if (rows === null) {
    return (
      <div className="page page--narrow">
        <PageHeader title="Utility bills" />
        <p>Loading…</p>
      </div>
    )
  }

  return (
    <div className="page page--narrow">
      <PageHeader eyebrow="Water and electricity" title="Utility bills" />

      <p className="row__sub" style={{ margin: '0 0 12px' }}>
        Pay these to the supplier as usual, then confirm here so your landlord knows.
      </p>

      {rows.length === 0 && <div className="card empty">No bills yet.</div>}

      <ul className="list">
        {rows.map((row) => {
          const isLate = row.daysPastDue > 0
          const isConfirmed = row.status === 'CONFIRMED'
          const formIsOpen = openId === row.id

          let pillStatus = row.status
          if (isLate) pillStatus = 'OVERDUE'

          let uploadText = 'Tap to add a Visayan Electric screenshot (optional)'
          if (row.utilityType === 'WATER') uploadText = 'Tap to add a photo of the receipt (optional)'

          return (
            <li key={row.id} className="card form" style={{ gap: 8 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                <div className="row__body">
                  <div className="row__title">
                    {UTILITY_LABEL[row.utilityType]} · {monthLabel(row.period)}
                  </div>
                  <div className={isLate ? 'row__sub text-danger' : 'row__sub'}>
                    {row.provider} · due {shortDate(row.dueDate)}
                    {isLate && ' · ' + row.daysPastDue + ' days late'}
                    {isConfirmed && row.amount && ' · ' + peso(row.amount)}
                  </div>
                </div>
                <StatusPill status={pillStatus} />
              </div>

              {/* Not confirmed yet and the form is closed: show the button */}
              {!isConfirmed && !formIsOpen && (
                <button type="button" className="btn btn--primary btn--small" onClick={() => openForm(row.id)}>
                  Confirm paid
                </button>
              )}

              {/* The form is open under this bill */}
              {formIsOpen && (
                <form className="form" onSubmit={handleSubmit}>
                  <TextField label="Amount paid" hint="optional" type="number" value={amount} onChange={setAmount} />
                  <label className="upload">
                    <input type="file" accept="image/*" className="visually-hidden" onChange={(e) => choosePicture(e.target.files[0])} />
                    {picture && <img src={picture} alt="Selected receipt" />}
                    {!picture && uploadText}
                  </label>
                  {error && <div className="notice notice--error">{error}</div>}
                  <div className="btn-row">
                    <button type="button" className="btn btn--secondary" onClick={() => setOpenId(null)}>
                      Cancel
                    </button>
                    <button type="submit" className="btn btn--primary">
                      Confirm paid
                    </button>
                  </div>
                </form>
              )}
            </li>
          )
        })}
      </ul>
    </div>
  )
}
