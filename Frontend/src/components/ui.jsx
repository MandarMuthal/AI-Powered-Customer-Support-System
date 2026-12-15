import { CircleDot, Loader, CheckCircle2, ArrowUpCircle, Lock, Inbox, UserCheck, Sparkles } from 'lucide-react'

export const fmt = t => new Date(t).toLocaleString('en-IN', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' })

const STATUS = {
  SUBMITTED: ['bg-slate-100 text-slate-700', Inbox], ASSIGNED: ['bg-sky-100 text-sky-800', UserCheck],
  IN_PROGRESS: ['bg-amber-100 text-amber-800', Loader], ESCALATED: ['bg-rose-100 text-rose-800', ArrowUpCircle],
  RESOLVED: ['bg-emerald-100 text-emerald-800', CheckCircle2], CLOSED: ['bg-slate-200 text-slate-600', Lock],
}
const PRIORITY = { LOW: 'bg-slate-100 text-slate-700', MEDIUM: 'bg-sky-100 text-sky-800', HIGH: 'bg-orange-100 text-orange-800', CRITICAL: 'bg-rose-600 text-white' }

// Icon + text, so colour is never the only indicator (SRS 5.1)
export function StatusBadge({ s }) {
  const [c, Icon] = STATUS[s] || STATUS.SUBMITTED
  return <span className={`inline-flex items-center gap-1 rounded-full px-2.5 py-1 text-xs font-semibold ${c}`}><Icon size={13} />{s.replace('_', ' ')}</span>
}
export const PriorityBadge = ({ p }) => <span className={`inline-flex items-center gap-1 rounded-full px-2.5 py-1 text-xs font-semibold ${PRIORITY[p]}`}><CircleDot size={12} />{p}</span>
export const AiTag = () => <span className="inline-flex items-center gap-1 rounded-md bg-violet-100 px-2 py-0.5 text-xs font-medium text-violet-800"><Sparkles size={12} />AI-generated – please verify</span>

export function Stat({ label, value, icon: Icon, tone = 'from-teal-500 to-emerald-500' }) {
  return (
    <div className="card group flex items-center gap-4 p-5 transition hover:-translate-y-1">
      <div className={`grid h-14 w-14 place-items-center rounded-2xl bg-gradient-to-br text-white shadow-lg ${tone}`}><Icon size={24} /></div>
      <div><div className="text-3xl font-extrabold text-ink">{value}</div><div className="text-sm font-medium text-slate-500">{label}</div></div>
    </div>
  )
}
export const Avatar = ({ name, size = 36 }) => <span style={{ width: size, height: size }} className="grid shrink-0 place-items-center rounded-full bg-gradient-to-br from-accent to-amber-400 text-sm font-bold text-white">{name?.[0]}</span>
export const Hero = ({ title, sub, children }) => <div className="hero rise mb-6"><h1 className="text-3xl font-extrabold">{title}</h1><p className="mt-1 max-w-xl text-teal-50/90">{sub}</p><div className="relative z-10 mt-5 flex flex-wrap gap-2">{children}</div></div>
export const Empty = ({ title, children }) => <div className="card p-10 text-center"><div className="font-semibold text-ink">{title}</div><div className="mt-1 text-sm text-slate-500">{children}</div></div>
export const Spinner = () => <div className="flex justify-center p-10"><Loader className="animate-spin text-brand" /></div>
export const PageHead = ({ title, sub, children }) => (
  <div className="rise mb-6 flex flex-wrap items-end justify-between gap-3">
    <div><h1 className="text-2xl font-extrabold text-ink">{title}</h1>{sub && <p className="text-sm text-slate-500">{sub}</p>}</div>{children}
  </div>
)
