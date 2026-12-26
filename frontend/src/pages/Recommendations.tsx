import {
  AlertTriangle,
  Brain,
  CheckCircle2,
  Heart,
  Lightbulb,
  RefreshCw,
  Users,
} from 'lucide-react'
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

export default function Recommendations() {
  const { data, loading, error, refetch } = useAsync(
    () => batteryService.getRecommendations(),
    []
  )

  if (loading) {
    return (
      <LoadingSpinner label="Generating personalized recommendations..." fullPage />
    )
  }

  if (error || !data) {
    return (
      <div className="space-y-4">
        <PageHeader title="Recommendations" />
        <ErrorBanner
          message={error || 'Unable to load recommendations.'}
          onRetry={refetch}
        />
      </div>
    )
  }

  const statusBadge =
    data.overallStatus === 'GOOD'
      ? 'emerald'
      : data.overallStatus === 'MODERATE'
        ? 'amber'
        : 'rose'

  return (
    <div className="space-y-6">
      <PageHeader
        title="Personalized Recommendations"
        description="Actionable wellness guidance derived from your current energy levels and recent interactions."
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

      {/* Status & Priority Summary */}
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard
          title="Overall Status"
          value={data.overallStatus.replace(/_/g, ' ')}
          subtitle={`Top priority: ${data.mostImportantPriority}`}
          icon={<CheckCircle2 size={20} />}
        />
        <StatCard
          title="Total Insights"
          value={data.totalInsights}
          subtitle="Active pattern observations"
          icon={<Lightbulb size={20} />}
        />
        <StatCard
          title="High Priority"
          value={data.highPriorityCount}
          subtitle="Needs immediate attention"
          icon={<AlertTriangle size={20} />}
        />
        <StatCard
          title="Medium / Low"
          value={`${data.mediumPriorityCount} / ${data.lowPriorityCount}`}
          subtitle="Balanced & positive signals"
          icon={<Heart size={20} />}
        />
      </div>

      {/* Current Energy Snapshot */}
      <Card>
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-base font-bold text-slate-900">
            Current Battery Context
          </h2>
          <Badge variant={statusBadge}>
            {data.overallStatus.replace(/_/g, ' ')}
          </Badge>
        </div>
        <div className="grid gap-5 md:grid-cols-3">
          <EnergyProgressBar
            label="Social Energy"
            value={data.socialEnergy}
            accent="purple"
          />
          <EnergyProgressBar
            label="Mental Energy"
            value={data.mentalEnergy}
            accent="indigo"
          />
          <EnergyProgressBar
            label="Emotional Energy"
            value={data.emotionalEnergy}
            accent="violet"
          />
        </div>
      </Card>

      {/* Prioritized Insights */}
      <div className="space-y-3">
        <h2 className="text-lg font-bold text-slate-900">
          Priority Insights
        </h2>
        {data.insights.length === 0 ? (
          <EmptyState
            icon={<Lightbulb size={24} />}
            title="No specific alerts right now"
            description="Your energy levels are balanced. Keep logging interactions for deeper pattern insights."
          />
        ) : (
          <div className="grid gap-4 md:grid-cols-2">
            {data.insights.map((insight, index) => {
              const priorityVariant =
                insight.priority === 'HIGH'
                  ? 'rose'
                  : insight.priority === 'MEDIUM'
                    ? 'amber'
                    : 'emerald'

              return (
                <Card
                  key={`${insight.category}-${insight.trigger}-${index}`}
                  className="flex flex-col justify-between gap-3"
                >
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <Badge variant="purple">{insight.category}</Badge>
                      <span className="text-xs font-medium text-slate-400">
                        {insight.trigger.replace(/_/g, ' ')}
                      </span>
                    </div>
                    <Badge variant={priorityVariant}>{insight.priority}</Badge>
                  </div>
                  <p className="text-sm leading-relaxed text-slate-700">
                    {insight.reason}
                  </p>
                  {insight.supportingInteractions > 0 && (
                    <p className="text-xs font-medium text-slate-400">
                      Based on {insight.supportingInteractions} recent
                      interactions
                    </p>
                  )}
                </Card>
              )
            })}
          </div>
        )}
      </div>

      {/* Category Recommendations */}
      <div className="grid gap-6 md:grid-cols-3">
        <Card className="space-y-4">
          <div className="flex items-center gap-2.5">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-purple-100 text-purple-700">
              <Users size={20} />
            </div>
            <div>
              <h3 className="text-base font-bold text-slate-900">
                Social Guidance
              </h3>
              <p className="text-xs text-slate-500">
                Pacing &amp; interpersonal balance
              </p>
            </div>
          </div>
          <ul className="space-y-2.5">
            {data.socialRecommendations.map((item, index) => (
              <li
                key={index}
                className="rounded-xl bg-purple-50/60 p-3 text-sm text-slate-700"
              >
                {item}
              </li>
            ))}
          </ul>
        </Card>

        <Card className="space-y-4">
          <div className="flex items-center gap-2.5">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-100 text-indigo-700">
              <Brain size={20} />
            </div>
            <div>
              <h3 className="text-base font-bold text-slate-900">
                Mental Guidance
              </h3>
              <p className="text-xs text-slate-500">
                Focus &amp; cognitive recovery
              </p>
            </div>
          </div>
          <ul className="space-y-2.5">
            {data.mentalRecommendations.map((item, index) => (
              <li
                key={index}
                className="rounded-xl bg-indigo-50/60 p-3 text-sm text-slate-700"
              >
                {item}
              </li>
            ))}
          </ul>
        </Card>

        <Card className="space-y-4">
          <div className="flex items-center gap-2.5">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-violet-100 text-violet-700">
              <Heart size={20} />
            </div>
            <div>
              <h3 className="text-base font-bold text-slate-900">
                Emotional Guidance
              </h3>
              <p className="text-xs text-slate-500">
                Mood care &amp; reflection
              </p>
            </div>
          </div>
          <ul className="space-y-2.5">
            {data.emotionalRecommendations.map((item, index) => (
              <li
                key={index}
                className="rounded-xl bg-violet-50/60 p-3 text-sm text-slate-700"
              >
                {item}
              </li>
            ))}
          </ul>
        </Card>
      </div>
    </div>
  )
}
