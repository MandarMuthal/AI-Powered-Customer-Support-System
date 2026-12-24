import { useEffect, useState } from 'react'
import { Pencil, Trash2, Plus, Save } from 'lucide-react'
import { api, errMsg, USE_MOCK } from '../api/client'
import { Empty, PageHead, Spinner } from '../components/ui'

const TABS = [['categories', 'Categories'], ['faqs', 'Chatbot FAQs'], ['sla', 'SLA hours']]

const CONFIG = {
  categories: {
    empty: { name: '', department: '', active: true },
    fields: [['name', 'Category name', 'e.g. Billing and Payments'], ['department', 'Handled by department', 'e.g. Billing']],
    cols: [['name', 'Category'], ['department', 'Department']],
  },
  faqs: {
    empty: { question: '', keywords: '', answer: '', active: true },
    fields: [['question', 'Question', 'How do I track my complaint?'], ['keywords', 'Keywords (comma separated)', 'track,status'], ['answer', 'Answer', 'What the chatbot replies', true]],
    cols: [['question', 'Question'], ['keywords', 'Keywords']],
  },
}

function Crud({ kind }) {
  const { empty, fields, cols } = CONFIG[kind]
  const [rows, setRows] = useState(null); const [form, setForm] = useState(empty)
  const [editing, setEditing] = useState(null); const [err, setErr] = useState('')
  const load = () => api.settings.list(kind).then(setRows).catch(x => setErr(errMsg(x)))
  useEffect(() => { setForm(empty); setEditing(null); setRows(null); load() }, [kind]) // eslint-disable-line

  const save = async e => {
    e.preventDefault(); setErr('')
    try {
      if (editing) await api.settings.update(kind, editing, form); else await api.settings.create(kind, form)
      setForm(empty); setEditing(null); load()
    } catch (x) { setErr(errMsg(x)) }
  }
  const remove = async r => {
    if (!confirm('Delete this item?')) return
    try { await api.settings.remove(kind, r.id); load() } catch (x) { setErr(errMsg(x)) }
  }
  const edit = r => { setEditing(r.id); setForm(Object.fromEntries(Object.keys(empty).map(k => [k, r[k]]))) }

  return (
    <div className="grid gap-5 lg:grid-cols-3">
      <form onSubmit={save} className="card space-y-4 p-5 lg:order-2">
        <h2 className="font-bold text-ink">{editing ? 'Edit item' : 'Add new'}</h2>
        {fields.map(([k, label, ph, area]) => (
          <div key={k}><label className="label" htmlFor={k}>{label}</label>
            {area ? <textarea id={k} required rows={4} className="input" placeholder={ph} value={form[k]} onChange={e => setForm({ ...form, [k]: e.target.value })} />
              : <input id={k} required className="input" placeholder={ph} value={form[k]} onChange={e => setForm({ ...form, [k]: e.target.value })} />}
          </div>
        ))}
        <label className="flex items-center gap-2 text-sm"><input type="checkbox" checked={form.active} onChange={e => setForm({ ...form, active: e.target.checked })} />Active</label>
        {err && <p role="alert" className="rounded-lg bg-rose-50 p-3 text-sm text-rose-700">{err}</p>}
        <div className="flex gap-2">
          <button className="btn"><Plus size={16} />{editing ? 'Save changes' : 'Add'}</button>
          {editing && <button type="button" className="btn-ghost" onClick={() => { setEditing(null); setForm(empty) }}>Cancel</button>}
        </div>
      </form>

      <div className="lg:col-span-2 lg:order-1">
        {!rows ? <Spinner /> : rows.length === 0 ? <Empty title="Nothing here yet">Add the first item using the form.</Empty> : (
          <div className="card overflow-x-auto">
            <table className="w-full min-w-[480px] text-left text-sm">
              <thead className="border-b border-slate-100 text-slate-500"><tr>{cols.map(([, h]) => <th key={h} className="p-3 font-medium">{h}</th>)}<th className="p-3 font-medium">Status</th><th className="p-3" /></tr></thead>
              <tbody className="divide-y divide-slate-100">{rows.map(r => (
                <tr key={r.id}>
                  {cols.map(([k]) => <td key={k} className="p-3">{r[k]}</td>)}
                  <td className="p-3"><span className={`rounded-full px-2.5 py-1 text-xs font-semibold ${r.active ? 'bg-emerald-100 text-emerald-800' : 'bg-slate-200 text-slate-600'}`}>{r.active ? 'Active' : 'Inactive'}</span></td>
                  <td className="p-3 text-right">
                    <button className="btn-ghost !px-2.5 !py-1.5" aria-label="Edit" onClick={() => edit(r)}><Pencil size={14} /></button>{' '}
                    <button className="btn-ghost !px-2.5 !py-1.5 text-rose-700" aria-label="Delete" onClick={() => remove(r)}><Trash2 size={14} /></button>
                  </td>
                </tr>))}</tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}

function Sla() {
  const [s, setS] = useState(null); const [msg, setMsg] = useState(''); const [err, setErr] = useState('')
  useEffect(() => { api.settings.sla().then(setS).catch(x => setErr(errMsg(x))) }, [])
  if (!s) return err ? <p role="alert" className="text-rose-700">{err}</p> : <Spinner />
  const save = async e => {
    e.preventDefault(); setErr(''); setMsg('')
    try { setS(await api.settings.saveSla({ critical: +s.critical, high: +s.high, medium: +s.medium, low: +s.low })); setMsg('Saved. New and re-prioritised complaints use these hours.') }
    catch (x) { setErr(errMsg(x)) }
  }
  return (
    <form onSubmit={save} className="card max-w-lg space-y-4 p-6">
      <p className="text-sm text-slate-500">Target time to resolve a complaint, by priority. Complaints still open after this time are escalated automatically.</p>
      {[['critical', 'Critical'], ['high', 'High'], ['medium', 'Medium'], ['low', 'Low']].map(([k, label]) => (
        <div key={k} className="flex items-center justify-between gap-4">
          <label htmlFor={k} className="label !mb-0">{label}</label>
          <div className="flex items-center gap-2"><input id={k} type="number" min="1" max="720" required className="input !w-28" value={s[k]} onChange={e => setS({ ...s, [k]: e.target.value })} /><span className="text-sm text-slate-500">hours</span></div>
        </div>
      ))}
      {err && <p role="alert" className="rounded-lg bg-rose-50 p-3 text-sm text-rose-700">{err}</p>}
      {msg && <p role="status" className="rounded-lg bg-emerald-50 p-3 text-sm text-emerald-800">{msg}</p>}
      <button className="btn"><Save size={16} />Save SLA hours</button>
    </form>
  )
}

export default function Settings() {
  const [tab, setTab] = useState('categories')
  if (USE_MOCK) return <><PageHead title="Settings" /><Empty title="Demo mode is on">Set VITE_USE_MOCK=false in .env and start the backend to manage settings.</Empty></>
  return (
    <>
      <PageHead title="Settings" sub="Manage categories, chatbot answers and resolution targets." />
      <div className="mb-5 flex gap-2" role="tablist">
        {TABS.map(([k, label]) => (
          <button key={k} role="tab" aria-selected={tab === k} onClick={() => setTab(k)}
            className={`rounded-2xl px-4 py-2 text-sm font-semibold transition ${tab === k ? 'bg-ink text-white shadow' : 'bg-white text-slate-700 hover:bg-teal-50'}`}>{label}</button>))}
      </div>
      {tab === 'sla' ? <Sla /> : <Crud key={tab} kind={tab} />}
    </>
  )
}
