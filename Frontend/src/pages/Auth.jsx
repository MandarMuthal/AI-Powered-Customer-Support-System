import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Headset, ShieldCheck, Sparkles, Ticket } from 'lucide-react'
import { api, errMsg, USE_MOCK } from '../api/client'
import { useAuth, homeFor } from '../context/AuthContext'

function Shell({ title, sub, children }) {
  return (
    <div className="grid min-h-screen lg:grid-cols-2">
      <div className="hidden flex-col justify-between relative overflow-hidden bg-gradient-to-br from-ink via-[#0f3b4a] to-brand p-12 text-white lg:flex">
        <div className="flex items-center gap-2.5 text-xl font-extrabold"><span className="grid h-10 w-10 place-items-center rounded-xl bg-brand"><Headset size={20} /></span>HelpDesk AI</div>
        <div>
          <div className="pointer-events-none absolute -right-24 -top-24 h-96 w-96 rounded-full bg-accent/40 blur-3xl" /><div className="pointer-events-none absolute -bottom-32 -left-20 h-80 w-80 rounded-full bg-indigo-400/30 blur-3xl" />
          <h2 className="rise relative max-w-md text-5xl font-extrabold leading-tight">Raise it once. We route it to the right team.</h2>
          <ul className="relative mt-8 space-y-3 text-slate-100">
            <li className="flex items-center gap-3 rounded-2xl bg-white/10 px-4 py-3 backdrop-blur ring-1 ring-white/15"><Ticket className="text-orange-300" />Get a unique Ticket ID the moment you submit</li>
            <li className="flex items-center gap-3 rounded-2xl bg-white/10 px-4 py-3 backdrop-blur ring-1 ring-white/15"><Sparkles className="text-orange-300" />AI sorts and prioritises urgent complaints first</li>
            <li className="flex items-center gap-3 rounded-2xl bg-white/10 px-4 py-3 backdrop-blur ring-1 ring-white/15"><ShieldCheck className="text-orange-300" />Track every step, from submitted to resolved</li>
          </ul>
        </div>
        <p className="text-sm text-slate-400">CDAC PGCP-AC Final Project</p>
      </div>
      <div className="flex items-center justify-center p-6">
        <div className="card rise w-full max-w-sm p-8"><h1 className="text-3xl font-extrabold text-ink">{title}</h1><p className="mb-6 mt-1 text-slate-500">{sub}</p>{children}</div>
      </div>
    </div>
  )
}

export function Login() {
  const { login } = useAuth(); const nav = useNavigate()
  const [f, setF] = useState({ email: '', password: '' }); const [err, setErr] = useState(''); const [busy, setBusy] = useState(false)
  const submit = async e => {
    e.preventDefault(); setBusy(true); setErr('')
    try { nav(homeFor(await login(f.email, f.password))) } catch (x) { setErr(errMsg(x)) } finally { setBusy(false) }
  }
  return (
    <Shell title="Welcome back" sub="Log in to track or manage complaints.">
      <form onSubmit={submit} className="space-y-4">
        <div><label className="label" htmlFor="email">Email</label><input id="email" type="email" required className="input" value={f.email} onChange={e => setF({ ...f, email: e.target.value })} /></div>
        <div><label className="label" htmlFor="pw">Password</label><input id="pw" type="password" required className="input" value={f.password} onChange={e => setF({ ...f, password: e.target.value })} /></div>
        {err && <p role="alert" className="rounded-lg bg-rose-50 p-3 text-sm text-rose-700">{err}</p>}
        <button className="btn w-full" disabled={busy}>{busy ? 'Logging in…' : 'Log in'}</button>
      </form>
      <p className="mt-5 text-sm text-slate-600">New customer? <Link className="font-semibold text-brand" to="/register">Create an account</Link></p>
      {USE_MOCK && <div className="mt-6 rounded-xl bg-slate-100 p-3 text-xs text-slate-600">Demo mode – log in with <b>customer@demo.com</b> or <b>admin@demo.com</b> (any password).</div>}
    </Shell>
  )
}

// Password policy from FR-AUTH-02
const strong = p => p.length >= 8 && /[a-z]/.test(p) && /[A-Z]/.test(p) && /\d/.test(p) && /[^A-Za-z0-9]/.test(p)

export function Register() {
  const nav = useNavigate()
  const [f, setF] = useState({ fullName: '', email: '', phone: '', password: '' }); const [err, setErr] = useState(''); const [busy, setBusy] = useState(false)
  const set = k => e => setF({ ...f, [k]: e.target.value })
  const submit = async e => {
    e.preventDefault(); setErr('')
    if (!strong(f.password)) return setErr('Password needs 8+ characters with upper-case, lower-case, a digit and a special character.')
    setBusy(true)
    try { await api.register(f); nav('/login') } catch (x) { setErr(x.response?.status === 409 ? 'Account already exists' : errMsg(x)) } finally { setBusy(false) }
  }
  return (
    <Shell title="Create your account" sub="Register to raise and track complaints.">
      <form onSubmit={submit} autoComplete="off" className="space-y-4">
        <div><label className="label" htmlFor="n">Full name</label><input id="n" required className="input" value={f.fullName} onChange={set('fullName')} /></div>
        <div><label className="label" htmlFor="e">Email</label><input id="e" type="email" required autoComplete="off" className="input" value={f.email} onChange={set('email')} /></div>
        <div><label className="label" htmlFor="p">Phone</label><input id="p" required pattern="[0-9+ ]{10,15}" title="10–15 digits" autoComplete="off" className="input" value={f.phone} onChange={set('phone')} /></div>
        <div><label className="label" htmlFor="pw">Password</label><input id="pw" type="password" required className="input" value={f.password} onChange={set('password')} /></div>
        {err && <p role="alert" className="rounded-lg bg-rose-50 p-3 text-sm text-rose-700">{err}</p>}
        <button className="btn w-full" disabled={busy}>{busy ? 'Creating…' : 'Register'}</button>
      </form>
      <p className="mt-5 text-sm text-slate-600">Already registered? <Link className="font-semibold text-brand" to="/login">Log in</Link></p>
    </Shell>
  )
}
