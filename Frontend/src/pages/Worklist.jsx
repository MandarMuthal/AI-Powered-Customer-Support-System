import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import { StatusBadge, PriorityBadge, Empty, Spinner, PageHead, fmt } from '../components/ui'

const ORDER = { CRITICAL: 0, HIGH: 1, MEDIUM: 2, LOW: 3 }
export default function Worklist() {
  const [list, setList] = useState(null); const [f, setF] = useState({ status: '', priority: '' })
  useEffect(() => { api.worklist().then(setList) }, [])
  if (!list) return <Spinner />
  // Sorted by priority, then SLA due time (FR-PRI-06)
  const rows = list.filter(c => (!f.status || c.status === f.status) && (!f.priority || c.priority === f.priority))
    .sort((a, b) => ORDER[a.priority] - ORDER[b.priority] || a.slaDueAt - b.slaDueAt)
  return (
    <>
      <PageHead title="Complaints" sub="Most urgent first, then by SLA due time.">
        <div className="flex gap-2">
          <select aria-label="Status" className="input !w-40" value={f.status} onChange={e => setF({ ...f, status: e.target.value })}><option value="">All statuses</option>{['SUBMITTED', 'ASSIGNED', 'IN_PROGRESS', 'ESCALATED', 'RESOLVED', 'CLOSED'].map(s => <option key={s} value={s}>{s.replace('_', ' ')}</option>)}</select>
          <select aria-label="Priority" className="input !w-36" value={f.priority} onChange={e => setF({ ...f, priority: e.target.value })}><option value="">All priorities</option>{Object.keys(ORDER).map(p => <option key={p}>{p}</option>)}</select>
        </div>
      </PageHead>
      {rows.length === 0 ? <Empty title="Nothing to show">No complaints match these filters.</Empty> : (
        <div className="card overflow-x-auto">
          <table className="w-full min-w-[760px] text-left text-sm">
            <thead className="border-b border-slate-100 text-slate-500"><tr>{['Ticket', 'Subject', 'Priority', 'Status', 'Assigned to', 'Due'].map(h => <th key={h} className="p-3 font-medium">{h}</th>)}</tr></thead>
            <tbody className="divide-y divide-slate-100">{rows.map(c => (
              <tr key={c.id} className="hover:bg-slate-50">
                <td className="p-3 font-semibold text-brand"><Link to={`/complaints/${c.id}`}>{c.ticketId}</Link></td>
                <td className="p-3">{c.subject}{c.aiReview && <span className="ml-2 rounded bg-amber-100 px-1.5 py-0.5 text-xs font-medium text-amber-900">AI review needed</span>}</td>
                <td className="p-3"><PriorityBadge p={c.priority} /></td><td className="p-3"><StatusBadge s={c.status} /></td>
                <td className="p-3">{c.assignedTo || <span className="text-rose-700">Unassigned</span>}</td>
                <td className={`p-3 ${c.slaDueAt < Date.now() && !['RESOLVED', 'CLOSED'].includes(c.status) ? 'font-semibold text-rose-700' : ''}`}>{fmt(c.slaDueAt)}</td>
              </tr>))}</tbody>
          </table>
        </div>
      )}
    </>
  )
}
