import type { ReactNode } from 'react'
import { BatteryCharging } from 'lucide-react'

interface AuthLayoutProps {
  title: string
  subtitle: string
  children: ReactNode
  maxWidth?: 'md' | 'lg'
}

export function AuthLayout({
  title,
  subtitle,
  children,
  maxWidth = 'md',
}: AuthLayoutProps) {
  const widthClass = maxWidth === 'lg' ? 'max-w-xl' : 'max-w-md'

  return (
    <div className="relative flex min-h-screen items-center justify-center overflow-hidden bg-gradient-to-br from-purple-50 via-white to-indigo-50 p-4 sm:p-6">
      <div className="pointer-events-none absolute -left-24 -top-24 h-80 w-80 rounded-full bg-purple-200/40 blur-3xl" />
      <div className="pointer-events-none absolute -bottom-24 -right-24 h-80 w-80 rounded-full bg-indigo-200/40 blur-3xl" />

      <div
        className={`relative z-10 w-full ${widthClass} rounded-3xl border border-purple-100 bg-white/95 p-6 shadow-xl shadow-purple-900/5 backdrop-blur sm:p-8`}
      >
        <div className="mb-7 text-center">
          <div className="mx-auto mb-3.5 flex h-14 w-14 items-center justify-center rounded-2xl bg-gradient-to-br from-purple-600 to-indigo-600 text-white shadow-md shadow-purple-600/25">
            <BatteryCharging size={28} />
          </div>
          <span className="text-xs font-bold tracking-widest text-purple-600 uppercase">
            SocialBattery
          </span>
          <h1 className="mt-1.5 text-2xl font-bold tracking-tight text-slate-900 sm:text-3xl">
            {title}
          </h1>
          <p className="mt-1.5 text-sm text-slate-500">{subtitle}</p>
        </div>

        {children}
      </div>
    </div>
  )
}
