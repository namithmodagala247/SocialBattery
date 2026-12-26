import type { ReactNode } from 'react'

interface BadgeProps {
  children: ReactNode
  variant?: 'purple' | 'indigo' | 'emerald' | 'amber' | 'rose' | 'slate'
  className?: string
}

const badgeClasses = {
  purple: 'bg-purple-50 text-purple-700 border-purple-200',
  indigo: 'bg-indigo-50 text-indigo-700 border-indigo-200',
  emerald: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  amber: 'bg-amber-50 text-amber-700 border-amber-200',
  rose: 'bg-rose-50 text-rose-700 border-rose-200',
  slate: 'bg-slate-100 text-slate-700 border-slate-200',
}

export function Badge({
  children,
  variant = 'purple',
  className = '',
}: BadgeProps) {
  return (
    <span
      className={`inline-flex items-center gap-1 rounded-full border px-2.5 py-0.5 text-xs font-semibold ${badgeClasses[variant]} ${className}`}
    >
      {children}
    </span>
  )
}
