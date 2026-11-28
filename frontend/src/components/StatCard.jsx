/** A small box with a label and a number, e.g. "Overdue  2". danger = show the number in red. */
export default function StatCard({ label, value, danger }) {
  return (
    <div className="card stat">
      <div className="stat__label">{label}</div>
      <div className={danger ? 'stat__value stat__value--danger' : 'stat__value'}>{value}</div>
    </div>
  )
}
