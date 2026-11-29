import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router'

import { SelectField, TextField } from '../components/Field'
import PageHeader from '../components/PageHeader'
import { getData, sendData } from '../lib/api'
import { PROPERTY_TYPE_LABEL, peso, todayText } from '../lib/format'

/**
 * /admin/tenants/new — a form. Each input has its own piece of state.
 * Saving creates the tenant, their contract and their login.
 */
export default function AddTenantPage() {
  const navigate = useNavigate() // lets us go to another page from code (after saving)
  const [properties, setProperties] = useState(null)

  const [fullName, setFullName] = useState('')
  const [phone, setPhone] = useState('')
  const [propertyId, setPropertyId] = useState('')
  const [monthlyRent, setMonthlyRent] = useState('')
  const [startDate, setStartDate] = useState(todayText())
  const [depositAmount, setDepositAmount] = useState('')
  const [advanceAmount, setAdvanceAmount] = useState('')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')

  async function loadProperties() {
    try {
      const list = await getData('/api/properties')
      setProperties(list)
    } catch (err) {
      alert(err.message)
    }
  }

  // useEffect with [] runs ONCE, right after the page first appears.
  useEffect(() => {
    loadProperties()
  }, [])

  // Picking a property fills in its usual rent for rent, deposit and advance (you can still change them).
  function chooseProperty(id) {
    setPropertyId(id)
    const property = properties.find((p) => String(p.id) === id)
    let rent = ''
    if (property.defaultRent) rent = String(property.defaultRent)
    setMonthlyRent(rent)
    setDepositAmount(rent)
    setAdvanceAmount(rent)
  }

  async function handleSubmit(event) {
    event.preventDefault() // stop the browser from reloading the page

    try {
      const saved = await sendData('POST', '/api/tenants', {
        fullName: fullName,
        phone: phone,
        propertyId: Number(propertyId),
        monthlyRent: Number(monthlyRent),
        startDate: startDate,
        depositAmount: Number(depositAmount || 0),
        advanceAmount: Number(advanceAmount || 0),
        username: username,
        password: password,
      })
      navigate('/admin/tenants/' + saved.id) // go to the new tenant's page
    } catch (err) {
      setError(err.message)
    }
  }

  if (properties === null) {
    return (
      <div className="page page--narrow">
        <PageHeader title="Add tenant" backTo="/admin/tenants" />
        <p>Loading…</p>
      </div>
    )
  }

  const vacantProperties = properties.filter((p) => p.status === 'VACANT')

  if (vacantProperties.length === 0) {
    return (
      <div className="page page--narrow">
        <PageHeader title="Add tenant" backTo="/admin/tenants" />
        <div className="card empty">
          Every property is occupied. <Link to="/admin/properties">Add a property</Link> first.
        </div>
      </div>
    )
  }

  return (
    <div className="page page--narrow">
      <PageHeader title="Add tenant" backTo="/admin/tenants" />

      <form className="form" onSubmit={handleSubmit}>
        <div className="card form">
          <h2 className="card__title" style={{ margin: 0 }}>Tenant</h2>
          <div className="form-grid">
            <TextField label="Full name" placeholder="Enter full name" value={fullName} onChange={setFullName} />
            <TextField label="Phone number" type="tel" placeholder="0917 123 4567" value={phone} onChange={setPhone} />
          </div>
        </div>

        <div className="card form">
          <h2 className="card__title" style={{ margin: 0 }}>Contract</h2>
          <div className="form-grid">
            <SelectField label="Property" value={propertyId} onChange={chooseProperty}>
              <option value="" disabled>
                Choose a vacant property
              </option>
              {vacantProperties.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.propertyCode} · {PROPERTY_TYPE_LABEL[p.propertyType]} · {peso(p.defaultRent)}
                </option>
              ))}
            </SelectField>
            <TextField label="Monthly rent" type="number" placeholder="15000" value={monthlyRent} onChange={setMonthlyRent} />
          </div>
          <TextField label="Move-in date" type="date" value={startDate} onChange={setStartDate} />
          <div className="field-pair">
            <TextField label="Deposit" type="number" value={depositAmount} onChange={setDepositAmount} />
            <TextField label="Advance" type="number" value={advanceAmount} onChange={setAdvanceAmount} />
          </div>
          <p className="row__sub" style={{ margin: 0 }}>
            Rent is due every month on the move-in day. Each whole month of advance pays for one of the first months.
          </p>
        </div>

        <div className="card form">
          <h2 className="card__title" style={{ margin: 0 }}>Login</h2>
          <p className="row__sub" style={{ margin: 0 }}>
            The tenant signs in with these to see their bills and send payments.
          </p>
          <TextField label="Username" hint="email or phone" value={username} onChange={setUsername} />
          <TextField label="Password" value={password} onChange={setPassword} />
        </div>

        {error && <div className="notice notice--error">{error}</div>}

        <button type="submit" className="btn btn--primary btn--block">
          Save tenant
        </button>
      </form>
    </div>
  )
}
