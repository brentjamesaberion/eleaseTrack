/**
 * A row of buttons where one is selected: [All] [Paid] [Due soon] [Overdue]
 *   options  = [{ value: 'ALL', label: 'All' }, ...]
 *   value    = the selected value
 *   onChange = called with the new value when a chip is clicked
 */
export default function FilterChips({ options, value, onChange }) {
  return (
    <div className="chips">
      {options.map((option) => (
        <button
          key={option.value}
          type="button"
          className="chip"
          aria-pressed={option.value === value} // the CSS colors the pressed chip teal
          onClick={() => onChange(option.value)}
        >
          {option.label}
        </button>
      ))}
    </div>
  )
}
