import { useEffect, useState } from 'react'

import FilterChips from '../components/FilterChips'
import PageHeader from '../components/PageHeader'
import StatCard from '../components/StatCard'
import StatusPill from '../components/StatusPill'
import { getData, sendData } from '../lib/api'
import { UTILITY_LABEL, longDate, monthLabel, peso, shortDate } from '../lib/format'

const FILTERS = [
  { value: 'UNCONFIRMED', label: 'Not confirmed' },
  { value: 'CONFIRMED', label: 'Confirmed' },
  { value: 'ALL', label: 'All' },
]

/**
 * /admin/utilities — the utility board.
 * Tenants pay water and electricity to the supplier themselves. This page shows who has NOT
 * confirmed yet and how late it is, so the landlord can remind them before service is cut.
 */
export default function UtilityBoardPage() {
  const [rows, setRows] = useState(null)
  const [filter, setFilter] = useState('UNCONFIRMED')
  const [copiedId, setCopiedId] = useState(null) // which row just had its reminder copied

  async function loadRows() {
    try {
      const list = await getData('/api/utilities')
      setRows(list)
    } catch (err) {
      alert(err.message)
    }
  }

  // useEffect with [] runs ONCE, right after the page first appears.
  useEffect(() => {
    loadRows()
  }, [])

  // Ask the backend for the reminder text, then put it on the clipboard (like Ctrl+C) so the
  // landlord can paste it into Messenger. The backend also remembers when he reminded.
  async function copyReminder(row) {
    try {
      const answer = await sendData('PUT', '/api/utilities/' + row.id + '/remind')
      await navigator.clipboard.writeText(answer.message)
      setCopiedId(row.id)
      loadRows() // load again so "reminded <date>" shows
    } catch (err) {
      alert(err.message)
    }
  }

  if (rows === null) {
    return (
      <div className="page">
        <PageHeader title="Utilities" />
        <p>Loading…</p>
      </div>
    )
  }

  const late = rows.filter((r) => r.daysPastDue > 0)
  const notConfirmed = rows.filter((r) => r.status === 'UNCONFIRMED')

  // The rows to show, depending on the chip that is selected.
  let shown = rows
  if (filter !== 'ALL') {
    shown = rows.filter((r) => r.status === filter)
  }
  if (filter === 'UNCONFIRMED') {
    // Most days late at the top. sort() compares two rows: a bigger daysPastDue goes first.
    shown.sort((a, b) => b.daysPastDue - a.daysPastDue)
  }

  return (
    <div className="page">
      <PageHeader eyebrow="Water and electricity" title="Utilities" />

      <div className="stats">
        <StatCard label="Past due" value={late.length} danger={late.length > 0} />
        <StatCard label="Not confirmed" value={notConfirmed.length} />
      </div>

      <p className="row__sub" style={{ margin: '0 0 12px' }}>
        Tenants pay the supplier directly. This only tracks whether they confirmed it, and never changes rent.
      </p>

      <FilterChips options={FILTERS} value={filter} onChange={setFilter} />

      {shown.length === 0 && <div className="card empty">Nothing here.</div>}

      <ul className="list list--grid">
        {shown.map((row) => {
          const isLate = row.daysPastDue > 0
          const isConfirmed = row.status === 'CONFIRMED'

          let pillStatus = row.status
          if (isLate) pillStatus = 'OVERDUE'

          return (
            <li key={row.id} className="card form" style={{ gap: 8 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                <span className="avatar">{row.propertyCode}</span>
                <div className="row__body">
                  <div className="row__title">{row.tenantName}</div>
                  <div className="row__sub">
                    {UTILITY_LABEL[row.utilityType]} · {row.provider} · {monthLabel(row.period)}
                  </div>
                </div>
                <StatusPill status={pillStatus} />
              </div>

              {isConfirmed && (
                <div className="row__sub">
                  Confirmed {shortDate(row.confirmedAt)}
                  {row.amount && ' · ' + peso(row.amount)}
                  {row.hasProof && ' · '}
                  {row.hasProof && (
                    <a href={'/api/utilities/' + row.id + '/proof'} target="_blank" rel="noreferrer">
                      See receipt
                    </a>
                  )}
                </div>
              )}

              {!isConfirmed && (
                <div className={isLate ? 'row__sub text-danger' : 'row__sub'}>
                  Due {shortDate(row.dueDate)}
                  {isLate && ' · ' + row.daysPastDue + ' days late'}
                  {row.lastRemindedAt && ' · reminded ' + longDate(row.lastRemindedAt)}
                </div>
              )}

              {!isConfirmed && (
                <button type="button" className="btn btn--secondary btn--small" onClick={() => copyReminder(row)}>
                  {copiedId === row.id ? 'Copied! Paste it in Messenger' : 'Copy reminder'}
                </button>
              )}
            </li>
          )
        })}
      </ul>
    </div>
  )
}
