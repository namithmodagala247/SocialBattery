import { Link } from 'react-router-dom'
import {
  ArrowDownRight,
  ArrowUpRight,
  BarChart3,
  GitCompareArrows,
  Layers,
  RefreshCw,
} from 'lucide-react'
import {
  Area,
  AreaChart,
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
import { StatCard } from '../components/ui/StatCard'
import { useAsync } from '../hooks/useAsync'
import { batteryService } from '../services/batteryService'
import { formatShortDate, formatSignedEffect, roundEnergy } from '../utils/format'

export default function BatteryAnalytics() {
  const { data, loading, error, refetch } = useAsync(async () => {
    const [analytics, history] = await Promise.all([
      batteryService.getAnalytics(),
      batteryService.getHistory(),
    ])
    return { analytics, history }
  }, [])

  if (loading) {
    return <LoadingSpinner label="Loading battery analytics..." fullPage />
  }

  if (error || !data) {
    return (
      <div className="space-y-4">
        <PageHeader title="Battery Analytics" />
        <ErrorBanner
          message={error || 'Unable to load battery analytics.'}
          onRetry={refetch}
        />
      </div>
    )
  }

  const { analytics, history } = data

  const summaryChartData = [
    {
      metric: 'Social',
      current: roundEnergy(analytics.currentSocialEnergy),
      average: roundEnergy(analytics.averageSocialEnergy),
      highest: roundEnergy(analytics.highestSocialEnergy),
      lowest: roundEnergy(analytics.lowestSocialEnergy),
    },
    {
      metric: 'Mental',
      current: roundEnergy(analytics.currentMentalEnergy),
      average: roundEnergy(analytics.averageMentalEnergy),
      highest: roundEnergy(analytics.highestMentalEnergy),
      lowest: roundEnergy(analytics.lowestMentalEnergy),
    },
    {
      metric: 'Emotional',
      current: roundEnergy(analytics.currentEmotionalEnergy),
      average: roundEnergy(analytics.averageEmotionalEnergy),
      highest: roundEnergy(analytics.highestEmotionalEnergy),
      lowest: roundEnergy(analytics.lowestEmotionalEnergy),
    },
  ]

  const timelineData = [...history].reverse().map((item) => ({
    date: formatShortDate(item.recordedAt),
    social: roundEnergy(item.socialEnergy),
    mental: roundEnergy(item.mentalEnergy),
    emotional: roundEnergy(item.emotionalEnergy),
  }))

  const changeItems = [
    {
      label: 'Social Energy',
      current: analytics.currentSocialEnergy,
      avg: analytics.averageSocialEnergy,
      high: analytics.highestSocialEnergy,
      low: analytics.lowestSocialEnergy,
      change: analytics.socialEnergyChange,
    },
    {
      label: 'Mental Energy',
      current: analytics.currentMentalEnergy,
      avg: analytics.averageMentalEnergy,
      high: analytics.highestMentalEnergy,
      low: analytics.lowestMentalEnergy,
      change: analytics.mentalEnergyChange,
    },
    {
      label: 'Emotional Energy',
      current: analytics.currentEmotionalEnergy,
      avg: analytics.averageEmotionalEnergy,
      high: analytics.highestEmotionalEnergy,
      low: analytics.lowestEmotionalEnergy,
      change: analytics.emotionalEnergyChange,
    },
  ]

  return (
    <div className="space-y-6">
      <PageHeader
        title="Battery Analytics"
        description="Deep dive into your energy averages, extremes, and longitudinal shifts."
        actions={
          <>
            <Button
              variant="outline"
              size="sm"
              onClick={refetch}
              icon={<RefreshCw size={15} />}
            >
              Refresh
            </Button>
            <Link to="/compare">
              <Button size="sm" icon={<GitCompareArrows size={15} />}>
                Compare Snapshots
              </Button>
            </Link>
          </>
        }
      />

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard
          title="Total Snapshots"
          value={analytics.totalSnapshots}
          subtitle="Historical checkpoints analyzed"
          icon={<Layers size={20} />}
        />
        {changeItems.map((item) => (
          <StatCard
            key={item.label}
            title={`${item.label} Avg`}
            value={`${roundEnergy(item.avg)}%`}
            subtitle={`Current: ${roundEnergy(item.current)}% · Range: ${roundEnergy(item.low)}%–${roundEnergy(item.high)}%`}
            icon={<BarChart3 size={20} />}
            trend={{
              label: `${formatSignedEffect(item.change)}% net change`,
              positive: item.change >= 0,
            }}
          />
        ))}
      </div>

      {/* Detailed Dimension Cards */}
      <div className="grid gap-5 md:grid-cols-3">
        {changeItems.map((item) => {
          const isPositive = item.change >= 0
          return (
            <Card key={item.label} className="space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="text-base font-bold text-slate-900">
                  {item.label}
                </h3>
                <span
                  className={`inline-flex items-center gap-1 rounded-full px-2.5 py-1 text-xs font-semibold ${
                    isPositive
                      ? 'bg-emerald-50 text-emerald-700'
                      : 'bg-rose-50 text-rose-700'
                  }`}
                >
                  {isPositive ? (
                    <ArrowUpRight size={14} />
                  ) : (
                    <ArrowDownRight size={14} />
                  )}
                  {formatSignedEffect(item.change)}%
                </span>
              </div>

              <div className="grid grid-cols-2 gap-3 text-sm">
                <div className="rounded-xl bg-purple-50/70 p-3">
                  <p className="text-xs text-slate-500">Current</p>
                  <p className="mt-0.5 text-lg font-bold text-slate-900">
                    {roundEnergy(item.current)}%
                  </p>
                </div>
                <div className="rounded-xl bg-indigo-50/70 p-3">
                  <p className="text-xs text-slate-500">Average</p>
                  <p className="mt-0.5 text-lg font-bold text-slate-900">
                    {roundEnergy(item.avg)}%
                  </p>
                </div>
                <div className="rounded-xl bg-emerald-50/70 p-3">
                  <p className="text-xs text-slate-500">Highest</p>
                  <p className="mt-0.5 text-lg font-bold text-emerald-700">
                    {roundEnergy(item.high)}%
                  </p>
                </div>
                <div className="rounded-xl bg-rose-50/70 p-3">
                  <p className="text-xs text-slate-500">Lowest</p>
                  <p className="mt-0.5 text-lg font-bold text-rose-700">
                    {roundEnergy(item.low)}%
                  </p>
                </div>
              </div>
            </Card>
          )
        })}
      </div>

      {/* Charts */}
      <div className="grid gap-6 lg:grid-cols-2">
        <Card>
          <h2 className="text-base font-bold text-slate-900">
            Current vs Average vs Extremes
          </h2>
          <p className="mb-4 text-xs text-slate-500">
            Comparison across all three battery dimensions
          </p>
          <div className="h-72 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={summaryChartData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#ede9fe" />
                <XAxis dataKey="metric" stroke="#94a3b8" />
                <YAxis domain={[0, 100]} stroke="#94a3b8" />
                <Tooltip />
                <Legend />
                <Bar dataKey="current" name="Current" fill="#7c3aed" radius={[4, 4, 0, 0]} />
                <Bar dataKey="average" name="Average" fill="#4f46e5" radius={[4, 4, 0, 0]} />
                <Bar dataKey="highest" name="Highest" fill="#10b981" radius={[4, 4, 0, 0]} />
                <Bar dataKey="lowest" name="Lowest" fill="#f43f5e" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>

        <Card>
          <h2 className="text-base font-bold text-slate-900">
            Energy Changes Over Time
          </h2>
          <p className="mb-4 text-xs text-slate-500">
            Snapshot progression from oldest to most recent
          </p>

          {timelineData.length === 0 ? (
            <EmptyState
              title="No timeline data yet"
              description="Record interactions to build your longitudinal battery history."
            />
          ) : (
            <div className="h-72 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={timelineData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#ede9fe" />
                  <XAxis dataKey="date" stroke="#94a3b8" />
                  <YAxis domain={[0, 100]} stroke="#94a3b8" />
                  <Tooltip />
                  <Legend />
                  <Area
                    type="monotone"
                    dataKey="social"
                    name="Social"
                    stroke="#7c3aed"
                    fill="#7c3aed"
                    fillOpacity={0.12}
                    strokeWidth={2}
                  />
                  <Area
                    type="monotone"
                    dataKey="mental"
                    name="Mental"
                    stroke="#4f46e5"
                    fill="#4f46e5"
                    fillOpacity={0.1}
                    strokeWidth={2}
                  />
                  <Area
                    type="monotone"
                    dataKey="emotional"
                    name="Emotional"
                    stroke="#ec4899"
                    fill="#ec4899"
                    fillOpacity={0.08}
                    strokeWidth={2}
                  />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          )}
        </Card>
      </div>
    </div>
  )
}
