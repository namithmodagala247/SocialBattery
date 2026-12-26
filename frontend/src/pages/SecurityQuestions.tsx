import { useEffect, useState, type FormEvent } from 'react'
import { Lock, ShieldCheck } from 'lucide-react'
import { Button } from '../components/ui/Button'
import { Card } from '../components/ui/Card'
import { ErrorBanner } from '../components/ui/ErrorBanner'
import { LoadingSpinner } from '../components/ui/LoadingSpinner'
import { PageHeader } from '../components/ui/PageHeader'
import { useAsync } from '../hooks/useAsync'
import { authService } from '../services/authService'
import { extractApiErrorMessage } from '../utils/error'

export default function SecurityQuestions() {
  const {
    data: questions,
    loading: questionsLoading,
    error: questionsError,
    refetch,
  } = useAsync(() => authService.getSecurityQuestions(), [])

  const [currentPassword, setCurrentPassword] = useState('')
  const [selectedIds, setSelectedIds] = useState<number[]>([])
  const [answers, setAnswers] = useState<string[]>(['', '', ''])
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    if (questions && questions.length >= 3 && selectedIds.length === 0) {
      setSelectedIds(questions.slice(0, 3).map((q) => q.id))
    }
  }, [questions, selectedIds.length])

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setError('')
    setSuccess('')

    if (!currentPassword) {
      setError('Please enter your current password.')
      return
    }
    if (selectedIds.length !== 3 || new Set(selectedIds).size !== 3) {
      setError('Please select exactly 3 different security questions.')
      return
    }
    if (answers.some((a) => !a.trim())) {
      setError('Please answer all 3 security questions.')
      return
    }

    setSaving(true)
    try {
      const response = await authService.changeSecurityQuestions({
        currentPassword,
        securityAnswers: selectedIds.map((questionId, index) => ({
          questionId,
          answer: answers[index].trim(),
        })),
      })
      setSuccess(
        response.message || 'Security questions updated successfully!'
      )
      setCurrentPassword('')
      setAnswers(['', '', ''])
    } catch (err) {
      setError(
        extractApiErrorMessage(err, 'Unable to update security questions.')
      )
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Security Question Management"
        description="Update the 3 recovery questions and answers used to reset your password."
      />

      {questionsError && <ErrorBanner message={questionsError} onRetry={refetch} />}

      {questionsLoading ? (
        <LoadingSpinner label="Loading security questions..." />
      ) : (
        <Card className="max-w-2xl">
          <div className="mb-5 flex items-center gap-2.5">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-purple-100 text-purple-700">
              <ShieldCheck size={20} />
            </div>
            <div>
              <h2 className="text-base font-bold text-slate-900">
                Update Recovery Questions
              </h2>
              <p className="text-xs text-slate-500">
                Requires your current password and 3 unique security questions
              </p>
            </div>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label
                htmlFor="sq-password"
                className="mb-1.5 block text-xs font-semibold text-slate-600"
              >
                Current Password
              </label>
              <div className="flex items-center gap-3 rounded-xl border border-slate-200 px-3.5 focus-within:border-purple-500">
                <Lock size={17} className="shrink-0 text-slate-400" />
                <input
                  id="sq-password"
                  type="password"
                  required
                  maxLength={128}
                  value={currentPassword}
                  onChange={(e) => setCurrentPassword(e.target.value)}
                  placeholder="Verify your current password"
                  className="w-full py-2.5 text-sm text-slate-800 outline-none"
                />
              </div>
            </div>

            <div className="space-y-4 rounded-2xl border border-purple-100 bg-purple-50/50 p-4">
              {[0, 1, 2].map((index) => (
                <div key={index} className="space-y-2">
                  <label className="block text-xs font-semibold text-slate-700">
                    Security Question {index + 1}
                  </label>
                  <select
                    required
                    value={selectedIds[index] ?? ''}
                    onChange={(e) => {
                      const updated = [...selectedIds]
                      updated[index] = Number(e.target.value)
                      setSelectedIds(updated)
                    }}
                    className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-slate-800 outline-none focus:border-purple-500"
                  >
                    <option value="" disabled>
                      Select a question
                    </option>
                    {(questions ?? []).map((q) => (
                      <option
                        key={q.id}
                        value={q.id}
                        disabled={selectedIds.some(
                          (id, i) => id === q.id && i !== index
                        )}
                      >
                        {q.question}
                      </option>
                    ))}
                  </select>
                  <input
                    required
                    maxLength={200}
                    value={answers[index]}
                    onChange={(e) => {
                      const updated = [...answers]
                      updated[index] = e.target.value
                      setAnswers(updated)
                    }}
                    placeholder={`Answer for question ${index + 1}`}
                    className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-slate-800 outline-none focus:border-purple-500"
                  />
                </div>
              ))}
            </div>

            {error && (
              <div className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-xs font-medium text-rose-700">
                {error}
              </div>
            )}

            {success && (
              <div className="rounded-xl border border-emerald-200 bg-emerald-50 p-3 text-xs font-medium text-emerald-700">
                {success}
              </div>
            )}

            <Button
              type="submit"
              loading={saving}
              disabled={!questions || questions.length < 3}
            >
              {saving ? 'Updating...' : 'Save Security Questions'}
            </Button>
          </form>
        </Card>
      )}
    </div>
  )
}
