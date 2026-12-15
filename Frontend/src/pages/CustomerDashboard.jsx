import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Inbox, Loader, CheckCircle2, Lock, FilePlus2, MessageCircle } from 'lucide-react'
import { api } from '../api/client'
import { useAuth } from '../context/AuthContext'
import { Stat, StatusBadge, Empty, Spinner, Hero, fmt } from '../components/ui'

export default function CustomerDashboard() {
  const { user } = useAuth(); const [list, setList] = useState(null)
  useEffect(() => { api.myComplaints().then(setList) }, [])
  if (!list) return <Spinner />
  const n = (...s) => list.filter(c => s.includes(c.status)).length
  return (
    <>
      <Hero title={`Hello, ${user.name.split(' ')[0]} 👋`} sub="Track your complaints, raise a new one, or ask our assistant. We keep you updated at every step.">
        <Link to="/submit" className="btn !from-accent !to-orange-500 !shadow-orange-500/40"><FilePlus2 size={16} />Raise complaint</Link>
      </Hero>
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <Stat label="Open" value={n('SUBMITTED', 'ASSIGNED', 'ESCALATED')} icon={Inbox} tone="from-slate-500 to-slate-700" />
        <Stat label="In progress" value={n('IN_PROGRESS')} icon={Loader} tone="from-amber-400 to-orange-500" />
        <Stat label="Resolved" value={n('RESOLVED')} icon={CheckCircle2} tone="from-emerald-400 to-teal-600" />
        <Stat label="Closed" value={n('CLOSED')} icon={Lock} tone="from-indigo-400 to-violet-600" />
      </div>
      <h2 className="mb-3 mt-8 font-bold text-ink">Recent complaints</h2>
      {list.length === 0 ? <Empty title="No complaints yet">Something wrong? <Link className="font-semibold text-brand" to="/submit">Raise your first complaint</Link>.</Empty> : (
        <div className="card divide-y divide-slate-100">
          {list.slice(0, 5).map(c => (
            <Link key={c.id} to={`/complaints/${c.id}`} className="flex flex-wrap items-center justify-between gap-2 p-4 hover:bg-slate-50">
              <div><div className="font-semibold text-ink">{c.subject}</div><div className="text-xs text-slate-500">{c.ticketId} · {fmt(c.createdAt)}</div></div><StatusBadge s={c.status} />
            </Link>
          ))}
        </div>
      )}
    </>
  )
}
