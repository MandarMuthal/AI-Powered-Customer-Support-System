import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Inbox, FolderOpen, CheckCircle2, ArrowUpCircle, UserX, Timer } from 'lucide-react'
import { api } from '../api/client'
import { Stat, StatusBadge, PriorityBadge, Spinner, Hero, fmt } from '../components/ui'

function List({ title, items, empty }) {
  return (
    <div className="card p-5"><h2 className="mb-3 font-bold text-ink">{title} <span className="text-slate-400">({items.length})</span></h2>
      {items.length === 0 ? <p className="text-sm text-slate-500">{empty}</p> : <ul className="divide-y divide-slate-100">{items.map(c => (
        <li key={c.id}><Link to={`/complaints/${c.id}`} className="flex items-center justify-between gap-2 py-2.5 hover:text-brand">
          <span className="min-w-0"><span className="block truncate text-sm font-semibold">{c.subject}</span><span className="text-xs text-slate-500">{c.ticketId} · due {fmt(c.slaDueAt)}</span></span>
          <span className="flex shrink-0 gap-1.5"><PriorityBadge p={c.priority} /><StatusBadge s={c.status} /></span></Link></li>))}</ul>}
    </div>
  )
}
export default function AdminDashboard() {
  const [d, setD] = useState(null)
  useEffect(() => { api.adminDashboard().then(setD) }, [])
  if (!d) return <Spinner />
  const open = c => !['RESOLVED', 'CLOSED'].includes(c.status)
  const soon = d.list.filter(c => open(c) && c.slaDueAt - Date.now() < 4 * 3600e3 && c.slaDueAt > Date.now())
  return (
    <>
      <Hero title="Operations overview" sub="Live view of complaints, SLA risk and AI flags. Start with the escalated list." />
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        <Stat label="Total complaints" value={d.total} icon={Inbox} tone="from-slate-500 to-slate-700" />
        <Stat label="Open" value={d.open} icon={FolderOpen} tone="from-sky-400 to-blue-600" />
        <Stat label="Resolved today" value={d.resolvedToday} icon={CheckCircle2} tone="from-emerald-400 to-teal-600" />
        <Stat label="Escalated" value={d.escalated} icon={ArrowUpCircle} tone="from-rose-400 to-red-600" />
        <Stat label="Unassigned" value={d.unassigned} icon={UserX} tone="from-amber-400 to-orange-500" />
        <Stat label="Avg. resolution time" value={d.avgResolution} icon={Timer} />
      </div>
      <div className="mt-6 grid gap-5 xl:grid-cols-2">
        <List title="Escalated" items={d.list.filter(c => c.status === 'ESCALATED')} empty="No escalations." />
        <List title="Unassigned" items={d.list.filter(c => !c.assignedTo && open(c))} empty="Everything is assigned." />
        <List title="SLA due within 4 hours" items={soon} empty="No complaints close to breach." />
        <List title="AI review needed" items={d.list.filter(c => c.aiReview)} empty="No AI flags." />
      </div>
    </>
  )
}
