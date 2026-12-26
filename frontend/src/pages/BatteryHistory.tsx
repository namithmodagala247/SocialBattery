import { useState, type FormEvent } from 'react'
import { Calendar, Filter, GitCompareArrows, History, RotateCcw } from 'lucide-react'
import { Link } from 'react-router-dom'
import {
  CartesianGrid,
  Legend,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { EmptyState } from '../components/ui/EmptyState'
import { ErrorBanner } from '../components/ui/ErrorBanner'
import { LoadingSpinner } from '../components/ui/LoadingSpinner'
import { PageHeader } from '../components/ui/PageHeader'
import { useAsync } from '../hooks/useAsync'
import { batteryService } from '../services/batteryService'
import { formatDateTime, formatShortDate, roundEnergy } from '../utils/format'

export default function BatteryHistory() {
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')
  const [appliedRange, setAppliedRange] = useState<{
    startDate?: string
    endDate?: string
  }>({})
  const [validationError, setValidationError] = useState('')

  const { data: history, loading, error, refetch } = useAsync(
    () => batteryService.getHistory(appliedRange),
    [appliedRange.startDate, appliedRange.endDate]
  )

  const handleFilter = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setValidationError('')

    if ((startDate && !endDate) || (!startDate && endDate)) {
      setValidationError('Please provide both start date and end date.')
      return
    }

    if (startDate && endDate && startDate > endDate) {
      setValidationError('Start date cannot be after end date.')
      return
    }

    setAppliedRange(
      startDate && endDate ? { startDate, endDate } : {}
    )
  }

  const handleReset = () => {
    setStartDate('')
    setEndDate('')
    setValidationError('')
    setAppliedRange({})
  }

  const chartData = [...(history ?? [])].reverse().map((item) => ({
    label: formatShortDate(item.recordedAt),
    social: roundEnergy(item.socialEnergy),
    mental: roundEnergy(item.mentalEnergy),
    emotional: roundEnergy(item.emotionalEnergy),
  }))

  return (
    <div className="space-y-6">
      <PageHeader
        title="Battery History"
        description="Inspect your recorded energy snapshots and filter by date range."
        actions={
          <Link to="/compare">
            <Button size="sm" icon={<GitCompareArrows size={15} />}>
              Compare Snapshots
            </Button>
          </Link>
        }
      />

      {/* Date Filter Card */}
      <Card>
        <form
          onSubmit={handleFilter}
          className="flex flex-col gap-4 md:flex-row md:items-end"
        >
          <div className="flex-1">
            <label
              htmlFor="history-start"
              className="mb-1.5 flex items-center gap-1.5 text-xs font-semibold text-slate-600"
            >
              <Calendar size={14} className="text-purple-600" />
              Start Date
            </label>
            <input
              id="history-start"
              type="date"
              value={startDate}
              onChange={(e) => setStartDate(e.target.value)}
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-sm text-slate-800 outline-none focus:border-purple-500"
            />
          </div>

          <div className="flex-1">
            <label
              htmlFor="history-end"
              className="mb-1.5 flex items-center gap-1.5 text-xs font-semibold text-slate-600"
            >
              <Calendar size={14} className="text-purple-600" />
              End Date
            </label>
            <input
              id="history-end"
              type="date"
              value={endDate}
              onChange={(e) => setEndDate(e.target.value)}
              className="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-sm text-slate-800 outline-none focus:border-purple-500"
            />
          </div>

          <div className="flex items-center gap-2">
            <Button type="submit" size="md" icon={<Filter size={15} />}>
              Apply Filter
            </Button>
            {(startDate || endDate || appliedRange.startDate) && (
              <Button
                type="button"
                variant="outline"
                size="md"
                onClick={handleReset}
                icon={<RotateCcw size={15} />}
              >
                Reset
              </Button>
            )}
          </div>
        </form>

        {validationError && (
          <p className="mt-3 text-sm font-medium text-rose-600">
            {validationError}
          </p>
        )}
      </Card>

      {error && <ErrorBanner message={error} onRetry={refetch} />}

      {loading ? (
        <LoadingSpinner label="Loading battery snapshots..." />
      ) : !history || history.length === 0 ? (
        <EmptyState
          icon={<History size={26} />}
          title="No battery snapshots found"
          description={
            appliedRange.startDate
              ? 'No snapshots were recorded in the selected date range.'
              : 'Log an interaction to start building your battery history.'
          }
          action={
            appliedRange.startDate ? (
              <Button variant="outline" size="sm" onClick={handleReset}>
                Show Recent Snapshots
              </Button>
            ) : (
              <Link to="/interactions">
                <Button size="sm">Log Interaction</Button>
              </Link>
            )
          }
        />
      ) : (
        <>
          <Card>
            <h2 className="text-base font-bold text-slate-900">
              Snapshot Trend
            </h2>
            <p className="mb-4 text-xs text-slate-500">
              Showing {history.length} snapshot{history.length === 1 ? '' : 's'}
            </p>
            <div className="h-72 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={chartData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#ede9fe" />
                  <XAxis dataKey="label" stroke="#94a3b8" />
                  <YAxis domain={[0, 100]} stroke="#94a3b8" />
                  <Tooltip />
                  <Legend />
                  <Line
                    type="monotone"
                    dataKey="social"
                    name="Social"
                    stroke="#7c3aed"
                    strokeWidth={2.5}
                    dot={{ r: 3 }}
                  />
                  <Line
                    type="monotone"
                    dataKey="mental"
                    name="Mental"
                    stroke="#4f46e5"
                    strokeWidth={2.5}
                    dot={{ r: 3 }}
                  />
                  <Line
                    type="monotone"
                    dataKey="emotional"
                    name="Emotional"
                    stroke="#ec4899"
                    strokeWidth={2.5}
                    dot={{ r: 3 }}
                  />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </Card>

          <Card padding="none" className="overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead className="border-b border-purple-100 bg-purple-50/70 text-xs font-semibold text-slate-600 uppercase">
                  <tr>
                    <th className="px-5 py-3.5">Snapshot ID</th>
                    <th className="px-5 py-3.5">Recorded At</th>
                    <th className="px-5 py-3.5">Social</th>
                    <th className="px-5 py-3.5">Mental</th>
                    <th className="px-5 py-3.5">Emotional</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-purple-50">
                  {history.map((item) => (
                    <tr
                      key={item.id}
                      className="transition hover:bg-purple-50/30"
                    >
                      <td className="px-5 py-3.5 font-semibold text-purple-700">
                        #{item.id}
                      </td>
                      <td className="px-5 py-3.5 text-slate-600">
                        {formatDateTime(item.recordedAt)}
                      </td>
                      <td className="px-5 py-3.5 font-semibold text-slate-900">
                        {roundEnergy(item.socialEnergy)}%
                      </td>
                      <td className="px-5 py-3.5 font-semibold text-slate-900">
                        {roundEnergy(item.mentalEnergy)}%
                      </td>
                      <td className="px-5 py-3.5 font-semibold text-slate-900">
                        {roundEnergy(item.emotionalEnergy)}%
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </Card>
        </>
      )}
    </div>
  )
}
