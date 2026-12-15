import { useEffect, useState } from 'react'
import { Bar, BarChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis, Line, LineChart, Legend } from 'recharts'
import { api } from '../api/client'
import { Spinner, PageHead } from '../components/ui'

const COLORS = ['#0e7c86', '#f59e0b', '#6366f1', '#e11d48', '#64748b']
const Box = ({ title, children }) => <div className="card p-5"><h2 className="mb-4 font-bold text-ink">{title}</h2><div className="h-64">{children}</div></div>

export default function Analytics() {
  const [d, setD] = useState(null)
  useEffect(() => { api.analytics().then(setD) }, [])
  if (!d) return <Spinner />
  return (
    <>
      <PageHead title="Analytics and reports" sub="Last 7 days" />
      <div className="mb-5 grid gap-4 sm:grid-cols-4">
        {[['SLA compliance', `${d.sla}%`], ['Escalations', d.escalations], ['AI failures', d.aiFailed], ['AI category/priority changed by staff', d.aiOverridden]].map(([k, v]) => (
          <div key={k} className="card p-5"><div className="text-3xl font-extrabold text-ink">{v}</div><div className="text-sm text-slate-500">{k}</div></div>))}
      </div>
      <div className="grid gap-5 lg:grid-cols-2">
        <Box title="Complaint volume"><ResponsiveContainer><LineChart data={d.volume}><CartesianGrid strokeDasharray="3 3" vertical={false} /><XAxis dataKey="d" /><YAxis allowDecimals={false} /><Tooltip /><Line dataKey="n" name="Complaints" stroke="#0e7c86" strokeWidth={3} dot={{ r: 4 }} /></LineChart></ResponsiveContainer></Box>
        <Box title="By category"><ResponsiveContainer><BarChart data={d.category} layout="vertical"><CartesianGrid strokeDasharray="3 3" horizontal={false} /><XAxis type="number" /><YAxis type="category" dataKey="n" width={80} /><Tooltip /><Bar dataKey="v" name="Complaints" radius={6}>{d.category.map((_, i) => <Cell key={i} fill={COLORS[i % 5]} />)}</Bar></BarChart></ResponsiveContainer></Box>
        <Box title="Sentiment"><ResponsiveContainer><PieChart><Pie data={d.sentiment} dataKey="v" nameKey="n" innerRadius={55} outerRadius={90} label>{d.sentiment.map((_, i) => <Cell key={i} fill={['#e11d48', '#64748b', '#10b981'][i]} />)}</Pie><Legend /><Tooltip /></PieChart></ResponsiveContainer></Box>
      </div>
    </>
  )
}
