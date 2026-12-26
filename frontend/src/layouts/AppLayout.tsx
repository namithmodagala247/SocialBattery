import { useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import {
  Activity,
  BarChart3,
  BatteryCharging,
  CalendarDays,
  GitCompareArrows,
  History,
  KeyRound,
  LayoutDashboard,
  Lightbulb,
  LogOut,
  Menu,
  PlusCircle,
  Settings,
  ShieldCheck,
  Sparkles,
  UserRound,
  X,
} from 'lucide-react'
import { useAuth } from '../hooks/useAuth'

interface NavItem {
  to: string
  label: string
  icon: typeof LayoutDashboard
  end?: boolean
}

interface NavGroup {
  heading: string
  items: NavItem[]
}

const navGroups: NavGroup[] = [
  {
    heading: 'Wellness Overview',
    items: [
      { to: '/', label: 'Dashboard', icon: LayoutDashboard, end: true },
      { to: '/analytics', label: 'Battery Analytics', icon: BarChart3 },
      { to: '/history', label: 'Battery History', icon: History },
      { to: '/compare', label: 'Battery Comparison', icon: GitCompareArrows },
    ],
  },
  {
    heading: 'Interactions & Insights',
    items: [
      { to: '/interactions', label: 'Interactions', icon: Activity },
      { to: '/trends', label: 'Daily Trends', icon: CalendarDays },
      { to: '/insights', label: 'Interaction Insights', icon: Sparkles },
      { to: '/recommendations', label: 'Recommendations', icon: Lightbulb },
    ],
  },
  {
    heading: 'Account & Security',
    items: [
      { to: '/profile', label: 'User Profile', icon: UserRound },
      { to: '/change-password', label: 'Change Password', icon: KeyRound },
      {
        to: '/security-questions',
        label: 'Security Questions',
        icon: ShieldCheck,
      },
      { to: '/settings', label: 'Settings', icon: Settings },
    ],
  },
]

export function AppLayout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [mobileOpen, setMobileOpen] = useState(false)

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const initials = (user?.name ?? 'U')
    .split(/\s+/)
    .map((part) => part[0])
    .join('')
    .slice(0, 2)
    .toUpperCase()

  const sidebarContent = (
    <div className="flex h-full flex-col justify-between">
      <div>
        <div className="mb-6 flex items-center justify-between px-2">
          <NavLink
            to="/"
            onClick={() => setMobileOpen(false)}
            className="flex items-center gap-2.5 text-xl font-bold tracking-tight text-slate-900"
          >
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-purple-600 to-indigo-600 text-white shadow-sm shadow-purple-600/25">
              <BatteryCharging size={20} />
            </div>
            <span>
              Social<span className="text-purple-600">Battery</span>
            </span>
          </NavLink>
          <button
            type="button"
            onClick={() => setMobileOpen(false)}
            className="rounded-lg p-1.5 text-slate-400 hover:bg-purple-50 hover:text-purple-700 lg:hidden"
            aria-label="Close navigation menu"
          >
            <X size={20} />
          </button>
        </div>

        <nav className="space-y-6">
          {navGroups.map((group) => (
            <div key={group.heading}>
              <p className="mb-2 px-3 text-[11px] font-bold tracking-wider text-slate-400 uppercase">
                {group.heading}
              </p>
              <div className="space-y-1">
                {group.items.map(({ to, label, icon: Icon, end }) => (
                  <NavLink
                    key={to}
                    to={to}
                    end={end}
                    onClick={() => setMobileOpen(false)}
                    className={({ isActive }) =>
                      `flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-all ${
                        isActive
                          ? 'bg-gradient-to-r from-purple-600 to-indigo-600 text-white shadow-sm shadow-purple-600/20'
                          : 'text-slate-600 hover:bg-purple-50 hover:text-purple-700'
                      }`
                    }
                  >
                    <Icon size={18} />
                    <span>{label}</span>
                  </NavLink>
                ))}
              </div>
            </div>
          ))}
        </nav>
      </div>

      <div className="mt-6 border-t border-purple-100 pt-4">
        <div className="mb-3 flex items-center gap-3 rounded-xl bg-purple-50/70 p-2.5">
          <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-gradient-to-br from-purple-600 to-indigo-600 text-xs font-bold text-white">
            {initials}
          </div>
          <div className="min-w-0 flex-1">
            <p className="truncate text-sm font-semibold text-slate-800">
              {user?.name ?? 'User'}
            </p>
            <p className="truncate text-xs text-slate-500">
              {user?.email ?? ''}
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={handleLogout}
          className="flex w-full cursor-pointer items-center justify-center gap-2 rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-semibold text-slate-700 transition hover:border-rose-200 hover:bg-rose-50 hover:text-rose-700"
        >
          <LogOut size={16} />
          Sign Out
        </button>
      </div>
    </div>
  )

  return (
    <div className="min-h-screen bg-[#f8f7ff] text-slate-800">
      {/* Desktop Sidebar */}
      <aside className="fixed inset-y-0 left-0 z-30 hidden w-68 overflow-y-auto border-r border-purple-100 bg-white px-4 py-6 lg:block">
        {sidebarContent}
      </aside>

      {/* Mobile Drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div
            className="fixed inset-0 bg-slate-900/40 backdrop-blur-xs"
            onClick={() => setMobileOpen(false)}
          />
          <aside className="relative z-10 h-full w-72 overflow-y-auto bg-white px-4 py-6 shadow-2xl">
            {sidebarContent}
          </aside>
        </div>
      )}

      {/* Main Content */}
      <div className="lg:pl-68">
        <header className="sticky top-0 z-20 flex items-center justify-between gap-4 border-b border-purple-100 bg-white/90 px-4 py-3.5 backdrop-blur-md sm:px-6 lg:px-8">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={() => setMobileOpen(true)}
              className="rounded-xl border border-purple-100 bg-purple-50 p-2 text-purple-700 lg:hidden"
              aria-label="Open navigation menu"
            >
              <Menu size={20} />
            </button>
            <div>
              <p className="text-xs font-semibold text-purple-600">
                Emotional Wellness Companion
              </p>
              <p className="text-sm font-medium text-slate-600">
                Welcome back,{' '}
                <span className="font-semibold text-slate-900">
                  {user?.name ?? 'Friend'}
                </span>
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2.5">
            <NavLink
              to="/interactions"
              className="inline-flex items-center gap-1.5 rounded-xl bg-gradient-to-r from-purple-600 to-indigo-600 px-3.5 py-2 text-xs font-semibold text-white shadow-sm shadow-purple-600/20 transition hover:from-purple-700 hover:to-indigo-700 sm:text-sm"
            >
              <PlusCircle size={16} />
              <span className="hidden sm:inline">Log Interaction</span>
              <span className="sm:hidden">Log</span>
            </NavLink>
          </div>
        </header>

        <main className="mx-auto max-w-7xl p-4 sm:p-6 lg:p-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
