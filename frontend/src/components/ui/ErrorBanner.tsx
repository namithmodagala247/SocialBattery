import { AlertCircle, RefreshCw } from 'lucide-react'
import { Button } from './Button'

interface ErrorBannerProps {
  message: string
  onRetry?: () => void
}

export function ErrorBanner({ message, onRetry }: ErrorBannerProps) {
  if (!message) return null

  return (
    <div className="flex flex-col justify-between gap-3 rounded-2xl border border-rose-200 bg-rose-50/80 p-4 text-rose-800 sm:flex-row sm:items-center">
      <div className="flex items-start gap-3">
        <AlertCircle size={20} className="mt-0.5 shrink-0 text-rose-600" />
        <p className="text-sm font-medium">{message}</p>
      </div>
      {onRetry && (
        <Button
          type="button"
          variant="outline"
          size="sm"
          onClick={onRetry}
          icon={<RefreshCw size={14} />}
          className="shrink-0 border-rose-200 text-rose-700 hover:bg-rose-100"
        >
          Retry
        </Button>
      )}
    </div>
  )
}
