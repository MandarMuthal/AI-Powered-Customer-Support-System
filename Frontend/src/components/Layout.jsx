import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { LayoutDashboard, FilePlus2, ListChecks, MessageCircle, BarChart3, LogOut, Headset, Inbox, Settings } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { Avatar } from './ui'


const NAV = {
  CUSTOMER: [['/dashboard', 'Dashboard', LayoutDashboard], ['/submit', 'Raise Complaint', FilePlus2], ['/complaints', 'My Complaints', ListChecks]],
  ADMIN: [['/admin', 'Dashboard', LayoutDashboard], ['/worklist', 'All Complaints', Inbox], ['/analytics', 'Analytics', BarChart3],['/settings', 'Settings', Settings]],
}

export default function Layout() {
  const { user, logout } = useAuth(); const nav = useNavigate()
  const links = NAV[user.role]
  return (
    <div className="min-h-screen md:flex">
      <aside className="bg-gradient-to-b from-ink to-[#0f2f3f] text-slate-200 md:sticky md:top-0 md:h-screen md:w-64 md:shrink-0">
        <div className="flex items-center gap-2.5 px-5 py-5 text-lg font-extrabold text-white"><span className="grid h-9 w-9 place-items-center rounded-xl bg-gradient-to-br from-brand to-accent shadow-lg"><Headset size={19} /></span>HelpDesk AI</div>
        <nav className="flex gap-1 overflow-x-auto px-3 pb-3 md:flex-col md:pb-0" aria-label="Main">
          {links.map(([to, label, Icon]) => (
            <NavLink key={to} to={to} className={({ isActive }) => `flex items-center gap-3 whitespace-nowrap rounded-xl px-3.5 py-2.5 text-sm font-medium transition ${isActive ? 'bg-white/15 text-white shadow-inner ring-1 ring-white/20' : 'text-slate-300 hover:bg-white/10'}`}><Icon size={18} />{label}</NavLink>
          ))}
        </nav>
        <div className="hidden px-4 md:absolute md:bottom-5 md:block md:w-64">
          <div className="flex items-center gap-3 rounded-2xl bg-white/10 p-3 text-sm"><Avatar name={user.name} /><div><div className="font-semibold text-white">{user.name}</div><div className="text-xs text-slate-300">{user.role}</div></div></div>
          <button onClick={() => { logout(); nav('/login') }} className="mt-2 flex w-full items-center gap-2 rounded-xl px-3 py-2 text-sm hover:bg-white/10"><LogOut size={16} />Log out</button>
        </div>
      </aside>
      <main className="min-w-0 flex-1 p-4 md:p-8">
        <div className="mb-4 flex justify-end md:hidden"><button onClick={() => { logout(); nav('/login') }} className="btn-ghost !py-1.5"><LogOut size={15} />Log out</button></div>
        <Outlet />
      </main>
    </div>
  )
}
