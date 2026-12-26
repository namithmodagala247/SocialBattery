import { useState } from 'react'
import { Link } from 'react-router-dom'
import { PlusCircle, Sparkles } from 'lucide-react'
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
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { EmptyState } from '../components/ui/EmptyState'
import { ErrorBanner } from '../components/ui/ErrorBanner'
import { LoadingSpinner } from '../components/ui/LoadingSpinner'
import { PageHeader } from '../components/ui/PageHeader'
import { StatCard } from '../components/ui/StatCard'
import { useAsync } from '../hooks/useAsync'
import { interactionService } from '../services/interactionService'
import type { InteractionCategory } from '../types/interaction'
import { INTERACTION_TYPES } from '../utils/constants'
import { capitalizeWords, formatSignedEffect } from '../utils/format'

export default function InteractionInsights() {
  const [selectedType, setSelectedType] =
    useState<InteractionCategory>('friend')

  const {
    data: selectedInsight,
    loading,
    error,
    refetch,
  } = useAsync(
    () => interactionService.getInsightsByType(selectedType),
    [selectedType]
  )

  const {
    data: allInsights,
    loading: allLoading,
  } = useAsync(async () => {
    const results = await Promise.all(
      INTERACTION_TYPES.map((option) =>
        interactionService.getInsightsByType(option.value)
      )
    )
    return results.filter((item) => item.total > 0)
  }, [])

  const singleChartData = selectedInsight
    ? [
        {
          dimension: 'Social',
          effect: Number(selectedInsight.averageSocialEffect.toFixed(2)),
        },
        {
          dimension: 'Mental',
          effect: Number(selectedInsight.averageMentalEffect.toFixed(2)),
        },
        {
          dimension: 'Emotional',
          effect: Number(selectedInsight.averageEmotionalEffect.toFixed(2)),
        },
      ]
    : []

  const comparisonChartData = (allInsights ?? []).map((item) => ({
    type: capitalizeWords(item.type),
    social: Number(item.averageSocialEffect.toFixed(2)),
    mental: Number(item.averageMentalEffect.toFixed(2)),
    emotional: Number(item.averageEmotionalEffect.toFixed(2)),
  }))

  return (
    <div className="space-y-6">
      <PageHeader
        title="Interaction Insights"
        description="Discover how each interaction category personally impacts your social, mental, and emotional energy."
      />

      <Card>
        <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
          <div>
            <h2 className="text-sm font-bold text-slate-900">
              Select Interaction Category
            </h2>
            <p className="text-xs text-slate-500">
              Filter personal average energy effects by category
            </p>
          </div>
          <select
            aria-label="Select interaction category"
            value={selectedType}
            onChange={(e) =>
              setSelectedType(e.target.value as InteractionCategory)
            }
            className="w-full rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-800 outline-none focus:border-purple-500 sm:w-64"
          >
            {INTERACTION_TYPES.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
        </div>
      </Card>

      {error && <ErrorBanner message={error} onRetry={refetch} />}

      {loading ? (
        <LoadingSpinner label="Analyzing category insights..." />
      ) : !selectedInsight || selectedInsight.total === 0 ? (
        <EmptyState
          icon={<Sparkles size={26} />}
          title={`No "${capitalizeWords(selectedType)}" interactions yet`}
          description="Log an interaction in this category to see its personal average energy impact."
          action={
            <Link to="/interactions">
              <Button size="sm" icon={<PlusCircle size={15} />}>
                Log {capitalizeWords(selectedType)} Interaction
              </Button>
            </Link>
          }
        />
      ) : (
        <>
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard
              title="Logged Sessions"
              value={selectedInsight.total}
              subtitle={`Category: ${capitalizeWords(selectedInsight.type)}`}
              icon={<Sparkles size={20} />}
            />
            <StatCard
              title="Avg Social Effect"
              value={formatSignedEffect(selectedInsight.averageSocialEffect)}
              subtitle="Per session impact"
              trend={{
                label:
                  selectedInsight.averageSocialEffect >= 0
                    ? 'Recharging'
                    : 'Draining',
                positive: selectedInsight.averageSocialEffect >= 0,
              }}
            />
            <StatCard
              title="Avg Mental Effect"
              value={formatSignedEffect(selectedInsight.averageMentalEffect)}
              subtitle="Per session impact"
              trend={{
                label:
                  selectedInsight.averageMentalEffect >= 0
                    ? 'Recharging'
                    : 'Draining',
                positive: selectedInsight.averageMentalEffect >= 0,
              }}
            />
            <StatCard
              title="Avg Emotional Effect"
              value={formatSignedEffect(selectedInsight.averageEmotionalEffect)}
              subtitle="Per session impact"
              trend={{
                label:
                  selectedInsight.averageEmotionalEffect >= 0
                    ? 'Recharging'
                    : 'Draining',
                positive: selectedInsight.averageEmotionalEffect >= 0,
              }}
            />
          </div>

          <Card>
            <div className="mb-4 flex items-center justify-between">
              <div>
                <h2 className="text-base font-bold text-slate-900">
                  Average Energy Impact — {capitalizeWords(selectedInsight.type)}
                </h2>
                <p className="text-xs text-slate-500">
                  Positive values recharge your battery; negative values drain it
                </p>
              </div>
              <Badge variant="purple">{selectedInsight.total} sessions</Badge>
            </div>
            <div className="h-64 w-full">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={singleChartData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#ede9fe" />
                  <XAxis dataKey="dimension" stroke="#94a3b8" />
                  <YAxis stroke="#94a3b8" />
                  <Tooltip />
                  <Bar
                    dataKey="effect"
                    name="Average Effect"
                    fill="#7c3aed"
                    radius={[6, 6, 0, 0]}
                  />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </Card>
        </>
      )}

      {/* Cross-Category Comparison */}
      {!allLoading && comparisonChartData.length > 0 && (
        <Card>
          <h2 className="text-base font-bold text-slate-900">
            All Active Categories Comparison
          </h2>
          <p className="mb-4 text-xs text-slate-500">
            Average social, mental, and emotional effects across every category you have logged
          </p>
          <div className="h-72 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={comparisonChartData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#ede9fe" />
                <XAxis dataKey="type" stroke="#94a3b8" />
                <YAxis stroke="#94a3b8" />
                <Tooltip />
                <Legend />
                <Bar dataKey="social" name="Social" fill="#7c3aed" radius={[4, 4, 0, 0]} />
                <Bar dataKey="mental" name="Mental" fill="#4f46e5" radius={[4, 4, 0, 0]} />
                <Bar dataKey="emotional" name="Emotional" fill="#ec4899" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>
      )}
    </div>
  )
}
