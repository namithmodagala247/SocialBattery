import { Link } from 'react-router-dom'
import { CalendarDays, PlusCircle, RefreshCw, Smile } from 'lucide-react'
import {
  Bar,
  BarChart,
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
import { StatCard } from '../components/ui/StatCard'
import { useAsync } from '../hooks/useAsync'
import { interactionService } from '../services/interactionService'
import { formatShortDate } from '../utils/format'

export default function DailyTrends() {
  const {
    data: trends,
    loading,
    error,
    refetch,
  } = useAsync(() => interactionService.getDailyTrends(), [])

  if (loading) {
    return <LoadingSpinner label="Loading daily interaction trends..." fullPage />
  }

  if (error) {
    return (
      <div className="space-y-4">
        <PageHeader title="Daily Interaction Trends" />
        <ErrorBanner message={error} onRetry={refetch} />
      </div>
    )
  }

  if (!trends || trends.length === 0) {
    return (
      <div className="space-y-6">
        <PageHeader
          title="Daily Interaction Trends"
          description="Track how your interaction volume and mood evolve day by day."
        />
        <EmptyState
          icon={<CalendarDays size={26} />}
          title="No daily trends available yet"
          description="Log interactions to visualize your daily interaction breakdown and mood averages."
          action={
            <Link to="/interactions">
              <Button size="sm" icon={<PlusCircle size={15} />}>
                Log Interaction
              </Button>
            </Link>
          }
        />
      </div>
    )
  }

  const totalDays = trends.length
  const totalInteractions = trends.reduce(
    (sum, item) => sum + item.totalInteractions,
    0
  )
  const avgMood =
    trends.reduce((sum, item) => sum + item.averageMoodRating, 0) / totalDays

  const chartData = trends.map((item) => ({
    date: formatShortDate(item.date),
    positive: item.positiveInteractions,
    neutral: item.neutralInteractions,
    negative: item.negativeInteractions,
    averageMood: Number(item.averageMoodRating.toFixed(2)),
  }))

  return (
    <div className="space-y-6">
      <PageHeader
        title="Daily Interaction Trends"
        description="Daily breakdown of positive, neutral, and draining interactions with average mood."
        actions={
          <Button
            variant="outline"
            size="sm"
            onClick={refetch}
            icon={<RefreshCw size={15} />}
          >
            Refresh
          </Button>
        }
      />

      <div className="grid gap-4 sm:grid-cols-3">
        <StatCard
          title="Active Days"
          value={totalDays}
          subtitle="Days with recorded interactions"
          icon={<CalendarDays size={20} />}
        />
        <StatCard
          title="Total Logged"
          value={totalInteractions}
          subtitle="Interactions across all active days"
          icon={<PlusCircle size={20} />}
        />
        <StatCard
          title="Daily Avg Mood"
          value={`${avgMood.toFixed(1)} / 10`}
          subtitle="Mean daily mood rating"
          icon={<Smile size={20} />}
        />
      </div>

      <div className="grid gap-6 lg:grid-cols-2">
        <Card>
          <h2 className="text-base font-bold text-slate-900">
            Daily Interaction Breakdown
          </h2>
          <p className="mb-4 text-xs text-slate-500">
            Positive, neutral, and negative counts per day
          </p>
          <div className="h-72 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={chartData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#ede9fe" />
                <XAxis dataKey="date" stroke="#94a3b8" />
                <YAxis allowDecimals={false} stroke="#94a3b8" />
                <Tooltip />
                <Legend />
                <Bar
                  dataKey="positive"
                  name="Positive"
                  stackId="a"
                  fill="#10b981"
                />
                <Bar
                  dataKey="neutral"
                  name="Neutral"
                  stackId="a"
                  fill="#6366f1"
                />
                <Bar
                  dataKey="negative"
                  name="Negative"
                  stackId="a"
                  fill="#f43f5e"
                  radius={[4, 4, 0, 0]}
                />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>

        <Card>
          <h2 className="text-base font-bold text-slate-900">
            Average Mood Rating Over Time
          </h2>
          <p className="mb-4 text-xs text-slate-500">
            Daily mood trajectory (1–10 scale)
          </p>
          <div className="h-72 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={chartData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#ede9fe" />
                <XAxis dataKey="date" stroke="#94a3b8" />
                <YAxis domain={[0, 10]} stroke="#94a3b8" />
                <Tooltip />
                <Legend />
                <Line
                  type="monotone"
                  dataKey="averageMood"
                  name="Avg Mood"
                  stroke="#7c3aed"
                  strokeWidth={2.5}
                  dot={{ r: 4 }}
                />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </Card>
      </div>

      <Card padding="none" className="overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-purple-100 bg-purple-50/70 text-xs font-semibold text-slate-600 uppercase">
              <tr>
                <th className="px-5 py-3.5">Date</th>
                <th className="px-5 py-3.5">Total</th>
                <th className="px-5 py-3.5">Positive</th>
                <th className="px-5 py-3.5">Neutral</th>
                <th className="px-5 py-3.5">Negative</th>
                <th className="px-5 py-3.5">Avg Mood</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-purple-50">
              {trends.map((row) => (
                <tr key={row.date} className="hover:bg-purple-50/30">
                  <td className="px-5 py-3.5 font-semibold text-slate-900">
                    {row.date}
                  </td>
                  <td className="px-5 py-3.5 text-slate-700">
                    {row.totalInteractions}
                  </td>
                  <td className="px-5 py-3.5 font-semibold text-emerald-600">
                    {row.positiveInteractions}
                  </td>
                  <td className="px-5 py-3.5 font-semibold text-indigo-600">
                    {row.neutralInteractions}
                  </td>
                  <td className="px-5 py-3.5 font-semibold text-rose-600">
                    {row.negativeInteractions}
                  </td>
                  <td className="px-5 py-3.5 font-semibold text-purple-700">
                    {row.averageMoodRating.toFixed(1)} / 10
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Card>
    </div>
  )
}
