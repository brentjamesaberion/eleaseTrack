// For each status: the text to show, and the CSS class that gives it its color.
const PILLS = {
  PAID: { text: 'Paid', color: 'paid' },
  DUE_SOON: { text: 'Due soon', color: 'due' },
  OVERDUE: { text: 'Overdue', color: 'overdue' },
  PENDING: { text: 'Pending', color: 'pending' },
  APPROVED: { text: 'Approved', color: 'paid' },
  REJECTED: { text: 'Rejected', color: 'overdue' },
  OCCUPIED: { text: 'Occupied', color: 'paid' },
  VACANT: { text: 'Vacant', color: 'neutral' },
  MOVED_OUT: { text: 'Moved out', color: 'neutral' },
  CONFIRMED: { text: 'Confirmed', color: 'paid' },
  UNCONFIRMED: { text: 'Not confirmed', color: 'due' },
}

/** The colored label. Example: <StatusPill status="OVERDUE" /> shows a red "Overdue". */
export default function StatusPill({ status }) {
  const pill = PILLS[status]
  return <span className={'pill pill--' + pill.color}>{pill.text}</span>
}
