import { useEffect, useState } from 'react'

export default function App() {
  const [session, setSession] = useState(
    () => JSON.parse(localStorage.getItem('session')))

  function save(s) {
    if (s) localStorage.setItem('session', JSON.stringify(s))
    else localStorage.removeItem('session')
    setSession(s)
  }

  return session
    ? <Dashboard session={session} logout={() => save(null)} />
    : <Login onLogin={save} />
}

function Login({ onLogin }) {
  const [isNew, setIsNew] = useState(false)
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  function post(url, body) {
    return fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    })
  }

  async function submit(e) {
    e.preventDefault()
    setBusy(true)
    setError('')
    try {
      if (isNew) {
        const reg = await post('/api/auth/register', { name, email, password })
        if (!reg.ok) return setError('Could not create the account')
      }
      const res = await post('/api/auth/login', { email, password })
      if (res.ok) onLogin(await res.json())
      else setError('Wrong email or password, or the server is down')
    } catch {
      setError('Cannot reach the server')
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="auth">
      <div className="hero">
        <h1>FitTrack</h1>
        <h2>Train smarter, every day.</h2>
        <ul>
          <li>🏃 Log workouts in seconds</li>
          <li>📊 See your weekly progress</li>
          <li>🤖 Get AI coaching tips</li>
        </ul>
      </div>

      <form className="card" onSubmit={submit}>
        <h2>{isNew ? 'Create your account' : 'Welcome back'}</h2>
        {isNew && (
          <input placeholder="Name" value={name} required
                 onChange={e => setName(e.target.value)} />
        )}
        <input type="email" placeholder="Email" value={email} required
               onChange={e => setEmail(e.target.value)} />
        <input type="password" placeholder="Password" value={password}
               required minLength={6}
               onChange={e => setPassword(e.target.value)} />
        <button disabled={busy}>
          {busy ? 'Please wait…' : isNew ? 'Sign up' : 'Log in'}
        </button>
        {error && <p className="error">{error}</p>}
        <p className="switch" onClick={() => { setIsNew(!isNew); setError('') }}>
          {isNew ? 'Already have an account? Log in' : 'New here? Create an account'}
        </p>
      </form>
    </div>
  )
}

function Dashboard({ session, logout }) {
  const [workouts, setWorkouts] = useState([])
  const [tip, setTip] = useState('')
  const [type, setType] = useState('Running')
  const [minutes, setMinutes] = useState(30)
  const { userId, token } = session

  async function api(url, options = {}) {
    const res = await fetch(url, {
      ...options,
      headers: { ...options.headers, Authorization: `Bearer ${token}` },
    })
    if (res.status === 401) logout()
    return res
  }

  async function load() {
    const w = await api(`/api/workouts/user/${userId}`)
    if (w.ok) setWorkouts(await w.json())
    const t = await api(`/api/coach/${userId}`)
    if (t.ok) setTip((await t.text()).replaceAll('**', ''))
  }

  useEffect(() => {
    load()
    const timer = setInterval(load, 5000)
    return () => clearInterval(timer)
  }, [])

  async function addWorkout() {
    await api('/api/workouts', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ userId, type, minutes: Number(minutes) }),
    })
    load()
  }

  async function removeWorkout(id) {
    await api(`/api/workouts/${id}`, { method: 'DELETE' })
    load()
  }

  const total = workouts.reduce((sum, w) => sum + w.minutes, 0)
  const max = Math.max(1, ...workouts.map(w => w.minutes))

  const week = [...Array(7)].map((_, i) => {
    const d = new Date()
    d.setDate(d.getDate() - (6 - i))
    const key = d.toLocaleDateString('en-CA')
    const mins = workouts.filter(w => w.date === key)
                         .reduce((s, w) => s + w.minutes, 0)
    return { key, mins, day: d.toLocaleDateString('en', { weekday: 'short' }) }
  })

  return (
    <main>
      <div className="topbar">
        <h1>FitTrack</h1>
        <button className="ghost" onClick={logout}>Log out</button>
      </div>

      <section className="stats">
        <div><b>{workouts.length}</b>Workouts</div>
        <div><b>{total}</b>Minutes</div>
      </section>

      <section>
        <h2>Log a workout</h2>
        <select value={type} onChange={e => setType(e.target.value)}>
          <option>Running</option>
          <option>Cycling</option>
          <option>Strength</option>
          <option>Yoga</option>
        </select>
        <input type="number" min="1" value={minutes}
               onChange={e => setMinutes(e.target.value)} />
        <button onClick={addWorkout}>Add</button>
      </section>

      <section>
        <h2>🤖 AI coach</h2>
        <p>{tip}</p>
      </section>

      <section>
        <h2>This week</h2>
        <div className="chart">
          {week.map(d => (
            <div key={d.key}>
              <div className="bar" style={{ height: Math.min(d.mins, 120) }} />
              {d.day}<br />{d.mins}m
            </div>
          ))}
        </div>
      </section>

      <section>
        <h2>History</h2>
        {workouts.length === 0 && <p>No workouts yet. Add your first one.</p>}
        {workouts.map(w => (
          <div className="row" key={w.id}>
            <div className="line">
              <span>{w.type} · {w.minutes} min</span>
              <button className="ghost" onClick={() => removeWorkout(w.id)}>Delete</button>
            </div>
            <div className="bar" style={{ width: `${(w.minutes / max) * 100}%` }} />
          </div>
        ))}
      </section>
    </main>
  )
}