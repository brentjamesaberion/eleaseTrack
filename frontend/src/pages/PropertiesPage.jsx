import { useEffect, useState } from 'react'
import { Link } from 'react-router'

import { SelectField, TextField } from '../components/Field'
import PageHeader from '../components/PageHeader'
import StatCard from '../components/StatCard'
import StatusPill from '../components/StatusPill'
import { getData, sendData } from '../lib/api'
import { PROPERTY_TYPE_LABEL, peso } from '../lib/format'

/** /admin/properties — the list of properties, plus a small form to add one. */
export default function PropertiesPage() {
  const [properties, setProperties] = useState(null)
  const [showForm, setShowForm] = useState(false)

  // The "Add property" form
  const [propertyCode, setPropertyCode] = useState('')
  const [propertyType, setPropertyType] = useState('APARTMENT')
  const [description, setDescription] = useState('')
  const [rent, setRent] = useState('')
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

  async function handleSubmit(event) {
    event.preventDefault()
    if (!propertyCode) {
      setError('Enter the property code.')
      return
    }

    let defaultRent = null
    if (rent) defaultRent = Number(rent)

    try {
      await sendData('POST', '/api/properties', {
        propertyCode: propertyCode,
        propertyType: propertyType,
        description: description || null,
        defaultRent: defaultRent,
      })
      // Saved. Empty the form, hide it, and load the list again so the new property shows.
      setPropertyCode('')
      setDescription('')
      setRent('')
      setError('')
      setShowForm(false)
      loadProperties()
    } catch (err) {
      setError(err.message) // e.g. "Property A5 already exists"
    }
  }

  const header = (
    <PageHeader
      title="Properties"
      action={
        !showForm && (
          <button type="button" className="btn btn--primary btn--small" onClick={() => setShowForm(true)}>
            Add property
          </button>
        )
      }
    />
  )

  if (properties === null) {
    return (
      <div className="page">
        {header}
        <p>Loading…</p>
      </div>
    )
  }

  const occupiedCount = properties.filter((p) => p.status === 'OCCUPIED').length
  const vacantCount = properties.filter((p) => p.status === 'VACANT').length

  return (
    <div className="page">
      {header}

      {showForm && (
        <form className="card form" onSubmit={handleSubmit}>
          <div className="field-pair">
            <TextField label="Property code" placeholder="A5" value={propertyCode} onChange={setPropertyCode} />
            <SelectField label="Type" value={propertyType} onChange={setPropertyType}>
              <option value="APARTMENT">Apartment</option>
              <option value="COMMERCIAL">Commercial</option>
            </SelectField>
          </div>
          <div className="field-pair">
            <TextField label="Usual rent" hint="optional" type="number" placeholder="5000" value={rent} onChange={setRent} />
            <TextField label="Description" hint="optional" value={description} onChange={setDescription} />
          </div>
          {error && <div className="notice notice--error">{error}</div>}
          <div className="btn-row">
            <button type="button" className="btn btn--secondary" onClick={() => setShowForm(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn--primary">
              Save property
            </button>
          </div>
        </form>
      )}

      <div className="stats">
        <StatCard label="Occupied" value={occupiedCount} />
        <StatCard label="Vacant" value={vacantCount} />
      </div>

      <ul className="property-grid">
        {properties.map((property) => (
          <li key={property.id} className="card">
            <div className="property-card__head">
              <div className="property-card__number">{property.propertyCode}</div>
              <StatusPill status={property.status} />
            </div>
            <div className="row__sub">{PROPERTY_TYPE_LABEL[property.propertyType]}</div>
            {property.description && <div className="row__sub">{property.description}</div>}

            <div className="property-card__tenant">
              {property.tenantId && (
                <Link to={'/admin/tenants/' + property.tenantId} style={{ color: 'inherit' }}>
                  {property.tenantName}
                </Link>
              )}
              {!property.tenantId && 'No tenant'}
            </div>

            <div className="property-card__rent">{peso(property.defaultRent)}</div>
          </li>
        ))}
      </ul>
    </div>
  )
}
