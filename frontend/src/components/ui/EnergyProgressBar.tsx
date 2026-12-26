interface EnergyProgressBarProps {
  label: string
  value: number
  subtitle?: string
  accent?: 'purple' | 'indigo' | 'violet' | 'emerald'
}

const barColorMap = {
  purple: 'from-purple-600 to-fuchsia-500',
  indigo: 'from-indigo-600 to-blue-500',
  violet: 'from-violet-600 to-purple-500',
  emerald: 'from-emerald-500 to-teal-500',
}

export function EnergyProgressBar({
  label,
  value,
  subtitle,
  accent = 'purple',
}: EnergyProgressBarProps) {
  const clamped = Math.max(0, Math.min(100, Math.round(value)))

  return (
    <div>
      <div className="mb-2 flex items-baseline justify-between gap-2">
        <div>
          <span className="text-sm font-semibold text-slate-700">{label}</span>
          {subtitle && (
            <span className="ml-2 text-xs text-slate-400">{subtitle}</span>
          )}
        </div>
        <span className="text-sm font-bold text-slate-900">{clamped}%</span>
      </div>
      <div className="h-2.5 w-full overflow-hidden rounded-full bg-purple-100">
        <div
          className={`h-full rounded-full bg-gradient-to-r transition-all duration-500 ${barColorMap[accent]}`}
          style={{ width: `${clamped}%` }}
        />
      </div>
    </div>
  )
}
