import { useEffect, useState } from 'react'
import { ArrowDownRight, ArrowUpRight, GitCompareArrows } from 'lucide-react'
import { Link } from 'react-router-dom'
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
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
import type { BatteryComparisonResponse } from '../types/battery'
import { extractApiErrorMessage } from '../utils/error'
import { formatDateTime, formatSignedEffect, roundEnergy } from '../utils/format'

export default function BatteryComparison() {
  const {
    data: history,
    loading: historyLoading,
    error: historyError,
    refetch,
  } = useAsync(() => batteryService.getHistory(), [])

  const [firstId, setFirstId] = useState<number | ''>('')
  const [secondId, setSecondId] = useState<number | ''>('')
  const [comparison, setComparison] =
    useState<BatteryComparisonResponse | null>(null)
  const [comparing, setComparing] = useState(false)
  const [compareError, setCompareError] = useState('')

  useEffect(() => {
    if (history && history.length >= 2 && firstId === '' && secondId === '') {
      setFirstId(history[1].id)
      setSecondId(history[0].id)
    }
  }, [history, firstId, secondId])

  const handleCompare = async () => {
    setCompareError('')
    if (!firstId || !secondId) {
      setCompareError('Please select two snapshots to compare.')
      return
    }
    if (firstId === secondId) {
      setCompareError('Please select two different snapshots.')
      return
    }

    setComparing(true)
    try {
      const result = await batteryService.compareSnapshots(
        Number(firstId),
        Number(secondId)
      )
      setComparison(result)
    } catch (err) {
      setCompareError(
        extractApiErrorMessage(err, 'Unable to compare the selected snapshots.')
      )
    } finally {
      setComparing(false)
    }
  }

  useEffect(() => {
    if (firstId && secondId && firstId !== secondId) {
      void handleCompare()
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [firstId, secondId])

  if (historyLoading) {
    return <LoadingSpinner label="Loading snapshots for comparison..." fullPage />
  }

  if (historyError) {
    return (
      <div className="space-y-4">
        <PageHeader title="Battery Comparison" />
        <ErrorBanner message={historyError} onRetry={refetch} />
      </div>
    )
  }

  if (!history || history.length < 2) {
    return (
      <div className="space-y-6">
        <PageHeader
          title="Battery Comparison"
          description="Compare two historical battery snapshots side by side."
        />
        <EmptyState
          icon={<GitCompareArrows size={26} />}
          title="At least 2 snapshots are needed"
          description="Log more interactions over time to create multiple battery snapshots you can compare."
          action={
            <Link to="/interactions">
              <Button size="sm">Log Interaction</Button>
            </Link>
          }
        />
      </div>
    )
  }

  const chartData = comparison
    ? [
        {
          energy: 'Social',
          first: roundEnergy(comparison.firstSocialEnergy),
          second: roundEnergy(comparison.secondSocialEnergy),
        },
        {
          energy: 'Mental',
          first: roundEnergy(comparison.firstMentalEnergy),
          second: roundEnergy(comparison.secondMentalEnergy),
        },
        {
          energy: 'Emotional',
          first: roundEnergy(comparison.firstEmotionalEnergy),
          second: roundEnergy(comparison.secondEmotionalEnergy),
        },
      ]
    : []

  const diffRows = comparison
    ? [
        {
          label: 'Social Energy',
          first: comparison.firstSocialEnergy,
          second: comparison.secondSocialEnergy,
          diff: comparison.socialEnergyDifference,
        },
        {
          label: 'Mental Energy',
          first: comparison.firstMentalEnergy,
          second: comparison.secondMentalEnergy,
          diff: comparison.mentalEnergyDifference,
        },
        {
          label: 'Emotional Energy',
          first: comparison.firstEmotionalEnergy,
          second: comparison.secondEmotionalEnergy,
          diff: comparison.emotionalEnergyDifference,
        },
      ]
    : []

  return (
    <div className="space-y-6">
      <PageHeader
        title="Battery Comparison"
        description="Select any two recorded snapshots to measure energy shifts."
      />

      <Card>
        <div className="grid gap-4 md:grid-cols-3 md:items-end">
          <div>
            <label
              htmlFor="compare-first"
              className="mb-1.5 block text-xs font-semibold text-slate-600"
            >
              First Snapshot (Baseline)
            </label>
            <select
              id="compare-first"
              value={firstId}
              onChange={(e) => setFirstId(Number(e.target.value))}
              className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-slate-800 outline-none focus:border-purple-500"
            >
              {history.map((item) => (
                <option key={item.id} value={item.id}>
                  #{item.id} — {formatDateTime(item.recordedAt)} (S:{roundEnergy(item.socialEnergy)}%)
                </option>
              ))}
            </select>
          </div>

          <div>
            <label
              htmlFor="compare-second"
              className="mb-1.5 block text-xs font-semibold text-slate-600"
            >
              Second Snapshot (Target)
            </label>
            <select
              id="compare-second"
              value={secondId}
              onChange={(e) => setSecondId(Number(e.target.value))}
              className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-slate-800 outline-none focus:border-purple-500"
            >
              {history.map((item) => (
                <option key={item.id} value={item.id}>
                  #{item.id} — {formatDateTime(item.recordedAt)} (S:{roundEnergy(item.socialEnergy)}%)
                </option>
              ))}
            </select>
          </div>

          <Button
            type="button"
            loading={comparing}
            onClick={handleCompare}
            icon={<GitCompareArrows size={16} />}
          >
            Compare Snapshots
          </Button>
        </div>

        {compareError && (
          <p className="mt-3 text-sm font-medium text-rose-600">
            {compareError}
          </p>
        )}
      </Card>

      {comparing ? (
        <LoadingSpinner label="Comparing snapshots..." />
      ) : (
        comparison && (
          <>
            <div className="grid gap-5 md:grid-cols-3">
              {diffRows.map((row) => {
                const positive = row.diff >= 0
                return (
                  <Card key={row.label} className="space-y-3">
                    <div className="flex items-center justify-between">
                      <h3 className="text-base font-bold text-slate-900">
                        {row.label}
                      </h3>
                      <span
                        className={`inline-flex items-center gap-1 rounded-full px-2.5 py-1 text-xs font-semibold ${
                          positive
                            ? 'bg-emerald-50 text-emerald-700'
                            : 'bg-rose-50 text-rose-700'
                        }`}
                      >
                        {positive ? (
                          <ArrowUpRight size={14} />
                        ) : (
                          <ArrowDownRight size={14} />
                        )}
                        {formatSignedEffect(row.diff)}%
                      </span>
                    </div>

                    <div className="grid grid-cols-2 gap-3 text-sm">
                      <div className="rounded-xl bg-purple-50/70 p-3">
                        <p className="text-xs text-slate-500">Baseline</p>
                        <p className="mt-0.5 text-lg font-bold text-slate-900">
                          {roundEnergy(row.first)}%
                        </p>
                      </div>
                      <div className="rounded-xl bg-indigo-50/70 p-3">
                        <p className="text-xs text-slate-500">Target</p>
                        <p className="mt-0.5 text-lg font-bold text-slate-900">
                          {roundEnergy(row.second)}%
                        </p>
                      </div>
                    </div>
                  </Card>
                )
              })}
            </div>

            <Card>
              <div className="mb-4 flex flex-col justify-between gap-2 sm:flex-row sm:items-center">
                <div>
                  <h2 className="text-base font-bold text-slate-900">
                    Side-by-Side Comparison
                  </h2>
                  <p className="text-xs text-slate-500">
                    {formatDateTime(comparison.firstRecordedAt)} vs{' '}
                    {formatDateTime(comparison.secondRecordedAt)}
                  </p>
                </div>
              </div>
              <div className="h-72 w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={chartData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#ede9fe" />
                    <XAxis dataKey="energy" stroke="#94a3b8" />
                    <YAxis domain={[0, 100]} stroke="#94a3b8" />
                    <Tooltip />
                    <Legend />
                    <Bar
                      dataKey="first"
                      name="Baseline Snapshot"
                      fill="#a78bfa"
                      radius={[4, 4, 0, 0]}
                    />
                    <Bar
                      dataKey="second"
                      name="Target Snapshot"
                      fill="#4f46e5"
                      radius={[4, 4, 0, 0]}
                    />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </Card>
          </>
        )
      )}
    </div>
  )
}
