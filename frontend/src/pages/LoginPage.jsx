import { useState } from 'react'

import { TextField } from '../components/Field'
import { sendData } from '../lib/api'

/**
 * Login page. One form for everyone: the backend says if you're the landlord or a tenant.
 * onLogin (a prop from App) is called with the user when the login works.
 */
export default function LoginPage({ onLogin }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')

  async function handleSubmit(event) {
    event.preventDefault() // stop the browser from reloading the page
    setError('')
    try {
      // Ask the backend: is this username + password correct?
      const user = await sendData('POST', '/api/login', { username, password })
      onLogin(user) // tell App who logged in -> App shows the right pages
    } catch (err) {
      setError(err.message) // e.g. "Wrong username or password"
    }
  }

  return (
    <div className="app">
      <main className="app__main">
        <div className="page page--login">
          <div className="brand">
            <div className="brand__mark">
              <img src="/icons/logo.svg" width="34" height="34" alt="" />
            </div>
            <h1 className="brand__name">eLeaseTrack</h1>
            <div className="brand__tagline">Manage your rentals in one place</div>
          </div>

          <form className="form" onSubmit={handleSubmit}>
            <div className="card form">
              <TextField label="Email or phone" value={username} onChange={setUsername} />
              <TextField label="Password" type="password" value={password} onChange={setPassword} />
            </div>

            {error && <div className="notice notice--error">{error}</div>}

            <button type="submit" className="btn btn--primary btn--block">
              Sign in
            </button>
          </form>

          <div className="notice notice--info" style={{ fontSize: 13 }}>
            Demo accounts: landlord <strong>admin</strong> / <strong>admin123</strong>. Tenants{' '}
            <strong>ana</strong>, <strong>carlo</strong>, <strong>juan</strong>, <strong>maria</strong>,{' '}
            <strong>pedro</strong> / <strong>tenant123</strong>
          </div>
        </div>
      </main>
    </div>
  )
}
