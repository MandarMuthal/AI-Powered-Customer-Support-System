import { useState } from 'react'
import { Link } from 'react-router-dom'
import { CheckCircle2, Sparkles } from 'lucide-react'
import { api, errMsg } from '../api/client'
import { PageHead } from '../components/ui'

export default function SubmitComplaint() {
  const [f, setF] = useState({ subject: '', description: '', referenceNo: '' })
  const [err, setErr] = useState(''); const [busy, setBusy] = useState(false); const [done, setDone] = useState(null)
  const set = k => e => setF({ ...f, [k]: e.target.value })
  const submit = async e => {
    e.preventDefault(); setErr('')
    // Limits from FR-SUB / UC-03
    if (f.subject.length < 5 || f.subject.length > 150) return setErr('Subject must be 5–150 characters.')
    if (f.description.length < 20 || f.description.length > 2000) return setErr('Description must be 20–2000 characters.')
    setBusy(true)
    try { setDone(await api.submit(f)) } catch (x) { setErr(x.response?.status === 429 ? 'Too many complaints this hour. Please try later.' : errMsg(x)) } finally { setBusy(false) }
  }
  if (done) return (
    <div className="card mx-auto mt-10 max-w-lg p-8 text-center">
      <CheckCircle2 className="mx-auto text-emerald-600" size={48} />
      <h1 className="mt-3 text-2xl font-extrabold text-ink">Complaint submitted</h1>
      <p className="mt-1 text-slate-500">Keep this Ticket ID to track progress:</p>
      <div className="my-4 rounded-xl bg-mist py-4 text-2xl font-extrabold tracking-wide text-brand">{done.ticketId}</div>
      <p className="mb-5 flex items-center justify-center gap-1.5 text-sm text-slate-500"><Sparkles size={14} />We are analysing and routing it now. A confirmation email is on its way.</p>
      <div className="flex justify-center gap-2"><Link to={`/complaints/${done.id}`} className="btn">Track complaint</Link><Link to="/dashboard" className="btn-ghost">Dashboard</Link></div>
    </div>
  )
  return (
    <div className="mx-auto max-w-2xl">
      <PageHead title="Raise a complaint" sub="Tell us what went wrong. You will get a Ticket ID instantly." />
      <form onSubmit={submit} className="card space-y-5 p-6">
        <div><label className="label" htmlFor="s">Subject</label><input id="s" required className="input" value={f.subject} onChange={set('subject')} placeholder="e.g. Charged twice for my order" /></div>
        <div><label className="label" htmlFor="d">Description</label><textarea id="d" required rows={6} className="input" value={f.description} onChange={set('description')} placeholder="What happened, when, and what outcome you expect." />
          <div className="mt-1 text-right text-xs text-slate-500">{f.description.length}/2000</div></div>
        <div><label className="label" htmlFor="r">Order / reference number <span className="font-normal text-slate-400">(optional)</span></label><input id="r" className="input" value={f.referenceNo} onChange={set('referenceNo')} /></div>
        {err && <p role="alert" className="rounded-lg bg-rose-50 p-3 text-sm text-rose-700">{err}</p>}
        <button className="btn" disabled={busy}>{busy ? 'Submitting…' : 'Submit complaint'}</button>
      </form>
    </div>
  )
}
