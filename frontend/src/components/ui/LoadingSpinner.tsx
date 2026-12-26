import { Loader2 } from 'lucide-react'

interface LoadingSpinnerProps {
  label?: string
  fullPage?: boolean
}

export function LoadingSpinner({
  label = 'Loading...',
  fullPage = false,
}: LoadingSpinnerProps) {
  return (
    <div
      className={`flex flex-col items-center justify-center gap-3 text-purple-700 ${
        fullPage ? 'min-h-[60vh]' : 'py-12'
      }`}
    >
      <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-purple-100/80">
        <Loader2 size={24} className="animate-spin text-purple-700" />
      </div>
      <p className="text-sm font-medium text-slate-500">{label}</p>
    </div>
  )
}
