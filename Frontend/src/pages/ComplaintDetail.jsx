import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, Sparkles, ArrowUpCircle, CheckCircle2 } from 'lucide-react'
import { api, errMsg } from '../api/client'
import { useAuth } from '../context/AuthContext'
import { StatusBadge, PriorityBadge, AiTag, Spinner, fmt } from '../components/ui'

export default function ComplaintDetail() {
  const { id } = useParams(); const { user } = useAuth(); const isStaff = user.role !== 'CUSTOMER'
  const [c, setC] = useState(null); const [reply, setReply] = useState(''); const [internal, setInternal] = useState(false)
  const [draft, setDraft] = useState(false); const [busy, setBusy] = useState(''); const [err, setErr] = useState('')
  const load = useCallback(() => api.complaint(id).then(setC), [id])
  useEffect(() => { load() }, [load])
  // AI results arrive after submit, so poll while analysis is pending (SRS 5.3)
  useEffect(() => { if (c?.summary?.includes('in progress')) { const t = setTimeout(load, 4000); return () => clearTimeout(t) } }, [c, load])
  if (!c) return <Spinner />

  const run = (key, fn) => async () => { setBusy(key); setErr(''); try { await fn() } catch (x) { setErr(errMsg(x)) } finally { setBusy('') } }
  const suggest = run('ai', async () => { setReply((await api.aiSuggestion(c.id)).text); setDraft(true); setInternal(false) })
  const send = run('send', async () => { if (!reply.trim()) return; setC(await api.reply(c.id, reply, internal)); setReply(''); setDraft(false) })
  const escalate = run('esc', async () => { const r = prompt('Reason for escalation (required):'); if (r?.trim()) setC(await api.escalate(c.id, r)) })
  const resolve = run('res', async () => { const n = prompt('Resolution note (required):'); if (n?.trim()) setC(await api.resolve(c.id, n)) })
  const replies = c.replies.filter(r => isStaff || !r.internal)
  const closed = c.status === 'CLOSED'

  return (
    <div className="mx-auto max-w-5xl">
      <Link to={isStaff ? '/worklist' : '/complaints'} className="mb-3 inline-flex items-center gap-1 text-sm text-slate-500 hover:text-brand"><ArrowLeft size={15} />Back</Link>
      <div className="card mb-5 p-6">
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div><div className="text-sm font-semibold text-brand">{c.ticketId}</div><h1 className="text-2xl font-extrabold text-ink">{c.subject}</h1></div>
          <div className="flex gap-2"><StatusBadge s={c.status} />{isStaff && <PriorityBadge p={c.priority} />}</div>
        </div>
        <p className="mt-3 text-slate-600">{c.description}</p>
        <dl className="mt-4 grid gap-3 text-sm sm:grid-cols-4">
          {[['Category', c.category], ['Department', c.department], ['Submitted', fmt(c.createdAt)], ['Due by', fmt(c.slaDueAt)]].map(([k, v]) => <div key={k}><dt className="text-slate-500">{k}</dt><dd className="font-semibold text-ink">{v}</dd></div>)}
        </dl>
      </div>

      <div className="grid gap-5 lg:grid-cols-3">
        <div className="space-y-5 lg:col-span-2">
          {isStaff && (
            <div className="card border-violet-200 bg-violet-50/50 p-5">
              <div className="mb-2 flex items-center justify-between"><h2 className="font-bold text-ink">AI analysis</h2><AiTag /></div>
              {c.aiReview && <p className="mb-2 rounded-lg bg-amber-100 p-2 text-sm font-medium text-amber-900">AI review needed – low confidence, please check the category and priority.</p>}
              <p className="text-sm text-slate-700">{c.summary}</p>
              <div className="mt-3 flex flex-wrap gap-4 text-sm"><span>Sentiment: <b>{c.sentiment}</b></span><span>Confidence: <b>{Math.round(c.confidence * 100)}%</b></span></div>
            </div>
          )}
          <div className="card p-5">
            <h2 className="mb-3 font-bold text-ink">Conversation</h2>
            {replies.length === 0 && <p className="text-sm text-slate-500">No replies yet.</p>}
            <div className="space-y-3">{replies.map((r, i) => (
              <div key={i} className={`rounded-xl p-3 text-sm ${r.internal ? 'bg-amber-50 ring-1 ring-amber-200' : 'bg-mist'}`}>
                <div className="mb-1 text-xs text-slate-500"><b className="text-slate-700">{r.by}</b> · {fmt(r.at)}{r.internal && ' · Internal note'}</div>{r.text}
              </div>))}</div>
            {isStaff && !closed && (
              <div className="mt-4 border-t border-slate-100 pt-4">
                {draft && <div className="mb-2"><AiTag /> <span className="text-xs text-slate-500">Edit before sending – never sent automatically.</span></div>}
                <label htmlFor="reply" className="sr-only">Reply</label>
                <textarea id="reply" rows={5} className="input" placeholder="Write a reply or internal note…" value={reply} onChange={e => setReply(e.target.value)} />
                <div className="mt-2 flex flex-wrap items-center gap-2">
                  <button className="btn" onClick={send} disabled={busy === 'send'}>Send {internal ? 'note' : 'reply'}</button>
                  <button className="btn-ghost text-violet-700" onClick={suggest} disabled={busy === 'ai'}><Sparkles size={15} />{busy === 'ai' ? 'Generating…' : 'Generate AI suggestion'}</button>
                  <label className="ml-auto flex items-center gap-2 text-sm"><input type="checkbox" checked={internal} onChange={e => setInternal(e.target.checked)} />Internal note</label>
                </div>
              </div>
            )}
            {err && <p role="alert" className="mt-3 text-sm text-rose-700">{err}</p>}
          </div>
        </div>

        <div className="space-y-5">
          <div className="card p-5">
            <h2 className="mb-4 font-bold text-ink">Progress</h2>
            <ol className="relative space-y-4 border-l-2 border-slate-200 pl-5">
              {c.timeline.map((t, i) => (
                <li key={i} className="relative"><span className="absolute -left-[27px] top-1 h-3 w-3 rounded-full border-2 border-white bg-brand" />
                  <StatusBadge s={t.status} /><div className="mt-1 text-sm text-slate-600">{t.note}</div><div className="text-xs text-slate-400">{fmt(t.at)}</div></li>
              ))}
            </ol>
          </div>
          {isStaff && !closed && (
            <div className="card space-y-3 p-5">
              <h2 className="font-bold text-ink">Actions</h2>
              <div><label className="label" htmlFor="pr">Priority (override)</label>
                <select id="pr" className="input" value={c.priority} onChange={async e => { const r = prompt('Reason for changing priority (required):'); if (r?.trim()) setC(await api.setPriority(c.id, e.target.value, r)) }}>
                  {['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'].map(p => <option key={p}>{p}</option>)}</select></div>
              <button className="btn-ghost w-full" onClick={async () => setC(await api.setStatus(c.id, 'IN_PROGRESS'))}>Mark in progress</button>
              <button className="btn-ghost w-full text-rose-700" onClick={escalate}><ArrowUpCircle size={16} />Escalate</button>
              <button className="btn w-full" onClick={resolve}><CheckCircle2 size={16} />Resolve</button>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
