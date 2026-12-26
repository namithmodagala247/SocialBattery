import { useState, type FormEvent } from 'react'
import {
  Activity,
  Clock,
  Flame,
  PlusCircle,
  Smile,
  Trash2,
} from 'lucide-react'
import { Badge } from '../components/ui/Badge'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { EmptyState } from '../components/ui/EmptyState'
import { ErrorBanner } from '../components/ui/ErrorBanner'
import { LoadingSpinner } from '../components/ui/LoadingSpinner'
import { PageHeader } from '../components/ui/PageHeader'
import { useAsync } from '../hooks/useAsync'
import { interactionService } from '../services/interactionService'
import type { InteractionCategory } from '../types/interaction'
import { INTERACTION_TYPES } from '../utils/constants'
import { extractApiErrorMessage } from '../utils/error'
import {
  capitalizeWords,
  formatDateTime,
  formatSignedEffect,
} from '../utils/format'

export default function Interactions() {
  const {
    data: interactions,
    loading,
    error,
    refetch,
  } = useAsync(() => interactionService.getHistory(), [])

  const [type, setType] = useState<InteractionCategory>('friend')
  const [intensity, setIntensity] = useState<number>(5)
  const [duration, setDuration] = useState<number>(30)
  const [moodRating, setMoodRating] = useState<number>(7)
  const [filterType, setFilterType] = useState<string>('all')

  const [submitting, setSubmitting] = useState(false)
  const [deletingId, setDeletingId] = useState<number | null>(null)
  const [formError, setFormError] = useState('')
  const [formSuccess, setFormSuccess] = useState('')

  const selectedTypeMeta = INTERACTION_TYPES.find((t) => t.value === type)

  const handleCreate = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setFormError('')
    setFormSuccess('')

    if (intensity < 1 || intensity > 10) {
      setFormError('Intensity must be between 1 and 10.')
      return
    }
    if (duration < 1 || duration > 1440) {
      setFormError('Duration must be between 1 and 1440 minutes.')
      return
    }
    if (moodRating < 1 || moodRating > 10) {
      setFormError('Mood rating must be between 1 and 10.')
      return
    }

    setSubmitting(true)
    try {
      await interactionService.recordInteraction({
        type,
        intensity,
        duration,
        moodRating,
      })
      setFormSuccess('Interaction logged and your social battery has been updated.')
      await refetch()
    } catch (err) {
      setFormError(
        extractApiErrorMessage(err, 'Failed to record interaction.')
      )
    } finally {
      setSubmitting(false)
    }
  }

  const handleDelete = async (id: number) => {
    setFormError('')
    setFormSuccess('')
    setDeletingId(id)
    try {
      await interactionService.deleteInteraction(id)
      setFormSuccess('Interaction deleted and battery recalculated.')
      await refetch()
    } catch (err) {
      setFormError(
        extractApiErrorMessage(err, 'Failed to delete interaction.')
      )
    } finally {
      setDeletingId(null)
    }
  }

  const filteredInteractions = (interactions ?? []).filter((item) =>
    filterType === 'all'
      ? true
      : item.type.toLowerCase() === filterType.toLowerCase()
  )

  return (
    <div className="space-y-6">
      <PageHeader
        title="Interaction Management"
        description="Log social activities or recharge time and review how they affect your battery."
      />

      <div className="grid gap-6 lg:grid-cols-12">
        {/* Add Interaction Form */}
        <Card className="lg:col-span-5">
          <div className="mb-5 flex items-center gap-2.5">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-purple-100 text-purple-700">
              <PlusCircle size={20} />
            </div>
            <div>
              <h2 className="text-base font-bold text-slate-900">
                Log New Interaction
              </h2>
              <p className="text-xs text-slate-500">
                Updates your social, mental, and emotional batteries
              </p>
            </div>
          </div>

          <form onSubmit={handleCreate} className="space-y-4">
            <div>
              <label
                htmlFor="interaction-type"
                className="mb-1.5 block text-xs font-semibold text-slate-700"
              >
                Interaction Category
              </label>
              <select
                id="interaction-type"
                value={type}
                onChange={(e) => setType(e.target.value as InteractionCategory)}
                className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-slate-800 outline-none focus:border-purple-500"
              >
                {INTERACTION_TYPES.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
              {selectedTypeMeta && (
                <p className="mt-1.5 text-xs text-purple-600">
                  {selectedTypeMeta.description} · {selectedTypeMeta.energyHint}
                </p>
              )}
            </div>

            <div>
              <div className="mb-1.5 flex items-center justify-between text-xs font-semibold text-slate-700">
                <label
                  htmlFor="interaction-intensity"
                  className="flex items-center gap-1.5"
                >
                  <Flame size={14} className="text-purple-600" />
                  Intensity (1–10)
                </label>
                <span className="rounded-md bg-purple-50 px-2 py-0.5 text-purple-700">
                  {intensity} / 10
                </span>
              </div>
              <input
                id="interaction-intensity"
                type="range"
                min={1}
                max={10}
                value={intensity}
                onChange={(e) => setIntensity(Number(e.target.value))}
                className="w-full accent-purple-600"
              />
            </div>

            <div>
              <label
                htmlFor="interaction-duration"
                className="mb-1.5 flex items-center gap-1.5 text-xs font-semibold text-slate-700"
              >
                <Clock size={14} className="text-purple-600" />
                Duration (minutes, max 1440)
              </label>
              <input
                id="interaction-duration"
                type="number"
                required
                min={1}
                max={1440}
                value={duration}
                onChange={(e) => setDuration(Number(e.target.value))}
                className="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-sm text-slate-800 outline-none focus:border-purple-500"
              />
            </div>

            <div>
              <div className="mb-1.5 flex items-center justify-between text-xs font-semibold text-slate-700">
                <label
                  htmlFor="interaction-mood"
                  className="flex items-center gap-1.5"
                >
                  <Smile size={14} className="text-purple-600" />
                  Mood Rating (1–10)
                </label>
                <span className="rounded-md bg-indigo-50 px-2 py-0.5 text-indigo-700">
                  {moodRating} / 10
                </span>
              </div>
              <input
                id="interaction-mood"
                type="range"
                min={1}
                max={10}
                value={moodRating}
                onChange={(e) => setMoodRating(Number(e.target.value))}
                className="w-full accent-indigo-600"
              />
            </div>

            {formError && (
              <div className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-xs font-medium text-rose-700">
                {formError}
              </div>
            )}

            {formSuccess && (
              <div className="rounded-xl border border-emerald-200 bg-emerald-50 p-3 text-xs font-medium text-emerald-700">
                {formSuccess}
              </div>
            )}

            <Button
              type="submit"
              loading={submitting}
              className="w-full"
              icon={<PlusCircle size={16} />}
            >
              {submitting ? 'Saving...' : 'Record Interaction'}
            </Button>
          </form>
        </Card>

        {/* Interaction History */}
        <Card className="lg:col-span-7">
          <div className="mb-5 flex flex-col justify-between gap-3 sm:flex-row sm:items-center">
            <div>
              <h2 className="text-base font-bold text-slate-900">
                Interaction History
              </h2>
              <p className="text-xs text-slate-500">
                {filteredInteractions.length} interaction
                {filteredInteractions.length === 1 ? '' : 's'} shown
              </p>
            </div>

            <select
              aria-label="Filter interactions by category"
              value={filterType}
              onChange={(e) => setFilterType(e.target.value)}
              className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs font-medium text-slate-700 outline-none focus:border-purple-500"
            >
              <option value="all">All Categories</option>
              {INTERACTION_TYPES.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
          </div>

          {error && <ErrorBanner message={error} onRetry={refetch} />}

          {loading ? (
            <LoadingSpinner label="Loading interaction history..." />
          ) : filteredInteractions.length === 0 ? (
            <EmptyState
              icon={<Activity size={26} />}
              title="No interactions found"
              description={
                filterType === 'all'
                  ? 'Log your first interaction using the form on the left.'
                  : `No interactions logged under "${capitalizeWords(filterType)}".`
              }
            />
          ) : (
            <div className="space-y-3">
              {filteredInteractions.map((item) => (
                <div
                  key={item.id}
                  className="flex flex-col justify-between gap-3 rounded-2xl border border-purple-100/80 bg-purple-50/30 p-4 transition hover:bg-purple-50/60 sm:flex-row sm:items-center"
                >
                  <div className="space-y-1">
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="font-bold text-slate-900">
                        {capitalizeWords(item.type)}
                      </span>
                      <Badge variant="purple">Mood {item.moodRating}/10</Badge>
                      <Badge variant="slate">{item.duration} min</Badge>
                      <Badge variant="indigo">
                        Intensity {item.intensity}/10
                      </Badge>
                    </div>
                    <p className="text-xs text-slate-400">
                      {formatDateTime(item.occurredAt)}
                    </p>
                    <div className="flex flex-wrap gap-2 pt-1 text-xs font-semibold">
                      <span className="rounded-lg bg-white px-2 py-0.5 text-purple-700 shadow-2xs">
                        Social {formatSignedEffect(item.socialEffect)}
                      </span>
                      <span className="rounded-lg bg-white px-2 py-0.5 text-indigo-700 shadow-2xs">
                        Mental {formatSignedEffect(item.mentalEffect)}
                      </span>
                      <span className="rounded-lg bg-white px-2 py-0.5 text-violet-700 shadow-2xs">
                        Emotional {formatSignedEffect(item.emotionalEffect)}
                      </span>
                    </div>
                  </div>

                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    loading={deletingId === item.id}
                    onClick={() => handleDelete(item.id)}
                    icon={<Trash2 size={14} />}
                    className="shrink-0 border-rose-200 text-rose-600 hover:bg-rose-50"
                  >
                    Delete
                  </Button>
                </div>
              ))}
            </div>
          )}
        </Card>
      </div>
    </div>
  )
}
