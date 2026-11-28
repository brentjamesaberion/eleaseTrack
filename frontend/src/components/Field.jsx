/**
 * A labelled input box.
 *   <TextField label="Full name" value={name} onChange={setName} />
 * onChange receives the typed text directly, so you can pass a state setter.
 */
export function TextField({ label, hint, value, onChange, type = 'text', placeholder }) {
  return (
    <label className="field">
      <span className="field__label">
        {label} {hint && <span className="field__hint">({hint})</span>}
      </span>
      <input
        className="input"
        type={type}
        placeholder={placeholder}
        value={value}
        onChange={(e) => onChange(e.target.value)}
      />
    </label>
  )
}

/** A labelled dropdown. Put <option> tags between <SelectField> and </SelectField>. */
export function SelectField({ label, value, onChange, children }) {
  return (
    <label className="field">
      <span className="field__label">{label}</span>
      <select className="input" value={value} onChange={(e) => onChange(e.target.value)}>
        {children}
      </select>
    </label>
  )
}
