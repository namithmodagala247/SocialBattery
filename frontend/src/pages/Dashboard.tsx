import { Link } from 'react-router-dom'
import {
  Activity,
  ArrowRight,
  BatteryCharging,
  Brain,
  Heart,
  Lightbulb,
  PlusCircle,
  RefreshCw,
  Smile,
  Sparkles,
  Users,
} from 'lucide-react'
import {
  Area,
  AreaChart,
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { EmptyState } from '../components/ui/EmptyState'
import { EnergyProgressBar } from '../components/ui/EnergyProgressBar'
import { ErrorBanner } from '../components/ui/ErrorBanner'
import { LoadingSpinner } from '../components/ui/LoadingSpinner'
import { PageHeader } from '../components/ui/PageHeader'
import { StatCard } from '../components/ui/StatCard'
import { useAsync } from '../hooks/useAsync'
import { batteryService } from '../services/batteryService'
import { dashboardService } from '../services/dashboardService'
import { interactionService } from '../services/interactionService'
import {
  capitalizeWords,
  computeOverallBattery,
  formatDateTime,
  formatShortDate,
  formatSignedEffect,
  roundEnergy,
} from '../utils/format'

export default function Dashboard() {
  const { data, loading, error, refetch } = useAsync(async () => {
    const [dashboard, history, trends, recommendations] = await Promise.all([
      dashboardService.getDashboard(),
      batteryService.getHistory(),
      interactionService.getDailyTrends(),
      batteryService.getRecommendations(),
    ])
    return { dashboard, history, trends, recommendations }
  }, [])

  if (loading) {
    return <LoadingSpinner label="Loading your wellness dashboard..." fullPage />
  }

  if (error || !data) {
    return (
      <div className="space-y-4">
        <PageHeader title="Dashboard" />
        <ErrorBanner
          message={error || 'Unable to load dashboard data.'}
          onRetry={refetch}
        />
      </div>
    )
  }

  const { dashboard, history, trends, recommendations } = data
  const { battery, statistics, recentInteractions, totalInteractions } =
    dashboard

  const overallBattery = computeOverallBattery(
    battery.socialEnergy,
    battery.mentalEnergy,
    battery.emotionalEnergy
  )

  const snapshotChartData = [...history]
    .reverse()
    .slice(-10)
    .map((item) => ({
      time: formatShortDate(item.recordedAt),
      social: roundEnergy(item.socialEnergy),
      mental: roundEnergy(item.mentalEnergy),
      emotional: roundEnergy(item.emotionalEnergy),
    }))

  const dailyTrendChartData = [...trends].slice(-7).map((item) => ({
    date: formatShortDate(item.date),
    positive: item.positiveInteractions,
    neutral: item.neutralInteractions,
    negative: item.negativeInteractions,
  }))

  const statusBadgeVariant =
    recommendations.overallStatus === 'GOOD'
      ? 'emerald'
      : recommendations.overallStatus === 'MODERATE'
        ? 'amber'
        : 'rose'

  return (
    <div className="space-y-6">
      <PageHeader
        title={`Hello, ${dashboard.name}`}
        description="Your real-time social, mental, and emotional energy overview."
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
            <Link to="/interactions">
              <Button size="sm" icon={<PlusCircle size={15} />}>
                Log Interaction
              </Button>
            </Link>
          </>
        }
      />

      {/* Hero Overall Battery Card */}
      <div className="relative overflow-hidden rounded-3xl bg-gradient-to-r from-purple-700 via-purple-600 to-indigo-600 p-6 text-white shadow-lg shadow-purple-900/15 sm:p-8">
        <div className="pointer-events-none absolute -right-12 -top-12 h-56 w-56 rounded-full bg-white/10 blur-2xl" />
        <div className="relative z-10 flex flex-col justify-between gap-6 lg:flex-row lg:items-center">
          <div className="space-y-2">
            <div className="inline-flex items-center gap-2 rounded-full bg-white/15 px-3 py-1 text-xs font-semibold text-purple-50">
              <BatteryCharging size={14} />
              Overall Social Battery
            </div>
            <div className="flex items-baseline gap-3">
              <span className="text-5xl font-extrabold tracking-tight sm:text-6xl">
                {overallBattery}%
              </span>
              <span className="rounded-full bg-white/20 px-3 py-1 text-xs font-semibold">
                {recommendations.overallStatus.replace(/_/g, ' ')}
              </span>
            </div>
            <p className="text-xs text-purple-100 sm:text-sm">
              Last updated: {formatDateTime(battery.updatedAt)}
            </p>
          </div>

          <div className="w-full max-w-md space-y-3 rounded-2xl bg-white/10 p-4 backdrop-blur-xs">
            <div className="flex items-center justify-between text-xs font-semibold text-purple-100">
              <span>Composite Energy Level</span>
              <span>{overallBattery} / 100</span>
            </div>
            <div className="h-3 w-full overflow-hidden rounded-full bg-white/20">
              <div
                className="h-full rounded-full bg-white transition-all duration-500"
                style={{ width: `${overallBattery}%` }}
              />
            </div>
            <div className="grid grid-cols-3 gap-2 pt-1 text-center text-xs">
              <div className="rounded-xl bg-white/10 px-2 py-1.5">
                <p className="text-purple-200">Social</p>
                <p className="font-bold">{roundEnergy(battery.socialEnergy)}%</p>
              </div>
              <div className="rounded-xl bg-white/10 px-2 py-1.5">
                <p className="text-purple-200">Mental</p>
                <p className="font-bold">{roundEnergy(battery.mentalEnergy)}%</p>
              </div>
              <div className="rounded-xl bg-white/10 px-2 py-1.5">
                <p className="text-purple-200">Emotional</p>
                <p className="font-bold">
                  {roundEnergy(battery.emotionalEnergy)}%
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Three Core Energy Cards */}
      <div className="grid gap-5 md:grid-cols-3">
        <Card className="space-y-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2.5">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-purple-100 text-purple-700">
                <Users size={20} />
              </div>
              <div>
                <h3 className="text-sm font-semibold text-slate-800">
                  Social Energy
                </h3>
                <p className="text-xs text-slate-400">Interpersonal capacity</p>
              </div>
            </div>
          </div>
          <EnergyProgressBar
            label="Current Level"
            value={battery.socialEnergy}
            accent="purple"
          />
        </Card>

        <Card className="space-y-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2.5">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-100 text-indigo-700">
                <Brain size={20} />
              </div>
              <div>
                <h3 className="text-sm font-semibold text-slate-800">
                  Mental Energy
                </h3>
                <p className="text-xs text-slate-400">Cognitive focus</p>
              </div>
            </div>
          </div>
          <EnergyProgressBar
            label="Current Level"
            value={battery.mentalEnergy}
            accent="indigo"
          />
        </Card>

        <Card className="space-y-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2.5">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-violet-100 text-violet-700">
                <Heart size={20} />
              </div>
              <div>
                <h3 className="text-sm font-semibold text-slate-800">
                  Emotional Energy
                </h3>
                <p className="text-xs text-slate-400">Mood resilience</p>
              </div>
            </div>
          </div>
          <EnergyProgressBar
            label="Current Level"
            value={battery.emotionalEnergy}
            accent="violet"
          />
        </Card>
      </div>

      {/* Statistics Row */}
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard
          title="Total Interactions"
          value={totalInteractions}
          subtitle={`${statistics.positiveInteractions} positive · ${statistics.neutralInteractions} neutral · ${statistics.negativeInteractions} draining`}
          icon={<Activity size={20} />}
        />
        <StatCard
          title="Average Mood"
          value={
            totalInteractions > 0
              ? `${statistics.averageMoodRating.toFixed(1)} / 10`
              : '—'
          }
          subtitle="Across all logged interactions"
          icon={<Smile size={20} />}
        />
        <StatCard
          title="Top Category"
          value={capitalizeWords(statistics.mostFrequentInteractionType)}
          subtitle="Most frequent interaction type"
          icon={<Sparkles size={20} />}
        />
        <StatCard
          title="Battery Snapshots"
          value={history.length}
          subtitle="Recorded energy checkpoints"
          icon={<BatteryCharging size={20} />}
        />
      </div>

      {/* Charts Row: Recent Battery Snapshots + Daily Trends */}
      <div className="grid gap-6 lg:grid-cols-2">
        <Card>
          <div className="mb-4 flex items-center justify-between">
            <div>
              <h2 className="text-base font-bold text-slate-900">
                Recent Battery Snapshots
              </h2>
              <p className="text-xs text-slate-500">
                Latest energy trajectory over time
              </p>
            </div>
            <Link
              to="/history"
              className="inline-flex items-center gap-1 text-xs font-semibold text-purple-700 hover:underline"
            >
              View History <ArrowRight size={14} />
            </Link>
          </div>

          {snapshotChartData.length === 0 ? (
            <EmptyState
              title="No snapshots yet"
              description="Log an interaction to record your first battery snapshot."
            />
          ) : (
            <div className="h-64 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={snapshotChartData}>
                  <defs>
                    <linearGradient id="dashSocial" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#9333ea" stopOpacity={0.25} />
                      <stop offset="95%" stopColor="#9333ea" stopOpacity={0} />
                    </linearGradient>
                    <linearGradient id="dashMental" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#4f46e5" stopOpacity={0.2} />
                      <stop offset="95%" stopColor="#4f46e5" stopOpacity={0} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="#ede9fe" />
                  <XAxis dataKey="time" tick={{ fontSize: 12 }} stroke="#94a3b8" />
                  <YAxis domain={[0, 100]} tick={{ fontSize: 12 }} stroke="#94a3b8" />
                  <Tooltip />
                  <Area
                    type="monotone"
                    dataKey="social"
                    name="Social"
                    stroke="#9333ea"
                    fill="url(#dashSocial)"
                    strokeWidth={2}
                  />
                  <Area
                    type="monotone"
                    dataKey="mental"
                    name="Mental"
                    stroke="#4f46e5"
                    fill="url(#dashMental)"
                    strokeWidth={2}
                  />
                  <Area
                    type="monotone"
                    dataKey="emotional"
                    name="Emotional"
                    stroke="#a855f7"
                    fill="none"
                    strokeWidth={2}
                  />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          )}
        </Card>

        <Card>
          <div className="mb-4 flex items-center justify-between">
            <div>
              <h2 className="text-base font-bold text-slate-900">
                Daily Interaction Trends
              </h2>
              <p className="text-xs text-slate-500">
                Positive, neutral, and negative mood distribution
              </p>
            </div>
            <Link
              to="/trends"
              className="inline-flex items-center gap-1 text-xs font-semibold text-purple-700 hover:underline"
            >
              Full Trends <ArrowRight size={14} />
            </Link>
          </div>

          {dailyTrendChartData.length === 0 ? (
            <EmptyState
              title="No daily trends yet"
              description="Once you log interactions, daily mood patterns will appear here."
            />
          ) : (
            <div className="h-64 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={dailyTrendChartData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#ede9fe" />
                  <XAxis dataKey="date" tick={{ fontSize: 12 }} stroke="#94a3b8" />
                  <YAxis allowDecimals={false} tick={{ fontSize: 12 }} stroke="#94a3b8" />
                  <Tooltip />
                  <Bar
                    dataKey="positive"
                    name="Positive"
                    stackId="a"
                    fill="#10b981"
                    radius={[0, 0, 0, 0]}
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
          )}
        </Card>
      </div>

      {/* Bottom Row: Latest Interactions + Personalized Recommendations */}
      <div className="grid gap-6 lg:grid-cols-2">
        <Card>
          <div className="mb-4 flex items-center justify-between">
            <div>
              <h2 className="text-base font-bold text-slate-900">
                Latest Interactions
              </h2>
              <p className="text-xs text-slate-500">
                Your most recent logged activities
              </p>
            </div>
            <Link
              to="/interactions"
              className="inline-flex items-center gap-1 text-xs font-semibold text-purple-700 hover:underline"
            >
              Manage All <ArrowRight size={14} />
            </Link>
          </div>

          {recentInteractions.length === 0 ? (
            <EmptyState
              title="No interactions logged"
              description="Record your first social interaction or recharge session."
              action={
                <Link to="/interactions">
                  <Button size="sm">Log First Interaction</Button>
                </Link>
              }
            />
          ) : (
            <div className="divide-y divide-purple-50">
              {recentInteractions.map((item) => (
                <div
                  key={item.id}
                  className="flex flex-col justify-between gap-2 py-3 first:pt-0 last:pb-0 sm:flex-row sm:items-center"
                >
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="font-semibold text-slate-800">
                        {capitalizeWords(item.type)}
                      </span>
                      <Badge variant="purple">Mood {item.moodRating}/10</Badge>
                    </div>
                    <p className="mt-0.5 text-xs text-slate-400">
                      {item.duration} min · Intensity {item.intensity}/10 ·{' '}
                      {formatDateTime(item.occurredAt)}
                    </p>
                  </div>
                  <div className="flex items-center gap-2 text-xs font-semibold">
                    <span className="rounded-lg bg-purple-50 px-2 py-1 text-purple-700">
                      S {formatSignedEffect(item.socialEffect)}
                    </span>
                    <span className="rounded-lg bg-indigo-50 px-2 py-1 text-indigo-700">
                      M {formatSignedEffect(item.mentalEffect)}
                    </span>
                    <span className="rounded-lg bg-violet-50 px-2 py-1 text-violet-700">
                      E {formatSignedEffect(item.emotionalEffect)}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </Card>

        <Card>
          <div className="mb-4 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Lightbulb size={18} className="text-purple-600" />
              <div>
                <h2 className="text-base font-bold text-slate-900">
                  Personalized Recommendations
                </h2>
                <p className="text-xs text-slate-500">
                  Tailored wellness guidance from your battery &amp; history
                </p>
              </div>
            </div>
            <Badge variant={statusBadgeVariant}>
              {recommendations.overallStatus.replace(/_/g, ' ')}
            </Badge>
          </div>

          <div className="space-y-3">
            {recommendations.insights.slice(0, 3).map((insight, index) => (
              <div
                key={`${insight.category}-${insight.trigger}-${index}`}
                className="rounded-xl border border-purple-100 bg-purple-50/50 p-3.5"
              >
                <div className="mb-1 flex items-center justify-between gap-2">
                  <span className="text-xs font-bold text-purple-800">
                    {insight.category}
                  </span>
                  <Badge
                    variant={
                      insight.priority === 'HIGH'
                        ? 'rose'
                        : insight.priority === 'MEDIUM'
                          ? 'amber'
                          : 'emerald'
                    }
                  >
                    {insight.priority}
                  </Badge>
                </div>
                <p className="text-sm text-slate-700">{insight.reason}</p>
              </div>
            ))}

            {recommendations.insights.length === 0 &&
              recommendations.socialRecommendations.slice(0, 2).map((rec, i) => (
                <div
                  key={i}
                  className="rounded-xl border border-purple-100 bg-purple-50/50 p-3.5 text-sm text-slate-700"
                >
                  {rec}
                </div>
              ))}

            <div className="pt-1">
              <Link
                to="/recommendations"
                className="inline-flex items-center gap-1.5 text-xs font-semibold text-purple-700 hover:underline"
              >
                Explore all recommendations <ArrowRight size={14} />
              </Link>
            </div>
          </div>
        </Card>
      </div>
    </div>
  )
}
