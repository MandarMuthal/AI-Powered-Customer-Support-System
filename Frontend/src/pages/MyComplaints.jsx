import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Search } from 'lucide-react'
import { api } from '../api/client'
import { StatusBadge, Empty, Spinner, PageHead, fmt } from '../components/ui'

export default function MyComplaints() {
  const [list, setList] = useState(null); const [q, setQ] = useState(''); const [st, setSt] = useState(''); const [tid, setTid] = useState(''); const [err, setErr] = useState('')
  const nav = useNavigate()
  useEffect(() => { api.myComplaints().then(setList) }, [])
  const track = async e => {
    e.preventDefault(); setErr('')
    try { nav(`/complaints/${(await api.track(tid)).id}`) } catch { setErr('Ticket not found') }
  }
  if (!list) return <Spinner />
  const rows = list.filter(c => (!st || c.status === st) && (c.subject + c.ticketId).toLowerCase().includes(q.toLowerCase()))
  return (
    <>
      <PageHead title="My complaints" sub="Search your tickets or track one by its ID.">
        <form onSubmit={track} className="flex gap-2"><input aria-label="Ticket ID" className="input !w-52" placeholder="TKT-2026-000123" value={tid} onChange={e => setTid(e.target.value)} /><button className="btn">Track</button></form>
      </PageHead>
      {err && <p role="alert" className="mb-3 text-sm text-rose-700">{err}</p>}
      <div className="mb-4 flex flex-wrap gap-2">
        <div className="relative min-w-60 flex-1"><Search size={16} className="absolute left-3 top-3 text-slate-400" /><input aria-label="Search" className="input !pl-9" placeholder="Search by subject or Ticket ID" value={q} onChange={e => setQ(e.target.value)} /></div>
        <select aria-label="Status" className="input !w-44" value={st} onChange={e => setSt(e.target.value)}><option value="">All statuses</option>{['SUBMITTED', 'ASSIGNED', 'IN_PROGRESS', 'ESCALATED', 'RESOLVED', 'CLOSED'].map(s => <option key={s} value={s}>{s.replace('_', ' ')}</option>)}</select>
      </div>
      {rows.length === 0 ? <Empty title="No complaints match">Try another search or filter.</Empty> : (
        <div className="card divide-y divide-slate-100">
          {rows.map(c => (
            <Link key={c.id} to={`/complaints/${c.id}`} className="flex flex-wrap items-center justify-between gap-2 p-4 hover:bg-slate-50">
              <div><div className="font-semibold text-ink">{c.subject}</div><div className="text-xs text-slate-500">{c.ticketId} · {c.category} · {fmt(c.createdAt)}</div></div><StatusBadge s={c.status} />
            </Link>
          ))}
        </div>
      )}
    </>
  )
}
